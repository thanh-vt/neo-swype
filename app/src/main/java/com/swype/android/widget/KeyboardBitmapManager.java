package com.swype.android.widget;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import com.swype.android.connect.ConnectManager;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class KeyboardBitmapManager {
    private static final String KEYBOARD_ASSET_DIR = "keyboards";
    private static final String LOG_TAG = "KeyboardBitmapManager";
    public static final String WING_LEFT = "Left";
    public static final String WING_RIGHT = "Right";
    public static final String WING_TYPE_HANDLE = "Move";
    public static final String WING_TYPE_HANDLE_HIGHLIGHT = "MoveHL";
    public static final String WING_TYPE_STANDARD = "Standard";
    private static Drawable keyboard;
    private static String keyboardName;
    private static final String NINEPATCH_EXTENSION = "_9patch.png";
    private static final String PNG_EXTENSION = ".png";
    private static final String[] FILE_EXTS = {NINEPATCH_EXTENSION, PNG_EXTENSION};
    private static final Map<String, Drawable> drawableCache = new HashMap();
    private static final Map<String, String> fileNames = new HashMap();

    public static Drawable getDrawableByName(Context context, String name) {
        return getDrawableByName(context, name, false, true);
    }

    public static Drawable getDrawableByName(Context context, String name, boolean optional) {
        return getDrawableByName(context, name, optional, true);
    }

    public static synchronized Drawable getDrawableByName(Context context, String name, boolean optional, boolean cache) {
        Drawable drawable;
        drawable = drawableCache.get(name);
        if (drawable != null && (drawable instanceof BitmapDrawable) && ((BitmapDrawable) drawable).getBitmap().isRecycled()) {
            drawableCache.remove(name);
            drawable = null;
        }
        if (!cache || (drawable == null && !drawableCache.containsKey(name))) {
            AssetManager am = context.getAssets();
            try {
                String fileName = getFileName(name, am);
                if (fileName != null) {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inTargetDensity = 160;
                    if (fileName.endsWith(NINEPATCH_EXTENSION)) {
                        opts.inDensity = 0;
                    } else {
                        opts.inDensity = 160;
                    }
                    InputStream is = am.open(fileName);
                    try {
                        drawable = Drawable.createFromResourceStream(null, null, is, name, opts);
                        is.close();
                    } catch (Throwable th) {
                        is.close();
                        throw th;
                    }
                }
            } catch (IOException e) {
                if (!optional) {
                    Log.e(LOG_TAG, "Failed loading drawable by name: " + name, e);
                }
            }
            if (cache) {
                drawableCache.put(name, drawable);
            }
        }
        return drawable;
    }

    public static String getPrefixForDisplay(int display_no) {
        return "display" + display_no + "_";
    }

    public static String getWingName(boolean supportMultipleDisp, int displayNumber, int orientation, String side, String type) {
        String wingName = ConnectManager.EMPTY;
        if (supportMultipleDisp) {
            wingName = ConnectManager.EMPTY + getPrefixForDisplay(displayNumber);
        }
        String wingName2 = (wingName + "Wing_") + (orientation == 1 ? "PT" : "LS");
        if (type != WING_TYPE_STANDARD) {
            wingName2 = wingName2 + "_" + type;
        }
        return wingName2 + "_" + side;
    }

    public static synchronized void clearCache() {
        recycleKeyboard();
        for (Drawable drawable : drawableCache.values()) {
            if (drawable != null) {
                recycleDrawable(drawable);
            }
        }
        drawableCache.clear();
    }

    private static void recycleKeyboard() {
        if (keyboard != null) {
            recycleDrawable(keyboard);
            keyboard = null;
        }
        keyboardName = null;
    }

    private static void recycleDrawable(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            ((BitmapDrawable) drawable).getBitmap().recycle();
        }
    }

    private static String getFileName(String name, AssetManager assetManager) throws IOException {
        if (fileNames.isEmpty()) {
            String[] arr$ = assetManager.list(KEYBOARD_ASSET_DIR);
            for (String fileName : arr$) {
                String[] arr$2 = FILE_EXTS;
                for (String ext : arr$2) {
                    if (fileName.endsWith(ext)) {
                        int end = fileName.length() - ext.length();
                        fileNames.put(fileName.substring(0, end), fileName);
                        break;
                    }
                }
            }
        }
        String fileName2 = fileNames.get(name);
        if (fileName2 != null) {
            return new File(KEYBOARD_ASSET_DIR, fileName2).getPath();
        }
        return null;
    }

    public static synchronized Drawable getKeyboard(Context context, String name) {
        if (!name.equals(keyboardName) || keyboard == null) {
            recycleKeyboard();
            try {
                keyboard = getDrawableByName(context, name, false, false);
            } catch (OutOfMemoryError e) {
                clearCache();
                keyboard = getDrawableByName(context, name, false, false);
            }
            keyboardName = name;
        }
        return keyboard;
    }
}
