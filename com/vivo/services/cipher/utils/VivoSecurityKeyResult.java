package com.vivo.services.cipher.utils;

import android.os.Parcel;
import android.os.Parcelable;
import java.nio.ByteBuffer;
import java.util.Arrays;

/* loaded from: classes.dex */
public class VivoSecurityKeyResult implements Parcelable {
    public static final Parcelable.Creator<VivoSecurityKeyResult> CREATOR = new Parcelable.Creator<VivoSecurityKeyResult>() { // from class: com.vivo.services.cipher.utils.VivoSecurityKeyResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoSecurityKeyResult createFromParcel(Parcel in) {
            return new VivoSecurityKeyResult(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoSecurityKeyResult[] newArray(int length) {
            return new VivoSecurityKeyResult[length];
        }
    };
    public final int keyVersion;
    public final int needUpdateKey;
    public final byte[] operateData;
    public final byte[] publicKeyHash;
    public final int resultCode;
    public final String uniqueId;

    public VivoSecurityKeyResult(int errorCode) {
        this.resultCode = errorCode;
        this.operateData = null;
        this.keyVersion = -1;
        this.uniqueId = null;
        this.publicKeyHash = null;
        this.needUpdateKey = -1;
    }

    public VivoSecurityKeyResult(int resultCode, byte[] operateData, int keyVersion, String uniqueId, byte[] publicKeyHash, int needUpdateKey) {
        this.resultCode = resultCode;
        this.operateData = operateData;
        this.keyVersion = keyVersion;
        this.uniqueId = uniqueId;
        this.publicKeyHash = publicKeyHash;
        this.needUpdateKey = needUpdateKey;
    }

    protected VivoSecurityKeyResult(Parcel in) {
        this.resultCode = in.readInt();
        this.operateData = in.createByteArray();
        this.keyVersion = in.readInt();
        this.uniqueId = in.readString();
        this.publicKeyHash = in.createByteArray();
        this.needUpdateKey = in.readInt();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        if (out != null) {
            out.writeInt(this.resultCode);
            out.writeByteArray(this.operateData);
            out.writeInt(this.keyVersion);
            out.writeString(this.uniqueId);
            out.writeByteArray(this.publicKeyHash);
            out.writeInt(this.needUpdateKey);
        }
    }

    public byte[] getOperateData() {
        return this.operateData;
    }

    public int getKeyVersion() {
        return this.keyVersion;
    }

    public String getUniqueID() {
        return this.uniqueId;
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof VivoSecurityKeyResult)) {
            return false;
        }
        VivoSecurityKeyResult result = (VivoSecurityKeyResult) obj;
        if (this.resultCode == result.resultCode && this.keyVersion == result.keyVersion && this.needUpdateKey == result.needUpdateKey) {
            return (this.uniqueId == result.uniqueId || (this.uniqueId != null && this.uniqueId.equals(result.uniqueId))) && Arrays.equals(this.operateData, result.operateData) && Arrays.equals(this.publicKeyHash, result.publicKeyHash);
        }
        return false;
    }

    public byte[] toByteArray() {
        int length = 0 + 24;
        if (this.operateData != null) {
            length += this.operateData.length;
        }
        if (this.uniqueId != null) {
            length += this.uniqueId.getBytes().length;
        }
        if (this.publicKeyHash != null) {
            length += this.publicKeyHash.length;
        }
        ByteBuffer buffer = ByteBuffer.allocate(length);
        buffer.putInt(this.resultCode);
        if (this.operateData == null) {
            buffer.putInt(0);
        } else {
            buffer.putInt(this.operateData.length);
            buffer.put(this.operateData);
        }
        buffer.putInt(this.keyVersion);
        if (this.uniqueId == null) {
            buffer.putInt(0);
        } else {
            buffer.putInt(this.uniqueId.getBytes().length);
            buffer.put(this.uniqueId.getBytes());
        }
        if (this.publicKeyHash == null) {
            buffer.putInt(0);
        } else {
            buffer.putInt(this.publicKeyHash.length);
            buffer.put(this.publicKeyHash);
        }
        buffer.putInt(this.needUpdateKey);
        return buffer.array();
    }

    public static VivoSecurityKeyResult createFromByteArray(byte[] data) {
        if (data == null || data.length < 24) {
            return null;
        }
        ByteBuffer buffer = ByteBuffer.wrap(data);
        int resultCode = buffer.getInt();
        int length = buffer.getInt();
        byte[] operateData = length == 0 ? null : new byte[length];
        if (operateData != null) {
            buffer.get(operateData, 0, length);
        }
        int keyVersion = buffer.getInt();
        int length2 = buffer.getInt();
        byte[] IDArr = length2 == 0 ? null : new byte[length2];
        if (IDArr != null) {
            buffer.get(IDArr, 0, length2);
        }
        int length3 = buffer.getInt();
        byte[] hash = length3 == 0 ? null : new byte[length3];
        if (hash != null) {
            buffer.get(hash, 0, length3);
        }
        int needUpdateKey = buffer.getInt();
        return new VivoSecurityKeyResult(resultCode, operateData, keyVersion, IDArr != null ? new String(IDArr) : null, hash, needUpdateKey);
    }
}
