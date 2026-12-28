package com.swype.android.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.widget.ListAdapter;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.inputmethod.SwypeDialog;
import com.swype.android.jni.SwypeCore;
import com.swype.android.service.SwypeConnect;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;

/* JADX INFO: loaded from: classes.dex */
public class LanguageChoiceList extends SwypeDialog {
    @Override // com.swype.android.inputmethod.SwypeDialog
    protected Dialog doCreateDialog(Context context) {
        SwypeApplication app = (SwypeApplication) context.getApplicationContext();
        String currentLanguage = app.getMessageLanguage(true);
        SwypeCore.LanguageList langList = getLanguageList(context);
        int numLangs = langList.langNames.length;
        List<CharSequence> entryList = new ArrayList<>();
        List<CharSequence> valueList = new ArrayList<>();
        for (int i = 0; i < numLangs; i++) {
            if (langList.isActive[i]) {
                entryList.add(langList.langDisplayNames[i]);
                valueList.add(langList.langNames[i]);
            }
        }
        int checkedItem = valueList.indexOf(currentLanguage);
        ListAdapter adapter = new LanguageListAdapter(context, (CharSequence[]) entryList.toArray(new CharSequence[0]), checkedItem, R.layout.language_item, android.R.id.text1, android.R.id.button1);
        DialogInterface.OnClickListener listener = new LanguageChoiceListener((CharSequence[]) valueList.toArray(new CharSequence[0]));
        return new AlertDialog.Builder(context).setTitle(R.string.pref_language_choice_list_title).setAdapter(adapter, listener).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).create();
    }

    private static class LanguageChoiceListener implements DialogInterface.OnClickListener {
        private final CharSequence[] langNames;

        public LanguageChoiceListener(CharSequence[] langNames) {
            this.langNames = langNames;
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialog, int which) {
            Context context = ((Dialog) dialog).getContext();
            SwypeApplication app = (SwypeApplication) context.getApplicationContext();
            app.setMessageLanguage(this.langNames[which].toString());
            dialog.dismiss();
        }
    }

    private SwypeCore.LanguageList getLanguageList(Context context) {
        SwypeApplication app = (SwypeApplication) context.getApplicationContext();
        SwypeCore.LanguageList langList = app.getSwypeCore().getSupportedLanguages();
        int numLangs = langList.langNames.length;
        TreeMap<String, String> t = new TreeMap<>(Collator.getInstance());
        int count = SwypeConnect.getInstalledLanguageCount(app);
        SwypeCore.LanguageList langList2 = new SwypeCore.LanguageList();
        if (count > 0) {
            for (int i = 0; i < numLangs; i++) {
                t.put(langList.langDisplayNames[i], langList.langNames[i]);
            }
            langList2.langDisplayNames = (String[]) t.keySet().toArray(new String[0]);
            langList2.langNames = (String[]) t.values().toArray(new String[0]);
            langList2.isActive = new boolean[numLangs];
            List<String> l = Arrays.asList(langList.langNames);
            for (int i2 = 0; i2 < langList2.langNames.length; i2++) {
                int position = l.indexOf(langList2.langNames[i2]);
                if (position >= 0) {
                    langList2.isActive[i2] = langList.isActive[position];
                }
            }
            return langList2;
        }
        return langList;
    }
}
