package android.hardware.params;

import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.CaptureResult;
import android.hardware.camera2.impl.CameraMetadataNative;
import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class VivoReprocessCaptureResult extends CaptureResult implements Parcelable {
    public static final Parcelable.Creator<VivoReprocessCaptureResult> CREATOR = new Parcelable.Creator<VivoReprocessCaptureResult>() { // from class: android.hardware.params.VivoReprocessCaptureResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoReprocessCaptureResult createFromParcel(Parcel source) {
            int requestId = source.readInt();
            int partialResultCount = source.readInt();
            CameraMetadataNative tempResult = new CameraMetadataNative();
            tempResult.readFromParcel(source);
            return new VivoReprocessCaptureResult(requestId, partialResultCount, tempResult);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoReprocessCaptureResult[] newArray(int size) {
            return new VivoReprocessCaptureResult[size];
        }
    };
    private int mPartialResultCount;
    private int mRequestId;
    private VivoReprocessCaptureRequest mVivoReprocessCaptureRequest;

    public void setVivoReprocessCaptureRequest(VivoReprocessCaptureRequest request) {
        this.mVivoReprocessCaptureRequest = request;
    }

    @Override // android.hardware.camera2.CaptureResult
    public CaptureRequest getRequest() {
        if (this.mVivoReprocessCaptureRequest != null) {
            return this.mVivoReprocessCaptureRequest.getRequest();
        }
        return null;
    }

    public VivoReprocessCaptureResult(int requestId, int partialResultCount, CameraMetadataNative results) {
        super(results, -1);
        this.mRequestId = requestId;
        this.mPartialResultCount = partialResultCount;
    }

    public VivoReprocessCaptureResult(int requestId, CameraMetadataNative results) {
        super(results, -1);
        this.mRequestId = requestId;
        this.mPartialResultCount = 0;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mRequestId);
        dest.writeInt(this.mPartialResultCount);
        super.getNativeCopy().writeToParcel(dest, flags);
    }

    public int getRequestId() {
        return this.mRequestId;
    }
}
