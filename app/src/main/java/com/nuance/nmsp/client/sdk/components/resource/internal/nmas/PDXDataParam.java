package com.nuance.nmsp.client.sdk.components.resource.internal.nmas;

import com.nuance.nmsp.client.sdk.components.resource.nmas.Parameter;

/* JADX INFO: loaded from: classes.dex */
public class PDXDataParam extends PDXParam implements Parameter {
    private byte[] a;

    public PDXDataParam(String str, byte[] bArr) {
        super(str, (byte) 4);
        this.a = new byte[bArr.length];
        System.arraycopy(bArr, 0, this.a, 0, this.a.length);
    }

    protected byte[] getData() {
        return this.a;
    }
}
