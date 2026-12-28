package com.swype.android.connect.util;

import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class Logger {
    public static final int ALL = 1;
    private static int loggerAllowedLevel = 6;
    private static String loggerDefaultTag;

    public static void configure(String logTag, int level) {
        loggerDefaultTag = logTag;
        loggerAllowedLevel = level;
        i("updating logging to level: " + loggerAllowedLevel + " with default tag: " + loggerDefaultTag);
    }

    public static void configure(String logTag) {
        loggerDefaultTag = logTag;
        i("setting default tag: " + loggerDefaultTag);
    }

    protected static void log(int level, String tag, String message, Throwable d) {
        if (level >= loggerAllowedLevel && d == null) {
            Log.println(level, tag, message);
        }
    }

    public static void d(String message) {
        log(3, loggerDefaultTag, message, null);
    }

    public static void d(String tag, String message) {
        log(3, tag, message, null);
    }

    public static void d(String message, Throwable d) {
        log(3, loggerDefaultTag, message, null);
    }

    public static void v(String message) {
        log(2, loggerDefaultTag, message, null);
    }

    public static void v(String tag, String message) {
        log(2, tag, message, null);
    }

    public static void v(String message, Throwable d) {
        log(2, loggerDefaultTag, message, null);
    }

    public static void w(String message) {
        log(5, loggerDefaultTag, message, null);
    }

    public static void w(String tag, String message) {
        log(5, tag, message, null);
    }

    public static void w(String message, Throwable d) {
        log(5, loggerDefaultTag, message, null);
    }

    public static void i(String message) {
        log(4, loggerDefaultTag, message, null);
    }

    public static void i(String tag, String message) {
        log(4, tag, message, null);
    }

    public static void i(String message, Throwable d) {
        log(4, loggerDefaultTag, message, null);
    }

    public static void e(String message) {
        log(6, loggerDefaultTag, message, null);
    }

    public static void e(String tag, String message) {
        log(6, tag, message, null);
    }

    public static void e(String message, Throwable d) {
        log(6, loggerDefaultTag, message, null);
    }

    public static void a(String message) {
        log(7, loggerDefaultTag, message, null);
    }

    public static void a(String tag, String message) {
        log(7, tag, message, null);
    }

    public static void a(String message, Throwable d) {
        log(7, loggerDefaultTag, message, null);
    }
}
