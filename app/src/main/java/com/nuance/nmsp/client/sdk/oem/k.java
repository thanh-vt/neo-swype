package com.nuance.nmsp.client.sdk.oem;

import android.os.Handler;
import android.os.Message;

/* JADX INFO: loaded from: classes.dex */
final class k extends Handler {
    final /* synthetic */ g a;

    k(g gVar) {
        this.a = gVar;
    }

    @Override // android.os.Handler
    public final void handleMessage(Message message) {
        switch (message.what) {
            case 1:
                try {
                    this.a.c();
                } catch (AudioSystemOEM.AudioSystemException e) {
                    this.a.a();
                    return;
                }
                break;
            case 2:
                this.a.d();
                break;
        }
    }
}
