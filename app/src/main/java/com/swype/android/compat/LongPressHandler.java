package com.swype.android.compat;

import android.view.KeyEvent;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class LongPressHandler {
    protected static final Method KeyEvent_isLongPress;

    static {
        Method method;
        try {
            method = KeyEvent.class.getMethod("isLongPress", new Class[0]);
        } catch (NoSuchMethodException e) {
            method = null;
        }
        KeyEvent_isLongPress = method;
    }

    private LongPressHandler() {
    }

    private static boolean invokeIsLongPress(KeyEvent event) {
        try {
            return ((Boolean) KeyEvent_isLongPress.invoke(event, new Object[0])).booleanValue();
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

    public static boolean isLongPress(KeyEvent event) {
        if (KeyEvent_isLongPress != null) {
            return invokeIsLongPress(event);
        }
        return false;
    }
}
