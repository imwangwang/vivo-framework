package com.vivo.sensor.brightness.curve.optimization;

import android.content.Context;
import com.vivo.sensor.autobrightness.curve.CurveImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class CurveOptimizationStrategyDefault extends CurveOptimizationStrategy {
    private static final String TAG = "CurveOptimizationDefault";
    private static CurveOptimizationStrategyDefault mInstance = null;
    private final String optimized_param = "vivo_brightness_optimized";
    private CurveImpl mCurve = new CurveImpl(BrightnessConfig.getUserModifyVer());
    private Context mContext = AutomaticBrightnessController.getContext();

    public static synchronized CurveOptimizationStrategyDefault getInstance() {
        if (mInstance == null) {
            mInstance = new CurveOptimizationStrategyDefault();
        }
        return mInstance;
    }

    private CurveOptimizationStrategyDefault() {
    }

    @Override // com.vivo.sensor.brightness.curve.optimization.CurveOptimizationStrategy
    public CurveImpl getOptimizedCurve() {
        return this.mCurve;
    }

    @Override // com.vivo.sensor.brightness.curve.optimization.CurveOptimizationStrategy
    public boolean setOptimizedCurveInner(int lux, int modifyBr, String curveName) {
        int[] limitBr = new int[5];
        calcLimitBrightness(lux, limitBr);
        if (exceedThreshold(modifyBr, limitBr)) {
            int optimizedBr = getOptimizedBright(modifyBr, limitBr);
            storeOptimizedParam(lux, optimizedBr, curveName);
            SElog.i(TAG, "lux = " + lux + "; modifyBr = " + modifyBr + "; optimizedBr = " + optimizedBr);
            return true;
        }
        return false;
    }

    private void calcLimitBrightness(int lux, int[] limitBr) {
        int minBrightness = BrightnessImpl.getMinBrightnessLevel(0);
        limitBr[2] = Math.round((float) this.mCurve.calcOriginBrightness(lux));
        if (lux == 0) {
            limitBr[0] = 0;
            limitBr[1] = 0;
            limitBr[3] = 1;
            limitBr[4] = 1201;
        } else if (lux > 5) {
            if (lux > 10) {
                if (lux > 20) {
                    if (lux <= 500) {
                        limitBr[0] = (int) Math.floor(limitBr[2] * 0.6d);
                        limitBr[1] = (int) Math.floor(limitBr[2] * 0.8d);
                        limitBr[3] = Math.max(3301, (int) Math.floor(limitBr[2] * 1.3d));
                        limitBr[4] = (int) Math.ceil(limitBr[2] * 2.1d);
                    } else {
                        limitBr[0] = (int) Math.floor(limitBr[2] * 0.7d);
                        limitBr[1] = (int) Math.floor(limitBr[2] * 0.85d);
                        limitBr[3] = (int) Math.floor(limitBr[2] * 1.3d);
                        limitBr[4] = (int) Math.ceil(limitBr[2] * 2.0d);
                    }
                } else {
                    limitBr[0] = (int) Math.floor(limitBr[2] * 0.6d);
                    limitBr[1] = (int) Math.floor(limitBr[2] * 0.7d);
                    limitBr[3] = Math.max(3301, (int) Math.floor(limitBr[2] * 1.3d));
                    limitBr[4] = (int) Math.ceil(limitBr[2] * 2.6d);
                }
            } else {
                limitBr[0] = minBrightness;
                limitBr[1] = minBrightness;
                limitBr[3] = Math.round(((lux - 5) * 240.0f) + 2101.0f);
                limitBr[4] = 3601;
            }
        } else {
            limitBr[0] = minBrightness;
            limitBr[1] = minBrightness;
            limitBr[3] = Math.round((((lux * 1.0f) * 2100.0f) / 5.0f) + 1.0f);
            limitBr[4] = 2701;
        }
        for (int i = 0; i < 5; i++) {
            limitBr[i] = Math.min(16383, Math.max(1, limitBr[i]));
        }
    }

    private boolean exceedThreshold(int modifyBr, int[] limitBr) {
        int low = limitBr[1];
        int high = limitBr[3];
        return modifyBr < low || modifyBr > high;
    }

    private int getOptimizedBright(int modifyBr, int[] limitBr) {
        int originBright = limitBr[2];
        if (modifyBr < limitBr[0]) {
            int optimizedBright = limitBr[1];
            return optimizedBright;
        }
        if (modifyBr < limitBr[1]) {
            int optimizedBright2 = ((int) Math.ceil((originBright - modifyBr) * 0.15d)) + modifyBr;
            return optimizedBright2;
        }
        int optimizedBright3 = limitBr[2];
        if (modifyBr < optimizedBright3) {
            int optimizedBright4 = ((int) Math.ceil((originBright - modifyBr) * 0.05d)) + modifyBr;
            return optimizedBright4;
        }
        if (modifyBr < limitBr[3]) {
            int optimizedBright5 = modifyBr - ((int) Math.ceil((modifyBr - originBright) * 0.05d));
            return optimizedBright5;
        }
        if (modifyBr < limitBr[4]) {
            int optimizedBright6 = modifyBr - ((int) Math.ceil((modifyBr - originBright) * 0.2d));
            return optimizedBright6;
        }
        int optimizedBright7 = limitBr[3];
        return optimizedBright7;
    }
}
