package com.vivo.perf.bigdata;

import android.app.ActivityThread;
import android.os.Handler;
import android.os.Process;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.Trace;
import android.text.TextUtils;
import android.view.DisplayEventReceiver;
import android.view.InputEvent;
import com.android.internal.os.PerfThread;
import com.vivo.common.utils.VLog;
import com.vivo.statistics.sdk.perf.PerfDataReporter;
import com.vivo.vspa.loadaware.config.PolicyConfig;
import com.vivo.vspa.promotion.PromotionManager;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;

/* loaded from: classes.dex */
public class SlideBigData {
    private static final String APP_SCROLL_DATA = "app_scroll";
    private static final int DATA_VERSION = 1;
    private static final String TAG = "VSPA[SlideBigData]";
    private static boolean isInit;
    private static Thread sMainThread;
    private static String sMyPackageName;
    private static String sMyProcessName;
    private static int sMyUid;
    private static Handler sPerfHandler;
    private String mCurrentSlideActivityView;
    private long mFlingFrameIntervalMax;
    private int mFlingStartBufferQuota;
    private long mFlingStartTime;
    private long mLastFlingDoFrameEndTime;
    private long mLastFrameIntervalNanos;
    private long mRealFlingFrameTime;
    private long mSlideStartTime;
    private static final boolean SLIDE_BIGDATA = SystemProperties.getBoolean("persist.vivo.qos.slide_bigdata", true);
    private static final long MIN_REAL_SLIDE_TIME = Duration.ofMillis(250).toNanos();
    private static final long REAL_SCROLL_TIME_GAP = Duration.ofMillis(350).toNanos();
    private static final long REAL_FLING_TIME_GAP = Duration.ofMillis(200).toNanos();
    private static final Queue<Long> sInputTimeQueue = new LinkedBlockingQueue();
    private static final ArrayList<Long> sFrameIntervalDis = new ArrayList<>();
    private static final int[] sFrameIntervalDis10 = new int[11];
    private static final long[] sTouchDelayTime11 = new long[12];

    private SlideBigData() {
        this.mCurrentSlideActivityView = "";
        this.mSlideStartTime = 0L;
        this.mFlingStartTime = 0L;
        this.mRealFlingFrameTime = 0L;
        this.mLastFlingDoFrameEndTime = 0L;
        this.mFlingFrameIntervalMax = 0L;
        this.mLastFrameIntervalNanos = 0L;
        this.mFlingStartBufferQuota = -1;
        sMyUid = Process.myUid();
        sPerfHandler = PerfThread.getHandler();
    }

    public static SlideBigData getInstance() {
        return SlideBigDataInstance.INSTANCE;
    }

    public void initialize(String packageName, String processName) {
        sMainThread = Thread.currentThread();
        sMyPackageName = packageName;
        sMyProcessName = processName;
        isInit = true;
    }

    public void onSlide(final boolean start, final String activityName, String viewRootTitle, final String viewName, final long firstEventTimeNanos, final boolean isFling, final boolean isMiddleState, final int bufferQuota) {
        if (!isDisable(false) && !TextUtils.isEmpty(viewRootTitle)) {
            String slideActivityView = activityName + "-" + viewRootTitle;
            if (!start && (TextUtils.isEmpty(this.mCurrentSlideActivityView) || !this.mCurrentSlideActivityView.equals(slideActivityView))) {
                return;
            }
            if (start) {
                if (TextUtils.isEmpty(this.mCurrentSlideActivityView) || isMiddleState) {
                    if (isMiddleState && !this.mCurrentSlideActivityView.equals(slideActivityView)) {
                        return;
                    }
                } else {
                    return;
                }
            }
            if (!start) {
                this.mCurrentSlideActivityView = "";
            } else {
                this.mCurrentSlideActivityView = slideActivityView;
            }
            final long nowTime = System.nanoTime();
            sPerfHandler.post(new Runnable() { // from class: com.vivo.perf.bigdata.SlideBigData$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() throws Throwable {
                    this.f$0.lambda$onSlide$0(start, activityName, viewName, firstEventTimeNanos, isFling, isMiddleState, bufferQuota, nowTime);
                }
            });
        }
    }

    public void beginInputEvent(InputEvent inputEvent) {
        if (isDisable(true) || inputEvent == null) {
            return;
        }
        final long inputTimeNanos = uptimeNanosToNanoTime(inputEvent.getEventTimeNanos());
        if (inputTimeNanos > 0) {
            sPerfHandler.post(new Runnable() { // from class: com.vivo.perf.bigdata.SlideBigData$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$beginInputEvent$1(inputTimeNanos);
                }
            });
        }
    }

    public void doFrameEnd(long startTimestampNanos, DisplayEventReceiver.VsyncEventData vsyncData) {
        long j = vsyncData != null ? vsyncData.frameInterval : -1L;
        final long frameIntervalNanos = j;
        if (j <= 0 || isDisable(true)) {
            return;
        }
        final long doFrameEndTimeNanos = System.nanoTime();
        sPerfHandler.post(new Runnable() { // from class: com.vivo.perf.bigdata.SlideBigData$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$doFrameEnd$2(doFrameEndTimeNanos, frameIntervalNanos);
            }
        });
    }

    private boolean isDisable(boolean checkSlide) {
        return (isInit && SLIDE_BIGDATA && sMainThread == Thread.currentThread() && (!checkSlide || !TextUtils.isEmpty(this.mCurrentSlideActivityView))) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: postOnSlide, reason: merged with bridge method [inline-methods] */
    public void lambda$onSlide$0(boolean start, String activityName, String viewName, long firstEventTimeNanos, boolean isFling, boolean isMiddleState, int bufferQuota, long nowTime) throws Throwable {
        if (PolicyConfig.DEBUG) {
            VLog.d(TAG, "postOnSlide start:" + start + " isFling:" + isFling + " isMiddleState" + isMiddleState + " bufferQuota:" + bufferQuota);
        }
        if (start) {
            if (isFling) {
                this.mFlingStartTime = nowTime;
                this.mFlingStartBufferQuota = bufferQuota >= 0 ? bufferQuota : -1;
            }
            if (!isMiddleState) {
                this.mSlideStartTime = nowTime;
                if (firstEventTimeNanos > 0) {
                    sInputTimeQueue.add(Long.valueOf(firstEventTimeNanos));
                    return;
                }
                return;
            }
            return;
        }
        notifySlideEnd(activityName, viewName, bufferQuota, nowTime);
        sInputTimeQueue.clear();
        sFrameIntervalDis.clear();
        for (int i = 0; i < 11; i++) {
            sFrameIntervalDis10[i] = 0;
        }
        for (int i2 = 0; i2 < 12; i2++) {
            sTouchDelayTime11[i2] = 0;
        }
        this.mSlideStartTime = 0L;
        this.mFlingStartTime = 0L;
        this.mRealFlingFrameTime = 0L;
        this.mLastFlingDoFrameEndTime = 0L;
        this.mFlingFrameIntervalMax = 0L;
        this.mLastFrameIntervalNanos = 0L;
        this.mFlingStartBufferQuota = -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: postBeginInputEvent, reason: merged with bridge method [inline-methods] */
    public void lambda$beginInputEvent$1(long inputTimeNanos) {
        if (this.mFlingStartTime > 0) {
            return;
        }
        try {
            sInputTimeQueue.add(Long.valueOf(inputTimeNanos));
        } catch (Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: postDoFrameEnd, reason: merged with bridge method [inline-methods] */
    public void lambda$doFrameEnd$2(long doFrameEndTimeNanos, long frameIntervalNanos) {
        Long inputTimeNanos;
        this.mLastFrameIntervalNanos = frameIntervalNanos;
        if (this.mFlingStartTime > 0) {
            sInputTimeQueue.clear();
            if (this.mRealFlingFrameTime <= 0) {
                long gap = doFrameEndTimeNanos - this.mFlingStartTime;
                if (0 <= gap && gap <= frameIntervalNanos) {
                    this.mRealFlingFrameTime += gap;
                    if (PolicyConfig.DEBUG) {
                        VLog.d(TAG, "postDoFrameEnd realFlingFrameTime:" + this.mRealFlingFrameTime + " startGap:" + gap);
                    }
                }
            }
            this.mRealFlingFrameTime += frameIntervalNanos;
            if (this.mLastFlingDoFrameEndTime != 0) {
                long gap2 = doFrameEndTimeNanos - this.mLastFlingDoFrameEndTime;
                if (gap2 > 0) {
                    int index = getDis10Index(gap2);
                    int count = sFrameIntervalDis10[index];
                    sFrameIntervalDis10[index] = count + 1;
                    sFrameIntervalDis.add(Long.valueOf(gap2));
                    if (gap2 > this.mFlingFrameIntervalMax) {
                        this.mFlingFrameIntervalMax = gap2;
                    }
                }
            }
            this.mLastFlingDoFrameEndTime = doFrameEndTimeNanos;
        }
        if (!sInputTimeQueue.isEmpty() && (inputTimeNanos = sInputTimeQueue.poll()) != null && inputTimeNanos.longValue() > 0) {
            long touchDelayTime = doFrameEndTimeNanos - inputTimeNanos.longValue();
            if (sTouchDelayTime11[0] == 0) {
                sTouchDelayTime11[0] = touchDelayTime;
            } else if (touchDelayTime > 0) {
                int index2 = getDis10Index(touchDelayTime) + 1;
                long count2 = sTouchDelayTime11[index2];
                sTouchDelayTime11[index2] = 1 + count2;
            }
        }
    }

    private long uptimeNanosToNanoTime(long uptimeNanos) {
        if (uptimeNanos > 0) {
            return System.nanoTime() - (SystemClock.uptimeNanos() - uptimeNanos);
        }
        return -1L;
    }

    private void notifySlideEnd(String activityName, String viewName, int bufferQuota, long nowTime) throws Throwable {
        int i;
        long j;
        long j2;
        long realSlideTime;
        long realFlingTime;
        long stutterTime;
        long gap = nowTime - this.mLastFlingDoFrameEndTime;
        if (0 <= gap && gap <= this.mLastFrameIntervalNanos && 0 < this.mLastFrameIntervalNanos) {
            this.mRealFlingFrameTime = (this.mRealFlingFrameTime - this.mLastFrameIntervalNanos) + gap;
            if (PolicyConfig.DEBUG) {
                VLog.d(TAG, "notifySlideEnd realFlingFrameTime:" + this.mRealFlingFrameTime + " endGap:" + (gap - this.mLastFrameIntervalNanos));
            }
        }
        if (this.mFlingStartBufferQuota < 0) {
            i = bufferQuota;
        } else {
            i = bufferQuota >= this.mFlingStartBufferQuota ? bufferQuota - this.mFlingStartBufferQuota : 0;
        }
        int realBufferQuota = i;
        if (this.mFlingStartTime > 0) {
            j = nowTime - this.mFlingStartTime;
        } else {
            j = 0;
        }
        long flingTime = j;
        long realFlingTime2 = (flingTime <= 0 || realBufferQuota <= 0 || this.mLastFrameIntervalNanos <= 0) ? flingTime : (realBufferQuota * this.mLastFrameIntervalNanos) + flingTime;
        long slideTime = nowTime - this.mSlideStartTime;
        long realSlideTime2 = (realFlingTime2 <= 0 || slideTime <= 0 || realBufferQuota <= 0 || this.mLastFrameIntervalNanos <= 0) ? slideTime : slideTime + (realBufferQuota * this.mLastFrameIntervalNanos);
        long stutterTime2 = realFlingTime2 > 0 ? realFlingTime2 - this.mRealFlingFrameTime : 0L;
        long realScrollTime = realSlideTime2 - realFlingTime2;
        if (realSlideTime2 <= MIN_REAL_SLIDE_TIME) {
            return;
        }
        if (realScrollTime <= 0) {
            j2 = 0;
        } else {
            if (realFlingTime2 > 0 && realFlingTime2 <= REAL_FLING_TIME_GAP) {
                if (realScrollTime <= REAL_SCROLL_TIME_GAP) {
                    return;
                }
                sFrameIntervalDis.clear();
                for (int i2 = 0; i2 < 11; i2++) {
                    sFrameIntervalDis10[i2] = 0;
                }
                j2 = 0;
                this.mFlingFrameIntervalMax = 0L;
                realSlideTime = realScrollTime;
                realFlingTime = 0;
                stutterTime = 0;
                reportBigData(activityName, viewName, realSlideTime, realFlingTime, Math.max(stutterTime, j2));
            }
            j2 = 0;
        }
        realSlideTime = realSlideTime2;
        realFlingTime = realFlingTime2;
        stutterTime = stutterTime2;
        reportBigData(activityName, viewName, realSlideTime, realFlingTime, Math.max(stutterTime, j2));
    }

    private float getFrameIntervalVar() {
        int size = sFrameIntervalDis.size();
        if (size > 0) {
            int count = 0;
            double sum = 0.0d;
            double sumSquare = 0.0d;
            Iterator<Long> it = sFrameIntervalDis.iterator();
            while (it.hasNext()) {
                Long frameInterval = it.next();
                if (frameInterval != null) {
                    count++;
                    double frameIntervalMs = frameInterval.longValue() / 1000000.0d;
                    sum += frameIntervalMs;
                    sumSquare += Math.pow(frameIntervalMs, 2.0d);
                }
            }
            return (float) ((sumSquare / count) - Math.pow(sum / count, 2.0d));
        }
        return -1.0f;
    }

    private int getDis10Index(long frameInterval) {
        if (frameInterval <= 0) {
            return -1;
        }
        if (frameInterval <= 10000000) {
            return 0;
        }
        if (frameInterval <= 20000000) {
            return 1;
        }
        if (frameInterval <= 30000000) {
            return 2;
        }
        if (frameInterval <= 40000000) {
            return 3;
        }
        if (frameInterval <= 50000000) {
            return 4;
        }
        if (frameInterval <= 60000000) {
            return 5;
        }
        if (frameInterval <= 70000000) {
            return 6;
        }
        if (frameInterval <= 80000000) {
            return 7;
        }
        if (frameInterval <= 90000000) {
            return 8;
        }
        if (frameInterval <= 100000000) {
            return 9;
        }
        return 10;
    }

    private int getWindowMode() {
        ActivityThread currentActivityThread = ActivityThread.currentActivityThread();
        if (currentActivityThread != null && currentActivityThread.getConfiguration() != null) {
            return currentActivityThread.getConfiguration().windowConfiguration.getWindowingMode();
        }
        return 1;
    }

    private void reportBigData(String activityName, String viewName, long slideTime, long flingTime, long stutterTime) throws Throwable {
        long j;
        int windowMode = getWindowMode();
        boolean promotionEnable = PromotionManager.getInstance().isEnabled();
        float frameIntervalVar = getFrameIntervalVar();
        long[] touchDelayTime11 = sTouchDelayTime11;
        int[] frameIntervalDis10 = sFrameIntervalDis10;
        long flingFrameIntervalMax = this.mFlingFrameIntervalMax;
        if (PolicyConfig.DEBUG) {
            try {
            } catch (Exception e) {
            } catch (Throwable th) {
                th = th;
            }
            try {
            } catch (Exception e2) {
                j = 64;
                Trace.traceEnd(j);
                PerfDataReporter.getInstance().reportOnce(APP_SCROLL_DATA, 1, sMyPackageName, Integer.valueOf(sMyUid), sMyProcessName, activityName, viewName, Integer.valueOf(windowMode), Boolean.valueOf(promotionEnable), touchDelayTime11, Long.valueOf(slideTime), Long.valueOf(flingTime), Long.valueOf(stutterTime), Float.valueOf(frameIntervalVar), frameIntervalDis10, Long.valueOf(flingFrameIntervalMax));
            } catch (Throwable th2) {
                th = th2;
                Trace.traceEnd(64L);
                throw th;
            }
            try {
                try {
                } catch (Exception e3) {
                    j = 64;
                    Trace.traceEnd(j);
                    PerfDataReporter.getInstance().reportOnce(APP_SCROLL_DATA, 1, sMyPackageName, Integer.valueOf(sMyUid), sMyProcessName, activityName, viewName, Integer.valueOf(windowMode), Boolean.valueOf(promotionEnable), touchDelayTime11, Long.valueOf(slideTime), Long.valueOf(flingTime), Long.valueOf(stutterTime), Float.valueOf(frameIntervalVar), frameIntervalDis10, Long.valueOf(flingFrameIntervalMax));
                } catch (Throwable th3) {
                    th = th3;
                    Trace.traceEnd(64L);
                    throw th;
                }
                try {
                    String msg = "reportBigData tag:app_scroll dataVer:1 packageName:" + sMyPackageName + " uid:" + sMyUid + " processName:" + sMyProcessName + " activityName:" + activityName + " viewName:" + viewName + " windowMode:" + windowMode + " promotionEnable:" + promotionEnable + " touchDelayTime11:" + Arrays.toString(touchDelayTime11) + " slideTime:" + slideTime + " flingTime:" + flingTime + " stutterTime:" + stutterTime + " frameIntervalVar:" + frameIntervalVar + " frameIntervalDis10:" + Arrays.toString(frameIntervalDis10) + " flingFrameIntervalMax:" + flingFrameIntervalMax;
                    VLog.d(TAG, msg);
                    j = 64;
                    Trace.traceBegin(64L, msg);
                } catch (Exception e4) {
                    j = 64;
                    Trace.traceEnd(j);
                    PerfDataReporter.getInstance().reportOnce(APP_SCROLL_DATA, 1, sMyPackageName, Integer.valueOf(sMyUid), sMyProcessName, activityName, viewName, Integer.valueOf(windowMode), Boolean.valueOf(promotionEnable), touchDelayTime11, Long.valueOf(slideTime), Long.valueOf(flingTime), Long.valueOf(stutterTime), Float.valueOf(frameIntervalVar), frameIntervalDis10, Long.valueOf(flingFrameIntervalMax));
                } catch (Throwable th4) {
                    th = th4;
                    Trace.traceEnd(64L);
                    throw th;
                }
            } catch (Exception e5) {
                j = 64;
                Trace.traceEnd(j);
                PerfDataReporter.getInstance().reportOnce(APP_SCROLL_DATA, 1, sMyPackageName, Integer.valueOf(sMyUid), sMyProcessName, activityName, viewName, Integer.valueOf(windowMode), Boolean.valueOf(promotionEnable), touchDelayTime11, Long.valueOf(slideTime), Long.valueOf(flingTime), Long.valueOf(stutterTime), Float.valueOf(frameIntervalVar), frameIntervalDis10, Long.valueOf(flingFrameIntervalMax));
            } catch (Throwable th5) {
                th = th5;
                Trace.traceEnd(64L);
                throw th;
            }
            Trace.traceEnd(j);
        }
        PerfDataReporter.getInstance().reportOnce(APP_SCROLL_DATA, 1, sMyPackageName, Integer.valueOf(sMyUid), sMyProcessName, activityName, viewName, Integer.valueOf(windowMode), Boolean.valueOf(promotionEnable), touchDelayTime11, Long.valueOf(slideTime), Long.valueOf(flingTime), Long.valueOf(stutterTime), Float.valueOf(frameIntervalVar), frameIntervalDis10, Long.valueOf(flingFrameIntervalMax));
    }

    private static class SlideBigDataInstance {
        private static final SlideBigData INSTANCE = new SlideBigData();

        private SlideBigDataInstance() {
        }
    }
}
