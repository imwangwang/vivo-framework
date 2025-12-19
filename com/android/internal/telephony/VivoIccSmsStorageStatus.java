package com.android.internal.telephony;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class VivoIccSmsStorageStatus implements Parcelable {
    public static final Parcelable.Creator<VivoIccSmsStorageStatus> CREATOR = new Parcelable.Creator<VivoIccSmsStorageStatus>() { // from class: com.android.internal.telephony.VivoIccSmsStorageStatus.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoIccSmsStorageStatus createFromParcel(Parcel source) {
            int used = source.readInt();
            int total = source.readInt();
            return new VivoIccSmsStorageStatus(used, total);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoIccSmsStorageStatus[] newArray(int size) {
            return new VivoIccSmsStorageStatus[size];
        }
    };
    public int mTotal;
    public int mUsed;

    public VivoIccSmsStorageStatus() {
        this.mUsed = 0;
        this.mTotal = 0;
    }

    public VivoIccSmsStorageStatus(int used, int total) {
        this.mUsed = used;
        this.mTotal = total;
    }

    public int getUsedCount() {
        return this.mUsed;
    }

    public int getTotalCount() {
        return this.mTotal;
    }

    public int getUnused() {
        return this.mTotal - this.mUsed;
    }

    public void reset() {
        this.mUsed = 0;
        this.mTotal = 0;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mUsed);
        dest.writeInt(this.mTotal);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder(50);
        sb.append("[");
        sb.append(this.mUsed);
        sb.append(", ");
        sb.append(this.mTotal);
        sb.append("]");
        return sb.toString();
    }
}
