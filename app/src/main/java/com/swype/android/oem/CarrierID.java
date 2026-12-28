package com.swype.android.oem;

/* JADX INFO: loaded from: classes.dex */
public enum CarrierID {
    GENERIC("generic"),
    T_MOBILE_USA("T_MOBILE_USA");

    private String id;

    CarrierID(String id) {
        this.id = id;
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.id;
    }

    public static CarrierID fromString(String name) {
        CarrierID[] arr$ = values();
        for (CarrierID id : arr$) {
            if (name.equals(id.toString())) {
                return id;
            }
        }
        return GENERIC;
    }
}
