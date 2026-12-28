package com.nuance.nmsp.client.sdk.oem;

import com.nuance.nmsp.client.sdk.common.oem.api.NetworkSystem;

/* JADX INFO: Access modifiers changed from: private */
/* JADX INFO: loaded from: classes.dex */
public class f {
    byte[] a;
    int b;
    int c;
    NetworkSystem.ReadSocketCallback d;
    Object e;

    public f(NetworkSystemOEM networkSystemOEM, NetworkSystem.NetworkReadMode networkReadMode, byte[] bArr, int i, int i2, NetworkSystem.ReadSocketCallback readSocketCallback, Object obj) {
        this.a = bArr;
        this.b = i;
        this.c = i2;
        this.d = readSocketCallback;
        this.e = obj;
    }
}
