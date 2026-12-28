package com.swype.android.voice;

import android.content.Context;
import android.graphics.drawable.AnimationDrawable;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.inputmethod.R;

/* JADX INFO: loaded from: classes.dex */
public class VoiceKeyboardView extends LinearLayout implements View.OnClickListener {
    private static final int CANCEL_TIMEOUT_MILLISECONDS = 3000;
    protected static final int MSG_CANCEL = 4;
    protected static final int MSG_ERROR = 3;
    protected static final int MSG_SET_TEXT = 0;
    protected static final int MSG_START_LISTENING = 1;
    protected static final int MSG_START_WORKING = 2;
    protected ImageView animation;
    private Handler handler;
    private VoiceKeyboardManager manager;
    protected TextView message;
    protected LinearLayout voiceButton;

    public VoiceKeyboardView(Context screen) {
        super(screen);
    }

    public VoiceKeyboardView(Context screen, AttributeSet attrs) {
        super(screen, attrs);
    }

    protected void init(VoiceKeyboardManager manager) {
        this.manager = manager;
        this.message = (TextView) findViewById(R.id.voice_message);
        this.animation = (ImageView) findViewById(R.id.voice_animation);
        this.voiceButton = (LinearLayout) findViewById(R.id.voice_button);
        if (this.voiceButton != null) {
            this.voiceButton.setOnClickListener(this);
        }
        this.handler = new Handler() { // from class: com.swype.android.voice.VoiceKeyboardView.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case 0:
                        VoiceKeyboardView.this.message.setText((String) msg.obj);
                        break;
                    case 1:
                        String messageText = VoiceKeyboardView.this.getResources().getString(R.string.voice_listening);
                        String langCode = VoiceKeyboardView.this.manager.getActiveLangCode();
                        if (langCode != null) {
                            messageText = String.format("%s (%s)", messageText, langCode.replace("_", XMLResultsHandler.SEP_HYPHEN).toUpperCase());
                        }
                        VoiceKeyboardView.this.message.setText(messageText);
                        VoiceKeyboardView.this.animation.setImageResource(R.drawable.voice_listening_animation);
                        AnimationDrawable anim = (AnimationDrawable) VoiceKeyboardView.this.animation.getDrawable();
                        if (anim != null) {
                            anim.start();
                        }
                        break;
                    case 2:
                        VoiceKeyboardView.this.message.setText(R.string.voice_working);
                        VoiceKeyboardView.this.animation.setImageResource(R.drawable.voice_working_animation);
                        ((AnimationDrawable) VoiceKeyboardView.this.animation.getDrawable()).start();
                        break;
                    case 3:
                        VoiceKeyboardView.this.message.setText((String) msg.obj);
                        VoiceKeyboardView.this.animation.setImageResource(R.drawable.voice_not_ready);
                        sendMessageDelayed(obtainMessage(4), 3000L);
                        break;
                    case 4:
                        VoiceKeyboardView.this.cancel();
                        break;
                }
            }
        };
        requestFocus();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() == R.id.voice_button) {
            cancel();
        }
    }

    @Override // android.view.View
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == 8) {
            cancel();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        cancel();
    }

    protected void setMessage(String message) {
        this.handler.sendMessage(this.handler.obtainMessage(0, message));
    }

    protected void setPreparing() {
        this.message.setText(R.string.voice_not_ready);
        this.animation.setImageResource(R.drawable.voice_not_ready);
    }

    protected void setListening() {
        this.handler.sendMessage(this.handler.obtainMessage(1));
    }

    protected void setWorking() {
        this.handler.sendMessage(this.handler.obtainMessage(2));
    }

    protected void setError(String error) {
        this.handler.sendMessage(this.handler.obtainMessage(3, error));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancel() {
        this.manager.cancel();
        this.handler.removeMessages(4);
        this.handler.removeMessages(3);
    }
}
