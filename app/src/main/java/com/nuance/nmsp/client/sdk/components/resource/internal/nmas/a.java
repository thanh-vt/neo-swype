package com.nuance.nmsp.client.sdk.components.resource.internal.nmas;

import com.nuance.nmsp.client.sdk.common.oem.api.TimerSystem;

/* JADX INFO: loaded from: classes.dex */
final class a implements TimerSystem.TimerSystemTask {
    final /* synthetic */ PDXTransactionImpl a;

    a(PDXTransactionImpl pDXTransactionImpl) {
        this.a = pDXTransactionImpl;
    }

    @Override // java.lang.Runnable
    public final void run() {
        try {
            synchronized (this.a.k) {
                this.a.e = (short) -1;
            }
            if (this.a.c != null) {
                try {
                    PDXTransactionImpl pDXTransactionImpl = this.a;
                    PDXTransactionImpl.b(this.a.j, PDXTransactionImpl.INTERNAL_COMPLETION_CAUSE_TIMEOUT_CMD);
                    this.a.c.PDXCommandEvent((short) 1);
                } catch (Throwable th) {
                }
            }
        } catch (Exception e) {
        }
    }
}
