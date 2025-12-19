package com.vivo.sensor.sensoroperate;

import android.content.Context;
import android.os.Handler;

/* loaded from: classes.dex */
public class FactoryOperationImpl {
    private static FactoryOperationImpl mInstance = null;
    private Context mContext;
    private FactoryManager mFactoryManager;
    private int mFrontDispalyState = -1;
    private ProximityOperation mProxOps;

    public static synchronized FactoryOperationImpl getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new FactoryOperationImpl(context);
        }
        return mInstance;
    }

    private FactoryOperationImpl(Context context) {
        this.mFactoryManager = FactoryManager.getInstance(context);
        this.mProxOps = ProximityOperation.getInstance(context);
        this.mContext = context;
    }

    public void notifyDisplayState(int frontDisplayState) {
        if (this.mFrontDispalyState == frontDisplayState) {
            return;
        }
        this.mFrontDispalyState = frontDisplayState;
        this.mProxOps.notifyDisplayState(frontDisplayState);
    }

    public void notifyDisplayStateAfterRestart() {
        this.mProxOps.notifyDisplayState(this.mProxOps.mFrontDispalyState);
        if (this.mProxOps.mDeviceState != -1) {
            this.mProxOps.notifyDeviceState(this.mProxOps.mDeviceState);
        }
    }

    public void notifyFingerIconChange(boolean show) {
        this.mProxOps.notifyFingerIconChange(show);
    }

    public void notifyUseProxLock(boolean change) {
        this.mProxOps.notifyUseProxLock(change);
    }

    public void notifyDeviceState(int state) {
        ProximityOperation.getInstance(this.mContext).notifyDeviceState(state);
    }

    public void notifyChargeState(boolean isCharging) {
        GyroOperation.getInstance(this.mContext).notifyChargeState(isCharging);
    }

    public void notifyAudioState(int audioState, int volume, int maxVolume) {
        GyroOperation.getInstance(this.mContext).notifyAudioState(audioState, volume, maxVolume);
    }

    public void notifyCameraState(boolean isCameraOpened) {
        GyroOperation.getInstance(this.mContext).notifyCameraState(isCameraOpened);
    }

    public void notifyDisplayOrientation(int orientation) {
        ProximityOperation.getInstance(this.mContext).notifyDisplayOrientation(orientation);
    }

    public void vivoSensorTest(int type, SensorTestResult result, int[] cmd) {
        vivoSensorTest(type, result, cmd, 0L);
    }

    public void vivoSensorTest(int type, SensorTestResult result, int[] cmd, long delay) {
        vivoSensorTest(type, result, cmd, delay, null);
    }

    public void vivoSensorTest(int type, SensorTestResult result, int[] cmd, long delay, SensorTestResultCallback callback) {
        FactoryData param = new FactoryData();
        param.type = type;
        param.result = result;
        param.cmd = cmd;
        param.length = cmd.length;
        param.callback = callback;
        this.mFactoryManager.sendFactoryData(param, delay);
    }

    public void vivoSensorTestV2(int type, SensorTestResultV2 result, int[] cmd) {
        vivoSensorTestV2(type, result, cmd, 0L);
    }

    public void vivoSensorTestV2(int type, SensorTestResultV2 result, int[] cmd, long delay) {
        vivoSensorTestV2(type, result, cmd, delay, null);
    }

    public void vivoSensorTestV2(int type, SensorTestResultV2 result, int[] cmd, long delay, SensorTestResultCallbackV2 callback) {
        FactoryDataV2 param = new FactoryDataV2();
        param.type = type;
        param.result = result;
        param.cmd = cmd;
        param.length = cmd.length;
        param.callback = callback;
        this.mFactoryManager.sendFactoryDataV2(param, delay);
    }

    public Handler getHandler() {
        return FactoryManager.getHandler();
    }
}
