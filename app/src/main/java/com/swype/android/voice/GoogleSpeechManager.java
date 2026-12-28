package com.swype.android.voice;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.inputmethod.SwypeInputMethod;
import com.swype.android.jni.SwypeCore;
import java.lang.ref.WeakReference;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class GoogleSpeechManager extends VoiceKeyboardManager implements RecognitionListener {
    private static final long COMPLETE_SILENCE_MILLIS = 1000;
    private static final String EXTRA_RECOGNITION_CONTEXT = "android.speech.extras.RECOGNITION_CONTEXT";
    private boolean endpointed;
    private final SpeechRecognizer recognizer;

    public static boolean isRecognitionAvailable(Context context) {
        return SpeechRecognizer.isRecognitionAvailable(context);
    }

    public GoogleSpeechManager(SwypeInputMethod ime) {
        super(ime);
        if (!SpeechRecognizer.isRecognitionAvailable(ime)) {
            throw new IllegalStateException();
        }
        this.recognizer = SpeechRecognizer.createSpeechRecognizer(ime.getApplicationContext());
        this.recognizer.setRecognitionListener(new WeakRecognitionListener(this));
    }

    private static class WeakRecognitionListener implements RecognitionListener {
        private final WeakReference<RecognitionListener> listenerRef;

        public WeakRecognitionListener(RecognitionListener listener) {
            this.listenerRef = new WeakReference<>(listener);
        }

        @Override // android.speech.RecognitionListener
        public void onReadyForSpeech(Bundle params) {
            RecognitionListener listener = this.listenerRef.get();
            if (listener != null) {
                listener.onReadyForSpeech(params);
            }
        }

        @Override // android.speech.RecognitionListener
        public void onBeginningOfSpeech() {
            RecognitionListener listener = this.listenerRef.get();
            if (listener != null) {
                listener.onBeginningOfSpeech();
            }
        }

        @Override // android.speech.RecognitionListener
        public void onRmsChanged(float rmsdB) {
            RecognitionListener listener = this.listenerRef.get();
            if (listener != null) {
                listener.onRmsChanged(rmsdB);
            }
        }

        @Override // android.speech.RecognitionListener
        public void onBufferReceived(byte[] buffer) {
            RecognitionListener listener = this.listenerRef.get();
            if (listener != null) {
                listener.onBufferReceived(buffer);
            }
        }

        @Override // android.speech.RecognitionListener
        public void onEndOfSpeech() {
            RecognitionListener listener = this.listenerRef.get();
            if (listener != null) {
                listener.onEndOfSpeech();
            }
        }

        @Override // android.speech.RecognitionListener
        public void onError(int error) {
            RecognitionListener listener = this.listenerRef.get();
            if (listener != null) {
                listener.onError(error);
            }
        }

        @Override // android.speech.RecognitionListener
        public void onResults(Bundle results) {
            RecognitionListener listener = this.listenerRef.get();
            if (listener != null) {
                listener.onResults(results);
            }
        }

        @Override // android.speech.RecognitionListener
        public void onPartialResults(Bundle partialResults) {
            RecognitionListener listener = this.listenerRef.get();
            if (listener != null) {
                listener.onPartialResults(partialResults);
            }
        }

        @Override // android.speech.RecognitionListener
        public void onEvent(int eventType, Bundle params) {
            RecognitionListener listener = this.listenerRef.get();
            if (listener != null) {
                listener.onEvent(eventType, params);
            }
        }
    }

    @Override // com.swype.android.voice.VoiceManager
    public boolean isAvailable() {
        return true;
    }

    @Override // com.swype.android.voice.VoiceManager
    public void startListening() {
        showVoiceKeyboard();
        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        intent.putExtra("calling_package", "SwypeIME");
        intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
        intent.putExtra("android.speech.extra.MAX_RESULTS", 1);
        intent.putExtra("android.speech.extras.SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS", COMPLETE_SILENCE_MILLIS);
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
        intent.putExtra(EXTRA_RECOGNITION_CONTEXT, fieldContext.getBundle());
        this.recognizer.startListening(intent);
    }

    @Override // com.swype.android.voice.VoiceKeyboardManager
    public boolean stopListening() {
        this.recognizer.stopListening();
        return true;
    }

    @Override // com.swype.android.voice.VoiceKeyboardManager
    public void cancel() {
        hideVoiceKeyboard();
        this.recognizer.cancel();
    }

    private String getFirstResult(Bundle results) {
        List<String> list = results.getStringArrayList("results_recognition");
        return list.isEmpty() ? ConnectManager.EMPTY : list.get(0);
    }

    @Override // android.speech.RecognitionListener
    public void onReadyForSpeech(Bundle params) {
        if (this.view != null) {
            this.view.setListening();
        }
    }

    @Override // android.speech.RecognitionListener
    public void onBeginningOfSpeech() {
        this.endpointed = false;
    }

    @Override // android.speech.RecognitionListener
    public void onEndOfSpeech() {
        this.endpointed = true;
        if (this.view != null) {
            this.view.setWorking();
        }
    }

    @Override // android.speech.RecognitionListener
    public void onError(int error) {
        if (this.view != null) {
            int id = getErrorStringId(error, this.endpointed);
            this.view.setError(this.view.getResources().getString(id));
        }
    }

    @Override // android.speech.RecognitionListener
    public void onPartialResults(Bundle partialResults) {
    }

    @Override // android.speech.RecognitionListener
    public void onResults(Bundle results) {
        hideVoiceKeyboard();
        sendResultsToIME(getFirstResult(results));
    }

    @Override // android.speech.RecognitionListener
    public void onBufferReceived(byte[] buffer) {
    }

    @Override // android.speech.RecognitionListener
    public void onEvent(int eventType, Bundle params) {
    }

    @Override // android.speech.RecognitionListener
    public void onRmsChanged(float rmsdB) {
    }

    private int getErrorStringId(int errorType, boolean endpointed) {
        switch (errorType) {
            case 1:
                return !endpointed ? R.string.voice_too_much_speech : R.string.voice_network_error;
            case 2:
                return R.string.voice_network_error;
            case 3:
                return R.string.voice_audio_error;
            case 4:
                return R.string.voice_server_error;
            case 5:
                return R.string.voice_not_installed;
            case 6:
                return R.string.voice_speech_timeout;
            case 7:
                return R.string.voice_no_match;
            default:
                return R.string.voice_error;
        }
    }
}
