package com.vivo.fingerprint.analysis;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class AnalysisSession implements Parcelable, Cloneable {
    public static final Parcelable.Creator<AnalysisSession> CREATOR = new Parcelable.Creator<AnalysisSession>() { // from class: com.vivo.fingerprint.analysis.AnalysisSession.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AnalysisSession createFromParcel(Parcel in) {
            return new AnalysisSession(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AnalysisSession[] newArray(int size) {
            return new AnalysisSession[size];
        }
    };
    public static final int TYPE_PERFORMANCE = 1;
    public static final int TYPE_UNKNOWN = 0;
    public static final int TYPE_WORKFLOW = 2;
    public ArrayList<AnalysisEvent> events;
    public String name;
    public int type;

    public AnalysisSession() {
    }

    public AnalysisSession(AnalysisSession o) {
        copyFrom(o);
    }

    private void copyFrom(AnalysisSession o) {
        this.name = o.name;
        this.type = o.type;
        if (o.events != null) {
            this.events = new ArrayList<>(o.events);
        }
    }

    public Object clone() {
        AnalysisSession as = null;
        try {
            as = (AnalysisSession) super.clone();
            if (as != null) {
                as.copyFrom(this);
            }
        } catch (CloneNotSupportedException e) {
        }
        return as;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(this.name);
        out.writeInt(this.type);
        out.writeTypedList(this.events);
    }

    protected AnalysisSession(Parcel in) {
        readFromParcel(in);
    }

    public void readFromParcel(Parcel in) {
        this.name = in.readString();
        this.type = in.readInt();
        this.events = in.createTypedArrayList(AnalysisEvent.CREATOR);
    }
}
