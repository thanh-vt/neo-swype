package com.swype.android.voice;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import com.swype.android.inputmethod.SwypeApplication;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class VoiceResultActivity extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        Handler h;
        super.onCreate(savedInstanceState);
        requestWindowFeature(1);
        List<String> list = getIntent().getStringArrayListExtra("android.speech.extra.RESULTS");
        if (!list.isEmpty() && (h = ((SwypeApplication) getApplication()).getHandler()) != null) {
            h.sendMessageDelayed(h.obtainMessage(20, list.get(0)), 500L);
        }
        finish();
    }
}
