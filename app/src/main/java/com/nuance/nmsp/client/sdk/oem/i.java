package com.nuance.nmsp.client.sdk.oem;

import android.os.Looper;
import com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem;
import com.nuance.nmsp.client.sdk.common.oem.api.TimerSystem;

/* JADX INFO: loaded from: classes.dex */
final class i implements TimerSystem.TimerSystemTask {
    final /* synthetic */ g a;

    i(g gVar) {
        this.a = gVar;
    }

    @Override // java.lang.Runnable
    public final void run() {
        this.a.c.stop();
        this.a.c.release();
        synchronized (AudioSystemOEM.speexDecodeLock) {
            AudioSystemOEM.decodeCleanupSpeex();
            this.a.a.z = null;
            this.a.a.A = null;
        }
        this.a.m.doneCallback(AudioSystem.AudioStatus.AUDIO_OK, this.a.o);
        Looper.myLooper().quit();
        this.a.i = false;
    }
}
