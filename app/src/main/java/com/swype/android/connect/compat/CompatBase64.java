package com.swype.android.connect.compat;

import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class CompatBase64 {
    public static String encodeBytes(byte[] source) {
        return android.util.Base64.encodeToString(source, 0);
    }

    public static byte[] decode(String s) throws IOException {
        try {
            return android.util.Base64.decode(s, 0);
        } catch (IllegalArgumentException e) {
            throw new IOException(e.getMessage());
        }
    }
}
