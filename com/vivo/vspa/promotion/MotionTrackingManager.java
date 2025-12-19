package com.vivo.vspa.promotion;

import android.app.ActivityThread;
import android.app.Application;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.Trace;
import android.util.ArraySet;
import android.util.DisplayMetrics;
import android.util.Pair;
import android.util.SparseArray;
import android.view.Choreographer;
import android.view.InputEvent;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewRootImpl;
import android.view.VivoViewImpl;
import android.view.VivoViewRootImplImpl;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import com.vivo.framework.vperf.VivoScrollOptimizer;
import com.vivo.vspa.VspaManager;
import com.vivo.vspa.loadaware.SlideIdentify;
import java.io.PrintWriter;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.function.Consumer;
import vivo.app.springkit.utils.VivoUtils;

/* loaded from: classes.dex */
public class MotionTrackingManager {
    static final float BIG_ENOUGH_THRESHOLD = 0.25f;
    static final int MAX_DISTANCE_REASONABLE_VALUE = 1;
    static final long MAX_EFF_FRAME_INTERVAL_MS = 50;
    static final int MIN_EMPTY_STATE_COUNT = 3;
    static final float MM_PER_INCH = 25.4f;
    public static final int MOTION_STATE_ACTIVE = 1;
    public static final int MOTION_STATE_ANIMATION = 8;
    public static final int MOTION_STATE_FLING = 4;
    public static final int MOTION_STATE_IDLE = 0;
    private static final SparseArray<String> MOTION_STATE_NAMES;
    public static final int MOTION_STATE_SCROLL = 2;
    private static final int MSG_END_MOTION_IFNEEDED = 5;
    private static final int MSG_RELEASE_MOTION_STATUS = 4;
    private static final int MSG_SET_FLING_END = 2;
    private static final int MSG_UPDATE_ANIMATION_STATUS = 3;
    private static final int MSG_UPDATE_FLING_STATUS = 1;
    private static final int MSG_UPDATE_SCROLL_STATUS = 0;
    static final float NANOS_TO_SECOND = 1.0E9f;
    static final String TAG = "MotionTrackingManager";
    public static final int TRACKING_MODE_CUSTOM = 256;
    public static final int TRACKING_MODE_DEFAULT = 263;
    public static final int TRACKING_MODE_DIRTY = 8;
    public static final int TRACKING_MODE_DISABLE = 0;
    public static final int TRACKING_MODE_HWUI = 1;
    public static final int TRACKING_MODE_NONE = -1;
    public static final int TRACKING_MODE_SCROLLER = 4;
    public static final int TRACKING_MODE_SCROLLTO = 2048;
    public static final int TRACKING_MODE_TOUCH = 2;
    public static final int TRACKING_MODE_TOUCH_FORCE = 512;
    public static final int TRACKING_MODE_VIEW_INTF = 1024;
    private static Thread mMainThread;
    private static final ArrayList<MotionTrackingManager> sActiveTrackingManagers;
    private static int sDebugMode;
    static int sDisplaySize;
    static final ThreadLocal<FrameInfo> sFrameInfo;
    static float sPixelSize;
    static int sScreenHeight;
    private static final SparseArray<SurfaceView> sSurfaceViewList;
    private HwuiTrackingInfo mHwuiTrackingInfo;
    private InputEvent mLastInputEvent;
    private View mScrollView;
    private VivoViewRootImplImpl mViewRootImpl;
    static final boolean ENABLE_MOTION_TRACKING = SystemProperties.getBoolean("persist.enable.promotion_motion_tracking", true);
    static final long MOTION_EVENT_TIME_OUT_NANOS = Duration.ofSeconds(5).toNanos();
    static final long MIN_FRAME_INTERVAL_NANOS = Duration.ofMillis(2).toNanos();
    private static final SparseArray<String> TRACKING_MODE_NAMES = new SparseArray<>();
    private final PromotionManager mPromotionManager = PromotionManager.getInstance();
    private String mMotionStateTraceName = "MotionState - ";
    private String mMotionVelocityTraceName = "MotionVelocity - ";
    private int mTrackingMode = -1;
    private int mEmptyDistanceCount = 0;
    private int mEmptyDiffRectCount = 0;
    private int mCurrSlidingDistance = 0;
    private RectF mCurrAnimationDiffRect = new RectF();
    private int mMotionStatus = 0;
    private long mLastTouchTimeNanos = 0;
    private int mLastVelocityMMPerSecond = 0;
    private boolean mIsActive = false;
    private Handler mMainHandler = new MyHandler(Looper.getMainLooper(), this);
    private TouchTrackingInfo mTouchTrackingInfo = new TouchTrackingInfo();
    private ScrollerTrackingInfo mScrollerTrackingInfo = new ScrollerTrackingInfo();
    private CustomTrackingInfo mCustomTrackingInfo = new CustomTrackingInfo();

    static {
        TRACKING_MODE_NAMES.put(0, "Disable");
        TRACKING_MODE_NAMES.put(1, "HwuiNodeRect");
        TRACKING_MODE_NAMES.put(2, "Touch");
        TRACKING_MODE_NAMES.put(4, "OverScroller");
        TRACKING_MODE_NAMES.put(8, "DirtyCollector");
        TRACKING_MODE_NAMES.put(256, "CustomMode");
        TRACKING_MODE_NAMES.put(512, "TouchForceOpen");
        TRACKING_MODE_NAMES.put(1024, "ViewInterface");
        TRACKING_MODE_NAMES.put(2048, "ViewScrollTo");
        MOTION_STATE_NAMES = new SparseArray<>();
        MOTION_STATE_NAMES.put(0, "idle");
        MOTION_STATE_NAMES.put(1, "active");
        MOTION_STATE_NAMES.put(2, "scroll");
        MOTION_STATE_NAMES.put(4, "fling");
        MOTION_STATE_NAMES.put(8, "animation");
        sActiveTrackingManagers = new ArrayList<>();
        sSurfaceViewList = new SparseArray<>();
        mMainThread = Looper.getMainLooper().getThread();
        sDebugMode = -1;
        sDisplaySize = 0;
        sScreenHeight = 0;
        sPixelSize = 0.0f;
        sFrameInfo = new ThreadLocal<FrameInfo>() { // from class: com.vivo.vspa.promotion.MotionTrackingManager.1
            /* JADX INFO: Access modifiers changed from: protected */
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.lang.ThreadLocal
            public FrameInfo initialValue() {
                return new FrameInfo();
            }
        };
        setComponentCallbacks();
        updateDensity();
    }

    static class FrameInfo {
        long currDurationNanos = 0;
        long lastFrameTimeNanos = 0;
        long lastMoveTimeNanos = 0;
        long markLastMoveTimeNanos = 0;
        long lastVsyncId = 0;
        long frameIntervalNanos = 0;
        int moveEventCount = 0;
        boolean isDurationUpdated = false;
        boolean isScrollerFlingStart = false;
        boolean isMoveEventExecuted = false;
        boolean isNeedNanoTimestamp = false;

        FrameInfo() {
        }
    }

    public MotionTrackingManager(VivoViewRootImplImpl viewRootImpl) {
        this.mViewRootImpl = viewRootImpl;
        this.mHwuiTrackingInfo = new HwuiTrackingInfo(viewRootImpl, this);
    }

    public void initialize() {
        if (!ENABLE_MOTION_TRACKING) {
            return;
        }
        this.mMotionStateTraceName += ((Object) this.mViewRootImpl.getTitle());
        this.mMotionVelocityTraceName += ((Object) this.mViewRootImpl.getTitle());
        updateActiveManagers(this, true);
        updateConfig();
        this.mIsActive = true;
    }

    public static void dispatchAppConfig() {
        if (ENABLE_MOTION_TRACKING && mMainThread == Thread.currentThread()) {
            forEachMotionTrackingManager(new Consumer() { // from class: com.vivo.vspa.promotion.MotionTrackingManager$$ExternalSyntheticLambda3
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    ((MotionTrackingManager) obj).updateConfig();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateConfig() {
        String[] nameList = this.mViewRootImpl.getTitle().toString().split(VivoRemoteClipConstans.UNIX_SEPARATOR, 2);
        if (nameList != null && nameList.length > 0) {
            String actName = nameList[nameList.length - 1];
            String value = VspaManager.getInstance().getConfigByActivityName(VspaManager.KEY_MOTION_TRACKING_MODE, actName);
            if (value != null) {
                if (value.startsWith("0x") || value.startsWith("0X")) {
                    this.mTrackingMode = Integer.parseInt(value.substring(2), 16);
                } else {
                    this.mTrackingMode = Integer.parseInt(value);
                }
            }
            String value2 = VspaManager.getInstance().getConfigByActivityName(VspaManager.KEY_HWUI_IGNORE_VIEW, actName);
            if (value2 != null) {
                this.mHwuiTrackingInfo.mIgnoreViewNameList.addAll(Arrays.asList(value2.split("\\|")));
            }
            String value3 = VspaManager.getInstance().getConfigByActivityName(VspaManager.KEY_TOUCH_SCROLL_VIEW, actName);
            if (value3 != null) {
                this.mTouchTrackingInfo.mScrollViewNameList.addAll(Arrays.asList(value3.split("\\|")));
            }
        }
    }

    public int getMotionTrackingMode() {
        if (!ENABLE_MOTION_TRACKING || !this.mIsActive) {
            return 0;
        }
        if (sDebugMode != -1) {
            return sDebugMode;
        }
        if (this.mTrackingMode != -1) {
            return this.mTrackingMode;
        }
        return 0;
    }

    public boolean isModeEnabled(int mode) {
        return (getMotionTrackingMode() & mode) != 0;
    }

    public boolean isDebug() {
        return this.mPromotionManager.isDebug();
    }

    public boolean getMotionStatus(int stateMark) {
        return (this.mMotionStatus & stateMark) != 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateScrollStatus(boolean status) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (getMotionStatus(2) != status) {
            if (status) {
                this.mMotionStatus |= 2;
            } else {
                this.mMotionStatus &= -3;
                updateSlidingVelocity(0.0f);
            }
            this.mViewRootImpl.getFrameRequestManager().onScrollStatusChanged(status);
            this.mViewRootImpl.getVivoDragManager().onStateChange(2, status);
            FrameInfo info = sFrameInfo.get();
            if (info != null && this.mViewRootImpl.getViewRootImpl() != null && this.mLastInputEvent != null) {
                long firstEventTimeNanos = System.nanoTime() - (SystemClock.uptimeNanos() - this.mLastInputEvent.getEventTimeNanos());
                SlideIdentify.getInstance().onScrollStatusChanged(status, this.mViewRootImpl.getViewRootImpl(), this.mScrollView, info.frameIntervalNanos, Math.abs(this.mLastVelocityMMPerSecond), firstEventTimeNanos);
            }
            DataCollector.getInstance().onSliding(true, status);
            Trace.traceCounter(8L, this.mMotionStateTraceName, this.mMotionStatus);
        }
    }

    private void updateFlingStatus(boolean status) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        updateFlingStatus(status, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFlingStatus(boolean status, boolean releaseRequest) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (getMotionStatus(4) != status) {
            if (status) {
                this.mMotionStatus |= 4;
                this.mMainHandler.removeMessages(2);
                this.mMainHandler.sendEmptyMessageDelayed(2, MOTION_EVENT_TIME_OUT_NANOS);
                this.mHwuiTrackingInfo.setDirtyCollectorEnabled(false);
            } else {
                this.mMotionStatus &= -5;
                updateSlidingVelocity(0.0f);
                this.mMainHandler.removeMessages(2);
                sFrameInfo.get().moveEventCount = 0;
                this.mHwuiTrackingInfo.setDirtyCollectorEnabled(true);
            }
            this.mViewRootImpl.getFrameRequestManager().onFlingStatusChanged(status, releaseRequest);
            this.mViewRootImpl.getVivoDragManager().onStateChange(4, status);
            FrameInfo info = sFrameInfo.get();
            if (info != null && this.mViewRootImpl.getViewRootImpl() != null) {
                SlideIdentify.getInstance().onFlingStatusChanged(status, this.mViewRootImpl.getViewRootImpl(), this.mScrollView, info.frameIntervalNanos, Math.abs(this.mLastVelocityMMPerSecond), (getMotionTrackingMode() & 1024) != 0);
            }
            DataCollector.getInstance().onSliding(false, status);
            Trace.traceCounter(8L, this.mMotionStateTraceName, this.mMotionStatus);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAnimationStatus(boolean status) {
        if (getMotionStatus(8) != status) {
            if (status) {
                this.mMotionStatus = 8 | this.mMotionStatus;
            } else {
                this.mMotionStatus &= -9;
                updateAnimationDiffRect(new RectF());
            }
            ViewRootImpl viewRoot = this.mViewRootImpl.getViewRootImpl();
            this.mViewRootImpl.getFrameRequestManager().onAnimationStatusChanged(status, this, viewRoot.getWidth(), viewRoot.getHeight());
            Trace.traceCounter(8L, this.mMotionStateTraceName, this.mMotionStatus);
        }
    }

    private void updateSlidingVelocity(float velocity) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        int velocityMMPerSecond = (int) (sPixelSize * velocity);
        if (PromotionManager.getInstance().isScrollInvalidate() && velocityMMPerSecond > 5 && this.mScrollView != null) {
            this.mScrollView.invalidate();
        }
        this.mViewRootImpl.getFrameRequestManager().addScrollVelocity(getMotionStatus(4), velocityMMPerSecond);
        VivoScrollOptimizer.setVelocity(velocity);
        SlideIdentify.getInstance().updateSlidingVelocity(this.mViewRootImpl.getTitle().toString(), Math.abs(velocityMMPerSecond));
        DataCollector.getInstance().setVelocity(velocityMMPerSecond, sFrameInfo.get().currDurationNanos);
        DataCollector.getInstance().setSmoothTime(velocity, this.mCurrSlidingDistance, sFrameInfo.get().currDurationNanos, velocityMMPerSecond);
        Trace.traceCounter(8L, this.mMotionVelocityTraceName, velocityMMPerSecond);
        if (isDebug()) {
            VLog.d(TAG, String.format("velocity_mm/s=%d, pixelSize=%f", Integer.valueOf(velocityMMPerSecond), Float.valueOf(sPixelSize)));
        }
    }

    public void updateDirtyProportion(float proportion) {
        this.mViewRootImpl.getFrameRequestManager().updateDirtyProportion(proportion);
        if (isDebug()) {
            Trace.traceBegin(8L, "MotionDirty: " + proportion);
            Trace.traceEnd(8L);
        }
    }

    public void updateAnimationDiffRect(RectF rect) {
        this.mCurrAnimationDiffRect.set(rect);
        if (!isEmptyRectF(this.mCurrAnimationDiffRect)) {
            postUpdateAnimationStatus(true);
            this.mEmptyDiffRectCount = 0;
        }
    }

    public void postUpdateScrollStatus(boolean z) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (getMotionStatus(2) != z) {
            if (mMainThread == Thread.currentThread()) {
                this.mMainHandler.removeMessages(0);
                updateScrollStatus(z);
            } else {
                Message messageObtainMessage = this.mMainHandler.obtainMessage(0);
                messageObtainMessage.arg1 = z ? 1 : 0;
                this.mMainHandler.sendMessage(messageObtainMessage);
            }
        }
    }

    private void postUpdateFlingStatus(boolean status) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        postUpdateFlingStatus(status, true);
    }

    public void postUpdateFlingStatus(boolean z, boolean z2) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (getMotionStatus(4) != z) {
            if (mMainThread == Thread.currentThread()) {
                this.mMainHandler.removeMessages(1);
                updateFlingStatus(z, z2);
            } else {
                Message messageObtainMessage = this.mMainHandler.obtainMessage(1);
                messageObtainMessage.arg1 = z ? 1 : 0;
                messageObtainMessage.arg2 = z2 ? 1 : 0;
                this.mMainHandler.sendMessage(messageObtainMessage);
            }
        }
    }

    public void postUpdateAnimationStatus(boolean z) {
        if (getMotionStatus(8) != z) {
            if (mMainThread == Thread.currentThread()) {
                this.mMainHandler.removeMessages(3);
                updateAnimationStatus(z);
            } else {
                Message messageObtainMessage = this.mMainHandler.obtainMessage(3);
                messageObtainMessage.arg1 = z ? 1 : 0;
                this.mMainHandler.sendMessage(messageObtainMessage);
            }
        }
    }

    public boolean isMainThread() {
        return mMainThread == Thread.currentThread();
    }

    public void onWindowVisibilityChanged(boolean visible) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (!visible) {
            setMotionEnd();
            this.mHwuiTrackingInfo.setDirtyCollectorEnabled(true);
        }
    }

    public void release() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        this.mIsActive = false;
        setMotionEnd();
        updateActiveManagers(this, false);
        this.mMainHandler.removeCallbacksAndMessages(null);
        this.mHwuiTrackingInfo.setDirtyCollectorEnabled(false);
    }

    public void setMotionEnd() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        postUpdateScrollStatus(false);
        postUpdateFlingStatus(false, true);
        postUpdateAnimationStatus(false);
        this.mHwuiTrackingInfo.removeAllListener();
        this.mScrollView = null;
    }

    private static class MyHandler extends Handler {
        private final WeakReference<MotionTrackingManager> mWeakManager;

        MyHandler(Looper looper, MotionTrackingManager manager) {
            super(looper);
            this.mWeakManager = new WeakReference<>(manager);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            boolean releaseRequest;
            MotionTrackingManager manager = this.mWeakManager.get();
            if (manager == null) {
            }
            switch (msg.what) {
                case 0:
                    releaseRequest = msg.arg1 != 0;
                    boolean status = releaseRequest;
                    manager.updateScrollStatus(status);
                    break;
                case 1:
                    boolean status2 = msg.arg1 != 0;
                    releaseRequest = msg.arg2 != 0;
                    manager.updateFlingStatus(status2, releaseRequest);
                    break;
                case 2:
                    manager.updateFlingStatus(false, true);
                    break;
                case 3:
                    releaseRequest = msg.arg1 != 0;
                    boolean status3 = releaseRequest;
                    manager.updateAnimationStatus(status3);
                    break;
                case 4:
                    manager.release();
                    break;
                case 5:
                    FrameInfo info = MotionTrackingManager.sFrameInfo.get();
                    if (!manager.mIsActive || (!Choreographer.getInstance().hasDoFrameWaitExec() && info.lastVsyncId == Choreographer.getInstance().getVsyncId())) {
                        manager.setMotionEnd();
                        PromotionManager.getInstance().updateNextVSyncRate();
                        break;
                    } else if (manager.mMotionStatus != 0 && !manager.mMainHandler.hasMessages(5)) {
                        manager.mMainHandler.sendEmptyMessageDelayed(5, Math.min(info.frameIntervalNanos / 1000000, MotionTrackingManager.MAX_EFF_FRAME_INTERVAL_MS));
                        break;
                    }
                    break;
            }
        }
    }

    public boolean isActive() {
        return this.mIsActive && this.mViewRootImpl.isVisible() && System.nanoTime() - this.mLastTouchTimeNanos < MOTION_EVENT_TIME_OUT_NANOS;
    }

    public void addVelocityIfNeeded(float velocity, int distance, int mode) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (velocity == 0.0f || distance == 0) {
            return;
        }
        this.mLastVelocityMMPerSecond = (int) (sPixelSize * velocity);
        if (!getMotionStatus(2)) {
            int moveEventCount = sFrameInfo.get().moveEventCount;
            if (onTouchEventDuring(this.mLastInputEvent) && moveEventCount > 0 && moveEventCount < 1073741823) {
                postUpdateScrollStatus(true);
            } else if (moveEventCount > 2) {
                postUpdateFlingStatus(true);
            }
        }
        switch (mode) {
            case 1:
            case 2048:
                if (distance > this.mCurrSlidingDistance) {
                    this.mCurrSlidingDistance = distance;
                    updateSlidingVelocity(velocity);
                    break;
                }
                break;
            case 2:
            case 4:
                this.mCurrSlidingDistance = distance;
                updateSlidingVelocity(velocity);
                break;
        }
        this.mEmptyDistanceCount = 0;
        if (isDebug()) {
            String velocityLog = String.format("%s  distance=%d, velocity=%f", TRACKING_MODE_NAMES.get(mode), Integer.valueOf(distance), Float.valueOf(velocity));
            VLog.d(TAG, velocityLog);
            Trace.traceBegin(8L, velocityLog);
            Trace.traceEnd(8L);
        }
    }

    public HwuiTrackingInfo getHwuiModeIntf() {
        return this.mHwuiTrackingInfo;
    }

    public CustomTrackingInfo getCustomModeIntf() {
        return this.mCustomTrackingInfo;
    }

    public boolean onTouchEventDuring(InputEvent inputEvent) {
        if (!(inputEvent instanceof MotionEvent)) {
            return false;
        }
        MotionEvent event = (MotionEvent) inputEvent;
        int action = event.getActionMasked();
        return (action == 1 || action == 3) ? false : true;
    }

    public void updateFrameEndInfo(long frameIntervalNanos) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (getMotionTrackingMode() == 0) {
            return;
        }
        this.mMainHandler.removeMessages(5);
        FrameInfo info = sFrameInfo.get();
        if (this.mMotionStatus != 0 && mMainThread == Thread.currentThread()) {
            if (getMotionStatus(2) && !onTouchEventDuring(this.mLastInputEvent) && info.isMoveEventExecuted) {
                updateScrollStatus(false);
            }
            if (System.nanoTime() - this.mLastTouchTimeNanos > MOTION_EVENT_TIME_OUT_NANOS) {
                setMotionEnd();
            } else {
                if (this.mCurrSlidingDistance == 0) {
                    int i = this.mEmptyDistanceCount + 1;
                    this.mEmptyDistanceCount = i;
                    if (i > 3) {
                        if (!onTouchEventDuring(this.mLastInputEvent)) {
                            updateScrollStatus(false);
                        }
                        updateFlingStatus(false, false);
                    }
                }
                if (getMotionStatus(8) && isEmptyRectF(this.mCurrAnimationDiffRect)) {
                    int i2 = this.mEmptyDiffRectCount + 1;
                    this.mEmptyDiffRectCount = i2;
                    if (i2 > 3) {
                        updateAnimationStatus(false);
                    }
                }
                if (!Choreographer.getInstance().hasDoFrameWaitExec() && !onTouchEventDuring(this.mLastInputEvent)) {
                    this.mMainHandler.sendEmptyMessageDelayed(5, Math.min((frameIntervalNanos / 1000000) * 2, MAX_EFF_FRAME_INTERVAL_MS));
                }
            }
            this.mCurrSlidingDistance = 0;
            this.mCurrAnimationDiffRect.setEmpty();
        }
        info.lastVsyncId = Choreographer.getInstance().getVsyncId();
        info.frameIntervalNanos = frameIntervalNanos;
        info.isDurationUpdated = false;
    }

    public void markDrawFinished() {
        this.mHwuiTrackingInfo.updateFrameState();
    }

    public static void updateFrameDuration() {
        long timeNanos;
        if (!ENABLE_MOTION_TRACKING || ActivityThread.isSystem()) {
            return;
        }
        FrameInfo info = sFrameInfo.get();
        if (!info.isDurationUpdated) {
            info.isDurationUpdated = true;
            if (info.isNeedNanoTimestamp) {
                timeNanos = VivoUtils.currentAnimationTimeNanos();
            } else {
                timeNanos = AnimationUtils.currentAnimationTimeMillis() * 1000000;
            }
            long frameDurationNanos = timeNanos - info.lastFrameTimeNanos;
            long moveDurationNanos = info.lastMoveTimeNanos - info.markLastMoveTimeNanos;
            if (info.isScrollerFlingStart) {
                info.isScrollerFlingStart = false;
                info.currDurationNanos = moveDurationNanos + frameDurationNanos;
            } else if (moveDurationNanos > 0) {
                info.currDurationNanos = moveDurationNanos;
            } else {
                info.currDurationNanos = frameDurationNanos;
            }
            if (info.currDurationNanos < MIN_FRAME_INTERVAL_NANOS && info.frameIntervalNanos != 0) {
                info.currDurationNanos = info.frameIntervalNanos;
            }
            info.lastFrameTimeNanos = timeNanos;
            info.markLastMoveTimeNanos = info.lastMoveTimeNanos;
            info.isNeedNanoTimestamp = false;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public void onInputEvent(InputEvent inputEvent, Rect winFrame) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (getMotionTrackingMode() == 0 || mMainThread != Thread.currentThread()) {
            return;
        }
        updateFlingStatus(false, true);
        this.mHwuiTrackingInfo.addListenerForWindow();
        this.mHwuiTrackingInfo.setDirtyCollectorEnabled(false);
        this.mLastTouchTimeNanos = inputEvent.getEventTimeNanos();
        if (inputEvent instanceof MotionEvent) {
            MotionEvent event = (MotionEvent) inputEvent;
            int action = event.getActionMasked();
            FrameInfo info = sFrameInfo.get();
            switch (action) {
                case 0:
                    info.lastMoveTimeNanos = this.mLastTouchTimeNanos;
                    info.markLastMoveTimeNanos = info.lastMoveTimeNanos;
                    info.moveEventCount = 0;
                    this.mTouchTrackingInfo.onTouchEvent(event, winFrame);
                    break;
                case 1:
                case 3:
                    if (!isModeEnabled(1)) {
                        updateScrollStatus(false);
                    } else {
                        this.mMainHandler.removeMessages(5);
                        this.mMainHandler.sendEmptyMessageDelayed(5, Math.min((info.frameIntervalNanos / 1000000) * 2, MAX_EFF_FRAME_INTERVAL_MS));
                    }
                    this.mScrollView = null;
                    this.mTouchTrackingInfo.onTouchEvent(event, winFrame);
                    break;
                case 2:
                    info.lastMoveTimeNanos = this.mLastTouchTimeNanos;
                    info.moveEventCount++;
                    info.isMoveEventExecuted = false;
                    this.mTouchTrackingInfo.onTouchEvent(event, winFrame);
                    break;
                case 4:
                    break;
                default:
                    this.mTouchTrackingInfo.onTouchEvent(event, winFrame);
                    break;
            }
            return;
        }
        this.mLastInputEvent = inputEvent.copy();
    }

    public void touchEventHandled(VivoViewImpl vivoView, View view, MotionEvent event) {
        this.mTouchTrackingInfo.touchEventHandled(vivoView, view);
        this.mHwuiTrackingInfo.addListenerForView(view, event.getEventTimeNanos());
    }

    public void releaseView(View view) {
        this.mHwuiTrackingInfo.releaseView(view);
        if (this.mScrollView == view) {
            this.mScrollView = null;
        }
    }

    public static boolean isBigEnoughView(ViewRootImpl viewRoot, View view) {
        return isBigEnoughView(viewRoot, view, BIG_ENOUGH_THRESHOLD);
    }

    public static boolean isBigEnoughView(ViewRootImpl viewRoot, View view, float threshold) {
        int windowSize = viewRoot.getWidth() * viewRoot.getHeight();
        int viewSize = view.getWidth() * view.getHeight();
        return isBigEnoughView(windowSize, viewSize, threshold);
    }

    public static boolean isBigEnoughView(int windowSize, int viewSize, float threshold) {
        int efficientSize;
        return (sDisplaySize <= 0 || ((float) windowSize) / ((float) sDisplaySize) >= threshold) && (efficientSize = Math.min(windowSize, sDisplaySize)) > 0 && ((float) viewSize) / ((float) efficientSize) > threshold;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isViewOrParentInList(View view, ArraySet<String> viewNameList) {
        for (Class<?> clazz = view.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            String className = clazz.getSimpleName();
            if (!className.equals("ViewGroup")) {
                if (isNameInList(className, viewNameList)) {
                    return true;
                }
            } else {
                return false;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isNameInList(String name, ArraySet<String> nameList) {
        Iterator<String> it = nameList.iterator();
        while (it.hasNext()) {
            String n = it.next();
            if (name.contains(n)) {
                return true;
            }
        }
        return false;
    }

    public final class TouchTrackingInfo {
        private static final ArraySet<String> SCROLL_VIEW_NAME_LIST = new ArraySet<>();
        private static final String TAG = "MotionTrackingManager-Touch";
        private final ArraySet<String> mScrollViewNameList = new ArraySet<>();
        private final ArraySet<Integer> mActivePointerIds = new ArraySet<>();
        private final SparseArray<Pair<Float, Float>> mLastCoordinateList = new SparseArray<>();
        private final Rect mLastWinFrameRect = new Rect();
        private VelocityTracker mVelocityTracker = null;
        private int mScrollViewState = -1;
        private float mLastScreenBrightness = -1.0f;

        static {
            SCROLL_VIEW_NAME_LIST.add("WebView");
            SCROLL_VIEW_NAME_LIST.add("WebContentView");
            SCROLL_VIEW_NAME_LIST.add("FlutterView");
            SCROLL_VIEW_NAME_LIST.add("ListView");
            SCROLL_VIEW_NAME_LIST.add("RecyclerView");
            SCROLL_VIEW_NAME_LIST.add("ScrollView");
            SCROLL_VIEW_NAME_LIST.add("GridView");
            SCROLL_VIEW_NAME_LIST.add("ViewPager");
            SCROLL_VIEW_NAME_LIST.add("Workspace");
        }

        public TouchTrackingInfo() {
            this.mScrollViewNameList.addAll((ArraySet<? extends String>) SCROLL_VIEW_NAME_LIST);
        }

        private boolean isModeEnabled() {
            return MotionTrackingManager.this.isModeEnabled(2);
        }

        private boolean isIgnoreThisTracking() {
            if ((MotionTrackingManager.this.getMotionTrackingMode() & 512) != 0) {
                return false;
            }
            WindowManager.LayoutParams params = MotionTrackingManager.this.mViewRootImpl.getViewRootImpl().mWindowAttributes;
            float currBrightness = params.screenBrightness;
            if (params.type != 2020 && currBrightness == this.mLastScreenBrightness) {
                return this.mScrollViewState != 1;
            }
            this.mLastScreenBrightness = currBrightness;
            return true;
        }

        public void touchEventHandled(VivoViewImpl vivoView, View view) {
            if (vivoView.getFlags(3) == 0) {
                vivoView.setFlags(MotionTrackingManager.isViewOrParentInList(view, this.mScrollViewNameList) ? 1 : 2, 3);
            }
            boolean isScrollableView = vivoView.getFlags(3) == 1;
            if (this.mScrollViewState != 1) {
                this.mScrollViewState = (isScrollableView && MotionTrackingManager.isBigEnoughView(MotionTrackingManager.this.mViewRootImpl.getViewRootImpl(), view)) ? 1 : 0;
            }
            if (isScrollableView) {
                MotionTrackingManager.this.mScrollView = view;
                if (MotionTrackingManager.this.mScrollView != null) {
                    SlideIdentify.getInstance().refreshSlideView(MotionTrackingManager.this.mViewRootImpl.getTitle().toString(), MotionTrackingManager.this.mScrollView);
                }
            }
        }

        private boolean isWindowMotion(Rect winFrame) {
            if (!this.mLastWinFrameRect.isEmpty() && !this.mLastWinFrameRect.equals(winFrame)) {
                RectF diffRect = new RectF();
                diffRect.left = winFrame.left - this.mLastWinFrameRect.left;
                diffRect.top = winFrame.top - this.mLastWinFrameRect.top;
                diffRect.right = winFrame.right - this.mLastWinFrameRect.right;
                diffRect.bottom = winFrame.bottom - this.mLastWinFrameRect.bottom;
                MotionTrackingManager.this.updateAnimationDiffRect(diffRect);
                return true;
            }
            return false;
        }

        public void onTouchEvent(MotionEvent event, Rect winFrame) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (!isModeEnabled()) {
                return;
            }
            if (!isWindowMotion(winFrame)) {
                if (this.mVelocityTracker == null) {
                    this.mVelocityTracker = VelocityTracker.obtain();
                }
                int action = event.getActionMasked();
                int actionIndex = event.getActionIndex();
                int pointerId = event.getPointerId(actionIndex);
                switch (action) {
                    case 0:
                        this.mActivePointerIds.add(Integer.valueOf(pointerId));
                        this.mVelocityTracker.addMovement(event);
                        this.mLastCoordinateList.put(pointerId, new Pair<>(Float.valueOf(event.getX()), Float.valueOf(event.getY())));
                        break;
                    case 1:
                    case 3:
                        this.mActivePointerIds.clear();
                        this.mLastCoordinateList.clear();
                        this.mVelocityTracker.clear();
                        break;
                    case 2:
                        if (!isIgnoreThisTracking()) {
                            this.mVelocityTracker.addMovement(event);
                            this.mVelocityTracker.computeCurrentVelocity(1000);
                            float maxVelocity = 0.0f;
                            float maxDistance = 0.0f;
                            Iterator<Integer> it = this.mActivePointerIds.iterator();
                            while (it.hasNext()) {
                                int id = it.next().intValue();
                                int pointerIndex = event.findPointerIndex(id);
                                if (pointerIndex < 0) {
                                    this.mActivePointerIds.remove(Integer.valueOf(id));
                                    this.mLastCoordinateList.remove(id);
                                } else {
                                    float velocity = Math.max(Math.abs(this.mVelocityTracker.getXVelocity(id)), Math.abs(this.mVelocityTracker.getYVelocity(id)));
                                    if (velocity > maxVelocity) {
                                        maxVelocity = velocity;
                                        maxDistance = Math.max(Math.abs(event.getX(pointerIndex) - ((Float) this.mLastCoordinateList.get(id).first).floatValue()), Math.abs(event.getY(pointerIndex) - ((Float) this.mLastCoordinateList.get(id).second).floatValue()));
                                    }
                                    this.mLastCoordinateList.put(id, new Pair<>(Float.valueOf(event.getX(pointerIndex)), Float.valueOf(event.getY(pointerIndex))));
                                }
                            }
                            MotionTrackingManager.this.addVelocityIfNeeded(maxVelocity, (int) maxDistance, 2);
                            break;
                        }
                        break;
                    case 5:
                        int pointerIndex2 = event.findPointerIndex(pointerId);
                        if (pointerIndex2 >= 0) {
                            this.mActivePointerIds.add(Integer.valueOf(pointerId));
                            this.mLastCoordinateList.put(pointerId, new Pair<>(Float.valueOf(event.getX(pointerIndex2)), Float.valueOf(event.getY(pointerIndex2))));
                            break;
                        }
                        break;
                    case 6:
                        this.mActivePointerIds.remove(Integer.valueOf(pointerId));
                        this.mLastCoordinateList.remove(pointerId);
                        break;
                }
            }
            this.mLastWinFrameRect.set(winFrame);
        }
    }

    public final class ScrollerTrackingInfo {
        private boolean mIsScrollerFlingStatus = false;

        public ScrollerTrackingInfo() {
        }

        private boolean isModeEnabled() {
            return MotionTrackingManager.this.isModeEnabled(4);
        }

        public void onFlingStatusChanged(boolean status) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (!isModeEnabled() || ActivityThread.isSystem() || MotionTrackingManager.mMainThread != Thread.currentThread()) {
                return;
            }
            this.mIsScrollerFlingStatus = status;
            if (MotionTrackingManager.this.getMotionTrackingMode() == 4) {
                MotionTrackingManager.this.updateFlingStatus(status, true);
            }
        }

        public void onFlingUpdate(float velocity, double distance) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (!isModeEnabled() || ActivityThread.isSystem() || !this.mIsScrollerFlingStatus) {
                return;
            }
            if (MotionTrackingManager.this.getMotionStatus(4) || distance > 2.0d) {
                MotionTrackingManager.this.addVelocityIfNeeded(Math.abs(velocity), (int) Math.abs(distance), 4);
            }
            MotionTrackingManager.sFrameInfo.get().isNeedNanoTimestamp = true;
        }
    }

    public final class CustomTrackingInfo {
        private static final ArraySet<String> SCROLLTO_VIEW_NAME_LIST = new ArraySet<>();
        private static final String TAG = "MotionTrackingManager-Custom";

        public CustomTrackingInfo() {
        }

        static {
            SCROLLTO_VIEW_NAME_LIST.add("WebView");
            SCROLLTO_VIEW_NAME_LIST.add("WebContentView");
        }

        private boolean isModeEnabled() {
            return MotionTrackingManager.this.isModeEnabled(256);
        }

        public void scrollTo(VivoViewImpl vivoView, View view, int l, int t, int oldl, int oldt) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (!isModeEnabled()) {
                return;
            }
            if ((MotionTrackingManager.this.getMotionTrackingMode() & 1024) != 0 && !MotionTrackingManager.this.onTouchEventDuring(MotionTrackingManager.this.mLastInputEvent)) {
                MotionTrackingManager.this.mLastTouchTimeNanos = System.nanoTime();
                MotionTrackingManager.sFrameInfo.get().moveEventCount = 1073741823;
                MotionTrackingManager.this.mHwuiTrackingInfo.addListenerForView(view);
            }
            if (MotionTrackingManager.this.isActive()) {
                if (vivoView.getFlags(48) == 0) {
                    vivoView.setFlags((MotionTrackingManager.isViewOrParentInList(view, SCROLLTO_VIEW_NAME_LIST) || MotionTrackingManager.isNameInList(MotionTrackingManager.this.mViewRootImpl.getTitle().toString(), SCROLLTO_VIEW_NAME_LIST)) ? 16 : 32, 48);
                }
                if (vivoView.getFlags(48) == 16 || (MotionTrackingManager.this.getMotionTrackingMode() & 2048) != 0) {
                    int distance = Math.abs(t - oldt);
                    long frameDuration = MotionTrackingManager.sFrameInfo.get().currDurationNanos;
                    float velocity = frameDuration > 0 ? distance / (frameDuration / MotionTrackingManager.NANOS_TO_SECOND) : 0.0f;
                    MotionTrackingManager.this.addVelocityIfNeeded(velocity, distance, 2048);
                }
            }
            if (MotionTrackingManager.this.isDebug()) {
                VLog.d(TAG, String.format("scrollTo: %s: [%d, %d]", view.getClass().getName(), Integer.valueOf(l - oldl), Integer.valueOf(t - oldt)));
            }
        }

        public void setTranslationX(View view) {
            if (isModeEnabled() && (MotionTrackingManager.this.getMotionTrackingMode() & 1024) != 0 && !MotionTrackingManager.this.onTouchEventDuring(MotionTrackingManager.this.mLastInputEvent)) {
                MotionTrackingManager.this.mLastTouchTimeNanos = System.nanoTime();
                MotionTrackingManager.sFrameInfo.get().moveEventCount = 1073741823;
                MotionTrackingManager.this.mHwuiTrackingInfo.addListenerForView(view);
            }
        }
    }

    public static void setMotionEventExecuted() {
        FrameInfo info = sFrameInfo.get();
        info.isMoveEventExecuted = true;
    }

    public static void setScrollerStartTime(long startTime) {
        if (!VivoUtils.isAnimationClockLocked()) {
            FrameInfo info = sFrameInfo.get();
            info.lastFrameTimeNanos = startTime;
            info.isScrollerFlingStart = true;
            info.isDurationUpdated = false;
            info.isNeedNanoTimestamp = true;
        }
    }

    public static void updateActiveManagers(MotionTrackingManager manager, boolean status) {
        synchronized (sActiveTrackingManagers) {
            if (status) {
                if (!sActiveTrackingManagers.contains(manager)) {
                    sActiveTrackingManagers.add(manager);
                }
            } else {
                sActiveTrackingManagers.remove(manager);
            }
        }
    }

    public static void forEachMotionTrackingManager(Consumer<MotionTrackingManager> action) {
        synchronized (sActiveTrackingManagers) {
            for (int i = 0; i < sActiveTrackingManagers.size(); i++) {
                MotionTrackingManager manager = sActiveTrackingManagers.get(i);
                if (manager != null) {
                    action.accept(manager);
                }
            }
        }
    }

    public static void markDoFrameEnd(final long frameIntervalNanos) {
        forEachMotionTrackingManager(new Consumer() { // from class: com.vivo.vspa.promotion.MotionTrackingManager$$ExternalSyntheticLambda1
            @Override // java.util.function.Consumer
            public final void accept(Object obj) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
                ((MotionTrackingManager) obj).updateFrameEndInfo(frameIntervalNanos);
            }
        });
    }

    public static void updateSurfaceViewInfo(SurfaceView view, boolean visibility) {
        if (view.getSurfaceControl() == null) {
            return;
        }
        int id = view.getSurfaceControl().getLayerId();
        if (visibility && !sSurfaceViewList.contains(id)) {
            HwuiTrackingInfo.updateHighPeptViewCount(true);
            sSurfaceViewList.put(id, view);
        } else if (!visibility && sSurfaceViewList.contains(id)) {
            HwuiTrackingInfo.updateHighPeptViewCount(false);
            sSurfaceViewList.remove(id);
        }
    }

    public static void onValueAnimatiorStatusChanged(boolean status) {
        HwuiTrackingInfo.updateHighPeptViewCount(status);
    }

    public static void onFlingStatusChangedSingle(ViewRootImpl viewRoot, final boolean status) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        MotionTrackingManager manager;
        if (viewRoot != null && (manager = (MotionTrackingManager) viewRoot.getMotionTrackingManager()) != null) {
            if (manager.isActive()) {
                manager.mScrollerTrackingInfo.onFlingStatusChanged(status);
                return;
            }
            return;
        }
        forEachMotionTrackingManager(new Consumer() { // from class: com.vivo.vspa.promotion.MotionTrackingManager$$ExternalSyntheticLambda2
            @Override // java.util.function.Consumer
            public final void accept(Object obj) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
                MotionTrackingManager.lambda$onFlingStatusChangedSingle$2(status, (MotionTrackingManager) obj);
            }
        });
    }

    static /* synthetic */ void lambda$onFlingStatusChangedSingle$2(boolean status, MotionTrackingManager manager) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (manager.isActive()) {
            manager.mScrollerTrackingInfo.onFlingStatusChanged(status);
        }
    }

    public static void onFlingUpdateSingle(ViewRootImpl viewRoot, float velocity, final float realVelocity, final double distance) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        MotionTrackingManager manager;
        if (viewRoot != null && (manager = (MotionTrackingManager) viewRoot.getMotionTrackingManager()) != null) {
            if (manager.isActive()) {
                manager.mScrollerTrackingInfo.onFlingUpdate(realVelocity, distance);
                return;
            }
            return;
        }
        forEachMotionTrackingManager(new Consumer() { // from class: com.vivo.vspa.promotion.MotionTrackingManager$$ExternalSyntheticLambda4
            @Override // java.util.function.Consumer
            public final void accept(Object obj) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
                MotionTrackingManager.lambda$onFlingUpdateSingle$3(realVelocity, distance, (MotionTrackingManager) obj);
            }
        });
    }

    static /* synthetic */ void lambda$onFlingUpdateSingle$3(float realVelocity, double distance, MotionTrackingManager manager) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (manager.isActive()) {
            manager.mScrollerTrackingInfo.onFlingUpdate(realVelocity, distance);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateDensity() {
        Application application;
        Context context;
        if (ENABLE_MOTION_TRACKING && (application = Application.getApplicationInstance()) != null && (context = application.getBaseContext()) != null) {
            DisplayMetrics metric = context.getResources().getDisplayMetrics();
            sPixelSize = MM_PER_INCH / Math.min(metric.xdpi, metric.ydpi);
            sDisplaySize = metric.widthPixels * metric.heightPixels;
            sScreenHeight = Math.max(metric.widthPixels, metric.heightPixels);
        }
    }

    public static void setComponentCallbacks() {
        Application application;
        if (ENABLE_MOTION_TRACKING && (application = Application.getApplicationInstance()) != null) {
            try {
                application.registerComponentCallbacks(new ComponentCallbacks() { // from class: com.vivo.vspa.promotion.MotionTrackingManager.2
                    @Override // android.content.ComponentCallbacks
                    public void onConfigurationChanged(Configuration newConfig) {
                        MotionTrackingManager.updateDensity();
                    }

                    @Override // android.content.ComponentCallbacks
                    public void onLowMemory() {
                    }
                });
            } catch (Exception e) {
                VLog.e(TAG, "registerComponentCallbacks " + e);
            }
        }
    }

    public static boolean isEmptyRectF(RectF rect) {
        return rect.left == 0.0f && rect.top == 0.0f && rect.right == 0.0f && rect.bottom == 0.0f;
    }

    public static void dump(final PrintWriter pw, String[] args) {
        pw.println("----------------MotionTrackingInfo--------------------------");
        if (args.length > 1 && args[0].equals("--setMode")) {
            String value = args[1];
            if (value.startsWith("0x") || value.startsWith("0X")) {
                String value2 = value.substring(2);
                pw.println(String.format("set MotionTrackingMode to 0x%x", Integer.valueOf(Integer.parseInt(value2, 16))));
                sDebugMode = Integer.parseInt(value2, 16);
                return;
            } else {
                pw.println(String.format("set MotionTrackingMode to 0x%x", Integer.valueOf(Integer.parseInt(value))));
                sDebugMode = Integer.parseInt(value);
                return;
            }
        }
        pw.println("------------------------------------------------------------");
        pw.println("TRACKING_MODE_NAMES:");
        for (int i = 0; i < TRACKING_MODE_NAMES.size(); i++) {
            pw.println(String.format("  %s mode=0x%x", TRACKING_MODE_NAMES.valueAt(i), Integer.valueOf(TRACKING_MODE_NAMES.keyAt(i))));
        }
        pw.println(String.format("  ResetDebug mode=-1", new Object[0]));
        pw.print("STATE: {");
        for (int i2 = 0; i2 < MOTION_STATE_NAMES.size(); i2++) {
            pw.print(String.format("%s=0x%x", MOTION_STATE_NAMES.valueAt(i2), Integer.valueOf(MOTION_STATE_NAMES.keyAt(i2))));
            if (i2 != MOTION_STATE_NAMES.size() - 1) {
                pw.print(", ");
            }
        }
        pw.println("}");
        pw.println(String.format("PixelSize=%f", Float.valueOf(sPixelSize)));
        pw.println("------------------------------------------------------------");
        forEachMotionTrackingManager(new Consumer() { // from class: com.vivo.vspa.promotion.MotionTrackingManager$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MotionTrackingManager.lambda$dump$4(pw, (MotionTrackingManager) obj);
            }
        });
    }

    static /* synthetic */ void lambda$dump$4(PrintWriter pw, MotionTrackingManager manager) {
        pw.print(String.format(" %s mode=0x%x focus=%s visible=%s status=0x%x", manager.mViewRootImpl.getTitle(), Integer.valueOf(manager.getMotionTrackingMode()), Boolean.valueOf(manager.mViewRootImpl.isFocus()), Boolean.valueOf(manager.mViewRootImpl.isVisible()), Integer.valueOf(manager.mMotionStatus)));
        pw.print(manager.mHwuiTrackingInfo.toString());
    }
}
