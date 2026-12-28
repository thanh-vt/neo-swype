package com.swype.android.service;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.StatFs;
import android.util.Log;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.manager.LanguageManager;
import com.swype.android.connect.manager.UpgradeManager;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;
import com.swype.android.langpack.Installer;
import com.swype.android.security.License;
import com.swype.android.util.FilePreference;
import java.io.File;
import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;

/* JADX INFO: loaded from: classes.dex */
public class SwypeConnect {
    public static final String ADDON_AVAILABLE_PREFERENCE = "ADDON_AVAILABLE";
    public static final String CONFIGURE_DATA_CONNECTION_INTENT = "com.swype.android.connect.settings.ConnectPreferenceActivity";
    public static final String CONNECT_BACKUP_NAMESPACE = "SwypeConnect";
    public static final String CONNECT_PREFERENCES = "ConnectPrefs";
    public static final String CONNECT_PREFERENCE_ACTIVITY = "com.swype.android.connect.settings.ConnectPreferenceActivity";
    private static final String DEFAULT_KEY = "DEFAULT_KEY";
    public static final String DEVICE_LANGUAGELIST_INTENT = "com.swype.android.inputmethod.SwypeSettings";
    public static final String DEVICE_UPGRADE_INTENT = "com.swype.android.inputmethod.SwypeSettings";
    public static final String DOWNLOAD_LANGUAGE_ACTIVITY = "com.swype.android.connect.settings.DownloadLanguagesActivity";
    public static final String DOWNLOAD_LANGUAGE_PROGRESS_INTENT = "com.swype.android.connect.DownloadLanguageProgress";
    public static final int DOWNLOAD_LIST_STATE_AVAILABLE = 1;
    public static final int DOWNLOAD_LIST_STATE_NONE = 2;
    public static final String DOWNLOAD_LIST_STATE_PREF = "DOWNLOAD_LIST_STATE";
    public static final int DOWNLOAD_LIST_STATE_UNKNOWN = 0;
    public static final String ENABLE_DATA_CONNECTION_PREF = "ENABLE_DATA_CONNECTION_PREF";
    public static final String INSTALLED_LANGUAGES_COUNT_PREF = "LANGUAGES_COUNT";
    public static final String LANGUAGES_AVAILABLE_PREF = "LANGUAGES_AVAILABLE_DL";
    public static final String LANGUAGE_REMOVING_LIST_PREF = "LANGUAGE_REMOVING_LIST_PREF";
    public static final String LANGUAGE_STATUS_DOWNLOADING = "LANGUAGE_STATUS_DOWNLOADING";
    public static final String LANGUAGE_STATUS_INSTALLED = "LANGUAGE_STATUS_INSTALLED";
    public static final String LANGUAGE_STATUS_INSTALLING = "LANGUAGE_STATUS_INSTALLING";
    public static final String LANGUAGE_STATUS_QUEUED = "LANGUAGE_STATUS_QUEUED";
    public static final String LANGUAGE_STATUS_REMOVED = "LANGUAGE_STATUS_REMOVED";
    public static final int MESSAGE_CLIENT_CANCEL_LANGUAGE_DOWNLOAD = 118;
    public static final int MESSAGE_CLIENT_GET_MESSAGE_ID = 113;
    public static final int MESSAGE_CLIENT_LANGUAGE_FETCH = 114;
    public static final int MESSAGE_CLIENT_LANGUAGE_INSTALLED = 115;
    public static final int MESSAGE_CLIENT_LANGUAGE_UNINSTALLED = 116;
    public static final int MESSAGE_CLIENT_REGISTER_CLIENT = 100;
    public static final int MESSAGE_CLIENT_SEND_AGGREGATE_REPORTING = 103;
    public static final int MESSAGE_CLIENT_SEND_STAT_REPORTING = 102;
    public static final int MESSAGE_CLIENT_SET_CURRENT_LOCALE = 109;
    public static final int MESSAGE_CLIENT_SET_LANGUAGES_AVAILABLE = 108;
    public static final int MESSAGE_CLIENT_SET_LANGUAGE_DISPLAY_NAMES = 117;
    public static final int MESSAGE_CLIENT_SET_LICENSE_CHECKSUM = 107;
    public static final int MESSAGE_CLIENT_SET_LICENSE_CHECK_THRESHOLD = 105;
    public static final int MESSAGE_CLIENT_SET_LICENSE_EXPIRATION = 106;
    public static final int MESSAGE_CLIENT_SET_LICENSE_STATUS = 119;
    public static final int MESSAGE_CLIENT_SET_REPORTING_STATUS = 121;
    public static final int MESSAGE_CLIENT_SET_SWIB = 110;
    public static final int MESSAGE_CLIENT_SET_TRIAL_STATUS = 120;
    public static final int MESSAGE_CLIENT_START_IMMEDIDATELY = 122;
    public static final int MESSAGE_CLIENT_SWYPE_VERSION = 104;
    public static final int MESSAGE_CLIENT_UNREGISTER_CLIENT = 101;
    public static final int MESSAGE_CLIENT_UPGRADE_DOWNLOAD = 111;
    public static final int MESSAGE_CLIENT_UPGRADE_INSTALL = 112;
    public static final int MESSAGE_COMMAND_LICENSE_ACK = 43;
    public static final int MESSAGE_COMMAND_LICENSE_REQUEST = 41;
    public static final int MESSAGE_HOST_BACKUP_NOW = 87;
    public static final int MESSAGE_HOST_CLIENT_START_COMPLETE = 95;
    public static final int MESSAGE_HOST_DISPLAY_MESSAGE = 79;
    public static final int MESSAGE_HOST_GET_CURRENT_LOCALE = 81;
    public static final int MESSAGE_HOST_GET_LANGUAGES_AVAILABLE = 73;
    public static final int MESSAGE_HOST_GET_LANGUAGE_DISPLAY_NAMES = 91;
    public static final int MESSAGE_HOST_GET_LICENSE_CHECKSUM = 74;
    public static final int MESSAGE_HOST_GET_LICENSE_CHECK_THRESHOLD = 75;
    public static final int MESSAGE_HOST_GET_LICENSE_EXPIRATION = 76;
    public static final int MESSAGE_HOST_GET_LICENSE_STATUS = 92;
    public static final int MESSAGE_HOST_GET_REPORTING_STATUS = 94;
    public static final int MESSAGE_HOST_GET_SWIB = 82;
    public static final int MESSAGE_HOST_GET_SWYPE_VERSION = 86;
    public static final int MESSAGE_HOST_GET_TRIAL_STATUS = 93;
    public static final int MESSAGE_HOST_LANGUAGE_INSTALL_READY = 89;
    public static final int MESSAGE_HOST_LANGUAGE_LIST_AVAILABLE = 88;
    public static final int MESSAGE_HOST_LANGUAGE_UNINSTALL = 90;
    public static final int MESSAGE_HOST_LICENSE_FETCH = 77;
    public static final int MESSAGE_HOST_RECEIVE_LICENSE_ACK = 78;
    public static final int MESSAGE_HOST_RECEIVE_MESSAGE_SET = 83;
    public static final int MESSAGE_HOST_UPGRADE_AVAILABLE = 80;
    public static final int MESSAGE_HOST_UPGRADE_DOWNLOAD_AVAILABLE = 84;
    public static final int MESSAGE_HOST_UPGRADE_DOWNLOAD_COMPLETE = 85;
    public static final int MESSAGE_LAST = 122;
    public static final String REFRESH_INTENT = "com.swype.android.connect.Refresh";
    public static final String SETTINGS_DOWNLOAD_NOW_PREFERENCE = "upgradeDownloadNowPreference";
    public static final String SETTINGS_INSTALL_NOW_PREFERENCE = "upgradeInstallnowPreference";
    public static final String SETTINGS_OTA_COMPLETE = "upgradeOTAComplete";
    public static final String UPGRADE_FILE_PREFERENCE = "upgradeFilePreference";
    public static final String UPGRADE_FILE_TRANSACTION_PREFERENCE = "upgradeFileTransactionPreference";
    private static final String connectClientClass = "com.swype.android.connect.ConnectClient";
    public static final IntentFilter refreshFilter = new IntentFilter("com.swype.android.connect.Refresh");
    protected Context context;
    private String currentLocale;
    private boolean isConnectEnabled;
    private boolean mConnectBound;
    private File retLicenseFile;
    protected Messenger mSendMessenger = null;
    private boolean isConnectStarted = false;
    private LinkedBlockingQueue<Message> messageQueue = new LinkedBlockingQueue<>();
    final IncomingHandler mHandler = new IncomingHandler(this);
    final Messenger mMessenger = new Messenger(this.mHandler);
    private ServiceConnection mConnectConnection = new ServiceConnection() { // from class: com.swype.android.service.SwypeConnect.4
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName className, IBinder service) {
            if (service == null) {
                SwypeConnect.this.mConnectBound = false;
                return;
            }
            try {
                SwypeConnect.this.mSendMessenger = new Messenger(service);
            } catch (NullPointerException e) {
                SwypeConnect.this.mConnectBound = false;
            }
            SwypeApplication app = (SwypeApplication) SwypeConnect.this.context.getApplicationContext();
            Message msg = Message.obtain((Handler) null, 100);
            Bundle data = new Bundle();
            data.putBoolean(ConnectClient.ENABLE_DATA_CONNECTION, app.getSwypeCore().getSettingBool(68, false));
            msg.setData(data);
            SwypeConnect.this.sendConnectMessage(msg);
            SwypeConnect.this.processQueuedMessages();
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName className) {
            SwypeConnect.this.mSendMessenger = null;
            SwypeConnect.this.mConnectBound = false;
            Runnable r = new Runnable() { // from class: com.swype.android.service.SwypeConnect.4.1
                @Override // java.lang.Runnable
                public void run() {
                    SwypeConnect.this.bind();
                }
            };
            SwypeApplication app = (SwypeApplication) SwypeConnect.this.context.getApplicationContext();
            app.getHandler().postDelayed(r, 60000L);
        }
    };

    public interface ConnectionListener {
        void onConnectionChanged(boolean z);
    }

    public static class ConnectivityCheckReceiver extends BroadcastReceiver {
        private Context checkCtx;
        private ConnectionListener listener;
        public static final String filterSpec = "android.net.conn.CONNECTIVITY_CHANGE";
        public static final IntentFilter filter = new IntentFilter(filterSpec);

        public ConnectivityCheckReceiver(Context ctx, ConnectionListener l) {
            this.checkCtx = ctx;
            this.listener = l;
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String reason = intent.getStringExtra("reason");
            boolean isFailover = intent.getBooleanExtra("isFailover", false);
            NetworkInfo currentNetworkInfo = (NetworkInfo) intent.getParcelableExtra("networkInfo");
            NetworkInfo otherNetworkInfo = (NetworkInfo) intent.getParcelableExtra("otherNetwork");
            Log.i(ConfigSetting.LOGTAG, "ConnectivityCheckReceiver.onReceive(), Reason :" + reason + ", FailOver :" + isFailover + ", Current Network Info : " + currentNetworkInfo + ", OtherNetwork Info :" + otherNetworkInfo);
            this.listener.onConnectionChanged(SwypeConnect.checkInternetStatus(this.checkCtx));
        }
    }

    public static String getClass(Context context) throws IllegalStateException {
        try {
            Class.forName(connectClientClass);
            return connectClientClass;
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static boolean isAvailable(Context context) {
        boolean returnValue = false;
        try {
            SwypeApplication app = (SwypeApplication) context.getApplicationContext();
            returnValue = app.getSwypeCore().getSettingBool(72);
        } catch (Exception ex) {
            Log.d(ConfigSetting.LOGTAG, "Error checking Connect State: " + ex.getMessage());
        }
        if (returnValue) {
            try {
                getClass(context);
                return true;
            } catch (IllegalStateException e) {
                return false;
            }
        }
        return returnValue;
    }

    public SwypeConnect(Context ctx) {
        this.context = ctx;
        this.isConnectEnabled = isAvailable(this.context);
    }

    public boolean isEnabled() {
        return this.isConnectEnabled && this.mConnectBound;
    }

    public void requestLicense() {
        sendConnectMessage(41);
    }

    private static class IncomingHandler extends Handler {
        static final /* synthetic */ boolean $assertionsDisabled;
        private final WeakReference<SwypeConnect> connectRef;

        static {
            $assertionsDisabled = !SwypeConnect.class.desiredAssertionStatus();
        }

        public IncomingHandler(SwypeConnect connect) {
            this.connectRef = new WeakReference<>(connect);
        }

        public void stop() {
            this.connectRef.clear();
            for (int what = 0; what <= 122; what++) {
                removeMessages(what);
            }
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            if (!$assertionsDisabled && msg.what > 122) {
                throw new AssertionError();
            }
            SwypeConnect connect = this.connectRef.get();
            if (connect != null) {
                connect.handleMessage(this, msg);
            }
        }
    }

    public void handleMessage(Handler handler, Message msg) {
        final SwypeApplication app = (SwypeApplication) this.context.getApplicationContext();
        switch (msg.what) {
            case 73:
                SwypeCore core = app.getSwypeCore();
                SwypeCore.LanguageList langList = core.getSupportedLanguages();
                Object languageList = ConnectManager.EMPTY;
                if (langList.langNames.length > 0) {
                    StringBuffer sb = new StringBuffer();
                    sb.append(langList.langNames[0]);
                    for (int i = 1; i < langList.langNames.length; i++) {
                        sb.append(XMLResultsHandler.SEP_COMMA);
                        sb.append(langList.langNames[i]);
                    }
                    languageList = sb.toString();
                }
                sendConnectMessage(108, languageList, 0, 0);
                break;
            case 75:
                License license = app.getLicense();
                if (license != null) {
                    Object threshold = license.getProperty("LICENSE_CHECK_THRESHOLD");
                    if (threshold == null) {
                        threshold = "0";
                    }
                    sendConnectMessage(105, threshold, 0, 0);
                    license.onDestroy(app);
                }
                break;
            case 76:
                License license2 = app.getLicense();
                if (license2 != null) {
                    Object expiration = license2.getProperty("LICENSE_EXPIRATION");
                    if (expiration == null) {
                        expiration = "0";
                    }
                    sendConnectMessage(106, expiration, 0, 0);
                    license2.onDestroy(app);
                }
                break;
            case 77:
                String path = msg.getData().getString("DEFAULT_KEY");
                byte[] retLicenseDigest = app.getLicenseFromFileSystem(path);
                License newLicense = License.createFromDigest(retLicenseDigest);
                if (newLicense != null && (newLicense.isValid(app) || License.DEVICE_STATUS_DISABLED.equals(newLicense.getProperty(License.DEVICE_STATUS)))) {
                    this.retLicenseFile = new File(path);
                    sendConnectMessage(43);
                } else {
                    sendConnectMessage(41);
                }
                break;
            case 78:
                if (this.retLicenseFile != null) {
                    app.replaceLicense(this.retLicenseFile);
                }
                break;
            case 79:
                app.sendToastMessage(msg.getData().getString("DEFAULT_KEY"));
                break;
            case 81:
                sendConnectMessage(109, this.currentLocale, 0, 0);
                break;
            case 82:
                SwypeCore core2 = app.getSwypeCore();
                Object swib = core2.getSwib();
                sendConnectMessage(110, swib, 0, 0);
                break;
            case 84:
                sendUpgradeIntent();
                break;
            case 85:
                sendUpgradeIntent();
                break;
            case 86:
                Object swypeVersion = SwypeApplication.SWYPE_VERSION;
                sendConnectMessage(104, swypeVersion, 0, 0);
                break;
            case 88:
                sendLanguageAvailableIntent();
                break;
            case 89:
                Log.d(ConfigSetting.LOGTAG, "SwypeApplication: handleMessage() of: MESSAGE_HOST_LANGUAGE_INSTALL_READY");
                String lang = null;
                String path2 = null;
                try {
                    Bundle b = msg.getData();
                    if (b != null) {
                        lang = b.getString("DEFAULT_KEY");
                        path2 = b.getString("filePath");
                    }
                    Log.d(ConfigSetting.LOGTAG, ConnectManager.EMPTY + path2);
                    Installer langInstaller = new Installer(lang, this.context);
                    langInstaller.install(path2);
                    sendConnectMessage(115, lang, Integer.MIN_VALUE, Integer.MIN_VALUE);
                } catch (Exception e) {
                    Log.e(ConfigSetting.LOGTAG, "Error Installing: lang=" + lang);
                    sendConnectMessage(115, lang, 0, Integer.MIN_VALUE);
                    return;
                }
                break;
            case 90:
                Log.d(ConfigSetting.LOGTAG, "SwypeApplication: handleMessage() of: MESSAGE_HOST_LANGUAGE_UNINSTALL");
                if (msg.getData() != null && msg.getData().getString("DEFAULT_KEY") != null) {
                    final String[] languagesBeingRemoved = msg.getData().getString("DEFAULT_KEY").split(XMLResultsHandler.SEP_COMMA);
                    app.validateActiveLanguage(languagesBeingRemoved);
                    new Thread(new Runnable() { // from class: com.swype.android.service.SwypeConnect.1
                        @Override // java.lang.Runnable
                        public void run() {
                            boolean hasLanguageChanged = false;
                            String[] arr$ = languagesBeingRemoved;
                            for (String lang2 : arr$) {
                                if (SwypeConnect.this.removeLang(lang2)) {
                                    hasLanguageChanged = true;
                                }
                            }
                            final boolean changeLocale = hasLanguageChanged;
                            Runnable runOnMainThread = new Runnable() { // from class: com.swype.android.service.SwypeConnect.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (changeLocale) {
                                        app.checkLocaleChange(true);
                                    }
                                    Intent i2 = new Intent("com.swype.android.connect.Refresh");
                                    SwypeConnect.this.context.sendBroadcast(i2);
                                }
                            };
                            app.getHandler().post(runOnMainThread);
                        }
                    }).start();
                    break;
                }
                break;
            case 91:
                Log.d(ConfigSetting.LOGTAG, "SwypeApplication: handleMessage() of: MESSAGE_HOST_GET_LANGUAGE_DISPLAY_NAMES");
                String languages = msg.getData().getString("DEFAULT_KEY");
                HashMap<String, String> displayLangs = new HashMap<>();
                if (languages != null && !ConnectManager.EMPTY.equals(languages)) {
                    String[] langArray = languages.split(XMLResultsHandler.SEP_COMMA);
                    SwypeCore core3 = app.getSwypeCore();
                    for (String lang2 : langArray) {
                        String display = core3.getDisplayNameFromLanguage(lang2);
                        if (display != null) {
                            Log.d(ConfigSetting.LOGTAG, "    lang: " + lang2 + " display: " + display);
                            displayLangs.put(lang2, display);
                        } else {
                            Log.e(ConfigSetting.LOGTAG, "Request for a language name that doesn't exist: [" + lang2 + "]");
                        }
                    }
                }
                sendConnectMessage(117, displayLangs, 0, 0);
                break;
            case 92:
                License license3 = app.getLicense();
                if (license3 != null) {
                    Object status = license3.getProperty(License.DEVICE_STATUS);
                    if (status == null) {
                        status = ConnectManager.EMPTY;
                    }
                    sendConnectMessage(119, status, 0, 0);
                    license3.onDestroy(app);
                }
                break;
            case 93:
                SwypeCore core4 = app.getSwypeCore();
                Object isTrial = Boolean.valueOf(core4.getSettingBool(39));
                sendConnectMessage(120, isTrial, 0, 0);
                break;
            case 94:
                SwypeCore core5 = app.getSwypeCore();
                Object isReportingEnabled = Boolean.valueOf(core5.getSettingBool(19, false));
                sendConnectMessage(121, isReportingEnabled, 0, 0);
                break;
            case 95:
                this.isConnectStarted = true;
                Intent i2 = new Intent("com.swype.android.connect.Refresh");
                this.context.sendBroadcast(i2);
                break;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean removeLang(String lang) {
        boolean removedCurrentLang = false;
        SwypeApplication app = (SwypeApplication) this.context.getApplicationContext();
        SwypeCore core = app.getSwypeCore();
        String currentLang = core.getMessageLanguage();
        try {
            Installer langInstaller = new Installer(lang, this.context);
            langInstaller.uninstall();
            if (lang.equals(currentLang)) {
                removedCurrentLang = true;
            }
            sendConnectMessage(116, lang, Integer.MIN_VALUE, Integer.MIN_VALUE);
        } catch (Exception e) {
            SwypeCore.LanguageList list = core.getSupportedLanguages();
            boolean found = false;
            if (list != null && list.langNames != null) {
                String[] arr$ = list.langNames;
                for (String current : arr$) {
                    if (current.equals(lang)) {
                        found = true;
                        break;
                    }
                }
                if (found) {
                    Log.e(ConfigSetting.LOGTAG, "Error Uninstalling: lang=" + lang);
                    sendConnectMessage(116, lang, 0, Integer.MIN_VALUE);
                } else {
                    Log.d(ConfigSetting.LOGTAG, "Cannot uninstall: lang=" + lang);
                    sendConnectMessage(116, lang, Integer.MIN_VALUE, Integer.MIN_VALUE);
                }
            }
        }
        return removedCurrentLang;
    }

    private void sendUpgradeIntent() {
        Runnable r = new Runnable() { // from class: com.swype.android.service.SwypeConnect.2
            @Override // java.lang.Runnable
            public void run() {
                Intent i = new Intent("com.swype.android.inputmethod.SwypeSettings");
                SwypeConnect.this.context.sendBroadcast(i);
            }
        };
        SwypeApplication app = (SwypeApplication) this.context.getApplicationContext();
        app.getHandler().postDelayed(r, 5000L);
    }

    private void sendLanguageAvailableIntent() {
        Runnable r = new Runnable() { // from class: com.swype.android.service.SwypeConnect.3
            @Override // java.lang.Runnable
            public void run() {
                Intent i = new Intent("com.swype.android.inputmethod.SwypeSettings");
                SwypeConnect.this.context.sendBroadcast(i);
            }
        };
        SwypeApplication app = (SwypeApplication) this.context.getApplicationContext();
        app.getHandler().postDelayed(r, 5000L);
    }

    protected void processQueuedMessages() {
        Message[] queue;
        if (this.messageQueue.size() > 0) {
            synchronized (this.messageQueue) {
                queue = (Message[]) this.messageQueue.toArray(new Message[0]);
                this.messageQueue.clear();
            }
            for (Message message : queue) {
                sendConnectMessage(message);
            }
        }
    }

    public void bind() {
        try {
            String className = getClass(this.context.getApplicationContext());
            Intent service = new Intent(className);
            // Android 5+ requires explicit service intents.
            service.setPackage(this.context.getPackageName());
            this.mConnectBound = this.context.bindService(service, this.mConnectConnection, 1);
            this.isConnectEnabled = true;
            this.isConnectStarted = false;
        } catch (RuntimeException e) {
            android.util.Log.w("Swype", "SwypeConnect.bind failed", e);
            this.isConnectEnabled = false;
            this.mConnectBound = false;
        }
    }

    public void unbind() {
        if (this.mConnectBound) {
            sendConnectMessage(101);
            this.mHandler.stop();
            this.context.unbindService(this.mConnectConnection);
            this.mConnectBound = false;
            this.isConnectStarted = false;
        }
    }

    public boolean sendConnectMessage(int what) {
        return sendConnectMessage(what, null, Integer.MIN_VALUE, Integer.MIN_VALUE);
    }

    public boolean sendConnectMessage(int what, Object obj, int arg1, int arg2) {
        Message msg = Message.obtain((Handler) null, what);
        msg.replyTo = this.mMessenger;
        try {
            if (obj instanceof HashMap) {
                Bundle data = new Bundle();
                data.putSerializable("DEFAULT_KEY", (HashMap) obj);
                msg.setData(data);
            } else if (obj instanceof Map) {
                Bundle data2 = new Bundle();
                data2.putSerializable("DEFAULT_KEY", (Serializable) obj);
                msg.setData(data2);
            } else if (obj instanceof String) {
                Bundle data3 = new Bundle();
                data3.putString("DEFAULT_KEY", (String) obj);
                msg.setData(data3);
            } else if (obj instanceof Boolean) {
                Bundle data4 = new Bundle();
                data4.putBoolean("DEFAULT_KEY", ((Boolean) obj).booleanValue());
                msg.setData(data4);
            }
        } catch (Exception e) {
        }
        msg.arg1 = arg1;
        msg.arg2 = arg2;
        return sendConnectMessage(msg);
    }

    public boolean sendConnectMessage(Message message) {
        boolean returnValue = false;
        if (this.isConnectEnabled && message != null) {
            if (this.mConnectBound && this.mSendMessenger != null) {
                try {
                    message.replyTo = this.mMessenger;
                    this.mSendMessenger.send(message);
                    returnValue = true;
                } catch (RemoteException e) {
                    this.mConnectBound = false;
                } catch (NullPointerException e2) {
                } catch (Exception e3) {
                    this.mConnectBound = false;
                }
            }
            if (!returnValue) {
                synchronized (this.messageQueue) {
                    this.messageQueue.add(message);
                }
            }
            return returnValue;
        }
        return false;
    }

    public void setLocale(String locale) {
        this.currentLocale = locale;
        sendConnectMessage(109, this.currentLocale, 0, 0);
    }

    public static boolean canInstallUpgrade(Context ctx) {
        String storage = Environment.getExternalStorageDirectory() + "/download/";
        SharedPreferences prefs = ctx.getSharedPreferences("ConnectPrefs", 4);
        String size = prefs.getString(UpgradeManager.UPGRADE_FILE_SIZE, "0");
        File file = new File(storage);
        boolean canInstall = false;
        if (file.isDirectory() && file.canWrite()) {
            canInstall = true;
        } else if (!file.exists() && Environment.getExternalStorageDirectory().canWrite()) {
            canInstall = true;
        }
        if (canInstall) {
            StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
            long blockSize = stat.getBlockSize();
            long availableBlocks = stat.getAvailableBlocks();
            long freeSpace = availableBlocks * blockSize;
            if (Long.parseLong(size) >= freeSpace) {
                return false;
            }
            return canInstall;
        }
        return canInstall;
    }

    protected SharedPreferences getPreferences() {
        SharedPreferences prefs = this.context.getSharedPreferences("ConnectPrefs", 4);
        return prefs;
    }

    public boolean isUpgradeDownloadReady() {
        SharedPreferences prefs = getPreferences();
        String upgradeAPKPath = prefs.getString("upgradeFilePreference", null);
        String upgradeTransactionId = prefs.getString("upgradeFileTransactionPreference", null);
        if (upgradeAPKPath != null || upgradeTransactionId == null) {
            return false;
        }
        return true;
    }

    public boolean isUpgradeInstallReady() {
        SharedPreferences prefs = getPreferences();
        String upgradeAPKPath = prefs.getString("upgradeFilePreference", null);
        String upgradeTransactionId = prefs.getString("upgradeFileTransactionPreference", null);
        if (upgradeAPKPath == null || upgradeTransactionId == null || isUpgradeDownloading()) {
            return false;
        }
        return true;
    }

    public boolean isUpgradeDownloading() {
        SharedPreferences prefs = getPreferences();
        boolean upgradingNow = prefs.getBoolean("upgradeDownloadNowPreference", false);
        return upgradingNow;
    }

    public boolean isUpgradeInstalling() {
        SharedPreferences prefs = getPreferences();
        boolean installing = prefs.getBoolean("upgradeInstallnowPreference", false);
        return installing;
    }

    public void downloadUpgrade() {
        SharedPreferences prefs = getPreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("upgradeDownloadNowPreference", true);
        editor.commit();
        sendConnectMessage(111);
    }

    public void installUpgrade() {
        SharedPreferences prefs = getPreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("upgradeInstallnowPreference", true);
        editor.commit();
        sendConnectMessage(112);
    }

    public void startConnectImmediately() {
        sendConnectMessage(122, null, 0, 0);
    }

    public boolean hasAddons(Context ctx) {
        return FilePreference.readBoolPreference(ctx, "ADDON_AVAILABLE", false);
    }

    public static int getInstalledLanguageCount(Context ctx) {
        return FilePreference.readIntPreference(ctx, "LANGUAGES_COUNT", 0);
    }

    public static boolean isLanguageListReady(Context ctx) {
        int listState = FilePreference.readIntPreference(ctx, "DOWNLOAD_LIST_STATE", 0);
        return listState != 0;
    }

    private static HashMap<String, String> getLanguagesStatus(Context ctx, String[] states) {
        String langs = FilePreference.readStringPreference(ctx, LanguageManager.LANGUAGE_DOWNLOAD_STATUS_LIST_PREF, null);
        if (langs == null) {
            return null;
        }
        LinkedHashMap<String, String> downloadStatus = new LinkedHashMap<>();
        String[] langList = langs.split("\\|\\|");
        for (String lang : langList) {
            String[] entry = lang.split("\\|");
            if (entry.length >= 2) {
                for (String state : states) {
                    if (state.equals(entry[1])) {
                        downloadStatus.put(entry[0], entry[1]);
                        break;
                    }
                }
            } else {
                Log.e(ConfigSetting.LOGTAG, "There was an invalid entry in languages downloading status: " + lang);
            }
        }
        return downloadStatus;
    }

    public static String[] getAvailableLanguages(Context ctx) {
        String langs = FilePreference.readStringPreference(ctx, "LANGUAGES_AVAILABLE_DL", null);
        if (langs == null) {
            return null;
        }
        HashMap<String, String> mappedLanguages = new HashMap<>();
        String[] langList = langs.split("\\|\\|");
        for (String lang : langList) {
            String[] entry = lang.split("\\|");
            if (entry.length >= 2) {
                mappedLanguages.put(entry[0], entry[1]);
            }
        }
        return (String[]) mappedLanguages.keySet().toArray(new String[mappedLanguages.keySet().size()]);
    }

    public static HashMap<String, String> getDownloadingLanguagesStatus(Context ctx) {
        String[] states = {LANGUAGE_STATUS_QUEUED, LANGUAGE_STATUS_DOWNLOADING, LANGUAGE_STATUS_INSTALLING};
        return getLanguagesStatus(ctx, states);
    }

    public static String[] getInstalledLanguages(Context ctx) {
        String[] states = {LANGUAGE_STATUS_INSTALLED};
        HashMap<String, String> status = getLanguagesStatus(ctx, states);
        if (status == null) {
            return null;
        }
        return (String[]) status.keySet().toArray(new String[status.keySet().size()]);
    }

    public static String[] getLanguagesBeingRemoved(Context ctx) {
        String[] states = {LANGUAGE_STATUS_REMOVED};
        HashMap<String, String> status = getLanguagesStatus(ctx, states);
        if (status == null) {
            return null;
        }
        return (String[]) status.keySet().toArray(new String[0]);
    }

    public static boolean isDataConnectionPermitted(Context ctx) {
        return FilePreference.readBoolPreference(ctx, "ENABLE_DATA_CONNECTION_PREF", true);
    }

    private static boolean isUp(NetworkInfo nwi) {
        return nwi != null && nwi.getState() == NetworkInfo.State.CONNECTED;
    }

    public static boolean checkInternetStatus(Context ctx) {
        boolean hasWifi = false;
        boolean hasMobile = false;
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService("connectivity");
        if (isUp(cm.getNetworkInfo(1))) {
            hasWifi = true;
        } else if (isUp(cm.getNetworkInfo(0)) || isUp(cm.getNetworkInfo(6))) {
            hasMobile = true;
        }
        if (hasWifi) {
            return true;
        }
        if (!hasMobile || !isDataConnectionPermitted(ctx)) {
            return false;
        }
        return true;
    }

    public boolean isConnectStarted() {
        return this.isConnectStarted;
    }
}
