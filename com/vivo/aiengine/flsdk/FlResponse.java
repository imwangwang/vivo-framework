package com.vivo.aiengine.flsdk;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class FlResponse implements Parcelable {
    public static final Parcelable.Creator<FlResponse> CREATOR = new Parcelable.Creator<FlResponse>() { // from class: com.vivo.aiengine.flsdk.FlResponse.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public FlResponse createFromParcel(Parcel in) {
            return new FlResponse(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public FlResponse[] newArray(int size) {
            return new FlResponse[size];
        }
    };
    private Bundle mData;
    private String mRequestId;
    private int mRetCode;
    private int mType;

    public FlResponse() {
    }

    protected FlResponse(Parcel in) {
        this.mRequestId = in.readString();
        this.mType = in.readInt();
        this.mRetCode = in.readInt();
        this.mData = in.readBundle(getClass().getClassLoader());
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mRequestId);
        dest.writeInt(this.mType);
        dest.writeInt(this.mRetCode);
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

    public int getRetCode() {
        return this.mRetCode;
    }

    public void setRetCode(int retCode) {
        this.mRetCode = retCode;
    }

    public Bundle getData() {
        return this.mData;
    }

    public void setData(Bundle data) {
        this.mData = data;
    }
}
