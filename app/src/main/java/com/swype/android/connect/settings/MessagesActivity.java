package com.swype.android.connect.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ListActivity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.AdapterView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.manager.MessageManager;
import com.swype.android.connect.util.Logger;
import com.swype.android.inputmethod.R;
import java.lang.ref.WeakReference;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/* JADX INFO: loaded from: classes.dex */
public class MessagesActivity extends ListActivity {
    private static final int EDIT_MESSAGE_DIALOG = 1;
    private static final int MESSAGE_REFRESH_LIST = 0;
    private SimpleAdapter adapter;
    private ArrayList<HashMap<String, String>> messageList = new ArrayList<>();
    private MessageHandler handler = new MessageHandler(this);
    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() { // from class: com.swype.android.connect.settings.MessagesActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            MessagesActivity.this.loadMessages();
        }
    };
    private IntentFilter filter = new IntentFilter(ConnectClient.RECEIVED_MESSAGES_INTENT);
    private AdapterView.OnItemClickListener listener = new AdapterView.OnItemClickListener() { // from class: com.swype.android.connect.settings.MessagesActivity.2
        @Override // android.widget.AdapterView.OnItemClickListener
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            Logger.d("onItemClick() " + id + " : " + R.id.ml_header);
            if (position == 0) {
                Logger.d("position 0");
                MessagesActivity.this.handler.sendMessage(MessagesActivity.this.handler.obtainMessage(0));
                return;
            }
            HashMap<String, String> item = (HashMap) parent.getItemAtPosition(position);
            String messageId = item.get("messageId");
            Bundle b = new Bundle();
            b.putString("messageId", messageId);
            b.putString("subject", item.get("subject"));
            b.putString("body", item.get("body"));
            b.putString("timestamp", item.get("timestamp"));
            MessagesActivity.this.removeDialog(1);
            MessagesActivity.this.showDialog(1, b);
        }
    };

    private static class MessageHandler extends Handler {
        private WeakReference<MessagesActivity> activity;

        public MessageHandler(MessagesActivity ref) {
            this.activity = new WeakReference<>(ref);
        }

        public void stop() {
            this.activity.clear();
            for (int i = 0; i <= 0; i++) {
                removeMessages(i);
            }
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            this.activity.get().handleMessage(msg);
        }
    }

    public void handleMessage(Message msg) {
        Logger.d("handleMessage()" + msg.what);
        switch (msg.what) {
            case 0:
                Logger.d("case MESSAGE_REFRESH_LIST");
                Intent i = new Intent(ConnectClient.REFRESH_CONNECTION_INTENT);
                i.setPackage(getPackageName());
                startService(i);
                loadMessages();
                break;
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        unregisterReceiver(this.mMessageReceiver);
        super.onPause();
    }

    @Override // android.app.ListActivity, android.app.Activity
    protected void onDestroy() {
        this.handler.stop();
        super.onDestroy();
    }

    @Override // android.app.Activity
    protected void onResume() {
        registerReceiver(this.mMessageReceiver, this.filter);
        super.onResume();
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadMessages();
        setTitle(R.string.pref_messages_title);
        View v = getLayoutInflater().inflate(R.layout.message_list_header, (ViewGroup) null);
        getListView().addHeaderView(v);
        this.adapter = new SimpleAdapter(getApplicationContext(), this.messageList, R.layout.message_list_item, new String[]{"subject", "timestamp"}, new int[]{R.id.subject, R.id.timestamp});
        setListAdapter(this.adapter);
        getListView().setOnItemClickListener(this.listener);
    }

    @Override // android.app.Activity
    protected Dialog onCreateDialog(int id, final Bundle args) {
        switch (id) {
            case 1:
                AlertDialog.Builder alert = new AlertDialog.Builder(this);
                View v = getLayoutInflater().inflate(R.layout.message_view, (ViewGroup) null);
                WebView body = (WebView) v.findViewById(R.id.message_body);
                if (args.getString("body") != null && !ConnectManager.EMPTY.equals(args.getString("body"))) {
                    body.setBackgroundResource(R.drawable.message_body_background);
                    body.loadData(args.getString("body"), "text/html", "utf-8");
                } else {
                    body.setVisibility(8);
                }
                TextView subject = (TextView) v.findViewById(R.id.message_subject);
                TextView time = (TextView) v.findViewById(R.id.message_time);
                subject.setText(args.getString("subject"));
                time.setText(args.getString("timestamp"));
                Dialog dialog = alert.setView(v).setTitle(R.string.pref_messages_dlg_title).setPositiveButton(R.string.pref_messages_dlg_delete, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.MessagesActivity.4
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog2, int which) {
                        MessagesActivity.this.deleteMessage(args.getString("messageId"));
                        MessagesActivity.this.loadMessages();
                    }
                }).setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.swype.android.connect.settings.MessagesActivity.3
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog2, int whichButton) {
                        dialog2.cancel();
                    }
                }).create();
                return dialog;
            default:
                return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadMessages() {
        SharedPreferences prefs = getSharedPreferences("ConnectPrefs", 0);
        LinkedHashMap<String, MessageManager.Message> messages = MessageManager.loadSystemMessages(prefs);
        DateFormat format = DateFormat.getDateTimeInstance(3, 3);
        this.messageList.clear();
        for (String messageId : messages.keySet()) {
            MessageManager.Message m = messages.get(messageId);
            Long messageTimestamp = Long.MIN_VALUE;
            try {
                Long messageTimestamp2 = new Long(m.time);
                messageTimestamp = messageTimestamp2;
            } catch (Exception e) {
                Logger.d("loadMessages() -- invalid timestamp " + e.getMessage());
            }
            HashMap<String, String> item = new HashMap<>();
            item.put("subject", m.subject);
            item.put("timestamp", format.format(messageTimestamp));
            item.put("messageId", m.messageId);
            item.put("body", m.body);
            this.messageList.add(item);
        }
        if (this.adapter != null) {
            this.adapter.notifyDataSetChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteMessage(String messageId) {
        SharedPreferences prefs = getSharedPreferences("ConnectPrefs", 0);
        LinkedHashMap<String, MessageManager.Message> messages = MessageManager.loadSystemMessages(prefs);
        messages.remove(messageId);
        MessageManager.saveSystemMessages(prefs, messages);
    }
}
