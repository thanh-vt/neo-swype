package com.swype.android.connect.util;

import android.app.backup.BackupAgentHelper;
import android.app.backup.SharedPreferencesBackupHelper;

/* JADX INFO: loaded from: classes.dex */
public class ConnectBackupAgent extends BackupAgentHelper {
    @Override // android.app.backup.BackupAgent
    public void onCreate() {
        SharedPreferencesBackupHelper helper = new SharedPreferencesBackupHelper(this, "ConnectPrefs");
        addHelper("SwypeConnect", helper);
    }
}
