package com.nuance.nmdp.speechkit.transaction.recognize;

import com.nuance.nmdp.speechkit.transaction.ErrorStateBase;

/* JADX INFO: loaded from: classes.dex */
final class ErrorState extends ErrorStateBase implements IRecognizeTransactionState {
    private final RecognizeTransaction _transaction;

    public ErrorState(RecognizeTransaction transaction, int errorCode, String errorString, String suggestion, boolean reportImmediately) {
        super(transaction, errorCode, errorString, suggestion, reportImmediately);
        this._transaction = transaction;
    }

    @Override // com.nuance.nmdp.speechkit.transaction.ErrorStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void enter() {
        this._transaction.stopRecording();
        this._transaction.stopStartPrompt();
        super.enter();
        this._transaction.playErrorPrompt();
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void recordingError() {
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void recordingSignalEnergy(float energy) {
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void recordingStarted() {
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void recordingStopped() {
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void stop() {
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void promptError() {
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void promptStopped() {
    }
}
