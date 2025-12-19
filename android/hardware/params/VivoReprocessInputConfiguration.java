package android.hardware.params;

import android.hardware.camera2.utils.HashCodeHelpers;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.Surface;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public final class VivoReprocessInputConfiguration implements Parcelable {
    public static final Parcelable.Creator<VivoReprocessInputConfiguration> CREATOR = new Parcelable.Creator<VivoReprocessInputConfiguration>() { // from class: android.hardware.params.VivoReprocessInputConfiguration.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoReprocessInputConfiguration createFromParcel(Parcel source) {
            try {
                VivoReprocessInputConfiguration dst = new VivoReprocessInputConfiguration(source);
                return dst;
            } catch (Exception e) {
                VLog.e(VivoReprocessInputConfiguration.TAG, "Exception creating VivoReprocessOutputConfiguration from parcel", e);
                return null;
            }
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoReprocessInputConfiguration[] newArray(int size) {
            return new VivoReprocessInputConfiguration[size];
        }
    };
    private static final String TAG = "VivoReprocessInputConfiguration";
    private final int mFormat;
    private final int mHeight;
    private final String mPhysicalCameraId;
    private Surface mSurface;
    private int mSurfaceGroupId;
    private String mSurfaceId;
    private final int mWidth;

    public VivoReprocessInputConfiguration(int width, int height, int format, String physicalCameraId) {
        this.mSurfaceGroupId = -1;
        this.mWidth = width;
        this.mHeight = height;
        this.mFormat = format;
        this.mPhysicalCameraId = physicalCameraId;
    }

    public void setSurfaceGroupId(int groupId) {
        if (this.mSurfaceGroupId != -1) {
            VLog.w(TAG, "Override surface group id from" + this.mSurfaceGroupId + " to " + groupId);
        }
        this.mSurfaceGroupId = groupId;
    }

    public void setSurface(Surface surface) {
        this.mSurface = surface;
        this.mSurfaceId = surface.toString();
    }

    public int getWidth() {
        return this.mWidth;
    }

    public int getHeight() {
        return this.mHeight;
    }

    public int getFormat() {
        return this.mFormat;
    }

    public String getPhysicalCameraId() {
        return this.mPhysicalCameraId;
    }

    public int getSurfaceGroupId() {
        return this.mSurfaceGroupId;
    }

    public String getSurfaceId() {
        return this.mSurfaceId;
    }

    public Surface getSurface() {
        if (this.mSurface == null) {
            return null;
        }
        return this.mSurface;
    }

    private VivoReprocessInputConfiguration(Parcel source) {
        this.mSurfaceGroupId = -1;
        this.mWidth = source.readInt();
        this.mHeight = source.readInt();
        this.mFormat = source.readInt();
        this.mPhysicalCameraId = source.readString();
        this.mSurfaceGroupId = source.readInt();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        if (dest == null) {
            throw new IllegalArgumentException("dest must not be null");
        }
        dest.writeInt(this.mWidth);
        dest.writeInt(this.mHeight);
        dest.writeInt(this.mFormat);
        dest.writeString(this.mPhysicalCameraId);
        dest.writeInt(this.mSurfaceGroupId);
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof VivoReprocessInputConfiguration)) {
            return false;
        }
        VivoReprocessInputConfiguration otherInputConfig = (VivoReprocessInputConfiguration) obj;
        return otherInputConfig.getWidth() == this.mWidth && otherInputConfig.getHeight() == this.mHeight && otherInputConfig.getFormat() == this.mFormat;
    }

    public int hashCode() {
        return HashCodeHelpers.hashCode(new int[]{this.mWidth, this.mHeight, this.mFormat, this.mSurfaceGroupId, this.mPhysicalCameraId.hashCode()});
    }

    public String toString() {
        if (this.mSurface != null) {
            return String.format("VivoReprocessInputConfiguration(w:%d, h:%d, format:%d, physicalCamId:%s, groupId:%d, surface:%s)", Integer.valueOf(this.mWidth), Integer.valueOf(this.mHeight), Integer.valueOf(this.mFormat), this.mPhysicalCameraId, Integer.valueOf(this.mSurfaceGroupId), this.mSurface.toString());
        }
        return String.format("VivoReprocessInputConfiguration(w:%d, h:%d, format:%d, physicalCamId:%s, groupId:%d, surface:null)", Integer.valueOf(this.mWidth), Integer.valueOf(this.mHeight), Integer.valueOf(this.mFormat), this.mPhysicalCameraId, Integer.valueOf(this.mSurfaceGroupId));
    }
}
