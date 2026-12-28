package com.nuance.nmsp.client.sdk.components.resource.common;

import com.nuance.nmsp.client.sdk.common.defines.NMSPDefines;
import com.nuance.nmsp.client.sdk.components.general.Parameter;
import com.nuance.nmsp.client.sdk.components.resource.internal.common.ManagerImpl;
import com.nuance.nmsp.client.sdk.oem.MessageSystemOEM;
import com.nuance.nmsp.client.sdk.oem.NetworkSystemOEM;
import com.nuance.nmsp.client.sdk.oem.TimerSystemOEM;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ManagerFactory {
    private ManagerFactory() {
    }

    public static Manager createManager(String str, short s, String str2, byte[] bArr, String str3, NMSPDefines.Codec codec, NMSPDefines.Codec codec2, Vector vector, ManagerListener managerListener) {
        Parameter parameter;
        if (str == null || str.length() == 0) {
            throw new NullPointerException("gatewayIP must be provided!");
        }
        if (s <= 0) {
            throw new IllegalArgumentException("gatewayPort invalid value!");
        }
        if (str2 == null) {
            throw new NullPointerException("Application id can not be null!");
        }
        if (bArr == null) {
            throw new NullPointerException("Application key can not be null!");
        }
        if (str3 == null) {
            throw new NullPointerException("uid can not be null!");
        }
        if (codec == null) {
            throw new NullPointerException("inputCodec can not be null!");
        }
        if (codec2 == null) {
            throw new NullPointerException("outputCodec can not be null!");
        }
        if (managerListener == null) {
            throw new NullPointerException("managerListener can not be null!");
        }
        if (vector != null) {
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 < vector.size()) {
                    parameter = (Parameter) vector.elementAt(i2);
                    if (parameter.getType() == Parameter.Type.SLOG || parameter.getType() == Parameter.Type.NSSLOG || parameter.getType() == Parameter.Type.GWLOG || parameter.getType() == Parameter.Type.SVSP || parameter.getType() == Parameter.Type.NSS || parameter.getType() == Parameter.Type.SIP || parameter.getType() == Parameter.Type.SDP) {
                        break;
                    }
                    i = i2 + 1;
                }
            }
            throw new IllegalArgumentException("Parameter type: " + parameter.getType() + " not allowed. ");
        }
        return new ManagerImpl(str, s, str2, bArr, str3, codec, codec2, vector, managerListener);
    }

    public static void terminate() {
        NetworkSystemOEM.terminate();
        TimerSystemOEM.terminate();
        MessageSystemOEM.terminate();
    }
}
