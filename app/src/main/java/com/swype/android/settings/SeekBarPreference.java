package com.swype.android.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.TypedArray;
import android.os.Parcel;
import android.os.Parcelable;
import android.preference.DialogPreference;
import android.preference.Preference;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;
import com.swype.android.widget.Themes;

/* JADX INFO: loaded from: classes.dex */
public class SeekBarPreference extends DialogPreference {
    private Context context;
    private int currentValue;
    private TextView label;
    private String maxLabel;
    private int maxValue;
    private String minLabel;
    private int minValue;
    private SeekBar seekbarControl;
    private boolean showValue;
    private String valueSubLabel;

    public SeekBarPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        TypedArray a = this.context.obtainStyledAttributes(attrs, R.styleable.SeekBarPreference);
        this.minValue = a.getInteger(2, 0);
        this.maxValue = a.getInt(3, 100);
        this.minLabel = a.getString(0);
        this.maxLabel = a.getString(1);
        this.showValue = a.getBoolean(4, false);
        this.valueSubLabel = a.getString(5);
        if (this.valueSubLabel == null) {
            this.valueSubLabel = ConnectManager.EMPTY;
        }
        a.recycle();
    }

    @Override // android.preference.DialogPreference
    protected void onPrepareDialogBuilder(AlertDialog.Builder builder) {
        SwypeApplication app = (SwypeApplication) getContext().getApplicationContext();
        SwypeCore core = app.getSwypeCore();
        View view = LayoutInflater.from(this.context).inflate(R.layout.seekbarlayout, (ViewGroup) null);
        builder.setView(view);
        TextView labelTextView = (TextView) view.findViewById(R.id.leftLabel);
        labelTextView.setText(this.minLabel);
        Themes.setSeekbarTextColor(labelTextView, core);
        TextView labelTextView2 = (TextView) view.findViewById(R.id.rightLabel);
        labelTextView2.setText(this.maxLabel);
        Themes.setSeekbarTextColor(labelTextView2, core);
        this.seekbarControl = (SeekBar) view.findViewById(R.id.seekbar);
        this.seekbarControl.setMax(this.maxValue - this.minValue);
        this.label = (TextView) view.findViewById(R.id.valueLabel);
        Themes.setSeekbarTextColor(this.label, core);
        if (!this.showValue) {
            this.label.setVisibility(8);
        } else {
            this.seekbarControl.setOnSeekBarChangeListener(new ValueListener());
        }
        setValue(app.getSettingsManager().getIntValueByKey(getKey()));
        super.onPrepareDialogBuilder(builder);
    }

    private void setValue(int preferenceValue) {
        this.currentValue = preferenceValue;
        int uiValue = valuePref2UI(preferenceValue);
        this.seekbarControl.setProgress(uiValue);
        this.label.setText(this.currentValue + XMLResultsHandler.SEP_SPACE + this.valueSubLabel);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int valueUI2Pref(int value) {
        return this.minValue + value;
    }

    private int valuePref2UI(int value) {
        return value - this.minValue;
    }

    @Override // android.preference.DialogPreference
    protected void onDialogClosed(boolean positiveResult) {
        if (positiveResult) {
            this.currentValue = valueUI2Pref(this.seekbarControl.getProgress());
            persistInt(this.currentValue);
        }
    }

    @Override // android.preference.Preference
    protected Object onGetDefaultValue(TypedArray a, int index) {
        return Integer.valueOf(a.getInteger(index, 0));
    }

    @Override // android.preference.Preference
    protected void onSetInitialValue(boolean restoreValue, Object defaultValue) {
        if (restoreValue) {
            this.currentValue = getPersistedInt(this.currentValue);
        } else {
            persistInt(this.currentValue);
        }
    }

    @Override // android.preference.DialogPreference, android.preference.Preference
    protected Parcelable onSaveInstanceState() {
        Parcelable superState = super.onSaveInstanceState();
        if (isPersistent()) {
            return superState;
        }
        SavedState myState = new SavedState(superState);
        myState.value = this.currentValue;
        return myState;
    }

    @Override // android.preference.DialogPreference, android.preference.Preference
    protected void onRestoreInstanceState(Parcelable state) {
        if (!state.getClass().equals(SavedState.class)) {
            super.onRestoreInstanceState(state);
            return;
        }
        SavedState myState = (SavedState) state;
        super.onRestoreInstanceState(myState.getSuperState());
        this.currentValue = myState.value;
        notifyChanged();
    }

    private static class SavedState extends Preference.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.swype.android.settings.SeekBarPreference.SavedState.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState createFromParcel(Parcel in) {
                return new SavedState(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState[] newArray(int size) {
                return new SavedState[size];
            }
        };
        int value;

        public SavedState(Parcel source) {
            super(source);
            this.value = source.readInt();
        }

        @Override // android.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            super.writeToParcel(dest, flags);
            dest.writeInt(this.value);
        }

        public SavedState(Parcelable superState) {
            super(superState);
        }
    }

    private class ValueListener implements SeekBar.OnSeekBarChangeListener {
        private ValueListener() {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            SeekBarPreference.this.label.setText(SeekBarPreference.this.valueUI2Pref(progress) + XMLResultsHandler.SEP_SPACE + SeekBarPreference.this.valueSubLabel);
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }
}
