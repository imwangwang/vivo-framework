package com.vivo.multilands.springkit.waterslide.params;

/* loaded from: classes.dex */
public class AnimParams {
    private float mCubicFriction;
    private float mCubicTension;
    private float mEdgeSuctionDuration;
    private float mEdgeSuctionMaxDistance;
    private float mFriction;
    private float mFrictionFactor;
    private float mMaxVelocity;
    private float mMinEscapeVelocity;
    private float mMinVelocity;

    public AnimParams() {
        this.mFriction = Float.MAX_VALUE;
        this.mFrictionFactor = Float.MAX_VALUE;
        this.mMinEscapeVelocity = Float.MAX_VALUE;
        this.mMaxVelocity = Float.MAX_VALUE;
        this.mMinVelocity = Float.MAX_VALUE;
        this.mCubicTension = Float.MAX_VALUE;
        this.mCubicFriction = Float.MAX_VALUE;
        this.mEdgeSuctionMaxDistance = Float.MAX_VALUE;
        this.mEdgeSuctionDuration = Float.MAX_VALUE;
    }

    public AnimParams(float friction, float frictionFactor, float minEscapeVelocity, float maxVelocity, float minVelocity, float cubicTension, float cubicFriction, float edgeSuctionMaxDistance, float edgeSuctionDuration) {
        this.mFriction = friction;
        this.mFrictionFactor = frictionFactor;
        this.mMinEscapeVelocity = minEscapeVelocity;
        this.mMaxVelocity = maxVelocity;
        this.mMinVelocity = minVelocity;
        this.mCubicTension = cubicTension;
        this.mCubicFriction = cubicFriction;
        this.mEdgeSuctionMaxDistance = edgeSuctionMaxDistance;
        this.mEdgeSuctionDuration = edgeSuctionDuration;
    }

    public float getFriction() {
        return this.mFriction;
    }

    public AnimParams setFriction(float friction) {
        this.mFriction = friction;
        return this;
    }

    public float getFrictionFactor() {
        return this.mFrictionFactor;
    }

    public AnimParams setFrictionFactor(float frictionFactor) {
        this.mFrictionFactor = frictionFactor;
        return this;
    }

    public float getMinEscapeVelocity() {
        return this.mMinEscapeVelocity;
    }

    public AnimParams setMinEscapeVelocity(float minEscapeVelocity) {
        this.mMinEscapeVelocity = minEscapeVelocity;
        return this;
    }

    public float getMaxVelocity() {
        return this.mMaxVelocity;
    }

    public AnimParams setMaxVelocity(float maxVelocity) {
        this.mMaxVelocity = maxVelocity;
        return this;
    }

    public float getMinVelocity() {
        return this.mMinVelocity;
    }

    public AnimParams setMinVelocity(float minVelocity) {
        this.mMinVelocity = minVelocity;
        return this;
    }

    public float getCubicTension() {
        return this.mCubicTension;
    }

    public AnimParams setCubicTension(float cubicTension) {
        this.mCubicTension = cubicTension;
        return this;
    }

    public float getCubicFriction() {
        return this.mCubicFriction;
    }

    public AnimParams setCubicFriction(float cubicFriction) {
        this.mCubicFriction = cubicFriction;
        return this;
    }

    public float getEdgeSuctionMaxDistance() {
        return this.mEdgeSuctionMaxDistance;
    }

    public AnimParams setEdgeSuctionMaxDistance(float edgeSuctionMaxDistance) {
        this.mEdgeSuctionMaxDistance = edgeSuctionMaxDistance;
        return this;
    }

    public float getEdgeSuctionDuration() {
        return this.mEdgeSuctionDuration;
    }

    public AnimParams setEdgeSuctionDuration(float edgeSuctionDuration) {
        this.mEdgeSuctionDuration = edgeSuctionDuration;
        return this;
    }
}
