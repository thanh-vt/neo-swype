package com.swype.android.settings;

import android.content.Context;
import android.preference.Preference;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.swype.android.inputmethod.R;

/* JADX INFO: loaded from: classes.dex */
public class ProgressBarPreference extends Preference {
    private String lastLabel;
    private int lastReqMax;
    private int lastReqProgress;
    private TextView mLabel;
    private ProgressBar mProgressBar;
    private SettingsStore mStore;

    public interface SettingsStore {
        int getMax(String str);

        int getProgress(String str);
    }

    public ProgressBarPreference(Context context) {
        super(context);
        this.lastReqProgress = -1;
        this.lastReqMax = -1;
        this.mStore = null;
    }

    public ProgressBarPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.lastReqProgress = -1;
        this.lastReqMax = -1;
        this.mStore = null;
    }

    public ProgressBarPreference(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.lastReqProgress = -1;
        this.lastReqMax = -1;
        this.mStore = null;
    }

    @Override // android.preference.Preference
    protected View onCreateView(ViewGroup parent) {
        LayoutInflater li = (LayoutInflater) getContext().getApplicationContext().getSystemService("layout_inflater");
        View myLayout = li.inflate(R.layout.progressbarpreference, (ViewGroup) null, false);
        ((ViewGroup) myLayout.findViewById(R.id.preference_super_container)).addView(super.onCreateView(parent));
        this.mProgressBar = (ProgressBar) myLayout.findViewById(R.id.preference_progress_bar);
        this.mLabel = (TextView) myLayout.findViewById(R.id.preference_progress_label);
        if (this.mStore != null) {
            this.lastReqProgress = this.mStore.getProgress(getKey());
            this.lastReqMax = this.mStore.getMax(getKey());
        }
        if (this.lastReqProgress > -1) {
            this.mProgressBar.setProgress(this.lastReqProgress);
        }
        if (this.lastReqMax > -1) {
            this.mProgressBar.setMax(this.lastReqMax);
        }
        if (this.lastLabel != null) {
            this.mLabel.setText(this.lastLabel);
        }
        return myLayout;
    }

    public void setProgress(int value) {
        if (this.mProgressBar != null) {
            this.mProgressBar.setProgress(value);
        } else {
            this.lastReqProgress = value;
        }
    }

    public void setMax(int value) {
        if (this.mProgressBar != null) {
            int savedprogress = this.mProgressBar.getProgress();
            this.mProgressBar.setMax(0);
            this.mProgressBar.setMax(value);
            this.mProgressBar.setProgress(savedprogress);
            return;
        }
        this.lastReqMax = value;
    }

    public void setLabel(String text) {
        if (this.lastLabel != null) {
            this.mLabel.setText(text);
        } else {
            this.lastLabel = text;
        }
    }

    public void setStore(SettingsStore store) {
        this.mStore = store;
    }
}
