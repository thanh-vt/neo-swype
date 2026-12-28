package com.nuance.nmsp.client.util.internal.dictationresult;

import com.nuance.nmsp.client.util.dictationresult.Alternative;
import com.nuance.nmsp.client.util.dictationresult.Alternatives;
import com.nuance.nmsp.client.util.dictationresult.Sentence;
import com.nuance.nmsp.client.util.dictationresult.Token;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.connect.ConnectManager;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class SentenceImpl implements Sentence {
    private Vector a = new Vector();
    private DictationResultImpl b = null;
    private double c = 0.0d;
    private boolean d = false;

    private int a(long j) {
        for (int i = 0; i < this.a.size(); i++) {
            TokenImpl tokenImplC = c(i);
            if (tokenImplC.getStartTime() >= j && !tokenImplC.isWhiteSpace()) {
                return i;
            }
        }
        return -1;
    }

    private static int a(String str, String str2) {
        int iMin = Math.min(str.length(), str2.length());
        for (int i = 0; i < iMin; i++) {
            if (str.charAt(i) != str2.charAt(i)) {
                return i;
            }
        }
        return iMin;
    }

    private static int a(String str, String str2, int i) {
        int length = str2.length();
        int iMin = Math.min(length - i, str.length() - i);
        for (int i2 = 0; i2 < iMin; i2++) {
            if (str.charAt((str.length() - 1) - i2) != str2.charAt((length - 1) - i2)) {
                return length - i2;
            }
        }
        return length - iMin;
    }

    private static TokenImpl a(TokenImpl tokenImpl, TokenImpl tokenImpl2) {
        return new TokenImpl(tokenImpl.getWord() + tokenImpl2.getWord(), tokenImpl.getStartTime(), tokenImpl.getStartTime(), Double.MAX_VALUE, tokenImpl.getTokenType() == Token.TokenType.TEXT_TOKEN || tokenImpl2.getTokenType() == Token.TokenType.TEXT_TOKEN ? Token.TokenType.TEXT_TOKEN : Token.TokenType.VOICE_TOKEN, false);
    }

    private Vector a(int i) {
        Vector vector = new Vector();
        Vector vectorB = b(i > 0 ? i - 1 : i, i < toString().length() ? i + 1 : i);
        for (int i2 = 0; i2 < vectorB.size(); i2++) {
            TokenImpl tokenImpl = (TokenImpl) vectorB.elementAt(i2);
            if (tokenImpl.isOriginalData()) {
                vector.addElement(tokenImpl);
            }
        }
        return vector;
    }

    private Vector a(int i, int i2) {
        Vector vector = new Vector();
        Vector vectorB = b(i, i2);
        for (int i3 = 0; i3 < vectorB.size(); i3++) {
            TokenImpl tokenImpl = (TokenImpl) vectorB.elementAt(i3);
            if (tokenImpl.isOriginalData()) {
                vector.addElement(tokenImpl);
            }
        }
        return vector;
    }

    private void a(int i, SentenceImpl sentenceImpl) {
        int i2;
        TokenImpl tokenImplC;
        if (i != this.a.size() && !c(i).isWhiteSpace()) {
            b(i);
        }
        for (int size = sentenceImpl.a.size() - 1; size >= 0; size--) {
            this.a.insertElementAt(sentenceImpl.a.elementAt(size), i);
        }
        if (i > 0) {
            int i3 = i - 1;
            TokenImpl tokenImplC2 = c(i3);
            if (tokenImplC2.isWhiteSpace()) {
                int i4 = i3 - 1;
                if (i4 >= 0) {
                    i2 = i4;
                    tokenImplC = c(i4);
                } else {
                    i2 = i4;
                    tokenImplC = tokenImplC2;
                }
            } else {
                i2 = i3;
                i3 = -1;
                tokenImplC2 = null;
                tokenImplC = tokenImplC2;
            }
            TokenImpl tokenImplC3 = sentenceImpl.c(0);
            if (tokenImplC.hasNoSpaceAfterDirective() || tokenImplC3.hasNoSpaceBeforeDirective()) {
                TokenImpl tokenImplA = a(tokenImplC, tokenImplC3);
                if (tokenImplA == null) {
                    return;
                }
                if (tokenImplC2 != null) {
                    this.a.removeElementAt(i3);
                }
                this.a.removeElementAt(i2);
                this.a.removeElementAt(i2);
                this.a.insertElementAt(tokenImplA, i2);
                return;
            }
        }
        if (i <= 0 || c(i).isWhiteSpace() || c(i - 1).isWhiteSpace()) {
            return;
        }
        b(i);
    }

    private void a(SentenceImpl sentenceImpl) {
        for (int i = 0; i < this.a.size(); i++) {
            sentenceImpl.a.addElement(c(i).copy());
        }
    }

    private void a(String str) {
        int i = 0;
        String string = toString();
        int iA = a(str, string);
        int iA2 = a(str, string, iA);
        int i2 = 0;
        while (i < this.a.size()) {
            int length = c(i).toString().length() + i2;
            boolean zA = a(iA, iA2, i2, length);
            boolean zB = b(iA, iA2, i2, length);
            boolean zC = c(iA, iA2, i2, length);
            boolean zD = d(iA, iA2, i2, length);
            if (zA || zB || zC || zD) {
                this.a.removeElementAt(i);
                i--;
            }
            i++;
            i2 = length;
        }
    }

    private void a(Vector vector, int i) {
        b(vector, i);
        d(vector, i);
        if (vector.size() == 0) {
            this.a.removeElementAt(i);
            return;
        }
        for (int size = vector.size() - 1; size >= 0; size--) {
            this.a.insertElementAt(vector.elementAt(size), i);
        }
    }

    private static void a(Vector vector, int i, Vector vector2) {
        for (int size = vector2.size() - 1; size >= 0; size--) {
            TokenImpl tokenImpl = (TokenImpl) vector2.elementAt(size);
            if (!tokenImpl.isWhiteSpace() && tokenImpl.toString().equals(vector.elementAt(i).toString()) && a(vector, vector2, i, size)) {
                while (size + 1 < vector2.size() && ((TokenImpl) vector2.elementAt(size + 1)).isWhiteSpace()) {
                    vector2.removeElementAt(size + 1);
                }
                for (int i2 = 0; i2 <= size; i2++) {
                    vector2.removeElementAt(0);
                }
                return;
            }
        }
    }

    private static boolean a(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    private static boolean a(int i, int i2, int i3, int i4) {
        return i3 <= i && i3 < i2 && i4 > i && i4 >= i2;
    }

    private static boolean a(Vector vector, Vector vector2, int i, int i2) {
        int i3 = i2;
        int i4 = i;
        while (i4 >= 0 && i3 >= 0) {
            TokenImpl tokenImpl = (TokenImpl) vector.elementAt(i4);
            TokenImpl tokenImpl2 = (TokenImpl) vector2.elementAt(i3);
            if (tokenImpl.isWhiteSpace()) {
                i4--;
            } else if (tokenImpl2.isWhiteSpace()) {
                i3--;
            } else {
                if (!tokenImpl.toString().equals(tokenImpl2.toString())) {
                    return false;
                }
                if (i3 == 0) {
                    return true;
                }
                i3--;
                i4--;
            }
        }
        return false;
    }

    private Vector b(int i, int i2) {
        Vector vector = new Vector();
        int length = toString().length();
        int i3 = -1;
        int i4 = -1;
        int length2 = 0;
        for (int i5 = 0; i5 < this.a.size(); i5++) {
            if (i == length2 && i2 == length2) {
                return vector;
            }
            length2 += c(i5).getWord().length();
            if (i4 == -1 && i < length2) {
                i4 = i5;
            }
            if (i4 != -1 && i3 == -1 && i2 <= length2) {
                i3 = i5;
            }
        }
        int size = (i3 == -1 && i2 == length) ? this.a.size() - 1 : i3;
        if (i4 != -1 && size != -1) {
            for (int i6 = i4; i6 <= size; i6++) {
                vector.addElement(c(i6));
            }
        }
        return vector;
    }

    private void b(int i) {
        long endTime;
        if (this.a.size() == 0) {
            endTime = 0;
        } else {
            endTime = i == this.a.size() ? c(i - 1).getEndTime() : c(i).getStartTime();
        }
        this.a.insertElementAt(new TokenImpl(XMLResultsHandler.SEP_SPACE, endTime, endTime, 0.0d, false), i);
    }

    private void b(String str) {
        long j;
        long j2;
        String string = toString();
        int length = string.length();
        int iA = a(str, string);
        int length2 = str.length() - (length - a(str, string, iA));
        if (iA >= str.length() || length2 > str.length() || length2 <= iA) {
            return;
        }
        String strSubstring = str.substring(iA, length2);
        int length3 = 0;
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= this.a.size() + 1) {
                return;
            }
            if (length3 >= iA) {
                long endTime = i2 != 0 ? c(i2 - 1).getEndTime() : 0L;
                Vector vectorC = c(strSubstring);
                int i3 = 0;
                long j3 = 0;
                long j4 = endTime;
                while (i3 < vectorC.size()) {
                    TokenImpl tokenImpl = new TokenImpl((String) vectorC.elementAt(i3), j4, j4, Double.MAX_VALUE, Token.TokenType.TEXT_TOKEN, false);
                    if (tokenImpl.isWhiteSpace()) {
                        j = j4;
                        j2 = j3;
                    } else {
                        long j5 = j4 + 1;
                        tokenImpl.setEndTime(j5);
                        j = j5;
                        j2 = 1 + j3;
                    }
                    this.a.insertElementAt(tokenImpl, i2 + i3);
                    i3++;
                    j3 = j2;
                    j4 = j;
                }
                a(j3, i2 + i3);
                this.b.a(this, endTime, j3);
                return;
            }
            length3 += c(i2).toString().length();
            i = i2 + 1;
        }
    }

    private void b(Vector vector, int i) {
        int iC = c(this.a, i);
        if (iC == -1) {
            return;
        }
        a(this.a, iC, vector);
    }

    private static void b(Vector vector, int i, Vector vector2) {
        for (int i2 = 0; i2 < vector2.size(); i2++) {
            TokenImpl tokenImpl = (TokenImpl) vector2.elementAt(i2);
            if (!tokenImpl.isWhiteSpace() && tokenImpl.toString().equals(vector.elementAt(i).toString()) && b(vector, vector2, i, i2)) {
                int size = vector2.size() - i2;
                for (int i3 = 0; i3 < size; i3++) {
                    vector2.removeElementAt(i2);
                }
                for (int i4 = i2 - 1; i4 >= 0 && ((TokenImpl) vector2.elementAt(i4)).isWhiteSpace(); i4--) {
                    vector2.removeElementAt(i4);
                }
                return;
            }
        }
    }

    private static boolean b(int i, int i2, int i3, int i4) {
        return i3 >= i && i3 < i2 && i4 > i && i4 <= i2;
    }

    private static boolean b(Vector vector, Vector vector2, int i, int i2) {
        int i3 = i2;
        int i4 = i;
        while (i4 < vector.size() && i3 < vector2.size()) {
            TokenImpl tokenImpl = (TokenImpl) vector.elementAt(i4);
            TokenImpl tokenImpl2 = (TokenImpl) vector2.elementAt(i3);
            if (tokenImpl.isWhiteSpace()) {
                i4++;
            } else if (tokenImpl2.isWhiteSpace()) {
                i3++;
            } else {
                if (!tokenImpl.toString().equals(tokenImpl2.toString())) {
                    return false;
                }
                if (i3 == vector2.size() - 1) {
                    return true;
                }
                i3++;
                i4++;
            }
        }
        return false;
    }

    private static int c(Vector vector, int i) {
        for (int i2 = i - 1; i2 >= 0; i2--) {
            if (!((TokenImpl) vector.elementAt(i2)).isWhiteSpace()) {
                return i2;
            }
        }
        return -1;
    }

    private TokenImpl c(int i) {
        return (TokenImpl) this.a.elementAt(i);
    }

    /* JADX WARN: Code duplicated, block: B:10:0x0022 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:11:0x0024  */
    /* JADX WARN: Code duplicated, block: B:14:0x003a  */
    private Vector c(String str) {
        Vector vector = new Vector();
        int i = 0;
        boolean z = true;
        for (int i2 = 0; i2 < str.length(); i2++) {
            boolean zA = a(str.charAt(i2));
            if (zA) {
                if (!z) {
                    if (i2 > i) {
                        vector.addElement(str.substring(i, i2));
                        z = zA;
                        i = i2;
                    } else {
                        z = zA;
                    }
                }
            } else if (z) {
                if (i2 > i) {
                    vector.addElement(str.substring(i, i2));
                    z = zA;
                    i = i2;
                } else {
                    z = zA;
                }
            }
        }
        vector.addElement(str.substring(i, str.length()));
        return vector;
    }

    private void c(long j, long j2) {
        int iA = a(j);
        if (iA == -1) {
            return;
        }
        a(j2, iA);
    }

    private static boolean c(int i, int i2, int i3, int i4) {
        return i3 <= i && i4 > i && i3 < i2 && i4 <= i2;
    }

    private Vector d(long j, long j2) {
        Vector vector = new Vector();
        for (int i = 0; i < this.a.size(); i++) {
            TokenImpl tokenImplC = c(i);
            long startTime = tokenImplC.getStartTime();
            long endTime = tokenImplC.getEndTime();
            if (startTime >= j2 || endTime <= j) {
                if (startTime > j2) {
                    break;
                }
            } else {
                vector.addElement(tokenImplC);
            }
        }
        if (vector.size() > 0 && ((TokenImpl) vector.firstElement()).isWhiteSpace()) {
            vector.removeElementAt(0);
        }
        if (vector.size() > 0 && ((TokenImpl) vector.lastElement()).isWhiteSpace()) {
            vector.removeElementAt(vector.size() - 1);
        }
        return vector;
    }

    private void d(Vector vector, int i) {
        int iE = e(this.a, i);
        if (iE == -1) {
            return;
        }
        b(this.a, iE, vector);
    }

    private static boolean d(int i, int i2, int i3, int i4) {
        return i3 >= i && i4 > i && i3 < i2 && i4 >= i2;
    }

    private static int e(Vector vector, int i) {
        for (int i2 = i; i2 < vector.size(); i2++) {
            if (!((TokenImpl) vector.elementAt(i2)).isWhiteSpace()) {
                return i2;
            }
        }
        return -1;
    }

    private void e() {
        int i;
        int i2 = 0;
        while (true) {
            int i3 = i2;
            if (i3 >= this.a.size()) {
                return;
            }
            TokenImpl tokenImpl = (TokenImpl) this.a.elementAt(i3);
            if (tokenImpl.isWhiteSpace()) {
                int i4 = i3 + 1;
                while (i4 < this.a.size() && ((TokenImpl) this.a.elementAt(i4)).isWhiteSpace()) {
                    tokenImpl.append(((TokenImpl) this.a.elementAt(i4)).toString());
                    this.a.removeElementAt(i4);
                }
                i = i4;
            } else {
                i = i3;
            }
            i2 = i + 1;
        }
    }

    private void f() {
        if (this.a.size() < 2) {
            return;
        }
        int i = 0;
        TokenImpl tokenImplA = null;
        while (i < this.a.size()) {
            TokenImpl tokenImplC = c(i);
            if (tokenImplC.getWord().length() == 0) {
                this.a.removeElementAt(i);
                i--;
            } else if (tokenImplC.isWhiteSpace()) {
                tokenImplA = null;
            } else if (tokenImplC.hasNoSpaceBeforeDirective()) {
                tokenImplA = tokenImplC;
            } else if (tokenImplA != null && tokenImplA.hasNoSpaceAfterDirective()) {
                tokenImplA = tokenImplC;
            } else if (tokenImplA == null) {
                tokenImplA = tokenImplC;
            } else {
                tokenImplA = a(tokenImplA, tokenImplC);
                this.a.removeElementAt(i - 1);
                this.a.removeElementAt(i - 1);
                this.a.insertElementAt(tokenImplA, i - 1);
                i--;
            }
            i++;
        }
    }

    private void g() {
        int i = 0;
        boolean z = false;
        while (i < this.a.size()) {
            if (!c(i).isWhiteSpace()) {
                z = false;
            } else if (z) {
                this.a.removeElementAt(i);
                i--;
            } else {
                z = true;
            }
            i++;
        }
    }

    private void h() {
        this.b.b(this);
    }

    private void i() {
        b(this.a.size());
    }

    final Sentence a() {
        SentenceImpl sentenceImpl = new SentenceImpl();
        sentenceImpl.b = this.b;
        sentenceImpl.c = this.c;
        a(sentenceImpl);
        return sentenceImpl;
    }

    final void a(long j, int i) {
        for (int i2 = i; i2 < this.a.size(); i2++) {
            TokenImpl tokenImplC = c(i2);
            tokenImplC.setStartTime(tokenImplC.getStartTime() + j);
            tokenImplC.setEndTime(tokenImplC.getEndTime() + j);
        }
    }

    final void a(long j, long j2) {
        for (int i = 0; i < this.a.size(); i++) {
            TokenImpl tokenImplC = c(i);
            long endTime = tokenImplC.getEndTime();
            if (endTime >= j) {
                tokenImplC.setEndTime(endTime + j2);
                a(j2, i + 1);
                return;
            }
        }
    }

    final void a(DictationResultImpl dictationResultImpl) {
        this.b = dictationResultImpl;
    }

    final void a(SentenceImpl sentenceImpl, long j, long j2, long j3) {
        if (sentenceImpl != null && this.b == sentenceImpl.b) {
            throw new IllegalArgumentException("Insertion NOT supported on the same DictationResult instance");
        }
        if (j < 0 || j2 < 0) {
            throw new IllegalArgumentException("Timings cannot be negative");
        }
        if (j > j2) {
            throw new IllegalArgumentException("The timings are corrupted, the timingEnd is greater than the timingBegin");
        }
        if (this.a.size() == 0) {
            if (sentenceImpl != null) {
                this.a = sentenceImpl.a;
                return;
            }
            return;
        }
        e();
        Vector vectorD = d(j, j2);
        if (vectorD.size() != 0) {
            for (int i = 0; i < vectorD.size(); i++) {
                this.a.removeElement(vectorD.elementAt(i));
            }
        }
        g();
        c(j, j3);
        int iA = a(j);
        if (iA == -1) {
            iA = this.a.size();
        }
        if (sentenceImpl != null && sentenceImpl.a.size() != 0) {
            sentenceImpl.a(j, 0);
            a(iA, sentenceImpl);
        }
        e();
    }

    public void appendTokenToSentence(TokenImpl tokenImpl) {
        if (this.a.size() != 0 && !((TokenImpl) this.a.lastElement()).hasNoSpaceAfterDirective() && !tokenImpl.hasNoSpaceBeforeDirective()) {
            i();
        }
        this.a.addElement(tokenImpl);
    }

    final AlternativeImpl b(long j, long j2) {
        return new AlternativeImpl(d(j, j2));
    }

    final boolean b() {
        return this.d;
    }

    final void c() {
        this.d = true;
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public void chooseAlternative(Alternative alternative) {
        this.b.a(this);
        AlternativeImpl alternativeImpl = (AlternativeImpl) alternative;
        Vector parentTokens = alternativeImpl.getParentTokens();
        if (parentTokens.isEmpty()) {
            throw new IllegalArgumentException("Received an alternative with no words. This cannot happen. Please file a bug along with this error message and the binary you provided to the DictationResultFactory.");
        }
        int iIndexOf = this.a.indexOf(parentTokens.elementAt(0));
        int iIndexOf2 = this.a.indexOf(parentTokens.elementAt(parentTokens.size() - 1));
        if (iIndexOf == -1 || iIndexOf2 == -1) {
            throw new IllegalArgumentException("The provided alternative was not generated from this sentence.");
        }
        while (iIndexOf2 >= iIndexOf) {
            this.a.removeElementAt(iIndexOf2);
            iIndexOf2--;
        }
        a(alternativeImpl.getTokens(), iIndexOf);
    }

    final void d() {
        int iIndexOf;
        int iIndexOf2;
        String property = System.getProperty("line.separator");
        if (property == null) {
            property = "\n";
        }
        for (int i = 0; i < this.a.size(); i++) {
            TokenImpl tokenImplC = c(i);
            StringBuffer stringBuffer = new StringBuffer(tokenImplC.getWord());
            int i2 = 0;
            while (i2 < stringBuffer.length() && (iIndexOf2 = stringBuffer.toString().indexOf("\r\n", i2)) != -1) {
                stringBuffer.deleteCharAt(iIndexOf2);
                stringBuffer.deleteCharAt(iIndexOf2);
                stringBuffer.insert(iIndexOf2, '\n');
                i2 = iIndexOf2 + 1;
            }
            int length = 0;
            while (length < stringBuffer.length() && (iIndexOf = stringBuffer.toString().indexOf("\n", length)) != -1) {
                stringBuffer.deleteCharAt(iIndexOf);
                stringBuffer.insert(iIndexOf, property);
                length = iIndexOf + property.length();
            }
            tokenImplC.setWord(stringBuffer.toString());
        }
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public Alternatives getAlternatives(int i, int i2) {
        int length = toString().length();
        if (i < 0 || i2 > length) {
            throw new IndexOutOfBoundsException();
        }
        if (i2 < i) {
            throw new IllegalArgumentException("Cursor position end is less than begin");
        }
        Vector vectorA = i == i2 ? a(i) : a(i, i2);
        if (vectorA.isEmpty()) {
            return new AlternativesImpl(i, i2, new Vector());
        }
        Vector vectorA2 = this.b.a(this, vectorA);
        int i3 = 0;
        int i4 = 0;
        int length2 = 0;
        for (int i5 = 0; i5 < this.a.size(); i5++) {
            TokenImpl tokenImplC = c(i5);
            if (tokenImplC == vectorA.firstElement()) {
                i4 = length2;
            }
            length2 += tokenImplC.toString().length();
            if (tokenImplC == vectorA.lastElement()) {
                i3 = length2;
            }
        }
        return new AlternativesImpl(i4, i3, vectorA2);
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public double getConfidenceScore() {
        return this.c;
    }

    public void setConfidenceScore(double d) {
        this.c = d;
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public int size() {
        int size = this.a.size();
        if (size == 0) {
            return 0;
        }
        int i = 0;
        for (int i2 = 0; i2 < size; i2++) {
            if (!c(i2).isWhiteSpace()) {
                i++;
            }
        }
        return i;
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public String toString() {
        if (this.a.size() == 0) {
            return ConnectManager.EMPTY;
        }
        StringBuffer stringBuffer = new StringBuffer();
        for (int i = 0; i < this.a.size(); i++) {
            stringBuffer.append(c(i).toString());
        }
        return stringBuffer.toString();
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public Token tokenAt(int i) {
        int i2 = -1;
        int i3 = -1;
        while (i2 != i) {
            i3++;
            if (i3 > this.a.size()) {
                return null;
            }
            if (!c(i3).isWhiteSpace()) {
                i2++;
            }
        }
        TokenImpl tokenImplC = c(i3);
        tokenImplC.setLeadingSpaces((i3 + 1 >= this.a.size() || !c(i3 + 1).isWhiteSpace()) ? 0 : c(i3 + 1).toString().length());
        tokenImplC.setTrailingSpaces((i3 == 0 || !c(i3 - 1).isWhiteSpace()) ? 0 : c(i3 - 1).toString().length());
        return tokenImplC;
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public Token tokenAtCursorPosition(int i) {
        if (this.a.size() <= 0) {
            return null;
        }
        if (i == 0) {
            return tokenAt(0);
        }
        String strSubstring = toString().substring(0, i + 1);
        boolean z = strSubstring.charAt(0) != ' ';
        int i2 = 0;
        for (int i3 = 0; i3 < strSubstring.length(); i3++) {
            if ((strSubstring.charAt(i3) != ' ' || z) && (strSubstring.charAt(i3) == ' ' || !z)) {
                if (z) {
                    i2++;
                    z = false;
                } else if (!z) {
                    i2++;
                    z = true;
                }
            }
        }
        return c(i2);
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public void updateSentence(Sentence sentence, int i) {
        updateSentence(sentence, i, i);
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public void updateSentence(Sentence sentence, int i, int i2) {
        long startTime;
        long endTime;
        if (sentence == null) {
            throw new IllegalArgumentException("The new sentence in updateSentence is null");
        }
        int length = toString().length();
        if (i < 0 || i > length || i2 < 0 || i2 > length) {
            throw new IndexOutOfBoundsException("The provided cursor position is not within the sentence boundaries.");
        }
        if (i > i2) {
            throw new IllegalArgumentException("The provided begin cursor selection is greater than the end cursor selection.");
        }
        SentenceImpl sentenceImpl = (SentenceImpl) sentence;
        h();
        sentenceImpl.h();
        if (sentence.toString().length() == 0) {
            return;
        }
        Vector vectorB = b(i, i2);
        if (vectorB.size() != 0) {
            TokenImpl tokenImpl = (TokenImpl) vectorB.firstElement();
            TokenImpl tokenImpl2 = (TokenImpl) vectorB.lastElement();
            startTime = tokenImpl.getStartTime();
            endTime = tokenImpl2.getEndTime();
        } else if (i == 0) {
            if (this.a.size() == 0) {
                startTime = 0;
                endTime = 0;
            } else {
                startTime = ((TokenImpl) b(0, 1).elementAt(0)).getStartTime();
                endTime = startTime;
            }
        } else if (i == length) {
            startTime = ((TokenImpl) b(length - 1, length).elementAt(0)).getEndTime();
            endTime = startTime;
        } else {
            Vector vectorB2 = b(i - 1, i + 1);
            TokenImpl tokenImpl3 = (TokenImpl) vectorB2.firstElement();
            TokenImpl tokenImpl4 = (TokenImpl) vectorB2.lastElement();
            if (tokenImpl3 == tokenImpl4) {
                startTime = tokenImpl3.getStartTime();
                endTime = tokenImpl3.getEndTime();
            } else {
                startTime = tokenImpl4.getStartTime();
                endTime = startTime;
            }
        }
        long endTime2 = ((TokenImpl) sentenceImpl.a.lastElement()).getEndTime() - ((TokenImpl) sentenceImpl.a.firstElement()).getStartTime();
        this.b.a(sentenceImpl.b, startTime, endTime, endTime2 - (endTime - startTime));
    }

    @Override // com.nuance.nmsp.client.util.dictationresult.Sentence
    public void updateSentence(String str, int i) {
        if (str == null) {
            throw new IllegalArgumentException("The new sentence in updateSentence is null");
        }
        if (i < 0 || i > str.length()) {
            throw new IndexOutOfBoundsException("The provided cursor position is not within the new sentence boundaries.");
        }
        if (toString().equals(str)) {
            return;
        }
        this.b.a(this);
        a(str);
        b(str);
        f();
        e();
        if (this.a.size() == 0) {
            this.b.c(this);
        }
        this.c = Double.MAX_VALUE;
    }
}
