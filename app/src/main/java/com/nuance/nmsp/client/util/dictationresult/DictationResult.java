package com.nuance.nmsp.client.util.dictationresult;

import java.util.Hashtable;

/* JADX INFO: loaded from: classes.dex */
public interface DictationResult {
    Hashtable getExtraInformation();

    Sentence sentenceAt(int i);

    int size();

    String toString();
}
