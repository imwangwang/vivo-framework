package com.vivo.common.adj;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemProperties;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import java.util.Vector;

/* loaded from: classes.dex */
public class BrightnessAdjust {
    private static final int DEVICE_STATE_CAMERA_SELFIE = 101;
    private static final int DEVICE_STATE_DOUBLE_SCREEN = 100;
    private static final int DEVICE_STATE_FOLD = 0;
    private static final int DEVICE_STATE_QUIT_CAMERA_SELFIE = 102;
    private static final int DEVICE_STATE_UNFOLD = 1;
    private static final float MAX_BRIGHT_BAR_ADJ = 1.0f;
    private static final float MIN_BRIGHT_BAR_PROGREEE = 1.0f;
    private static final String TAG = "BrightnessAdjust";
    private static Vector<Double> mBrightnessBarParam;
    private static Vector<Double> mBrightnessBarParamUnfold;
    private static Vector<Double> mCurPara;
    private static double[][] mDefaultDynamicBrightnessNitSection;
    private static double[] mDynamicBrightnessNitSection;
    private static double[][] mDynamicBrightnessPro2NitParams;
    private static int[] mDynamicBrightnessProSection;
    private static Handler mHandler;
    private static double[] mNitSection;
    private static double[] mParamASection;
    private static double[] mParamBSection;
    private static int[] mProSection;
    private Context mContext;
    private static boolean DEBUG = SystemProperties.getBoolean("debug.bright.mapping", false);
    private static BrightnessAdjust mInstance = null;
    private static double mPARAM_A = -1.803082050717037E-5d;
    private static double mPARAM_B = 0.022908484588825d;
    private static double mPARAM_C = 1.232846971071544d;
    private static float MAX_BRIGHT_BAR_PROGREEE = 29824.0f;
    private static float MIN_BRIGHT_BRA_ADJ = 3.3530043E-5f;
    private static HandlerThread callBackThread = null;
    private static int mDeviceState = 0;
    private boolean isUseNitBrightnessBar = BrightnessConfig.isUseNitBrightnessBar();
    private float mLastDynamicBrightessScale = 1.0f;

    public static BrightnessAdjust getInstance(Context context) {
        if (mInstance == null) {
            synchronized (BrightnessAdjust.class) {
                if (mInstance == null) {
                    mInstance = new BrightnessAdjust(context);
                }
            }
        }
        return mInstance;
    }

    private BrightnessAdjust(Context context) {
        this.mContext = context;
        mBrightnessBarParam = BrightnessAdjustConfig.getBrightnessBarParam();
        mCurPara = mBrightnessBarParam;
        if (BrightnessImpl.isMultilevel()) {
            MAX_BRIGHT_BAR_PROGREEE = 29824.0f;
            MIN_BRIGHT_BRA_ADJ = 3.3530043E-5f;
            setBrightnessParam();
        } else {
            MAX_BRIGHT_BAR_PROGREEE = 466.0f;
            MIN_BRIGHT_BRA_ADJ = 0.0021459227f;
        }
    }

    private void setBrightnessParam() {
        if (this.isUseNitBrightnessBar) {
            initParamForNit();
        } else if (mCurPara != null && mCurPara.size() >= 3) {
            mPARAM_A = mCurPara.get(0).doubleValue();
            mPARAM_B = mCurPara.get(1).doubleValue();
            mPARAM_C = mCurPara.get(2).doubleValue();
        }
    }

    private void initParamForNit() {
        int maxLcm = BrightnessConfig.maxLcmBrightness();
        double maxNitForJudge = CurveConfig.lcm2nit(maxLcm);
        int maxProgressForJudge = (int) MAX_BRIGHT_BAR_PROGREEE;
        if (maxNitForJudge < 350.0d) {
            maxNitForJudge = 500.0d;
            SElog.w(TAG, " MAX_NIT is invaid!! ");
        }
        if (maxProgressForJudge < 22000) {
            maxProgressForJudge = 30000;
            SElog.w(TAG, " MAX_PROGRESS is invaid!! ");
        }
        mNitSection = new double[]{18.0d, 40.0d, 80.0d, 185.0d, 280.0d, maxNitForJudge};
        int i = maxProgressForJudge;
        mProSection = new int[]{6000, 9000, 12000, 18000, 21678, i};
        double k = (maxNitForJudge - mNitSection[4]) / (maxProgressForJudge - mProSection[4]);
        double b = maxNitForJudge - (maxProgressForJudge * k);
        mParamASection = new double[]{0.0028d, 0.007333d, 0.013333d, 0.0175d, 0.025833d, k};
        mParamBSection = new double[]{1.2d, -26.0d, -80.0d, -130.0d, -280.0d, b};
        mDynamicBrightnessProSection = new int[]{1, 4800, 14400, 21600, 26400, i};
        mDefaultDynamicBrightnessNitSection = new double[][]{new double[]{2.0d, 2.0d}, new double[]{16.0d, 20.0d}, new double[]{65.0d, 110.0d}, new double[]{140.0d, 280.0d}, new double[]{220.0d, 450.0d}, new double[]{0.4d * maxNitForJudge, maxNitForJudge}};
        mDynamicBrightnessNitSection = new double[]{2.0d, 20.0d, 110.0d, 280.0d, 450.0d, maxNitForJudge};
        double k2 = (maxNitForJudge - mDynamicBrightnessNitSection[4]) / (maxProgressForJudge - mDynamicBrightnessProSection[4]);
        double b2 = (maxNitForJudge - (maxProgressForJudge * k2)) + 0.05d;
        mDynamicBrightnessPro2NitParams = new double[][]{new double[]{0.0d, 2.0d}, new double[]{0.003751d, 1.996d}, new double[]{0.009375d, -25.0d}, new double[]{0.02361d, -229.976d}, new double[]{0.03542d, -485.072d}, new double[]{k2, b2}};
    }

    public float adj2Float(float adjust) {
        double exponent;
        int setting;
        float adjust2 = validateAdj(adjust);
        int progress = (int) (MAX_BRIGHT_BAR_PROGREEE * adjust2);
        if (adjust != adjust2) {
            SElog.w(TAG, "adj2Float validate progress from " + adjust + " to " + adjust2);
        }
        if (this.isUseNitBrightnessBar) {
            exponent = getAlgoIntForNitBar(progress);
        } else {
            double exponent2 = mPARAM_A;
            exponent = (exponent2 * progress * progress) + (mPARAM_B * progress) + mPARAM_C;
        }
        if (BrightnessImpl.isMultilevel()) {
            setting = (int) Math.round(exponent);
        } else {
            double set = Math.pow(2.0d, exponent);
            setting = (int) Math.round(set);
        }
        int setting2 = validateSetting(setting);
        if (progress <= 1.0f) {
            setting2 = CurveConfig.getMinBrightnessLevel(0);
        } else if (progress >= MAX_BRIGHT_BAR_PROGREEE && BrightnessSynchronizer.floatEquals(1.0f, BrightnessInfo.getDynamicBrightnessScale())) {
            setting2 = CurveConfig.maxAlgoBrightness();
        }
        if (DEBUG) {
            SElog.d(TAG, "adj2Float progress: " + progress + "; to setting:" + setting2);
        }
        return BrightnessImpl.algoInt2AlgoFloat(setting2, mDeviceState);
    }

    public float float2Adj(float screenBrightnessFloat, boolean isNotNeedDynamicBrightness) {
        double pro;
        int setting = validateSetting(BrightnessImpl.algoFloat2AlgoInt(screenBrightnessFloat, mDeviceState));
        if (this.isUseNitBrightnessBar) {
            pro = getProgressForNitBar(setting, isNotNeedDynamicBrightness);
        } else if (BrightnessImpl.isMultilevel()) {
            pro = (-(mPARAM_B - Math.sqrt(((mPARAM_B * mPARAM_B) + ((mPARAM_A * 4.0d) * setting)) - ((mPARAM_A * 4.0d) * mPARAM_C)))) / (mPARAM_A * 2.0d);
        } else {
            pro = (Math.sqrt((((Math.log(2.0d) * mPARAM_B) * mPARAM_B) + ((mPARAM_A * 4.0d) * Math.log(setting))) - (((mPARAM_A * 4.0d) * mPARAM_C) * Math.log(2.0d))) - (mPARAM_B * Math.sqrt(Math.log(2.0d)))) / ((mPARAM_A * 2.0d) * Math.sqrt(Math.log(2.0d)));
        }
        int progress = Math.max(1, Math.min((int) MAX_BRIGHT_BAR_PROGREEE, (int) Math.round(pro)));
        if (DEBUG) {
            SElog.d(TAG, "float2Adj progress: " + progress + "; to setting:" + setting + ", nit:" + BrightnessImpl.algo2nit(setting, mDeviceState));
        }
        if (setting >= CurveConfig.maxAlgoBrightness()) {
            return 1.0f;
        }
        if (setting <= CurveConfig.getMinBrightnessLevel(0)) {
            return MIN_BRIGHT_BRA_ADJ;
        }
        return progress * MIN_BRIGHT_BRA_ADJ;
    }

    private float validateAdj(float adjust) {
        if (adjust > 1.0d) {
            return 1.0f;
        }
        if (adjust <= MIN_BRIGHT_BRA_ADJ) {
            return MIN_BRIGHT_BRA_ADJ;
        }
        return adjust;
    }

    private double getAlgoIntForNitBar(int pro) {
        int maxLcm = BrightnessConfig.maxLcmBrightness();
        double maxNit = CurveConfig.lcm2nit(maxLcm);
        double nit = maxNit;
        if (BrightnessConfig.supportDynamicBrightness()) {
            nit = pro2NitForDynamicBrightness(pro);
        } else {
            int i = 0;
            while (true) {
                if (i >= mProSection.length) {
                    break;
                }
                if (pro > mProSection[i]) {
                    i++;
                } else {
                    nit = (mParamASection[i] * pro) + mParamBSection[i];
                    break;
                }
            }
        }
        if (nit > maxNit) {
            SElog.w(TAG, " nit is invaid!! please check!!");
            nit = maxNit;
        }
        double result = BrightnessImpl.nit2algo(nit, mDeviceState) * CurveConfig.maxAlgoBrightness();
        return result;
    }

    private int validateSetting(int setting) {
        if (setting > CurveConfig.maxAlgoBrightness()) {
            return CurveConfig.maxAlgoBrightness();
        }
        if (setting <= CurveConfig.getMinBrightnessLevel(0)) {
            return CurveConfig.getMinBrightnessLevel(0);
        }
        return setting;
    }

    private double getProgressForNitBar(int setting, boolean isNotNeedDynamicBrightness) {
        double nit = BrightnessImpl.algo2nit(setting, mDeviceState);
        double pro = MAX_BRIGHT_BAR_PROGREEE;
        if (BrightnessConfig.supportDynamicBrightness()) {
            double pro2 = nit2ProForDynamicBrightness(nit, isNotNeedDynamicBrightness);
            return pro2;
        }
        for (int i = 0; i < mNitSection.length; i++) {
            if (nit <= mNitSection[i]) {
                double pro3 = (nit - mParamBSection[i]) / mParamASection[i];
                return pro3;
            }
        }
        return pro;
    }

    public void handleDeviceStateChange(int state) {
        if (state == 0) {
            mCurPara = mBrightnessBarParam;
            mDeviceState = 0;
        } else {
            mCurPara = mBrightnessBarParamUnfold;
            mDeviceState = 1;
        }
        if (this.isUseNitBrightnessBar) {
            initParamForNit();
        }
    }

    private double pro2NitForDynamicBrightness(int pro) {
        double nit = CurveConfig.lcm2nit(BrightnessConfig.maxLcmBrightness());
        float dynamicBrightnessScale = BrightnessInfo.getDynamicBrightnessScale();
        updateDyamaicBrightnessPro2NitParam(dynamicBrightnessScale);
        for (int i = 0; i < mDynamicBrightnessProSection.length; i++) {
            if (pro <= mDynamicBrightnessProSection[i]) {
                double nit2 = (mDynamicBrightnessPro2NitParams[i][0] * pro) + mDynamicBrightnessPro2NitParams[i][1];
                return nit2;
            }
        }
        return nit;
    }

    private double nit2ProForDynamicBrightness(double nit, boolean isNotNeedDynamicBrightness) {
        double pro = MAX_BRIGHT_BAR_PROGREEE;
        float dynamicBrightnessScale = BrightnessInfo.getDynamicBrightnessScale();
        if (isNotNeedDynamicBrightness) {
            dynamicBrightnessScale = 1.0f;
        }
        updateDyamaicBrightnessPro2NitParam(dynamicBrightnessScale);
        for (int i = 0; i < mDynamicBrightnessNitSection.length; i++) {
            if (nit <= mDynamicBrightnessNitSection[i]) {
                double pro2 = (nit - mDynamicBrightnessPro2NitParams[i][1]) / mDynamicBrightnessPro2NitParams[i][0];
                return pro2;
            }
        }
        return pro;
    }

    private void updateDyamaicBrightnessPro2NitParam(float dynamicBrightnessScale) {
        if (BrightnessSynchronizer.floatEquals(dynamicBrightnessScale, this.mLastDynamicBrightessScale)) {
            return;
        }
        this.mLastDynamicBrightessScale = dynamicBrightnessScale;
        for (int i = 0; i < mDynamicBrightnessProSection.length; i++) {
            mDynamicBrightnessNitSection[i] = mDefaultDynamicBrightnessNitSection[i][0] + (((dynamicBrightnessScale - 0.4d) / 0.6d) * (mDefaultDynamicBrightnessNitSection[i][1] - mDefaultDynamicBrightnessNitSection[i][0]));
            if (i > 0) {
                mDynamicBrightnessPro2NitParams[i][0] = (mDynamicBrightnessNitSection[i] - mDynamicBrightnessNitSection[i - 1]) / (mDynamicBrightnessProSection[i] - mDynamicBrightnessProSection[i - 1]);
                mDynamicBrightnessPro2NitParams[i][1] = mDynamicBrightnessNitSection[i] - (mDynamicBrightnessPro2NitParams[i][0] * mDynamicBrightnessProSection[i]);
            } else {
                mDynamicBrightnessPro2NitParams[i][0] = mDynamicBrightnessNitSection[i] / mDynamicBrightnessProSection[i];
                mDynamicBrightnessPro2NitParams[i][1] = 0.0d;
            }
        }
    }
}
