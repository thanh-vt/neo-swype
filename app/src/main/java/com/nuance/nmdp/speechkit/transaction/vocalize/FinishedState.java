package com.nuance.nmdp.speechkit.transaction.vocalize;

/* JADX INFO: loaded from: classes.dex */
final class FinishedState extends VocalizeTransactionStateBase {
    public FinishedState(VocalizeTransaction transaction) {
        super(transaction);
    }

    @Override // com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void enter() {
        this._transaction.freeNmasResource();
        this._transaction.getListener().transactionDone(this._transaction);
    }
}
