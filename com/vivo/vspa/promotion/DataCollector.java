package com.vivo.vspa.promotion;

import android.content.pm.ApplicationInfo;
import android.os.SystemProperties;
import android.os.Trace;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.android.internal.os.BackgroundThread;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.common.utils.VLog;
import com.vivo.sensor.brightness.info.apptype.AppTypeInfo;
import com.vivo.services.cipher.utils.SecurityKeyException;
import com.vivo.statistics.sdk.GatherManager;
import com.vivo.statistics.sdk.perf.PerfDataReporter;
import com.vivo.vspa.promotion.DataCollector;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.function.BiConsumer;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class DataCollector {
    private static final String FRAME_RATE_TAG = "frm_data";
    private static final String FRAME_STATS_GATHER_TAG = "promotion_stats";
    private static final int PROMOTION_CODE_VERSION = 1;
    private static final int REFRESH_RATE_CODE_VERSION = 2;
    private static final String TAG = "PromotionBD";
    private static final String mType = "app";
    private long mAppVersion;
    private CharSequence mFocusedViewTitle;
    private float mFrameRate;
    private long mModerateTime;
    private String mPackageName;
    private long mSlidingTime;
    private long mSmoothestTime;
    private final Map<CharSequence, WindowData> mWindowStats;
    private static final boolean DEBUGGABLE = SystemProperties.getBoolean("persist.debug.graphics_data", false);
    private static final int[][] FRAME_RATE_TABLE = {new int[]{0, 1}, new int[]{1, 5}, new int[]{24, 26}, new int[]{26, 28}, new int[]{30, 32}, new int[]{40, 42}, new int[]{45, 47}, new int[]{48, 50}, new int[]{51, 53}, new int[]{60, 62}, new int[]{72, 74}, new int[]{80, 82}, new int[]{90, 92}, new int[]{120, 126}, new int[]{AppTypeInfo.TYPE_SUB_CLOCK, 360}};
    private static final int FRAME_RATE_DEPT = FRAME_RATE_TABLE.length;

    private static class Instance {
        private static final DataCollector INSTANCE = new DataCollector();

        private Instance() {
        }
    }

    public static DataCollector getInstance() {
        return Instance.INSTANCE;
    }

    private DataCollector() {
        this.mFrameRate = 0.0f;
        this.mSmoothestTime = 0L;
        this.mModerateTime = 0L;
        this.mSlidingTime = 0L;
        this.mAppVersion = 0L;
        this.mPackageName = "unknown";
        this.mFocusedViewTitle = "null";
        this.mWindowStats = Collections.synchronizedMap(new ArrayMap());
    }

    public void initialize(ApplicationInfo appInfo) {
        if (appInfo != null) {
            this.mPackageName = appInfo.packageName;
            this.mAppVersion = appInfo.longVersionCode;
        }
    }

    public void onWindowAdded(CharSequence title) {
        if (!TextUtils.isEmpty(title) && !this.mWindowStats.containsKey(title)) {
            this.mWindowStats.put(title, new WindowData(title));
            if (DEBUGGABLE) {
                VLog.d(TAG, "onWindowAdded:" + ((Object) title));
            }
        }
    }

    public void onDetachedFromWindow(CharSequence title) {
        this.mWindowStats.remove(title);
        if (DEBUGGABLE) {
            VLog.d(TAG, "onDetachedFromWindow:" + ((Object) title));
        }
    }

    public void onFocusChanged(CharSequence title, boolean hasFocus) {
        if (hasFocus) {
            this.mFocusedViewTitle = title;
        }
    }

    public void onWindowVisibilityChanged(CharSequence title, boolean visible) {
        WindowData data = this.mWindowStats.get(title);
        if (data != null) {
            data.onWindowVisibilityChanged(visible);
        }
        if (DEBUGGABLE) {
            VLog.d(TAG, "onWindowVisibilityChanged:" + ((Object) title) + "-" + visible);
        }
    }

    public void onUpdateFrameInfo(CharSequence title, long[] frameInfo) throws JSONException {
        WindowData data = this.mWindowStats.get(title);
        if (data != null) {
            data.onUpdateFrameInfo(frameInfo);
        }
    }

    public void onSliding(boolean scroll, boolean enable) {
        WindowData data = this.mWindowStats.get(this.mFocusedViewTitle);
        if (data != null) {
            data.onSliding(scroll, enable);
        }
    }

    public void setVelocity(int velocity, long timeNanos) {
        WindowData data = this.mWindowStats.get(this.mFocusedViewTitle);
        if (data != null) {
            data.setVelocity(velocity, timeNanos);
        }
    }

    public void setSmoothTime(float velocity, int slidingDistance, long timeNanos, int velocityMMPerSecond) {
        WindowData data = this.mWindowStats.get(this.mFocusedViewTitle);
        if (data != null) {
            data.setSmoothTime(velocity, slidingDistance, timeNanos, velocityMMPerSecond);
        }
    }

    public void onVSync(long frameInterval) {
        WindowData data = this.mWindowStats.get(this.mFocusedViewTitle);
        if (data != null) {
            data.onVSync(frameInterval);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    final class WindowData {
        private static final int MAX_VELOCITY = 160;
        private static final int MIN_VISIBLE_MILLIS = 2000;
        long flingTime;
        int frameRate;
        long frameStartTime;
        int frameType;
        JSONObject frameTypeTable;
        long scrollTime;
        final CharSequence title;
        long totalFlingNanos;
        long totalScrollNanos;
        long totalVisibleMillis;
        long[] velocityList;
        long visibleTime;

        private WindowData(CharSequence title) {
            this.frameType = 0;
            this.frameRate = 0;
            this.frameStartTime = 0L;
            this.frameTypeTable = null;
            this.flingTime = 0L;
            this.totalFlingNanos = 0L;
            this.scrollTime = 0L;
            this.totalScrollNanos = 0L;
            this.velocityList = null;
            this.visibleTime = 0L;
            this.totalVisibleMillis = 0L;
            this.title = title;
        }

        void onUpdateFrameInfo(long[] frameInfo) throws JSONException {
            int frameType = (int) ((frameInfo[0] >> 40) & 255);
            long frameInterval = frameInfo[11];
            int frameRate = frameInterval > 0 ? (int) ((1.0E9f / frameInterval) + 0.5f) : 0;
            long startTimeNanos = frameInfo[10];
            long intervalNanos = this.frameStartTime > 0 ? startTimeNanos - this.frameStartTime : 0L;
            if (intervalNanos > 0) {
                if (this.frameTypeTable == null) {
                    this.frameTypeTable = new JSONObject();
                }
                String typeKey = DataCollector.frameTypeToString(frameType, frameRate);
                JSONObject frameRateTable = this.frameTypeTable.optJSONObject(typeKey);
                if (frameRateTable == null) {
                    frameRateTable = new JSONObject();
                    try {
                        this.frameTypeTable.put(typeKey, frameRateTable);
                    } catch (JSONException e) {
                    }
                }
                String rateKey = String.valueOf(DataCollector.toFrameRate(intervalNanos, frameRate));
                long frameIntervalNanos = frameRateTable.optLong(rateKey) + intervalNanos;
                try {
                    frameRateTable.put(rateKey, frameIntervalNanos);
                } catch (JSONException e2) {
                }
            }
            this.frameType = frameType;
            this.frameRate = frameRate;
            this.frameStartTime = startTimeNanos;
        }

        public void onSliding(boolean scroll, boolean enable) {
            long now = System.nanoTime();
            if (scroll) {
                if (this.scrollTime > 0) {
                    this.totalScrollNanos += now - this.scrollTime;
                }
                this.scrollTime = enable ? now : 0L;
            } else {
                if (this.flingTime > 0) {
                    this.totalFlingNanos += now - this.flingTime;
                }
                this.flingTime = enable ? now : 0L;
            }
        }

        public void setVelocity(int velocity, long timeNanos) {
            if (this.velocityList == null) {
                this.velocityList = new long[SecurityKeyException.SK_ERROR_KEY_UPDATE_SERVER_TIMEOUT];
            }
            long[] jArr = this.velocityList;
            int iMin = Math.min(velocity / 5, 160);
            jArr[iMin] = jArr[iMin] + timeNanos;
        }

        public void onVSync(long frameInterval) {
            DataCollector.this.mFrameRate = frameInterval == 0 ? 0.0f : 1000000000 / frameInterval;
        }

        public void setSmoothTime(float velocity, int slidingDistance, long timeNanos, int velocityMMPerSecond) {
            float realFps = DataCollector.this.mFrameRate;
            if (velocityMMPerSecond > 0) {
                float result = (float) ((Math.log(velocityMMPerSecond) * 16.638d) + 11.907d);
                if (realFps + 3.0f >= result || (velocityMMPerSecond > 60 && realFps + 3.0f >= 80.0f)) {
                    DataCollector.this.mModerateTime += timeNanos / 1000000;
                }
                if (realFps + 3.0f >= result || (velocityMMPerSecond > 390 && 3.0f + realFps >= 80.0f)) {
                    DataCollector.this.mSmoothestTime += timeNanos / 1000000;
                }
                DataCollector.this.mSlidingTime += timeNanos / 1000000;
            }
        }

        public void onWindowVisibilityChanged(boolean visible) {
            long now = System.currentTimeMillis();
            if (this.visibleTime > 0) {
                this.totalVisibleMillis += now - this.visibleTime;
            }
            this.visibleTime = visible ? now : 0L;
            if (!visible) {
                if (this.totalVisibleMillis > 2000 && this.frameTypeTable != null) {
                    if (PromotionManager.getInstance().isEnabled()) {
                        final Object[] args = {DataCollector.this.mPackageName, this.title.toString(), Long.valueOf(DataCollector.this.mAppVersion), FrameRatePolicyManager.getInstance().getPolicyState(), Boolean.valueOf(PromotionManager.getInstance().isEnabled()), Long.valueOf(this.totalFlingNanos / 1000000), Long.valueOf(this.totalScrollNanos / 1000000), Long.valueOf(this.totalVisibleMillis), Arrays.toString(this.velocityList), this.frameTypeTable != null ? this.frameTypeTable.toString() : "null", 1};
                        BackgroundThread.getExecutor().execute(new Runnable() { // from class: com.vivo.vspa.promotion.DataCollector$WindowData$$ExternalSyntheticLambda0
                            @Override // java.lang.Runnable
                            public final void run() {
                                DataCollector.WindowData.lambda$onWindowVisibilityChanged$0(args);
                            }
                        });
                    }
                    final long smoothestTime = DataCollector.this.mSmoothestTime;
                    final long slidingTime = DataCollector.this.mSlidingTime;
                    final long moderateTime = DataCollector.this.mModerateTime;
                    if (smoothestTime != 0 || slidingTime != 0) {
                        BackgroundThread.getExecutor().execute(new Runnable() { // from class: com.vivo.vspa.promotion.DataCollector$WindowData$$ExternalSyntheticLambda1
                            @Override // java.lang.Runnable
                            public final void run() {
                                this.f$0.lambda$onWindowVisibilityChanged$1(smoothestTime, moderateTime, slidingTime);
                            }
                        });
                    }
                }
                this.totalFlingNanos = 0L;
                this.totalScrollNanos = 0L;
                this.totalVisibleMillis = 0L;
                this.velocityList = null;
                this.frameTypeTable = null;
                this.frameStartTime = 0L;
                DataCollector.this.mSmoothestTime = 0L;
                DataCollector.this.mModerateTime = 0L;
                DataCollector.this.mSlidingTime = 0L;
            }
        }

        static /* synthetic */ void lambda$onWindowVisibilityChanged$0(Object[] args) {
            Trace.traceBegin(8L, "gather stats");
            GatherManager.getInstance().gather(DataCollector.FRAME_STATS_GATHER_TAG, args);
            Trace.traceEnd(8L);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onWindowVisibilityChanged$1(long smoothestTime, long moderateTime, long slidingTime) {
            Trace.traceBegin(8L, DataCollector.FRAME_RATE_TAG);
            PerfDataReporter.getInstance().reportOnce(DataCollector.FRAME_RATE_TAG, 2, DataCollector.mType, DataCollector.this.mPackageName, Long.valueOf(smoothestTime), Long.valueOf(moderateTime), Long.valueOf(slidingTime), this.title.toString());
            Trace.traceEnd(8L);
        }

        public void dump(PrintWriter pw) throws JSONException {
            WindowData windowData = this;
            pw.println("DataStats of " + ((Object) windowData.title) + ":");
            pw.println(" policyState=" + Arrays.toString(FrameRatePolicyManager.getInstance().getPolicyState()));
            pw.println(" visibleMillis=" + (System.currentTimeMillis() - windowData.visibleTime));
            pw.println(" flingMillis=" + (windowData.totalFlingNanos / 1000000));
            pw.println(" scrollMillis=" + (windowData.totalScrollNanos / 1000000));
            if (windowData.velocityList != null) {
                long[] velocityListMillis = new long[windowData.velocityList.length];
                for (int i = 0; i < windowData.velocityList.length; i++) {
                    velocityListMillis[i] = windowData.velocityList[i] / 1000000;
                }
                pw.println(" velocityList=" + Arrays.toString(velocityListMillis));
            }
            if (windowData.frameTypeTable != null) {
                long frameRateTotalNanos = 0;
                JSONObject frameTypeTableMillis = new JSONObject();
                for (String keyType : windowData.frameTypeTable.keySet()) {
                    JSONObject frameRateTable = windowData.frameTypeTable.optJSONObject(keyType);
                    JSONObject frameRateTableMillis = new JSONObject();
                    for (String keyRate : frameRateTable.keySet()) {
                        long frameRateTimeNanos = frameRateTable.optLong(keyRate);
                        try {
                            frameRateTableMillis.put(keyRate, frameRateTimeNanos / 1000000);
                        } catch (JSONException e) {
                        }
                        frameRateTotalNanos += frameRateTimeNanos;
                    }
                    try {
                        frameTypeTableMillis.put(keyType, frameRateTableMillis);
                    } catch (JSONException e2) {
                    }
                    windowData = this;
                }
                try {
                    pw.println(" frameRateStats=" + frameTypeTableMillis.toString(2));
                } catch (JSONException e3) {
                }
                pw.println(" frameRateTotalMillis=" + (frameRateTotalNanos / 1000000));
            }
            pw.println(" mSmoothTime=" + DataCollector.this.mSmoothestTime);
            pw.println(" mModerateTime=" + DataCollector.this.mModerateTime);
            pw.println(" mSlidingTime=" + DataCollector.this.mSlidingTime);
        }
    }

    public void doDump(final PrintWriter pw) {
        this.mWindowStats.forEach(new BiConsumer() { // from class: com.vivo.vspa.promotion.DataCollector$$ExternalSyntheticLambda0
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) throws JSONException {
                ((DataCollector.WindowData) obj2).dump(pw);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String frameTypeToString(int type, int rate) {
        switch (type) {
            case 1:
                return "inputIdle";
            case 2:
                return rate < 60 ? "dirtyAreaSmall" : "dirtyAreaBig";
            case 3:
                return "VFrameRate";
            case 5:
                return "inputActive";
            case 10:
                return "scroll";
            case 11:
                return "fling";
            case 12:
                return "animation";
            case 20:
                return "fixedRate";
            default:
                return VivoSupClipData.ClipLabel.VIVO_SUP_CLIP_LABEL_NONE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int toFrameRate(long frameIntervalNanos, int desiredFrameRate) {
        int frameRate = frameIntervalNanos > 0 ? (int) ((1.0E9d / frameIntervalNanos) + 0.5d) : 0;
        if (desiredFrameRate > 0 && Math.abs(desiredFrameRate - frameRate) < 5) {
            return desiredFrameRate;
        }
        int i = 0;
        while (true) {
            if (i >= FRAME_RATE_DEPT) {
                break;
            }
            if (frameRate >= FRAME_RATE_TABLE[i][1]) {
                i++;
            } else {
                frameRate = FRAME_RATE_TABLE[i][0];
                break;
            }
        }
        return Math.min(frameRate, AppTypeInfo.TYPE_SUB_CLOCK);
    }
}
