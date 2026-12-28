package com.nuance.nmsp.client.sdk.components.core;

import com.nuance.nmsp.client.sdk.common.oem.api.TimerSystem;

/* JADX INFO: loaded from: classes.dex */
final class a implements TimerSystem.TimerSystemTask {
    final /* synthetic */ XMode a;

    a(XMode xMode) {
        this.a = xMode;
    }

    @Override // java.lang.Runnable
    public final void run() {
        try {
            this.a.a((byte) 5, (Object) null);
        } catch (Exception e) {
        }
    }
}
