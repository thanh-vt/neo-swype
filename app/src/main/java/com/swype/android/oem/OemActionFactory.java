package com.swype.android.oem;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import com.swype.android.compat.LongPressHandler;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.inputmethod.SwypeInputMethod;
import com.swype.android.jni.SwypeCore;

/* JADX INFO: loaded from: classes.dex */
public class OemActionFactory {
    public static OemAction create(String oemName, Context ctx) {
        OEMBuildID oem_id = OEMBuildID.fromString(oemName);
        if (oem_id != null) {
            if (oem_id == OEMBuildID.HTC_SENSE_UI) {
                return new HTCAction(ctx);
            }
            if (oem_id == OEMBuildID.SAMSUNG) {
                return new SamsungAction(ctx);
            }
            if (oem_id == OEMBuildID.LG) {
                return new LGAction(ctx);
            }
            if (oem_id == OEMBuildID.MotorolaSolona) {
                return new MotorolaSolonaAction(ctx);
            }
            if (oem_id == OEMBuildID.HTC_NO_DOUBLETAP) {
                return new HtcNoDoubleTapAction(ctx);
            }
        }
        return null;
    }

    static class SamsungAction extends OemAction {
        static final String IS_VISIBLE_WINDOW = "AxT9IME.isVisibleWindow";
        static final String REQUEST_AXT9INFO = "RequestAxT9Info";
        static final String RESPONSE_AXT9INFO = "ResponseAxT9Info";
        public static final String RESPONSE_SWYPEINFO = "com.swype.android.broadcast";
        public static final String RESPONSE_SWYPE_INPUT_LANGUAGE = "swype.inputLanguage";
        public static final String RESPONSE_SWYPE_IS_VISIBLE = "isSipVisible";
        private Context ctx;
        private boolean isSwypeVisible;
        private BroadcastReceiver swypeRespReceiver;

        SamsungAction(Context ctx) {
            this.ctx = ctx;
            final Context finalCtx = this.ctx;
            this.swypeRespReceiver = new BroadcastReceiver() { // from class: com.swype.android.oem.OemActionFactory.SamsungAction.1
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    Intent reqIntent = new Intent();
                    if (reqIntent != null) {
                        reqIntent.setAction(SamsungAction.RESPONSE_AXT9INFO);
                        reqIntent.putExtra(SamsungAction.IS_VISIBLE_WINDOW, SamsungAction.this.isSwypeVisible);
                        finalCtx.sendBroadcast(reqIntent);
                    }
                }
            };
            this.ctx.registerReceiver(this.swypeRespReceiver, new IntentFilter(REQUEST_AXT9INFO));
        }

        @Override // com.swype.android.oem.OemAction
        public OEMBuildID getOemId() {
            return OEMBuildID.SAMSUNG;
        }

        @Override // com.swype.android.oem.OemAction
        public void onShowing() {
            this.isSwypeVisible = true;
            ((SwypeApplication) this.ctx.getApplicationContext()).broadcastCurrentLanguage();
        }

        @Override // com.swype.android.oem.OemAction
        public void onHiding() {
            this.isSwypeVisible = false;
        }

        @Override // com.swype.android.oem.OemAction
        public void onCleanup() {
            this.ctx.unregisterReceiver(this.swypeRespReceiver);
        }

        @Override // com.swype.android.oem.OemAction
        public int getCustomKeyboard(EditorInfo attribute) {
            String privateOption = attribute.privateImeOptions;
            if (privateOption != null && privateOption.equals("inputType=month_edittext")) {
                SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this.ctx);
                String lastLocale = sp.getString(SwypeInputMethod.SWYPE_PREF_KEY_LAST_LOCALE, null);
                if (lastLocale != null && (lastLocale.startsWith("zh") || lastLocale.startsWith("ja"))) {
                    return 0;
                }
                return 1;
            }
            return super.getCustomKeyboard(attribute);
        }

        @Override // com.swype.android.oem.OemAction
        public void onChangeInputLanguage(String languageCode) {
            Intent broadcastIntent = new Intent();
            if (broadcastIntent != null) {
                broadcastIntent.setAction(RESPONSE_SWYPEINFO);
                broadcastIntent.putExtra(RESPONSE_SWYPE_INPUT_LANGUAGE, languageCode);
                broadcastIntent.putExtra(RESPONSE_SWYPE_IS_VISIBLE, this.isSwypeVisible);
                this.ctx.sendBroadcast(broadcastIntent);
            }
        }

        @Override // com.swype.android.oem.OemAction
        public boolean IsUsingVibratorInterfaceForHaptic() {
            return true;
        }
    }

    static class HTCAction extends OemAction {
        private Context ctx;
        private int keyboardHeight;

        HTCAction(Context ctx) {
            this.ctx = ctx;
        }

        @Override // com.swype.android.oem.OemAction
        public OEMBuildID getOemId() {
            return OEMBuildID.HTC_SENSE_UI;
        }

        @Override // com.swype.android.oem.OemAction
        public void onShowing() {
            broadcastHTCIMEState(true);
        }

        @Override // com.swype.android.oem.OemAction
        public void onHiding() {
            broadcastHTCIMEState(false);
        }

        @Override // com.swype.android.oem.OemAction
        public void updateKeyboardInfo(int width, int height) {
            this.keyboardHeight = height;
        }

        private void broadcastHTCIMEState(boolean isShowing) {
            if (this.ctx != null) {
                Intent msg = new Intent("HTC_IME_CURRENT_STATE", (Uri) null);
                msg.putExtra("SIP_VISIBLE", isShowing);
                msg.putExtra("SIP_HEIGHT", this.keyboardHeight);
                this.ctx.sendBroadcast(msg);
            }
        }

        @Override // com.swype.android.oem.OemAction
        public boolean handleKeyDown(int keyCode, KeyEvent event, SwypeInputMethod ime) {
            if (keyCode != 61 || ime.getEditorProperty(7)) {
                return false;
            }
            ime.sendDownUpKeyEvents(20);
            return true;
        }

        @Override // com.swype.android.oem.OemAction
        public boolean handleKeyUp(int keyCode, KeyEvent event, SwypeInputMethod ime) {
            return keyCode == 61 && !ime.getEditorProperty(7);
        }
    }

    static class LGAction extends OemAction {
        LGAction(Context ctx) {
        }

        @Override // com.swype.android.oem.OemAction
        public OEMBuildID getOemId() {
            return OEMBuildID.LG;
        }

        @Override // com.swype.android.oem.OemAction
        public boolean handleKeyDown(int keyCode, KeyEvent event, SwypeInputMethod ime) {
            if (keyCode != 94 || !LongPressHandler.isLongPress(event) || !ime.isInputViewShown() || !ime.isVoiceDictationAvailable()) {
                return false;
            }
            ime.launchVoiceDictation();
            return true;
        }
    }

    static class MotorolaSolonaAction extends OemAction {
        MotorolaSolonaAction(Context ctx) {
        }

        @Override // com.swype.android.oem.OemAction
        public OEMBuildID getOemId() {
            return OEMBuildID.MotorolaSolona;
        }

        @Override // com.swype.android.oem.OemAction
        public boolean handleKeyDown(int keyCode, KeyEvent event, SwypeInputMethod ime) {
            switch (keyCode) {
                case 4:
                    return true;
                case 111:
                    ime.launchVoiceDictation();
                    return true;
                default:
                    return false;
            }
        }
    }

    static class HtcNoDoubleTapAction extends HTCAction {
        private SwypeCore core;
        private boolean singleTap;

        HtcNoDoubleTapAction(Context ctx) {
            super(ctx);
            this.core = ((SwypeApplication) ctx.getApplicationContext()).getSwypeCore();
        }

        @Override // com.swype.android.oem.OemActionFactory.HTCAction, com.swype.android.oem.OemAction
        public OEMBuildID getOemId() {
            return OEMBuildID.HTC_NO_DOUBLETAP;
        }

        @Override // com.swype.android.oem.OemAction
        public boolean handleShowInputRequested(int flags, boolean configChange) {
            boolean userRequested = (flags & 1) != 0;
            if (configChange || !userRequested) {
                return false;
            }
            this.core.appSingleTap();
            return true;
        }

        @Override // com.swype.android.oem.OemAction
        public void onExtractedSelectionChanged(int start, int end) {
            this.singleTap = start == end;
        }

        @Override // com.swype.android.oem.OemAction
        public boolean handleExtractedTextClicked() {
            if (this.singleTap) {
                this.core.appSingleTap();
                return true;
            }
            return true;
        }
    }
}
