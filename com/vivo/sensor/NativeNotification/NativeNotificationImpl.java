package com.vivo.sensor.NativeNotification;

import android.content.Context;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.OldBacklightCurve;
import com.vivo.sensor.common.RoBuild;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.sensor.info.InfoImpl;

/* loaded from: classes.dex */
public class NativeNotificationImpl {
    private static final String TAG = "NativeNotificationImpl";
    private static NativeNotificationImpl mInstance = null;
    private CommonNotification mCommonNotification;
    private Context mContext;
    private GyroNotification mGyroNotification;
    private LightNotification mLightNotification;
    private MapMotionController mMapMotionController;
    private ProximityNotification mProximityNotification;
    private SDCImpl mSDCImpl;
    private boolean mSmoothCallBack = false;

    public static synchronized NativeNotificationImpl getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new NativeNotificationImpl(context);
        }
        return mInstance;
    }

    private NativeNotificationImpl(Context context) {
        this.mSDCImpl = null;
        this.mContext = context;
        this.mSDCImpl = SDCImpl.getInstance(context);
        NativeNotificationManager.getInstance(context);
        this.mCommonNotification = CommonNotification.getInstance(context);
        this.mProximityNotification = ProximityNotification.getInstance(context);
        this.mLightNotification = LightNotification.getInstance(context);
        AudioController.getInstance(context);
        this.mMapMotionController = MapMotionController.getInstance(context);
        this.mGyroNotification = GyroNotification.getInstance(context);
    }

    public void notifyLogSwitch(boolean enable) {
        this.mCommonNotification.notifyLogSwitch(enable);
    }

    public void notifySystemBootCompleted(boolean completed) {
        this.mCommonNotification.notifySystemBootCompleted(completed);
    }

    public void notifyFingerKeyWake() {
        if (BrightnessImpl.isUnderProx()) {
            this.mCommonNotification.notifyFingerKeyWake();
        }
    }

    public void notifyScreenChange(int screenId) {
        if (BrightnessImpl.isDoubleScreen()) {
            this.mCommonNotification.notifyScreenChange(screenId);
        }
    }

    public void notifyPhoneCallState(int state) {
        if (BrightnessImpl.isUnderProx()) {
            this.mProximityNotification.notifyPhoneCallState(state);
        }
    }

    public void notifyDisplayState(int frontDisplayState, int backDisplayState) {
        SElog.i(TAG, "frontDisplayState = " + frontDisplayState + "; backDisplayState = " + backDisplayState);
        if (BrightnessImpl.isUnderProx() || RoBuild.isReportBuiredPoint()) {
            this.mProximityNotification.notifyDisplayState(frontDisplayState, backDisplayState);
        }
        this.mMapMotionController.removeTimeOut(frontDisplayState);
    }

    public void notifyCameraState(int status) {
        if (BrightnessImpl.isUnderProx()) {
            this.mProximityNotification.notifyCameraState(status);
        }
    }

    public void phoneAppChanged(int flag) {
        this.mProximityNotification.phoneAppChanged(flag);
    }

    public void noTransitionAppChanged(int flag) {
        this.mLightNotification.notifyAppChange(flag);
    }

    public void notifyProxLockUid(int flags, int lockUid) {
        if (BrightnessImpl.isUnderProx()) {
            this.mProximityNotification.notifyProxLockUid(flags, lockUid);
        }
    }

    public void notifyDPCState(boolean useAutoBrightness, int policy) {
        if (BrightnessImpl.isUnderLight()) {
            this.mLightNotification.notifyDPCState(useAutoBrightness, policy);
        }
    }

    public void notifyAlsException(int isAlsException) {
        if (BrightnessImpl.isUnderLight()) {
            this.mLightNotification.notifyAlsException(isAlsException);
        }
    }

    public void notifyTransition(int status) {
        if (BrightnessImpl.isUnderLight()) {
            this.mLightNotification.notifyTransition(status);
        }
    }

    public void notifyChangeUpDown(int uplux, int downlux) {
        if (BrightnessImpl.isUnderLight()) {
            this.mLightNotification.notifyChangeUpDown(uplux, downlux);
        }
    }

    public void notifyUnderLightBrightness(float algoFloat) {
        int lcm;
        if (!BrightnessImpl.isUnderLight() || this.mSmoothCallBack) {
            return;
        }
        if (SensorConfig.isMultilevel()) {
            lcm = BrightnessImpl.algo2Lcm(algoFloat);
        } else {
            int lcm2 = SensorConfig.lcmFloat2LcmInt(algoFloat);
            lcm = OldBacklightCurve.lcm2AlgoInt(lcm2);
        }
        this.mLightNotification.notifyUnderLightBrightness(lcm, lcm);
    }

    public void notifySensorRegisterInfo(String pkg, int type, int enable) {
        this.mMapMotionController.notifySensorRegisterInfo(pkg, type, enable);
    }

    public void notifyUnderLightBrightness(int level) {
        this.mSmoothCallBack = true;
        this.mLightNotification.notifyUnderLightBrightness(level, level);
    }

    public void notifyUnderLightTouchSs(int touch_ss) {
    }

    public void notifyScreenshotForCCT(boolean enable) {
        if (BrightnessImpl.isUnderLight()) {
            this.mLightNotification.notifyScreenshotForCCT(enable);
        }
    }

    public void notifyBrightnessFromWindowManager(int brightness) {
    }

    public void notifyScreenDpi(int screenDpi) {
        if (BrightnessImpl.isUnderLight()) {
            this.mLightNotification.notifyScreenDpi(screenDpi);
        }
    }

    public void notifyDevicestate(int state) {
        this.mLightNotification.notifyDeviceState(state);
        this.mProximityNotification.notifyDeviceState(state);
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyDevicestate(state);
        }
    }

    public void notifyGyroEnhanceParam(int uid, int xGyroCoef, int yGyroCoef) {
        this.mGyroNotification.notifyGyroEnhanceParam(uid, xGyroCoef, yGyroCoef);
    }

    public void notifyGyroPromotionParam(int mode, int state) {
        this.mGyroNotification.notifyGyroPromotionParam(mode, state);
    }

    public void notifyGyroDataPrediction(int enable) {
        this.mGyroNotification.notifyGyroDataPrediction(enable);
    }

    public void notifyStateInfoAfterRestart() {
        if (InfoImpl.mIsFlipPhone) {
            NativeNotificationManager.getInstance(this.mContext).handleAutoCCTModeChange();
        }
    }

    public void notifyXdrRealBrightness(int br) {
        if (BrightnessImpl.isUnderLight()) {
            this.mLightNotification.notifyXdrRealBrightness(br);
        }
    }

    public void notifyLightCoverState(boolean state) {
        if (BrightnessImpl.isUnderLight()) {
            this.mLightNotification.notifyLightCoverState(state);
        }
    }

    public void notifyLightScreenHop(int hop) {
        this.mLightNotification.notifyScreenHop(hop);
    }

    public void notifyWifiDisplayState(int state) {
        this.mLightNotification.notifyWifiDisplayState(state);
    }
}
