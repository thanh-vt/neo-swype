package com.swype.android.inputmethod;

import android.content.Context;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class BlackListManager {
    private Context app;
    private List<String> blackListArray;

    public BlackListManager(Context context) {
        this.app = context.getApplicationContext();
        this.blackListArray = Arrays.asList(this.app.getResources().getStringArray(R.array.TransparentWingsBlacklist));
    }

    public boolean allowTransparentWings(String whichApp) {
        if (this.blackListArray == null || this.blackListArray.indexOf(whichApp) < 0) {
            return true;
        }
        return false;
    }

    public boolean doUseInsets(String whichApp) {
        if (this.blackListArray == null || this.blackListArray.indexOf(whichApp) < 0) {
            return true;
        }
        return false;
    }
}
