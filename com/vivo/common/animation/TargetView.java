package com.vivo.common.animation;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.graphics.Rect;
import android.view.View;
import android.view.animation.PathInterpolator;

/* loaded from: classes.dex */
public class TargetView implements Comparable<TargetView> {
    private final View target;
    private final Rect outerRect = new Rect();
    private final Rect hotSpot = new Rect();
    private final float scaleCoefficient = 1.08f;
    private final float alphaCoefficient = 0.3f;
    private final float moveCoefficientX = 0.05f;
    private final float moveCoefficientY = 0.05f;
    private final PathInterpolator mInterpolator = new PathInterpolator(0.25f, 0.45f, 0.3f, 1.0f);

    public TargetView(View target) {
        this.target = target;
    }

    public void setOuterRect(int left, int top, int right, int bottom) {
        this.outerRect.set(left, top, right, bottom);
    }

    public Rect getOuterRect() {
        return this.outerRect;
    }

    public View getTargetView() {
        return this.target;
    }

    public Rect getHotSpot() {
        return this.hotSpot;
    }

    public void setHotSpot(int left, int top, int right, int bottom) {
        this.hotSpot.set(left, top, right, bottom);
    }

    public void enter() {
        ObjectAnimator scale = ObjectAnimator.ofFloat(this, "scale", 1.0f, 1.08f);
        scale.setDuration(217L);
        scale.setInterpolator(this.mInterpolator);
        scale.start();
    }

    public void exit() {
        AnimatorSet set = new AnimatorSet();
        ObjectAnimator scale = ObjectAnimator.ofFloat(this, "scale", 1.08f, 1.0f);
        ObjectAnimator translationX = ObjectAnimator.ofFloat(this, "translationX", this.target.getTranslationX(), 0.0f);
        ObjectAnimator translationY = ObjectAnimator.ofFloat(this, "translationY", this.target.getTranslationY(), 0.0f);
        set.playTogether(scale, translationX, translationY);
        set.setDuration(217L);
        set.setInterpolator(this.mInterpolator);
        set.start();
    }

    public void move(int deltaX, int deltaY) {
        this.target.setTranslationX(this.target.getTranslationX() + (deltaX * 0.05f));
        this.target.setTranslationY(this.target.getTranslationY() + (deltaY * 0.05f));
    }

    public void actionDown() {
        AnimatorSet set = new AnimatorSet();
        ObjectAnimator scale = ObjectAnimator.ofFloat(this, "scale", 1.08f, 1.0f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(this, "alpha", 1.0f, 0.3f);
        set.playTogether(scale, alpha);
        set.setDuration(217L);
        set.setInterpolator(this.mInterpolator);
        set.start();
    }

    public void actionUp() {
        AnimatorSet set = new AnimatorSet();
        ObjectAnimator scale = ObjectAnimator.ofFloat(this, "scale", 1.0f, 1.08f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(this, "alpha", 0.3f, 1.0f);
        set.playTogether(scale, alpha);
        set.setDuration(217L);
        set.setInterpolator(this.mInterpolator);
        set.start();
    }

    public void setScale(float value) {
        this.target.setScaleX(value);
        this.target.setScaleY(value);
    }

    public void setAlpha(float value) {
        this.target.setAlpha(value);
    }

    public void setTranslationX(float value) {
        this.target.setTranslationX(value);
    }

    public void setTranslationY(float value) {
        this.target.setTranslationY(value);
    }

    @Override // java.lang.Comparable
    public int compareTo(TargetView o) {
        int result = this.hotSpot.left - o.getHotSpot().left;
        if (result == 0) {
            return this.hotSpot.right - o.getHotSpot().right;
        }
        return result;
    }
}
