package android.hardware.vivocamera;

import android.os.ParcelFileDescriptor;

/* loaded from: classes.dex */
public abstract class VivoCameraDevice implements AutoCloseable {
    public abstract void Get3ADebugInfo(ParcelFileDescriptor parcelFileDescriptor, int i);

    public abstract void GetConfigInfo(ParcelFileDescriptor parcelFileDescriptor, String str);

    public abstract int GetConfigInfoSize(String str);

    public abstract int GetCurrent3AInfoSize();

    @Override // java.lang.AutoCloseable
    public abstract void close();

    public abstract void initialize();
}
