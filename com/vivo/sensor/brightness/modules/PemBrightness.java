package com.vivo.sensor.brightness.modules;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public class PemBrightness {
    private static final int MSG_UPDATE_PEM_BRIGHTNESS = 1;
    private static final String TAG = "PemBrightness";
    private static PemBrightness mInstance = null;
    private Method mAbsLcmBrightnessInterface;
    private Class<?> mAbsLcmBrightnessInterfaceCls;
    private Object mAbsLcmBrightnessInterfaceInstance;
    private Context mContext;
    private PemBrightnessHandler mHandler;
    private int mStep = 1;
    private int mGap = 20;
    private int mTotalTime = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
    private float mPemScale = 1.0f;
    private float mApparentBrightness = -1.0f;
    private int mApparentLcm = -1;
    private float mInvisibleBright = -1.0f;
    private int mTargetLcm = -1;
    private int mActualLcm = -1;
    private boolean mAnimating = false;
    private boolean mPemFinish = true;
    private int mBlockCount = 0;
    private int mSetBrFrameInterval = 0;
    private int mCurInterval = 0;
    private boolean mPemShouldEnd = true;
    private boolean mEnableVico = false;
    private float mVicoBrightnessNit = 0.0f;

    public static synchronized PemBrightness getInstance() {
        if (mInstance == null) {
            mInstance = new PemBrightness();
        }
        return mInstance;
    }

    private PemBrightness() throws NoSuchMethodException, SecurityException {
        if (SensorConfig.useLcmSmooth()) {
            startHandler();
        }
        try {
            this.mAbsLcmBrightnessInterfaceCls = Class.forName("vivo.common.AbsLcmBrightnessInterface");
            this.mAbsLcmBrightnessInterface = this.mAbsLcmBrightnessInterfaceCls.getDeclaredMethod("getBrightnessPolicyPercent", Integer.TYPE, Integer.TYPE);
            this.mAbsLcmBrightnessInterface.setAccessible(true);
            Method method = this.mAbsLcmBrightnessInterfaceCls.getDeclaredMethod("getInstance", new Class[0]);
            method.setAccessible(true);
            this.mAbsLcmBrightnessInterfaceInstance = method.invoke(null, new Object[0]);
            this.mContext = AutomaticBrightnessController.getContext();
        } catch (Exception e) {
            SElog.d(TAG, "failed: " + e);
        }
    }

    private void startHandler() {
        this.mHandler = new PemBrightnessHandler(InfoManager.getThread().getLooper());
    }

    public float getPemScale() {
        return this.mPemScale;
    }

    public void notifyAnimateStatus(boolean status) {
        if (this.mAnimating == status) {
            return;
        }
        this.mAnimating = status;
    }

    public void pemBrightChange(int scale, int pemRate) {
        this.mPemScale = 1.0f - (scale / 10000.0f);
        BrightnessInfo.setPemScale(this.mPemScale);
        if (SensorConfig.useLcmSmooth()) {
            int apparentLcm = CurveConfig.algo2Lcm(this.mApparentBrightness);
            this.mTargetLcm = calcPemTargetBrightness(apparentLcm);
            if (this.mActualLcm == this.mTargetLcm) {
                return;
            }
            calcPemStepGap(this.mActualLcm, this.mTargetLcm, pemRate);
            InfoManager.getInstance(this.mContext).updateInvisibleBrightness(1);
            SElog.i(TAG, "pemBrightChange scale = " + scale + "; mPemScale = " + this.mPemScale + "; apparentLcm = " + apparentLcm + "; mTargetLcm = " + this.mTargetLcm + "; mApparentBrightness = " + this.mApparentBrightness + "; pemRate = " + pemRate);
            return;
        }
        if (InfoImpl.getDPCCallback() != null) {
            InfoImpl.getDPCCallback().updateVivoSensorState(10);
        }
    }

    private void calcPemStepGap(int currentLcm, int targetLcm, int pemRate) {
        int diff = Math.abs(currentLcm - targetLcm);
        int gap = this.mTotalTime / diff;
        int minGap = (int) (1000.0f / InfoManager.getInstance(this.mContext).getDisplayRefreshRate());
        int gap2 = Math.min(500, Math.max(minGap, gap));
        this.mSetBrFrameInterval = gap2 / (minGap + 1);
        this.mCurInterval = this.mSetBrFrameInterval;
        int count = this.mTotalTime / gap2;
        int step = diff / count;
        if (step < 1) {
            step = 1;
        }
        if (pemRate == 1) {
            this.mStep = 20000;
            this.mGap = 20;
        } else {
            this.mStep = step;
            this.mGap = gap2;
        }
        SElog.i(TAG, "calcPemStepGap currentLcm = " + currentLcm + "; targetLcm = " + targetLcm + "; totalTime = " + this.mTotalTime + "; step = " + this.mStep + "; gap = " + this.mGap + ";mSetBrFrameInterval: " + this.mSetBrFrameInterval + "; minGap: " + minGap);
    }

    public void onVicoBrightnessChanged(float nit, boolean enableVico) {
        if (!BrightnessInfo.isSupportVico() || Float.isNaN(nit)) {
            return;
        }
        if (!BrightnessSynchronizer.floatEquals(this.mVicoBrightnessNit, nit) || this.mEnableVico != enableVico) {
            SElog.d(TAG, "onVicoBrightnessChanged nit = " + nit + "; vico = " + enableVico + "; lastNit = " + this.mVicoBrightnessNit + "; last_vico = " + this.mEnableVico);
            this.mVicoBrightnessNit = nit;
            if (nit >= 0.0f && SensorConfig.useLcmSmooth()) {
                pemBrightChange((int) (10000.0f - (this.mPemScale * 10000.0f)), 0);
            }
            this.mEnableVico = enableVico;
            BrightnessInfo.setUseVicoBrightness(enableVico);
            if (SensorConfig.useLcmSmooth() || InfoImpl.getDPCCallback() == null) {
                return;
            }
            InfoImpl.getDPCCallback().updateVivoSensorState(10);
        }
    }

    public void setApparentBrightness(float brightness) {
        int originLcm = CurveConfig.algo2Lcm(brightness);
        if ((BrightnessSynchronizer.floatEquals(brightness, this.mApparentBrightness) && originLcm == this.mApparentLcm) || brightness <= 0.0f) {
            return;
        }
        this.mApparentBrightness = brightness;
        this.mApparentLcm = originLcm;
        if (BrightnessSynchronizer.floatEquals(this.mPemScale, 1.0f) && this.mVicoBrightnessNit == 0.0f) {
            this.mTargetLcm = originLcm;
        } else {
            this.mTargetLcm = calcPemTargetBrightness(originLcm);
        }
    }

    public float getPemBrightness(float brightness, boolean finger) {
        if (brightness <= 0.0f) {
            return brightness;
        }
        int pemLcm = CurveConfig.algo2Lcm(brightness);
        if (BrightnessInfo.getNeedPemjustScreenOn()) {
            updatePemScaleWhenScreenOn();
        } else if (SensorConfig.supportUnifiedMapping()) {
            this.mPemScale = 1.0f;
        }
        if (!finger && SensorConfig.supportUnifiedMapping()) {
            this.mPemScale = 1.0f;
        }
        float pemBrightness = CurveConfig.lcm2Algo(getNormalPemBrightness(pemLcm));
        if (BrightnessSynchronizer.floatEquals(brightness, -1.0f)) {
            pemBrightness = brightness;
        }
        if (!BrightnessSynchronizer.floatEquals(brightness, pemBrightness)) {
            SElog.i(TAG, "getPemBrightness originBr = " + brightness + "; mPemScale = " + this.mPemScale + ", pemBrightness = " + pemBrightness);
        }
        return pemBrightness;
    }

    public float getLcmPemBrightness(float brightness, boolean invisibleBrightChange) {
        int pemLcm;
        this.mPemFinish = false;
        int pemLcm2 = CurveConfig.algo2Lcm(brightness);
        if (BrightnessInfo.getNeedPemjustScreenOn()) {
            updatePemScaleWhenScreenOn();
            pemLcm = getNormalPemBrightness(pemLcm2);
        } else if (invisibleBrightChange && BrightnessSynchronizer.floatEquals(this.mInvisibleBright, brightness) && this.mTargetLcm != -1 && (BrightnessInfo.getAnimateStatus() == 0 || !BrightnessInfo.isSurpportVivoSmoothBrightness())) {
            pemLcm = getPemChangeThread(this.mActualLcm);
        } else {
            pemLcm = getNormalPemBrightness(pemLcm2);
        }
        int pemLcm3 = getMonotonicBrightness(pemLcm);
        this.mActualLcm = pemLcm3;
        this.mInvisibleBright = brightness;
        float pemBrightness = CurveConfig.lcm2Algo(pemLcm3);
        if (BrightnessSynchronizer.floatEquals(brightness, -1.0f)) {
            pemBrightness = brightness;
        }
        if (!BrightnessSynchronizer.floatEquals(brightness, pemBrightness)) {
            SElog.i(TAG, "getPemBrightness originBr = " + brightness + "; mInvisibleBright = " + this.mInvisibleBright + "; mActualLcm = " + this.mActualLcm + "; mTargetLcm = " + this.mTargetLcm + "; mPemScale = " + this.mPemScale + "; mApparentBrightness = " + this.mApparentBrightness + "; mApparentLcm = " + this.mApparentLcm + "; invisibleBrightChange = " + invisibleBrightChange + "; animate = " + BrightnessInfo.getAnimateStatus() + ", pemBrightness = " + pemBrightness);
        }
        this.mPemFinish = true;
        return pemBrightness;
    }

    public void updatePemScaleWhenScreenOn() {
        float br = BrightnessInfo.isAutoMode() ? BrightnessImpl.getAutoBrightness() : BrightnessInfo.getCurrentBrightFloat();
        int lcm = CurveConfig.algo2Lcm(br);
        int nit = (int) CurveConfig.lcm2nit(lcm);
        try {
            try {
                int scale = ((Integer) this.mAbsLcmBrightnessInterface.invoke(this.mAbsLcmBrightnessInterfaceInstance, Integer.valueOf(nit), Integer.valueOf(BrightnessInfo.getCurrentLux()))).intValue();
                int invaildScale = 7500;
                if (scale <= 7500) {
                    invaildScale = scale < 0 ? 0 : scale;
                }
                if (SensorConfig.supportUnifiedMapping()) {
                    int i = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
                    if (scale <= 10000) {
                        i = scale < 0 ? 0 : scale;
                    }
                    invaildScale = i;
                }
                this.mPemScale = 1.0f - (invaildScale / 10000.0f);
                BrightnessInfo.setPemScale(this.mPemScale);
                if (SensorConfig.useLcmSmooth()) {
                    pemBrightChange(invaildScale, 0);
                }
                SElog.d(TAG, "FirstScreen On ,getPemFromDP, scale = " + scale + "; mPemScale = " + this.mPemScale);
            } catch (Exception e) {
                SElog.i(TAG, "failed: " + e);
            }
        } finally {
            BrightnessInfo.setNeedPemjustScreenOn(false);
        }
    }

    private int getPemChangeThread(int currentLcm) {
        int pemLcm;
        if (currentLcm <= 0) {
            return 0;
        }
        int targetLcm = this.mTargetLcm;
        if (this.mCurInterval > 0) {
            this.mCurInterval--;
            pemLcm = currentLcm;
        } else {
            if (targetLcm < currentLcm) {
                pemLcm = Math.max(targetLcm, currentLcm - this.mStep);
            } else {
                int pemLcm2 = this.mStep;
                pemLcm = Math.min(targetLcm, pemLcm2 + currentLcm);
            }
            this.mCurInterval = this.mSetBrFrameInterval;
        }
        if (targetLcm != pemLcm) {
            InfoManager.getInstance(this.mContext).updateInvisibleBrightness(1);
            this.mPemShouldEnd = false;
        }
        SElog.i(TAG, "getPemChangeThread currentLcm = " + currentLcm + "; targetLcm = " + targetLcm + "; pemLcm = " + pemLcm + "; step = " + this.mStep + "; gap = " + this.mGap + "; mCurInterval = " + this.mCurInterval + "; mPemShouldEnd = " + this.mPemShouldEnd);
        return pemLcm;
    }

    private int getNormalPemBrightness(int currentLcm) {
        if (BrightnessSynchronizer.floatEquals(this.mPemScale, 1.0f) && BrightnessSynchronizer.floatEquals(this.mVicoBrightnessNit, 0.0f)) {
            return currentLcm;
        }
        int pemLcm = calcPemTargetBrightness(currentLcm);
        return pemLcm;
    }

    private int calcPemTargetBrightness(int currentLcm) {
        if (BrightnessImpl.supportNit()) {
            return getPemNit(currentLcm);
        }
        return (int) (currentLcm * this.mPemScale);
    }

    private int getPemNit(int currentLcm) {
        double nit = CurveConfig.lcm2nit(currentLcm);
        double pemNit = (this.mPemScale * nit) + this.mVicoBrightnessNit;
        if (pemNit > nit) {
            return CurveConfig.nit2Lcm(pemNit);
        }
        if (nit < 45.0d) {
            return currentLcm;
        }
        if (nit > 45.0d && pemNit < 45.0d) {
            pemNit = Math.max(45.0d, pemNit);
        }
        int pemLcm = CurveConfig.nit2Lcm(pemNit);
        return pemLcm;
    }

    public boolean pemShouldEnd() {
        return this.mPemShouldEnd;
    }

    public void setPemEndFlag(boolean pemShouldEnd) {
        this.mPemShouldEnd = pemShouldEnd;
    }

    private int getMonotonicBrightness(int pemLcm) {
        if (this.mTargetLcm < this.mActualLcm) {
            int tempPemLcm = Math.min(this.mActualLcm, pemLcm);
            return tempPemLcm;
        }
        if (this.mTargetLcm > this.mActualLcm) {
            int tempPemLcm2 = Math.max(this.mActualLcm, pemLcm);
            return tempPemLcm2;
        }
        int tempPemLcm3 = this.mTargetLcm;
        return tempPemLcm3;
    }

    private class PemBrightnessHandler extends Handler {
        public PemBrightnessHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            int i = msg.what;
        }
    }
}
