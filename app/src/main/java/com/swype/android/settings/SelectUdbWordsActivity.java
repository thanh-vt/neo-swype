package com.swype.android.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ListActivity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Checkable;
import android.widget.CheckedTextView;
import android.widget.ListView;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.R;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class SelectUdbWordsActivity extends ListActivity {
    protected static final int DIALOG_CONFIRM_DELETE = 0;
    protected View deleteButton;
    protected Checkable selector;

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.udb_delete);
        List<String> words = getIntent().getStringArrayListExtra("words");
        Set<String> checked = (Set) getLastNonConfigurationInstance();
        if (checked == null) {
            checked = new HashSet<>();
        }
        setListAdapter(new WordListAdapter(words, checked));
        this.selector = (Checkable) findViewById(android.R.id.text1);
        ((View) this.selector).setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.settings.SelectUdbWordsActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SelectUdbWordsActivity.this.selector.toggle();
                SelectUdbWordsActivity.this.getWordListAdapter().checkAll(SelectUdbWordsActivity.this.selector.isChecked());
                SelectUdbWordsActivity.this.updateControls();
            }
        });
        this.deleteButton = findViewById(android.R.id.button1);
        this.deleteButton.setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.settings.SelectUdbWordsActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SelectUdbWordsActivity.this.showDialog(0);
            }
        });
        findViewById(android.R.id.button2).setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.settings.SelectUdbWordsActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SelectUdbWordsActivity.this.setResult(0);
                SelectUdbWordsActivity.this.finish();
            }
        });
        updateControls();
    }

    @Override // android.app.ListActivity
    protected void onListItemClick(ListView l, View v, int position, long id) {
        getWordListAdapter().toggle(position);
        updateControls();
    }

    @Override // android.app.Activity
    public Object onRetainNonConfigurationInstance() {
        return getWordListAdapter().getChecked();
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id) {
        switch (id) {
            case 0:
                return new AlertDialog.Builder(this).setTitle(R.string.dlg_delete_udb_words_title).setIcon(R.drawable.warning).setMessage(ConnectManager.EMPTY).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.swype.android.settings.SelectUdbWordsActivity.4
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        SelectUdbWordsActivity.this.deleteCheckedWords();
                    }
                }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).create();
            default:
                return null;
        }
    }

    @Override // android.app.Activity
    protected void onPrepareDialog(int id, Dialog dialog) {
        String msg;
        super.onPrepareDialog(id, dialog);
        switch (id) {
            case 0:
                AlertDialog alert = (AlertDialog) dialog;
                int size = getWordListAdapter().getChecked().size();
                if (size == 1) {
                    msg = getString(R.string.dlg_delete_one_udb_word);
                } else {
                    msg = getString(R.string.dlg_delete_some_udb_words, new Object[]{Integer.valueOf(size)});
                }
                alert.setMessage(msg);
                break;
        }
    }

    protected void deleteCheckedWords() {
        Set<String> checked = getWordListAdapter().getChecked();
        Intent data = new Intent();
        data.putExtra("words", (String[]) checked.toArray(new String[0]));
        setResult(-1, data);
        finish();
    }

    protected void updateControls() {
        WordListAdapter adapter = getWordListAdapter();
        this.deleteButton.setEnabled(adapter.isAnyWordChecked());
        this.selector.setChecked(adapter.isEveryWordChecked());
    }

    protected WordListAdapter getWordListAdapter() {
        return (WordListAdapter) getListAdapter();
    }

    protected class WordListAdapter extends BaseAdapter {
        protected final Set<String> checked;
        protected final List<String> words;

        public WordListAdapter(List<String> words, Set<String> checked) {
            this.words = words;
            this.checked = checked;
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.words.size();
        }

        @Override // android.widget.Adapter
        public String getItem(int position) {
            return this.words.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = SelectUdbWordsActivity.this.getLayoutInflater().inflate(R.layout.udb_list_item, parent, false);
                convertView.setTag((CheckedTextView) convertView.findViewById(android.R.id.text1));
            }
            CheckedTextView label = (CheckedTextView) convertView.getTag();
            String word = this.words.get(position);
            label.setText(word);
            label.setChecked(this.checked.contains(word));
            return convertView;
        }

        public void toggle(int position) {
            String word = this.words.get(position);
            if (this.checked.contains(word)) {
                this.checked.remove(word);
            } else {
                this.checked.add(word);
            }
            notifyDataSetChanged();
        }

        public void checkAll(boolean selected) {
            if (selected) {
                this.checked.addAll(this.words);
            } else {
                this.checked.clear();
            }
            notifyDataSetChanged();
        }

        public Set<String> getChecked() {
            return this.checked;
        }

        public boolean isAnyWordChecked() {
            return !this.checked.isEmpty();
        }

        public boolean isEveryWordChecked() {
            return this.checked.size() == this.words.size();
        }
    }
}
