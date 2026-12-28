package com.swype.android.connect.manager;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.ConnectNotification;
import com.swype.android.connect.util.Data;
import com.swype.android.connect.util.EncryptUtils;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import com.swype.android.inputmethod.R;
import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;

/* JADX INFO: loaded from: classes.dex */
public class MessageManager extends AbstractCommandManager {
    public static final String COMMAND_FAMILY = "messaging";
    public static final String INTENT_MESSAGE = "com.swype.android.connect.settings.MessagesActivity";
    private static final String INTENT_PRIVACY = "com.swype.android.connect.settings.ConnectPreferenceActivity";
    public static final String INTENT_UPGRADE = "com.swype.android.inputmethod.SwypeSettings";
    private static final long MESSAGE_EXPIRATION_SECONDS = 7776000;
    public static final String MESSAGE_MODE_NOTIFICATION = "NOTIFICATION";
    public static final String MESSAGE_MODE_SETTINGS = "SETTINGS";
    public static final String MESSAGE_MODE_TOAST = "TOAST";
    private static final String MESSAGE_TARGET_MESSAGE = "MESSAGE";
    private static final String MESSAGE_TARGET_NONE = "NONE";
    private static final String MESSAGE_TARGET_PRIVACY = "PRIVACY";
    private static final String MESSAGE_TARGET_UPGRADE = "UPGRADE";
    private static final String MESSAGE_TARGET_URL = "URL";
    private Message lastMessage;
    private ConnectNotification notification;
    private Map<String, Message> systemMessages;

    public static class Message implements Serializable {
        private static final long serialVersionUID = 1;
        public String body;
        public String language;
        public String messageId;
        public String[] modes;
        public String subject;
        public String target;
        public String time;
        public String url;

        public Message() {
        }

        public Message(String messageId, String subject, String body, String target, String[] modes, String time, String language, String url) {
            this.messageId = messageId;
            this.subject = subject;
            this.body = body;
            this.target = target;
            this.modes = modes;
            this.language = language;
            this.time = time;
            this.url = url;
        }
    }

    public enum ValidCommands {
        getNext("getNext", new String[]{ConnectManager.SUCCESS}),
        get("get", new String[]{ConnectManager.SUCCESS}),
        ack("ack", new String[]{ConnectManager.SUCCESS});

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

    public MessageManager(ConnectClient ctx) {
        super(ctx);
        this.version = 3;
        this.commandFamily = COMMAND_FAMILY;
        this.alarmUniqueId = 13486701;
        this.systemMessages = new LinkedHashMap();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void start() {
        this.managerStartState = AbstractCommandManager.managerState.STARTED;
        loadPreferences();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void destroy() {
        savePreferences();
        this.managerStartState = AbstractCommandManager.managerState.DISABLED;
    }

    public void getMessage(String msgID) {
        HashMap<String, Object> parameters = new HashMap<>();
        parameters.put(LanguageManager.COMMAND_FAMILY, this.client.getCurrentLocale());
        parameters.put("messageId", msgID);
        Command command = createCommand(ValidCommands.get.toString(), parameters);
        sendCommand(command);
        loadPreferences();
    }

    public void getNextMessage() {
        HashMap<String, Object> parameters = new HashMap<>();
        parameters.put(LanguageManager.COMMAND_FAMILY, this.client.getCurrentLocale());
        Command command = createCommand(ValidCommands.getNext.toString(), parameters);
        command.allowDuplicateOfCommand = false;
        sendCommand(command);
        loadPreferences();
    }

    public void ackMessage(String msgID) {
        if (msgID == null) {
            Logger.e("Attempting to acknowledge a null message");
            return;
        }
        HashMap<String, Object> parameters = new HashMap<>();
        parameters.put("messageId", msgID);
        Command command = createCommand(ValidCommands.ack.toString(), parameters);
        sendCommand(command);
        loadPreferences();
    }

    public void refreshMessages() {
        if (this.managerStartState.equals(AbstractCommandManager.managerState.STARTED)) {
            loadPreferences();
            for (String messageId : this.systemMessages.keySet()) {
                getMessage(messageId);
            }
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onResponse(Response response) {
        loadPreferences();
        if (response.command.equals(ValidCommands.get.toString())) {
            processMessageResponse(response);
            return;
        }
        if (response.command.equals(ValidCommands.getNext.toString())) {
            processNextMessageResponse(response);
        } else if (response.command.equals(ValidCommands.ack.toString())) {
            processAckMessageResponse(response);
        } else {
            Logger.d("unknown command sent to SystemManager");
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void alarmNotification(String type, Bundle data) {
    }

    private void processMessageResponse(Response response) {
        Message m;
        if (!preProcessGetMessageByIDResponse(ValidCommands.get, response.status, 45, (String) response.initialCommand.parameters.get("messageId"))) {
            if (response.status.equals(ConnectManager.SUCCESS)) {
                String subject = (String) response.parameters.get("subject");
                String body = (String) response.parameters.get("body");
                String target = (String) response.parameters.get("target");
                String messageId = (String) response.parameters.get("messageId");
                String language = (String) response.parameters.get(LanguageManager.COMMAND_FAMILY);
                String url = response.thirdPartyURL;
                String[] messageModes = null;
                Logger.d("    Message=[" + subject + "] messageId=[" + messageId + "]");
                try {
                    JSONArray modes = (JSONArray) response.parameters.get(XMLResultsHandler.ATTR_MODE);
                    if (modes != null) {
                        messageModes = new String[modes.length()];
                        for (int i = 0; i < modes.length(); i++) {
                            messageModes[i] = modes.getString(i);
                        }
                    }
                } catch (JSONException e) {
                    Logger.e(e.getMessage());
                }
                if (this.systemMessages.containsKey(messageId)) {
                    m = this.systemMessages.get(messageId);
                    m.subject = subject;
                    m.body = body;
                    m.target = target;
                    m.modes = messageModes;
                    m.language = language;
                    m.url = url;
                } else {
                    m = new Message(messageId, subject, body, target, messageModes, Long.toString(getCurrentTime()), language, url);
                }
                this.systemMessages.put(messageId, m);
                if (!this.client.isAutomationSuppressed()) {
                    this.client.sendMessageToHost(83, getMessagesAsBundle());
                }
            }
            savePreferences();
            broadcastReceivedMessage();
        }
    }

    public Bundle getMessagesAsBundle() {
        Bundle b = new Bundle();
        if (!this.systemMessages.isEmpty()) {
            for (String entry : this.systemMessages.keySet()) {
                b.putString(entry, this.systemMessages.get(entry).subject);
            }
        }
        return b;
    }

    private void processNextMessageResponse(Response response) {
        Logger.d("Received Message Response from Server");
        if (!preProcessResponse(ValidCommands.getNext, response.status, 44) && response.status.equals(ConnectManager.SUCCESS)) {
            String subject = (String) response.parameters.get("subject");
            String body = (String) response.parameters.get("body");
            String target = (String) response.parameters.get("target");
            String messageId = (String) response.parameters.get("messageId");
            String language = (String) response.parameters.get(LanguageManager.COMMAND_FAMILY);
            String url = response.thirdPartyURL;
            this.lastMessage = new Message(messageId, subject, body, target, null, Long.toString(getCurrentTime()), language, url);
            Logger.d("    Message=[" + subject + "] messageId=[" + messageId + "]url[" + url + "]");
            try {
                JSONArray modes = (JSONArray) response.parameters.get(XMLResultsHandler.ATTR_MODE);
                if (modes != null) {
                    this.lastMessage.modes = new String[modes.length()];
                    for (int i = 0; i < modes.length(); i++) {
                        this.lastMessage.modes[i] = modes.getString(i);
                    }
                } else {
                    this.lastMessage.modes = null;
                }
            } catch (JSONException e) {
                Logger.e(e.getMessage());
            }
            if (!this.client.isAutomationSuppressed() && this.lastMessage.messageId != null) {
                ackMessage(this.lastMessage.messageId);
            }
        }
    }

    private void processAckMessageResponse(Response response) {
        if (!preProcessResponse(ValidCommands.getNext, response.status, 44)) {
            if (response.status.equals(ConnectManager.SUCCESS) && this.lastMessage.modes != null) {
                for (int i = 0; i < this.lastMessage.modes.length; i++) {
                    String mode = this.lastMessage.modes[i];
                    if (mode.equals(MESSAGE_MODE_SETTINGS)) {
                        Message m = this.lastMessage;
                        this.systemMessages.put(this.lastMessage.messageId, m);
                    } else if (mode.equals(MESSAGE_MODE_TOAST)) {
                        this.client.sendMessageToHost(79, this.lastMessage.subject);
                    } else if (mode.equals(MESSAGE_MODE_NOTIFICATION)) {
                        Logger.d("processAckMessageResponse lastMessage.url" + this.lastMessage.url);
                        doNotify(this.lastMessage.subject, this.lastMessage.target, this.lastMessage.url);
                    }
                }
            }
            savePreferences();
            broadcastReceivedMessage();
        }
    }

    private void broadcastReceivedMessage() {
        Intent i = new Intent(ConnectClient.RECEIVED_MESSAGES_INTENT);
        this.client.sendBroadcast(i);
    }

    public void loadPreferences() {
        SharedPreferences prefs = this.client.getPrivatePreferences();
        this.systemMessages = loadSystemMessages(prefs);
    }

    public static LinkedHashMap<String, Message> loadSystemMessages(SharedPreferences prefs) {
        LinkedHashMap<String, Message> hash = (LinkedHashMap) Data.unserializeObject(EncryptUtils.decryptString(prefs.getString("MESSAGES_STORED", null)));
        if (hash == null) {
            hash = new LinkedHashMap<>();
        }
        Long expireTime = Long.valueOf(System.currentTimeMillis() - 7776000000L);
        boolean messageListUpdated = false;
        Iterator<Map.Entry<String, Message>> it = hash.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Message> entry = it.next();
            Message m = entry.getValue();
            Long messageTimestamp = Long.MIN_VALUE;
            try {
                Long messageTimestamp2 = new Long(m.time);
                messageTimestamp = messageTimestamp2;
            } catch (Exception e) {
                Logger.d("loadSystemMessages() -- invalid timestamp " + e.getMessage());
            }
            if (messageTimestamp.longValue() < expireTime.longValue()) {
                Logger.d("loadSystemMessages() -- removing message " + entry.getKey());
                it.remove();
                messageListUpdated = true;
            }
        }
        if (messageListUpdated) {
            saveSystemMessages(prefs, hash);
        }
        return hash;
    }

    private void savePreferences() {
        Logger.d("MessgeManager.savePreference()");
        if (this.systemMessages != null && !this.systemMessages.isEmpty()) {
            SharedPreferences prefs = this.client.getPrivatePreferences();
            saveSystemMessages(prefs, this.systemMessages);
        }
    }

    public static void saveSystemMessages(SharedPreferences prefs, Map<String, Message> messagesHash) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("MESSAGES_STORED", EncryptUtils.encryptString(Data.serializeObject(messagesHash)));
        editor.commit();
    }

    private boolean preProcessGetMessageByIDResponse(ValidCommands command, String responseStatus, int messageId, String getID) {
        boolean handled = false;
        if (!command.isExpectedResponse(responseStatus)) {
            handled = true;
            if (this.lastCommandRetryCount <= 3) {
                this.client.postMessageDelayed(messageId, calcMessageSendDelay());
                Logger.e("preProcessResponse() -- Response from server is not an expected response.  Command: " + command + " Response Status: " + responseStatus);
            }
        }
        return handled;
    }

    private void doNotify(String message, String target, String url) {
        int id = (int) (2147483647L & System.currentTimeMillis());
        String action = INTENT_MESSAGE;
        this.notification = new ConnectNotification(this.client, id);
        if (target != null) {
            if (target.equals(MESSAGE_TARGET_UPGRADE)) {
                action = "com.swype.android.inputmethod.SwypeSettings";
            } else if (target.equals(MESSAGE_TARGET_PRIVACY)) {
                action = "com.swype.android.connect.settings.ConnectPreferenceActivity";
            }
        }
        this.notification.setTitle(R.string.notification_default_title);
        this.notification.setText(message);
        this.notification.setFlagAutoCancel();
        if (target != null && target.equals("URL")) {
            Intent i = new Intent("android.intent.action.VIEW", Uri.parse(url));
            PendingIntent pendingIntent = PendingIntent.getActivity(this.client.getApplicationContext(), 0, i, 0);
            this.notification.setIntent(pendingIntent);
        } else {
            this.notification.createIntent(action);
        }
        this.notification.showAndCleanup();
    }
}
