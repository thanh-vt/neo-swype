package com.nuance.nmsp.client.sdk.oem;

import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;
import com.nuance.nmsp.client.sdk.common.oem.api.AudioSystem;

/* JADX INFO: Access modifiers changed from: private */
/* JADX INFO: loaded from: classes.dex */
public class g extends Thread implements AudioTrack.OnPlaybackPositionUpdateListener {
    final /* synthetic */ AudioSystemOEM a;
    private Handler b;
    private AudioTrack c;
    private byte[] d;
    private short[] e;
    private boolean f;
    private int g;
    private int h;
    private boolean i;
    private int j;
    private boolean k;
    private AudioSystem.AudioCallback l;
    private AudioSystem.DoneCallback m;
    private AudioSystem.StopCallback n;
    private Object o;
    private Object p;

    private g(AudioSystemOEM audioSystemOEM) {
        this.a = audioSystemOEM;
        this.i = true;
        this.k = false;
        this.l = null;
        this.m = null;
        this.n = null;
        this.o = null;
        this.p = null;
    }

    private int a(short[] sArr, int i, AudioSystem.IntegerMutable integerMutable, Object obj) throws AudioSystemOEM.AudioSystemException {
        int iDecodeSpeex;
        if (i == 0) {
            return 0;
        }
        if (this.a.E == AudioSystemOEM.CodecType.SPEEX) {
            int i2 = AudioSystemOEM.maxOffset - AudioSystemOEM.bufferOffset;
            if (i2 >= i) {
                System.arraycopy(this.a.z, AudioSystemOEM.bufferOffset, sArr, 0, i);
                AudioSystemOEM.bufferOffset += i;
                return i;
            }
            if (i2 > 0) {
                System.arraycopy(this.a.z, AudioSystemOEM.bufferOffset, sArr, 0, i2);
            }
            AudioSystemOEM.bufferOffset = 0;
            this.l.audioCallback((byte[]) null, this.a.A, new AudioSystem.IntegerMutable(0), integerMutable, (Float) null, obj);
            if (integerMutable.i > 0) {
                synchronized (AudioSystemOEM.speexDecodeLock) {
                    iDecodeSpeex = AudioSystemOEM.decodeSpeex(this.a.A, integerMutable.i, this.a.z, this.a.z.length);
                    AudioSystemOEM.maxOffset = iDecodeSpeex;
                    if (AudioSystemOEM.maxOffset > this.a.z.length) {
                        AudioSystemOEM.maxOffset = this.a.z.length;
                    }
                }
                if (iDecodeSpeex < 0) {
                    throw new AudioSystemOEM.AudioSystemException("Call to decodeSpeex() failed with code: " + AudioSystemOEM.speexCodeToString(iDecodeSpeex));
                }
            }
            if (i2 > 0) {
                return i2;
            }
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a() {
        synchronized (AudioSystemOEM.w) {
            if (this.c != null) {
                this.c.stop();
                this.c.release();
                Looper.myLooper().quit();
                this.i = false;
            }
            this.m.doneCallback(AudioSystem.AudioStatus.AUDIO_ERROR, this.o);
        }
    }

    private void b() throws AudioSystemOEM.AudioSystemException {
        synchronized (AudioSystemOEM.w) {
            this.d = new byte[this.a.e];
            this.e = new short[this.a.i];
            try {
                this.j = 0;
                this.c = new AudioTrack(3, this.a.b, 2, 2, this.a.f, this.a.a);
                if (this.c == null || this.c.getState() != 1) {
                    throw new AudioSystemOEM.AudioSystemException("AudioTrack object has not been initialized correctly. One or several parameters used to create it must be wrong.");
                }
                this.c.setPlaybackPositionUpdateListener(this);
                this.c.play();
            } catch (IllegalArgumentException e) {
                throw new AudioSystemOEM.AudioSystemException("Could not instanciate AudioTrack object.");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void c() throws AudioSystemOEM.AudioSystemException {
        int i;
        int i2;
        synchronized (AudioSystemOEM.w) {
            if (this.a.E == AudioSystemOEM.CodecType.SPEEX) {
                if (this.i) {
                    AudioSystem.IntegerMutable integerMutable = new AudioSystem.IntegerMutable(this.a.d);
                    short[] sArr = new short[this.a.d];
                    int i3 = 0;
                    while (true) {
                        if (i3 >= this.a.d) {
                            i2 = i3;
                            break;
                        }
                        synchronized (AudioSystemOEM.x) {
                            if (this.k) {
                                this.i = false;
                                i2 = 0;
                                break;
                            }
                            int iA = a(sArr, this.a.d - i3, integerMutable, this.o);
                            if (iA == 0) {
                                try {
                                    sleep(300L);
                                } catch (InterruptedException e) {
                                }
                            }
                            if (integerMutable.i == -1) {
                                this.i = false;
                                i2 = i3;
                                break;
                            } else if (integerMutable.i > 0 && iA > 0) {
                                System.arraycopy(sArr, 0, this.e, i3, iA);
                                i3 += iA;
                            }
                        }
                    }
                } else {
                    i2 = 0;
                }
                if (i2 > 0 && i2 < this.a.d) {
                    for (int i4 = i2; i4 < this.a.d; i4++) {
                        this.e[i4] = 0;
                    }
                }
                if (i2 > 0) {
                    int i5 = 0;
                    while (i2 != 0) {
                        int iWrite = this.c.write(this.e, i5, this.a.d);
                        if (iWrite <= 0) {
                            break;
                        }
                        i2 -= iWrite;
                        i5 += iWrite;
                        this.h = iWrite + this.h;
                    }
                    int notificationMarkerPosition = this.c.setNotificationMarkerPosition(this.h);
                    if (notificationMarkerPosition != 0) {
                        throw new AudioSystemOEM.AudioSystemException("Call to AudioTrack.setNotificationMarkerPosition() SPEEX 0 failed with code: " + notificationMarkerPosition);
                    }
                    this.b.sendMessage(this.b.obtainMessage(1));
                } else {
                    if (this.h < this.a.k) {
                        int i6 = this.a.k - this.h;
                        short[] sArr2 = new short[i6];
                        for (int i7 = 0; i7 < i6; i7++) {
                            sArr2[i7] = 0;
                        }
                        int iWrite2 = this.c.write(sArr2, 0, i6);
                        if (iWrite2 > 0) {
                            this.h = iWrite2 + this.h;
                        }
                        int notificationMarkerPosition2 = this.c.setNotificationMarkerPosition(this.h);
                        if (notificationMarkerPosition2 != 0) {
                            throw new AudioSystemOEM.AudioSystemException("Call to AudioTrack.setNotificationMarkerPosition() SPEEX 1 failed with code: " + notificationMarkerPosition2);
                        }
                        this.b.sendMessage(this.b.obtainMessage(1));
                        return;
                    }
                    int playbackHeadPosition = this.c.getPlaybackHeadPosition();
                    int i8 = playbackHeadPosition == this.j ? this.h : playbackHeadPosition;
                    this.j = i8;
                    if (i8 >= this.h) {
                        this.a.G.scheduleTask(new i(this), i8 > playbackHeadPosition ? ((i8 - playbackHeadPosition) * 1000) / this.a.D : 0L);
                    }
                }
            } else {
                if (this.i) {
                    AudioSystem.IntegerMutable integerMutable2 = new AudioSystem.IntegerMutable(this.a.e);
                    this.l.audioCallback(this.d, (Object) null, integerMutable2, new AudioSystem.IntegerMutable(0), (Float) null, this.o);
                    i = integerMutable2.i;
                } else {
                    i = 0;
                }
                if (i == 0 && this.g < this.a.e) {
                    i = this.a.e - this.g;
                    for (int i9 = 0; i9 < i; i9++) {
                        this.d[i9] = 0;
                    }
                }
                if (i != -1) {
                    int i10 = i;
                    int i11 = 0;
                    while (i10 != 0) {
                        int iWrite3 = this.c.write(this.d, i11, i10);
                        if (iWrite3 <= 0) {
                            break;
                        }
                        i10 -= iWrite3;
                        i11 += iWrite3;
                        this.g = iWrite3 + this.g;
                    }
                    int notificationMarkerPosition3 = this.c.setNotificationMarkerPosition(this.g / 2);
                    if (notificationMarkerPosition3 != 0) {
                        throw new AudioSystemOEM.AudioSystemException("Call to AudioTrack.setNotificationMarkerPosition() PCM 0 failed with code: " + notificationMarkerPosition3);
                    }
                    this.b.sendMessage(this.b.obtainMessage(1));
                } else {
                    if (this.g < this.a.l) {
                        int i12 = this.a.l - this.g;
                        byte[] bArr = new byte[i12];
                        for (int i13 = 0; i13 < i12; i13++) {
                            bArr[i13] = 0;
                        }
                        int iWrite4 = this.c.write(bArr, 0, i12);
                        if (iWrite4 > 0) {
                            this.g = iWrite4 + this.g;
                        }
                        int notificationMarkerPosition4 = this.c.setNotificationMarkerPosition(this.g / 2);
                        if (notificationMarkerPosition4 != 0) {
                            throw new AudioSystemOEM.AudioSystemException("Call to AudioTrack.setNotificationMarkerPosition() PCM 1 failed with code: " + notificationMarkerPosition4);
                        }
                        this.b.sendMessage(this.b.obtainMessage(1));
                        return;
                    }
                    int playbackHeadPosition2 = this.c.getPlaybackHeadPosition();
                    int i14 = playbackHeadPosition2 == this.j ? this.g / 2 : playbackHeadPosition2;
                    this.j = i14;
                    if (i14 >= this.g / 2) {
                        this.a.G.scheduleTask(new j(this), i14 > playbackHeadPosition2 ? ((i14 - playbackHeadPosition2) * 1000) / this.a.D : 0L);
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void d() {
        try {
            this.c.stop();
        } catch (IllegalStateException e) {
        }
        synchronized (AudioSystemOEM.w) {
            this.i = false;
            this.c.flush();
            this.c.release();
        }
        Looper.myLooper().quit();
        if (this.a.E == AudioSystemOEM.CodecType.SPEEX) {
            synchronized (AudioSystemOEM.speexDecodeLock) {
                AudioSystemOEM.decodeCleanupSpeex();
                this.a.z = null;
                this.a.A = null;
            }
        }
        this.n.stopCallback(AudioSystem.AudioStatus.AUDIO_OK, this.p);
    }

    public final void a(AudioSystem.AudioCallback audioCallback, AudioSystem.DoneCallback doneCallback, Object obj) throws AudioSystemOEM.AudioSystemException {
        synchronized (this) {
            this.l = audioCallback;
            this.m = doneCallback;
            this.o = obj;
            if (this.a.E == AudioSystemOEM.CodecType.SPEEX) {
                synchronized (AudioSystemOEM.speexDecodeLock) {
                    int iDecodeInitSpeex = AudioSystemOEM.decodeInitSpeex(this.a.B, 0, this.a.D);
                    if (iDecodeInitSpeex < 0) {
                        throw new AudioSystemOEM.AudioSystemException("decodeInitSpeex failed with code: " + AudioSystemOEM.speexCodeToString(iDecodeInitSpeex));
                    }
                    this.a.z = new short[524288];
                    this.a.A = new byte[524288];
                }
                AudioSystemOEM.bufferOffset = 0;
                AudioSystemOEM.maxOffset = 0;
            }
            start();
            while (isAlive() && this.b == null) {
                try {
                    wait();
                } catch (InterruptedException e) {
                }
            }
            if (isAlive()) {
                if (this.b != null) {
                    this.b.sendMessage(this.b.obtainMessage(1));
                }
            }
        }
    }

    public final void a(AudioSystem.StopCallback stopCallback, Object obj) {
        synchronized (AudioSystemOEM.x) {
            this.k = true;
        }
        synchronized (AudioSystemOEM.w) {
            this.i = false;
        }
        synchronized (this) {
            this.p = obj;
            this.n = stopCallback;
            if (!isAlive() || this.f) {
                return;
            }
            if (this.b != null) {
                this.b.sendMessage(this.b.obtainMessage(2));
            }
            while (isAlive() && !this.f) {
                try {
                    wait();
                } catch (InterruptedException e) {
                }
            }
        }
    }

    @Override // android.media.AudioTrack.OnPlaybackPositionUpdateListener
    public final void onMarkerReached(AudioTrack audioTrack) {
        try {
            c();
        } catch (AudioSystemOEM.AudioSystemException e) {
            a();
        }
    }

    @Override // android.media.AudioTrack.OnPlaybackPositionUpdateListener
    public final void onPeriodicNotification(AudioTrack audioTrack) {
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public final void run() {
        Looper.prepare();
        synchronized (this) {
            this.b = new k(this);
            try {
                b();
                notifyAll();
            } catch (AudioSystemOEM.AudioSystemException e) {
                a();
                return;
            }
        }
        Looper.loop();
        synchronized (this) {
            this.f = true;
            notifyAll();
        }
    }
}
