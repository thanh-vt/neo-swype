package com.nuance.nmsp.client.sdk.components.resource.internal.nmas;

/* JADX INFO: loaded from: classes.dex */
public class PDXEnrollmentAudio extends PDXMessage {
    public PDXEnrollmentAudio(byte[] bArr) {
        super((short) 1026);
        put("data", bArr, (short) 4);
    }
}
