package com.nuance.nmdp.speechkit.oem;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.telephony.TelephonyManager;
import com.nuance.nmsp.client.sdk.common.defines.NMSPDefines;
import com.nuance.nmsp.client.sdk.components.resource.common.ResourceUtil;
import java.io.UnsupportedEncodingException;
import java.util.Calendar;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class OemConfig {
    private final Context _appContext;
    private boolean _emulator = Build.PRODUCT.equals("sdk");

    public OemConfig(Object appContext) {
        this._appContext = (Context) appContext;
    }

    public String carrier() {
        TelephonyManager telephony = (TelephonyManager) this._appContext.getSystemService("phone");
        String carrier = telephony.getNetworkOperatorName();
        if (carrier == null || carrier.length() == 0) {
            return "carrier";
        }
        return carrier;
    }

    public String defaultLanguage() {
        String lang;
        Locale l = Locale.getDefault();
        if (l == null || (lang = l.toString()) == null || lang.length() <= 0) {
            return null;
        }
        return lang;
    }

    public String model() {
        return Build.MODEL;
    }

    public String os() {
        return Build.VERSION.RELEASE;
    }

    public String locale() {
        String c;
        Locale l = Locale.getDefault();
        if (l == null || (c = l.getCountry()) == null || c.length() <= 0) {
            return null;
        }
        return c;
    }

    public String networkType() {
        String name;
        ConnectivityManager cm = (ConnectivityManager) this._appContext.getSystemService("connectivity");
        NetworkInfo ni = cm.getActiveNetworkInfo();
        if (ni == null || (name = ni.getTypeName()) == null || name.length() <= 0) {
            return null;
        }
        return ni.getTypeName();
    }

    public String uid() {
        String uid = ResourceUtil.getUniqueID(this._appContext);
        if (uid == null || uid.length() != 0) {
            return uid;
        }
        return null;
    }

    public NMSPDefines.Codec recorderCodec() {
        AudioManager am = (AudioManager) this._appContext.getSystemService("audio");
        return (am.isBluetoothScoOn() || this._emulator) ? NMSPDefines.Codec.SPEEX_8K : NMSPDefines.Codec.SPEEX_16K;
    }

    public NMSPDefines.Codec playerCodec() {
        AudioManager am = (AudioManager) this._appContext.getSystemService("audio");
        return am.isBluetoothScoOn() ? NMSPDefines.Codec.SPEEX_8K : NMSPDefines.Codec.SPEEX_16K;
    }

    /* JADX WARN: Code duplicated, block: B:14:0x002f  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:14:0x002f -> B:15:0x0013). Please report as a decompilation issue!!! */
    public byte[] appName() {
        byte[] bytes;
        try {
            ApplicationInfo info = this._appContext.getApplicationInfo();
            if (info.name != null) {
                bytes = info.name.getBytes("UTF-8");
            } else if (info.packageName != null) {
                String[] parts = info.packageName.split(".");
                if (parts.length > 1) {
                    bytes = parts[parts.length - 1].getBytes("UTF-8");
                } else {
                    bytes = new byte[0];
                }
            } else {
                bytes = new byte[0];
            }
        } catch (UnsupportedEncodingException e) {
        }
        return bytes;
    }

    public byte[] packageName() {
        try {
            ApplicationInfo info = this._appContext.getApplicationInfo();
            if (info.packageName != null) {
                return info.packageName.getBytes("UTF-8");
            }
        } catch (UnsupportedEncodingException e) {
        }
        return new byte[0];
    }

    public int seconds() {
        return Calendar.getInstance().get(13);
    }

    public int milliseconds() {
        return Calendar.getInstance().get(14);
    }

    public String defaultApn() {
        return null;
    }
}
