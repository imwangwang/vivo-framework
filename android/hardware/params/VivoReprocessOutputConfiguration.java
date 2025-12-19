package android.hardware.params;

import android.hardware.camera2.utils.HashCodeHelpers;
import android.hardware.camera2.utils.SurfaceUtils;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Size;
import android.view.Surface;
import com.android.internal.util.Preconditions;
import com.vivo.common.utils.VLog;
import java.util.Objects;

/* loaded from: classes.dex */
public final class VivoReprocessOutputConfiguration implements Parcelable {
    public static final Parcelable.Creator<VivoReprocessOutputConfiguration> CREATOR = new Parcelable.Creator<VivoReprocessOutputConfiguration>() { // from class: android.hardware.params.VivoReprocessOutputConfiguration.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoReprocessOutputConfiguration createFromParcel(Parcel source) {
            try {
                VivoReprocessOutputConfiguration dst = new VivoReprocessOutputConfiguration(source);
                return dst;
            } catch (Exception e) {
                VLog.e(VivoReprocessOutputConfiguration.TAG, "Exception creating VivoReprocessOutputConfiguration from parcel", e);
                return null;
            }
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoReprocessOutputConfiguration[] newArray(int size) {
            return new VivoReprocessOutputConfiguration[size];
        }
    };
    public static final int ROTATION_0 = 0;
    public static final int ROTATION_180 = 2;
    public static final int ROTATION_270 = 3;
    public static final int ROTATION_90 = 1;
    private static final String TAG = "VivoReprocessOutputConfiguration";
    private final int SURFACE_TYPE_SURFACE_TEXTURE;
    private final int SURFACE_TYPE_SURFACE_VIEW;
    private final int SURFACE_TYPE_UNKNOWN;
    private String mPhysicalCameraId;
    private final int mRotation;
    private Surface mSurface;
    private final int mSurfaceDataspace;
    private final int mSurfaceFormat;
    private int mSurfaceGroupId;
    private final String mSurfaceId;
    private final Size mSurfaceSize;
    private final int mSurfaceType;

    public VivoReprocessOutputConfiguration(Surface surface) {
        this(surface, 0, null);
    }

    public VivoReprocessOutputConfiguration(Surface surface, String physicalId) {
        this(surface, 0, physicalId);
    }

    public VivoReprocessOutputConfiguration(Surface surface, int rotation, String physicalId) {
        this.SURFACE_TYPE_UNKNOWN = -1;
        this.SURFACE_TYPE_SURFACE_VIEW = 0;
        this.SURFACE_TYPE_SURFACE_TEXTURE = 1;
        this.mSurfaceGroupId = -1;
        Preconditions.checkNotNull(surface, "Surface must not be null");
        Preconditions.checkArgumentInRange(rotation, 0, 3, "Rotation constant");
        this.mSurface = surface;
        this.mSurfaceId = surface.toString();
        this.mSurfaceType = -1;
        this.mSurfaceSize = SurfaceUtils.getSurfaceSize(surface);
        this.mSurfaceFormat = SurfaceUtils.getSurfaceFormat(surface);
        this.mSurfaceDataspace = SurfaceUtils.getSurfaceDataspace(surface);
        this.mRotation = rotation;
        this.mPhysicalCameraId = physicalId;
    }

    public void setPhysicalCameraId(String physicalCameraId) {
        if (this.mPhysicalCameraId != null) {
            VLog.w(TAG, "Override physical camera id from" + this.mPhysicalCameraId + " to " + physicalCameraId);
        }
        this.mPhysicalCameraId = physicalCameraId;
    }

    public void setSurfaceGroupId(int groupId) {
        if (this.mSurfaceGroupId != -1) {
            VLog.w(TAG, "Override surface group id from" + this.mSurfaceGroupId + " to " + groupId);
        }
        this.mSurfaceGroupId = groupId;
    }

    public Surface getSurface() {
        if (this.mSurface == null) {
            return null;
        }
        return this.mSurface;
    }

    public VivoReprocessOutputConfiguration(VivoReprocessOutputConfiguration other) {
        this.SURFACE_TYPE_UNKNOWN = -1;
        this.SURFACE_TYPE_SURFACE_VIEW = 0;
        this.SURFACE_TYPE_SURFACE_TEXTURE = 1;
        this.mSurfaceGroupId = -1;
        if (other == null) {
            throw new IllegalArgumentException("VivoReprocessOutputConfiguration shouldn't be null");
        }
        this.mSurface = other.mSurface;
        this.mSurfaceId = other.mSurfaceId;
        this.mSurfaceType = other.mSurfaceType;
        this.mSurfaceSize = other.mSurfaceSize;
        this.mSurfaceFormat = other.mSurfaceFormat;
        this.mSurfaceDataspace = other.mSurfaceDataspace;
        this.mRotation = other.mRotation;
        this.mPhysicalCameraId = other.mPhysicalCameraId;
        this.mSurfaceGroupId = other.mSurfaceGroupId;
    }

    private VivoReprocessOutputConfiguration(Parcel source) {
        this.SURFACE_TYPE_UNKNOWN = -1;
        this.SURFACE_TYPE_SURFACE_VIEW = 0;
        this.SURFACE_TYPE_SURFACE_TEXTURE = 1;
        this.mSurfaceGroupId = -1;
        String sufaceId = source.readString();
        int surfaceType = source.readInt();
        int width = source.readInt();
        int height = source.readInt();
        int format = source.readInt();
        int dataspace = source.readInt();
        int rotation = source.readInt();
        String physicalCameraId = source.readString();
        int surfaceGroupId = source.readInt();
        Surface surface = (Surface) Surface.CREATOR.createFromParcel(source);
        Preconditions.checkArgumentInRange(rotation, 0, 3, "Rotation constant");
        this.mSurfaceId = sufaceId;
        this.mSurfaceType = surfaceType;
        this.mSurfaceSize = new Size(width, height);
        this.mSurfaceFormat = format;
        this.mSurfaceDataspace = dataspace;
        this.mRotation = rotation;
        this.mPhysicalCameraId = physicalCameraId;
        this.mSurfaceGroupId = surfaceGroupId;
        this.mSurface = surface;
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
        dest.writeString(this.mSurfaceId);
        dest.writeInt(this.mSurfaceType);
        dest.writeInt(this.mSurfaceSize.getWidth());
        dest.writeInt(this.mSurfaceSize.getHeight());
        dest.writeInt(this.mSurfaceFormat);
        dest.writeInt(this.mSurfaceDataspace);
        dest.writeInt(this.mRotation);
        dest.writeString(this.mPhysicalCameraId);
        dest.writeInt(this.mSurfaceGroupId);
        this.mSurface.writeToParcel(dest, flags);
    }

    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof VivoReprocessOutputConfiguration)) {
            return false;
        }
        VivoReprocessOutputConfiguration other = (VivoReprocessOutputConfiguration) obj;
        if (Objects.equals(this.mSurfaceId, other.mSurfaceId) && this.mSurfaceType == other.mSurfaceType && this.mSurfaceSize.equals(other.mSurfaceSize) && this.mSurfaceFormat == other.mSurfaceFormat && this.mSurfaceDataspace == other.mSurfaceDataspace && this.mRotation == other.mRotation && Objects.equals(this.mPhysicalCameraId, other.mPhysicalCameraId)) {
            int i = other.mSurfaceGroupId;
        }
        return false;
    }

    public int hashCode() {
        return HashCodeHelpers.hashCode(new int[]{this.mSurfaceId == null ? 0 : this.mSurfaceId.hashCode(), this.mSurfaceSize.hashCode(), this.mSurfaceFormat, this.mSurfaceDataspace, this.mRotation, this.mPhysicalCameraId != null ? this.mPhysicalCameraId.hashCode() : 0, this.mSurfaceGroupId});
    }

    public String toString() {
        if (this.mSurface != null) {
            return String.format("VivoReprocessOutputConfiguration(w:%d, h:%d, format:%d, physicalCamId:%s, groupId:%d, surface:%s)", Integer.valueOf(this.mSurfaceSize.getWidth()), Integer.valueOf(this.mSurfaceSize.getHeight()), Integer.valueOf(this.mSurfaceFormat), this.mPhysicalCameraId, Integer.valueOf(this.mSurfaceGroupId), this.mSurface.toString());
        }
        return String.format("VivoReprocessOutputConfiguration(w:%d, h:%d, format:%d, physicalCamId:%s, groupId:%d, surface:null)", Integer.valueOf(this.mSurfaceSize.getWidth()), Integer.valueOf(this.mSurfaceSize.getHeight()), Integer.valueOf(this.mSurfaceFormat), this.mPhysicalCameraId, Integer.valueOf(this.mSurfaceGroupId));
    }
}
