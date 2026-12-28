package com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.nlsmlResults;

import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.XMLParserAndroidOEM;

/* JADX INFO: loaded from: classes.dex */
public class NLSMLParserAndroid extends XMLParserAndroidOEM {
    public NLSMLParserAndroid(byte[] bArr) {
        super(bArr);
    }

    @Override // com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.XMLParserAndroidOEM
    protected XMLParserAndroidOEM.ResultsHandler getResultHandler() {
        return new NLSMLResultsHandler();
    }
}
