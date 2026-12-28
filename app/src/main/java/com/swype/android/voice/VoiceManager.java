package com.swype.android.voice;

import com.swype.android.inputmethod.SwypeInputMethod;
import java.lang.reflect.Constructor;

/* JADX INFO: loaded from: classes.dex */
public abstract class VoiceManager {
    private static final String ANDROID_SPEECH_RECOGNIZER = "android.speech.SpeechRecognizer";
    private static final String GOOGLE_SPEECH_MANAGER = "com.swype.android.voice.GoogleSpeechManager";
    protected final SwypeInputMethod ime;
    protected boolean isRunning;

    public abstract boolean isAvailable();

    public abstract void onCreateView();

    public abstract void startListening();

    public static VoiceManager createVoiceManager(SwypeInputMethod ime) {
        return createGoogleVoiceManager(ime);
    }

    /* JADX INFO: renamed from: com.swype.android.voice.VoiceManager$1, reason: invalid class name */
    static class AnonymousClass1 extends VoiceManager {
        AnonymousClass1(SwypeInputMethod x0) {
            super(x0);
        }

        @Override // com.swype.android.voice.VoiceManager
        public boolean isAvailable() {
            return false;
        }

        @Override // com.swype.android.voice.VoiceManager
        public void startListening() {
        }

        @Override // com.swype.android.voice.VoiceManager
        public void onCreateView() {
        }
    }

    private static VoiceManager createGoogleVoiceManager(SwypeInputMethod ime) {
        try {
            Class.forName(ANDROID_SPEECH_RECOGNIZER);
            Constructor<? extends VoiceManager> ctor = Class.forName(GOOGLE_SPEECH_MANAGER).asSubclass(VoiceManager.class).getConstructor(SwypeInputMethod.class);
            return (VoiceManager) ctor.newInstance(ime);
        } catch (Exception e) {
            return new VoiceActivityManager(ime);
        }
    }

    public VoiceManager(SwypeInputMethod ime) {
        this.ime = ime;
    }

    public boolean isViewShowing() {
        return false;
    }

    public void onDestroy() {
    }
}
