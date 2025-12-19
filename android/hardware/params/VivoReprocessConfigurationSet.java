package android.hardware.params;

import android.hardware.camera2.CaptureRequest;
import android.hardware.params.VivoReprocessCaptureRequest;
import android.view.Surface;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public final class VivoReprocessConfigurationSet {
    private static final String TAG = "VivoReprocessConfigurationSet";
    private int mGroupId;
    private final String mPhysicalCameraId;
    private VivoReprocessCaptureRequest mSetting;
    private List<VivoReprocessOutputConfiguration> mOutputs = new ArrayList();
    private List<VivoReprocessInputConfiguration> mInputs = new ArrayList();

    public VivoReprocessConfigurationSet(String physicalId) {
        this.mPhysicalCameraId = physicalId;
    }

    public String getPhysicalCameraId() {
        return this.mPhysicalCameraId;
    }

    public void addInputConfiguration(int width, int height, int format) {
        this.mInputs.add(new VivoReprocessInputConfiguration(width, height, format, this.mPhysicalCameraId));
    }

    public void addOutputTarget(Surface surface) {
        this.mOutputs.add(new VivoReprocessOutputConfiguration(surface, this.mPhysicalCameraId));
    }

    public void setSurfaceGroupId(int groupId) {
        for (VivoReprocessOutputConfiguration output : this.mOutputs) {
            output.setSurfaceGroupId(groupId);
        }
        for (VivoReprocessInputConfiguration input : this.mInputs) {
            input.setSurfaceGroupId(groupId);
        }
        this.mGroupId = groupId;
    }

    public void setReprocessConfigParam(CaptureRequest captureRequest) {
        VivoReprocessCaptureRequest.Builder builder = new VivoReprocessCaptureRequest.Builder(captureRequest);
        this.mSetting = builder.build();
    }

    public VivoReprocessCaptureRequest getReprocessConfigParam() {
        return this.mSetting;
    }

    public List<VivoReprocessOutputConfiguration> getOutputConfigurations() {
        return this.mOutputs;
    }

    public List<VivoReprocessInputConfiguration> getInputConfigurations() {
        return this.mInputs;
    }

    public int getSurfaceGroupId() {
        return this.mGroupId;
    }

    public VivoReprocessConfigurationSet(VivoReprocessConfigurationSet other) {
        if (other == null) {
            throw new IllegalArgumentException("VivoReprocessConfigurationSet shouldn't be null");
        }
        this.mPhysicalCameraId = other.mPhysicalCameraId;
        this.mOutputs.addAll(other.mOutputs);
        this.mInputs.addAll(other.mInputs);
        this.mSetting = other.mSetting;
        this.mGroupId = other.mGroupId;
    }
}
