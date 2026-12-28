package com.swype.android.compat;

import android.view.MotionEvent;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.widget.MultitouchEventReceiver;

/* JADX INFO: loaded from: classes.dex */
public abstract class MultitouchHandler {
    private static final MultitouchFilter FILTER;
    private static final String FILTER_MULTITOUCH_5 = "com.swype.android.compat.MultitouchFilter5";
    private static final HandleMultitouch HANDLER;
    private static final String HANDLE_MULTITOUCH_3 = "com.swype.android.compat.HandleMultitouch3";
    private static final String HANDLE_MULTITOUCH_5 = "com.swype.android.compat.HandleMultitouch5";

    protected interface HandleMultitouch {
        void handleMT(MotionEvent motionEvent, MultitouchEventReceiver multitouchEventReceiver, int i, MultitouchFilter multitouchFilter);
    }

    protected interface MultitouchFilter {
        void filterCurrentMT(MotionEvent motionEvent, int i, int i2, MultitouchEventReceiver multitouchEventReceiver);

        void filterHistoricalMT(MotionEvent motionEvent, int i, int i2, int i3, MultitouchEventReceiver multitouchEventReceiver);
    }

    static {
        String className;
        String filterName;
        int sdkVersion = ConfigSetting.getAndroidVersion();
        if (sdkVersion < 5) {
            className = HANDLE_MULTITOUCH_3;
            filterName = null;
        } else {
            className = HANDLE_MULTITOUCH_5;
            filterName = FILTER_MULTITOUCH_5;
        }
        try {
            HANDLER = (HandleMultitouch) Class.forName(className).asSubclass(HandleMultitouch.class).newInstance();
            if (filterName != null) {
                try {
                    FILTER = (MultitouchFilter) Class.forName(filterName).asSubclass(MultitouchFilter.class).newInstance();
                } catch (Exception ex) {
                    throw new IllegalStateException(ex);
                }
            } else {
                FILTER = null;
            }
        } catch (Exception ex2) {
            throw new IllegalStateException(ex2);
        }
    }

    private MultitouchHandler() {
    }

    public static void handleMT(MotionEvent event, MultitouchEventReceiver receiver, int windowType) {
        HANDLER.handleMT(event, receiver, windowType, FILTER);
    }
}
