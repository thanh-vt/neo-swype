package com.nuance.nmsp.client.sdk.oem.socket.ssl;

import com.nuance.nmsp.client.sdk.common.util.Base64;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

/* JADX INFO: loaded from: classes.dex */
public class NmspX509TrustManager implements X509TrustManager {
    private static X509TrustManager b;
    private SSLSettings a;

    public NmspX509TrustManager(SSLSettings sSLSettings) throws GeneralSecurityException {
        this.a = sSLSettings;
        TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trustManagerFactory.init((KeyStore) null);
        b = (X509TrustManager) trustManagerFactory.getTrustManagers()[0];
    }

    @Override // javax.net.ssl.X509TrustManager
    public void checkClientTrusted(X509Certificate[] x509CertificateArr, String str) throws CertificateException {
    }

    @Override // javax.net.ssl.X509TrustManager
    public void checkServerTrusted(X509Certificate[] x509CertificateArr, String str) throws CertificateException {
        X509Certificate x509Certificate = x509CertificateArr[0];
        try {
            b.checkServerTrusted(x509CertificateArr, str);
        } catch (CertificateException e) {
            if (!this.a.enableSelfSignedCert) {
                throw e;
            }
        }
        String name = x509Certificate.getSubjectDN().getName();
        int iIndexOf = name.indexOf("CN=") + 3;
        String strSubstring = name.substring(iIndexOf, name.indexOf(44, iIndexOf));
        if (this.a.certSummary != null && !this.a.certSummary.equals(strSubstring)) {
            throw new CertificateException("certificate summary is not identical");
        }
        String strEncode = Base64.encode(x509Certificate.getEncoded());
        if (this.a.certData != null && !this.a.certData.equals(strEncode)) {
            throw new CertificateException("certificate data is not identical");
        }
    }

    @Override // javax.net.ssl.X509TrustManager
    public X509Certificate[] getAcceptedIssuers() {
        return b.getAcceptedIssuers();
    }
}
