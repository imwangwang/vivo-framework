package com.vivo.aiengine.abilityhub;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class BridgeRequest implements Parcelable {
    public static final Parcelable.Creator<BridgeRequest> CREATOR = new Parcelable.Creator<BridgeRequest>() { // from class: com.vivo.aiengine.abilityhub.BridgeRequest.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BridgeRequest createFromParcel(Parcel in) {
            return new BridgeRequest(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BridgeRequest[] newArray(int size) {
            return new BridgeRequest[size];
        }
    };
    private String mAppId;
    private String mAppKey;
    private int mCallbackId;
    private String mExtras;
    private String mPayload;
    private int mPid;
    private String mPkgName;
    private int mRequestId;
    private int mVersion;

    public BridgeRequest() {
    }

    protected BridgeRequest(Parcel in) {
        this.mAppId = in.readString();
        this.mPkgName = in.readString();
        this.mPid = in.readInt();
        this.mRequestId = in.readInt();
        this.mVersion = in.readInt();
        this.mCallbackId = in.readInt();
        this.mAppKey = in.readString();
        this.mExtras = in.readString();
        this.mPayload = in.readString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mAppId);
        dest.writeString(this.mPkgName);
        dest.writeInt(this.mPid);
        dest.writeInt(this.mRequestId);
        dest.writeInt(this.mVersion);
        dest.writeInt(this.mCallbackId);
        dest.writeString(this.mAppKey);
        dest.writeString(this.mExtras);
        dest.writeString(this.mPayload);
    }

    public String getAppId() {
        return this.mAppId;
    }

    public void setAppId(String appId) {
        this.mAppId = appId;
    }

    public String getPkgName() {
        return this.mPkgName;
    }

    public void setPkgName(String pkgName) {
        this.mPkgName = pkgName;
    }

    public int getPid() {
        return this.mPid;
    }

    public void setPid(int pid) {
        this.mPid = pid;
    }

    public int getRequestId() {
        return this.mRequestId;
    }

    public void setRequestId(int requestId) {
        this.mRequestId = requestId;
    }

    public int getVersion() {
        return this.mVersion;
    }

    public void setVersion(int version) {
        this.mVersion = version;
    }

    public String getAppKey() {
        return this.mAppKey;
    }

    public void setAppKey(String appKey) {
        this.mAppKey = appKey;
    }

    public String getExtras() {
        return this.mExtras;
    }

    public void setExtras(String extras) {
        this.mExtras = extras;
    }

    public String getPayload() {
        return this.mPayload;
    }

    public void setPayload(String payload) {
        this.mPayload = payload;
    }

    public int getCallbackId() {
        return this.mCallbackId;
    }

    public void setCallbackId(int callbackId) {
        this.mCallbackId = callbackId;
    }
}
