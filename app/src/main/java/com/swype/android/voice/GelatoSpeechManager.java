package com.swype.android.voice;

import com.swype.android.inputmethod.SwypeInputMethod;

/* JADX INFO: loaded from: classes.dex */
public class GelatoSpeechManager extends VoiceKeyboardManager {
    public GelatoSpeechManager(SwypeInputMethod ime) {
        super(ime);
    }

    @Override // com.swype.android.voice.VoiceKeyboardManager
    protected boolean stopListening() {
        return false;
    }

    @Override // com.swype.android.voice.VoiceKeyboardManager
    protected void cancel() {
        hideVoiceKeyboard();
    }

    @Override // com.swype.android.voice.VoiceManager
    public boolean isAvailable() {
        return false;
    }

    @Override // com.swype.android.voice.VoiceManager
    public void startListening() {
    }

    @Override // com.swype.android.voice.VoiceManager
    public void onDestroy() {
    }
}
