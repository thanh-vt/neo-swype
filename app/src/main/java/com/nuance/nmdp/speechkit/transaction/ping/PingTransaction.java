package com.nuance.nmdp.speechkit.transaction.ping;

import com.nuance.nmdp.speechkit.transaction.ITransactionListener;
import com.nuance.nmdp.speechkit.transaction.TransactionBase;
import com.nuance.nmdp.speechkit.transaction.TransactionConfig;
import com.nuance.nmsp.client.sdk.components.resource.common.Manager;

/* JADX INFO: loaded from: classes.dex */
public final class PingTransaction extends TransactionBase {
    public PingTransaction(Manager mgr, TransactionConfig config, ITransactionListener listener) {
        super(mgr, config, listener);
        this._currentState = new IdleState(this);
    }
}
