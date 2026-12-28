package com.swype.android.connect.settings;

import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import com.swype.android.connect.manager.LanguageManager;
import com.swype.android.inputmethod.R;

/* JADX INFO: loaded from: classes.dex */
public class ManageLanguagesPreferenceActivity extends PreferenceActivity {
    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override // android.app.Activity
    protected void onResume() {
        Preference pref;
        super.onResume();
        PreferenceScreen root = getPreferenceScreen();
        if (root != null && root.getPreferenceCount() > 0) {
            root.removeAll();
        }
        addPreferencesFromResource(R.xml.managelanguagespreferences);
        String[] removeLangs = LanguageManager.getInstalledLanguages(getApplicationContext());
        if ((removeLangs == null || removeLangs.length <= 0) && (pref = findPreference("pref_manage_languages_remove_btn")) != null) {
            pref.setEnabled(false);
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
    }

    @Override // android.preference.PreferenceActivity
    public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {
        return super.onPreferenceTreeClick(preferenceScreen, preference);
    }
}
