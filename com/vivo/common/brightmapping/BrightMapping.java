package com.vivo.common.brightmapping;

import android.content.Context;
import android.hardware.devicestate.DeviceState;
import android.hardware.devicestate.DeviceStateManager;
import android.os.Handler;
import android.os.HandlerExecutor;
import android.os.HandlerThread;
import android.os.SystemProperties;
import android.util.FtDeviceInfo;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class BrightMapping {
    private static final int DEVICE_STATE_CAMERA_SELFIE = 101;
    private static final int DEVICE_STATE_DOUBLE_SCREEN = 100;
    private static final int DEVICE_STATE_FOLD = 0;
    private static final int DEVICE_STATE_FOLD_LOCK = 103;
    private static final int DEVICE_STATE_FOLD_LOCK_POWER_SAVE = 104;
    private static final int DEVICE_STATE_QUIT_CAMERA_SELFIE = 102;
    private static final int DEVICE_STATE_UNFOLD = 1;
    private static final String TAG = "BrightMapping";
    private static Handler mHandler;
    private BrightMappingNormal mBrightMappingNormal = new BrightMappingNormal();
    private BrightMappingUnFold mBrightMappingUnFold;
    private Context mContext;
    private static boolean DEBUG = SystemProperties.getBoolean("debug.bright.mapping", false);
    private static int deviceState = 0;
    private static HandlerThread callBackThread = null;
    private static boolean isFoldableDevice = "foldable".equals(FtDeviceInfo.getDeviceType());

    public BrightMapping(Context contxt) {
        this.mContext = contxt;
        if (isFoldableDevice) {
            this.mBrightMappingUnFold = new BrightMappingUnFold();
            if (callBackThread == null) {
                callBackThread = new HandlerThread("deviceStateCallBackThread");
                callBackThread.start();
                mHandler = new Handler(callBackThread.getLooper());
                registerDeviceStateCallback();
            }
        }
    }

    private void registerDeviceStateCallback() {
        SElog.d(TAG, "registerDeviceStateCallback");
        DeviceStateManager deviceStateManager = (DeviceStateManager) this.mContext.getSystemService(DeviceStateManager.class);
        if (deviceStateManager != null) {
            deviceStateManager.registerCallback(new HandlerExecutor(mHandler), new FoldListener());
        } else {
            SElog.d(TAG, "registerDeviceStateCallback fail");
        }
    }

    public class FoldListener implements DeviceStateManager.DeviceStateCallback {
        public FoldListener() {
        }

        public final void onDeviceStateChanged(DeviceState state) {
            onStateChanged(state.getIdentifier());
        }

        public final void onStateChanged(int state) {
            if (state == 0 || state == 101 || state == 102 || state == 103 || state == 104) {
                BrightMapping.deviceState = 0;
            } else if (state == 1 || state == 100) {
                BrightMapping.deviceState = 1;
            }
            SElog.d(BrightMapping.TAG, "onStateChanged " + BrightMapping.deviceState);
        }
    }

    public boolean isNeedBrightMapping() {
        if (deviceState == 0) {
            return this.mBrightMappingNormal.isNeedBrightMapping();
        }
        return this.mBrightMappingUnFold.isNeedBrightMapping();
    }

    public int getBrightProgressMin() {
        if (deviceState == 0) {
            return this.mBrightMappingNormal.getBrightProgressMin();
        }
        return this.mBrightMappingUnFold.getBrightProgressMin();
    }

    public int getBrightProgressMax() {
        if (deviceState == 0) {
            return this.mBrightMappingNormal.getBrightProgressMax();
        }
        return this.mBrightMappingUnFold.getBrightProgressMax();
    }

    public int getProgressBarMaxBrightness() {
        if (deviceState == 0) {
            return this.mBrightMappingNormal.getProgressBarMaxBrightness();
        }
        return this.mBrightMappingUnFold.getProgressBarMaxBrightness();
    }

    public int progressMappingToSetting(int progress) {
        if (deviceState == 0) {
            return this.mBrightMappingNormal.progressMappingToSetting(progress);
        }
        return this.mBrightMappingUnFold.progressMappingToSetting(progress);
    }

    public float progressMappingToSettingFloat(int progress) {
        if (deviceState == 0) {
            return this.mBrightMappingNormal.progressMappingToSettingFloat(progress);
        }
        return this.mBrightMappingUnFold.progressMappingToSettingFloat(progress);
    }

    public int settingFloatMappingToProgress(float setingFloat) {
        if (deviceState == 0) {
            return this.mBrightMappingNormal.settingFloatMappingToProgress(setingFloat);
        }
        return this.mBrightMappingUnFold.settingFloatMappingToProgress(setingFloat);
    }

    public int settingMappingToProgress(int setting) {
        if (deviceState == 0) {
            return this.mBrightMappingNormal.settingMappingToProgress(setting);
        }
        return this.mBrightMappingUnFold.settingMappingToProgress(setting);
    }
}
