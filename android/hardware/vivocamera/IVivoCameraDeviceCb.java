package android.hardware.vivocamera;

import android.hardware.VIFResult;
import android.os.ParcelFileDescriptor;

/* loaded from: classes.dex */
public interface IVivoCameraDeviceCb {
    public static final int ERROR_SERVICE_DIED = 1;

    void onBufferCallback(long j, ParcelFileDescriptor parcelFileDescriptor, int i, int i2, int i3, int i4, int i5, int i6);

    void onCaptureFrameDone(long j);

    void onDeviceUpdate(int i);

    void onError(int i);

    void onVIFInfoUpdate(long j, int i, int i2);

    void onVIFPartialResultCallback(VIFResult vIFResult);

    void onVIFResultCallback(VIFResult vIFResult);

    void onVOPCaptureDone(int i, long j, int i2, int i3, int i4);

    void onVivoNotifyCallback(int i, int i2);
}
