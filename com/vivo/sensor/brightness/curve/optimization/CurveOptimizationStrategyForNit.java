package com.vivo.sensor.brightness.curve.optimization;

import android.content.Context;
import com.vivo.sensor.autobrightness.curve.CurveImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class CurveOptimizationStrategyForNit extends CurveOptimizationStrategy {
    private static final String TAG = "CurveOptimization";
    private static CurveOptimizationStrategyForNit mInstance = null;
    private final String optimized_param = "vivo_brightness_optimized";
    private CurveImpl mCurve = new CurveImpl(BrightnessConfig.getUserModifyVer());
    private Context mContext = AutomaticBrightnessController.getContext();

    public static synchronized CurveOptimizationStrategyForNit getInstance() {
        if (mInstance == null) {
            mInstance = new CurveOptimizationStrategyForNit();
        }
        return mInstance;
    }

    private CurveOptimizationStrategyForNit() {
    }

    @Override // com.vivo.sensor.brightness.curve.optimization.CurveOptimizationStrategy
    public CurveImpl getOptimizedCurve() {
        return this.mCurve;
    }

    @Override // com.vivo.sensor.brightness.curve.optimization.CurveOptimizationStrategy
    public boolean setOptimizedCurveInner(int lux, int modifyBr, String curveName) {
        double[] limitNit = new double[5];
        this.mModifyLux = lux;
        this.mModifyNit = CurveConfig.algoInt2Nit(modifyBr);
        this.mModifyCurveName = curveName;
        calcLimitNit(lux, limitNit);
        if (exceedThresholdNit(modifyBr, limitNit)) {
            this.mOptimizedNit = getOptimizedNit(lux, modifyBr, limitNit);
            storeOptimizedParam(lux, CurveConfig.nit2algoInt(this.mOptimizedNit), curveName);
            SElog.i(TAG, "lux = " + lux + "; modifyBr = " + modifyBr + "; optimizedNit = " + this.mOptimizedNit);
            return true;
        }
        return false;
    }

    private void calcLimitNit(int lux, double[] limNit) {
        double minBrightness = CurveConfig.algoInt2Nit(BrightnessImpl.getMinBrightnessLevel(0));
        limNit[2] = CurveConfig.algoInt2Nit((int) this.mCurve.calcOriginBrightness(lux));
        if (lux == 0) {
            limNit[0] = 0.0d;
            limNit[1] = 0.0d;
            limNit[3] = 8.0d;
            limNit[4] = 20.0d;
        } else if (lux > 5) {
            if (lux > 10) {
                if (lux > 20) {
                    if (lux <= 500) {
                        limNit[0] = (int) Math.floor(limNit[2] * 0.6d);
                        limNit[1] = (int) Math.floor(limNit[2] * 0.8d);
                        limNit[3] = Math.max(60, (int) Math.floor(limNit[2] * 1.3d));
                        limNit[4] = (int) Math.ceil(limNit[2] * 2.0d);
                    } else {
                        limNit[0] = (int) Math.floor(limNit[2] * 0.7d);
                        limNit[1] = (int) Math.floor(limNit[2] * 0.85d);
                        limNit[3] = (int) Math.floor(limNit[2] * 1.3d);
                        limNit[4] = (int) Math.ceil(limNit[2] * 2.0d);
                    }
                } else {
                    limNit[0] = (int) Math.floor(limNit[2] * 0.6d);
                    limNit[1] = (int) Math.floor(limNit[2] * 0.7d);
                    limNit[3] = Math.max(60, (int) Math.floor(limNit[2] * 1.3d));
                    limNit[4] = (int) Math.ceil(limNit[2] * 1.8d);
                }
            } else {
                limNit[0] = minBrightness;
                limNit[1] = minBrightness;
                limNit[3] = Math.round(((lux - 5) * 4.0f) + 40.0f);
                limNit[4] = 60.0d;
            }
        } else {
            limNit[0] = minBrightness;
            limNit[1] = minBrightness;
            limNit[3] = Math.round((((lux * 1.0f) * 32.0f) / 5.0f) + 8.0f);
            limNit[4] = 40.0d;
        }
        for (int i = 0; i < 5; i++) {
            limNit[i] = (int) Math.min(BrightnessImpl.maxNit(), Math.max(1.0d, limNit[i]));
        }
    }

    private boolean exceedThresholdNit(int modifyBr, double[] limitNit) {
        double low = limitNit[1];
        double high = limitNit[3];
        double modifyNit = CurveConfig.algoInt2Nit(modifyBr);
        return modifyNit < low || modifyNit > high;
    }

    private double getOptimizedNit(int lux, int modifyBr, double[] limitNit) {
        double originNit = limitNit[2];
        double modifyNit = CurveConfig.algoInt2Nit(modifyBr);
        if (modifyNit < limitNit[0]) {
            double optimizedNit = limitNit[1];
            return optimizedNit;
        }
        double optimizedNit2 = limitNit[1];
        if (modifyNit < optimizedNit2) {
            double optimizedNit3 = ((int) Math.ceil((originNit - modifyNit) * 0.15d)) + modifyNit;
            return optimizedNit3;
        }
        double optimizedNit4 = limitNit[2];
        if (modifyNit < optimizedNit4) {
            double optimizedNit5 = ((int) Math.ceil((originNit - modifyNit) * 0.05d)) + modifyNit;
            return optimizedNit5;
        }
        if (modifyNit < limitNit[3]) {
            double optimizedNit6 = modifyNit - ((int) Math.ceil((modifyNit - originNit) * 0.05d));
            return optimizedNit6;
        }
        if (modifyNit < limitNit[4]) {
            double optimizedNit7 = modifyNit - ((int) Math.ceil((modifyNit - originNit) * 0.2d));
            return optimizedNit7;
        }
        if (lux == 0) {
            double optimizedNit8 = Math.max(20.0d, ((modifyNit - limitNit[3]) * 0.2d) + limitNit[3]);
            return optimizedNit8;
        }
        double optimizedNit9 = limitNit[3];
        return optimizedNit9;
    }
}
