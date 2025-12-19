package com.vivo.sensor.sensoroperate;

import android.content.Context;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class GyroOperation {
    private static final int MSG_NOTIFY_CAMERA_CLOSED = 2;
    private static final int MSG_NOTIFY_CAMERA_OPENED = 1;
    private static final int MSG_NOTIFY_CHARGING_STATE = 1;
    private static final int MSG_NOTIFY_NOT_CHARGING_STATE = 2;
    private static final String TAG = "GyroOperation";
    private Context mContext;
    private static boolean mIsCharging = false;
    private static boolean mIsCameraOpened = false;
    private static int mAudioState = 0;
    private static int mVolume = 0;
    private static int mMaxVolume = 0;
    private static GyroOperation mInstance = null;

    public static synchronized GyroOperation getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new GyroOperation(context);
        }
        return mInstance;
    }

    private GyroOperation(Context context) {
        this.mContext = context;
    }

    public void notifyChargeState(boolean isCharging) {
        SElog.i(TAG, "notifyChargeState isCharging = " + isCharging + " , mIsCharging = " + mIsCharging);
        if (mIsCharging == isCharging) {
            return;
        }
        mIsCharging = isCharging;
        int[] args = {isCharging ? 1 : 2, 0, 0};
        sendFactoryData(2048, args, 0L);
    }

    public void notifyAudioState(int audioState, int volume, int maxVolume) {
        SElog.i(TAG, "notifyAudioState audioState = " + audioState + " , volume = " + volume + " , maxVolume = " + maxVolume);
        if (audioState == mAudioState && volume == mVolume && maxVolume == mMaxVolume) {
            return;
        }
        mAudioState = audioState;
        mVolume = volume;
        mMaxVolume = maxVolume;
        int[] args = {audioState, volume, maxVolume};
        sendFactoryData(VivoSensorTest.SENSOR_COMMAND_NOTIFY_AUDIO_STATE, args, 0L);
    }

    public void notifyCameraState(boolean isCameraOpened) {
        SElog.i(TAG, "notifyCameraState isCameraOpened = " + isCameraOpened);
        if (isCameraOpened == mIsCameraOpened) {
            return;
        }
        mIsCameraOpened = isCameraOpened;
        int[] args = {isCameraOpened ? 1 : 2, 0, 0};
        sendFactoryData(VivoSensorTest.SENSOR_COMMAND_NOTIFY_CAMERA_STATE, args, 0L);
    }

    private void sendFactoryData(int type, int[] cmd, long delay) {
        SensorTestResult result = new SensorTestResult();
        FactoryData param = new FactoryData();
        param.type = type;
        param.result = result;
        param.cmd = cmd;
        param.length = cmd.length;
        param.callback = null;
        FactoryManager.getInstance(this.mContext).sendFactoryData(param, 0L);
    }
}
