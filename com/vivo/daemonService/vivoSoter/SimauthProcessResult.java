package com.vivo.daemonService.vivoSoter;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class SimauthProcessResult implements Parcelable {
    public static final Parcelable.Creator<SimauthProcessResult> CREATOR = new Parcelable.Creator<SimauthProcessResult>() { // from class: com.vivo.daemonService.vivoSoter.SimauthProcessResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SimauthProcessResult createFromParcel(Parcel in) {
            return new SimauthProcessResult(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SimauthProcessResult[] newArray(int size) {
            return new SimauthProcessResult[size];
        }
    };
    public byte[] resultByte;
    public int resultCode;
    public int resultLen;

    public SimauthProcessResult() {
    }

    public SimauthProcessResult(Parcel in) {
        this.resultCode = in.readInt();
        this.resultByte = in.createByteArray();
        this.resultLen = in.readInt();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.resultCode);
        dest.writeByteArray(this.resultByte);
        dest.writeInt(this.resultLen);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }
}
