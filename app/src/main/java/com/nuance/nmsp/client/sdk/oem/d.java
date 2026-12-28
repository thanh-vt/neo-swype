package com.nuance.nmsp.client.sdk.oem;

import com.nuance.nmsp.client.sdk.common.oem.api.NetworkSystem;
import com.nuance.nmsp.client.sdk.oem.socket.ssl.NmspSSLSocketFactory;
import com.nuance.nmsp.client.sdk.oem.socket.ssl.SSLSettings;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Vector;
import javax.net.ssl.SSLSocket;

/* JADX INFO: Access modifiers changed from: private */
/* JADX INFO: loaded from: classes.dex */
public class d extends Thread {
    final /* synthetic */ NetworkSystemOEM a;
    private String b;
    private int c;
    private NetworkSystem.OpenSocketCallback d;
    private NetworkSystem.CloseSocketCallback e;
    private Object f;
    private NetworkSystem.NetworkStatus g;
    private boolean h;
    private Vector i;
    private SSLSettings j;
    private boolean k;

    public d(NetworkSystemOEM networkSystemOEM, String str, int i, NetworkSystem.OpenSocketCallback openSocketCallback, NetworkSystem.CloseSocketCallback closeSocketCallback, Object obj) {
        this.a = networkSystemOEM;
        this.b = null;
        this.d = null;
        this.e = null;
        this.f = null;
        this.g = NetworkSystem.NetworkStatus.NETWORK_OK;
        this.h = false;
        this.i = null;
        this.j = null;
        this.k = false;
        this.b = str;
        this.c = i;
        this.d = openSocketCallback;
        this.e = closeSocketCallback;
        this.f = obj;
        this.i = new Vector();
    }

    public d(NetworkSystemOEM networkSystemOEM, String str, int i, SSLSettings sSLSettings, NetworkSystem.OpenSocketCallback openSocketCallback, NetworkSystem.CloseSocketCallback closeSocketCallback, Object obj) {
        this.a = networkSystemOEM;
        this.b = null;
        this.d = null;
        this.e = null;
        this.f = null;
        this.g = NetworkSystem.NetworkStatus.NETWORK_OK;
        this.h = false;
        this.i = null;
        this.j = null;
        this.k = false;
        this.b = str;
        this.c = i;
        this.d = openSocketCallback;
        this.e = closeSocketCallback;
        this.f = obj;
        this.i = new Vector();
        this.k = true;
        this.j = sSLSettings;
    }

    public final NetworkSystem.NetworkStatus a(f fVar) {
        if (this.h) {
            return NetworkSystem.NetworkStatus.NETWORK_ERROR;
        }
        NetworkSystem.NetworkStatus networkStatus = NetworkSystem.NetworkStatus.NETWORK_OK;
        synchronized (this.a.f) {
            if (this.i == null) {
                networkStatus = NetworkSystem.NetworkStatus.NETWORK_ERROR;
            } else {
                this.i.addElement(fVar);
            }
            this.a.f.notify();
        }
        return networkStatus;
    }

    public final void a() {
        synchronized (this.a.f) {
            this.h = true;
            this.i.removeAllElements();
            this.i = null;
            this.a.f.notify();
        }
    }

    public final void b() {
        synchronized (this.a.f) {
            if (this.i != null) {
                this.i.removeAllElements();
            }
        }
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public final void run() {
        f fVar;
        try {
            Socket socketCreateSocket = this.k ? NmspSSLSocketFactory.createSocket(this.b, this.c, this.j) : new Socket(this.b, this.c);
            if (!socketCreateSocket.isConnected()) {
                this.a.a(new Object[]{NetworkSystemOEM.b, this.d, NetworkSystem.NetworkStatus.NETWORK_ERROR, null, this.f});
                return;
            }
            try {
                if (this.k) {
                    ((SSLSocket) socketCreateSocket).setUseClientMode(true);
                }
                socketCreateSocket.setTcpNoDelay(true);
                socketCreateSocket.setKeepAlive(true);
                socketCreateSocket.setSoLinger(true, 40);
            } catch (Exception e) {
            }
            try {
                InputStream inputStream = socketCreateSocket.getInputStream();
                m mVar = new m(socketCreateSocket, this.e, this.f, inputStream, socketCreateSocket.getOutputStream(), this);
                this.a.a(new Object[]{NetworkSystemOEM.b, this.d, NetworkSystem.NetworkStatus.NETWORK_OK, mVar, this.f});
                while (!this.h) {
                    try {
                        synchronized (this.a.f) {
                            while (!this.h && this.i != null && this.i.isEmpty()) {
                                try {
                                    try {
                                        this.a.f.wait();
                                    } catch (Exception e2) {
                                    }
                                } catch (Throwable th) {
                                    throw th;
                                }
                            }
                            if (this.h || this.i == null) {
                                return;
                            }
                            fVar = (f) this.i.elementAt(0);
                            this.i.removeElementAt(0);
                            return;
                        }
                        int i = 0;
                        while (i < fVar.c) {
                            try {
                                int i2 = inputStream.read(fVar.a, fVar.b + i, fVar.c - i);
                                if (i2 < 0) {
                                    if (!this.h) {
                                        this.g = NetworkSystem.NetworkStatus.NETWORK_ERROR;
                                        break;
                                    }
                                    break;
                                }
                                i += i2;
                            } catch (IOException e3) {
                                this.g = NetworkSystem.NetworkStatus.NETWORK_ERROR;
                            }
                        }
                        if (this.g == NetworkSystem.NetworkStatus.NETWORK_OK) {
                            this.a.a(new Object[]{NetworkSystemOEM.d, fVar.d, NetworkSystem.NetworkStatus.NETWORK_OK, mVar, fVar.a, new Integer(fVar.b), new Integer(fVar.c), new Integer(fVar.c), fVar.e});
                        } else {
                            this.a.a(new Object[]{NetworkSystemOEM.d, fVar.d, NetworkSystem.NetworkStatus.NETWORK_ERROR, mVar, fVar.a, new Integer(fVar.b), new Integer(fVar.c), new Integer(0), fVar.e});
                            this.a.closeSocket(mVar);
                        }
                    } catch (Exception e4) {
                        return;
                    }
                }
            } catch (IOException e5) {
                try {
                    socketCreateSocket.close();
                } catch (IOException e6) {
                }
                this.a.a(new Object[]{NetworkSystemOEM.b, this.d, NetworkSystem.NetworkStatus.NETWORK_ERROR, null, this.f});
            }
        } catch (IOException e7) {
            this.a.a(new Object[]{NetworkSystemOEM.b, this.d, NetworkSystem.NetworkStatus.NETWORK_ERROR, null, this.f});
        } catch (SecurityException e8) {
            this.a.a(new Object[]{NetworkSystemOEM.b, this.d, NetworkSystem.NetworkStatus.NETWORK_ERROR, null, this.f});
        } catch (UnknownHostException e9) {
            this.a.a(new Object[]{NetworkSystemOEM.b, this.d, NetworkSystem.NetworkStatus.NETWORK_ERROR, null, this.f});
        }
    }
}
