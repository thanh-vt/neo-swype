package com.swype.android.intro;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.settings.HelpActivity;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;

/* JADX INFO: loaded from: classes.dex */
public class SwypeIntro extends Activity {
    static final /* synthetic */ boolean $assertionsDisabled;
    public static final String DEFAULT_VIDEO_NAME = "SwypeIntroVideo.mp4";
    private static final int DIALOG_ID_MISSING_VIDEO = 0;
    static final int[] VIDEO_LINK_PREFIX_IDS;
    private RetrieveYouTubeIDTask retrieveYouTubeIDTask = null;

    static {
        $assertionsDisabled = !SwypeIntro.class.desiredAssertionStatus();
        VIDEO_LINK_PREFIX_IDS = new int[]{R.string.tutorial_video_path_prefix1, R.string.tutorial_video_path_prefix2, R.string.tutorial_video_path_prefix3};
    }

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(1);
        setContentView(R.layout.intro);
        findViewById(R.id.video).setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.intro.SwypeIntro.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SwypeIntro.this.launchVideo();
            }
        });
        findViewById(R.id.help).setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.intro.SwypeIntro.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SwypeIntro.this.showHelp();
            }
        });
        findViewById(R.id.change_ime).setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.intro.SwypeIntro.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SwypeIntro.this.changeIME();
            }
        });
        this.retrieveYouTubeIDTask = (RetrieveYouTubeIDTask) getLastNonConfigurationInstance();
        if (this.retrieveYouTubeIDTask != null) {
            this.retrieveYouTubeIDTask.attach(this);
        }
    }

    @Override // android.app.Activity
    public void onResume() {
        int visible;
        super.onResume();
        String curInputMethodId = Settings.Secure.getString(getContentResolver(), "default_input_method");
        if (curInputMethodId.equals("com.swype.android.inputmethod/.SwypeInputMethod")) {
            visible = 8;
        } else {
            visible = 0;
        }
        findViewById(R.id.change_ime).setVisibility(visible);
        ((Button) findViewById(R.id.video)).setEnabled(this.retrieveYouTubeIDTask == null);
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id) {
        if (id == 0) {
            return new AlertDialog.Builder(this).setMessage(R.string.error_msg_video_not_found).setPositiveButton(android.R.string.ok, (DialogInterface.OnClickListener) null).create();
        }
        return null;
    }

    @Override // android.app.Activity
    public Object onRetainNonConfigurationInstance() {
        return this.retrieveYouTubeIDTask;
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (this.retrieveYouTubeIDTask != null) {
            this.retrieveYouTubeIDTask.detach();
            this.retrieveYouTubeIDTask = null;
        }
    }

    void retrieveYouTubeIDTaskFinished(String youTubeId) {
        boolean gotYouTubeId = false;
        String youtubeURI = ConnectManager.EMPTY;
        if (youTubeId != null) {
            youtubeURI = getString(R.string.youtube_header) + youTubeId;
            gotYouTubeId = true;
        }
        Intent intent = null;
        if (gotYouTubeId) {
            intent = new Intent("android.intent.action.VIEW", Uri.parse(youtubeURI));
            PackageManager pm = getPackageManager();
            if (pm.queryIntentActivities(intent, 65536).isEmpty()) {
                intent = null;
            }
        }
        if (intent == null) {
            intent = new Intent("android.intent.action.VIEW", Uri.parse(getString(R.string.video_url)));
        }
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Log.e(ConfigSetting.LOGTAG, "Exception starting YouTube video from SwypeIntro: " + ex.getMessage());
        }
        this.retrieveYouTubeIDTask = null;
    }

    protected void launchVideo() {
        String filename = DEFAULT_VIDEO_NAME;
        int indexOfQ = DEFAULT_VIDEO_NAME.indexOf(63);
        if (indexOfQ >= 0) {
            filename = DEFAULT_VIDEO_NAME.substring(0, indexOfQ);
        }
        String videoFullPath = null;
        int[] arr$ = VIDEO_LINK_PREFIX_IDS;
        for (int prefix_id : arr$) {
            String full_path = getString(prefix_id) + filename;
            File file = new File(full_path);
            if (file.exists()) {
                videoFullPath = full_path;
                break;
            }
        }
        if (videoFullPath != null) {
            try {
                Intent intent = new Intent(this, (Class<?>) TutorialVideo.class);
                intent.putExtra(TutorialVideo.VIDEO_PATH, videoFullPath);
                startActivity(intent);
                return;
            } catch (ActivityNotFoundException ex) {
                Log.e(ConfigSetting.LOGTAG, "Exception starting TutorialVideo from SwypeIntro: " + ex.getMessage());
                return;
            }
        }
        if (((SwypeApplication) getApplication()).isNetworkUp()) {
            if (!$assertionsDisabled && this.retrieveYouTubeIDTask != null) {
                throw new AssertionError();
            }
            this.retrieveYouTubeIDTask = new RetrieveYouTubeIDTask(this);
            this.retrieveYouTubeIDTask.execute(new Void[0]);
            return;
        }
        showDialog(0);
    }

    protected void showHelp() {
        startActivity(new Intent(this, (Class<?>) HelpActivity.class));
    }

    protected void changeIME() {
        InputMethodManager imm = (InputMethodManager) getSystemService("input_method");
        imm.showInputMethodPicker();
    }

    static class RetrieveYouTubeIDTask extends AsyncTask<Void, Void, String> {
        SwypeIntro introActivity;
        String videoURL;
        String youtubeHead;

        RetrieveYouTubeIDTask(SwypeIntro activity) {
            attach(activity);
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            if (this.introActivity != null) {
                ((Button) this.introActivity.findViewById(R.id.video)).setEnabled(false);
                this.videoURL = this.introActivity.getString(R.string.video_url);
                this.youtubeHead = this.introActivity.getString(R.string.youtube_pattern);
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(Void... params) {
            int indexEnd;
            if (this.videoURL == null || this.youtubeHead == null) {
                return null;
            }
            try {
                HttpClient lClient = new DefaultHttpClient();
                HttpGet lGetMethod = new HttpGet(this.videoURL);
                HttpResponse lResp = lClient.execute(lGetMethod);
                ByteArrayOutputStream lBOS = new ByteArrayOutputStream();
                lResp.getEntity().writeTo(lBOS);
                String lInfoStr = new String(lBOS.toString("UTF-8"));
                int indexStart = lInfoStr.indexOf(this.youtubeHead) + this.youtubeHead.length();
                if (indexStart >= 0 && indexStart < lInfoStr.length() && (indexEnd = lInfoStr.indexOf(38, indexStart)) >= 0) {
                    String youTubeID = lInfoStr.substring(indexStart, indexEnd);
                    return youTubeID;
                }
            } catch (ClientProtocolException e) {
                Log.e("SwypeIntro", "Exception: " + e.getMessage());
            } catch (IOException e2) {
                Log.e("SwypeIntro", "Exception: " + e2.getMessage());
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String youTubeId) {
            if (this.introActivity != null) {
                this.introActivity.retrieveYouTubeIDTaskFinished(youTubeId);
            }
        }

        void attach(SwypeIntro activity) {
            this.introActivity = activity;
        }

        void detach() {
            this.introActivity = null;
        }
    }
}
