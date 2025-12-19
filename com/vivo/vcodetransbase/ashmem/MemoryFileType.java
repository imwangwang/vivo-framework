package com.vivo.vcodetransbase.ashmem;

import android.os.MemoryFile;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import com.vivo.common.utils.VLog;
import com.vivo.vcodetransbase.utils.IoUtils;
import java.io.FileDescriptor;
import java.io.FileInputStream;

/* loaded from: classes.dex */
public class MemoryFileType implements IASharedMemory {
    private static final String TAG = "VCode/asm/mf";
    private MemoryFile mMemoryFile;

    @Override // com.vivo.vcodetransbase.ashmem.IASharedMemory
    public byte[] read(Parcel parcel) {
        int size = parcel.readInt();
        if (size <= 0) {
            VLog.e(TAG, "read size <= 0");
            return null;
        }
        VLog.d(TAG, "read size:" + size);
        ParcelFileDescriptor pfd = parcel.readFileDescriptor();
        if (pfd != null) {
            FileInputStream fis = null;
            try {
                fis = new FileInputStream(pfd.getFileDescriptor());
                byte[] data = new byte[size];
                int read = fis.read(data);
                if (read != size) {
                    VLog.e(TAG, "read error[read:" + read + ", size:" + size);
                }
                return data;
            } catch (Exception e) {
                VLog.e(TAG, "read error", e);
            } finally {
                IoUtils.closeSafety(TAG, fis);
                IoUtils.closeSafety(TAG, pfd);
                release();
            }
        }
        VLog.d(TAG, "read pfd is null");
        return null;
    }

    @Override // com.vivo.vcodetransbase.ashmem.IASharedMemory
    public void write(byte[] data, Parcel parcel, int parcelableFlags) {
        int size = data.length;
        if (size <= 0) {
            throw new IllegalArgumentException("data size is 0");
        }
        ParcelFileDescriptor pfd = null;
        try {
            try {
                this.mMemoryFile = new MemoryFile(TAG, size);
                this.mMemoryFile.writeBytes(data, 0, 0, size);
                FileDescriptor fd = this.mMemoryFile.getFileDescriptor();
                pfd = ParcelFileDescriptor.dup(fd);
                parcel.writeInt(size);
                parcel.writeFileDescriptor(pfd.getFileDescriptor());
            } catch (Exception e) {
                release();
                VLog.e(TAG, "write error", e);
            }
        } finally {
            IoUtils.closeSafety(TAG, pfd);
        }
    }

    @Override // com.vivo.vcodetransbase.ashmem.IASharedMemory
    public void release() {
        if (this.mMemoryFile != null) {
            this.mMemoryFile.close();
            this.mMemoryFile = null;
        }
    }
}
