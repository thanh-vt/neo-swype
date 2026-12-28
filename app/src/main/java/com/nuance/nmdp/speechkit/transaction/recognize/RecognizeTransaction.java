package com.nuance.nmdp.speechkit.transaction.recognize;

import com.nuance.nmdp.speechkit.TextContext;
import com.nuance.nmdp.speechkit.transaction.TransactionBase;
import com.nuance.nmdp.speechkit.transaction.TransactionConfig;
import com.nuance.nmdp.speechkit.transaction.TransactionException;
import com.nuance.nmdp.speechkit.util.JobRunner;
import com.nuance.nmdp.speechkit.util.Logger;
import com.nuance.nmdp.speechkit.util.audio.IPlayerHelperListener;
import com.nuance.nmdp.speechkit.util.audio.IPrompt;
import com.nuance.nmdp.speechkit.util.audio.IRecorderHelperListener;
import com.nuance.nmdp.speechkit.util.audio.PromptHelper;
import com.nuance.nmdp.speechkit.util.audio.RecorderHelper;
import com.nuance.nmsp.client.sdk.components.resource.common.Manager;
import com.nuance.nmsp.client.sdk.components.resource.nmas.AudioParam;
import com.nuance.nmsp.client.sdk.components.resource.nmas.Dictionary;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public final class RecognizeTransaction extends TransactionBase implements IRecognizeTransaction {
    private final int _detectDelay;
    private final boolean _detectLong;
    private final boolean _detectShort;
    private final ISignalEnergyListener _energyListener;
    private final PromptHelper _errorPromptHelper;
    private final IPlayerHelperListener _promptListener;
    private RecorderHelper _recorderHelper;
    private final IRecorderHelperListener _recorderListener;
    private final PromptHelper _resultPromptHelper;
    private final PromptHelper _startPromptHelper;
    private final PromptHelper _stopPromptHelper;
    protected TextContext _textContext;
    private final String _type;

    public RecognizeTransaction(Manager mgr, TransactionConfig config, String type, boolean detectShort, boolean detectLong, String language, TextContext textContext, IPrompt startPrompt, IPrompt stopPrompt, IPrompt resultPrompt, IPrompt errorPrompt, ISignalEnergyListener energyListener, IRecognizeTransactionListener listener) {
        super(mgr, config, listener);
        this._language = language;
        this._textContext = textContext;
        this._energyListener = energyListener;
        this._recorderListener = createRecorderListener();
        this._promptListener = createPromptListener();
        this._recorderHelper = null;
        this._type = type;
        this._detectShort = detectShort;
        this._detectLong = detectLong;
        this._detectDelay = startPrompt == null ? 0 : startPrompt.getDuration();
        this._startPromptHelper = startPrompt == null ? null : new PromptHelper(startPrompt, config.context(), this, this._promptListener);
        this._stopPromptHelper = stopPrompt == null ? null : new PromptHelper(stopPrompt, config.context(), this, this._promptListener);
        this._resultPromptHelper = resultPrompt == null ? null : new PromptHelper(resultPrompt, config.context(), this, this._promptListener);
        this._errorPromptHelper = errorPrompt == null ? null : new PromptHelper(errorPrompt, config.context(), this, this._promptListener);
        this._currentState = new IdleState(this, textContext);
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransaction
    public void stop() {
        currentState().stop();
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionBase
    protected void addCustomKeys(Dictionary dict) {
        dict.addUTF8String("dictation_language", this._language);
        dict.addUTF8String("dictation_type", this._type);
        Set<String> keys = this._textContext.mCustomStringLog.keySet();
        for (String key : keys) {
            dict.addUTF8String(key, this._textContext.mCustomStringLog.get(key));
        }
        Set<String> keys2 = this._textContext.mCustomIntegerLog.keySet();
        for (String key2 : keys2) {
            dict.addInteger(key2, this._textContext.mCustomIntegerLog.get(key2).intValue());
        }
    }

    boolean playStartPrompt() {
        if (this._startPromptHelper == null) {
            return false;
        }
        this._startPromptHelper.start();
        return true;
    }

    void stopStartPrompt() {
        if (this._startPromptHelper != null) {
            this._startPromptHelper.stop();
        }
    }

    void playStopPrompt() {
        if (this._stopPromptHelper != null) {
            this._stopPromptHelper.start();
        }
    }

    void playResultPrompt() {
        if (this._resultPromptHelper != null) {
            this._resultPromptHelper.start();
        }
    }

    void playErrorPrompt() {
        if (this._errorPromptHelper != null) {
            this._errorPromptHelper.start();
        }
    }

    public void createRecorder() {
        this._recorderHelper = new RecorderHelper(this._mgr, this._detectShort, this._detectLong, this._detectDelay, this, this._recorderListener);
    }

    public void startRecording() {
        this._recorderHelper.startRecorder();
    }

    public void startCapturing() throws TransactionException {
        AudioParam ap = sendAudioParam("AUDIO_INFO");
        this._recorderHelper.startCapturing(ap);
    }

    public void stopRecording() {
        if (this._recorderHelper != null) {
            this._recorderHelper.stopRecorder();
            this._recorderHelper = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public IRecognizeTransactionState currentState() {
        return (IRecognizeTransactionState) this._currentState;
    }

    private IRecorderHelperListener createRecorderListener() {
        return new IRecorderHelperListener() { // from class: com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransaction.1
            @Override // com.nuance.nmdp.speechkit.util.audio.IRecorderHelperListener
            public void signalEnergyUpdate(Object context, float energy) {
                RecognizeTransaction.this._energyListener.energyUpdate(energy);
            }

            @Override // com.nuance.nmdp.speechkit.util.audio.IRecorderHelperListener
            public void started(Object context) {
                JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransaction.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        RecognizeTransaction.this.currentState().recordingStarted();
                    }
                });
            }

            @Override // com.nuance.nmdp.speechkit.util.audio.IRecorderHelperListener
            public void stopped(Object context, final int reason) {
                Logger.info(RecognizeTransaction.this, "stopped");
                JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransaction.1.2
                    @Override // java.lang.Runnable
                    public void run() {
                        if (reason != 4) {
                            RecognizeTransaction.this.currentState().recordingStopped();
                        } else {
                            Logger.error(RecognizeTransaction.this, "Recorder error");
                            RecognizeTransaction.this.currentState().recordingError();
                        }
                    }
                });
            }
        };
    }

    private IPlayerHelperListener createPromptListener() {
        return new IPlayerHelperListener() { // from class: com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransaction.2
            @Override // com.nuance.nmdp.speechkit.util.audio.IPlayerHelperListener
            public void error(Object context) {
                Logger.error(RecognizeTransaction.this, "Prompt error");
                JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransaction.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        RecognizeTransaction.this.currentState().promptError();
                    }
                });
            }

            @Override // com.nuance.nmdp.speechkit.util.audio.IPlayerHelperListener
            public void started(Object context) {
            }

            @Override // com.nuance.nmdp.speechkit.util.audio.IPlayerHelperListener
            public void stopped(Object context) {
                JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransaction.2.2
                    @Override // java.lang.Runnable
                    public void run() {
                        RecognizeTransaction.this.currentState().promptStopped();
                    }
                });
            }
        };
    }
}
