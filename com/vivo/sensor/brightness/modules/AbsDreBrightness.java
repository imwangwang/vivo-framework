package com.vivo.sensor.brightness.modules;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.FtFeature;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.brightness.cover.LightCoverManager;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.info.VivoSensorCallback;

/* loaded from: classes.dex */
public class AbsDreBrightness {
    private final String DRE_MODE_ENABLED;
    private final int MSG_CALC_DRE_BRIGHTNESS;
    private final int MSG_GET_AUTO_MODE;
    private final int MSG_GET_DRE_MODE;
    private final int MSG_HANDLE_GRAY_STATE;
    private final int MSG_HANDLE_NEW_LUX;
    private final String TAG;
    protected float mAlpha;
    protected Context mContext;
    protected double mCurrentNit;
    VivoSensorCallback.DPCCallback mDPCCallback;
    protected int mDisplayOrientation;
    private boolean mDreEnable;
    private DreGrayStateMonitorCallBack mDreGrayStateMonitorCallBack;
    protected boolean mDreShouldEnd;
    private long mExitDreTime;
    private long mGrayTrackerTime;
    protected Handler mHandler;
    protected InfoManager mInfoManager;
    private int mLux;
    protected float mMaxBinPercent;
    protected float mMeanValue;
    protected float mMeanValueOver16;
    protected double mMinStepNit;
    private boolean mPendingExitDre;
    protected float mPercent0To15;
    protected float mResultBr;
    protected double mTargetNit;
    private boolean mUseAutoBrightness;
    private boolean mUseDre;
    protected float[] mWeight;
    private static AbsDreBrightness mAbsDreBrightness = null;
    private static Object mLock = new Object();
    protected static float AdjustRatio = 1.0f;

    public interface DreGrayStateMonitorCallBack {
        void registerGrayStateCallBack();

        void setGrayTrackerDelayTime(long j);

        void setLtmOn(Context context, boolean z, int i);

        void unregisterGrayStateCallBack();
    }

    protected AbsDreBrightness(Context context, Looper looper) {
        this.TAG = "DreBrightness";
        this.DRE_MODE_ENABLED = "vivo_vico_color_temperature_mode";
        this.MSG_HANDLE_NEW_LUX = 1;
        this.MSG_HANDLE_GRAY_STATE = 2;
        this.MSG_GET_DRE_MODE = 3;
        this.MSG_GET_AUTO_MODE = 4;
        this.MSG_CALC_DRE_BRIGHTNESS = 5;
        this.mDreGrayStateMonitorCallBack = null;
        this.mInfoManager = null;
        this.mHandler = null;
        this.mContext = null;
        this.mCurrentNit = -1.0d;
        this.mTargetNit = 2.0d;
        this.mDreShouldEnd = true;
        this.mLux = -1;
        this.mDreEnable = false;
        this.mUseDre = false;
        this.mUseAutoBrightness = true;
        this.mPendingExitDre = false;
        this.mExitDreTime = -1L;
        this.mWeight = new float[]{-1.0f, -1.0f, -1.0f};
        this.mMeanValue = -1.0f;
        this.mMeanValueOver16 = -1.0f;
        this.mMaxBinPercent = 0.0f;
        this.mPercent0To15 = 0.0f;
        this.mResultBr = -1.0f;
        this.mDisplayOrientation = 1;
        this.mAlpha = 0.01f;
        this.mMinStepNit = 0.003d;
        this.mGrayTrackerTime = 33L;
        this.mContext = context;
        this.mHandler = new DreBrightnessHandler(looper);
        this.mInfoManager = InfoManager.getInstance(this.mContext);
        this.mDPCCallback = InfoImpl.getDPCCallback();
    }

    protected AbsDreBrightness() {
        this.TAG = "DreBrightness";
        this.DRE_MODE_ENABLED = "vivo_vico_color_temperature_mode";
        this.MSG_HANDLE_NEW_LUX = 1;
        this.MSG_HANDLE_GRAY_STATE = 2;
        this.MSG_GET_DRE_MODE = 3;
        this.MSG_GET_AUTO_MODE = 4;
        this.MSG_CALC_DRE_BRIGHTNESS = 5;
        this.mDreGrayStateMonitorCallBack = null;
        this.mInfoManager = null;
        this.mHandler = null;
        this.mContext = null;
        this.mCurrentNit = -1.0d;
        this.mTargetNit = 2.0d;
        this.mDreShouldEnd = true;
        this.mLux = -1;
        this.mDreEnable = false;
        this.mUseDre = false;
        this.mUseAutoBrightness = true;
        this.mPendingExitDre = false;
        this.mExitDreTime = -1L;
        this.mWeight = new float[]{-1.0f, -1.0f, -1.0f};
        this.mMeanValue = -1.0f;
        this.mMeanValueOver16 = -1.0f;
        this.mMaxBinPercent = 0.0f;
        this.mPercent0To15 = 0.0f;
        this.mResultBr = -1.0f;
        this.mDisplayOrientation = 1;
        this.mAlpha = 0.01f;
        this.mMinStepNit = 0.003d;
        this.mGrayTrackerTime = 33L;
    }

    public static AbsDreBrightness getInstance(Context context, Looper looper) {
        AbsDreBrightness absDreBrightness;
        synchronized (mLock) {
            if (mAbsDreBrightness == null) {
                boolean isDreV2 = FtFeature.getFeatureAttribute("vivo.vicomode.color.temperature", "dark_sleep_v2", "false").equals("true");
                if (isDreV2) {
                    mAbsDreBrightness = DreBrightnessV2.getInstance(context, looper);
                } else {
                    mAbsDreBrightness = new AbsDreBrightness(context, looper);
                }
            }
            absDreBrightness = mAbsDreBrightness;
        }
        return absDreBrightness;
    }

    public static AbsDreBrightness getInstance() {
        AbsDreBrightness absDreBrightness;
        synchronized (mLock) {
            absDreBrightness = mAbsDreBrightness;
        }
        return absDreBrightness;
    }

    public void registerDreBrightnessCallBack(DreGrayStateMonitorCallBack callback) {
        this.mDreGrayStateMonitorCallBack = callback;
    }

    public void startGrayStateMonitor(long delay) {
        if (this.mDreGrayStateMonitorCallBack != null) {
            this.mDreGrayStateMonitorCallBack.registerGrayStateCallBack();
            this.mDreGrayStateMonitorCallBack.setGrayTrackerDelayTime(delay);
        }
    }

    public void stopGrayStateMonitor() {
        if (this.mDreGrayStateMonitorCallBack != null) {
            this.mDreGrayStateMonitorCallBack.unregisterGrayStateCallBack();
        }
    }

    public float getDreBr(float br) {
        calcShouldEndDre();
        if (br <= 0.0f || this.mMeanValue < 0.0f || this.mResultBr <= 0.0f || this.mCurrentNit <= 0.0d) {
            if (BrightnessSynchronizer.floatEquals(br, -1.0f) && this.mCurrentNit >= 2.0d) {
                this.mCurrentNit = 2.0d;
            }
            return br;
        }
        double originNit = CurveConfig.algoFloat2Nit(br);
        if (BrightnessInfo.getCurveName().equals("default") && originNit > 3.0d) {
            return br;
        }
        if (!this.mDreShouldEnd) {
            smoothDreBrightness();
            updateDreBrightness();
        }
        float finalBr = this.mResultBr;
        if (!BrightnessInfo.getCurveName().equals("default")) {
            if (originNit <= 2.0d) {
                return finalBr;
            }
            finalBr = CurveConfig.lcm2Algo(CurveConfig.nit2Lcm((originNit - 2.0d) + this.mCurrentNit));
        }
        SElog.d("DreBrightness", "getDreBr get oldbr =" + br + ", final br=" + finalBr);
        return finalBr;
    }

    public boolean dreShouldEnd() {
        return this.mDreShouldEnd;
    }

    public void handleDreEnable() {
        this.mHandler.removeMessages(4);
        this.mHandler.sendEmptyMessage(4);
        this.mHandler.removeMessages(3);
        this.mHandler.sendEmptyMessage(3);
    }

    public void notifyDreLux(int lux) {
        this.mLux = lux;
        if (this.mLux == 0 || this.mLux > 3) {
            this.mHandler.removeMessages(1);
            this.mHandler.sendEmptyMessage(1);
        }
    }

    public void notifyDreGrayState(long[] sampleComponent) {
        if (!this.mUseDre) {
            return;
        }
        Message msg = new Message();
        msg.what = 2;
        msg.obj = sampleComponent;
        this.mHandler.removeMessages(2);
        this.mHandler.sendMessage(msg);
    }

    public void notifyAutoMode() {
        this.mHandler.removeMessages(4);
        this.mHandler.sendEmptyMessage(4);
    }

    public void notifyDisplayOrientation(int orientation) {
        this.mDisplayOrientation = orientation;
    }

    private boolean handleExitLuxDelayTime() {
        long now = SystemClock.elapsedRealtime();
        if (this.mPendingExitDre && now - this.mExitDreTime > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS) {
            return true;
        }
        return false;
    }

    private double[] getNitFromCurve(float apl, float apl2) {
        int aplInt = Math.round(apl);
        int aplInt2 = Math.round(apl2);
        double[] nit = CurveConfig.apl2NitDre(aplInt, aplInt2);
        return nit;
    }

    protected float rectifyRatio(float ratio) {
        if (ratio < 0.0f) {
            return 0.0f;
        }
        if (ratio > 1.0f) {
            return 1.0f;
        }
        return ratio;
    }

    public class DreBrightnessHandler extends Handler {
        public DreBrightnessHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    AbsDreBrightness.this.handleDreNewLux();
                    break;
                case 2:
                    if (msg.obj != null) {
                        AbsDreBrightness.this.handleGrayState((long[]) msg.obj);
                        break;
                    }
                    break;
                case 3:
                    AbsDreBrightness.this.getDreMode();
                    break;
                case 4:
                    AbsDreBrightness.this.getAutoMode();
                    break;
                case 5:
                    AbsDreBrightness.this.calcDreBrightness();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDreNewLux() {
        if (this.mLux == 0 && !this.mUseDre && this.mDreEnable) {
            startGrayStateMonitor(this.mGrayTrackerTime);
            enterDre();
            return;
        }
        if (this.mLux > 3 && this.mUseDre) {
            boolean isCover = LightCoverManager.getInstance(this.mContext).isLightCover();
            if (!isCover && !this.mPendingExitDre) {
                this.mPendingExitDre = true;
            } else if (!isCover && handleExitLuxDelayTime()) {
                exitDre();
            }
        }
    }

    private void enterDre() {
        this.mUseDre = true;
        SElog.d("DreBrightness", "enter dre brightness");
        this.mCurrentNit = 2.0d;
        BrightnessInfo.setUseDreBrightness(true);
        if (this.mDreGrayStateMonitorCallBack != null) {
            this.mDreGrayStateMonitorCallBack.setLtmOn(this.mContext, true, ActivityManager.getCurrentUser());
        }
    }

    private void exitDre() {
        this.mUseDre = false;
        this.mCurrentNit = -1.0d;
        stopGrayStateMonitor();
        SElog.d("DreBrightness", "exit dre brightness");
        BrightnessInfo.setUseDreBrightness(false);
        if (this.mDreGrayStateMonitorCallBack != null) {
            this.mDreGrayStateMonitorCallBack.setLtmOn(this.mContext, false, ActivityManager.getCurrentUser());
        }
    }

    protected void calcDreBrightness() {
        if (this.mMeanValue < 0.0f) {
            return;
        }
        double nit = this.mCurrentNit;
        double lastTargetNit = this.mTargetNit;
        this.mTargetNit = nit;
        float ratio1 = 1.0f - this.mMaxBinPercent;
        float ratio2 = this.mPercent0To15 * AdjustRatio;
        float ratio12 = rectifyRatio(ratio1);
        float ratio22 = rectifyRatio(ratio2);
        this.mWeight[0] = (1.0f - ratio22) * ratio12;
        this.mWeight[1] = (1.0f - ratio22) * (1.0f - ratio12);
        this.mWeight[2] = ratio22;
        double[] originNit = getNitFromCurve(this.mMeanValue, this.mMeanValueOver16);
        this.mTargetNit = (this.mWeight[0] * originNit[0]) + (this.mWeight[1] * originNit[1]) + (this.mWeight[2] * originNit[2]);
        double nit2 = calcSmoothCurrentNit(this.mCurrentNit, this.mTargetNit);
        if (nit2 < 0.0d) {
            nit2 = this.mCurrentNit;
        }
        calcShouldEndDre();
        if (!this.mDreShouldEnd) {
            updateDreBrightness();
        }
        this.mCurrentNit = nit2;
        this.mResultBr = CurveConfig.lcm2Algo(CurveConfig.nit2Lcm(nit2));
        if (Math.abs(this.mTargetNit - lastTargetNit) > 0.2d) {
            SElog.d("DreBrightness", "calcDreBrightness meanValue = " + this.mMeanValue + ", meanValueOver16 = " + this.mMeanValueOver16 + ", ratio1=" + ratio12 + ", ratio2=" + ratio22 + ", final br=" + this.mResultBr + ", targetNit=" + this.mTargetNit + ", mCurrentNit=" + this.mCurrentNit);
        }
    }

    protected void calcShouldEndDre() {
        if (Math.abs(this.mCurrentNit - this.mTargetNit) < this.mMinStepNit) {
            this.mDreShouldEnd = true;
        } else {
            this.mDreShouldEnd = false;
        }
    }

    protected void smoothDreBrightness() {
        this.mCurrentNit = calcSmoothCurrentNit(this.mCurrentNit, this.mTargetNit);
        this.mResultBr = CurveConfig.lcm2Algo(CurveConfig.nit2Lcm(this.mCurrentNit));
    }

    protected double calcSmoothCurrentNit(double currentNit, double targetNit) {
        if (currentNit < targetNit) {
            double nit = Math.max((this.mAlpha * targetNit) + ((1.0f - this.mAlpha) * currentNit), this.mMinStepNit + currentNit);
            return nit;
        }
        double nit2 = Math.min((this.mAlpha * targetNit) + ((1.0f - this.mAlpha) * currentNit), currentNit - this.mMinStepNit);
        return nit2;
    }

    protected void updateDreBrightness() {
        if (!this.mDreShouldEnd) {
            if (this.mDPCCallback != null) {
                this.mDPCCallback.updateVivoSensorState(7);
            } else {
                SElog.d("DreBrightness", "mDPCCallback is null, retrying");
                this.mDPCCallback = InfoImpl.getDPCCallback();
            }
        }
    }

    protected void handleGrayState(long[] sampleComponent) {
        int length;
        float meanValue;
        float percentage;
        float f;
        float maxBinPercent;
        long sum = 0;
        float percentage2 = 0.0f;
        float maxBinPercent2 = 0.0f;
        long maxGray = 0;
        float maxBinPercent3 = 0.0f;
        float percent0To15 = 0.0f;
        int indexOf16 = 0;
        float meanValueOver16 = 0.0f;
        long sumOver16 = 0;
        float currentGray = 0.0f;
        for (long j : sampleComponent) {
            sum += j;
        }
        if (sum > 0) {
            int i = 0;
            while (i < length) {
                long sumOver162 = sumOver16;
                long sumOver163 = sampleComponent[i];
                float p = (sumOver163 / sum) * 100.0f;
                float lastCurrentGray = currentGray;
                float maxBinPercent4 = maxBinPercent3;
                currentGray = ((i + 1) / length) * 255.0f;
                int length2 = length;
                float meanValue2 = maxBinPercent2 + (((lastCurrentGray + currentGray) / 2.0f) * sampleComponent[i]);
                float percentage3 = percentage2 + p;
                if (lastCurrentGray < 15.9d) {
                    meanValue = meanValue2;
                    length = length2;
                    percentage = percentage3;
                } else {
                    if (indexOf16 != 0) {
                        length = length2;
                    } else {
                        indexOf16 = i;
                        int j2 = i;
                        while (true) {
                            length = length2;
                            if (j2 >= length) {
                                break;
                            }
                            sumOver162 += sampleComponent[j2];
                            j2++;
                            length2 = length;
                        }
                    }
                    percentage = percentage3;
                    meanValue = meanValue2;
                    meanValueOver16 += ((lastCurrentGray + currentGray) / 2.0f) * sampleComponent[i];
                }
                if (sampleComponent[i] <= maxGray) {
                    f = 100.0f;
                    maxBinPercent = maxBinPercent4;
                } else {
                    maxGray = sampleComponent[i];
                    f = 100.0f;
                    maxBinPercent = p / 100.0f;
                }
                if (lastCurrentGray < 15.0f) {
                    percent0To15 += p / f;
                }
                i++;
                maxBinPercent3 = maxBinPercent;
                maxBinPercent2 = meanValue;
                sumOver16 = sumOver162;
                percentage2 = percentage;
            }
            float maxBinPercent5 = maxBinPercent3;
            long sumOver164 = sumOver16;
            maxBinPercent2 /= sum;
            if (sumOver164 > 0) {
                meanValueOver16 /= sumOver164;
                maxBinPercent3 = maxBinPercent5;
            } else {
                maxBinPercent3 = maxBinPercent5;
            }
        }
        if (this.mMaxBinPercent != maxBinPercent3 || this.mPercent0To15 != percent0To15 || this.mMeanValue != maxBinPercent2 || this.mMeanValueOver16 != meanValueOver16) {
            this.mMaxBinPercent = maxBinPercent3;
            this.mPercent0To15 = percent0To15;
            this.mMeanValue = maxBinPercent2;
            this.mMeanValueOver16 = meanValueOver16;
            calcDreBrightness();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getDreMode() {
        boolean dreEnable = false;
        int intelliProtect = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), "vivo_vico_color_temperature_mode", 0, ActivityManager.getCurrentUser());
        int nightEnabled = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), AbsVicoBrightness.DISPLAY_EYE_PROTECT, 0, ActivityManager.getCurrentUser());
        if (intelliProtect == 1 && nightEnabled == 1 && this.mUseAutoBrightness) {
            dreEnable = true;
        }
        SElog.d("DreBrightness", "getDreMode intelliProtect = " + intelliProtect + ", nightEnabled = " + nightEnabled);
        if (dreEnable != this.mDreEnable) {
            if (!dreEnable) {
                exitDre();
            }
            this.mDreEnable = dreEnable;
            this.mHandler.removeMessages(1);
            this.mHandler.sendEmptyMessage(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getAutoMode() {
        int auto = Settings.System.getIntForUser(this.mContext.getContentResolver(), "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
        if (this.mUseAutoBrightness && auto == 0) {
            this.mUseAutoBrightness = false;
            this.mDreEnable = false;
            exitDre();
        }
        if (!this.mUseAutoBrightness && auto == 1) {
            this.mUseAutoBrightness = true;
            getDreMode();
        }
    }
}
