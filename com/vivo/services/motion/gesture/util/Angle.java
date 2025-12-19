package com.vivo.services.motion.gesture.util;

/* loaded from: classes.dex */
public class Angle {
    public static final Angle ZERO = new Angle(0.0f, 0.0f, 0.0f);
    private final float pitch;
    private final float roll;
    private final float yaw;

    public Angle(float paramFloat1, float paramFloat2, float paramFloat3) {
        this.yaw = paramFloat1;
        this.pitch = paramFloat2;
        this.roll = paramFloat3;
    }

    public float[] asArray() {
        float[] arrayOfFloat = {this.yaw, this.pitch, this.roll};
        return arrayOfFloat;
    }

    public float getAngleByAxis(RotationAxis paramRotationAxis) {
        switch (paramRotationAxis) {
            case YAW:
                return this.yaw;
            case PITCH:
                return this.pitch;
            case ROLL:
                return this.roll;
            default:
                return 0.0f;
        }
    }

    public float getPitch() {
        return this.pitch;
    }

    public float getRoll() {
        return this.roll;
    }

    public float getYaw() {
        return this.yaw;
    }

    public String toString() {
        return "Angle [yaw: " + this.yaw + ", pitch: " + this.pitch + ", roll: " + this.roll + "]";
    }
}
