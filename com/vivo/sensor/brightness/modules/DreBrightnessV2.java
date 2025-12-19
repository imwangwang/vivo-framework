package com.vivo.sensor.brightness.modules;

import android.content.Context;
import android.os.Looper;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.min.MinimumBrightness;
import com.vivo.sensor.brightness.modules.AbsDreBrightness;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;

/* loaded from: classes.dex */
public class DreBrightnessV2 extends AbsDreBrightness {
    private static DreBrightnessV2 mDreBrightness = null;
    private static Object mLock = new Object();
    private MinimumBrightness mMinBrightness;
    private final String TAG = "DreBrightness";
    private int mDrePolicy = 0;
    private final float MaxBinPercentUpLimit = 0.9f;
    private float mPercent0To16 = 0.0f;
    private float mPercent240To255 = 0.0f;
    private int logCount = 0;

    private DreBrightnessV2(Context context, Looper looper) {
        this.mMinBrightness = null;
        AdjustRatio = 0.2f;
        this.mContext = context;
        this.mHandler = new AbsDreBrightness.DreBrightnessHandler(looper);
        this.mInfoManager = InfoManager.getInstance(this.mContext);
        this.mDPCCallback = InfoImpl.getDPCCallback();
        this.mMinBrightness = MinimumBrightness.getInstance();
    }

    public static DreBrightnessV2 getInstance(Context context, Looper looper) {
        DreBrightnessV2 dreBrightnessV2;
        synchronized (mLock) {
            if (mDreBrightness == null) {
                mDreBrightness = new DreBrightnessV2(context, looper);
            }
            dreBrightnessV2 = mDreBrightness;
        }
        return dreBrightnessV2;
    }

    public static DreBrightnessV2 getInstance() {
        DreBrightnessV2 dreBrightnessV2;
        synchronized (mLock) {
            dreBrightnessV2 = mDreBrightness;
        }
        return dreBrightnessV2;
    }

    @Override // com.vivo.sensor.brightness.modules.AbsDreBrightness
    public float getDreBr(float br) {
        if (!BrightnessInfo.getCurveName().equals("default")) {
            return br;
        }
        calcShouldEndDre();
        if (br <= 0.0f || this.mMeanValue < 0.0f || this.mResultBr <= 0.0f || this.mCurrentNit <= 0.0d) {
            if (BrightnessSynchronizer.floatEquals(br, -1.0f) && this.mCurrentNit >= 2.0d) {
                this.mCurrentNit = 2.0d;
            }
            return br;
        }
        double originNit = CurveConfig.algoFloat2Nit(br);
        double upLimitNit = 3.0d;
        switch (this.mDrePolicy) {
            case 0:
                upLimitNit = 3.0d;
                break;
            case 1:
                upLimitNit = 4.0d;
                break;
            case 2:
                upLimitNit = 5.0d;
                break;
        }
        if (BrightnessInfo.getCurveName().equals("default") && originNit > upLimitNit) {
            return br;
        }
        if (!this.mDreShouldEnd) {
            smoothDreBrightness();
            updateDreBrightness();
        }
        float finalBr = this.mResultBr;
        SElog.d("DreBrightness", "getDreBr get oldbr =" + br + ", final br=" + finalBr);
        return finalBr;
    }

    @Override // com.vivo.sensor.brightness.modules.AbsDreBrightness
    protected void calcDreBrightness() {
        if (this.mMeanValue < 0.0f) {
            return;
        }
        double nit = this.mCurrentNit;
        double lastTargetNit = this.mTargetNit;
        this.mTargetNit = nit;
        float ratio1 = this.mMaxBinPercent >= 0.9f ? 1.0f - this.mMaxBinPercent : this.mMaxBinPercent;
        float ratio2 = this.mPercent0To16 + (this.mPercent240To255 * AdjustRatio);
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
        printLog(originNit, lastTargetNit, ratio12, ratio22);
    }

    private double[] getNitFromCurve(float apl, float apl2) {
        int aplInt = Math.round(apl);
        int aplInt2 = Math.round(apl2);
        float currentHour = this.mMinBrightness.getCurrentHours();
        this.mDrePolicy = getDrePolicy(currentHour, this.mDisplayOrientation);
        double[] nit = CurveConfig.apl2NitDre(aplInt, aplInt2, this.mDrePolicy);
        return nit;
    }

    private void printLog(double[] originNit, double lastTargetNit, float ratio1, float ratio2) {
        if (this.logCount == 30 || Math.abs(this.mTargetNit - lastTargetNit) > 0.2d) {
            SElog.d("DreBrightness", "getNitFromCurve = " + originNit[0] + ", " + originNit[1] + ", " + originNit[2] + ", policy = " + this.mDrePolicy);
            SElog.d("DreBrightness", "calcDreBrightness meanValue = " + this.mMeanValue + ", meanValueOver16 = " + this.mMeanValueOver16 + ", ratio1=" + ratio1 + ", ratio2=" + ratio2 + ", final br=" + this.mResultBr + ", targetNit=" + this.mTargetNit + ", mCurrentNit=" + this.mCurrentNit);
        }
        this.logCount %= 30;
        this.logCount++;
    }

    @Override // com.vivo.sensor.brightness.modules.AbsDreBrightness
    protected double calcSmoothCurrentNit(double currentNit, double targetNit) {
        if (currentNit < targetNit) {
            this.mAlpha = 0.02f;
            double nit = Math.max((this.mAlpha * targetNit) + ((1.0f - this.mAlpha) * currentNit), this.mMinStepNit + currentNit);
            return nit;
        }
        this.mAlpha = 0.01f;
        double nit2 = Math.min((this.mAlpha * targetNit) + ((1.0f - this.mAlpha) * currentNit), currentNit - this.mMinStepNit);
        return nit2;
    }

    private int getDrePolicy(float currentHour, int orientation) {
        if (orientation == 1 && (currentHour <= 9.0f || currentHour >= 19.0f)) {
            return 0;
        }
        if (orientation == 0) {
            return (currentHour <= 9.0f || currentHour >= 19.0f) ? 1 : 2;
        }
        return 2;
    }

    @Override // com.vivo.sensor.brightness.modules.AbsDreBrightness
    protected void handleGrayState(long[] sampleComponent) {
        float f;
        float maxBinPercent;
        long sum = 0;
        float meanValue = 0.0f;
        long maxGray = 0;
        float maxBinPercent2 = 0.0f;
        float percent0To16 = 0.0f;
        float percent240To255 = 0.0f;
        int indexOf16 = 0;
        float meanValueOver16 = 0.0f;
        long sumOver16 = 0;
        float currentGray = 0.0f;
        int length = sampleComponent.length;
        float percentage = 0.0f;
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
                float maxBinPercent3 = maxBinPercent2;
                currentGray = ((i + 1) / length) * 255.0f;
                long sum2 = sum;
                long sum3 = sampleComponent[i];
                meanValue += ((lastCurrentGray + currentGray) / 2.0f) * sum3;
                percentage += p;
                if (lastCurrentGray >= 15.9d) {
                    if (indexOf16 == 0) {
                        int indexOf162 = i;
                        for (int j2 = i; j2 < length; j2++) {
                            sumOver162 += sampleComponent[j2];
                        }
                        indexOf16 = indexOf162;
                    }
                    meanValueOver16 += ((lastCurrentGray + currentGray) / 2.0f) * sampleComponent[i];
                }
                if (sampleComponent[i] <= maxGray) {
                    f = 100.0f;
                    maxBinPercent = maxBinPercent3;
                } else {
                    maxGray = sampleComponent[i];
                    f = 100.0f;
                    maxBinPercent = p / 100.0f;
                }
                if (lastCurrentGray < 16.0f) {
                    percent0To16 += p / f;
                }
                if (lastCurrentGray >= 239.0f) {
                    percent240To255 += p / f;
                }
                i++;
                maxBinPercent2 = maxBinPercent;
                sumOver16 = sumOver162;
                sum = sum2;
            }
            float maxBinPercent4 = maxBinPercent2;
            long sumOver164 = sumOver16;
            meanValue /= sum;
            if (sumOver164 > 0) {
                meanValueOver16 /= sumOver164;
                maxBinPercent2 = maxBinPercent4;
            } else {
                maxBinPercent2 = maxBinPercent4;
            }
        }
        if (this.mMaxBinPercent != maxBinPercent2 || this.mPercent0To16 != percent0To16 || this.mMeanValue != meanValue || this.mMeanValueOver16 != meanValueOver16 || this.mPercent240To255 != percent240To255) {
            this.mMaxBinPercent = maxBinPercent2;
            this.mPercent0To16 = percent0To16;
            this.mPercent240To255 = percent240To255;
            this.mMeanValue = meanValue;
            this.mMeanValueOver16 = meanValueOver16;
            calcDreBrightness();
        }
    }
}
