package com.vivo.sensor.brightness.dimming;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.sensor.info.InfoManager;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

/* loaded from: classes.dex */
public class PanelDimmingSimulator {
    private static final int MSG_GET_PANELDIMMING_START = 3;
    private static final int MSG_UPDATE_PANEL_BRIGHTNESS = 1;
    private static final String TAG = "PanelDimmingSimulator";
    private static final int TARGETSIZE = 10;
    private static PanelDimmingSimulator mInstance = null;
    private float immediatelyValue;
    private Context mContext;
    private long mGap;
    private PanelDimmingBrightnessHandler mHandler;
    private int mSectionDistance;
    private int mStep;
    private int mDimmingSpeed = DimmingConfig.getPanelDimmingSpeed();
    private int mStartPanelBrightness = SensorConfig.algo2Lcm(SensorConfig.getBootBrightness());
    private int mPanelBrightness = BrightnessConfig.getBootBrightness();
    private int targetIndex = 0;
    private int mDisablePanelDimmingSwitch = 0;
    private float mLastPanelBrightness = SensorConfig.getBootBrightness();
    Queue<Float> mTargetfloat = new LinkedList();
    private float curTarget = SensorConfig.getBootBrightness();
    private boolean mIsDimmingFinish = true;
    private Boolean mIsNeedSetFlag4PWMChange = false;
    private float lastBr = SensorConfig.getBootBrightness();
    private float mInvisibleBr = Float.NaN;
    private long mLastGetBrTs = -1;
    private HashMap<Integer, Integer> refreshRateAndDimStepPair = new HashMap<Integer, Integer>() { // from class: com.vivo.sensor.brightness.dimming.PanelDimmingSimulator.1
        {
            put(1, 100);
            put(60, 8);
            put(120, 16);
        }
    };

    public static PanelDimmingSimulator getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new PanelDimmingSimulator(context);
        }
        return mInstance;
    }

    private PanelDimmingSimulator(Context context) {
        startHandler();
        this.mContext = context;
    }

    private void startHandler() {
        this.mHandler = new PanelDimmingBrightnessHandler(InfoManager.getThread().getLooper());
    }

    public float getPanelDimmingBrightness(float brightness, boolean mInvisibleBrightChange, int displayID) {
        if (brightness >= 0.0f && this.mInvisibleBr >= 0.0f && isBeyondFrame()) {
            SElog.d(TAG, "getBrightness too often, return mInvisibleBr=" + this.mInvisibleBr);
            return this.mInvisibleBr;
        }
        this.mInvisibleBr = brightness;
        sendCurrentFloat(this.mInvisibleBr);
        return outputBrightness();
    }

    private void sendCurrentFloat(float curFloat) {
        this.mGap = (long) (1000.0f / InfoManager.getInstance(this.mContext).getDisplayRefreshRate());
        deQueueScreenOff(curFloat);
        inQueueFirstTime(curFloat);
        if (this.mTargetfloat.size() < 1 && this.mIsDimmingFinish) {
            SElog.d(TAG, "mIsDimmingFinish: " + this.mIsDimmingFinish);
        }
        if (this.mTargetfloat != null && this.mTargetfloat.size() > 0) {
            SElog.d(TAG, "br queue headValue: " + SensorConfig.algo2Lcm(this.mTargetfloat.peek().floatValue()));
        }
    }

    private void deQueueScreenOff(float curFloat) {
        if (curFloat <= 0.0f) {
            while (this.mTargetfloat.size() >= 1) {
                this.mTargetfloat.poll();
            }
            this.mIsDimmingFinish = true;
            this.mLastPanelBrightness = -1.0f;
            this.mIsNeedSetFlag4PWMChange = false;
        }
    }

    private void inQueueFirstTime(float curFloat) {
        if (!BrightnessSynchronizer.floatEquals(curFloat, this.mLastPanelBrightness)) {
            this.mIsDimmingFinish = false;
            this.mTargetfloat.offer(Float.valueOf(curFloat));
            if (this.mTargetfloat.size() > 10) {
                this.mTargetfloat.poll();
            }
            this.mLastPanelBrightness = curFloat;
        }
    }

    private float outputBrightness() {
        if (this.mInvisibleBr > 0.0f && this.lastBr < 0.0f) {
            this.mInvisibleBr = getPanelDimmingBrightness(true);
        } else if (this.mInvisibleBr > 0.0f && this.lastBr > 0.0f) {
            this.mInvisibleBr = getPanelDimmingBrightness(false);
        } else {
            this.mStartPanelBrightness = SensorConfig.algo2Lcm(this.mInvisibleBr);
            this.mIsDimmingFinish = true;
        }
        this.lastBr = this.mInvisibleBr;
        return this.mInvisibleBr;
    }

    private float getPanelDimmingBrightness(boolean isScreenOnFirstSet) {
        boolean noBeyondTarget;
        if (this.mTargetfloat.size() >= 1) {
            this.curTarget = this.mTargetfloat.poll().floatValue();
            setFirstPenalBrightness(this.curTarget);
            if (isScreenOnFirstSet) {
                this.mStartPanelBrightness = SensorConfig.algo2Lcm(this.curTarget);
                this.mIsDimmingFinish = true;
                return this.curTarget;
            }
            SElog.d(TAG, "br changed, start PanelDimming beginFloat: " + this.mStartPanelBrightness + "; sectionDistance: " + this.mSectionDistance + "; step:[" + this.refreshRateAndDimStepPair.get(1) + ", " + this.refreshRateAndDimStepPair.get(60) + ", " + this.refreshRateAndDimStepPair.get(120) + "]; gap: " + this.mGap + "; refreshRate: " + InfoManager.getInstance(this.mContext).getDisplayRefreshRate() + "; mIsNeedSetFlag4PWMChange: " + this.mIsNeedSetFlag4PWMChange);
        }
        this.mStep = getDimStep(InfoManager.getInstance(this.mContext).getDisplayRefreshRate());
        if (SensorConfig.algo2Lcm(this.curTarget) == this.mStartPanelBrightness) {
            this.mStartPanelBrightness = SensorConfig.algo2Lcm(this.curTarget);
            if (this.mTargetfloat.size() == 0) {
                this.mIsDimmingFinish = true;
                return this.curTarget;
            }
        }
        this.mPanelBrightness = this.mStep + this.mPanelBrightness;
        specifyBrightness4PWM();
        if (this.mSectionDistance > 0) {
            noBeyondTarget = this.mPanelBrightness < SensorConfig.algo2Lcm(this.curTarget);
        } else {
            noBeyondTarget = this.mPanelBrightness > SensorConfig.algo2Lcm(this.curTarget);
        }
        if (!BrightnessSynchronizer.floatEquals(this.curTarget, SensorConfig.lcm2Algo(this.mPanelBrightness)) && noBeyondTarget) {
            this.mStartPanelBrightness = this.mPanelBrightness;
            this.mIsDimmingFinish = false;
            return SensorConfig.lcm2Algo(this.mPanelBrightness);
        }
        this.mStartPanelBrightness = SensorConfig.algo2Lcm(this.curTarget);
        if (this.mTargetfloat.size() == 0) {
            this.mIsDimmingFinish = true;
        }
        return this.curTarget;
    }

    private void setFirstPenalBrightness(float curTarget) {
        this.mPanelBrightness = this.mStartPanelBrightness;
        this.mSectionDistance = SensorConfig.algo2Lcm(curTarget) - this.mStartPanelBrightness;
        if (DimmingConfig.getLowLevelFlag() != 1) {
            if (this.mStartPanelBrightness <= DimmingConfig.getLowLevelFlag() && SensorConfig.algo2Lcm(curTarget) >= DimmingConfig.getHighLevelFlag()) {
                this.mIsNeedSetFlag4PWMChange = true;
            } else if (this.mStartPanelBrightness >= DimmingConfig.getHighLevelFlag() && SensorConfig.algo2Lcm(curTarget) <= DimmingConfig.getLowLevelFlag()) {
                this.mIsNeedSetFlag4PWMChange = true;
            } else {
                this.mIsNeedSetFlag4PWMChange = false;
            }
        }
        calcDimSteps(this.mSectionDistance);
    }

    private void calcDimSteps(int sectionDistance) {
        if (DimmingConfig.getPanelDimmingSpeed() > 0) {
            int dimmingSpeed = DimmingConfig.getPanelDimmingSpeed();
            int step = calcPerRefreshRateDimStep(sectionDistance, dimmingSpeed);
            this.refreshRateAndDimStepPair.put(60, Integer.valueOf(step));
        }
        if (DimmingConfig.getPanelDimmingSpeed2() > 0) {
            int dimmingSpeed2 = DimmingConfig.getPanelDimmingSpeed2();
            int step2 = calcPerRefreshRateDimStep(sectionDistance, dimmingSpeed2);
            this.refreshRateAndDimStepPair.put(120, Integer.valueOf(step2));
        }
        this.refreshRateAndDimStepPair.put(1, Integer.valueOf(this.mSectionDistance));
    }

    private int calcPerRefreshRateDimStep(int sectionDistance, int dimmingSpeed) {
        int step;
        if (sectionDistance > 0) {
            step = (int) Math.ceil(sectionDistance / dimmingSpeed);
        } else {
            step = (int) Math.floor(sectionDistance / dimmingSpeed);
        }
        if (Math.abs(step) < 2) {
            int step2 = sectionDistance > 0 ? 1 : -1;
            return step2;
        }
        return step;
    }

    private int getDimStep(float refreshRate) {
        if (this.mDisablePanelDimmingSwitch == 1) {
            refreshRate = 1.0f;
        }
        if (this.refreshRateAndDimStepPair.containsKey(Integer.valueOf((int) refreshRate))) {
            return this.refreshRateAndDimStepPair.get(Integer.valueOf((int) refreshRate)).intValue();
        }
        return this.refreshRateAndDimStepPair.get(60).intValue();
    }

    private void specifyBrightness4PWM() {
        if (this.mIsNeedSetFlag4PWMChange.booleanValue()) {
            if (this.mStep > 0 && this.mPanelBrightness > DimmingConfig.getLowLevelFlag()) {
                this.mPanelBrightness = DimmingConfig.getHighLevelFlag();
                this.mIsNeedSetFlag4PWMChange = false;
            }
            if (this.mStep < 0 && this.mPanelBrightness < DimmingConfig.getHighLevelFlag()) {
                this.mPanelBrightness = DimmingConfig.getLowLevelFlag();
                this.mIsNeedSetFlag4PWMChange = false;
            }
        }
    }

    private boolean isBeyondFrame() {
        long now = SystemClock.elapsedRealtime();
        if (now - this.mLastGetBrTs < 6) {
            return true;
        }
        this.mLastGetBrTs = now;
        return false;
    }

    public void disablePanelDimming(int disablePanelDimmingSwitch) {
        this.mDisablePanelDimmingSwitch = disablePanelDimmingSwitch;
    }

    private class PanelDimmingBrightnessHandler extends Handler {
        public PanelDimmingBrightnessHandler(Looper looper) {
            super(looper);
        }

        /* JADX WARN: Failed to find 'out' block for switch in B:3:0x0002. Please report as an issue. */
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
            }
        }
    }

    public boolean isCurrentDisplaySupport(int displayId) {
        return displayId == 0;
    }

    public boolean shouldEnd() {
        return this.mIsDimmingFinish;
    }
}
