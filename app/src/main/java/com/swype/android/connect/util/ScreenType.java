package com.swype.android.connect.util;

/* JADX INFO: loaded from: classes.dex */
public enum ScreenType {
    UNKNOWN(0, 0, "UNKNOWN"),
    HVGA(320, 480, "HVGA"),
    QVGA(240, 320, "QVGA"),
    WQVGA(240, 400, "WQVGA", "QVGA"),
    VGA(480, 640, "VGA"),
    WVGA(480, 800, "WVGA", "VGA"),
    WVGA854(480, 854, "WVGA854", "VGA"),
    WSVGA(600, 1024, "WSVGA"),
    SVGA(600, 800, "SVGA"),
    nHD(360, 640, "nHD"),
    qHD(540, 960, "qHD"),
    WXGA(800, 1280, "WXGA"),
    WXGA53(768, 1280, "WXGA53"),
    XGA(768, 1024, "XGA"),
    HD720(720, 1280, "HD720");

    private int height;
    private String name;
    private int width;

    ScreenType(int width, int height, String name) {
        this.width = width;
        this.height = height;
        this.name = name;
    }

    ScreenType(int width, int height, String name, String portraitBitmapSuffix) {
        this(width, height, name);
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public String getName() {
        return this.name;
    }

    public static ScreenType fromDimension(int width, int height) {
        ScreenType[] arr$ = values();
        for (ScreenType s : arr$) {
            if (s.width == width && s.height == height) {
                return s;
            }
        }
        return UNKNOWN;
    }
}
