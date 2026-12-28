package com.nuance.nmdp.speechkit.transaction.recognize;

import com.nuance.nmdp.speechkit.TextContext;
import com.nuance.nmdp.speechkit.util.Logger;

/* JADX INFO: loaded from: classes.dex */
final class IdleState extends RecognizeTransactionStateBase {
    private TextContext _textContext;

    public IdleState(RecognizeTransaction transaction, TextContext textContext) {
        super(transaction);
        this._textContext = textContext;
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void start() {
        Logger.info(this, "Starting recognize transaction");
        this._transaction.switchToState(new RecordStartingState(this._transaction, this._textContext));
    }

    @Override // com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void enter() {
    }
}
