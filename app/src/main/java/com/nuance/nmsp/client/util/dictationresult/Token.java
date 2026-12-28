package com.nuance.nmsp.client.util.dictationresult;

/* JADX INFO: loaded from: classes.dex */
public interface Token {

    public static class TokenType {
        public static final TokenType VOICE_TOKEN = new TokenType();
        public static final TokenType TEXT_TOKEN = new TokenType();

        private TokenType() {
        }
    }

    double getConfidenceScore();

    TokenType getTokenType();

    boolean hasNoSpaceAfterDirective();

    boolean hasNoSpaceBeforeDirective();

    String toString();
}
