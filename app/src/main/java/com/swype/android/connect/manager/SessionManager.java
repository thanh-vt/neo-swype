package com.swype.android.connect.manager;

import android.app.PendingIntent;
import android.content.SharedPreferences;
import android.os.Bundle;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;

/* JADX INFO: loaded from: classes.dex */
public class SessionManager extends AbstractCommandManager {
    static final /* synthetic */ boolean $assertionsDisabled;
    public static final String COMMAND_FAMILY = "session";
    private static final String POLL = "POLL";
    protected static int POLLING_INTERVAL = 0;
    protected static final String POLL_RESPONSE_ARRAY = "tasks";
    private volatile String sessionId;

    static {
        $assertionsDisabled = !SessionManager.class.desiredAssertionStatus();
        POLLING_INTERVAL = 20;
    }

    public enum ValidCommands {
        create("create", new String[]{ConnectManager.SUCCESS, ConnectManager.VALIDATE_DEVICE}),
        validate("validate", new String[]{ConnectManager.SUCCESS, ConnectManager.FAILURE}),
        invalidate("invalidate", new String[]{ConnectManager.SUCCESS, ConnectManager.FAILURE}),
        poll("poll", new String[]{ConnectManager.SUCCESS, ConnectManager.FAILURE});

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

    public SessionManager(ConnectClient ctx) {
        super(ctx);
        this.version = 2;
        this.commandFamily = COMMAND_FAMILY;
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void start() {
        this.managerStartState = AbstractCommandManager.managerState.STARTING;
        POLLING_INTERVAL = this.client.getConfigurationIntValue("POLLING_FREQUENCY");
        loadPreferences();
        if (this.sessionId == null && !this.client.isAutomationSuppressed()) {
            createSession();
            return;
        }
        if (this.sessionId != null) {
            validateSession();
        } else if (this.client.isAutomationSuppressed()) {
            this.managerStartState = AbstractCommandManager.managerState.STARTED;
            this.client.managerStartComplete(SessionManager.class.toString());
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void destroy() {
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onResponse(Response response) {
        this.transactionId = response.transactionId;
        if (ValidCommands.create.toString().equals(response.command)) {
            processCreateSessionResponse(response);
        } else if (ValidCommands.validate.toString().equals(response.command)) {
            processValidateSessionResponse(response);
        } else if (ValidCommands.invalidate.toString().equals(response.command)) {
            processInvalidateSessionResponse(response);
        } else if (ValidCommands.poll.toString().equals(response.command)) {
            processPollResponse(response);
        }
        savePreferences();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void alarmNotification(String type, Bundle data) {
        if (type.equals(POLL)) {
            poll();
        }
    }

    public void createSession() {
        String deviceId = this.client.getSwypeDeviceId();
        if (deviceId != null) {
            Command command = createCommand(ValidCommands.create.toString());
            command.deviceId = deviceId;
            command.requireSession = false;
            command.requireDevice = true;
            command.allowDuplicateOfCommand = false;
            sendCommand(command);
            this.client.postMessage(10);
        }
    }

    public void validateSession() {
        if (!$assertionsDisabled && this.sessionId == null) {
            throw new AssertionError();
        }
        if (this.sessionId == null) {
            createSession();
            return;
        }
        HashMap<String, Object> parameters = new HashMap<>();
        parameters.put("sessionId", this.sessionId);
        Command command = createCommand(ValidCommands.validate.toString(), parameters);
        command.requireSession = true;
        command.requireDevice = true;
        sendCommand(command);
        this.client.postMessage(12);
    }

    public void invalidateSession() {
        if (!$assertionsDisabled && this.sessionId == null) {
            throw new AssertionError();
        }
        if (this.sessionId != null) {
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("sessionId", this.sessionId);
            Command command = createCommand(ValidCommands.invalidate.toString(), parameters);
            command.requireSession = true;
            command.requireDevice = true;
            sendCommand(command);
            this.client.postMessage(14);
        }
    }

    public void poll() {
        Logger.d("Session.Poll");
        Command command = createCommand(ValidCommands.poll.toString());
        command.allowDuplicateOfCommand = false;
        sendCommand(command);
        this.client.postMessage(24);
        determineNextPoll();
    }

    private void determineNextPoll() {
        long nextRun = convertSecondsToTimeStamp(POLLING_INTERVAL, getCurrentTime());
        PendingIntent intent = generateIntent(SessionManager.class, POLL);
        setAlarmAt(nextRun, intent, false);
        Logger.d("Next Poll: " + nextRun + " Interval: " + POLLING_INTERVAL);
    }

    private void processCreateSessionResponse(Response response) {
        this.client.postMessage(11);
        if (!preProcessResponse(ValidCommands.create, response.status, 38)) {
            if (response.status.equals(ConnectManager.SUCCESS)) {
                this.sessionId = response.sessionId;
                if (this.managerStartState.equals(AbstractCommandManager.managerState.STARTING)) {
                    this.managerStartState = AbstractCommandManager.managerState.STARTED;
                    poll();
                    this.client.managerStartComplete(SessionManager.class.toString());
                    return;
                }
                return;
            }
            if (response.status.equals(ConnectManager.VALIDATE_DEVICE)) {
            }
        }
    }

    private void processValidateSessionResponse(Response response) {
        this.client.postMessage(13);
        if (!preProcessResponse(ValidCommands.validate, response.status, 39)) {
            if (response.status.equals(ConnectManager.SUCCESS)) {
                this.client.setSessionState(ConnectClient.SessionState.VALID);
                if (this.managerStartState.equals(AbstractCommandManager.managerState.STARTING)) {
                    this.managerStartState = AbstractCommandManager.managerState.STARTED;
                    poll();
                    this.client.managerStartComplete(SessionManager.class.toString());
                    return;
                }
                return;
            }
            if (response.status.equals(ConnectManager.FAILURE)) {
                this.sessionId = null;
                createSession();
            }
        }
    }

    private void processInvalidateSessionResponse(Response response) {
        this.client.postMessage(15);
        if (!preProcessResponse(ValidCommands.invalidate, response.status, 40)) {
            if (response.status.equals(ConnectManager.SUCCESS)) {
                this.sessionId = null;
                this.client.setSessionState(ConnectClient.SessionState.INVALID);
            } else if (response.status.equals(ConnectManager.FAILURE)) {
                invalidateSession();
            }
        }
    }

    private void processPollResponse(Response response) {
        Logger.d("Received Message Response from Server");
        if (!preProcessResponse(ValidCommands.poll, response.status, 46)) {
            if (response.status.equals(ConnectManager.SUCCESS) && response.parameters.containsKey(POLL_RESPONSE_ARRAY) && (response.parameters.get(POLL_RESPONSE_ARRAY) instanceof JSONArray)) {
                try {
                    JSONArray tasks = (JSONArray) response.parameters.get(POLL_RESPONSE_ARRAY);
                    for (int i = 0; i < tasks.length(); i++) {
                        String taskString = tasks.getString(i);
                        if (ConnectClient.TASK_MESSAGE_AVAILABLE.equals(taskString) || ConnectClient.TASK_SEND_REPORTING.equals(taskString) || ConnectClient.TASK_UPDATE_LICENSE.equals(taskString) || ConnectClient.TASK_UPGRADE_AVAILABLE.equals(taskString)) {
                            this.client.performTask(taskString);
                        }
                    }
                } catch (JSONException e) {
                    Logger.e("Exception processing poll responses");
                }
            }
            this.client.postMessage(25);
        }
    }

    private void loadPreferences() {
        SharedPreferences prefs = this.client.getPrivatePreferences();
        this.sessionId = prefs.getString("SESSION_ID", null);
        this.transactionId = prefs.getString("SESSION_TRANSID", null);
    }

    private void savePreferences() {
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("SESSION_ID", this.sessionId);
        editor.putString("SESSION_TRANSID", this.transactionId);
        editor.commit();
    }

    public void systemInvalidateSession() {
        this.sessionId = null;
    }

    public String getSessionId() {
        if (this.sessionId == null) {
            loadPreferences();
        }
        return this.sessionId;
    }

    public void resetSession() {
        this.sessionId = null;
        this.transactionId = null;
        savePreferences();
    }
}
