package com.nuance.nmdp.speechkit;

/* JADX INFO: loaded from: classes.dex */
public interface Recognition {

    public interface Result {
        int getScore();

        String getText();
    }

    Result getResult(int i);

    int getResultCount();

    String getSuggestion();
}
