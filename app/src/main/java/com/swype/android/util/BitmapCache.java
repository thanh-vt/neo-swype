package com.swype.android.util;

import android.graphics.Bitmap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class BitmapCache {
    private static final int HASH_MAP_CAPACITY = 8;
    private static final float HASH_MAP_LOAD_FACTOR = 0.75f;
    private final Map<String, Bitmap> bitmapCache = new LinkedHashMap(8, HASH_MAP_LOAD_FACTOR, true);
    private final int capacity;

    public BitmapCache(int capacity) {
        this.capacity = capacity;
    }

    public synchronized Bitmap getBitmap(String key, int width, int height) {
        Bitmap bitmap;
        bitmap = this.bitmapCache.get(key);
        if (bitmap == null || bitmap.isRecycled()) {
            if (this.bitmapCache.size() == this.capacity) {
                Iterator<Map.Entry<String, Bitmap>> mapIterator = this.bitmapCache.entrySet().iterator();
                if (mapIterator.hasNext()) {
                    mapIterator.next().getValue().recycle();
                    mapIterator.remove();
                }
            }
            if (this.bitmapCache.size() != this.capacity) {
                int retry = 0;
                while (bitmap == null) {
                    try {
                        bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                    } catch (OutOfMemoryError ex) {
                        if (retry < 1) {
                            if (!clear()) {
                                throw ex;
                            }
                        } else {
                            throw ex;
                        }
                    }
                    retry++;
                }
                this.bitmapCache.put(key, bitmap);
            }
        }
        return bitmap;
    }

    public synchronized int getSize() {
        return this.bitmapCache.size();
    }

    public synchronized boolean clear() {
        boolean wasAnythingEvicted;
        wasAnythingEvicted = false;
        Iterator<Map.Entry<String, Bitmap>> mapIterator = this.bitmapCache.entrySet().iterator();
        while (mapIterator.hasNext()) {
            wasAnythingEvicted = true;
            mapIterator.next().getValue().recycle();
            mapIterator.remove();
        }
        return wasAnythingEvicted;
    }
}
