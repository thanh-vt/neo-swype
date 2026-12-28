package com.nuance.nmsp.client.util.internal.dictationresult.parser.xml;

import com.nuance.nmsp.client.util.dictationresult.DictationResult;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.ResultParser;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.nlsmlResults.NLSMLParserAndroid;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLParserAndroid;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class XmlResultParser implements ResultParser {
    private byte[] a;

    public XmlResultParser(byte[] bArr) {
        this.a = bArr;
    }

    @Override // com.nuance.nmsp.client.util.internal.dictationresult.parser.ResultParser
    public DictationResult parse() {
        try {
            XMLParserAndroid xMLParserAndroid = new XMLParserAndroid(this.a);
            xMLParserAndroid.parse();
            if (xMLParserAndroid.resultIsValid()) {
                return xMLParserAndroid.getDictationResult();
            }
            NLSMLParserAndroid nLSMLParserAndroid = new NLSMLParserAndroid(this.a);
            nLSMLParserAndroid.parse();
            if (nLSMLParserAndroid.resultIsValid()) {
                return nLSMLParserAndroid.getDictationResult();
            }
            throw new IllegalArgumentException("Could not parse XML neither NLSML dictation results. Error from XML Parser: " + xMLParserAndroid.getErrorMsg() + ". Error from NLSML Parser: " + nLSMLParserAndroid.getErrorMsg());
        } catch (IOException e) {
            throw new IllegalArgumentException("Received IOException while parsing XML/NLSML.", e);
        }
    }
}
