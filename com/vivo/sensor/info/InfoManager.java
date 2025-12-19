package com.vivo.sensor.info;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.devicestate.DeviceState;
import android.hardware.devicestate.DeviceStateManager;
import android.hardware.display.DisplayManager;
import android.hardware.display.DisplayManagerInternal;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.AudioPlaybackConfiguration;
import android.os.Handler;
import android.os.HandlerExecutor;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.FtDeviceInfo;
import android.view.Display;
import android.view.DisplayInfo;
import com.android.internal.display.BrightnessSynchronizer;
import com.android.server.LocalServices;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.adj.BrightnessAdjust;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.cover.LightCoverManager;
import com.vivo.sensor.brightness.curve.CurveSwitch;
import com.vivo.sensor.brightness.dimming.InvisibleDimmingController;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.modules.AbsDreBrightness;
import com.vivo.sensor.brightness.modules.AbsVicoBrightness;
import com.vivo.sensor.brightness.modules.FlipIndependentBrightness;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.SensorInfo;
import com.vivo.sensor.config.RootConfig;
import com.vivo.sensor.proximity.ProxInfoManager;
import com.vivo.sensor.proximity.ProxStateController;
import com.vivo.sensor.sensoroperate.FactoryOperationImpl;
import com.vivo.sensor.sensoroperate.LightOperation;
import com.vivo.sensor.sensoroperate.ProximityOperation;
import java.util.List;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class InfoManager {
    private static final int DEVICE_STATE_CAMERA_SELFIE = 101;
    private static final int DEVICE_STATE_DOUBLE_SCREEN = 100;
    public static final int DEVICE_STATE_FOLD = 0;
    private static final int DEVICE_STATE_FOLD_LOCK = 103;
    private static final int DEVICE_STATE_FOLD_LOCK_POWER_SAVE = 104;
    private static final int DEVICE_STATE_QUIT_CAMERA_SELFIE = 102;
    private static final int DEVICE_STATE_STATE_STAND = 105;
    private static final int DEVICE_STATE_STATE_VERTICAL = 106;
    public static final int DEVICE_STATE_UNFOLD = 1;
    private static final int MSG_AUDIO_STATE = 8;
    private static final int MSG_DISPLAY_INFO = 2;
    private static final int MSG_ENABLE_FOLDANGLE_SENSOR = 4;
    private static final int MSG_ENABLE_VICO = 6;
    private static final int MSG_NOTIFY_DPC_STATE = 5;
    private static final int MSG_REGISTER_BROADCAST = 1;
    private static final int MSG_SUBSCRIPTION_CHANGED = 7;
    private static final int MSG_UPDATE_INVISABLE_BRIGHTNESS = 3;
    private static final String TAG = "InfoManager";
    private static final int TYPE_FOLDANGLE = 66582;
    private static int deviceState;
    private static InfoManagerHandler mHandler;
    private static HandlerThread thread;
    private Context mContext;
    private Sensor mFoldAngleSensor;
    private IntentFilter mIntentFilter;
    private LightOperation mLightOps;
    private SDCImpl mSDCImpl;
    private SensorListener mSensorListener;
    private SensorManager mSensorManager;
    private AbsVicoBrightness mVicoMode;
    public static int callingState = 0;
    private static int mLastDeviceState = -1;
    private static int mFoldAngle = -1;
    private static int audioDevice = -1;
    private static int audioState = -1;
    private static int mStreamType = -1;
    private static InfoManager mInstance = null;
    private static AudioManager audioManager = null;
    private static int mMusicState = -1;
    private static int mAlarmState = -1;
    private static int mRingState = -1;
    private static int mMusicVolume = -1;
    private static int mMusicMaxVolume = -1;
    private static int mAlarmVolume = -1;
    private static int mAlarmMaxVolume = -1;
    private static int mRingVolume = -1;
    private static int mRingMaxVolume = -1;
    private static int mNeedNotifyAudioAndCameraState = -1;
    private float displayRefreshRate = 60.0f;
    private final BroadcastReceiver mBroadcastReceiver = new InfoManagerReceiver();
    private DisplayManager mDisplayManager = null;
    private DisplayManagerInternal mDisplayManagerInternal = null;
    private int mOrientation = -1;
    private int mWifiDisplayId = -1;
    private int mPolicy = -1;
    private final AudioManager.AudioPlaybackCallback myAudioPlayback = new AudioManager.AudioPlaybackCallback() { // from class: com.vivo.sensor.info.InfoManager.1
        @Override // android.media.AudioManager.AudioPlaybackCallback
        public void onPlaybackConfigChanged(List<AudioPlaybackConfiguration> configs) {
            if (InfoManager.mNeedNotifyAudioAndCameraState == 2) {
                return;
            }
            boolean haveAlarmAutdio = false;
            if (InfoManager.audioManager != null) {
                for (AudioPlaybackConfiguration config : configs) {
                    AudioAttributes attr = config.getAudioAttributes();
                    if (attr.getUsage() == 1) {
                        if (config.isActive() && InfoManager.audioManager.isMusicActive()) {
                            InfoManager.mMusicState = 10;
                        } else {
                            InfoManager.mMusicState = 20;
                        }
                        SElog.d(InfoManager.TAG, "mMusicState = " + InfoManager.mMusicState);
                        FactoryOperationImpl.getInstance(InfoManager.this.mContext).notifyAudioState(InfoManager.mMusicState, InfoManager.mMusicVolume, InfoManager.mMusicMaxVolume);
                    } else if (attr.getUsage() == 4) {
                        haveAlarmAutdio = true;
                        if (config.isActive()) {
                            InfoManager.mAlarmState = 11;
                        } else {
                            InfoManager.mAlarmState = 21;
                        }
                        SElog.d(InfoManager.TAG, "mAlarmState = " + InfoManager.mAlarmState);
                        FactoryOperationImpl.getInstance(InfoManager.this.mContext).notifyAudioState(InfoManager.mAlarmState, InfoManager.mAlarmVolume, InfoManager.mAlarmMaxVolume);
                    } else if (attr.getUsage() == 6) {
                        if (config.isActive()) {
                            InfoManager.mRingState = 12;
                        } else {
                            InfoManager.mRingState = 22;
                        }
                        SElog.d(InfoManager.TAG, "mRingState = " + InfoManager.mRingState);
                        FactoryOperationImpl.getInstance(InfoManager.this.mContext).notifyAudioState(InfoManager.mRingState, InfoManager.mRingVolume, InfoManager.mRingMaxVolume);
                    }
                }
                if (InfoManager.mAlarmState == 11 && !haveAlarmAutdio) {
                    InfoManager.mAlarmState = 21;
                    SElog.d(InfoManager.TAG, "alarm was closed. mAlarmState = " + InfoManager.mAlarmState);
                    FactoryOperationImpl.getInstance(InfoManager.this.mContext).notifyAudioState(InfoManager.mAlarmState, InfoManager.mAlarmVolume, InfoManager.mAlarmMaxVolume);
                }
            }
        }
    };
    private final DisplayManager.DisplayListener mDisplayListener = new DisplayManager.DisplayListener() { // from class: com.vivo.sensor.info.InfoManager.2
        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayAdded(int displayId) {
            Display display;
            if (BrightnessConfig.restrictRGBShotWifiDisplay() && (display = InfoManager.this.mDisplayManager.getDisplay(displayId)) != null) {
                SElog.i(InfoManager.TAG, "onDisplayAdded displayId = " + displayId + " type = " + display.getType());
                if (display.getType() == 3) {
                    InfoManager.this.mWifiDisplayId = displayId;
                    NativeNotificationImpl.getInstance(InfoManager.this.mContext).notifyWifiDisplayState(1);
                }
            }
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayRemoved(int displayId) {
            if (BrightnessConfig.restrictRGBShotWifiDisplay()) {
                SElog.i(InfoManager.TAG, "onDisplayRemoved displayId = " + displayId);
                if (InfoManager.this.mWifiDisplayId != -1 && displayId == InfoManager.this.mWifiDisplayId) {
                    InfoManager.this.mWifiDisplayId = -1;
                    NativeNotificationImpl.getInstance(InfoManager.this.mContext).notifyWifiDisplayState(0);
                }
            }
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayChanged(int displayId) {
            DisplayInfo info = new DisplayInfo();
            try {
                if (InfoManager.this.mDisplayManagerInternal != null) {
                    InfoManager.this.mDisplayManagerInternal.getNonOverrideDisplayInfo(displayId, info);
                    int screenDpi = info.logicalDensityDpi;
                    if (screenDpi <= 1000 && screenDpi >= 1) {
                        NativeNotificationImpl.getInstance(InfoManager.this.mContext).notifyScreenDpi(screenDpi);
                        int rate = (int) InfoManager.this.getDisplayRefreshRate();
                        BrightnessInfo.setDisplayRefreshRate(rate);
                        LightCoverManager.getInstance(InfoManager.this.mContext).notifyDisplayChanged(info);
                    }
                }
            } catch (Exception e) {
                SElog.d(InfoManager.TAG, "get displayInfo failed", e);
            }
        }
    };

    static {
        deviceState = -1;
        if (InfoImpl.mIsFoldPhone || InfoImpl.mIsFlipPhone) {
            deviceState = !FtDeviceInfo.getInitHallState().contains("1") ? 1 : 0;
            SElog.i(TAG, "initial device state = " + deviceState);
        }
        if (InfoImpl.mIsFlipPhone) {
            SensorDataRotation.notifyInitDeviceState(deviceState);
        }
    }

    public static InfoManager getInstance(Context context) {
        if (mInstance == null) {
            synchronized (InfoManager.class) {
                if (mInstance == null) {
                    mInstance = new InfoManager(context);
                }
            }
        }
        return mInstance;
    }

    private InfoManager(Context context) {
        this.mLightOps = null;
        this.mSDCImpl = null;
        this.mContext = context;
        startHandler();
        startBroadcast();
        registerDeviceStateCallback();
        initDisplayInfo();
        this.mSDCImpl = SDCImpl.getInstance(this.mContext);
        this.mLightOps = LightOperation.getInstance(this.mContext);
        NativeNotificationImpl.getInstance(this.mContext).notifyDevicestate(deviceState);
        initVico();
    }

    private void startHandler() {
        thread = new HandlerThread("SensorInfoManager");
        thread.setPriority(10);
        thread.start();
        mHandler = new InfoManagerHandler(thread.getLooper());
    }

    private void startBroadcast() {
        mHandler.removeMessages(1);
        mHandler.sendEmptyMessageDelayed(1, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    private void sendDeviceState(int deviceState2) {
        if (deviceState2 >= 0) {
            try {
                NativeNotificationImpl.getInstance(this.mContext).notifyDevicestate(deviceState2);
                FactoryOperationImpl.getInstance(this.mContext).notifyDeviceState(deviceState2);
            } catch (Exception e) {
                SElog.i(TAG, "sendDeviceState failed: " + e);
            }
        }
    }

    void registerDeviceStateCallback() {
        if (InfoImpl.mIsFoldPhone || InfoImpl.mIsFlipPhone) {
            SElog.d(TAG, "registerDeviceStateCallback");
            DeviceStateManager deviceStateManager = (DeviceStateManager) this.mContext.getSystemService(DeviceStateManager.class);
            deviceStateManager.registerCallback(new HandlerExecutor(mHandler), new FoldListener());
        }
        if (InfoImpl.mIsFlipPhone) {
            this.mSensorListener = new SensorListener();
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            this.mFoldAngleSensor = this.mSensorManager.getDefaultSensor(66582);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void musicVolumeChanged() {
        if (audioManager != null) {
            mMusicVolume = audioManager.getStreamVolume(3);
            mMusicMaxVolume = audioManager.getStreamMaxVolume(3);
            SElog.d(TAG, "music volume changed. mMusicVolume = " + mMusicVolume + " , mMusicMaxVolume = " + mMusicMaxVolume);
            if (mNeedNotifyAudioAndCameraState == 1) {
                FactoryOperationImpl.getInstance(this.mContext).notifyAudioState(mMusicState, mMusicVolume, mMusicMaxVolume);
            } else if (mNeedNotifyAudioAndCameraState == 2) {
                FactoryOperationImpl.getInstance(this.mContext).notifyAudioState(mStreamType, mMusicVolume, mMusicMaxVolume);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void alarmVolumeChanged() {
        if (audioManager != null) {
            mAlarmVolume = audioManager.getStreamVolume(4);
            mAlarmMaxVolume = audioManager.getStreamMaxVolume(4);
            SElog.d(TAG, "alarm volume changed. mAlarmVolume = " + mAlarmVolume + " , mAlarmMaxVolume = " + mAlarmMaxVolume);
            if (mNeedNotifyAudioAndCameraState == 1) {
                FactoryOperationImpl.getInstance(this.mContext).notifyAudioState(mAlarmState, mAlarmVolume, mAlarmMaxVolume);
            } else if (mNeedNotifyAudioAndCameraState == 2) {
                FactoryOperationImpl.getInstance(this.mContext).notifyAudioState(mStreamType, mMusicVolume, mMusicMaxVolume);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ringVolumeChanged() {
        if (audioManager != null) {
            mRingVolume = audioManager.getStreamVolume(2);
            mRingMaxVolume = audioManager.getStreamMaxVolume(2);
            SElog.d(TAG, "ring volume changed. mRingVolume = " + mRingVolume + " , mRingMaxVolume = " + mRingMaxVolume);
            if (mNeedNotifyAudioAndCameraState == 1) {
                FactoryOperationImpl.getInstance(this.mContext).notifyAudioState(mRingState, mRingVolume, mRingMaxVolume);
            } else if (mNeedNotifyAudioAndCameraState == 2) {
                FactoryOperationImpl.getInstance(this.mContext).notifyAudioState(mStreamType, mMusicVolume, mMusicMaxVolume);
            }
        }
    }

    public void updateCameraState(boolean isCameraOpened) {
        if (mNeedNotifyAudioAndCameraState > 0) {
            FactoryOperationImpl.getInstance(this.mContext).notifyCameraState(isCameraOpened);
        }
    }

    public void updateInvisibleBrightness(int emptyFlag) {
        mHandler.removeMessages(3);
        mHandler.obtainMessage(3, emptyFlag, 0).sendToTarget();
    }

    private void initDisplayInfo() {
        mHandler.removeMessages(2);
        mHandler.sendEmptyMessageDelayed(2, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    public void updateSubscriptionInfo() {
        mHandler.removeMessages(7);
        mHandler.obtainMessage(7).sendToTarget();
    }

    private void initVico() {
        mHandler.removeMessages(6);
        mHandler.sendEmptyMessageDelayed(6, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    public static HandlerThread getThread() {
        return thread;
    }

    public void setFoldAngleSensorEnable(boolean z) {
        mHandler.removeMessages(4);
        Message messageObtain = Message.obtain();
        messageObtain.what = 4;
        messageObtain.arg1 = z ? 1 : 0;
        mHandler.sendMessage(messageObtain);
    }

    public void notifyDPCState(boolean useAutoBrightness, int policy) {
        mHandler.removeMessages(5);
        Message msg = Message.obtain();
        msg.what = 5;
        msg.obj = Boolean.valueOf(useAutoBrightness);
        msg.arg1 = policy;
        mHandler.sendMessage(msg);
    }

    private class InfoManagerHandler extends Handler {
        public InfoManagerHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    InfoManager.this.registerBroadCast();
                    break;
                case 2:
                    InfoManager.this.registerDisplayManagerLinstener();
                    break;
                case 3:
                    InfoManager.this.registerRefeshCallBack(msg.arg1);
                    break;
                case 4:
                    InfoManager.this.enableFoldAngleSensor(msg.arg1 == 1);
                    break;
                case 5:
                    InfoManager.this.handleDPCState(((Boolean) msg.obj).booleanValue(), msg.arg1);
                    break;
                case 6:
                    InfoManager.this.registerVico();
                    break;
                case 7:
                    CallingState.getInstance(InfoManager.this.mContext).handleUpdateSubscriptionInfo();
                    break;
                case 8:
                    InfoManager.audioManager = (AudioManager) InfoManager.this.mContext.getSystemService("audio");
                    if (InfoManager.audioManager != null) {
                        InfoManager.audioManager.registerAudioPlaybackCallback(InfoManager.this.myAudioPlayback, InfoManager.mHandler);
                        InfoManager.mMusicVolume = InfoManager.audioManager.getStreamVolume(3);
                        InfoManager.mMusicMaxVolume = InfoManager.audioManager.getStreamMaxVolume(3);
                        InfoManager.mAlarmVolume = InfoManager.audioManager.getStreamVolume(4);
                        InfoManager.mAlarmMaxVolume = InfoManager.audioManager.getStreamMaxVolume(4);
                        InfoManager.mRingVolume = InfoManager.audioManager.getStreamVolume(2);
                        InfoManager.mRingMaxVolume = InfoManager.audioManager.getStreamMaxVolume(2);
                    }
                    SElog.d(InfoManager.TAG, "initial volume. mMusicVolume = " + InfoManager.mMusicVolume + " , mMusicMaxVolume = " + InfoManager.mMusicMaxVolume + " , mAlarmVolume = " + InfoManager.mAlarmVolume + " , mAlarmMaxVolume = " + InfoManager.mAlarmMaxVolume + " , mRingVolume = " + InfoManager.mRingVolume + " , mRingMaxVolume = " + InfoManager.mRingMaxVolume);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerBroadCast() {
        this.mIntentFilter = new IntentFilter();
        this.mIntentFilter.addAction("android.intent.action.BOOT_COMPLETED");
        this.mIntentFilter.addAction("android.intent.action.CONFIGURATION_CHANGED");
        int needNotifyBatteryState = -1;
        String path = RootConfig.getFrameworkConfigPath();
        JSONObject json = ParseJsonUtil.parseJsonObj(path);
        if (json != null) {
            needNotifyBatteryState = ParseJsonUtil.getKeyInt(json, "NeedNotifyBatteryState");
            mNeedNotifyAudioAndCameraState = ParseJsonUtil.getKeyInt(json, "NeedNotifAudioAndCameraState");
        }
        SElog.i(TAG, "needNotifyBatteryState = " + needNotifyBatteryState + " , mNeedNotifyAudioAndCameraState = " + mNeedNotifyAudioAndCameraState);
        if (needNotifyBatteryState == 1) {
            this.mIntentFilter.addAction("android.intent.action.BATTERY_CHANGED");
        }
        if (mNeedNotifyAudioAndCameraState > 0) {
            this.mIntentFilter.addAction("android.media.VOLUME_CHANGED_ACTION");
        }
        this.mContext.registerReceiver(this.mBroadcastReceiver, this.mIntentFilter, 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerDisplayManagerLinstener() {
        try {
            this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
            this.mDisplayManagerInternal = (DisplayManagerInternal) LocalServices.getService(DisplayManagerInternal.class);
            this.mDisplayManager.registerDisplayListener(this.mDisplayListener, null);
        } catch (Exception e) {
            SElog.i(TAG, "registerProcessObserver failed: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerRefeshCallBack(int emptyFlag) {
        InvisibleDimmingController.getInstance(this.mContext).registerRefeshCallBack(emptyFlag);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerVico() {
        this.mVicoMode = AbsVicoBrightness.getInstance(this.mContext, thread.getLooper());
    }

    private final class InfoManagerReceiver extends BroadcastReceiver {
        private InfoManagerReceiver() {
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Removed duplicated region for block: B:19:0x003c  */
        @Override // android.content.BroadcastReceiver
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void onReceive(android.content.Context r9, android.content.Intent r10) {
            /*
                r8 = this;
                if (r10 != 0) goto L3
                return
            L3:
                java.lang.String r0 = r10.getAction()
                int r1 = r0.hashCode()
                r2 = 0
                r3 = 1
                r4 = 3
                r5 = 2
                r6 = -1
                switch(r1) {
                    case -1940635523: goto L32;
                    case -1538406691: goto L28;
                    case 158859398: goto L1e;
                    case 798292259: goto L14;
                    default: goto L13;
                }
            L13:
                goto L3c
            L14:
                java.lang.String r1 = "android.intent.action.BOOT_COMPLETED"
                boolean r1 = r0.equals(r1)
                if (r1 == 0) goto L13
                r1 = r2
                goto L3d
            L1e:
                java.lang.String r1 = "android.intent.action.CONFIGURATION_CHANGED"
                boolean r1 = r0.equals(r1)
                if (r1 == 0) goto L13
                r1 = r5
                goto L3d
            L28:
                java.lang.String r1 = "android.intent.action.BATTERY_CHANGED"
                boolean r1 = r0.equals(r1)
                if (r1 == 0) goto L13
                r1 = r3
                goto L3d
            L32:
                java.lang.String r1 = "android.media.VOLUME_CHANGED_ACTION"
                boolean r1 = r0.equals(r1)
                if (r1 == 0) goto L13
                r1 = r4
                goto L3d
            L3c:
                r1 = r6
            L3d:
                switch(r1) {
                    case 0: goto L94;
                    case 1: goto L66;
                    case 2: goto L60;
                    case 3: goto L41;
                    default: goto L40;
                }
            L40:
                goto L9a
            L41:
                java.lang.String r1 = "android.media.EXTRA_VOLUME_STREAM_TYPE"
                int r1 = r10.getIntExtra(r1, r6)
                if (r1 != r4) goto L4f
                com.vivo.sensor.info.InfoManager r2 = com.vivo.sensor.info.InfoManager.this
                com.vivo.sensor.info.InfoManager.m1397$$Nest$mmusicVolumeChanged(r2)
                goto L9a
            L4f:
                r2 = 4
                if (r1 != r2) goto L58
                com.vivo.sensor.info.InfoManager r2 = com.vivo.sensor.info.InfoManager.this
                com.vivo.sensor.info.InfoManager.m1392$$Nest$malarmVolumeChanged(r2)
                goto L9a
            L58:
                if (r1 != r5) goto L9a
                com.vivo.sensor.info.InfoManager r2 = com.vivo.sensor.info.InfoManager.this
                com.vivo.sensor.info.InfoManager.m1403$$Nest$mringVolumeChanged(r2)
                goto L9a
            L60:
                com.vivo.sensor.info.InfoManager r1 = com.vivo.sensor.info.InfoManager.this
                com.vivo.sensor.info.InfoManager.m1393$$Nest$mdisplayOritationChanged(r1)
                goto L9a
            L66:
                java.lang.String r1 = "status"
                int r1 = r10.getIntExtra(r1, r6)
                java.lang.StringBuilder r4 = new java.lang.StringBuilder
                r4.<init>()
                java.lang.String r7 = "ACTION_BATTERY_CHANGED state = "
                java.lang.StringBuilder r4 = r4.append(r7)
                java.lang.StringBuilder r4 = r4.append(r1)
                java.lang.String r4 = r4.toString()
                java.lang.String r7 = "InfoManager"
                com.vivo.sensor.common.SElog.i(r7, r4)
                if (r1 != r6) goto L88
                goto L9a
            L88:
                if (r1 == r5) goto L8d
                r4 = 5
                if (r1 != r4) goto L8e
            L8d:
                r2 = r3
            L8e:
                com.vivo.sensor.info.InfoManager r3 = com.vivo.sensor.info.InfoManager.this
                com.vivo.sensor.info.InfoManager.m1398$$Nest$mnotifyChargeState(r3, r2)
                goto L9a
            L94:
                com.vivo.sensor.info.InfoManager r1 = com.vivo.sensor.info.InfoManager.this
                com.vivo.sensor.info.InfoManager.m1395$$Nest$mhandleBootComplete(r1)
            L9a:
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vivo.sensor.info.InfoManager.InfoManagerReceiver.onReceive(android.content.Context, android.content.Intent):void");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBootComplete() {
        CallingState.getInstance(this.mContext).notifyBootComplete();
        if (mNeedNotifyAudioAndCameraState > 0) {
            mHandler.sendMessage(mHandler.obtainMessage(8));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyChargeState(boolean isCharging) {
        FactoryOperationImpl.getInstance(this.mContext).notifyChargeState(isCharging);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void displayOritationChanged() {
        int orientation = 0;
        String oriStr = "Landscape";
        if (this.mContext.getResources().getConfiguration().orientation != 2) {
            orientation = 1;
            oriStr = "Portrait";
        }
        if (orientation == this.mOrientation) {
            return;
        }
        this.mOrientation = orientation;
        SElog.i(TAG, "displayOrientation = " + oriStr);
        if (!ProxStateController.getInstance().appUseProxLock()) {
            FactoryOperationImpl.getInstance(this.mContext).notifyDisplayOrientation(orientation);
        }
        CurveSwitch.getInstance(this.mContext).setDisplayLandScape(orientation);
        AbsDreBrightness.getInstance().notifyDisplayOrientation(orientation);
    }

    void callingStateChanged(int calling) {
        if (calling == callingState) {
            return;
        }
        SElog.i(TAG, "callingStateChange last = " + calling2Str(callingState) + "; now = " + calling2Str(calling));
        callingState = calling;
        NativeNotificationImpl.getInstance(this.mContext).notifyPhoneCallState(calling);
        if (this.mSDCImpl != null) {
            this.mSDCImpl.onPhoneStateChanged(calling);
        }
        ProxInfoManager.getInstance(this.mContext).callingStateChanged(calling);
    }

    private String calling2Str(int state) {
        switch (state) {
            case 0:
                return "IDLE";
            case 1:
                return "RINGING";
            case 2:
                return "DIALING";
            case 3:
                return "OFFHOOK";
            default:
                String str = "" + state;
                return str;
        }
    }

    public class FoldListener implements DeviceStateManager.DeviceStateCallback {
        public FoldListener() {
        }

        public final void onDeviceStateChanged(DeviceState state) {
            onStateChanged(state.getIdentifier());
        }

        public void onStateChanged(int state) {
            FactoryOperationImpl.getInstance(InfoManager.this.mContext).notifyDeviceState(state);
            NativeNotificationImpl.getInstance(InfoManager.this.mContext).notifyDevicestate(state);
            if (state == 0 || state == 101 || state == 102 || state == 103 || state == 104 || state == 105 || state == 106) {
                InfoManager.deviceState = 0;
            } else if (state == 1 || state == 100) {
                InfoManager.deviceState = 1;
            }
            if (InfoManager.mLastDeviceState != InfoManager.deviceState) {
                SElog.i(InfoManager.TAG, "framework state = " + state + "; foldDeviceState Changed to " + InfoManager.deviceState);
                BrightnessAdjust.getInstance(InfoManager.this.mContext).handleDeviceStateChange(InfoManager.deviceState);
                FlipIndependentBrightness.getInstance(InfoManager.this.mContext).handleDeviceStateChange(InfoManager.deviceState);
                LightCoverManager.getInstance(InfoManager.this.mContext).updateLightCoverType(InfoManager.deviceState);
                SensorInfo.getInstance().setDeviceState(InfoManager.deviceState);
                if (InfoManager.this.mVicoMode != null) {
                    InfoManager.this.mVicoMode.notifyfoldStateChaged(InfoManager.deviceState);
                }
                if (InfoImpl.mIsFlipPhone) {
                    SensorDataRotation.notifyDeviceState(InfoManager.deviceState);
                }
            }
            InfoManager.mLastDeviceState = InfoManager.deviceState;
        }
    }

    public boolean isCallingState() {
        return callingState == 1 || callingState == 2 || callingState == 3;
    }

    public static int getDeviceState() {
        return deviceState;
    }

    public static void setDeviceState(boolean unfold) {
        deviceState = 0;
        if (unfold) {
            deviceState = 1;
        }
    }

    public float getDisplayRefreshRate() {
        Display display;
        try {
            if (this.mDisplayManager != null && (display = this.mDisplayManager.getDisplay(0)) != null) {
                float rate = display.getRefreshRate();
                if (!BrightnessSynchronizer.floatEquals(rate, this.displayRefreshRate)) {
                    SElog.d(TAG, " getDisplayRefreshRate = " + display.getRefreshRate() + " hz");
                    this.displayRefreshRate = rate;
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "getDisplayRefreshRate fail");
        }
        return this.displayRefreshRate;
    }

    public void setAudioStateInfo(int device, int state) {
        audioDevice = device;
        audioState = state;
        if (!BrightnessImpl.isUnderProx() && !isCallingState()) {
            ProximityOperation.getInstance(this.mContext).audioStateChanged(audioDevice, state);
        }
    }

    public void notifyStreamType(int streamType, int playState) {
        mStreamType = streamType;
        if (mNeedNotifyAudioAndCameraState == 2 && audioDevice == 2) {
            switch (streamType) {
                case 2:
                    mStreamType = playState == 1 ? 12 : 22;
                    FactoryOperationImpl.getInstance(this.mContext).notifyAudioState(mStreamType, mRingVolume, mRingMaxVolume);
                    break;
                case 3:
                    mStreamType = playState == 1 ? 10 : 20;
                    FactoryOperationImpl.getInstance(this.mContext).notifyAudioState(mStreamType, mMusicVolume, mMusicMaxVolume);
                    break;
                case 4:
                    mStreamType = playState == 1 ? 11 : 21;
                    FactoryOperationImpl.getInstance(this.mContext).notifyAudioState(mStreamType, mAlarmVolume, mAlarmMaxVolume);
                    break;
            }
        }
        SElog.d(TAG, "notifyStreamType = " + streamType + ", playState = " + playState);
    }

    public int getAudioStateByDevice(int device) {
        if (audioDevice == device) {
            return audioState;
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableFoldAngleSensor(boolean enable) {
        if (enable) {
            if (this.mFoldAngleSensor != null) {
                this.mSensorManager.registerListener(this.mSensorListener, this.mFoldAngleSensor, 3, mHandler);
            }
        } else {
            this.mSensorManager.unregisterListener(this.mSensorListener);
            mFoldAngle = -1;
        }
    }

    private class SensorListener implements SensorEventListener {
        private SensorListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch (event.sensor.getType()) {
                case 66582:
                    InfoManager.mFoldAngle = (int) event.values[0];
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    public static int getFoldAngle() {
        return mFoldAngle;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDPCState(boolean useAutoBrightness, int policy) {
        NativeNotificationImpl.getInstance(this.mContext).notifyDPCState(useAutoBrightness, policy);
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyDisplayState(policy);
        }
    }
}
