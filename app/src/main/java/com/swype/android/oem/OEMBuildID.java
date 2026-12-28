package com.swype.android.oem;

/* JADX INFO: loaded from: classes.dex */
public enum OEMBuildID {
    GENERIC("generic"),
    HTC_SENSE_UI("HTC_SENSE_UI"),
    SAMSUNG("SAMSUNG_TOUCHWIZ"),
    LG("LG"),
    MotorolaSolona("MOTOROLA_SOLONA"),
    HTC_NO_DOUBLETAP("HTC_NO_DOUBLETAP");

    private String id;

    OEMBuildID(String id) {
        this.id = id;
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.id;
    }

    public static OEMBuildID fromString(String name) {
        OEMBuildID[] arr$ = values();
        for (OEMBuildID id : arr$) {
            if (name.equals(id.toString())) {
                return id;
            }
        }
        return GENERIC;
    }
}
