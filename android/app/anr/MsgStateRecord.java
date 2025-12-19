package android.app.anr;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class MsgStateRecord implements Parcelable {
    private static final int MAX_POOL_SIZE = 50;
    private static MsgStateRecord sPool;
    public String binderCall;
    public boolean blocking;
    public long cpuDuration;
    public long duration;
    public long idleDuration;
    boolean interestOnLoad;
    public int msgCount;
    public String msgKey;
    public MsgStateRecord next;
    public String pendingMessage;
    public int stackTraceIndex;
    public List<String> stackTraces;
    public List<Integer> stackTracesDuration;
    public long timeStamp;
    public static final Parcelable.Creator<MsgStateRecord> CREATOR = new Parcelable.Creator<MsgStateRecord>() { // from class: android.app.anr.MsgStateRecord.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MsgStateRecord createFromParcel(Parcel source) {
            return new MsgStateRecord(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MsgStateRecord[] newArray(int size) {
            return new MsgStateRecord[size];
        }
    };
    private static final Object POOL_LOCK = new Object();
    private static int sPoolSize = 0;

    private MsgStateRecord() {
        this.stackTraceIndex = 0;
        this.binderCall = null;
        this.pendingMessage = null;
        this.next = null;
        this.interestOnLoad = false;
    }

    private MsgStateRecord(Parcel in) {
        this.stackTraceIndex = 0;
        this.binderCall = null;
        this.pendingMessage = null;
        this.next = null;
        this.interestOnLoad = false;
        this.duration = in.readLong();
        this.cpuDuration = in.readLong();
        this.msgCount = in.readInt();
        this.msgKey = in.readString();
        int traceSize = in.readInt();
        if (traceSize > 0) {
            this.stackTraces = new ArrayList(traceSize);
            this.stackTracesDuration = new ArrayList(traceSize);
            for (int i = 0; i < traceSize; i++) {
                this.stackTraces.add(in.readString());
                this.stackTracesDuration.add(Integer.valueOf(in.readInt()));
            }
        }
        this.blocking = in.readBoolean();
        this.timeStamp = in.readLong();
        this.binderCall = in.readString();
        this.interestOnLoad = in.readBoolean();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(this.duration);
        dest.writeLong(this.cpuDuration);
        dest.writeInt(this.msgCount);
        dest.writeString(this.msgKey);
        int size = this.stackTraces == null ? 0 : this.stackTraces.size();
        dest.writeInt(size);
        if (size > 0) {
            for (int i = 0; i < size; i++) {
                dest.writeString(this.stackTraces.get(i));
                dest.writeInt(this.stackTracesDuration.get(i).intValue());
            }
        }
        dest.writeBoolean(this.blocking);
        dest.writeLong(this.timeStamp);
        dest.writeString(this.binderCall);
        dest.writeBoolean(this.interestOnLoad);
    }

    public String toString() {
        StringBuilder builder = new StringBuilder();
        if (this.msgKey != null) {
            builder.append("Message: ").append(this.msgKey);
        } else {
            builder.append("MessageCollection count:").append(this.msgCount);
        }
        builder.append("    timestamp:").append(this.timeStamp);
        builder.append("\n");
        builder.append("    duration: ").append(this.duration / 1000).append("    cpuDuration: ").append(this.cpuDuration / 1000).append("    idleDuration: ").append(this.idleDuration).append("\n");
        if (this.binderCall != null) {
            builder.append("binder call:").append(this.binderCall).append("\n");
        }
        if (this.stackTraces != null) {
            int size = this.stackTraces.size();
            builder.append("trace size: ").append(size).append("\n");
            for (int i = 0; i < size; i++) {
                builder.append("blocked at least ").append(this.stackTracesDuration.get(i)).append("ms in:").append("\n").append(this.stackTraces.get(i)).append("\n");
            }
        }
        return builder.toString();
    }

    public String toFormatString(String prefix) {
        StringBuilder builder = new StringBuilder();
        if (this.msgKey != null) {
            builder.append(prefix).append("Message:").append(this.msgKey).append("\n");
        } else if (this.msgCount >= 0) {
            builder.append(prefix).append("MessageCollection:").append("\n").append(prefix).append("    count:").append(this.msgCount).append("\n");
        }
        builder.append(prefix).append("    timestamp:").append(this.timeStamp).append("\n");
        if (this.duration > 0 || this.cpuDuration > 0) {
            builder.append(prefix).append("    duration:").append(this.duration / 1000).append("\n").append(prefix).append("    cpuDuration:").append(this.cpuDuration / 1000).append("\n");
        }
        if (this.idleDuration > 0) {
            builder.append(prefix).append("    idleDuration:").append(this.idleDuration).append("\n");
        }
        if (this.stackTraces != null) {
            int size = this.stackTraces.size();
            builder.append(prefix).append("    traceSize: ").append(size).append("\n");
            for (int i = 0; i < size; i++) {
                builder.append(prefix).append("    blockedTime:").append(this.stackTracesDuration.get(i)).append("\n").append(this.stackTraces.get(i));
            }
        }
        return builder.toString();
    }

    public static MsgStateRecord obtainRecord() {
        synchronized (POOL_LOCK) {
            if (sPool != null) {
                MsgStateRecord m = sPool;
                sPool = m.next;
                m.next = null;
                sPoolSize--;
                return m;
            }
            return new MsgStateRecord();
        }
    }

    public void recycle() {
        this.duration = 0L;
        this.cpuDuration = 0L;
        this.idleDuration = 0L;
        this.msgCount = 0;
        this.msgKey = null;
        this.blocking = false;
        this.timeStamp = 0L;
        this.stackTraces = null;
        this.stackTracesDuration = null;
        this.stackTraceIndex = 0;
        this.binderCall = null;
        this.pendingMessage = null;
        this.interestOnLoad = false;
        synchronized (POOL_LOCK) {
            if (sPoolSize < 50) {
                this.next = sPool;
                sPool = this;
                sPoolSize++;
            }
        }
    }
}
