package com.nuance.nmsp.client.sdk.components.resource.nmas;

import com.nuance.nmsp.client.sdk.components.resource.common.Manager;
import com.nuance.nmsp.client.sdk.components.resource.internal.common.ManagerImpl;
import com.nuance.nmsp.client.sdk.components.resource.internal.nmas.NMASResourceImpl;
import com.nuance.nmsp.client.sdk.components.resource.internal.nmas.PDXQueryResult;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class NMASResourceFactory {
    private NMASResourceFactory() {
    }

    public static NMASResource createNMASResource(Manager manager, NMASResourceListener nMASResourceListener, Vector vector, String str) {
        if (manager == null) {
            throw new NullPointerException("manager can not be null!");
        }
        if (nMASResourceListener == null) {
            throw new NullPointerException("nmasListener can not be null!");
        }
        if (vector != null) {
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 >= vector.size()) {
                    break;
                }
                com.nuance.nmsp.client.sdk.components.general.Parameter parameter = (com.nuance.nmsp.client.sdk.components.general.Parameter) vector.elementAt(i2);
                if (parameter.getType() == com.nuance.nmsp.client.sdk.components.general.Parameter.Type.APP || parameter.getType() == com.nuance.nmsp.client.sdk.components.general.Parameter.Type.NSS || parameter.getType() == com.nuance.nmsp.client.sdk.components.general.Parameter.Type.SLOG || parameter.getType() == com.nuance.nmsp.client.sdk.components.general.Parameter.Type.NSSLOG || parameter.getType() == com.nuance.nmsp.client.sdk.components.general.Parameter.Type.GWLOG || parameter.getType() == com.nuance.nmsp.client.sdk.components.general.Parameter.Type.SVSP || parameter.getType() == com.nuance.nmsp.client.sdk.components.general.Parameter.Type.SIP || parameter.getType() == com.nuance.nmsp.client.sdk.components.general.Parameter.Type.SDP) {
                    throw new IllegalArgumentException("Parameter type: " + parameter.getType() + " not allowed. ");
                }
                i = i2 + 1;
            }
        }
        return new NMASResourceImpl((ManagerImpl) manager, nMASResourceListener, vector, str);
    }

    public static QueryResult createQueryResult(byte[] bArr) {
        return new PDXQueryResult(bArr);
    }
}
