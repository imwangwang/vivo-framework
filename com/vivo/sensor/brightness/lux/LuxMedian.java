package com.vivo.sensor.brightness.lux;

import android.os.SystemClock;
import com.vivo.sensor.common.SElog;
import java.util.ArrayDeque;
import java.util.Arrays;

/* loaded from: classes.dex */
public class LuxMedian {
    private static final int DEFAULT_AVERAGE_LUX_CAPACITY = 3;
    private static final int DEFAULT_MEIDIAN_FILETER_CAPACITY = 8;
    private static final int ENHANCED_FILTER_LUX_KEPP_COUNT = 10;
    private static final String TAG = "LuxMedian";
    private ArrayDeque<Float> mAverageFilterQueue;
    private int mCurrentAverageFilterSize;
    private int mCurrentEnhancedLuxKeepCount;
    private int mCurrentMedianFilterSize;
    private float mLastTrustedLux;
    private ArrayDeque<Float> mMedianFilterQueue;
    private long mPreLuxTs;
    private boolean needResetFilter;

    private LuxMedian() {
        this.mPreLuxTs = -1L;
        this.mAverageFilterQueue = null;
        this.mMedianFilterQueue = null;
        this.mCurrentAverageFilterSize = -1;
        this.mCurrentMedianFilterSize = -1;
        this.needResetFilter = false;
        this.mLastTrustedLux = -1.0f;
        this.mCurrentEnhancedLuxKeepCount = 0;
        this.mAverageFilterQueue = new ArrayDeque<>(3);
        this.mMedianFilterQueue = new ArrayDeque<>(8);
        this.mCurrentAverageFilterSize = 3;
        this.mCurrentMedianFilterSize = 8;
    }

    private static class Singleton {
        private static final LuxMedian INSTANCE = new LuxMedian();

        private Singleton() {
        }
    }

    public static LuxMedian getInstance() {
        return Singleton.INSTANCE;
    }

    public float getAverageLux(float originalLux) {
        if (!isValidLuxTs(SystemClock.elapsedRealtime())) {
            resetMedianLux();
        }
        if (this.needResetFilter) {
            this.mAverageFilterQueue.clear();
            this.mMedianFilterQueue.clear();
            this.mLastTrustedLux = -1.0f;
            this.needResetFilter = false;
        }
        float averageLux = getAverageFilterLux(originalLux);
        return averageLux;
    }

    private float getAverageFilterLux(float originalLux) {
        try {
            if (this.mAverageFilterQueue == null || !offerLuxToFilter(originalLux, this.mAverageFilterQueue, this.mCurrentAverageFilterSize) || this.mAverageFilterQueue.size() <= 0) {
                return originalLux;
            }
            float sum = 0.0f;
            Float[] currentAverageFilter = (Float[]) this.mAverageFilterQueue.toArray(new Float[this.mAverageFilterQueue.size()]);
            for (int i = 0; i < this.mAverageFilterQueue.size(); i++) {
                sum += currentAverageFilter[i].floatValue();
            }
            float averageFilterLux = sum / this.mAverageFilterQueue.size();
            return averageFilterLux;
        } catch (Exception e) {
            SElog.e(TAG, "getAverageFilterLux error ", e);
            return originalLux;
        }
    }

    public float getMedianFilterLux(float averageLux) {
        float medianFilterLux = averageLux;
        try {
            try {
                if (this.mMedianFilterQueue != null && offerLuxToFilter(averageLux, this.mMedianFilterQueue, this.mCurrentMedianFilterSize)) {
                    Float[] currentMedianFilter = (Float[]) this.mMedianFilterQueue.toArray(new Float[this.mMedianFilterQueue.size()]);
                    Arrays.sort(currentMedianFilter);
                    medianFilterLux = currentMedianFilter[currentMedianFilter.length / 2].floatValue();
                }
                this.mPreLuxTs = SystemClock.elapsedRealtime();
                return medianFilterLux;
            } catch (Exception e) {
                SElog.e(TAG, "getMedianFilterLux fialed ,", e);
                return medianFilterLux;
            }
        } catch (Throwable th) {
            return medianFilterLux;
        }
    }

    public void resetMedianLux() {
        this.needResetFilter = true;
    }

    public float getEnhancedFilterLux(float medianLux) {
        if (this.mLastTrustedLux >= 100.0f && medianLux < 100.0f) {
            if (this.mCurrentEnhancedLuxKeepCount < 10) {
                this.mCurrentEnhancedLuxKeepCount++;
                return 100.0f;
            }
            this.mLastTrustedLux = medianLux;
            return medianLux;
        }
        this.mCurrentEnhancedLuxKeepCount = 0;
        this.mLastTrustedLux = medianLux;
        return medianLux;
    }

    private boolean isValidLuxTs(long now) {
        if (now - this.mPreLuxTs < 400 || this.mPreLuxTs < 0) {
            return true;
        }
        return false;
    }

    private boolean offerLuxToFilter(float lux, ArrayDeque<Float> luxFilterDeque, int currentLuxFilterSize) {
        if (luxFilterDeque.size() >= currentLuxFilterSize && luxFilterDeque.poll() == null) {
            return false;
        }
        boolean result = luxFilterDeque.offer(Float.valueOf(lux));
        return result;
    }
}
