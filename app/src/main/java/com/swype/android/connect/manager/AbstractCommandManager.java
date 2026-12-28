package com.swype.android.connect.manager;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import java.lang.reflect.Method;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbstractCommandManager {
    public static final int antispamDelay = 5;
    public static final int maxRetriesBeforeFailure = 3;
    protected ConnectClient client;
    protected String commandFamily;
    protected String lastCommand;
    protected int lastCommandRetryCount;
    protected Long lastCommandTimestamp;
    protected String transactionId;
    protected int version;
    protected managerState managerStartState = managerState.DISABLED;
    protected int alarmUniqueId = 0;

    public enum ValidCommands {
    }

    public enum managerState {
        DISABLED,
        STARTING,
        STARTED
    }

    public abstract void alarmNotification(String str, Bundle bundle);

    public abstract void destroy();

    public abstract void onResponse(Response response);

    public abstract void start();

    public void postStart() {
    }

    protected void sendCommand(Command command) {
        Logger.d(getClass().getName() + ".sendCommand() - " + command.commandFamily + "/" + command.version + "/" + command.command);
        if (!this.managerStartState.equals(managerState.DISABLED)) {
            setLastCommand(command.command);
            this.client.sendCommand(command);
        } else {
            Logger.e("sendCommand() attempting to send command when " + getClass().getName() + " has not completed starting. Attempted command:" + command.commandFamily + "/" + command.version + "/" + command.command);
        }
    }

    protected Command createCommand(String action, HashMap<String, Object> parameters) {
        if (parameters == null) {
            return createCommand(action);
        }
        Command command = new Command();
        command.commandFamily = this.commandFamily;
        command.version = this.version;
        command.command = action;
        command.parameters = parameters;
        command.callbackManager = this;
        return command;
    }

    protected Command createCommand(String action) {
        HashMap<String, Object> parameters = new HashMap<>();
        return createCommand(action, parameters);
    }

    public void onFileResponse(Response response) {
    }

    public void onIOExceptionResponse(Command command) {
    }

    public void onDownloadStatusResponse(Command command, int downloaded, int total) {
    }

    public AbstractCommandManager(ConnectClient ctx) {
        this.client = ctx;
    }

    protected void setAlarmAt(long triggerAtTime, PendingIntent operation, boolean wakeup) {
        Context ctx = this.client.getApplicationContext();
        AlarmManager alarm = (AlarmManager) ctx.getSystemService("alarm");
        if (wakeup) {
            alarm.set(0, triggerAtTime, operation);
        } else {
            alarm.set(1, triggerAtTime, operation);
        }
    }

    protected void setAlarmInDays(int days, PendingIntent operation, boolean wakeup) {
        setAlarmInHours(days * 24, operation, wakeup);
    }

    protected void setAlarmInHours(int hours, PendingIntent operation, boolean wakeup) {
        setAlarmInMinutes(hours * 60, operation, wakeup);
    }

    protected void setAlarmInMinutes(int minutes, PendingIntent operation, boolean wakeup) {
        setAlarmInSeconds(minutes * 60, operation, wakeup);
    }

    protected void setAlarmInSeconds(int seconds, PendingIntent operation, boolean wakeup) {
        long tiggerAtTime = convertSecondsToTimeStamp(seconds);
        Logger.d("setAlarmInSeconds() Current: [" + getCurrentTime() + "] At: [" + tiggerAtTime + "] Milli: [" + System.currentTimeMillis() + "]");
        setAlarmAt(tiggerAtTime, operation, wakeup);
    }

    protected PendingIntent generateIntent(Class<?> launcherClass, String identifier) {
        Intent intent = new Intent();
        intent.setClass(this.client.getApplicationContext(), ConnectClient.class);
        intent.putExtra(ConnectClient.ALARM_CLASS, launcherClass.toString());
        intent.putExtra(ConnectClient.ALARM_TYPE, identifier);
        PendingIntent pendingIntent = PendingIntent.getService(this.client.getApplicationContext(), this.alarmUniqueId, intent, 1073741824);
        return pendingIntent;
    }

    protected void removeLongTermTimer(PendingIntent operation) {
        Context ctx = this.client.getApplicationContext();
        AlarmManager alarm = (AlarmManager) ctx.getSystemService("alarm");
        alarm.cancel(operation);
    }

    protected void removePreference(String preference) {
        SharedPreferences.Editor editor = this.client.getPrivatePreferences().edit();
        editor.remove(preference);
        editor.commit();
    }

    protected void removePreferences(String[] preferences) {
        SharedPreferences.Editor editor = this.client.getPrivatePreferences().edit();
        for (String preference : preferences) {
            editor.remove(preference);
        }
        editor.commit();
    }

    protected void setLastCommand(String command) {
        if (command.equals(this.lastCommand)) {
            this.lastCommandRetryCount++;
        } else {
            this.lastCommandRetryCount = 0;
        }
        this.lastCommand = command;
        this.lastCommandTimestamp = Long.valueOf(getCurrentTime());
    }

    public static long getCurrentTime() {
        long time = System.currentTimeMillis();
        return time;
    }

    public static long convertMillisToTimeStamp(long millis) {
        return convertMillisToTimeStamp(millis, getCurrentTime());
    }

    public static long convertMillisToTimeStamp(long millis, long timeStampMillis) {
        return timeStampMillis + millis;
    }

    public static long convertSecondsToTimeStamp(long seconds) {
        return convertMillisToTimeStamp(convertSecondsToMillis(seconds));
    }

    public static long convertSecondsToTimeStamp(long seconds, long timeStampMillis) {
        return convertMillisToTimeStamp(convertSecondsToMillis(seconds), timeStampMillis);
    }

    public static long convertMinutesToTimeStamp(int minutes) {
        return convertSecondsToTimeStamp(60 * ((long) minutes));
    }

    public static long convertMinutesToTimeStamp(int minutes, long timeStampMillis) {
        return convertSecondsToTimeStamp(60 * ((long) minutes), timeStampMillis);
    }

    public static long convertHoursToTimeStamp(int hours) {
        return convertMinutesToTimeStamp(hours * 60);
    }

    public static long convertHoursToTimeStamp(int hours, long timeStampMillis) {
        return convertMinutesToTimeStamp(hours * 60, timeStampMillis);
    }

    public static long convertDaysToTimeStamp(int days) {
        return convertHoursToTimeStamp(days * 24);
    }

    public static long convertDaysToTimeStamp(int days, long timeStampMillis) {
        return convertHoursToTimeStamp(days * 24, timeStampMillis);
    }

    public static long convertSecondsToMillis(long seconds) {
        return 1000 * seconds;
    }

    protected long calcMessageSendDelay() {
        double d = Math.pow(2.0d, this.lastCommandRetryCount) * convertSecondsToMillis(5L);
        return (long) d;
    }

    public int getVersion() {
        return this.version;
    }

    protected boolean preProcessResponse(Enum<? extends Enum<?>> genericValidCommandsEnum, String responseStatus, int messageId) {
        Logger.d("preProcessResponse() command: " + genericValidCommandsEnum.name() + " in " + genericValidCommandsEnum.getDeclaringClass());
        try {
            Method m = genericValidCommandsEnum.getClass().getMethod("isExpectedResponse", String.class);
            boolean expectedResponse = ((Boolean) m.invoke(genericValidCommandsEnum, responseStatus)).booleanValue();
            Logger.d("preProcessResponse() isExpectedResponse " + expectedResponse);
            boolean handled = false;
            if (!expectedResponse) {
                handled = true;
                if (this.lastCommandRetryCount <= 3) {
                    this.client.postMessageDelayed(messageId, calcMessageSendDelay());
                    Logger.e("preProcessResponse() -- Response from server is not an expected response.  Command: NONE Response Status: " + responseStatus);
                }
            }
            return handled;
        } catch (Exception e) {
            Logger.e("preProcessResponse() exception invoking isExpectedResponse !!!" + e.getMessage());
            return false;
        }
    }

    public managerState getManagerStartState() {
        return this.managerStartState;
    }
}
