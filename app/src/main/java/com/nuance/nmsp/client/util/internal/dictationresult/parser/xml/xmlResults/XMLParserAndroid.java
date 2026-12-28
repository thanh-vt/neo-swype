package com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults;

import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.XMLParserAndroidOEM;

/* JADX INFO: loaded from: classes.dex */
public class XMLParserAndroid extends XMLParserAndroidOEM {
    public XMLParserAndroid(byte[] bArr) {
        super(bArr);
    }

    @Override // com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.XMLParserAndroidOEM
    protected XMLParserAndroidOEM.ResultsHandler getResultHandler() {
        return new XMLResultsHandler();
    }
}
