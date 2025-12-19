package com.vivo.sensor.brightness.curve;

import android.content.Context;
import android.os.SystemClock;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.modules.WindowBrightness;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;

/* loaded from: classes.dex */
public class ThresholdChanged {
    private static final String TAG = "ThresholdOptimization";
    private static ThresholdChanged instance = null;
    private Context mContext;
    private boolean limitMinDownLux = false;
    private int DRAG_MIN_NIT_ALGO = CurveConfig.nit2algoInt(600.0d);
    private int lastDownLux = -1;
    private int threshBindLux = -1;
    private boolean autoBrightAdjudtLow = false;

    public static ThresholdChanged getInstance(Context context) {
        if (instance == null) {
            synchronized (ThresholdChanged.class) {
                if (instance == null) {
                    instance = new ThresholdChanged(context);
                }
            }
        }
        return instance;
    }

    private ThresholdChanged(Context context) {
        this.mContext = context;
    }

    public int changeUpLux(int upLux) {
        if (BrightnessConfig.isUnderLight() && ((BrightnessInfo.isHBMWhenScreenOn() || !WindowBrightness.getInstance().isFaceUnlockTimeout(SystemClock.elapsedRealtime(), 1000L)) && upLux < 30)) {
            SElog.i(TAG, "is HBM when screen on! change upLux from " + upLux + " to 30");
            return 30;
        }
        if (BrightnessConfig.isUnderLight() && BrightnessInfo.getAnimateStatus() == 1) {
            int newUpLux = getUpLuxWhenAnimatingDown(upLux);
            return newUpLux;
        }
        return upLux;
    }

    private int getUpLuxWhenAnimatingDown(int upLux) {
        int deltaLux;
        int maxChange = 25;
        double startNit = 2.0d;
        double endNit = 50.0d;
        if (BrightnessInfo.isSurpportVivoSmoothBrightness()) {
            maxChange = 15;
            startNit = 20.0d;
            endNit = 50.0d;
        }
        if (BrightnessConfig.isHSSampErrLarge()) {
            maxChange = 15;
            startNit = 100.0d;
            endNit = 250.0d;
        }
        double currentNit = SensorConfig.lcm2nit(BrightnessInfo.getRealLcmBrightness());
        if (currentNit > endNit) {
            deltaLux = maxChange;
        } else if (currentNit > startNit) {
            deltaLux = (int) Math.ceil(((currentNit - startNit) / (endNit - startNit)) * maxChange);
        } else {
            deltaLux = 0;
        }
        SElog.i(TAG, "When screen animating down, change upLux from " + upLux + " to " + (upLux + deltaLux) + " at currentNit = " + currentNit);
        return upLux + deltaLux;
    }

    public int changeDownLux(int downLux, boolean userSetting) {
        if (!BrightnessConfig.isHSSampErrLarge()) {
            return downLux;
        }
        double currentNit = SensorConfig.lcm2nit(BrightnessInfo.getRealLcmBrightness());
        int autoLux = (int) BrightnessInfo.getCurrentBrightnessLux();
        int inc = 0;
        int newDownLux = downLux;
        if (this.autoBrightAdjudtLow && BrightnessInfo.getAnimateStatus() == 1 && !BrightnessInfo.getUserDrag()) {
            if (currentNit > 300.0d) {
                inc = 23;
            } else if (currentNit > 250.0d) {
                inc = 13;
            } else if (currentNit > 200.0d) {
                inc = 8;
            } else if (currentNit > 180.0d) {
                inc = 3;
            }
            newDownLux = downLux + inc;
            if (newDownLux > autoLux - 5) {
                newDownLux = Math.max(autoLux - 5, downLux);
            }
        } else {
            this.autoBrightAdjudtLow = false;
        }
        if (this.threshBindLux > 300 && this.limitMinDownLux && userSetting && downLux < 60) {
            newDownLux = 60;
        }
        if (this.lastDownLux != newDownLux) {
            SElog.i(TAG, "changeDownLux, downLux " + downLux + " inc " + inc + " autoLux " + autoLux + " currentNit " + currentNit + " newDownLux " + newDownLux + " animating " + BrightnessInfo.getAnimateStatus());
            this.lastDownLux = newDownLux;
        }
        return newDownLux;
    }

    public void setThreshBindLux(int lux) {
        if (BrightnessConfig.isHSSampErrLarge()) {
            this.threshBindLux = lux;
        }
    }

    public void notifyCurveUpdate(int algo) {
        if (BrightnessConfig.isHSSampErrLarge()) {
            this.limitMinDownLux = algo > this.DRAG_MIN_NIT_ALGO;
            SElog.i(TAG, "notifyCurveUpdate algo " + algo + ", limitMinDownLux " + this.limitMinDownLux + ", DRAG_MIN_NIT_ALGO " + this.DRAG_MIN_NIT_ALGO);
        }
    }

    public void notifyAutoBrightAdjust(float autoBrightness) {
        if (BrightnessConfig.isHSSampErrLarge()) {
            if (BrightnessImpl.getAutoBrightness() < 0.0f) {
                this.autoBrightAdjudtLow = true;
            } else {
                this.autoBrightAdjudtLow = autoBrightness < BrightnessImpl.getAutoBrightness();
            }
        }
    }
}
