package com.vivo.sensor.brightness.curve.optimization;

import android.content.Context;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.autobrightness.curve.CurveImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.vdragdrop.DragAndDropConstantUtils;

/* loaded from: classes.dex */
public class CurveOptimizationStrategyForNitV1 extends CurveOptimizationStrategy {
    private static final String TAG = "CurveOptimization";
    private static CurveOptimizationStrategyForNitV1 mInstance = null;
    private double[] mCurrentOptimizationParams;
    private final String OPTIMIZED_PARAM_DEFAULT = "vivo_brightness_optimized_default";
    private final String OPTIMIZED_PARAM_GAME = "vivo_brightness_optimized_game";
    private SDCImpl mSDCImpl = null;
    private int[] mFixOptimizationLuxSection = {0, 30, 80, 200, 500, 1000, 2000, 3000, 5000, 8000, DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS};
    private double[] mDefaultOptimizationParams = {30.0d, 1.75d, 1.75d, 1.75d, 1.75d, 1.75d, 1.75d, 1.75d, 1.75d, 1.75d, 1.75d};
    private double[] mAiBrightOptimizationParams = {75.0d, 2.5d, 2.5d, 2.5d, 2.5d, 2.5d, 2.5d, 2.5d, 2.5d, 2.5d, 2.5d};
    private CurveImpl mCurve = new CurveImpl(BrightnessConfig.getUserModifyVer());
    private Context mContext = AutomaticBrightnessController.getContext();

    public static synchronized CurveOptimizationStrategyForNitV1 getInstance() {
        if (mInstance == null) {
            mInstance = new CurveOptimizationStrategyForNitV1();
        }
        return mInstance;
    }

    private CurveOptimizationStrategyForNitV1() {
        this.mCurrentOptimizationParams = null;
        this.mCurrentOptimizationParams = this.mDefaultOptimizationParams;
    }

    @Override // com.vivo.sensor.brightness.curve.optimization.CurveOptimizationStrategy
    public CurveImpl getOptimizedCurve() {
        return this.mCurve;
    }

    @Override // com.vivo.sensor.brightness.curve.optimization.CurveOptimizationStrategy
    public boolean setOptimizedCurveInner(int lux, int modifyBr, String curveName) {
        double[] limitNit = new double[3];
        this.mModifyLux = lux;
        this.mModifyNit = CurveConfig.algoInt2Nit(modifyBr);
        this.mModifyCurveName = curveName;
        calcLimitNit(lux, limitNit);
        if (exceedThresholdForNit(modifyBr, limitNit)) {
            this.mOptimizedNit = getOptimizedBrightForNit(lux, modifyBr, limitNit);
            storeOptimizedParam(lux, CurveConfig.nit2algoInt(this.mOptimizedNit), curveName);
            SElog.i(TAG, "v1 lux = " + lux + "; modifyBr = " + modifyBr + "; optimizedNit = " + this.mOptimizedNit);
            return true;
        }
        this.mOptimizedNit = this.mModifyNit;
        return false;
    }

    private void calcLimitNit(int lux, double[] limNit) {
        double minBrightness = CurveConfig.algoInt2Nit(BrightnessImpl.getMinBrightnessLevel(0));
        limNit[1] = CurveConfig.algoInt2Nit((int) this.mCurve.calcOriginBrightness(lux));
        if (lux == this.mFixOptimizationLuxSection[0]) {
            limNit[0] = minBrightness;
            limNit[2] = this.mCurrentOptimizationParams[0];
        } else if (lux > this.mFixOptimizationLuxSection[1]) {
            if (lux <= this.mFixOptimizationLuxSection[2]) {
                limNit[0] = (lux / 100.0d) + 2.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[2];
            } else if (lux <= this.mFixOptimizationLuxSection[3]) {
                limNit[0] = (lux / 100.0d) + 2.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[3];
            } else if (lux <= this.mFixOptimizationLuxSection[4]) {
                limNit[0] = (lux / 100.0d) + 2.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[4];
            } else if (lux <= this.mFixOptimizationLuxSection[5]) {
                limNit[0] = (lux / 100.0d) + 2.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[5];
            } else if (lux <= this.mFixOptimizationLuxSection[6]) {
                limNit[0] = (lux / 100.0d) + 2.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[6];
            } else if (lux <= this.mFixOptimizationLuxSection[7]) {
                limNit[0] = 22.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[7];
            } else if (lux <= this.mFixOptimizationLuxSection[8]) {
                limNit[0] = 22.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[8];
            } else if (lux <= this.mFixOptimizationLuxSection[9]) {
                limNit[0] = ((lux - 5000) * 0.004d) + 22.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[9];
            } else if (lux <= this.mFixOptimizationLuxSection[10]) {
                limNit[0] = ((lux - 5000) * 0.004d) + 22.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[10];
            } else {
                limNit[0] = 42.0d;
                limNit[2] = limNit[1] * this.mCurrentOptimizationParams[10];
            }
        } else {
            limNit[0] = minBrightness;
            limNit[2] = this.mCurrentOptimizationParams[0] + ((lux * ((CurveConfig.algoInt2Nit((int) this.mCurve.calcOriginBrightness(30.0d)) * this.mCurrentOptimizationParams[1]) - this.mCurrentOptimizationParams[0])) / 30.0d);
        }
        for (int i = 0; i < limNit.length; i++) {
            limNit[i] = (int) Math.min(BrightnessImpl.maxNit(), Math.max(1.0d, limNit[i]));
        }
    }

    private boolean exceedThresholdForNit(int modifyBr, double[] limitNit) {
        double low = limitNit[0];
        double high = limitNit[2];
        double modifyNit = CurveConfig.algoInt2Nit(modifyBr);
        return modifyNit <= low || modifyNit >= high;
    }

    private double getOptimizedBrightForNit(int lux, int modifyBr, double[] limitNit) {
        double d = limitNit[1];
        double modifyNit = CurveConfig.algoInt2Nit(modifyBr);
        if (modifyNit < limitNit[0]) {
            modifyNit = limitNit[0];
        } else if (modifyNit > limitNit[2]) {
            modifyNit = limitNit[2];
        }
        SElog.i(TAG, "v1 getOptimizedBrightForNitV1 = " + modifyNit);
        return modifyNit;
    }

    @Override // com.vivo.sensor.brightness.curve.optimization.CurveOptimizationStrategy
    public void updateCurveOptimizationForScenarioChange(int timeInternal, double range) {
        if (BrightnessInfo.needOptimizedCurve()) {
            if (this.mCurrentOptimizationParams != this.mAiBrightOptimizationParams) {
                double originNit = CurveConfig.algoInt2Nit((int) this.mCurve.calcOriginBrightness(this.mModifyLux));
                if (this.mModifyNit >= range * originNit) {
                    this.mOptimizedNit = range * originNit;
                }
                storeOptimizedParam(this.mModifyLux, CurveConfig.nit2algoInt(this.mOptimizedNit), this.mModifyCurveName);
            }
            SElog.i(TAG, "updateCurveOptimizationForScenarioChange time: " + timeInternal + ", range = " + range);
        }
        CurveOptimizedTime.getInstance(AutomaticBrightnessController.getContext()).setCurveOptimizationTimeIntenal(timeInternal);
    }

    @Override // com.vivo.sensor.brightness.curve.optimization.CurveOptimizationStrategy
    public void updateAIBrightTagInfo(int brightnessTagStatus) {
        if (brightnessTagStatus == 1) {
            this.mCurrentOptimizationParams = this.mAiBrightOptimizationParams;
        } else {
            this.mCurrentOptimizationParams = this.mDefaultOptimizationParams;
        }
        SElog.i(TAG, "update BrightnessTag " + brightnessTagStatus);
    }
}
