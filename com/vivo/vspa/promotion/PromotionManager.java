package com.vivo.vspa.promotion;

import android.app.Activity;
import android.app.ActivityThread;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.graphics.FrameInfo;
import android.hardware.display.DisplayManagerGlobal;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.os.Trace;
import android.util.SparseArray;
import android.view.Choreographer;
import android.view.DisplayEventReceiver;
import android.view.DisplayInfo;
import android.view.ViewRootImpl;
import android.view.VivoViewRootImplImpl;
import com.android.internal.util.FastPrintWriter;
import com.vivo.common.utils.VLog;
import com.vivo.rms.common.RefreshRateRequester;
import com.vivo.vspa.ComposerService;
import com.vivo.vspa.promotion.FrameRateArbitrator;
import com.vivo.vspa.promotion.FrameRatePolicyManager;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;

/* loaded from: classes.dex */
public class PromotionManager implements IPromotionManager, Handler.Callback, FrameRateArbitrator.RequestReleaseCallback, FrameRateArbitrator.RequestUpdateCallback {
    private static final int ANIMATION_TIME_OUT = 3000;
    public static final int APP_MAX_FPS = 1000;
    public static final int APP_MIN_FPS = -1000;
    public static final int DIPLAY_MAX_FPS = 120;
    public static final int FRAME_FLAG_FOCUS = 2;
    public static final int FRAME_FLAG_LOW_LATENCY = 4;
    public static final int FRAME_FLAG_MAIN_UI = 1;
    public static final int FRAME_FLAG_NONE = 0;
    public static final int FRAME_TYPE_ANIMATION = 12;
    public static final int FRAME_TYPE_DIRTY_AREA = 2;
    public static final int FRAME_TYPE_FIXED_RATE = 20;
    public static final int FRAME_TYPE_FLING = 11;
    public static final int FRAME_TYPE_INPUT_ACTIVE = 5;
    public static final int FRAME_TYPE_INPUT_IDLE = 1;
    public static final int FRAME_TYPE_NONE = 0;
    public static final int FRAME_TYPE_SCROLL = 10;
    public static final int FRAME_TYPE_SET_VIVO_FRAMERATE = 3;
    private static final int MIN_VSYNC_PERIOD_NS = 2500000;
    private static final int MSG_UPDATE_VSYNC_RATE_DELAYED = 0;
    public static final int POLICY_DISABLE_DIRTY = 512;
    public static final int POLICY_DISABLE_FLING = 8;
    public static final int POLICY_DISABLE_INPUT_ACTIVE = 4;
    public static final int POLICY_DISABLE_SCROLL = 16;
    public static final int POLICY_DISABLE_THIRD_PART = 32;
    public static final int POLICY_DISABLE_TOUCH_IDLE = 2;
    public static final int POLICY_ENABLE_SCROLL_EYE_LIMITED = 256;
    public static final int POLICY_ENABLE_VALUEANIMATION = 128;
    public static final int POLICY_FLAG_ENABLE = 1;
    public static final int POLICY_FLAG_NONE = 0;
    public static final int POLICY_SCROLL_INVALIDATE = 64;
    public static final int REQUEST_PARAM_IGNORE = -1;
    private static final int SHIFT_FRAME_FLAG_TO_FRAME_INFO_FLAGS = 48;
    private static final int SHIFT_FRAME_TYPE_TO_FRAME_INFO_FLAGS = 40;
    public static final String TAG = "PromotionApp";
    public static final int TRANSACTION_SET_CONFIGS = 202308;
    private static final int UPDATE_NEXT_VSYNC_RATE_DELAYED_MILLIS = 800;
    private long mAdjustFrameIntevalNanos;
    private final LinkedHashMap<Integer, Object> mAnimationHandles;
    private final LinkedHashMap<Object, Integer> mAnimationObjs;
    private FrameRateArbitrator mArbitrator;
    private boolean mDebug;
    private int mDebugFixedRate;
    private int mDebugScrollInvalidate;
    private boolean mEnabled;
    private boolean mFirstWindowAdded;
    private int mFixedRate;
    private int mFixedRateHandle;
    private VivoViewRootImplImpl mFocusViewRoot;
    private final FrameRateLineInfo mFrameRateLineInfo;
    private int mInputIdleHandle;
    private long mLastTimestampNanos;
    private DisplayEventReceiver.VsyncEventData mLastVSyncData;
    private Handler mMainHandler;
    private Thread mMainThread;
    private boolean mNeedUpdateFrameInterval;
    private int mNextHandle;
    private int mRejectFrameType;
    private FrameRateRequest mRequest;
    private boolean mRequestUpdateVSyncDelayed;
    private final ArrayList<VivoViewRootImplImpl> mRoots;
    private final FrameRateLineInfo mTempFrameRateLineInfo;
    private int mVivoFrameRateHandle;
    public static final VivoViewRootImplImpl REQUEST_TARGET_ALL = null;
    private static final boolean PROMOTION_SUPPORTED = SystemProperties.getBoolean("persist.debug.promotion_supported", true);
    private static final boolean PROMOTION_DEBUG = SystemProperties.getBoolean("persist.sys.promotion_debug", false);
    private static final SparseArray<String> FRAME_TYPE_NAMES = new SparseArray<>();

    static {
        FRAME_TYPE_NAMES.put(1, "InputIdle");
        FRAME_TYPE_NAMES.put(2, "DirtyArea");
        FRAME_TYPE_NAMES.put(5, "InputActive");
        FRAME_TYPE_NAMES.put(10, "Scroll");
        FRAME_TYPE_NAMES.put(11, "Fling");
        FRAME_TYPE_NAMES.put(12, RefreshRateRequester.ANIMATION_SCENE);
        FRAME_TYPE_NAMES.put(20, "FixedRate");
    }

    private static class Instance {
        private static final PromotionManager INSTANCE = new PromotionManager();

        private Instance() {
        }
    }

    public static PromotionManager getInstance() {
        return Instance.INSTANCE;
    }

    private PromotionManager() {
        this.mRoots = new ArrayList<>();
        this.mNextHandle = 0;
        this.mLastTimestampNanos = 0L;
        this.mFirstWindowAdded = false;
        this.mFixedRate = 0;
        this.mDebugFixedRate = 0;
        this.mEnabled = false;
        this.mDebug = false;
        this.mRejectFrameType = 0;
        this.mRequestUpdateVSyncDelayed = false;
        this.mTempFrameRateLineInfo = new FrameRateLineInfo();
        this.mFrameRateLineInfo = new FrameRateLineInfo();
        this.mAnimationObjs = new LinkedHashMap<>();
        this.mAnimationHandles = new LinkedHashMap<>();
        this.mInputIdleHandle = 0;
        this.mFixedRateHandle = 0;
        this.mVivoFrameRateHandle = 0;
        this.mDebugScrollInvalidate = -1;
        this.mAdjustFrameIntevalNanos = -1L;
        this.mNeedUpdateFrameInterval = false;
    }

    @Override // com.vivo.vspa.promotion.FrameRateArbitrator.RequestReleaseCallback
    public void onRequestReleased(int handle, FrameRateRequest request) {
        switch (request.frameType) {
            case 12:
                Object anim = this.mAnimationHandles.get(Integer.valueOf(handle));
                if (anim != null && this.mAnimationObjs.containsKey(anim)) {
                    int h = this.mAnimationObjs.get(anim).intValue();
                    if (h == handle) {
                        this.mAnimationHandles.remove(Integer.valueOf(handle));
                        this.mAnimationObjs.remove(anim);
                        break;
                    }
                }
                break;
        }
    }

    @Override // com.vivo.vspa.promotion.FrameRateArbitrator.RequestUpdateCallback
    public void onRequestUpdate(int handle, FrameRateRequest request) {
    }

    public void initialize(Context context, String processName, ApplicationInfo appInfo, Bundle coreSettings) {
        this.mMainThread = Thread.currentThread();
        if (ActivityThread.isSystem() || !PROMOTION_SUPPORTED || processName == null) {
            return;
        }
        Looper looper = Looper.getMainLooper();
        this.mArbitrator = new FrameRateArbitrator(this, looper);
        this.mMainHandler = new Handler(looper, this);
        FrameRatePolicyManager.getInstance().initialize(coreSettings, appInfo);
        DataCollector.getInstance().initialize(appInfo);
    }

    public void resumeActivity(Activity activity) {
        ActivityThread.isSystem();
    }

    public void pauseActivityBegin(Activity activity) {
        ViewRootImpl viewRoot;
        VivoViewRootImplImpl vivoViewRoot;
        if (!ActivityThread.isSystem() && activity != null && activity.getWindow() != null && activity.getWindow().peekDecorView() != null && (viewRoot = activity.getWindow().peekDecorView().getViewRootImpl()) != null && (vivoViewRoot = (VivoViewRootImplImpl) viewRoot.getVivoInjectInstance()) != null) {
            vivoViewRoot.getFrameRequestManager().pauseActivityBegin();
        }
    }

    public void onPolicyChanged(FrameRatePolicyManager.Policy policy) {
        if (!isMainThread()) {
            return;
        }
        boolean enabled = policy != null;
        if (policy != null) {
            this.mFixedRate = policy.fixedRate;
        } else {
            this.mFixedRate = 0;
        }
        this.mEnabled = enabled;
        updateInputIdleRequest();
        updateFixedRateRequest();
        if (this.mFocusViewRoot != null) {
            this.mFocusViewRoot.getFrameRequestManager().onPolicyChanged(policy);
        }
    }

    public void onVSync(Choreographer choreographer, long timestampNanos, DisplayEventReceiver.VsyncEventData vsyncData) {
        if (this.mMainThread != Thread.currentThread() || ActivityThread.isSystem()) {
            return;
        }
        if (choreographer.getVSyncSource() == 0) {
            if (Trace.isTagEnabled(8L)) {
                Trace.traceBegin(8L, String.format("VSYNC-app vsyncId=%d frameInterval=%dus frameOffset=%dus", Long.valueOf(vsyncData.preferredFrameTimeline().vsyncId), Long.valueOf(vsyncData.frameInterval / 1000), Long.valueOf((timestampNanos - this.mLastTimestampNanos) / 1000)));
            }
            this.mLastVSyncData = vsyncData;
            this.mLastTimestampNanos = timestampNanos;
        } else if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, String.format("VSYNC-sf vsyncId=%d vsync=%dus", Long.valueOf(vsyncData.preferredFrameTimeline().vsyncId), Long.valueOf(vsyncData.frameInterval / 1000)));
        }
        DataCollector.getInstance().onVSync(vsyncData.frameInterval);
        if (Trace.isTagEnabled(8L)) {
            Trace.traceEnd(8L);
        }
    }

    public void updateNextVSyncRate() {
        if (!isMainThread() || ActivityThread.isSystem()) {
            return;
        }
        if (this.mRequestUpdateVSyncDelayed) {
            this.mRequestUpdateVSyncDelayed = false;
            this.mMainHandler.removeMessages(0);
        }
        if (isEnabled()) {
            this.mRequest = this.mArbitrator.chooseHighestPriorityRequest();
        } else {
            this.mRequest = null;
        }
        this.mTempFrameRateLineInfo.update(this.mRequest);
        this.mTempFrameRateLineInfo.frameFlags |= 1;
        if (this.mFocusViewRoot != null && isEnabled()) {
            this.mTempFrameRateLineInfo.frameFlags |= 2;
        }
        this.mTempFrameRateLineInfo.frameRate = toRealFps(this.mTempFrameRateLineInfo.frameRate);
        if (isDebug()) {
            Trace.traceBegin(8L, String.format("updateNextVSync=[%s]", this.mTempFrameRateLineInfo.toString()));
            Trace.traceEnd(8L);
        }
        if (!this.mFrameRateLineInfo.equals(this.mTempFrameRateLineInfo)) {
            this.mFrameRateLineInfo.update(this.mTempFrameRateLineInfo);
            ComposerService.setPromotionFrameInfo(this.mFrameRateLineInfo.frameRate, this.mFrameRateLineInfo.frameType, this.mFrameRateLineInfo.frameFlags);
            if (isDebug()) {
                VLog.d(TAG, String.format("updateNextVSync=[%s] request=%s", this.mTempFrameRateLineInfo, this.mRequest));
            }
        }
    }

    public void setVivoFrameRate(int rate, String reason) {
        if (this.mVivoFrameRateHandle != 0) {
            release(this.mVivoFrameRateHandle);
            this.mVivoFrameRateHandle = 0;
        }
        if (this.mVivoFrameRateHandle == 0 && rate > 0 && rate <= 60) {
            FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
            if (policy != null && (policy.flags & 32) == 0) {
                this.mVivoFrameRateHandle = acquire(REQUEST_TARGET_ALL, reason, rate, 3, 0, 0, 0);
            }
            if (isDebug()) {
                VLog.d(TAG, String.format("setVivoFrameRate %d handle=%d", Integer.valueOf(rate), Integer.valueOf(this.mVivoFrameRateHandle)));
            }
        }
    }

    public int getFrameRate() {
        return this.mFrameRateLineInfo.frameRate;
    }

    public void updateFrameRateLineInfo(VivoViewRootImplImpl viewRoot, FrameInfo frameInfo) {
        long frameFlags;
        if (!isEnabled() || !isMainThread()) {
            return;
        }
        DisplayEventReceiver.VsyncEventData vsyncData = this.mLastVSyncData;
        if (vsyncData != null && frameInfo.frameInfo[1] <= 0) {
            frameInfo.frameInfo[1] = vsyncData.preferredFrameTimeline().vsyncId;
            frameInfo.frameInfo[11] = vsyncData.frameInterval;
            frameInfo.frameInfo[9] = vsyncData.preferredFrameTimeline().deadline;
        }
        if (this.mNeedUpdateFrameInterval) {
            frameInfo.frameInfo[11] = this.mAdjustFrameIntevalNanos;
            this.mNeedUpdateFrameInterval = false;
        }
        long frameInterval = frameInfo.frameInfo[11];
        long frameRate = frameInterval > 0 ? (long) ((1.0E9f / frameInterval) + 0.2f) : 0L;
        long frameType = this.mFrameRateLineInfo.frameType;
        if (viewRoot.isFocus()) {
            frameFlags = this.mFrameRateLineInfo.frameFlags | 2;
        } else {
            frameFlags = this.mFrameRateLineInfo.frameFlags & (-3);
        }
        long flags = (frameFlags << 48) | (frameType << 40);
        if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, String.format("updateFrameRateLineInfo=[%d %d 0x%x] ", Long.valueOf(frameRate), Long.valueOf(frameType), Long.valueOf(frameFlags)));
            Trace.traceEnd(8L);
        }
        long[] jArr = frameInfo.frameInfo;
        jArr[0] = jArr[0] & (-1);
        long[] jArr2 = frameInfo.frameInfo;
        jArr2[0] = jArr2[0] | flags;
        viewRoot.mFlipFrame++;
        if (viewRoot.isFocus() && this.mFocusViewRoot != viewRoot) {
            this.mFocusViewRoot = viewRoot;
        } else if (!viewRoot.isFocus() && this.mFocusViewRoot == viewRoot) {
            this.mFocusViewRoot = null;
        }
    }

    public void updateFrameIntervalNanos(long adjustframeIntervalNanos) {
        this.mAdjustFrameIntevalNanos = adjustframeIntervalNanos;
        this.mNeedUpdateFrameInterval = true;
    }

    public void onSpringAdvanced(long frameOffsetUs) {
        if (!isEnabled() || !isMainThread()) {
            return;
        }
        Trace.traceCounter(8L, "PRM_springAdvanced", (int) frameOffsetUs);
        if (this.mLastVSyncData != null && isScroll(this.mFrameRateLineInfo.frameType)) {
            long frameInterval = this.mLastVSyncData.frameInterval / 1000;
            if (Math.abs(frameInterval - frameOffsetUs) >= 2500000) {
                VLog.d(TAG, String.format("Scroll Jank!! %s frameInterval=%dus scrollOffset=%dus", ActivityThread.currentProcessName(), Long.valueOf(frameInterval), Long.valueOf(frameOffsetUs)));
                Trace.traceCounter(8L, "Jank_scrollAdvanced", (int) frameOffsetUs);
            }
        }
    }

    public void requestUpdateVSyncDelayed() {
        if (this.mMainHandler != null && isMainThread() && !this.mRequestUpdateVSyncDelayed) {
            this.mRequestUpdateVSyncDelayed = true;
            this.mMainHandler.sendEmptyMessageDelayed(0, 800L);
        }
    }

    private boolean needInputIdle() {
        FrameRatePolicyManager.Policy policy;
        return this.mFirstWindowAdded && (policy = FrameRatePolicyManager.getInstance().getPolicy()) != null && (policy.flags & 2) == 0;
    }

    private void updateInputIdleRequest() {
        if (needInputIdle()) {
            if (this.mInputIdleHandle == 0) {
                this.mInputIdleHandle = acquire(REQUEST_TARGET_ALL, null, -1000, 1, 0, 0, 0);
            }
        } else if (this.mInputIdleHandle != 0) {
            release(this.mInputIdleHandle);
            this.mInputIdleHandle = 0;
        }
    }

    public int toRealFps(int reqFps) {
        if (reqFps > 0 && reqFps <= 120) {
            return reqFps;
        }
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        if (policy == null) {
            return 120;
        }
        int minFps = ((Integer) policy.range.first).intValue();
        int maxFps = ((Integer) policy.range.second).intValue();
        if (reqFps == 0) {
            return ((Integer) policy.range.second).intValue();
        }
        if (reqFps < minFps) {
            reqFps = minFps;
        }
        if (reqFps > maxFps) {
            return maxFps;
        }
        return reqFps;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFixedRateRequest() {
        if (this.mFixedRateHandle != 0) {
            release(this.mFixedRateHandle);
            this.mFixedRateHandle = 0;
        }
        int fixedRate = this.mDebugFixedRate != 0 ? this.mDebugFixedRate : this.mFixedRate;
        if (this.mFixedRateHandle == 0 && fixedRate != 0) {
            this.mFixedRateHandle = acquire(REQUEST_TARGET_ALL, null, fixedRate, 20, 0, 0, 0);
        }
    }

    public void onValueAnimatiorStatusChanged(boolean status, Object anim) {
        MotionTrackingManager.onValueAnimatiorStatusChanged(status);
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        if ((policy != null && (policy.flags & 128) != 0) || (!status && anim != null && this.mAnimationObjs.containsKey(anim))) {
            onAnimationStatusChanged(status, anim);
        }
    }

    public void onAnimationStatusChanged(boolean status, Object anim) {
        if (ActivityThread.isSystem()) {
            return;
        }
        if (status) {
            if (this.mAnimationObjs.containsKey(anim)) {
                return;
            }
            int handle = acquire(REQUEST_TARGET_ALL, "SurfaceChanged", 0, 12, 0, 0, 3000, this, null);
            this.mAnimationObjs.put(anim, Integer.valueOf(handle));
            this.mAnimationHandles.put(Integer.valueOf(handle), anim);
            Trace.asyncTraceBegin(8L, "ValueAnimator", handle);
            if (isDebug()) {
                VLog.d(TAG, String.format("startValueAnimation  handle=%d", Integer.valueOf(handle)));
                return;
            }
            return;
        }
        if (this.mAnimationObjs.containsKey(anim)) {
            int handle2 = this.mAnimationObjs.get(anim).intValue();
            this.mAnimationObjs.remove(anim);
            this.mAnimationHandles.remove(Integer.valueOf(handle2));
            release(handle2);
            Trace.asyncTraceEnd(8L, "ValueAnimator", handle2);
            if (isDebug()) {
                VLog.d(TAG, String.format("endValueAnimation  handle=%d", Integer.valueOf(handle2)));
            }
        }
    }

    public static boolean isScroll(int frameType) {
        return frameType == 10 || frameType == 11;
    }

    public boolean isMainThread() {
        return this.mMainThread == Thread.currentThread();
    }

    public boolean isEnabled() {
        return PROMOTION_SUPPORTED && this.mEnabled;
    }

    public boolean isDebug() {
        return this.mDebug || PROMOTION_DEBUG;
    }

    public boolean isScrollInvalidate() {
        if (this.mDebugScrollInvalidate != -1) {
            return this.mDebugScrollInvalidate > 0;
        }
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        return (policy == null || (policy.flags & 64) == 0) ? false : true;
    }

    public int getRejectFrameType() {
        return this.mRejectFrameType;
    }

    public void onWindowAdded(VivoViewRootImplImpl viewRootImpl) {
        if (!this.mRoots.contains(viewRootImpl)) {
            this.mRoots.add(viewRootImpl);
            DataCollector.getInstance().onWindowAdded(viewRootImpl.getTitle());
        }
        if (!this.mFirstWindowAdded) {
            this.mFirstWindowAdded = true;
            updateInputIdleRequest();
        }
    }

    public void onDetachedFromWindow(VivoViewRootImplImpl viewRootImpl) {
        this.mRoots.remove(viewRootImpl);
        if (this.mFocusViewRoot == viewRootImpl) {
            this.mFocusViewRoot = null;
            requestUpdateVSyncDelayed();
        }
        DataCollector.getInstance().onDetachedFromWindow(viewRootImpl.getTitle());
    }

    public void onFocusChanged(VivoViewRootImplImpl viewRootImpl, boolean hasFocus) {
        if (hasFocus) {
            this.mFocusViewRoot = viewRootImpl;
            FrameRatePolicyManager.getInstance().setFocusWindow(viewRootImpl);
        } else {
            this.mFocusViewRoot = null;
        }
        requestUpdateVSyncDelayed();
        ViewRootImpl viewRoot = viewRootImpl.getViewRootImpl();
        VLog.d(TAG, String.format("onFocusChanged %s width=%d height=%d hasFocus=%s", viewRoot.getTitle(), Integer.valueOf(viewRoot.getWidth()), Integer.valueOf(viewRoot.getHeight()), Boolean.valueOf(hasFocus)));
        if (this.mArbitrator != null) {
            this.mArbitrator.onRequestChanged();
        }
    }

    public void setConfigs(final Bundle settings) {
        if (this.mMainHandler != null) {
            this.mMainHandler.post(new Runnable() { // from class: com.vivo.vspa.promotion.PromotionManager.1
                @Override // java.lang.Runnable
                public void run() {
                    FrameRatePolicyManager.getInstance().setConfigs(settings);
                }
            });
        }
    }

    public static String frameType2Name(int frameType) {
        String name = FRAME_TYPE_NAMES.get(frameType);
        return name != null ? name : "unknown";
    }

    public void setPromotionAppMoving(boolean moving) {
        if (isEnabled()) {
            this.mArbitrator.setPromotionAppMoving(moving);
        }
    }

    public int acquire(VivoViewRootImplImpl target, String reason, int reqFps, int frameType, int frameFlags, int priority, int duration) {
        return acquire(target, reason, reqFps, frameType, frameFlags, priority, duration, null, null);
    }

    public int acquire(VivoViewRootImplImpl target, String reason, int reqFps, int frameType, int frameFlags, int priority, int duration, FrameRateArbitrator.RequestReleaseCallback releaseCallback, FrameRateArbitrator.RequestUpdateCallback updateCallback) {
        if (!isEnabled()) {
            return 0;
        }
        int handle = nexHandle();
        this.mArbitrator.acquire(handle, target, reason, reqFps, frameType, frameFlags, priority, duration, releaseCallback, updateCallback);
        return handle;
    }

    public boolean update(int handle, int reqFps, int frameType, int frameFlags, int priority, int duration) {
        if (this.mArbitrator == null) {
            return false;
        }
        return this.mArbitrator.update(handle, reqFps, frameType, frameFlags, priority, duration);
    }

    public void release(int handle) {
        if (this.mArbitrator != null && handle > 0) {
            this.mArbitrator.release(handle);
        }
    }

    public void doDump(PrintWriter pw, String[] args) throws NumberFormatException {
        if (!SystemProperties.getBoolean("persist.sys.promotion_allow_dump", false)) {
            pw.println("Please execute \"adb shell setprop persist.sys.promotion_allow_dump true\" and try again.");
            return;
        }
        pw.println("--------------------Promotion-------------------------------");
        if (args.length > 1 && args[0].equals("--debug")) {
            this.mDebug = Boolean.parseBoolean(args[1]);
            pw.print("debug=");
            pw.println(this.mDebug);
            return;
        }
        if (args.length > 1 && args[0].equals("--rejectFrameType")) {
            int frameType = Integer.parseInt(args[1]);
            pw.print("rejectFrameType=");
            pw.println(frameType);
            if (this.mRejectFrameType != frameType) {
                this.mRejectFrameType = frameType;
                this.mArbitrator.onRequestChanged();
                return;
            }
            return;
        }
        if (args.length > 1 && args[0].equals("--setFixedRate")) {
            final int fixedRate = Integer.parseInt(args[1]);
            pw.print("setFixedRate=");
            pw.println(fixedRate);
            this.mMainHandler.post(new Runnable() { // from class: com.vivo.vspa.promotion.PromotionManager.2
                @Override // java.lang.Runnable
                public void run() {
                    PromotionManager.this.mDebugFixedRate = fixedRate;
                    PromotionManager.this.updateFixedRateRequest();
                }
            });
            return;
        }
        if (args.length > 1 && args[0].equals("--invalidate")) {
            this.mMainHandler.post(new Runnable() { // from class: com.vivo.vspa.promotion.PromotionManager.3
                @Override // java.lang.Runnable
                public void run() {
                    Iterator it = PromotionManager.this.mRoots.iterator();
                    while (it.hasNext()) {
                        VivoViewRootImplImpl root = (VivoViewRootImplImpl) it.next();
                        if (root.isVisible()) {
                            root.invalidate();
                        }
                    }
                }
            });
            return;
        }
        if (args.length > 1 && args[0].equals("--scrollInvalidate")) {
            this.mDebugScrollInvalidate = Integer.parseInt(args[1]);
            pw.print("scrollInvalidate=");
            pw.println(this.mDebugScrollInvalidate);
            return;
        }
        if (args.length > 1 && args[0].equals("--updatePromotionFps")) {
            int fps = Integer.parseInt(args[1]);
            DisplayManagerGlobal.getInstance().updatePromotionFps(fps);
            pw.print("updatePromotionFps=");
            pw.println(fps);
            return;
        }
        if (args.length > 1 && args[0].equals("--data-stats")) {
            DataCollector.getInstance().doDump(pw);
            return;
        }
        if (args.length > 0 && args[0].equals("--tracking")) {
            String[] myArgs = new String[args.length - 1];
            for (int i = 0; i < myArgs.length; i++) {
                myArgs[i] = args[i + 1];
            }
            MotionTrackingManager.dump(pw, myArgs);
            return;
        }
        pw.println("--------------------------------------------------------");
        pw.println("FRAME_TYPE_NAMES:");
        for (int i2 = 0; i2 < FRAME_TYPE_NAMES.size(); i2++) {
            pw.println(String.format("  %s frameType=%d", FRAME_TYPE_NAMES.valueAt(i2), Integer.valueOf(FRAME_TYPE_NAMES.keyAt(i2))));
        }
        pw.println("--------------------------------------------------------");
        pw.println(String.format("Enabled=%s debug=%s  rejectFrameType=0x%x pixelSize=%f", Boolean.valueOf(this.mEnabled), Boolean.valueOf(this.mDebug), Integer.valueOf(this.mRejectFrameType), Float.valueOf(MotionTrackingManager.sPixelSize)));
        if (!this.mRoots.isEmpty()) {
            pw.println("ViewRootImpl:");
            Iterator<VivoViewRootImplImpl> it = this.mRoots.iterator();
            while (it.hasNext()) {
                VivoViewRootImplImpl root = it.next();
                pw.println(String.format("  %s focus=%s visible=%s frameFlip=%d", root.getTitle(), Boolean.valueOf(root.isFocus()), Boolean.valueOf(root.isVisible()), Long.valueOf(root.mFlipFrame)));
            }
        }
        DisplayInfo display = DisplayManagerGlobal.getInstance().getDisplayInfo(0);
        pw.println(String.format("DisplayInfo={refreshRate=%.1f refreshRateOverride=%.1f mode=[%d->%.1f]}", Float.valueOf(display.getRefreshRate()), Float.valueOf(display.refreshRateOverride), Integer.valueOf(display.modeId), Float.valueOf(display.getMode().getRefreshRate())));
        pw.println("--------------------------------------------------------");
        FrameRatePolicyManager.getInstance().dump(pw);
        pw.println("--------------------------------------------------------");
        this.mArbitrator.dump(pw);
        pw.println("-------------------------------------------------------");
        pw.print("Current:");
        pw.println(this.mRequest);
        pw.print("FrameRateLineInfo:[");
        pw.print(this.mFrameRateLineInfo);
        pw.println("]");
    }

    public boolean dump(FileDescriptor fd, String[] args) {
        if (args.length < 2) {
            return false;
        }
        FileOutputStream fout = new FileOutputStream(fd);
        FastPrintWriter fastPrintWriter = new FastPrintWriter(fout);
        String[] myArgs = new String[args.length - 2];
        for (int i = 0; i < myArgs.length; i++) {
            myArgs[i] = args[i + 2];
        }
        try {
            doDump(fastPrintWriter, myArgs);
            fastPrintWriter.flush();
            return true;
        } catch (Throwable th) {
            fastPrintWriter.flush();
            throw th;
        }
    }

    private int nexHandle() {
        int i;
        synchronized (this) {
            i = this.mNextHandle + 1;
            this.mNextHandle = i;
        }
        return i;
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message msg) {
        if (msg.what == 0) {
            this.mRequestUpdateVSyncDelayed = false;
            updateNextVSyncRate();
            return true;
        }
        return true;
    }
}
