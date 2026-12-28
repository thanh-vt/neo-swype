package com.nuance.nmsp.client.sdk.components.resource.nmas;

import com.nuance.nmsp.client.sdk.components.general.TransactionAlreadyFinishedException;
import com.nuance.nmsp.client.sdk.components.general.TransactionExpiredException;

/* JADX INFO: loaded from: classes.dex */
public interface Command {
    CompletionCause ABORT_KEY_BACK = new CompletionCause("ABORT_BACK");
    CompletionCause ABORT_KEY_END = new CompletionCause("ABORT_END");
    CompletionCause ABORT_NEW = new CompletionCause("ABORT_NEW");
    CompletionCause PREEMPTED = new CompletionCause("PREEMPTED");
    CompletionCause STOPPED_TOO_SOON = new CompletionCause("STOPPED_TOO_SOON");

    public static class CompletionCause {
        private String a;

        private CompletionCause(String str) {
            this.a = str;
        }

        public String toString() {
            return this.a;
        }
    }

    void end() throws TransactionAlreadyFinishedException, TransactionExpiredException;

    boolean isNetworkHealthy();

    void sendEnrollmentAudio(byte[] bArr) throws TransactionAlreadyFinishedException, TransactionExpiredException;

    void sendParam(Parameter parameter) throws TransactionAlreadyFinishedException, TransactionExpiredException;

    void setLog(CompletionCause completionCause);
}
