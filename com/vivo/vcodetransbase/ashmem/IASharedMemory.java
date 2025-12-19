package com.vivo.vcodetransbase.ashmem;

import android.os.Parcel;

/* loaded from: classes.dex */
interface IASharedMemory {
    byte[] read(Parcel parcel);

    void release();

    void write(byte[] bArr, Parcel parcel, int i);
}
