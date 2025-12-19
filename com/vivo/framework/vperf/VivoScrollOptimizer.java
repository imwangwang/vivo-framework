package com.vivo.framework.vperf;

import android.graphics.BLASTBufferQueue;
import android.hardware.display.DisplayManagerGlobal;
import android.os.Process;
import android.os.SystemProperties;
import android.os.Trace;
import android.text.TextUtils;
import android.util.Log;
import android.view.Choreographer;
import android.view.DisplayInfo;
import android.view.Surface;
import com.vivo.vspa.VspaManager;
import com.vivo.vspa.loadaware.config.PolicyConfig;
import com.vivo.vspa.promotion.PromotionManager;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public class VivoScrollOptimizer {
    private static final float BUFF_VELOCITY_THRESHOLD = 2500.0f;
    private static final String DEBUG_OPT = "debug.perf.scroll_opt";
    private static final String DEBUG_SKIP_ADJUST_INTERVAL = "debug.perf.scroll_skip_adjust_frameinterval";
    private static final long DEFAULT_FRAME_DELAY = 10;
    private static final int DIFF_FPS_THRESHOLD = 5;
    private static final int FLING_END = 0;
    private static final int FLING_START = 1;
    private static final long LEAST_FRAME_DELAY = 1;
    private static final int MAX_BUFFER_COUNT = 3;
    private static final int MOTION_EVENT_ACTION_DEFAULT = -1;
    private static final int MOTION_EVENT_ACTION_DOWN = 0;
    private static final int MOTION_EVENT_ACTION_MOVE = 2;
    private static final int MOTION_EVENT_ACTION_UP = 1;
    private static final long OPT_FRAME_DELAY = 3;
    private static final String PID_FUNC_ENABLE = "50000";
    private static final float PREANIMATION_VELOCITY_THRESHOLD = 150.0f;
    private static final String SCROLL_HEAVY_APP_OPT = "ro.vendor.perf.scroll_opt.heavy_app";
    private static final String SCROLL_OPT = "ro.vendor.perf.scroll_opt";
    private static final String SVIVO_CROLL_HEAVY_APP_OPT = "persist.vivo.perf.scroll_opt.heavy_app";
    private static final String TAG = "VXPerf";
    private static final float VELOCITY_THRESHOLD = 300.0f;
    private static final String VIVO_PRE_ANIMATION = "persist.vivo.preanimation_opt";
    private static final String VIVO_SCROLL_OPT = "persist.vivo.scroll_opt";
    private static final int f27i = 1;
    private static final int f28j = 0;
    private static final int f29k = 4;
    private static long sframeIntervalNanos = -1;
    private static long sframeIntervalMs = -1;
    private static long sMaxframeIntervalNanosDuration = -1;
    private static long sVsyncTimeNanos = -1;
    private static long sAdjustedClock = -1;
    private static long sLastDoframeBeginTime = -1;
    private static long sLastDoframeEndTime = -1;
    private static int sMyPid = -1;
    private static int sHeavyApp = 0;
    private static int sMoveJankTimes = 0;
    private static int sUiTaskStatus = 1;
    private static int sMotionEventType = -1;
    private static int mLastFlingFlg = 0;
    private static int sFreeBuffer = 0;
    private static int lastUndequeuedBufferCount = 0;
    private static int mLastFrameRate = 0;
    private static boolean mFrameRateChanging = false;
    private static Surface sSurface = null;
    private static BLASTBufferQueue mBLASTBufferQueue = null;
    private static Method sGetUnAcquiredBufferCount = null;
    private static Method setFlingType = null;
    private static float sVelocity = 10000.0f;
    private static float sDeltaDelay = 5.0E7f;
    private static boolean sDebug_enable = false;
    private static boolean sInit = false;
    private static boolean sScrollOptEnable = false;
    private static boolean sPreAnimationEnable = false;
    private static boolean sUseVsync = true;
    private static boolean sNeedAdjust = true;
    private static boolean sNeedUpdateBuffer = false;
    private static boolean isFirstFrame = true;
    private static boolean f44z = false;
    private static int sExtraBuffer = 0;
    private static int sLastRefreshRate = -1;
    private static WeakReference<Choreographer> mChoreographer = null;
    private static boolean mIsPreAnim = false;
    private static boolean mIsFling = false;
    private static long mLastAnimFrameTimeNano = -1;
    private static boolean mVsyncIndexFull = false;
    private static boolean mIsAngle = false;
    private static long sLastUiDuration = 0;
    private static long sLastOriginFrameTime = 0;
    private static final Long FRAME_INTERVAL_NANOS_AT_60FPS = Long.valueOf(Math.round(1.6666667E7f));
    private static final long HEAVY_THRESHOLD = 1000000;
    private static final Long FRAME_INTERVAL_NANOS_DEVIATION = Long.valueOf(HEAVY_THRESHOLD);
    private static boolean sDebugSkipAdjustInterval = false;

    private static int getUnAcquiredBufferCount() {
        BLASTBufferQueue bLASTBufferQueue = mBLASTBufferQueue;
        if (bLASTBufferQueue != null) {
            try {
                int unAcquiredBufferCount = ((Integer) sGetUnAcquiredBufferCount.invoke(bLASTBufferQueue, new Object[0])).intValue();
                try {
                    vtrace("undequeuedBufferCount: " + unAcquiredBufferCount);
                } catch (Exception e) {
                }
                return unAcquiredBufferCount;
            } catch (Exception e3) {
                e3.printStackTrace();
                return 0;
            }
        }
        vlog("sBlastBufferQueue is null.");
        return 0;
    }

    private static void init() throws ClassNotFoundException {
        try {
            sDebugSkipAdjustInterval = SystemProperties.getBoolean(DEBUG_SKIP_ADJUST_INTERVAL, false);
            String scrollOPT = SystemProperties.get(VIVO_SCROLL_OPT);
            if (TextUtils.isEmpty(scrollOPT)) {
                sScrollOptEnable = PolicyConfig.getPolicySwitch(PolicyConfig.DEFAULT_POLICY_SWITCH, 4);
            } else {
                sScrollOptEnable = SystemProperties.getBoolean(VIVO_SCROLL_OPT, true);
            }
            String preAnimation = SystemProperties.get(VIVO_PRE_ANIMATION);
            if (TextUtils.isEmpty(preAnimation)) {
                sPreAnimationEnable = PolicyConfig.getPolicySwitch(PolicyConfig.DEFAULT_POLICY_SWITCH, 2);
            } else {
                sPreAnimationEnable = SystemProperties.getBoolean(VIVO_PRE_ANIMATION, false);
            }
            sDebug_enable = SystemProperties.getBoolean(DEBUG_OPT, false);
            Class<?> cls = Class.forName("android.graphics.BLASTBufferQueue");
            sGetUnAcquiredBufferCount = cls.getMethod("getUnAcquiredBufferCount", new Class[0]);
            Class<?> clsSurface = Class.forName("android.view.Surface");
            setFlingType = clsSurface.getMethod("setFlingType", Integer.TYPE);
            sExtraBuffer = SystemProperties.getInt("persist.vivo.buffers_count_control", 0);
            sMyPid = Process.myPid();
            if (Process.myUid() == 1000 || !VspaManager.getInstance().isPreRenderOpt()) {
                vlog("Disable for system_server and ..");
                sScrollOptEnable = false;
                sPreAnimationEnable = false;
            }
            sInit = true;
        } catch (Exception e) {
            Log.e(TAG, "Couldn't load BLASTBufferQueue Class");
            sInit = true;
            sScrollOptEnable = false;
            sPreAnimationEnable = false;
        }
    }

    private static void vlog(String str) {
        if (sDebug_enable) {
            Log.d(TAG, str);
        }
    }

    private static void vtraceCounter(String str, int i) {
        if (sDebug_enable) {
            Trace.traceCounter(2L, str, i);
        }
    }

    private static void vtrace(String str) {
        if (sDebug_enable) {
            Trace.traceBegin(2L, str);
            Trace.traceEnd(2L);
        }
    }

    private static void reset() {
        sUseVsync = true;
        sNeedAdjust = true;
        sUiTaskStatus = 1;
        sMoveJankTimes = 0;
        sMotionEventType = -1;
        mLastFlingFlg = 0;
        sLastRefreshRate = -1;
        mLastAnimFrameTimeNano = -1L;
    }

    public static long getAdjustedAnimationClock(long frameTimeNanos) {
        if (!sScrollOptEnable || Process.myTid() != sMyPid) {
            return frameTimeNanos;
        }
        sLastOriginFrameTime = frameTimeNanos;
        if (mLastFlingFlg != 1) {
            sAdjustedClock = frameTimeNanos;
            return frameTimeNanos;
        }
        if (sPreAnimationEnable && mIsPreAnim) {
            vtrace(String.format("AdjustedClock offset=%dus frameInterval=%dus", Long.valueOf((mLastAnimFrameTimeNano - sAdjustedClock) / HEAVY_THRESHOLD), Long.valueOf(sframeIntervalNanos / HEAVY_THRESHOLD)));
            sAdjustedClock = mLastAnimFrameTimeNano;
            return mLastAnimFrameTimeNano;
        }
        long adjustedClock = sAdjustedClock + sframeIntervalNanos;
        if (adjustedClock < frameTimeNanos) {
            adjustedClock = frameTimeNanos;
            if (PromotionManager.getInstance().isEnabled()) {
                long adjustFrameIntevalNanos = sframeIntervalNanos;
                if (!sDebugSkipAdjustInterval) {
                    adjustFrameIntevalNanos = getAdjustFrameIntevalNanos(frameTimeNanos - sAdjustedClock, sframeIntervalNanos);
                }
                if (adjustFrameIntevalNanos != sframeIntervalNanos) {
                    PromotionManager.getInstance().updateFrameIntervalNanos(adjustFrameIntevalNanos);
                    Trace.traceBegin(8L, String.format("AdjustedClock adjust frameInterval from [%dus] to [%dus]", Long.valueOf((frameTimeNanos - sAdjustedClock) / HEAVY_THRESHOLD), Long.valueOf(adjustFrameIntevalNanos / HEAVY_THRESHOLD)));
                    Trace.traceEnd(8L);
                    adjustedClock = sAdjustedClock + adjustFrameIntevalNanos;
                }
            }
        }
        long adjustFrameIntevalNanos2 = sAdjustedClock;
        Trace.traceBegin(8L, String.format("AdjustedClock offset=%dus frameInterval=%dus", Long.valueOf((adjustedClock - adjustFrameIntevalNanos2) / HEAVY_THRESHOLD), Long.valueOf(sframeIntervalNanos / HEAVY_THRESHOLD)));
        sNeedAdjust = false;
        mLastAnimFrameTimeNano = adjustedClock;
        sAdjustedClock = adjustedClock;
        Trace.traceEnd(8L);
        return sAdjustedClock;
    }

    private static long getAdjustFrameIntevalNanos(long offset, long frameIntervalNanos) {
        if (FRAME_INTERVAL_NANOS_DEVIATION.longValue() + frameIntervalNanos > FRAME_INTERVAL_NANOS_AT_60FPS.longValue()) {
            return frameIntervalNanos;
        }
        long minFrameIntervalNanos = ((FRAME_INTERVAL_NANOS_AT_60FPS.longValue() - frameIntervalNanos) / 2) + frameIntervalNanos;
        if (PromotionManager.getInstance().isEnabled() && offset > minFrameIntervalNanos && offset < FRAME_INTERVAL_NANOS_AT_60FPS.longValue()) {
            return FRAME_INTERVAL_NANOS_AT_60FPS.longValue();
        }
        return frameIntervalNanos;
    }

    public static long getFrameDelay(long defaultFrameTime, long mLastFrameTimeNanos) {
        if (!sScrollOptEnable) {
            return defaultFrameTime;
        }
        if (sLastUiDuration > sframeIntervalNanos - HEAVY_THRESHOLD) {
            vtrace("getFrameDelay=1,mIsPreAnim=" + mIsPreAnim);
            return 0L;
        }
        if (sPreAnimationEnable && mIsPreAnim) {
            return LEAST_FRAME_DELAY;
        }
        long delayed = Math.max(sframeIntervalMs / OPT_FRAME_DELAY, OPT_FRAME_DELAY);
        vtrace("getFrameDelay=" + delayed + ",mIsPreAnim=" + mIsPreAnim);
        return delayed;
    }

    public static void setBLASTBufferQueue(BLASTBufferQueue bLASTBufferQueue) {
        if (sScrollOptEnable && Process.myTid() == sMyPid && mBLASTBufferQueue != bLASTBufferQueue) {
            mBLASTBufferQueue = bLASTBufferQueue;
        }
    }

    public static void setFlingFlag(int flingFlg) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (sScrollOptEnable && Process.myTid() == sMyPid) {
            vtrace("setFlingFlag: " + flingFlg);
            if (flingFlg != 1) {
                if (flingFlg < 0) {
                    vlog("Fling quit for unknown.");
                }
                if (mLastFlingFlg == 1) {
                    reset();
                    vlog("Fling end.sSurface=" + sSurface);
                    setExtraBuff(0);
                    mIsFling = false;
                    return;
                }
                return;
            }
            if (mLastFlingFlg == 1) {
                reset();
                mLastFlingFlg = flingFlg;
                return;
            }
            if (sMotionEventType == 1) {
                mLastFlingFlg = flingFlg;
                isFirstFrame = true;
                sNeedUpdateBuffer = false;
                vlog("Fling start.");
                setExtraBuff(sExtraBuffer);
                mIsFling = true;
            } else {
                vtrace("Fling without touch");
            }
            sMotionEventType = -1;
        }
    }

    public static void setVelocity(float velocity) {
        sVelocity = Math.abs(velocity);
    }

    public static void setFrameInterval(long frameIntervalNanos) throws ClassNotFoundException {
        if (!sInit) {
            init();
        }
        if (Process.myTid() != sMyPid) {
            return;
        }
        sLastRefreshRate = toFps(frameIntervalNanos);
        if (Math.abs(sLastRefreshRate - mLastFrameRate) < 5) {
            mFrameRateChanging = false;
            if (sDebug_enable) {
                vlog("frameIntervalNanos: " + frameIntervalNanos);
            }
        }
        if (sframeIntervalNanos != frameIntervalNanos) {
            sframeIntervalNanos = frameIntervalNanos;
            sframeIntervalMs = frameIntervalNanos / HEAVY_THRESHOLD;
        }
    }

    public static void setMotionType(int eventType) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (sScrollOptEnable && Process.myTid() == sMyPid) {
            if (eventType == 0) {
                boolean mFlingStartFlag = mLastFlingFlg == 1;
                if (mFlingStartFlag) {
                    if (sDebug_enable) {
                        vlog("consecutive fling");
                    }
                    setExtraBuff(0);
                    mIsFling = false;
                }
                reset();
            } else {
                sMotionEventType = eventType;
                if (sDebug_enable) {
                    vtrace("setMotionType: " + eventType);
                }
            }
            sMotionEventType = eventType;
            if (sDebug_enable) {
                vtrace("setMotionType: " + eventType);
            }
        }
    }

    public static void setExtraBuff(int extraBuff) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (sExtraBuffer != 0 && !mIsAngle) {
            try {
                vtrace("setExtraBuff: " + extraBuff);
                setFlingType.invoke(sSurface, Integer.valueOf(extraBuff));
            } catch (Exception e) {
            }
        }
    }

    public static void setSurface(Surface surface) {
        if (sScrollOptEnable && Process.myTid() == sMyPid) {
            sSurface = surface;
        }
    }

    public static void setUITaskStatus(boolean running) {
        if (sScrollOptEnable && Process.myTid() == sMyPid) {
            long nanoTime = System.nanoTime();
            if (running) {
                sLastDoframeBeginTime = nanoTime;
            } else {
                sLastDoframeEndTime = nanoTime;
                sLastUiDuration = nanoTime - sLastDoframeBeginTime;
            }
        }
    }

    public static void setVsyncTime(long j) {
        if (sScrollOptEnable) {
            sVsyncTimeNanos = j;
            if (sDebug_enable) {
                vtrace("setVsyncTime: " + sVsyncTimeNanos);
            }
            mVsyncIndexFull = false;
        }
    }

    public static int toFps(long frameInterval) {
        if (frameInterval <= 0) {
            return 0;
        }
        return (int) ((1.0E9f / frameInterval) + 0.5f);
    }

    public static boolean shouldUseVsync() {
        if (!sScrollOptEnable || Process.myTid() != sMyPid) {
            return true;
        }
        if (mLastFlingFlg != 1) {
            sUseVsync = true;
            return true;
        }
        if (isFirstFrame) {
            sUseVsync = true;
            isFirstFrame = false;
            return true;
        }
        if (sVelocity < 300.0f || mVsyncIndexFull || Math.abs(System.nanoTime() - sAdjustedClock) > sDeltaDelay) {
            return true;
        }
        int unAcquiredBufferCount = getUnAcquiredBufferCount();
        if (adjustBuffNum() + unAcquiredBufferCount > 0) {
            sUseVsync = false;
            return false;
        }
        sUseVsync = true;
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x0017  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static int adjustBuffNum() {
        /*
            float r0 = com.vivo.framework.vperf.VivoScrollOptimizer.sVelocity
            r1 = 1159479296(0x451c4000, float:2500.0)
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r0 >= 0) goto Lb
            r0 = 0
            return r0
        Lb:
            int r0 = com.vivo.framework.vperf.VivoScrollOptimizer.sLastRefreshRate
            r1 = 65
            if (r0 >= r1) goto L17
            int r0 = com.vivo.framework.vperf.VivoScrollOptimizer.sExtraBuffer
            r1 = 1
            if (r0 <= r1) goto L17
            goto L19
        L17:
            int r1 = com.vivo.framework.vperf.VivoScrollOptimizer.sExtraBuffer
        L19:
            r0 = r1
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.vperf.VivoScrollOptimizer.adjustBuffNum():int");
    }

    public static void setDoframeEnd(long frameTimeNanos) {
        if (mLastFrameRate != PromotionManager.getInstance().getFrameRate()) {
            mLastFrameRate = PromotionManager.getInstance().getFrameRate();
            mFrameRateChanging = true;
        }
        if (sPreAnimationEnable && Process.myTid() == sMyPid && mChoreographer != null) {
            if (sVelocity < PREANIMATION_VELOCITY_THRESHOLD || mFrameRateChanging || mLastFlingFlg != 1 || sLastUiDuration > sframeIntervalNanos - HEAVY_THRESHOLD) {
                if (mIsPreAnim) {
                    mIsPreAnim = false;
                    mChoreographer.get().forceScheduleNexFrame();
                    return;
                }
                return;
            }
            long newframeTimeNanos = sLastOriginFrameTime + sframeIntervalNanos;
            long adjust = sAdjustedClock + sframeIntervalNanos;
            mIsPreAnim = false;
            doPreAnimation(adjust < newframeTimeNanos ? newframeTimeNanos : adjust);
            mIsPreAnim = true;
        }
    }

    public static void setDoframeBegin(Choreographer choreographer) {
        if (!sScrollOptEnable || Process.myTid() != sMyPid || mLastFlingFlg != 1) {
            return;
        }
        mChoreographer = new WeakReference<>(choreographer);
    }

    public static boolean isPreAnim() {
        if (sPreAnimationEnable && mIsFling && Process.myTid() == sMyPid) {
            return mIsPreAnim;
        }
        return false;
    }

    public static boolean isFling() {
        return mIsFling;
    }

    public static void onRequestNextVsync() {
        mVsyncIndexFull = false;
    }

    private static void doPreAnimation(long frameTimeNano) {
        Choreographer choreographer;
        if (mChoreographer == null || (choreographer = mChoreographer.get()) == null || !sPreAnimationEnable) {
            mIsPreAnim = false;
            return;
        }
        mIsPreAnim = true;
        choreographer.doPreAnimation(frameTimeNano, sframeIntervalNanos);
        mLastAnimFrameTimeNano = frameTimeNano;
    }

    public static void setVsyncIndexFull(boolean vsyncIndexFull) {
        mVsyncIndexFull = true;
    }

    public static void setAngle(boolean isAngle) {
        mIsAngle = isAngle;
    }

    private static float getRefreshRate() {
        DisplayInfo di = DisplayManagerGlobal.getInstance().getDisplayInfo(0);
        return di.getMode().getRefreshRate();
    }
}
