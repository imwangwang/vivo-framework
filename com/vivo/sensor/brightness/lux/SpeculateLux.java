package com.vivo.sensor.brightness.lux;

import android.hardware.SensorEvent;

/* loaded from: classes.dex */
public class SpeculateLux {
    public float getSpeculatedLux(float[] lightEvent, float originalLux) {
        return originalLux;
    }

    public void setSpeculateLuxEnable(boolean enabled) {
    }

    public boolean useThisLux(SensorEvent event) {
        return true;
    }

    public void resetNewPolicyLux() {
    }
}
