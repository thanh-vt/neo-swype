package com.swype.android.connect.settings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.CheckBoxPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.manager.MessageManager;
import com.swype.android.connect.util.FilePreference;
import com.swype.android.inputmethod.R;

/* JADX INFO: loaded from: classes.dex */
public class ConnectPreferenceActivity extends PreferenceActivity {
    @Override // android.app.Activity
    protected void onResume() {
        PreferenceScreen preferenceScreen = getPreferenceScreen();
        if (preferenceScreen != null) {
            preferenceScreen.removeAll();
        }
        addPreferencesFromResource(R.xml.connectpreferences);
        setInboxCount();
        boolean enableConnection = FilePreference.readBoolPreference(getApplicationContext(), "ENABLE_DATA_CONNECTION_PREF", true);
        CheckBoxPreference pref = (CheckBoxPreference) findPreference("pref_connect_enable_data_connection");
        if (pref != null) {
            pref.setChecked(enableConnection);
        }
        super.onResume();
    }

    @Override // android.preference.PreferenceActivity
    public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {
        String prefKey = preference.getKey();
        if (prefKey.equals("pref_messages")) {
            Intent intent = new Intent(MessageManager.INTENT_MESSAGE);
            intent.addFlags(8388608);
            startActivity(intent);
            return true;
        }
        if (prefKey.equals("pref_version")) {
            Intent intent2 = new Intent("com.swype.android.connect.settings.ConnectVersionActivity");
            intent2.addFlags(8388608);
            startActivity(intent2);
            return true;
        }
        if (prefKey.equals("pref_privacy")) {
            Intent intent3 = new Intent("com.swype.android.connect.settings.ConnectPrivacyActivity");
            intent3.addFlags(8388608);
            startActivity(intent3);
            return true;
        }
        if (prefKey.equals("pref_connect_enable_data_connection")) {
            boolean checked = ((CheckBoxPreference) preference).isChecked();
            FilePreference.saveBoolPreference(getApplicationContext(), "ENABLE_DATA_CONNECTION_PREF", checked);
            Intent i = new Intent(ConnectClient.REFRESH_CONNECTION_DATA_INTENT);
            sendBroadcast(i);
            return true;
        }
        if (prefKey.equals("pref_refresh")) {
            Intent i2 = new Intent(ConnectClient.REFRESH_CONNECTION_INTENT);
            i2.setPackage(getPackageName());
            startService(i2);
            return true;
        }
        return super.onPreferenceTreeClick(preferenceScreen, preference);
    }

    private void setInboxCount() {
        Preference inboxPref = findPreference("pref_messages");
        String inboxMsg = getResources().getString(R.string.pref_connect_messages);
        SharedPreferences prefs = getSharedPreferences("ConnectPrefs", 0);
        int messageCount = MessageManager.loadSystemMessages(prefs).size();
        if (messageCount > 0) {
            inboxMsg = inboxMsg + " (" + messageCount + ")";
        }
        inboxPref.setTitle(inboxMsg);
    }
}
