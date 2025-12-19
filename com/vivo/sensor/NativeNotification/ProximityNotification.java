package com.vivo.sensor.NativeNotification;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
class ProximityNotification {
    static final String MOTION_DIRECT_PROX = "motion_direct_prox";
    private static final int MSG_NOTIFY_DIRCET_DISABLE = 1;
    private static final String TAG = "NativeNotification";
    private static ProximityNotification mInstance = null;
    private ProxHandler mHandler;
    private Sensor mProxSensor;
    private SensorManager mSensorManager;
    private int mPhoneState = -1;
    private int mAudioState = -1;
    private int mAudioDevice = -1;
    private int mAudioUid = -1;
    private ProxNotificationListener mSensorListener = null;
    private boolean mProxRegistered = false;
    private Handler managerHandler = NativeNotificationManager.getNotifyHandler();

    public static synchronized ProximityNotification getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new ProximityNotification(context);
        }
        return mInstance;
    }

    private ProximityNotification(Context context) {
        this.mSensorManager = (SensorManager) context.getSystemService("sensor");
        startHandler();
    }

    private void startHandler() {
        this.mHandler = new ProxHandler(NativeNotificationManager.getThread().getLooper());
    }

    void audioStateChanged(int device, int state) {
        this.mAudioDevice = device;
        this.mAudioState = state;
        notifyAudioState(device, state, -2);
    }

    void audioTrackStateChanged(int uid, int finalState) {
        notifyAudioState(-2, finalState, uid);
    }

    void notifyPhoneCallState(int state) {
        this.mPhoneState = state;
        int[] value = {this.mPhoneState};
        sendProximityMessage(1, value);
    }

    void notifyDisplayState(int frontDisplayState, int backDisplayState) {
        int[] value = {frontDisplayState, backDisplayState};
        sendProximityMessage(2, value);
    }

    void notifyCameraState(int status) {
        int[] value = {status};
        sendProximityMessage(4, value);
    }

    void phoneAppChanged(int flag) {
        int[] value = {flag};
        sendProximityMessage(5, value);
    }

    void notifyAudioServerChanged(int state) {
        int[] value = {state};
        sendProximityMessage(6, value);
    }

    void notifyAudioState(int device, int state, int audioUid) {
        int[] value = {device, state, audioUid};
        sendProximityMessage(7, value);
    }

    void notifyCameraState(int cameraUid, int state) {
        int[] value = {cameraUid, state};
        sendProximityMessage(10, value);
    }

    void notifyProxLockUid(int flags, int lockUid) {
        if ((flags & 32) == 0) {
            return;
        }
        int[] value = {lockUid};
        sendProximityMessage(12, value);
    }

    void notifySmartListenMode(int mode) {
        int[] value = {mode};
        sendProximityMessage(13, value);
    }

    public void notifyDeviceState(int state) {
        int[] value = {state};
        sendProximityMessage(14, value);
    }

    private void sendProximityMessage(int pos, int[] value) {
        Message msg = this.managerHandler.obtainMessage(3);
        msg.arg1 = pos;
        msg.obj = value;
        this.managerHandler.sendMessage(msg);
    }

    void registerProx() {
        if (this.mSensorListener == null) {
            this.mSensorListener = new ProxNotificationListener();
        }
        this.mProxSensor = this.mSensorManager.getDefaultSensor(8);
        if (this.mProxSensor != null) {
            this.mSensorManager.registerListener(this.mSensorListener, this.mProxSensor, 1, this.managerHandler);
        }
    }

    void unRegisterProx() {
        this.mHandler.sendEmptyMessageDelayed(1, 500L);
    }

    private class ProxNotificationListener implements SensorEventListener {
        private ProxNotificationListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    private class ProxHandler extends Handler {
        public ProxHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    if (ProximityNotification.this.mSensorListener != null) {
                        ProximityNotification.this.mSensorManager.unregisterListener(ProximityNotification.this.mSensorListener);
                    }
                    SElog.i(ProximityNotification.TAG, "DIRCET_DISABLE, so disable prox");
                    break;
            }
        }
    }
}
