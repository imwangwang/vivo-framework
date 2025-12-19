package com.vivo.framework.scenerecognize;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class SceneEvent implements Parcelable {
    public static final Parcelable.Creator<SceneEvent> CREATOR = new Parcelable.Creator<SceneEvent>() { // from class: com.vivo.framework.scenerecognize.SceneEvent.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SceneEvent createFromParcel(Parcel source) {
            return new SceneEvent(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SceneEvent[] newArray(int size) {
            return new SceneEvent[size];
        }
    };
    public int accuracy;
    private int size;
    public long timestamp;
    public float[] values;

    SceneEvent() {
        this.size = 16;
        this.values = new float[this.size];
        this.accuracy = -1;
        this.timestamp = -1L;
    }

    public SceneEvent(float[] values, int accuracy, long timestamp) {
        this.size = values.length;
        this.values = values;
        this.accuracy = accuracy;
        this.timestamp = timestamp;
    }

    public SceneEvent(Parcel in) {
        this.size = in.readInt();
        this.values = new float[this.size];
        in.readFloatArray(this.values);
        this.accuracy = in.readInt();
        this.timestamp = in.readLong();
    }

    public static SceneEvent readFromParcel(Parcel in) {
        return new SceneEvent(in);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.size);
        dest.writeFloatArray(this.values);
        dest.writeInt(this.accuracy);
        dest.writeLong(this.timestamp);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }
}
