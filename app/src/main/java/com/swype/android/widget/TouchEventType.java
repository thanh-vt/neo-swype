package com.swype.android.widget;

import com.swype.android.connect.ConnectManager;

/* JADX INFO: loaded from: classes.dex */
public enum TouchEventType {
    DOWN(0),
    MOVE(1),
    UP(2);

    private int value;

    TouchEventType(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    @Override // java.lang.Enum
    public String toString() {
        switch (this.value) {
            case 0:
                return "DOWN";
            case 1:
                return "MOVE";
            case 2:
                return "UP";
            default:
                return ConnectManager.EMPTY;
        }
    }

    public static TouchEventType fromMotionEvent(int evtType) {
        switch (evtType & 255) {
            case 0:
            case 5:
                return DOWN;
            case 1:
            case 6:
                return UP;
            case 2:
                return MOVE;
            case 3:
                return UP;
            case 4:
            default:
                return null;
        }
    }
}
