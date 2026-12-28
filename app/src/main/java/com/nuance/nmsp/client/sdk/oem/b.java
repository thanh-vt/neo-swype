package com.nuance.nmsp.client.sdk.oem;

import com.nuance.nmsp.client.sdk.common.oem.api.TimerSystem;

/* JADX INFO: loaded from: classes.dex */
final class b implements TimerSystem.TimerSystemTask {
    final /* synthetic */ MessageSystemOEM a;

    b(MessageSystemOEM messageSystemOEM) {
        this.a = messageSystemOEM;
    }

    @Override // java.lang.Runnable
    public final void run() {
        MessageSystemOEM.Message message = null;
        try {
            synchronized (this.a.a) {
                if (!this.a.b.isEmpty()) {
                    message = (MessageSystemOEM.Message) this.a.b.elementAt(0);
                    this.a.b.removeElementAt(0);
                }
            }
            if (message == null || message.msgHandler == null) {
                return;
            }
            message.msgHandler.handleMessage(message.msgData, message.msgSender);
        } catch (Exception e) {
        }
    }
}
