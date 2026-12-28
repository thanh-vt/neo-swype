package com.nuance.nmdp.speechkit;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.os.Handler;
import com.nuance.nmdp.speechkit.oem.prompts.OemAudioPrompt;
import com.nuance.nmdp.speechkit.util.JobRunner;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public final class SpeechKit extends SpeechKitBase {
    private final Context _appContext;
    private final SpeechKitInternal _kit;

    public static SpeechKit initialize(Context appContext, String id, String host, int port, boolean ssl, byte[] applicationKey) {
        SpeechKit kit;
        SpeechKitInternal kitInternal = SpeechKitInternal.initialize(appContext, id, host, port, ssl, applicationKey);
        if (kitInternal != null) {
            synchronized (SpeechKitInternal.getSync()) {
                kit = (SpeechKit) kitInternal.getWrapper();
                if (kit == null) {
                    kit = new SpeechKit(kitInternal, appContext);
                    kitInternal.setWrapper(kit);
                }
            }
            return kit;
        }
        return null;
    }

    private SpeechKit(SpeechKitInternal speechKit, Context appContext) {
        this._kit = speechKit;
        this._appContext = appContext;
    }

    public void release() {
        this._kit.release();
    }

    public void connect() {
        this._kit.connect();
    }

    public boolean isConnected() {
        return this._kit.isConnected();
    }

    public Recognizer createRecognizer(String type, int detection, String language, TextContext textContext, Recognizer.Listener listener, Handler callbackHandler) {
        return this._kit.createRecognizer(type, detection, language, textContext, listener, callbackHandler);
    }

    public Vocalizer createVocalizerWithLanguage(String language, Vocalizer.Listener listener, Handler callbackHandler) {
        return this._kit.createVocalizerWithLanguage(language, listener, callbackHandler);
    }

    public Vocalizer createVocalizerWithVoice(String voice, Vocalizer.Listener listener, Handler callbackHandler) {
        return this._kit.createVocalizerWithVoice(voice, listener, callbackHandler);
    }

    public String getSessionId() {
        return this._kit.getSessionId();
    }

    public Prompt defineAudioPrompt(int resourceId) {
        AssetFileDescriptor afd = this._appContext.getResources().openRawResourceFd(resourceId);
        if (afd == null) {
            throw new IllegalArgumentException("resourceId must refer to an uncompressed resource");
        }
        return defineAudioPrompt(afd);
    }

    private Prompt defineAudioPrompt(final AssetFileDescriptor file) {
        if (file == null) {
            return null;
        }
        final OemAudioPrompt audio = new OemAudioPrompt();
        Prompt ret = new Prompt(audio, this._kit);
        synchronized (SpeechKitInternal.getSync()) {
            if (!this._kit.isValid()) {
                try {
                    file.close();
                } catch (IOException e) {
                }
                SpeechKitInternal.throwInvalidException();
            }
            this._kit.definePrompt(ret);
        }
        JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.SpeechKit.1
            @Override // java.lang.Runnable
            public void run() {
                audio.init(file);
            }
        });
        return ret;
    }

    public void setDefaultRecognizerPrompts(Prompt recordingStart, Prompt recordingStop, Prompt result, Prompt error) {
        this._kit.setDefaultRecognizerPrompts(recordingStart, recordingStop, result, error);
    }

    public void cancelCurrent() {
        this._kit.cancelCurrent();
    }
}
