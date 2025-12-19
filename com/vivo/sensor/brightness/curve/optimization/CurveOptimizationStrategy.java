package com.vivo.sensor.brightness.curve.optimization;

import android.app.ActivityManager;
import android.content.Context;
import android.provider.Settings;
import com.vivo.sensor.autobrightness.curve.CurveImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public abstract class CurveOptimizationStrategy {
    private static final String TAG = "CurveOptimizationStrategy";
    public final String OPTIMIZED_PARAM_DEFAULT = "vivo_brightness_optimized_default";
    public final String OPTIMIZED_PARAM_GAME = "vivo_brightness_optimized_game";
    public Context mContext = AutomaticBrightnessController.getContext();
    public String mModifyCurveName;
    public int mModifyLux;
    public double mModifyNit;
    public double mOptimizedNit;

    public abstract CurveImpl getOptimizedCurve();

    public abstract boolean setOptimizedCurveInner(int i, int i2, String str);

    public void updateCurveOptimizationForScenarioChange(int timeInternal, double range) {
    }

    public void updateAIBrightTagInfo(int brightnessTagStatus) {
    }

    public void storeOptimizedParam(int lux, int optimizedBr, String curveName) {
        String param = "" + lux + "," + optimizedBr;
        try {
            if (BrightnessInfo.getCurveName() == null || !BrightnessInfo.getCurveName().contains("_")) {
                Settings.Secure.putStringForUser(this.mContext.getContentResolver(), "vivo_brightness_optimized_default", param, ActivityManager.getCurrentUser());
            } else if (BrightnessInfo.getCurveName().contains("game")) {
                Settings.Secure.putStringForUser(this.mContext.getContentResolver(), "vivo_brightness_optimized_game", param, ActivityManager.getCurrentUser());
            }
            SElog.i(TAG, "storeOptimizedParam param = " + param + ", curve = " + BrightnessInfo.getCurveName());
        } catch (Exception e) {
            SElog.i(TAG, "storeOptimizedParam failed = " + e);
        }
        BrightnessInfo.setOptimizedCurve(true);
    }
}
