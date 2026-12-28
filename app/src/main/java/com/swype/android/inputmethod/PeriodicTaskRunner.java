package com.swype.android.inputmethod;

import android.app.IntentService;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.util.Date;
import java.util.Hashtable;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class PeriodicTaskRunner {
    private static final String PREFERENCE_PREFIX = "REPEATING_TASK_";
    private final Hashtable<String, Task> taskTable = new Hashtable<>();

    public static abstract class RunnableTask extends IntentService implements Runnable {
        public abstract long getRunPeriodMsec();

        public abstract String getTaskName();

        protected RunnableTask() {
            super("PeriodicTaskRunner.RunnableTask");
        }

        @Override // android.app.IntentService
        protected final void onHandleIntent(Intent intent) {
            run();
        }
    }

    static class Task {
        public long lastRunTs = -1;
        public final RunnableTask runnableTask;

        Task(RunnableTask runnableTask) {
            this.runnableTask = runnableTask;
        }
    }

    PeriodicTaskRunner() {
    }

    public boolean registerTask(Context context, RunnableTask runnableTask) {
        String taskName = runnableTask.getTaskName();
        Task task = this.taskTable.get(taskName);
        if (task == null) {
            task = new Task(runnableTask);
        }
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(context);
        task.lastRunTs = sp.getLong(PREFERENCE_PREFIX + taskName, -1L);
        synchronized (this) {
            this.taskTable.put(taskName, task);
        }
        return true;
    }

    public synchronized void check(Context context) {
        long currentTs = new Date().getTime();
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor spEdit = sp.edit();
        for (Map.Entry<String, Task> entry : this.taskTable.entrySet()) {
            String taskName = entry.getKey();
            Task task = entry.getValue();
            String prefName = PREFERENCE_PREFIX + taskName;
            if (task.lastRunTs == -1 || currentTs - task.lastRunTs > task.runnableTask.getRunPeriodMsec()) {
                task.lastRunTs = currentTs;
                spEdit.putLong(prefName, currentTs);
                spEdit.commit();
                startTask(context, task.runnableTask);
            }
        }
    }

    private void startTask(Context context, RunnableTask runnable) {
        Context appContext = context.getApplicationContext();
        appContext.startService(new Intent(appContext, runnable.getClass()));
    }
}
