package com.vivo.vcodetransbase.ashmem;

import android.os.Parcel;
import android.os.SharedMemory;
import com.vivo.common.utils.VLog;
import java.nio.ByteBuffer;

/* loaded from: classes.dex */
public class SharedMemoryType implements IASharedMemory {
    private static final String TAG = "VCode/asm/sm";
    private ByteBuffer mMapping;
    private SharedMemory mSharedMemory;

    @Override // com.vivo.vcodetransbase.ashmem.IASharedMemory
    public byte[] read(Parcel parcel) {
        int size = parcel.readInt();
        if (size <= 0) {
            VLog.e(TAG, "read size is 0");
            return null;
        }
        this.mSharedMemory = (SharedMemory) parcel.readParcelable(SharedMemory.class.getClassLoader());
        try {
            if (this.mSharedMemory == null) {
                VLog.e(TAG, "read SharedMemory is null");
                return null;
            }
            try {
                this.mMapping = this.mSharedMemory.mapReadOnly();
                if (this.mMapping != null) {
                    int read = this.mSharedMemory.getSize();
                    if (read != size) {
                        VLog.e(TAG, "read error read:" + read + ", size:" + size);
                        return null;
                    }
                    byte[] data = new byte[size];
                    for (int i = 0; i < size; i++) {
                        data[i] = this.mMapping.get(i);
                    }
                    return data;
                }
            } catch (Exception e) {
                VLog.e(TAG, "read error", e);
            }
            return null;
        } finally {
            release();
        }
    }

    @Override // com.vivo.vcodetransbase.ashmem.IASharedMemory
    public void write(byte[] data, Parcel parcel, int parcelableFlags) {
        int size = data.length;
        if (size <= 0) {
            throw new IllegalArgumentException("data size is 0");
        }
        try {
            this.mSharedMemory = SharedMemory.create(TAG, size);
            this.mMapping = this.mSharedMemory.mapReadWrite();
            this.mMapping.put(data);
            parcel.writeInt(size);
            parcel.writeParcelable(this.mSharedMemory, parcelableFlags);
        } catch (Exception e) {
            release();
            VLog.e(TAG, "ErrnoException " + e.getMessage());
        }
    }

    @Override // com.vivo.vcodetransbase.ashmem.IASharedMemory
    public void release() {
        if (this.mSharedMemory != null) {
            SharedMemory.unmap(this.mMapping);
            this.mSharedMemory.close();
            this.mMapping = null;
            this.mSharedMemory = null;
        }
    }
}
