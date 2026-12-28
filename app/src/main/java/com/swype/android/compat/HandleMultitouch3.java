package com.swype.android.compat;

import android.view.MotionEvent;
import com.swype.android.widget.MultitouchEventReceiver;
import com.swype.android.widget.TouchEventType;

/* JADX INFO: loaded from: classes.dex */
class HandleMultitouch3 implements MultitouchHandler.HandleMultitouch {
    HandleMultitouch3() {
    }

    @Override // com.swype.android.compat.MultitouchHandler.HandleMultitouch
    public void handleMT(MotionEvent event, MultitouchEventReceiver receiver, int windowType, MultitouchHandler.MultitouchFilter filter) {
        TouchEventType evtType = TouchEventType.fromMotionEvent(event.getAction());
        if (evtType != null) {
            if (evtType == TouchEventType.MOVE) {
                TouchEventType evtType_motion = TouchEventType.fromMotionEvent(2);
                int size = event.getHistorySize();
                for (int i = 0; i < size; i++) {
                    receiver.onMultitouchEvent(evtType_motion, (int) event.getHistoricalX(i), (int) event.getHistoricalY(i), 0, event.getHistoricalEventTime(i));
                }
            }
            receiver.onMultitouchEvent(evtType, (int) event.getX(), (int) event.getY(), 0, event.getEventTime());
        }
    }
}
