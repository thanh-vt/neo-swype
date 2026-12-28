package com.nuance.nmdp.speechkit.transaction.recognize;

/* JADX INFO: loaded from: classes.dex */
interface IRecognizeTransactionState {
    void promptError();

    void promptStopped();

    void recordingError();

    void recordingSignalEnergy(float f);

    void recordingStarted();

    void recordingStopped();

    void stop();
}
