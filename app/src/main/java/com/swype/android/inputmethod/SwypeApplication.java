package com.swype.android.inputmethod;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.util.Log;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.connect.ConnectManager;
import com.swype.android.jni.SwypeCore;
import com.swype.android.oem.CarrierID;
import com.swype.android.security.License;
import com.swype.android.service.SwypeConnect;
import com.swype.android.settings.SettingsManager;
import com.swype.android.util.BitmapCache;
import com.swype.android.widget.KeyboardBitmapManager;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class SwypeApplication extends Application implements SwypeCore.LicenseManagerCallback {
    public static final String ASSET_DATA_FILES_FOLDER = "files";
    private static final int BITMAP_CACHE_CAPACITY = 2;
    private static final String DEFAULT_TIP_DURATION = "3";
    private static final String INACTIVE_LANGUAGES_LIST_FILE = "inactivelang.txt";
    private static final String LICENSE_FILE_ON_APK = "files/license.dat";
    private static final String PREFERENCE_KEY_EULA_ACCEPTED = "PREFERENCE_KEY_EULA_ACCEPTED";
    private static final String SWYPE_PREF_KEY_VERSION = "SWYPE_VERSION";
    private static final long WAIT_TIME_AFTER_LANGUAGE_CHANGE = 1000;
    protected SwypeConnect connectClient;
    private int fontFlags;
    private boolean isHapticOn;
    private boolean isSilentMode;
    private boolean languageChangeFlag;
    private long languageChangeTimestamp;
    private License license;
    private SettingsManager settingsManager;
    private SwypeCore swypeCore;
    private Handler swypeIMHandler;
    public static String NATIVE_LIB_FILE_DIR = "/data/data/com.swype.android.inputmethod/lib";
    public static String SYSTEM_NATIVE_LIB_FILE_DIR = "/system/lib";
    public static String DEFAULT_NATIVE_LIB_FILE_NAME = "libSwypeCore.so";
    public static String NATIVE_LIB_VERSION_FILE_NAME = "libSwypeCore.so";
    public static String NATIVE_DATA_FILE_DIR = "/data/data/com.swype.android.inputmethod/swypedata";
    private static String NATIVE_DATA_TUTORIAL_DIR = NATIVE_DATA_FILE_DIR + "/Tutorial";
    private static String NATIVE_DATA_FILE_UDB_DIR = NATIVE_DATA_FILE_DIR + "/udb";
    private static final String LICENSE_FILE = "license.dat";
    private static String LICENSE_FILE_ON_FILESYSTEM = NATIVE_DATA_FILE_DIR + "/" + LICENSE_FILE;
    public static final Uri BASE_HELP_URI = Uri.parse("file:///android_asset/files/");
    public static final Uri NATIVE_DATA_FILE_URI = Uri.parse("file:///data/data/com.swype.android.inputmethod/swypedata/");
    public static String SWYPE_VERSION = ConnectManager.EMPTY;
    static final String[] FILE_SUFFIX_TO_DELETE = {".zdb.le", ".zkb.le", ".htm", ".lst", ".dat", ".ini"};
    private boolean isConnectEnabled = false;
    private final BitmapCache choiceWindowBitmapCache = new BitmapCache(2);
    private final BitmapCache inputWindowBitmapCache = new BitmapCache(2);
    private PeriodicTaskRunner taskRunner = new PeriodicTaskRunner();

    public ContentObserver registerHapticSettingsObserver(Handler handler) {
        ContentObserver observer = new ContentObserver(handler) { // from class: com.swype.android.inputmethod.SwypeApplication.1
            @Override // android.database.ContentObserver
            public void onChange(boolean selfChange) {
                SwypeApplication.this.updateHapticSetting();
            }
        };
        getContentResolver().registerContentObserver(Settings.System.getUriFor("haptic_feedback_enabled"), false, observer);
        return observer;
    }

    public ContentObserver registerTouchToneSettingsObserver(Handler handler) {
        ContentObserver observer = new ContentObserver(handler) { // from class: com.swype.android.inputmethod.SwypeApplication.2
            @Override // android.database.ContentObserver
            public void onChange(boolean selfChange) {
                SwypeApplication.this.updateSilentMode();
            }
        };
        getContentResolver().registerContentObserver(Settings.System.getUriFor("dtmf_tone"), false, observer);
        return observer;
    }

    public void unregisterSettingsObserver(ContentObserver observer) {
        getContentResolver().unregisterContentObserver(observer);
    }

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        updateSystemPaths();
        if (this.swypeCore == null) {
            this.swypeCore = new SwypeCore(this);
            this.swypeCore.registgerLicenseCallback(this);
        }
    }

    public SwypeCore getSwypeCore() {
        return this.swypeCore;
    }

    public SettingsManager getSettingsManager() {
        if (this.settingsManager == null) {
            this.settingsManager = new SettingsManager(this, this.swypeCore);
        }
        return this.settingsManager;
    }

    public PeriodicTaskRunner getTaskRunner() {
        return this.taskRunner;
    }

    @Override // android.app.Application, android.content.ComponentCallbacks
    public void onLowMemory() {
        super.onLowMemory();
        KeyboardBitmapManager.clearCache();
    }

    public Bitmap getBitmap(int whichWindow, int width, int height) {
        String key = String.format("%dx%d", Integer.valueOf(width), Integer.valueOf(height));
        return whichWindow == 0 ? this.inputWindowBitmapCache.getBitmap(key, width, height) : this.choiceWindowBitmapCache.getBitmap(key, width, height);
    }

    public void checkLocaleChange() {
        checkLocaleChange(false);
    }

    public synchronized void checkLocaleChange(boolean forceChange) {
        String lastLocale;
        Locale locale = Locale.getDefault();
        String currentLocale = locale.getLanguage() + XMLResultsHandler.SEP_HYPHEN + locale.getCountry();
        String currentLang = this.swypeCore.getMessageLanguage();
        boolean doChangeLocalForSwype = forceChange;
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
        if (!sp.contains(SwypeInputMethod.SWYPE_PREF_KEY_LAST_LOCALE) || (lastLocale = sp.getString(SwypeInputMethod.SWYPE_PREF_KEY_LAST_LOCALE, null)) == null || !lastLocale.equals(currentLocale)) {
            doChangeLocalForSwype = true;
        }
        if (doChangeLocalForSwype) {
            SharedPreferences.Editor edit = sp.edit();
            edit.remove(SwypeInputMethod.SWYPE_PREF_KEY_LAST_LOCALE);
            edit.putString(SwypeInputMethod.SWYPE_PREF_KEY_LAST_LOCALE, currentLocale);
            edit.commit();
            this.swypeCore.setLocale(locale.getLanguage(), locale.getCountry());
            this.languageChangeFlag = true;
            if (this.connectClient != null) {
                this.connectClient.setLocale(locale.getLanguage());
            }
            if (currentLang != null) {
                SwypeCore.LanguageList list = this.swypeCore.getSupportedLanguages();
                Boolean[] isActive = new Boolean[list.isActive.length];
                for (int i = 0; i < list.isActive.length; i++) {
                    isActive[i] = Boolean.valueOf(list.isActive[i]);
                }
                setNextAppropriateLanguage(currentLang, list.langNames, isActive);
            }
        }
    }

    private synchronized void setNextAppropriateLanguage(String currentLang, String[] langNames, Boolean[] isActive) {
        String firstActive = null;
        if (langNames != null) {
            if (langNames.length > 0) {
                boolean found = false;
                boolean resetActiveLanguages = false;
                for (int i = 0; i < langNames.length; i++) {
                    if (firstActive == null && isActive[i].booleanValue()) {
                        firstActive = langNames[i];
                    }
                    if (langNames[i].equals(currentLang)) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    Locale locale = Locale.getDefault();
                    currentLang = this.swypeCore.getLanguageForLocale(locale.getLanguage(), locale.getCountry());
                    boolean matchForLocale = false;
                    boolean matchIsActive = false;
                    for (int i2 = 0; i2 < langNames.length; i2++) {
                        if (langNames[i2].equals(currentLang)) {
                            matchForLocale = true;
                            if (!isActive[i2].booleanValue()) {
                                break;
                            }
                            matchIsActive = true;
                            break;
                        }
                    }
                    if (!matchIsActive && firstActive != null) {
                        resetActiveLanguages = true;
                        currentLang = firstActive;
                    } else if (!matchForLocale && !matchIsActive) {
                        resetActiveLanguages = true;
                        currentLang = langNames[0];
                    }
                    setMessageLanguage(currentLang);
                }
                if (resetActiveLanguages) {
                    StringBuffer inactiveLangs = new StringBuffer();
                    for (int i3 = 0; i3 < isActive.length; i3++) {
                        if (currentLang.equals(langNames[i3])) {
                            isActive[i3] = true;
                        }
                        if (!isActive[i3].booleanValue()) {
                            if (inactiveLangs.length() > 0) {
                                inactiveLangs.append(XMLResultsHandler.SEP_COMMA);
                            }
                            inactiveLangs.append(langNames[i3]);
                        }
                    }
                    this.swypeCore.setListOfInactiveLanguages(inactiveLangs.toString());
                }
            }
        }
        broadcastCurrentLanguage();
    }

    public synchronized void validateActiveLanguage(String[] removingLanguages) {
        String currentLang = this.swypeCore.getMessageLanguage();
        boolean isLanguageBeingRemoved = false;
        for (String lang : removingLanguages) {
            if (lang.equals(currentLang)) {
                isLanguageBeingRemoved = true;
                break;
            }
        }
        if (isLanguageBeingRemoved) {
            SwypeCore.LanguageList list = this.swypeCore.getSupportedLanguages();
            ArrayList<String> langNames = new ArrayList<>();
            ArrayList<Boolean> isActive = new ArrayList<>();
            for (String lang2 : removingLanguages) {
                boolean found = false;
                int itemIdx = 0;
                for (int i = list.langNames.length - 1; i >= 0; i--) {
                    if (list.langNames[i].equals(lang2)) {
                        found = true;
                        itemIdx = i;
                        break;
                    }
                }
                if (found) {
                    langNames.add(list.langNames[itemIdx]);
                    isActive.add(Boolean.valueOf(list.isActive[itemIdx]));
                }
            }
            setNextAppropriateLanguage(currentLang, (String[]) langNames.toArray(new String[0]), (Boolean[]) isActive.toArray(new Boolean[0]));
        }
    }

    public String getMessageLanguage(boolean checkLocale) {
        String currentLanguage = this.swypeCore.getMessageLanguage();
        if (currentLanguage == null && checkLocale) {
            checkLocaleChange();
            return this.swypeCore.getMessageLanguage();
        }
        return currentLanguage;
    }

    public synchronized void setMessageLanguage(String langName) {
        this.languageChangeFlag = true;
        this.swypeCore.setMessageLanguage(langName);
        broadcastCurrentLanguage(langName);
    }

    public void setHandler(Handler h) {
        this.swypeIMHandler = h;
    }

    public Handler getHandler() {
        return this.swypeIMHandler;
    }

    public boolean isSilentMode() {
        return this.isSilentMode;
    }

    public synchronized boolean updateSilentMode() {
        try {
            this.isSilentMode = Settings.System.getInt(getContentResolver(), "dtmf_tone") == 0;
        } catch (Settings.SettingNotFoundException e) {
            this.isSilentMode = false;
        }
        return this.isSilentMode;
    }

    public boolean isHapticOn() {
        return this.isHapticOn;
    }

    public synchronized boolean updateHapticSetting() {
        try {
            this.isHapticOn = Settings.System.getInt(getContentResolver(), "haptic_feedback_enabled") != 0;
            SwypeCore core = getSwypeCore();
            if (this.isHapticOn) {
                this.isHapticOn = core.getSettingBool(85);
            }
        } catch (Resources.NotFoundException e) {
        } catch (Settings.SettingNotFoundException e2) {
            this.isHapticOn = false;
        }
        return this.isHapticOn;
    }

    public void initSettings() {
        if (this.swypeIMHandler == null) {
            updateHapticSetting();
            updateSilentMode();
        }
    }

    public void hideKeyboard() {
        if (this.swypeIMHandler != null) {
            this.swypeIMHandler.sendEmptyMessage(16);
        }
    }

    protected void updateSystemPaths() {
        try {
            PackageManager packagemgr = getPackageManager();
            PackageInfo packageInfo = packagemgr.getPackageInfo(getPackageName(), 0);
            SWYPE_VERSION = packageInfo.versionName;
            NATIVE_LIB_VERSION_FILE_NAME = "libSwypeCore." + SWYPE_VERSION + ".so";
            String nativeDir = getApplicationInfo().nativeLibraryDir;
            NATIVE_LIB_FILE_DIR = (nativeDir != null && new File(nativeDir).exists()) ? nativeDir : (getApplicationInfo().dataDir + "/lib");
            // libSwypeCore hard-codes "/data/data/com.swype.android.inputmethod/swypedata/".
            // On modern Android dataDir is "/data/user/0/...", so keep the legacy path
            // (it is a symlink to the same directory for the primary user).
            NATIVE_DATA_FILE_DIR = "/data/data/" + getPackageName() + "/swypedata";
        } catch (Exception e) {
            Log.e(ConfigSetting.LOGTAG, "Error loading package data: " + e.getMessage());
        }
        NATIVE_DATA_TUTORIAL_DIR = NATIVE_DATA_FILE_DIR + "/Tutorial";
        NATIVE_DATA_FILE_UDB_DIR = NATIVE_DATA_FILE_DIR + "/udb";
        LICENSE_FILE_ON_FILESYSTEM = NATIVE_DATA_FILE_DIR + "/" + LICENSE_FILE;
    }

    public synchronized void initializeDirectories() {
        byte[] data;
        File native_data_file_dir = new File(NATIVE_DATA_FILE_DIR);
        boolean isNewer = checkIsSwypeVersionNewer();
        if (!native_data_file_dir.exists()) {
            native_data_file_dir.mkdir();
        } else if (isNewer) {
            cleanupOldFiles();
        }
        File udbDir = new File(NATIVE_DATA_FILE_UDB_DIR);
        if (!udbDir.exists()) {
            udbDir.mkdir();
        }
        File userInactiveLangFile = new File(NATIVE_DATA_FILE_UDB_DIR, INACTIVE_LANGUAGES_LIST_FILE);
        if (!userInactiveLangFile.exists() && (data = getAPKFileContents("files/inactivelang.txt")) != null) {
            writeDataToFile(NATIVE_DATA_FILE_UDB_DIR, INACTIVE_LANGUAGES_LIST_FILE, data);
        }
    }

    public boolean writeDataToFile(String directory, String filename, byte[] data) {
        File outfile = new File(directory, filename);
        try {
            OutputStream os = new FileOutputStream(outfile);
            os.write(data);
            os.flush();
            os.close();
            return true;
        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public synchronized void cleanupOldFiles() {
        File dataDir = new File(NATIVE_DATA_FILE_DIR);
        if (dataDir.exists()) {
            String[] listOfFiles = dataDir.list();
            if (listOfFiles != null) {
                for (String file : listOfFiles) {
                    String[] arr$ = FILE_SUFFIX_TO_DELETE;
                    for (String suffix : arr$) {
                        if (file.endsWith(suffix) && (!this.swypeCore.isRunningTrialBuild() || !file.equals(LICENSE_FILE))) {
                            File toBeDeleted = new File(NATIVE_DATA_FILE_DIR, file);
                            toBeDeleted.delete();
                        }
                    }
                }
            } else {
                dataDir.delete();
            }
            File tutorialDir = new File(NATIVE_DATA_TUTORIAL_DIR);
            if (tutorialDir.exists()) {
                String[] tutorialFiles = tutorialDir.list();
                if (tutorialFiles != null) {
                    for (String tutorialFile : tutorialFiles) {
                        File file2 = new File(tutorialDir, tutorialFile);
                        file2.delete();
                    }
                }
                tutorialDir.delete();
            }
        }
    }

    @Override // com.swype.android.jni.SwypeCore.LicenseManagerCallback
    public boolean openLicense() {
        byte[] digest_in_license_file = getLicenseDigest(false);
        if (isValidLicense(digest_in_license_file)) {
            String status = this.license.getProperty(License.DEVICE_STATUS);
            return status == null || !License.DEVICE_STATUS_DISABLED.equals(status);
        }
        byte[] digest_in_license_file2 = getLicenseDigest(true);
        if (isValidLicense(digest_in_license_file2)) {
            String status2 = this.license.getProperty(License.DEVICE_STATUS);
            return status2 == null || !License.DEVICE_STATUS_DISABLED.equals(status2);
        }
        return true;
    }

    private boolean isValidLicense(byte[] digest_in_license_file) {
        if (digest_in_license_file != null) {
            this.license = License.createFromDigest(digest_in_license_file);
            if (this.license != null && this.license.isValid(this)) {
                return true;
            }
        }
        return false;
    }

    public License getLicense() {
        byte[] digest_in_license_file = getLicenseDigest(false);
        License ret = License.createFromDigest(digest_in_license_file);
        if (ret != null && ret.isValid(this)) {
            String status = ret.getProperty(License.DEVICE_STATUS);
            if (status == null || !License.DEVICE_STATUS_DISABLED.equals(status)) {
                return ret;
            }
            return null;
        }
        byte[] digest_in_license_file2 = getLicenseDigest(true);
        License ret2 = License.createFromDigest(digest_in_license_file2);
        if (ret2 == null || !ret2.isValid(this)) {
            return null;
        }
        String status2 = ret2.getProperty(License.DEVICE_STATUS);
        if (status2 == null || !License.DEVICE_STATUS_DISABLED.equals(status2)) {
            return ret2;
        }
        return null;
    }

    @Override // com.swype.android.jni.SwypeCore.LicenseManagerCallback
    public void closeLicense() {
        if (this.license != null) {
            this.license.onDestroy(this);
            this.license = null;
        }
    }

    @Override // com.swype.android.jni.SwypeCore.LicenseManagerCallback
    public String getLicenseValue(String name) {
        if (this.license != null) {
            return this.license.getProperty(name);
        }
        return null;
    }

    public byte[] getAPKFileContents(String fullpath) {
        try {
            InputStream is = getAssets().open(fullpath);
            try {
                byte[] result = new byte[is.available()];
                is.read(result);
                return result;
            } finally {
                is.close();
            }
        } catch (IOException e) {
            return null;
        }
    }

    public byte[] getLicenseDigest(boolean isFromAPK) {
        return !isFromAPK ? getLicenseFromFileSystem(null) : getAPKFileContents(LICENSE_FILE_ON_APK);
    }

    public byte[] getLicenseFromFileSystem(String filename) {
        if (filename == null) {
            filename = LICENSE_FILE_ON_FILESYSTEM;
        }
        FileInputStream fis = null;
        try {
            File licenseFile = new File(filename);
            if (!licenseFile.exists()) {
                return null;
            }
            fis = new FileInputStream(licenseFile);
            int size = fis.available();
            if (size > 0) {
                byte[] data = new byte[size];
                fis.read(data);
                return data;
            }
        } catch (IOException e) {
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                }
            }
        }
        return null;
    }

    public boolean replaceLicense(File newLicense) {
        File oldFile = new File(LICENSE_FILE_ON_FILESYSTEM);
        if (!newLicense.renameTo(oldFile)) {
            return false;
        }
        this.swypeCore.checkLicense();
        return true;
    }

    private boolean checkIsSwypeVersionNewer() {
        boolean isNewerVersion = false;
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
        String thisVersion = this.swypeCore.getVersionString();
        String installedVersion = sp.getString("SWYPE_VERSION", null);
        if (installedVersion == null) {
            isNewerVersion = true;
        } else if (installedVersion != null && thisVersion != null) {
            int result = compareVersionStr(installedVersion, thisVersion);
            if (result < 0) {
                Log.d("SwypeCore", "Installed version: " + installedVersion + " is older than current version: " + thisVersion);
                isNewerVersion = true;
            }
        }
        if (isNewerVersion) {
            SharedPreferences.Editor editor = sp.edit();
            editor.putString("SWYPE_VERSION", thisVersion);
            editor.commit();
        }
        return isNewerVersion;
    }

    public void broadcastCurrentLanguage() {
        broadcastCurrentLanguage(this.swypeCore.getMessageLanguage());
    }

    private void broadcastCurrentLanguage(String langName) {
        String langCode;
        if (langName != null && this.swypeIMHandler != null && (langCode = this.swypeCore.getLanguageCodeFromName(langName)) != null) {
            this.swypeIMHandler.obtainMessage(21, langCode).sendToTarget();
        }
    }

    public static int compareVersionStr(String ver1, String ver2) {
        String[] parts1 = ver1.split("\\.");
        String[] parts2 = ver2.split("\\.");
        if (parts1.length < 2 || parts2.length < 2) {
            return -1;
        }
        for (int i = 0; i < 2; i++) {
            if (!parts1[i].equals(parts2[i])) {
                return parts1[i].compareTo(parts2[i]);
            }
        }
        return 0;
    }

    public boolean isNetworkUp() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService("connectivity");
        if (!isUp(cm.getNetworkInfo(1)) && !isUp(cm.getNetworkInfo(0))) {
            return false;
        }
        return true;
    }

    private static boolean isUp(NetworkInfo nwi) {
        return nwi != null && nwi.getState() == NetworkInfo.State.CONNECTED;
    }

    public boolean alwaysShowCancelInHelp() {
        if (this.swypeCore == null) {
            return false;
        }
        CarrierID carrier_id = CarrierID.fromString(this.swypeCore.getSetting(103));
        return carrier_id != null && carrier_id == CarrierID.T_MOBILE_USA;
    }

    public boolean isInAirplaneMode() {
        return Settings.System.getInt(getContentResolver(), "airplane_mode_on", 0) == 1;
    }

    public void onInputMethodCreate(SwypeInputMethod ime) {
        this.isConnectEnabled = SwypeConnect.isAvailable(getApplicationContext());
        if (this.isConnectEnabled) {
            this.connectClient = new SwypeConnect(ime);
            this.connectClient.setLocale(Locale.getDefault().getLanguage());
            this.connectClient.bind();
        }
    }

    public void onInputMethodDestroy() {
        this.choiceWindowBitmapCache.clear();
        this.inputWindowBitmapCache.clear();
        closeLicense();
        this.isConnectEnabled = false;
        if (this.connectClient != null) {
            this.connectClient.unbind();
        }
    }

    public boolean isHoneycomb() {
        return Build.VERSION.SDK_INT == 11 || Build.VERSION.SDK_INT == 12 || Build.VERSION.SDK_INT == 13;
    }

    public boolean isConnect() {
        return this.isConnectEnabled;
    }

    public boolean isConnectBound() {
        if (this.connectClient == null || !this.isConnectEnabled) {
            return false;
        }
        return this.connectClient.isEnabled();
    }

    public SwypeConnect getConnect() {
        if (this.connectClient == null || !this.isConnectEnabled) {
            return null;
        }
        return this.connectClient;
    }

    public void sendConnectMessage(int what) {
        if (this.connectClient != null && this.isConnectEnabled) {
            this.connectClient.sendConnectMessage(what, null, Integer.MIN_VALUE, Integer.MIN_VALUE);
        }
    }

    public void sendConnectMessage(int what, String obj) {
        if (this.connectClient != null && this.isConnectEnabled) {
            this.connectClient.sendConnectMessage(what, obj, Integer.MIN_VALUE, Integer.MIN_VALUE);
        }
    }

    public void sendConnectMessage(int what, int arg1, int arg2) {
        if (this.connectClient != null && this.isConnectEnabled) {
            this.connectClient.sendConnectMessage(what, null, arg1, arg2);
        }
    }

    public void sendConnectMessage(int what, String obj, int arg1, int arg2) {
        if (this.connectClient != null && this.isConnectEnabled) {
            this.connectClient.sendConnectMessage(what, obj, arg1, arg2);
        }
    }

    public void sendConnectMessage(Message message) {
        if (this.connectClient != null && this.isConnectEnabled) {
            this.connectClient.sendConnectMessage(message);
        }
    }

    public void cancelLanguageDownload(String lang) {
        sendConnectMessage(118, lang);
    }

    public void sendToastMessage(String text) {
        if (this.swypeIMHandler != null) {
            Message send = this.swypeIMHandler.obtainMessage(22);
            String[] sendText = {text, DEFAULT_TIP_DURATION};
            send.obj = sendText;
            this.swypeIMHandler.sendMessage(send);
        }
    }

    public boolean isApplyingFakeBoldFont() {
        return (this.fontFlags & 1) != 0;
    }

    public boolean isForcingNonBoldFont() {
        return (this.fontFlags & 2) != 0;
    }

    public void setFontFlags(int flags) {
        this.fontFlags = flags;
    }

    public boolean recentLanguageChange() {
        long timestamp = SystemClock.uptimeMillis();
        if (this.languageChangeFlag) {
            this.languageChangeTimestamp = timestamp;
            this.languageChangeFlag = false;
        }
        return timestamp - this.languageChangeTimestamp < WAIT_TIME_AFTER_LANGUAGE_CHANGE;
    }

    public boolean isInAssets(String fileName) {
        AssetManager am;
        boolean found = false;
        Context ctx = getApplicationContext();
        if (ctx != null && (am = ctx.getAssets()) != null) {
            InputStream is = null;
            try {
                is = am.open(fileName);
                found = true;
            } catch (Exception e) {
            } finally {
                if (is != null) {
                    try {
                        is.close();
                    } catch (Exception e2) {
                    }
                }
            }
        }
        return found;
    }

    public void setEULAAccepted() {
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor edit = sp.edit();
        edit.putBoolean(PREFERENCE_KEY_EULA_ACCEPTED, true);
        edit.commit();
        this.swypeCore.showStartupTip();
    }

    public boolean isEULAAccepted() {
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
        return sp.getBoolean(PREFERENCE_KEY_EULA_ACCEPTED, false);
    }

    public void checkEula() {
        if (this.swypeIMHandler != null) {
            this.swypeIMHandler.sendEmptyMessage(37);
        }
    }

    public boolean hasSwypeUpgraded() {
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        return sp.getBoolean("upgradeOTAComplete", false);
    }

    public void cleanupCachedFiles() {
        String[] listOfFiles;
        final String[] EXT_TO_CLEAN = {".zdb.le", ".zkb.le"};
        File dataDir = new File(NATIVE_DATA_FILE_DIR);
        if (dataDir.exists() && (listOfFiles = dataDir.list(new FilenameFilter() { // from class: com.swype.android.inputmethod.SwypeApplication.3
            @Override // java.io.FilenameFilter
            public boolean accept(File dir, String filename) {
                String[] arr$ = EXT_TO_CLEAN;
                for (String ext : arr$) {
                    if (filename.endsWith(ext)) {
                        return true;
                    }
                }
                return false;
            }
        })) != null) {
            for (String fileName : listOfFiles) {
                String assetFilePath = "files/" + fileName;
                if (isInAssets(assetFilePath)) {
                    File fileToDelete = new File(NATIVE_DATA_FILE_DIR, fileName);
                    fileToDelete.delete();
                    String langName = fileName.substring(0, fileName.length() - ".zdb.le".length());
                    String cpeFileName = langName + ".cpe.dynamic.bin";
                    File cpeFile = new File(NATIVE_DATA_FILE_DIR, cpeFileName);
                    if (cpeFile.exists()) {
                        cpeFile.delete();
                    }
                }
            }
        }
    }

    public void setUpgradeFlagOff() {
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor edit = sp.edit();
        edit.putBoolean("upgradeOTAComplete", false);
        edit.commit();
    }
}
