package android.telephony;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class VivoSmsParameters implements Parcelable {
    public static final Parcelable.Creator<VivoSmsParameters> CREATOR = new Parcelable.Creator<VivoSmsParameters>() { // from class: android.telephony.VivoSmsParameters.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoSmsParameters createFromParcel(Parcel source) {
            int format = source.readInt();
            int vp = source.readInt();
            int pid = source.readInt();
            int dcs = source.readInt();
            return new VivoSmsParameters(format, vp, pid, dcs);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoSmsParameters[] newArray(int size) {
            return new VivoSmsParameters[size];
        }
    };
    public int dcs;
    public int format;
    public int pid;
    public int vp;

    public VivoSmsParameters(int format, int vp, int pid, int dcs) {
        this.format = format;
        this.vp = vp;
        this.pid = pid;
        this.dcs = dcs;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.format);
        dest.writeInt(this.vp);
        dest.writeInt(this.pid);
        dest.writeInt(this.dcs);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder(50);
        sb.append("[");
        sb.append(this.format);
        sb.append(", ");
        sb.append(this.vp);
        sb.append(", ");
        sb.append(this.pid);
        sb.append(", ");
        sb.append(this.dcs);
        sb.append("]");
        return sb.toString();
    }
}
