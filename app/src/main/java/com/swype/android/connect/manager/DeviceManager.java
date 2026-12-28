package com.swype.android.connect.manager;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.util.BuildProperties;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.EncryptUtils;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class DeviceManager extends AbstractCommandManager {
    public static final String COMMAND_FAMILY = "device";
    public static final String DEVICE_PREFERENCE = "DEVICE_ID";
    private static final String DEVICE_PROPERTIES_KEY_PREFIX = "DEVICE_PROPERTIES_";
    private static final String DEVICE_TEMP_PREFERENCE = "DEVICE_ACK_ID";
    private static final String DEVICE_TRANSACTION_PREFERENCE = "DEVICE_TRANSID";
    public static final String DEVICE_TRIAL_PREFERENCE = "DEVICE_LENGTH";
    public static final String SWYPER_ID_PREFERENCE = "SWYPER_ID";
    public static final String SWYPER_TEMP_PREFERENCE = "TEMP_SWYPER_ID";
    public static final String TIMER_DEFAULT_DELAY_PREFERENCE = "DEFAULT_DELAY";
    public static final String TIMER_POLLING_FREQUENCY_PREFERENCE = "POLLING_FREQUENCY";
    public static final String TIMER_REPORTING_FREQUENCY_PREFERENCE = "REPORTING_FREQUENCY";
    private volatile String deviceId;
    private HashMap<String, String> deviceProperties;
    private volatile String preAckDeviceId;
    private volatile String preAckSwyperId;
    private volatile String swyperId;

    public enum ValidCommands {
        register("register", new String[]{ConnectManager.SUCCESS, ConnectManager.INVALID_DEVICE, ConnectManager.INVALID_ARGUMENT}),
        validate("validate", new String[]{ConnectManager.SUCCESS, ConnectManager.INVALID_DEVICE}),
        ack("ack", new String[]{ConnectManager.SUCCESS, ConnectManager.FAILURE, ConnectManager.INVALID_TRANSACTION, ConnectManager.INVALID_ARGUMENT}),
        update("update", new String[]{ConnectManager.SUCCESS, ConnectManager.INVALID_DEVICE, ConnectManager.FAILURE}),
        timers("timers", new String[]{ConnectManager.SUCCESS}),
        getSwyperId("getSwyperId", new String[]{ConnectManager.SUCCESS});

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

    public DeviceManager(ConnectClient ctx) {
        super(ctx);
        this.version = 3;
        this.commandFamily = COMMAND_FAMILY;
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void start() {
        this.managerStartState = AbstractCommandManager.managerState.STARTING;
        loadPreferences();
        if (this.client.isAutomationSuppressed()) {
            this.managerStartState = AbstractCommandManager.managerState.STARTED;
            this.client.managerStartComplete(DeviceManager.class.toString());
            if (this.deviceId == null) {
                this.deviceProperties = this.client.getDeviceProperties();
                return;
            }
            return;
        }
        if (this.preAckDeviceId != null && this.transactionId != null) {
            if (this.deviceId == null) {
                registerDeviceAck();
                return;
            } else {
                Logger.e("DeviceManager- deviceId state mismatch");
                registerDevice();
                return;
            }
        }
        if (this.deviceId == null) {
            this.deviceProperties = this.client.getDeviceProperties();
            registerDevice();
            return;
        }
        updateDeviceRegistration();
        if (this.deviceId != null && this.swyperId == null) {
            requestSwyperId();
        }
        this.managerStartState = AbstractCommandManager.managerState.STARTED;
        this.client.managerStartComplete(DeviceManager.class.toString());
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void postStart() {
        requestTimers();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void destroy() {
        this.deviceId = null;
        this.deviceProperties = null;
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onResponse(Response response) {
        if (ValidCommands.register.toString().equals(response.command)) {
            processRegisterDeviceResponse(response);
            return;
        }
        if (ValidCommands.ack.toString().equals(response.command)) {
            processRegisterDeviceAckResponse(response);
            return;
        }
        if (ValidCommands.update.toString().equals(response.command)) {
            processUpdateDeviceRegistrationResponse(response);
            return;
        }
        if (ValidCommands.validate.toString().equals(response.command)) {
            processValidateDeviceRegistrationResponse(response);
            return;
        }
        if (ValidCommands.timers.toString().equals(response.command)) {
            processRequestTimersResponse(response);
        } else if (ValidCommands.getSwyperId.toString().equals(response.command)) {
            processRequestSwyperIdResponse(response);
        } else if (response.parameters.containsKey("propertiesToValidate")) {
            processDeviceValidateRequest(response);
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void alarmNotification(String type, Bundle data) {
    }

    public void loadPreferences() {
        this.deviceId = this.client.getEncryptedPreference(DEVICE_PREFERENCE, null);
        this.transactionId = this.client.getEncryptedPreference(DEVICE_TRANSACTION_PREFERENCE, null);
        this.preAckDeviceId = this.client.getEncryptedPreference(DEVICE_TEMP_PREFERENCE, null);
        this.swyperId = this.client.getEncryptedPreference(SWYPER_ID_PREFERENCE, null);
        this.preAckSwyperId = this.client.getEncryptedPreference(SWYPER_TEMP_PREFERENCE, null);
        if (this.deviceId != null) {
            this.client.setDeviceIdState(ConnectClient.DeviceState.VALID);
        }
        this.deviceProperties = this.client.getDeviceProperties();
    }

    private void savePreferences() {
        if (this.preAckDeviceId != null) {
            this.client.saveEncryptedPreference(DEVICE_TEMP_PREFERENCE, this.preAckDeviceId);
        } else {
            removePreference(DEVICE_TEMP_PREFERENCE);
        }
        if (this.transactionId != null) {
            this.client.saveEncryptedPreference(DEVICE_TRANSACTION_PREFERENCE, this.transactionId);
        } else {
            removePreference(DEVICE_TRANSACTION_PREFERENCE);
        }
        if (this.preAckSwyperId != null) {
            this.client.saveEncryptedPreference(SWYPER_TEMP_PREFERENCE, this.preAckSwyperId);
        } else {
            removePreference(SWYPER_TEMP_PREFERENCE);
        }
        if (this.swyperId != null) {
            this.client.saveEncryptedPreference(SWYPER_ID_PREFERENCE, this.swyperId);
            this.deviceProperties.put(SWYPER_ID_PREFERENCE, this.swyperId);
        } else {
            removePreference(SWYPER_ID_PREFERENCE);
        }
        if (this.deviceId != null) {
            this.client.saveEncryptedPreference(DEVICE_PREFERENCE, this.deviceId);
            this.deviceProperties.put(DEVICE_PREFERENCE, this.deviceId);
        }
        HashMap<String, String> tempDeviceProperties = (HashMap) this.deviceProperties.clone();
        tempDeviceProperties.put(DEVICE_PREFERENCE, EncryptUtils.encryptString(this.deviceId));
        saveSerializedProperties(this.client, tempDeviceProperties);
    }

    public void registerDevice() {
        Command command = createCommand(ValidCommands.register);
        sendCommand(command);
        this.client.setDeviceIdState(ConnectClient.DeviceState.PROCESSING);
        this.client.postMessage(2);
    }

    private void processRegisterDeviceResponse(Response response) {
        if (!preProcessResponse(ValidCommands.register, response.status, 34)) {
            this.client.postMessage(3);
            if (response.status.equals(ConnectManager.SUCCESS)) {
                this.preAckDeviceId = response.deviceId;
                this.deviceId = null;
                this.transactionId = response.transactionId;
                this.preAckSwyperId = (String) response.parameters.get("swyperId");
                this.swyperId = null;
                this.client.setDeviceIdState(ConnectClient.DeviceState.PROCESSING);
                savePreferences();
                if (!this.client.isAutomationSuppressed()) {
                    registerDeviceAck();
                    return;
                }
                return;
            }
            if (response.status.equals(ConnectManager.INVALID_DEVICE) || response.status.equals(ConnectManager.INVALID_ARGUMENT)) {
                this.preAckDeviceId = null;
                this.deviceId = null;
                this.transactionId = null;
                this.preAckSwyperId = null;
                this.swyperId = null;
                removePreferences(new String[]{DEVICE_TEMP_PREFERENCE, DEVICE_PREFERENCE, SWYPER_ID_PREFERENCE, SWYPER_TEMP_PREFERENCE, DEVICE_TRANSACTION_PREFERENCE});
                this.client.setDeviceIdState(ConnectClient.DeviceState.INVALID);
                if (this.lastCommandRetryCount < 3) {
                    this.client.postMessageDelayed(34, calcMessageSendDelay());
                }
            }
        }
    }

    public void registerDeviceAck() {
        if (this.preAckDeviceId != null && this.transactionId != null) {
            Command command = createCommand(ValidCommands.ack);
            sendCommand(command);
            this.client.postMessage(8);
            return;
        }
        removePreferences(new String[]{DEVICE_TEMP_PREFERENCE, DEVICE_PREFERENCE, SWYPER_ID_PREFERENCE, SWYPER_TEMP_PREFERENCE, DEVICE_TRANSACTION_PREFERENCE});
        this.preAckDeviceId = null;
        this.deviceId = null;
        this.preAckSwyperId = null;
        this.swyperId = null;
        this.transactionId = null;
        this.client.setDeviceIdState(ConnectClient.DeviceState.INVALID);
        registerDevice();
    }

    private void processRegisterDeviceAckResponse(Response response) {
        if (!preProcessResponse(ValidCommands.ack, response.status, 35)) {
            if (response.status.equals(ConnectManager.INVALID_TRANSACTION) || response.status.equals(ConnectManager.FAILURE) || response.status.equals(ConnectManager.INVALID_ARGUMENT)) {
                this.deviceId = null;
                this.preAckDeviceId = null;
                this.preAckSwyperId = null;
                this.swyperId = null;
                this.transactionId = null;
                removePreferences(new String[]{DEVICE_TEMP_PREFERENCE, DEVICE_PREFERENCE, SWYPER_ID_PREFERENCE, SWYPER_TEMP_PREFERENCE, DEVICE_TRANSACTION_PREFERENCE});
                this.client.setDeviceIdState(ConnectClient.DeviceState.INVALID);
                this.client.postMessage(34);
                return;
            }
            if (response.status.equals(ConnectManager.SUCCESS)) {
                this.deviceId = this.preAckDeviceId;
                this.preAckDeviceId = null;
                this.swyperId = this.preAckSwyperId;
                Logger.d("processRegisterDeviceAckResponse() swyperId:" + this.swyperId);
                this.preAckSwyperId = null;
                this.transactionId = null;
                savePreferences();
                this.client.backupNow();
                this.client.postMessage(9);
                this.managerStartState = AbstractCommandManager.managerState.STARTED;
                this.client.managerStartComplete(DeviceManager.class.toString());
            }
        }
    }

    public void updateDeviceRegistration() {
        Command command = createCommand(ValidCommands.update);
        boolean possibleUpgrade = false;
        HashMap<String, String> oldProps = retrieveSerializedProperties(this.client);
        String[] changedProps = this.client.compareDeviceProperties(oldProps, null, false);
        HashMap<String, String> props = this.client.getDeviceProperties();
        HashMap<String, String> updatedProps = new LinkedHashMap<>();
        if (changedProps != null && changedProps.length != 0) {
            for (int i = 0; i < changedProps.length; i++) {
                String key = changedProps[i];
                String value = props.get(changedProps[i]);
                if (props.containsKey(key) && value != null && !value.equals(ConnectManager.EMPTY)) {
                    updatedProps.put(key, value);
                    if (key.equals(BuildProperties.SWYPE_VERSION) || key.equals("SWIB")) {
                        possibleUpgrade = true;
                    }
                }
            }
            if (updatedProps.size() > 0) {
                if (possibleUpgrade) {
                    this.client.notifyPossibleUpgrade();
                }
                command.parameters.put("deviceProperties", updatedProps);
                sendCommand(command);
                this.client.postMessage(4);
            }
        }
    }

    private void processUpdateDeviceRegistrationResponse(Response response) {
        if (!preProcessResponse(ValidCommands.update, response.status, 36)) {
            this.client.postMessage(5);
            savePreferences();
            if (response.status.equals(ConnectManager.SUCCESS)) {
                this.client.backupNow();
                return;
            }
            if (response.status.equals(ConnectManager.FAILURE)) {
                if (ValidCommands.update.toString().equals(this.lastCommand) && this.lastCommandRetryCount <= 3) {
                    this.client.postMessageDelayed(36, calcMessageSendDelay());
                    return;
                }
                return;
            }
            if (response.status.equals(ConnectManager.INVALID_DEVICE)) {
                registerDevice();
            }
        }
    }

    private void processDeviceValidateRequest(Response response) {
        if (response.parameters.containsKey("propertiesToValidate")) {
        }
    }

    public void validateDeviceData() {
        Command command = createCommand(ValidCommands.validate);
        sendCommand(command);
        this.client.postMessage(6);
    }

    private void processValidateDeviceRegistrationResponse(Response response) {
        if (!preProcessResponse(ValidCommands.validate, response.status, 37) && !response.status.equals(ConnectManager.SUCCESS) && response.status.equals(ConnectManager.INVALID_DEVICE)) {
            if (ValidCommands.validate.toString().equals(this.lastCommand) && this.lastCommandRetryCount <= 3) {
                this.client.postMessageDelayed(37, calcMessageSendDelay());
            }
            this.deviceId = null;
            this.client.systemInvalidate();
        }
    }

    public void requestTimers() {
        Logger.d("requestTimers()");
        Command command = createCommand(ValidCommands.timers);
        sendCommand(command);
    }

    private void processRequestTimersResponse(Response response) {
        Logger.d("processRequestTimersResponse()");
        if (response.status.equals(ConnectManager.SUCCESS)) {
            boolean updateConfig = false;
            HashMap<String, Object> params = response.parameters;
            if (params.containsKey("defaultDelay")) {
                try {
                    Integer i = Integer.valueOf(Integer.parseInt(params.get("defaultDelay").toString()));
                    Logger.d("defaultDelay: " + i);
                    this.client.saveEncryptedPreference("DEFAULT_DELAY", i.toString());
                    updateConfig = true;
                } catch (NumberFormatException e) {
                }
            }
            if (params.containsKey("pollingFrequency")) {
                try {
                    Integer i2 = Integer.valueOf(Integer.parseInt(params.get("pollingFrequency").toString()));
                    Logger.d("pollingFrequency: " + i2);
                    this.client.saveEncryptedPreference("POLLING_FREQUENCY", i2.toString());
                    updateConfig = true;
                } catch (NumberFormatException e2) {
                }
            }
            if (params.containsKey("reportingFrequency")) {
                try {
                    Integer i3 = Integer.valueOf(Integer.parseInt(params.get("reportingFrequency").toString()));
                    Logger.d("reportingFrequency: " + i3);
                    this.client.saveEncryptedPreference("REPORTING_FREQUENCY", i3.toString());
                    updateConfig = true;
                } catch (NumberFormatException e3) {
                }
            }
            if (updateConfig) {
                this.client.overrideTimerValues();
            }
        }
    }

    public void requestSwyperId() {
        Logger.d("requestSwyperId()");
        Command command = createCommand(ValidCommands.getSwyperId);
        sendCommand(command);
    }

    private void processRequestSwyperIdResponse(Response response) {
        if (response.status.equals(ConnectManager.SUCCESS)) {
            this.swyperId = (String) response.parameters.get("swyperId");
            savePreferences();
        }
    }

    public String getDeviceId() {
        if (this.deviceId == null) {
            loadPreferences();
        }
        return this.deviceId;
    }

    public static void saveSerializedProperties(ConnectClient client, HashMap<String, String> properties) {
        SharedPreferences prefs = client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        for (String prop : properties.keySet()) {
            editor.putString(DEVICE_PROPERTIES_KEY_PREFIX + prop, properties.get(prop));
        }
        editor.commit();
    }

    public static HashMap<String, String> retrieveSerializedProperties(ConnectClient client) {
        HashMap<String, String> deviceProps = new HashMap<>();
        SharedPreferences prefs = client.getPrivatePreferences();
        Map<String, ?> prefsMap = prefs.getAll();
        for (String prop : prefsMap.keySet()) {
            if (prop.startsWith(DEVICE_PROPERTIES_KEY_PREFIX)) {
                if (DEVICE_PREFERENCE.equals(prop.substring(DEVICE_PROPERTIES_KEY_PREFIX.length()))) {
                    deviceProps.put(prop.substring(DEVICE_PROPERTIES_KEY_PREFIX.length()), EncryptUtils.decryptString(prefs.getString(prop, null)));
                } else {
                    deviceProps.put(prop.substring(DEVICE_PROPERTIES_KEY_PREFIX.length()), prefs.getString(prop, null));
                }
            }
        }
        return deviceProps;
    }

    private Command createCommand(ValidCommands whichCommand) {
        HashMap<String, Object> parameters = new HashMap<>();
        switch (whichCommand) {
            case register:
                parameters.put("deviceType", "Android");
                parameters.put("deviceProperties", this.deviceProperties);
                Command command = createCommand(ValidCommands.register.toString(), parameters);
                command.requireSession = false;
                command.requireDevice = false;
                command.needDevice = false;
                return command;
            case ack:
                parameters.put("deviceId", this.preAckDeviceId);
                Command command2 = createCommand(ValidCommands.ack.toString(), parameters);
                command2.transactionId = this.transactionId;
                command2.requireSession = false;
                command2.needDevice = false;
                command2.requireDevice = false;
                return command2;
            case validate:
                parameters.put("deviceProperties", this.deviceProperties);
                Command command3 = createCommand(ValidCommands.validate.toString(), parameters);
                command3.requireSession = false;
                command3.transactionId = this.transactionId;
                return command3;
            case timers:
                Command command4 = createCommand(ValidCommands.timers.toString(), parameters);
                command4.requireSession = true;
                command4.requireDevice = true;
                return command4;
            case getSwyperId:
                Command command5 = createCommand(ValidCommands.getSwyperId.toString(), parameters);
                command5.requireSession = false;
                command5.requireDevice = true;
                return command5;
            default:
                parameters.put("deviceId", this.deviceId);
                parameters.put("deviceProperties", this.deviceProperties);
                Command command6 = createCommand(ValidCommands.update.toString(), parameters);
                command6.requireSession = false;
                return command6;
        }
    }

    public static String getSavedSwyperId(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences("ConnectPrefs", 4);
        String swyperId = EncryptUtils.decryptString(prefs.getString(SWYPER_ID_PREFERENCE, null));
        return swyperId;
    }

    public static String getSavedProperty(Context ctx, String property) {
        SharedPreferences prefs = ctx.getSharedPreferences("ConnectPrefs", 4);
        String value = EncryptUtils.decryptString(prefs.getString(property, null));
        return value;
    }
}
