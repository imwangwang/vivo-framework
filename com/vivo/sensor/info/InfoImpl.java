package com.vivo.sensor.info;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.SystemProperties;
import android.util.FtDeviceInfo;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.VivoSensorCallback;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class InfoImpl {
    public static final int DEVICE_STATE_FOLD = 0;
    public static final int DEVICE_STATE_UNFOLD = 1;
    private static final String TAG = "InfoImpl";
    private static VivoSensorCallback.DPCCallback mDPCCallback;
    public static VivoSensorCallback.SceneCallback mSceneCallback;
    public static final boolean OVERSEA = SystemProperties.get("ro.vivo.product.overseas", "no").equals("yes");
    private static float proximity = 5.0f;
    private static float currentBrightnessFloat = 0.5f;
    private static float currentBrightness16383 = -1.0f;
    private static int phoneState = -1;
    private static int screenState = -1;
    private static int motionStatus = 0;
    private static boolean isVideoGame = false;
    private static float lux = 100.0f;
    private static int displayRotation = 0;
    private static ConcurrentHashMap<String, VivoSensorCallback.DPCCallback> mDisplayMap = new ConcurrentHashMap<>();
    private static DisplayManager mDisplayManager = null;
    private static int deviceState = -1;
    public static final boolean mIsFlipPhone = "flip".equals(FtDeviceInfo.getDeviceType());
    public static final boolean mIsFoldPhone = "foldable".equals(FtDeviceInfo.getDeviceType());
    private static InfoImpl mInstance = null;

    public static synchronized InfoImpl getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new InfoImpl(context);
        }
        return mInstance;
    }

    private InfoImpl(Context context) {
        CallingState.getInstance(context);
        InfoManager.getInstance(context);
        mDisplayManager = (DisplayManager) context.getSystemService("display");
    }

    public static void setProximity(float value) {
        proximity = value;
    }

    public static float getProximity() {
        return proximity;
    }

    public static void algoBrightnessChanged(float algo) {
        currentBrightnessFloat = algo;
    }

    public static float getCurrentAlgoFloat() {
        return currentBrightnessFloat;
    }

    public static int getCurrentLcm() {
        return BrightnessImpl.algo2Lcm(currentBrightnessFloat);
    }

    public static int getMotionStatus() {
        return motionStatus;
    }

    public static boolean isVideoGame() {
        return isVideoGame;
    }

    public static float getCurrentLux() {
        return lux;
    }

    public static int getDisplayRotation() {
        return displayRotation;
    }

    public static void setDPCCallback(VivoSensorCallback.DPCCallback callback, String uniqueDisplayId) {
        if (mDisplayMap != null) {
            if (!uniqueDisplayId.startsWith("virtual")) {
                mDisplayMap.put(uniqueDisplayId, callback);
                SElog.e(TAG, "setDPCCallback mDisplayMap.size = " + mDisplayMap.size() + "; map = " + mDisplayMap.toString());
                return;
            }
            return;
        }
        SElog.e(TAG, "setDPCCallback mDisplayMap is null!");
    }

    public static VivoSensorCallback.DPCCallback getDPCCallback() {
        VivoSensorCallback.DPCCallback callback = null;
        boolean isFlipFolded = mIsFlipPhone && getDeviceState() == 0;
        if (mDisplayManager != null) {
            if (isFlipFolded) {
                VivoSensorCallback.DPCCallback callback2 = mDisplayMap.get("local:secondary");
                callback = callback2;
            } else {
                VivoSensorCallback.DPCCallback callback3 = mDisplayMap.get(mDisplayManager.getDisplay(0).getUniqueId());
                callback = callback3;
            }
        } else {
            SElog.e(TAG, "getDPCCallback mDisplayManager is null!");
        }
        if (callback == null) {
            SElog.e(TAG, "getDPCCallback is null! mDisplayMap.size = " + mDisplayMap.size() + "; map = " + mDisplayMap.toString() + "; isFlipFolded = " + isFlipFolded);
        }
        return callback;
    }

    public static void setSceneCallback(VivoSensorCallback.SceneCallback callback) {
        mSceneCallback = callback;
        if (mSceneCallback != null) {
            SElog.d(TAG, "setSceneCallback successfully " + callback);
        } else {
            SElog.d(TAG, "setSceneCallback failed");
        }
    }

    public static VivoSensorCallback.SceneCallback getSceneCallback() {
        return mSceneCallback;
    }

    public static int getCallingState() {
        return InfoManager.callingState;
    }

    public void notifyScreenState(int state) {
        screenState = state;
    }

    public static int getScreenState() {
        return screenState;
    }

    public static int getDeviceState() {
        return InfoManager.getDeviceState();
    }
}
