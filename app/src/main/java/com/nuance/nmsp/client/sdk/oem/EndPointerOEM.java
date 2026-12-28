package com.nuance.nmsp.client.sdk.oem;

import com.nuance.nmsp.client.sdk.common.defines.NMSPDefines;
import com.nuance.nmsp.client.sdk.components.general.Parameter;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class EndPointerOEM {
    private boolean a = false;
    private l b = new l(this);

    public static class EpType {
        public static final EpType DETECT_NOTHING = new EpType(1);
        public static final EpType SPEECH_END = new EpType(2);
        public static final EpType SPEECH_START = new EpType(3);
        private int a;

        private EpType(int i) {
            this.a = 1;
            this.a = i;
        }

        public static EpType getEpType(int i) {
            if (SPEECH_END.a == i) {
                return SPEECH_END;
            }
            return SPEECH_START.a == i ? SPEECH_START : DETECT_NOTHING;
        }
    }

    private static native int getCurrentEndPointerState();

    private static native void initializeEndPointer(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9);

    private static native int resetVad();

    public EpType detectEndPointing() {
        return this.a ? EpType.getEpType(getCurrentEndPointerState()) : EpType.DETECT_NOTHING;
    }

    public void initialize(Vector vector) {
        this.b.a = 0;
        this.b.b = 0;
        this.b.c = 50;
        this.b.d = 15;
        this.b.e = 7;
        this.b.g = 50;
        this.b.h = 5;
        this.b.i = 35;
        this.b.f = 0;
        if (vector != null) {
            for (int i = 0; i < vector.size(); i++) {
                Parameter parameter = (Parameter) vector.get(i);
                String name = parameter.getName();
                String str = new String(parameter.getValue());
                if (name.equals(NMSPDefines.NMSP_DEFINES_ENDPOINTER)) {
                    if (str.equalsIgnoreCase("TRUE")) {
                        this.b.a = 1;
                    }
                } else if (name.equals(NMSPDefines.NMSP_DEFINES_ENDPOINTER_SPEEX_VAD_LONG_UTTERANCE)) {
                    if (str.equalsIgnoreCase("TRUE")) {
                        this.b.b = 1;
                    }
                } else if (name.equals("ep.VadHistoryLength")) {
                    this.b.c = Integer.parseInt(str);
                } else if (name.equals("ep.VadBeginLength")) {
                    this.b.d = Integer.parseInt(str);
                } else if (name.equals("ep.VadBeginThreshold")) {
                    this.b.e = Integer.parseInt(str);
                } else if (name.equals("ep.VadEndLength")) {
                    this.b.g = Integer.parseInt(str);
                } else if (name.equals("ep.VadEndThreshold")) {
                    this.b.h = Integer.parseInt(str);
                } else if (name.equals("ep.VadInterSpeechLength")) {
                    this.b.i = Integer.parseInt(str);
                } else if (name.equals(NMSPDefines.NMSP_DEFINES_ENDPOINTER_SPEEX_VAD_BEGIN_DELAY)) {
                    this.b.f = Integer.parseInt(str);
                }
            }
        }
        this.a = this.b.a == 1;
        if (this.a) {
            initializeEndPointer(this.b.a, this.b.b, this.b.c, this.b.d, this.b.e, this.b.f, this.b.g, this.b.h, this.b.i);
            resetEndpointingDetection();
        }
    }

    public boolean isEndPointingActive() {
        return this.a;
    }

    public void resetEndpointingDetection() {
        if (this.a) {
            resetVad();
        }
    }
}
