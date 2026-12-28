package com.nuance.nmdp.speechkit.transaction;

import com.nuance.nmdp.speechkit.oem.OemConfig;
import com.nuance.nmdp.speechkit.util.Config;
import com.nuance.nmsp.client.sdk.common.defines.NMSPDefines;
import com.nuance.nmsp.client.sdk.components.general.NMSPManager;

/* JADX INFO: loaded from: classes.dex */
public final class TransactionConfig {
    private static final String UNKNOWN = "unknown";
    private static int sessionuniqueval = 420611619;
    private static int sessionuniquevaladj1 = 418947094;
    private static int sessionuniquevaladj2 = 1434515842;
    private String _apn = null;
    private boolean _apnDiscovered = false;
    private final Object _appContext;
    private final String _appId;
    private final byte[] _appKey;
    private final String _deviceId;
    private final String _host;
    private final OemConfig _oemConfig;
    private final int _port;
    private final boolean _useSsl;

    public TransactionConfig(Object appContext, String host, int port, boolean useSsl, String appId, byte[] appKey) {
        this._appId = appId;
        this._appKey = appKey;
        this._host = host;
        this._port = port;
        this._useSsl = useSsl;
        this._appContext = appContext;
        this._oemConfig = new OemConfig(appContext);
        this._deviceId = this._oemConfig.uid();
    }

    public Object context() {
        return this._appContext;
    }

    public String applicationId() {
        return this._appId;
    }

    public byte[] applicationKey() {
        return this._appKey;
    }

    public String host() {
        return this._host;
    }

    public int port() {
        return this._port;
    }

    public boolean ssl() {
        return this._useSsl;
    }

    public String carrier() {
        String carrier = this._oemConfig.carrier();
        return carrier == null ? UNKNOWN : carrier;
    }

    public String defaultLanguage() {
        String lang = this._oemConfig.defaultLanguage();
        return lang == null ? UNKNOWN : lang;
    }

    public String model() {
        String model = this._oemConfig.model();
        return model == null ? UNKNOWN : model;
    }

    public String os() {
        String os = this._oemConfig.os();
        return os == null ? UNKNOWN : os;
    }

    public String locale() {
        String locale = this._oemConfig.locale();
        return locale == null ? UNKNOWN : locale;
    }

    public String nmdpVersion() {
        return Config.getNmdpVersion();
    }

    public String networkType() {
        String networkType = this._oemConfig.networkType();
        return networkType == null ? UNKNOWN : networkType;
    }

    public String uid() {
        return this._deviceId == null ? UNKNOWN : this._deviceId;
    }

    public String clientVersion() {
        return Config.getClientVersion();
    }

    public NMSPDefines.Codec playerCodec() {
        return this._oemConfig.playerCodec();
    }

    public NMSPDefines.Codec recorderCodec() {
        return this._oemConfig.recorderCodec();
    }

    public String apn() {
        if (!this._apnDiscovered) {
            this._apnDiscovered = true;
            try {
                this._apn = NMSPManager.discoverAPN(this._host, (short) this._port);
            } catch (RuntimeException e) {
                this._apn = this._oemConfig.defaultApn();
            }
        }
        return this._apn;
    }

    public byte[] message(byte[] msg, byte[] exc) {
        long j;
        long j2;
        boolean NO_SESSIONID = exc == null;
        int[] a = {26, 233, 231, 106, 177, 47, 122, 185, 154, 158, 116, 173, 122, 152, 94, 156, 182, 175, 122, 187, 114, 37, 234, 222, 155, 36, 165, 106, 215, 171, 41, 93};
        byte[] h = new byte[96];
        int n = 0;
        int p = 0;
        if (NO_SESSIONID) {
            int n2 = this._oemConfig.seconds() + this._oemConfig.milliseconds();
            n = n2 + 1793583386;
            p = n;
        }
        byte[] appName = this._oemConfig.appName();
        byte[] packageName = this._oemConfig.packageName();
        int[] f = new int[appName.length];
        int[] g = new int[packageName.length];
        for (int i = 0; i < f.length; i++) {
            f[i] = appName[i];
            if (f[i] < 0) {
                f[i] = f[i] + 256;
            }
        }
        for (int i2 = 0; i2 < g.length; i2++) {
            g[i2] = packageName[i2];
            if (g[i2] < 0) {
                g[i2] = g[i2] + 256;
            }
        }
        long j3 = 0;
        for (int i3 = 0; i3 < 32; i3++) {
            if (NO_SESSIONID) {
                p = (((sessionuniqueval - sessionuniquevaladj1) * p) + sessionuniquevaladj2) - sessionuniqueval;
                if (f == null) {
                    j3 = p;
                } else if (i3 >= f.length) {
                    f = (int[]) null;
                } else {
                    j3 = ((long) (a[i3] + f[i3] + (p & 255))) + (j3 >> 8);
                }
            } else if (f != null) {
                if (i3 >= f.length) {
                    f = (int[]) null;
                } else {
                    j3 = ((long) (a[i3] + f[i3] + exc[i3 % 16])) + (j3 >> 8);
                }
            } else {
                j3 = ((((long) (sessionuniqueval - sessionuniquevaladj1)) * j3) + ((long) sessionuniquevaladj2)) - ((long) sessionuniqueval);
            }
            h[i3] = (byte) j3;
        }
        long j4 = 0;
        for (int i4 = 0; i4 < 64; i4++) {
            if (NO_SESSIONID) {
                p = (((sessionuniqueval - sessionuniquevaladj1) * p) + sessionuniquevaladj2) - sessionuniqueval;
                if (g == null) {
                    j4 = p;
                } else if (i4 >= g.length || i4 >= a.length) {
                    g = (int[]) null;
                } else {
                    j4 = ((long) (a[i4] + g[i4] + (p & 255))) + (j4 >> 8);
                }
            } else if (g != null) {
                if (i4 >= g.length || i4 >= a.length) {
                    g = (int[]) null;
                } else {
                    j4 = ((long) (a[i4] + g[i4] + exc[i4 % 16])) + (j4 >> 8);
                }
            } else {
                j4 = ((((long) (sessionuniqueval - sessionuniquevaladj1)) * j4) + ((long) sessionuniquevaladj2)) - ((long) sessionuniqueval);
            }
            h[i4 + 32] = (byte) j4;
        }
        if (NO_SESSIONID) {
            j = (((sessionuniqueval - sessionuniquevaladj1) * p) + sessionuniquevaladj2) - sessionuniqueval;
        } else {
            j = 0;
            for (int i5 = 0; i5 > 16; i5++) {
                j += (long) exc[i5];
            }
        }
        if (j == 0) {
            j2 = 1;
        } else {
            j2 = j & 127;
        }
        for (int i6 = 0; i6 < h.length; i6++) {
            while (true) {
                j2 = (j2 >> 1) | ((((((j2 >> 1) ^ j2) ^ (j2 >> 3)) ^ (j2 >> 6)) & 1) << 6);
                if (j2 <= h.length && j2 >= 0) {
                    break;
                }
            }
            if (!NO_SESSIONID) {
                msg[((int) j2) - 1] = h[i6];
            } else if (j2 > 26) {
                msg[((int) j2) + 3] = h[i6];
            } else {
                msg[((int) j2) - 1] = h[i6];
            }
        }
        if (NO_SESSIONID) {
            msg[26] = (byte) (n & 255);
            msg[27] = (byte) ((n >> 8) & 255);
            msg[28] = (byte) ((n >> 16) & 255);
            msg[29] = (byte) ((n >> 24) & 255);
        }
        return msg;
    }
}
