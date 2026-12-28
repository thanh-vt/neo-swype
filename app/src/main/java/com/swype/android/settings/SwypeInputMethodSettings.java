package com.swype.android.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;
import com.swype.android.widget.Themes;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class SwypeInputMethodSettings extends PreferenceActivity {
    private static final String ADDITIONAL_VERSION_STR_FILE = "versionupdate.txt";
    private static final int DIALOG_ERASE_UDB = 0;
    private static final int DIALOG_VERSION_COPYRIGHT = 1;
    private static final Map<String, String[]> LANG_EXCLUDED_PREFS = new HashMap();
    protected static final String LOGTAG = "SwypeInputMethodSettings";
    private static final String PREF_CONNECT = "connect_preference_activity";
    private static final String PREF_ERASE_UDB = "erase_udb";
    private static final String PREF_VERSION = "version";
    private static final String PREF_WORD_SUGGESTION = "WordSuggestionScreen";
    private SwypeApplication app;
    private boolean configKeyboardIsMovable;
    private SwypeCore core;
    private boolean hasNavigationBar;
    private boolean isCoreStarted;
    private boolean isHapticSupportedByDevice;
    private String versionSummary;

    static {
        LANG_EXCLUDED_PREFS.put("Arabic", new String[]{SettingsManager.Key.enableAutoCaps.name()});
        LANG_EXCLUDED_PREFS.put("Chinese", new String[]{SettingsManager.Key.autoSpaceCheck.name(), SettingsManager.Key.enableAutoCaps.name(), PREF_WORD_SUGGESTION});
        LANG_EXCLUDED_PREFS.put("Japanese", new String[]{SettingsManager.Key.autoSpaceCheck.name(), SettingsManager.Key.enableAutoCaps.name(), PREF_WORD_SUGGESTION});
        LANG_EXCLUDED_PREFS.put("Korean", new String[]{SettingsManager.Key.autoSpaceCheck.name(), SettingsManager.Key.enableAutoCaps.name()});
        LANG_EXCLUDED_PREFS.put("Persian", new String[]{SettingsManager.Key.enableAutoCaps.name()});
        LANG_EXCLUDED_PREFS.put("Thai", new String[]{SettingsManager.Key.autoSpaceCheck.name(), SettingsManager.Key.enableAutoCaps.name()});
        LANG_EXCLUDED_PREFS.put("Urdu", new String[]{SettingsManager.Key.enableAutoCaps.name()});
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        this.app = (SwypeApplication) getApplication();
        this.core = this.app.getSwypeCore();
        startSwypeCore();
        this.isCoreStarted = true;
        Themes.setActivityTheme(this, this.core);
        super.onCreate(savedInstanceState);
        this.isHapticSupportedByDevice = this.core.getSettingBool(85);
        this.configKeyboardIsMovable = this.core.getSettingBool(86);
        this.hasNavigationBar = this.core.getSettingBool(22, false);
        this.versionSummary = getVersionString();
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
        PreferenceScreen preferenceScreen = getPreferenceScreen();
        if (preferenceScreen != null) {
            preferenceScreen.removeAll();
        }
        this.app.getSettingsManager().loadSettings();
        this.app.initSettings();
        addPreferencesFromResource(R.xml.preferences);
        findPreference("version").setSummary(this.versionSummary);
        Preference connectSetting = findPreference(PREF_CONNECT);
        if (connectSetting != null) {
            if (!this.app.isConnect() || !this.core.getSettingBool(19, false)) {
                getPreferenceScreen().removePreference(connectSetting);
            } else if (!this.app.isConnectBound()) {
                connectSetting.setEnabled(false);
            }
        }
        Preference enableHapticFeedback = findPreference(SettingsManager.Key.enableHapticFeedback.name());
        Preference enableAudioFeedback = findPreference(SettingsManager.Key.enableAudioFeedback.name());
        Preference keyboardSize = findPreference(SettingsManager.Key.activeDisplay.name());
        Preference showWCWSetting = findPreference(SettingsManager.Key.showWCW.name());
        if (enableHapticFeedback != null) {
            if (!this.isHapticSupportedByDevice) {
                getPreferenceScreen().removePreference(enableHapticFeedback);
            } else {
                enableHapticFeedback.setEnabled(this.app.isHapticOn());
            }
        }
        if (this.configKeyboardIsMovable && keyboardSize != null) {
            getPreferenceScreen().removePreference(keyboardSize);
        }
        if (enableAudioFeedback != null) {
            enableAudioFeedback.setEnabled(!this.app.isSilentMode());
        }
        Preference showNavigationBarPreference = findPreference(SettingsManager.Key.showNavigationBar.name());
        if (showNavigationBarPreference != null && !this.hasNavigationBar) {
            getPreferenceScreen().removePreference(showNavigationBarPreference);
        }
        boolean hwclEnabled = this.core.getSettingBool(42, true);
        if (hwclEnabled && showWCWSetting != null) {
            getPreferenceScreen().removePreference(showWCWSetting);
        }
        String currentLanguage = this.app.getMessageLanguage(true);
        if (currentLanguage != null) {
            for (Map.Entry<String, String[]> entry : LANG_EXCLUDED_PREFS.entrySet()) {
                if (currentLanguage.startsWith(entry.getKey())) {
                    String[] arr$ = entry.getValue();
                    for (String prefKey : arr$) {
                        Preference preference = findPreference(prefKey);
                        if (preference != null) {
                            getPreferenceScreen().removePreference(preference);
                        }
                    }
                }
            }
        }
        if (!this.app.isConnect() && connectSetting != null) {
            getPreferenceScreen().removePreference(connectSetting);
        } else if (!this.app.isConnectBound() && connectSetting != null) {
            connectSetting.setEnabled(false);
        }
        ListPreference activeDisplay = (ListPreference) findPreference(SettingsManager.Key.activeDisplay.name());
        if (activeDisplay != null) {
            String skins = this.core.getSetting(109, null);
            if (skins != null) {
                String[] skinNames = skins.split(XMLResultsHandler.SEP_COMMA);
                String[] entryValues = new String[skinNames.length];
                for (int i = 0; i < entryValues.length; i++) {
                    entryValues[i] = String.valueOf(i);
                }
                activeDisplay.setTitle(R.string.pref_change_skin);
                activeDisplay.setSummary(R.string.pref_change_skin_desc);
                activeDisplay.setDialogTitle(R.string.pref_change_skin);
                activeDisplay.setEntries(skinNames);
                activeDisplay.setEntryValues(entryValues);
                return;
            }
            if (!this.core.getSettingBool(35, false)) {
                getPreferenceScreen().removePreference(activeDisplay);
            }
        }
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        this.app.getSettingsManager().saveSettings();
        if (this.core.getSettingBool(35, false) && !this.configKeyboardIsMovable) {
            ListPreference activeDisplay = (ListPreference) findPreference(SettingsManager.Key.activeDisplay.name());
            String activeDisplayChosen = activeDisplay.getValue();
            int valueAsInt = Integer.parseInt(activeDisplayChosen);
            Handler h = this.app.getHandler();
            if (h != null) {
                h.obtainMessage(23, Integer.valueOf(valueAsInt)).sendToTarget();
            }
        }
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public void onStop() {
        super.onStop();
        if (this.isCoreStarted) {
            this.core.onDestroy();
            this.isCoreStarted = false;
        }
    }

    @Override // android.preference.PreferenceActivity
    public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {
        String prefKey = preference.getKey();
        if (prefKey == null) {
            return false;
        }
        if (prefKey.equals(PREF_ERASE_UDB)) {
            safeShowDialog(0);
            return true;
        }
        if (prefKey.equals(PREF_CONNECT)) {
            Intent intent = new Intent("com.swype.android.connect.settings.ConnectPreferenceActivity");
            intent.addFlags(8388608);
            startActivity(intent);
            return true;
        }
        if (prefKey.equals("version")) {
            safeShowDialog(1);
            return true;
        }
        return super.onPreferenceTreeClick(preferenceScreen, preference);
    }

    private void safeShowDialog(int id) {
        try {
            showDialog(id);
        } catch (IllegalArgumentException ex) {
            Log.e(LOGTAG, "showDialog(" + id + ") failed.", ex);
        }
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id) {
        switch (id) {
            case 0:
                return new AlertDialog.Builder(this).setTitle(R.string.pref_erase_udb_title).setMessage(R.string.dlg_confirm_erase_udb).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.swype.android.settings.SwypeInputMethodSettings.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        SwypeInputMethodSettings.this.core.deleteAllUserWords();
                        SwypeInputMethodSettings.this.core.flushUserDatabase();
                    }
                }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).create();
            case 1:
                LayoutInflater inflater = LayoutInflater.from(this.app);
                View layout = inflater.inflate(R.layout.versiondialog, (ViewGroup) null);
                TextView versionNumber = (TextView) layout.findViewById(R.id.version_number);
                TextView swibNumber = (TextView) layout.findViewById(R.id.swib_number);
                TextView copyrightText = (TextView) layout.findViewById(R.id.copyright_text);
                versionNumber.setText(this.versionSummary);
                String swibText = this.core.getSwib();
                if (swibText != null) {
                    swibNumber.setText(swibText.toUpperCase());
                }
                String attributionText = this.core.getAttributionText();
                if (attributionText != null) {
                    copyrightText.setText(attributionText);
                }
                String title = getString(R.string.pref_about_title) + XMLResultsHandler.SEP_SPACE + getString(R.string.app_name);
                return new AlertDialog.Builder(this).setView(layout).setTitle(title).setPositiveButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).create();
            default:
                return null;
        }
    }

    private String getVersionString() {
        String v = this.core.getVersionString();
        try {
            InputStream is = getAssets().open("files/versionupdate.txt");
            try {
                byte[] result = new byte[is.available()];
                is.read(result);
                v = v + "." + new String(result);
            } finally {
                is.close();
            }
        } catch (IOException e) {
        }
        return v;
    }

    private void startSwypeCore() {
        this.core.onCreateDefault();
    }
}
