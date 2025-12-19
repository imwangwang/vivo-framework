package com.vivo.multilands.springkit.utils.converter;

import android.util.Log;

/* loaded from: classes.dex */
public class AfterEffectValueConversion {
    private static final String TAG = "AEValueConversion";
    public static double decay = 0.0d;

    public static double decayFromGoogle(double stiffness, double dampingRatio) {
        double decay2 = (Math.sqrt(stiffness) * dampingRatio) / 2.2d;
        decay = decay2;
        return decay2;
    }

    public static double freqFromGoogle(double stiffness, double decay2) {
        if (stiffness <= decay2 * decay2) {
            return 0.0d;
        }
        double freq = Math.sqrt(stiffness - (decay2 * decay2)) / 6.283185307179586d;
        return freq / 2.5d;
    }

    public static double freqFromGoogle(double stiffness) {
        if (decay == 0.0d) {
            Log.e(TAG, "Please get decay first!!");
        }
        if (stiffness <= decay * decay) {
            return 0.0d;
        }
        double freq = Math.sqrt(stiffness - (decay * decay)) / 6.283185307179586d;
        return freq / 2.5d;
    }
}
