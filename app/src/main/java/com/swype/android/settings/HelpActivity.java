package com.swype.android.settings;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebView;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;

/* JADX INFO: loaded from: classes.dex */
public class HelpActivity extends Activity {
    public static String EXTRA_DATA = "DATA";
    public static String EXTRA_PATH = "PATH";
    protected WebView webView;

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.webView = new WebView(this);
        this.webView.getSettings().setJavaScriptEnabled(true);
        this.webView.setScrollBarStyle(0);
        setContentView(this.webView);
        load(getIntent());
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        load(intent);
    }

    private void load(Intent intent) {
        String pathSegment;
        if (intent.hasExtra(EXTRA_DATA)) {
            String data = intent.getStringExtra(EXTRA_DATA);
            this.webView.loadDataWithBaseURL(SwypeApplication.BASE_HELP_URI.toString(), data, null, "utf-8", null);
            return;
        }
        if (intent.hasExtra(EXTRA_PATH)) {
            pathSegment = getIntent().getStringExtra(EXTRA_PATH);
        } else {
            String language = getInterfaceLanguage();
            pathSegment = language + "-full.htm";
        }
        String url = Uri.withAppendedPath(SwypeApplication.BASE_HELP_URI, pathSegment).toString();
        if (!isInAssets(pathSegment)) {
            url = Uri.withAppendedPath(SwypeApplication.NATIVE_DATA_FILE_URI, pathSegment).toString();
        }
        this.webView.loadUrl(url);
    }

    private String getInterfaceLanguage() {
        SwypeCore core = ((SwypeApplication) getApplication()).getSwypeCore();
        core.onCreateDefault();
        try {
            return core.getInterfaceLanguage();
        } finally {
            core.onDestroy();
        }
    }

    private boolean isInAssets(String fileName) {
        SwypeApplication swypeApplication = (SwypeApplication) getApplicationContext();
        if (swypeApplication == null) {
            return false;
        }
        try {
            if (!swypeApplication.isInAssets("files/" + fileName)) {
                return false;
            }
            return true;
        } catch (Exception ex) {
            Log.d(ConfigSetting.LOGTAG, "Exception while getting assets list: " + ex);
            return false;
        }
    }
}
