package com.vivo.multilands.springkit.waterslide;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import com.android.internal.app.VigourTierWrap;
import com.vivo.multilands.springkit.google.FlingAnimation;
import com.vivo.multilands.springkit.proxy.ViewProxy;
import com.vivo.multilands.springkit.scorller.ReboundOverScroller;
import com.vivo.multilands.springkit.scorller.ScrollerListener;
import com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase;
import com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimCancelListener;
import com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimEndListener;
import com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimUpdateListener;
import com.vivo.multilands.springkit.wrapper.FloatValueHolder;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;
import vivo.content.res.VivoThemeZipFile;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public abstract class WaterSlideAnimBase<T extends WaterSlideAnimBase<T>> {
    public static final int MSG_END = 1;
    private static final String TAG = "WaterSlideAnimBase";
    public static final String VERSION = "_v2.1.1.28_";
    volatile boolean canEndCallback;
    private float initX;
    private float initY;
    boolean isStartWithEdge;
    boolean isTouchEdgeX;
    boolean isTouchEdgeY;
    protected WaterSlideAnimBase<T>.AnimEndHandler mAnimEndHandler;
    ValueAnimator mAnimatorX;
    ValueAnimator mAnimatorY;
    final ArrayList<OnWaterSlideAnimCancelListener> mCancelListeners;

    @Deprecated
    private ContentObserver mContentObserver;
    final Context mContext;
    final float mDensity;
    float mEdgeBottom;
    float mEdgeLeft;
    float mEdgeRight;
    int mEdgeSize;
    ValueAnimator mEdgeSuctionAnimator;
    float mEdgeTop;
    final ArrayList<OnWaterSlideAnimEndListener> mEndListeners;
    FlingAnimation mFlingX;
    FlingAnimation mFlingY;
    boolean mInWaterSliding;
    int mInitHeight;
    int mInitWidth;
    int mInitX;
    int mInitY;
    boolean mIsEnabledEdgeResistance;
    boolean mIsEnabledEdgeSuction;
    WindowManager.LayoutParams mLayoutParams;
    float mMaxVelocity;
    float mMinEscapeVelocity;
    float mMinVelocity;
    int mMoveEdge;
    private float mNavigationBarHeight;
    float mOffsetX;
    float mOffsetY;
    ReboundOverScroller mReboundX;
    ReboundOverScroller mReboundY;
    View mRootView;
    private int mScreenH;
    ScrollerListener mScrollerListenerX;
    ScrollerListener mScrollerListenerY;
    float mSuctionMaxDist;
    boolean mSurfaceDraggingReady;
    float mTouchX;
    float mTouchY;
    final ArrayList<OnWaterSlideAnimUpdateListener> mUpdateListeners;
    FloatValueHolder mValueHolderX;
    FloatValueHolder mValueHolderY;
    VelocityTracker mVelocityTracker;
    ViewProxy mViewProxy;
    int mWindowH;
    WindowManager mWindowManager;
    int mWindowW;
    float mXVelocity;
    float mYVelocity;
    int x;
    int y;

    abstract void fling();

    abstract void initParams();

    abstract boolean isAnimFinished();

    abstract void rollBackInScreen();

    WaterSlideAnimBase(Context context, View rootView, WindowManager windowManager, int windowW, int windowH) {
        this(context, windowManager, windowW, windowH);
        this.mRootView = rootView;
        this.mViewProxy = new ViewProxy(rootView);
        if (this.mViewProxy.checkValid() && (rootView.getLayoutParams() instanceof WindowManager.LayoutParams)) {
            this.mLayoutParams = (WindowManager.LayoutParams) rootView.getLayoutParams();
            this.mSurfaceDraggingReady = true;
        }
    }

    WaterSlideAnimBase(Context context, WindowManager windowManager, int windowW, int windowH) {
        this.isTouchEdgeX = false;
        this.isTouchEdgeY = false;
        this.canEndCallback = true;
        this.mEndListeners = new ArrayList<>();
        this.mUpdateListeners = new ArrayList<>();
        this.mCancelListeners = new ArrayList<>();
        this.mIsEnabledEdgeResistance = true;
        this.mIsEnabledEdgeSuction = false;
        this.isStartWithEdge = false;
        this.mMoveEdge = -1;
        this.mSurfaceDraggingReady = false;
        this.mInitHeight = -1;
        this.mInitWidth = -1;
        this.mInWaterSliding = false;
        this.mAnimEndHandler = new AnimEndHandler();
        Log.d(TAG, "VERSION: _v2.1.1.28_");
        this.mContext = context;
        this.mWindowManager = windowManager;
        this.mWindowW = windowW;
        this.mWindowH = windowH;
        this.mDensity = this.mContext.getResources().getDisplayMetrics().density;
        this.mEdgeSize = (int) ((this.mDensity * 10.0f) + 0.5f);
        Log.d(TAG, "width: " + this.mWindowW + ", height: " + this.mWindowH + ", density: " + this.mDensity);
        getNavigationBarHeight();
        initScreenSize();
        initParams();
        this.mSuctionMaxDist = this.mDensity * 33.0f;
        this.mEdgeSuctionAnimator = new ValueAnimator();
        this.mEdgeSuctionAnimator.setDuration(220L).setInterpolator(new LinearInterpolator());
        this.mEdgeSuctionAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase$$ExternalSyntheticLambda0
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.m787x1de9af0d(valueAnimator);
            }
        });
    }

    /* renamed from: lambda$new$0$com-vivo-multilands-springkit-waterslide-WaterSlideAnimBase, reason: not valid java name */
    /* synthetic */ void m787x1de9af0d(ValueAnimator animation) {
        this.x = (int) (((Float) animation.getAnimatedValue()).floatValue() + 0.5f);
        animUpdateListenerInternal(this.x, this.y, 2);
    }

    public T setWindowSize(int windowW, int windowH) {
        this.mWindowW = windowW;
        this.mWindowH = windowH;
        Log.d(TAG, "width: " + this.mWindowW + ", height: " + this.mWindowH + ", density: " + this.mDensity);
        initParams();
        return this;
    }

    public T setScreenSize(float edgeLeft, float edgeTop, float edgeRight, float edgeBottom) {
        if (edgeLeft == edgeRight || edgeTop == edgeBottom) {
            throw new IllegalArgumentException("左右边界不可相同，上下边界不可相同");
        }
        if (edgeLeft > edgeRight) {
            edgeLeft = edgeRight;
            edgeRight = edgeLeft;
        }
        if (edgeTop > edgeBottom) {
            edgeTop = edgeBottom;
            edgeBottom = edgeTop;
        }
        this.mEdgeLeft = edgeLeft;
        this.mEdgeTop = edgeTop;
        this.mEdgeRight = edgeRight;
        this.mEdgeBottom = edgeBottom;
        unRegisterNavigationContentObserver();
        Log.d(TAG, "set sliding range:(" + this.mEdgeLeft + "-" + this.mEdgeTop + "-" + this.mEdgeRight + "-" + this.mEdgeBottom + ")");
        return this;
    }

    public T setEdgeSize(int edgeSizePd) {
        this.mEdgeSize = (int) ((edgeSizePd * this.mDensity) + 0.5f);
        return this;
    }

    public int getEdgeSize() {
        return (int) ((this.mEdgeSize / this.mDensity) + 0.5f);
    }

    public int getEdgeSizePx() {
        return this.mEdgeSize;
    }

    public T registerEdgeDragResistance() {
        this.mIsEnabledEdgeResistance = true;
        return this;
    }

    public T unregisterEdgeDragResistance() {
        this.mIsEnabledEdgeResistance = false;
        return this;
    }

    public boolean getEdgeDragResistanceStatus() {
        return this.mIsEnabledEdgeResistance;
    }

    public T registerEdgeDragSuction() {
        this.mIsEnabledEdgeSuction = true;
        return this;
    }

    public T unregisterEdgeDragSuction() {
        this.mIsEnabledEdgeSuction = false;
        return this;
    }

    public boolean getEdgeDragSuctionStatus() {
        return this.mIsEnabledEdgeSuction;
    }

    @Deprecated
    public T registerNavigationContentObserver() {
        this.mContentObserver = new ContentObserver(new Handler()) { // from class: com.vivo.multilands.springkit.waterslide.WaterSlideAnimBase.1
            @Override // android.database.ContentObserver
            public void onChange(boolean selfChange) {
                super.onChange(selfChange);
                WaterSlideAnimBase.this.getNavigationBarHeight();
                WaterSlideAnimBase.this.mEdgeBottom = WaterSlideAnimBase.this.mScreenH - WaterSlideAnimBase.this.mNavigationBarHeight;
            }
        };
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(VigourTierWrap.NAVIGATION_GESTURE), true, this.mContentObserver);
        return this;
    }

    @Deprecated
    public T unRegisterNavigationContentObserver() {
        if (this.mContentObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mContentObserver);
            this.mContentObserver = null;
        }
        return this;
    }

    public T addEndListener(OnWaterSlideAnimEndListener listener) {
        if (!this.mEndListeners.contains(listener)) {
            this.mEndListeners.add(listener);
        }
        return this;
    }

    public T removeEndListener(OnWaterSlideAnimEndListener listener) {
        WaterSlideUtils.removeEntry(this.mEndListeners, listener);
        return this;
    }

    public T addUpdateListener(OnWaterSlideAnimUpdateListener listener) {
        if (!this.mUpdateListeners.contains(listener)) {
            this.mUpdateListeners.add(listener);
        }
        return this;
    }

    public T removeUpdateListener(OnWaterSlideAnimUpdateListener listener) {
        WaterSlideUtils.removeEntry(this.mUpdateListeners, listener);
        return this;
    }

    public T addCancelListener(OnWaterSlideAnimCancelListener listener) {
        if (!this.mCancelListeners.contains(listener)) {
            this.mCancelListeners.add(listener);
        }
        return this;
    }

    public T removeCancelListener(OnWaterSlideAnimCancelListener listener) {
        WaterSlideUtils.removeEntry(this.mCancelListeners, listener);
        return this;
    }

    public void touchListenerInitiator(MotionEvent event, boolean isSinglePointer) {
        int action = event.getActionMasked();
        if (action == 0) {
            cancel();
        }
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        }
        if (isSinglePointer) {
            MotionEvent newEvent = MotionEvent.obtain(event.getDownTime(), event.getEventTime(), event.getAction(), event.getRawX(), event.getRawY(), event.getMetaState());
            this.mVelocityTracker.addMovement(newEvent);
        }
        this.mTouchX = event.getRawX();
        this.mTouchY = event.getRawY();
        Log.d(TAG, "touchListenerInitiator: " + this.mTouchX + ", " + this.mTouchY);
    }

    public void touchListenerActionDown(float offsetX, float offsetY) {
        Log.d(TAG, ">>> ACTION_DOWN");
        Log.d(TAG, "sliding range:(" + this.mEdgeLeft + "-" + this.mEdgeTop + "-" + this.mEdgeRight + "-" + this.mEdgeBottom + ")");
        if (this.mSurfaceDraggingReady) {
            if (!this.mInWaterSliding) {
                this.mInitX = this.mLayoutParams.x;
                this.mInitY = this.mLayoutParams.y;
            }
            this.mInitHeight = this.mLayoutParams.height;
            this.mInitWidth = this.mLayoutParams.width;
            this.mViewProxy.createRootWindowAnimationLeash();
            this.mInWaterSliding = true;
        }
        this.mOffsetX = offsetX;
        this.mOffsetY = offsetY;
        Log.d(TAG, "Offset: " + this.mOffsetX + ", " + this.mOffsetY);
        this.x = (int) ((this.mTouchX - this.mOffsetX) + 0.5f);
        this.y = (int) ((this.mTouchY - this.mOffsetY) + 0.5f);
        if (this.mIsEnabledEdgeSuction) {
            if (this.x > ((int) ((this.mEdgeRight - this.mWindowW) + 0.5f)) / 2) {
                this.isStartWithEdge = Math.abs(this.x - ((int) (((this.mEdgeRight - ((float) this.mEdgeSize)) - ((float) this.mWindowW)) + 0.5f))) <= 1;
                this.mMoveEdge = 1;
                Log.d(TAG, "EdgeSuction -- Right");
            } else {
                this.isStartWithEdge = Math.abs(this.x - ((int) ((this.mEdgeLeft + ((float) this.mEdgeSize)) + 0.5f))) <= 1;
                this.mMoveEdge = 0;
                Log.d(TAG, "EdgeSuction -- Left");
            }
        }
        Log.d(TAG, "window current position: (" + this.x + ", " + this.y + ")");
        Log.d(TAG, ">>> ACTION_MOVE");
    }

    public void touchListenerActionMove() {
        this.x = (int) ((this.mTouchX - this.mOffsetX) + 0.5f);
        this.y = (int) ((this.mTouchY - this.mOffsetY) + 0.5f);
        Log.d(TAG, "touchListenerActionMove: " + this.x + ", " + this.y);
        if (this.mIsEnabledEdgeResistance) {
            touchEdgeOverScroll();
        }
        if (this.mIsEnabledEdgeSuction) {
            if (this.isStartWithEdge) {
                if (this.mMoveEdge == 0) {
                    edgeSuction(this.x, this.mEdgeLeft + this.mEdgeSize);
                } else if (this.mMoveEdge == 1) {
                    edgeSuction(this.x, (this.mEdgeRight - this.mEdgeSize) - this.mWindowW);
                }
            }
            if (this.mEdgeSuctionAnimator != null && this.mEdgeSuctionAnimator.isRunning()) {
                this.mEdgeSuctionAnimator.setFloatValues(((Float) this.mEdgeSuctionAnimator.getAnimatedValue()).floatValue(), this.x);
                return;
            } else {
                animUpdateListenerInternal(this.x, this.y, 2);
                return;
            }
        }
        animUpdateListenerInternal(this.x, this.y, 2);
    }

    public void touchListenerActionUp() {
        Log.d(TAG, ">>> ACTION_UP");
        if (this.mVelocityTracker == null) {
            return;
        }
        this.mVelocityTracker.computeCurrentVelocity(1000, this.mMaxVelocity);
        this.mXVelocity = WaterSlideUtils.clampMag(this.mVelocityTracker.getXVelocity(), this.mMinVelocity, this.mMaxVelocity);
        this.mYVelocity = WaterSlideUtils.clampMag(this.mVelocityTracker.getYVelocity(), this.mMinVelocity, this.mMaxVelocity);
        Log.d(TAG, "mXVelocity: " + this.mXVelocity + ", mYVelocity: " + this.mYVelocity);
        this.canEndCallback = true;
        if ((this.mXVelocity * this.mXVelocity) + (this.mYVelocity * this.mYVelocity) > this.mMinEscapeVelocity * this.mMinEscapeVelocity) {
            Log.d(TAG, "fling start!");
            fling();
        } else {
            Log.d(TAG, "rollback start!");
            rollBackInScreen();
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
    }

    private void touchEdgeOverScroll() {
        if (this.x < ((int) (this.mEdgeLeft + 0.5f))) {
            if (!this.isTouchEdgeX) {
                this.isTouchEdgeX = true;
                this.initX = this.mTouchX;
                Log.d(TAG, "edge over scroll > LEFT");
            }
            overScroll(this.mTouchX, this.initX, 0);
        } else if (this.x > ((int) ((this.mEdgeRight - this.mWindowW) + 0.5f))) {
            if (!this.isTouchEdgeX) {
                this.isTouchEdgeX = true;
                this.initX = this.mTouchX;
                Log.d(TAG, "edge over scroll > RIGHT");
            }
            overScroll(this.mTouchX, this.initX, 1);
        } else {
            this.isTouchEdgeX = false;
        }
        if (this.y < ((int) (this.mEdgeTop + 0.5f))) {
            if (!this.isTouchEdgeY) {
                this.isTouchEdgeY = true;
                this.initY = this.mTouchY;
                Log.d(TAG, "edge over scroll > TOP");
            }
            overScroll(this.mTouchY, this.initY, 2);
            return;
        }
        if (this.y > ((int) ((this.mEdgeBottom - this.mWindowH) + 0.5f))) {
            if (!this.isTouchEdgeY) {
                this.isTouchEdgeY = true;
                this.initY = this.mTouchY;
                Log.d(TAG, "edge over scroll > BOTTOM");
            }
            overScroll(this.mTouchY, this.initY, 3);
            return;
        }
        this.isTouchEdgeY = false;
    }

    private void overScroll(float curPos, float initPos, int direction) {
        float maxDis;
        if (curPos == initPos) {
            return;
        }
        float dis = curPos - initPos;
        if (direction == 0) {
            maxDis = Math.abs(initPos - this.mEdgeLeft);
        } else if (direction == 1) {
            maxDis = Math.abs(initPos - this.mEdgeRight);
        } else if (direction == 2) {
            maxDis = Math.abs(initPos - this.mEdgeTop);
        } else {
            float maxDis2 = this.mEdgeBottom;
            maxDis = Math.abs(initPos - maxDis2);
        }
        if (maxDis != 0.0f) {
            float damping = (((float) Math.pow(Math.abs(dis) / maxDis, 2.0d)) * 0.0f) + 2.0f;
            float dis2 = dis / damping;
            if (direction == 0 || direction == 1) {
                this.x = (int) (((initPos + dis2) - this.mOffsetX) + 0.5f);
            } else if (direction == 2) {
                this.y = (int) (((initPos + dis2) - this.mOffsetY) + 0.5f);
            } else {
                this.y = (int) (((initPos + dis2) - this.mOffsetY) + 0.5f);
            }
            Log.d(TAG, "overScroll after: " + this.x + ", " + this.y);
        }
    }

    void edgeSuction(float curPos, float initPos) {
        if (curPos == initPos) {
            return;
        }
        float dis = curPos - initPos;
        if (this.mMoveEdge == 0) {
            if (dis < 0.0f) {
                return;
            }
        } else if (this.mMoveEdge == 1 && dis > 0.0f) {
            return;
        }
        float damping = (((float) Math.pow(Math.abs(dis) / this.mSuctionMaxDist, 2.0d)) * 0.0f) + 2.0f;
        this.x = (int) (initPos + (dis / damping) + 0.5f);
        if (this.mMoveEdge == 0) {
            if (this.x > ((int) (this.mSuctionMaxDist + initPos + 0.5f))) {
                this.isStartWithEdge = false;
                this.mEdgeSuctionAnimator.setFloatValues(this.x, (this.mTouchX - this.mOffsetX) + 0.5f);
                this.mEdgeSuctionAnimator.start();
                return;
            }
            return;
        }
        if (this.mMoveEdge == 1 && this.x < ((int) ((initPos - this.mSuctionMaxDist) + 0.5f))) {
            this.isStartWithEdge = false;
            this.mEdgeSuctionAnimator.setFloatValues(this.x, (this.mTouchX - this.mOffsetX) + 0.5f);
            this.mEdgeSuctionAnimator.start();
        }
    }

    void animEndListenerInternal(boolean canceled) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (this.mSurfaceDraggingReady && this.mInWaterSliding) {
            this.mViewProxy.destroyRootWindowAnimationLeash();
            this.mInWaterSliding = false;
        }
        for (int i = 0; i < this.mEndListeners.size(); i++) {
            if (this.mEndListeners.get(i) != null) {
                this.mEndListeners.get(i).onEnd(canceled);
            }
        }
        WaterSlideUtils.removeNullEntries(this.mEndListeners);
        this.canEndCallback = false;
        Log.d(TAG, "anim end!");
    }

    void animUpdateListenerInternal(int x, int y, int type) {
        Log.d(TAG, "animUpdateListenerInternal: " + x + ", " + y + ", " + type);
        for (int i = 0; i < this.mUpdateListeners.size(); i++) {
            if (this.mUpdateListeners.get(i) != null) {
                this.mUpdateListeners.get(i).onUpdate(x, y, type);
            }
        }
        WaterSlideUtils.removeNullEntries(this.mUpdateListeners);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getNavigationBarHeight() {
        Resources rs;
        int navigationBarId;
        this.mNavigationBarHeight = 0.0f;
        if (isNotVirtualGesture() && (navigationBarId = (rs = this.mContext.getResources()).getIdentifier("navigation_bar_height", "dimen", VivoThemeZipFile.PKG_ANDROID)) > 0) {
            this.mNavigationBarHeight = rs.getDimensionPixelSize(navigationBarId);
        }
        Log.d(TAG, "NavigationBarHeight: " + this.mNavigationBarHeight);
    }

    private boolean isNotVirtualGesture() {
        return Settings.Secure.getInt(this.mContext.getContentResolver(), VigourTierWrap.NAVIGATION_GESTURE, 0) == 0;
    }

    private void initScreenSize() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        if (this.mWindowManager == null) {
            this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        }
        this.mWindowManager.getDefaultDisplay().getRealMetrics(displayMetrics);
        int screenW = displayMetrics.widthPixels;
        this.mScreenH = displayMetrics.heightPixels;
        if (isPortrait()) {
            if (screenW > this.mScreenH) {
                screenW = this.mScreenH;
                this.mScreenH = screenW;
            }
        } else if (screenW < this.mScreenH) {
            screenW = this.mScreenH;
            this.mScreenH = screenW;
        }
        this.mEdgeLeft = 0.0f;
        this.mEdgeTop = 0.0f;
        this.mEdgeRight = screenW;
        this.mEdgeBottom = this.mScreenH - this.mNavigationBarHeight;
        Log.d(TAG, "init sliding range:(" + this.mEdgeLeft + "-" + this.mEdgeTop + "-" + this.mEdgeRight + "-" + this.mEdgeBottom + ")");
    }

    private boolean isPortrait() {
        Display display;
        int rotation = 0;
        if (this.mWindowManager != null && (display = this.mWindowManager.getDefaultDisplay()) != null) {
            rotation = display.getRotation();
        }
        return rotation == 0 || rotation == 2;
    }

    private class AnimEndHandler extends Handler {
        private AnimEndHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            super.handleMessage(msg);
            switch (msg.what) {
                case 1:
                    if (WaterSlideAnimBase.this.isAnimFinished() && WaterSlideAnimBase.this.canEndCallback) {
                        WaterSlideAnimBase.this.animEndListenerInternal(false);
                        break;
                    }
                    break;
            }
        }
    }

    public T cancel() {
        Iterator<OnWaterSlideAnimCancelListener> it = this.mCancelListeners.iterator();
        while (it.hasNext()) {
            OnWaterSlideAnimCancelListener l = it.next();
            if (l != null) {
                l.onCancel();
            }
        }
        return this;
    }

    public boolean updateViewLayout(View rootView, WindowManager.LayoutParams lp) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (this.mSurfaceDraggingReady) {
            if (!this.mInWaterSliding) {
                return false;
            }
            if (lp.height != this.mInitHeight || lp.width != this.mInitWidth) {
                throw new IllegalStateException("It's not allowed to change the height or width of a float window during waterSlideAnimation when using surface approach! If you do need a size change, use legacy constructors.");
            }
            this.mViewProxy.updateWindowAnimationLeashPosition(this.x - this.mInitX, this.y - this.mInitY);
            return true;
        }
        if (this.mWindowManager == null) {
            return false;
        }
        this.mWindowManager.updateViewLayout(rootView, lp);
        return true;
    }
}
