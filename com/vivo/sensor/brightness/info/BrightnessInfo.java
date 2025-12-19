package com.vivo.sensor.brightness.info;

import android.os.SystemClock;
import android.util.FtFeature;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoManager;

/* loaded from: classes.dex */
public class BrightnessInfo {
    public static final int ANIMATING_DOWN = 1;
    public static final int ANIMATING_NONE = 0;
    public static final int ANIMATING_UP = 2;
    private static final String TAG = "BrightnessInfo";
    private static int currentLux = -1;
    private static int mDownLux = -1;
    private static int mUpLux = -1;
    private static int mMotion = -1;
    private static float mSettingBrightnessFloat = -1.0f;
    private static boolean mAutoEnabled = false;
    private static boolean mWaitingFirstLux = false;
    private static boolean mWindowBrStatus = false;
    private static boolean mSupportLuxChangeBrightness = false;
    private static boolean mEnterWindowBrightness = false;
    private static boolean mGameMode = false;
    private static boolean mUseVicoBrightness = false;
    private static boolean mSupportVico = false;
    private static boolean mVicoEnabled = false;
    private static boolean mSupportDre = false;
    private static boolean mUseDreBrightness = false;
    private static boolean mOptimizedCurve = false;
    private static boolean mCameraMode = false;
    private static boolean mChildMode = false;
    private static boolean mNewLuxBr = false;
    private static String mCurveName = "default";
    private static boolean mLightCover = false;
    private static boolean mHBMScreenOn = false;
    private static boolean mHBMScreenOff = false;
    private static boolean mGameFrameRateMode = false;
    private static boolean userDrag = false;
    private static boolean mBrightnessBarUserDrag = false;
    private static boolean cameraUserDrag = false;
    private static int realLcmBrightness = -1;
    private static boolean mHBMState = false;
    private static boolean mAutoMode = true;
    private static boolean mMinScreenMode = false;
    private static boolean mRiderMode = false;
    private static float mNotRiderCloseAutoBrightness = -2.0f;
    private static boolean mExitRider = false;
    private static boolean mSystemUICloseAutoMode = false;
    private static int mVicoTime = 0;
    private static boolean filpAndFolded = false;
    private static int mAnimatingStatus = 0;
    private static boolean mNeedPemForScreenOn = false;
    private static float mPemScale = -1.0f;
    private static int mIrDisableTime = -1;
    private static boolean mFlipIndependentMode = false;
    private static float mFlipFoldBr = -1.0f;
    private static float mFlipUnFoldBr = -1.0f;
    private static boolean mAutoCCTMode = false;
    private static boolean mFlipXdrMode = false;
    private static boolean mXdrMode = false;
    private static int mTransitionStatus = 1;
    private static int mDisplyState = 1;
    private static float mDynamicBrightnessScale = 1.0f;
    private static boolean mDynamicBrightnessScaleChanged = false;
    private static int mPemRate = 0;
    private static int mDimmingDisableSwitch = 0;
    private static int mSensorLogDebug = 0;
    private static int mDisplayRefreshRate = 60;
    private static int mSensorSceneOnfootState = 0;
    private static float mCurrentBrightnessLux = -1.0f;
    private static boolean mLoopRunning = false;
    private static int mPemSleepMode = -1;
    private static long mPemSleepExitTs = -1;
    private static int mHopMode = -1;
    private static boolean mSurpportVivoSmoothBrightness = FtFeature.isFeatureSupport("vivo.hardware.display.vivo_smoothbrightness");
    private static boolean mSupportUnifiedMappingDiming = false;
    private static boolean mSupportUnifiedMapping = FtFeature.isFeatureSupport("vivo.software.brightness.unified_mapping");

    static {
        parseUnifiedMapping();
    }

    public void setCurrentLux(float lux) {
        currentLux = Math.round(lux);
    }

    public static void setCurrentLux(int lux) {
        currentLux = lux;
    }

    public static int getCurrentLux() {
        return currentLux;
    }

    public static void setWaitingFirstLux(boolean enabled) {
        mWaitingFirstLux = enabled;
    }

    public static boolean isWaitingFirstLux() {
        return mWaitingFirstLux;
    }

    public static void setUpLux(int lux) {
        mUpLux = lux;
    }

    public static void setDownLux(int lux) {
        mDownLux = lux;
    }

    public static int getUpLux() {
        return mUpLux;
    }

    public static int getDownLux() {
        return mDownLux;
    }

    public static void setMotionStatus(int motion) {
        mMotion = motion;
    }

    public static int getMotionStatus() {
        return mMotion;
    }

    public static void setAutoEnabledInfo(boolean enabled) {
        mAutoEnabled = enabled;
    }

    public static boolean getAutoEnabledInfo() {
        return mAutoEnabled;
    }

    public static void setCurrentBrightFloat(float bright) {
        mSettingBrightnessFloat = bright;
    }

    public static float getCurrentBrightFloat() {
        if (mFlipIndependentMode) {
            return getFlipIndependentBr(InfoManager.getDeviceState() == 0);
        }
        return mSettingBrightnessFloat;
    }

    public static void setWindowStatus(boolean status) {
        mWindowBrStatus = status;
    }

    public static boolean getWindowStatus() {
        return mWindowBrStatus;
    }

    public static void setSupportLuxChangeBrightness(boolean support) {
        mSupportLuxChangeBrightness = support;
    }

    public static boolean supportLuxChangeBrightness() {
        return mSupportLuxChangeBrightness;
    }

    public static void setEnterWindowBrightness(boolean enterWindowBrightness) {
        mEnterWindowBrightness = enterWindowBrightness;
    }

    public static boolean isEnterWindowBrightness() {
        return mEnterWindowBrightness;
    }

    public static void setGameMode(boolean mode) {
        mGameMode = mode;
    }

    public static boolean isGameMode() {
        return mGameMode;
    }

    public static void setOptimizedCurve(boolean enable) {
        mOptimizedCurve = enable;
    }

    public static boolean needOptimizedCurve() {
        return mOptimizedCurve;
    }

    public static void setCameraMode(boolean enabled) {
        mCameraMode = enabled;
    }

    public static boolean isCameraMode() {
        return mCameraMode;
    }

    public static void setGameFrameRateMode(boolean mode) {
        mGameFrameRateMode = mode;
    }

    public static boolean isGameFrameRateMode() {
        return mGameFrameRateMode;
    }

    public static void setChildMode(boolean enabled) {
        mChildMode = enabled;
    }

    public static boolean isChileMode() {
        return mChildMode;
    }

    public static void setNewLuxBrighness(boolean flag) {
        mNewLuxBr = flag;
    }

    public static boolean isNewLuxBrightness() {
        return mNewLuxBr;
    }

    public static void setCurveName(String name) {
        mCurveName = name;
    }

    public static String getCurveName() {
        return mCurveName;
    }

    public static void setLightCover(boolean cover) {
        mLightCover = cover;
    }

    public static void setAnimateStatus(boolean status, float target, float current) {
        int i = mAnimatingStatus;
        if (!status) {
            mAnimatingStatus = 0;
        } else if (target < current) {
            mAnimatingStatus = 1;
        } else {
            mAnimatingStatus = 2;
        }
        SElog.i(TAG, "setAnimateStatus status = " + mAnimatingStatus + "; target = " + target + "; current = " + current);
    }

    public static int getAnimateStatus() {
        return mAnimatingStatus;
    }

    public static void setUseVicoBrightness(boolean vico) {
        SElog.i(TAG, "setUseVicoBrightness" + vico);
        mUseVicoBrightness = vico;
    }

    public static void setUseDreBrightness(boolean dre) {
        mUseDreBrightness = dre;
    }

    public static void setVicoTime(int time) {
        mVicoTime = time;
    }

    public static boolean getVicoBrightness() {
        return mUseVicoBrightness && !filpAndFolded;
    }

    public static void setFlipAndFoldedState(boolean state) {
        filpAndFolded = state;
    }

    public static boolean getFlipAndFoldedState() {
        return filpAndFolded;
    }

    public static boolean isSupportVico() {
        return mSupportVico || isSupportNitVico();
    }

    public static boolean isSupportNitVico() {
        return BrightnessConfig.supportUseOriginNitCurve() && !BrightnessConfig.unSupportVico();
    }

    public static void setSupportVico(boolean SupportVico) {
        SElog.i(TAG, "setSupportVico  = " + SupportVico);
        mSupportVico = SupportVico;
    }

    public static boolean isSupportDre() {
        return mSupportDre;
    }

    public static void setSupportDre(boolean supportDre) {
        SElog.i(TAG, "setSupportDre  = " + supportDre);
        mSupportDre = supportDre;
    }

    public static boolean getDreBrightness() {
        return mUseDreBrightness;
    }

    public static boolean getVicoEnable() {
        return mVicoEnabled;
    }

    public static void setVicoEnable(boolean enable) {
        SElog.i(TAG, "setVicoEnable  = " + enable);
        mVicoEnabled = enable;
    }

    public static void notifyHBMWhenScreenOff(boolean status) {
        mHBMScreenOff = status;
        SElog.i(TAG, "notifyHBMWhenScreenOff status = " + status);
    }

    public static boolean isHBMWhenScreenOff() {
        return mHBMScreenOff;
    }

    public static void notifyHBMWhenScreenOn(boolean status) {
        mHBMScreenOn = status;
        SElog.i(TAG, "notifyHBMWhenScreenOn status = " + status + "; mHBMScreenOn = " + mHBMScreenOn);
    }

    public static boolean isHBMWhenScreenOn() {
        return mHBMScreenOn;
    }

    public static void setBrightnessBarDrag(boolean dragFlag) {
        mBrightnessBarUserDrag = dragFlag;
    }

    public static boolean getBrightnessBarDrag() {
        return mBrightnessBarUserDrag;
    }

    public static void setUserDrag(boolean dragFlag) {
        userDrag = dragFlag;
    }

    public static boolean getUserDrag() {
        return userDrag;
    }

    public static void setCameraUserDrag(boolean cameraDragFlag) {
        cameraUserDrag = cameraDragFlag;
    }

    public static boolean isCameraUserDrag() {
        return cameraUserDrag;
    }

    public static void setRealLcmBrightness(int br) {
        realLcmBrightness = br;
    }

    public static int getRealLcmBrightness() {
        return realLcmBrightness;
    }

    public static void setHBMState(boolean state) {
        SElog.i(TAG, "setHBMState = " + state);
        mHBMState = state;
    }

    public static boolean getHBMState() {
        return mHBMState;
    }

    public static void setDisplyState(int state) {
        mDisplyState = state;
    }

    public static int getDisplyState() {
        return mDisplyState;
    }

    public static void setNeedPemjustScreenOn(boolean state) {
        SElog.i(TAG, "needUpdatePemjustScreenOn = " + state);
        mNeedPemForScreenOn = state;
    }

    public static boolean getNeedPemjustScreenOn() {
        return mNeedPemForScreenOn;
    }

    public static void setAutoMode(int mode) {
        if (mode == 1) {
            mAutoMode = true;
        } else {
            mAutoMode = false;
        }
    }

    public static boolean isAutoMode() {
        return mAutoMode;
    }

    public static void setFlipIndependentMode(int mode) {
        mFlipIndependentMode = mode == 1;
    }

    public static boolean getFlipIndependentMode() {
        return mFlipIndependentMode;
    }

    public static void setFlipIndependentBr(float br, boolean fold) {
        if (fold) {
            mFlipFoldBr = br;
        } else {
            mFlipUnFoldBr = br;
        }
    }

    public static void setFlipIndependentBr(float br) {
        mFlipUnFoldBr = br;
        mFlipFoldBr = br;
    }

    public static float getFlipIndependentBr(boolean fold) {
        return fold ? mFlipFoldBr : mFlipUnFoldBr;
    }

    public static void setAutoCCTMode(int mode) {
        mAutoCCTMode = mode == 1;
    }

    public static boolean getAutoCCTMode() {
        return mAutoCCTMode;
    }

    public static boolean isSmoothFeatureMatch() {
        return !(mSurpportVivoSmoothBrightness ^ (BrightnessConfig.maxLcmBrightness() == 16383));
    }

    public static boolean getFlipXdrMode() {
        return mFlipXdrMode;
    }

    public static void setFlipXdrMode(boolean xdrEnable) {
        mFlipXdrMode = xdrEnable;
    }

    public static boolean isSurpportVivoSmoothBrightness() {
        return (!mSupportUnifiedMapping && mSurpportVivoSmoothBrightness) || mSupportUnifiedMappingDiming;
    }

    private static void parseUnifiedMapping() {
        String softwareSupport = FtFeature.getFeatureAttribute("vivo.software.brightness.unified_mapping", "software_smooth_dimming", "false");
        if (mSupportUnifiedMapping) {
            if ("true".equals(softwareSupport) || mSurpportVivoSmoothBrightness) {
                mSupportUnifiedMappingDiming = true;
            }
        }
    }

    public static void setDynamicBrightnessScale(float scale) {
        mDynamicBrightnessScale = scale;
    }

    public static float getDynamicBrightnessScale() {
        return mDynamicBrightnessScale;
    }

    public static void setDynamicBrightnessScaleChanged(boolean changed) {
        mDynamicBrightnessScaleChanged = changed;
    }

    public static boolean getDynamicBrightnessScaleChanged() {
        return mDynamicBrightnessScaleChanged;
    }

    public static void setPemRate(int pemRate) {
        mPemRate = pemRate;
    }

    public static int getPemRate() {
        return mPemRate;
    }

    public static void setDimmingDisableSwitch(int dimmingDisableSwitch) {
        mDimmingDisableSwitch = dimmingDisableSwitch;
    }

    public static int getDimmingDisableSwitch() {
        return mDimmingDisableSwitch;
    }

    public static void setSensorLogDebug(int sensorLogDebug) {
        mSensorLogDebug = sensorLogDebug;
    }

    public static int getSensorLogDebug() {
        return mSensorLogDebug;
    }

    public static void setTransitionStatus(int status) {
        mTransitionStatus = status;
    }

    public static int getTransitionStatus() {
        return mTransitionStatus;
    }

    public static void setDisplayRefreshRate(int displayRefreshRate) {
        if (displayRefreshRate != -1 && displayRefreshRate != mDisplayRefreshRate) {
            SElog.i(TAG, "refresh rate " + mDisplayRefreshRate + " -> " + displayRefreshRate);
            mDisplayRefreshRate = displayRefreshRate;
        }
    }

    public static int getDisplayRefreshRate() {
        return mDisplayRefreshRate;
    }

    public static float getCurrentBrightnessLux() {
        return mCurrentBrightnessLux;
    }

    public static void setCurrentBrightnessLux(float currentBrightnessLux) {
        mCurrentBrightnessLux = currentBrightnessLux;
    }

    public static int getSensorSceneOnfootStata() {
        return mSensorSceneOnfootState;
    }

    public static void setSensorSceneOnfootStata(int onfootState) {
        mSensorSceneOnfootState = onfootState;
    }

    public static boolean getLoopRunningFlag() {
        return mLoopRunning;
    }

    public static void setLoopRunningFlag(boolean isLoopRunning) {
        mLoopRunning = isLoopRunning;
    }

    public static void setMinScreenState(int state) {
        mMinScreenMode = state == 1;
    }

    public static boolean getMinScreenState() {
        return mMinScreenMode;
    }

    public static void setRiderMode(boolean riderMode) {
        mRiderMode = riderMode;
    }

    public static boolean isRiderMode() {
        return mRiderMode;
    }

    public static void setNotRiderCloseAutoBrightness(float brightness) {
        mNotRiderCloseAutoBrightness = brightness;
    }

    public static float getNotRiderCloseAutoBrightness() {
        return mNotRiderCloseAutoBrightness;
    }

    public static void setExitRider(boolean exitRider) {
        mExitRider = exitRider;
    }

    public static boolean isExitRider() {
        return mExitRider;
    }

    public static void setPemScale(float scale) {
        mPemScale = scale;
    }

    public static void setIrEnabled() {
        SElog.i(TAG, "setIrEnabled");
        mIrDisableTime = 5000;
    }

    public static int getIgnoreIrtime() {
        return mIrDisableTime;
    }

    public static void setIgnoreIrtime(int IrDisableTime) {
        mIrDisableTime = IrDisableTime;
        SElog.i(TAG, "mIrDisableTime : " + mIrDisableTime);
    }

    public static float getPemScale() {
        return mPemScale;
    }

    public static boolean getSystemUICloseAutoMode() {
        return mSystemUICloseAutoMode;
    }

    public static void setSystemUICloseAutoMode(boolean systemUICloseAutoMode) {
        mSystemUICloseAutoMode = systemUICloseAutoMode;
    }

    public static int getPemSleepMode() {
        return mPemSleepMode;
    }

    public static void setPemSleepMode(int pemSleepMode) {
        if (pemSleepMode == 0 && mPemSleepMode == 1) {
            mPemSleepExitTs = SystemClock.elapsedRealtime();
        }
        mPemSleepMode = pemSleepMode;
    }

    public static long getPemSleepModeExitTs() {
        return mPemSleepExitTs;
    }

    public static int getHopMode() {
        return mHopMode;
    }

    public static void setHopMode(int hop) {
        mHopMode = hop;
    }

    public static boolean getXdrMode() {
        return mXdrMode;
    }

    public static void setXdrMode(boolean xdrMode) {
        mXdrMode = xdrMode;
    }

    public static String printInfo() {
        return "mWaitingFirstLux = " + mWaitingFirstLux + "; lightCover = " + mLightCover + "; upLux = " + mUpLux + "; downLux = " + mDownLux + "; motion = " + mMotion + "; gameMode = " + mGameMode + "; cameraMode = " + mCameraMode + "; childMode = " + mChildMode + "; newLuxBr = " + mNewLuxBr + "; curveName = " + mCurveName + "; isUseVicoBrightness = " + mUseVicoBrightness + "; foldState = " + InfoManager.getDeviceState() + "; realLcmBrightness = " + realLcmBrightness + "; mHBMState = " + mHBMState + "; mAnimatingStatus = " + mAnimatingStatus + "; autoMode = " + mAutoMode + "; mSettingBrightnessFloat = " + mSettingBrightnessFloat + "; mAutoCCTMode = " + mAutoCCTMode + "; mSurpportSmoothMatch = " + isSmoothFeatureMatch() + "; mXdrMode = " + mXdrMode + "; mTransitionStatus = " + mTransitionStatus + "; mCurrentBrightnessLux = " + mCurrentBrightnessLux + ", mSensorSceneOnfootState = " + mSensorSceneOnfootState + "; mMinScreenMode = " + mMinScreenMode + "; mPemScale = " + mPemScale + "; mHopMode = " + mHopMode;
    }
}
