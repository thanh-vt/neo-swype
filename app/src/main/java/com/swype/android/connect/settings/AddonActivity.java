package com.swype.android.connect.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.manager.AddonManager;
import com.swype.android.connect.manager.ConnectAddon;
import com.swype.android.connect.widget.IconPreferenceScreen;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.UserQueryDialog;
import com.swype.android.jni.SwypeCore;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;

/* JADX INFO: loaded from: classes.dex */
public class AddonActivity extends PreferenceActivity {
    private static final int ADDON_INSTALL = 2;
    private static final int ADDON_REFRESH_LIST = 0;
    private static final int EULA_DIALOG = 1;
    private static String downloadingPref;
    private String installingAddon;
    private static int progress = 0;
    private static HashMap<String, Drawable> iconCache = new HashMap<>();
    private HashMap<String, HashMap<String, String>> addonMap = new HashMap<>();
    private MessageHandler handler = new MessageHandler(this);
    private final IntentFilter progressFilter = new IntentFilter("com.swype.android.inputmethod.SwypeSettings");
    private final BroadcastReceiver mProgressReceiver = new BroadcastReceiver() { // from class: com.swype.android.connect.settings.AddonActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            int unused = AddonActivity.progress = intent.getIntExtra("Progress", 0);
            String id = intent.getStringExtra(AddonManager.PROPERY_ADDON_ID);
            if (AddonActivity.progress > 100) {
                String unused2 = AddonActivity.downloadingPref = null;
            }
            if (AddonActivity.downloadingPref == null || id == null || !id.equals(AddonActivity.downloadingPref)) {
                AddonActivity.this.loadAddons();
                return;
            }
            try {
                Preference pref = AddonActivity.this.findPreference(id);
                if (pref == null || !(pref instanceof com.swype.android.settings.ProgressBarPreference)) {
                    AddonActivity.this.loadAddons();
                } else {
                    com.swype.android.settings.ProgressBarPreference progressBar = (com.swype.android.settings.ProgressBarPreference) pref;
                    progressBar.setProgress(AddonActivity.progress);
                }
            } catch (Exception e) {
                AddonActivity.this.loadAddons();
            }
        }
    };
    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() { // from class: com.swype.android.connect.settings.AddonActivity.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            try {
                AddonActivity.this.loadAddons();
            } catch (Exception e) {
            }
        }
    };
    private IntentFilter messageFilter = new IntentFilter(ConnectClient.RECEIVED_MESSAGES_INTENT);

    private static class MessageHandler extends Handler {
        private WeakReference<AddonActivity> activity;

        public MessageHandler(AddonActivity ref) {
            this.activity = new WeakReference<>(ref);
        }

        public void stop() {
            this.activity.clear();
            for (int i = 0; i <= 0; i++) {
                removeMessages(i);
            }
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            this.activity.get().handleMessage(msg);
        }
    }

    public void handleMessage(Message msg) {
        switch (msg.what) {
            case 0:
                startService(new Intent(ConnectClient.REFRESH_CONNECTION_INTENT).setPackage(getPackageName()));
                loadAddons();
                break;
            case 2:
                downloadingPref = msg.getData().getString("id");
                progress = 0;
                Intent i = new Intent(ConnectClient.INSTALL_ADDON_INTENT);
                i.putExtra(ConnectClient.DEFAULT_KEY, msg.getData().getString("id"));
                i.setPackage(getPackageName());
                startService(i);
                loadAddons();
                break;
        }
    }

    @Override // android.preference.PreferenceActivity
    public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {
        if (!(preference instanceof com.swype.android.settings.ProgressBarPreference)) {
            HashMap<String, String> item = this.addonMap.get(preference.getKey());
            Bundle b = new Bundle();
            b.putString("id", item.get("id"));
            b.putString(UserQueryDialog.INTENT_KEY_TITLE, item.get(UserQueryDialog.INTENT_KEY_TITLE));
            b.putString("description", item.get("description"));
            b.putString("name", item.get("name"));
            b.putString("namespace", item.get("installedVersion"));
            b.putString("eulatitle", item.get("eulatitle"));
            b.putString("eulaURL", item.get("eulaURL"));
            b.putString(SwypeCore.PARAM_VERSION_STRING, item.get(SwypeCore.PARAM_VERSION_STRING));
            b.putString("installed", item.get("installed"));
            b.putString("installedVersion", item.get("installedVersion"));
            removeDialog(1);
            showDialog(1, b);
        }
        return super.onPreferenceTreeClick(preferenceScreen, preference);
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
    }

    @Override // android.preference.PreferenceActivity, android.app.ListActivity, android.app.Activity
    protected void onDestroy() {
        unregisterReceiver(this.mMessageReceiver);
        unregisterReceiver(this.mProgressReceiver);
        progress = 0;
        downloadingPref = null;
        this.handler.stop();
        super.onDestroy();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.installingAddon = null;
        loadAddons();
        setTitle(R.string.connect_addon_title);
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registerReceiver(this.mMessageReceiver, this.messageFilter);
        registerReceiver(this.mProgressReceiver, this.progressFilter);
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id, final Bundle args) {
        Dialog dialog;
        switch (id) {
            case 1:
                Context ctx = getApplicationContext();
                if (!ConnectClient.hasWifiConnection(ctx) && !ConnectClient.hasCellularConnection(ctx)) {
                    AlertDialog alertDialog = new AlertDialog.Builder(this).create();
                    alertDialog.setTitle(R.string.connect_nowifi_message_title);
                    String msg = getResources().getString(R.string.connect_internet_required_install);
                    alertDialog.setMessage(msg);
                    String msg2 = getResources().getString(android.R.string.ok);
                    alertDialog.setButton(-1, msg2, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.AddonActivity.3
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int which) {
                        }
                    });
                    return alertDialog;
                }
                if (!ConnectClient.hasWifiConnection(ctx) && ConnectClient.hasCellularConnection(ctx) && !ConnectClient.isDataConnectionPermitted(ctx)) {
                    AlertDialog alertDialog2 = new AlertDialog.Builder(this).create();
                    alertDialog2.setTitle(R.string.connect_nowifi_message_title);
                    String msg3 = getResources().getString(R.string.connect_nowifi_message_content);
                    alertDialog2.setMessage(msg3);
                    String msg4 = getResources().getString(android.R.string.ok);
                    alertDialog2.setButton(-1, msg4, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.AddonActivity.4
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int which) {
                            Intent intent = new Intent("com.swype.android.connect.settings.ConnectPreferenceActivity");
                            AddonActivity.this.startActivity(intent);
                        }
                    });
                    String msg5 = getResources().getString(android.R.string.cancel);
                    alertDialog2.setButton(-2, msg5, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.AddonActivity.5
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int which) {
                        }
                    });
                    return alertDialog2;
                }
                AlertDialog.Builder alert = new AlertDialog.Builder(this);
                View v = getLayoutInflater().inflate(R.layout.addon_eula_view, (ViewGroup) null);
                WebView body = (WebView) v.findViewById(R.id.eula_body);
                if (args.getString("eulaURL") != null && !ConnectManager.EMPTY.equals(args.getString("eulaURL"))) {
                    body.setBackgroundResource(R.drawable.eula_body_background);
                    body.loadUrl(args.getString("eulaURL"));
                } else {
                    body.setVisibility(8);
                }
                if ("true".equals(args.getString("installed"))) {
                    dialog = alert.setView(v).setTitle(args.getString("eulatitle")).setNeutralButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.AddonActivity.6
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int whichButton) {
                            dialog2.cancel();
                        }
                    }).create();
                } else {
                    dialog = alert.setView(v).setTitle(args.getString("eulatitle")).setPositiveButton(R.string.pref_manage_languages_install, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.AddonActivity.8
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int which) {
                            AddonActivity.this.installAddon(args);
                            AddonActivity.this.loadAddons();
                        }
                    }).setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.AddonActivity.7
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog2, int whichButton) {
                            dialog2.cancel();
                        }
                    }).create();
                }
                return dialog;
            default:
                return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void installAddon(Bundle args) {
        args.getString("id");
        Message msg = this.handler.obtainMessage(2);
        msg.setData(args);
        this.handler.sendMessage(msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadAddons() {
        Preference pref;
        String summary;
        LinkedHashMap<String, ConnectAddon> addons = AddonManager.loadSystemAddons(getApplicationContext());
        PreferenceScreen root = getPreferenceScreen();
        if (root != null && root.getPreferenceCount() > 0) {
            root.removeAll();
        }
        addPreferencesFromResource(R.xml.addonpreference);
        PreferenceScreen root2 = getPreferenceScreen();
        this.addonMap.clear();
        if (root2 != null) {
            root2.removeAll();
            for (final String addonId : addons.keySet()) {
                ConnectAddon a = addons.get(addonId);
                HashMap<String, String> item = a.getHashMap();
                this.addonMap.put(addonId, item);
                if (downloadingPref != null && downloadingPref.equals(addonId)) {
                    com.swype.android.settings.ProgressBarPreference progressBar = new com.swype.android.settings.ProgressBarPreference(this);
                    progressBar.setMax(100);
                    progressBar.setProgress(progress);
                    pref = progressBar;
                    String title = getResources().getString(R.string.connect_addon_downloading);
                    pref.setTitle(String.format(title, a.getTitle()));
                    this.installingAddon = addonId;
                } else {
                    final IconPreferenceScreen iconPref = new IconPreferenceScreen(this, null, 0);
                    Context ctx = getApplicationContext();
                    if (ConnectClient.hasWifiConnection(ctx) || (ConnectClient.hasCellularConnection(ctx) && ConnectClient.isDataConnectionPermitted(ctx))) {
                        if (iconCache.containsKey(addonId)) {
                            iconPref.setIcon(iconCache.get(addonId));
                        } else {
                            final String icon = a.getIcon();
                            MessageHandler messageHandler = this.handler;
                            Thread r = new Thread(new Runnable() { // from class: com.swype.android.connect.settings.AddonActivity.9
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        final BitmapDrawable bitmapDrawable = new BitmapDrawable(AddonActivity.bitmapFromURL(icon));
                                        AddonActivity.iconCache.put(addonId, bitmapDrawable);
                                        Runnable uiThread = new Runnable() { // from class: com.swype.android.connect.settings.AddonActivity.9.1
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                iconPref.setIcon(bitmapDrawable);
                                            }
                                        };
                                        AddonActivity.this.handler.post(uiThread);
                                    } catch (Exception e) {
                                        Log.e("SwypeConnect", "Couldn't load icon: " + icon + " Exception: " + e.getMessage());
                                    }
                                }
                            });
                            r.start();
                        }
                    }
                    pref = iconPref;
                    String summary2 = a.getDescription();
                    if (a.isInstalled()) {
                        summary = summary2 + getResources().getString(R.string.connect_addon_is_installed_desc);
                    } else {
                        summary = summary2 + getResources().getString(R.string.connect_addon_is_available_desc);
                    }
                    pref.setSummary(String.format(summary, a.getTitle()));
                    pref.setTitle(a.getTitle());
                    if (this.installingAddon != null && this.installingAddon.equals(addonId)) {
                        pref.setEnabled(false);
                    }
                }
                pref.setKey(addonId);
                root2.addPreference(pref);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Bitmap bitmapFromURL(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.connect();
        InputStream input = connection.getInputStream();
        Bitmap image = BitmapFactory.decodeStream(input);
        return image;
    }
}
