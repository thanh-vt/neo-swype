package com.swype.android.oem;

import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import com.swype.android.inputmethod.SwypeInputMethod;

/* JADX INFO: loaded from: classes.dex */
public abstract class OemAction {
    public static final int EDITOR_PROP_ACTION_NONE = -1;
    public static final int EDITOR_PROP_ACTION_SHOW_ALPHA_LAYER = 1;
    public static final int EDITOR_PROP_ACTION_SHOW_NUMERIC_LAYER = 0;

    public abstract OEMBuildID getOemId();

    public void onShowing() {
    }

    public void onHiding() {
    }

    public void updateKeyboardInfo(int width, int height) {
    }

    public void onCleanup() {
    }

    public int getCustomKeyboard(EditorInfo attribute) {
        return -1;
    }

    public void onChangeInputLanguage(String languageCode) {
    }

    public boolean handleKeyDown(int keyCode, KeyEvent event, SwypeInputMethod ime) {
        return false;
    }

    public boolean handleKeyUp(int keyCode, KeyEvent event, SwypeInputMethod ime) {
        return false;
    }

    public boolean handleShowInputRequested(int flags, boolean configChange) {
        return false;
    }

    public boolean handleExtractedTextClicked() {
        return false;
    }

    public void onExtractedSelectionChanged(int start, int end) {
    }

    public boolean IsUsingVibratorInterfaceForHaptic() {
        return false;
    }
}
