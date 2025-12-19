package com.vivo.sensor.brightness.lux;

import java.util.ArrayList;

/* loaded from: classes.dex */
public class KalmanLux {
    private static final String TAG = "KalmanLux";
    private final int ANGLE_HIGH_LUX;
    private final int KALMAN_BUFFER_SIZE;
    private float Kgain;
    private float P;
    private final int Q;
    private final int R;
    private boolean initialized;
    private final Object mEventLock;
    private boolean mKalmanEnabled;
    private ArrayList<Float> mKalmanLuxBuffer;
    private float mLasKalmanLux;
    private boolean mNeedKalmanFilter;
    private boolean mPendingNeedKalmanFilter;

    private static class Singleton {
        private static final KalmanLux INSTANCE = new KalmanLux();

        private Singleton() {
        }
    }

    public static KalmanLux getInstance() {
        return Singleton.INSTANCE;
    }

    private KalmanLux() {
        this.Q = 1;
        this.R = 400;
        this.KALMAN_BUFFER_SIZE = 20;
        this.ANGLE_HIGH_LUX = 50;
        this.mEventLock = new Object();
        this.P = 1.0f;
        this.Kgain = 0.0f;
        this.mLasKalmanLux = -1.0f;
        this.initialized = false;
        this.mKalmanEnabled = false;
        this.mNeedKalmanFilter = false;
        this.mPendingNeedKalmanFilter = false;
        this.mKalmanLuxBuffer = new ArrayList<>(20);
    }

    public float getKalmanLux(float originalLux) {
        synchronized (this.mEventLock) {
            if (!isKalmanPrepared(originalLux)) {
                return originalLux;
            }
            return isKalmanFilterNeeded(originalLux);
        }
    }

    private boolean isKalmanPrepared(float originalLux) {
        if (!this.mKalmanEnabled) {
            return false;
        }
        if (this.mKalmanLuxBuffer.isEmpty()) {
            this.mKalmanLuxBuffer.add(Float.valueOf(originalLux));
            return false;
        }
        if (this.mKalmanLuxBuffer.size() == 20) {
            this.mKalmanLuxBuffer.remove(0);
        }
        this.mKalmanLuxBuffer.add(Float.valueOf(originalLux));
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:65:0x0146  */
    /* JADX WARN: Removed duplicated region for block: B:73:0x0158  */
    /* JADX WARN: Removed duplicated region for block: B:76:0x01d8  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private float isKalmanFilterNeeded(float r29) {
        /*
            Method dump skipped, instructions count: 479
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.sensor.brightness.lux.KalmanLux.isKalmanFilterNeeded(float):float");
    }

    public float filter(ArrayList<Float> buffer) {
        if (buffer == null || buffer.size() == 0) {
            return -10.0f;
        }
        if (!this.initialized) {
            return initialize(buffer);
        }
        this.P += 1.0f;
        this.Kgain = this.P / (this.P + 400.0f);
        this.mLasKalmanLux += this.Kgain * (buffer.get(buffer.size() - 1).floatValue() - this.mLasKalmanLux);
        this.P = (1.0f - this.Kgain) * this.P;
        return this.mLasKalmanLux;
    }

    private float initialize(ArrayList<Float> buffer) {
        if (buffer == null || buffer.size() == 0) {
            return -10.0f;
        }
        this.initialized = true;
        this.P = 1.0f;
        this.Kgain = 1.0f;
        this.mLasKalmanLux = buffer.get(0).floatValue();
        if (buffer.size() == 1) {
            return (int) this.mLasKalmanLux;
        }
        for (int index = 1; index < buffer.size(); index++) {
            this.P += 1.0f;
            this.Kgain = this.P / (this.P + 400.0f);
            this.mLasKalmanLux += this.Kgain * (buffer.get(index).floatValue() - this.mLasKalmanLux);
            this.P = (1.0f - this.Kgain) * this.P;
        }
        return this.mLasKalmanLux;
    }

    public void enableKalman(boolean enabled) {
        synchronized (this.mEventLock) {
        }
    }
}
