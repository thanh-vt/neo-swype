package com.nuance.nmsp.client.util.internal.dictationresult.util;

import java.io.UnsupportedEncodingException;

/* JADX INFO: loaded from: classes.dex */
public class Util {
    public static int bytesToInt(byte[] bArr, int i) {
        return (bytesToUShort(bArr, i) & 65535) | ((bytesToUShort(bArr, i + 2) & 65535) << 16);
    }

    public static long bytesToUInt(byte[] bArr, int i) {
        return ((long) (((bArr[i + 3] & 255) << 24) | ((bArr[i + 2] & 255) << 16) | ((bArr[i + 1] & 255) << 8) | (bArr[i] & 255))) & 4294967295L;
    }

    public static int bytesToUShort(byte[] bArr, int i) {
        return (bArr[i] & 255) | ((bArr[i + 1] & 255) << 8);
    }

    public static int computeStrLen(byte[] bArr, int i) {
        int i2 = i;
        while (bArr[i2] != 0) {
            i2++;
        }
        return i2 - i;
    }

    public static String constructByteEncodedString(byte[] bArr, int i, int i2, String str) {
        try {
            return new String(bArr, i, i2, str);
        } catch (UnsupportedEncodingException e) {
            return new String(bArr, i, i2);
        }
    }
}
