package com.vivo.sensor.brightness.lux;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorManager;
import android.os.Looper;
import android.os.SystemClock;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveSwitch;
import com.vivo.sensor.brightness.curve.ThresholdChanged;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.modules.WindowBrightness;
import com.vivo.sensor.common.CommonUtil;
import com.vivo.sensor.common.RoBuild;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.sensor.info.InfoManager;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class LuxManager {
    private static final int DEFAULT_CCT_TYPE = 66557;
    private static final int FACE_FILL_LIGHT_TIME = 5200;
    private static final String TAG = "LuxManager";
    private static final float VALID_MIN_LUX = 0.0f;
    private static LuxManager mInstance = null;
    private Context mContext;
    private Looper mLooper;
    private ConcurrentHashMap<Long, Integer> mLuxList;
    private SDCImpl mSDCImpl;
    private SpeculateLux mSpeculateLux;
    private boolean turnOnAutoMode;
    private final Object mEventLock = new Object();
    private int mPastAverageLux = -1;
    private float mDynamicBrightnessScale = 1.0f;
    private long mLastDynamicBrightnessScaleChanged = -1;
    private float mPendingDynamicBrightnessScale = 1.0f;
    private boolean supportEnhancedFilter = false;
    private SensorManager mSensorManager = null;
    private Sensor mCctSensor = null;

    public static synchronized LuxManager getInstance() {
        if (mInstance == null) {
            mInstance = new LuxManager();
        }
        return mInstance;
    }

    private LuxManager() {
        this.mLuxList = null;
        this.mContext = null;
        this.mLooper = null;
        this.mSDCImpl = null;
        this.mContext = AutomaticBrightnessController.getContext();
        if (AutomaticBrightnessController.getLuxThread() != null) {
            this.mLooper = AutomaticBrightnessController.getLuxThread().getLooper();
            if (!RoBuild.isReportBuiredPoint()) {
                this.mLuxList = new ConcurrentHashMap<>();
            }
        }
        this.mSDCImpl = SDCImpl.getInstance(this.mContext);
        initializeCct();
    }

    private void initializeCct() {
        try {
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            if (this.mSensorManager != null) {
                this.mCctSensor = this.mSensorManager.getDefaultSensor(CommonUtil.getReflectTypeInt("android.hardware.Sensor", "TYPE_LIGHT_CCT", DEFAULT_CCT_TYPE));
            }
            if (isSupportCct()) {
                this.mSpeculateLux = new CctFusionLux(this.mContext, this.mLooper);
            }
        } catch (Exception e) {
            SElog.e(TAG, "initializeCCT failed", e);
        }
    }

    public float getOptimizedLux(SensorEvent event) {
        float lux = event.values[0];
        float[] lightEvent = event.values;
        BrightnessInfo.setMotionStatus(((int) event.values[8]) % 100);
        float lux2 = getValidLux(lux);
        float averageLux = getAverageLux(lux2);
        float medianFilterLux = getMedianLux(averageLux);
        float trustedLux = medianFilterLux;
        if (SensorConfig.supportEnhancedLuxFilter()) {
            trustedLux = getEnhancedFilterLux(medianFilterLux);
        }
        float kalmanLux = getKalmanLux(trustedLux);
        float speculatedLux = getSpeculatedLux(lightEvent, kalmanLux);
        float lightLeakLux = getLeakLight(speculatedLux);
        float motionLux = getMontionLux(lightLeakLux);
        float roundedLux = getRoundedLux(motionLux);
        float finalLux = getValidLux(roundedLux);
        if (Math.abs(finalLux - lux2) > 0.5f) {
            SElog.i(TAG, "getOptimizedLux lux = " + lux2 + "; averageLux = " + averageLux + "; medianLux =" + medianFilterLux + "; trustedLux = " + trustedLux + "; kalmanLux = " + kalmanLux + "; speculatedLux = " + speculatedLux + "; cctLux = " + event.values[7] + "; lightLeakLux = " + lightLeakLux + "; foldangle = " + InfoManager.getFoldAngle() + "; motionLux = " + motionLux + "; finalLux = " + finalLux);
        }
        return finalLux;
    }

    public void resetOptimizedLux() {
        LuxMedian.getInstance().resetMedianLux();
        if (this.mSpeculateLux != null) {
            this.mSpeculateLux.resetNewPolicyLux();
        }
    }

    private float getRoundedLux(float originalLux) {
        if (originalLux < 2.0f) {
            return (float) Math.floor(originalLux);
        }
        return Math.round(originalLux);
    }

    private float getValidLux(float originalLux) {
        if (originalLux > 10000.0f) {
            originalLux = 10000.0f;
        }
        if (originalLux < 0.0f) {
            return 0.0f;
        }
        return originalLux;
    }

    private float getAverageLux(float originalLux) {
        float resultLux = LuxMedian.getInstance().getAverageLux(originalLux);
        return resultLux;
    }

    private float getMedianLux(float averageLux) {
        float resultLux = LuxMedian.getInstance().getMedianFilterLux(averageLux);
        return resultLux;
    }

    private float getEnhancedFilterLux(float medianFilterLux) {
        float resultLux = LuxMedian.getInstance().getEnhancedFilterLux(medianFilterLux);
        return resultLux;
    }

    private float getKalmanLux(float originalLux) {
        float resultLux;
        synchronized (this.mEventLock) {
            resultLux = KalmanLux.getInstance().getKalmanLux(originalLux);
        }
        return resultLux;
    }

    private float getSpeculatedLux(float[] lightEvent, float originalLux) {
        if (this.mSpeculateLux == null) {
            return originalLux;
        }
        return this.mSpeculateLux.getSpeculatedLux(lightEvent, originalLux);
    }

    private float getLeakLight(float originalLux) {
        if (!BrightnessConfig.isLightLeak()) {
            return originalLux;
        }
        int brightness = BrightnessImpl.algo2Lcm(BrightnessInfo.getCurrentBrightFloat());
        int maxLcmBrightness = BrightnessConfig.maxLcmBrightness();
        float leakCompensation = Math.round(RootConfig.getLeakCompensation(maxLcmBrightness, brightness));
        if (leakCompensation == 0.0f) {
            return originalLux;
        }
        float rectifiedLux = originalLux - leakCompensation;
        if (rectifiedLux < 0.0f) {
            SElog.e(TAG, "rectifiedLux less than zero!");
            return 0.0f;
        }
        return rectifiedLux;
    }

    public boolean isSupportCct() {
        return this.mCctSensor != null;
    }

    private float getMontionLux(float originalLux) {
        if (MotionLuxManager.getInstance() != null) {
            return MotionLuxManager.getInstance().getMontionLux(originalLux);
        }
        return originalLux;
    }

    public int getPastAverageLux() {
        if (this.mSDCImpl != null) {
            return this.mSDCImpl.getPastAverageLux();
        }
        return this.mPastAverageLux;
    }

    public void handlePastLux(float lux) {
        long time = SystemClock.elapsedRealtime();
        try {
            Iterator<Map.Entry<Long, Integer>> iter = this.mLuxList.entrySet().iterator();
            float total = 0.0f;
            int count = 0;
            while (iter.hasNext()) {
                Map.Entry<Long, Integer> entry = iter.next();
                long internal = time - entry.getKey().longValue();
                if (internal <= 0 || internal > 1000) {
                    iter.remove();
                } else {
                    count++;
                    total += entry.getValue().intValue();
                }
            }
            if (count > 0) {
                this.mPastAverageLux = Math.round(total / count);
            } else {
                this.mPastAverageLux = -1;
            }
            this.mLuxList.put(Long.valueOf(time), Integer.valueOf(Math.round(lux)));
        } catch (Exception e) {
            SElog.e(TAG, "handlePastLux error", e);
        }
    }

    public boolean useThisLux(SensorEvent event) {
        if (!isSupportCct() || this.mSpeculateLux == null) {
            return true;
        }
        boolean ret = this.mSpeculateLux.useThisLux(event);
        return ret;
    }

    public float getFaceFillLightLux(long screenOnTs, int timeoutGap, float faceFillLightLux, float curLux) {
        float lux;
        long now = SystemClock.elapsedRealtime();
        float upLux = -1.0f;
        if (faceFillLightLux < 0.0f) {
            return curLux;
        }
        if (WindowBrightness.getInstance().isFaceUnlockTimeout(now, timeoutGap)) {
            return curLux;
        }
        if (now - screenOnTs < 5200) {
            lux = faceFillLightLux;
        } else {
            upLux = ThresholdChanged.getInstance(this.mContext).changeUpLux(CurveSwitch.getInstance(this.mContext).calcUpLux(faceFillLightLux));
            if (curLux >= upLux) {
                lux = curLux;
            } else {
                lux = faceFillLightLux;
            }
        }
        SElog.d(TAG, "final lux = " + lux + ", mFaceFillLightLux = " + faceFillLightLux + ", before lux = " + curLux + ", uplux = " + upLux + ", gap = " + (now - screenOnTs));
        return lux;
    }

    public float updateDynamicBrightnessScale(float lux, boolean calcNewBrightness) {
        float scale = 1.0f;
        if (!SensorConfig.supportDynamicBrightness()) {
            return 1.0f;
        }
        if (lux <= 5.0f) {
            scale = 0.4f;
        } else if (lux <= 10.0f) {
            scale = 0.5f;
        } else if (lux <= 15.0f) {
            scale = 0.6f;
        } else if (lux <= 20.0f) {
            scale = 0.7f;
        } else if (lux <= 25.0f) {
            scale = 0.8f;
        } else if (lux <= 30.0f) {
            scale = 0.9f;
        }
        long currentTime = SystemClock.elapsedRealtime();
        if (calcNewBrightness || this.turnOnAutoMode || (this.mDynamicBrightnessScale != scale && this.mPendingDynamicBrightnessScale == scale)) {
            if (calcNewBrightness || this.turnOnAutoMode || currentTime - this.mLastDynamicBrightnessScaleChanged >= 2000) {
                this.turnOnAutoMode = false;
                SElog.d(TAG, "updateDynamicBrightnessScale = " + this.mDynamicBrightnessScale + " scale " + scale + " lux " + lux);
                this.mDynamicBrightnessScale = scale;
                BrightnessInfo.setDynamicBrightnessScaleChanged(true);
            }
        } else {
            this.mLastDynamicBrightnessScaleChanged = currentTime;
        }
        this.mPendingDynamicBrightnessScale = scale;
        return this.mDynamicBrightnessScale;
    }

    public void setAutoEnable(boolean enable) {
        if (enable) {
            this.turnOnAutoMode = true;
            return;
        }
        this.mPendingDynamicBrightnessScale = 1.0f;
        this.mDynamicBrightnessScale = 1.0f;
        BrightnessInfo.setDynamicBrightnessScale(this.mDynamicBrightnessScale);
    }
}
