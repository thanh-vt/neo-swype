package com.swype.android.util;

import android.content.Context;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileLock;

/* JADX INFO: loaded from: classes.dex */
public class FilePreference {
    private static final String PREFS_DIR = "prefs";

    public static boolean saveStringPreference(Context ctx, String pref, String value) {
        boolean success = false;
        File dataDir = getPrefsDir(ctx);
        File f = new File(dataDir, pref + ".dat");
        if (!f.exists()) {
            try {
                f.createNewFile();
            } catch (IOException e) {
                return false;
            }
        }
        FileOutputStream fos = null;
        FileLock lock = null;
        byte[] buffer = value.getBytes();
        try {
            fos = new FileOutputStream(f);
            lock = fos.getChannel().lock();
            fos.write(buffer);
            lock.release();
            success = true;
        } catch (IOException e) {
        } finally {
            if (lock != null) {
                try {
                    lock.release();
                } catch (IOException e2) {
                }
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e3) {
                }
            }
        }
        return success;
    }

    public static boolean saveIntPreference(Context ctx, String pref, int value) {
        return saveStringPreference(ctx, pref, Integer.toString(value));
    }

    public static boolean saveBoolPreference(Context ctx, String pref, boolean value) {
        return saveStringPreference(ctx, pref, Boolean.toString(value));
    }

    public static String readStringPreference(Context ctx, String pref, String defaultValue) {
        String result = defaultValue;
        File dataDir = getPrefsDir(ctx);
        File f = new File(dataDir, pref + ".dat");
        if (!f.exists()) {
            return result;
        }
        FileInputStream fis = null;
        StringBuilder sb = new StringBuilder();
        BufferedInputStream bis = null;
        try {
            fis = new FileInputStream(f);
            bis = new BufferedInputStream(fis, 4096);
            byte[] b = new byte[4096];
            while (true) {
                int bytesRead = bis.read(b);
                if (bytesRead == -1) {
                    break;
                }
                sb.append(new String(b, 0, bytesRead));
            }
            result = sb.toString();
        } catch (IOException e) {
        } finally {
            if (bis != null) {
                try {
                    bis.close();
                } catch (Exception e2) {
                }
            }
            if (fis != null) {
                try {
                    fis.close();
                } catch (Exception e3) {
                }
            }
        }
        return result;
    }

    public static int readIntPreference(Context ctx, String pref, int defaultValue) {
        String stringValue = readStringPreference(ctx, pref, null);
        try {
            int result = Integer.valueOf(stringValue).intValue();
            return result;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static boolean readBoolPreference(Context ctx, String pref, boolean defaultValue) {
        String stringValue = readStringPreference(ctx, pref, null);
        try {
            boolean result = Boolean.valueOf(stringValue).booleanValue();
            return result;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static File getPrefsDir(Context ctx) {
        if (ctx == null) {
            return null;
        }
        File dataDir = new File(ctx.getFilesDir().getAbsolutePath() + "/" + PREFS_DIR + "/");
        if (!dataDir.exists()) {
            boolean makeDirectory = dataDir.mkdirs();
            if (!makeDirectory) {
                return null;
            }
        }
        return dataDir;
    }

    public static File getPrefFile(Context ctx, String pref) {
        File dataDir = getPrefsDir(ctx);
        File f = new File(dataDir, pref + ".dat");
        return f;
    }

    public static boolean exists(Context ctx, String pref) {
        File f = getPrefFile(ctx, pref);
        return f.exists();
    }

    public static boolean deletePreference(Context ctx, String pref) {
        File dataDir = getPrefsDir(ctx);
        File f = new File(dataDir, pref + ".dat");
        if (f.exists()) {
            return f.delete();
        }
        return true;
    }
}
