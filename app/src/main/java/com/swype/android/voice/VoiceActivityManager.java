package com.swype.android.voice;

import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.inputmethod.SwypeInputMethod;
import com.swype.android.jni.SwypeCore;

/* JADX INFO: loaded from: classes.dex */
public class VoiceActivityManager extends VoiceManager {
    public static String RECOGNITION_CONTEXT = "android.speech.extras.RECOGNITION_CONTEXT";

    public VoiceActivityManager(SwypeInputMethod ime) {
        super(ime);
    }

    @Override // com.swype.android.voice.VoiceManager
    public boolean isAvailable() {
        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        return !this.ime.getPackageManager().queryIntentActivities(intent, 65536).isEmpty();
    }

    @Override // com.swype.android.voice.VoiceManager
    public void startListening() {
        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        intent.setFlags(268435456);
        intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
        SwypeCore core = ((SwypeApplication) this.ime.getApplication()).getSwypeCore();
        String selectedLanguage = core.getMessageLanguage();
        String selectedLanguageCode = core.getLanguageCodeFromName(selectedLanguage);
        SwypeCore.LanguageList langList = core.getSupportedLanguages();
        String[] enabledLanguageCodes = new String[langList.langNames.length];
        for (int i = 0; i < langList.langNames.length; i++) {
            enabledLanguageCodes[i] = core.getLanguageCodeFromName(langList.langNames[i]);
        }
        InputConnection inputConnection = this.ime.getCurrentInputConnection();
        EditorInfo editorInfo = this.ime.getCurrentInputEditorInfo();
        FieldContext fieldContext = new FieldContext(inputConnection, editorInfo, selectedLanguageCode, enabledLanguageCodes);
        intent.putExtra(RECOGNITION_CONTEXT, fieldContext.getBundle());
        Intent targetIntent = new Intent(this.ime, (Class<?>) VoiceResultActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this.ime, 0, targetIntent, 1073741824);
        intent.putExtra("android.speech.extra.RESULTS_PENDINGINTENT", pi);
        intent.putExtra("android.speech.extra.RESULTS_PENDINGINTENT_BUNDLE", new Bundle());
        try {
            this.ime.startActivity(intent);
        } catch (ActivityNotFoundException e) {
        }
    }

    @Override // com.swype.android.voice.VoiceManager
    public void onCreateView() {
    }
}
