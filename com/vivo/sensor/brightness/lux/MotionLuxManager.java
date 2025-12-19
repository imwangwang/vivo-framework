package com.vivo.sensor.brightness.lux;

import android.os.SystemClock;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class MotionLuxManager {
    private final int MOTION_MOVING;
    private final int MOTION_MOVING_DELAY_TIME;
    private final int MOTION_STILL;
    private final String TAG;
    private int mLastMotionStatus;
    private int mMotionStatus;
    private long mMotionTs;

    private MotionLuxManager() {
        this.TAG = "MotionLuxManager";
        this.MOTION_STILL = 0;
        this.MOTION_MOVING = 1;
        this.MOTION_MOVING_DELAY_TIME = 3000;
        this.mMotionStatus = -1;
        this.mLastMotionStatus = -1;
        this.mMotionTs = 0L;
    }

    private static class Singleton {
        private static final MotionLuxManager INSTANCE = new MotionLuxManager();

        private Singleton() {
        }
    }

    public static MotionLuxManager getInstance() {
        return Singleton.INSTANCE;
    }

    public float getMontionLux(float originalLux) {
        hanldeMotionStatus();
        if (this.mMotionStatus != 1 || originalLux >= BrightnessInfo.getDownLux()) {
            return originalLux;
        }
        float motionLux = clacMotionLux(originalLux);
        return motionLux;
    }

    private void hanldeMotionStatus() {
        long currentTime = SystemClock.elapsedRealtime();
        this.mMotionStatus = BrightnessInfo.getMotionStatus();
        if (this.mMotionStatus == 0 && this.mLastMotionStatus == 1) {
            this.mMotionTs = currentTime;
        }
        if (this.mLastMotionStatus != this.mMotionStatus) {
            this.mLastMotionStatus = this.mMotionStatus;
        }
        if (currentTime - this.mMotionTs < 3000 && this.mMotionStatus == 0) {
            this.mMotionStatus = 1;
        }
    }

    private float clacMotionLux(float originalLux) {
        float motionLux = originalLux;
        if (motionLux < 0.1f) {
            motionLux = 7.0f;
        } else if (motionLux < 5.0f) {
            motionLux = 8.0f;
        } else if (motionLux < 30.0f) {
            motionLux += 3.0f;
        }
        if (originalLux != motionLux) {
            SElog.d("MotionLuxManager", "origin lux = " + originalLux + "; motion lux = " + motionLux);
        }
        return motionLux;
    }
}
