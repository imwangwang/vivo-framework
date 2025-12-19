package com.vivo.fingerprint.analysis;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class AnalysisEvent implements Parcelable, Cloneable {
    public static final Parcelable.Creator<AnalysisEvent> CREATOR = new Parcelable.Creator<AnalysisEvent>() { // from class: com.vivo.fingerprint.analysis.AnalysisEvent.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AnalysisEvent createFromParcel(Parcel in) {
            return new AnalysisEvent(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AnalysisEvent[] newArray(int size) {
            return new AnalysisEvent[size];
        }
    };
    public static final int FLAG_BEGIN = 1;
    public static final int FLAG_CANCEL = 16;
    public static final int FLAG_NAIL = 64;
    public static final int FLAG_NONE = 0;
    public static final int FLAG_OPTION = 4;
    public static final int FLAG_OVER = 2;
    public static final int FLAG_PAIRABLE = 32;
    public static final int FLAG_REQUIRE = 8;
    public int flags;
    public String name;
    public String timebase;
    public long[] timestamp;
    public String value;

    public AnalysisEvent() {
    }

    public AnalysisEvent(AnalysisEvent o) {
        this.name = o.name;
        this.value = o.value;
        this.timebase = o.timebase;
        this.flags = o.flags;
        if (o.timestamp != null) {
            this.timestamp = new long[o.timestamp.length];
            System.arraycopy(o.timestamp, 0, this.timestamp, 0, o.timestamp.length);
        }
    }

    public Object clone() {
        return new AnalysisEvent(this);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(this.name);
        out.writeString(this.value);
        out.writeString(this.timebase);
        out.writeInt(flags);
        if (this.timestamp != null) {
            int N = this.timestamp.length;
            out.writeInt(N);
            for (int i = 0; i < N; i++) {
                out.writeLong(this.timestamp[i]);
            }
            return;
        }
        out.writeInt(-1);
    }

    protected AnalysisEvent(Parcel in) {
        readFromParcel(in);
    }

    public void readFromParcel(Parcel in) {
        this.name = in.readString();
        this.value = in.readString();
        this.timebase = in.readString();
        this.flags = in.readInt();
        int N = in.readInt();
        this.timestamp = new long[N];
        for (int i = 0; i < N; i++) {
            this.timestamp[i] = in.readLong();
        }
    }
}
