package com.nuance.nmsp.client.sdk.components.general;

import com.nuance.nmsp.client.sdk.common.util.ShortConstant;

/* JADX INFO: loaded from: classes.dex */
public class Parameter {
    private String a;
    private byte[] b;
    private Type c;

    public static class Type extends ShortConstant {
        public static final Type SDK = new Type(0);
        public static final Type NMSP = new Type(1);
        public static final Type APP = new Type(2);
        public static final Type NSS = new Type(3);
        public static final Type SLOG = new Type(4);
        public static final Type NSSLOG = new Type(5);
        public static final Type GWLOG = new Type(6);
        public static final Type SVSP = new Type(7);
        public static final Type SIP = new Type(8);
        public static final Type SDP = new Type(9);

        private Type(short s) {
            super(s);
        }

        public String toString() {
            if (equals((ShortConstant) NMSP)) {
                return "nmsp";
            }
            if (equals((ShortConstant) APP)) {
                return "app";
            }
            if (equals((ShortConstant) NSS)) {
                return "nss";
            }
            if (equals((ShortConstant) SLOG)) {
                return "slog";
            }
            if (equals((ShortConstant) NSSLOG)) {
                return "nsslog";
            }
            if (equals((ShortConstant) GWLOG)) {
                return "gwlog";
            }
            if (equals((ShortConstant) SVSP)) {
                return "svsp";
            }
            if (equals((ShortConstant) SIP)) {
                return "sip";
            }
            if (equals((ShortConstant) SDP)) {
                return "sdp";
            }
            if (equals((ShortConstant) SDK)) {
                return "sdk";
            }
            return null;
        }
    }

    public Parameter(String str, Type type) {
        this.a = str;
        this.b = new byte[0];
        this.c = type;
    }

    public Parameter(String str, byte[] bArr, Type type) {
        this.a = str;
        this.b = bArr;
        this.c = type;
    }

    /* JADX INFO: renamed from: clone, reason: merged with bridge method [inline-methods] */
    public Parameter m0clone() {
        byte[] bArr = new byte[this.b.length];
        System.arraycopy(this.b, 0, bArr, 0, this.b.length);
        return new Parameter(this.a, bArr, this.c);
    }

    public String getName() {
        return this.a;
    }

    public Type getType() {
        return this.c;
    }

    public byte[] getValue() {
        return this.b;
    }
}
