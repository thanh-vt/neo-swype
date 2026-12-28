package com.swype.android.connect.manager;

import android.app.PendingIntent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.EncryptUtils;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class LicenseManager extends AbstractCommandManager {
    public static final String COMMAND_FAMILY = "license";
    public static final int LICENSE_STATE_INVALID = 2;
    public static final int LICENSE_STATE_UNKNOWN = 0;
    public static final int LICENSE_STATE_VALID = 1;
    public static final String LICENSE_STATUS_DISABLED = "LOCKED";
    protected final int FETCH_DELAY;
    protected final int RETRY_DELAY;
    private boolean isGettingLicense;
    protected long lastFetch;
    private long licenseCheckThreshold;
    private long licenseExpiration;
    private File licenseFile;
    private String licenseFileChecksum;
    private String licenseStatus;
    public static String REQUEST_LICENSE = "REQUEST_LICENSE";
    public static String LICENSE_RETRY = "LICENSE_RETRY";
    public static String LICENSE_FETCH = "LICENSE_FETCH";

    public enum ValidCommands {
        request("request", new String[]{ConnectManager.SUCCESS}),
        fetch("fetch", new String[0]),
        ack("ack", new String[]{ConnectManager.SUCCESS, ConnectManager.FAILURE});

        private List<String> expectedResponses;
        private String name;

        ValidCommands(String name) {
            this.name = name;
        }

        @Override // java.lang.Enum
        public String toString() {
            return this.name;
        }

        ValidCommands(String name, String[] allowedResponses) {
            this.name = name;
            this.expectedResponses = Arrays.asList(allowedResponses);
        }

        public boolean isExpectedResponse(String responseStatus) {
            return this.expectedResponses.contains(responseStatus);
        }
    }

    public LicenseManager(ConnectClient ctx) {
        super(ctx);
        this.FETCH_DELAY = 5;
        this.RETRY_DELAY = 15;
        this.lastFetch = -1L;
        this.licenseExpiration = Long.MIN_VALUE;
        this.licenseCheckThreshold = Long.MIN_VALUE;
        this.isGettingLicense = false;
        this.version = 1;
        this.commandFamily = COMMAND_FAMILY;
        this.alarmUniqueId = 43243413;
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void start() {
        this.managerStartState = AbstractCommandManager.managerState.STARTING;
        this.isGettingLicense = false;
        loadPreferences();
        if (this.licenseExpiration == Long.MIN_VALUE || this.licenseCheckThreshold == Long.MIN_VALUE) {
            this.client.sendMessageToHost(76);
            this.client.sendMessageToHost(75);
        } else {
            setAlarmForLicense();
        }
        this.managerStartState = AbstractCommandManager.managerState.STARTED;
        this.client.managerStartComplete(LicenseManager.class.toString());
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void destroy() {
        if (this.licenseFile != null) {
            this.licenseFile.delete();
        }
        this.licenseExpiration = Long.MIN_VALUE;
        this.licenseCheckThreshold = Long.MIN_VALUE;
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onResponse(Response response) {
        this.transactionId = response.transactionId;
        if (!response.status.equals(ConnectManager.DELAY_REQUEST)) {
            if (ValidCommands.request.toString().equals(response.command)) {
                processRequestLicenseResponse(response);
            } else if (ValidCommands.ack.toString().equals(response.command)) {
                processRequestLicenseAckResponse(response);
            } else if (ValidCommands.fetch.toString().equals(response.command)) {
                this.lastFetch = getCurrentTime();
                processLicenseFileFetchResponse(response);
            }
        }
        savePreferences();
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onFileResponse(Response response) {
        if (ValidCommands.fetch.toString().equals(response.command)) {
            this.lastFetch = getCurrentTime();
            processLicenseFileResponse(response);
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void alarmNotification(String type, Bundle data) {
        if (type.equals(REQUEST_LICENSE) || type.equals(LICENSE_RETRY)) {
            this.lastFetch = -1L;
            requestLicense(false);
        }
    }

    public synchronized void requestLicense(boolean immediate) {
        if (this.isGettingLicense) {
            Logger.d("We are in the process of getting a new license.  Let's not interfere.");
        } else {
            if (immediate) {
                this.lastFetch = -1L;
            }
            if (this.licenseFile != null) {
                this.licenseFile.delete();
            }
            if (!this.client.isAutomationSuppressed() && this.lastFetch != -1 && getCurrentTime() < convertMinutesToTimeStamp(15, this.lastFetch)) {
                PendingIntent intent = generateIntent(LicenseManager.class, LICENSE_RETRY);
                setAlarmInMinutes(15, intent, true);
            } else {
                this.isGettingLicense = true;
                this.lastFetch = -1L;
                this.licenseFileChecksum = ConnectManager.EMPTY;
                this.licenseExpiration = Long.MIN_VALUE;
                this.licenseCheckThreshold = Long.MIN_VALUE;
                this.licenseFile = null;
                Command command = createCommand(ValidCommands.request);
                sendCommand(command);
                this.client.postMessage(16);
            }
        }
    }

    private void processRequestLicenseResponse(Response response) {
        if (preProcessResponse(ValidCommands.request, response.status, 41)) {
            this.isGettingLicense = false;
            return;
        }
        if (response.status.equals(ConnectManager.SUCCESS)) {
            this.client.postMessage(17);
            this.transactionId = response.transactionId;
            if (!this.client.isAutomationSuppressed()) {
                fetchLicense();
            }
            this.licenseCheckThreshold = Long.MIN_VALUE;
            this.licenseExpiration = Long.MIN_VALUE;
        }
    }

    public void fetchLicense() {
        if (this.transactionId == null) {
            Logger.e("SwypeConnect", "fetchLicense() Missing transactionId!!!");
            this.lastFetch = -1L;
            this.isGettingLicense = false;
            requestLicense(false);
            return;
        }
        Command command = createCommand(ValidCommands.fetch);
        sendCommand(command);
        this.client.postMessage(18);
    }

    private void processLicenseFileFetchResponse(Response response) {
        preProcessResponse(ValidCommands.fetch, response.status, 41);
    }

    private void processLicenseFileResponse(Response response) {
        this.licenseFile = response.file;
        this.licenseFileChecksum = EncryptUtils.md5(EncryptUtils.getBytesOfFile(this.licenseFile.getAbsolutePath()));
        this.client.postMessage(19);
        this.client.sendMessageToHost(77, response.file.getAbsolutePath());
    }

    public void ackLicenseFile() {
        if (this.transactionId == null || this.licenseFileChecksum == null) {
            Logger.e("SwypeConnect", "ackLicenseFile() Missing transactionId or licenseFileChecksum!!!");
            this.isGettingLicense = false;
            requestLicense(false);
        } else {
            Command command = createCommand(ValidCommands.ack);
            sendCommand(command);
            this.client.postMessage(20);
        }
    }

    protected void processRequestLicenseAckResponse(Response response) {
        this.isGettingLicense = false;
        if (!preProcessResponse(ValidCommands.ack, response.status, 41)) {
            if (response.status.equals(ConnectManager.SUCCESS)) {
                setAlarmForLicense();
                this.client.postMessage(21);
                this.client.sendMessageToHost(78);
                this.client.sendMessageToHost(76);
                this.client.sendMessageToHost(75);
                return;
            }
            if (this.licenseFile != null) {
                this.licenseFile.delete();
            }
            if (response.status.equals(ConnectManager.FAILURE)) {
                this.lastFetch = -1L;
                requestLicense(false);
            }
        }
    }

    private void loadPreferences() {
        SharedPreferences prefs = this.client.getPrivatePreferences();
        this.transactionId = prefs.getString("LICENSE_TRANSID", null);
        this.licenseExpiration = prefs.getLong("LICENSE_LICENSE_EXPIRATION", Long.MIN_VALUE);
        this.licenseCheckThreshold = prefs.getLong("LICENSE_CHECK_THRESHOLD", Long.MIN_VALUE);
        this.licenseStatus = prefs.getString("LICENSE_STATUS", null);
    }

    private void savePreferences() {
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("LICENSE_TRANSID", this.transactionId);
        editor.putLong("LICENSE_CHECK_THRESHOLD", this.licenseCheckThreshold);
        editor.putLong("LICENSE_LICENSE_EXPIRATION", this.licenseExpiration);
        editor.putString("LICENSE_STATUS", this.licenseStatus);
        editor.commit();
    }

    public static int isLicenseValid(SharedPreferences prefs) {
        long exp = prefs.getLong("LICENSE_LICENSE_EXPIRATION", Long.MIN_VALUE);
        Log.d("SwypeConnect", "isLicenseValid exp=" + exp);
        if (exp == Long.MIN_VALUE) {
            return 0;
        }
        if (exp > getCurrentTime()) {
            return 1;
        }
        return 2;
    }

    private Command createCommand(ValidCommands whichCommand) {
        HashMap<String, Object> parameters = new HashMap<>();
        switch (whichCommand) {
            case request:
                parameters.put("licenseExpiration", Long.valueOf(this.licenseExpiration));
                Command command = createCommand(ValidCommands.request.toString(), parameters);
                command.allowDuplicateOfCommand = false;
                return command;
            case fetch:
                Command command2 = createCommand(ValidCommands.fetch.toString(), parameters);
                command2.allowDuplicateOfCommand = false;
                command2.transactionId = this.transactionId;
                return command2;
            case ack:
                parameters.put("checksum", this.licenseFileChecksum);
                Command command3 = createCommand(ValidCommands.ack.toString(), parameters);
                command3.allowDuplicateOfCommand = false;
                command3.transactionId = this.transactionId;
                return command3;
            default:
                return createCommand(ValidCommands.request);
        }
    }

    private boolean isLicenseExpirationThresholdReached() {
        if (this.licenseExpiration == 0 || this.licenseCheckThreshold == 0) {
            return true;
        }
        if (this.licenseExpiration == Long.MIN_VALUE || this.licenseCheckThreshold == Long.MIN_VALUE || getCurrentTime() <= this.licenseExpiration - this.licenseCheckThreshold) {
            return false;
        }
        return true;
    }

    public void setLicenseExpiration(String expiration) {
        try {
            this.licenseExpiration = convertSecondsToMillis(Long.valueOf(expiration).longValue());
        } catch (NumberFormatException e) {
            this.licenseExpiration = Long.MIN_VALUE;
        }
        savePreferences();
        setAlarmForLicense();
    }

    public void setLicenseCheckThreshold(String threshold) {
        try {
            this.licenseCheckThreshold = convertSecondsToMillis(Long.valueOf(threshold).longValue());
        } catch (NumberFormatException e) {
            this.licenseCheckThreshold = Long.MIN_VALUE;
        }
        savePreferences();
        setAlarmForLicense();
    }

    public void setLicenseStatus(String status) {
        this.licenseStatus = status;
        savePreferences();
    }

    public void ackLicenseFileChecksum(String checksum) {
        this.licenseFileChecksum = checksum;
    }

    private void setAlarmForLicense() {
        if (this.licenseExpiration != Long.MIN_VALUE && this.licenseCheckThreshold != Long.MIN_VALUE && !this.client.isAutomationSuppressed()) {
            if (isLicenseExpirationThresholdReached()) {
                requestLicense(false);
                return;
            }
            long triggerTime = this.licenseExpiration - this.licenseCheckThreshold;
            PendingIntent intent = generateIntent(LicenseManager.class, REQUEST_LICENSE);
            setAlarmAt(triggerTime, intent, true);
        }
    }
}
