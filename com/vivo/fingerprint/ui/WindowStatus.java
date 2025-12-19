package com.vivo.fingerprint.ui;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public final class WindowStatus implements Parcelable {
    public static final Parcelable.Creator<WindowStatus> CREATOR = new Parcelable.Creator<WindowStatus>() { // from class: com.vivo.fingerprint.ui.WindowStatus.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WindowStatus createFromParcel(Parcel in) {
            return new WindowStatus(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WindowStatus[] newArray(int size) {
            return new WindowStatus[size];
        }
    };
    public String owner;
    public String title;
    public int type;

    public WindowStatus(String o, String title, int t) {
        this.owner = o;
        this.title = title;
        this.type = t;
    }

    protected WindowStatus(Parcel in) {
        readFromParcel(in);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(this.owner);
        out.writeInt(this.type);
        out.writeString(this.title);
    }

    public void readFromParcel(Parcel in) {
        this.owner = in.readString();
        this.type = in.readInt();
        this.title = in.readString();
    }
}
