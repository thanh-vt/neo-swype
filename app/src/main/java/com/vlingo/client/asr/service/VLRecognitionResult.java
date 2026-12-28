package com.vlingo.client.asr.service;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public class VLRecognitionResult implements Parcelable {
    public static final int AUDIO_ERROR = 3;
    public static final int AUDIO_TOO_SHORT = 9;
    public static final int CLIENT_ERROR = 5;
    public static final Parcelable.Creator<VLRecognitionResult> CREATOR = new Parcelable.Creator<VLRecognitionResult>() { // from class: com.vlingo.client.asr.service.VLRecognitionResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VLRecognitionResult createFromParcel(Parcel in) {
            return new VLRecognitionResult(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VLRecognitionResult[] newArray(int size) {
            return new VLRecognitionResult[size];
        }
    };
    public static final int NETWORK_ERROR = 2;
    public static final int NETWORK_TIMEOUT = 1;
    public static final int NO_MATCH = 7;
    public static final int SERVER_ERROR = 4;
    public static final int SERVICE_BUSY = 8;
    public static final int SPEECH_TIMEOUT = 6;
    public static final int TOS_NOT_ACCEPTED = 10;
    public final String mText;

    public static VLRecognitionResult newVLRecognitionResult(String phrase) {
        return new VLRecognitionResult(phrase);
    }

    private VLRecognitionResult(String phrase) {
        this.mText = phrase;
    }

    private VLRecognitionResult(Parcel in) {
        this.mText = in.readString();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(this.mText);
    }

    public String toString() {
        return "[text=" + this.mText + "]";
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }
}
