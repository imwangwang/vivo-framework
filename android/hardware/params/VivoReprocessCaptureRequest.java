package android.hardware.params;

import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.impl.CameraMetadataNative;
import android.hardware.camera2.utils.HashCodeHelpers;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.ArraySet;
import android.view.Surface;
import com.vivo.common.utils.VLog;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/* loaded from: classes.dex */
public final class VivoReprocessCaptureRequest implements Parcelable {
    public static final Parcelable.Creator<VivoReprocessCaptureRequest> CREATOR = new Parcelable.Creator<VivoReprocessCaptureRequest>() { // from class: android.hardware.params.VivoReprocessCaptureRequest.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoReprocessCaptureRequest createFromParcel(Parcel source) {
            try {
                VivoReprocessCaptureRequest vivoReprocessCaptureRequest = new VivoReprocessCaptureRequest(source);
                return vivoReprocessCaptureRequest;
            } catch (Exception e) {
                VLog.e(VivoReprocessCaptureRequest.TAG, "Exception creating VivoReprocessCaptureRequest from parcel", e);
                return null;
            }
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoReprocessCaptureRequest[] newArray(int size) {
            return new VivoReprocessCaptureRequest[size];
        }
    };
    private static final String TAG = "VivoReprocessCaptureRequest-JV";
    private CaptureRequest mBaseRequest;
    private boolean mIsStreamIdConverted;
    private int mRequestId;
    private int[] mStreamIdxArray;
    private final ArraySet<Surface> mSurfaceSet;
    private final Object mSurfacesLock;

    private VivoReprocessCaptureRequest() {
        this.mSurfacesLock = new Object();
        this.mSurfaceSet = new ArraySet<>();
        this.mRequestId = -1;
    }

    private VivoReprocessCaptureRequest(VivoReprocessCaptureRequest source, CaptureRequest.Builder baseRequestBuilder) {
        this.mSurfacesLock = new Object();
        this.mSurfaceSet = new ArraySet<>();
        this.mBaseRequest = baseRequestBuilder.build();
        InitByVivoReprocessCaptureRequest(source);
    }

    private VivoReprocessCaptureRequest(VivoReprocessCaptureRequest source, CaptureRequest captureRequest) {
        this.mSurfacesLock = new Object();
        this.mSurfaceSet = new ArraySet<>();
        this.mBaseRequest = captureRequest;
        InitByVivoReprocessCaptureRequest(source);
    }

    private void InitByVivoReprocessCaptureRequest(VivoReprocessCaptureRequest source) {
        this.mRequestId = source.mRequestId;
        this.mIsStreamIdConverted = source.mIsStreamIdConverted;
        if (!this.mIsStreamIdConverted) {
            VLog.w(TAG, "surfaces should be converted into stream Ids");
        } else {
            this.mStreamIdxArray = (int[]) source.mStreamIdxArray.clone();
        }
    }

    public CameraMetadataNative getNativeCopy() {
        return this.mBaseRequest.getNativeCopy();
    }

    public int getRequestId() {
        return this.mRequestId;
    }

    public CaptureRequest getRequest() {
        return this.mBaseRequest;
    }

    public boolean equals(Object other) {
        return (other instanceof VivoReprocessCaptureRequest) && equals((VivoReprocessCaptureRequest) other);
    }

    private boolean equals(VivoReprocessCaptureRequest other) {
        return other != null && this.mRequestId == other.mRequestId && this.mBaseRequest.equals(other.mBaseRequest) && Arrays.equals(this.mStreamIdxArray, other.mStreamIdxArray);
    }

    public int hashCode() {
        return HashCodeHelpers.hashCodeGeneric(new Object[]{Integer.valueOf(this.mRequestId), this.mBaseRequest, this.mStreamIdxArray});
    }

    private VivoReprocessCaptureRequest(Parcel source) {
        this.mSurfacesLock = new Object();
        this.mSurfaceSet = new ArraySet<>();
        this.mRequestId = source.readInt();
        CameraMetadataNative tempSettings = new CameraMetadataNative();
        tempSettings.readFromParcel(source);
        Set<String> physicalCameraIdSet = new HashSet<>();
        physicalCameraIdSet.add("");
        CaptureRequest.Builder builder = new CaptureRequest.Builder(tempSettings, true, 0, "0", null);
        this.mBaseRequest = builder.build();
        synchronized (this.mSurfacesLock) {
            int streamsCount = source.readInt();
            this.mStreamIdxArray = new int[streamsCount];
            for (int i = 0; i < streamsCount; i++) {
                this.mStreamIdxArray[i] = source.readInt();
            }
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mRequestId);
        this.mBaseRequest.getNativeCopy().writeToParcel(dest, flags);
        synchronized (this.mSurfacesLock) {
            int length = 0;
            if (this.mStreamIdxArray != null) {
                length = this.mStreamIdxArray.length;
            }
            dest.writeInt(length);
            for (int i = 0; i < length; i++) {
                dest.writeInt(this.mStreamIdxArray[i]);
            }
        }
    }

    public boolean containsTarget(Surface surface) {
        Iterator<Surface> it = this.mSurfaceSet.iterator();
        while (it.hasNext()) {
            Surface s = it.next();
            if (s == surface) {
                return true;
            }
        }
        return false;
    }

    public static final class Builder {
        private CaptureRequest.Builder mBaseRquestBuilder;
        private CaptureRequest mCaptureRequest;
        private final VivoReprocessCaptureRequest mRequest = new VivoReprocessCaptureRequest();

        public Builder(CameraMetadataNative settings) {
            Set<String> physicalCameraIdSet = new HashSet<>();
            physicalCameraIdSet.add("");
            this.mBaseRquestBuilder = new CaptureRequest.Builder(settings, true, 1, "0", null);
            this.mCaptureRequest = null;
        }

        public Builder(CaptureRequest captureRequest) {
            Set<String> physicalCameraIdSet = new HashSet<>();
            physicalCameraIdSet.add("");
            this.mBaseRquestBuilder = null;
            this.mCaptureRequest = captureRequest;
        }

        public void addTarget(Surface target) {
            synchronized (this.mRequest.mSurfacesLock) {
                this.mRequest.mSurfaceSet.add(target);
            }
        }

        public ArraySet<Surface> getTargets() {
            ArraySet<Surface> surfaces;
            synchronized (this.mRequest.mSurfacesLock) {
                surfaces = this.mRequest.mSurfaceSet;
            }
            return surfaces;
        }

        public void setConvertedStreamIds(int[] streamIds) {
            synchronized (this.mRequest.mSurfacesLock) {
                this.mRequest.mIsStreamIdConverted = true;
                this.mRequest.mStreamIdxArray = (int[]) streamIds.clone();
            }
        }

        public void setRequestId(int requestId) {
            this.mRequest.mRequestId = requestId;
        }

        public void setTag(Object tag) {
            this.mBaseRquestBuilder.setTag(tag);
        }

        public <T> void set(CaptureRequest.Key<T> key, T value) {
            this.mBaseRquestBuilder.set(key, value);
        }

        public VivoReprocessCaptureRequest build() {
            if (this.mBaseRquestBuilder != null) {
                return new VivoReprocessCaptureRequest(this.mBaseRquestBuilder);
            }
            return new VivoReprocessCaptureRequest(this.mCaptureRequest);
        }

        public boolean isEmpty() {
            return this.mBaseRquestBuilder.isEmpty();
        }
    }
}
