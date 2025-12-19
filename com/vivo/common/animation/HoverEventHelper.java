package com.vivo.common.animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Rect;
import android.text.TextUtils;
import android.view.PointerIcon;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroupOverlay;
import android.view.ViewTreeObserver;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import com.vivo.common.BbkTitleView;
import com.vivo.common.MarkupView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class HoverEventHelper {
    private static final float MOVE_COEFFICIENT_X = 0.1f;
    private static final float MOVE_COEFFICIENT_Y = 0.1f;
    private boolean inAnimation;
    private final Context mContext;
    private TargetView mCurrentTarget;
    private final HoverView mHoverView;
    private TargetView mInTarget;
    private ValueAnimator mMoveAnimator;
    private TargetView mOutTarget;
    private ViewGroupOverlay mOverlay;
    private final ViewGroup mParent;
    private int mShadowHeight;
    private int mShadowWidth;
    private final List<TargetView> mTargets = new ArrayList();
    private final List<View> mChildContainer = new ArrayList();
    private boolean hasChild = false;
    private final Rect mHoverRegion = new Rect();
    private Status mCurrentStatus = Status.NONE;
    private final List<Rect> mEffectRegions = new ArrayList();
    private final PathInterpolator mInterpolator = new PathInterpolator(0.26f, 0.11f, 0.26f, 1.0f);
    private final ViewTreeObserver.OnGlobalLayoutListener onGlobalLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.vivo.common.animation.HoverEventHelper.1
        @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
        public void onGlobalLayout() {
            HoverEventHelper.this.mTargets.clear();
            if (HoverEventHelper.this.mParent instanceof BbkTitleView) {
                for (View view : HoverEventHelper.this.mChildContainer) {
                    if (view instanceof ViewGroup) {
                        ViewGroup parent = (ViewGroup) view;
                        for (int i = 0; i < parent.getChildCount(); i++) {
                            View child = parent.getChildAt(i);
                            if (child instanceof Button) {
                                Button button = (Button) child;
                                if (TextUtils.isEmpty(button.getText())) {
                                    TargetView target = new TargetView(child);
                                    HoverEventHelper.this.mTargets.add(target);
                                }
                            }
                        }
                    }
                }
            }
            if (HoverEventHelper.this.mParent instanceof MarkupView) {
                for (int i2 = 0; i2 < HoverEventHelper.this.mParent.getChildCount(); i2++) {
                    View child2 = HoverEventHelper.this.mParent.getChildAt(i2);
                    if (child2 instanceof Button) {
                        TargetView target2 = new TargetView(child2);
                        HoverEventHelper.this.mTargets.add(target2);
                    }
                }
            }
            HoverEventHelper.this.unitedTargetAxis();
            HoverEventHelper.this.updateHoverEffectRegion();
        }
    };

    enum Status {
        TARGET,
        REGION,
        NONE
    }

    public HoverEventHelper(Context context, ViewGroup parent, List<View> targets) {
        this.mContext = context;
        this.mParent = parent;
        this.mHoverView = new HoverView(context, parent);
        this.mChildContainer.addAll(targets);
        if (this.mParent != null) {
            this.mOverlay = this.mParent.getOverlay();
            this.mParent.getViewTreeObserver().addOnGlobalLayoutListener(this.onGlobalLayoutListener);
        }
    }

    public void setShadowDimension(int width, int height) {
        this.mShadowWidth = dpToPx(width);
        this.mShadowHeight = dpToPx(height);
    }

    public void setPointerStyle(int value) {
        this.mHoverView.setPointerStyle(value);
    }

    public void destroy() {
        if (this.mParent != null) {
            this.mParent.getViewTreeObserver().removeOnGlobalLayoutListener(this.onGlobalLayoutListener);
        }
    }

    private int dpToPx(int value) {
        float density = this.mContext.getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }

    public void handleHoverEnter(float rawX, float rawY) {
        int x = Math.round(rawX);
        int y = Math.round(rawY);
        initHoverView(x, y);
        this.mCurrentStatus = Status.NONE;
        if (isCursorInAnyTarget(x, y)) {
            layoutHoverViewToTarget(x, y);
            this.mCurrentStatus = Status.TARGET;
            this.mCurrentTarget.enter();
        }
    }

    private void initHoverView(int x, int y) {
        int radius = dpToPx(10);
        this.mHoverRegion.set(x - radius, y - radius, x + radius, y + radius);
        this.mHoverView.init(this.mHoverRegion, radius);
        this.mHoverView.setVisibility(4);
        this.mOverlay.add(this.mHoverView);
        this.hasChild = true;
    }

    private boolean isCursorInAnyTarget(int x, int y) {
        for (TargetView target : this.mTargets) {
            if (target.getHotSpot().contains(x, y)) {
                this.mCurrentTarget = target;
                this.mCurrentStatus = Status.TARGET;
                return true;
            }
        }
        return false;
    }

    private void layoutHoverViewToTarget(int x, int y) {
        if (!this.hasChild) {
            this.mOverlay.add(this.mHoverView);
            this.hasChild = true;
        }
        this.mHoverView.setVisibility(0);
        Rect target = this.mCurrentTarget.getOuterRect();
        int width = target.width() / 2;
        int height = target.height() / 2;
        this.mHoverRegion.set(x - width, y - height, x + width, y + height);
        this.mHoverView.enter(x, y, dpToPx(8), this.mHoverRegion, target);
    }

    public void handleHoverMove(float rawX, float rawY, float deltaX, float deltaY) {
        int x = Math.round(rawX);
        int y = Math.round(rawY);
        int offsetX = Math.round(deltaX);
        int offsetY = Math.round(deltaY);
        switch (this.mCurrentStatus) {
            case TARGET:
                if (!isCursorInRegion(x, y)) {
                    layoutHoverViewOut(x, y);
                    this.mCurrentStatus = Status.NONE;
                    this.mOutTarget = this.mCurrentTarget;
                    break;
                } else if (!isCursorInTarget(this.mCurrentTarget, x, y)) {
                    this.mOutTarget = this.mCurrentTarget;
                    if (!isCursorInAnyTarget(x, y)) {
                        this.mCurrentStatus = Status.REGION;
                        break;
                    } else {
                        this.mInTarget = this.mCurrentTarget;
                        moveHoverViewToAnotherTarget();
                        break;
                    }
                } else if (!this.inAnimation && !this.mHoverView.isInAnimation()) {
                    int moveX = Math.round(offsetX * 0.1f);
                    int moveY = Math.round(offsetY * 0.1f);
                    this.mHoverRegion.offset(moveX, moveY);
                    this.mHoverView.layout(this.mHoverView.getLeft() + moveX, this.mHoverView.getTop() + moveY, this.mHoverView.getRight() + moveX, this.mHoverView.getBottom() + moveY);
                    this.mCurrentTarget.move(offsetX, offsetY);
                    break;
                }
                break;
            case REGION:
                if (isCursorInAnyTarget(x, y)) {
                    this.mCurrentStatus = Status.TARGET;
                    this.mInTarget = this.mCurrentTarget;
                    moveHoverViewToAnotherTarget();
                    break;
                } else if (!isCursorInRegion(x, y)) {
                    layoutHoverViewOut(x, y);
                    this.mCurrentStatus = Status.NONE;
                    this.mOutTarget = this.mCurrentTarget;
                    break;
                }
                break;
            case NONE:
                if (isCursorInAnyTarget(x, y)) {
                    layoutHoverViewToTarget(x, y);
                    this.mCurrentStatus = Status.TARGET;
                    this.mInTarget = this.mCurrentTarget;
                    break;
                } else {
                    this.mHoverRegion.offset(offsetX, offsetY);
                    this.mHoverView.layout(this.mHoverRegion.left, this.mHoverRegion.top, this.mHoverRegion.right, this.mHoverRegion.bottom);
                    break;
                }
        }
        if (this.mOutTarget != null) {
            this.mOutTarget.exit();
            this.mOutTarget = null;
            if (this.mCurrentStatus == Status.NONE && this.mCurrentTarget != null) {
                this.mCurrentTarget = null;
            }
        }
        if (this.mInTarget != null) {
            this.mInTarget.enter();
            this.mInTarget = null;
        }
    }

    public void handleHoverExit(float rawX, float rawY) {
        this.mParent.interceptPointerIcon(false);
        this.mParent.setPointerIcon(PointerIcon.getSystemIcon(this.mContext, 1000));
        if (this.mCurrentTarget != null) {
            this.mCurrentStatus = Status.NONE;
            this.mCurrentTarget.exit();
            this.mCurrentTarget = null;
            this.mInTarget = null;
            this.mOutTarget = null;
        }
        if (this.mHoverView != null) {
            if (this.mHoverView.isInAnimation()) {
                this.mHoverView.endAnimator();
            }
            this.mHoverView.setVisibility(4);
            this.mOverlay.remove(this.mHoverView);
            this.hasChild = false;
        }
    }

    public void handleActionDown(float rawX, float rawY) {
        int x = Math.round(rawX);
        int y = Math.round(rawY);
        if (this.mCurrentTarget != null) {
            this.mCurrentTarget.actionDown();
        }
        this.mHoverView.actionDown(x, y);
    }

    public void handleActionUp(float rawX, float rawY) {
        int x = Math.round(rawX);
        int y = Math.round(rawY);
        if (this.mCurrentTarget != null) {
            this.mCurrentTarget.actionUp();
        }
        this.mHoverView.actionUp(x, y);
    }

    public void handleActionMove(float rawX, float rawY, float deltaX, float deltaY) {
    }

    private void moveHoverViewToAnotherTarget() {
        if (this.mMoveAnimator == null) {
            this.mMoveAnimator = new ObjectAnimator();
            this.mMoveAnimator.setDuration(150L);
            this.mMoveAnimator.setInterpolator(this.mInterpolator);
            this.mMoveAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.HoverEventHelper.2
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    int offsetX = ((Integer) animation.getAnimatedValue("positionX")).intValue() - HoverEventHelper.this.mHoverRegion.centerX();
                    int offsetY = ((Integer) animation.getAnimatedValue("positionY")).intValue() - HoverEventHelper.this.mHoverRegion.centerY();
                    if (HoverEventHelper.this.mHoverView != null) {
                        HoverEventHelper.this.mHoverRegion.offset(offsetX, offsetY);
                        HoverEventHelper.this.mHoverView.layout(HoverEventHelper.this.mHoverRegion.left, HoverEventHelper.this.mHoverRegion.top, HoverEventHelper.this.mHoverRegion.right, HoverEventHelper.this.mHoverRegion.bottom);
                    }
                }
            });
            this.mMoveAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.common.animation.HoverEventHelper.3
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animation) {
                    if (HoverEventHelper.this.mHoverView != null) {
                        HoverEventHelper.this.mHoverView.setVisibility(0);
                    }
                    HoverEventHelper.this.inAnimation = true;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animation) {
                    HoverEventHelper.this.inAnimation = false;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                    HoverEventHelper.this.inAnimation = false;
                }
            });
        }
        if (this.mHoverView != null) {
            this.mHoverView.setVisibility(0);
            this.mHoverView.endAnimator();
        }
        if (this.mMoveAnimator.isRunning()) {
            this.mMoveAnimator.cancel();
        }
        this.mMoveAnimator.setValues(PropertyValuesHolder.ofInt("positionX", this.mHoverRegion.centerX(), this.mCurrentTarget.getHotSpot().centerX()), PropertyValuesHolder.ofInt("positionY", this.mHoverRegion.centerY(), this.mCurrentTarget.getHotSpot().centerY()));
        this.mMoveAnimator.start();
    }

    private boolean isCursorInRegion(int x, int y) {
        for (Rect rect : this.mEffectRegions) {
            if (rect.contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    private boolean isCursorInTarget(TargetView target, int x, int y) {
        if (target == null) {
            return false;
        }
        return target.getHotSpot().contains(x, y);
    }

    private void layoutHoverViewOut(int x, int y) {
        if (this.mMoveAnimator != null && this.mMoveAnimator.isRunning()) {
            this.mMoveAnimator.cancel();
            this.inAnimation = false;
        }
        this.mHoverView.exit(x, y, this.mHoverRegion);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateHoverEffectRegion() {
        Collections.sort(this.mTargets);
        this.mEffectRegions.clear();
        if (this.mTargets.size() != 0) {
            Rect temp = new Rect(this.mTargets.get(0).getHotSpot());
            for (int i = 0; i < this.mTargets.size() - 1; i++) {
                Rect lRect = this.mTargets.get(i).getHotSpot();
                Rect rRect = this.mTargets.get(i + 1).getHotSpot();
                if (rRect.left - lRect.right > lRect.width()) {
                    this.mEffectRegions.add(new Rect(temp));
                    temp.set(rRect);
                } else {
                    temp.union(rRect);
                }
            }
            this.mEffectRegions.add(new Rect(temp));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unitedTargetAxis() {
        Rect parentPosition = new Rect();
        this.mParent.getGlobalVisibleRect(parentPosition);
        for (TargetView target : this.mTargets) {
            View child = target.getTargetView();
            if (child != null && child.getVisibility() != 0) {
                target.getHotSpot().setEmpty();
                target.getOuterRect().setEmpty();
            } else if (child != null) {
                Rect out = new Rect();
                child.getGlobalVisibleRect(out);
                int outLeft = out.left - parentPosition.left;
                int outTop = out.top - parentPosition.top;
                int outRight = out.width() + outLeft;
                int outBottom = out.height() + outTop;
                target.setHotSpot(outLeft, outTop, outRight, outBottom);
                if (this.mShadowWidth != 0) {
                    int centerX = target.getHotSpot().centerX();
                    outLeft = centerX - (this.mShadowWidth / 2);
                    outRight = centerX + (this.mShadowWidth / 2);
                }
                if (this.mShadowHeight != 0) {
                    int centerY = target.getHotSpot().centerY();
                    outTop = centerY - (this.mShadowHeight / 2);
                    outBottom = centerY + (this.mShadowHeight / 2);
                }
                target.setOuterRect(outLeft, outTop, outRight, outBottom);
            }
        }
        Iterator<TargetView> iterator = this.mTargets.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getHotSpot().isEmpty()) {
                iterator.remove();
            }
        }
    }
}
