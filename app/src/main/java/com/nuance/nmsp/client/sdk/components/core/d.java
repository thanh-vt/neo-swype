package com.nuance.nmsp.client.sdk.components.core;

import com.nuance.nmsp.client.sdk.common.oem.api.TimerSystem;

/* JADX INFO: loaded from: classes.dex */
final class d implements TimerSystem.TimerSystemTask {
    final /* synthetic */ XMode a;

    d(XMode xMode) {
        this.a = xMode;
    }

    @Override // java.lang.Runnable
    public final void run() {
        try {
            this.a.a((byte) 6, (Object) null);
        } catch (Exception e) {
        }
    }
}
