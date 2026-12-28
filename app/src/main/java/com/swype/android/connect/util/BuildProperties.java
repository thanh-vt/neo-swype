package com.swype.android.connect.util;

import android.os.Build;
import android.telephony.TelephonyManager;
import android.view.Display;
import android.view.WindowManager;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.manager.DeviceManager;
import com.swype.android.connect.manager.LanguageManager;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.TimeZone;

/* JADX INFO: loaded from: classes.dex */
public class BuildProperties {
    public static final String SWIB = "SWIB";
    private WeakReference<ConnectClient> context;
    public static final String SWYPE_VERSION = "SWYPE_VERSION";
    public static final String[] DEVICE_PROPERTIES = {"ID", "PRODUCT", "DEVICE", "BOARD", "MANUFACTURER", "BRAND", "MODEL", "SWYPE_OEM_NAME", "SWYPE_PROJECT_NAME", "IMEI", "SERIAL", "ANDROID_ID", "OS_VERSION", SWYPE_VERSION, "SCREENTYPE", "LANGUAGES", DeviceManager.DEVICE_PREFERENCE, "BOOTLOADER", "CPU_ABI", "CPU_ABI2", "DISPLAY", "FINGERPRINT", "HARDWARE", "RADIO", "TAGS", "TYPE", "TIMEZONE", "SWIB", DeviceManager.SWYPER_ID_PREFERENCE, LanguageManager.USER_LANGUAGES_PREF, "SWYPE_PRIVACY_ENABLED", "SWYPE_BUILD_TYPE", "TRIAL"};

    public BuildProperties(ConnectClient ctx) {
        this.context = new WeakReference<>(ctx);
    }

    protected static String getCompatibilityDeviceProperty(String prop) {
        try {
            Field field = Build.class.getDeclaredField(prop);
            field.setAccessible(true);
            return field.get(Build.class).toString();
        } catch (Exception e) {
            return null;
        }
    }

    protected String getDeviceProperty(String name) {
        if (name.equals("ID")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("PRODUCT")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("DEVICE")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("BOARD")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("MANUFACTURER")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("BRAND")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("MODEL")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("BOOTLOADER")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("CPU_ABI")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("CPU_ABI2")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("DISPLAY")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("FINGERPRINT")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("HARDWARE")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("RADIO")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("TAGS")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("TYPE")) {
            return getCompatibilityDeviceProperty(name);
        }
        if (name.equals("IMEI")) {
            if (this.context.get() != null) {
                try {
                    TelephonyManager manager = (TelephonyManager) this.context.get().getApplicationContext().getSystemService("phone");
                    return manager != null ? manager.getDeviceId() : "000000000000000";
                } catch (Throwable e) {
                    return "000000000000000";
                }
            }
        } else {
            if (name.equals("SERIAL")) {
                return getCompatibilityDeviceProperty(name);
            }
            if (name.equals("ANDROID_ID")) {
                return "android_id";
            }
            if (name.equals(SWYPE_VERSION)) {
                if (this.context.get() != null) {
                    return this.context.get().getSwypeVersion();
                }
            } else {
                if (name.equals("OS_VERSION")) {
                    return Build.VERSION.RELEASE;
                }
                if (name.equals("SCREENTYPE")) {
                    if (this.context.get() != null) {
                        WindowManager wm = (WindowManager) this.context.get().getApplicationContext().getSystemService("window");
                        Display display = wm.getDefaultDisplay();
                        ScreenType screen = ScreenType.fromDimension(display.getWidth(), display.getHeight());
                        return screen.getName();
                    }
                } else if (name.equals("LANGUAGES")) {
                    if (this.context.get() != null) {
                        return this.context.get().getLanguagesAvailable();
                    }
                } else if (name.equals("SWIB")) {
                    if (this.context.get() != null) {
                        return this.context.get().getSwib();
                    }
                } else {
                    if (name.equals(DeviceManager.DEVICE_PREFERENCE)) {
                        String id = getEncryptedPreference(DeviceManager.DEVICE_PREFERENCE, null);
                        return id;
                    }
                    if (name.equals("TRIAL")) {
                        if (this.context.get().getTrialStatus()) {
                            return "True";
                        }
                        return "False";
                    }
                    if (name.equals("TIMEZONE")) {
                        Calendar cal = Calendar.getInstance();
                        TimeZone tz = cal.getTimeZone();
                        return tz.getID();
                    }
                    if (name.equals(DeviceManager.SWYPER_ID_PREFERENCE)) {
                        String id2 = getEncryptedPreference(DeviceManager.SWYPER_ID_PREFERENCE, null);
                        return id2;
                    }
                    if (name.equals(LanguageManager.USER_LANGUAGES_PREF)) {
                        String langs = getEncryptedPreference(LanguageManager.USER_LANGUAGES_PREF, null);
                        return langs;
                    }
                    if (name.equals("SWYPE_PRIVACY_ENABLED")) {
                        return null;
                    }
                    if (name.equals("SWYPE_BUILD_TYPE")) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    private String getEncryptedPreference(String pref, String defaultValue) {
        ConnectClient client = this.context.get();
        if (client == null) {
            return defaultValue;
        }
        String returnVal = client.getEncryptedPreference(pref, defaultValue);
        return returnVal;
    }

    public HashMap<String, String> getDeviceProperties() {
        HashMap<String, String> deviceProperties = new HashMap<>();
        String[] arr$ = DEVICE_PROPERTIES;
        for (String prop : arr$) {
            String deviceProperty = getDeviceProperty(prop);
            deviceProperties.put(prop, deviceProperty);
        }
        return deviceProperties;
    }

    public String[] compareDeviceProperties(HashMap<String, String> oldProperties, String[] whichProperties, boolean skipAirplaneModeProps) {
        ArrayList<String> differentProperties = new ArrayList<>();
        if (whichProperties == null || whichProperties.length == 0) {
            whichProperties = DEVICE_PROPERTIES;
        }
        HashMap<String, String> currentDeviceProperties = getDeviceProperties();
        if (oldProperties != null) {
            String[] arr$ = whichProperties;
            for (String prop : arr$) {
                if (currentDeviceProperties.get(prop) == null) {
                    if ((!prop.equals("IMEI") || (prop.equals("IMEI") && !skipAirplaneModeProps)) && oldProperties.get(prop) != null) {
                        differentProperties.add(prop);
                    }
                } else if (!oldProperties.containsKey(prop) || !currentDeviceProperties.get(prop).equals(oldProperties.get(prop))) {
                    differentProperties.add(prop);
                }
            }
        }
        return (String[]) differentProperties.toArray(new String[differentProperties.size()]);
    }
}
