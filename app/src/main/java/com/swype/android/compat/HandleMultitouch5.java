package com.swype.android.compat;

import android.view.MotionEvent;
import com.swype.android.widget.MultitouchEventReceiver;
import com.swype.android.widget.TouchEventType;

/* JADX INFO: loaded from: classes.dex */
class HandleMultitouch5 implements MultitouchHandler.HandleMultitouch {
    HandleMultitouch5() {
    }

    @Override // com.swype.android.compat.MultitouchHandler.HandleMultitouch
    public void handleMT(MotionEvent event, MultitouchEventReceiver receiver, int windowType, MultitouchHandler.MultitouchFilter filter) {
        int action = event.getAction();
        int pointerCount = event.getPointerCount();
        TouchEventType eventType = TouchEventType.fromMotionEvent(action & 255);
        int actionIndex = (65280 & action) >> 8;
        if (eventType == TouchEventType.MOVE) {
            int size = event.getHistorySize();
            for (int pos = 0; pos < size; pos++) {
                for (int pointerIndex = 0; pointerIndex < pointerCount; pointerIndex++) {
                    if (event.getHistoricalY(pointerIndex, pos) > 0.0f && event.getY() > 0.0f) {
                        filter.filterHistoricalMT(event, pointerIndex, pos, windowType, receiver);
                    }
                }
            }
        }
        for (int pointerIndex2 = 0; pointerIndex2 < pointerCount; pointerIndex2++) {
            if (eventType != TouchEventType.DOWN || pointerIndex2 == actionIndex) {
                if (event.getY(pointerIndex2) < 0.0f) {
                    event.setLocation(event.getX(pointerIndex2), event.getRawY() - receiver.getRawYPosition());
                }
                filter.filterCurrentMT(event, pointerIndex2, windowType, receiver);
            }
        }
    }
}
