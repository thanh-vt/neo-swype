package com.nuance.nmsp.client.util.internal.dictationresult.parser.binary;

import com.nuance.nmsp.client.util.dictationresult.DictationResult;
import com.nuance.nmsp.client.util.internal.dictationresult.DictationResultImpl;
import com.nuance.nmsp.client.util.internal.dictationresult.SentenceImpl;
import com.nuance.nmsp.client.util.internal.dictationresult.TokenImpl;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.ResultParser;
import com.nuance.nmsp.client.util.internal.dictationresult.util.Util;
import java.io.UnsupportedEncodingException;
import java.util.Hashtable;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class DnsBinV1ResultParser implements ResultParser {
    private byte[] a;
    private String b;
    private c c;

    public DnsBinV1ResultParser(byte[] bArr) {
        this.b = "Cp1252";
        this.c = null;
        this.a = bArr;
        this.c = a(bArr);
        this.b = a(this.c);
    }

    private int a(int i, int i2) {
        int i3 = 0;
        int i4 = i;
        while (i4 < this.a.length && i3 < i2) {
            if (this.a[i4] == 0) {
                i3++;
            }
            i4++;
        }
        return i4;
    }

    private int a(int i, int i2, int i3) {
        int iM = i2;
        while (iM < i3) {
            if (l(iM) == i) {
                return iM;
            }
            int i4 = iM + 4;
            iM = i4 + ((int) m(i4)) + 4;
        }
        return -1;
    }

    private b a(int i, int i2, int i3, Vector vector) {
        int i4;
        long jH;
        long jH2;
        int i5;
        b bVar = new b(this);
        int i6 = i + 2;
        String str = (String) vector.elementAt(g(i));
        if (i3 == 4) {
            int i7 = i6 + i3;
            i4 = i7 + i3;
            jH = i(i6);
            jH2 = i(i7);
        } else {
            int i8 = i6 + i3;
            i4 = i8 + i3;
            jH = h(i6);
            jH2 = h(i8);
        }
        double dB = 0.0d;
        if (i2 != -1) {
            dB = b(i2);
            i5 = i2 + 2;
        } else {
            i5 = i2;
        }
        bVar.c = new TokenImpl(str, jH, jH2, dB, true);
        bVar.a = i4;
        bVar.b = i5;
        return bVar;
    }

    private b a(int i, int i2, Vector vector) {
        return a(i, i2, 4, vector);
    }

    private c a(byte[] bArr) {
        c cVar = new c(this);
        int iA = a(2, c(0));
        cVar.e = iA;
        int iB = b(iA + 4, e(iA));
        cVar.d = iB;
        int iA2 = a(iB + 2, j(iB));
        cVar.b = a(3, iA2, bArr.length);
        cVar.c = a(4, iA2, bArr.length);
        cVar.a = a(1, iA2, bArr.length);
        return cVar;
    }

    private String a(int i) {
        int i2 = i + 4;
        String strConstructByteEncodedString = Util.constructByteEncodedString(this.a, i2 + 4, ((int) Util.bytesToUInt(this.a, i2)) - 1, "Cp1252");
        return !b(a(strConstructByteEncodedString)) ? "Cp1252" : strConstructByteEncodedString;
    }

    private String a(c cVar) {
        return cVar.c == -1 ? "Cp1252" : a(cVar.c);
    }

    private static String a(String str) {
        return str == "Windows-1252" ? "Cp1252" : str;
    }

    private Vector a(c cVar, Vector vector) {
        boolean z = cVar.a != -1;
        int i = z ? cVar.a : cVar.e;
        boolean z2 = cVar.b != -1;
        if (z) {
            i = i + 4 + 4;
        }
        int iE = e(i);
        int i2 = i + 4;
        int i3 = cVar.b;
        int i4 = z2 ? i3 + 4 + 4 + 4 + 4 : i3;
        Vector vector2 = new Vector();
        int i5 = i2;
        for (int i6 = 0; i6 < iE; i6++) {
            d dVarD = z ? d(i5, i4, vector) : c(i5, i4, vector);
            vector2.addElement(dVarD.a);
            i5 = dVarD.b;
            i4 = dVarD.c;
        }
        return vector2;
    }

    private static void a(Hashtable hashtable) {
        for (int i = 0; hashtable.remove("CFD" + i) != null; i++) {
        }
        if (hashtable.containsKey("IAL")) {
            hashtable.put("InputAudioLength", hashtable.get("IAL"));
        }
    }

    private static void a(Hashtable hashtable, Vector vector) {
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= vector.size()) {
                return;
            }
            String str = (String) hashtable.get("CFD" + i2);
            if (str != null) {
                try {
                    ((SentenceImpl) vector.elementAt(i2)).setConfidenceScore(Double.parseDouble(str));
                } catch (NumberFormatException e) {
                }
            }
            i = i2 + 1;
        }
    }

    private double b(int i) {
        return Util.bytesToUShort(this.a, i);
    }

    private int b(int i, int i2) {
        int i3 = 0;
        int i4 = i;
        while (i3 < i2) {
            int iF = f(i4);
            int i5 = i4 + 4;
            for (int i6 = 0; i6 < iF; i6++) {
                i5 += 6;
            }
            i3++;
            i4 = i5;
        }
        return i4;
    }

    private b b(int i, int i2, Vector vector) {
        return a(i, i2, 2, vector);
    }

    private static boolean b(String str) {
        try {
            new byte[1][0] = 20;
            return true;
        } catch (UnsupportedEncodingException e) {
            return false;
        }
    }

    private int c(int i) {
        return Util.bytesToUShort(this.a, i);
    }

    private d c(int i, int i2, Vector vector) {
        int iF = f(i);
        SentenceImpl sentenceImpl = new SentenceImpl();
        d dVar = new d(this);
        int i3 = i + 4;
        int i4 = i2;
        for (int i5 = 0; i5 < iF; i5++) {
            b bVarB = b(i3, i4, vector);
            sentenceImpl.appendTokenToSentence(bVarB.c);
            i3 = bVarB.a;
            i4 = bVarB.b;
        }
        dVar.b = i3;
        dVar.c = i4;
        dVar.a = sentenceImpl;
        return dVar;
    }

    private Vector c(int i, int i2) {
        Vector vector = new Vector();
        int i3 = i2;
        for (int i4 = 0; i4 < i; i4++) {
            int iComputeStrLen = Util.computeStrLen(this.a, i3);
            vector.addElement(Util.constructByteEncodedString(this.a, i3, iComputeStrLen, getEncoding()));
            i3 += iComputeStrLen + 1;
        }
        return vector;
    }

    private d d(int i, int i2, Vector vector) {
        int iF = f(i);
        d dVar = new d(this);
        int i3 = i + 4;
        int i4 = i2;
        for (int i5 = 0; i5 < iF; i5++) {
            b bVarA = a(i3, i4, vector);
            dVar.a.appendTokenToSentence(bVarA.c);
            i3 = bVarA.a;
            i4 = bVarA.b;
        }
        dVar.b = i3;
        dVar.c = i4;
        return dVar;
    }

    private Vector d(int i) {
        return c(c(i), i + 2);
    }

    private int e(int i) {
        return Util.bytesToInt(this.a, i);
    }

    private int f(int i) {
        return Util.bytesToInt(this.a, i);
    }

    private int g(int i) {
        return Util.bytesToUShort(this.a, i) - 1;
    }

    private int h(int i) {
        return Util.bytesToUShort(this.a, i);
    }

    private long i(int i) {
        return Util.bytesToUInt(this.a, i);
    }

    private int j(int i) {
        return Util.bytesToUShort(this.a, i);
    }

    private Hashtable k(int i) {
        Hashtable hashtable = new Hashtable();
        Vector vectorC = c(j(i), i + 2);
        for (int i2 = 0; i2 < vectorC.size(); i2++) {
            String str = (String) vectorC.elementAt(i2);
            int iIndexOf = str.indexOf(61);
            if (iIndexOf == -1) {
                throw new IllegalArgumentException("Received an invalid key-value pair: " + ((String) vectorC.elementAt(i2)));
            }
            hashtable.put(str.substring(0, iIndexOf), str.substring(iIndexOf + 1, str.length()));
        }
        return hashtable;
    }

    private long l(int i) {
        return Util.bytesToUInt(this.a, i);
    }

    private long m(int i) {
        return Util.bytesToUInt(this.a, i);
    }

    public String getEncoding() {
        return this.b.equals("Cp1252") ? "Windows-1252" : this.b;
    }

    @Override // com.nuance.nmsp.client.util.internal.dictationresult.parser.ResultParser
    public DictationResult parse() {
        Vector vectorA = a(this.c, d(0));
        Hashtable hashtableK = k(this.c.d);
        a(hashtableK, vectorA);
        a(hashtableK);
        return new DictationResultImpl(vectorA, hashtableK);
    }
}
