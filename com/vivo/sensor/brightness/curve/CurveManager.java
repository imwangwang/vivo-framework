package com.vivo.sensor.brightness.curve;

import android.content.Context;
import android.os.SystemClock;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.optimization.CurveOptimization;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.min.MinimumBrightness;
import com.vivo.sensor.brightness.modules.AnimateBrightness;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.vdragdrop.DragAndDropConstantUtils;

/* loaded from: classes.dex */
public class CurveManager {
    private static final String TAG = "CurveManager";
    private static final float VICO_DOWN_THRESHOLD = 150.0f;
    private static final float VICO_UP_THRESHOLD = 1500.0f;
    private static CurveManager mInstance = null;
    private Context mContext;
    private CurveSwitch mCurveSwitch;
    private SDCImpl mSDCImpl;
    private ThresholdChanged mThresChanged;
    private int mOldUpLux = -1;
    private int mOldDownLux = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
    private int mZeroLuxCount = 0;
    private boolean isGoingUp = false;
    private boolean isGoingDown = false;
    private long delayTimeStart = SystemClock.elapsedRealtime();
    private float mCurrentBrightnessLux = -1.0f;
    private boolean needRestoreCurveByVico = false;
    private CurveOptimization mCurveOptimized = CurveOptimization.getInstance();
    private BrightnessDelayTime mBrightTime = BrightnessDelayTime.getInstance();

    public static synchronized CurveManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new CurveManager(context);
        }
        return mInstance;
    }

    private CurveManager(Context context) {
        this.mSDCImpl = null;
        this.mContext = context;
        this.mCurveSwitch = CurveSwitch.getInstance(context);
        this.mThresChanged = ThresholdChanged.getInstance(this.mContext);
        this.mSDCImpl = SDCImpl.getInstance(this.mContext);
    }

    public void setUserModifyInfo(int lux, int modifyBr) {
        if (BrightnessInfo.isChileMode()) {
            return;
        }
        if (lux > VICO_DOWN_THRESHOLD && lux < VICO_UP_THRESHOLD) {
            this.needRestoreCurveByVico = true;
        } else {
            this.needRestoreCurveByVico = false;
        }
        this.mCurveSwitch.setUserModifyInfo(lux, modifyBr);
        MinimumBrightness.getInstance().handleDarkUserModifed(lux, modifyBr);
        updateThresLux(lux);
    }

    public boolean getRestoreCurveByVico() {
        return this.needRestoreCurveByVico;
    }

    public boolean getUserSetting() {
        return this.mCurveSwitch.getUserSetting();
    }

    public void resetCurrentCurve() {
        this.mCurveSwitch.resetCurrentCurve();
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifySceneStatus(false, InfoImpl.getProximity() < 5.0f);
        }
        resetFlipIndCurves();
    }

    private void resetFlipIndCurves() {
        if (BrightnessInfo.getFlipIndependentMode()) {
            if (BrightnessInfo.getCurveName().equals("default")) {
                this.mCurveSwitch.resetCurve(CurveSwitch.FLIP_SUB_CURVE_NAME);
            } else if (BrightnessInfo.getCurveName().equals(CurveSwitch.FLIP_SUB_CURVE_NAME)) {
                this.mCurveSwitch.resetCurve("default");
                this.mCurveOptimized.resetOptimizedCurve();
            }
        }
    }

    public boolean isOverThreshold(float lux) {
        int upLux = this.mOldUpLux;
        int downLux = this.mOldDownLux;
        int upLux2 = this.mThresChanged.changeUpLux(upLux);
        int downLux2 = this.mThresChanged.changeDownLux(downLux, getUserSetting());
        if (isInAbsoluteDark(lux) && BrightnessInfo.getAnimateStatus() == 1) {
            return true;
        }
        if ((lux > downLux2 && lux < upLux2) || BrightnessImpl.isUnderLightTransition()) {
            resetFlag();
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        int target_16383 = this.mCurveSwitch.calcBrightness(lux);
        if (lux >= upLux2) {
            boolean ret = handleGoingUp(lux, target_16383, now);
            return ret;
        }
        if (lux > downLux2) {
            return false;
        }
        boolean ret2 = handleGoingDown(lux, target_16383, now);
        return ret2;
    }

    private boolean isInAbsoluteDark(float lux) {
        if (lux == 0.0f) {
            this.mZeroLuxCount++;
        } else {
            this.mZeroLuxCount = 0;
        }
        return this.mZeroLuxCount == 5;
    }

    public void resetFlag() {
        this.isGoingUp = false;
        this.isGoingDown = false;
    }

    private boolean handleGoingUp(float lux, int target_16383, long now) {
        int delayTime = this.mBrightTime.calcUpTime(target_16383);
        if (!this.isGoingUp) {
            this.delayTimeStart = SystemClock.elapsedRealtime();
            this.isGoingUp = true;
        }
        if (now - this.delayTimeStart <= delayTime) {
            return false;
        }
        this.isGoingUp = false;
        return true;
    }

    private boolean handleGoingDown(float lux, int target_16383, long now) {
        int delayTime = this.mBrightTime.calcDownTime(target_16383);
        if (!this.isGoingDown) {
            this.delayTimeStart = SystemClock.elapsedRealtime();
            this.isGoingDown = true;
        }
        if (now - this.delayTimeStart <= delayTime || BrightnessInfo.getHBMState()) {
            return false;
        }
        this.isGoingDown = false;
        return true;
    }

    public float calcNewBrightness(float lux) {
        int algo = this.mCurveSwitch.calcBrightness(lux);
        int finalAlgo = MinimumBrightness.getInstance().getMinBrightness(algo);
        updateThresLux(lux);
        BrightnessInfo.setCurrentBrightnessLux(lux);
        int lcm = CurveConfig.algoInt2Lcm(finalAlgo);
        float br = BrightnessImpl.lcm2Algo(lcm);
        this.mThresChanged.notifyAutoBrightAdjust(br);
        AnimateBrightness.setCalcNewBrightnessFlag(true);
        SElog.i(TAG, "calcNewBrightness lux = " + lux + "; algo = " + algo + "; finalAlgo = " + finalAlgo + "; lcm = " + lcm + "; br = " + br + "; upLux = " + this.mOldUpLux + "; downLux = " + this.mOldDownLux);
        return br;
    }

    public void setUseDynamicCurve(boolean flag) {
        this.mCurveSwitch.setUseDynamicCurve(flag);
    }

    public void updateThresLux(float lux) {
        if (BrightnessInfo.getAutoEnabledInfo()) {
            this.mOldUpLux = this.mCurveSwitch.calcUpLux(lux);
            this.mOldDownLux = this.mCurveSwitch.calcDownLux(lux);
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyChangeUpDownLux(this.mOldUpLux, this.mOldDownLux, (int) lux);
            }
            this.mThresChanged.setThreshBindLux((int) lux);
            BrightnessInfo.setUpLux(this.mOldUpLux);
            BrightnessInfo.setDownLux(this.mOldDownLux);
            NativeNotificationImpl.getInstance(this.mContext).notifyChangeUpDown(this.mOldUpLux, this.mOldDownLux);
        }
    }

    public int calcOriginBrightness(float lux) {
        return this.mCurveSwitch.calcOriginBrightness(lux);
    }

    public void handleSystemUICloseAutoMode(float lux) {
        if (BrightnessInfo.getSystemUICloseAutoMode()) {
            setUserModifyInfo(Math.round(lux), calcOriginBrightness(lux));
            BrightnessInfo.setSystemUICloseAutoMode(false);
            MinimumBrightness.getInstance().setDarkUserModified(false);
        }
    }

    public void handlePemSleepModeBrightness(float lux) {
        if (lux == 0.0f) {
            long nowTs = SystemClock.elapsedRealtime();
            if (BrightnessInfo.getPemSleepMode() == 1 || (BrightnessInfo.getPemSleepMode() == 0 && nowTs - BrightnessInfo.getPemSleepModeExitTs() < 60000)) {
                setUserModifyInfo(0, calcOriginBrightness(0.0f));
            }
        }
    }
}
