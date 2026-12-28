package com.swype.android.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.provider.Settings;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.ScreenDefinition;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;
import com.swype.android.service.SwypeConnect;
import com.swype.android.widget.Themes;

/* JADX INFO: loaded from: classes.dex */
public class SwypeSettings extends PreferenceActivity implements Preference.OnPreferenceClickListener, SwypeConnect.ConnectionListener {
    public static final String INTENT_KEY_IS_LAUNCHED_BY_IME = "launched_by_ime";
    private static int progress = 0;
    private SwypeApplication app;
    private SwypeCore core;
    private IntentFilter filter;
    private boolean hideUDBManagerForIMELangs;
    private boolean isLaunchedByIME;
    private boolean showSelectIMEPreference;
    private boolean isCoreStarted = false;
    private boolean connectRemoved = false;
    private boolean hasInternet = false;
    private boolean addonRemoved = false;
    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() { // from class: com.swype.android.settings.SwypeSettings.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            int unused = SwypeSettings.progress = intent.getIntExtra("Progress", 0);
            SwypeSettings.this.setupPreferences();
        }
    };
    private final SwypeConnect.ConnectivityCheckReceiver mConnectivityReceiver = new SwypeConnect.ConnectivityCheckReceiver(this, this);
    final int THIRD_PARTY_DIALOG = 1;
    final int NEED_CELLULAR_DATA = 2;

    @Override // android.app.Activity, android.content.ContextWrapper, android.content.Context
    public void startActivity(Intent intent) {
        super.startActivity(intent);
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        this.app = (SwypeApplication) getApplication();
        this.filter = new IntentFilter("com.swype.android.inputmethod.SwypeSettings");
        this.filter.addAction("com.swype.android.connect.Refresh");
        startSwypeCore();
        Themes.setActivityTheme(this, this.core);
        super.onCreate(savedInstanceState);
        setupPreferences();
        this.isLaunchedByIME = getIntent().hasExtra(INTENT_KEY_IS_LAUNCHED_BY_IME);
        this.showSelectIMEPreference = this.core.getSettingBool(82);
        this.hideUDBManagerForIMELangs = this.core.getSettingBool(78);
    }

    @Override // android.app.Activity
    public void onStart() {
        super.onStart();
        this.app.checkLocaleChange();
    }

    @Override // android.app.Activity
    public void onResume() {
        String lang;
        super.onResume();
        registerReceiver(this.mMessageReceiver, this.filter);
        registerReceiver(this.mConnectivityReceiver, SwypeConnect.ConnectivityCheckReceiver.filter);
        this.hasInternet = SwypeConnect.checkInternetStatus(this);
        setupPreferences();
        Preference selectIME = findPreference("inputmethod");
        if (!this.showSelectIMEPreference && selectIME != null) {
            getPreferenceScreen().removePreference(selectIME);
        }
        Preference udbManager = findPreference("settings_dictionary");
        if (this.hideUDBManagerForIMELangs && udbManager != null) {
            boolean enabled = true;
            if (this.core != null && (lang = this.core.getMessageLanguage()) != null) {
                String lang2 = lang.toLowerCase();
                String[] arr$ = {"chinese", "japanese"};
                for (String s : arr$) {
                    if (lang2.indexOf(s) != -1) {
                        enabled = false;
                        break;
                    }
                }
            }
            udbManager.setEnabled(enabled);
        }
    }

    @Override // android.app.Activity
    protected void onRestart() {
        super.onRestart();
        startSwypeCore();
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        stopSwypeCore();
    }

    @Override // android.app.Activity
    protected void onPause() {
        unregisterReceiver(this.mMessageReceiver);
        unregisterReceiver(this.mConnectivityReceiver);
        super.onPause();
    }

    @Override // android.preference.Preference.OnPreferenceClickListener
    public boolean onPreferenceClick(Preference preference) {
        String prefKey = preference.getKey();
        if ("inputmethod".equals(prefKey)) {
            InputMethodManager imm = (InputMethodManager) getSystemService("input_method");
            if (imm != null) {
                imm.showInputMethodPicker();
            }
            return true;
        }
        if ("connectUpgrade".equals(prefKey)) {
            int result = Settings.Secure.getInt(getContentResolver(), "install_non_market_apps", 0);
            if (result == 0) {
                showDialog(1);
            } else if (!this.hasInternet && !SwypeConnect.isDataConnectionPermitted(getApplicationContext())) {
                showDialog(2);
            } else {
                handleConnectUpgradeNotification(preference, true);
            }
            return true;
        }
        if (!"connectInstall".equals(prefKey)) {
            return true;
        }
        if (SwypeConnect.canInstallUpgrade(getApplicationContext())) {
            handleConnectUpgradeNotification(preference, false);
        }
        return true;
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public void onBackPressed() {
        Handler h;
        if (this.isLaunchedByIME && (h = ((SwypeApplication) getApplication()).getHandler()) != null) {
            h.sendEmptyMessage(15);
        }
        super.onBackPressed();
    }

    private void startSwypeCore() {
        if (this.core == null) {
            this.core = ((SwypeApplication) getApplication()).getSwypeCore();
        }
        if (!this.isCoreStarted) {
            ScreenDefinition currentScreenDef = ScreenDefinition.getCurrentScreenDefinition(this, 0);
            this.core.onCreate(currentScreenDef.getOrientation(), currentScreenDef.getType().getName());
            this.isCoreStarted = true;
        }
    }

    private void stopSwypeCore() {
        if (this.core != null) {
            this.core.onDestroy();
            this.core = null;
        }
        this.isCoreStarted = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupPreferences() {
        this.connectRemoved = false;
        this.addonRemoved = false;
        PreferenceScreen root = getPreferenceScreen();
        if (root != null && root.getPreferenceCount() > 0) {
            root.removeAll();
        }
        addPreferencesFromResource(R.xml.settings);
        findPreference("inputmethod").setOnPreferenceClickListener(this);
        Preference connectUpgrade = findPreference("connectUpgrade");
        Preference connectAddons = findPreference("connectAddons");
        if (!this.app.isConnect() || !this.app.getConnect().isConnectStarted()) {
            if (connectUpgrade != null) {
                getPreferenceScreen().removePreference(connectUpgrade);
                this.connectRemoved = true;
            }
            if (connectAddons != null) {
                getPreferenceScreen().removePreference(connectAddons);
                this.addonRemoved = true;
                return;
            }
            return;
        }
        configureConnectUpgradePrefernce(connectUpgrade);
        configureConnectAddonsPreference(connectAddons);
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id) {
        switch (id) {
            case 1:
                AlertDialog alertDialog = new AlertDialog.Builder(this).create();
                alertDialog.setTitle(R.string.settings_connect_third_party_message_title);
                String msg = getResources().getString(R.string.settings_connect_third_party_message_content);
                alertDialog.setMessage(msg);
                String msg2 = getResources().getString(android.R.string.ok);
                alertDialog.setButton(-1, msg2, new DialogInterface.OnClickListener() { // from class: com.swype.android.settings.SwypeSettings.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent("android.settings.APPLICATION_SETTINGS");
                        SwypeSettings.this.startActivity(intent);
                    }
                });
                String msg3 = getResources().getString(android.R.string.cancel);
                alertDialog.setButton(-2, msg3, new DialogInterface.OnClickListener() { // from class: com.swype.android.settings.SwypeSettings.3
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                    }
                });
                return alertDialog;
            case 2:
                AlertDialog alertDialog2 = new AlertDialog.Builder(this).create();
                alertDialog2.setTitle(R.string.settings_connect_nowifi_message_title);
                String msg4 = getResources().getString(R.string.settings_connect_nowifi_message_content);
                alertDialog2.setMessage(msg4);
                String msg5 = getResources().getString(android.R.string.ok);
                alertDialog2.setButton(-1, msg5, new DialogInterface.OnClickListener() { // from class: com.swype.android.settings.SwypeSettings.4
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent("com.swype.android.connect.settings.ConnectPreferenceActivity");
                        SwypeSettings.this.startActivity(intent);
                    }
                });
                String msg6 = getResources().getString(android.R.string.cancel);
                alertDialog2.setButton(-2, msg6, new DialogInterface.OnClickListener() { // from class: com.swype.android.settings.SwypeSettings.5
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                    }
                });
                return alertDialog2;
            default:
                return null;
        }
    }

    private void handleConnectUpgradeNotification(Preference preference, boolean download) {
        int result = Settings.Secure.getInt(getContentResolver(), "install_non_market_apps", 0);
        if (result == 0) {
            Intent intent = new Intent();
            intent.setAction("android.settings.APPLICATION_SETTINGS");
            startActivity(intent);
            return;
        }
        SwypeConnect connect = ((SwypeApplication) getApplication()).getConnect();
        if (download && connect != null) {
            connect.downloadUpgrade();
        } else if (connect != null) {
            connect.installUpgrade();
        }
        setupPreferences();
    }

    private void configureConnectUpgradePrefernce(Preference connectPreference) {
        SwypeConnect connect = ((SwypeApplication) getApplication()).getConnect();
        boolean addPreference = false;
        if (connect.isUpgradeDownloading()) {
            if (this.hasInternet) {
                getPreferenceScreen().removePreference(connectPreference);
                ProgressBarPreference pref = new ProgressBarPreference(this);
                pref.setProgress(progress);
                pref.setMax(100);
                connectPreference = pref;
            } else {
                connectPreference.setSummary(R.string.settings_connect_internet_required_install);
            }
            connectPreference.setKey("connectUpgrade");
            connectPreference.setTitle(R.string.settings_connect_upgrade_started);
            connectPreference.setEnabled(false);
            getPreferenceScreen().addPreference(connectPreference);
        } else if (connect.isUpgradeInstalling()) {
            addPreference = true;
            connectPreference.setEnabled(false);
            connectPreference.setTitle(R.string.settings_connect_install_started);
            connectPreference.setSummary((CharSequence) null);
        } else if (connect.isUpgradeInstallReady()) {
            progress = 0;
            addPreference = true;
            connectPreference.setKey("connectInstall");
            connectPreference.setTitle(R.string.settings_connect_install);
            if (!SwypeConnect.canInstallUpgrade(getApplicationContext())) {
                connectPreference.setSummary(R.string.settings_connect_install_insertsd_desc);
            } else {
                connectPreference.setSummary(R.string.settings_connect_install_desc);
            }
            connectPreference.setEnabled(true);
        } else if (connect.isUpgradeDownloadReady()) {
            connectPreference.setEnabled(true);
        } else if (!this.connectRemoved && connectPreference != null) {
            getPreferenceScreen().removePreference(connectPreference);
            this.connectRemoved = true;
        }
        if (addPreference && this.connectRemoved) {
            getPreferenceScreen().addPreference(connectPreference);
        }
        connectPreference.setOnPreferenceClickListener(this);
    }

    @Override // com.swype.android.service.SwypeConnect.ConnectionListener
    public void onConnectionChanged(boolean isConnected) {
        this.hasInternet = isConnected;
        setupPreferences();
    }

    private void configureConnectAddonsPreference(Preference addonPreference) {
        SwypeConnect connect = ((SwypeApplication) getApplication()).getConnect();
        if (connect != null && connect.hasAddons(getApplicationContext())) {
            if (this.addonRemoved) {
                getPreferenceScreen().addPreference(addonPreference);
            }
            this.addonRemoved = false;
        } else {
            PreferenceScreen screen = getPreferenceScreen();
            if (screen != null && addonPreference != null) {
                screen.removePreference(addonPreference);
            }
            this.addonRemoved = true;
        }
        Log.d(ConfigSetting.LOGTAG, "configureConnectAddonsPreference() addon removed: [" + this.addonRemoved + "]");
    }
}
