package com.swype.android.settings;

import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;
import com.swype.android.widget.Themes;

/* JADX INFO: loaded from: classes.dex */
public class WordSuggestionSetting extends PreferenceActivity {
    private static final String[] HWCL_PREFS = {SettingsManager.Key.autoCorrection.name(), SettingsManager.Key.showSuggestedWordMGD.name(), SettingsManager.Key.showSuggestedWordNonMGD.name()};
    private SwypeCore core;
    private String currentLang;
    private boolean isCoreStarted;

    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        startSwypeCore();
        this.isCoreStarted = true;
        Themes.setActivityTheme(this, this.core);
        super.onCreate(savedInstanceState);
    }

    @Override // android.app.Activity
    public void onRestart() {
        super.onRestart();
        if (!this.isCoreStarted) {
            startSwypeCore();
            this.isCoreStarted = true;
        }
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        ((SwypeApplication) getApplication()).getSettingsManager().loadSettings();
        updatePreferences(this.core.getMessageLanguage());
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        ((SwypeApplication) getApplication()).getSettingsManager().saveSettings();
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public void onStop() {
        super.onStop();
        if (this.isCoreStarted) {
            this.core.onDestroy();
            this.isCoreStarted = false;
        }
    }

    private void updatePreferences(String newLang) {
        Preference nwpPref;
        if (!newLang.equals(this.currentLang)) {
            if (this.currentLang != null) {
                getPreferenceScreen().removeAll();
            }
            this.currentLang = newLang;
            boolean useMgd = !this.core.getSettingBool(44, true) && this.core.isLanguageMGD(newLang);
            addPreferencesFromResource(useMgd ? R.xml.wordsuggestionpreference_mgd : R.xml.wordsuggestionpreference);
            boolean hwclEnabled = this.core.getSettingBool(42, true);
            if (!hwclEnabled) {
                String[] arr$ = HWCL_PREFS;
                for (String key : arr$) {
                    Preference hwclPref = findPreference(key);
                    if (hwclPref != null) {
                        getPreferenceScreen().removePreference(hwclPref);
                    }
                }
            }
            if ((!this.core.getSettingBool(6, false) || !this.core.getSettingBool(17, false)) && (nwpPref = findPreference(SettingsManager.Key.nextWordPrediction.name())) != null) {
                getPreferenceScreen().removePreference(nwpPref);
            }
        }
    }

    private void startSwypeCore() {
        this.core = ((SwypeApplication) getApplication()).getSwypeCore();
        this.core.onCreateDefault();
    }
}
