package com.swype.android.voice;

import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.inputmethod.SwypeInputMethod;

/* JADX INFO: loaded from: classes.dex */
public abstract class VoiceKeyboardManager extends VoiceManager {
    private static final int RESULTS_DELAY = 50;
    protected String activeLangCode;
    protected volatile boolean isViewShown;
    protected VoiceKeyboardView view;

    protected abstract void cancel();

    protected abstract boolean stopListening();

    protected VoiceKeyboardManager(SwypeInputMethod ime) {
        super(ime);
    }

    @Override // com.swype.android.voice.VoiceManager
    public void onCreateView() {
        this.view = (VoiceKeyboardView) View.inflate(this.ime, R.layout.voice_keyboard, null);
        this.isViewShown = false;
        this.view.init(this);
    }

    @Override // com.swype.android.voice.VoiceManager
    public boolean isViewShowing() {
        return this.isViewShown;
    }

    protected void showVoiceKeyboard() {
        if (this.view == null) {
            onCreateView();
        }
        if (!this.isViewShown) {
            this.isViewShown = true;
            if (this.ime.getLayoutView() != null) {
                this.view.setMinimumHeight(this.ime.getLayoutView().getHeight());
            }
            this.ime.updateFullscreenMode();
            this.ime.updateInputViewShown();
            removeFromParent(this.view);
            this.ime.setInputView(this.view);
            this.view.setPreparing();
            this.ime.showWindow(true);
        }
    }

    protected void hideVoiceKeyboard() {
        Handler h = ((SwypeApplication) this.ime.getApplication()).getHandler();
        if (h != null && this.isViewShown) {
            h.post(new Runnable() { // from class: com.swype.android.voice.VoiceKeyboardManager.1
                @Override // java.lang.Runnable
                public void run() {
                    if (VoiceKeyboardManager.this.isViewShown) {
                        View keyboardView = VoiceKeyboardManager.this.ime.getLayoutView();
                        if (keyboardView != null) {
                            VoiceKeyboardManager.removeFromParent(keyboardView);
                            VoiceKeyboardManager.this.ime.setInputView(keyboardView);
                            if (!VoiceKeyboardManager.this.ime.onEvaluateInputViewShown()) {
                                VoiceKeyboardManager.this.ime.hideWindow();
                            }
                        } else if (VoiceKeyboardManager.this.view != null) {
                            VoiceKeyboardManager.removeFromParent(VoiceKeyboardManager.this.view);
                            VoiceKeyboardManager.this.ime.hideWindow();
                        }
                        VoiceKeyboardManager.this.isViewShown = false;
                        VoiceKeyboardManager.this.ime.updateInputViewShown();
                    }
                }
            });
        }
    }

    protected static void removeFromParent(View view) {
        ViewGroup parent = (ViewGroup) view.getParent();
        if (parent != null) {
            parent.removeView(view);
        }
    }

    protected final void sendResultsToIME(String results) {
        Handler h = ((SwypeApplication) this.ime.getApplication()).getHandler();
        if (h != null) {
            h.sendMessageDelayed(h.obtainMessage(20, results), 50L);
        }
    }

    public String getActiveLangCode() {
        return this.activeLangCode;
    }
}
