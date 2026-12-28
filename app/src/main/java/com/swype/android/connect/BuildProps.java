package com.swype.android.connect;

import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public interface BuildProps {
    String[] compareDeviceProperties(HashMap<String, String> map, String[] strArr, boolean z);

    HashMap<String, String> getDeviceProperties();
}
