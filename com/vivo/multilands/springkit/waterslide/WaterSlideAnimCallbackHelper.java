package com.vivo.multilands.springkit.waterslide;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import com.vivo.multilands.springkit.google.DynamicAnimation;
import com.vivo.multilands.springkit.google.FlingAnimation;
import com.vivo.multilands.springkit.scorller.ReboundOverScroller;
import com.vivo.multilands.springkit.scorller.ScrollerListener;
import com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimCancelListener;
import com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimEndListener;
import com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimUpdateListener;
import com.vivo.multilands.springkit.waterslide.params.AnimParams;
import com.vivo.multilands.springkit.waterslide.params.Constants;
import com.vivo.multilands.springkit.wrapper.FloatValueHolder;

/* loaded from: classes.dex */
public class WaterSlideAnimCallbackHelper extends WaterSlideAnimBase<WaterSlideAnimCallbackHelper> {
    private static final String TAG = "WaterSlideAnimCallbackHelper";
    private float mFriction;
    private float mFrictionFactor;

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase addCancelListener(OnWaterSlideAnimCancelListener onWaterSlideAnimCancelListener) {
        return super.addCancelListener(onWaterSlideAnimCancelListener);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase addEndListener(OnWaterSlideAnimEndListener onWaterSlideAnimEndListener) {
        return super.addEndListener(onWaterSlideAnimEndListener);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase addUpdateListener(OnWaterSlideAnimUpdateListener onWaterSlideAnimUpdateListener) {
        return super.addUpdateListener(onWaterSlideAnimUpdateListener);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ boolean getEdgeDragResistanceStatus() {
        return super.getEdgeDragResistanceStatus();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ boolean getEdgeDragSuctionStatus() {
        return super.getEdgeDragSuctionStatus();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ int getEdgeSize() {
        return super.getEdgeSize();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ int getEdgeSizePx() {
        return super.getEdgeSizePx();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase registerEdgeDragResistance() {
        return super.registerEdgeDragResistance();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase registerEdgeDragSuction() {
        return super.registerEdgeDragSuction();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    @Deprecated
    public /* bridge */ /* synthetic */ WaterSlideAnimBase registerNavigationContentObserver() {
        return super.registerNavigationContentObserver();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase removeCancelListener(OnWaterSlideAnimCancelListener onWaterSlideAnimCancelListener) {
        return super.removeCancelListener(onWaterSlideAnimCancelListener);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase removeEndListener(OnWaterSlideAnimEndListener onWaterSlideAnimEndListener) {
        return super.removeEndListener(onWaterSlideAnimEndListener);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase removeUpdateListener(OnWaterSlideAnimUpdateListener onWaterSlideAnimUpdateListener) {
        return super.removeUpdateListener(onWaterSlideAnimUpdateListener);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase setEdgeSize(int i) {
        return super.setEdgeSize(i);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase setScreenSize(float f, float f2, float f3, float f4) {
        return super.setScreenSize(f, f2, f3, f4);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase setWindowSize(int i, int i2) {
        return super.setWindowSize(i, i2);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ void touchListenerActionDown(float f, float f2) {
        super.touchListenerActionDown(f, f2);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ void touchListenerActionMove() {
        super.touchListenerActionMove();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ void touchListenerActionUp() {
        super.touchListenerActionUp();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ void touchListenerInitiator(MotionEvent motionEvent, boolean z) {
        super.touchListenerInitiator(motionEvent, z);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    @Deprecated
    public /* bridge */ /* synthetic */ WaterSlideAnimBase unRegisterNavigationContentObserver() {
        return super.unRegisterNavigationContentObserver();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase unregisterEdgeDragResistance() {
        return super.unregisterEdgeDragResistance();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ WaterSlideAnimBase unregisterEdgeDragSuction() {
        return super.unregisterEdgeDragSuction();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public /* bridge */ /* synthetic */ boolean updateViewLayout(View view, WindowManager.LayoutParams layoutParams) {
        return super.updateViewLayout(view, layoutParams);
    }

    @Deprecated
    public WaterSlideAnimCallbackHelper(Context context, int windowW, int windowH) {
        this(context, null, windowW, windowH);
    }

    @Deprecated
    public WaterSlideAnimCallbackHelper(Context context, WindowManager manager, int windowW, int windowH) {
        super(context, manager, windowW, windowH);
        initAnimation();
    }

    public WaterSlideAnimCallbackHelper(Context context, View rootView, WindowManager manager, int windowW, int windowH) {
        super(context, rootView, manager, windowW, windowH);
        initAnimation();
    }

    public WaterSlideAnimCallbackHelper customParams(String module) {
        char c;
        switch (module.hashCode()) {
            case 903293883:
                if (module.equals(Constants.PEN_WRITE)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                this.mFrictionFactor = 0.62f;
                if (this.mReboundX != null) {
                    this.mReboundX.initCubicConfig(Constants.CUBIC_TENSION, 26.0d);
                }
                if (this.mReboundY != null) {
                    this.mReboundY.initCubicConfig(Constants.CUBIC_TENSION, 26.0d);
                }
            default:
                return this;
        }
    }

    public WaterSlideAnimCallbackHelper customParams(AnimParams params) {
        if (Float.compare(params.getFriction(), Float.MAX_VALUE) != 0) {
            if (params.getFriction() <= 0.0f) {
                this.mFriction = 0.1f;
            } else {
                this.mFriction = params.getFriction();
            }
        }
        if (Float.compare(params.getFrictionFactor(), Float.MAX_VALUE) != 0) {
            this.mFrictionFactor = params.getFrictionFactor() * 0.1f;
        }
        if (Float.compare(params.getMinEscapeVelocity(), Float.MAX_VALUE) != 0) {
            this.mMinEscapeVelocity = params.getMinEscapeVelocity();
        }
        if (Float.compare(params.getMaxVelocity(), Float.MAX_VALUE) != 0) {
            this.mMaxVelocity = params.getMaxVelocity();
        }
        if (Float.compare(params.getMinVelocity(), Float.MAX_VALUE) != 0) {
            this.mMinVelocity = params.getMinVelocity();
        }
        if (Float.compare(params.getCubicTension(), Float.MAX_VALUE) != 0 && Float.compare(params.getCubicFriction(), Float.MAX_VALUE) != 0) {
            if (this.mReboundX != null) {
                this.mReboundX.initCubicConfig(params.getCubicTension(), params.getCubicFriction());
            }
            if (this.mReboundY != null) {
                this.mReboundY.initCubicConfig(params.getCubicTension(), params.getCubicFriction());
            }
        }
        if (Float.compare(params.getEdgeSuctionMaxDistance(), Float.MAX_VALUE) != 0) {
            this.mSuctionMaxDist = params.getEdgeSuctionMaxDistance() * this.mDensity;
        }
        if (Float.compare(params.getEdgeSuctionDuration(), Float.MAX_VALUE) != 0 && this.mEdgeSuctionAnimator != null) {
            this.mEdgeSuctionAnimator.setDuration((long) params.getEdgeSuctionDuration());
        }
        return this;
    }

    public float getFrictionX() {
        return this.mFlingX == null ? this.mFriction : this.mFlingX.getFriction();
    }

    public float getFrictionY() {
        return this.mFlingY == null ? this.mFriction : this.mFlingY.getFriction();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    public WaterSlideAnimCallbackHelper cancel() {
        this.canEndCallback = false;
        if (this.mFlingX != null && this.mFlingX.isRunning()) {
            this.mFlingX.cancel();
        }
        if (this.mFlingY != null && this.mFlingY.isRunning()) {
            this.mFlingY.cancel();
        }
        if (this.mReboundX != null && !this.mReboundX.isFinished()) {
            this.mReboundX.cancel();
        }
        if (this.mReboundY != null && !this.mReboundY.isFinished()) {
            this.mReboundY.cancel();
        }
        if (this.mAnimatorX != null && this.mAnimatorX.isRunning()) {
            this.mAnimatorX.cancel();
        }
        if (this.mAnimatorY != null && this.mAnimatorY.isRunning()) {
            this.mAnimatorY.cancel();
        }
        if (this.mEdgeSuctionAnimator != null && this.mEdgeSuctionAnimator.isRunning()) {
            this.mEdgeSuctionAnimator.cancel();
        }
        if (this.mVelocityTracker != null) {
            this.mVelocityTracker.recycle();
            this.mVelocityTracker.clear();
            this.mVelocityTracker = null;
        }
        this.isTouchEdgeX = false;
        this.isTouchEdgeY = false;
        if (this.mIsEnabledEdgeSuction) {
            this.isStartWithEdge = false;
            this.mMoveEdge = -1;
        }
        this.canEndCallback = true;
        Log.d(TAG, "anim cancel!");
        return (WaterSlideAnimCallbackHelper) super.cancel();
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    void fling() {
        this.mValueHolderX.setValue(this.x);
        this.mFlingX = new FlingAnimation(this.mValueHolderX);
        this.mFlingX.setFriction(this.mFriction * WaterSlideUtils.test_calculate_X_factor).setStartVelocity(this.mXVelocity).addUpdateListener(new DynamicAnimation.OnAnimationUpdateListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper$$ExternalSyntheticLambda2
            @Override // com.vivo.multilands.springkit.google.DynamicAnimation.OnAnimationUpdateListener
            public final void onAnimationUpdate(DynamicAnimation dynamicAnimation, float f, float f2) {
                this.f$0.m788x92dd8c8b(dynamicAnimation, f, f2);
            }
        }).addEndListener(new DynamicAnimation.OnAnimationEndListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper$$ExternalSyntheticLambda3
            @Override // com.vivo.multilands.springkit.google.DynamicAnimation.OnAnimationEndListener
            public final void onAnimationEnd(DynamicAnimation dynamicAnimation, boolean z, float f, float f2) {
                this.f$0.m789x76093fcc(dynamicAnimation, z, f, f2);
            }
        });
        this.mValueHolderY.setValue(this.y);
        this.mFlingY = new FlingAnimation(this.mValueHolderY);
        Log.d(TAG, "test_calculate_Y_factor=" + WaterSlideUtils.test_calculate_Y_factor);
        this.mFlingY.setFriction(this.mFriction * WaterSlideUtils.test_calculate_Y_factor).setStartVelocity(this.mYVelocity).addUpdateListener(new DynamicAnimation.OnAnimationUpdateListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper$$ExternalSyntheticLambda4
            @Override // com.vivo.multilands.springkit.google.DynamicAnimation.OnAnimationUpdateListener
            public final void onAnimationUpdate(DynamicAnimation dynamicAnimation, float f, float f2) {
                this.f$0.m790x5934f30d(dynamicAnimation, f, f2);
            }
        }).addEndListener(new DynamicAnimation.OnAnimationEndListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper$$ExternalSyntheticLambda5
            @Override // com.vivo.multilands.springkit.google.DynamicAnimation.OnAnimationEndListener
            public final void onAnimationEnd(DynamicAnimation dynamicAnimation, boolean z, float f, float f2) {
                this.f$0.m791x3c60a64e(dynamicAnimation, z, f, f2);
            }
        });
        this.mFlingX.start();
        this.mFlingY.start();
    }

    /* renamed from: lambda$fling$0$com-vivo-multilands-springkit-waterslide-WaterSlideAnimCallbackHelper, reason: not valid java name */
    /* synthetic */ void m788x92dd8c8b(DynamicAnimation animation, float value, float velocity) {
        this.x = (int) (value + 0.5f);
        animUpdateListenerInternal(this.x, this.y, 1);
        if (this.x > ((int) ((this.mEdgeRight - this.mWindowW) + 0.5f))) {
            animation.cancel();
            if (this.mFlingY != null && this.mFlingY.isRunning()) {
                this.mFlingY.setFriction(this.mFriction * this.mFrictionFactor);
            }
            this.mReboundX.springBackWaterToEndX(this.x, (int) (((this.mEdgeRight - this.mWindowW) - this.mEdgeSize) + 0.5f), (int) velocity);
            this.mReboundX.start(this.mScrollerListenerX);
            return;
        }
        if (value < ((int) (this.mEdgeLeft + 0.5f))) {
            animation.cancel();
            if (this.mFlingY != null && this.mFlingY.isRunning()) {
                this.mFlingY.setFriction(this.mFriction * this.mFrictionFactor);
            }
            this.mReboundX.springBackWaterToEndX(this.x, (int) (this.mEdgeLeft + this.mEdgeSize + 0.5f), (int) velocity);
            this.mReboundX.start(this.mScrollerListenerX);
        }
    }

    /* renamed from: lambda$fling$1$com-vivo-multilands-springkit-waterslide-WaterSlideAnimCallbackHelper, reason: not valid java name */
    /* synthetic */ void m789x76093fcc(DynamicAnimation animation, boolean canceled, float value, float velocity) {
        if (!canceled && isAnimFinished() && this.canEndCallback) {
            animEndListenerInternal(false);
        }
    }

    /* renamed from: lambda$fling$2$com-vivo-multilands-springkit-waterslide-WaterSlideAnimCallbackHelper, reason: not valid java name */
    /* synthetic */ void m790x5934f30d(DynamicAnimation animation, float value, float velocity) {
        this.y = (int) (value + 0.5f);
        animUpdateListenerInternal(this.x, this.y, 1);
        if (this.y <= ((int) ((this.mEdgeBottom - this.mWindowH) + 0.5f))) {
            if (this.y < ((int) (this.mEdgeTop + 0.5f))) {
                animation.cancel();
                if (this.mFlingX != null && this.mFlingX.isRunning()) {
                    this.mFlingX.setFriction(this.mFriction * this.mFrictionFactor);
                }
                this.mReboundY.springBackWaterToEndY(this.y, (int) (this.mEdgeTop + this.mEdgeSize + 0.5f), (int) velocity);
                this.mReboundY.start(this.mScrollerListenerY);
                return;
            }
            return;
        }
        animation.cancel();
        if (this.mFlingX != null && this.mFlingX.isRunning()) {
            this.mFlingX.setFriction(this.mFriction * this.mFrictionFactor);
        }
        this.mReboundY.springBackWaterToEndY(this.y, (int) (((this.mEdgeBottom - this.mWindowH) - this.mEdgeSize) + 0.5f), (int) velocity);
        this.mReboundY.start(this.mScrollerListenerY);
    }

    /* renamed from: lambda$fling$3$com-vivo-multilands-springkit-waterslide-WaterSlideAnimCallbackHelper, reason: not valid java name */
    /* synthetic */ void m791x3c60a64e(DynamicAnimation animation, boolean canceled, float value, float velocity) {
        if (!canceled && isAnimFinished() && this.canEndCallback) {
            animEndListenerInternal(false);
        }
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    void rollBackInScreen() {
        int flag = 0;
        if (this.x > ((int) ((this.mEdgeRight - this.mWindowW) + 0.5f))) {
            Log.d(TAG, "rollBackInScreen: RIGHT");
            this.mReboundX.springBackWaterToEndX(this.x, (int) (((this.mEdgeRight - this.mWindowW) - this.mEdgeSize) + 0.5f), 0);
            this.mReboundX.start(this.mScrollerListenerX);
        } else if (this.x < ((int) (this.mEdgeLeft + 0.5f))) {
            Log.d(TAG, "rollBackInScreen: LEFT");
            this.mReboundX.springBackWaterToEndX(this.x, (int) (this.mEdgeLeft + this.mEdgeSize + 0.5f), 0);
            this.mReboundX.start(this.mScrollerListenerX);
        } else {
            flag = 0 | 1;
        }
        if (this.y > ((int) ((this.mEdgeBottom - this.mWindowH) + 0.5f))) {
            Log.d(TAG, "rollBackInScreen: BOTTOM");
            this.mReboundY.springBackWaterToEndY(this.y, (int) (((this.mEdgeBottom - this.mWindowH) - this.mEdgeSize) + 0.5f), 0);
            this.mReboundY.start(this.mScrollerListenerY);
        } else if (this.y < ((int) (this.mEdgeTop + 0.5f))) {
            Log.d(TAG, "rollBackInScreen: TOP");
            this.mReboundY.springBackWaterToEndY(this.y, (int) (this.mEdgeTop + this.mEdgeSize + 0.5f), 0);
            this.mReboundY.start(this.mScrollerListenerY);
        } else {
            flag |= 2;
        }
        if (flag == 3) {
            Log.d(TAG, "end, without rollback anim");
            animEndListenerInternal(false);
        }
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    void initParams() {
        this.mFriction = WaterSlideUtils.calculateFriction(this.mWindowW, this.mWindowH);
        if (this.mFriction <= 0.0f) {
            this.mFriction = 0.1f;
        }
        this.mFrictionFactor = WaterSlideUtils.calculateFrictionFactor(this.mWindowW, this.mWindowH);
        if (this.mFrictionFactor <= 0.0f) {
            this.mFrictionFactor = 0.1f;
        }
        this.mMinEscapeVelocity = WaterSlideUtils.calculateMinEscapeVelocity(this.mWindowW, this.mWindowH);
        this.mMaxVelocity = WaterSlideUtils.calculateMaxVelocity(this.mWindowW, this.mWindowH);
        this.mMinVelocity = WaterSlideUtils.calculateMinVelocity(this.mWindowW, this.mWindowH);
        Log.d(TAG, "params >>> mFriction: " + this.mFriction + ", mFrictionFactor: " + this.mFrictionFactor + ", mMinEscapeVelocity: " + this.mMinEscapeVelocity + ", mMaxVelocity: " + this.mMaxVelocity + ", mMinVelocity: " + this.mMinVelocity);
    }

    private void initAnimation() {
        this.mValueHolderX = new FloatValueHolder();
        this.mValueHolderY = new FloatValueHolder();
        this.mReboundX = new ReboundOverScroller(this.mContext);
        this.mReboundX.setFriction(this.mFriction * WaterSlideUtils.test_calculate_X_factor);
        this.mScrollerListenerX = new ScrollerListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper.1
            @Override // com.vivo.multilands.springkit.scorller.ScrollerListener
            public void update() {
                WaterSlideAnimCallbackHelper.this.x = WaterSlideAnimCallbackHelper.this.mReboundX.getCurrX();
                WaterSlideAnimCallbackHelper.this.animUpdateListenerInternal(WaterSlideAnimCallbackHelper.this.x, WaterSlideAnimCallbackHelper.this.y, 1);
            }

            @Override // com.vivo.multilands.springkit.scorller.ScrollerListener
            public void stop() {
                if (WaterSlideAnimCallbackHelper.this.mFlingY != null && WaterSlideAnimCallbackHelper.this.mFlingY.isRunning()) {
                    WaterSlideAnimCallbackHelper.this.mFlingY.cancel();
                }
                if (WaterSlideAnimCallbackHelper.this.isAnimFinished() && WaterSlideAnimCallbackHelper.this.canEndCallback) {
                    WaterSlideAnimCallbackHelper.this.animEndListenerInternal(false);
                }
            }
        };
        this.mReboundY = new ReboundOverScroller(this.mContext);
        this.mReboundY.setRestDisplacementThreshold(1);
        this.mReboundY.setFriction(this.mFriction * WaterSlideUtils.test_calculate_Y_factor);
        this.mScrollerListenerY = new ScrollerListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper.2
            @Override // com.vivo.multilands.springkit.scorller.ScrollerListener
            public void update() {
                WaterSlideAnimCallbackHelper.this.y = WaterSlideAnimCallbackHelper.this.mReboundY.getCurrY();
                WaterSlideAnimCallbackHelper.this.animUpdateListenerInternal(WaterSlideAnimCallbackHelper.this.x, WaterSlideAnimCallbackHelper.this.y, 1);
            }

            @Override // com.vivo.multilands.springkit.scorller.ScrollerListener
            public void stop() {
                if (WaterSlideAnimCallbackHelper.this.mFlingX != null && WaterSlideAnimCallbackHelper.this.mFlingX.isRunning()) {
                    WaterSlideAnimCallbackHelper.this.mFlingX.cancel();
                }
                if (WaterSlideAnimCallbackHelper.this.isAnimFinished() && WaterSlideAnimCallbackHelper.this.canEndCallback) {
                    WaterSlideAnimCallbackHelper.this.animEndListenerInternal(false);
                }
            }
        };
        this.mAnimatorX = new ValueAnimator();
        this.mAnimatorX.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper$$ExternalSyntheticLambda0
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.m792x29900987(valueAnimator);
            }
        });
        this.mAnimatorX.addListener(new Animator.AnimatorListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper.3
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                if (WaterSlideAnimCallbackHelper.this.isAnimFinished() && WaterSlideAnimCallbackHelper.this.canEndCallback) {
                    WaterSlideAnimCallbackHelper.this.animEndListenerInternal(false);
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animation) {
            }
        });
        this.mAnimatorY = new ValueAnimator();
        this.mAnimatorY.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper$$ExternalSyntheticLambda1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.m793xcbbbcc8(valueAnimator);
            }
        });
        this.mAnimatorY.addListener(new Animator.AnimatorListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper.4
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                if (WaterSlideAnimCallbackHelper.this.isAnimFinished() && WaterSlideAnimCallbackHelper.this.canEndCallback) {
                    WaterSlideAnimCallbackHelper.this.animEndListenerInternal(false);
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animation) {
            }
        });
    }

    /* renamed from: lambda$initAnimation$4$com-vivo-multilands-springkit-waterslide-WaterSlideAnimCallbackHelper, reason: not valid java name */
    /* synthetic */ void m792x29900987(ValueAnimator animation) {
        this.x = (int) (((Float) animation.getAnimatedValue()).floatValue() + 0.5f);
        animUpdateListenerInternal(this.x, this.y, 1);
    }

    /* renamed from: lambda$initAnimation$5$com-vivo-multilands-springkit-waterslide-WaterSlideAnimCallbackHelper, reason: not valid java name */
    /* synthetic */ void m793xcbbbcc8(ValueAnimator animation) {
        this.y = (int) (((Float) animation.getAnimatedValue()).floatValue() + 0.5f);
        animUpdateListenerInternal(this.x, this.y, 1);
    }

    @Override // com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase
    boolean isAnimFinished() {
        return (this.mFlingX == null || !this.mFlingX.isRunning()) && (this.mFlingY == null || !this.mFlingY.isRunning()) && ((this.mReboundX == null || this.mReboundX.isFinished()) && ((this.mReboundY == null || this.mReboundY.isFinished()) && ((this.mAnimatorX == null || !this.mAnimatorX.isRunning()) && (this.mAnimatorY == null || !this.mAnimatorY.isRunning()))));
    }
}
