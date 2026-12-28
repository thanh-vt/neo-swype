package com.swype.android.security;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.telephony.TelephonyManager;
import android.util.Log;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.inputmethod.SwypeApplication;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/* JADX INFO: loaded from: classes.dex */
public class License {
    public static final String DEVICE_STATUS_DISABLED = "DISABLED";
    public static final String DEVICE_STATUS_ENABLED = "ENABLED";
    private static final int LICENSE_CHECK_INITIAL_WAIT_MSEC = 10000;
    private static final int LICENSE_CHECK_SUBSEQUENT_WAIT_MSEC = 5000;
    private static final int LICENSE_INVALID = 0;
    private static final int LICENSE_UNKNOWN = 2;
    private static final int LICENSE_VALID = 1;
    private static final int MAX_DELAYED_PROPERTY_CHECK = 5;
    public static final String SWYPE_SWIB = "SWIB";
    private static final String publicKeyExponent = "10001";
    private static final String publicKeyModulus = "b62a557144ca38d42e69cb430a08d629066fc687713ec7c11c2825369a48b97756d7eb958d7b4eef9786a2467bccfa4dae228709b12efcfadaf8fea6dd149df77db523fd41758a0ca7de1d6765936960b6bcaaaac8029d9214983a19298318dfe4289f1dc8978ee49a158ec3fdf44fd44617444576d288c0c9289a7bcec6f6c5";
    private Map<String, String> properties = new HashMap();
    public static final String SWYPE_OEM_NAME = "com.swype.android.oem";
    public static final String SWYPE_PROJECT_NAME = "com.swype.android.project";
    public static final String DEVICE_ID = "device_id";
    public static final String DEVICE_SERIAL = "device_serial";
    public static final String DEVICE_ANDROID_ID = "device_android_id";
    private static final String[] DEVICE_PROPERTIES = {"android.os.Build.ID", "android.os.Build.PRODUCT", "android.os.Build.DEVICE", "android.os.Build.BOARD", "android.os.Build.BRAND", "android.os.Build.MODEL", "android.os.Build.DISPLAY", SWYPE_OEM_NAME, SWYPE_PROJECT_NAME, DEVICE_ID, DEVICE_SERIAL, DEVICE_ANDROID_ID, "SWIB"};
    public static final String DEVICE_STATUS = "DEVICE_STATUS";
    private static final String[] OTHER_KNOWN_PROPERTIES = {"LANGUAGES", "LICENSE_EXPIRATION", "LICENSE_CHECK_THRESHOLD", DEVICE_STATUS};
    private static int delayed_property_check_count = 0;

    private License() {
    }

    public void onDestroy(Context context) {
    }

    private void addProperty(String name, String value) {
        this.properties.put(name, value);
    }

    public String getProperty(String name) {
        return this.properties.get(name);
    }

    public static License createFromString(String rawText) {
        BufferedReader bufReader = new BufferedReader(new StringReader(rawText));
        try {
            License license = new License();
            while (true) {
                String line = bufReader.readLine();
                if (line == null) {
                    return license;
                }
                int posOfEqual = line.indexOf(61);
                if (posOfEqual >= 0) {
                    String name = line.substring(0, posOfEqual).trim();
                    String value = line.substring(posOfEqual + 1).trim();
                    license.addProperty(name, value);
                }
            }
        } catch (IOException e) {
            return null;
        }
    }

    public static License createFromDigest(byte[] digest) {
        byte[] message = decrypt(digest);
        if (message != null) {
            return createFromString(new String(message));
        }
        return null;
    }

    public String toString() {
        StringBuffer buf = new StringBuffer();
        for (String key : this.properties.keySet()) {
            buf.append(key).append("=").append(this.properties.get(key)).append("\n");
        }
        return buf.toString();
    }

    public boolean isValid(Context context) {
        SwypeApplication app = (SwypeApplication) context.getApplicationContext();
        Handler handler = app.getHandler();
        boolean doDelayCheck = false;
        for (String propertyName : this.properties.keySet()) {
            if (isValidProperty(context, propertyName, this.properties.get(propertyName)) == 0) {
                if (canPropertyCheckDelayed(propertyName) && delayed_property_check_count < 5) {
                    if (app.isInAirplaneMode() && handler != null) {
                        handler.sendEmptyMessage(33);
                        return true;
                    }
                    doDelayCheck = true;
                    break;
                }
                return false;
            }
        }
        if (!doDelayCheck) {
            return true;
        }
        delayed_property_check_count++;
        if (handler != null) {
            handler.sendEmptyMessageDelayed(17, delayed_property_check_count > 0 ? 5000L : 10000L);
        }
        return true;
    }

    private int isValidProperty(Context context, String propertyName, String propertyValue) {
        String[] arr$ = DEVICE_PROPERTIES;
        for (String prop : arr$) {
            if (propertyName.equals(prop)) {
                String deviceProperty = getDeviceProperty(context, propertyName);
                return (deviceProperty == null || !propertyValue.equals(deviceProperty)) ? 0 : 1;
            }
        }
        String[] arr$2 = OTHER_KNOWN_PROPERTIES;
        for (String prop2 : arr$2) {
            if (propertyName.equals(prop2)) {
                return 2;
            }
        }
        return 0;
    }

    private String getDeviceProperty(Context context, String name) {
        if (name.equals("android.os.Build.ID")) {
            return Build.ID;
        }
        if (name.equals("android.os.Build.PRODUCT")) {
            return Build.PRODUCT;
        }
        if (name.equals("android.os.Build.DEVICE")) {
            return Build.DEVICE;
        }
        if (name.equals("android.os.Build.DISPLAY")) {
            return Build.DISPLAY;
        }
        if (name.equals("android.os.Build.BOARD")) {
            return Build.BOARD;
        }
        if (name.equals("android.os.Build.BRAND")) {
            return Build.BRAND;
        }
        if (name.equals("android.os.Build.MODEL")) {
            return Build.MODEL;
        }
        if (name.equals(DEVICE_ID)) {
            try {
                Context ctx = context.getApplicationContext();
                TelephonyManager manager = (TelephonyManager) ctx.getSystemService("phone");
                return manager != null ? manager.getDeviceId() : "000000000000000";
            } catch (Throwable e) {
                return "000000000000000";
            }
        }
        if (name.equals(DEVICE_SERIAL)) {
            try {
                Field serialField = Build.class.getDeclaredField("SERIAL");
                serialField.setAccessible(true);
                return serialField.get(Build.class).toString();
            } catch (Exception e) {
            }
        } else {
            if (name.equals(DEVICE_ANDROID_ID)) {
                return "android_id";
            }
            if (name.equals("SWIB")) {
                SwypeApplication app = (SwypeApplication) context.getApplicationContext();
                if (app.getSwypeCore() != null) {
                    return app.getSwypeCore().getSwib();
                }
            }
        }
        return null;
    }

    private boolean canPropertyCheckDelayed(String property) {
        return property.equals(DEVICE_ID);
    }

    public static final byte[] decrypt(byte[] message) {
        byte[] raw_aeskey;
        byte[] aesKey = decryptAESKey(message);
        if (aesKey != null && (raw_aeskey = strToBytes(new String(aesKey))) != null) {
            SecretKeySpec skeySpec = new SecretKeySpec(raw_aeskey, "AES");
            try {
                Cipher cipher = Cipher.getInstance("AES");
                cipher.init(2, skeySpec);
                byte[] cipherData = cipher.doFinal(message, 128, message.length - 128);
                return cipherData;
            } catch (Exception e) {
            }
        }
        return null;
    }

    private static byte[] decryptAESKey(byte[] message) {
        BigInteger modulus = new BigInteger(publicKeyModulus, 16);
        BigInteger exponent = new BigInteger(publicKeyExponent, 16);
        RSAPublicKeySpec keySpec = new RSAPublicKeySpec(modulus, exponent);
        try {
            KeyFactory fact = KeyFactory.getInstance("RSA");
            PublicKey pubKey = fact.generatePublic(keySpec);
            Cipher cipher = Cipher.getInstance("RSA/ECB/Pkcs1Padding");
            cipher.init(2, pubKey);
            byte[] cipherData = cipher.doFinal(message, 0, 128);
            return cipherData;
        } catch (Exception e) {
            return null;
        }
    }

    public static String bytesToStr(byte[] data) {
        StringBuffer hexString = new StringBuffer();
        for (byte b : data) {
            hexString.append(toHex(b & 255));
        }
        return hexString.toString();
    }

    public static byte[] strToBytes(String data) {
        byte[] result = new byte[data.length() / 2];
        for (int i = 0; i < data.length(); i += 2) {
            try {
                String num = data.substring(i, i + 2);
                int high = Integer.parseInt(num, 16);
                result[i / 2] = (byte) (high & 255);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return result;
    }

    public static String toHex(int d) {
        String hex = Integer.toHexString(d);
        return d < 16 ? "0" + hex : hex;
    }

    public static final String md5(byte[] bytes) {
        if (bytes == null) {
            return ConnectManager.EMPTY;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            digest.update(bytes);
            byte[] messageDigest = digest.digest();
            StringBuffer hexString = new StringBuffer();
            for (int i = 0; i < messageDigest.length; i++) {
                String b = Integer.toHexString(messageDigest[i] & 255);
                if ((messageDigest[i] & 255) < 16) {
                    b = "0" + b;
                }
                hexString.append(b);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            Log.d(ConfigSetting.LOGTAG, "Error getting the md5!!");
            return ConnectManager.EMPTY;
        }
    }
}
