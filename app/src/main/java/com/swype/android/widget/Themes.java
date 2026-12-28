package com.swype.android.widget;

import android.app.Activity;
import android.widget.TextView;
import com.swype.android.jni.SwypeCore;

/* JADX INFO: loaded from: classes.dex */
public class Themes {
    private Themes() {
    }

    public static void setActivityTheme(Activity activity, SwypeCore core) {
        String themeName = core.getSetting(110);
        String packageName = activity.getPackageName();
        int themeResId = activity.getResources().getIdentifier(themeName, "style", packageName);
        if (themeResId != 0) {
            activity.setTheme(themeResId);
        }
    }

    public static void setSeekbarTextColor(TextView view, SwypeCore core) {
        String themeName = core.getSetting(110);
        String packageName = view.getContext().getPackageName();
        int customSeekbarColorResId = view.getResources().getIdentifier(themeName + "SeekbarTextColor", "color", packageName);
        if (customSeekbarColorResId != 0) {
            int color = view.getResources().getColor(customSeekbarColorResId);
            view.setTextColor(color);
        }
    }
}
