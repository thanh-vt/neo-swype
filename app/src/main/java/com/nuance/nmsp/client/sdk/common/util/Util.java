package com.nuance.nmsp.client.sdk.common.util;

import com.nuance.nmsp.client.sdk.common.defines.NMSPDefines;

/* JADX INFO: loaded from: classes.dex */
public class Util {
    public static String escapeXML(String str) {
        int i = 0;
        StringBuffer stringBuffer = new StringBuffer(str);
        while (i < stringBuffer.length()) {
            char cCharAt = stringBuffer.charAt(i);
            if (cCharAt == '&') {
                int i2 = i + 1;
                stringBuffer.insert(i2, "amp;");
                i = i2 + 4;
            } else if (cCharAt == '<') {
                stringBuffer.deleteCharAt(i);
                stringBuffer.insert(i, "&lt;");
                i += 4;
            } else if (cCharAt == '>') {
                stringBuffer.deleteCharAt(i);
                stringBuffer.insert(i, "&gt;");
                i += 4;
            } else if (cCharAt == '\"') {
                stringBuffer.deleteCharAt(i);
                stringBuffer.insert(i, "&quot;");
                i += 6;
            } else if (cCharAt == '\'') {
                stringBuffer.deleteCharAt(i);
                stringBuffer.insert(i, "&apos;");
                i += 6;
            } else {
                i++;
            }
        }
        return stringBuffer.toString();
    }

    public static boolean isAMRCodec(NMSPDefines.Codec codec) {
        return false;
    }

    public static boolean isMP3Codec(NMSPDefines.Codec codec) {
        return false;
    }

    public static boolean isPCMCodec(NMSPDefines.Codec codec) {
        short value = codec.getValue();
        return value == NMSPDefines.Codec.PCM_16_8K.getValue() || value == NMSPDefines.Codec.PCM_16_11K.getValue() || value == NMSPDefines.Codec.PCM_16_16K.getValue() || value == NMSPDefines.Codec.PCM_16_32K.getValue();
    }

    public static boolean isSpeexCodec(NMSPDefines.Codec codec) {
        short value = codec.getValue();
        return value == NMSPDefines.Codec.SPEEX_8K.getValue() || value == NMSPDefines.Codec.SPEEX_11K.getValue() || value == NMSPDefines.Codec.SPEEX_16K.getValue();
    }
}
