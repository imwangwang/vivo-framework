package com.vivo.sensor.brightness.curve;

import android.os.SystemClock;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.info.InfoImpl;

/* loaded from: classes.dex */
public class BrightnessDelayTime {
    private static final String TAG = "BrightnessDelayTime";
    private static BrightnessDelayTime mInstance = null;

    public static synchronized BrightnessDelayTime getInstance() {
        if (mInstance == null) {
            mInstance = new BrightnessDelayTime();
        }
        return mInstance;
    }

    private BrightnessDelayTime() {
    }

    public int calcUpTime(int targetBright) {
        int diff = calcBrightDiff(targetBright);
        if (BrightnessInfo.getXdrMode()) {
            int delayTime = getXdrDelayTime();
            return delayTime;
        }
        if (diff > 5422) {
            return 400;
        }
        if (diff > 151 || InfoImpl.getMotionStatus() != 1) {
            return 600;
        }
        return 1200;
    }

    public int calcDownTime(int targetBright) {
        int diff = calcBrightDiff(targetBright);
        float brightness = BrightnessImpl.getAutoBrightness();
        if (BrightnessInfo.getXdrMode()) {
            int delayTime = getXdrDelayTime();
            return delayTime;
        }
        if (InfoImpl.isVideoGame()) {
            int delayTime2 = getVideoDownTime(diff);
            return delayTime2;
        }
        if (BrightnessImpl.isUnderLight() && brightness > 0.8d) {
            int delayTime3 = getHighUserBrDownTime();
            return delayTime3;
        }
        return 1200;
    }

    private int calcBrightDiff(int target) {
        int currentBright = Math.round(InfoImpl.getCurrentAlgoFloat() * CurveConfig.maxAlgoBrightness());
        int diff = Math.abs(target - currentBright);
        return diff;
    }

    private int getVideoDownTime(int diff) {
        return 25000;
    }

    private int getHighUserBrDownTime() {
        SystemClock.elapsedRealtime();
        if (BrightnessInfo.getCurrentBrightnessLux() <= 30.0f) {
            return 30000;
        }
        return 1200;
    }

    private int getXdrDelayTime() {
        return 1600;
    }
}
