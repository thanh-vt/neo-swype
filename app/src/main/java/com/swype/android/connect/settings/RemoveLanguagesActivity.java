package com.swype.android.connect.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.manager.LanguageManager;
import com.swype.android.inputmethod.R;

/* JADX INFO: loaded from: classes.dex */
public class RemoveLanguagesActivity extends AbstractLanguagesActivity {
    private static final int DIALOG_REMOVE_LANGUAGES = 1;
    private Button cancelButton;
    private Button removeButton;

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity
    protected String[] getInitialLanguageSet() {
        return LanguageManager.getInstalledLanguages(getApplicationContext());
    }

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.languagemanager);
        this.removeButton = (Button) findViewById(android.R.id.button1);
        this.removeButton.setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.connect.settings.RemoveLanguagesActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (RemoveLanguagesActivity.this.getSelectedLanguagesCount() <= 1) {
                    RemoveLanguagesActivity.this.removeLanguagesAndFinish();
                } else {
                    RemoveLanguagesActivity.this.removeDialog(1);
                    RemoveLanguagesActivity.this.showDialog(1);
                }
            }
        });
        this.removeButton.setText(R.string.pref_manage_languages_remove);
        this.removeButton.setEnabled(false);
        this.cancelButton = (Button) findViewById(android.R.id.button2);
        this.cancelButton.setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.connect.settings.RemoveLanguagesActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                RemoveLanguagesActivity.this.finish();
            }
        });
        this.cancelButton.setText(android.R.string.cancel);
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id) {
        switch (id) {
            case 1:
                String desc = getResources().getString(R.string.pref_remove_languages_dialog_desc);
                return new AlertDialog.Builder(this).setMessage(String.format(desc, Integer.valueOf(getSelectedLanguagesCount()))).setTitle(R.string.pref_remove_languages_dialog_title).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.RemoveLanguagesActivity.3
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        RemoveLanguagesActivity.this.removeLanguagesAndFinish();
                    }
                }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).create();
            default:
                return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeLanguagesAndFinish() {
        removeSelectedLanguages();
        finish();
        Intent i = new Intent("com.swype.android.settings.SwypeInputMethodSettingsLanguages");
        startActivity(i);
    }

    private void removeSelectedLanguages() {
        AbstractLanguagesActivity.LanguageListAdapter adapter = (AbstractLanguagesActivity.LanguageListAdapter) getListAdapter();
        StringBuilder languageList = new StringBuilder();
        for (int i = adapter.getCount() - 1; i >= 0; i--) {
            if (adapter.getCheck(i)) {
                String language = adapter.getLanguageKey(i);
                languageList.append(language);
                if (i != 0) {
                    languageList.append(XMLResultsHandler.SEP_COMMA);
                }
                adapter.remove(i);
            }
        }
        Intent download = new Intent(ConnectClient.REMOVE_LANGUAGE_INTENT);
        download.putExtra(ConnectClient.DEFAULT_KEY, languageList.toString());
        download.setPackage(getPackageName());
        startService(download);
    }

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        updateLanguageList();
    }

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
    }

    @Override // com.swype.android.connect.settings.AbstractLanguagesActivity
    protected void onItemClicked() {
        if (getSelectedLanguagesCount() > 0) {
            this.removeButton.setEnabled(true);
        } else {
            this.removeButton.setEnabled(false);
        }
    }
}
