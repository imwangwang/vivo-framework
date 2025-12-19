package android.app;

import android.R;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Point;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.provider.Settings;
import android.telephony.VivoDisconnectCause;
import android.util.DisplayMetrics;
import android.util.FtDeviceInfo;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.Display;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.ScrollView;
import com.android.internal.app.VigourTierWrap;
import com.vivo.common.utils.VLog;
import com.vivo.services.cipher.utils.SecurityKeyException;
import vivo.app.clipboard.VivoClipboardGridDialog;
import vivo.util.Spring;
import vivo.util.SpringConfig;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoDialogImpl implements IVivoDialog {
    private static final String TAG = "VivoDialogImpl";
    private static final String TAG_SPRING = "WSlide";
    private static final String V_ADJUST_ANIMATIONS = "vivoadjustanimations";
    private static final String V_DISMISS_DELAY = "vivodismissdelay";
    private static final long V_DISMISS_DELAY_DURATION = 70;
    private static final int dropDownThreshold = -200;
    private static final boolean isRom13 = true;
    private static final String mDevice = FtDeviceInfo.getDeviceType();
    private static final int moveFactor = 300;
    private static final int moveThreshold = 10;
    private static final boolean springAnimator = true;
    private boolean mAttachedWindow;
    private Dialog mDialog;
    private VelocityTracker mVelocityTracker;
    private boolean isVivoRomStyle = true;
    private final String hasNavigationGesture = "1";
    private int mOriginWindowAnimations = 0;
    private int mInputAnimatins = 51314805;
    private boolean mIsSlideDismiss = false;
    private boolean mFirstShow = true;
    private float mDimAmount = 0.3f;
    private boolean mShouldRefreshDim = false;
    private float oldx = 0.0f;
    private float oldy = 0.0f;
    private float latestx = 0.0f;
    private float latesty = 0.0f;
    private int orgx = 0;
    private int orgy = 0;
    private WindowManager.LayoutParams mLayoutParams = null;
    private int originY = 0;
    private boolean windowSlideEnable = true;
    private long mStartTime = 0;
    private Choreographer mChoreographer = null;
    private Spring mBoundSpring = null;
    private boolean mWindowSliding = false;
    private int mHeightThreshold = 350;
    private float mKFactor = 0.3f;
    private int mVelocity = 0;
    private int mTension = 300;
    private int mFriction = 120;
    private Window mWindow = null;
    private Context mContext = null;
    private Handler mHandler = null;
    private long mShowTime = 0;
    private boolean mDropDownEnable = false;
    private long mDropDownTimeThreshold = 600;
    private boolean mCloseOnSlideDown = true;
    private boolean mCloseOnTouchOutside = false;
    private int mPhoneHeight = -1;
    private boolean mSlideUp = false;
    private int mVelocityY = 0;
    private long mSlideDismissDuration = 300;
    private long mFlingDuration = 400;
    private int mMinVelocityY = SecurityKeyException.SK_ERROR_CRYPTO_HEADER;
    private int mMaxVelocityY = VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY;
    private int mHoffset = 400;
    private float dx1 = 0.4f;
    private float dy1 = 0.0f;
    private float dx2 = 0.88f;
    private float dy2 = 0.41f;
    private float fx1 = 0.0f;
    private float fy1 = 0.0f;
    private float fx2 = 0.2f;
    private float fy2 = 1.0f;
    private Choreographer.FrameCallback mFrameCallback = new Choreographer.FrameCallback() { // from class: android.app.VivoDialogImpl.5
        @Override // android.view.Choreographer.FrameCallback
        public void doFrame(long frameTimeNanos) {
            if (VivoDialogImpl.this.mBoundSpring != null) {
                long start = System.currentTimeMillis();
                VivoDialogImpl.this.mBoundSpring.advance((start - VivoDialogImpl.this.mStartTime) / 1000.0f);
                int value = (int) VivoDialogImpl.this.mBoundSpring.getCurrentValue();
                VLog.d(VivoDialogImpl.TAG_SPRING, "doFrame curY:" + value);
                VivoDialogImpl.this.doFameCallback(value);
                if (!VivoDialogImpl.this.mBoundSpring.isAtRest()) {
                    VivoDialogImpl.this.mChoreographer.postFrameCallback(this);
                }
            }
        }
    };
    private boolean mCancelable = true;
    private boolean mMoveable = false;

    public VivoDialogImpl(Dialog dialog) {
        this.mAttachedWindow = false;
        this.mDialog = dialog;
        this.mAttachedWindow = false;
    }

    public boolean isVigourStyle(Context context) {
        return this.isVivoRomStyle && VivoThemeUtil.isVigourTheme(context) && !(this.mDialog instanceof ProgressDialog);
    }

    public void setVivoDialogGravity(Window window, Context context) throws Resources.NotFoundException {
        TypedValue typedValue = new TypedValue();
        context.getResources().getValue(51118562, typedValue, true);
        float dimAmount = typedValue.getFloat();
        window.setDimAmount(dimAmount);
        VLog.d(TAG, "dialog getConfiguration():" + context.getResources().getConfiguration().toString() + " getDisplayMetrics():" + context.getResources().getDisplayMetrics().toString());
        if ("tablet".equals(mDevice)) {
            return;
        }
        if ("flip".equals(mDevice)) {
            Display display = null;
            try {
                display = context.getDisplay();
            } catch (Exception e) {
                VLog.d(TAG, "con't get display from context");
            }
            if (display != null && display.getDisplayId() == 1) {
                window.setWindowAnimations(51314810);
                return;
            }
        }
        window.setGravity(80);
    }

    public void initWindowSlide(Context context, Window window) {
        this.mWindow = window;
        this.mContext = context;
        this.mLayoutParams = this.mWindow.getAttributes();
        this.originY = this.mLayoutParams.y;
        if (this.mChoreographer == null) {
            this.mChoreographer = Choreographer.getInstance();
        }
        this.mHandler = new Handler() { // from class: android.app.VivoDialogImpl.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                super.handleMessage(msg);
                VivoDialogImpl.this.handleFrameCallbackMessage(msg.arg1);
            }
        };
    }

    public void updateWindowSlide(MotionEvent event) {
        initPhoneHeight();
        if (isDownEventInDialog(event)) {
            this.mMoveable = true;
        }
        if (this.mMoveable && isSupportWindowSlide()) {
            updateWindowSlideInternal(event);
        } else {
            this.mMoveable = false;
        }
    }

    private void updateWindowSlideInternal(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                this.oldx = event.getRawX();
                this.oldy = event.getRawY();
                this.orgx = this.mWindow.getAttributes().x;
                this.orgy = this.mWindow.getAttributes().y;
                this.latestx = event.getRawX();
                this.latesty = event.getRawY();
                this.mSlideUp = false;
                this.mVelocityTracker = VelocityTracker.obtain();
                if (this.mBoundSpring != null && !this.mBoundSpring.isAtRest()) {
                    this.mBoundSpring.setAtRest();
                }
                if (System.currentTimeMillis() - this.mShowTime > this.mDropDownTimeThreshold) {
                    this.mDropDownEnable = true;
                    break;
                }
                break;
            case 1:
            case 3:
                this.oldx = 0.0f;
                this.oldy = 0.0f;
                onBackDownAnimator();
                this.mMoveable = false;
                if (this.mVelocityTracker != null) {
                    this.mVelocityTracker.recycle();
                    break;
                }
                break;
            case 2:
                if (this.mVelocityTracker != null) {
                    this.mVelocityTracker.addMovement(event);
                    this.mVelocityTracker.computeCurrentVelocity(1000, this.mMaxVelocityY);
                }
                pullDrop(event);
                break;
        }
    }

    private int caculateOffset(float step, float offset) {
        float cal;
        float k = this.mKFactor;
        int maxHeightThreshold = this.mHeightThreshold;
        float y = this.mWindow.getAttributes().y - this.orgy;
        if (y == 0.0f) {
            cal = step * k;
        } else if (Math.abs(y) < maxHeightThreshold) {
            cal = (1.0f - (Math.abs(y) / maxHeightThreshold)) * step * k;
        } else {
            cal = 0.0f;
        }
        int ret = (int) cal;
        return ret;
    }

    private void pullDrop(MotionEvent event) {
        float moveOffset = event.getRawY() - this.oldy;
        float moveStep = event.getRawY() - this.latesty;
        if (moveOffset < -10.0f) {
            this.mWindowSliding = true;
            this.mSlideUp = true;
        }
        WindowManager.LayoutParams lp = this.mWindow.getAttributes();
        int cal = caculateOffset(moveStep, moveOffset) * (-1);
        int offset = lp.y + cal;
        if (offset > this.orgy) {
            lp.y = offset;
        } else if (this.mDropDownEnable) {
            if (this.mSlideUp) {
                lp.y = (int) (lp.y - moveStep);
            } else {
                lp.y = (int) (this.orgy - moveOffset);
            }
            this.latesty = event.getRawY();
            this.mWindow.setFlags(512, 512);
        } else {
            lp.y = this.orgy;
        }
        this.mWindow.setAttributes(lp);
        if (cal != 0) {
            if (moveStep < -3.5f || moveStep > 0.0f) {
                this.latesty = event.getRawY();
            }
        }
    }

    private boolean hasNavigationGesture() {
        if (this.mContext != null) {
            int gesture = Settings.Secure.getInt(this.mContext.getContentResolver(), VigourTierWrap.NAVIGATION_GESTURE, -1);
            if (gesture > 0) {
                return true;
            }
            return false;
        }
        return false;
    }

    private void onBackDownAnimator() {
        int windowFrom = this.mWindow.getAttributes().y;
        int windowTo = this.originY;
        if (windowFrom == windowTo) {
            return;
        }
        if (windowFrom - windowTo < dropDownThreshold && this.mCloseOnSlideDown && this.mCloseOnTouchOutside && this.mCancelable) {
            dismissAnimator(windowFrom);
        } else {
            springBackAnimation(windowFrom, windowTo);
        }
    }

    private void dismissAnimator(int from) {
        this.mVelocityY = 0;
        if (this.mVelocityTracker != null) {
            this.mVelocityY = (int) Math.abs(this.mVelocityTracker.getYVelocity());
        }
        this.mVelocityY = this.mVelocityY > this.mMinVelocityY ? this.mVelocityY : 0;
        long duration = this.mSlideDismissDuration;
        float x1 = this.dx1;
        float y1 = this.dy1;
        float x2 = this.dx2;
        float y2 = this.dy2;
        if (this.mVelocity > 0) {
            duration = this.mFlingDuration;
            x1 = this.fx1;
            y1 = this.fy1;
            x2 = this.fx2;
            y2 = this.fy2;
        }
        final int to = (this.mWindow.getDecorView().getHeight() + this.mHoffset) * (-1);
        this.mStartTime = System.currentTimeMillis();
        final ValueAnimator valueAnimator = ValueAnimator.ofInt(new int[0]);
        PathInterpolator pathInterpolator1 = new PathInterpolator(x1, y1, x2, y2);
        valueAnimator.setIntValues(from, to);
        valueAnimator.setInterpolator(pathInterpolator1);
        valueAnimator.setDuration(duration);
        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: android.app.VivoDialogImpl.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                int value = ((Integer) animation.getAnimatedValue()).intValue();
                long time = System.currentTimeMillis() - VivoDialogImpl.this.mStartTime;
                int offset = (int) ((VivoDialogImpl.this.mVelocityY * time) / 1000.0f);
                if (VivoDialogImpl.this.mLayoutParams != null) {
                    VivoDialogImpl.this.mLayoutParams.y = (offset * (-1)) + value;
                    VivoDialogImpl.this.mWindow.setAttributes(VivoDialogImpl.this.mLayoutParams);
                }
                if (value <= to) {
                    VivoDialogImpl.this.mIsSlideDismiss = true;
                    VivoDialogImpl.this.mDialog.cancel();
                    valueAnimator.removeAllUpdateListeners();
                    VivoDialogImpl.this.mLayoutParams.y = VivoDialogImpl.this.originY;
                    VivoDialogImpl.this.mWindow.setAttributes(VivoDialogImpl.this.mLayoutParams);
                }
            }
        });
        valueAnimator.start();
        ValueAnimator floatAnimator = ValueAnimator.ofFloat(new float[0]);
        PathInterpolator floatInterpolator = new PathInterpolator(x1, y1, x2, y2);
        float fromDim = this.mWindow.getAttributes().dimAmount;
        floatAnimator.setFloatValues(fromDim, fromDim / 3.0f);
        floatAnimator.setInterpolator(floatInterpolator);
        floatAnimator.setDuration(duration);
        floatAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: android.app.VivoDialogImpl.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                VivoDialogImpl.this.mShouldRefreshDim = true;
                VivoDialogImpl.this.mWindow.setDimAmount(value);
            }
        });
        floatAnimator.start();
    }

    private void slideBackAnimation(int from, int to) {
        ValueAnimator valueAnimator = ValueAnimator.ofInt(new int[0]);
        PathInterpolator pathInterpolator1 = new PathInterpolator(0.25f, 1.0f, 0.25f, 1.0f);
        valueAnimator.setIntValues(from, to);
        valueAnimator.setInterpolator(pathInterpolator1);
        valueAnimator.setDuration(300L);
        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: android.app.VivoDialogImpl.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                int value = ((Integer) animation.getAnimatedValue()).intValue();
                VLog.d(VivoDialogImpl.TAG_SPRING, "onBackDownAnimator: " + value);
                if (VivoDialogImpl.this.mLayoutParams != null) {
                    VivoDialogImpl.this.mLayoutParams.y = value;
                    VivoDialogImpl.this.mWindow.setAttributes(VivoDialogImpl.this.mLayoutParams);
                }
            }
        });
        valueAnimator.start();
    }

    private void springBackAnimation(float from, float to) {
        if (this.mBoundSpring == null || (this.mBoundSpring != null && this.mBoundSpring.isAtRest())) {
            this.mBoundSpring = new Spring();
            this.mBoundSpring.setSpringConfig(new SpringConfig(this.mTension, this.mFriction));
            this.mBoundSpring.setCurrentValue(from);
            this.mBoundSpring.setEndValue(to);
            this.mBoundSpring.setVelocity(this.mVelocity);
            this.mStartTime = System.currentTimeMillis();
            this.mChoreographer.postFrameCallback(this.mFrameCallback);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doFameCallback(int value) {
        if (Looper.myLooper() == this.mHandler.getLooper()) {
            if (this.mLayoutParams != null && this.mAttachedWindow) {
                this.mLayoutParams.y = value;
                this.mWindow.setAttributes(this.mLayoutParams);
                return;
            }
            return;
        }
        VLog.d(TAG_SPRING, "post doFrameCallback to UI thread");
        Message msg = Message.obtain();
        msg.arg1 = value;
        this.mHandler.sendMessage(msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFrameCallbackMessage(int value) {
        if (this.mLayoutParams != null && this.mAttachedWindow) {
            this.mLayoutParams.y = value;
            this.mWindow.setAttributes(this.mLayoutParams);
        }
    }

    public void setWindowSlide(boolean enable) {
        this.windowSlideEnable = enable;
    }

    public void setCancelOnSlideDown(boolean enable) {
        this.mCloseOnSlideDown = enable;
    }

    public void setCancelOnTouchOutside(boolean enable) {
        this.mCloseOnTouchOutside = enable;
    }

    private boolean isSupportWindowSlide() {
        if (this.mWindow == null || this.mContext == null || !this.windowSlideEnable || this.mWindow.getAttributes().gravity != 80 || this.mWindow.getDecorView().getRootWindowInsets().isVisible(WindowInsets.Type.ime()) || this.mWindow.getAttributes().type == 2011) {
            return false;
        }
        if ((this.mPhoneHeight > 0 && this.mWindow.getDecorView().getHeight() > this.mPhoneHeight) || !this.isVivoRomStyle || !VivoThemeUtil.isVigourTheme(this.mContext) || (this.mDialog instanceof ProgressDialog) || (this.mDialog instanceof VivoClipboardGridDialog)) {
            return false;
        }
        VLog.d(TAG_SPRING, "is Suport Window Slide");
        return true;
    }

    public boolean isWindowSliding(MotionEvent event) {
        boolean sliding = false;
        if (this.mWindowSliding) {
            sliding = true;
        }
        if (event.getAction() == 1 || event.getAction() == 3) {
            this.mWindowSliding = false;
        }
        return sliding;
    }

    public void refreshWindowParams() {
        if (this.mWindow != null) {
            this.mLayoutParams = this.mWindow.getAttributes();
            this.originY = this.mLayoutParams.y;
        }
        this.mShowTime = System.currentTimeMillis();
        if (this.mContext != null && this.mWindow != null) {
            if (this.mFirstShow) {
                this.mFirstShow = false;
                this.mDimAmount = this.mWindow.getAttributes().dimAmount;
            } else if (this.mShouldRefreshDim) {
                this.mShouldRefreshDim = false;
                this.mWindow.setDimAmount(this.mDimAmount);
            }
        }
    }

    public void onAttachedToWindow() {
        this.mAttachedWindow = true;
    }

    public void onDetachedFromWindow() {
        this.mAttachedWindow = false;
    }

    public void updateCancelable(boolean cancelable) {
        this.mCancelable = cancelable;
    }

    private boolean isDownEventInDialog(MotionEvent event) {
        if (this.mContext != null && this.mWindow != null && event.getAction() == 0 && !isOutOfBounds(this.mContext, event)) {
            return true;
        }
        return false;
    }

    private boolean isOutOfBounds(Context context, MotionEvent event) {
        int x = (int) event.getX();
        int y = (int) event.getY();
        int slop = ViewConfiguration.get(context).getScaledWindowTouchSlop();
        View decorView = this.mWindow.getDecorView();
        return x < (-slop) || y < (-slop) || x > decorView.getWidth() + slop || y > decorView.getHeight() + slop;
    }

    private void initPhoneHeight() {
        int tempHeight;
        if (this.mContext == null || this.mPhoneHeight >= 0) {
            return;
        }
        WindowManager wm = (WindowManager) this.mContext.getSystemService("window");
        DisplayMetrics dm = new DisplayMetrics();
        wm.getDefaultDisplay().getMetrics(dm);
        Display dp = null;
        try {
            dp = this.mContext.getDisplay();
        } catch (Exception e) {
        }
        if (dp != null) {
            Point p = new Point();
            dp.getRealSize(p);
            tempHeight = (int) ((p.y * 2.2d) / 3.0d);
        } else {
            int tempHeight2 = dm.heightPixels;
            tempHeight = (int) (tempHeight2 * 0.7333333333333334d);
        }
        this.mPhoneHeight = tempHeight + 1;
    }

    public void disableSpringEffect(Window window) {
        View buttonPanel = window.findViewById(R.id.buttonPanel);
        try {
            if (buttonPanel != null) {
                if (buttonPanel instanceof ScrollView) {
                    ScrollView scrollview = (ScrollView) buttonPanel;
                    scrollview.setSpringEffect(false);
                }
            } else {
                View content = window.findViewById(R.id.content);
                if (content != null && (content instanceof ViewGroup)) {
                    ViewGroup cc = (ViewGroup) content;
                    View panel = cc.getChildAt(0);
                    if (panel != null && (panel instanceof ViewGroup)) {
                        ViewGroup group = (ViewGroup) panel;
                        int size = group.getChildCount();
                        int i = 0;
                        while (true) {
                            if (i < size) {
                                View v = group.getChildAt(i);
                                if (v == null || !(v instanceof ScrollView)) {
                                    i++;
                                } else {
                                    ScrollView scrollview2 = (ScrollView) v;
                                    scrollview2.setSpringEffect(false);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            VLog.d(TAG, "disableSpringEffect error: " + e.getMessage());
        }
    }

    public void updateContentMargin(Window window, Context context) throws Resources.NotFoundException {
        int bottomMargin;
        if (window != null && context != null) {
            if (isVigourStyle(context) || (this.mDialog instanceof ProgressDialog)) {
                String navigationGestureState = SystemProperties.get("qemu.hw.mainkeys");
                if ("1".equals(navigationGestureState)) {
                    bottomMargin = context.getResources().getDimensionPixelSize(51118574);
                } else {
                    bottomMargin = context.getResources().getDimensionPixelSize(51118573);
                }
                View panel = window.findViewById(R.id.package_label);
                if (panel != null) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) panel.getLayoutParams();
                    lp.bottomMargin = bottomMargin;
                    if ("tablet".equals(FtDeviceInfo.getDeviceType())) {
                        lp.topMargin = bottomMargin;
                    }
                    panel.setLayoutParams(lp);
                    if (!"1".equals(navigationGestureState)) {
                        panel.setElevation(24.0f);
                    }
                    window.getAttributes().y = 0;
                    this.originY = window.getAttributes().y;
                }
            }
        }
    }

    public boolean dismissDelayForShowAnimate(View decor, Handler handle, Runnable dismissAction) {
        if (!this.mIsSlideDismiss && decor != null && handle != null && dismissAction != null && decor.getTag() != null) {
            String tag = decor.getTag().toString();
            long delay = V_DISMISS_DELAY_DURATION;
            if (tag.toLowerCase().contains(V_DISMISS_DELAY)) {
                String[] tags = tag.split(":");
                if (tags.length > 1) {
                    try {
                        delay = Long.valueOf(tags[1]).longValue();
                    } catch (NumberFormatException e) {
                    } catch (Exception e2) {
                    }
                }
                VLog.d(TAG, "dismiss Delay delay:" + delay);
                decor.setTag(null);
                handle.postDelayed(dismissAction, Math.min(delay, 300L));
                return true;
            }
        }
        return false;
    }

    public boolean resetWindowAnimationsForInput(View decor, Window window, boolean showing) {
        if (this.mIsSlideDismiss) {
            this.mIsSlideDismiss = false;
            return false;
        }
        if (decor != null && window != null && decor.getTag() != null) {
            String tag = decor.getTag().toString();
            if (tag.toLowerCase().contains(V_ADJUST_ANIMATIONS) && !"tablet".equals(FtDeviceInfo.getDeviceType())) {
                if (this.mOriginWindowAnimations == 0) {
                    this.mOriginWindowAnimations = window.getAttributes().windowAnimations;
                }
                if (!showing) {
                    VLog.d(TAG, "reset show window animate mOriginWindowAnimations:" + this.mOriginWindowAnimations + " mInputAnimatins:" + this.mInputAnimatins);
                    window.setWindowAnimations(this.mInputAnimatins);
                } else if (decor != null && decor.getRootWindowInsets() != null && !decor.getRootWindowInsets().isVisible(WindowInsets.Type.ime()) && this.mOriginWindowAnimations != 0) {
                    VLog.d(TAG, "reset dismiss window animate mOriginWindowAnimations:" + this.mOriginWindowAnimations);
                    window.setWindowAnimations(this.mOriginWindowAnimations);
                    return true;
                }
            }
        }
        return false;
    }
}
