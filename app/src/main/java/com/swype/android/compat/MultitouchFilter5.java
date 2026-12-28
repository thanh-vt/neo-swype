package com.swype.android.compat;

import android.view.MotionEvent;
import com.swype.android.widget.MultitouchEventReceiver;
import com.swype.android.widget.TouchEventType;

/* JADX INFO: loaded from: classes.dex */
public class MultitouchFilter5 implements MultitouchHandler.MultitouchFilter {
    private static boolean FILTER_ENABLED = false;
    private static final long MAX_BUFFER_TIME = 250;
    private static final int MAX_MOVE_COUNT = 40;
    private int badMultitouchIndex;
    private long badMultitouchTime;
    private int currentId;
    private float downTouchSize;
    private int moveCount;
    private final TouchData[] touchBuffer;

    private static class TouchData {
        public int id;
        public long timestamp;
        public int x;
        public int y;

        private TouchData() {
        }

        public void setData(int x, int y, int id, long timestamp) {
            this.x = x;
            this.y = y;
            this.id = id;
            this.timestamp = timestamp;
        }
    }

    public MultitouchFilter5() {
        if (FILTER_ENABLED) {
            this.touchBuffer = new TouchData[40];
            for (int i = 0; i < 40; i++) {
                this.touchBuffer[i] = new TouchData();
            }
            return;
        }
        this.touchBuffer = null;
    }

    private void filter(TouchEventType type, int x, int y, int pointerIndex, long timestamp, float touchSize, int windowType, MultitouchEventReceiver receiver) {
        if (type != null) {
            if (windowType == 0 && FILTER_ENABLED) {
                if (type == TouchEventType.DOWN) {
                    if (this.badMultitouchIndex != 0) {
                        TouchData touchDown = this.touchBuffer[0];
                        receiver.onMultitouchEvent(TouchEventType.UP, touchDown.x, touchDown.y, touchDown.id, touchDown.timestamp);
                        if (this.moveCount < 40) {
                            TouchData touchLast = this.touchBuffer[this.moveCount];
                            receiver.onMultitouchEvent(TouchEventType.DOWN, touchLast.x, touchLast.y, touchLast.id, touchLast.timestamp);
                            receiver.onMultitouchEvent(TouchEventType.UP, touchLast.x, touchLast.y, touchLast.id, touchLast.timestamp);
                        }
                    }
                    this.currentId = pointerIndex;
                    this.moveCount = 0;
                    this.badMultitouchIndex = 0;
                    this.badMultitouchTime = timestamp;
                    this.touchBuffer[0].setData(x, y, pointerIndex, timestamp);
                    this.downTouchSize = Math.max(touchSize, 0.1f);
                } else if (this.currentId == pointerIndex) {
                    if (type == TouchEventType.MOVE) {
                        this.moveCount++;
                        if (this.moveCount < 40 && timestamp - this.badMultitouchTime < MAX_BUFFER_TIME) {
                            if (touchSize >= this.downTouchSize * 2.0f) {
                                this.badMultitouchTime = timestamp;
                                if (this.badMultitouchIndex == 0) {
                                    this.badMultitouchIndex = this.moveCount;
                                }
                            }
                            if (this.badMultitouchIndex != 0) {
                                this.touchBuffer[this.moveCount].setData(x, y, pointerIndex, timestamp);
                                return;
                            }
                        } else if (this.badMultitouchIndex > 0) {
                            int count = Math.min(40, this.moveCount);
                            for (int i = this.badMultitouchIndex; i < count; i++) {
                                TouchData data = this.touchBuffer[i];
                                receiver.onMultitouchEvent(TouchEventType.MOVE, data.x, data.y, data.id, data.timestamp);
                            }
                            this.badMultitouchIndex = 0;
                        }
                    } else if (type == TouchEventType.UP && this.badMultitouchIndex > 0) {
                        TouchData touchDown2 = this.touchBuffer[0];
                        receiver.onMultitouchEvent(TouchEventType.UP, touchDown2.x, touchDown2.y, touchDown2.id, touchDown2.timestamp);
                        receiver.onMultitouchEvent(TouchEventType.DOWN, x, y, pointerIndex, timestamp);
                        this.badMultitouchIndex = 0;
                    }
                }
            }
            receiver.onMultitouchEvent(type, x, y, pointerIndex, timestamp);
        }
    }

    @Override // com.swype.android.compat.MultitouchHandler.MultitouchFilter
    public void filterCurrentMT(MotionEvent event, int pointerIndex, int windowType, MultitouchEventReceiver receiver) {
        filter(TouchEventType.fromMotionEvent(event.getAction()), (int) event.getX(pointerIndex), (int) event.getY(pointerIndex), event.getPointerId(pointerIndex), event.getEventTime(), event.getSize(pointerIndex), windowType, receiver);
    }

    @Override // com.swype.android.compat.MultitouchHandler.MultitouchFilter
    public void filterHistoricalMT(MotionEvent event, int pointerIndex, int pos, int windowType, MultitouchEventReceiver receiver) {
        filter(TouchEventType.fromMotionEvent(event.getAction()), (int) event.getHistoricalX(pointerIndex, pos), (int) event.getHistoricalY(pointerIndex, pos), event.getPointerId(pointerIndex), event.getHistoricalEventTime(pos), event.getHistoricalSize(pointerIndex, pos), windowType, receiver);
    }
}
