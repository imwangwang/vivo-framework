package com.vivo.sensor.sensoroperate;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.factory.FactoryConfig;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class ProximityOperation {
    private static final int MAG_SET_POLICY = 6404;
    private static final int MSG_NOTIFY_AUDIO_DEVICE = 110;
    private static final int MSG_NOTIFY_FINGER_HBM_SCREENOFF_CLOSE = 102;
    private static final int MSG_NOTIFY_FINGER_HBM_SCREENOFF_OPEN = 101;
    private static final int MSG_NOTIFY_FINGER_HBM_SCREENON_CLOSE = 106;
    private static final int MSG_NOTIFY_FINGER_HBM_SCREENON_FORCECLOSE = 107;
    private static final int MSG_NOTIFY_FINGER_HBM_SCREENON_OPEN = 105;
    private static final int MSG_NOTIFY_FINGER_ICON_CHANGE_SCREENON = 108;
    private static final int MSG_NOTIFY_FOLD_STATE = 109;
    private static final int MSG_NOTIFY_SWITCH_PROX_HIGH_THRES = 104;
    private static final int MSG_NOTIFY_SWITCH_PROX_LOW_THRES = 103;
    private static final int PS_SET_INTEGRATION_TIME = 528;
    private static final int SENSOR_COMMAND_SET_PS_FOLD_STATE = 40;
    private static final String TAG = "ProximityOperation";
    private static int TYPE_ANGLE_DIRECTION = 66543;
    private static ProximityOperation mInstance = null;
    private static ProximityOperationHandler mProximityOperationHandler;
    private Context mContext;
    private Sensor mPhoneStatusSensor;
    private Sensor mProximitySensor;
    private SensorManager mSensorManager;
    public int mFrontDispalyState = -1;
    public int mDeviceState = -1;
    private int mLastPowerState = -1;
    private boolean mShowFingerIcon = false;
    private boolean mFingerHBMScreenOffState = false;
    private boolean mWatingFingerHbmScreenOffClose = false;
    private boolean mFingerHBMScreenOnState = false;
    private boolean mchangeParam = false;
    private boolean mPhoneStatusListenerRegisted = false;
    private final int PROX_THRES_CHANGED_ID = 200;
    private final int PROXIMITY_SENSOR_THRES_CALL_GESTURE = 2;
    private final int PROXIMITY_SENSOR_THRES_CALL_FLAT = 3;
    private final int ACQUIRE_PROX_WAKELOCK = 5;
    private final int RELEASE_PROX_WAKELOCK = 6;
    private final int CALL_PHONE_CALLING = 9;
    private final int CALL_PHONE_OFFHOOK = 10;
    private final int MOTION_PROX_ACROSS_START = 11;
    private final int MOTION_PROX_ACROSS_STOP = 12;
    private final int ORIENTATION_LANDSCAPE = 13;
    private final int ORIENTATION_PORTRAIT = 14;
    private int mPreviousPhoneStatus = -1;
    private int mCurrentGestureState = -1;
    private final String WECHAT_NAME = VivoWifiViewUtil.WEIXIN.PKG_WEIXIN;
    private final String QQ_Name = "com.tencent.mobileqq";
    private String appName = "unknown";
    private String lastAppName = "unknown";
    private int audioDevice = -1;
    private int lastAudioDevice = -1;
    private int audioState = -1;
    private int currentProxThes = -1;
    private final int PROX_POWERSTATE_ON = 129;
    private final int PROX_POWERSTATE_OFF = 5;
    private final int PROX_POWERSTATE_DOZE = 3;
    private final int PROX_POWERSTATE_FINGERICON = 6;
    private SensorEventListener mPhoneStatusListener = new SensorEventListener() { // from class: com.vivo.sensor.sensoroperate.ProximityOperation.1
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            int state;
            int phoneStatus = (int) event.values[0];
            if (ProximityOperation.this.mPreviousPhoneStatus != phoneStatus) {
                ProximityOperation.this.mPreviousPhoneStatus = phoneStatus;
                SElog.d(ProximityOperation.TAG, "mPSListener PS = " + phoneStatus);
                if (phoneStatus == 3 || phoneStatus == 5 || phoneStatus == 6) {
                    state = 2;
                } else {
                    state = 3;
                }
                if (ProximityOperation.this.mCurrentGestureState != state) {
                    ProximityOperation.this.notifyProxmitySwitchThresInner(state);
                    ProximityOperation.this.mCurrentGestureState = state;
                    SElog.d(ProximityOperation.TAG, "MSG_CHANGE_PROXIMITY_PARAM_FOR_GESTURE change to : " + ProximityOperation.this.mCurrentGestureState);
                    return;
                }
                SElog.d(ProximityOperation.TAG, "MSG_CHANGE_PROXIMITY_PARAM_FOR_GESTURE = " + ProximityOperation.this.mCurrentGestureState + " , no need to switch");
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };

    public static synchronized ProximityOperation getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new ProximityOperation(context);
        }
        return mInstance;
    }

    private ProximityOperation(Context context) {
        this.mContext = context;
        this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
        this.mPhoneStatusSensor = this.mSensorManager.getDefaultSensor(TYPE_ANGLE_DIRECTION);
        this.mProximitySensor = this.mSensorManager.getDefaultSensor(8);
    }

    public void notifyDisplayState(int frontDisplayState) {
        SElog.i(TAG, "notifyDisplayState frontDisplayState = " + frontDisplayState);
        this.mFrontDispalyState = frontDisplayState;
        int powerState = getProxPowerState();
        if (powerState > 0) {
            sendProxPowerState(powerState);
        }
        notifyDisplayStateForMag(frontDisplayState);
        if (this.mFrontDispalyState == 2 && this.mWatingFingerHbmScreenOffClose) {
            if (mProximityOperationHandler == null) {
                mProximityOperationHandler = new ProximityOperationHandler(FactoryManager.getThread().getLooper());
            }
            mProximityOperationHandler.sendEmptyMessage(102);
        }
    }

    public void notifyFingerIconChange(boolean show) {
        if (this.mShowFingerIcon == show) {
            return;
        }
        SElog.i(TAG, "notifyFingerIconChange shown = " + show);
        this.mShowFingerIcon = show;
        int powerState = getProxPowerState();
        if (this.mWatingFingerHbmScreenOffClose && powerState == 129) {
            if (mProximityOperationHandler == null) {
                mProximityOperationHandler = new ProximityOperationHandler(FactoryManager.getThread().getLooper());
            }
            mProximityOperationHandler.sendEmptyMessage(108);
        } else if (powerState > 0) {
            sendProxPowerState(powerState);
        }
    }

    private int getProxPowerState() {
        if (this.mFrontDispalyState == 2) {
            return 129;
        }
        if (this.mFrontDispalyState == 1) {
            return 5;
        }
        if (this.mFrontDispalyState != 3 && this.mFrontDispalyState != 4) {
            return -1;
        }
        if (this.mShowFingerIcon) {
            return 6;
        }
        return 3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendProxPowerState(int state) {
        if (this.mLastPowerState == state || this.mProximitySensor == null) {
            return;
        }
        this.mLastPowerState = state;
        int[] args = {state, state, state};
        FactoryConfig.setAodMode(state == 3);
        sendFactoryData(PS_SET_INTEGRATION_TIME, args, 0L);
    }

    private void notifyDisplayStateForMag(int state) {
        int[] cmd = new int[3];
        cmd[0] = 2;
        if (state == 2) {
            cmd[1] = 1;
            sendFactoryData(MAG_SET_POLICY, cmd, 0L);
        } else if (state == 1) {
            cmd[1] = 0;
            sendFactoryData(MAG_SET_POLICY, cmd, 0L);
        }
    }

    public void notifyUseProxLock(boolean change) {
        notifyGestureToDriver(change);
        if (BrightnessImpl.isUnderProx() && this.mchangeParam != change) {
            this.mchangeParam = change;
            int thresState = this.mchangeParam ? 5 : 6;
            notifyProxmitySwitchThresInner(thresState);
        }
    }

    public void notifyGestureToDriver(boolean enable) {
        if (enable != this.mPhoneStatusListenerRegisted) {
            if (enable) {
                boolean ret = this.mSensorManager.registerListener(this.mPhoneStatusListener, this.mPhoneStatusSensor, 1);
                SElog.d(TAG, "mPhoneStatusListener register ret = " + ret);
                this.mPhoneStatusListenerRegisted = ret;
            } else {
                this.mPhoneStatusListenerRegisted = false;
                this.mSensorManager.unregisterListener(this.mPhoneStatusListener);
            }
        }
    }

    public void notifyDeviceState(int state) {
        this.mDeviceState = state;
        notifyDeviceState();
        if (mProximityOperationHandler == null) {
            mProximityOperationHandler = new ProximityOperationHandler(FactoryManager.getThread().getLooper());
        }
        mProximityOperationHandler.removeMessages(109);
        mProximityOperationHandler.sendEmptyMessageDelayed(109, 500L);
        mProximityOperationHandler.sendEmptyMessageDelayed(109, 1000L);
    }

    public void notifyDeviceState() {
        int[] args = {40, this.mDeviceState, this.mDeviceState};
        sendFactoryData(VivoSensorTest.PS_SET_FOLD_STATE, args, 0L);
    }

    void notifyDisplayOrientation(int orientation) {
        int thresCmd = orientation == 0 ? 13 : 14;
        notifyProxmitySwitchThresInner(thresCmd);
    }

    public void notifyAudioDevice(int audioDevice, int audioState) {
        int[] args = {VivoSensorTest.PS_NOTIFY_AUDIO_DEVICE, audioDevice, audioState};
        sendFactoryData(VivoSensorTest.PS_NOTIFY_AUDIO_DEVICE, args, 0L);
    }

    public void appNameChanged(String name) {
        this.lastAppName = this.appName;
        this.appName = name;
        if (this.lastAppName.equals(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN) || this.lastAppName.equals("com.tencent.mobileqq") || this.appName.equals(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN) || this.appName.equals("com.tencent.mobileqq")) {
            handleSwitchProxThres();
        }
    }

    public void audioStateChanged(int device, int state) {
        if ((this.audioDevice == 1 && this.audioState == 1 && (device != 1 || state != 1)) || (device == 1 && state == 1 && (this.audioDevice != 1 || this.audioState != 1))) {
            if (mProximityOperationHandler == null) {
                mProximityOperationHandler = new ProximityOperationHandler(FactoryManager.getThread().getLooper());
            }
            Message msg = new Message();
            msg.what = 110;
            msg.arg1 = device;
            msg.arg2 = state;
            mProximityOperationHandler.removeMessages(msg.what);
            mProximityOperationHandler.sendMessage(msg);
        }
        this.lastAudioDevice = this.audioDevice;
        this.audioDevice = device;
        this.audioState = state;
        handleSwitchProxThres();
    }

    public void handleSwitchProxThres() {
        if (mProximityOperationHandler == null) {
            mProximityOperationHandler = new ProximityOperationHandler(FactoryManager.getThread().getLooper());
        }
        if (this.audioState == 1) {
            if (this.appName.equals(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN) || this.appName.equals("com.tencent.mobileqq")) {
                if ((this.audioDevice == 1 || this.audioDevice == 2) && this.currentProxThes != 9) {
                    this.currentProxThes = 9;
                    mProximityOperationHandler.removeMessages(104);
                    mProximityOperationHandler.sendEmptyMessage(103);
                    return;
                }
                return;
            }
            return;
        }
        if (this.currentProxThes == 9) {
            this.currentProxThes = 10;
            mProximityOperationHandler.sendEmptyMessageDelayed(104, 200L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyProxmitySwitchThresInner(int thresState) {
        int[] cmd = {200, thresState, 0};
        sendFactoryData(200, cmd, 0L);
    }

    private void sendFactoryData(int type, int[] cmd, long delay) {
        SensorTestResult result = new SensorTestResult();
        FactoryData param = new FactoryData();
        param.type = type;
        param.result = result;
        param.cmd = cmd;
        param.length = cmd.length;
        param.callback = null;
        FactoryManager.getInstance(this.mContext).sendFactoryData(param, 0L);
    }

    public void notifyFingerHBMChangeWhenScreenOff(boolean state) {
        if (this.mFingerHBMScreenOffState == state) {
            return;
        }
        SElog.i(TAG, "notifyFingerHBMChangeWhenScreenOff fingerHBM = " + state);
        this.mFingerHBMScreenOffState = state;
        handleFingerHBMChange();
    }

    private void handleFingerHBMChange() {
        if (mProximityOperationHandler == null) {
            mProximityOperationHandler = new ProximityOperationHandler(FactoryManager.getThread().getLooper());
        }
        if (this.mFrontDispalyState == 3 || this.mFrontDispalyState == 4) {
            if (BrightnessInfo.isHBMWhenScreenOff()) {
                mProximityOperationHandler.removeMessages(101);
                mProximityOperationHandler.sendEmptyMessageDelayed(101, 100L);
                return;
            } else {
                mProximityOperationHandler.removeMessages(101);
                mProximityOperationHandler.removeMessages(102);
                mProximityOperationHandler.sendEmptyMessage(102);
                return;
            }
        }
        mProximityOperationHandler.sendEmptyMessage(102);
    }

    public void notifyFingerHBMWhenScreenOn(boolean status) {
        if (status == this.mFingerHBMScreenOnState) {
            return;
        }
        SElog.i(TAG, "notifyFingerHBMWhenScreenOn status = " + status);
        this.mFingerHBMScreenOnState = status;
        if (mProximityOperationHandler == null) {
            mProximityOperationHandler = new ProximityOperationHandler(FactoryManager.getThread().getLooper());
        }
        if (mProximityOperationHandler == null) {
            return;
        }
        if (this.mFingerHBMScreenOnState) {
            mProximityOperationHandler.removeMessages(107);
            mProximityOperationHandler.sendEmptyMessage(105);
            if (BrightnessConfig.isFingerprintHBMStopRamp()) {
                mProximityOperationHandler.sendEmptyMessageDelayed(107, 1000L);
                return;
            }
            return;
        }
        mProximityOperationHandler.sendEmptyMessage(106);
    }

    private class ProximityOperationHandler extends Handler {
        public ProximityOperationHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 101:
                    ProximityOperation.this.sendProxPowerState(8);
                    ProximityOperation.this.mWatingFingerHbmScreenOffClose = true;
                    ProximityOperation.mProximityOperationHandler.sendEmptyMessageDelayed(102, 3000L);
                    break;
                case 102:
                    if (ProximityOperation.this.mFingerHBMScreenOffState || ProximityOperation.this.mWatingFingerHbmScreenOffClose) {
                        ProximityOperation.this.sendProxPowerState(9);
                        ProximityOperation.this.mWatingFingerHbmScreenOffClose = false;
                        break;
                    }
                    break;
                case 103:
                    ProximityOperation.this.notifyProxmitySwitchThresInner(9);
                    break;
                case 104:
                    ProximityOperation.this.notifyProxmitySwitchThresInner(10);
                    break;
                case 105:
                    BrightnessInfo.notifyHBMWhenScreenOn(true);
                    break;
                case 106:
                case 107:
                    BrightnessInfo.notifyHBMWhenScreenOn(false);
                    break;
                case 108:
                    ProximityOperation.this.sendProxPowerState(129);
                    break;
                case 109:
                    ProximityOperation.this.notifyDeviceState();
                    break;
                case 110:
                    ProximityOperation.this.notifyAudioDevice(msg.arg1, msg.arg2);
                    break;
            }
        }
    }
}
