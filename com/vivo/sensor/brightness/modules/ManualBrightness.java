package com.vivo.sensor.brightness.modules;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.VivoSensorCallback;

/* loaded from: classes.dex */
public class ManualBrightness {
    private static final int MSG_DISABLE_LIGHT_SENSOR = 2;
    private static final int MSG_ENABLE_LIGHT_SENSOR = 1;
    private static final int MSG_UPDATE_BRIGHTNESS_ADJ = 3;
    private static final String TAG = "ManualBrightness";
    private static ManualBrightnessHandler mHandler;
    private static ManualBrightness mInstance = null;
    private ManualListener mEventListener;
    private Sensor mLightSensor;
    private SensorManager mSensorManager;
    private final int STATE_UNKNOWN = 0;
    private final int STATE_OFF = 1;
    private final int STATE_ON = 2;
    private float mManualLux = -1.0f;
    private int mAutoMode = 1;
    private float mOldBrightness = -2.0f;
    private float mIncreaseBrightness = -2.0f;
    private long mScreenOffTs = -1;
    private long mFirstLuxTs = -1;
    private Context mContext = AutomaticBrightnessController.getContext();

    public static synchronized ManualBrightness getInstance() {
        if (mInstance == null) {
            mInstance = new ManualBrightness();
        }
        return mInstance;
    }

    private ManualBrightness() {
        startHandler();
        registerSensor();
    }

    private void startHandler() {
        mHandler = new ManualBrightnessHandler(AutomaticBrightnessController.getLuxThread().getLooper());
    }

    private void registerSensor() {
        this.mEventListener = new ManualListener();
        this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
        this.mLightSensor = this.mSensorManager.getDefaultSensor(5);
    }

    public float getManualBrightness(float brightnessState) {
        if (BrightnessSynchronizer.floatEquals(this.mOldBrightness, brightnessState)) {
            return this.mIncreaseBrightness;
        }
        this.mOldBrightness = -2.0f;
        this.mIncreaseBrightness = -2.0f;
        if (this.mManualLux < 0.0f || brightnessState <= 0.0f) {
            return brightnessState;
        }
        return increaseManualBrightness(brightnessState);
    }

    private float increaseManualBrightness(float brightnessState) {
        if (!CurveConfig.supportNit()) {
            return brightnessState;
        }
        double nit = CurveConfig.lcm2nit(CurveConfig.algo2Lcm(brightnessState));
        double increaseNit = nit;
        float increaseBright = brightnessState;
        if (this.mManualLux > 25000.0f && nit < 70.0d) {
            increaseNit = 70.0d;
        } else if (this.mManualLux > 9000.0f && nit < 40.0d) {
            increaseNit = 40.0d;
        } else if (this.mManualLux > 2000.0f && nit < 20.0d) {
            increaseNit = 20.0d;
        } else if (this.mManualLux > 500.0f && nit < 10.0d) {
            increaseNit = 10.0d;
        } else if (this.mManualLux > 200.0f && nit < 8.0d) {
            increaseNit = 8.0d;
        }
        if (Double.doubleToLongBits(increaseNit) != Double.doubleToLongBits(nit)) {
            increaseBright = CurveConfig.lcm2Algo(CurveConfig.nit2Lcm(increaseNit));
            this.mOldBrightness = brightnessState;
            this.mIncreaseBrightness = increaseBright;
            mHandler.sendEmptyMessage(3);
        }
        enableLightSensor(false);
        SElog.i(TAG, "old brightness = " + brightnessState + "; increaseBright = " + increaseBright);
        return increaseBright;
    }

    public void screenStateChanged(int state) {
        if (BrightnessInfo.isAutoMode()) {
            return;
        }
        if (state == 2 && SystemClock.elapsedRealtime() - this.mScreenOffTs > 1800000) {
            enableLightSensor(true);
        }
        if (state == 1) {
            this.mScreenOffTs = SystemClock.elapsedRealtime();
            enableLightSensor(false);
        }
    }

    private void enableLightSensor(boolean enable) {
        if (enable) {
            mHandler.sendEmptyMessage(1);
        } else {
            this.mManualLux = -1.0f;
            mHandler.sendEmptyMessage(2);
        }
    }

    private class ManualBrightnessHandler extends Handler {
        public ManualBrightnessHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    ManualBrightness.this.mSensorManager.registerListener(ManualBrightness.this.mEventListener, ManualBrightness.this.mLightSensor, 3, ManualBrightness.mHandler);
                    break;
                case 2:
                    ManualBrightness.this.mSensorManager.unregisterListener(ManualBrightness.this.mEventListener, ManualBrightness.this.mLightSensor);
                    break;
                case 3:
                    ManualBrightness.this.updateBrightnessAdj();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBrightnessAdj() {
        float adj = AutomaticBrightnessController.getInstance(this.mContext).float2Adj(this.mIncreaseBrightness);
        Settings.System.putFloatForUser(this.mContext.getContentResolver(), "vivo_screen_auto_brightness_adj", adj, -2);
    }

    private class ManualListener implements SensorEventListener {
        private ManualListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch (event.sensor.getType()) {
                case 5:
                    ManualBrightness.this.handleManualLux(event);
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleManualLux(SensorEvent event) {
        if (this.mManualLux < 0.0f) {
            VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
            if (callback != null) {
                callback.updateVivoSensorState(8);
            }
            this.mFirstLuxTs = SystemClock.elapsedRealtime();
        }
        if (SystemClock.elapsedRealtime() - this.mFirstLuxTs > 10000) {
            SElog.i(TAG, "over 10s, we unregister light sensor");
            enableLightSensor(false);
        }
        this.mManualLux = event.values[0];
    }
}
