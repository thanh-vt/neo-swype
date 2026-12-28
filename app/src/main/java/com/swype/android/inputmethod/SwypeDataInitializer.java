package com.swype.android.inputmethod;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class SwypeDataInitializer extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent bootintent) {
        Log.d(ConfigSetting.LOGTAG, "SwypeDataInitializer.onReceive");
    }
}
