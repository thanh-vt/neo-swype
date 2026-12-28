package com.swype.android.connect.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.webkit.WebView;
import com.swype.android.connect.ConfigSetting;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.manager.DeviceManager;
import com.swype.android.connect.manager.LicenseManager;
import com.swype.android.inputmethod.R;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public class ConnectVersionActivity extends PreferenceActivity {
    private static final int TERMSOFUSE_DIALOG = 2;
    private static final int VERSION_DIALOG = 1;

    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.connectlicensepreferences);
    }

    @Override // android.app.Activity
    public void onRestart() {
        super.onRestart();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        loadSettings();
        updatePreferences();
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        saveSettings();
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public void onStop() {
        super.onStop();
    }

    private void updatePreferences() {
        findPreference("pref_license_status").setSummary(getConnectStatus());
        findPreference("pref_license_type").setSummary(getConnectLicenseType());
        findPreference("pref_swyper_id").setSummary(getConnectSwyperId());
    }

    private void loadSettings() {
    }

    private void saveSettings() {
    }

    @Override // android.preference.PreferenceActivity
    public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {
        String prefKey = preference.getKey();
        if (prefKey.equals("pref_terms_use")) {
            showDialog(2);
            return true;
        }
        if (prefKey.equals("pref_connect_version")) {
            showDialog(1);
            return true;
        }
        return super.onPreferenceTreeClick(preferenceScreen, preference);
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id, Bundle args) {
        switch (id) {
            case 1:
                return new AlertDialog.Builder(this).setTitle("Connect Version").setMessage(getConnectVersion()).setPositiveButton(android.R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.ConnectVersionActivity.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        dialog.cancel();
                    }
                }).create();
            case 2:
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                WebView view = new WebView(this);
                try {
                    InputStream is = getResources().openRawResource(R.raw.terms_use);
                    int size = is.available();
                    if (size > 0) {
                        byte[] bytes = new byte[size];
                        is.read(bytes);
                        String data = new String(bytes);
                        view.loadData(data, "text/html", "utf-8");
                        builder.setView(view);
                    }
                } catch (IOException e) {
                }
                return builder.setTitle(R.string.pref_connect_privacy).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.ConnectVersionActivity.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        dialog.cancel();
                    }
                }).create();
            default:
                return null;
        }
    }

    private String getConnectVersion() {
        return ConfigSetting.CONNECT_VERSION;
    }

    private String getConnectStatus() {
        SharedPreferences prefs = getSharedPreferences("ConnectPrefs", 0);
        String licenseToken = getString(R.string.connect_licence_unlicensed);
        String licenseStatus = prefs.getString("LICENSE_STATUS", ConnectManager.EMPTY);
        int licenseId = LicenseManager.isLicenseValid(prefs);
        if (licenseStatus.equals(LicenseManager.LICENSE_STATUS_DISABLED)) {
            String licenseToken2 = getString(R.string.connect_licence_terminated);
            return licenseToken2;
        }
        if (licenseId == 2) {
            String licenseToken3 = getString(R.string.connect_licence_unlicensed);
            return licenseToken3;
        }
        if (licenseId == 1) {
            String licenseToken4 = getString(R.string.connect_licence_licenced);
            return licenseToken4;
        }
        return licenseToken;
    }

    private String getConnectLicenseType() {
        String licenseType = getString(R.string.connect_license_type_commercial);
        boolean isTrial = Boolean.parseBoolean(DeviceManager.getSavedProperty(getApplicationContext(), DeviceManager.DEVICE_TRIAL_PREFERENCE));
        if (isTrial) {
            String licenseType2 = getString(R.string.connect_license_type_beta);
            return licenseType2;
        }
        return licenseType;
    }

    private String getConnectSwyperId() {
        String swyperId = DeviceManager.getSavedSwyperId(getApplicationContext());
        return swyperId;
    }
}
