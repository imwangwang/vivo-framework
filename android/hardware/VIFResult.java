package android.hardware;

import android.hardware.camera2.CaptureResult;
import android.hardware.camera2.impl.CameraMetadataNative;
import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class VIFResult extends CaptureResult implements Parcelable {
    public static final Parcelable.Creator<VIFResult> CREATOR = new Parcelable.Creator<VIFResult>() { // from class: android.hardware.VIFResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VIFResult createFromParcel(Parcel source) {
            long captureId = source.readLong();
            CameraMetadataNative tempResult = new CameraMetadataNative();
            tempResult.readFromParcel(source);
            return new VIFResult(captureId, tempResult);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VIFResult[] newArray(int size) {
            return new VIFResult[size];
        }
    };
    private long mCaptureId;

    public VIFResult(long captureId, CameraMetadataNative results) {
        super(results, -1);
        this.mCaptureId = captureId;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
    }

    public long getCaptureId() {
        return this.mCaptureId;
    }
}
