package com.android.internal.policy;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.os.SystemProperties;
import android.view.IVivoView;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import com.android.internal.policy.NavigationBarController;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class NavigationBarImmersive {
    private static final int COLOR_ANIM_DURATION = 100;
    private ImmersiveCallback mImmersiveCallback;
    private int mNavBgViewColor;
    private final NavigationBarController mNavigationBarController;
    private final View mView;
    private String mLogTag = "NavigationBarImmersive";
    private final boolean ENABLE_ANIMATE = SystemProperties.getBoolean("persist.navcolor.animate", false);
    private boolean mFirstDrawn = false;
    private boolean mEnable = true;
    private int mImmersiveColor = 0;
    private boolean mColorValid = false;
    private IVivoView.VivoViewDelegate mViewDelegate = new IVivoView.VivoViewDelegate() { // from class: com.android.internal.policy.NavigationBarImmersive.1
        public void dispatchDraw(Canvas canvas) {
            if (NavigationBarImmersive.this.mEnable) {
                NavigationBarImmersive.this.mNavigationBarController.drawDebug(canvas);
            }
            if (!NavigationBarImmersive.this.mFirstDrawn) {
                NavigationBarImmersive.this.mFirstDrawn = true;
            }
        }

        public void onApplyWindowInsets(WindowInsets insets) {
            if (insets != null) {
                int topInset = insets.getSystemWindowInsetTop();
                int bottomInset = insets.getSystemWindowInsetBottom();
                int rightInset = insets.getSystemWindowInsetRight();
                int leftInset = insets.getSystemWindowInsetLeft();
                NavigationBarImmersive.this.mNavigationBarController.insetChanged(leftInset, topInset, rightInset, bottomInset);
            }
        }

        public void onAttachedToWindow() {
            if (NavigationBarImmersive.this.mEnable) {
                NavigationBarImmersive.this.mNavigationBarController.addPostDrawListener();
            }
        }

        public void onDetachedFromWindow() {
            if (NavigationBarImmersive.this.mEnable) {
                NavigationBarImmersive.this.mNavigationBarController.removeCallbacks();
            }
        }
    };
    private NavigationBarController.NavigationBarColorCallback mControllerCallback = new NavigationBarController.NavigationBarColorCallback() { // from class: com.android.internal.policy.NavigationBarImmersive.2
        @Override // com.android.internal.policy.NavigationBarController.NavigationBarColorCallback
        public void updateColor(int color, int bgColor, boolean animate) {
            NavigationBarImmersive.this.animateImmersiveColor(color, bgColor, animate && NavigationBarImmersive.this.mFirstDrawn);
        }
    };
    private ValueAnimator mColorAnimator = null;
    private ValueAnimator.AnimatorUpdateListener mAnimatorListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.internal.policy.NavigationBarImmersive.3
        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
        public void onAnimationUpdate(ValueAnimator animation) {
            int color = ((Integer) animation.getAnimatedValue()).intValue();
            NavigationBarImmersive.this.setImmersiveColor(color, NavigationBarImmersive.this.mNavBgViewColor);
        }
    };
    private int mStartColor = 0;
    private int mTargetColor = 0;

    public interface ImmersiveCallback {
        void updateNavigationColor(int i, int i2);
    }

    public NavigationBarImmersive(View view) {
        this.mView = view;
        this.mNavigationBarController = new NavigationBarController(this.mView, this.mControllerCallback);
        this.mView.setViewDelegate(this.mViewDelegate);
    }

    public void setEnable(boolean enable) {
        this.mEnable = enable;
        if (this.mEnable) {
            this.mNavigationBarController.addPostDrawListener();
        } else {
            this.mNavigationBarController.removeCallbacks();
        }
    }

    public void setImmersiveCallback(ImmersiveCallback callback) {
        this.mImmersiveCallback = callback;
        if (this.mImmersiveCallback != null && this.mColorValid) {
            this.mImmersiveCallback.updateNavigationColor(this.mImmersiveColor, this.mNavBgViewColor);
        }
    }

    private static int getColorViewTopInset(int stableTop, int systemTop) {
        return Math.min(stableTop, systemTop);
    }

    private static int getColorViewBottomInset(int stableBottom, int systemBottom) {
        return Math.min(stableBottom, systemBottom);
    }

    private static int getColorViewRightInset(int stableRight, int systemRight) {
        return Math.min(stableRight, systemRight);
    }

    private static int getColorViewLeftInset(int stableLeft, int systemLeft) {
        return Math.min(stableLeft, systemLeft);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setImmersiveColor(int color, int bgColor) {
        if (this.mImmersiveColor == color && this.mNavBgViewColor == bgColor && this.mColorValid) {
            return;
        }
        this.mImmersiveColor = color;
        this.mNavBgViewColor = bgColor;
        if (!this.mColorValid) {
            this.mColorValid = true;
        }
        if (this.mImmersiveCallback != null) {
            this.mImmersiveCallback.updateNavigationColor(this.mImmersiveColor, bgColor);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateImmersiveColor(int color, int bgColor, boolean animate) {
        if (NavigationBarController.DEBUG) {
            VLog.i(this.mLogTag, "animateImmersiveColor, color = " + Integer.toHexString(color) + ", mTargetColor = " + Integer.toHexString(this.mTargetColor) + "  mNavBgColor = " + Integer.toHexString(bgColor));
        }
        if (!this.ENABLE_ANIMATE) {
            animate = false;
        }
        if (!animate) {
            if (this.mColorAnimator != null) {
                this.mColorAnimator.cancel();
                this.mColorAnimator = null;
            }
            setImmersiveColor(color, bgColor);
            return;
        }
        if (color == this.mTargetColor && this.mColorAnimator != null && this.mColorAnimator.isRunning()) {
            return;
        }
        if (this.mColorAnimator != null) {
            this.mColorAnimator.cancel();
        }
        this.mStartColor = this.mImmersiveColor;
        this.mTargetColor = color;
        this.mColorAnimator = ValueAnimator.ofArgb(this.mStartColor, this.mTargetColor);
        this.mColorAnimator.addUpdateListener(this.mAnimatorListener);
        this.mColorAnimator.setDuration(100L);
        this.mColorAnimator.start();
    }

    public void updateLogTag(WindowManager.LayoutParams params) {
        this.mLogTag = "NavigationBarImmersive[" + getTitleSuffix(params) + (params != null ? ":" + params.type : "") + "]";
        this.mNavigationBarController.updateLogTag(params);
    }

    private static String getTitleSuffix(WindowManager.LayoutParams params) {
        if (params == null) {
            return "";
        }
        String[] split = params.getTitle().toString().split("\\.");
        if (split.length <= 0) {
            return "";
        }
        return split[split.length - 1];
    }
}
