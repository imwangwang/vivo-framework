package com.vivo.sensor.brightness.modules;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.curve.CurveSwitch;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.info.VivoSensorCallback;
import java.util.Arrays;
import java.util.Vector;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class FlipIndependentBrightness {
    private static final String FLIP_BRIGHTNESS_INDEPENDENT_MODE = "vivo_flip_brightness_independent_settings";
    private static final String FLIP_INDEPENDENT_FOLD_BR = "flip_brightness_independent_fold";
    private static final String FLIP_INDEPENDENT_UNFOLD_BR = "flip_brightness_independent_unfold";
    private static final int MSG_SAVE_FLIP_IND_BR = 1;
    private static final String TAG = "FlipIndependentBrightness";
    private static Context mContext;
    private IndHandler mHandler;
    private boolean mJustCloseIndMode = false;
    private String mLcmFixedName = "FlipFixedLcmPoints";
    private ContentResolver mResolver;
    private static Vector<Integer> mLcmFixedPoints = new Vector<>(15);
    private static FlipIndependentBrightness mInstance = null;

    public static synchronized FlipIndependentBrightness getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new FlipIndependentBrightness(context);
        }
        return mInstance;
    }

    private FlipIndependentBrightness(Context context) {
        this.mHandler = null;
        mContext = context;
        this.mHandler = new IndHandler(InfoManager.getThread().getLooper());
        this.mResolver = mContext.getContentResolver();
        initParam();
    }

    private void initParam() {
        String nitPath = RootConfig.getLcmMapNitPath();
        JSONObject nitJson = ParseJsonUtil.parseJsonObj(nitPath);
        ParseJsonUtil.getInts(nitJson, this.mLcmFixedName, mLcmFixedPoints);
        SElog.i(TAG, "initParam mLcmFixedPoints = " + mLcmFixedPoints + "; size = " + mLcmFixedPoints.size());
    }

    public void updateFlipIndBr(float br) {
        if (BrightnessInfo.getFlipIndependentMode()) {
            if (BrightnessInfo.getFlipIndependentBr(true) < 0.0f || BrightnessInfo.getFlipIndependentBr(false) < 0.0f) {
                BrightnessInfo.setFlipIndependentBr(br);
            } else {
                BrightnessInfo.setFlipIndependentBr(br, InfoImpl.getDeviceState() == 0);
            }
            this.mHandler.removeMessages(1);
            Message msg = this.mHandler.obtainMessage(1);
            this.mHandler.sendMessageDelayed(msg, 500L);
            SElog.i(TAG, "updateFlipIndBr mFlipFoldBr = " + BrightnessInfo.getFlipIndependentBr(true) + "; mFlipUnFoldBr = " + BrightnessInfo.getFlipIndependentBr(false));
        }
    }

    public boolean switchFlipIndBr(long screenOnTs) {
        if (BrightnessInfo.getFlipIndependentMode()) {
            return SystemClock.elapsedRealtime() - screenOnTs < 500;
        }
        if (!this.mJustCloseIndMode) {
            return false;
        }
        this.mJustCloseIndMode = false;
        return true;
    }

    public void handleDeviceStateChange(int deviceState) {
        if (BrightnessInfo.getFlipIndependentMode()) {
            CurveSwitch.getInstance(mContext).handleFlipIndCurveSwitch(deviceState);
        }
    }

    public float getFlipFixedBrightness(float originBr) {
        if (mLcmFixedPoints.size() != 3 || originBr <= 0.0d) {
            return originBr;
        }
        float[] algoPoints = {1.0f / CurveConfig.maxAlgoBrightness(), CurveConfig.lcm2Algo(mLcmFixedPoints.get(1).intValue()), CurveConfig.lcm2Algo(mLcmFixedPoints.get(2).intValue())};
        float[] algoBreakPoints = {CurveConfig.lcm2Algo((mLcmFixedPoints.get(0).intValue() + mLcmFixedPoints.get(1).intValue()) / 2), CurveConfig.lcm2Algo((mLcmFixedPoints.get(1).intValue() + mLcmFixedPoints.get(2).intValue()) / 2)};
        if (originBr > algoPoints[algoPoints.length - 1]) {
            return originBr;
        }
        float finalBr = originBr;
        int i = 0;
        while (true) {
            if (i >= algoBreakPoints.length) {
                break;
            }
            if (originBr < algoBreakPoints[i]) {
                finalBr = algoPoints[i];
                break;
            }
            finalBr = algoPoints[i + 1];
            i++;
        }
        if (!BrightnessSynchronizer.floatEquals(originBr, finalBr)) {
            SElog.i(TAG, "getFlipFixedBrightness originBr = " + originBr + "; finalBr = " + finalBr + "; mLcmFixedPoints = " + mLcmFixedPoints + "; algoPoints = " + Arrays.toString(algoPoints) + "; algoBreakPoints = " + Arrays.toString(algoBreakPoints) + "; maxAlgoBrightness = " + CurveConfig.maxAlgoBrightness());
        }
        return finalBr;
    }

    private class IndHandler extends Handler {
        public IndHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    FlipIndependentBrightness.this.saveFlipIndBrToSettings();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveFlipIndBrToSettings() {
        try {
            Settings.Secure.putFloatForUser(this.mResolver, FLIP_INDEPENDENT_FOLD_BR, BrightnessInfo.getFlipIndependentBr(true), ActivityManager.getCurrentUser());
            Settings.Secure.putFloatForUser(this.mResolver, FLIP_INDEPENDENT_UNFOLD_BR, BrightnessInfo.getFlipIndependentBr(false), ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.i(TAG, "saveFlipIndBrToSettings failed = " + e);
        }
    }

    public void handleFlipIndependentMode(boolean firstBoot) {
        try {
            int mode = Settings.System.getIntForUser(this.mResolver, FLIP_BRIGHTNESS_INDEPENDENT_MODE, 0, ActivityManager.getCurrentUser());
            SElog.i(TAG, "firstBoot = " + firstBoot + "; mode = " + mode + "; current mode = " + BrightnessInfo.getFlipIndependentMode());
            if ((mode == 0 || mode == 1) && mode != BrightnessInfo.getFlipIndependentMode()) {
                BrightnessInfo.setFlipIndependentMode(mode);
                if (mode == 0) {
                    BrightnessInfo.setFlipIndependentBr(-1.0f);
                    CurveSwitch.getInstance(mContext).resetCurve(CurveSwitch.FLIP_SUB_CURVE_NAME);
                    this.mJustCloseIndMode = true;
                } else if (mode == 1) {
                    if (firstBoot) {
                        getFlipIndBrFromSettings();
                    } else {
                        float brightness = Settings.System.getFloatForUser(this.mResolver, "screen_brightness_float", 0.4f, ActivityManager.getCurrentUser());
                        BrightnessInfo.setFlipIndependentBr(brightness);
                    }
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "handleFlipIndependentMode failed = " + e);
        }
    }

    private void getFlipIndBrFromSettings() {
        try {
            float flipFoldBr = Settings.Secure.getFloatForUser(this.mResolver, FLIP_INDEPENDENT_FOLD_BR, -1.0f, ActivityManager.getCurrentUser());
            BrightnessInfo.setFlipIndependentBr(flipFoldBr, true);
            float flipUnFoldBr = Settings.Secure.getFloatForUser(this.mResolver, FLIP_INDEPENDENT_UNFOLD_BR, -1.0f, ActivityManager.getCurrentUser());
            BrightnessInfo.setFlipIndependentBr(flipUnFoldBr, false);
            VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
            if (callback != null) {
                callback.updateVivoSensorState(9);
            }
            SElog.i(TAG, "getFlipIndBrFromSettings flipFoldBr = " + flipFoldBr + "; flipUnFoldBr = " + flipUnFoldBr);
        } catch (Exception e) {
            SElog.i(TAG, "getFlipIndBrFromSettings failed = " + e);
        }
    }
}
