package com.swype.android.connect.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.CheckBoxPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.webkit.WebView;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.manager.DeviceManager;
import com.swype.android.inputmethod.R;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public class ConnectPrivacyActivity extends PreferenceActivity {
    private static final int LEARNMODE_DIALOG = 2;
    private static final int PRIVACY_DIALOG = 1;

    @Override // android.app.Activity
    public void onRestart() {
        super.onRestart();
    }

    @Override // android.app.Activity
    public void onResume() {
        PreferenceScreen preferenceScreen = getPreferenceScreen();
        if (preferenceScreen != null) {
            preferenceScreen.removeAll();
        }
        addPreferencesFromResource(R.xml.connectprivacypreferences);
        SharedPreferences prefs = getSharedPreferences("ConnectPrefs", 4);
        boolean enableCollection = prefs.getBoolean(ConnectClient.ENABLE_DATA_COLLECTION_PREF, true);
        boolean allowedModifyPrivacy = Boolean.parseBoolean(DeviceManager.getSavedProperty(getApplicationContext(), DeviceManager.DEVICE_TRIAL_PREFERENCE));
        CheckBoxPreference enhanceSwypePreference = (CheckBoxPreference) findPreference("pref_enhance_swype");
        if (enhanceSwypePreference != null) {
            enhanceSwypePreference.setChecked(enableCollection);
            enhanceSwypePreference.setEnabled(!allowedModifyPrivacy);
        }
        super.onResume();
    }

    @Override // android.preference.PreferenceActivity
    public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {
        String prefKey = preference.getKey();
        if (prefKey.equals("pref_messages")) {
            Intent intent = new Intent("com.swype.android.connect.settings.MessagesPreferenceActivity");
            intent.addFlags(8388608);
            startActivity(intent);
            return true;
        }
        if (prefKey.equals("pref_connect_privacy")) {
            showDialog(1);
            return true;
        }
        if (prefKey.equals("pref_learn_more")) {
            showDialog(2);
            return true;
        }
        if (prefKey.equals("pref_enhance_swype")) {
            SharedPreferences prefs = getSharedPreferences("ConnectPrefs", 4);
            boolean checked = ((CheckBoxPreference) preference).isChecked();
            prefs.edit().putBoolean(ConnectClient.ENABLE_DATA_COLLECTION_PREF, checked).commit();
            return true;
        }
        return super.onPreferenceTreeClick(preferenceScreen, preference);
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id, Bundle args) {
        switch (id) {
            case 1:
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                WebView view = new WebView(this);
                try {
                    InputStream is = getResources().openRawResource(R.raw.privacy_policy);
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
                return builder.setTitle(R.string.pref_connect_privacy).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.ConnectPrivacyActivity.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        dialog.cancel();
                    }
                }).create();
            case 2:
                AlertDialog.Builder builder2 = new AlertDialog.Builder(this);
                WebView view2 = new WebView(this);
                try {
                    InputStream is2 = getResources().openRawResource(R.raw.learn_more);
                    int size2 = is2.available();
                    if (size2 > 0) {
                        byte[] bytes2 = new byte[size2];
                        is2.read(bytes2);
                        String data2 = new String(bytes2);
                        view2.loadData(data2, "text/html", "utf-8");
                        builder2.setView(view2);
                    }
                } catch (IOException e2) {
                }
                return builder2.setTitle(R.string.pref_connect_privacy).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.ConnectPrivacyActivity.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        dialog.cancel();
                    }
                }).create();
            default:
                return null;
        }
    }
}
