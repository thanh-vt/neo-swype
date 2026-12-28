package com.swype.android.inputmethod;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class EulaDialog extends SwypeDialog {
    @Override // com.swype.android.inputmethod.SwypeDialog
    protected Dialog doCreateDialog(final Context context) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService("layout_inflater");
        View layoutView = inflater.inflate(R.layout.accept_dialog_layout, (ViewGroup) null);
        TextView msgView = (TextView) layoutView.findViewById(R.id.accept_dialog_message);
        msgView.setText(R.string.eula_text);
        Button acceptButton = (Button) layoutView.findViewById(R.id.accept_button);
        acceptButton.setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.inputmethod.EulaDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((SwypeApplication) context.getApplicationContext()).setEULAAccepted();
                EulaDialog.this.dismiss();
            }
        });
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setCancelable(true);
        builder.setTitle(context.getResources().getString(R.string.ime_name));
        builder.setView(layoutView);
        builder.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.swype.android.inputmethod.EulaDialog.2
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                dialog.dismiss();
                ((SwypeApplication) context.getApplicationContext()).checkEula();
            }
        });
        return builder.create();
    }
}
