package com.swype.android.connect.manager;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import com.swype.android.connect.util.ConnectNotification;
import com.swype.android.connect.util.Logger;
import com.swype.android.inputmethod.UserQueryDialog;
import com.swype.android.jni.SwypeCore;
import java.io.File;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ConnectAddon {
    public static String ADDON_SEPORATOR = "^^^^^^";
    public static String KEY_SEPORATOR = "****";
    public static String PAIR_SEPORATOR = "####";
    private File apk;
    private String apkLocation;
    private String checksum;
    private Context context;
    private String description;
    private String eulaTitle;
    private String eulaURL;
    private String fileURL;
    private String icon;
    private String id;
    private String installedVersion;
    private String language;
    private String name;
    private String namespace;
    private ConnectNotification notification;
    private String title;
    private String transactionId;
    private String version;
    private boolean installed = false;
    private boolean installRequested = false;
    private boolean loaded = false;

    public ConnectAddon(Context context) {
        this.context = context;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return this.description;
    }

    public String getInstalledDescription() {
        return isInstalled() ? this.description + "\n\nInstalled" : this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getVersion() {
        return this.version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getLanguage() {
        return this.language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getNamespace() {
        return this.namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getEulaURL() {
        return this.eulaURL;
    }

    public void setEulaURL(String eulaURL) {
        this.eulaURL = eulaURL;
    }

    public String getEulaTitle() {
        return this.eulaTitle;
    }

    public void setEulaTitle(String eulaTitle) {
        this.eulaTitle = eulaTitle;
    }

    public boolean isInstalled() {
        return this.installed;
    }

    public void setInstalled(boolean installed) {
        this.installed = installed;
    }

    public String getInstalledVersion() {
        return this.installedVersion;
    }

    public void setInstalledVersion(String installedVersion) {
        this.installedVersion = installedVersion;
    }

    public boolean isInstallRequested() {
        return this.installRequested;
    }

    public void setInstallRequested(boolean installRequested) {
        this.installRequested = installRequested;
    }

    public String getFileURL() {
        return this.fileURL;
    }

    public void setFileURL(String fileURL) {
        this.fileURL = fileURL;
    }

    public String getApkLocation() {
        return this.apkLocation;
    }

    public void setApkLocation(String apkLocation) {
        this.apkLocation = apkLocation;
    }

    public File getApk() {
        return this.apk;
    }

    public void setApk(File apk) {
        this.apk = apk;
    }

    public String getChecksum() {
        return this.checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public String getTransactionId() {
        return this.transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public ConnectNotification getNotification() {
        return this.notification;
    }

    public void setNotification(ConnectNotification notification) {
        this.notification = notification;
    }

    public boolean isLoaded() {
        return this.loaded;
    }

    public void load(String loadList) {
        if (loadList == null || loadList.length() == 0) {
            Logger.d("Attempting to load Addon from disk that is the incorrect size or non-existant");
            return;
        }
        StringTokenizer keySeporator = new StringTokenizer(loadList, PAIR_SEPORATOR);
        while (keySeporator.hasMoreTokens()) {
            String pair = keySeporator.nextToken();
            if (pair != null && pair.length() > 0) {
                try {
                    StringTokenizer pairSeporator = new StringTokenizer(pair, KEY_SEPORATOR);
                    String key = pairSeporator.nextToken();
                    String value = pairSeporator.nextToken();
                    setValues(key, value);
                } catch (NoSuchElementException ex) {
                    Logger.e("Error parsing addon values: " + ex.getMessage());
                }
            }
        }
        this.loaded = true;
        checkAddon();
    }

    public void load(JSONObject item) {
        Logger.d("ConnectAddon.load: [" + item.toString() + "]");
        try {
            this.id = item.getString("id");
            this.title = item.getString(UserQueryDialog.INTENT_KEY_TITLE);
            this.description = item.getString("description");
            this.name = item.getString("name");
            this.namespace = item.getString("namespace");
            this.icon = item.getString("icon");
            this.eulaTitle = item.getString("eulaTitle");
            this.eulaURL = item.getString("eula");
            this.version = item.getString(SwypeCore.PARAM_VERSION_STRING);
            this.installedVersion = item.getString("installedVersion");
            this.loaded = true;
        } catch (JSONException ex) {
            Logger.e("Error loading addon: " + ex.getLocalizedMessage());
            this.loaded = false;
        }
        checkAddon();
    }

    private void setValues(String key, String value) {
        if (value != null && !value.equals("null")) {
            if (key.equals("id")) {
                this.id = value;
                return;
            }
            if (key.equals(UserQueryDialog.INTENT_KEY_TITLE)) {
                this.title = value;
                return;
            }
            if (key.equals("description")) {
                this.description = value;
                return;
            }
            if (key.equals("name")) {
                this.name = value;
                return;
            }
            if (key.equals("eulatitle")) {
                this.eulaTitle = value;
                return;
            }
            if (key.equals("eulaurl")) {
                this.eulaURL = value;
                return;
            }
            if (key.equals(SwypeCore.PARAM_VERSION_STRING)) {
                this.version = value;
                return;
            }
            if (key.equals("installedversion")) {
                this.installedVersion = value;
            } else if (key.equals("icon")) {
                this.icon = value;
            } else if (key.equals("namespace")) {
                this.namespace = value;
            }
        }
    }

    public boolean installAvailable() {
        return getApk() != null;
    }

    public void checkAddon() {
        if (isLoaded() && getNamespace() != null && getNamespace().length() > 0) {
            try {
                PackageInfo info = this.context.getPackageManager().getPackageInfo(getNamespace(), 0);
                if (getNamespace().equals(info.packageName)) {
                    this.installed = true;
                    this.installedVersion = info.versionName;
                } else {
                    this.installed = false;
                    this.installedVersion = null;
                }
            } catch (PackageManager.NameNotFoundException e) {
                this.installed = false;
                this.installedVersion = null;
            }
        }
    }

    public boolean readyForInstall() {
        if (getApk() != null && getApk().isFile()) {
            return true;
        }
        if (getApkLocation() != null && getApkLocation().length() > 0) {
            setApk(new File(getApkLocation()));
            if (getApk() != null && getApk().isFile()) {
                return true;
            }
            setApkLocation(null);
        }
        return false;
    }

    public boolean cleanupFiles() {
        boolean removed = false;
        if (getApk() != null && getApk().isFile()) {
            getApk().delete();
            setApk(null);
            setApkLocation(null);
            removed = true;
        }
        if (getApkLocation() != null && getApkLocation().length() > 0) {
            setApk(new File(getApkLocation()));
            if (getApk() != null && getApk().isFile()) {
                getApk().delete();
                setApk(null);
                setApkLocation(null);
                return true;
            }
            setApkLocation(null);
            return removed;
        }
        return removed;
    }

    public HashMap<String, String> getHashMap() {
        HashMap<String, String> item = new HashMap<>();
        checkAddon();
        if (isLoaded()) {
            item.put("id", this.id);
            item.put(UserQueryDialog.INTENT_KEY_TITLE, this.title);
            item.put("description", getInstalledDescription());
            item.put("name", this.name);
            item.put("namespace", this.namespace);
            item.put("icon", this.icon);
            item.put("eulatitle", this.eulaTitle);
            item.put("eulaURL", this.eulaURL);
            item.put(SwypeCore.PARAM_VERSION_STRING, this.version);
            item.put("installed", Boolean.toString(this.installed));
            item.put("installedVersion", this.installedVersion);
        }
        return item;
    }

    public String toString() {
        StringWriter sw = new StringWriter();
        sw.append((CharSequence) ("id" + KEY_SEPORATOR + this.id));
        sw.append((CharSequence) (PAIR_SEPORATOR + UserQueryDialog.INTENT_KEY_TITLE + KEY_SEPORATOR + this.title));
        sw.append((CharSequence) (PAIR_SEPORATOR + "description" + KEY_SEPORATOR + this.description));
        sw.append((CharSequence) (PAIR_SEPORATOR + "name" + KEY_SEPORATOR + this.name));
        sw.append((CharSequence) (PAIR_SEPORATOR + "namespace" + KEY_SEPORATOR + this.namespace));
        sw.append((CharSequence) (PAIR_SEPORATOR + "eulatitle" + KEY_SEPORATOR + this.eulaTitle));
        sw.append((CharSequence) (PAIR_SEPORATOR + "eulaurl" + KEY_SEPORATOR + this.eulaURL));
        sw.append((CharSequence) (PAIR_SEPORATOR + SwypeCore.PARAM_VERSION_STRING + KEY_SEPORATOR + this.version));
        sw.append((CharSequence) (PAIR_SEPORATOR + "installedversion" + KEY_SEPORATOR + this.installedVersion));
        sw.append((CharSequence) (PAIR_SEPORATOR + "icon" + KEY_SEPORATOR + this.icon));
        Logger.d("ConnectAddon.toString(): [" + sw.toString() + "]");
        return sw.toString();
    }
}
