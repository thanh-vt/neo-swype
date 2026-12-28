package com.swype.android.connect.manager;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Message;
import android.widget.RemoteViews;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.ConnectNotification;
import com.swype.android.connect.util.Data;
import com.swype.android.connect.util.EncryptUtils;
import com.swype.android.connect.util.FilePreference;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import com.swype.android.inputmethod.R;
import com.swype.android.service.SwypeConnect;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;

/* JADX INFO: loaded from: classes.dex */
public class LanguageManager extends AbstractCommandManager {
    public static final String COMMAND_FAMILY = "language";
    public static final int DOWNLOAD_LIST_STATE_AVAILABLE = 1;
    public static final int DOWNLOAD_LIST_STATE_NONE = 2;
    public static final String DOWNLOAD_LIST_STATE_PREF = "DOWNLOAD_LIST_STATE";
    public static final int DOWNLOAD_LIST_STATE_UNKNOWN = 0;
    public static final String INSTALLED_LANGUAGES_COUNT_PREF = "LANGUAGES_COUNT";
    public static final int INSTALL_CANCELED = 7;
    public static final int INSTALL_DOWNLOAD = 2;
    public static final int INSTALL_DOWNLOAD_COMPLETE = 3;
    public static final int INSTALL_DOWNLOAD_VERIFIED = 4;
    public static final int INSTALL_FAILED = 8;
    public static final int INSTALL_INSTALLED = 6;
    public static final int INSTALL_PENDING = 0;
    public static final int INSTALL_PENDING_LICENSING = 5;
    public static final int INSTALL_REMOVED = 9;
    public static final int INSTALL_REQUEST = 1;
    public static final int INSTALL_UNKNOWN = 10;
    public static final String LANGUAGES_AVAILABLE_PREF = "LANGUAGES_AVAILABLE_DL";
    public static final String LANGUAGE_DISPLAY_PREFIX_PREF = "LANGUAGE_DISPLAY_";
    public static final String LANGUAGE_DOWNLOAD_STATUS_LIST_PREF = "LANGUAGE_DOWNLOAD_STATUS_LIST_PREF";
    public static final String LANGUAGE_INSTALLER_PREF = "LANGUAGE_INSTALLER_DATA";
    public static final String LANGUAGE_PACK_STATUS_INTENT = "com.swype.android.connect.DownloadLanguageProgress";
    public static final String LANGUAGE_UPGRADE_PREF = "LANGUAGE_UPGRADE_DATA";
    public static final String STATUS_INSTALLED = "INSTALLED";
    public static final String STATUS_INSTALL_FAILED = "INSTALL_FAILED";
    public static final String STATUS_REMOVED = "REMOVED";
    public static final String USER_LANGUAGES_PREF = "LANGUAGES_DL";
    private int downloadListState;
    private LanguageMetadata languageInstallMetadata;
    private boolean languageRemovalInProcess;
    private HashMap<String, String> languagesAvailForDownload;

    public enum ValidCommands {
        list("list", new String[]{ConnectManager.SUCCESS}),
        get("get", new String[]{ConnectManager.SUCCESS}),
        ack("ack", new String[]{ConnectManager.SUCCESS, ConnectManager.FAILURE}),
        downloadLangPack("downloadLangPack", new String[]{ConnectManager.SUCCESS}),
        status("status", new String[]{ConnectManager.SUCCESS, ConnectManager.FAILURE});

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

    public LanguageManager(ConnectClient ctx) {
        super(ctx);
        this.languagesAvailForDownload = new HashMap<>();
        this.downloadListState = 0;
        this.version = 3;
        this.commandFamily = COMMAND_FAMILY;
        this.alarmUniqueId = 93732455;
        this.languageInstallMetadata = new LanguageMetadata(ctx);
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void start() {
        this.managerStartState = AbstractCommandManager.managerState.STARTING;
        loadPreferences();
        if (!this.client.isAutomationSuppressed()) {
            processQueuedInstalls();
            if (this.downloadListState == 0) {
                requestLanguagesList();
                return;
            }
        }
        this.managerStartState = AbstractCommandManager.managerState.STARTED;
        this.client.managerStartComplete(LanguageManager.class.toString());
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void destroy() {
        this.languageInstallMetadata.saveMetadata(true, true);
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void alarmNotification(String type, Bundle data) {
    }

    private void loadPreferences() {
        loadAvailableLanguages();
        this.downloadListState = FilePreference.readIntPreference(this.client, "DOWNLOAD_LIST_STATE", 0);
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onResponse(Response response) {
        if (ValidCommands.list.toString().equals(response.command)) {
            processRequestLanguagesListResponse(response);
            return;
        }
        if (ValidCommands.get.toString().equals(response.command)) {
            processGetLanguagePackResponse(response);
        } else if (ValidCommands.ack.toString().equals(response.command)) {
            processAckLanguagePackResponse(response);
        } else if (ValidCommands.status.toString().equals(response.command)) {
            processSendStatusResponse(response);
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onFileResponse(Response response) {
        if (ValidCommands.downloadLangPack.toString().equals(response.command)) {
            processDownloadLanguagePackResponse(response);
        }
    }

    public void requestLanguagesList() {
        Command command = createCommand(ValidCommands.list);
        sendCommand(command);
    }

    private void processRequestLanguagesListResponse(Response response) {
        Logger.d("processRequestLanguagesListResponse()");
        if (ConnectManager.SUCCESS.equals(response.status) && response.parameters.containsKey("languageList")) {
            Logger.d("Processing languages available for download.");
            try {
                JSONArray jsonLangList = (JSONArray) response.parameters.get("languageList");
                if (jsonLangList != null) {
                    StringBuilder send = new StringBuilder();
                    if (jsonLangList.length() > 0) {
                        for (int i = 0; i < jsonLangList.length(); i++) {
                            this.languagesAvailForDownload.put(jsonLangList.getString(i), jsonLangList.getString(i));
                            send.append(jsonLangList.getString(i));
                            if (i + 1 < jsonLangList.length()) {
                                send.append(XMLResultsHandler.SEP_COMMA);
                            }
                            Logger.d("Adding '" + jsonLangList.getString(i) + "' to available downloadable languages.");
                        }
                    }
                    saveAvailableLanguages();
                    Logger.d(this.languagesAvailForDownload.toString());
                    this.client.sendMessageToHost(91, send.toString());
                }
            } catch (JSONException e) {
                Logger.e("Failure processing JSON language list" + e.getMessage());
            }
        }
        this.managerStartState = AbstractCommandManager.managerState.STARTED;
        this.client.managerStartComplete(LanguageManager.class.toString());
    }

    public void getLanguagePack(String lang) {
        Logger.d("getLanguagePack(lang: " + lang + ")");
        if (!this.languagesAvailForDownload.containsKey(lang)) {
            Logger.e("Language is not available for download! (" + lang + ")");
            return;
        }
        if (this.languageInstallMetadata.addLanguage(lang)) {
            sendLanguageDownloadStatus(null, 0);
        }
        if (this.languageInstallMetadata.isInstalling()) {
            Logger.d("Another language is already installing.  Adding " + lang + " to queue to process later.");
            return;
        }
        this.languageInstallMetadata.setProp(lang, LanguageMetadata.MAP_KEY_STEP, Integer.toString(1));
        Command command = createCommand(ValidCommands.get);
        command.parameters.put("languageId", lang);
        sendCommand(command);
    }

    private void processGetLanguagePackResponse(Response response) {
        Logger.d("processGetLanguagePackResponse()");
        String lang = (String) response.initialCommand.parameters.get("languageId");
        if (ConnectManager.SUCCESS.equals(response.status)) {
            HashMap<String, String> props = this.languageInstallMetadata.getProps(lang);
            props.put(LanguageMetadata.MAP_KEY_TRANSACTION_ID, response.transactionId);
            props.put("URL", response.thirdPartyURL);
            props.put(LanguageMetadata.MAP_KEY_STEP, String.valueOf(2));
            this.languageInstallMetadata.setProps(lang, props);
            downloadLanguagePack(lang, response.thirdPartyURL);
            return;
        }
        if (this.lastCommandRetryCount <= 3) {
            cleanUpFromFailedInstall(lang, false, true);
            Message msg = this.client.getHandler().obtainMessage(51, lang);
            Bundle data = new Bundle();
            data.putString(ConnectClient.DEFAULT_KEY, lang);
            msg.setData(data);
            this.client.postMessageDelayed(msg, calcMessageSendDelay());
            return;
        }
        Logger.e("processGetLanguagePackResponse() server returned " + response.status + " notifying user. giving up.");
        String downloadNotice = (String) this.client.getText(R.string.notification_lang_dl_fail);
        try {
            downloadNotice = String.format(downloadNotice, lang);
        } catch (Exception e) {
        }
        cleanUpFromFailedInstall(lang, false, true);
        doNotify(downloadNotice);
    }

    public void downloadLanguagePack(String lang, String URL) {
        Logger.d("downloadLanguagePack()");
        Command command = createCommand(ValidCommands.downloadLangPack.toString());
        command.thirdPartyURL = URL;
        command.method = Command.GET;
        command.hasBody = false;
        command.handleIOException = false;
        command.notifyDownloadStatus = true;
        command.allowDuplicateOfCommand = true;
        command.parameters.put("languageId", lang);
        sendCommand(command);
    }

    private void processDownloadLanguagePackResponse(Response response) {
        Logger.d("processDownloadLanguagePackResponse()");
        String lang = (String) response.initialCommand.parameters.get("languageId");
        HashMap<String, String> props = this.languageInstallMetadata.getProps(lang);
        String checksum = EncryptUtils.md5(response.file);
        props.put(LanguageMetadata.MAP_KEY_FILE_LOCATION, response.file.getAbsolutePath());
        props.put(LanguageMetadata.MAP_KEY_CHECKSUM, checksum);
        props.put(LanguageMetadata.MAP_KEY_STEP, String.valueOf(3));
        this.languageInstallMetadata.setProps(lang, props);
        Logger.d("language pack file path: " + response.file.getAbsolutePath());
        ackLanguagePack(lang);
    }

    public void ackLanguagePack(String lang) {
        Logger.d("ackLanguagePack()");
        HashMap<String, String> props = this.languageInstallMetadata.getProps(lang);
        Command command = createCommand(ValidCommands.ack);
        command.transactionId = props.get(LanguageMetadata.MAP_KEY_TRANSACTION_ID);
        command.parameters.put("checksum", props.get(LanguageMetadata.MAP_KEY_CHECKSUM));
        command.parameters.put("languageId", lang);
        sendCommand(command);
    }

    private void processAckLanguagePackResponse(Response response) {
        Logger.d("processAckLanguagePackResponse()" + response.status);
        String lang = (String) response.initialCommand.parameters.get("languageId");
        if (ConnectManager.SUCCESS.equals(response.status)) {
            Logger.d("processAckLanguagePackResponse() -- SUCCESS sending message to Swype");
            HashMap<String, String> props = this.languageInstallMetadata.getProps(lang);
            props.put(LanguageMetadata.MAP_KEY_STEP, String.valueOf(4));
            Bundle data = new Bundle();
            data.putString(ConnectClient.DEFAULT_KEY, lang);
            data.putString("filePath", props.get(LanguageMetadata.MAP_KEY_FILE_LOCATION));
            this.client.sendMessageToHost(89, data);
            this.languageInstallMetadata.setProps(lang, props);
            return;
        }
        cleanUpFromFailedInstall(lang, true, true);
        getLanguagePack(lang);
    }

    public void sendStatus(String lang, String status, String transactionId) {
        Logger.d("SendStatus()");
        Command command = createCommand(ValidCommands.status);
        command.parameters.put("languageId", lang);
        command.parameters.put("status", status);
        if (transactionId != null) {
            command.transactionId = transactionId;
        }
        sendCommand(command);
    }

    private void processSendStatusResponse(Response response) {
        if (ConnectManager.SUCCESS.equals(response.status)) {
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onDownloadStatusResponse(Command command, int downloaded, int total) {
        if (downloaded >= 0) {
            if (ValidCommands.downloadLangPack.toString().equals(command.command)) {
                int percent = (int) ((downloaded / total) * 100.0f);
                if (percent % 3 == 0 || percent % 100 == 0) {
                    sendLanguageDownloadStatus((String) command.parameters.get("languageId"), percent);
                    return;
                }
                return;
            }
            return;
        }
        unwind();
        this.client.postMessage(54);
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onIOExceptionResponse(Command command) {
        String lang;
        if (command != null && command.command.equals(ValidCommands.downloadLangPack.toString()) && (lang = (String) command.parameters.get("languageId")) != null) {
            cleanUpFromFailedInstall(lang, true, true);
            getLanguagePack(lang);
        }
    }

    private Command createCommand(ValidCommands whichCommand) {
        HashMap<String, Object> parameters = new HashMap<>();
        switch (whichCommand) {
            case get:
                Command command = createCommand(whichCommand.toString(), parameters);
                command.requireSession = true;
                command.requireDevice = true;
                return command;
            case ack:
                Command command2 = createCommand(whichCommand.toString(), parameters);
                command2.requireSession = true;
                command2.requireDevice = true;
                return command2;
            case status:
                Command command3 = createCommand(whichCommand.toString(), parameters);
                command3.requireSession = true;
                command3.requireDevice = true;
                return command3;
            case downloadLangPack:
                Command command4 = createCommand(whichCommand.toString(), parameters);
                command4.requireSession = true;
                command4.requireDevice = true;
                return command4;
            default:
                parameters.put("all", true);
                Command command5 = createCommand(whichCommand.toString(), parameters);
                command5.requireSession = true;
                command5.requireDevice = true;
                return command5;
        }
    }

    public void finishLanguageInstall(String lang) {
        Logger.d("finishLanguageInstall(" + lang + ")");
        HashMap<String, String> props = this.languageInstallMetadata.getProps(lang);
        sendStatus(lang, STATUS_INSTALLED, props.get(LanguageMetadata.MAP_KEY_TRANSACTION_ID));
        props.put(LanguageMetadata.MAP_KEY_STEP, String.valueOf(5));
        props.remove(LanguageMetadata.MAP_KEY_TRANSACTION_ID);
        props.remove(LanguageMetadata.MAP_KEY_FILE_LOCATION);
        props.remove(LanguageMetadata.MAP_KEY_CHECKSUM);
        props.remove("URL");
        this.languageInstallMetadata.setProps(lang, props);
        sendLanguageDownloadStatus(lang, 101);
        if (!this.languageInstallMetadata.hasMoreInstalls() && !this.languageInstallMetadata.hasMoreRemoves()) {
            Logger.d("finishLanguageInstall() -  All installs complete.  Updating device.  Requesting license.");
            this.client.postMessage(36);
            requestUpdatedLicense(true);
            return;
        }
        processQueuedInstalls();
    }

    public void removeLanguage(String language) {
        Logger.d("removeLanguage(" + language + ")");
        this.languageInstallMetadata.setProp(language, LanguageMetadata.MAP_KEY_STEP, String.valueOf(9));
        this.client.sendMessageToHost(90, language);
        this.client.postMessage(54);
    }

    public void removeLanguages(String languages) {
        Logger.d("removeLanguages(" + languages + ")");
        String[] arr$ = languages.split(XMLResultsHandler.SEP_COMMA);
        for (String lang : arr$) {
            this.languageInstallMetadata.setProp(lang, LanguageMetadata.MAP_KEY_STEP, String.valueOf(9));
        }
        this.client.sendMessageToHost(90, languages);
        this.client.postMessage(54);
    }

    public void finishLanguageRemove(String lang) {
        Logger.d("finishLanguageRemove(" + lang + ")");
        sendStatus(lang, STATUS_REMOVED, null);
        this.languageInstallMetadata.removeLanguage(lang);
        if (!this.languageInstallMetadata.hasMoreInstalls() && !this.languageInstallMetadata.hasMoreRemoves()) {
            this.client.postMessage(36);
            requestUpdatedLicense(false);
        }
    }

    private void cleanUpFromFailedInstall(String lang, boolean notifyServer, boolean processQueue) {
        File f;
        if (!this.languageInstallMetadata.hasLanguage(lang)) {
            if (processQueue) {
                processQueuedInstalls();
                return;
            }
            return;
        }
        String filePath = this.languageInstallMetadata.getProp(lang, LanguageMetadata.MAP_KEY_FILE_LOCATION);
        String transactionId = this.languageInstallMetadata.getProp(lang, LanguageMetadata.MAP_KEY_TRANSACTION_ID);
        if (filePath != null && !ConnectManager.EMPTY.equals(filePath) && (f = new File(filePath)) != null && f.isFile()) {
            try {
                f.delete();
            } catch (Exception e) {
                Logger.e("Failed to delete file: " + filePath);
            }
        }
        if (notifyServer && transactionId != null && !ConnectManager.EMPTY.equals(transactionId)) {
            sendStatus(lang, STATUS_INSTALL_FAILED, transactionId);
        }
        this.languageInstallMetadata.removeLanguage(lang);
        if (processQueue) {
            processQueuedInstalls();
        }
    }

    public void unwind() {
        List<String> installing = this.languageInstallMetadata.listFromSteps(Arrays.asList(0, 1, 2, 3, 4, 5));
        for (String lang : installing) {
            cleanUpFromFailedInstall(lang, true, false);
        }
        String insufficientSpace = (String) this.client.getText(R.string.notification_insufficient_space);
        doNotify(insufficientSpace);
    }

    private void processQueuedInstalls() {
        Set<String> keys = this.languageInstallMetadata.getAllLanguages();
        boolean hasPendingLicense = false;
        boolean skipLicensing = this.languageInstallMetadata.isInstalling();
        Logger.d("processQueuedInstalls() isInstalling " + skipLicensing);
        for (String lang : keys) {
            int step = Integer.parseInt(this.languageInstallMetadata.getProp(lang, LanguageMetadata.MAP_KEY_STEP));
            Logger.d("processQueuedInstalls() lang: " + lang + " step: " + step);
            if (step == 6) {
                Logger.d("processQueuedInstalls() lang: " + lang + " Installed ");
            } else if (step == 5) {
                Logger.d("processQueuedInstalls() lang: " + lang + " Installed, pending license ");
                hasPendingLicense = true;
            } else {
                String transactionId = this.languageInstallMetadata.getProp(lang, LanguageMetadata.MAP_KEY_TRANSACTION_ID);
                if (step == 0 && !skipLicensing) {
                    Logger.d("processQueuedInstalls() lang: " + lang + " INSTALL_PENDING. starting now.");
                    getLanguagePack(lang);
                    skipLicensing = true;
                    break;
                }
                if (step == 1 || step == 2) {
                    Logger.d("processQueuedInstalls() lang: " + lang + " INSTALL_REQUEST or INSTALL_DOWNLOAD . starting now.");
                    if (transactionId != null && !ConnectManager.EMPTY.equals(transactionId)) {
                        sendStatus(lang, STATUS_INSTALL_FAILED, transactionId);
                    }
                    this.languageInstallMetadata.setProp(lang, LanguageMetadata.MAP_KEY_STEP, Integer.toString(0));
                    getLanguagePack(lang);
                    break;
                }
                if (step == 3) {
                    Logger.d("processQueuedInstalls() lang: " + lang + " INSTALL_DOWNLOAD_COMPLETE. ack now.");
                    String filePath = this.languageInstallMetadata.getProp(lang, LanguageMetadata.MAP_KEY_FILE_LOCATION);
                    if (filePath != null && !ConnectManager.EMPTY.equals(filePath)) {
                        File f = new File(filePath);
                        if (f != null && f.isFile()) {
                            ackLanguagePack(lang);
                            break;
                        }
                    }
                    this.languageInstallMetadata.setProp(lang, LanguageMetadata.MAP_KEY_STEP, Integer.toString(0));
                    getLanguagePack(lang);
                    break;
                }
                if (step == 4) {
                    Logger.d("processQueuedInstalls() lang: " + lang + " INSTALL_DOWNLOAD_VERIFIED. install now.");
                    Bundle data = new Bundle();
                    data.putString(ConnectClient.DEFAULT_KEY, lang);
                    data.putString("filePath", this.languageInstallMetadata.getProp(lang, LanguageMetadata.MAP_KEY_FILE_LOCATION));
                    this.client.sendMessageToHost(89, data);
                    break;
                }
                if (step == 9) {
                    skipLicensing = true;
                }
            }
        }
        if (!this.languageRemovalInProcess) {
            StringBuilder languagesToRemove = new StringBuilder();
            String separator = ConnectManager.EMPTY;
            for (String lang2 : keys) {
                if (Integer.parseInt(this.languageInstallMetadata.getProp(lang2, LanguageMetadata.MAP_KEY_STEP)) == 9) {
                    languagesToRemove.append(separator).append(lang2);
                    separator = XMLResultsHandler.SEP_COMMA;
                    skipLicensing = true;
                }
            }
            removeLanguages(languagesToRemove.toString());
        }
        if (!skipLicensing && hasPendingLicense) {
            requestUpdatedLicense(false);
        }
    }

    private void doNotify(String message) {
        ConnectNotification notification = new ConnectNotification(this.client);
        notification.setTitle(R.string.notification_default_title);
        notification.createIntent("com.swype.android.settings.SwypeInputMethodSettingsLanguages");
        notification.setText(message);
        notification.setFlagAutoCancel();
        RemoteViews contentView = new RemoteViews(this.client.getPackageName(), R.layout.lang_error_notification);
        contentView.setImageViewResource(R.id.image, R.drawable.icon);
        contentView.setTextViewText(R.id.text, message);
        contentView.setTextColor(R.id.text, ConnectNotification.getNotificationColor(this.client));
        notification.setContentView(contentView);
        notification.showAndCleanup();
    }

    public void prepareForUpgrade() {
        Set<String> keys;
        Logger.d("prepareForUpgrade()");
        this.client.saveEncryptedPreference(LANGUAGE_UPGRADE_PREF, Data.serializeObject(this.languageInstallMetadata.getAllMetadata()));
        new HashSet();
        synchronized (this.languageInstallMetadata) {
            keys = this.languageInstallMetadata.getAllLanguages();
            this.languageInstallMetadata.clear();
        }
        for (String lang : keys) {
            this.client.sendMessageToHost(90, lang);
        }
    }

    public void upgrade() {
        HashMap<String, HashMap<String, String>> previousLanguages = new HashMap<>();
        Object temp = Data.unserializeObject(this.client.getEncryptedPreference(LANGUAGE_UPGRADE_PREF, ConnectManager.EMPTY));
        if (temp != null) {
            previousLanguages = (HashMap) temp;
        }
        boolean checkList = this.downloadListState != 0;
        Set<String> keys = new HashSet<>(previousLanguages.keySet());
        for (String lang : keys) {
            if (!checkList || (checkList && this.languagesAvailForDownload.containsKey(lang))) {
                getLanguagePack(lang);
            }
            previousLanguages.remove(lang);
        }
        this.client.saveEncryptedPreference(LANGUAGE_UPGRADE_PREF, Data.serializeObject(previousLanguages));
    }

    public void setDisplayLanguages(HashMap<String, String> langsMap) {
        Logger.d("setDisplayLanguages()");
        this.languagesAvailForDownload = langsMap;
        saveAvailableLanguages();
        if (this.languagesAvailForDownload.size() > 0) {
            this.downloadListState = 1;
        } else {
            this.downloadListState = 2;
        }
        FilePreference.saveStringPreference(this.client, "DOWNLOAD_LIST_STATE", Integer.toString(this.downloadListState));
    }

    private void saveAvailableLanguages() {
        StringBuffer save = new StringBuffer();
        for (Map.Entry<String, String> entry : this.languagesAvailForDownload.entrySet()) {
            save.append(entry.getKey());
            save.append("|");
            save.append(this.languagesAvailForDownload.get(entry.getKey()));
            save.append("||");
        }
        FilePreference.saveStringPreference(this.client, "LANGUAGES_AVAILABLE_DL", save.toString());
    }

    private void loadAvailableLanguages() {
        this.languagesAvailForDownload = getAvailableLanguages(this.client);
    }

    public static HashMap<String, String> getAvailableLanguages(Context ctx) {
        String langs = FilePreference.readStringPreference(ctx, "LANGUAGES_AVAILABLE_DL", null);
        if (langs == null) {
            return new HashMap<>();
        }
        HashMap<String, String> mappedLanguages = new HashMap<>();
        String[] langList = langs.split("\\|\\|");
        for (String lang : langList) {
            String[] entry = lang.split("\\|");
            if (entry.length >= 2) {
                mappedLanguages.put(entry[0], entry[1]);
            }
        }
        return mappedLanguages;
    }

    private void requestUpdatedLicense(boolean forceUpdate) {
        Logger.d("requestUpdatedLicense()");
        boolean allInstallsComplete = true;
        if (!forceUpdate) {
            allInstallsComplete = !this.languageInstallMetadata.hasMoreInstalls();
        }
        Logger.d("requestUpdatedLicense() allInstallsComplete: " + allInstallsComplete);
        if (allInstallsComplete) {
            Message msg = this.client.getHandler().obtainMessage(41);
            Bundle data = new Bundle();
            data.putBoolean(ConnectClient.DEFAULT_KEY, true);
            msg.setData(data);
            this.client.postMessage(msg);
            this.languageRemovalInProcess = false;
        }
    }

    public void receivedLicense() {
        this.languageInstallMetadata.updateLanguagesPendingLicense();
        this.client.postMessageDelayed(54, 300L);
    }

    public static boolean isLanguageListReady(Context ctx) {
        int listState = FilePreference.readIntPreference(ctx, "DOWNLOAD_LIST_STATE", 0);
        Logger.d("isLanguageListReady()" + listState);
        return listState != 0;
    }

    public static String[] getInstalledLanguages(Context ctx) {
        HashMap<String, HashMap<String, String>> metaData = LanguageMetadata.loadMetadataPref(ctx);
        ArrayList<String> langsInstalled = new ArrayList<>();
        for (Map.Entry<String, HashMap<String, String>> entry : metaData.entrySet()) {
            if (Integer.parseInt(entry.getValue().get(LanguageMetadata.MAP_KEY_STEP)) == 6) {
                langsInstalled.add(entry.getKey());
            }
        }
        if (langsInstalled.size() > 0) {
            return (String[]) langsInstalled.toArray(new String[langsInstalled.size()]);
        }
        return null;
    }

    private void sendLanguageDownloadStatus(String language, int progress) {
        Intent i = new Intent("com.swype.android.connect.DownloadLanguageProgress");
        i.putExtra("Progress", progress);
        i.putExtra("Language", language);
        this.client.sendBroadcast(i);
    }

    public static String[] getInstallingLanguages(Context ctx) {
        HashMap<String, HashMap<String, String>> meta = LanguageMetadata.loadMetadataPref(ctx);
        ArrayList<String> installing = new ArrayList<>();
        for (Map.Entry<String, HashMap<String, String>> entry : meta.entrySet()) {
            int step = Integer.parseInt(entry.getValue().get(LanguageMetadata.MAP_KEY_STEP));
            if ((step >= 0 && step <= 6) || step == 9) {
                installing.add(entry.getKey());
            }
        }
        Logger.d("getDownloadingLanguages() installing: " + installing.toString());
        return (String[]) installing.toArray(new String[0]);
    }

    public static int getInstalledLanguageCount(Context ctx) {
        return FilePreference.readIntPreference(ctx, "LANGUAGES_COUNT", 0);
    }

    private static class LanguageMetadata {
        public static final String LANGUAGE_INSTALLER_PREF = "LANGUAGE_INSTALLER_DATA";
        public static final String MAP_KEY_CHECKSUM = "CHECKSUM";
        public static final String MAP_KEY_FILE_LOCATION = "FILE_LOCATION";
        public static final String MAP_KEY_STARTED = "STARTED";
        public static final String MAP_KEY_STEP = "STEP";
        public static final String MAP_KEY_TRANSACTION_ID = "TRANSACTION_ID";
        public static final String MAP_KEY_URL = "URL";
        private WeakReference<ConnectClient> context;
        private int[] rwLock = new int[1];
        private HashMap<String, HashMap<String, String>> languageInstallMetadata = new HashMap<>();

        public LanguageMetadata(ConnectClient context) {
            this.context = new WeakReference<>(context);
            loadMetadata();
        }

        public void saveMetadata(boolean updateInstalledList, boolean updateStatusList) {
            ConnectClient client = this.context.get();
            if (client != null) {
                synchronized (this.rwLock) {
                    FilePreference.saveStringPreference(client, "LANGUAGE_INSTALLER_DATA", Data.serializeObject(this.languageInstallMetadata));
                }
            }
            if (updateInstalledList) {
                client.saveEncryptedPreference(LanguageManager.USER_LANGUAGES_PREF, getInstalledLanguageList());
            }
            if (updateStatusList) {
                String downloadStatus = getLanguagesStatusList();
                FilePreference.saveIntPreference(client, "LANGUAGES_COUNT", listFromSteps(Arrays.asList(6)).size());
                if (downloadStatus.length() > 0) {
                    FilePreference.saveStringPreference(client, LanguageManager.LANGUAGE_DOWNLOAD_STATUS_LIST_PREF, downloadStatus);
                } else {
                    FilePreference.deletePreference(client, LanguageManager.LANGUAGE_DOWNLOAD_STATUS_LIST_PREF);
                }
            }
        }

        private void loadMetadata() {
            synchronized (this.rwLock) {
                ConnectClient client = this.context.get();
                if (client != null) {
                    this.languageInstallMetadata = loadMetadataPref(client);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static HashMap<String, HashMap<String, String>> loadMetadataPref(Context ctx) {
            Object temp = Data.unserializeObject(FilePreference.readStringPreference(ctx, "LANGUAGE_INSTALLER_DATA", ConnectManager.EMPTY));
            HashMap<String, HashMap<String, String>> meta = new HashMap<>();
            if (temp != null) {
                HashMap<String, HashMap<String, String>> meta2 = (HashMap) temp;
                return meta2;
            }
            return meta;
        }

        public boolean hasLanguage(String lang) {
            return this.languageInstallMetadata.containsKey(lang);
        }

        public boolean addLanguage(String lang) {
            HashMap<String, String> props = new HashMap<>();
            if (this.languageInstallMetadata.containsKey(lang)) {
                Logger.d("Language is already being installed! (" + lang + ")");
                return false;
            }
            synchronized (this.rwLock) {
                props.put("STARTED", Long.valueOf(System.currentTimeMillis()).toString());
                Integer num = 0;
                props.put(MAP_KEY_STEP, num.toString());
                this.languageInstallMetadata.put(lang, props);
            }
            saveMetadata(false, true);
            return true;
        }

        public void removeLanguage(String lang) {
            synchronized (this.rwLock) {
                this.languageInstallMetadata.remove(lang);
            }
            saveMetadata(true, true);
        }

        public Set<String> getAllLanguages() {
            return this.languageInstallMetadata.keySet();
        }

        public String getProp(String lang, String property) {
            if (!this.languageInstallMetadata.containsKey(lang)) {
                return null;
            }
            String value = this.languageInstallMetadata.get(lang).get(property);
            return value;
        }

        public HashMap<String, String> getProps(String lang) {
            HashMap<String, String> values = new HashMap<>();
            if (this.languageInstallMetadata.containsKey(lang)) {
                HashMap<String, String> values2 = this.languageInstallMetadata.get(lang);
                return values2;
            }
            return values;
        }

        public void setProp(String lang, String property, String value) {
            synchronized (this.rwLock) {
                if (this.languageInstallMetadata.containsKey(lang)) {
                    HashMap<String, String> props = getProps(lang);
                    props.put(property, value);
                    this.languageInstallMetadata.put(lang, props);
                }
            }
            boolean updateInstalledLanguagesPref = property.equals(MAP_KEY_STEP) && (value.equals(Integer.toString(6)) || value.equals(Integer.toString(5)));
            boolean updateLanguageStatusPref = property.equals(MAP_KEY_STEP);
            saveMetadata(updateInstalledLanguagesPref, updateLanguageStatusPref);
        }

        public void setProps(String lang, HashMap<String, String> props) {
            synchronized (this.rwLock) {
                if (this.languageInstallMetadata.containsKey(lang)) {
                    this.languageInstallMetadata.put(lang, props);
                }
            }
            boolean updateInstalledLanguagesPref = props.get(MAP_KEY_STEP).equals(Integer.toString(6)) || props.get(MAP_KEY_STEP).equals(Integer.toString(5));
            saveMetadata(updateInstalledLanguagesPref, true);
        }

        public HashMap<String, HashMap<String, String>> getAllMetadata() {
            return (HashMap) this.languageInstallMetadata.clone();
        }

        public boolean isInstalling() {
            boolean installing = testLanguageInstallsInRange(1, 4);
            Logger.d("isInstalling() : " + installing);
            return installing;
        }

        public boolean hasMoreInstalls() {
            boolean moreInstalls = testLanguageInstallsInRange(0, 4);
            Logger.d("hasMoreInstalls() : " + moreInstalls);
            return moreInstalls;
        }

        public boolean hasMoreRemoves() {
            boolean moreRemoves = testLanguageInstallsInRange(9, 9);
            Logger.d("hasMoreRemoves() : " + moreRemoves);
            return moreRemoves;
        }

        private boolean testLanguageInstallsInRange(int start, int end) {
            boolean inRange = false;
            if (start > end) {
                int tmp = start;
                start = end;
                end = tmp;
            }
            for (Map.Entry<String, HashMap<String, String>> entry : this.languageInstallMetadata.entrySet()) {
                int step = Integer.parseInt(entry.getValue().get(MAP_KEY_STEP));
                if (step >= start && step <= end) {
                    inRange = true;
                }
            }
            return inRange;
        }

        public String getInstalledLanguageList() {
            return getLanguageList(Arrays.asList(5, 6), XMLResultsHandler.SEP_COMMA);
        }

        public String getDownloadingLanguagesList() {
            return getLanguageList(Arrays.asList(2), "||");
        }

        private String getLanguageList(List<Integer> steps, String rowSeparator) {
            StringBuilder list = new StringBuilder();
            String separator = ConnectManager.EMPTY;
            if (rowSeparator == null) {
                rowSeparator = XMLResultsHandler.SEP_COMMA;
            }
            List<String> matches = listFromSteps(steps);
            for (String lang : matches) {
                list.append(separator).append(lang);
                separator = rowSeparator;
            }
            return list.toString();
        }

        public List<String> listFromSteps(List<Integer> steps) {
            List<String> l = new ArrayList<>();
            synchronized (this.rwLock) {
                for (Map.Entry<String, HashMap<String, String>> entry : this.languageInstallMetadata.entrySet()) {
                    int step = Integer.parseInt(entry.getValue().get(MAP_KEY_STEP));
                    if (steps.contains(Integer.valueOf(step))) {
                        l.add(entry.getKey());
                    }
                }
            }
            return l;
        }

        public String getLanguagesStatusList() {
            StringBuffer downloadStatusBuffer = new StringBuffer();
            HashMap<String, HashMap<String, String>> metaData = getAllMetadata();
            synchronized (this.rwLock) {
                for (Map.Entry<String, HashMap<String, String>> entry : metaData.entrySet()) {
                    int step = Integer.parseInt(entry.getValue().get(MAP_KEY_STEP));
                    if (step == 0 || step == 1) {
                        downloadStatusBuffer.append(entry.getKey());
                        downloadStatusBuffer.append("|");
                        downloadStatusBuffer.append(SwypeConnect.LANGUAGE_STATUS_QUEUED);
                        downloadStatusBuffer.append("||");
                    } else if (step == 2) {
                        downloadStatusBuffer.append(entry.getKey());
                        downloadStatusBuffer.append("|");
                        downloadStatusBuffer.append(SwypeConnect.LANGUAGE_STATUS_DOWNLOADING);
                        downloadStatusBuffer.append("||");
                    } else if (step >= 3 && step <= 5) {
                        downloadStatusBuffer.append(entry.getKey());
                        downloadStatusBuffer.append("|");
                        downloadStatusBuffer.append(SwypeConnect.LANGUAGE_STATUS_INSTALLING);
                        downloadStatusBuffer.append("||");
                    } else if (step == 6) {
                        downloadStatusBuffer.append(entry.getKey());
                        downloadStatusBuffer.append("|");
                        downloadStatusBuffer.append(SwypeConnect.LANGUAGE_STATUS_INSTALLED);
                        downloadStatusBuffer.append("||");
                    } else if (step == 9) {
                        downloadStatusBuffer.append(entry.getKey());
                        downloadStatusBuffer.append("|");
                        downloadStatusBuffer.append(SwypeConnect.LANGUAGE_STATUS_REMOVED);
                        downloadStatusBuffer.append("||");
                    }
                }
            }
            return downloadStatusBuffer.toString();
        }

        public boolean isLanguagePackInstalled(String lang) {
            if (Integer.parseInt(getProp(lang, MAP_KEY_STEP)) != 6) {
                return false;
            }
            return true;
        }

        public void clear() {
            synchronized (this.rwLock) {
                this.languageInstallMetadata = new HashMap<>();
            }
            saveMetadata(true, true);
        }

        public void updateLanguagesPendingLicense() {
            synchronized (this.rwLock) {
                for (Map.Entry<String, HashMap<String, String>> entry : this.languageInstallMetadata.entrySet()) {
                    int step = Integer.parseInt(entry.getValue().get(MAP_KEY_STEP));
                    if (step == 5) {
                        HashMap<String, String> props = entry.getValue();
                        props.put(MAP_KEY_STEP, Integer.toString(6));
                        entry.setValue(props);
                    }
                }
            }
            saveMetadata(true, true);
        }
    }
}
