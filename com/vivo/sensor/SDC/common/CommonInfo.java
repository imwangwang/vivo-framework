package com.vivo.sensor.SDC.common;

import android.app.ActivityTaskManager;
import android.app.IActivityTaskManager;
import android.os.SystemClock;
import android.util.FtDeviceInfo;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.SDC.brightness.scene.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class CommonInfo {
    public static final int MAIN_SCREEN = 1;
    public static final int SECOND_SCREEN = 0;
    public static final int WAKE_UP_FOR_AIKEY_REASON = 57;
    public static final int WAKE_UP_FOR_DEFAULT_REASON = 50;
    public static final int WAKE_UP_FOR_DEVICEEXPAND_REASON = 63;
    public static final int WAKE_UP_FOR_DOUBLETAP_REASON = 51;
    public static final int WAKE_UP_FOR_FACE_REASON = 59;
    public static final int WAKE_UP_FOR_FLINGERPRINT_REASON = 52;
    public static final int WAKE_UP_FOR_FORCE_LONG_PRESS_REASON = 65;
    public static final int WAKE_UP_FOR_HALL_REASON = 64;
    public static final int WAKE_UP_FOR_POCKETMODE_REASON = 53;
    public static final int WAKE_UP_FOR_RAISEUP_REASON = 54;
    public static final int WAKE_UP_FOR_SMARTKEY_REASON = 56;
    public static final int WAKE_UP_FOR_SMARTWAKE_REASON = 58;
    public static final int WAKE_UP_FOR_VIVO_HALL_SENSOR_REASON = 62;
    public static final int WAKE_UP_FOR_VIVO_KEYBOARD_REASON = 60;
    public static final int WAKE_UP_FOR_VIVO_TOUCHPAD_REASON = 61;
    public static final int WAKE_UP_FOR_WAKEUPKEYT_REASON = 55;
    private static String TAG = "SDCCommon";
    private static int mFoldAngle = -1;
    private static int mWakeUpReason = -1;
    private static int mFoldState = -1;
    private static int mDeviceState = -1;
    private static long mScreenOnTime = -1;
    private static long mScreenOffTime = -1;
    private static int mScreenOnType = -1;
    private static int mScreenOffType = -1;
    private static int mLastScreenOnType = -1;
    private static int mPortrait = -1;
    private static String mCurrentPkg = "unknown";
    private static String mLastPkg = "unknown";
    private static String mType = "-1";
    private static String mSubType = "-1";
    private static String mAudioTrackPkg = "unknown";
    private static int mAudioDevice = -1;
    private static int mAudioState = -1;
    private static long mPkgChangeTime = -1;
    private static boolean mIsBootCompleted = false;
    private static boolean mScreenOn = false;
    private static int mHolsterHallState = -1;
    private static int mCallingState = 0;
    private static int mCallingUI = 0;
    private static int mWindowOri = 0;
    private static String mCurAccData = "0*0*0";

    public static String stringArrayToStr(String[] arr) {
        String str = "";
        for (int i = 0; i < arr.length; i++) {
            if (i == 0) {
                str = arr[i];
            } else {
                str = str + "_" + arr[i];
            }
        }
        return str;
    }

    public static String intArrayToStr(int[] arr) {
        String str = "";
        for (int i = 0; i < arr.length; i++) {
            if (i == 0) {
                str = arr[i] + "";
            } else {
                str = str + "-" + arr[i];
            }
        }
        return str;
    }

    public static String arrayListToString(ArrayList<String> value) {
        String result = "(";
        int index = 1;
        Iterator<String> iter = value.iterator();
        while (iter.hasNext()) {
            int index2 = index + 1;
            if (index == 1) {
                result = result + "{" + iter.next() + "}";
                index = index2;
            } else {
                result = result + ",{" + iter.next() + "}";
                index = index2;
            }
        }
        return result + ")";
    }

    public static String getTopAppClass() {
        try {
            IActivityTaskManager iatm = ActivityTaskManager.getService();
            ActivityTaskManager.RootTaskInfo info = iatm.getFocusedRootTaskInfo();
            String pkg = info.topActivity.getClassName();
            return pkg == null ? "unknown" : pkg;
        } catch (Exception e) {
            SElog.e(TAG, "get getTopAppClass exception:" + e);
            return "unknown";
        }
    }

    public static String getTopAppPackage() {
        try {
            IActivityTaskManager iatm = ActivityTaskManager.getService();
            ActivityTaskManager.RootTaskInfo info = iatm.getFocusedRootTaskInfo();
            String pkg = info.topActivity.getPackageName();
            if (pkg == null) {
                pkg = "unknown";
            }
            mCurrentPkg = pkg;
            return pkg;
        } catch (Exception e) {
            SElog.e(TAG, "get getTopAppPackage exception:" + e);
            return "unknown";
        }
    }

    public static String getTopAppPackageAndClass() {
        try {
            IActivityTaskManager iatm = ActivityTaskManager.getService();
            ActivityTaskManager.RootTaskInfo info = iatm.getFocusedRootTaskInfo();
            String pkg = info.topActivity.getPackageName();
            String className = info.topActivity.getClassName();
            if (pkg == null || className == null) {
                pkg = "unknown";
            }
            return pkg + VivoRemoteClipConstans.UNIX_SEPARATOR + className;
        } catch (Exception e) {
            SElog.e(TAG, "get getTopAppPackageAndClass exception:" + e);
            return "unknown";
        }
    }

    public static HashMap<String, String> jsonStringToMap(String jsonStr) throws JSONException {
        HashMap<String, String> map = new HashMap<>();
        try {
            JSONObject jObject = new JSONObject(jsonStr);
            Iterator<?> keys = jObject.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                String value = jObject.getString(key);
                map.put(key, value);
            }
        } catch (Exception e) {
            SElog.e(TAG, "error to jsonStringToMap " + e);
        }
        return map;
    }

    public static void setFoldAngle(int angle) {
        mFoldAngle = angle;
    }

    public static int getFoldAngle() {
        return mFoldAngle;
    }

    public static void setWakeUpReason(int reason) {
        mWakeUpReason = reason;
    }

    public static int getWakeUpReason() {
        return mWakeUpReason;
    }

    public static void setDeviceState(int state) {
        if (mDeviceState == state) {
            return;
        }
        mDeviceState = state;
    }

    public static int getDeviceState() {
        return mDeviceState;
    }

    public static void setFoldState(int state) {
        mFoldState = state;
        if (mScreenOn || mFoldState != 0) {
            return;
        }
        mScreenOffType = 0;
    }

    public static int getFoldState() {
        return mFoldState;
    }

    public static void setScreenOnTime(boolean screenOn) {
        mScreenOn = screenOn;
        mScreenOnTime = SystemClock.elapsedRealtime();
        if (!screenOn) {
            mScreenOnTime = -1L;
            mScreenOffTime = SystemClock.elapsedRealtime();
            mScreenOffType = mFoldState != 0 ? 1 : 0;
            BrightnessInfo.setPipMode(0);
        }
        mLastScreenOnType = mScreenOnType;
        if (screenOn) {
            mScreenOnType = mFoldState == 0 ? 0 : 1;
        }
    }

    public static boolean isScreenOn() {
        return mScreenOn;
    }

    public static long getScreenOnTime() {
        return mScreenOnTime;
    }

    public static long getScreenOffTime() {
        return mScreenOffTime;
    }

    public static int getScreenOnType() {
        return mScreenOnType;
    }

    public static int getLastScreenOnType() {
        return mLastScreenOnType;
    }

    public static int getScreenOffType() {
        return mScreenOffType;
    }

    public static void setScreenOrientation(int portrait) {
        mPortrait = portrait;
    }

    public static int isScreenPortrait() {
        return mPortrait;
    }

    public static void onForegroundActivitiesChanged(String prePkg, String pkg, String type, String subType) {
        mLastPkg = prePkg;
        mCurrentPkg = pkg;
        mType = type;
        mSubType = subType;
        mPkgChangeTime = SystemClock.elapsedRealtime();
    }

    public static String getCurrentPkg() {
        return mCurrentPkg;
    }

    public static String getLastPkg() {
        return mLastPkg;
    }

    public static long getPkgChangeTime() {
        return mPkgChangeTime;
    }

    public static String getAppType() {
        return mType;
    }

    public static String getSubType() {
        return mSubType;
    }

    public static void notifyAudioTrackPkg(String pkg) {
        mAudioTrackPkg = pkg;
    }

    public static void notifyAudioState(int device, int state) {
        mAudioDevice = device;
        mAudioState = state;
    }

    public static boolean isVedio() {
        return mAudioState == 1 && mCurrentPkg != null && mCurrentPkg.equals(mAudioTrackPkg) && !mCurrentPkg.equals("unknown");
    }

    public static String getAudioTrackPkg() {
        return mAudioTrackPkg;
    }

    public static int getAudioDevice() {
        return mAudioDevice;
    }

    public static int getAudioState() {
        return mAudioState;
    }

    public static int getTemperature() {
        return FtDeviceInfo.getBoardTempure();
    }

    public static void setBootCompleted(boolean completed) {
        mIsBootCompleted = completed;
    }

    public static boolean isBootCompleted() {
        return mIsBootCompleted;
    }

    public static boolean isFoldDevice() {
        return InfoImpl.mIsFoldPhone || InfoImpl.mIsFlipPhone;
    }

    public static void setHolsterHallState(int state) {
        if (mHolsterHallState == state) {
            return;
        }
        mHolsterHallState = state;
    }

    public static int getHolsterHallState() {
        return mHolsterHallState;
    }

    public static int getSensorType(String name) throws NoSuchFieldException, ClassNotFoundException {
        try {
            Class<?> sensorClass = Class.forName("android.hardware.Sensor");
            Field field = sensorClass.getDeclaredField(name);
            return field.getInt(sensorClass);
        } catch (Exception e) {
            SElog.e(TAG, "getSensorType fail " + e);
            return -1;
        }
    }

    public static void setCallingState(int state) {
        mCallingState = state;
    }

    public static int getCallingState() {
        return mCallingState;
    }

    public static void setCallingUI(int state) {
        mCallingUI = state;
    }

    public static int getCallingUI() {
        return mCallingUI;
    }

    public static void setWindowOri(int state) {
        mWindowOri = state;
    }

    public static int getWindowOri() {
        return mWindowOri;
    }

    public static String getCurrentSystemTime(long time) {
        return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.US).format(LocalDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneId.systemDefault()));
    }

    public static void setAccData(float x, float y, float z) {
        if ("0*0*0".equals(mCurAccData)) {
            mCurAccData = String.format("%.2f", Float.valueOf(x)) + "*" + String.format("%.2f", Float.valueOf(y)) + "*" + String.format("%.2f", Float.valueOf(z));
            SElog.e(TAG, "setAccData: " + mCurAccData);
        }
    }

    public static void resetCurAccData() {
        mCurAccData = "0*0*0";
        SElog.e(TAG, "resetCurAccData: " + mCurAccData);
    }

    public static String getCurAccData() {
        SElog.e(TAG, "getCurAccData: " + mCurAccData);
        return mCurAccData;
    }
}
