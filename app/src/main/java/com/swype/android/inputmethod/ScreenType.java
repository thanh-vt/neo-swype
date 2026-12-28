package com.swype.android.inputmethod;

import android.os.Build;

/* JADX INFO: loaded from: classes.dex */
public enum ScreenType {
    UNKNOWN(0, 0, "UNKNOWN", 1),
    HVGA(320, 480, "HVGA", 0),
    QVGA(240, 320, "QVGA", 2),
    WQVGA(240, 400, "WQVGA", 2),
    VGA(480, 640, "VGA", 1),
    WVGA(480, 800, "WVGA", 1),
    WVGA854(480, 854, "WVGA854", 1),
    WSVGA(600, 1024, "WSVGA", 1),
    SVGA(600, 800, "SVGA", 1),
    nHD(360, 640, "nHD", 1),
    qHD(540, 960, "qHD", 1),
    WXGA(800, 1280, "WXGA", 1),
    WXGA53(768, 1280, "WXGA53", 1),
    XGA(768, 1024, "XGA", 1),
    HD720(720, 1280, "HD720", 1),
    HD900(900, 1600, "HD900", 1);

    private int fontFlags;
    private int height;
    private String name;
    private int width;

    ScreenType(int width, int height, String name, int fontFlags) {
        this.width = width;
        this.height = height;
        this.name = name;
        this.fontFlags = fontFlags;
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

    public int getFontFlags() {
        return this.fontFlags;
    }

    public static ScreenType fromDimension(int width, int height) {
        ScreenType bestMatch = UNKNOWN;
        ScreenType[] arr$ = values();
        for (ScreenType s : arr$) {
            if (s.width == width && s.height == height) {
                return s;
            }
            if (Build.VERSION.SDK_INT >= 11 && UNKNOWN == bestMatch) {
                if (s.width > width && s.width <= (width * 110) / 100 && s.height == height) {
                    bestMatch = s;
                } else if (s.height > height && s.height <= (height * 110) / 100 && s.width == width) {
                    bestMatch = s;
                }
            }
        }
        if (bestMatch == UNKNOWN && width > 0) {
            // Modern phone screens (e.g. 1080x2400) are not in the 2012-era table. Fall back to
            // the closest phone profile the native core knows about.
            if (width >= 720) {
                bestMatch = HD720;
            } else if (width >= 540) {
                bestMatch = qHD;
            } else if (width >= 480) {
                bestMatch = WVGA;
            } else {
                bestMatch = HVGA;
            }
        }
        return bestMatch;
    }
}
