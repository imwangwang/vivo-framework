package com.vivo.multilands.springkit.waterslide;

import android.util.Log;
import com.vivo.multilands.springkit.utils.VivoUtils;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class WaterSlideUtils {
    private static final float DEFAULT_FRICTION = -4.2f;
    private static final float DEFAULT_THRESHOLD = 46.875f;
    private static final String TAG = "WaterSlideUtils";
    protected static final float test_calculate_friction = VivoUtils.getPropertyFloat("persist.debug.test_calculate_friction", 1.93f);
    protected static final float test_calculate_frictionfactor = VivoUtils.getPropertyFloat("persist.debug.test_calculate_frictionfactor", 11.1f);
    protected static final float test_calculate_frictionfactor_factor = VivoUtils.getPropertyFloat("persist.debug.test_calculate_frictionfactor_factor", 0.1f);
    protected static final float test_calculate_Y_factor = VivoUtils.getPropertyFloat("persist.debug.test_calculate_Y_factor", 1.0f);
    protected static final float test_calculate_X_factor = VivoUtils.getPropertyFloat("persist.debug.test_calculate_X_factor", 1.0f);

    public static float calculateFriction(int width, int height) {
        Log.d(TAG, "friction=" + test_calculate_friction);
        return (((width * height) - 1339200) * (-9.23403E-7f)) + test_calculate_friction;
    }

    public static float calculateFrictionFactor(int width, int height) {
        Log.d(TAG, "frictionfactor=" + test_calculate_frictionfactor + " , frictionfactor_factor=" + test_calculate_frictionfactor_factor);
        return ((((width * height) - 1339200) * 3.633061E-6f) + test_calculate_frictionfactor) * test_calculate_frictionfactor_factor;
    }

    public static float calculateMinEscapeVelocity(int width, int height) {
        return (((width * height) - 1339200) * 2.270663E-5f) + 50.0f;
    }

    public static float calculateMaxVelocity(int width, int height) {
        return (((width * height) - 1339200) * (-7.5688766E-4f)) + 7800.0f;
    }

    public static float calculateMinVelocity(int width, int height) {
        return (((width * height) - 1339200) * 1.51377535E-5f) + 50.0f;
    }

    public static <T> void removeEntry(ArrayList<T> list, T entry) {
        int id = list.indexOf(entry);
        if (id >= 0) {
            list.set(id, null);
        }
    }

    public static <T> void removeNullEntries(ArrayList<T> list) {
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i) == null) {
                list.remove(i);
            }
        }
    }

    public static float clampMag(float value, float absMin, float absMax) {
        float absValue = Math.abs(value);
        if (absValue < absMin) {
            return 0.0f;
        }
        if (absValue > absMax) {
            return value > 0.0f ? absMax : -absMax;
        }
        return value;
    }

    public static float calculateFlingEndValue(float value, float velocity, long deltaT, float friction) {
        float friction2 = friction * DEFAULT_FRICTION;
        while (Math.abs(velocity) >= DEFAULT_THRESHOLD) {
            float lastVelocity = velocity;
            velocity = (float) (lastVelocity * Math.exp((deltaT / 1000.0f) * friction2));
            value = (float) ((value - (lastVelocity / friction2)) + ((lastVelocity / friction2) * Math.exp((deltaT * friction2) / 1000.0f)));
        }
        return value;
    }
}
