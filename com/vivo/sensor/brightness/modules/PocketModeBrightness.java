package com.vivo.sensor.brightness.modules;

import android.app.KeyguardManager;
import android.os.SystemClock;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class PocketModeBrightness {
    private static final int DELAY_400_MS = 400;
    private static final int DELAY_ONE_SECOND = 1000;
    private static final int STATE_OFF = 1;
    private static final int STATE_ON = 2;
    private static final int STATE_UNKNOWN = 0;
    private static final String TAG = "PocketModeBrightness";
    private static PocketModeBrightness sPocketModeBrightness = null;
    private KeyguardManager mKeyGuardManager;
    private int mScreenState = 0;
    private float mFirstBrightness = -1.0f;
    private long mFirstBrightnessTs = -1;
    private long mScreenOnTs = -1;
    private long mFirstTimeOpeningAutoModeTs = -1;

    public static PocketModeBrightness getInstance() {
        if (sPocketModeBrightness == null) {
            synchronized (PocketModeBrightness.class) {
                if (sPocketModeBrightness == null) {
                    sPocketModeBrightness = new PocketModeBrightness();
                }
            }
        }
        return sPocketModeBrightness;
    }

    private PocketModeBrightness() {
        this.mKeyGuardManager = null;
        this.mKeyGuardManager = (KeyguardManager) AutomaticBrightnessController.getContext().getSystemService("keyguard");
    }

    public void screenStateChanged(int state) {
        this.mScreenState = state;
        if (this.mScreenState == 2) {
            this.mScreenOnTs = SystemClock.elapsedRealtime();
            this.mFirstBrightnessTs = -1L;
            this.mFirstTimeOpeningAutoModeTs = -1L;
            return;
        }
        this.mScreenOnTs = -1L;
    }

    public boolean handleScreenOnQuickSetBrightness(float brightness, boolean isOpeningAutoMode) {
        boolean isKeyguardLocked = this.mKeyGuardManager.isKeyguardLocked();
        long currentTs = SystemClock.elapsedRealtime();
        if (this.mFirstBrightnessTs == -1 && currentTs - this.mScreenOnTs > 0 && currentTs - this.mScreenOnTs < 400 && currentTs > 0 && this.mScreenOnTs > 0 && this.mScreenState == 2) {
            this.mFirstBrightnessTs = SystemClock.elapsedRealtime();
            this.mFirstBrightness = brightness;
            SElog.d(TAG, "update brightness = " + brightness + ", FirstBrightnessTs = " + this.mFirstBrightnessTs);
            return false;
        }
        if (this.mFirstTimeOpeningAutoModeTs == -1 && isOpeningAutoMode) {
            this.mFirstTimeOpeningAutoModeTs = SystemClock.elapsedRealtime();
        }
        if ((currentTs - this.mFirstBrightnessTs >= 1000 || !allowChangeRateBrightness(this.mFirstBrightness, brightness)) && (!isKeyguardLocked || this.mFirstTimeOpeningAutoModeTs != -1)) {
            return false;
        }
        SElog.d(TAG, "handleScreenOnQuickSetBrightness = true, [lastbr = " + this.mFirstBrightness + ", lastnit = " + BrightnessImpl.lcm2nit(BrightnessImpl.algo2Lcm(this.mFirstBrightness)) + "], [br = " + brightness + ", nit = " + BrightnessImpl.lcm2nit(BrightnessImpl.algo2Lcm(brightness)) + "], isKeyguardLocked = " + isKeyguardLocked + ", isOpeningAutoMode = " + isOpeningAutoMode);
        return true;
    }

    private boolean allowChangeRateBrightness(float lastBrightness, float brightness) {
        double lastNit = BrightnessImpl.lcm2nit(BrightnessImpl.algo2Lcm(lastBrightness));
        double currentNit = BrightnessImpl.lcm2nit(BrightnessImpl.algo2Lcm(brightness));
        return currentNit - lastNit > 40.0d;
    }
}
