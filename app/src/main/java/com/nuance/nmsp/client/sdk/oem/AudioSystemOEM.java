package com.nuance.nmsp.client.sdk.oem;

import android.media.AudioRecord;
import android.media.AudioTrack;
import com.nuance.nmsp.client.sdk.common.defines.NMSPDefines;
import com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem;
import com.nuance.nmsp.client.sdk.common.oem.api.MessageSystem;
import com.nuance.nmsp.client.sdk.components.general.Parameter;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class AudioSystemOEM implements AudioSystem, MessageSystem.MessageHandler {
    private static final Integer J;
    private static final Integer K;
    private static final Integer L;
    public static int bufferOffset;
    public static int maxOffset;
    public static Object speexDecodeLock;
    public static Object speexEncodeLock;
    private static Object v = new Object();
    private static Object w = new Object();
    private static Object x = new Object();
    private byte[] A;
    private final int B;
    private final int C;
    private final int D;
    private final CodecType E;
    private boolean F;
    private MessageSystem G;
    private boolean H;
    private boolean I;
    private final int a;
    private final int b;
    private final int c;
    private final int d;
    private final int e;
    private final int f;
    private final int g;
    private final int h;
    private final int i;
    private final int j;
    private final int k;
    private final int l;
    private final int m;
    private final int n;
    private final int o;
    private final int p;
    private final int q;
    private final int r;
    private final int s;
    private g t;
    private c u;
    private EndPointerOEM y;
    private short[] z;

    public static class AudioSystemException extends Exception {
        public AudioSystemException(String str) {
            super(str);
        }
    }

    public static class CodecType {
        public static CodecType SPEEX = new CodecType();
        public static CodecType PCM = new CodecType();

        private CodecType() {
        }
    }

    static {
        System.loadLibrary("nmsp_speex");
        speexEncodeLock = new Object();
        speexDecodeLock = new Object();
        bufferOffset = 0;
        maxOffset = 0;
        J = new Integer(1);
        K = new Integer(2);
        L = new Integer(3);
    }

    /* JADX WARN: Code duplicated, block: B:4:0x0016  */
    public AudioSystemOEM(MessageSystem messageSystem, NMSPDefines.Codec codec, Vector vector) {
        this.y = null;
        this.F = false;
        this.H = false;
        this.I = false;
        if (codec == NMSPDefines.Codec.PCM_16_8K) {
            this.E = CodecType.PCM;
            this.D = 8000;
            this.B = -1;
            this.C = -1;
        } else if (codec == NMSPDefines.Codec.PCM_16_11K) {
            this.E = CodecType.PCM;
            this.D = 11000;
            this.B = -1;
            this.C = -1;
        } else if (codec == NMSPDefines.Codec.PCM_16_16K) {
            this.E = CodecType.PCM;
            this.D = 16000;
            this.B = -1;
            this.C = -1;
        } else if (codec == NMSPDefines.Codec.PCM_16_32K) {
            this.E = CodecType.PCM;
            this.D = 32000;
            this.B = -1;
            this.C = -1;
        } else if (codec == NMSPDefines.Codec.SPEEX_8K) {
            this.E = CodecType.SPEEX;
            this.D = 8000;
            this.C = 6;
            this.B = 0;
        } else if (codec == NMSPDefines.Codec.SPEEX_16K || codec == NMSPDefines.Codec.SPEEX_11K) {
            this.E = CodecType.SPEEX;
            this.D = 16000;
            this.C = 8;
            this.B = 1;
        } else {
            this.E = CodecType.PCM;
            this.D = 8000;
            this.B = -1;
            this.C = -1;
        }
        this.G = messageSystem;
        this.a = 1;
        this.b = this.D;
        this.j = 750;
        this.k = (this.j * this.b) / 1000;
        this.l = this.k * 2;
        this.c = 300;
        this.d = (this.b * this.c) / 1000;
        this.e = this.d * 2;
        int i = this.e * 5;
        int minBufferSize = AudioTrack.getMinBufferSize(this.b, 2, 2);
        if (minBufferSize == -2 || minBufferSize == -1 || minBufferSize <= i) {
            this.g = i;
        } else {
            this.g = minBufferSize;
        }
        this.f = this.g / 2;
        this.h = 500;
        this.i = (this.b * this.h) / 1000;
        this.m = 1;
        this.n = this.D;
        this.o = 100;
        this.p = (this.n * this.o) / 1000;
        this.q = this.p * 2;
        int i2 = this.q * 3;
        int minBufferSize2 = AudioRecord.getMinBufferSize(this.n, 2, 2);
        if (minBufferSize2 == -2 || minBufferSize2 == -1 || minBufferSize2 <= i2) {
            this.r = i2;
        } else {
            this.r = minBufferSize2;
        }
        this.s = this.q;
        this.y = new EndPointerOEM();
        this.y.initialize(vector);
        if (vector != null) {
            for (int i3 = 0; i3 < vector.size(); i3++) {
                Parameter parameter = (Parameter) vector.get(i3);
                String name = parameter.getName();
                String str = new String(parameter.getValue());
                if (parameter.getType() == Parameter.Type.SDK) {
                    if (name.equals(NMSPDefines.NMSP_DEFINES_USE_ENERGY_LEVEL)) {
                        if (str.equalsIgnoreCase("TRUE")) {
                            this.F = true;
                        }
                    } else if (name.equals(NMSPDefines.NMSP_DEFINES_RECORDER_CONTINUES_ON_ENDPOINTER_AND_TIMER_STOPPING)) {
                        if (str.equalsIgnoreCase("TRUE")) {
                            this.H = true;
                        }
                    } else if (name.equals(NMSPDefines.NMSP_DEFINES_CAPTURING_CONTINUES_ON_ENDPOINTER) && str.equalsIgnoreCase("TRUE")) {
                        this.I = true;
                    }
                }
            }
        }
    }

    public static native void decodeCleanupSpeex();

    public static native int decodeInitSpeex(int i, int i2, int i3);

    public static native int decodeSpeex(byte[] bArr, int i, short[] sArr, int i2);

    public static native void encodeCleanupSpeex();

    public static native int encodeInitSpeex(int i, int i2, int i3, int i4, int i5);

    public static native int encodeSpeex(short[] sArr, byte[] bArr, int i);

    public static native String speexCodeToString(int i);

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public AudioSystem.InputDevice getInputDevice() {
        return AudioSystem.InputDevice.MICROPHONE;
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public AudioSystem.OutputDevice getOutputDevice() {
        return AudioSystem.OutputDevice.SPEAKER;
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public Vector getParams(Vector vector) {
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= vector.size()) {
                return vector;
            }
            Parameter parameter = (Parameter) vector.elementAt(i2);
            if (parameter.getType() == Parameter.Type.SDK) {
                if (parameter.getName().equals(NMSPDefines.NMSP_DEFINES_AUDIO_INPUTSOURCE)) {
                    switch (this.m) {
                        case 0:
                            vector.set(i2, new Parameter(NMSPDefines.NMSP_DEFINES_AUDIO_INPUTSOURCE, "Default audio source".getBytes(), Parameter.Type.SDK));
                            break;
                        case 1:
                            vector.set(i2, new Parameter(NMSPDefines.NMSP_DEFINES_AUDIO_INPUTSOURCE, "Microphone audio source".getBytes(), Parameter.Type.SDK));
                            break;
                        default:
                            vector.set(i2, new Parameter(NMSPDefines.NMSP_DEFINES_AUDIO_INPUTSOURCE, "Unkown audio source".getBytes(), Parameter.Type.SDK));
                            break;
                    }
                }
                if (parameter.getName().equals(NMSPDefines.NMSP_DEFINES_ENDPOINTER)) {
                    vector.setElementAt(new Parameter(NMSPDefines.NMSP_DEFINES_ENDPOINTER, new Boolean(this.y.isEndPointingActive()).toString().getBytes(), Parameter.Type.SDK), i2);
                } else if (parameter.getName().equals(NMSPDefines.NMSP_DEFINES_RECORDER_CONTINUES_ON_ENDPOINTER_AND_TIMER_STOPPING)) {
                    vector.setElementAt(new Parameter(NMSPDefines.NMSP_DEFINES_RECORDER_CONTINUES_ON_ENDPOINTER_AND_TIMER_STOPPING, new Boolean(this.H).toString().getBytes(), Parameter.Type.SDK), i2);
                } else if (parameter.getName().equals(NMSPDefines.NMSP_DEFINES_CAPTURING_CONTINUES_ON_ENDPOINTER)) {
                    vector.setElementAt(new Parameter(NMSPDefines.NMSP_DEFINES_CAPTURING_CONTINUES_ON_ENDPOINTER, new Boolean(this.I).toString().getBytes(), Parameter.Type.SDK), i2);
                } else if (parameter.getName().equals(NMSPDefines.NMSP_DEFINES_USE_ENERGY_LEVEL)) {
                    vector.set(i2, new Parameter(NMSPDefines.NMSP_DEFINES_USE_ENERGY_LEVEL, new Boolean(this.F).toString().getBytes(), Parameter.Type.SDK));
                } else {
                    vector.set(i2, new Parameter(parameter.getName(), "unsupported parameter".getBytes(), parameter.getType()));
                }
            }
            i = i2 + 1;
        }
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.MessageSystem.MessageHandler
    public void handleMessage(Object obj, Object obj2) {
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public boolean nextPlayback() {
        return false;
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public boolean pausePlayback(int i) {
        return false;
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public void pauseRecording(int i) {
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public boolean previousPlayback() {
        return false;
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public boolean startPlayback(AudioSystem.OutputDevice outputDevice, AudioSystem.AudioCallback audioCallback, AudioSystem.DoneCallback doneCallback, Object obj) {
        e eVar = null;
        if (audioCallback != null && outputDevice == AudioSystem.OutputDevice.SPEAKER) {
            this.t = new g(this);
            try {
                this.t.a(audioCallback, doneCallback, obj);
                return true;
            } catch (AudioSystemException e) {
                this.t.a();
                this.t = null;
                return false;
            }
        }
        return false;
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public boolean startRecording(AudioSystem.InputDevice inputDevice, boolean z, AudioSystem.AudioCallback audioCallback, AudioSystem.StopCallback stopCallback, AudioSystem.ErrorCallback errorCallback, AudioSystem.StartOfSpeechCallback startOfSpeechCallback, AudioSystem.NoSpeechCallback noSpeechCallback, AudioSystem.EndOfSpeechCallback endOfSpeechCallback, AudioSystem.EndPointerStartedCallback endPointerStartedCallback, AudioSystem.EndPointerStoppedCallback endPointerStoppedCallback, Object obj) {
        if (this.u != null || audioCallback == null || inputDevice != AudioSystem.InputDevice.MICROPHONE) {
            return false;
        }
        this.u = new c(this);
        try {
            this.u.a(z, audioCallback, stopCallback, errorCallback, startOfSpeechCallback, endOfSpeechCallback, endPointerStartedCallback, endPointerStoppedCallback, obj);
            return true;
        } catch (AudioSystemException e) {
            this.u.a();
            this.u = null;
            return false;
        }
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public void stopPlayback(AudioSystem.StopCallback stopCallback, Object obj) {
        if (this.t != null) {
            this.t.a(stopCallback, obj);
        }
        this.t = null;
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public void stopRecording(AudioSystem.StopCallback stopCallback, Object obj) {
        if (stopCallback == null) {
            return;
        }
        if (this.u == null) {
            stopCallback.stopCallback(AudioSystem.AudioStatus.AUDIO_OK, obj);
        } else {
            this.u.a(stopCallback, null, obj);
        }
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public void turnOffEndPointer(AudioSystem.EndPointerStoppedCallback endPointerStoppedCallback, Object obj) {
        if (endPointerStoppedCallback == null || this.u == null) {
            return;
        }
        this.u.a(endPointerStoppedCallback);
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem
    public void turnOnEndPointer(AudioSystem.EndPointerStartedCallback endPointerStartedCallback, Object obj) {
        if (endPointerStartedCallback == null || this.u == null) {
            return;
        }
        this.u.a(endPointerStartedCallback);
    }
}
