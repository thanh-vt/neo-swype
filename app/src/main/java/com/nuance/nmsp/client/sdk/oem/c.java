package com.nuance.nmsp.client.sdk.oem;

import android.media.AudioRecord;
import com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem;
import com.nuance.nmsp.client.sdk.common.oem.api.MessageSystem;

/* JADX INFO: Access modifiers changed from: private */
/* JADX INFO: loaded from: classes.dex */
public class c implements AudioRecord.OnRecordPositionUpdateListener, MessageSystem.MessageHandler {
    final /* synthetic */ AudioSystemOEM a;
    private AudioRecord b;
    private boolean c;
    private AudioSystem.AudioCallback d;
    private AudioSystem.EndOfSpeechCallback e;
    private AudioSystem.StartOfSpeechCallback f;
    private AudioSystem.EndPointerStartedCallback g;
    private AudioSystem.EndPointerStoppedCallback h;
    private AudioSystem.StopCallback i;
    private AudioSystem.ErrorCallback j;
    private boolean k;
    private boolean l;
    private Object m;

    private c(AudioSystemOEM audioSystemOEM) {
        this.a = audioSystemOEM;
        this.d = null;
        this.e = null;
        this.f = null;
        this.g = null;
        this.h = null;
        this.i = null;
        this.j = null;
        this.k = false;
        this.l = false;
        this.m = null;
    }

    private float a(short[] sArr) {
        return (long) (b(sArr) + 90.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a() {
        if (this.c) {
            this.b.stop();
            synchronized (AudioSystemOEM.v) {
                this.c = false;
                this.b.release();
                this.b = null;
            }
            this.j.errorCallback(this.m);
            if (this.a.E == AudioSystemOEM.CodecType.SPEEX) {
                synchronized (AudioSystemOEM.speexEncodeLock) {
                    AudioSystemOEM.encodeCleanupSpeex();
                }
            }
            if (this.i != null) {
                this.i.stopCallback(AudioSystem.AudioStatus.AUDIO_ERROR, this.m);
            }
        }
    }

    private void a(int i, Object obj) {
        if (this.c) {
            if (this.a.E != AudioSystemOEM.CodecType.SPEEX) {
                if (this.c) {
                    byte[] bArr = (byte[]) obj;
                    if (i < 0) {
                        new AudioSystemOEM.AudioSystemException("Call to AudioRecord.read() failed with code: " + i);
                        a();
                        return;
                    } else {
                        if (i != 0) {
                            this.d.audioCallback(bArr, (Object) null, new AudioSystem.IntegerMutable(i), new AudioSystem.IntegerMutable(0), (Float) null, this.m);
                            return;
                        }
                        return;
                    }
                }
                return;
            }
            byte[] bArr2 = new byte[this.a.s];
            if (this.c) {
                short[] sArr = (short[]) obj;
                if (i < 0) {
                    new AudioSystemOEM.AudioSystemException("Call to AudioRecord.read() failed with code: " + i);
                    a();
                    return;
                }
                if (i != 0) {
                    EndPointerOEM.EpType epType = EndPointerOEM.EpType.DETECT_NOTHING;
                    synchronized (AudioSystemOEM.speexEncodeLock) {
                        if (this.c) {
                            int iEncodeSpeex = AudioSystemOEM.encodeSpeex(sArr, bArr2, this.a.s);
                            EndPointerOEM.EpType epTypeDetectEndPointing = (!this.k || this.l) ? epType : this.a.y.detectEndPointing();
                            if (iEncodeSpeex < 0) {
                                new AudioSystemOEM.AudioSystemException("Call to encodeSpeex() failed with code: " + AudioSystemOEM.speexCodeToString(iEncodeSpeex));
                                a();
                                return;
                            }
                            float fA = this.a.F ? a(sArr) : -1.0f;
                            this.d.audioCallback((byte[]) null, bArr2, new AudioSystem.IntegerMutable(0), new AudioSystem.IntegerMutable(iEncodeSpeex), fA < 0.0f ? null : Float.valueOf(fA), this.m);
                            if (epTypeDetectEndPointing == EndPointerOEM.EpType.SPEECH_END) {
                                this.l = true;
                                if (!this.a.H) {
                                    a(this.i, this.e, this.m);
                                } else if (this.e != null) {
                                    this.e.endOfSpeechCallback(this.m);
                                }
                            }
                            if (epTypeDetectEndPointing == EndPointerOEM.EpType.SPEECH_START) {
                                this.f.startOfSpeechCallback(this.m);
                            }
                        }
                    }
                }
            }
        }
    }

    private static float b(short[] sArr) {
        double dLog10;
        long j = 0;
        for (long j2 : sArr) {
            j += (j2 * j2) >> 9;
        }
        double d = j / 1.073741824E9d;
        if (d < 1.0E-9d) {
            dLog10 = -90.0d;
        } else {
            dLog10 = Math.log10(d) * 10.0d;
            if (dLog10 > 0.0d) {
                dLog10 = 0.0d;
            }
        }
        return (float) dLog10;
    }

    public final void a(AudioSystem.EndPointerStartedCallback endPointerStartedCallback) {
        this.g = endPointerStartedCallback;
        this.a.G.send(new Object[]{AudioSystemOEM.J}, this, this.a.G.getMyAddr(), this.a.G.getVRAddr()[0]);
    }

    public final void a(AudioSystem.EndPointerStoppedCallback endPointerStoppedCallback) {
        this.h = endPointerStoppedCallback;
        this.a.G.send(new Object[]{AudioSystemOEM.K}, this, this.a.G.getMyAddr(), this.a.G.getVRAddr()[0]);
    }

    public final void a(AudioSystem.StopCallback stopCallback, AudioSystem.EndOfSpeechCallback endOfSpeechCallback, Object obj) {
        boolean z;
        if (this.c) {
            try {
                Thread.sleep(this.a.o);
                if (!this.c) {
                    z = false;
                } else {
                    this.b.stop();
                    z = true;
                }
                synchronized (AudioSystemOEM.v) {
                    this.c = false;
                    if (z) {
                        this.b.release();
                        this.b = null;
                    }
                }
                if (z && this.a.E == AudioSystemOEM.CodecType.SPEEX) {
                    synchronized (AudioSystemOEM.speexEncodeLock) {
                        AudioSystemOEM.encodeCleanupSpeex();
                    }
                }
            } catch (IllegalStateException e) {
            } catch (Exception e2) {
            }
        }
        if (endOfSpeechCallback != null) {
            endOfSpeechCallback.endOfSpeechCallback(obj);
        }
        if (stopCallback != null) {
            stopCallback.stopCallback(AudioSystem.AudioStatus.AUDIO_OK, obj);
        }
    }

    /* JADX WARN: Code duplicated, block: B:26:0x0098 A[Catch: all -> 0x006a, IllegalArgumentException -> 0x00a0, TryCatch #1 {IllegalArgumentException -> 0x00a0, blocks: (B:22:0x0070, B:24:0x008f, B:26:0x0098, B:27:0x009f), top: B:55:0x0070, outer: #2 }] */
    public final void a(boolean z, AudioSystem.AudioCallback audioCallback, AudioSystem.StopCallback stopCallback, AudioSystem.ErrorCallback errorCallback, AudioSystem.StartOfSpeechCallback startOfSpeechCallback, AudioSystem.EndOfSpeechCallback endOfSpeechCallback, AudioSystem.EndPointerStartedCallback endPointerStartedCallback, AudioSystem.EndPointerStoppedCallback endPointerStoppedCallback, Object obj) throws AudioSystemOEM.AudioSystemException {
        int iEncodeInitSpeex;
        synchronized (AudioSystemOEM.v) {
            this.m = obj;
            this.d = audioCallback;
            this.e = endOfSpeechCallback;
            this.f = startOfSpeechCallback;
            this.g = endPointerStartedCallback;
            this.h = endPointerStoppedCallback;
            this.i = stopCallback;
            this.j = errorCallback;
            if (z) {
                a(this.g);
            }
            if (this.a.E != AudioSystemOEM.CodecType.SPEEX) {
                this.b = new AudioRecord(this.a.m, this.a.n, 2, 2, this.a.r);
                if (this.b != null) {
                    throw new AudioSystemOEM.AudioSystemException("AudioRecord object has not been initialized correctly. One or several parameters used to create it must be wrong.");
                }
                throw new AudioSystemOEM.AudioSystemException("AudioRecord object has not been initialized correctly. One or several parameters used to create it must be wrong.");
            }
            synchronized (AudioSystemOEM.speexEncodeLock) {
                iEncodeInitSpeex = AudioSystemOEM.encodeInitSpeex(this.a.B, this.a.D, 3, this.a.C, 1);
            }
            if (iEncodeInitSpeex < 0) {
                throw new AudioSystemOEM.AudioSystemException("encodeInitSpeex failed with code:" + AudioSystemOEM.speexCodeToString(iEncodeInitSpeex));
            }
            try {
                this.b = new AudioRecord(this.a.m, this.a.n, 2, 2, this.a.r);
                if (this.b != null || this.b.getState() != 1) {
                    throw new AudioSystemOEM.AudioSystemException("AudioRecord object has not been initialized correctly. One or several parameters used to create it must be wrong.");
                }
                this.c = true;
                this.b.setRecordPositionUpdateListener(this);
                int positionNotificationPeriod = this.b.setPositionNotificationPeriod(this.a.p);
                if (positionNotificationPeriod != 0) {
                    throw new AudioSystemOEM.AudioSystemException("Call to AudioRecord.setPositionNotificationPeriod() failed with code:" + positionNotificationPeriod);
                }
                try {
                    this.b.startRecording();
                    int i = 0;
                    short[] sArr = new short[this.a.p];
                    do {
                        int i2 = this.b.read(sArr, i, this.a.p - i);
                        if (i2 == -3 || i2 == -2) {
                            throw new AudioSystemOEM.AudioSystemException("Call to AudioRecord.read() failed with code:" + i2);
                        }
                        if (i2 <= 0) {
                            break;
                        } else {
                            i += i2;
                        }
                    } while (i < this.a.p);
                } catch (IllegalStateException e) {
                    throw new AudioSystemOEM.AudioSystemException("Call to AudioRecord.startRecording() failed.");
                }
            } catch (IllegalArgumentException e2) {
                throw new AudioSystemOEM.AudioSystemException("Could not instanciate AudioRecord object.");
            }
            throw th;
        }
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.MessageSystem.MessageHandler
    public final void handleMessage(Object obj, Object obj2) {
        Object[] objArr = (Object[]) obj;
        if (((Integer) objArr[0]).intValue() == AudioSystemOEM.J.intValue()) {
            if (this.k) {
                return;
            }
            this.k = true;
            this.a.y.resetEndpointingDetection();
            this.l = false;
            if (this.g != null) {
                this.g.endPointerStartedCallback(null);
                return;
            }
            return;
        }
        if (((Integer) objArr[0]).intValue() != AudioSystemOEM.K.intValue()) {
            if (((Integer) objArr[0]).intValue() == AudioSystemOEM.L.intValue()) {
                a(((Integer) objArr[1]).intValue(), objArr[2]);
            }
        } else if (this.k) {
            this.k = false;
            if (this.h != null) {
                this.h.endPointerStoppedCallback(null);
            }
        }
    }

    @Override // android.media.AudioRecord.OnRecordPositionUpdateListener
    public final void onMarkerReached(AudioRecord audioRecord) {
    }

    @Override // android.media.AudioRecord.OnRecordPositionUpdateListener
    public final void onPeriodicNotification(AudioRecord audioRecord) {
        int i = 0;
        if (this.a.E == AudioSystemOEM.CodecType.SPEEX) {
            synchronized (AudioSystemOEM.v) {
                if (this.c) {
                    short[] sArr = new short[this.a.p];
                    do {
                        int i2 = audioRecord.read(sArr, i, this.a.p - i);
                        if (i2 == -3 || i2 == -2 || i2 <= 0) {
                            break;
                        } else {
                            i += i2;
                        }
                    } while (i < this.a.p);
                    this.a.G.send(new Object[]{AudioSystemOEM.L, new Integer(i), sArr}, this, this.a.G.getMyAddr(), this.a.G.getVRAddr()[0]);
                }
            }
            return;
        }
        synchronized (AudioSystemOEM.v) {
            if (this.c) {
                byte[] bArr = new byte[this.a.q];
                do {
                    int i3 = audioRecord.read(bArr, i, this.a.q - i);
                    if (i3 == -3 || i3 == -2 || i3 <= 0) {
                        break;
                    } else {
                        i += i3;
                    }
                } while (i < this.a.q);
                this.a.G.send(new Object[]{AudioSystemOEM.L, new Integer(i), bArr}, this, this.a.G.getMyAddr(), this.a.G.getVRAddr()[0]);
            }
        }
    }
}
