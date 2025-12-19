package com.vivo.sensor.SDC.brightness.scene;

import android.os.SystemClock;

/* loaded from: classes.dex */
public class BrightnessInfo {
    public static final int ACCELEROMETER_ROTATION = 16;
    public static final int AUTO_EYE_CCT_ENABLE = 9;
    public static final int BRIGHTNESS_FOR_PEM = 17;
    public static final int CAM_BRIGHTE_MODE = 3;
    public static final int CHILDREN_MODE = 6;
    public static final int DRIVER_MODE = 8;
    public static final int GAME_MODE = 15;
    public static final int LOW_POWER_MODE = 2;
    public static final int NIGHT_MODE = 4;
    public static final int PROTECTED_EYE_MODE = 5;
    public static final int SAVE_POWER_MODE = 7;
    public static final int SCREEN_BRIGHTNESS_MODE = 1;
    public static final int SPLIT_SCREEN_MODE = 18;
    private static int mLcmBrightness = -1;
    private static int mCurrentNit = -1;
    private static int mLastLcmBrightness = -1;
    private static int mLastNit = -1;
    private static int mPreAutoLcm = -1;
    private static int mPreAutoNit = -1;
    private static float mScreenBrightnessOverrideFromWindowManager = Float.NaN;
    private static int mFinalLux = -1;
    private static int mOriginLux = -1;
    private static int mCctLux = -1;
    private static boolean mUserModified = false;
    private static int mProximityNear = -1;
    private static boolean mAnimating = false;
    private static int mAnimateRate = -1;
    private static boolean mLastAnimating = false;
    private static int mLastAnimateRate = -1;
    private static long mAdjustEndTime = -1;
    private static long mAnimateChangeTime = -1;
    private static int mPchangeUpLux = -1;
    private static int mPchangeDownLux = -1;
    private static int mPchangeLux = -1;
    private static int mChangeUpLux = -1;
    private static int mChangeDownLux = -1;
    private static int mChangeLux = -1;
    private static int mChangeCCtLux = -1;
    private static int mChangeOriginLux = -1;
    private static String mFromWindowOpPkg = "unknown";
    private static int mBatteryLevel = -1;
    private static long mOpenAutoTime = -1;
    private static int mBrightnessForPem = 0;
    private static int mVicoNit = 0;
    private static int[] mModeType = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1};
    private static int mSplitScreenMode = -1;
    private static int mPipMode = -1;
    private static int mSmallWindow = 0;
    private static int mHdrMode = 0;
    private static int mVicoMode = 0;
    private static int mFlisubMode = 0;
    private static int mMotion = 0;
    private static int mStay = -1;
    private static int mXdrLcmBrightness = -1;
    private static int mWindowBrightnessVedio = 0;
    private static String mModeOffBy = "-1";
    private static int[] mAverageLux = {-1, -1, -1, -1, -1};
    private static boolean mHBMState = false;
    private static int mPemSleepMode = 0;
    private static int mOnFootState = -1;
    private static boolean mCarKitMode = false;
    private static boolean mCarCastScreenMode = false;
    private static boolean mRiderMode = false;
    private static int mInVehicleState = -1;
    private static boolean mAtHome = false;
    private static boolean mForbidSar = false;
    private static boolean mWifiConnected = false;
    private static int mCareerMode = 0;
    private static int mAutoEnhanceBrightness = 0;
    private static int mSunIncreaseBrightness = 0;
    private static boolean mAtOffice = false;
    private static int mOptimizedType = -1;
    private static boolean mIsSystemController = true;
    private static final String[] SystemApp = {"com.android.settings", "com.vivo.upslide", "com.android.systemui"};

    public static void setBrightness(int lcm, int nit) {
        if (mLcmBrightness == lcm) {
            return;
        }
        mLastLcmBrightness = mLcmBrightness;
        mLastNit = mCurrentNit;
        mLcmBrightness = lcm;
        mCurrentNit = nit;
    }

    public static int getLastLcmBrightness() {
        return mLastLcmBrightness;
    }

    public static int getLastNit() {
        return mLastNit;
    }

    public static int getLcmBrightness() {
        return mLcmBrightness;
    }

    public static int getCurrentNit() {
        return mCurrentNit;
    }

    public static void setPreAutoBrightness() {
        mPreAutoLcm = mLcmBrightness;
        mPreAutoNit = mCurrentNit;
    }

    public static void setManualBrightnessForWindow(int lcm, int nit) {
        mPreAutoLcm = lcm;
        mPreAutoNit = nit;
    }

    public static int getPreAutoLcm() {
        return mPreAutoLcm;
    }

    public static int getPreAutoNit() {
        return mPreAutoNit;
    }

    public static void setSystemControllerStatus(boolean isSystemController) {
        mIsSystemController = isSystemController;
    }

    public static boolean isSystemControlBrightness() {
        return mIsSystemController;
    }

    public static void setBrightnessFromWindowManager(float brightness, int lcm, int nit) {
        if (brightness < 0.0f) {
            brightness = Float.NaN;
        }
        if (!Float.isNaN(brightness) && getAutoMode() == 1) {
            mPreAutoLcm = lcm;
            mPreAutoNit = nit;
        }
        if (!Float.isNaN(mScreenBrightnessOverrideFromWindowManager) && Float.isNaN(brightness) && getAutoMode() == 0 && !mIsSystemController) {
            setBrightness(mPreAutoLcm, mPreAutoNit);
        }
        mScreenBrightnessOverrideFromWindowManager = brightness;
    }

    public static int isWindowBrightness() {
        return !Float.isNaN(mScreenBrightnessOverrideFromWindowManager) ? 1 : 0;
    }

    public static float getWindowBrightness() {
        return mScreenBrightnessOverrideFromWindowManager;
    }

    public static void setNewLux(int finalLux, int originLux) {
        mFinalLux = finalLux;
        mOriginLux = originLux;
    }

    public static int getCurrentLux() {
        return mFinalLux;
    }

    public static int getCurrentOriginLux() {
        return mOriginLux;
    }

    public static void setNewCctLux(int lux) {
        mCctLux = lux;
    }

    public static int getCurrentCctLux() {
        return mCctLux;
    }

    public static void setMotionStatus(int motion) {
        mMotion = motion;
    }

    public static int getMotionStatus() {
        return mMotion;
    }

    public static void setStayStatus(int stay) {
        mStay = stay;
    }

    public static int getStayStatus() {
        return mStay;
    }

    public static void setSceneStatus(boolean z, boolean z2) {
        mUserModified = z;
        mProximityNear = z2 ? 1 : 0;
    }

    public static int isUserModified() {
        return mUserModified ? 1 : 0;
    }

    public static int isProximityNear() {
        return mProximityNear;
    }

    public static void notifyAutoAdjustEnd() {
        if (mAnimateRate == 40 || mAnimateRate == 200) {
            mAdjustEndTime = SystemClock.elapsedRealtime();
        }
    }

    public static long getAdjustEndTime() {
        return mAdjustEndTime;
    }

    public static void setAnimateStatus(boolean animating, int rate) {
        if (mAnimating == animating && mAnimateRate == rate) {
            return;
        }
        mLastAnimating = mAnimating;
        mLastAnimateRate = mAnimateRate;
        mAnimating = animating;
        mAnimateRate = rate;
        mAnimateChangeTime = SystemClock.elapsedRealtime();
    }

    public static boolean getLastAnimate() {
        return mLastAnimating;
    }

    public static int getLastAnimateRate() {
        return mLastAnimateRate;
    }

    public static boolean getCurrentAnimate() {
        return mAnimating;
    }

    public static int getCurrentAnimateRate() {
        return mAnimateRate;
    }

    public static long getAnimateChangeTime() {
        return mAnimateChangeTime;
    }

    public static void setChangeBrightnessLux(int changeOriginLux, int changeCCtLux) {
        mChangeOriginLux = changeOriginLux;
        mChangeCCtLux = changeCCtLux;
    }

    public static int getChangeBrightnessOriginLux() {
        return mChangeOriginLux;
    }

    public static int getChangeBrightnessCCtLux() {
        return mChangeCCtLux;
    }

    public static void setChangeUpDownLux(int upLux, int downLux, int changeLux) {
        if (mChangeUpLux == upLux && mChangeDownLux == downLux && changeLux == -1) {
            return;
        }
        mPchangeUpLux = mChangeUpLux;
        mPchangeDownLux = mChangeDownLux;
        mPchangeLux = mChangeLux;
        mChangeUpLux = upLux;
        mChangeDownLux = downLux;
        if (-1 != changeLux) {
            mChangeLux = changeLux;
        }
    }

    public static int getPchangeUpLux() {
        return mPchangeUpLux;
    }

    public static int getPchangeDownLux() {
        return mPchangeDownLux;
    }

    public static int getPchangeLux() {
        return mPchangeLux;
    }

    public static int getChangeUpLux() {
        return mChangeUpLux;
    }

    public static int getChangeDownLux() {
        return mChangeDownLux;
    }

    public static int getChangeLux() {
        return mChangeLux;
    }

    public static void setWindowPkg(String opPkg) {
        mFromWindowOpPkg = opPkg;
    }

    public static String getWindowPkg() {
        return mFromWindowOpPkg;
    }

    public static void setBatteryLevel(int batteryLevel) {
        mBatteryLevel = batteryLevel;
    }

    public static int getBatteryLevel() {
        return mBatteryLevel;
    }

    public static void setOpenAutoTime(long time) {
        mOpenAutoTime = time;
    }

    public static long getOpenAutoTime() {
        return mOpenAutoTime;
    }

    public static void setBrightnessForPem(int pem) {
        mBrightnessForPem = pem;
    }

    public static int getBrightnessForPem() {
        return mBrightnessForPem;
    }

    public static void setVicoNit(int nit) {
        mVicoNit = nit;
    }

    public static int getVicoNit() {
        return mVicoNit;
    }

    public static void setAutoMode(int mode) {
        mModeType[0] = mode;
    }

    public static int getAutoMode() {
        return mModeType[0];
    }

    public static void setModeOffBy(String offBy) {
        mModeOffBy = offBy;
    }

    public static String getModeOffBy() {
        return mModeOffBy;
    }

    public static void setCorrespondingMode(int type, int mode) {
        switch (type) {
            case 2:
                mModeType[1] = mode;
                break;
            case 3:
                mModeType[2] = mode;
                break;
            case 4:
                mModeType[3] = mode;
                break;
            case 5:
                mModeType[4] = mode;
                break;
            case 6:
                mModeType[5] = mode;
                break;
            case 7:
                mModeType[6] = mode;
                break;
            case 8:
                mModeType[7] = mode;
                break;
            case 9:
                mModeType[8] = mode;
                break;
        }
    }

    public static int getLowPowerMode() {
        return mModeType[1];
    }

    public static int getCamMode() {
        return mModeType[2];
    }

    public static int getNightMode() {
        return mModeType[3];
    }

    public static int getProtectedEyeMode() {
        return mModeType[4];
    }

    public static int getChildrenMode() {
        return mModeType[5];
    }

    public static int getSavePowerMode() {
        return mModeType[6];
    }

    public static int getDriverMode() {
        return mModeType[7];
    }

    public static int getAutoEyeCctEnable() {
        return mModeType[8];
    }

    public static void setGameMode(int mode) {
        mModeType[9] = mode;
    }

    public static int getGameMode() {
        return mModeType[9];
    }

    public static void setLockBrightness(int lock) {
        mModeType[10] = lock;
    }

    public static int getLockBrightness() {
        return mModeType[10];
    }

    public static void setSplitScreenMode(int split) {
        mSplitScreenMode = split;
    }

    public static int getSplitScreenMode() {
        return mSplitScreenMode;
    }

    public static void setPipMode(int pip) {
        mPipMode = pip;
    }

    public static int getPipMode() {
        return mPipMode;
    }

    public static void setSmallWindowMode(int smallWindow) {
        mSmallWindow = smallWindow;
    }

    public static int getSmallWindow() {
        return mSmallWindow;
    }

    public static void setAverageLux(int average, int index) {
        if (index >= 0 && index < mAverageLux.length) {
            mAverageLux[index] = average;
        }
    }

    public static int getAverageLux(int index) {
        if (index >= 0 && index < mAverageLux.length) {
            return mAverageLux[index];
        }
        return -1;
    }

    public static boolean isStatusBarOrSetting(String cby) {
        for (String change : SystemApp) {
            if (change.equals(cby)) {
                return true;
            }
        }
        return false;
    }

    public static void setHdrMode(int hdr) {
        mHdrMode = hdr;
    }

    public static int getHdrMode() {
        return mHdrMode;
    }

    public static void setVicoMode(int vico) {
        mVicoMode = vico;
    }

    public static int getVicoMode() {
        return mVicoMode;
    }

    public static void setFlipSubMode(int flipsub) {
        mFlisubMode = flipsub;
    }

    public static int getFlipSubMode() {
        return mFlisubMode;
    }

    public static void setRealHardwareBrightness(int br) {
        mXdrLcmBrightness = br;
    }

    public static int getXdrLcmBrightness() {
        return mXdrLcmBrightness;
    }

    public static void setWindowBrightnessVedio(int state) {
        mWindowBrightnessVedio = state;
    }

    public static int getWindowBrightnessVedio() {
        return mWindowBrightnessVedio;
    }

    public static void setHBMState(boolean state) {
        mHBMState = state;
    }

    public static boolean getHBMState() {
        return mHBMState;
    }

    public static void setPemSleepMode(int pemSleepMode) {
        mPemSleepMode = pemSleepMode;
    }

    public static int getPemSleepMode() {
        return mPemSleepMode;
    }

    public static void setOnFootState(int state) {
        mOnFootState = state;
    }

    public static int getOnFootState() {
        return mOnFootState;
    }

    public static void setCarKitMode(boolean carKitMode) {
        mCarKitMode = carKitMode;
    }

    public static boolean getCarKitMode() {
        return mCarKitMode;
    }

    public static void setCarCastScreenMode(boolean carCastScreenMode) {
        mCarCastScreenMode = carCastScreenMode;
    }

    public static boolean getCarCastScreenMode() {
        return mCarCastScreenMode;
    }

    public static void setRiderMode(boolean riderMode) {
        mRiderMode = riderMode;
    }

    public static boolean getRiderMode() {
        return mRiderMode;
    }

    public static void setCareerMode(int careerMode) {
        mCareerMode = careerMode;
    }

    public static int getCareerMode() {
        return mCareerMode;
    }

    public static void setAutoEnhanceBrightness(int autoEnhanceBrightness) {
        mAutoEnhanceBrightness = autoEnhanceBrightness;
    }

    public static int getAutoEnhanceBrightness() {
        return mAutoEnhanceBrightness;
    }

    public static void setSunIncreaseBrightness(int sunIncreaseBrightness) {
        mSunIncreaseBrightness = sunIncreaseBrightness;
    }

    public static int getSunIncreaseBrightness() {
        return mSunIncreaseBrightness;
    }

    public static void setInVehicleState(int state) {
        mInVehicleState = state;
    }

    public static int getInVehicleState() {
        return mInVehicleState;
    }

    public static void setAtHomeStatus(boolean atHome) {
        mAtHome = atHome;
    }

    public static boolean getAtHomeStatus() {
        return mAtHome;
    }

    public static void setAtOfficeStatus(boolean atOffice) {
        mAtOffice = atOffice;
    }

    public static boolean getAtOfficeStatus() {
        return mAtOffice;
    }

    public static void setSarReportStatus(boolean forbid) {
        mForbidSar = forbid;
    }

    public static boolean getSarReportStatus() {
        return mForbidSar;
    }

    public static void setWifiStatus(boolean wifiConnected) {
        mWifiConnected = wifiConnected;
    }

    public static boolean getWifiStatus() {
        return mWifiConnected;
    }

    public static void setOptimizedType(int optimizedType) {
        mOptimizedType = optimizedType;
    }

    public static int getOptimizedType() {
        return mOptimizedType;
    }
}
