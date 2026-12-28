package com.swype.android.compat;

import android.view.inputmethod.InputConnection;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class SetComposingRegionHandler {
    protected static final Method InputConnection_setComposingRegion;

    static {
        Method method;
        try {
            method = InputConnection.class.getMethod("setComposingRegion", Integer.TYPE, Integer.TYPE);
        } catch (NoSuchMethodException e) {
            method = null;
        }
        InputConnection_setComposingRegion = method;
    }

    private SetComposingRegionHandler() {
    }

    private static boolean invokeSetComposingRegion(InputConnection ic, int start, int end) {
        try {
            return ((Boolean) InputConnection_setComposingRegion.invoke(ic, Integer.valueOf(start), Integer.valueOf(end))).booleanValue();
        } catch (IllegalAccessException ie) {
            System.err.println("unexpected " + ie);
            return false;
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            if (cause instanceof RuntimeException) {
                throw ((RuntimeException) cause);
            }
            if (cause instanceof Error) {
                throw ((Error) cause);
            }
            throw new RuntimeException(ite);
        }
    }

    public static boolean setComposingRegion(InputConnection ic, int start, int end) {
        if (InputConnection_setComposingRegion != null) {
            return invokeSetComposingRegion(ic, start, end);
        }
        return false;
    }
}
