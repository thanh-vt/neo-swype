package com.nuance.nmsp.client.sdk.components.resource.internal.nmas;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class PDXMessage extends PDXDictionary {
    protected static final short EnrollementSegment = 1024;
    protected static final short EnrollmentAudio = 1026;
    protected static final short QueryBegin = 514;
    protected static final short QueryEnd = 516;
    protected static final short QueryError = 29186;
    protected static final short QueryParameter = 515;
    protected static final short QueryResult = 29185;
    protected static final short QueryRetry = 29189;
    private short a;

    public PDXMessage(short s) {
        this.a = s;
    }

    public PDXMessage(short s, byte[] bArr) {
        super(bArr, true);
        this.a = s;
    }

    public short getCommandCode() {
        return this.a;
    }

    public byte[] getMessage() {
        return super.toByteArray();
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.nmas.PDXDictionary
    public byte[] toByteArray() {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(this.a & 255);
        byteArrayOutputStream.write((this.a & 65280) >> 8);
        try {
            byteArrayOutputStream.write(super.toByteArray());
        } catch (IOException e) {
        }
        return byteArrayOutputStream.toByteArray();
    }
}
