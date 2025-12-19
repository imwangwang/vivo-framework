package com.vivo.sensor.brightness.cover;

import android.app.ActivityManager;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.provider.Settings;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoManager;

/* loaded from: classes.dex */
public class LightCoverSensorListener {
    private static final String TAG = "LightCoverSensorListener";
    private static final int TYPE_LIGHT_COVER_SENSOR = 66602;
    private static final int TYPE_TOF_SENSOR = 66580;
    private int mAutoMode;
    private Handler mHandler;
    private Sensor mSensor;
    private SensorEventListener mSensorEventListener;
    private SensorManager mSensorManager;
    private boolean isLightCover = false;
    private int mDisplayState = -1;
    private boolean mSensorEnabled = false;

    public LightCoverSensorListener(Context context) {
        this.mAutoMode = -1;
        if (context != null) {
            this.mSensorManager = (SensorManager) context.getSystemService("sensor");
        }
        if (BrightnessConfig.useLightCoverSensor()) {
            this.mSensor = this.mSensorManager.getDefaultSensor(TYPE_LIGHT_COVER_SENSOR);
        } else if (BrightnessConfig.useTOFSensor()) {
            this.mSensor = this.mSensorManager.getDefaultSensor(TYPE_TOF_SENSOR);
        }
        SElog.i(TAG, "light cover sensor type:" + (this.mSensor != null ? this.mSensor.getType() : -1));
        this.mHandler = new Handler(InfoManager.getThread().getLooper());
        this.mSensorEventListener = new LightCoverSensorEventListener();
        this.mAutoMode = Settings.System.getIntForUser(context.getContentResolver(), "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
    }

    public boolean isLightCover() {
        return this.isLightCover;
    }

    public void handleAutoMode(final int mode) {
        this.mHandler.post(new Runnable() { // from class: com.vivo.sensor.brightness.cover.LightCoverSensorListener$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleAutoMode$0(mode);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$handleAutoMode$0(int mode) {
        this.mAutoMode = mode;
        handleEnableSensor();
    }

    public void notifyDisplayState(final int state) {
        this.mHandler.post(new Runnable() { // from class: com.vivo.sensor.brightness.cover.LightCoverSensorListener$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyDisplayState$1(state);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyDisplayState$1(int state) {
        this.mDisplayState = state;
        handleEnableSensor();
    }

    private void handleEnableSensor() {
        if (this.mSensor == null) {
            return;
        }
        if (this.mAutoMode == 1 && this.mDisplayState == 2) {
            if (!this.mSensorEnabled) {
                this.mSensorManager.registerListener(this.mSensorEventListener, this.mSensor, 5000);
                this.mSensorEnabled = true;
                return;
            }
            return;
        }
        if (this.mSensorEnabled) {
            this.mSensorManager.unregisterListener(this.mSensorEventListener);
            this.mSensorEnabled = false;
        }
    }

    private class LightCoverSensorEventListener implements SensorEventListener {
        private LightCoverSensorEventListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch (event.sensor.getType()) {
                case LightCoverSensorListener.TYPE_TOF_SENSOR /* 66580 */:
                    LightCoverSensorListener.this.isLightCover = ((int) event.values[2]) == 3;
                    break;
                case LightCoverSensorListener.TYPE_LIGHT_COVER_SENSOR /* 66602 */:
                    LightCoverSensorListener.this.isLightCover = ((int) event.values[0]) == 0;
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }
}
