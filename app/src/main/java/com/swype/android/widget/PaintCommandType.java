package com.swype.android.widget;

/* JADX INFO: loaded from: classes.dex */
public enum PaintCommandType {
    BEGIN_DRAW("beingDraw", 0, 0),
    DRAW_BUF("drawBuf", 0, 1),
    SET_CLIP("setClip", 0, 4),
    DRAWKEYBOARD("kb", 1, 3),
    DRAWLINE("ln", 0, 6),
    DRAWTRACEPATH("tr", 0, -1),
    DRAWTEXT("tx", 3, 8),
    DRAWBITMAP("bmp", 1, 7),
    DRAWHIGHLIGHT("hi", 0, 5),
    DRAWICON("icon", 1, 2),
    DRAWBITMAPTILEDX("tilex", 1, 3),
    DRAWPOLYGON("polygon", 0, -1),
    FLUSH_DRAWING("flush", 0, 0),
    FLUSH_BUF("flushBuf", 0, 4);

    public static final int VAR_ARGS = -1;
    private String name;
    private int numOfIntParams;
    private int numOfStringParams;

    PaintCommandType(String name, int numOfStringParams, int numOfIntParams) {
        this.name = name;
        this.numOfStringParams = numOfStringParams;
        this.numOfIntParams = numOfIntParams;
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.name;
    }

    public int getTotalNumberOfArgs() {
        if (this.numOfStringParams < 0 || this.numOfIntParams < 0) {
            return -1;
        }
        return this.numOfStringParams + this.numOfIntParams;
    }

    public int getNumOfStrParams() {
        return this.numOfStringParams;
    }

    public int getNumOfIntParams() {
        return this.numOfIntParams;
    }

    public static PaintCommandType parseFromName(String name) {
        PaintCommandType[] arr$ = values();
        for (PaintCommandType p : arr$) {
            if (p.name.equals(name)) {
                return p;
            }
        }
        return null;
    }
}
