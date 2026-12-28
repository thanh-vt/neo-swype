package com.swype.android.compat;

import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class GetSelectedTextHandler {
    protected static final Method InputConnection_getSelectedText;

    static {
        Method method;
        try {
            method = InputConnection.class.getMethod("getSelectedText", Integer.TYPE);
        } catch (NoSuchMethodException e) {
            method = null;
        }
        InputConnection_getSelectedText = method;
    }

    private GetSelectedTextHandler() {
    }

    private static CharSequence invokeGetSelectedText(InputConnection ic, int flags) {
        try {
            return (CharSequence) InputConnection_getSelectedText.invoke(ic, Integer.valueOf(flags));
        } catch (IllegalAccessException ie) {
            System.err.println("unexpected " + ie);
            return null;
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

    public static CharSequence getSelectedText(InputConnection ic, int flags) {
        if (InputConnection_getSelectedText != null) {
            return invokeGetSelectedText(ic, flags);
        }
        return null;
    }

    public static String getSelectedTextString(InputConnection ic) {
        if (InputConnection_getSelectedText != null) {
            CharSequence result = invokeGetSelectedText(ic, 0);
            if (result != null) {
                return result.toString();
            }
            return null;
        }
        ExtractedText eText = ic.getExtractedText(new ExtractedTextRequest(), 0);
        if (eText == null) {
            return null;
        }
        int start = Math.min(eText.selectionStart, eText.selectionEnd);
        int end = Math.max(eText.selectionStart, eText.selectionEnd);
        return eText.text.subSequence(start + eText.startOffset, end + eText.startOffset).toString();
    }
}
