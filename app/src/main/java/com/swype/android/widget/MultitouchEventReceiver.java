package com.swype.android.widget;

/* JADX INFO: loaded from: classes.dex */
public interface MultitouchEventReceiver {
    int getRawYPosition();

    void onMultitouchEvent(TouchEventType touchEventType, int i, int i2, int i3, long j);
}
