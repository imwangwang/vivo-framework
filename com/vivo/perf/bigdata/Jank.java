package com.vivo.perf.bigdata;

import android.app.ActivityThread;
import android.content.ContentValues;
import android.hardware.display.DisplayManagerGlobal;
import android.os.Process;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.Trace;
import android.view.DisplayInfo;
import android.view.InputEvent;
import com.android.internal.os.PerfThread;
import com.android.internal.telephony.VivoRILConstants;
import com.vivo.common.utils.VLog;
import com.vivo.statistics.sdk.GatherManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;
import vivo.app.epm.ExceptionPolicyManager;

/* loaded from: classes.dex */
public class Jank {
    private static final int CONTINUOUS_DROP_FRAME_DURARION = 120000;
    private static final int CONTINUOUS_DROP_FRAME_THRESHOLD = 5;
    public static final int FLAG_BACKKEY = 1;
    public static final int FLAG_FINISH = 2;
    public static final int FLAG_PAUSE = 4;
    private static final boolean IS_DEBUG_JANK = false;
    private static final int OFFSET_TIME = 3000;
    private static final int REFRESH_RATE_120 = 120;
    private static final int REFRESH_RATE_144 = 144;
    private static final int REFRESH_RATE_60 = 60;
    private static final int REFRESH_RATE_90 = 90;
    private static final long SCROLL_OFFSET_TIME = 1500;
    private static final String TAG_ACTIVITY_TRANSITION = "activity_transition";
    private static final String TAG_APP_EXIT = "app_exit";
    private static final String TAG_BROADCAST_TIMEOUT = "broadcast_timeout";
    private static final String TAG_DROP_FRAME = "drop_frame";
    private static final String TAG_DROP_FRAME_SERIES = "drop_frame_continuous";
    private static final String TAG_LAUNCH_APP = "launch_time";
    private AppDisplayDetailInfo mAppDisplayDetailInfoLastPaused;
    long mBeginTime;
    private long mBindAppTime;
    private String mClassName;
    private boolean mCoolBoot;
    private int mDisplayId;
    private int mDropFrameCount;
    private int mFlingFrame;
    private long mFrameIntervalNanos;
    private boolean mIsFirstResume;
    private List<String> mJsonCollector;
    private long mLastDropFrameTime;
    private long mLastFlingTime;
    private long mLastFrameEndTime;
    private long mLastResetTime;
    private long mListBeginTime;
    private long mListDuration;
    private long mListTotalFrame;
    private long mListTotalJank;
    private long mListTotalVsyncTime;
    private int mListViewState;
    private long mLongerFrameTimeInterval;
    private long mMainThreadId;
    private long mPreDropFrameTime;
    private boolean mResumed;
    private long mResumedTime;
    private int mSeriesCount;
    private int mTotalFlingTime;
    private static String TAG = "Jank";
    public static boolean DISABLE = !SystemProperties.getBoolean("persist.rms.bigdata_enable", true);
    private static final int FG_EVENT_TIMEOUT = SystemProperties.getInt("persist.rms.event_fg", 1000);
    private static final int BG_EVENT_TIMEOUT = SystemProperties.getInt("persist.rms.event_bg", 5000);
    private static final int FG_BROADCAST_TIMEOUT = SystemProperties.getInt("persist.rms.broadcast_fg", 1000);
    private static final int BG_BROADCAST_TIMEOUT = SystemProperties.getInt("persist.rms.broadcast_bg", 5000);
    private static final int INPUT_EVENT_TIMEOUT = SystemProperties.getInt("persist.rms.input_time_limit", 500);
    private static final int SKIPPED_FRAME_LIMIT = SystemProperties.getInt("persist.rms.drop_frame_limit", 30);
    private static final int COMPUTE_SKIPPED_FRAME_LIMIT = SystemProperties.getInt("persist.rms.drop_frame_count", 30);
    private static final long TIME_SKIPPED_FRAME_LIMIT = SystemProperties.getLong("persist.rms.drop_frame_time", 1800000);
    private static final int SKIPPED_FRAME_LIMIT_SIX = SystemProperties.getInt("persist.rms.dropframe_limit_six", 2);
    private static final int SKIPPED_FRAME_LIMIT_NINE = SystemProperties.getInt("persist.rms.dropframe_limit_nine", 4);
    private static final int SKIPPED_FRAME_LIMIT_TWEN = SystemProperties.getInt("persist.rms.dropframe_limit_twen", 6);
    private static final int SKIPPED_FRAME_LIMIT_FOUR = SystemProperties.getInt("persist.rms.dropframe_limit_four", 6);
    private static final int SKIPPED_FRAME_LIMIT_BASIC = SystemProperties.getInt("persist.rms.dropframe_limit_basic", 10);
    private static final int LIST_JANK_RATIO = SystemProperties.getInt("persist.rms.list_jank_ratio", 35);
    private static final int LIST_JANK_LIMIT = SystemProperties.getInt("persist.rms.list_jank_limit", 30);
    private static final int LIST_JANK_EPM_RATIO = SystemProperties.getInt("persist.rms.list_jank_epm_ratio", 50);
    private static final int LIST_JANK_EPM_LIMIT = SystemProperties.getInt("persist.rms.list_jank_epm_limit", 50);
    private static final int NORMAL_JANK_EPM_THRESHOLD = SystemProperties.getInt("persist.rms.normal_jank_epm_thr", 60);
    private static final int TWO_FRAME_TIME_INTERVAL_NO_COM_FRAME = SystemProperties.getInt("persist.rms.two_frame_time_interval_no_com_frame", 100);
    private static final int VIDEO_FLING_JANK_RATIO = SystemProperties.getInt("persist.rms.video_fling_jank_ratio", 50);

    private static class Instance {
        private static final Jank INSTANCE = new Jank();

        private Instance() {
        }
    }

    private Jank() {
        this.mIsFirstResume = true;
        this.mListTotalJank = 0L;
        this.mListTotalFrame = 0L;
        this.mListTotalVsyncTime = 0L;
        this.mBeginTime = 0L;
        this.mLongerFrameTimeInterval = 0L;
        this.mLastFrameEndTime = 0L;
        this.mDropFrameCount = 0;
        this.mJsonCollector = new ArrayList();
    }

    public static Jank getInstance() {
        return Instance.INSTANCE;
    }

    public void resumeActivity(final String className) {
        this.mClassName = className;
        this.mResumedTime = SystemClock.elapsedRealtime();
        this.mSeriesCount = 0;
        this.mLastResetTime = 0L;
        this.mResumed = true;
        if (this.mCoolBoot && this.mIsFirstResume) {
            this.mIsFirstResume = false;
            if (ActivityThread.currentPackageName() != null && ActivityThread.currentPackageName().equals(ActivityThread.currentProcessName()) && this.mDisplayId == 0) {
                GatherManager.getInstance().endGather(TAG_LAUNCH_APP, ActivityThread.currentPackageName(), className, "resumeActivity", Long.valueOf(this.mBindAppTime), Long.valueOf(this.mResumedTime));
            }
        }
        PerfThread.getHandler().post(new Runnable() { // from class: com.vivo.perf.bigdata.Jank$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                GatherManager.getInstance().gather("policy_limit", ActivityThread.currentPackageName(), className);
            }
        });
    }

    public void pauseActivity(AppDisplayDetailInfo appDisplayDetailInfo) {
        this.mAppDisplayDetailInfoLastPaused = appDisplayDetailInfo;
        if (this.mSeriesCount >= 5) {
            GatherManager.getInstance().gather(TAG_DROP_FRAME_SERIES, ActivityThread.currentPackageName(), ActivityThread.currentProcessName(), "", 0, this.mClassName, Integer.valueOf(this.mSeriesCount), Long.valueOf(this.mLastDropFrameTime));
        }
        this.mResumed = false;
        this.mSeriesCount = 0;
        this.mLastResetTime = 0L;
    }

    public void destroyActivity(String className) {
        long destroyTime = SystemClock.elapsedRealtime();
        if (this.mCoolBoot && ActivityThread.currentPackageName() != null && ActivityThread.currentPackageName().equals(ActivityThread.currentProcessName()) && this.mDisplayId == 0) {
            GatherManager.getInstance().endGather(TAG_LAUNCH_APP, ActivityThread.currentPackageName(), className, "destroyActivity", Long.valueOf(this.mBindAppTime), Long.valueOf(destroyTime));
        }
        this.mCoolBoot = false;
    }

    public void stopActivity(String className) {
    }

    public void beginLaunchApp(final String packageName, final String className) {
        final long beginLaunchTime = SystemClock.elapsedRealtime();
        PerfThread.getHandler().post(new Runnable() { // from class: com.vivo.perf.bigdata.Jank$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                GatherManager.getInstance().beginGather(Jank.TAG_LAUNCH_APP, packageName, className, Long.valueOf(beginLaunchTime), 0L);
            }
        });
    }

    public void setLaunchStatus(boolean coolBoot) {
        this.mBindAppTime = SystemClock.elapsedRealtime();
        this.mCoolBoot = coolBoot;
    }

    public boolean isFg() {
        return this.mResumed;
    }

    public void handleInputTimeout(long cost) {
        long now = SystemClock.elapsedRealtime();
        ContentValues cv = new ContentValues();
        cv.put("jank_type", (Integer) 7);
        cv.put("uid", Integer.valueOf(Process.myUid()));
        cv.put("drop_time", Integer.valueOf((int) cost));
        ExceptionPolicyManager.getInstance().reportEvent(VivoRILConstants.RIL_REQUEST_SIM_GET_ATR, now, cv);
        GatherManager.getInstance().gather("input_timeout", Integer.valueOf(Process.myUid()), this.mClassName, 7, Long.valueOf(cost));
    }

    public void handleEventTimeout(int event, long cost) {
        if (this.mMainThreadId == 0) {
            this.mMainThreadId = Thread.currentThread().getId();
        }
    }

    public void handleBroadcastTimeout(String action, boolean order, long cost) {
        if (DISABLE || this.mDisplayId != 0) {
            return;
        }
        int timeout = isFg() ? FG_BROADCAST_TIMEOUT : BG_BROADCAST_TIMEOUT;
        if (cost >= timeout) {
            GatherManager.getInstance().gather(TAG_BROADCAST_TIMEOUT, ActivityThread.currentPackageName(), ActivityThread.currentProcessName(), action, Boolean.valueOf(isFg()), Boolean.valueOf(order), Integer.valueOf((int) cost), Long.valueOf(System.currentTimeMillis()));
        }
    }

    public long getMainThreadId() {
        return this.mMainThreadId;
    }

    public void setListViewState(int state, long duration) {
        long j;
        if (state == 1) {
            this.mListBeginTime = SystemClock.elapsedRealtime();
            this.mListDuration = duration;
            this.mListTotalJank = 0L;
            this.mListTotalFrame = 0L;
            this.mLongerFrameTimeInterval = 0L;
            this.mLastFrameEndTime = 0L;
            this.mListTotalVsyncTime = 0L;
            Trace.instant(8L, "scroll_jank start");
            return;
        }
        if (this.mListDuration != 0) {
            long diffTime = SystemClock.elapsedRealtime() - this.mListBeginTime;
            if (diffTime - SCROLL_OFFSET_TIME > this.mListDuration || !this.mResumed || Process.myUid() == 1000 || diffTime <= 0) {
                this.mListDuration = 0L;
                return;
            }
            try {
                Trace.instant(8L, "scroll_jank end");
                int frameRatio = (int) (this.mListTotalVsyncTime / (10000 * diffTime));
                int jankRatio = 100 - frameRatio;
                int threshold = TWO_FRAME_TIME_INTERVAL_NO_COM_FRAME;
                if (this.mListTotalJank < 0) {
                    threshold = TWO_FRAME_TIME_INTERVAL_NO_COM_FRAME + 40;
                }
                long expectFrame = (this.mListTotalFrame * 100) / frameRatio;
                this.mListTotalJank = expectFrame - this.mListTotalFrame;
                VLog.i("Scroller", "mListTotalJank = " + this.mListTotalJank + ", mListTotalFrame = " + this.mListTotalFrame + ",jankRatio = " + jankRatio + ", mLongerFrameTimeInterval = " + this.mLongerFrameTimeInterval + ",mListTotalVsyncTime=" + this.mListTotalVsyncTime + ", diffTime=" + diffTime);
                if (GatherManager.getInstance() != null) {
                    if (this.mListTotalJank > LIST_JANK_LIMIT && jankRatio > LIST_JANK_RATIO) {
                        GatherManager.getInstance().gather("scroll_jank", Integer.valueOf(Process.myUid()), this.mClassName, 8, Integer.valueOf(jankRatio), 1, Long.valueOf(this.mLongerFrameTimeInterval), Long.valueOf(this.mListTotalJank), Long.valueOf(expectFrame), Integer.valueOf(getWindowingMode()));
                    } else if (this.mLongerFrameTimeInterval > threshold) {
                        GatherManager.getInstance().gather("scroll_jank", Integer.valueOf(Process.myUid()), this.mClassName, 8, Integer.valueOf(jankRatio), 0, Long.valueOf(this.mLongerFrameTimeInterval), Long.valueOf(this.mListTotalJank), Long.valueOf(expectFrame), Integer.valueOf(getWindowingMode()));
                    } else {
                        GatherManager.getInstance().gather("scroll_jank", Integer.valueOf(Process.myUid()), this.mClassName, 8, Integer.valueOf(jankRatio), 2, Long.valueOf(this.mLongerFrameTimeInterval), Long.valueOf(this.mListTotalJank), Long.valueOf(expectFrame), Integer.valueOf(getWindowingMode()));
                    }
                }
            } catch (Exception e) {
            }
            j = 0;
        } else {
            j = 0;
        }
        this.mListDuration = j;
    }

    private int getWindowingMode() {
        ActivityThread currentActivityThread = ActivityThread.currentActivityThread();
        if (currentActivityThread == null || currentActivityThread.getConfiguration() == null) {
            return 1;
        }
        int windowingMode = currentActivityThread.getConfiguration().windowConfiguration.getWindowingMode();
        return windowingMode;
    }

    private static float getRefreshRate() {
        DisplayInfo di = DisplayManagerGlobal.getInstance().getDisplayInfo(0);
        return di.getMode().getRefreshRate();
    }

    public void handleScrollerJank(int skippedFrames, long time, long vsync) {
        long twoFrameTimeInterval = 0;
        if (this.mLastFrameEndTime != 0) {
            twoFrameTimeInterval = time - this.mLastFrameEndTime;
        }
        this.mLastFrameEndTime = time;
        this.mLongerFrameTimeInterval = Math.max(this.mLongerFrameTimeInterval, twoFrameTimeInterval);
        if (this.mListDuration > 0) {
            this.mListTotalFrame++;
            this.mListTotalJank += skippedFrames;
            this.mListTotalVsyncTime += vsync;
        }
    }

    public int getRefreshRateByIntertime(long frameIntervalNanos) {
        float refreshRate = 1000000000 / frameIntervalNanos;
        if (refreshRate > 55.0f && refreshRate < 65.0f) {
            return 60;
        }
        if (refreshRate > 85.0f && refreshRate < 95.0f) {
            return 90;
        }
        if (refreshRate > 115.0f && refreshRate < 125.0f) {
            return 120;
        }
        if (refreshRate > 140.0f && refreshRate < 150.0f) {
            return 144;
        }
        return -1;
    }

    /* JADX WARN: Unreachable blocks removed: 2, instructions: 2 */
    public void dropFrames(final int skippedFrames, long frameIntervalNanos) {
        long j;
        final int count;
        final String procName;
        if (DISABLE) {
            return;
        }
        this.mFrameIntervalNanos = frameIntervalNanos;
        if (this.mMainThreadId != Thread.currentThread().getId()) {
            return;
        }
        final long now = SystemClock.elapsedRealtime();
        handleScrollerJank(skippedFrames, now, frameIntervalNanos);
        if (skippedFrames <= 2) {
            return;
        }
        final int refreshRate = getRefreshRateByIntertime(frameIntervalNanos);
        if (refreshRate != 60 || skippedFrames > SKIPPED_FRAME_LIMIT_SIX) {
            if (refreshRate != 90 || skippedFrames > SKIPPED_FRAME_LIMIT_NINE) {
                if (refreshRate != 120 || skippedFrames > SKIPPED_FRAME_LIMIT_TWEN) {
                    if (refreshRate != 144 || skippedFrames > SKIPPED_FRAME_LIMIT_FOUR) {
                        if (refreshRate != -1 || skippedFrames >= SKIPPED_FRAME_LIMIT_BASIC) {
                            try {
                                Trace.traceBegin(8L, "dropFrames");
                            } catch (Exception e) {
                                j = 8;
                            } catch (Throwable th) {
                                Trace.traceEnd(8L);
                                throw th;
                            }
                            if (this.mResumed && now - this.mResumedTime >= 3000) {
                                this.mLastDropFrameTime = System.currentTimeMillis();
                                final String pkgName = ActivityThread.currentPackageName();
                                final String procName2 = ActivityThread.currentProcessName();
                                int count2 = this.mSeriesCount;
                                this.mSeriesCount = count2 + 1;
                                if (skippedFrames > SKIPPED_FRAME_LIMIT) {
                                    count = count2;
                                    procName = procName2;
                                    PerfThread.getHandler().post(new Runnable() { // from class: com.vivo.perf.bigdata.Jank$$ExternalSyntheticLambda2
                                        @Override // java.lang.Runnable
                                        public final void run() {
                                            this.f$0.lambda$dropFrames$2(pkgName, procName2, skippedFrames, refreshRate);
                                        }
                                    });
                                } else {
                                    count = count2;
                                    procName = procName2;
                                    PerfThread.getHandler().post(new Runnable() { // from class: com.vivo.perf.bigdata.Jank$$ExternalSyntheticLambda3
                                        @Override // java.lang.Runnable
                                        public final void run() {
                                            this.f$0.lambda$dropFrames$3(pkgName, procName, skippedFrames, refreshRate);
                                        }
                                    });
                                }
                                if (skippedFrames < SKIPPED_FRAME_LIMIT) {
                                    Trace.traceEnd(8L);
                                    return;
                                }
                                if (skippedFrames > NORMAL_JANK_EPM_THRESHOLD) {
                                    PerfThread.getHandler().post(new Runnable() { // from class: com.vivo.perf.bigdata.Jank$$ExternalSyntheticLambda4
                                        @Override // java.lang.Runnable
                                        public final void run() {
                                            Jank.lambda$dropFrames$4(skippedFrames, now);
                                        }
                                    });
                                }
                                if (this.mLastResetTime == 0) {
                                    this.mLastResetTime = now;
                                    Trace.traceEnd(8L);
                                    return;
                                }
                                if (now - this.mLastResetTime > 120000) {
                                    if (count >= 5) {
                                        PerfThread.getHandler().post(new Runnable() { // from class: com.vivo.perf.bigdata.Jank$$ExternalSyntheticLambda5
                                            @Override // java.lang.Runnable
                                            public final void run() {
                                                this.f$0.lambda$dropFrames$5(pkgName, procName, count);
                                            }
                                        });
                                    }
                                    this.mLastResetTime = now;
                                    this.mSeriesCount = 0;
                                }
                                j = 8;
                                Trace.traceEnd(j);
                                return;
                            }
                            Trace.traceEnd(8L);
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$dropFrames$2(String pkgName, String procName, int skippedFrames, int refreshRate) {
        GatherManager.getInstance().gather(TAG_DROP_FRAME, pkgName, procName, this.mClassName, Integer.valueOf(skippedFrames), Long.valueOf(this.mLastDropFrameTime), Integer.valueOf(refreshRate));
        VLog.i("dropFrames", "severe drop frame data report");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$dropFrames$3(String pkgName, String procName, int skippedFrames, int refreshRate) {
        DropFrameDataItem item = new DropFrameDataItem(pkgName, procName, this.mClassName, skippedFrames, this.mLastDropFrameTime, refreshRate);
        JSONObject jsonBean = new JSONObject(item.toHashMap());
        this.mJsonCollector.add(jsonBean.toString());
        this.mDropFrameCount++;
        if (this.mDropFrameCount >= COMPUTE_SKIPPED_FRAME_LIMIT || (this.mPreDropFrameTime != 0 && this.mLastDropFrameTime - this.mPreDropFrameTime > TIME_SKIPPED_FRAME_LIMIT)) {
            this.mDropFrameCount = 0;
            String data = this.mJsonCollector.toString();
            this.mJsonCollector.clear();
            String compressData = ZipUtils.zipString(data);
            GatherManager.getInstance().gather(TAG_DROP_FRAME, compressData);
        }
        this.mPreDropFrameTime = this.mLastDropFrameTime;
    }

    static /* synthetic */ void lambda$dropFrames$4(int skippedFrames, long now) {
        ContentValues cv = new ContentValues();
        cv.put("jank_type", (Integer) 1);
        cv.put("uid", Integer.valueOf(Process.myUid()));
        cv.put("drop_frames", Integer.valueOf(skippedFrames));
        ExceptionPolicyManager.getInstance().reportEvent(VivoRILConstants.RIL_REQUEST_SIM_GET_ATR, now, cv);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$dropFrames$5(String pkgName, String procName, int count) {
        GatherManager.getInstance().gather(TAG_DROP_FRAME_SERIES, pkgName, procName, "", 0, this.mClassName, Integer.valueOf(count), Long.valueOf(this.mLastDropFrameTime));
    }

    public void beginInputEvent(InputEvent inputEvent) {
        this.mBeginTime = SystemClock.elapsedRealtime();
    }

    public void postInputEvent(InputEvent inputEvent) {
        long interval = SystemClock.elapsedRealtime() - this.mBeginTime;
        if (interval > INPUT_EVENT_TIMEOUT) {
            try {
                handleInputTimeout(interval);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void setDisplayId(int displayId) {
        this.mDisplayId = displayId;
    }

    public void prepareExit() {
    }

    public void reportAppDisplayedTime(final String packageName, final String componentName, final String activityName, final int time) {
        PerfThread.getHandler().post(new Runnable() { // from class: com.vivo.perf.bigdata.Jank$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$reportAppDisplayedTime$6(packageName, componentName, activityName, time);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$reportAppDisplayedTime$6(String packageName, String componentName, String activityName, int time) {
        GatherManager.getInstance().beginGather(TAG_ACTIVITY_TRANSITION, packageName, componentName, activityName, Integer.valueOf(time), Integer.valueOf(this.mDisplayId));
    }

    public void reportAppDisplayedTime(String packageName, String componentName, String activityName, boolean isSystemApp, int type, int compileReason, int compileFilter, int startingWindowDelayMs, int bindApplicationDelayMs, int windowsDrawnDelayMs, int missCount, long delayTime, long optimizeTime, int fromCaller) {
        String lastPackageName = "";
        String lastComponentName = "";
        String lastActivityName = "";
        if (this.mAppDisplayDetailInfoLastPaused != null) {
            lastPackageName = this.mAppDisplayDetailInfoLastPaused.packageName;
            lastComponentName = this.mAppDisplayDetailInfoLastPaused.componentName;
            lastActivityName = this.mAppDisplayDetailInfoLastPaused.activityName;
        }
        GatherManager.getInstance().beginGather(TAG_ACTIVITY_TRANSITION, packageName, componentName, activityName, Integer.valueOf(windowsDrawnDelayMs), Integer.valueOf(this.mDisplayId), lastPackageName, lastComponentName, lastActivityName, Boolean.valueOf(isSystemApp), Integer.valueOf(type), Integer.valueOf(compileReason), Integer.valueOf(compileFilter), Integer.valueOf(startingWindowDelayMs), Integer.valueOf(bindApplicationDelayMs), Integer.valueOf(missCount), Long.valueOf(delayTime), Long.valueOf(optimizeTime), Integer.valueOf(fromCaller));
    }

    public static class AppDisplayDetailInfo {
        String activityName;
        String componentName;
        String packageName;

        AppDisplayDetailInfo() {
        }

        AppDisplayDetailInfo(String packageName, String componentName, String activityName) {
            this.packageName = packageName;
            this.componentName = componentName;
            this.activityName = activityName;
        }

        public String toString() {
            return "AppDisplayDetailInfo{packageName='" + this.packageName + "', componentName='" + this.componentName + "', activityName='" + this.activityName + "'}";
        }
    }

    public class DropFrameDataItem {
        private String activity;
        private JSONObject extras = new JSONObject();
        private String pkgName;
        private String procName;
        private int refreshRate;
        private long time;
        private int value;

        DropFrameDataItem(String pkgName, String procName, String activity, int value, long time, int refreshRate) throws JSONException {
            this.pkgName = "";
            this.procName = "";
            this.activity = "";
            this.value = 0;
            this.time = 0L;
            this.pkgName = pkgName;
            this.procName = procName;
            this.activity = activity;
            this.value = value;
            this.time = time;
            this.refreshRate = refreshRate;
            try {
                this.extras.put("tn", Temperature.getTemp());
            } catch (JSONException e) {
                VLog.e(Jank.TAG, "Exception!!! " + e.getMessage());
            }
        }

        public HashMap<String, String> toHashMap() {
            HashMap<String, String> params = new HashMap<>();
            params.put("pkg", this.pkgName);
            params.put("proc", this.procName);
            params.put("activity", this.activity);
            params.put("value", Integer.toString(this.value));
            params.put("ctime", Long.toString(this.time));
            params.put("refresh_rate", Integer.toString(this.refreshRate));
            params.put("extras", this.extras.toString());
            return params;
        }
    }

    private void traceMessage(String msg) {
        Trace.traceBegin(8L, msg);
        Trace.traceEnd(8L);
    }
}
