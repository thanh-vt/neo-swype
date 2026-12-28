package com.nuance.nmsp.client.sdk.components.resource.recognition;

import com.nuance.nmsp.client.sdk.components.general.Parameter;
import com.nuance.nmsp.client.sdk.components.resource.common.Manager;
import com.nuance.nmsp.client.sdk.components.resource.internal.common.ManagerImpl;
import com.nuance.nmsp.client.sdk.components.resource.internal.recognition.RecognitionResourceImpl;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class RecognitionResourceFactory {
    private RecognitionResourceFactory() {
    }

    public static RecognitionResource createRecognitionResource(Manager manager, RecognitionResourceListener recognitionResourceListener, Vector vector, String str) {
        if (manager == null) {
            throw new NullPointerException("manager can not be null!");
        }
        if (recognitionResourceListener == null) {
            throw new NullPointerException("recognitionListener can not be null!");
        }
        if (vector != null) {
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 >= vector.size()) {
                    break;
                }
                Parameter parameter = (Parameter) vector.elementAt(i2);
                if (parameter.getType() == Parameter.Type.APP || parameter.getType() == Parameter.Type.NSS || parameter.getType() == Parameter.Type.SLOG || parameter.getType() == Parameter.Type.NSSLOG || parameter.getType() == Parameter.Type.GWLOG || parameter.getType() == Parameter.Type.SVSP || parameter.getType() == Parameter.Type.SIP || parameter.getType() == Parameter.Type.SDP) {
                    throw new IllegalArgumentException("Parameter type: " + parameter.getType() + " not allowed. ");
                }
                i = i2 + 1;
            }
        }
        return new RecognitionResourceImpl((ManagerImpl) manager, recognitionResourceListener, vector, str);
    }
}
