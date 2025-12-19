package com.vivo.common.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.AnimationUtils;
import android.view.animation.PathInterpolator;
import android.widget.AbsListView;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.SlipCheckableListItem;
import vivo.util.Spring;
import vivo.util.SpringConfig;

/* loaded from: classes.dex */
public class SideSlipListViewListener implements View.OnTouchListener {
    private static final int ANIMATION_BACK_TIME = 300;
    private static final int ANIMATION_FORWARD_TIME = 300;
    private static final int ANIMATION_RESTORE_TIME = 250;
    public static final int CURRENT_STATE_EXPAND = 1;
    public static final int CURRENT_STATE_MOVING = 4;
    public static final int CURRENT_STATE_NORMAL = 0;
    public static final int CURRENT_STATE_TOEXPAND = 3;
    public static final int CURRENT_STATE_TONORMAL = 2;
    private static final int OPEN_V = 700;
    private static final String TAG = "SideSlipListViewListener";
    private static SpringConfig mFlingConfig = new SpringConfig(17.0d, 7.0d);
    private final float MAX_VELOCITY_X;
    private OnIconClickCallback mCallback;
    private PathInterpolator mCancleInterpolator;
    private AbsListView mListView;
    private int mSlop;
    private Spring mSpring;
    private VelocityTracker mVelocityTracker;
    private int mStatus = 0;
    private SlipCheckableListItem mDownView = null;
    private int mViewWidth = 1;
    private float mDownX = 0.0f;
    private float mDownY = 0.0f;
    private boolean mSwiping = false;
    private boolean mPaused = false;
    private boolean mIsOpen = false;
    private boolean running = false;
    private boolean isValid = true;
    private boolean isCanClick = true;
    private int mDirection = 0;
    private double mValidTagent = Math.tan(0.5235987755982988d);
    private double mEffectTagent = Math.tan(0.08726646259971647d);

    public interface OnIconClickCallback {
        void onClick(int i, int i2);
    }

    private void clickOpration(int id) {
        if (this.mCallback != null && this.mDownView != null) {
            int position = this.mListView.getPositionForView(this.mDownView);
            VLog.d(TAG, "click icon index: " + id + "  pos:" + position);
            this.mCallback.onClick(id, position);
        }
    }

    public void setAngleThreshold(int angle, int effectTagent) {
        this.mValidTagent = Math.tan((angle * 3.141592653589793d) / 180.0d);
        this.mEffectTagent = Math.tan((effectTagent * 3.141592653589793d) / 180.0d);
    }

    public SideSlipListViewListener(AbsListView listView, OnIconClickCallback callback) {
        this.mListView = null;
        this.mCallback = null;
        ViewConfiguration vc = ViewConfiguration.get(listView.getContext());
        this.mSlop = vc.getScaledTouchSlop();
        this.mListView = listView;
        this.mCallback = callback;
        this.mCancleInterpolator = (PathInterpolator) AnimationUtils.loadInterpolator(listView.getContext(), 50593924);
        this.mSpring = new Spring();
        this.mSpring.setAdvanceTime(true);
        float density = listView.getResources().getDisplayMetrics().density;
        this.MAX_VELOCITY_X = 1500.0f * density;
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        float deltaX;
        float velocityX;
        float fitDeltaX;
        if (this.mViewWidth < 2) {
            this.mViewWidth = this.mListView.getWidth();
        }
        if (this.mIsOpen) {
            if (this.running) {
                return true;
            }
            if (this.mDownView != null) {
                int[] listViewCoords = new int[2];
                try {
                    this.mListView.getLocationOnScreen(listViewCoords);
                } catch (Exception e) {
                    this.mListView.getLocationOnScreen(listViewCoords);
                }
                Rect itemRect = new Rect();
                this.mDownView.getHitRect(itemRect);
                float x = motionEvent.getX();
                float y = motionEvent.getY();
                if (motionEvent.getActionMasked() == 0 && itemRect.contains((int) x, (int) y) && this.mDownView.isClickIcon((int) (x - this.mDownView.getX()), (int) (y - this.mDownView.getY()))) {
                    this.mDownView.mIconState = SlipCheckableListItem.iconState.PRESSED;
                }
                if (motionEvent.getActionMasked() == 2 && (this.mDownView.mIconState != SlipCheckableListItem.iconState.PRESSED || !itemRect.contains((int) x, (int) y) || !this.mDownView.checkClickIcon((int) (x - this.mDownView.getX()), (int) (y - this.mDownView.getY())))) {
                    this.mDownView.mIconState = SlipCheckableListItem.iconState.CANCLED;
                }
                if (motionEvent.getActionMasked() == 1) {
                    if (this.mDownView.mIconState == SlipCheckableListItem.iconState.PRESSED && itemRect.contains((int) x, (int) y) && this.mDownView.checkClickIcon((int) (x - this.mDownView.getX()), (int) (y - this.mDownView.getY()))) {
                        this.mDownView.mIconState = SlipCheckableListItem.iconState.CLICK;
                        this.mDownView.setIconPressState(false);
                        clickOpration(this.mDownView.getClickIconId());
                    } else {
                        this.mDownView.mIconState = SlipCheckableListItem.iconState.RESET;
                        this.mDownView.setIconPressState(false);
                    }
                }
                if (this.mDownView.mIconState != SlipCheckableListItem.iconState.RESET) {
                    this.mDownView.setIconPressState(this.mDownView.mIconState == SlipCheckableListItem.iconState.PRESSED);
                    return true;
                }
                resetSmoothly(true);
                MotionEvent cancelEvent = MotionEvent.obtain(motionEvent);
                cancelEvent.setAction((motionEvent.getActionIndex() << 8) | 3);
                this.mListView.onTouchEvent(cancelEvent);
                return true;
            }
        } else if (this.running) {
            return true;
        }
        switch (motionEvent.getActionMasked()) {
            case 0:
                if (!this.mPaused) {
                    this.mSwiping = false;
                    View pointView = this.mListView.getChildAt(this.mListView.pointToPosition((int) motionEvent.getX(), (int) motionEvent.getY()) - this.mListView.getFirstVisiblePosition());
                    if (pointView instanceof SlipCheckableListItem) {
                        this.mDownView = (SlipCheckableListItem) pointView;
                        this.mDownView.initOprationArea(this.mDirection);
                    } else {
                        this.mDownView = null;
                    }
                    this.mDownX = motionEvent.getRawX();
                    this.mDownY = motionEvent.getRawY();
                    if (this.mDownView != null) {
                        view.onTouchEvent(motionEvent);
                        this.mVelocityTracker = VelocityTracker.obtain();
                        this.mVelocityTracker.addMovement(motionEvent);
                        this.isValid = true;
                        this.isCanClick = true;
                        break;
                    }
                }
                break;
            case 1:
                if (this.isValid && this.mDownView != null && !this.mPaused && this.mVelocityTracker != null) {
                    float deltaX2 = motionEvent.getRawX() - this.mDownX;
                    if (this.mDirection == 1) {
                        deltaX = Math.max(0.0f, deltaX2);
                    } else {
                        deltaX = Math.min(0.0f, deltaX2);
                    }
                    float refDeltaX = this.mDirection == 1 ? -deltaX : deltaX;
                    this.mVelocityTracker.addMovement(motionEvent);
                    this.mVelocityTracker.computeCurrentVelocity(1000);
                    float velocityX2 = this.mVelocityTracker.getXVelocity();
                    boolean veloExpand = this.mDirection != 1 ? (-velocityX2) > 700.0f : velocityX2 > 700.0f;
                    boolean expand = false;
                    if (((-refDeltaX) - (velocityX2 / 100.0f) > this.mDownView.getOprationAreaWidth() / 2.0f && Math.abs(this.mDownView.getSlipView().getTranslationX()) > 0.05f) || veloExpand) {
                        expand = true;
                    }
                    VLog.i(TAG, "velocityX = " + velocityX2 + "  del:" + deltaX + "  expand:" + expand);
                    if (this.mDirection == 1) {
                        velocityX = velocityX2 < 0.0f ? 0.0f : velocityX2;
                    } else {
                        velocityX = velocityX2 > 0.0f ? 0.0f : velocityX2;
                    }
                    if (!expand || !this.mSwiping) {
                        resetSmoothly(true);
                    } else {
                        this.mIsOpen = true;
                        float iconsWidth = this.mDownView.getOprationAreaWidth();
                        float pos = this.mDownView.getSlipView().getTranslationX();
                        float endPos = this.mDirection == 1 ? iconsWidth : -iconsWidth;
                        this.running = true;
                        this.mSpring.setCurrentValue(pos);
                        this.mSpring.setEndValue(endPos);
                        this.mSpring.setSpringConfig(mFlingConfig);
                        this.mSpring.setVelocity(Math.max(velocityX, -this.MAX_VELOCITY_X) * 0.4d);
                        final long startTime = SystemClock.uptimeMillis();
                        ValueAnimator animator = ValueAnimator.ofFloat(pos, endPos);
                        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.SideSlipListViewListener.1
                            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                            public void onAnimationUpdate(ValueAnimator animation) {
                                if (SideSlipListViewListener.this.running) {
                                    SideSlipListViewListener.this.mStatus = 3;
                                    long currentTime = SystemClock.uptimeMillis();
                                    SideSlipListViewListener.this.mSpring.advance(currentTime - startTime);
                                    float springPos = (float) SideSlipListViewListener.this.mSpring.getCurrentValue();
                                    SideSlipListViewListener.this.mDownView.getSlipView().setTranslationX(springPos);
                                    SideSlipListViewListener.this.mDownView.setCurrentPosition(springPos);
                                    SideSlipListViewListener.this.mDownView.invalidate();
                                }
                            }
                        });
                        animator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.common.widget.SideSlipListViewListener.2
                            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                            public void onAnimationEnd(Animator animation) {
                                SideSlipListViewListener.this.running = false;
                                SideSlipListViewListener.this.mStatus = 1;
                            }
                        });
                        animator.setDuration(300L);
                        animator.start();
                    }
                    this.mDownX = 0.0f;
                    this.mSwiping = false;
                    this.mVelocityTracker.recycle();
                    this.mVelocityTracker = null;
                    break;
                }
                break;
            case 2:
                if (this.isValid && this.isCanClick && this.mDownView != null && this.mVelocityTracker != null && !this.mPaused) {
                    this.mVelocityTracker.addMovement(motionEvent);
                    float deltaX3 = motionEvent.getRawX() - this.mDownX;
                    float deltaY = motionEvent.getRawY() - this.mDownY;
                    if (this.mDirection == 1) {
                        fitDeltaX = Math.max(0.0f, deltaX3);
                    } else {
                        fitDeltaX = Math.min(0.0f, deltaX3);
                    }
                    float refDeltaX2 = this.mDirection == 1 ? -fitDeltaX : fitDeltaX;
                    if (this.mSwiping || (-refDeltaX2) <= this.mSlop) {
                        if (!this.mSwiping && this.isCanClick && Math.abs(deltaX3) > this.mSlop) {
                            this.isCanClick = false;
                            if (Math.abs(deltaX3) * this.mEffectTagent > Math.abs(deltaY)) {
                                MotionEvent cancelEvent2 = MotionEvent.obtain(motionEvent);
                                cancelEvent2.setAction((motionEvent.getActionIndex() << 8) | 3);
                                this.mListView.onTouchEvent(cancelEvent2);
                                break;
                            }
                        }
                    } else if (Math.abs(refDeltaX2) * this.mValidTagent < Math.abs(deltaY)) {
                        this.isValid = false;
                        break;
                    } else {
                        this.mSwiping = true;
                        this.mStatus = 4;
                        this.mListView.requestDisallowInterceptTouchEvent(true);
                        MotionEvent cancelEvent3 = MotionEvent.obtain(motionEvent);
                        cancelEvent3.setAction((motionEvent.getActionIndex() << 8) | 3);
                        this.mListView.onTouchEvent(cancelEvent3);
                    }
                    if (this.mSwiping) {
                        if (refDeltaX2 == 0.0f) {
                            deltaX3 = 0.0f;
                        }
                        float iconsWidth2 = this.mDownView.getOprationAreaWidth();
                        if (Math.abs(deltaX3) <= iconsWidth2) {
                            this.mDownView.getSlipView().setTranslationX(deltaX3);
                            this.mDownView.setCurrentPosition(deltaX3);
                        } else {
                            float temp = ((-refDeltaX2) - iconsWidth2) / 1.0f;
                            float pos2 = (float) ((-iconsWidth2) - Math.pow(temp, 0.95d));
                            if (this.mDirection == 1) {
                                pos2 = -pos2;
                            }
                            this.mDownView.getSlipView().setTranslationX(pos2);
                            this.mDownView.setCurrentPosition(pos2);
                        }
                        this.mDownView.invalidate();
                        break;
                    }
                }
                break;
        }
        return true;
    }

    public void resetSmoothly(final boolean right) {
        int target;
        if (this.mDownView == null) {
            return;
        }
        final float pos = this.mDownView.getSlipView().getTranslationX();
        if (right) {
            target = 0;
        } else {
            target = this.mDirection == 1 ? this.mDownView.getWidth() : -this.mDownView.getWidth();
        }
        final ValueAnimator animator = ValueAnimator.ofFloat(pos, target);
        this.running = true;
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.SideSlipListViewListener.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                if (SideSlipListViewListener.this.running) {
                    SideSlipListViewListener.this.mStatus = 2;
                    float cutPos = ((Float) animator.getAnimatedValue()).floatValue();
                    SideSlipListViewListener.this.mDownView.getSlipView().setTranslationX(cutPos);
                    if (!right) {
                        SideSlipListViewListener.this.mDownView.setCurrentPosition(pos);
                    } else {
                        SideSlipListViewListener.this.mDownView.setCurrentPosition(cutPos);
                    }
                    SideSlipListViewListener.this.mDownView.invalidate();
                }
            }
        });
        animator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.common.widget.SideSlipListViewListener.4
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                VLog.i(SideSlipListViewListener.TAG, "Item is cancel to invisible.");
                SideSlipListViewListener.this.setDeleteInvisible();
            }
        });
        animator.setDuration(300L).setInterpolator(this.mCancleInterpolator);
        animator.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDeleteInvisible() {
        this.mIsOpen = false;
        this.running = false;
        this.mStatus = 0;
        if (this.mDownView != null) {
            this.mDownView.mIconState = SlipCheckableListItem.iconState.RESET;
        }
    }

    public void setSlipEnabled(boolean enabled) {
        this.mPaused = !enabled;
    }

    public void setLayoutDirection(int rtl) {
        if (this.mDirection == rtl) {
            return;
        }
        this.mDirection = rtl;
    }

    public void resetDirectly() {
        if (this.mDownView != null) {
            this.mDownView.setIconPressState(false);
            this.mDownView.getSlipView().setTranslationX(0.0f);
            this.mDownView.setCurrentPosition(0.0f);
            VLog.i(TAG, "reset to invisible.");
            this.mDownView.invalidate();
            setDeleteInvisible();
        }
    }

    public int getStatus() {
        return this.mStatus;
    }
}
