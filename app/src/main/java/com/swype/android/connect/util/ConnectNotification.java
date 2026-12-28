package com.swype.android.connect.util;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.view.ViewGroup;
import android.widget.RemoteViews;
import android.widget.TextView;
import com.swype.android.inputmethod.R;
import java.util.IllegalFormatException;

/* JADX INFO: loaded from: classes.dex */
public class ConnectNotification {
    private static final CharSequence COLOR_SEARCH_TEXT = "COLOR_SEARCH_TEXT";
    private static final CharSequence COLOR_SEARCH_TITLE = "COLOR_SEARCH_TITLE";
    private static int notification_text_color = Integer.MIN_VALUE;
    private CharSequence contentTitle;
    private RemoteViews contentView;
    private Context context;
    private CharSequence dynamicText;
    private PendingIntent mContentIntent;
    private Notification mNotification;
    private NotificationManager mNotificationManager;
    private int notificationIcon;
    private long notifyTimestamp;
    private String replacementText1;
    private String replacementText2;
    private String replacementText3;
    private int notificationId = 55123212;
    private String tickerMessage = null;
    private boolean isShown = false;
    private int flags = 0;

    public ConnectNotification(Context context) {
        initalize(context, this.notificationId);
    }

    public ConnectNotification(Context context, int id) {
        initalize(context, id);
    }

    protected void initalize(Context context, int id) {
        this.context = context;
        this.notificationId = id;
        this.notificationIcon = R.drawable.icon;
        this.notifyTimestamp = System.currentTimeMillis();
        this.mNotificationManager = (NotificationManager) context.getSystemService("notification");
    }

    public void setIcon(int id) {
        this.notificationIcon = id;
    }

    public void setTitle(String title) {
        this.contentTitle = title;
    }

    public void setTitle(int id) {
        this.contentTitle = this.context.getText(id);
    }

    public void setIntent(PendingIntent intent) {
        this.mContentIntent = intent;
    }

    public void createIntent(String action) {
        Intent intent = new Intent(action);
        this.mContentIntent = PendingIntent.getActivity(this.context, 0, intent, 0);
    }

    public void setFlagOngoing() {
        this.flags |= 2;
        if (this.mNotification != null) {
            this.mNotification.flags = this.flags;
        }
    }

    public void setFlagAutoCancel() {
        this.flags |= 16;
        if (this.mNotification != null) {
            this.mNotification.flags = this.flags;
        }
    }

    public void setText(String description) {
        this.dynamicText = description;
    }

    public void setText(CharSequence description) {
        this.dynamicText = description;
    }

    public void setText(int id) {
        this.dynamicText = this.context.getText(id);
    }

    public void setRepeatingVariables(String text1) {
        this.replacementText1 = text1;
    }

    public void setRepeatingVariables(String text1, String text2) {
        this.replacementText1 = text1;
        this.replacementText2 = text2;
    }

    public void setRepeatingVariables(String text1, String text2, String text3) {
        this.replacementText1 = text1;
        this.replacementText2 = text2;
        this.replacementText3 = text3;
    }

    public void setContentView(RemoteViews view) {
        this.contentView = view;
    }

    protected CharSequence getText() {
        CharSequence returnText = this.dynamicText;
        if (this.dynamicText != null) {
            try {
                return String.format(this.dynamicText.toString(), this.replacementText1, this.replacementText2, this.replacementText3);
            } catch (NullPointerException ex) {
                Logger.e("Formatting of text for notification failed with NullPointerException: " + ex.getMessage());
                return returnText;
            } catch (IllegalFormatException ex2) {
                Logger.e("Formatting of text for notification failed with IllegalFormatException: " + ex2.getMessage());
                return this.dynamicText;
            }
        }
        return returnText;
    }

    private Notification buildNotification(CharSequence contentText) {
        Notification.Builder builder = new Notification.Builder(this.context)
                .setSmallIcon(this.notificationIcon)
                .setTicker(this.tickerMessage)
                .setWhen(this.notifyTimestamp)
                .setContentTitle(this.contentTitle)
                .setContentText(contentText)
                .setContentIntent(this.mContentIntent);
        if (this.contentView != null) {
            builder.setContent(this.contentView);
        }
        Notification notification = builder.build();
        if (this.flags != Integer.MIN_VALUE) {
            notification.flags = this.flags;
        }
        return notification;
    }

    public void show() {
        CharSequence contentText = getText();
        this.mNotification = buildNotification(contentText);
        this.isShown = true;
        this.mNotificationManager.notify(this.notificationId, this.mNotification);
    }

    public void updateOrShow() {
        if (!this.isShown) {
            show();
        } else {
            update();
        }
    }

    public void update() {
        CharSequence contentText = getText();
        if (this.isShown && this.mNotification != null && this.mNotificationManager != null) {
            this.mNotification = buildNotification(contentText);
            this.mNotificationManager.notify(this.notificationId, this.mNotification);
        }
    }

    public void cancel() {
        if (this.isShown && this.mNotificationManager != null) {
            this.mNotificationManager.cancel(this.notificationId);
            this.isShown = false;
        }
    }

    public void cleanup() {
        this.context = null;
    }

    public void showAndCleanup() {
        show();
        cleanup();
    }

    private static boolean traverseGroup(ViewGroup group) {
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            if (group.getChildAt(i) instanceof TextView) {
                TextView text = (TextView) group.getChildAt(i);
                String szText = text.getText().toString();
                if (COLOR_SEARCH_TEXT.equals(szText)) {
                    notification_text_color = text.getTextColors().getDefaultColor();
                    return true;
                }
            } else if ((group.getChildAt(i) instanceof ViewGroup) && traverseGroup((ViewGroup) group.getChildAt(i))) {
                return true;
            }
        }
        return false;
    }

    public static int getNotificationColor(Context ctx) {
        if (notification_text_color == Integer.MIN_VALUE) {
            notification_text_color = android.R.color.black;
        }
        return notification_text_color;
    }
}
