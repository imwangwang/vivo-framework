package com.vivo.vcodetransbase.ashmem;

import android.os.Parcel;
import android.os.Parcelable;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class ASharedMemoryCompat implements Parcelable {
    public static final Parcelable.Creator<ASharedMemoryCompat> CREATOR = new Parcelable.Creator<ASharedMemoryCompat>() { // from class: com.vivo.vcodetransbase.ashmem.ASharedMemoryCompat.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ASharedMemoryCompat createFromParcel(Parcel parcel) {
            return new ASharedMemoryCompat(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ASharedMemoryCompat[] newArray(int size) {
            return new ASharedMemoryCompat[size];
        }
    };
    private static final String TAG = "VCode/Asm";
    private static final int TYPE_FILE_DESCRIPTOR = 0;
    private static final int TYPE_SHARED_MEMORY = 1;
    private IASharedMemory mAshMem;
    private byte[] mData;

    public ASharedMemoryCompat() {
    }

    private ASharedMemoryCompat(Parcel parcel) {
        int sharedType = parcel.readInt();
        StringBuilder sb = new StringBuilder();
        sb.append("create:").append(parcel).append("[type=").append(sharedType).append("]");
        VLog.d(TAG, sb.toString());
        switch (sharedType) {
            case 0:
                this.mAshMem = new MemoryFileType();
                break;
            case 1:
                this.mAshMem = new SharedMemoryType();
                break;
            default:
                VLog.e(TAG, "ASharedMemoryCompat invalid type");
                return;
        }
        this.mData = this.mAshMem.read(parcel);
    }

    public byte[] getData() {
        if (this.mData == null) {
            return null;
        }
        return (byte[]) this.mData.clone();
    }

    public void setData(byte[] bytes) {
        if (bytes != null) {
            this.mData = (byte[]) bytes.clone();
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(1);
        this.mAshMem = new SharedMemoryType();
        this.mAshMem.write(this.mData, dest, flags);
    }

    public void release() {
        if (this.mAshMem != null) {
            this.mAshMem.release();
        }
        this.mData = null;
    }

    protected void finalize() throws Throwable {
        super.finalize();
        release();
        VLog.d(TAG, "finalize");
    }
}
