package com.vivo.aiengine.abilityhub;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class BridgeResponse implements Parcelable {
    public static final Parcelable.Creator<BridgeResponse> CREATOR = new Parcelable.Creator<BridgeResponse>() { // from class: com.vivo.aiengine.abilityhub.BridgeResponse.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BridgeResponse createFromParcel(Parcel in) {
            return new BridgeResponse(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BridgeResponse[] newArray(int size) {
            return new BridgeResponse[size];
        }
    };
    private int mCallbackId;
    private String mPayload;
    private int mRespCode;
    private String mRespMsg;
    private int mResponseId;

    public BridgeResponse() {
    }

    public BridgeResponse(Parcel in) {
        this.mRespCode = in.readInt();
        this.mRespMsg = in.readString();
        this.mCallbackId = in.readInt();
        this.mResponseId = in.readInt();
        this.mPayload = in.readString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mRespCode);
        dest.writeString(this.mRespMsg);
        dest.writeInt(this.mCallbackId);
        dest.writeInt(this.mResponseId);
        dest.writeString(this.mPayload);
    }

    public int getRespCode() {
        return this.mRespCode;
    }

    public void setRespCode(int respCode) {
        this.mRespCode = respCode;
    }

    public String getRespMsg() {
        return this.mRespMsg;
    }

    public void setRespMsg(String respMsg) {
        this.mRespMsg = respMsg;
    }

    public int getResponseId() {
        return this.mResponseId;
    }

    public void setResponseId(int responseId) {
        this.mResponseId = responseId;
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
