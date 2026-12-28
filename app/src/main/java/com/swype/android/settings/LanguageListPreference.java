package com.swype.android.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.preference.ListPreference;
import android.util.AttributeSet;
import android.widget.ListAdapter;
import com.swype.android.inputmethod.R;

/* JADX INFO: loaded from: classes.dex */
public class LanguageListPreference extends ListPreference {
    public LanguageListPreference(Context context) {
        super(context);
    }

    public LanguageListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override // android.preference.ListPreference, android.preference.DialogPreference
    protected void onPrepareDialogBuilder(AlertDialog.Builder builder) {
        int index = findIndexOfValue(getValue());
        ListAdapter adapter = new LanguageListAdapter(getContext(), getEntries(), index, R.layout.language_item, android.R.id.text1, android.R.id.button1);
        builder.setAdapter(adapter, null);
        super.onPrepareDialogBuilder(builder);
    }
}
