package com.vivo.framework.scenerecognize;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public final class SceneParams implements Parcelable {
    public static final Parcelable.Creator<SceneParams> CREATOR = new Parcelable.Creator<SceneParams>() { // from class: com.vivo.framework.scenerecognize.SceneParams.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SceneParams createFromParcel(Parcel source) {
            return new SceneParams(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SceneParams[] newArray(int size) {
            return new SceneParams[size];
        }
    };
    public static final float INVALID = -9999999.0f;
    private static final int SCENE_PARAMS_SIZE = 6;
    public static final int SCENE_TYPE_ACTIVITY_STATE = 18;
    public static final int SCENE_TYPE_AIRPLANE_TRACK = 16;
    public static final int SCENE_TYPE_CALL_HOLD_SIDE = 17;
    public static final int SCENE_TYPE_DEMO = 1;
    public static final int SCENE_TYPE_DEMO2 = 2;
    public static final int SCENE_TYPE_FP_SHOW = 6;
    public static final int SCENE_TYPE_IN_ELEVATOR = 14;
    public static final int SCENE_TYPE_IN_HIGH_SPEED_RAIL = 13;
    public static final int SCENE_TYPE_IN_VEHICLE = 8;
    public static final int SCENE_TYPE_MAX = 30;
    public static final int SCENE_TYPE_ON_BICYCLE = 12;
    public static final int SCENE_TYPE_ON_FOOT = 3;
    public static final int SCENE_TYPE_ON_FOOT_FAST = 15;
    public static final int SCENE_TYPE_POCKET = 4;
    public static final int SCENE_TYPE_POCKET_FUSION = 6;
    public static final int SCENE_TYPE_PROX_CHECK = 5;
    public static final int SCENE_TYPE_RAISE_HAND = 7;
    public static final int SCENE_TYPE_RUNNING = 11;
    public static final int SCENE_TYPE_STAY = 3;
    public static final int SCENE_TYPE_STILL = 9;
    public static final int SCENE_TYPE_UNKNOWN = 0;
    public static final int SCENE_TYPE_WALKING = 10;
    public static final String STRING_SCENE_TYPE_POCKET = "pocket";
    public static final String STRING_SCENE_TYPE_STAY = "stay";
    private int mActualLength;
    private int mMaxReportLatencyUs;
    private float[] mReserved;
    private int mSamplingPeriodUs;
    private int mSceneType;

    public SceneParams() {
        this.mSceneType = -1;
        this.mSamplingPeriodUs = 3;
        this.mMaxReportLatencyUs = 0;
        this.mActualLength = 0;
        this.mReserved = new float[6];
        for (int i = 0; i < 6; i++) {
            this.mReserved[i] = 0.0f;
        }
    }

    public SceneParams(int sceneType, int samplingPeriodUs, int maxReportLatencyUs) {
        this.mSceneType = sceneType;
        this.mSamplingPeriodUs = samplingPeriodUs;
        this.mMaxReportLatencyUs = maxReportLatencyUs;
        this.mActualLength = 0;
        this.mReserved = new float[6];
        for (int i = 0; i < 6; i++) {
            this.mReserved[i] = 0.0f;
        }
    }

    public SceneParams(Parcel in) {
        this.mSceneType = in.readInt();
        this.mSamplingPeriodUs = in.readInt();
        this.mMaxReportLatencyUs = in.readInt();
        this.mActualLength = in.readInt();
        this.mReserved = new float[6];
        in.readFloatArray(this.mReserved);
    }

    public void setSceneType(int type) {
        this.mSceneType = type;
    }

    public int getSceneType() {
        return this.mSceneType;
    }

    public void setSamplingPeriodUs(int samplingPeriodUs) {
        this.mSamplingPeriodUs = samplingPeriodUs;
    }

    public int getSamplingPeriodUs() {
        return this.mSamplingPeriodUs;
    }

    public void setMaxReportLatencyUs(int maxReportLatencyUs) {
        this.mMaxReportLatencyUs = maxReportLatencyUs;
    }

    public int getMaxReportLatencyUs() {
        return this.mMaxReportLatencyUs;
    }

    public void setParams(float[] values) {
        if (values.length > 6) {
            this.mActualLength = 6;
            for (int i = 0; i < 6; i++) {
                this.mReserved[i] = values[i];
            }
            return;
        }
        this.mActualLength = values.length;
        for (int i2 = 0; i2 < values.length; i2++) {
            this.mReserved[i2] = values[i2];
        }
        for (int j = values.length; j < 6 && j >= 0; j++) {
            this.mReserved[j] = 0.0f;
        }
    }

    public float getParams(int index) {
        if (index < 0 || index >= this.mReserved.length) {
            return -9999999.0f;
        }
        return this.mReserved[index];
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !(obj instanceof SceneParams)) {
            return false;
        }
        SceneParams other = (SceneParams) obj;
        if (this.mSceneType == other.mSceneType && this.mSamplingPeriodUs == other.mSamplingPeriodUs && this.mMaxReportLatencyUs == other.mMaxReportLatencyUs && checkParams(other)) {
            return true;
        }
        return false;
    }

    private boolean checkParams(SceneParams other) {
        if (this.mActualLength != other.mActualLength) {
            return false;
        }
        for (int index = 0; index < this.mActualLength; index++) {
            float diss = this.mReserved[index] - other.mReserved[index];
            if (diss > 1.0E-6f || diss < -1.0E-6f) {
                return false;
            }
        }
        return true;
    }

    public int hashCode() {
        return super.hashCode();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mSceneType);
        dest.writeInt(this.mSamplingPeriodUs);
        dest.writeInt(this.mMaxReportLatencyUs);
        dest.writeInt(this.mActualLength);
        dest.writeFloatArray(this.mReserved);
    }

    public static SceneParams readFromParcel(Parcel in) {
        return new SceneParams(in);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }
}
