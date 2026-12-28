package com.nuance.nmsp.client.sdk.components.internal.audiorecord;

import com.nuance.nmsp.client.sdk.common.oem.api.TimerSystem;

/* JADX INFO: loaded from: classes.dex */
final class a implements TimerSystem.TimerSystemTask {
    final /* synthetic */ RecorderImpl a;

    a(RecorderImpl recorderImpl) {
        this.a = recorderImpl;
    }

    @Override // java.lang.Runnable
    public final void run() {
        this.a.g = null;
        if (this.a.i) {
            this.a.handleStopCapturing(true);
        } else {
            this.a.a(true);
        }
    }
}
