package com.swype.android.connect.manager;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.ConnectNotification;
import com.swype.android.connect.util.EncryptUtils;
import com.swype.android.connect.util.FilePreference;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import com.swype.android.inputmethod.R;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AddonManager extends AbstractCommandManager {
    private static final String ADDON_AVAILABLE_PREFERENCE = "ADDON_AVAILABLE";
    private static final String ADDON_LIST_PREFERENCE = "ADDON_LIST";
    public static final String ADDON_STATUS_INTENT = "com.swype.android.inputmethod.SwypeSettings";
    public static final String COMMAND_FAMILY = "addon";
    public static final String LIST_RETRY = "ADDON_LIST_RETRY";
    protected static final String PROPERTY_ADDON_LIST = "addonList";
    public static final String PROPERY_ADDON_ID = "addonId";
    protected static final String STATUS_ADDON_INSTALL = "STATUS_ADDON_INSTALL";
    protected static final String STATUS_INSTALL_CANCELED = "INSTALL_CANCELED";
    protected static final String STATUS_INSTALL_COMPLETED = "INSTALL_COMPLETED";
    protected static final String STATUS_INSTALL_FAILED = "INSTALL_FAILED";
    protected static final String STATUS_INSTALL_PREPARED = "INSTALL_PREPARED";
    protected final int RETRY_DELAY;
    private LinkedHashMap<String, ConnectAddon> addonList;
    private boolean installing;

    public enum ValidCommands {
        list("list", new String[]{ConnectManager.SUCCESS}),
        get("get", new String[]{ConnectManager.SUCCESS}),
        download("download", new String[]{ConnectManager.SUCCESS}),
        ack("ack", new String[]{ConnectManager.SUCCESS}),
        status("status", new String[]{ConnectManager.SUCCESS});

        private List<String> expectedResponses;
        private String name;

        ValidCommands(String name, String[] allowedResponses) {
            this.name = name;
            this.expectedResponses = Arrays.asList(allowedResponses);
        }

        @Override // java.lang.Enum
        public String toString() {
            return this.name;
        }

        public boolean isExpectedResponse(String responseStatus) {
            return this.expectedResponses.contains(responseStatus);
        }
    }

    public AddonManager(ConnectClient ctx) {
        super(ctx);
        this.addonList = new LinkedHashMap<>();
        this.installing = false;
        this.RETRY_DELAY = 5;
        this.version = 3;
        this.commandFamily = COMMAND_FAMILY;
        this.alarmUniqueId = 75533221;
        this.installing = false;
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(STATUS_ADDON_INSTALL, this.installing);
        editor.commit();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void start() {
        this.managerStartState = AbstractCommandManager.managerState.STARTING;
        loadPreferences();
        savePreferences();
        this.managerStartState = AbstractCommandManager.managerState.STARTED;
        this.client.managerStartComplete(AddonManager.class.toString());
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void destroy() {
        savePreferences();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onResponse(Response response) {
        Logger.d("AddonManager.onResponse(): " + response.command + "Transaction Id: " + this.transactionId);
        if (ValidCommands.list.toString().equals(response.command)) {
            processListResponse(response);
        } else if (ValidCommands.get.toString().equals(response.command)) {
            processGetResponse(response);
        } else if (ValidCommands.ack.toString().equals(response.command)) {
            processAckResponse(response);
        } else if (ValidCommands.status.toString().equals(response.command)) {
            processStatusResponse(response);
        } else {
            Logger.e("Server returned unknown command: " + response.command);
        }
        savePreferences();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onIOExceptionResponse(Command command) {
        if (command != null && ValidCommands.download.toString().equals(command.command)) {
            ConnectAddon addon = this.addonList.get(command.identifier);
            if (addon == null) {
                Logger.d("Attempting to get an invalid addon");
                return;
            }
            addon.setTransactionId(null);
            addon.setFileURL(null);
            addon.setInstallRequested(true);
            addon.cleanupFiles();
            this.addonList.put(addon.getId(), addon);
            savePreferences();
            getAddon(addon.getId());
            checkForAddonInstall();
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onDownloadStatusResponse(Command command, int downloaded, int total) {
        if (ValidCommands.download.toString().equals(command.command)) {
            ConnectAddon addon = this.addonList.get(command.identifier);
            if (addon == null) {
                Logger.d("Attempting to get an invalid addon");
                return;
            }
            if (addon.getNotification() == null) {
                initializeDownloadNotification(command.identifier);
            }
            if (downloaded >= total) {
                addon.getNotification().setText(R.string.notification_verifying_download_status);
                addon.getNotification().updateOrShow();
                return;
            }
            if (downloaded < 0) {
                addon.getNotification().cancel();
                int id = (int) (2147483647L & System.currentTimeMillis());
                ConnectNotification downloadFailNotification = new ConnectNotification(this.client, id);
                downloadFailNotification.setTitle(R.string.notification_default_download_title);
                downloadFailNotification.setText(R.string.notification_upgrade_insufficient_space);
                downloadFailNotification.createIntent("com.swype.android.inputmethod.SwypeSettings");
                downloadFailNotification.updateOrShow();
                unwindAddonInstall(command.identifier);
                Intent i = new Intent("com.swype.android.inputmethod.SwypeSettings");
                i.putExtra("Progress", 0);
                i.putExtra(PROPERY_ADDON_ID, command.identifier);
                this.client.sendBroadcast(i);
                return;
            }
            int percent = (int) ((downloaded / total) * 100.0f);
            addon.getNotification().setRepeatingVariables(String.valueOf(percent));
            addon.getNotification().updateOrShow();
            Intent i2 = new Intent("com.swype.android.inputmethod.SwypeSettings");
            i2.putExtra("Progress", percent);
            i2.putExtra(PROPERY_ADDON_ID, command.identifier);
            this.client.sendBroadcast(i2);
        }
    }

    public void getList() {
        Logger.d("AddonManager.getList()");
        if (this.managerStartState != AbstractCommandManager.managerState.STARTED) {
            Logger.d("AddonManager.getList() -- delaying since manager didn't start");
            PendingIntent intent = generateIntent(AddonManager.class, LIST_RETRY);
            setAlarmInMinutes(5, intent, true);
        } else {
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put(LanguageManager.COMMAND_FAMILY, this.client.getCurrentLocale());
            Command command = createCommand(ValidCommands.list.toString(), parameters);
            sendCommand(command);
        }
    }

    public void refreshAddons() {
        getList();
    }

    public void getAddon(String id) {
        Logger.d("AddonManager.getAddon() id: [" + id + "]");
        savePreferences();
        ConnectAddon addon = this.addonList.get(id);
        if (addon == null) {
            Logger.d("Attempting to get an invalid addon");
            return;
        }
        HashMap<String, Object> parameters = new HashMap<>();
        parameters.put(PROPERY_ADDON_ID, addon.getId());
        Command command = createCommand(ValidCommands.get.toString(), parameters);
        command.identifier = id;
        sendCommand(command);
    }

    public void fetchAddon(String id) {
        Logger.d("AddonManager.fetchAddon() id: [" + id + "]");
        savePreferences();
        initializeDownloadNotification(id);
        ConnectAddon addon = this.addonList.get(id);
        Command command = createCommand(ValidCommands.download.toString());
        command.identifier = addon.getId();
        command.thirdPartyURL = addon.getFileURL();
        command.method = Command.GET;
        command.hasBody = false;
        command.handleIOException = false;
        command.notifyDownloadStatus = true;
        command.allowDuplicateOfCommand = false;
        sendCommand(command);
    }

    protected void initializeDownloadNotification(String id) {
        Logger.d("initializeDownloadNotification now");
        ConnectAddon addon = this.addonList.get(id);
        if (addon == null) {
            Logger.d("Attempting to get an invalid addon");
            return;
        }
        if (addon.getNotification() != null) {
            addon.getNotification().cancel();
            addon.setNotification(null);
        }
        addon.setNotification(new ConnectNotification(this.client));
        addon.getNotification().setTitle(R.string.notification_default_download_title);
        addon.getNotification().setText(R.string.notification_messages_download_status);
        addon.getNotification().createIntent("com.swype.android.inputmethod.SwypeSettings");
        addon.getNotification().setFlagOngoing();
    }

    public void ackAddonFile(String id) {
        Logger.d("AddonManager.ackAddonFile() id: [" + id + "]");
        ConnectAddon addon = this.addonList.get(id);
        if (addon == null) {
            Logger.d("invalid addon, nothing to ack");
            return;
        }
        if (addon.getChecksum() == null) {
            Logger.d("We're not ready to ack, should never hit this case");
            return;
        }
        HashMap<String, Object> parameters = new HashMap<>();
        parameters.put("checksum", addon.getChecksum());
        Command command = createCommand(ValidCommands.ack.toString(), parameters);
        command.identifier = id;
        command.transactionId = addon.getTransactionId();
        sendCommand(command);
    }

    private void installAddon(String id) {
        Logger.d("addonManager.installAddon(): id: [" + id + "]");
        if (this.installing) {
            Logger.d("addonManager.installAddon(). Already installing something. Ignoring.");
            return;
        }
        ConnectAddon addon = this.addonList.get(id);
        if (addon == null) {
            Logger.d("Attempting to load an invalid addon");
            return;
        }
        if (!addon.installAvailable()) {
            Logger.d("Install is not available for id: [" + addon.getId() + "]");
            return;
        }
        String fileName = addon.getApk().getName();
        String downloadExternalStorage = Environment.getExternalStorageDirectory() + "/download/";
        File file = new File(downloadExternalStorage);
        if (!file.exists()) {
            boolean makeDirectory = file.mkdirs();
            if (!makeDirectory) {
                Logger.e("Unable to create download directory when it was missing, we can't upgrade this build");
                return;
            }
        }
        File installAPK = new File(downloadExternalStorage + fileName);
        boolean fileWorked = true;
        FileOutputStream fos = null;
        FileInputStream is = null;
        try {
            fos = new FileOutputStream(installAPK);
            is = new FileInputStream(addon.getApk());
            byte[] buffer = new byte[1024];
            while (true) {
                int len1 = is.read(buffer);
                if (len1 == -1) {
                    break;
                }
                fos.write(buffer, 0, len1);
            }
        } catch (IOException e) {
            fileWorked = false;
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (Exception e2) {
                }
            }
            if (is != null) {
                try {
                    is.close();
                } catch (Exception e3) {
                }
            }
        }
        Logger.d("New File goes here: [" + downloadExternalStorage + "] actual: [" + file.getAbsolutePath() + "]");
        Logger.d("new file actual actual: [" + installAPK.getAbsolutePath() + "] Worked: [" + fileWorked + "]");
        if (!fileWorked) {
            Logger.e("Unable to create download file on SDCARD when it was missing, we can't upgrade this build");
            return;
        }
        installAPK.deleteOnExit();
        savePreferences();
        Intent installIntent = new Intent("android.intent.action.VIEW");
        Uri uri = Uri.fromFile(installAPK);
        installIntent.setDataAndType(uri, "application/vnd.android.package-archive");
        installIntent.setFlags(276824064);
        this.client.startActivity(installIntent);
    }

    public void sendStatus(String id, String status) {
        Logger.d("AddonManager.sendStatus() -- id: [" + id + "] Status: [" + status + "]");
        ConnectAddon addon = this.addonList.get(id);
        if (addon == null) {
            Logger.d("Attempting to load an invalid addon");
            return;
        }
        HashMap<String, Object> parameters = new HashMap<>();
        parameters.put(PROPERY_ADDON_ID, id);
        parameters.put("status", status);
        Command command = createCommand(ValidCommands.status.toString(), parameters);
        command.transactionId = addon.getTransactionId();
        command.identifier = addon.getId();
        sendCommand(command);
    }

    protected void processListResponse(Response response) {
        Logger.d("AddonManager.processListResponse()");
        if (response.status.equals(ConnectManager.SUCCESS)) {
            this.addonList.clear();
            if (response.parameters.containsKey(PROPERTY_ADDON_LIST)) {
                JSONArray list = (JSONArray) response.parameters.get(PROPERTY_ADDON_LIST);
                for (int index = 0; index < list.length(); index++) {
                    try {
                        JSONObject item = list.getJSONObject(index);
                        ConnectAddon addon = new ConnectAddon(this.client);
                        addon.load(item);
                        if (addon.isLoaded()) {
                            Logger.d("adding addon: [" + addon.getId() + "]");
                            this.addonList.put(addon.getId(), addon);
                        }
                    } catch (JSONException e) {
                        Logger.e("Issue loading object");
                    }
                }
                broadcastReceivedAddons();
            }
        }
    }

    private void broadcastReceivedAddons() {
        Intent i = new Intent("com.swype.android.inputmethod.SwypeSettings");
        this.client.sendBroadcast(i);
    }

    protected void processGetResponse(Response response) {
        Logger.d("AddonManager.processGetResponse()");
        if (response.status.equals(ConnectManager.SUCCESS)) {
            ConnectAddon addon = this.addonList.get(response.identifier);
            if (addon == null) {
                Logger.d("Attempting to load an invalid addon");
                return;
            }
            if (response.thirdPartyURL != null && response.thirdPartyURL.length() > 0) {
                Logger.d("We have a URL, now we need to fetch it");
                addon.setFileURL(response.thirdPartyURL);
                addon.setTransactionId(response.transactionId);
                fetchAddon(response.identifier);
            }
        }
    }

    protected void processAckResponse(Response response) {
        Logger.d("AddonManager.processAckResponse()");
        ConnectAddon addon = this.addonList.get(response.identifier);
        if (addon == null) {
            Logger.d("Attempting to load an invalid addon");
            return;
        }
        if (response.status.equals(ConnectManager.SUCCESS)) {
            ConnectNotification notification = addon.getNotification();
            if (notification != null) {
                notification.cancel();
            }
            this.client.sendMessageToHost(97, addon.getId());
            installAddon(addon.getId());
            return;
        }
        unwindAddonInstall(addon.getId());
    }

    protected void processStatusResponse(Response response) {
        Logger.d("AddonManager.processStatusResponse()");
        Logger.d(response.toString());
        Command command = response.initialCommand;
        String status = (String) command.parameters.get("status");
        if (status == null) {
            Logger.d("recieved a response but no status was sent for it.");
            return;
        }
        if (status.equals(STATUS_INSTALL_PREPARED)) {
            if (response.status.equals(ConnectManager.SUCCESS)) {
                installAddon(response.identifier);
                return;
            } else {
                unwindAddonInstall(response.identifier);
                return;
            }
        }
        if (!status.equals(STATUS_INSTALL_CANCELED) && !status.equals("INSTALL_FAILED") && status.equals(STATUS_INSTALL_COMPLETED)) {
            ConnectAddon addon = this.addonList.get(response.identifier);
            if (addon == null) {
                Logger.d("Attempting to load an invalid addon");
                return;
            }
            addon.setTransactionId(null);
            addon.cleanupFiles();
            savePreferences();
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onFileResponse(Response response) {
        if (ValidCommands.download.toString().equals(response.command)) {
            Intent i = new Intent("com.swype.android.inputmethod.SwypeSettings");
            i.putExtra("Progress", 101);
            i.putExtra(PROPERY_ADDON_ID, response.initialCommand.identifier);
            this.client.sendBroadcast(i);
            processAddonDownloadResponse(response);
        }
    }

    private void processAddonDownloadResponse(Response response) {
        Logger.d("AddonManager.processAddonDownloadResponse()");
        ConnectAddon addon = this.addonList.get(response.identifier);
        if (addon == null) {
            Logger.d("Attempting to load an invalid addon");
            return;
        }
        addon.setApk(response.file);
        addon.setApkLocation(response.file.getAbsolutePath() + response.file.getName());
        addon.setChecksum(EncryptUtils.md5(response.file));
        Logger.d("File Location: [" + addon.getApkLocation() + "] Checksum: [" + addon.getChecksum() + "]");
        savePreferences();
        ackAddonFile(response.identifier);
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void alarmNotification(String type, Bundle data) {
        Logger.d("SwypeConnect", "Addon Manager has recieved an alarm.");
        if (type != null && LIST_RETRY.equals(type)) {
            getList();
        }
    }

    private void savePreferences() {
        Logger.d("AddonManager.savePreferences() ");
        String addons = ConnectManager.EMPTY;
        Boolean addonsAvailable = Boolean.FALSE;
        for (Map.Entry<String, ConnectAddon> entry : this.addonList.entrySet()) {
            addonsAvailable = Boolean.TRUE;
            if (addons.length() > 0) {
                addons = addons.concat(ConnectAddon.ADDON_SEPORATOR);
            }
            addons = addons.concat(entry.getValue().toString());
        }
        FilePreference.saveStringPreference(this.client, ADDON_LIST_PREFERENCE, addons);
        FilePreference.saveBoolPreference(this.client, "ADDON_AVAILABLE", addonsAvailable.booleanValue());
    }

    private void loadPreferences() {
        String[] addonString;
        this.client.getPrivatePreferences();
        boolean addonExist = FilePreference.readBoolPreference(this.client, "ADDON_AVAILABLE", false);
        if (addonExist) {
            String addons = FilePreference.readStringPreference(this.client, ADDON_LIST_PREFERENCE, ConnectManager.EMPTY);
            if (addons == null || addons.length() == 0) {
            }
            if (addons.contains(ConnectAddon.ADDON_SEPORATOR)) {
                addonString = addons.split(ConnectAddon.ADDON_SEPORATOR);
            } else {
                addonString = new String[]{addons};
            }
            this.addonList.clear();
            for (String s : addonString) {
                ConnectAddon addon = new ConnectAddon(this.client);
                addon.load(s);
                this.addonList.put(addon.getId(), addon);
            }
            broadcastReceivedAddons();
        }
    }

    public void checkForAddonInstall() {
    }

    public static LinkedHashMap<String, ConnectAddon> loadSystemAddons(Context context) {
        String[] addonString;
        LinkedHashMap<String, ConnectAddon> list = new LinkedHashMap<>();
        boolean addonExist = FilePreference.readBoolPreference(context, "ADDON_AVAILABLE", false);
        if (addonExist) {
            String addons = FilePreference.readStringPreference(context, ADDON_LIST_PREFERENCE, ConnectManager.EMPTY);
            if (addons.contains(ConnectAddon.ADDON_SEPORATOR)) {
                StringTokenizer addonSeporator = new StringTokenizer(addons, ConnectAddon.ADDON_SEPORATOR);
                addonString = new String[addonSeporator.countTokens()];
                while (addonSeporator.hasMoreTokens()) {
                    addonString[addonString.length] = addonSeporator.nextToken();
                }
            } else {
                addonString = new String[]{addons};
            }
            for (String s : addonString) {
                ConnectAddon addon = new ConnectAddon(context);
                addon.load(s);
                list.put(addon.getId(), addon);
            }
        }
        return list;
    }

    public void userRequestedInstallAddon(String id) {
        if (id == null) {
            Logger.d("AddonManager.userRequestedInstallAddon(null)");
            return;
        }
        Logger.d("AddonManager.userRequestedInstallAddon(" + id + ")");
        ConnectAddon addon = this.addonList.get(id);
        if (addon.isLoaded()) {
            addon.checkAddon();
            if (!addon.isInstalled()) {
                getAddon(id);
            }
        }
    }

    protected void unwindAddonInstall(String id) {
        ConnectAddon addon = this.addonList.get(id);
        if (addon == null) {
            Logger.d("Attempting to load an invalid addon");
            return;
        }
        if (addon.getApk() != null) {
            addon.getApk().delete();
            addon.setApk(null);
            addon.setApkLocation(null);
        }
        savePreferences();
        checkForAddonInstall();
    }
}
