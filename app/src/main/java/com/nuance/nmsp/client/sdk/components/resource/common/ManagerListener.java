package com.nuance.nmsp.client.sdk.components.resource.common;

/* JADX INFO: loaded from: classes.dex */
public interface ManagerListener {
    void connected(String str, Resource resource);

    void connectionFailed(Resource resource);

    void disconnected(Resource resource);
}
