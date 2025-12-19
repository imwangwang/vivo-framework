package com.vivo.multilands.springkit.rebound.duration;

import android.util.Log;

/* loaded from: classes.dex */
public class FlingEstimateUtils {
    private static final String TAG = "FlingEstimateUtils";
    private float mEstimateDuration;
    private float mEstimateValue;
    private float mSignum;
    private static int sRestThresholdVelocity = 25;
    private static int sRestDisplacementThreshold = 5;
    private float mVelocityThreshold = Float.MIN_VALUE;
    private float mStartVelocity = Float.MIN_VALUE;
    private float mStartValue = 0.0f;
    private float mFriction = 2.2f;

    public void setParams(float startVelocity) {
        setParams(0.0f, startVelocity, sRestThresholdVelocity, this.mFriction);
    }

    public void setParams(float startVelocity, float friction) {
        setParams(0.0f, startVelocity, sRestThresholdVelocity, friction);
    }

    public void setParams(float start, float startVelocity, float velocityThreshold, float friction) {
        this.mVelocityThreshold = velocityThreshold;
        this.mStartVelocity = Math.abs(startVelocity);
        this.mFriction = friction;
        this.mSignum = Math.signum(startVelocity);
        this.mStartValue = start;
    }

    public float getEstimatedDuration() {
        if (this.mStartVelocity == 0.0f) {
            Log.e(TAG, "StartVelocity shouldn't be 0");
            return 0.0f;
        }
        if (this.mFriction == 0.0f) {
            Log.e(TAG, "Friction shouldn't be 0");
            return 0.0f;
        }
        this.mEstimateDuration = (float) (Math.log(this.mVelocityThreshold / this.mStartVelocity) / this.mFriction);
        this.mEstimateDuration = Math.abs(this.mEstimateDuration);
        return this.mEstimateDuration * 1000.0f;
    }

    public float getEstimatedValue() {
        if (this.mStartVelocity == 0.0f) {
            Log.e(TAG, "StartVelocity shouldn't be 0");
            return 0.0f;
        }
        if (this.mFriction == 0.0f) {
            Log.e(TAG, "Friction shouldn't be 0");
            return 0.0f;
        }
        this.mEstimateValue = getX(this.mEstimateDuration);
        return this.mEstimateValue;
    }

    public float getX(float t) {
        return this.mSignum * ((float) ((this.mStartVelocity / (-this.mFriction)) * (Math.exp((-this.mFriction) * t) - 1.0d)));
    }

    public float getX(float t, float friction) {
        return this.mSignum * ((float) ((this.mStartVelocity / (-friction)) * (Math.exp((-friction) * t) - 1.0d)));
    }

    private float getMaxFriction() {
        return 3.2f;
    }

    public float getLinearFrictionEstimatedDuration() {
        if (this.mStartVelocity == 0.0f) {
            Log.e(TAG, "StartVelocity shouldn't be 0");
            return 0.0f;
        }
        if (this.mFriction == 0.0f) {
            Log.e(TAG, "Friction shouldn't be 0");
            return 0.0f;
        }
        float maxFriction = getMaxFriction();
        if (this.mStartVelocity < 2000.0d && maxFriction > this.mFriction) {
            this.mEstimateDuration = (float) (Math.log(this.mVelocityThreshold / this.mStartVelocity) / maxFriction);
            this.mEstimateDuration = Math.abs(this.mEstimateDuration);
        } else {
            this.mEstimateDuration = (float) (Math.log(this.mVelocityThreshold / this.mStartVelocity) / this.mFriction);
            this.mEstimateDuration = Math.abs(this.mEstimateDuration);
            this.mEstimateDuration = (this.mEstimateDuration - getOldDecelerationDuration()) + getNewDecelerationDuration();
        }
        return this.mEstimateDuration * 1000.0f;
    }

    private float getOldDecelerationDuration() {
        float originalDuration = (float) (Math.log(this.mVelocityThreshold / 2000.0d) / this.mFriction);
        return Math.abs(originalDuration);
    }

    private float getNewDecelerationDuration() {
        return 1.157f;
    }

    public float getLinearFrictionEstimatedValue() {
        if (this.mStartVelocity == 0.0f) {
            Log.e(TAG, "StartVelocity shouldn't be 0");
            return 0.0f;
        }
        if (this.mFriction == 0.0f) {
            Log.e(TAG, "Friction shouldn't be 0");
            return 0.0f;
        }
        float maxFriction = getMaxFriction();
        if (this.mStartVelocity < 2000.0d && maxFriction > this.mFriction) {
            this.mEstimateValue = getX(getEstimatedDuration(), maxFriction);
        } else {
            this.mEstimateValue = getX(getEstimatedDuration());
            this.mEstimateValue = (this.mEstimateValue - getOldDecelerationValue()) + getNewDecelerationValue();
        }
        return this.mEstimateValue;
    }

    private float getOldDecelerationValue() {
        float originalValue = this.mSignum * ((float) ((2000.0d / (-this.mFriction)) * (Math.exp((-this.mFriction) * getOldDecelerationDuration()) - 1.0d)));
        return originalValue;
    }

    private float getNewDecelerationValue() {
        return this.mSignum * 557.0f;
    }
}
