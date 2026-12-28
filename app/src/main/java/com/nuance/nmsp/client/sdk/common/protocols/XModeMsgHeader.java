package com.nuance.nmsp.client.sdk.common.protocols;

import com.nuance.nmsp.client.sdk.common.util.ByteConversion;

/* JADX INFO: loaded from: classes.dex */
public class XModeMsgHeader {
    public short cmd;
    public int len;
    public byte protocol;
    public byte version;

    public XModeMsgHeader(byte b, byte b2, short s, int i) {
        this.protocol = b;
        this.version = b2;
        this.cmd = s;
        this.len = i;
    }

    public XModeMsgHeader(byte[] bArr) {
        this.protocol = bArr[0];
        this.version = bArr[1];
        this.cmd = ByteConversion.bytesToShort(bArr, 2);
        this.len = ByteConversion.bytesToInt(bArr, 4);
    }

    public byte[] getBytes() {
        byte[] bArr = new byte[8];
        bArr[0] = this.protocol;
        bArr[1] = this.version;
        ByteConversion.shortToBytes(this.cmd, bArr, 2);
        ByteConversion.intToBytes(this.len, bArr, 4);
        return bArr;
    }
}
