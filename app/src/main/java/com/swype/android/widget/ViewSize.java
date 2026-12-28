package com.swype.android.widget;

/* JADX INFO: loaded from: classes.dex */
public class ViewSize {
    public int height;
    public int width;

    public ViewSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public String toString() {
        return "Width: " + this.width + " Height: " + this.height;
    }
}
