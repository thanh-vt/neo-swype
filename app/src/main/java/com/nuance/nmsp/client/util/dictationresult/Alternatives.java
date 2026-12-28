package com.nuance.nmsp.client.util.dictationresult;

/* JADX INFO: loaded from: classes.dex */
public interface Alternatives {
    Alternative getAlternativeAt(int i);

    int getBeginIndexSelection();

    int getEndIndexSelection();

    int size();
}
