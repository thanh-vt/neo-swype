package com.nuance.nmsp.client.sdk.components.core;

import com.nuance.nmsp.client.sdk.common.oem.api.TimerSystem;

/* JADX INFO: loaded from: classes.dex */
final class e implements TimerSystem.TimerSystemTask {
    final /* synthetic */ XMode a;

    e(XMode xMode) {
        this.a = xMode;
    }

    @Override // java.lang.Runnable
    public final void run() {
        try {
            this.a.l = (short) 3;
            this.a.state = (byte) 2;
            this.a.a((byte) 4, (Object) null);
        } catch (Exception e) {
        }
    }
}
