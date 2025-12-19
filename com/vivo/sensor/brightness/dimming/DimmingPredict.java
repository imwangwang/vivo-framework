package com.vivo.sensor.brightness.dimming;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.Display;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.brightness.factory.NotifyBrightness;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;

/* loaded from: classes.dex */
public class DimmingPredict {
    private static final int MSG_NOTIFY_PREDICT_BRIGHTNESS = 3;
    private static final int MSG_UPDATE_DIM_PROGRESS = 1;
    private static final int MSG_UPDATE_FRAME_BRIGHTNESS = 2;
    private static final String TAG = "DimmingPredict";
    private static DisplayManager mDisplayManager = null;
    private static DimmingPredict mInstance = null;
    private Context mContext;
    private PredictHandler mHandler;
    private NativeNotificationImpl mNativeNotification;
    private NotifyBrightness mNotifyBrightness;
    private int mFrameLcmBr = -1;
    private int mPredictLcmBr = -1;
    private int mDimSpeed = DimmingConfig.getDimmingSpeed();
    private double mDimNitStep = 0.0d;
    private double mWaitDimNit = 0.0d;
    private float mDisplayRefreshRate = 60.0f;

    public static synchronized DimmingPredict getInstance(Context context, Looper looper) {
        if (mInstance == null) {
            mInstance = new DimmingPredict(context, looper);
        }
        return mInstance;
    }

    private DimmingPredict(Context context, Looper looper) {
        this.mContext = null;
        this.mHandler = null;
        this.mNativeNotification = null;
        this.mNotifyBrightness = null;
        this.mContext = context;
        this.mHandler = new PredictHandler(looper);
        mDisplayManager = (DisplayManager) context.getSystemService("display");
        this.mNativeNotification = NativeNotificationImpl.getInstance(context);
        this.mNotifyBrightness = NotifyBrightness.getInstance(context);
    }

    public void notifyFrameLcmBr(int frameLcmBr) {
        if (frameLcmBr != this.mFrameLcmBr) {
            Message msg = this.mHandler.obtainMessage(2);
            msg.arg1 = frameLcmBr;
            this.mHandler.sendMessage(msg);
        }
    }

    private class PredictHandler extends Handler {
        public PredictHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    DimmingPredict.this.handleUpdateDimBrightness();
                    break;
                case 2:
                    DimmingPredict.this.handleUpdateFrameBrightness(msg.arg1);
                    break;
                case 3:
                    DimmingPredict.this.handleNotifyPredictBrightness(msg.arg1);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUpdateFrameBrightness(int frameLcmBr) {
        this.mHandler.removeMessages(1);
        SElog.d(TAG, "handleUpdateFrameBrightness frameLcmBr = " + frameLcmBr + "; mPredictLcmBr = " + this.mPredictLcmBr + "; getAutoEnabledInfo = " + BrightnessInfo.getAutoEnabledInfo());
        if (this.mFrameLcmBr == -1 && this.mPredictLcmBr == -1) {
            this.mPredictLcmBr = BrightnessConfig.getBootBrightness();
        }
        this.mFrameLcmBr = frameLcmBr;
        if (frameLcmBr <= 0 || !BrightnessInfo.getAutoEnabledInfo()) {
            this.mPredictLcmBr = this.mFrameLcmBr;
            this.mDimNitStep = 0.0d;
            this.mWaitDimNit = 0.0d;
            notifyPredictBrightness(this.mFrameLcmBr);
            return;
        }
        updateDimNitDelta();
        updateDimProgress();
    }

    private void updateDimNitDelta() {
        double dimTotalNitDelta = (SensorConfig.lcm2nit(this.mFrameLcmBr) - SensorConfig.lcm2nit(this.mPredictLcmBr)) + this.mWaitDimNit;
        this.mDimNitStep = dimTotalNitDelta / this.mDimSpeed;
        SElog.d(TAG, " updateDimNitDelta dimTotalNitDelta = " + dimTotalNitDelta + "; mDimNitStep = " + this.mDimNitStep + "; mWaitDimNit = " + this.mWaitDimNit);
    }

    private void updateDimProgress() {
        this.mHandler.removeMessages(1);
        Message msg = this.mHandler.obtainMessage(1);
        this.mHandler.sendMessageDelayed(msg, (long) (1000.0f / getDisplayRefreshRate()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUpdateDimBrightness() {
        int theoryLcmTarget = SensorConfig.nit2Lcm(SensorConfig.lcm2nit(this.mPredictLcmBr) + this.mDimNitStep + this.mWaitDimNit);
        int lcmDelta = Math.abs(theoryLcmTarget - this.mPredictLcmBr);
        if (lcmDelta < 1) {
            this.mWaitDimNit += this.mDimNitStep;
        } else {
            this.mWaitDimNit = 0.0d;
            if (this.mDimNitStep > 0.0d) {
                this.mPredictLcmBr = Math.min(this.mPredictLcmBr + lcmDelta, this.mFrameLcmBr);
            } else if (this.mDimNitStep < 0.0d) {
                this.mPredictLcmBr = Math.max(this.mPredictLcmBr - lcmDelta, this.mFrameLcmBr);
            }
            SElog.d(TAG, "handleUpdateDimBrightness PredictLcmBr = " + this.mPredictLcmBr + "; theoryLcmTarget = " + theoryLcmTarget + " FrameLcmBr=" + this.mFrameLcmBr + " DimNitStep = " + this.mDimNitStep + "; WaitDimNit = " + this.mWaitDimNit);
            notifyPredictBrightness(this.mPredictLcmBr);
        }
        if (this.mPredictLcmBr != this.mFrameLcmBr) {
            updateDimProgress();
        }
    }

    private void notifyPredictBrightness(int lcm) {
        this.mHandler.removeMessages(3);
        Message msg = this.mHandler.obtainMessage(3);
        msg.arg1 = lcm;
        this.mHandler.sendMessage(msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNotifyPredictBrightness(int predictLcmBr) {
        this.mNativeNotification.notifyUnderLightBrightness(SensorConfig.lcm2Algo(predictLcmBr));
        if (this.mNotifyBrightness != null) {
            this.mNotifyBrightness.notifyLcmBrightness(predictLcmBr);
        }
    }

    private float getDisplayRefreshRate() {
        Display display;
        if (mDisplayManager != null && (display = mDisplayManager.getDisplay(0)) != null) {
            float rate = display.getRefreshRate();
            if (!BrightnessSynchronizer.floatEquals(rate, this.mDisplayRefreshRate)) {
                SElog.d(TAG, " getDisplayRefreshRate = " + display.getRefreshRate() + " hz");
                this.mDisplayRefreshRate = rate;
            }
        }
        return this.mDisplayRefreshRate;
    }
}
