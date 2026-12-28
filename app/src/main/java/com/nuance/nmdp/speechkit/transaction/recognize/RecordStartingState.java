package com.nuance.nmdp.speechkit.transaction.recognize;

import com.nuance.nmdp.speechkit.TextContext;
import com.nuance.nmdp.speechkit.util.Logger;
import com.nuance.nmsp.client.sdk.components.resource.nmas.Dictionary;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.UserQueryDialog;

/* JADX INFO: loaded from: classes.dex */
final class RecordStartingState extends ActiveStateBase {
    private TextContext _textContext;

    public RecordStartingState(RecognizeTransaction transaction, TextContext textContext) {
        super(transaction);
        this._textContext = textContext;
    }

    @Override // com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void enter() {
        try {
            this._transaction.createNmasResource();
            this._transaction.createPdxCommand("NMDP_ASR_CMD", 30000);
            Dictionary d = this._transaction.createDictionary();
            int start = 0;
            int end = 0;
            String text = ConnectManager.EMPTY;
            if (this._textContext != null) {
                start = this._textContext.getStartCursor();
                end = this._textContext.getEndCursor();
                text = this._textContext.getTextUTF8();
                if (text == null) {
                    text = ConnectManager.EMPTY;
                }
            }
            d.addInteger("start", start);
            d.addInteger("end", end);
            d.addUTF8String(UserQueryDialog.INTENT_KEY_TEXT, text);
            d.addInteger("binary_results", 1);
            this._transaction.sendDictParam("REQUEST_INFO", d);
            this._transaction.createRecorder();
            this._transaction.startRecording();
        } catch (Throwable tr) {
            Logger.error(this, "Error starting RecordStartingState", tr);
            this._transaction.switchToState(new ErrorState(this._transaction, 3, null, null, false));
        }
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransactionStateBase, com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void stop() {
        error(3);
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void cancel() {
        error(5);
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransactionStateBase, com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void recordingStarted() {
        this._transaction.switchToState(new PromptingState(this._transaction));
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransactionStateBase, com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void recordingStopped() {
        error(3);
    }

    @Override // com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransactionStateBase, com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionState
    public void recordingError() {
        error(3);
    }
}
