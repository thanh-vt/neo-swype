package com.swype.android.inputmethod;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;

/* JADX INFO: loaded from: classes.dex */
public class MessageBox extends SwypeDialog {
    private String message;

    public MessageBox(String msgText) {
        this.message = msgText;
    }

    @Override // com.swype.android.inputmethod.SwypeDialog
    protected Dialog doCreateDialog(Context context) {
        return new AlertDialog.Builder(context).setIcon(android.R.drawable.ic_dialog_info).setTitle(R.string.ime_name).setMessage(this.message).setNeutralButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.swype.android.inputmethod.MessageBox.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                dialog.dismiss();
            }
        }).create();
    }
}
