package com.nuance.nmdp.speechkit.transaction.ping;

import com.nuance.nmdp.speechkit.transaction.TransactionBase;
import com.nuance.nmdp.speechkit.transaction.TransactionStateBase;
import com.nuance.nmdp.speechkit.util.Logger;
import com.nuance.nmsp.client.sdk.components.resource.nmas.QueryResult;

/* JADX INFO: loaded from: classes.dex */
public final class PingingState extends TransactionStateBase {
    public PingingState(TransactionBase transaction) {
        super(transaction);
    }

    @Override // com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void enter() {
        try {
            this._transaction.createNmasResource();
            this._transaction.createPdxCommand("PING", 30000);
            this._transaction.endPdxCommand();
        } catch (Throwable tr) {
            Logger.error(this, "Error starting PingingState", tr);
            done();
        }
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void cancel() {
        done();
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void commandEvent(short code) {
        error("Command event");
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void createCommandFailed() {
        error("Create command failed");
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void queryError(int code, String description) {
        error("Query error");
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void queryResult(QueryResult result) {
        done();
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase, com.nuance.nmdp.speechkit.transaction.ITransactionState
    public void queryRetry(String prompt, String name) {
        error("Query retry");
    }

    private void done() {
        this._transaction.switchToState(new FinishedState(this._transaction));
    }

    private void error(String error) {
        Logger.info(this, error);
        done();
    }

    @Override // com.nuance.nmdp.speechkit.transaction.TransactionStateBase
    protected void error(int code, String error, String suggestion) {
        error(error);
    }
}
