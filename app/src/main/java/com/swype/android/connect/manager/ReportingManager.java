package com.swype.android.connect.manager;

import android.app.PendingIntent;
import android.content.SharedPreferences;
import android.os.Bundle;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.EncryptUtils;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ReportingManager extends AbstractCommandManager {
    static final /* synthetic */ boolean $assertionsDisabled;
    public static final String COMMAND_FAMILY = "report";
    protected static final int REPORTING_DATA_EXPIRATION = 7776000;
    public static final String REPORTING_GENERIC = "REPORTING_GENERIC";
    protected static int REPORTING_USAGE_INTERVAL = 0;
    protected static final String REPORT_KEY_NAME = "metric";
    protected static final String REPORT_TIME_NAME = "timestamp";
    protected static final String REPORT_TIME_TO_REPLACE = "Time";
    protected static final String STAT_BATCH_SEPARATOR = "#$#";
    protected static final String STAT_INDIV_SEPARATOR = "*";
    protected static final String STAT_INIV_POINT_SEPARATOR = "|";
    protected static final String STAT_LABEL_SEPARATOR = ":";
    protected static final String STAT_POINT_SEPARATOR = "%";
    protected final String REPORTING_LAST_RUN;
    private long lastReport;
    protected long lastRun;
    protected List<String> metricsAllowed;
    protected long nextRun;
    protected boolean validateMetricsSent;

    static {
        $assertionsDisabled = !ReportingManager.class.desiredAssertionStatus();
        REPORTING_USAGE_INTERVAL = 345600;
    }

    public enum ValidCommands {
        usage("usage"),
        tracking("tracking");

        private String name;

        ValidCommands(String name) {
            this.name = name;
        }

        @Override // java.lang.Enum
        public String toString() {
            return this.name;
        }
    }

    public ReportingManager(ConnectClient ctx) {
        super(ctx);
        this.REPORTING_LAST_RUN = "REPORTING_LAST_RUN";
        this.lastReport = 0L;
        this.validateMetricsSent = false;
        this.version = 2;
        this.commandFamily = COMMAND_FAMILY;
        this.alarmUniqueId = 55123233;
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void start() {
        cleanStoredReports(getCurrentTime() - 7776000);
        this.managerStartState = AbstractCommandManager.managerState.STARTING;
        REPORTING_USAGE_INTERVAL = this.client.getConfigurationIntValue("REPORTING_FREQUENCY");
        determineUsageNextRun();
        this.managerStartState = AbstractCommandManager.managerState.STARTED;
        this.client.managerStartComplete(ReportingManager.class.toString());
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void destroy() {
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onResponse(Response response) {
        if (ValidCommands.tracking.toString().equals(response.command)) {
            processTrackingResponse(response);
        } else if (ValidCommands.usage.toString().equals(response.command)) {
            processUsageResponse(response);
        } else {
            Logger.d("Unknown Command");
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void alarmNotification(String type, Bundle data) {
        if (type != null && type.equals(REPORTING_GENERIC)) {
            sendReportTracking();
        }
    }

    private SharedPreferences getReportingStorage() {
        return this.client.getApplicationContext().getSharedPreferences("Reports", 4);
    }

    protected void determineUsageNextRun() {
        SharedPreferences prefs = this.client.getPrivatePreferences();
        this.lastRun = prefs.getLong("REPORTING_LAST_RUN", getCurrentTime());
        this.nextRun = convertSecondsToTimeStamp(REPORTING_USAGE_INTERVAL, this.lastRun);
        if (this.nextRun <= getCurrentTime()) {
            sendReportTracking();
        } else {
            PendingIntent intent = generateIntent(ReportingManager.class, REPORTING_GENERIC);
            setAlarmAt(this.nextRun, intent, false);
        }
    }

    public void sendReportingNow() {
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putLong("REPORTING_LAST_RUN", 0L);
        editor.commit();
        PendingIntent intent = generateIntent(ReportingManager.class, REPORTING_GENERIC);
        removeLongTermTimer(intent);
        determineUsageNextRun();
    }

    protected void sendReportTracking() {
        Command command = createCommand(ValidCommands.tracking.toString());
        sendCommand(command);
    }

    private String getStoredReports() {
        SharedPreferences prefs = getReportingStorage();
        StringBuilder sb = new StringBuilder();
        Map<String, ?> values = prefs.getAll();
        Iterator<? extends Map.Entry<String, ?>> i = values.entrySet().iterator();
        while (i.hasNext()) {
            String value = (String) i.next().getValue();
            String decrypted = EncryptUtils.decryptString(value);
            if (decrypted != null) {
                sb.append(decrypted);
                if (i.hasNext()) {
                    sb.append(STAT_BATCH_SEPARATOR);
                }
            }
        }
        return sb.toString();
    }

    private void cleanStoredReports(long time) {
        SharedPreferences prefs = getReportingStorage();
        SharedPreferences.Editor remover = prefs.edit();
        Map<String, ?> values = prefs.getAll();
        Iterator<? extends Map.Entry<String, ?>> i = values.entrySet().iterator();
        while (i.hasNext()) {
            String key = i.next().getKey();
            try {
                if (time > Long.parseLong(key)) {
                    remover.remove(key);
                }
            } catch (NumberFormatException e) {
                remover.remove(key);
            }
        }
        remover.commit();
    }

    protected void sendReports() {
        String reportingData = getStoredReports();
        this.lastReport = getCurrentTime();
        JSONArray data = null;
        if (!this.client.isDataCollectionPermitted()) {
            cleanStoredReports(this.lastReport);
            SharedPreferences prefs = this.client.getPrivatePreferences();
            SharedPreferences.Editor editor = prefs.edit();
            editor.putLong("REPORTING_LAST_RUN", getCurrentTime());
            editor.commit();
            determineUsageNextRun();
            return;
        }
        if (reportingData == null || reportingData.length() == 0) {
            SharedPreferences prefs2 = this.client.getPrivatePreferences();
            SharedPreferences.Editor editor2 = prefs2.edit();
            editor2.putLong("REPORTING_LAST_RUN", getCurrentTime());
            editor2.commit();
        } else {
            data = processStatsBatch(reportingData);
        }
        if (data != null) {
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("data", data);
            Command command = createCommand(ValidCommands.usage.toString(), parameters);
            sendCommand(command);
            return;
        }
        determineUsageNextRun();
    }

    protected JSONArray processStatsBatch(String reportingData) {
        Object obj;
        StringTokenizer statBatchSplit = new StringTokenizer(reportingData, STAT_BATCH_SEPARATOR);
        JSONArray jSONArray = new JSONArray();
        while (statBatchSplit.hasMoreTokens()) {
            try {
                String batch = statBatchSplit.nextToken();
                StringTokenizer statIndSplit = new StringTokenizer(batch, STAT_INIV_POINT_SEPARATOR);
                while (statIndSplit.hasMoreTokens()) {
                    String stat = statIndSplit.nextToken();
                    if (stat.contains(STAT_POINT_SEPARATOR)) {
                        JSONObject statObj = new JSONObject();
                        String statType = stat.substring(0, stat.indexOf(STAT_POINT_SEPARATOR));
                        statObj.put(REPORT_KEY_NAME, statType);
                        String shorterStat = stat.substring(statType.length() + 1, stat.length());
                        StringTokenizer statSplit = new StringTokenizer(shorterStat, STAT_INDIV_SEPARATOR);
                        while (statSplit.hasMoreTokens()) {
                            String dataPointSet = statSplit.nextToken();
                            String dataPointKey = dataPointSet.substring(0, dataPointSet.indexOf(STAT_LABEL_SEPARATOR));
                            String dataPointValue = dataPointSet.substring(dataPointSet.indexOf(STAT_LABEL_SEPARATOR) + 1, dataPointSet.length());
                            Object obj2 = dataPointValue;
                            if (dataPointKey.equals(REPORT_TIME_TO_REPLACE)) {
                                dataPointKey = REPORT_TIME_NAME;
                            }
                            try {
                                Float dataPointSendingFloat = Float.valueOf(dataPointValue);
                                if (dataPointValue.length() == dataPointValue.length()) {
                                    obj2 = dataPointSendingFloat;
                                }
                                obj = obj2;
                            } catch (NumberFormatException e) {
                                obj = obj2;
                            }
                            if (!this.validateMetricsSent || (this.metricsAllowed != null && this.metricsAllowed.contains(dataPointKey))) {
                                statObj.put(dataPointKey, obj);
                            }
                        }
                        if (!statObj.has(REPORT_TIME_NAME) || statObj.get(REPORT_TIME_NAME) == null) {
                            Logger.d("Metric " + statType + " is missing a timestamp, adding one (invalid) so that we can store the metric");
                            statObj.put(REPORT_TIME_NAME, System.currentTimeMillis());
                        }
                        jSONArray.put(statObj);
                    }
                }
            } catch (JSONException jse) {
                Logger.e("Error processing string to JSON: " + jse.getMessage());
            }
        }
        return jSONArray;
    }

    protected void processTrackingResponse(Response response) {
        if (response.parameters.containsKey("metrics") && (response.parameters.get("metrics") instanceof JSONArray)) {
            JSONArray metrics = (JSONArray) response.parameters.get("metrics");
            this.metricsAllowed = new ArrayList();
            for (int i = 0; i < metrics.length(); i++) {
                try {
                    this.metricsAllowed.add(metrics.getString(i));
                } catch (JSONException e) {
                    Logger.e("Error found while parsing tracking responses for reporting: " + e.getMessage());
                }
            }
            if (this.metricsAllowed != null) {
                this.validateMetricsSent = true;
            }
        }
        sendReports();
    }

    protected void processUsageResponse(Response response) {
        SharedPreferences prefs = this.client.getPrivatePreferences();
        SharedPreferences.Editor editor = prefs.edit();
        if (response.status.equals(ConnectManager.SUCCESS)) {
            cleanStoredReports(this.lastReport);
        }
        editor.putLong("REPORTING_LAST_RUN", getCurrentTime());
        editor.commit();
        determineUsageNextRun();
    }

    public void addStatsFromString(String raw) {
        if (!$assertionsDisabled && raw == null) {
            throw new AssertionError();
        }
        String now = Long.toString(getCurrentTime());
        String encodedStats = EncryptUtils.encryptString(raw);
        SharedPreferences prefs = getReportingStorage();
        prefs.edit().putString(now, encodedStats).commit();
    }
}
