package com.swype.android.inputmethod;

import android.content.Context;
import android.view.Display;
import android.view.WindowManager;

/* JADX INFO: loaded from: classes.dex */
public class ScreenDefinition {
    private int displayNumber;
    private int orientation;
    private int screenHeight;
    private int screenWidth;
    private ScreenType type;

    private ScreenDefinition(int orientation, ScreenType type, int width, int height, int activeDisplay) {
        this.orientation = mapOrientationToCoreValue(orientation);
        this.type = type;
        this.screenWidth = width;
        this.screenHeight = height;
        this.displayNumber = activeDisplay;
    }

    public int getOrientation() {
        return this.orientation;
    }

    public ScreenType getType() {
        return this.type;
    }

    public int getScreenWidth() {
        return this.screenWidth;
    }

    public int getScreenHeight() {
        return this.screenHeight;
    }

    public int getDisplayNumber() {
        return this.displayNumber;
    }

    public void setDisplayNumber(int n) {
        this.displayNumber = n;
    }

    public static int mapOrientationToCoreValue(int orientation) {
        return orientation == 2 ? 0 : 1;
    }

    public static ScreenDefinition getCurrentScreenDefinition(Context ctx, int activeDisplay) {
        int orientation = ctx.getResources().getConfiguration().orientation;
        WindowManager w = (WindowManager) ctx.getSystemService("window");
        Display d = w.getDefaultDisplay();
        int width = d.getWidth();
        int height = d.getHeight();
        ScreenType type = ScreenType.fromDimension(Math.min(width, height), Math.max(width, height));
        return new ScreenDefinition(orientation, type, width, height, activeDisplay);
    }
}
