package com.swype.android.voice;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeInputMethod;
import com.vlingo.client.asr.service.IVLRecognitionListener;
import com.vlingo.client.asr.service.IVLRecognitionService;
import com.vlingo.client.asr.service.VLRecognitionResult;
import com.vlingo.client.asr.service.VLRecognizerIntent;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class VLingoSpeechManager extends VoiceKeyboardManager {
    public static final String FIELD_ID_VP_MAIN = "vp_main";
    private final ServiceConnection connection;
    protected final IVLRecognitionListener listener;
    protected IVLRecognitionService vlingoService;

    public static boolean isRecognitionAvailable(Context context) {
        Intent intent = new Intent(VLRecognizerIntent.ACTION_RECOGNIZE);
        return !context.getPackageManager().queryIntentServices(intent, 0).isEmpty();
    }

    public VLingoSpeechManager(SwypeInputMethod context) {
        super(context);
        this.listener = new IVLRecognitionListener.Stub() { // from class: com.swype.android.voice.VLingoSpeechManager.1
            private boolean endpointed;

            @Override // com.vlingo.client.asr.service.IVLRecognitionListener
            public void onReadyForSpeech(Bundle noiseParams) throws RemoteException {
                VLingoSpeechManager.this.view.setListening();
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionListener
            public void onBeginningOfSpeech() throws RemoteException {
                this.endpointed = false;
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionListener
            public void onEndOfSpeech() throws RemoteException {
                this.endpointed = true;
                VLingoSpeechManager.this.view.setWorking();
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionListener
            public void onError(int error) throws RemoteException {
                int id = VLingoSpeechManager.this.getErrorStringId(error, this.endpointed);
                VLingoSpeechManager.this.view.setError(VLingoSpeechManager.this.view.getResources().getString(id));
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionListener
            public void onResults(List<VLRecognitionResult> results, long key) throws RemoteException {
                VLingoSpeechManager.this.hideVoiceKeyboard();
                VLingoSpeechManager.this.sendResultsToIME(VLingoSpeechManager.this.getFirstResult(results));
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionListener
            public void onStatusMessage(String message) throws RemoteException {
                VLingoSpeechManager.this.view.setMessage(message);
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionListener
            public void onBufferReceived(byte[] buffer) throws RemoteException {
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionListener
            public void onRmsChanged(float rmsdB) throws RemoteException {
            }
        };
        this.connection = new ServiceConnection() { // from class: com.swype.android.voice.VLingoSpeechManager.2
            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName name, IBinder service) {
                VLingoSpeechManager.this.vlingoService = IVLRecognitionService.Stub.asInterface(service);
                VLingoSpeechManager.this.startListening();
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName name) {
                VLingoSpeechManager.this.vlingoService = null;
            }
        };
    }

    @Override // com.swype.android.voice.VoiceManager
    public boolean isAvailable() {
        return true;
    }

    @Override // com.swype.android.voice.VoiceManager
    public void startListening() {
        Intent intent = new Intent(VLRecognizerIntent.ACTION_RECOGNIZE);
        if (this.vlingoService == null) {
            try {
                this.ime.bindService(intent, this.connection, 1);
            } catch (RuntimeException e) {
                android.util.Log.w("Swype", "VLingo bind failed", e);
            }
            return;
        }
        showVoiceKeyboard();
        InputConnection conn = this.ime.getCurrentInputConnection();
        ExtractedText tex = conn.getExtractedText(new ExtractedTextRequest(), 0);
        String currentText = ConnectManager.EMPTY;
        int cursorPosition = 0;
        if (tex != null) {
            if (tex.text != null) {
                currentText = tex.text.toString();
            }
            cursorPosition = tex.selectionStart;
        }
        intent.putExtra(VLRecognizerIntent.EXTRA_CUR_TEXT, currentText);
        intent.putExtra(VLRecognizerIntent.EXTRA_CURSOR_POS, cursorPosition);
        intent.putExtra(VLRecognizerIntent.EXTRA_FIELD_ID, FIELD_ID_VP_MAIN);
        String packageName = this.ime.getCurrentInputEditorInfo().packageName;
        if (packageName != null) {
            intent.putExtra(VLRecognizerIntent.EXTRA_FIELD_CONTEXT, packageName);
        }
        try {
            this.vlingoService.startListening(intent, this.listener);
        } catch (RemoteException e) {
            cancel();
        }
    }

    @Override // com.swype.android.voice.VoiceKeyboardManager
    protected boolean stopListening() {
        try {
            this.vlingoService.stopListening();
            return true;
        } catch (RemoteException e) {
            return false;
        }
    }

    @Override // com.swype.android.voice.VoiceKeyboardManager
    public void cancel() {
        hideVoiceKeyboard();
        if (this.vlingoService != null) {
            try {
                this.vlingoService.cancel();
            } catch (RemoteException e) {
            }
        }
    }

    protected String getFirstResult(List<VLRecognitionResult> results) {
        return results.isEmpty() ? ConnectManager.EMPTY : results.get(0).mText;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getErrorStringId(int errorType, boolean endpointed) {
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
