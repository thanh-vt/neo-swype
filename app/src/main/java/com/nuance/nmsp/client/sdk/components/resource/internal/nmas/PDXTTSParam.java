package com.nuance.nmsp.client.sdk.components.resource.internal.nmas;

import com.nuance.nmsp.client.sdk.components.general.NMSPAudioSink;
import com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSession;
import com.nuance.nmsp.client.sdk.components.resource.nmas.Parameter;

/* JADX INFO: loaded from: classes.dex */
public class PDXTTSParam extends PDXParam implements Parameter {
    private PDXDictionary a;
    private NMSPAudioSink b;
    private int c;

    public PDXTTSParam(String str, NMSPSession nMSPSession, PDXDictionary pDXDictionary, NMSPAudioSink nMSPAudioSink) {
        super(str, (byte) 127);
        this.a = pDXDictionary;
        this.b = nMSPAudioSink;
        this.c = nMSPSession.getNewAudioId();
        pDXDictionary.addInteger("audio_id", this.c);
    }

    protected int getAudioId() {
        return this.c;
    }

    protected NMSPAudioSink getAudioSink() {
        return this.b;
    }

    protected byte[] getContent() {
        return this.a.getContent();
    }
}
