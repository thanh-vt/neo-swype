package com.swype.android.connect.manager;

import android.content.Context;
import android.content.SharedPreferences;

/* JADX INFO: loaded from: classes.dex */
public class PreferencesManager {
    private static final String SWYPE_PRIVATE_PREFERENCES = "ConnectPrefs";
    private static final String SWYPE_PUBLIC_PREFERENCES = "ConnectPrefs";
    private Context ctx;

    public PreferencesManager(Context c) {
        this.ctx = c;
    }

    public SharedPreferences getPublicSettings() {
        return getPublicSettings(this.ctx);
    }

    public SharedPreferences getPrivateSettings() {
        return getPrivateSettings(this.ctx);
    }

    public static SharedPreferences getPublicSettings(Context c) {
        return c.getSharedPreferences("ConnectPrefs", 4);
    }

    public static SharedPreferences getPrivateSettings(Context c) {
        return c.getSharedPreferences("ConnectPrefs", 4);
    }
}
