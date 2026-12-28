package com.nuance.nmsp.client.sdk.oem;

import com.nuance.nmsp.client.sdk.common.oem.api.NetworkSystem;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

/* JADX INFO: Access modifiers changed from: private */
/* JADX INFO: loaded from: classes.dex */
public class m {
    Socket a;
    NetworkSystem.CloseSocketCallback b;
    InputStream c;
    OutputStream d;
    Object e;
    d f;

    public m(Socket socket, NetworkSystem.CloseSocketCallback closeSocketCallback, Object obj, InputStream inputStream, OutputStream outputStream, d dVar) {
        this.c = null;
        this.d = null;
        this.e = null;
        this.f = null;
        this.a = socket;
        this.b = closeSocketCallback;
        this.e = obj;
        this.c = inputStream;
        this.d = outputStream;
        this.f = dVar;
    }
}
