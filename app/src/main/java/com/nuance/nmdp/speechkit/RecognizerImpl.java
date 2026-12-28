package com.nuance.nmdp.speechkit;

import com.nuance.nmdp.speechkit.transaction.ITransaction;
import com.nuance.nmdp.speechkit.transaction.TransactionRunner;
import com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransaction;
import com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionListener;
import com.nuance.nmdp.speechkit.transaction.recognize.ISignalEnergyListener;
import com.nuance.nmdp.speechkit.util.Logger;
import com.nuance.nmdp.speechkit.util.audio.IPrompt;
import com.nuance.nmsp.client.util.dictationresult.DictationResult;

/* JADX INFO: loaded from: classes.dex */
final class RecognizerImpl implements Recognizer {
    private final int _endOfSpeechDetection;
    private final ISignalEnergyListener _energyListener;
    private final String _language;
    private final Recognizer.Listener _listener;
    private TextContext _textContext;
    private final TransactionRunner _tr;
    private final String _type;
    private final IRecognizeTransactionListener _transactionListener = createTransactionListener();
    private IRecognizeTransaction _currentTransaction = null;
    private boolean _started = false;
    private Prompt _startPrompt = null;
    private Prompt _stopPrompt = null;
    private Prompt _resultPrompt = null;
    private Prompt _errorPrompt = null;

    RecognizerImpl(TransactionRunner transactionRunner, String type, int detection, String language, TextContext textContext, ISignalEnergyListener energyListener, Recognizer.Listener listener) {
        this._textContext = textContext;
        this._endOfSpeechDetection = detection;
        this._language = language;
        this._type = type;
        this._listener = listener;
        this._tr = transactionRunner;
        this._energyListener = energyListener;
    }

    private IRecognizeTransactionListener createTransactionListener() {
        return new IRecognizeTransactionListener() { // from class: com.nuance.nmdp.speechkit.RecognizerImpl.1
            @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
            public void transactionDone(ITransaction t) {
                if (RecognizerImpl.this._currentTransaction == t) {
                    RecognizerImpl.this._currentTransaction = null;
                }
            }

            @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
            public void error(ITransaction t, int code, String error, String suggestion) {
                if (RecognizerImpl.this._currentTransaction == t) {
                    RecognizerImpl.this._listener.onError(RecognizerImpl.this, new SpeechErrorImpl(code, error, suggestion));
                }
            }

            @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionListener
            public void recordingStarted(ITransaction t) {
                if (RecognizerImpl.this._currentTransaction == t) {
                    RecognizerImpl.this._listener.onRecordingBegin(RecognizerImpl.this);
                }
            }

            @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionListener
            public void recordingStopped(ITransaction t) {
                if (RecognizerImpl.this._currentTransaction == t) {
                    RecognizerImpl.this._listener.onRecordingDone(RecognizerImpl.this);
                }
            }

            @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionListener
            public void result(ITransaction t, DictationResult binResult) {
                if (RecognizerImpl.this._currentTransaction == t) {
                    RecognizerImpl.this._listener.onResults(RecognizerImpl.this, binResult);
                }
            }
        };
    }

    @Override // com.nuance.nmdp.speechkit.Recognizer
    public void setPrompt(int promptType, Prompt p) {
        switch (promptType) {
            case 0:
                this._startPrompt = p;
                break;
            case 1:
                this._stopPrompt = p;
                break;
            case 2:
                this._resultPrompt = p;
                break;
            case 3:
                this._errorPrompt = p;
                break;
        }
    }

    @Override // com.nuance.nmdp.speechkit.Recognizer
    public void start() {
        if (this._tr.isValid()) {
            if (!this._started) {
                boolean detectLong = this._endOfSpeechDetection == 2;
                boolean detectShort = this._endOfSpeechDetection == 1;
                IPrompt startPrompt = this._startPrompt == null ? null : this._startPrompt.getPrompt();
                IPrompt stopPrompt = this._stopPrompt == null ? null : this._stopPrompt.getPrompt();
                IPrompt resultPrompt = this._resultPrompt == null ? null : this._resultPrompt.getPrompt();
                IPrompt errorPrompt = this._errorPrompt == null ? null : this._errorPrompt.getPrompt();
                this._currentTransaction = this._tr.createRecognizeTransaction(this._type, detectShort, detectLong, this._language, this._textContext, startPrompt, stopPrompt, resultPrompt, errorPrompt, this._energyListener, this._transactionListener);
                if (this._currentTransaction == null) {
                    Logger.error(this, "Unable to create recognition transaction");
                    this._listener.onError(this, new SpeechErrorImpl(0, null, null));
                    return;
                } else {
                    this._started = true;
                    this._currentTransaction.start();
                    return;
                }
            }
            return;
        }
        Logger.error(this, "Unable to create recognition transaction. Transaction runner is invalid.");
        this._listener.onError(this, new SpeechErrorImpl(0, null, null));
    }

    @Override // com.nuance.nmdp.speechkit.Recognizer
    public void stopRecording() {
        if (this._currentTransaction != null) {
            this._currentTransaction.stop();
        }
    }

    @Override // com.nuance.nmdp.speechkit.Recognizer
    public void cancel() {
        if (this._currentTransaction != null) {
            this._currentTransaction.cancel();
        }
    }

    @Override // com.nuance.nmdp.speechkit.Recognizer
    public float getAudioLevel() {
        return 0.0f;
    }

    @Override // com.nuance.nmdp.speechkit.Recognizer
    public void setListener(Recognizer.Listener listener) {
    }
}
