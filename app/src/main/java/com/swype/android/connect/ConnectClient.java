package com.swype.android.connect;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import com.swype.android.connect.manager.AbstractCommandManager;
import com.swype.android.connect.manager.AddonManager;
import com.swype.android.connect.manager.DeviceManager;
import com.swype.android.connect.manager.LanguageManager;
import com.swype.android.connect.manager.LicenseManager;
import com.swype.android.connect.manager.MessageManager;
import com.swype.android.connect.manager.PreferencesManager;
import com.swype.android.connect.manager.ReportingManager;
import com.swype.android.connect.manager.SessionManager;
import com.swype.android.connect.manager.SystemManager;
import com.swype.android.connect.manager.UpgradeManager;
import com.swype.android.connect.security.ConnectConfiguration;
import com.swype.android.connect.util.BuildProperties;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.EncryptUtils;
import com.swype.android.connect.util.FilePreference;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import com.swype.android.inputmethod.Config;
import java.lang.ref.WeakReference;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class ConnectClient extends Service implements BuildProps {
    public static final String ALARM_CLASS = "ALARM_CLASS";
    public static final String ALARM_TYPE = "ALARM_TYPE";
    public static final String AUTOMATION_SUPPRESSED = "AUTOMATION_SUPPRESSED";
    public static final String CONNECTION_LOCAL = "CONNECTION_LOCAL";
    public static final String CONNECTION_REMOTE = "CONNECTION_REMOTE";
    public static final String CONNECTION_TYPE = "CONNECTION_TYPE";
    public static final String DEFAULT_KEY = "DEFAULT_KEY";
    private static final String DEVICE_FIRST_TIMESTARTUP_PREFERENCE = "DeviceFirstTimeStartup";
    public static final String DOWNLOAD_LANGUAGE_INTENT = "com.swype.android.connect.DownloadLanguage";
    public static final String ENABLE_DATA_COLLECTION_PREF = "ENABLE_DATA_COLLECTION_PREF";
    public static final String ENABLE_DATA_CONNECTION = "ENABLE_DATA_CONNECTION";
    public static final String ENABLE_DATA_CONNECTION_PREF = "ENABLE_DATA_CONNECTION_PREF";
    private static final String FIRST_TIME_STARTUP_COMPLETE = "FIRST_TIME_STARTUP_COMPLETE";
    public static final String INITIAL_STARTUP_ALARM = "INITIAL_STARTUP_ALARM";
    public static final String INSTALL_ADDON_INTENT = "com.swype.android.connect.AddonInstall";
    public static final int MESSAGE_CLIENT_ADD_DOWNLOAD_START = 123;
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
    public static final int MESSAGE_COMMAND_DEVICE_ACK = 35;
    public static final int MESSAGE_COMMAND_DEVICE_REGISTER = 34;
    public static final int MESSAGE_COMMAND_DEVICE_UPDATE = 36;
    public static final int MESSAGE_COMMAND_DEVICE_VALIDATE = 37;
    public static final int MESSAGE_COMMAND_LANGUAGE_GET = 51;
    public static final int MESSAGE_COMMAND_LANGUAGE_UPGRADE = 53;
    public static final int MESSAGE_COMMAND_LANGUAGE_UPGRADE_PREP = 52;
    public static final int MESSAGE_COMMAND_LICENSE_ACK = 43;
    public static final int MESSAGE_COMMAND_LICENSE_FETCH = 42;
    public static final int MESSAGE_COMMAND_LICENSE_REQUEST = 41;
    public static final int MESSAGE_COMMAND_REFRESH_LANGUAGE_MANAGER = 54;
    public static final int MESSAGE_COMMAND_RETRIEVE_MESSAGE = 44;
    public static final int MESSAGE_COMMAND_RETRIEVE_MESSAGE_BY_ID = 45;
    public static final int MESSAGE_COMMAND_SESSION_CREATE = 38;
    public static final int MESSAGE_COMMAND_SESSION_INVALIDATE = 40;
    public static final int MESSAGE_COMMAND_SESSION_VALIDATE = 39;
    public static final int MESSAGE_COMMAND_SYSTEM_POLL = 46;
    public static final int MESSAGE_COMMAND_UPGRADE_ACK = 49;
    public static final int MESSAGE_COMMAND_UPGRADE_CHECK = 47;
    public static final int MESSAGE_COMMAND_UPGRADE_FETCH = 48;
    public static final int MESSAGE_COMMAND_UPGRADE_STATUS = 50;
    public static final int MESSAGE_DEVICE_INVALID = 71;
    public static final int MESSAGE_HOST_ADDON_DOWNLOAD_COMPLETE = 97;
    public static final int MESSAGE_HOST_ADDON_DOWNLOAD_START = 96;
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
    public static final int MESSAGE_LAST = 123;
    public static final int MESSAGE_RECEIVE_DEVICE_REGISTRATION = 3;
    public static final int MESSAGE_RECEIVE_DEVICE_REGISTRATION_ACK = 9;
    public static final int MESSAGE_RECEIVE_DEVICE_UPDATE = 5;
    public static final int MESSAGE_RECEIVE_DEVICE_VERIFICATION = 7;
    public static final int MESSAGE_RECEIVE_LICENSE_ACK = 21;
    public static final int MESSAGE_RECEIVE_LICENSE_FETCH = 19;
    public static final int MESSAGE_RECEIVE_LICENSE_REQUEST = 17;
    public static final int MESSAGE_RECEIVE_MESSAGE_RETRIEVE = 23;
    public static final int MESSAGE_RECEIVE_PING = 1;
    public static final int MESSAGE_RECEIVE_POLL = 25;
    public static final int MESSAGE_RECEIVE_SESSION_CREATE = 11;
    public static final int MESSAGE_RECEIVE_SESSION_INVALIDATE = 15;
    public static final int MESSAGE_RECEIVE_SESSION_VALIDATE = 13;
    public static final int MESSAGE_RECEIVE_UPGRADE_ACK = 31;
    public static final int MESSAGE_RECEIVE_UPGRADE_CHECK = 27;
    public static final int MESSAGE_RECEIVE_UPGRADE_FETCH = 29;
    public static final int MESSAGE_RECEIVE_UPGRADE_STATUS = 33;
    public static final int MESSAGE_SEND_DEVICE_REGISTRATION = 2;
    public static final int MESSAGE_SEND_DEVICE_REGISTRATION_ACK = 8;
    public static final int MESSAGE_SEND_DEVICE_UPDATE = 4;
    public static final int MESSAGE_SEND_DEVICE_VERIFICATION = 6;
    public static final int MESSAGE_SEND_LICENSE_ACK = 20;
    public static final int MESSAGE_SEND_LICENSE_FETCH = 18;
    public static final int MESSAGE_SEND_LICENSE_REQUEST = 16;
    public static final int MESSAGE_SEND_MESSAGE_RETRIEVE = 22;
    public static final int MESSAGE_SEND_PING = 0;
    public static final int MESSAGE_SEND_POLL = 24;
    public static final int MESSAGE_SEND_SESSION_CREATE = 10;
    public static final int MESSAGE_SEND_SESSION_INVALIDATE = 14;
    public static final int MESSAGE_SEND_SESSION_VALIDATE = 12;
    public static final int MESSAGE_SEND_UPGRADE_ACK = 30;
    public static final int MESSAGE_SEND_UPGRADE_CHECK = 26;
    public static final int MESSAGE_SEND_UPGRADE_FETCH = 28;
    public static final int MESSAGE_SEND_UPGRADE_STATUS = 32;
    public static final int MESSAGE_SESSION_INVALID = 70;
    public static final int MESSAGE_STATUS = 72;
    public static final String RECEIVED_ADDONS_INTENT = "com.swype.android.inputmethod.SwypeSettings";
    public static final String RECEIVED_MESSAGES_INTENT = "com.swype.android.connect.ReceivedMessage";
    public static final String REFRESH_ADDONS_INTENT = "com.swype.android.connect.RefreshAddons";
    public static final String REFRESH_CONNECTION_DATA_INTENT = "com.swype.android.connect.RefreshConnectData";
    public static final String REFRESH_CONNECTION_INTENT = "com.swype.android.connect.RefreshConnect";
    public static final String REFRESH_INTENT = "com.swype.android.connect.Refresh";
    public static final String REFRESH_MESSAGES_INTENT = "com.swype.android.connect.RefreshMessages";
    public static final String REMOVE_LANGUAGE_INTENT = "com.swype.android.connect.RemoveLanguage";
    public static final String TASK_ADDON_AVAILABLE = "ADDON_AVAILABLE";
    public static final String TASK_MESSAGE_AVAILABLE = "MESSAGE_AVAILABLE";
    public static final String TASK_SEND_REPORTING = "SEND_REPORTING";
    public static final String TASK_UPDATE_LICENSE = "UPDATE_LICENSE";
    public static final String TASK_UPGRADE_AVAILABLE = "UPGRADE_AVAILABLE";
    private AddonManager addonManager;
    protected BuildProperties buildProperties;
    private ConnectConfiguration connectConfiguration;
    private ConnectManager connectManager;
    private String currentLocale;
    private String debugResponse;
    private DeviceManager deviceManager;
    private LanguageManager languageManager;
    private String languagesAvailable;
    private LicenseManager licenseManager;
    private Messenger mHostMessenger;
    private MessageManager messageManager;
    private PreferencesManager prefManager;
    private ReportingManager reportManager;
    private boolean reportingStatus;
    private SessionManager sessionManager;
    private String swib;
    private String swypeVersion;
    private SystemManager systemManager;
    private boolean trialStatus;
    private UpgradeManager upgradeManager;
    private boolean suppressAutomation = false;
    private DeviceState deviceIdState = DeviceState.INVALID;
    private SessionState curSessionState = SessionState.INVALID;
    private int managerStartStep = 0;
    protected int defaultLoadDelay = 60;
    protected int alarmUniqueId = 1123321232;
    private int devicePropertiesRecieved = 0;
    protected final IBinder connectBinder = new ConnectBinder();
    protected MessageHandler msgHandler = new MessageHandler(this);
    protected final Messenger messenger = new Messenger(this.msgHandler);

    public enum DeviceState {
        VALID,
        INVALID,
        PROCESSING
    }

    public interface ResponseListener {
        void onResponse(Response response);
    }

    public enum SessionState {
        VALID,
        INVALID,
        PROCESSING
    }

    public class ConnectBinder extends Binder {
        public ConnectBinder() {
        }

        public ConnectClient getService() {
            return ConnectClient.this;
        }
    }

    private static class MessageHandler extends Handler {
        static final /* synthetic */ boolean $assertionsDisabled;
        private final WeakReference<ConnectClient> connectRef;

        static {
            $assertionsDisabled = !ConnectClient.class.desiredAssertionStatus();
        }

        public MessageHandler(ConnectClient connect) {
            this.connectRef = new WeakReference<>(connect);
        }

        public void stop() {
            this.connectRef.clear();
            for (int what = 0; what <= 123; what++) {
                removeMessages(what);
            }
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            if (!$assertionsDisabled && msg.what > 123) {
                throw new AssertionError();
            }
            ConnectClient connect = this.connectRef.get();
            if (connect != null) {
                connect.handleMessage(this, msg);
            }
        }
    }

    protected void handleMessage(Handler handler, Message msg) {
        switch (msg.what) {
            case 0:
                if (this.systemManager != null) {
                    this.systemManager.sendPing();
                }
                break;
            case 1:
                sendStatus("Ping received.");
                break;
            case 2:
                Logger.d("Message: Send Device Registration");
                break;
            case 3:
                Logger.d("Message: Receive Device Registration");
                break;
            case 4:
                Logger.d("Message: Send Device Update");
                break;
            case 5:
                Logger.d("Message: Receive Device Update");
                break;
            case 6:
                Logger.d("Message: Send Device Verification");
                break;
            case 7:
                Logger.d("Message: Receive Device Verification");
                break;
            case 8:
                backupNow();
                Logger.d("Message: Send Device Registration Ack");
                break;
            case 9:
                if (getSessionId() != null && this.sessionManager != null) {
                    this.sessionManager.resetSession();
                }
                Logger.d("Message: Receive Device Registration Ack");
                break;
            case 10:
                Logger.d("Message: Send Session Create");
                break;
            case 11:
                Logger.d("Message: Receive Session Create");
                break;
            case 12:
                Logger.d("Message: Send Session Validate");
                break;
            case 13:
                Logger.d("Message: Receive Session Validate");
                break;
            case 14:
                Logger.d("Message: Send Session Invalidate");
                break;
            case 15:
                Logger.d("Message: Receive Session Invalidate");
                break;
            case 16:
                Logger.d("Message: Send License Request");
                break;
            case 17:
                Logger.d("Message: Receive License Request");
                break;
            case 18:
                Logger.d("Message: Send License Fetch");
                break;
            case 19:
                Logger.d("Message: Receive License Fetch");
                break;
            case 20:
                Logger.d("Message: Send License Ack");
                break;
            case 21:
                Logger.d("Message: Receive License Ack");
                if (this.languageManager != null) {
                    this.languageManager.receivedLicense();
                }
                break;
            case 22:
            case 23:
            case 26:
            case 27:
            case 28:
            case 29:
            case 30:
            case 31:
            case 32:
            case 33:
            case 46:
            case 47:
            case 48:
            case 49:
            case 50:
            case Config.TRIAL_LIMIT_DAYS_CONFIG /* 55 */:
            case Config.INTERNET_FIELD_LANGUAGE_CONFIG /* 56 */:
            case Config.SCREEN_SIZE_CONFIG /* 57 */:
            case Config.SUPPORTED_LANGUAGE_FEATURE_LIST_CONFIG /* 58 */:
            case Config.SWYPE_GESTURES_CONFIG /* 59 */:
            case Config.VoiceDictationProvider_CONFIG /* 60 */:
            case Config.HANDWRITING_EMBEDDED_CONFIG /* 61 */:
            case Config.INITIAL_WELCOME_STATUS_CONFIG /* 62 */:
            case Config.DEVICE_CHECK_STRING_CONFIG /* 63 */:
            case Config.OEM_CHECK_STRING_CONFIG /* 64 */:
            case Config.ALWAYS_SHOW_RETURN_KEY_ICON_CONFIG /* 65 */:
            case Config.BUBBLE_LIGHT_BACKGROUND_CONFIG /* 66 */:
            case Config.CONNECT_DISABLE_DATA_SETTING_CONFIG /* 67 */:
            case Config.CONNECT_ENABLE_CELLULAR_DATA_CONFIG /* 68 */:
            case Config.CYCLE_LANG_WITH_GLOBE_KEY_CONFIG /* 69 */:
            case 73:
            case 74:
            case 75:
            case 76:
            case 77:
            case 78:
            case 79:
            case 80:
            case 81:
            case 82:
            case 83:
            case 84:
            case 85:
            case 86:
            case 87:
            case 88:
            case 89:
            case 90:
            case 91:
            case 92:
            case 93:
            case 94:
            case 95:
            case 96:
            case 97:
            case Config.HAPTIC_FEEDBACK_DURATION_CONFIG /* 98 */:
            case Config.HWCL_COLOR_SET_CONFIG /* 99 */:
            default:
                Logger.d("Message is invalid (" + msg.what + ")");
                break;
            case 24:
                Logger.d("Message: Send Poll");
                break;
            case 25:
                Logger.d("Message: Receive Poll");
                break;
            case 34:
                Logger.d("Message: Command Device Register");
                if (this.deviceManager != null) {
                    this.deviceManager.registerDevice();
                }
                break;
            case 35:
                Logger.d("Message: Command Device Ack");
                if (this.deviceManager != null) {
                    this.deviceManager.registerDeviceAck();
                }
                break;
            case 36:
                Logger.d("Message: Command Device Update");
                if (this.deviceManager != null) {
                    this.deviceManager.updateDeviceRegistration();
                }
                break;
            case 37:
                Logger.d("Message: Command Device Validate");
                if (this.deviceManager != null && msg.obj != null && msg.obj.getClass() == Response.class) {
                    Response response = (Response) msg.obj;
                    if (response.parameters.containsKey("propertiesToValidate")) {
                        this.deviceManager.onResponse(response);
                    }
                    break;
                }
                break;
            case 38:
                Logger.d("Message: Command Session Create");
                if (this.sessionManager != null) {
                    this.sessionManager.createSession();
                }
                break;
            case 39:
                Logger.d("Message: Command Session Validate");
                if (this.sessionManager != null) {
                    this.sessionManager.validateSession();
                }
                break;
            case 40:
                Logger.d("Message: Command Session Invalidate");
                if (this.sessionManager != null) {
                    this.sessionManager.invalidateSession();
                }
                break;
            case 41:
                Logger.d("Message: Command License Request");
                boolean immediate = msg.getData().getBoolean(DEFAULT_KEY);
                if (this.licenseManager != null) {
                    if (this.licenseManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                        this.licenseManager.requestLicense(immediate);
                    } else {
                        handler.sendMessageDelayed(Message.obtain(msg), 1500L);
                    }
                }
                break;
            case 42:
                Logger.d("Message: Command License Fetch");
                if (this.licenseManager != null) {
                    this.licenseManager.fetchLicense();
                }
                break;
            case 43:
                Logger.d("Message: Command License Ack");
                if (this.licenseManager != null) {
                    this.licenseManager.ackLicenseFile();
                }
                break;
            case 44:
                Logger.d("Message: Retrieve Message");
                if (this.messageManager != null) {
                    this.messageManager.getNextMessage();
                }
                break;
            case 45:
                String messageId = msg.getData().getString(DEFAULT_KEY);
                Logger.d("Message Retrieve Message by ID(" + messageId + ")");
                if (this.messageManager != null) {
                    this.messageManager.getMessage(messageId);
                }
                break;
            case 51:
                String lang = msg.getData().getString(DEFAULT_KEY);
                this.languageManager.getLanguagePack(lang);
                break;
            case 52:
                this.languageManager.prepareForUpgrade();
                break;
            case 53:
                this.languageManager.upgrade();
                break;
            case 54:
                Logger.d("MESSAGE_COMMAND_REFRESH_LANGUAGE_MANAGER");
                Intent i = new Intent("com.swype.android.connect.Refresh");
                sendBroadcast(i);
                break;
            case 70:
                Logger.d("Message: Session is invalid");
                if (this.sessionManager != null) {
                    this.sessionManager.systemInvalidateSession();
                }
                break;
            case 71:
                Logger.d("Message: Device is invalid");
                break;
            case 72:
                String message = (String) msg.obj;
                Logger.d("Message: " + message);
                break;
            case 100:
                Logger.d("Message: Client Register");
                this.mHostMessenger = msg.replyTo;
                if (msg.peekData() != null) {
                    this.suppressAutomation = msg.getData().getBoolean(AUTOMATION_SUPPRESSED, false);
                    boolean enableDataConnection = msg.getData().getBoolean(ENABLE_DATA_CONNECTION, false);
                    if (!FilePreference.exists(getApplicationContext(), "ENABLE_DATA_CONNECTION_PREF")) {
                        FilePreference.saveBoolPreference(getApplicationContext(), "ENABLE_DATA_CONNECTION_PREF", enableDataConnection);
                    }
                }
                managerStartComplete("Client Registered");
                sendMessageToHost(73);
                sendMessageToHost(81);
                sendMessageToHost(82);
                sendMessageToHost(86);
                sendMessageToHost(93);
                sendMessageToHost(94);
                refreshClientState();
                break;
            case 101:
                Logger.d("Message: Client Unregister");
                this.mHostMessenger = null;
                this.managerStartStep = 0;
                break;
            case 102:
                String stats = msg.getData().getString(DEFAULT_KEY);
                this.reportManager.addStatsFromString(stats);
                Logger.d("Message: client send stat reporting");
                break;
            case 103:
                Logger.d("Message: client send aggregate reporting");
                break;
            case 104:
                Logger.d("Message: Swype version");
                String currentVersion = msg.getData().getString(DEFAULT_KEY);
                setSwypeVersion(currentVersion);
                managerStartComplete(ConnectManager.class.toString());
                break;
            case 105:
                Logger.d("Message: Receive License Check Threshold");
                if (this.licenseManager != null) {
                    this.licenseManager.setLicenseCheckThreshold(msg.getData().getString(DEFAULT_KEY));
                }
                break;
            case 106:
                Logger.d("Message: Receive License Expiration");
                if (this.licenseManager != null) {
                    this.licenseManager.setLicenseExpiration(msg.getData().getString(DEFAULT_KEY));
                }
                break;
            case 107:
                Logger.d("Message: Receive License Checksum");
                if (this.licenseManager != null) {
                    this.licenseManager.ackLicenseFileChecksum(msg.getData().getString(DEFAULT_KEY));
                }
                break;
            case 108:
                Logger.d("Message: Receive Languages Available");
                this.languagesAvailable = msg.getData().getString(DEFAULT_KEY);
                if (this.languagesAvailable.length() == 0) {
                    Runnable r = new Runnable() { // from class: com.swype.android.connect.ConnectClient.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ConnectClient.this.sendMessageToHost(73);
                        }
                    };
                    handler.postDelayed(r, 1500L);
                } else {
                    managerStartComplete(ConnectManager.class.toString());
                }
                break;
            case 109:
                this.currentLocale = msg.getData().getString(DEFAULT_KEY);
                Logger.d("Message: Receive Locale Change = " + this.currentLocale);
                if (this.currentLocale == null) {
                    Runnable r2 = new Runnable() { // from class: com.swype.android.connect.ConnectClient.5
                        @Override // java.lang.Runnable
                        public void run() {
                            ConnectClient.this.sendMessageToHost(81);
                        }
                    };
                    handler.postDelayed(r2, 1500L);
                }
                if (this.addonManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                    this.addonManager.refreshAddons();
                }
                break;
            case 110:
                Logger.d("Message: Receive SWIB");
                this.swib = msg.getData().getString(DEFAULT_KEY);
                if (this.swib == null) {
                    Runnable r3 = new Runnable() { // from class: com.swype.android.connect.ConnectClient.2
                        @Override // java.lang.Runnable
                        public void run() {
                            ConnectClient.this.sendMessageToHost(82);
                        }
                    };
                    handler.postDelayed(r3, 1500L);
                } else {
                    managerStartComplete(ConnectManager.class.toString());
                }
                break;
            case 111:
                Logger.d("Message: MESSAGE_CLIENT_UPGRADE_DOWNLOAD");
                this.upgradeManager.fetchAPK();
                break;
            case 112:
                Logger.d("Message: MESSAGE_CLIENT_UPGRADE_INSTALL");
                this.upgradeManager.upgrade();
                break;
            case 113:
                if (this.languagesAvailable.length() == 0) {
                    Runnable r4 = new Runnable() { // from class: com.swype.android.connect.ConnectClient.6
                        @Override // java.lang.Runnable
                        public void run() {
                            ConnectClient.this.sendMessageToHost(73);
                        }
                    };
                    handler.postDelayed(r4, 1500L);
                }
                break;
            case 114:
                String language = msg.getData().getString(DEFAULT_KEY);
                Logger.d("Message: MESSAGE_CLIENT_LANGUAGE_FETCH -- language: " + language);
                this.languageManager.getLanguagePack(language);
                break;
            case 115:
                Logger.d("Message: MESSAGE_CLIENT_LANGUAGE_INSTALLED msg.arg1=" + msg.arg1);
                String language2 = msg.getData().getString(DEFAULT_KEY);
                if (msg.arg1 == Integer.MIN_VALUE) {
                    this.languageManager.finishLanguageInstall(language2);
                } else if (msg.arg1 == 0) {
                    this.languageManager.unwind();
                }
                break;
            case 116:
                Logger.d("Message: MESSAGE_CLIENT_LANGUAGE_UNINSTALLED");
                String language3 = msg.getData().getString(DEFAULT_KEY);
                if (msg.arg1 == Integer.MIN_VALUE) {
                    this.languageManager.finishLanguageRemove(language3);
                } else if (msg.arg1 == 0) {
                    this.languageManager.removeLanguage(language3);
                }
                break;
            case 117:
                Logger.d("Message: MESSAGE_CLIENT_SET_LANGUAGE_DISPLAY_NAMES");
                HashMap<String, String> langsMap = (HashMap) msg.getData().getSerializable(DEFAULT_KEY);
                this.languageManager.setDisplayLanguages(langsMap);
                break;
            case 118:
                Logger.d("Message: MESSAGE_CLIENT_CANCEL_LANGUAGE_DOWNLOAD");
                break;
            case 119:
                Logger.d("Message: Receive License Status");
                if (this.licenseManager != null) {
                    this.licenseManager.setLicenseCheckThreshold(msg.getData().getString(DEFAULT_KEY));
                }
                break;
            case 120:
                Logger.d("Message: Receive Trial Status");
                if (!msg.getData().containsKey(DEFAULT_KEY)) {
                    Runnable r5 = new Runnable() { // from class: com.swype.android.connect.ConnectClient.3
                        @Override // java.lang.Runnable
                        public void run() {
                            ConnectClient.this.sendMessageToHost(93);
                        }
                    };
                    handler.postDelayed(r5, 1500L);
                } else {
                    this.trialStatus = msg.getData().getBoolean(DEFAULT_KEY);
                    saveEncryptedPreference(DeviceManager.DEVICE_TRIAL_PREFERENCE, Boolean.toString(getTrialStatus()));
                    managerStartComplete(ConnectManager.class.toString());
                }
                break;
            case 121:
                Logger.d("Message: Receive Reporting Status");
                if (!msg.getData().containsKey(DEFAULT_KEY)) {
                    Runnable r6 = new Runnable() { // from class: com.swype.android.connect.ConnectClient.4
                        @Override // java.lang.Runnable
                        public void run() {
                            ConnectClient.this.sendMessageToHost(94);
                        }
                    };
                    handler.postDelayed(r6, 1500L);
                } else {
                    this.reportingStatus = Boolean.valueOf(msg.getData().getBoolean(DEFAULT_KEY)).booleanValue();
                    managerStartComplete(ConnectManager.class.toString());
                }
                break;
            case 122:
                Logger.d("Message: MESSAGE_CLIENT_START_IMMEDIDATELY");
                if (this.deviceManager.getManagerStartState() == AbstractCommandManager.managerState.DISABLED) {
                    setStartAlarm(System.currentTimeMillis());
                }
                break;
        }
    }

    public void sendMessageToHost(int what) {
        Message send = Message.obtain((Handler) null, what);
        sendMessageToHost(send);
    }

    public void sendMessageToHost(int what, String obj) {
        Message send = Message.obtain((Handler) null, what);
        Bundle data = new Bundle();
        data.putString(DEFAULT_KEY, obj);
        send.setData(data);
        sendMessageToHost(send);
    }

    public void sendMessageToHost(int what, Bundle b) {
        Message send = Message.obtain((Handler) null, what);
        send.setData(b);
        sendMessageToHost(send);
    }

    private void sendMessageToHost(Message msg) {
        if (this.mHostMessenger != null) {
            try {
                this.mHostMessenger.send(msg);
            } catch (RemoteException e) {
                this.mHostMessenger = null;
            }
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent i) {
        String connection = i.getStringExtra(CONNECTION_TYPE);
        if (connection == null || !connection.equals(CONNECTION_LOCAL)) {
            return this.messenger.getBinder();
        }
        this.suppressAutomation = true;
        return this.connectBinder;
    }

    @Override // android.app.Service
    public void onCreate() {
        this.managerStartStep = 0;
        this.connectConfiguration = new ConnectConfiguration(this);
        overrideTimerValues();
        this.buildProperties = new BuildProperties(this);
        Logger.configure("SwypeConnect", getConfigurationIntValue(ConnectConfiguration.PROPERTY_LOGGING));
        this.prefManager = new PreferencesManager(this);
        this.connectManager = new ConnectManager(this);
        this.deviceManager = new DeviceManager(this);
        this.sessionManager = new SessionManager(this);
        this.licenseManager = new LicenseManager(this);
        this.systemManager = new SystemManager(this);
        this.reportManager = new ReportingManager(this);
        this.upgradeManager = new UpgradeManager(this);
        this.messageManager = new MessageManager(this);
        this.languageManager = new LanguageManager(this);
        this.addonManager = new AddonManager(this);
        this.defaultLoadDelay = this.connectConfiguration.getIntProperty(ConnectConfiguration.PROPERTY_DEFAULT_LOADTIME);
        super.onCreate();
    }

    public String getConfigurationValue(String name) {
        return this.connectConfiguration.getProperty(name);
    }

    public int getConfigurationIntValue(String name) {
        return this.connectConfiguration.getIntProperty(name);
    }

    public void backupNow() {
        sendMessageToHost(87);
    }

    public void notifyPossibleUpgrade() {
        Logger.d("ConnectClient.notifyPossibleUpgrade()");
        this.upgradeManager.possibleSwypeUpgrade();
    }

    public void startClientAfterAlarm() {
        Logger.i("Alarm Complete, starting Connect");
        SharedPreferences prefs = getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(DEVICE_FIRST_TIMESTARTUP_PREFERENCE, true);
        editor.commit();
        managerStartComplete(FIRST_TIME_STARTUP_COMPLETE);
    }

    private void setStartAlarm(long triggerAtTime) {
        Intent intent = new Intent();
        intent.setClass(getApplicationContext(), ConnectClient.class);
        intent.putExtra(ALARM_CLASS, ConnectClient.class.toString());
        intent.putExtra(ALARM_TYPE, INITIAL_STARTUP_ALARM);
        PendingIntent pendingIntent = PendingIntent.getService(getApplicationContext(), this.alarmUniqueId, intent, 1073741824);
        AlarmManager alarm = (AlarmManager) getSystemService("alarm");
        Logger.i("Delaying start of Connect, this is the first time its started on this device");
        alarm.set(0, triggerAtTime, pendingIntent);
    }

    public void managerStartComplete(String className) {
        if (this.managerStartStep == 0) {
            this.managerStartStep++;
            this.connectManager.start();
            return;
        }
        if (ConnectManager.class.toString().equals(className)) {
            if (this.devicePropertiesRecieved == 4) {
                SharedPreferences prefs = getPrivatePreferences();
                boolean hasRunFirstTime = prefs.getBoolean(DEVICE_FIRST_TIMESTARTUP_PREFERENCE, false);
                if (!hasRunFirstTime) {
                    long triggerAtTime = DeviceManager.convertSecondsToTimeStamp(this.defaultLoadDelay);
                    if (triggerAtTime <= System.currentTimeMillis()) {
                        managerStartComplete(FIRST_TIME_STARTUP_COMPLETE);
                    } else {
                        setStartAlarm(triggerAtTime);
                    }
                } else {
                    managerStartComplete(FIRST_TIME_STARTUP_COMPLETE);
                }
                this.devicePropertiesRecieved = 0;
                return;
            }
            this.devicePropertiesRecieved++;
            return;
        }
        if (FIRST_TIME_STARTUP_COMPLETE.equals(className)) {
            this.deviceManager.start();
            return;
        }
        if (DeviceManager.class.toString().equals(className)) {
            this.sessionManager.start();
            return;
        }
        if (SessionManager.class.toString().equals(className)) {
            this.licenseManager.start();
            this.systemManager.start();
            this.reportManager.start();
            this.upgradeManager.start();
            this.messageManager.start();
            this.addonManager.start();
            this.languageManager.start();
            return;
        }
        if (LanguageManager.class.toString().equals(className)) {
            this.deviceManager.postStart();
            this.languageManager.upgrade();
            this.addonManager.getList();
            sendMessageToHost(95);
        }
    }

    @Override // android.app.Service
    public void onStart(Intent intent, int startId) {
        handleCommand(intent);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        handleCommand(intent);
        return 1;
    }

    protected void handleCommand(Intent intent) {
        if (intent != null) {
            Bundle extras = intent.getExtras();
            String action = intent.getAction();
            if (action != null && action.equals(REFRESH_MESSAGES_INTENT)) {
                this.messageManager.refreshMessages();
                return;
            }
            if (action != null && action.equals(REFRESH_ADDONS_INTENT)) {
                this.addonManager.refreshAddons();
                return;
            }
            if (action != null && action.equals(REFRESH_CONNECTION_INTENT)) {
                this.sessionManager.poll();
                return;
            }
            if (action != null && action.equals(DOWNLOAD_LANGUAGE_INTENT)) {
                if (this.languageManager != null && this.languageManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                    Logger.d("DownloadLanguage Intent received!");
                    this.languageManager.getLanguagePack(extras.getString(DEFAULT_KEY));
                    return;
                }
                return;
            }
            if (action != null && action.equals(REMOVE_LANGUAGE_INTENT)) {
                this.languageManager.removeLanguages(extras.getString(DEFAULT_KEY));
                return;
            }
            if (action != null && action.equals(INSTALL_ADDON_INTENT)) {
                this.addonManager.userRequestedInstallAddon(extras.getString(DEFAULT_KEY));
                return;
            }
            if (extras != null) {
                String alarmClass = extras.getString(ALARM_CLASS);
                String alarmType = extras.getString(ALARM_TYPE);
                if (alarmClass != null && alarmType != null) {
                    if (DeviceManager.class.toString().equals(alarmClass) && this.deviceManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                        this.deviceManager.alarmNotification(alarmType, extras);
                        return;
                    }
                    if (LicenseManager.class.toString().equals(alarmClass) && this.licenseManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                        this.licenseManager.alarmNotification(alarmType, extras);
                        return;
                    }
                    if (ReportingManager.class.toString().equals(alarmClass) && this.reportManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                        this.reportManager.alarmNotification(alarmType, extras);
                        return;
                    }
                    if (SessionManager.class.toString().equals(alarmClass) && this.sessionManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                        this.sessionManager.alarmNotification(alarmType, extras);
                        return;
                    }
                    if (SystemManager.class.toString().equals(alarmClass) && this.systemManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                        this.systemManager.alarmNotification(alarmType, extras);
                        return;
                    }
                    if (MessageManager.class.toString().equals(alarmClass) && this.messageManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                        this.messageManager.alarmNotification(alarmType, extras);
                        return;
                    }
                    if (UpgradeManager.class.toString().equals(alarmClass) && this.upgradeManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                        this.upgradeManager.alarmNotification(alarmType, extras);
                        return;
                    }
                    if (LanguageManager.class.toString().equals(alarmClass)) {
                        this.languageManager.alarmNotification(alarmType, extras);
                        return;
                    }
                    if (AddonManager.class.toString().equals(alarmClass) && this.addonManager.getManagerStartState() == AbstractCommandManager.managerState.STARTED) {
                        this.addonManager.alarmNotification(alarmType, extras);
                    } else if (ConnectClient.class.toString().equals(alarmClass)) {
                        alarmNotification(alarmType, extras);
                    } else {
                        Logger.d("    Not for the managers");
                    }
                }
            }
        }
    }

    public void alarmNotification(String type, Bundle data) {
        if (type.equals(INITIAL_STARTUP_ALARM)) {
            startClientAfterAlarm();
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.msgHandler.stop();
        this.connectConfiguration.destroy();
        this.languageManager.destroy();
        this.messageManager.destroy();
        this.upgradeManager.destroy();
        this.systemManager.destroy();
        this.reportManager.destroy();
        this.licenseManager.destroy();
        this.sessionManager.destroy();
        this.deviceManager.destroy();
        this.connectManager.destroy();
        this.addonManager.destroy();
        super.onDestroy();
    }

    public void postMessage(int message) {
        Message msg = this.msgHandler.obtainMessage(message);
        this.msgHandler.sendMessage(msg);
    }

    public void postMessage(Message msg) {
        this.msgHandler.sendMessage(msg);
    }

    public void postMessageDelayed(Message msg, long millis) {
        this.msgHandler.sendMessageDelayed(msg, millis);
    }

    public void postMessageDelayed(int message, long millis) {
        Message msg = this.msgHandler.obtainMessage(message);
        this.msgHandler.sendMessageDelayed(msg, millis);
    }

    public void sendStatus(String message) {
        Message send = this.msgHandler.obtainMessage(72);
        send.obj = message;
        postMessage(send);
    }

    public Handler getHandler() {
        return this.msgHandler;
    }

    public void sendCommand(Command command) {
        this.connectManager.sendCommand(command);
    }

    public void registerResponseListener(ResponseListener l) {
        this.connectManager.registerResponseListener(l);
    }

    public String getSwypeDeviceId() {
        return this.deviceManager.getDeviceId();
    }

    public String getSessionId() {
        return this.sessionManager.getSessionId();
    }

    public void setDeviceIdState(DeviceState state) {
        this.deviceIdState = state;
    }

    public void setSessionState(SessionState state) {
        this.curSessionState = state;
    }

    public SharedPreferences getPrivatePreferences() {
        return this.prefManager.getPrivateSettings();
    }

    public static SharedPreferences getPrivatePreferences(Context ctx) {
        return PreferencesManager.getPrivateSettings(ctx);
    }

    public void saveEncryptedPreference(String prefKey, String value) {
        SharedPreferences.Editor editor = getPrivatePreferences().edit();
        editor.putString(prefKey, EncryptUtils.encryptString(value));
        editor.commit();
    }

    public String getEncryptedPreference(String key, String defaultValue) {
        return getEncryptedPreference(this, key, defaultValue);
    }

    public static String getEncryptedPreference(Context ctx, String key, String defaultValue) {
        String value = getPrivatePreferences(ctx).getString(key, null);
        if (value != null) {
            value = EncryptUtils.decryptString(value);
        }
        if (value == null) {
            return defaultValue;
        }
        return value;
    }

    public static boolean isDataConnectionPermitted(Context ctx) {
        return FilePreference.readBoolPreference(ctx.getApplicationContext(), "ENABLE_DATA_CONNECTION_PREF", true);
    }

    public static boolean hasWifiConnection(Context ctx) {
        return ConnectManager.checkAvailableWifiConnection(ctx);
    }

    public static boolean hasCellularConnection(Context ctx) {
        return ConnectManager.checkAvailableCellularConnection(ctx);
    }

    public void saveStringPreference(String prefKey, String value) {
        SharedPreferences.Editor editor = getPrivatePreferences().edit();
        editor.putString(prefKey, value);
        editor.commit();
    }

    public String getStringPreference(String key, String defaultValue) {
        String value = getPrivatePreferences().getString(key, null);
        if (value == null) {
            return defaultValue;
        }
        return value;
    }

    public void setDebugResponse(String responseCode) {
        this.debugResponse = responseCode;
    }

    public String getDebugResponse() {
        String response = this.debugResponse;
        return response;
    }

    public String getSwypeVersion() {
        return this.swypeVersion;
    }

    public void setSwypeVersion(String version) {
        this.swypeVersion = version;
    }

    public String getLanguagesAvailable() {
        return this.languagesAvailable;
    }

    public String getSwib() {
        return this.swib;
    }

    public boolean getTrialStatus() {
        return this.trialStatus;
    }

    public boolean getReportingStatus() {
        return this.reportingStatus;
    }

    public boolean isAutomationSuppressed() {
        return this.suppressAutomation;
    }

    private void refreshClientState() {
        this.deviceManager.loadPreferences();
    }

    public void clearConnectSettings() {
        SharedPreferences.Editor e = getPrivatePreferences().edit();
        e.clear();
        e.commit();
    }

    public void setConnectSettings(String settings) {
        this.connectConfiguration = new ConnectConfiguration(this, settings);
        Logger.configure("SwypeConnect", getConfigurationIntValue(ConnectConfiguration.PROPERTY_LOGGING));
    }

    public boolean isDataCollectionPermitted() {
        if (getReportingStatus()) {
            return getPrivatePreferences().getBoolean(ENABLE_DATA_COLLECTION_PREF, true);
        }
        return false;
    }

    @Override // com.swype.android.connect.BuildProps
    public HashMap<String, String> getDeviceProperties() {
        return this.buildProperties.getDeviceProperties();
    }

    @Override // com.swype.android.connect.BuildProps
    public String[] compareDeviceProperties(HashMap<String, String> oldProperties, String[] whichProperties, boolean skipAirplaneModeProps) {
        return this.buildProperties.compareDeviceProperties(oldProperties, whichProperties, skipAirplaneModeProps);
    }

    public String getCurrentLocale() {
        return this.currentLocale;
    }

    public void performTask(String task) {
        if (!isAutomationSuppressed()) {
            if (task.equals(TASK_MESSAGE_AVAILABLE)) {
                postMessage(44);
                return;
            }
            if (task.equals(TASK_UPDATE_LICENSE)) {
                Message msg = getHandler().obtainMessage(41);
                Bundle data = new Bundle();
                data.putBoolean(DEFAULT_KEY, true);
                msg.setData(data);
                postMessage(msg);
                return;
            }
            if (task.equals(TASK_UPGRADE_AVAILABLE)) {
                this.upgradeManager.checkForUpgrade();
                return;
            } else {
                if (task.equals("ADDON_AVAILABLE")) {
                    this.addonManager.getList();
                    return;
                }
                return;
            }
        }
        if (task.equals(TASK_SEND_REPORTING)) {
            this.reportManager.sendReportingNow();
        }
    }

    public boolean isOnline() {
        return this.connectManager.isOnline();
    }

    public void systemInvalidate() {
        if (this.sessionManager != null) {
            this.sessionManager.systemInvalidateSession();
        }
    }

    public void overrideTimerValues() {
        HashMap<String, String> timers = new HashMap<>();
        timers.put("DEFAULT_DELAY", getEncryptedPreference("DEFAULT_DELAY", "0"));
        timers.put("POLLING_FREQUENCY", getEncryptedPreference("POLLING_FREQUENCY", "0"));
        timers.put("REPORTING_FREQUENCY", getEncryptedPreference("REPORTING_FREQUENCY", "0"));
        this.connectConfiguration.overrideValues(timers);
    }
}
