package com.swype.android.connect.settings;

import android.app.ListActivity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckedTextView;
import android.widget.ListView;
import android.widget.TextView;
import com.swype.android.connect.manager.LanguageManager;
import com.swype.android.inputmethod.R;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbstractLanguagesActivity extends ListActivity {
    private LanguageListAdapter adapter;

    protected abstract String[] getInitialLanguageSet();

    protected abstract void onItemClicked();

    protected void updateLanguageList() {
        this.adapter = new LanguageListAdapter();
        String[] languages = getInitialLanguageSet();
        if (languages != null) {
            this.adapter.loadDisplayLanguageMap();
            for (String lang : languages) {
                this.adapter.add(lang);
            }
        }
        setListAdapter(this.adapter);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.languagemanager);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
    }

    @Override // android.app.ListActivity
    protected void onListItemClick(ListView l, View v, int position, long id) {
        CheckedTextView textView = (CheckedTextView) v;
        boolean check = !textView.isChecked();
        textView.setChecked(check);
        if (this.adapter != null) {
            this.adapter.setCheck(position, check);
        }
        onItemClicked();
    }

    protected int getSelectedLanguagesCount() {
        int count = 0;
        LanguageListAdapter adapter = (LanguageListAdapter) getListAdapter();
        for (int i = adapter.getCount() - 1; i >= 0; i--) {
            if (adapter.getCheck(i)) {
                count++;
            }
        }
        return count;
    }

    protected class LanguageListAdapter extends BaseAdapter {
        protected final Comparator<String> comparator = new LanguageListComparator();
        protected final ArrayList<String> languageKeys = new ArrayList<>();
        protected final ArrayList<String> languageDisplay = new ArrayList<>();
        protected final HashMap<String, Boolean> checkedLangs = new HashMap<>();
        protected HashMap<String, String> langCodeToDisplayNameMap = new HashMap<>();
        protected HashMap<String, String> displayNameToLangCodeMap = new HashMap<>();

        public LanguageListAdapter() {
            loadDisplayLanguageMap();
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.languageKeys.size();
        }

        @Override // android.widget.Adapter
        public String getItem(int position) {
            return this.languageDisplay.get(position) == null ? this.languageKeys.get(position) : this.languageDisplay.get(position);
        }

        public String getLanguageKey(int position) {
            return this.displayNameToLangCodeMap.get(this.languageDisplay.get(position));
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = AbstractLanguagesActivity.this.getLayoutInflater().inflate(android.R.layout.simple_list_item_multiple_choice, parent, false);
                convertView.setTag((TextView) convertView.findViewById(android.R.id.text1));
            }
            CheckedTextView label = (CheckedTextView) convertView.getTag();
            String lang = getItem(position);
            label.setText(lang);
            label.setChecked(getCheck(position));
            return convertView;
        }

        public boolean getCheck(int position) {
            String disp = this.languageDisplay.get(position);
            String lang = this.displayNameToLangCodeMap.get(disp);
            if (this.checkedLangs.get(lang) == null) {
                return false;
            }
            return this.checkedLangs.get(lang).booleanValue();
        }

        public void setCheck(int position, boolean check) {
            this.checkedLangs.put(this.displayNameToLangCodeMap.get(this.languageDisplay.get(position)), Boolean.valueOf(check));
        }

        protected int getPosition(String lang) {
            return Collections.binarySearch(this.languageDisplay, this.langCodeToDisplayNameMap.get(lang), Collator.getInstance());
        }

        public void addAll(Collection<String> collection) {
            loadDisplayLanguageMap();
            for (String lang : collection) {
                this.languageKeys.add(lang);
                this.languageDisplay.add(this.langCodeToDisplayNameMap.get(lang));
                this.checkedLangs.put(lang, false);
            }
            Collections.sort(this.languageDisplay, Collator.getInstance());
            notifyDataSetChanged();
        }

        public void add(String lang) {
            int position = getPosition(lang);
            if (position < 0) {
                this.languageKeys.add(-(position + 1), lang);
                this.languageDisplay.add(-(position + 1), this.langCodeToDisplayNameMap.get(lang));
                this.checkedLangs.put(lang, false);
                Collections.sort(this.languageDisplay, Collator.getInstance());
                notifyDataSetChanged();
            }
        }

        public void remove(String lang) {
            int position = getPosition(lang);
            if (position >= 0) {
                remove(position);
            }
        }

        public void remove(int position) {
            this.languageKeys.remove(position);
            this.languageDisplay.remove(position);
            notifyDataSetChanged();
        }

        public void clear() {
            this.languageKeys.clear();
            this.languageDisplay.clear();
            notifyDataSetChanged();
        }

        public ArrayList<String> getLanguages() {
            return this.languageKeys;
        }

        public void loadDisplayLanguageMap() {
            if (this.langCodeToDisplayNameMap.size() <= 0 && LanguageManager.isLanguageListReady(AbstractLanguagesActivity.this.getApplicationContext())) {
                this.langCodeToDisplayNameMap = LanguageManager.getAvailableLanguages(AbstractLanguagesActivity.this.getApplicationContext());
                for (Map.Entry<String, String> entry : this.langCodeToDisplayNameMap.entrySet()) {
                    this.displayNameToLangCodeMap.put(entry.getValue(), entry.getKey());
                }
            }
        }
    }

    public static class LanguageListComparator implements Comparator<String> {
        private final Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;

        @Override // java.util.Comparator
        public int compare(String s1, String s2) {
            int comp = this.ci.compare(s1, s2);
            return comp != 0 ? comp : s1.compareTo(s2);
        }
    }
}
