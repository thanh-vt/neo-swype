package com.nuance.nmsp.client.sdk.common.protocols;

/* JADX INFO: loaded from: classes.dex */
public class ProtocolBuilder {
    public static byte[] appendBCPSessionUUID(byte[] bArr, byte[] bArr2) {
        byte[] bArr3 = new byte[bArr.length + 16];
        System.arraycopy(bArr2, 0, bArr3, 0, 16);
        System.arraycopy(bArr, 0, bArr3, 16, bArr.length);
        return bArr3;
    }

    public static byte[] buildXModeBuf(byte b, byte b2, short s, byte[] bArr) {
        int length = bArr.length;
        byte[] bArr2 = new byte[length + 8];
        System.arraycopy(new XModeMsgHeader(b, b2, s, length).getBytes(), 0, bArr2, 0, 8);
        System.arraycopy(bArr, 0, bArr2, 8, length);
        return bArr2;
    }
}
