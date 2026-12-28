package com.swype.android.inputmethod;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import com.swype.android.jni.SwypeCore;

/* JADX INFO: loaded from: classes.dex */
public class UserQueryDialog extends SwypeDialog {
    public static final String INTENT_KEY_REPONSE_TOKEN = "token";
    public static final String INTENT_KEY_TEXT = "text";
    public static final String INTENT_KEY_TITLE = "title";
    private int responseToken;
    private String text;
    private String title;

    public UserQueryDialog(String title, String text, int responseToken) {
        this.title = title;
        this.text = text;
        this.responseToken = responseToken;
        this.dismissOnSleep = true;
    }

    @Override // com.swype.android.inputmethod.SwypeDialog
    protected Dialog doCreateDialog(Context context) {
        final SwypeCore core = ((SwypeApplication) context.getApplicationContext()).getSwypeCore();
        return new AlertDialog.Builder(context).setIcon(android.R.drawable.ic_dialog_alert).setTitle(this.title).setMessage(this.text).setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() { // from class: com.swype.android.inputmethod.UserQueryDialog.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                core.onUserQueryResult(true, UserQueryDialog.this.responseToken);
                dialog.dismiss();
            }
        }).setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() { // from class: com.swype.android.inputmethod.UserQueryDialog.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                core.onUserQueryResult(false, UserQueryDialog.this.responseToken);
                dialog.dismiss();
            }
        }).create();
    }
}
