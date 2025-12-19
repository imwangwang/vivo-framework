package com.vivo.multilands.springkit.utils.converter;

import android.util.Log;

/* loaded from: classes.dex */
public class GoogleValueConversion {
    private static final String TAG = "GoogleValueConversion";
    public static double stiffness = 0.0d;

    public static double stiffnessFromAfterEffect(double freq, double decay) {
        double decay2 = decay * 2.2d;
        double stiffness2 = (float) ((decay2 * decay2) + Math.pow(freq * 2.5d * 2.0d * 3.141592653589793d, 2.0d));
        stiffness = stiffness2;
        return stiffness2;
    }

    public static double dampingRatioFromAfterEffect(double decay, double stiffness2) {
        double dampingRatio = (float) ((decay * 2.2d) / Math.sqrt(stiffness2));
        return dampingRatio;
    }

    public static double dampingRatioFromAfterEffect(double decay) {
        if (stiffness == 0.0d) {
            Log.e(TAG, "Please get stiffness first!!");
        }
        double dampingRatio = (float) ((decay * 2.2d) / Math.sqrt(stiffness));
        return dampingRatio;
    }

    public static double dampingRatioFromRebound(double tension, double friction) {
        double dampingRatio = friction / (Math.sqrt(tension) * 2.0d);
        return dampingRatio;
    }

    public static double stiffnessFromRebound(double tension) {
        return tension;
    }
}
