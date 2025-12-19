package com.vivo.clipboard;

import android.os.Parcel;
import android.os.Parcelable;
import java.text.SimpleDateFormat;
import java.util.Date;

/* loaded from: classes.dex */
public class VivoClipInterceptData implements Parcelable {
    public static final Parcelable.Creator<VivoClipInterceptData> CREATOR = new Parcelable.Creator<VivoClipInterceptData>() { // from class: com.vivo.clipboard.VivoClipInterceptData.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoClipInterceptData createFromParcel(Parcel source) {
            return new VivoClipInterceptData(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoClipInterceptData[] newArray(int size) {
            return new VivoClipInterceptData[size];
        }
    };
    private String mAppName;
    private String mDate;
    private int mInterceptType;
    private String mPackageName;
    private long mTime;
    private int mUid;
    private int mUserId;

    public VivoClipInterceptData(String pkgName, String appName, int type, int uid, int userId) {
        this.mPackageName = pkgName;
        this.mAppName = appName;
        this.mInterceptType = type;
        this.mUid = uid;
        this.mUserId = userId;
        this.mTime = System.currentTimeMillis();
        this.mDate = getCurDate(this.mTime);
    }

    public VivoClipInterceptData() {
        this.mTime = System.currentTimeMillis();
        this.mDate = getCurDate(this.mTime);
    }

    public void setAppName(String appName) {
        this.mAppName = appName;
    }

    public String getAppName() {
        return this.mAppName;
    }

    public void setPackageName(String pkgName) {
        this.mPackageName = pkgName;
    }

    public String getPackageName() {
        return this.mPackageName;
    }

    public String getDate() {
        return this.mDate;
    }

    public long getTime() {
        return this.mTime;
    }

    public void setInterceptType(int type) {
        this.mInterceptType = type;
    }

    public int getInterceptType() {
        return this.mInterceptType;
    }

    public void setUid(int uid) {
        this.mUid = uid;
    }

    public int getUid() {
        return this.mUid;
    }

    public void setUserId(int userId) {
        this.mUserId = userId;
    }

    public int getUserId() {
        return this.mUserId;
    }

    public VivoClipInterceptData(Parcel in) {
        this.mAppName = in.readString();
        this.mPackageName = in.readString();
        this.mDate = in.readString();
        this.mTime = in.readLong();
        this.mInterceptType = in.readInt();
        this.mUid = in.readInt();
        this.mUserId = in.readInt();
    }

    private String getCurDate(long time) {
        Date curDate = new Date(time);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return simpleDateFormat.format(curDate);
    }

    public String toString() {
        return "VivoClipInterceptData{mAppName='" + this.mAppName + "', mPackageName='" + this.mPackageName + "', mDate='" + this.mDate + "', mTime=" + this.mTime + ", mInterceptType=" + this.mInterceptType + ", mUid=" + this.mUid + ", mUserId=" + this.mUserId + '}';
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mAppName);
        dest.writeString(this.mPackageName);
        dest.writeString(this.mDate);
        dest.writeLong(this.mTime);
        dest.writeInt(this.mInterceptType);
        dest.writeInt(this.mUid);
        dest.writeInt(this.mUserId);
    }
}
