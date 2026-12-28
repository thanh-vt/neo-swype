package com.swype.android.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.preference.CheckBoxPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;
import com.swype.android.service.SwypeConnect;
import com.swype.android.widget.Themes;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

/* JADX INFO: loaded from: classes.dex */
public class SwypeInputMethodSettingsLanguages extends PreferenceActivity implements Preference.OnPreferenceChangeListener, SwypeConnect.ConnectionListener, ProgressBarPreference.SettingsStore {
    public static final String EXTRA_CHOOSE_CURRENT = "choose_current";
    private static HashMap<String, Integer> downloadLanguages = new HashMap<>();
    private SwypeApplication app;
    private ListPreference choiceList;
    private SwypeCore core;
    private String currentDownload;
    private String currentLanguage;
    private boolean hasInternet;
    private boolean isCoreStarted;
    private PreferenceGroup langGroup;
    private final IntentFilter filter = new IntentFilter("com.swype.android.connect.DownloadLanguageProgress");
    private HashMap<String, String> status = new HashMap<>();
    private final BroadcastReceiver mProgressReceiver = new BroadcastReceiver() { // from class: com.swype.android.settings.SwypeInputMethodSettingsLanguages.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String lang = intent.getStringExtra("Language");
            if (lang != null) {
                Integer progress = Integer.valueOf(intent.getIntExtra("Progress", 0));
                if (progress.intValue() <= 100 || !SwypeInputMethodSettingsLanguages.downloadLanguages.containsKey(lang)) {
                    SwypeInputMethodSettingsLanguages.downloadLanguages.put(lang, progress);
                } else {
                    SwypeInputMethodSettingsLanguages.downloadLanguages.remove(lang);
                }
            }
            if (SwypeInputMethodSettingsLanguages.this.currentDownload == null || lang == null || !SwypeInputMethodSettingsLanguages.downloadLanguages.containsKey(lang) || !SwypeInputMethodSettingsLanguages.this.currentDownload.equals(lang)) {
                SwypeInputMethodSettingsLanguages.this.setupPreferences();
                return;
            }
            try {
                Preference pref = SwypeInputMethodSettingsLanguages.this.findPreference(lang);
                if (pref != null && (pref instanceof ProgressBarPreference)) {
                    ProgressBarPreference progressPref = (ProgressBarPreference) pref;
                    progressPref.setProgress(((Integer) SwypeInputMethodSettingsLanguages.downloadLanguages.get(lang)).intValue());
                }
            } catch (Exception e) {
            }
        }
    };
    private final SwypeConnect.ConnectivityCheckReceiver mConnectivityReceiver = new SwypeConnect.ConnectivityCheckReceiver(this, this);
    private final BroadcastReceiver mRefreshReceiver = new BroadcastReceiver() { // from class: com.swype.android.settings.SwypeInputMethodSettingsLanguages.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            SwypeInputMethodSettingsLanguages.this.setupPreferences();
        }
    };
    final int NEED_CELLULAR_DATA = 1;

    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        this.app = (SwypeApplication) getApplication();
        this.core = this.app.getSwypeCore();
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
        populateLanguages();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        registerReceiver(this.mProgressReceiver, this.filter);
        registerReceiver(this.mConnectivityReceiver, SwypeConnect.ConnectivityCheckReceiver.filter);
        registerReceiver(this.mRefreshReceiver, SwypeConnect.refreshFilter);
        this.hasInternet = SwypeConnect.checkInternetStatus(this);
        setupPreferences();
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        unregisterReceiver(this.mProgressReceiver);
        unregisterReceiver(this.mConnectivityReceiver);
        unregisterReceiver(this.mRefreshReceiver);
        persistInactiveLanguages();
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public void onStop() {
        super.onStop();
        if (this.isCoreStarted) {
            this.core.onDestroy();
            this.isCoreStarted = false;
        }
    }

    /* JADX WARN: Code duplicated, block: B:46:0x021c  */
    /* JADX WARN: Code duplicated, block: B:48:0x026c  */
    protected void populateLanguages() {
        CheckBoxPreference check;
        String[] removingLangs;
        this.currentLanguage = this.app.getMessageLanguage(true);
        SwypeCore.LanguageList langList = getLanguageList();
        int numLangs = langList.langNames.length;
        List<CharSequence> entryList = new ArrayList<>();
        List<CharSequence> valueList = new ArrayList<>();
        for (int i = 0; i < numLangs; i++) {
            if (langList.isActive[i]) {
                entryList.add(langList.langDisplayNames[i]);
                valueList.add(langList.langNames[i]);
            }
        }
        this.choiceList.setEntries((CharSequence[]) entryList.toArray(new CharSequence[0]));
        this.choiceList.setEntryValues((CharSequence[]) valueList.toArray(new CharSequence[0]));
        this.choiceList.setValue(this.currentLanguage);
        this.choiceList.setTitle((CharSequence) null);
        this.langGroup.removeAll();
        this.status = SwypeConnect.getDownloadingLanguagesStatus(getApplicationContext());
        if (this.status != null) {
            for (String lang : this.status.keySet()) {
                Preference pref = new Preference(this);
                if (this.hasInternet) {
                    String langStatus = this.status.get(lang);
                    if (langStatus.equals(SwypeConnect.LANGUAGE_STATUS_DOWNLOADING)) {
                        ProgressBarPreference progress = new ProgressBarPreference(this);
                        progress.setStore(this);
                        progress.setMax(100);
                        if (downloadLanguages.containsKey(lang)) {
                            progress.setProgress(downloadLanguages.get(lang).intValue());
                        } else {
                            progress.setProgress(0);
                        }
                        pref = progress;
                        this.currentDownload = lang;
                    } else if (langStatus.equals(SwypeConnect.LANGUAGE_STATUS_INSTALLING)) {
                        pref.setSummary(R.string.settings_connect_language_download_installing);
                    } else {
                        pref.setSummary(R.string.settings_connect_language_download_queued);
                    }
                } else {
                    pref.setSummary(R.string.settings_connect_internet_required_install);
                }
                String name = this.core.getDisplayNameFromLanguage(lang);
                if (name == null) {
                    name = lang;
                }
                pref.setKey(lang);
                pref.setTitle(name);
                this.langGroup.addPreference(pref);
            }
        } else {
            downloadLanguages.clear();
        }
        Set<String> removingLangsList = null;
        SwypeConnect connect = this.app.getConnect();
        if (connect != null && (removingLangs = SwypeConnect.getLanguagesBeingRemoved(getApplicationContext())) != null) {
            removingLangsList = new HashSet<>();
            for (String str : removingLangs) {
                removingLangsList.add(str);
            }
        }
        for (int i2 = 0; i2 < numLangs; i2++) {
            if (removingLangsList == null) {
                check = new CheckBoxPreference(this);
                check.setPersistent(false);
                check.setKey(langList.langNames[i2]);
                check.setTitle(langList.langDisplayNames[i2]);
                check.setChecked(langList.isActive[i2]);
                check.setOnPreferenceChangeListener(this);
                if (langList.langNames[i2].equals(this.currentLanguage)) {
                    check.setEnabled(false);
                    check.setSummary(R.string.pref_current_active_language_summary);
                    this.choiceList.setTitle(check.getTitle());
                }
                this.langGroup.addPreference(check);
            } else if (removingLangsList.contains(langList.langNames[i2])) {
                Preference pref2 = new Preference(this);
                pref2.setKey(langList.langNames[i2]);
                pref2.setTitle(langList.langDisplayNames[i2]);
                pref2.setSummary(R.string.settings_connect_language_remove_inprogress);
                this.langGroup.addPreference(pref2);
            } else {
                check = new CheckBoxPreference(this);
                check.setPersistent(false);
                check.setKey(langList.langNames[i2]);
                check.setTitle(langList.langDisplayNames[i2]);
                check.setChecked(langList.isActive[i2]);
                check.setOnPreferenceChangeListener(this);
                if (langList.langNames[i2].equals(this.currentLanguage)) {
                    check.setEnabled(false);
                    check.setSummary(R.string.pref_current_active_language_summary);
                    this.choiceList.setTitle(check.getTitle());
                }
                this.langGroup.addPreference(check);
            }
        }
    }

    @Override // android.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (preference == this.choiceList) {
            persistInactiveLanguages();
            this.currentLanguage = (String) newValue;
            this.app.setMessageLanguage(this.currentLanguage);
            this.choiceList.setTitle((CharSequence) null);
            int count = this.langGroup.getPreferenceCount();
            for (int i = 0; i < count; i++) {
                if (this.langGroup.getPreference(i) instanceof CheckBoxPreference) {
                    CheckBoxPreference check = (CheckBoxPreference) this.langGroup.getPreference(i);
                    if (check.getKey().equals(this.currentLanguage)) {
                        check.setEnabled(false);
                        check.setSummary(R.string.pref_current_active_language_summary);
                        this.choiceList.setTitle(check.getTitle());
                    } else {
                        check.setEnabled(true);
                        check.setSummary((CharSequence) null);
                    }
                }
            }
        } else {
            List<CharSequence> entryList = new ArrayList<>();
            List<CharSequence> valueList = new ArrayList<>();
            int count2 = this.langGroup.getPreferenceCount();
            for (int i2 = 0; i2 < count2; i2++) {
                if (this.langGroup.getPreference(i2) instanceof CheckBoxPreference) {
                    CheckBoxPreference check2 = (CheckBoxPreference) this.langGroup.getPreference(i2);
                    if (check2.isChecked() != (preference == check2)) {
                        entryList.add(check2.getTitle());
                        valueList.add(check2.getKey());
                    }
                }
            }
            this.choiceList.setEntries((CharSequence[]) entryList.toArray(new CharSequence[0]));
            this.choiceList.setEntryValues((CharSequence[]) valueList.toArray(new CharSequence[0]));
            this.choiceList.setValue(this.currentLanguage);
        }
        return true;
    }

    @Override // android.preference.PreferenceActivity
    public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {
        SwypeConnect connect = this.app.getConnect();
        if (preference != null && this.status != null && this.status.containsKey(preference.getKey())) {
            return false;
        }
        if (preference != null && preference.getKey().equals("pref_download_languages")) {
            if (connect != null) {
                connect.startConnectImmediately();
            }
            if (this.hasInternet) {
                Intent intent = new Intent(SwypeConnect.DOWNLOAD_LANGUAGE_ACTIVITY);
                startActivity(intent);
            } else {
                showDialog(1);
            }
            return true;
        }
        if (((preference instanceof ProgressBarPreference) || (!(preference instanceof CheckBoxPreference) && !preference.getKey().equals("pref_manage_languages") && !preference.getKey().equals("pref_language_choice_list"))) && !this.hasInternet && !SwypeConnect.isDataConnectionPermitted(getApplicationContext())) {
            showDialog(1);
        }
        return super.onPreferenceTreeClick(preferenceScreen, preference);
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id) {
        switch (id) {
            case 1:
                AlertDialog alertDialog = new AlertDialog.Builder(this).create();
                alertDialog.setTitle(R.string.settings_connect_nowifi_message_title);
                String msg = getResources().getString(R.string.settings_connect_nowifi_message_content);
                alertDialog.setMessage(msg);
                String msg2 = getResources().getString(android.R.string.ok);
                alertDialog.setButton(-1, msg2, new DialogInterface.OnClickListener() { // from class: com.swype.android.settings.SwypeInputMethodSettingsLanguages.3
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent("com.swype.android.connect.settings.ConnectPreferenceActivity");
                        SwypeInputMethodSettingsLanguages.this.startActivity(intent);
                    }
                });
                String msg3 = getResources().getString(android.R.string.cancel);
                alertDialog.setButton(-2, msg3, new DialogInterface.OnClickListener() { // from class: com.swype.android.settings.SwypeInputMethodSettingsLanguages.4
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                    }
                });
                return alertDialog;
            default:
                return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupPreferences() {
        PreferenceScreen root = getPreferenceScreen();
        if (root != null && root.getPreferenceCount() > 0) {
            root.removeAll();
        }
        addPreferencesFromResource(R.xml.selectlanguagepreference);
        PreferenceScreen root2 = getPreferenceScreen();
        this.choiceList = (ListPreference) findPreference("pref_language_choice_list");
        this.choiceList.setOnPreferenceChangeListener(this);
        if (!this.app.isConnect()) {
            getPreferenceScreen().removePreference(findPreference("pref_manage_languages"));
            getPreferenceScreen().removePreference(findPreference("pref_download_languages"));
        }
        String[] langs = SwypeConnect.getInstalledLanguages(this);
        if (langs != null && langs.length > 0) {
            Preference pref = findPreference("pref_download_languages");
            if (root2 != null && pref != null) {
                root2.removePreference(pref);
            }
        } else {
            if (SwypeConnect.isLanguageListReady(getApplicationContext())) {
                Preference pref2 = findPreference("pref_download_languages");
                String[] available = SwypeConnect.getAvailableLanguages(this);
                if (available == null || available.length <= 0) {
                    if (root2 != null && pref2 != null) {
                        pref2.setEnabled(false);
                    }
                } else if (root2 != null && pref2 != null) {
                    pref2.setEnabled(true);
                }
            }
            Preference pref3 = findPreference("pref_manage_languages");
            if (root2 != null && pref3 != null) {
                root2.removePreference(pref3);
            }
        }
        this.langGroup = (PreferenceGroup) findPreference("pref_active_languages");
        populateLanguages();
        if (getIntent().getBooleanExtra(EXTRA_CHOOSE_CURRENT, false)) {
            getPreferenceScreen().onItemClick(null, null, this.choiceList.getOrder(), 0L);
        }
    }

    protected void persistInactiveLanguages() {
        SwypeCore.LanguageList langList = getLanguageList();
        StringBuilder inactiveLangs = new StringBuilder();
        int count = this.langGroup.getPreferenceCount();
        int adjust = 0;
        for (int i = 0; i < count; i++) {
            if (this.langGroup.getPreference(i) instanceof CheckBoxPreference) {
                CheckBoxPreference check = (CheckBoxPreference) this.langGroup.getPreference(i);
                if (!check.isChecked()) {
                    if (inactiveLangs.length() > 0) {
                        inactiveLangs.append(',');
                    }
                    int current = i - adjust;
                    if (current < langList.langNames.length) {
                        inactiveLangs.append(langList.langNames[current]);
                    }
                }
            } else {
                adjust++;
            }
        }
        this.core.setListOfInactiveLanguages(inactiveLangs.toString());
    }

    private void startSwypeCore() {
        this.core.onCreateDefault();
    }

    @Override // com.swype.android.service.SwypeConnect.ConnectionListener
    public void onConnectionChanged(boolean isConnected) {
        this.hasInternet = isConnected;
        setupPreferences();
    }

    private SwypeCore.LanguageList getLanguageList() {
        SwypeCore.LanguageList langList = this.core.getSupportedLanguages();
        int numLangs = langList.langNames.length;
        TreeMap<String, String> t = new TreeMap<>(Collator.getInstance());
        int count = SwypeConnect.getInstalledLanguageCount(getApplicationContext());
        SwypeCore.LanguageList langList2 = new SwypeCore.LanguageList();
        if (count > 0) {
            for (int i = 0; i < numLangs; i++) {
                t.put(langList.langDisplayNames[i], langList.langNames[i]);
            }
            langList2.langDisplayNames = (String[]) t.keySet().toArray(new String[0]);
            langList2.langNames = (String[]) t.values().toArray(new String[0]);
            langList2.isActive = new boolean[numLangs];
            List<String> l = Arrays.asList(langList.langNames);
            for (int i2 = 0; i2 < langList2.langNames.length; i2++) {
                int position = l.indexOf(langList2.langNames[i2]);
                if (position >= 0) {
                    langList2.isActive[i2] = langList.isActive[position];
                }
            }
            return langList2;
        }
        return langList;
    }

    @Override // com.swype.android.settings.ProgressBarPreference.SettingsStore
    public int getProgress(String key) {
        if (downloadLanguages == null || !downloadLanguages.containsKey(key)) {
            return 0;
        }
        return downloadLanguages.get(key).intValue();
    }

    @Override // com.swype.android.settings.ProgressBarPreference.SettingsStore
    public int getMax(String key) {
        return 100;
    }
}
