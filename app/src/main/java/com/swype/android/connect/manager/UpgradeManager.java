package com.swype.android.connect.manager;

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
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import com.swype.android.inputmethod.R;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class UpgradeManager extends AbstractCommandManager {
    public static final String COMMAND_FAMILY = "upgrade";
    public static final String SETTINGS_DOWNLOAD_NOW_PREFERENCE = "upgradeDownloadNowPreference";
    public static final String SETTINGS_INSTALL_NOW_PREFERENCE = "upgradeInstallnowPreference";
    public static final String SETTINGS_OTA_COMPLETE = "upgradeOTAComplete";
    protected static final String STATUS_INSTALL_CANCELED = "INSTALL_CANCELED";
    protected static final String STATUS_INSTALL_COMPLETED = "INSTALL_COMPLETED";
    protected static final String STATUS_INSTALL_FAILED = "INSTALL_FAILED";
    protected static final String STATUS_INSTALL_PREPARED = "INSTALL_PREPARED";
    public static final String UPGRADE_FILE_PREFERENCE = "upgradeFilePreference";
    public static final String UPGRADE_FILE_SD_PREFERENCE = "upgradeFileSDPreference";
    public static final String UPGRADE_FILE_SIZE = "upgradeFileSize";
    public static final String UPGRADE_FILE_TRANSACTION_PREFERENCE = "upgradeFileTransactionPreference";
    public static final String UPGRADE_STATUS_INTENT = "com.swype.android.inputmethod.SwypeSettings";
    protected String apkURL;
    private boolean downloadNow;
    private boolean installNow;
    private ConnectNotification notification;
    private boolean possibleUpgrade;
    private File upgradeAPK;
    private String upgradeAPKChecksum;
    private File upgradeSDAPK;

    public enum ValidCommands {
        check("check", new String[]{ConnectManager.SUCCESS}),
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

    public UpgradeManager(ConnectClient ctx) {
        super(ctx);
        this.downloadNow = false;
        this.installNow = false;
        this.possibleUpgrade = false;
        this.version = 2;
        this.commandFamily = COMMAND_FAMILY;
        this.alarmUniqueId = 798676635;
        this.downloadNow = false;
        this.installNow = false;
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("upgradeDownloadNowPreference", this.downloadNow);
        editor.putBoolean("upgradeInstallnowPreference", this.installNow);
        editor.putBoolean("upgradeOTAComplete", false);
        editor.commit();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void start() {
        this.managerStartState = AbstractCommandManager.managerState.STARTING;
        loadPreferences();
        this.downloadNow = false;
        this.installNow = false;
        savePreferences();
        if (this.possibleUpgrade) {
            possibleSwypeUpgrade();
        }
        this.managerStartState = AbstractCommandManager.managerState.STARTED;
        this.client.managerStartComplete(UpgradeManager.class.toString());
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void destroy() {
        savePreferences();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onResponse(Response response) {
        Logger.d("UpgradeManager.onResponse(): " + response.command + "Transaction Id: " + this.transactionId);
        if (response.status.equals(ConnectManager.DELAY_REQUEST)) {
            if (response.delayedFor > 0 && ValidCommands.check.toString().equals(response.command)) {
                Logger.d("Setting DELAY_REQUEST for command: " + response.command + " in " + response.delayedFor + " seconds");
                setAlarmInSeconds(response.delayedFor, generateIntent(UpgradeManager.class, response.command), true);
            } else {
                Logger.e("DELAY_REQUEST dropped for command: " + response.command);
            }
        } else if (ValidCommands.check.toString().equals(response.command)) {
            processCheckResponse(response);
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
            this.transactionId = null;
            this.apkURL = null;
            if (this.upgradeAPK != null) {
                this.upgradeAPK.delete();
            }
            this.downloadNow = true;
            savePreferences();
            checkForUpgrade();
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onDownloadStatusResponse(Command command, int downloaded, int total) {
        if (ValidCommands.download.toString().equals(command.command)) {
            if (this.notification == null) {
                initializeDownloadNotification();
            }
            if (downloaded >= total) {
                this.notification.setText(R.string.notification_verifying_download_status);
                this.notification.updateOrShow();
                return;
            }
            if (downloaded < 0) {
                this.notification.cancel();
                int id = (int) (2147483647L & System.currentTimeMillis());
                ConnectNotification downloadFailNotification = new ConnectNotification(this.client, id);
                downloadFailNotification.setTitle(R.string.notification_default_download_title);
                downloadFailNotification.setText(R.string.notification_upgrade_insufficient_space);
                downloadFailNotification.createIntent("com.swype.android.inputmethod.SwypeSettings");
                downloadFailNotification.updateOrShow();
                unwindInstall();
                Intent i = new Intent("com.swype.android.inputmethod.SwypeSettings");
                i.putExtra("Progress", 0);
                this.client.sendBroadcast(i);
                return;
            }
            int percent = (int) ((downloaded / total) * 100.0f);
            this.notification.setRepeatingVariables(String.valueOf(percent));
            this.notification.updateOrShow();
            Intent i2 = new Intent("com.swype.android.inputmethod.SwypeSettings");
            i2.putExtra("Progress", percent);
            this.client.sendBroadcast(i2);
        }
    }

    public void checkForUpgrade() {
        Logger.d("UpgradeManager.checkForUpgrade()");
        if ((this.upgradeAPK != null && this.upgradeAPK.canRead()) || this.transactionId != null) {
            Logger.d("Not running check for upgrade since we already know about our upgrade.");
        } else {
            Command command = createCommand(ValidCommands.check.toString());
            sendCommand(command);
        }
    }

    public void fetchAPK() {
        Logger.d("UpgradeManager.fetchAPK()");
        this.downloadNow = true;
        savePreferences();
        initializeDownloadNotification();
        Command command = createCommand(ValidCommands.download.toString());
        command.thirdPartyURL = this.apkURL;
        command.method = Command.GET;
        command.hasBody = false;
        command.handleIOException = false;
        command.notifyDownloadStatus = true;
        command.allowDuplicateOfCommand = false;
        sendCommand(command);
    }

    protected void initializeDownloadNotification() {
        Logger.d("initializeDownloadNotification now");
        if (this.notification != null) {
            this.notification.cancel();
            this.notification = null;
        }
        this.notification = new ConnectNotification(this.client);
        this.notification.setTitle(R.string.notification_default_download_title);
        this.notification.setText(R.string.notification_messages_download_status);
        this.notification.createIntent("com.swype.android.inputmethod.SwypeSettings");
        this.notification.setFlagOngoing();
    }

    public void ackUpgradeFile() {
        Logger.d("UpgradeManager.ackUpgradeFile()");
        if (this.upgradeAPKChecksum != null && this.upgradeAPKChecksum.length() != 0) {
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("checksum", this.upgradeAPKChecksum);
            Command command = createCommand(ValidCommands.ack.toString(), parameters);
            command.transactionId = this.transactionId;
            sendCommand(command);
        }
    }

    public void upgrade() {
        Logger.d("UpgradeManager.upgrade()");
        if (this.upgradeAPK != null && this.upgradeAPK.isFile() && this.upgradeAPK.canRead()) {
            if (this.client.isOnline()) {
                sendStatus(STATUS_INSTALL_PREPARED);
            } else {
                upgradeSwype();
            }
        }
    }

    private void upgradeSwype() {
        Logger.d("UpgradeManager.upgradeSwype()");
        this.downloadNow = false;
        this.installNow = false;
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("upgradeInstallnowPreference", false);
        editor.commit();
        String fileName = this.upgradeAPK.getName();
        String downloadExternalStorage = Environment.getExternalStorageDirectory() + "/download/";
        File file = new File(downloadExternalStorage);
        if (!file.exists()) {
            boolean makeDirectory = file.mkdirs();
            if (!makeDirectory) {
                Logger.e("Unable to create download directory when it was missing, we can't upgrade this build");
                return;
            }
        }
        this.upgradeSDAPK = new File(downloadExternalStorage + fileName);
        boolean fileWorked = true;
        FileOutputStream fos = null;
        FileInputStream is = null;
        try {
            fos = new FileOutputStream(this.upgradeSDAPK);
            is = new FileInputStream(this.upgradeAPK);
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
        Logger.d("new file actual actual: [" + this.upgradeSDAPK.getAbsolutePath() + "] Worked: [" + fileWorked + "]");
        if (!fileWorked) {
            Logger.e("Unable to create download file on SDCARD when it was missing, we can't upgrade this build");
            return;
        }
        this.upgradeSDAPK.deleteOnExit();
        savePreferences();
        this.client.postMessage(52);
        Intent installIntent = new Intent("android.intent.action.VIEW");
        Uri uri = Uri.fromFile(this.upgradeSDAPK);
        installIntent.setDataAndType(uri, "application/vnd.android.package-archive");
        installIntent.setFlags(276824064);
        this.client.startActivity(installIntent);
    }

    public void sendStatus(final String status) {
        Logger.d("UpgradeManager.sendStatus() -- Status: [" + status + "]");
        if (this.managerStartState.equals(AbstractCommandManager.managerState.STARTED)) {
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("status", status);
            Command command = createCommand(ValidCommands.status.toString(), parameters);
            command.transactionId = this.transactionId;
            sendCommand(command);
            return;
        }
        Runnable r = new Runnable() { // from class: com.swype.android.connect.manager.UpgradeManager.1
            @Override // java.lang.Runnable
            public void run() {
                UpgradeManager.this.sendStatus(status);
            }
        };
        this.client.getHandler().postDelayed(r, 1000L);
    }

    protected void processCheckResponse(Response response) {
        Logger.d("UpgradeManager.processCheckResponse()");
        if (response.status.equals(ConnectManager.SUCCESS) && response.transactionId != null && response.transactionId.length() > 0 && response.thirdPartyURL != null && response.thirdPartyURL.length() > 0) {
            this.transactionId = response.transactionId;
            this.apkURL = response.thirdPartyURL;
            savePreferences();
            if (this.downloadNow) {
                fetchAPK();
            }
            this.client.sendMessageToHost(84);
        }
    }

    protected void processAckResponse(Response response) {
        Logger.d("UpgradeManager.processAckResponse()");
        if (response.status.equals(ConnectManager.SUCCESS)) {
            this.notification.cancel();
            this.downloadNow = false;
            this.client.postMessageDelayed(44, 2000L);
            if (this.installNow) {
                upgradeSwype();
            } else {
                disableAutoDownload();
            }
            this.client.sendMessageToHost(85);
            return;
        }
        unwindInstall();
    }

    private void disableAutoDownload() {
        this.downloadNow = false;
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("upgradeDownloadNowPreference", false);
        editor.commit();
    }

    protected void unwindInstall() {
        if (this.upgradeAPK != null) {
            this.upgradeAPK.delete();
        }
        this.transactionId = null;
        disableAutoDownload();
        savePreferences();
        checkForUpgrade();
    }

    protected void processStatusResponse(Response response) {
        Logger.d("UpgradeManager.processStatusResponse()");
        Logger.d(response.toString());
        Command command = response.initialCommand;
        String status = (String) command.parameters.get("status");
        if (status == null) {
            Logger.d("recieved a response but no status was sent for it.");
            return;
        }
        if (status.equals(STATUS_INSTALL_PREPARED)) {
            if (response.status.equals(ConnectManager.SUCCESS)) {
                upgradeSwype();
                return;
            } else {
                unwindInstall();
                return;
            }
        }
        if (!status.equals(STATUS_INSTALL_CANCELED) && !status.equals("INSTALL_FAILED") && status.equals(STATUS_INSTALL_COMPLETED)) {
            this.transactionId = null;
            savePreferences();
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onFileResponse(Response response) {
        if (ValidCommands.download.toString().equals(response.command)) {
            processUpgradeAPKResponse(response);
        }
    }

    private void processUpgradeAPKResponse(Response response) {
        Logger.d("UpgradeManager.processUpgradeAPKResponse()");
        this.upgradeAPK = response.file;
        this.upgradeAPKChecksum = EncryptUtils.md5(this.upgradeAPK);
        savePreferences();
        ackUpgradeFile();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void alarmNotification(String type, Bundle data) {
        Logger.d("SwypeConnect", "Upgrade Manager has recieved an alarm.");
        if (ValidCommands.check.toString().equals(type)) {
            checkForUpgrade();
        }
    }

    private void savePreferences() {
        Logger.d("UpgradeManager.savePreferences() ");
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        String filePath = null;
        String filePathSD = null;
        try {
            if (this.upgradeAPK != null && this.upgradeAPK.canRead()) {
                filePath = this.upgradeAPK.getAbsolutePath();
            }
            if (this.upgradeSDAPK != null && this.upgradeSDAPK.canRead()) {
                filePathSD = this.upgradeSDAPK.getAbsolutePath();
            }
        } catch (SecurityException ex) {
            Logger.d("Security Exception while trying to read upgrade file: " + ex.getMessage());
        }
        if (this.transactionId == null) {
            editor.remove("upgradeFileTransactionPreference");
        } else {
            editor.putString("upgradeFileTransactionPreference", this.transactionId);
        }
        if (filePath != null && filePath.length() > 0) {
            editor.putString("upgradeFilePreference", filePath);
            editor.putString(UPGRADE_FILE_SIZE, Long.toString(this.upgradeAPK.length()));
        } else {
            editor.remove("upgradeFilePreference");
            editor.remove(UPGRADE_FILE_SIZE);
        }
        if (filePathSD != null && filePathSD.length() > 0) {
            editor.putString(UPGRADE_FILE_SD_PREFERENCE, filePathSD);
        } else {
            editor.remove(UPGRADE_FILE_SD_PREFERENCE);
        }
        editor.putBoolean("upgradeDownloadNowPreference", this.downloadNow);
        editor.putBoolean("upgradeInstallnowPreference", this.installNow);
        Logger.d("UpgradeManager.savePreferences() UPGRADE_FILE_TRANSACTION_PREFERENCE: [" + this.transactionId + "]");
        Logger.d("UpgradeManager.savePreferences() UPGRADE_FILE_PREFERENCE: [" + filePath + "]");
        Logger.d("UpgradeManager.savePreferences() UPGRADE_FILE_SD_PREFERENCE: [" + filePathSD + "]");
        editor.commit();
    }

    private void loadPreferences() {
        File upgradeSDAPK;
        SharedPreferences prefs = this.client.getPrivatePreferences();
        String upgradeAPKPath = prefs.getString("upgradeFilePreference", null);
        String upgradeSDAPKPath = prefs.getString(UPGRADE_FILE_SD_PREFERENCE, null);
        String upgradeTransactionId = prefs.getString("upgradeFileTransactionPreference", null);
        this.downloadNow = prefs.getBoolean("upgradeDownloadNowPreference", false);
        this.installNow = prefs.getBoolean("upgradeInstallnowPreference", false);
        if (upgradeSDAPKPath != null && (upgradeSDAPK = new File(upgradeSDAPKPath)) != null && upgradeSDAPK.isFile()) {
            try {
                upgradeSDAPK.delete();
            } catch (SecurityException e) {
                Logger.e("Unable to delete APK from SD card");
            }
            SharedPreferences.Editor editor = prefs.edit();
            editor.remove(UPGRADE_FILE_SD_PREFERENCE);
            editor.commit();
        }
        if (upgradeAPKPath != null) {
            this.upgradeAPK = new File(upgradeAPKPath);
            if (this.upgradeAPK != null) {
                try {
                    if (!this.upgradeAPK.isFile() || !this.upgradeAPK.canRead()) {
                        this.upgradeAPK = null;
                        this.downloadNow = false;
                        this.installNow = false;
                        savePreferences();
                    }
                } catch (SecurityException ex) {
                    Logger.d("Security Exception while trying to read upgrade file: " + ex.getMessage());
                    savePreferences();
                }
            }
        }
        if (this.upgradeAPK != null && upgradeTransactionId != null) {
            this.transactionId = upgradeTransactionId;
            if (this.installNow) {
                upgrade();
            }
        }
    }

    public void swypeUpgradeCanceled() {
        Logger.d("upgradeManager.swypeUpgradeCanceled()");
        sendStatus(STATUS_INSTALL_CANCELED);
    }

    public void possibleSwypeUpgrade() {
        this.possibleUpgrade = false;
        loadPreferences();
        if (this.upgradeAPK != null && this.upgradeAPK.isFile() && this.transactionId != null) {
            swypeHasUpgraded();
        } else {
            Logger.d("This install is not an upgrade, false alarm");
        }
    }

    public void swypeHasUpgraded() {
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("upgradeOTAComplete", true);
        editor.commit();
        Logger.d("upgradeManager.swypeHasUpgraded() - cleaning up now");
        if (this.upgradeSDAPK != null && this.upgradeSDAPK.isFile()) {
            try {
                this.upgradeSDAPK.delete();
            } catch (SecurityException e) {
                Logger.e("Unable to delete APK from SD card");
            }
        }
        if (this.upgradeAPK != null && this.upgradeAPK.isFile()) {
            try {
                this.upgradeAPK.delete();
            } catch (SecurityException e2) {
                Logger.e("Unable to delete APK");
            }
        }
        this.client.postMessage(53);
        sendStatus(STATUS_INSTALL_COMPLETED);
        this.upgradeSDAPK = null;
        this.upgradeAPK = null;
        this.transactionId = null;
        savePreferences();
        this.client.sendMessageToHost(85);
    }
}
