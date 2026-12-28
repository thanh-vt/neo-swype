package com.swype.android.connect.compat;

import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class Base64 {
    public static final String encodeToString(byte[] raw) {
        if (raw != null) {
            try {
                return android.util.Base64.encodeToString(raw, 0);
            } catch (NoClassDefFoundError e) {
                return CompatBase64.encodeBytes(raw);
            }
        }
        return null;
    }

    public static final byte[] decode(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            return android.util.Base64.decode(raw, 0);
        } catch (NoClassDefFoundError e) {
            try {
                return CompatBase64.decode(raw);
            } catch (IOException e2) {
                return null;
            }
        }
    }
}
