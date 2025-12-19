package com.vivo.multilands.springkit.utils.converter;

/* loaded from: classes.dex */
public class ReboundValueConversion {
    public static double frictionFromDampingRatio(double dampingRatio, double stiffness) {
        double friction = Math.sqrt(stiffness) * 2.0d * dampingRatio;
        return friction;
    }

    public static double tensionFromStiffness(double stiffness) {
        return stiffness;
    }
}
