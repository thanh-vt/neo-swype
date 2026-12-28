package com.nuance.nmdp.speechkit.transaction.recognize;

import com.nuance.nmdp.speechkit.transaction.TransactionException;
import com.nuance.nmdp.speechkit.util.Logger;
import com.nuance.nmsp.client.sdk.components.resource.nmas.QueryResult;
import com.nuance.nmsp.client.util.dictationresult.DictationResult;
import com.nuance.nmsp.client.util.dictationresult.DictationResultFactory;

/* JADX INFO: loaded from: classes.dex */
final class WaitingState extends ActiveStateBase {
    public WaitingState(RecognizeTransaction transaction) {
        super(transaction);
    }

    @Override // com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void enter() {
        try {
            this._transaction.endPdxCommand();
        } catch (TransactionException ex) {
            Logger.error(this, "Error ending command", ex);
            error(3);
        }
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void cancel() {
        error(5);
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransactionStateBase, com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void recordingError() {
        error(3);
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void queryResult(QueryResult result) {
        try {
            Logger.info(this, "queryResult()...");
            DictationResult binResult = null;
            String prompt = null;
            try {
                prompt = result.getUTF8String("prompt");
            } catch (Throwable th) {
            }
            try {
                byte[] data = result.getByteString("transcription");
                binResult = DictationResultFactory.createDictationResult(data);
            } catch (Throwable th2) {
                Logger.warn(this, "Unable to extract transcriptions from result");
            }
            this._transaction.switchToState(new FinishedState(this._transaction, binResult, prompt));
            Logger.info(this, "queryResult()...done");
        } catch (Throwable tr) {
            Logger.error(this, "Exception in queryResult", tr);
            error(3);
        }
    }
}
