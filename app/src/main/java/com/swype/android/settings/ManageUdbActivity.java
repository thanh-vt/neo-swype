package com.swype.android.settings;

import android.app.Activity;
import android.app.ListActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ManageUdbActivity extends ListActivity implements Handler.Callback, SwypeCore.UserDictionaryCallback {
    protected static final int MSG = 0;
    protected static final int REQUEST_ADD = 1;
    protected static final int REQUEST_DELETE = 3;
    protected static final int REQUEST_EDIT = 2;
    protected static final int REQUEST_NONE = 0;
    protected static final int STATE_INIT = 0;
    protected static final int STATE_LOADED = 2;
    protected static final int STATE_LOADING = 1;
    protected View addButton;
    protected SwypeCore core;
    protected View deleteButton;
    protected Handler handler;
    protected String lastWordTriedToAdd = ConnectManager.EMPTY;
    protected boolean startedActivity;
    protected int state;

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(5);
        setContentView(R.layout.udbmanager);
        this.core = ((SwypeApplication) getApplication()).getSwypeCore();
        this.core.registerUserDictionaryCallback(this);
        this.handler = new Handler(this);
        this.state = 0;
        WordListAdapter adapter = new WordListAdapter();
        List<String> words = (List) getLastNonConfigurationInstance();
        if (words != null) {
            this.state = 2;
            adapter.addAll(words);
        }
        setListAdapter(adapter);
        this.addButton = findViewById(android.R.id.button1);
        this.addButton.setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.settings.ManageUdbActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ManageUdbActivity.this.startAddWordActivity();
            }
        });
        this.deleteButton = findViewById(android.R.id.button2);
        this.deleteButton.setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.settings.ManageUdbActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ManageUdbActivity.this.startDeleteWordsActivity();
            }
        });
        enableDeleteButton();
    }

    protected void enableAddButton() {
        boolean enabled = true;
        String lang = this.core.getMessageLanguage();
        if (lang != null) {
            String lang2 = lang.toLowerCase();
            String[] arr$ = {"chinese", "japanese"};
            for (String s : arr$) {
                if (lang2.indexOf(s) != -1) {
                    enabled = false;
                    break;
                }
            }
        }
        this.addButton.setEnabled(enabled);
    }

    protected void enableDeleteButton() {
        this.deleteButton.setEnabled(!getListAdapter().isEmpty());
    }

    @Override // android.app.ListActivity
    protected void onListItemClick(ListView l, View v, int position, long id) {
        if (this.addButton.isEnabled()) {
            startEditWordActivity(getWordListAdapter().getItem(position));
        }
    }

    @Override // android.app.Activity
    protected void onRestart() {
        super.onRestart();
        if (this.state == 2) {
            this.state = 0;
        }
    }

    @Override // android.app.Activity
    protected void onStart() {
        super.onStart();
        startCore();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        if (this.state == 0) {
            this.state = 1;
            setProgressBarIndeterminateVisibility(true);
            this.core.findUserWords(ConnectManager.EMPTY);
        } else if (this.state == 2) {
            setProgressBarIndeterminateVisibility(false);
        }
        enableAddButton();
    }

    @Override // android.app.Activity
    protected void onStop() {
        super.onStop();
        stopCore();
        this.startedActivity = false;
    }

    @Override // android.app.ListActivity, android.app.Activity
    protected void onDestroy() {
        this.core.registerUserDictionaryCallback(null);
        this.handler.removeMessages(0);
        super.onDestroy();
    }

    private void startCore() {
        this.core.onCreateDefault();
    }

    private void stopCore() {
        this.core.onDestroy();
    }

    @Override // android.app.Activity
    public Object onRetainNonConfigurationInstance() {
        if (this.state == 2) {
            return getWordListAdapter().getWords();
        }
        return null;
    }

    protected void startAddWordActivity() {
        startActivityForResult(Editor.class, (Intent) null, 1);
    }

    protected void startEditWordActivity(String word) {
        Intent data = new Intent().putExtra("word", word);
        startActivityForResult(Editor.class, data, 2);
    }

    protected void startDeleteWordsActivity() {
        ArrayList<String> words = getWordListAdapter().getWords();
        Intent data = new Intent().putStringArrayListExtra("words", words);
        startActivityForResult(SelectUdbWordsActivity.class, data, 3);
    }

    private void startActivityForResult(Class<? extends Activity> clazz, Intent data, int requestCode) {
        if (!this.startedActivity) {
            this.startedActivity = true;
            Intent intent = new Intent(this, clazz);
            if (data != null) {
                intent.putExtras(data);
            }
            startActivityForResult(intent, requestCode);
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(final int requestCode, final int resultCode, final Intent data) {
        this.handler.obtainMessage(0, new Runnable() { // from class: com.swype.android.settings.ManageUdbActivity.3
            @Override // java.lang.Runnable
            public void run() {
                ManageUdbActivity.this.handleActivityResult(requestCode, resultCode, data);
            }
        }).sendToTarget();
        this.startedActivity = false;
    }

    @Override // com.swype.android.jni.SwypeCore.UserDictionaryCallback
    public void onFoundUserWords(final String[] words) {
        this.handler.obtainMessage(0, new Runnable() { // from class: com.swype.android.settings.ManageUdbActivity.4
            @Override // java.lang.Runnable
            public void run() {
                ManageUdbActivity.this.handleFoundUserWords(words);
            }
        }).sendToTarget();
    }

    @Override // com.swype.android.jni.SwypeCore.UserDictionaryCallback
    public void onUserWordsAdded(final String[] words) {
        this.handler.obtainMessage(0, new Runnable() { // from class: com.swype.android.settings.ManageUdbActivity.5
            @Override // java.lang.Runnable
            public void run() {
                ManageUdbActivity.this.handleUserWordsAdded(words);
            }
        }).sendToTarget();
    }

    @Override // com.swype.android.jni.SwypeCore.UserDictionaryCallback
    public void onUserWordDeleted(final String word) {
        this.handler.obtainMessage(0, new Runnable() { // from class: com.swype.android.settings.ManageUdbActivity.6
            @Override // java.lang.Runnable
            public void run() {
                ManageUdbActivity.this.handleUserWordDeleted(word);
            }
        }).sendToTarget();
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message msg) {
        switch (msg.what) {
            case 0:
                ((Runnable) msg.obj).run();
                return true;
            default:
                return false;
        }
    }

    protected void handleFoundUserWords(String[] words) {
        if (this.state == 1) {
            setProgressBarVisibility(false);
            setProgressBarIndeterminateVisibility(false);
            getWordListAdapter().clear();
        }
        getWordListAdapter().addAll(filter(words));
        enableDeleteButton();
        this.state = 2;
    }

    protected void handleActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case 1:
                if (resultCode == -1) {
                    String word = data.getStringExtra("word");
                    if (word.length() > 0) {
                        addWords(word);
                    }
                }
                break;
            case 2:
                if (resultCode == -1) {
                    String original = data.getStringExtra("original");
                    replaceWord(original, data.getStringExtra("word"));
                }
                break;
            case 3:
                if (resultCode == -1) {
                    String[] words = data.getStringArrayExtra("words");
                    deleteWords(words);
                }
                break;
        }
    }

    private void addWords(String text) {
        this.lastWordTriedToAdd = text;
        this.core.addUserWord(text);
    }

    private void deleteWords(String[] words) {
        for (String word : words) {
            this.core.deleteUserWord(word);
        }
    }

    private void replaceWord(String originalWord, String newWord) {
        this.lastWordTriedToAdd = newWord;
        this.core.replaceUserWord(originalWord, newWord);
    }

    protected void handleUserWordsAdded(String[] words) {
        if (words.length == 0) {
            String toastText = getResources().getString(R.string.pref_udb_word_exists, this.lastWordTriedToAdd);
            Toast toast = Toast.makeText(this, toastText, 1);
            toast.setGravity(17, 0, 0);
            toast.show();
        } else {
            for (String word : filter(words)) {
                getWordListAdapter().add(word);
            }
            enableDeleteButton();
        }
        this.lastWordTriedToAdd = null;
    }

    private static List<String> filter(String[] words) {
        List<String> list = new ArrayList<>(words.length);
        for (String word : words) {
            if (word.length() == 2) {
                word = word.trim();
            }
            list.add(word);
        }
        return list;
    }

    protected void handleUserWordDeleted(String word) {
        getWordListAdapter().remove(word);
        enableDeleteButton();
    }

    protected WordListAdapter getWordListAdapter() {
        return (WordListAdapter) getListAdapter();
    }

    protected class WordListAdapter extends BaseAdapter {
        protected final Comparator<String> comparator = new WordListComparator();
        protected final ArrayList<String> words = new ArrayList<>();

        public WordListAdapter() {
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
                convertView = ManageUdbActivity.this.getLayoutInflater().inflate(android.R.layout.simple_list_item_1, parent, false);
                TextView label = (TextView) convertView.findViewById(android.R.id.text1);
                convertView.setTag(label);
            }
            TextView label2 = (TextView) convertView.getTag();
            String word = this.words.get(position);
            label2.setText(word);
            return convertView;
        }

        protected int getPosition(String word) {
            return Collections.binarySearch(this.words, word, this.comparator);
        }

        public void addAll(Collection<String> collection) {
            if (this.words.addAll(collection)) {
                Collections.sort(this.words, this.comparator);
                notifyDataSetChanged();
            }
        }

        public void add(String word) {
            int position = getPosition(word);
            if (position < 0) {
                this.words.add(-(position + 1), word);
                notifyDataSetChanged();
            }
        }

        public void remove(String word) {
            int position = getPosition(word);
            if (position >= 0) {
                remove(position);
            }
        }

        public void remove(int position) {
            this.words.remove(position);
            notifyDataSetChanged();
        }

        public void clear() {
            this.words.clear();
            notifyDataSetChanged();
        }

        public ArrayList<String> getWords() {
            return this.words;
        }
    }

    public static class WordListComparator implements Comparator<String> {
        private final Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;

        @Override // java.util.Comparator
        public int compare(String s1, String s2) {
            int comp = this.ci.compare(s1, s2);
            return comp != 0 ? comp : s1.compareTo(s2);
        }
    }

    public static class Editor extends Activity implements InputFilter, TextWatcher {
        protected String original;
        protected View saveButton;

        @Override // android.app.Activity
        public void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.udb_edit);
            EditText edit = (EditText) findViewById(android.R.id.edit);
            this.original = getIntent().getStringExtra("word");
            if (this.original != null) {
                edit.setText(this.original);
                edit.setSelection(this.original.length());
            }
            this.saveButton = findViewById(android.R.id.button1);
            this.saveButton.setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.settings.ManageUdbActivity.Editor.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    EditText edit2 = (EditText) Editor.this.findViewById(android.R.id.edit);
                    String word = edit2.getText().toString();
                    Intent data = new Intent().putExtra("word", word);
                    if (Editor.this.original != null) {
                        data.putExtra("original", Editor.this.original);
                    }
                    Editor.this.setResult(-1, data);
                    Editor.this.finish();
                }
            });
            findViewById(android.R.id.button2).setOnClickListener(new View.OnClickListener() { // from class: com.swype.android.settings.ManageUdbActivity.Editor.2
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Editor.this.setResult(0);
                    Editor.this.finish();
                }
            });
            this.saveButton.setEnabled(false);
            edit.setFilters(new InputFilter[]{this, new InputFilter.LengthFilter(32)});
            edit.addTextChangedListener(this);
        }

        @Override // android.text.InputFilter
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            for (int i = start; i < end; i++) {
                if (Character.isWhitespace(source.charAt(i))) {
                    return ConnectManager.EMPTY;
                }
            }
            return null;
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable s) {
            boolean enable = (s.length() == 0 || s.toString().equals(this.original)) ? false : true;
            this.saveButton.setEnabled(enable);
        }
    }
}
