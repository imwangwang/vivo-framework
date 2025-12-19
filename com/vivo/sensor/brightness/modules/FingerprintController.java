package com.vivo.sensor.brightness.modules;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.rms.common.RefreshRateRequester;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveManager;
import com.vivo.sensor.brightness.curve.OldBacklightCurve;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.lux.LuxManager;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.sensor.implement.VivoSensorImpl;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.VivoSensorCallback;

/* loaded from: classes.dex */
public class FingerprintController {
    private static final int MSG_ENABLE_LIGHT_SENSOR = 1;
    private static final String TAG = "FingerprintController";
    private static FingerprintController mInstance = null;
    private Sensor lightSensor;
    private FingerprintListener mEventListener;
    private FingerprintHandler mHandler;
    private SensorManager mSensorManager;
    private HandlerThread mThread;
    private boolean mLightSensorEnabled = false;
    private float mFingerLux = -1.0f;
    private long mFingerLuxTs = -1;
    private boolean mFingerLuxReport = false;
    private VivoSensorImpl mVivoSensorImpl = null;
    protected ContentResolver mContentResolver = null;
    private Context mContext = AutomaticBrightnessController.getContext();

    public static synchronized FingerprintController getInstance() {
        if (mInstance == null) {
            mInstance = new FingerprintController();
        }
        return mInstance;
    }

    private FingerprintController() {
        startHandler();
        initSensor();
        SElog.i(TAG, "FingerprintController init!");
    }

    private void startHandler() {
        this.mHandler = new FingerprintHandler(AutomaticBrightnessController.getLuxThread().getLooper());
    }

    private void initSensor() {
        this.mEventListener = new FingerprintListener();
        this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
        this.lightSensor = this.mSensorManager.getDefaultSensor(5);
    }

    public void setFingerprintLightSensor(boolean z) {
        if (z == this.mLightSensorEnabled) {
            return;
        }
        this.mLightSensorEnabled = z;
        this.mHandler.removeMessages(1);
        Message messageObtain = Message.obtain();
        messageObtain.what = 1;
        messageObtain.arg1 = z ? 1 : 0;
        if (z) {
            this.mHandler.sendMessage(messageObtain);
            return;
        }
        if (this.mFingerLuxReport) {
            this.mHandler.sendEmptyMessageDelayed(1, 0L);
        } else {
            this.mHandler.sendEmptyMessageDelayed(1, 150L);
        }
        this.mFingerLuxReport = false;
    }

    public void handleScreenOff() {
        float brightness = MultiModeBrightness.getInstance().calcBrightnessForFingerprint();
        notifyFingerprintFloat(brightness, 0);
    }

    public void getFingerprintBrightness() {
        float brightness;
        int disPlayID = 0;
        float brightness2 = MultiModeBrightness.getInstance().getBrightnessApparently(BrightnessInfo.getCurrentBrightFloat());
        if (InfoImpl.getDeviceState() == 0 && InfoImpl.mIsFlipPhone) {
            disPlayID = 1;
        }
        if (SensorConfig.useLcmSmooth()) {
            brightness = MultiModeBrightness.getInstance().getInvisibleBrightness4Finger(brightness2, false, disPlayID);
        } else {
            brightness = MultiModeBrightness.getInstance().getBrightnessInvisible(brightness2, disPlayID, true);
        }
        if (!SensorConfig.isMultilevel()) {
            int lcm = OldBacklightCurve.algo2Lcm(brightness);
            brightness = SensorConfig.lcmInt2LcmFloat(lcm);
        }
        notifyFingerprintFloat(brightness, 0);
    }

    private class FingerprintHandler extends Handler {
        public FingerprintHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    boolean enabled = msg.arg1 == 1;
                    FingerprintController.this.enableLightSensor(enabled);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableLightSensor(boolean enabled) {
        if (enabled && this.lightSensor != null) {
            this.mSensorManager.registerListener(this.mEventListener, this.lightSensor, RefreshRateRequester.APP_REQUEST_PRIORITY, this.mHandler);
            BrightnessInfo.setWaitingFirstLux(true);
        } else {
            this.mSensorManager.unregisterListener(this.mEventListener);
        }
    }

    private class FingerprintListener implements SensorEventListener {
        private FingerprintListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            float brightness;
            if (BrightnessInfo.getDisplyState() == 2) {
                SElog.i(FingerprintController.TAG, "display already on " + event.values[0]);
                return;
            }
            FingerprintController.this.mFingerLux = LuxManager.getInstance().getOptimizedLux(event);
            BrightnessInfo.setCurrentLux(Math.round(FingerprintController.this.mFingerLux));
            FingerprintController.this.mFingerLuxTs = SystemClock.elapsedRealtime();
            int disPlayID = 0;
            float brightness2 = CurveManager.getInstance(FingerprintController.this.mContext).calcNewBrightness(FingerprintController.this.mFingerLux);
            BrightnessImpl.setAutoBrightness(brightness2);
            SElog.d(FingerprintController.TAG, "finger set autoBrightness = " + brightness2);
            float brightness3 = MultiModeBrightness.getInstance().getBrightnessApparently(brightness2);
            if (InfoImpl.getDeviceState() == 0 && InfoImpl.mIsFlipPhone) {
                disPlayID = 1;
            }
            if (SensorConfig.useLcmSmooth()) {
                brightness = MultiModeBrightness.getInstance().getInvisibleBrightness4Finger(brightness3, false, disPlayID);
            } else {
                brightness = MultiModeBrightness.getInstance().getBrightnessInvisible(brightness3, disPlayID, true);
            }
            if (!SensorConfig.isMultilevel()) {
                int lcm = OldBacklightCurve.algo2Lcm(brightness);
                brightness = SensorConfig.lcmInt2LcmFloat(lcm);
            }
            FingerprintController.this.notifyFingerprintFloat(brightness, 1);
            FingerprintController.this.mFingerLuxReport = true;
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyFingerprintFloat(float brightness, int flag) {
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.notifyFingerprintFloat(brightness, flag);
        }
        SElog.i(TAG, "notifyFingerprintFloat lux = " + this.mFingerLux + "; br = " + brightness + "; flag = " + flag);
    }

    public float getFingerprintLux(float lux) {
        if (BrightnessConfig.isUnderLight() && this.mFingerLux >= 0.0f) {
            long interval = SystemClock.elapsedRealtime() - this.mFingerLuxTs;
            if (interval < 300 || (interval < 1500 && Math.abs(lux - this.mFingerLux) < 30.0f)) {
                SElog.i(TAG, "framework lux = " + lux + "; fingerLux = " + this.mFingerLux + "; interval = " + interval);
                return this.mFingerLux;
            }
        }
        return lux;
    }

    public void updateSystemSettings() {
        float autoBrightness = BrightnessImpl.getAutoBrightness();
        if (this.mVivoSensorImpl == null) {
            this.mVivoSensorImpl = VivoSensorImpl.getInstance(this.mContext);
        }
        if (this.mContentResolver == null) {
            this.mContentResolver = this.mContext.getContentResolver();
        }
        if (this.mFingerLux >= 0.0f && BrightnessInfo.isAutoMode() && autoBrightness > 0.0f) {
            float algoFloat = MultiModeBrightness.getInstance().getBrightnessApparently(autoBrightness);
            float adj = Math.min(1.0f, this.mVivoSensorImpl.float2Adj(algoFloat));
            float floatSetting = this.mVivoSensorImpl.adj2Float(adj);
            Settings.System.putFloatForUser(this.mContentResolver, "screen_brightness_float", floatSetting, ActivityManager.getCurrentUser());
            Settings.System.putFloatForUser(this.mContentResolver, "vivo_screen_auto_brightness_adj", adj, ActivityManager.getCurrentUser());
            SElog.d(TAG, "restoreBrightnessForFinger autoBrightness = " + autoBrightness + ", algoFloat = " + algoFloat + ", adj = " + adj + ", floatSetting = " + floatSetting);
        }
    }
}
