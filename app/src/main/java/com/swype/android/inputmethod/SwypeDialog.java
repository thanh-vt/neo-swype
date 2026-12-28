package com.swype.android.inputmethod;

import android.app.Dialog;
import android.content.Context;
import android.os.IBinder;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;

/* JADX INFO: loaded from: classes.dex */
public abstract class SwypeDialog {
    private Dialog dialog;
    protected boolean dismissOnSleep = false;
    protected IBinder lastToken;

    protected abstract Dialog doCreateDialog(Context context);

    public void createDialog(Context context) {
        this.dialog = doCreateDialog(context);
    }

    public Dialog getDialog() {
        return this.dialog;
    }

    public void dismiss() {
        if (this.dialog != null && this.dialog.isShowing()) {
            this.dialog.dismiss();
        }
    }

    public void show(IBinder token) {
        this.lastToken = token;
        Window window = getDialog().getWindow();
        WindowManager.LayoutParams params = window.getAttributes();
        params.token = token;
        if (params.token != null && !getDialog().isShowing()) {
            params.type = 1003;
            window.setAttributes(params);
            window.addFlags(131072);
            if (!getDialog().isShowing()) {
                try {
                    getDialog().show();
                } catch (WindowManager.BadTokenException e) {
                    Log.e(ConfigSetting.LOGTAG, "Token exception when showing dialog, dialog will not show");
                }
            }
        }
    }

    public boolean getDismissOnSleep() {
        return this.dismissOnSleep;
    }

    public void onOrientationChange() {
    }
}
