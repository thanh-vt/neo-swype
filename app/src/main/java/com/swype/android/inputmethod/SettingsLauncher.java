package com.swype.android.inputmethod;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import com.swype.android.settings.SwypeSettings;

/* JADX INFO: loaded from: classes.dex */
public class SettingsLauncher extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = new Intent(this, (Class<?>) SwypeSettings.class);
        intent.setFlags(intent.getFlags() | 67108864);
        startActivity(intent);
        finish();
    }
}
