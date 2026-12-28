package com.swype.android.connect.settings;

import android.R;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.manager.LanguageManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class DownloadLanguagesActivity extends AbstractLanguagesActivity {
    private static final String SWYPE_LANGUAGE_INTENT = "com.swype.android.settings.SwypeInputMethodSettingsLanguages";
    final int NO_LANGUAGES_AVAILABLE = 1;
    private Button cancelButton;
    private Handler handler;
    private Button installButton;

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity
    protected String[] getInitialLanguageSet() {
        HashMap<String, String> available = LanguageManager.getAvailableLanguages(getApplicationContext());
        String[] downloading = LanguageManager.getInstallingLanguages(getApplicationContext());
        ArrayList<String> list = new ArrayList<>();
        if (available != null) {
            list.addAll(available.keySet());
            if (downloading != null) {
                list.removeAll(Arrays.asList(downloading));
            }
        }
        return (String[]) list.toArray(new String[list.size()]);
    }

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.handler = new Handler();
        this.installButton = (Button) findViewById(R.id.button1);
        this.installButton.setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.connect.settings.DownloadLanguagesActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AbstractLanguagesActivity.LanguageListAdapter adapter = (AbstractLanguagesActivity.LanguageListAdapter) DownloadLanguagesActivity.this.getListAdapter();
                for (int i = adapter.getCount() - 1; i >= 0; i--) {
                    if (adapter.getCheck(i)) {
                        String language = adapter.getLanguageKey(i);
                        Intent download = new Intent(ConnectClient.DOWNLOAD_LANGUAGE_INTENT);
                        download.putExtra(ConnectClient.DEFAULT_KEY, language);
                        download.setPackage(DownloadLanguagesActivity.this.getPackageName());
                        DownloadLanguagesActivity.this.startService(download);
                        adapter.remove(i);
                    }
                }
                DownloadLanguagesActivity.this.finish();
                Intent i2 = new Intent(DownloadLanguagesActivity.SWYPE_LANGUAGE_INTENT);
                DownloadLanguagesActivity.this.startActivity(i2);
            }
        });
        this.installButton.setText(com.swype.android.inputmethod.R.string.pref_manage_languages_install);
        this.installButton.setEnabled(false);
        this.cancelButton = (Button) findViewById(R.id.button2);
        this.cancelButton.setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.connect.settings.DownloadLanguagesActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DownloadLanguagesActivity.this.finish();
            }
        });
        this.cancelButton.setText(R.string.cancel);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void populateList() {
        if (!LanguageManager.isLanguageListReady(getApplicationContext())) {
            findViewById(com.swype.android.inputmethod.R.id.progressbar).setVisibility(0);
            Runnable r = new Runnable() { // from class: com.swype.android.connect.settings.DownloadLanguagesActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    if (DownloadLanguagesActivity.this.hasWindowFocus()) {
                        DownloadLanguagesActivity.this.populateList();
                    }
                }
            };
            this.handler.postDelayed(r, 300L);
            return;
        }
        HashMap<String, String> available = LanguageManager.getAvailableLanguages(getApplicationContext());
        if (available == null || available.isEmpty()) {
            showDialog(1);
        }
        findViewById(com.swype.android.inputmethod.R.id.progressbar).setVisibility(8);
        this.installButton.setEnabled(false);
        updateLanguageList();
    }

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        populateList();
    }

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id) {
        switch (id) {
            case 1:
                AlertDialog alertDialog = new AlertDialog.Builder(this).create();
                alertDialog.setTitle(com.swype.android.inputmethod.R.string.pref_remove_languages_dialog_title);
                String msg = getResources().getString(com.swype.android.inputmethod.R.string.pref_no_available_languages_desc);
                alertDialog.setMessage(msg);
                String msg2 = getResources().getString(R.string.ok);
                alertDialog.setButton(-1, msg2, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.DownloadLanguagesActivity.4
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        DownloadLanguagesActivity.this.finish();
                        Intent i = new Intent(DownloadLanguagesActivity.SWYPE_LANGUAGE_INTENT);
                        DownloadLanguagesActivity.this.startActivity(i);
                    }
                });
                return alertDialog;
            default:
                return null;
        }
    }

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity
    protected void onItemClicked() {
        if (getSelectedLanguagesCount() > 0) {
            this.installButton.setEnabled(true);
        } else {
            this.installButton.setEnabled(false);
        }
    }
}
