package com.vivo.sensor.brightness.modules;

import android.app.ActivityManager;
import android.content.Context;
import android.hardware.display.DisplayManagerInternal;
import android.os.SystemClock;
import android.provider.Settings;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneChangeReason;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class AnimateBrightness {
    private static final String TAG = "AnimateBrightness";
    private DisplayManagerInternal.DisplayPowerRequest mPowerRequest;
    private SDCImpl mSDCImpl;
    private static boolean mExitingWindow = false;
    private static boolean mCalcNewBrightnessFlag = false;
    private static boolean mSwitchDefaultCurve = false;
    private static boolean mWindowBrightnessRamping = false;
    private static AnimateBrightness mInstance = null;
    private float mBrightnessState = 100.0f;
    private int WINDOW_RATE = 550;
    private int SLOW_RATE = 40;
    private int FAST_RATE = 200;
    private int DIM_RATE = 600;
    private int STATE_OFF = 1;
    private int STATE_ON = 2;
    private int STATE_DOZE = 3;
    private int mOldPolicy = -1;
    private int mAutoMode = 1;
    private long mScreenOnTs = -1;
    private long mBootTs = -1;
    private boolean mOpeningAutoMode = false;
    private boolean mJustScreenOn = false;
    private boolean mCameraModeChange = false;
    private boolean mPocket = false;
    private boolean mWaitingNewBrightness = false;
    private int mGetBrightnessAutoMode = -1;
    private PocketModeBrightness mPocketMode = PocketModeBrightness.getInstance();
    private Context mContext = AutomaticBrightnessController.getContext();

    public static synchronized AnimateBrightness getInstance() {
        if (mInstance == null) {
            mInstance = new AnimateBrightness();
        }
        return mInstance;
    }

    private AnimateBrightness() {
        this.mSDCImpl = null;
        this.mSDCImpl = SDCImpl.getInstance(this.mContext);
    }

    public void autoModeChange(int mode) {
        if (this.mAutoMode == mode) {
            return;
        }
        if (this.mAutoMode == 0 && mode == 1) {
            this.mOpeningAutoMode = true;
            if (this.mSDCImpl != null) {
                this.mSDCImpl.setPreAutoBrightness();
            }
        } else {
            this.mOpeningAutoMode = false;
        }
        this.mAutoMode = mode;
    }

    public static void setExitingWindow(boolean exitingWindow) {
        mExitingWindow = exitingWindow;
    }

    public static void setWindowBrightnessRamp(boolean windowRamping) {
        mWindowBrightnessRamping = windowRamping;
    }

    public void screenStateChanged(int state) {
        if (state == this.STATE_ON) {
            this.mScreenOnTs = SystemClock.elapsedRealtime();
            this.mJustScreenOn = true;
        } else {
            this.mJustScreenOn = false;
        }
        if (state == this.STATE_OFF) {
            mExitingWindow = false;
        }
    }

    public void cameraModeChange(int mode) {
        this.mCameraModeChange = true;
    }

    public static void setCalcNewBrightnessFlag(boolean calcNewBrightness) {
        mCalcNewBrightnessFlag = calcNewBrightness;
    }

    public static void switchDefaultCurve(boolean status) {
        mSwitchDefaultCurve = status;
    }

    public void notifyGetAutoBrightness() {
        this.mGetBrightnessAutoMode = this.mAutoMode;
    }

    public float getAnimateBrightness(float brightnessState, int state, boolean slowChange, DisplayManagerInternal.DisplayPowerRequest displayPowerRequest) {
        this.mPowerRequest = displayPowerRequest;
        BrightnessInfo.setDynamicBrightnessScaleChanged(false);
        this.mBrightnessState = MultiModeBrightness.getInstance().getBrightnessApparently(brightnessState);
        if (this.mOpeningAutoMode) {
            this.mWaitingNewBrightness = false;
            if (!BrightnessSynchronizer.floatEquals(brightnessState, BrightnessImpl.getAutoBrightness()) && (!BrightnessSynchronizer.floatEquals(brightnessState, 7.0E-5f) || BrightnessImpl.getAutoBrightness() >= brightnessState)) {
                SElog.i(TAG, "getAnimateBrightness brightnessState = " + brightnessState + " auto = " + BrightnessImpl.getAutoBrightness());
                this.mWaitingNewBrightness = true;
            }
        }
        return this.mBrightnessState;
    }

    public int getAnimateRate(int state, boolean slowChange) {
        String changeBy = getBrightnessChangeBy();
        String adjChangeBy = getAdjChangeBy();
        SElog.i(TAG, "mAutoMode = " + this.mAutoMode + "; mOpeningAutoMode = " + this.mOpeningAutoMode + "; changeBy = " + changeBy + "; autoEnable = " + BrightnessInfo.getAutoEnabledInfo() + "; BrightnessImpl.getAutoBrightness = " + BrightnessImpl.getAutoBrightness() + "; waitFirstLux = " + BrightnessInfo.isWaitingFirstLux() + "; mOldPolicy = " + DisplayManagerInternal.DisplayPowerRequest.policyToString(this.mOldPolicy) + "; mPowerRequest.policy = " + DisplayManagerInternal.DisplayPowerRequest.policyToString(this.mPowerRequest.policy) + "; mExitingWindow = " + mExitingWindow + "; mJustScreenOn = " + this.mJustScreenOn + "; windowStatus = " + BrightnessInfo.getWindowStatus() + "; mSwitchDefaultCurve = " + mSwitchDefaultCurve + "; mGetBrightnessAutoMode = " + this.mGetBrightnessAutoMode);
        boolean policyChangeToBright = isPolicyChangeToBright();
        if (BrightnessInfo.isWaitingFirstLux() || ((this.mAutoMode == 1 && !BrightnessInfo.getWindowStatus() && BrightnessImpl.getAutoBrightness() < 0.0f) || isBootBrightnessDelay())) {
            return -1;
        }
        if (this.mGetBrightnessAutoMode != -1 && (this.mAutoMode == 0 || this.mGetBrightnessAutoMode == 0)) {
            this.mGetBrightnessAutoMode = -1;
            return -1;
        }
        this.mGetBrightnessAutoMode = -1;
        if (this.mWaitingNewBrightness) {
            this.mWaitingNewBrightness = false;
            return -1;
        }
        updateQuickBrightness(BrightnessImpl.getAutoBrightness());
        if (isJustScreenOn() || policyChangeToBright) {
            return getRateWhenJustScreenOn();
        }
        if (this.mPowerRequest.policy == 2) {
            return this.DIM_RATE;
        }
        if (mWindowBrightnessRamping && SensorConfig.supportDynamicBrightness()) {
            return this.WINDOW_RATE;
        }
        if (this.mPocket) {
            if (this.mAutoMode == 1) {
                SceneChangeReason.setChangeReason(65);
            }
            if (mExitingWindow && !AutomaticBrightnessController.getCalcNewBrightnessStatus()) {
                setExitingWindow(false);
                if (this.mAutoMode == 1) {
                    SceneChangeReason.setChangeReason(27);
                }
            }
            return 0;
        }
        if (this.mAutoMode == 0 || !BrightnessInfo.getAutoEnabledInfo() || this.mBrightnessState <= 0.0f) {
            this.mOpeningAutoMode = false;
            return 0;
        }
        if (this.mAutoMode == 1) {
            return getRateWhenAutoOn(changeBy, adjChangeBy);
        }
        return 0;
    }

    public boolean isJustScreenOn() {
        if (this.mJustScreenOn && (SystemClock.elapsedRealtime() - this.mScreenOnTs > 1000 || mExitingWindow)) {
            this.mJustScreenOn = false;
        }
        return this.mJustScreenOn;
    }

    private String getBrightnessChangeBy() {
        String changeBy = "unknown";
        try {
            changeBy = Settings.System.getStringForUser(this.mContext.getContentResolver(), "screen_brightness_change_by", ActivityManager.getCurrentUser());
            return changeBy == null ? "unknown" : changeBy;
        } catch (Exception e) {
            SElog.i(TAG, "getBrightnessChangeBy failed = " + e);
            return changeBy;
        }
    }

    private String getAdjChangeBy() {
        String changeBy = "unknown";
        try {
            changeBy = Settings.System.getStringForUser(this.mContext.getContentResolver(), "brightness_adj_change_by", ActivityManager.getCurrentUser());
            return changeBy == null ? "unknown" : changeBy;
        } catch (Exception e) {
            SElog.i(TAG, "getBrightnessChangeBy failed = " + e);
            return changeBy;
        }
    }

    private boolean isPolicyChangeToBright() {
        boolean changeToBright = false;
        if (this.mOldPolicy != this.mPowerRequest.policy && this.mPowerRequest.policy == 3) {
            changeToBright = true;
        }
        this.mOldPolicy = this.mPowerRequest.policy;
        return changeToBright;
    }

    private int getRateWhenJustScreenOn() {
        int rate = 0;
        if (this.mOpeningAutoMode) {
            this.mOpeningAutoMode = false;
            rate = this.FAST_RATE;
        }
        if (mCalcNewBrightnessFlag) {
            mCalcNewBrightnessFlag = false;
        }
        if (this.mAutoMode == 1 && rate == 0) {
            SceneChangeReason.setChangeReason(64);
        }
        return rate;
    }

    private void updateQuickBrightness(float brightness) {
        this.mPocket = this.mPocketMode.handleScreenOnQuickSetBrightness(brightness, this.mOpeningAutoMode);
    }

    private int getRateWhenAutoOn(String changeBy, String adjChangeBy) {
        int rate = this.SLOW_RATE;
        int reason = -1;
        if (this.mOpeningAutoMode) {
            this.mOpeningAutoMode = false;
            rate = this.FAST_RATE;
            reason = 3;
        } else if (mExitingWindow) {
            if (WindowBrightness.getInstance().isFaceFillLight()) {
                rate = 0;
                reason = 66;
            } else {
                rate = this.FAST_RATE;
                reason = 27;
            }
        } else if ((changeByBrightnessBar(changeBy) || changeByBrightnessBar(adjChangeBy)) && !mCalcNewBrightnessFlag) {
            rate = 0;
        } else if (this.mCameraModeChange || mSwitchDefaultCurve) {
            rate = this.FAST_RATE;
        }
        handleSceneChangeReason(reason);
        if (mExitingWindow && !AutomaticBrightnessController.getCalcNewBrightnessStatus()) {
            setExitingWindow(false);
        }
        if (this.mCameraModeChange) {
            this.mCameraModeChange = false;
        }
        if (mCalcNewBrightnessFlag) {
            mCalcNewBrightnessFlag = false;
        }
        if (mSwitchDefaultCurve) {
            switchDefaultCurve(false);
        }
        return rate;
    }

    private void handleSceneChangeReason(int reason) {
        switch (SceneChangeReason.getChangeReason()) {
            case 18:
            case 19:
                reason = -1;
                break;
        }
        if (reason == -1 || this.mAutoMode != 1) {
            return;
        }
        SceneChangeReason.setChangeReason(reason);
    }

    private boolean changeByBrightnessBar(String changeBy) {
        if (!changeBy.equals(VivoThemeZipFile.PKG_ANDROID) && !changeBy.equals("unknown")) {
            return true;
        }
        return false;
    }

    private boolean isAnimateFast() {
        return false;
    }

    private boolean isAnimateSlow() {
        return false;
    }

    private boolean isAnimateCamera() {
        return false;
    }

    public void setBootTime() {
        this.mBootTs = SystemClock.elapsedRealtime();
        AutomaticBrightnessController.getInstance(this.mContext).updateVivoSensorStateWhenBoot();
    }

    private boolean isBootBrightnessDelay() {
        if (SystemClock.elapsedRealtime() - this.mBootTs < 100) {
            return true;
        }
        return false;
    }
}
