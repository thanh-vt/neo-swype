package com.swype.android.inputmethod;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import com.swype.android.jni.SwypeCore;
import com.swype.android.service.SwypeConnect;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class SwypeDataManagement extends Activity {
    private static final String INTENT_PARAM_CHECK_FILE_NAME = "CHECK_FILE_NAME";
    private static final String INTENT_PARAM_GET_VERSION = "GET_VERSION";
    private static final String INTENT_PARAM_INSTALL_FILE_CONTENT = "INTENT_PARAM_INSTALL_FILE_CONTENT";
    private static final String INTENT_PARAM_INSTALL_FILE_NAME = "INSTALL_FILE_NAME";
    private static final String INTENT_RESPONSE_CONNECT = "INTENT_RESPONSE_CONNECT";
    private static final String INTENT_RESPONSE_VERSION = "INTENT_RESPONSE_VERSION";

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        Exception e;
        Intent responseIntent = null;
        super.onCreate(savedInstanceState);
        boolean success = false;
        if (getIntent().hasExtra(INTENT_PARAM_INSTALL_FILE_NAME)) {
            String filename = getIntent().getStringExtra(INTENT_PARAM_INSTALL_FILE_NAME);
            byte[] data = getIntent().getByteArrayExtra(INTENT_PARAM_INSTALL_FILE_CONTENT);
            if (data != null) {
                SwypeApplication app = (SwypeApplication) getApplication();
                File nativeDataDir = new File(SwypeApplication.NATIVE_DATA_FILE_DIR);
                if (!nativeDataDir.exists()) {
                    nativeDataDir.mkdir();
                }
                success = app.writeDataToFile(SwypeApplication.NATIVE_DATA_FILE_DIR, filename, data);
            }
        } else if (getIntent().hasExtra(INTENT_PARAM_CHECK_FILE_NAME)) {
            String filename2 = getIntent().getStringExtra(INTENT_PARAM_CHECK_FILE_NAME);
            File licensefile = new File(SwypeApplication.NATIVE_DATA_FILE_DIR, filename2);
            if (licensefile.exists()) {
                success = true;
            }
        } else if (getIntent().hasExtra(INTENT_PARAM_GET_VERSION)) {
            ScreenDefinition currentScreenDef = ScreenDefinition.getCurrentScreenDefinition(this, 0);
            SwypeApplication app2 = (SwypeApplication) getApplication();
            SwypeCore core = app2.getSwypeCore();
            core.onCreate(currentScreenDef.getOrientation(), currentScreenDef.getType().getName());
            success = true;
            try {
                PackageManager packagemgr = getPackageManager();
                PackageInfo packageInfo = packagemgr.getPackageInfo(getPackageName(), 0);
                Intent responseIntent2 = new Intent();
                try {
                    responseIntent2.putExtra(INTENT_RESPONSE_VERSION, packageInfo.versionName);
                    responseIntent2.putExtra(INTENT_RESPONSE_CONNECT, SwypeConnect.isAvailable(getApplicationContext()));
                    responseIntent = responseIntent2;
                } catch (Exception e2) {
                    e = e2;
                    responseIntent = responseIntent2;
                    Log.e(ConfigSetting.LOGTAG, "Error loading package data: " + e.getMessage());
                }
            } catch (Exception e3) {
                e = e3;
            }
            core.onDestroy();
        }
        if (success) {
            if (responseIntent != null) {
                setResult(-1, responseIntent);
            } else {
                setResult(-1);
            }
        } else {
            setResult(0);
        }
        finish();
    }
}
