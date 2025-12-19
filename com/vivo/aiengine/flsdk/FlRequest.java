package com.vivo.aiengine.flsdk;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.UUID;

/* loaded from: classes.dex */
public class FlRequest implements Parcelable {
    public static final Parcelable.Creator<FlRequest> CREATOR = new Parcelable.Creator<FlRequest>() { // from class: com.vivo.aiengine.flsdk.FlRequest.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public FlRequest createFromParcel(Parcel in) {
            return new FlRequest(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public FlRequest[] newArray(int size) {
            return new FlRequest[size];
        }
    };
    private Bundle mData;
    private String mRequestId;
    private int mType;

    public FlRequest() {
        this.mRequestId = UUID.randomUUID().toString();
    }

    protected FlRequest(Parcel in) {
        this.mRequestId = in.readString();
        this.mType = in.readInt();
        this.mData = in.readBundle(getClass().getClassLoader());
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mRequestId);
        dest.writeInt(this.mType);
        dest.writeBundle(this.mData);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public String getRequestId() {
        return this.mRequestId;
    }

    public void setRequestId(String requestId) {
        this.mRequestId = requestId;
    }

    public int getType() {
        return this.mType;
    }

    public void setType(int type) {
        this.mType = type;
    }

    public Bundle getData() {
        return this.mData;
    }

    public void setData(Bundle data) {
        this.mData = data;
    }
}
