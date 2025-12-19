package com.vivo.sensor.proximity;

import android.os.SystemProperties;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes.dex */
public class ProxDelayTime {
    private static final int GESTURE_DEFAULT = 0;
    private static final int GESTURE_FAR_3 = 3;
    private static final int GESTURE_NEAR_1 = 1;
    private static final int GESTURE_NEAR_2 = 2;
    private static final int GESTURE_NEAR_5 = 5;
    private static final int GESTURE_NEAR_6 = 6;
    private static final int GESTURE_NEAR_8 = 8;
    private static final int GESTURE_NEAR_FRAR_7 = 7;
    private static final int MOTION_FAR = 2;
    private static final int MOTION_FAR_SINGLE_X = 12;
    private static final int MOTION_FAR_SMALL = 22;
    private static final int MOTION_NEAR = 1;
    private static final int MOTION_NEAR_FAR_41 = 41;
    private static final int MOTION_NEAR_SINGLE_X = 11;
    private static final int MOTION_NEAR_SMALL = 21;
    private static final int MOTION_UNKNOWN = -1;
    private static final int NEAR_0 = 0;
    private static final int NEAR_1 = 1;
    private static final int NEAR_2 = 2;
    private static final int NO_SMART_PROX = -2;
    private static final int PHONE_BACKGROUND = 3;
    private static final int PHONE_FOREGROUND = 2;
    private static final int PHONE_SUSPEND = 1;
    private static final int UNKNOWN = -1;
    private static String TAG = "ProxDelayTime";
    private static int mCallState = 0;
    private static String mAppName = "unkown";
    private static int mPositiveTimeProp = Integer.parseInt(SystemProperties.get("persist.sys.debounce_time", "0"));
    private static int mPhoneUIState = 0;
    private static int mSmartProxState = -1;
    private static int mMotion = -1;
    private static int mGesture = -1;
    private static String mTopName = "null";
    private static Map<Integer, String> mProxLockPkgMap = new HashMap();

    public static void callingStateChanged(int state) {
        mCallState = state;
    }

    public static void appChange(String name) {
        mAppName = name;
    }

    public static void handlePhoneUIState(int state) {
        mPhoneUIState = state;
    }

    public static void handleProxLockChange(Map<Integer, String> map) {
        mProxLockPkgMap = map;
    }

    public static void handleSmartProx(int motion, int gesture) {
        if (mMotion == motion && mGesture == gesture) {
            return;
        }
        if (motion == -2 && gesture == -2) {
            mSmartProxState = -2;
        } else if (gesture == 3 || gesture == 0) {
            mSmartProxState = 0;
        } else if (gesture != 2 && motion != 1) {
            mSmartProxState = 1;
        } else {
            mSmartProxState = 2;
        }
        mMotion = motion;
        mGesture = gesture;
        SElog.i(TAG, "motion = " + mMotion + "; gesture = " + mGesture + ", mSmartProxState " + mSmartProxState);
    }

    public static int getCallingPositiveTime() {
        int positiveDelayTime;
        if (mPositiveTimeProp > 0) {
            return mPositiveTimeProp;
        }
        if (!ProxConfig.supportJsonDelayTime()) {
            return 0;
        }
        if (mCallState != 0) {
            if (mPhoneUIState == 2) {
                positiveDelayTime = handlePhoneForeground();
            } else if (mPhoneUIState == 3) {
                positiveDelayTime = handlePhoneBackground();
            } else {
                positiveDelayTime = handlePhoneSuspend();
            }
        } else {
            positiveDelayTime = handlePhoneBackground();
        }
        SElog.i(TAG, "positiveTime = " + positiveDelayTime + "; callState = " + mCallState + "; phoneUiState = " + mPhoneUIState + "; smartProxState = " + mSmartProxState);
        return positiveDelayTime;
    }

    private static int handlePhoneForeground() {
        return ProxConfig.getPositiveForegroundDelayTime();
    }

    private static int handlePhoneBackground() {
        if (mSmartProxState == -2) {
            return ProxConfig.getPositiveBackgroundDelayTime(0);
        }
        if (mSmartProxState == 2) {
            return ProxConfig.getPositiveBackgroundDelayTime(0);
        }
        if (mSmartProxState == 1) {
            return ProxConfig.getPositiveBackgroundDelayTime(1);
        }
        return ProxConfig.getPositiveBackgroundDelayTime(2);
    }

    private static int handlePhoneSuspend() {
        if (mSmartProxState == -2) {
            return ProxConfig.getPositiveSuspendDelayTime(0);
        }
        if (mSmartProxState == 2) {
            return ProxConfig.getPositiveSuspendDelayTime(0);
        }
        if (mSmartProxState == 1) {
            return ProxConfig.getPositiveSuspendDelayTime(1);
        }
        return ProxConfig.getPositiveSuspendDelayTime(2);
    }

    public static int getAppPositiveTime() {
        int positiveDelayTime;
        if (proxDelayAppForeground()) {
            positiveDelayTime = handlePhoneForeground();
        } else {
            int positiveDelayTime2 = handlePhoneBackground();
            positiveDelayTime = Math.max(600, positiveDelayTime2);
        }
        SElog.i(TAG, "positiveTime = " + positiveDelayTime + "; topName = " + mTopName + "; smartProxState = " + mSmartProxState);
        return positiveDelayTime;
    }

    private static boolean proxDelayAppForeground() {
        for (String app : ProxConfig.getProxDelayAppList()) {
            if (mTopName.contains(app)) {
                return true;
            }
        }
        return false;
    }

    public static void notifyAppChange(String topName) {
        mTopName = topName;
    }

    public static boolean appShouldDelayProx() {
        if (BrightnessImpl.isUnderProx()) {
            return false;
        }
        for (String app : ProxConfig.getProxDelayAppList()) {
            if (mProxLockPkgMap.containsValue(app)) {
                return true;
            }
        }
        return false;
    }
}
