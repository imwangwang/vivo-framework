package com.vivo.sensor.brightness.curve.optimization;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.autobrightness.curve.CurveImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class CurveOptimization {
    private static final int CURVE_OPTIMIZATION_TIME_INTERNAL = 30;
    private static final int MSG_RESET_OPTIMIZED_CURVE = 2;
    private static final int MSG_SET_OPTIMIZED_CURVE = 1;
    private static final String TAG = "CurveOptimization";
    private static CurveOptimization mInstance = null;
    private static CurveOptimizationStrategy mStrategyInstance = null;
    private CurveOptimizedHandler mHandler;
    private SDCImpl mSDCImpl;
    private final String OPTIMIZED_PARAM_DEFAULT = "vivo_brightness_optimized_default";
    private final String OPTIMIZED_PARAM_GAME = "vivo_brightness_optimized_game";
    private CurveImpl mCurve = new CurveImpl(BrightnessConfig.getUserModifyVer());
    private Context mContext = AutomaticBrightnessController.getContext();

    public static synchronized CurveOptimization getInstance() {
        if (mInstance == null) {
            mInstance = new CurveOptimization();
        }
        return mInstance;
    }

    public CurveOptimization() {
        this.mSDCImpl = null;
        this.mSDCImpl = SDCImpl.getInstance(this.mContext);
        if (CurveConfig.supportNit()) {
            mStrategyInstance = CurveOptimizationStrategyForNitV1.getInstance();
        } else {
            mStrategyInstance = CurveOptimizationStrategyDefault.getInstance();
        }
        startHandler();
    }

    private void startHandler() {
        this.mHandler = new CurveOptimizedHandler(AutomaticBrightnessController.getInfoThread().getLooper());
    }

    public CurveImpl getOptimizedCurve() {
        return mStrategyInstance.getOptimizedCurve();
    }

    public void resetOptimizedCurve() {
        this.mHandler.removeMessages(2);
        this.mHandler.sendEmptyMessage(2);
    }

    public void setOptimizedCurve(int lux, int modifyBr, String curveName) {
        this.mHandler.removeMessages(1);
        Message msg = this.mHandler.obtainMessage(1);
        msg.arg1 = lux;
        msg.arg2 = modifyBr;
        msg.obj = curveName;
        this.mHandler.sendMessage(msg);
        SElog.d(TAG, "setOptimizedCurve, curveName = " + curveName);
    }

    private class CurveOptimizedHandler extends Handler {
        public CurveOptimizedHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    CurveOptimization.this.setOptimizedCurveInner(msg.arg1, msg.arg2, (String) msg.obj);
                    break;
                case 2:
                    CurveOptimization.this.resetOptimizedCurveInner();
                    break;
            }
        }
    }

    protected void setOptimizedCurveInner(int lux, int modifyBr, String curveName) {
        CurveOptimizedTime.getInstance(AutomaticBrightnessController.getContext()).setCurveOptimizationTimeIntenal(30);
        if (this.mSDCImpl != null) {
            this.mSDCImpl.setOptimizedType(1);
        }
        if (mStrategyInstance.setOptimizedCurveInner(lux, modifyBr, curveName)) {
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyOptimized();
                return;
            }
            return;
        }
        resetOptimizedCurve();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetOptimizedCurveInner() {
        try {
            Settings.Secure.putStringForUser(this.mContext.getContentResolver(), "vivo_brightness_optimized_default", "null", ActivityManager.getCurrentUser());
            Settings.Secure.putStringForUser(this.mContext.getContentResolver(), "vivo_brightness_optimized_game", "null", ActivityManager.getCurrentUser());
            SElog.i(TAG, "resetOptimizedCurveInner null!");
        } catch (Exception e) {
            SElog.i(TAG, "resetOptimizedCurveInner failed = " + e);
        }
        BrightnessInfo.setOptimizedCurve(false);
    }

    public void updateCurveOptimizationForScenarioChange(int timeInternal, double range) {
        mStrategyInstance.updateCurveOptimizationForScenarioChange(timeInternal, range);
    }

    public void updateAIBrightTagInfo(int brightnessTagStatus) {
        mStrategyInstance.updateAIBrightTagInfo(brightnessTagStatus);
    }
}
