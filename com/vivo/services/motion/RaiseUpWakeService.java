package com.vivo.services.motion;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.database.sqlite.SQLiteException;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.multidisplay.MultiDisplayManager;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;
import com.vivo.common.utils.VLog;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import java.lang.reflect.Field;
import vivo.app.clipboard.VTouchLiveTextManager;

/* loaded from: classes.dex */
public final class RaiseUpWakeService implements IMotionRecognitionService {
    private static final int BACK_SCREEN_FLIP_RAISEUP_TRIGGER = 4;
    private static final int BACK_SCREEN_RAISEUP_TRIGGER = 2;
    private static final int DEFALUT_SCREEN_MAIN_ON = 0;
    private static final int DEFALUT_SCREEN_SECOND_ON = 4096;
    private static final int DEFALUT_SCREEN_SMART_ON = 1;
    private static final String DUAL_SCREEN_BRIGHTNESS_MODE = "asleep_display";
    private static final String FACEUNLOCK_ENABLED = "faceunlock_enabled";
    private static final String FACEUNLOCK_START_WHEN_SCREENON = "faceunlock_start_when_screenon";
    private static final int FRONT_SCREEN_FLIP_RAISEUP_TRIGGER = 3;
    private static final int FRONT_SCREEN_RAISEUP_TRIGGER = 1;
    private static final int MSG_RAISEUP_DET_START = 1;
    private static final int MSG_RAISEUP_DET_STOP = 2;
    private static final int MSG_RAISEUP_DET_TRIGER = 3;
    private static final int MSG_RAISEUP_EVENT = 9;
    private static final int MSG_RAISEUP_FIFO_ENABLE = 5;
    private static final int MSG_RAISEUP_JUDGE = 6;
    private static final int MSG_RAISEUP_REGISTER = 8;
    private static final int MSG_RAISEUP_STOP_RAISEUP_DET = 4;
    private static final int MSG_RAISEUP_WAKEUP = 7;
    private static final int PROXIMITY_FAR = 5;
    private static final int PROXIMITY_NEAR = 0;
    private static final int RAISEUP_EVENT = 1;
    private static final int RAISEUP_REGISTER = 0;
    private static final String RAISEUP_SETTING_NAME = "bbk_raiseup_wake_enable_setting";
    private static final String TAG = "RaiseUpWakeService";
    private MotionSensorEventListener mBackProxListener;
    private ContentObserver mFaceUnlockObserver;
    private MotionSensorEventListener mFrontProxListener;
    private MotionSensorEventListener mHallListener;
    private MotionSensorEventListener mProxListener;
    private MotionSensorEventListener mRaiseupListener;
    private SensorManager mSensorManager;
    private HandlerThread mWakeupThread;
    private static RaiseUpWakeService mSingleRaiseUpWakeService = new RaiseUpWakeService();
    private static boolean DBG = true;
    private static int mRaiseupType = -1;
    private static int mHallType = 66581;
    private static int mBackProximityType = -1;
    private static int mFrontProximityType = -1;
    private static final Object mObjectLock = new Object();
    private static boolean raiseupSettingInit = false;
    private static int logic_value = 1;
    private static int mBackProximityValue = 5;
    private static int mFrontProximityValue = 5;
    private static boolean mHallState = false;
    private static int mRaiseUpValue = 0;
    private static int mSmartScreenValue = 1;
    private boolean isRaiseUpWakeWorking = false;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Context mContext = null;
    private MultiDisplayManager mRaiseUpDisplayManager = null;
    private boolean raiseupRegistered = false;
    private PowerManager pm = null;
    private PowerManager.WakeLock mAWakeLock = null;
    private boolean isAuthWorking = false;
    private boolean raiseup_SDC = false;
    private boolean isAccWorking = false;
    private boolean isRaiseupDriger = false;
    private long accWorkingTimeCount = 0;
    private long start_acc = 0;
    private long stop_acc = 0;
    private boolean mHasNotify = false;
    private boolean mFaceUnlockEnable = false;
    private boolean mFaceUnlockWhenScreenOn = false;
    private ContentResolver mContentRv = null;
    private ContentResolver mSmartScreenResolver = null;
    private boolean isRaiseupSettingInit = false;
    private long mraiseup_event_ts = 0;
    private long mBackScreenRaiseUpTs = 0;
    private long mFrontScreenRaiseUpTs = 0;
    private long mFrontScreenFlipRaiseUpTs = 0;
    private long mBackScreenFlipRaiseUpTs = 0;
    private Handler mWakeupHandler;
    private ContentObserver mSmartScreenContenObserver = new ContentObserver(this.mWakeupHandler) { // from class: com.vivo.services.motion.RaiseUpWakeService.1
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            if (Settings.System.getUriFor(RaiseUpWakeService.DUAL_SCREEN_BRIGHTNESS_MODE).equals(uri) && RaiseUpWakeService.this.mSmartScreenResolver != null) {
                try {
                    int defaultSetting = Settings.System.getIntForUser(RaiseUpWakeService.this.mSmartScreenResolver, RaiseUpWakeService.DUAL_SCREEN_BRIGHTNESS_MODE, 1, -2);
                    RaiseUpWakeService.mSmartScreenValue = defaultSetting;
                    VLog.d(RaiseUpWakeService.TAG, "current mSmartScreenValue=" + RaiseUpWakeService.mSmartScreenValue);
                } catch (SQLiteException e) {
                    e.printStackTrace();
                }
            }
        }
    };

    private class MotionSensorEventListener implements SensorEventListener {
        private MotionSensorEventListener() {
        }

        private void handleRequestRaiseUpWake(int screenId) {
            if (RaiseUpWakeService.this.mRaiseUpDisplayManager != null) {
                raiseupWakeupSystem();
            }
        }

        private void handleFrontProximityIssue4RaiseUp(SensorEvent event) {
            if (event.sensor.getType() == RaiseUpWakeService.mFrontProximityType) {
                long current_front_screen_ts = System.currentTimeMillis();
                if (RaiseUpWakeService.mRaiseUpValue == 3 && RaiseUpWakeService.mFrontProximityValue == 0 && ((int) event.values[0]) == 5 && current_front_screen_ts - RaiseUpWakeService.this.mFrontScreenFlipRaiseUpTs < 100) {
                    VLog.d(RaiseUpWakeService.TAG, " front raise up new  front prox status " + event.values[0] + " last front prox status " + RaiseUpWakeService.mFrontProximityValue);
                    RaiseUpWakeService.this.mFrontScreenFlipRaiseUpTs = 0L;
                    if (RaiseUpWakeService.mSmartScreenValue == 0) {
                        raiseupWakeupSystem();
                    }
                }
                RaiseUpWakeService.mFrontProximityValue = (int) event.values[0];
            }
        }

        private void handleBackProximityIssue4RaiseUp(SensorEvent event) {
            if (event.sensor.getType() == RaiseUpWakeService.mBackProximityType) {
                long current_back_screen_ts = System.currentTimeMillis();
                if (RaiseUpWakeService.mRaiseUpValue == 4 && RaiseUpWakeService.mBackProximityValue == 0 && ((int) event.values[0]) == 5 && current_back_screen_ts - RaiseUpWakeService.this.mBackScreenFlipRaiseUpTs < 100) {
                    VLog.d(RaiseUpWakeService.TAG, " back raiseup new  back prox status " + event.values[0] + " last back prox status " + RaiseUpWakeService.mBackProximityValue);
                    RaiseUpWakeService.this.mBackScreenRaiseUpTs = 0L;
                    if (RaiseUpWakeService.mSmartScreenValue == 4096) {
                        raiseupWakeupSystem();
                    }
                }
                RaiseUpWakeService.mBackProximityValue = (int) event.values[0];
            }
        }

        private void handleProximityIssue4RaiseUp(SensorEvent event) {
            handleFrontProximityIssue4RaiseUp(event);
            handleBackProximityIssue4RaiseUp(event);
        }

        private void handerTrueFrontRaiseUpEvent(SensorEvent event) {
            if (RaiseUpWakeService.mRaiseupType == event.sensor.getType() && RaiseUpWakeService.mRaiseUpValue == 1) {
                RaiseUpWakeService.this.mFrontScreenRaiseUpTs = System.currentTimeMillis();
                if (RaiseUpWakeService.mFrontProximityValue == 5) {
                    if (RaiseUpWakeService.mSmartScreenValue == 1) {
                        handleRequestRaiseUpWake(0);
                    } else if (RaiseUpWakeService.mSmartScreenValue == 0) {
                        raiseupWakeupSystem();
                    }
                }
            }
        }

        private void handerTrueFrontFlipRaiseUpEvent(SensorEvent event) {
            if (RaiseUpWakeService.mRaiseupType == event.sensor.getType() && RaiseUpWakeService.mRaiseUpValue == 3 && RaiseUpWakeService.mSmartScreenValue == 0) {
                RaiseUpWakeService.this.mFrontScreenFlipRaiseUpTs = System.currentTimeMillis();
                if (RaiseUpWakeService.mFrontProximityValue == 5) {
                    raiseupWakeupSystem();
                }
            }
        }

        private void handerTrueBackRaiseUpEvent(SensorEvent event) {
            if (RaiseUpWakeService.mRaiseupType == event.sensor.getType() && RaiseUpWakeService.mRaiseUpValue == 2) {
                RaiseUpWakeService.this.mBackScreenRaiseUpTs = System.currentTimeMillis();
                if (RaiseUpWakeService.mBackProximityValue == 5) {
                    if (RaiseUpWakeService.mSmartScreenValue == 1) {
                        handleRequestRaiseUpWake(1);
                    } else if (RaiseUpWakeService.mSmartScreenValue == 4096) {
                        raiseupWakeupSystem();
                    }
                }
            }
        }

        private void handerTrueBackFlipRaiseUpEvent(SensorEvent event) {
            if (RaiseUpWakeService.mRaiseupType == event.sensor.getType() && RaiseUpWakeService.mRaiseUpValue == 4 && RaiseUpWakeService.mSmartScreenValue == 4096) {
                RaiseUpWakeService.this.mBackScreenFlipRaiseUpTs = System.currentTimeMillis();
                if (RaiseUpWakeService.mBackProximityValue == 5) {
                    raiseupWakeupSystem();
                }
            }
        }

        private void handlerTrueRaiseUpEvent(SensorEvent event) {
            if (RaiseUpWakeService.mRaiseupType == event.sensor.getType()) {
                RaiseUpWakeService.mRaiseUpValue = (int) event.values[0];
                VLog.d(RaiseUpWakeService.TAG, "current raseup value " + event.values[0] + "front proximity state " + RaiseUpWakeService.mFrontProximityValue + " back proximity state " + RaiseUpWakeService.mBackProximityValue + " mSmartScreenValue " + RaiseUpWakeService.mSmartScreenValue);
            }
            handerTrueFrontRaiseUpEvent(event);
            handerTrueFrontFlipRaiseUpEvent(event);
            handerTrueBackRaiseUpEvent(event);
            handerTrueBackFlipRaiseUpEvent(event);
        }

        private void handleDoubleScreenRaiseUp(SensorEvent event) {
            handleProximityIssue4RaiseUp(event);
            handlerTrueRaiseUpEvent(event);
        }

        private void handleRaiseUp(SensorEvent event) {
            if (event.sensor.getType() == RaiseUpWakeService.mHallType) {
                if (((int) event.values[0]) == 0) {
                    RaiseUpWakeService.mHallState = true;
                    return;
                } else {
                    RaiseUpWakeService.mHallState = false;
                    return;
                }
            }
            if (event.sensor.getType() == RaiseUpWakeService.mRaiseupType) {
                if (((int) event.values[0]) == 1) {
                    try {
                        RaiseUpWakeService.this.mWakeupHandler.sendEmptyMessage(9);
                    } catch (Exception e) {
                        VLog.e(RaiseUpWakeService.TAG, "send msg error.");
                    }
                }
                VLog.d(RaiseUpWakeService.TAG, "raiseup value " + event.values[0] + " current prox status " + RaiseUpWakeService.logic_value);
                if (event.values[0] == 1.0f && RaiseUpWakeService.logic_value == 0) {
                    RaiseUpWakeService.this.mraiseup_event_ts = System.currentTimeMillis();
                }
                if (event.values[0] == 1.0f && RaiseUpWakeService.logic_value == 1) {
                    raiseupWakeupSystem();
                    return;
                }
                if (event.values[0] != 9.0f || !RaiseUpWakeService.this.raiseup_SDC) {
                    if (event.values[0] == 2.0f && !RaiseUpWakeService.this.isRaiseupDriger && RaiseUpWakeService.this.raiseup_SDC) {
                        VLog.d(RaiseUpWakeService.TAG, "Raiseup quicklyRecognition raiseup value " + event.values[0]);
                        return;
                    }
                    return;
                }
                if (event.values[2] == 1.0f) {
                    RaiseUpWakeService.this.isAccWorking = true;
                    RaiseUpWakeService.this.start_acc = SystemClock.elapsedRealtime();
                    VLog.d(RaiseUpWakeService.TAG, "RaiseupACC enable. time is " + RaiseUpWakeService.this.start_acc + " raiseup value " + event.values[0] + " " + event.values[2]);
                    return;
                } else {
                    if (event.values[2] == 0.0f) {
                        RaiseUpWakeService.this.stop_acc = SystemClock.elapsedRealtime();
                        VLog.d(RaiseUpWakeService.TAG, "RaiseupACC dsiable. time is " + RaiseUpWakeService.this.stop_acc + " raiseup value " + event.values[0] + " " + event.values[2]);
                        if (RaiseUpWakeService.this.isAccWorking) {
                            RaiseUpWakeService.this.accWorkingTimeCount = RaiseUpWakeService.this.stop_acc - RaiseUpWakeService.this.start_acc;
                            VLog.d(RaiseUpWakeService.TAG, "RaiseupclACC accWorkingTimeCount is " + RaiseUpWakeService.this.accWorkingTimeCount);
                            RaiseUpWakeService.this.isAccWorking = false;
                            return;
                        }
                        return;
                    }
                    return;
                }
            }
            if (event.sensor.getType() == 8) {
                long current_ts = System.currentTimeMillis();
                if (RaiseUpWakeService.logic_value == 0 && event.values[0] > 0.0f && current_ts - RaiseUpWakeService.this.mraiseup_event_ts < 100) {
                    VLog.d(RaiseUpWakeService.TAG, "new prox status " + event.values[0] + " current prox status " + RaiseUpWakeService.logic_value);
                    RaiseUpWakeService.this.mraiseup_event_ts = 0L;
                    raiseupWakeupSystem();
                }
                RaiseUpWakeService.logic_value = event.values[0] <= 0.0f ? 0 : 1;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if (BrightnessImpl.isDoubleScreen()) {
                handleDoubleScreenRaiseUp(event);
            } else {
                handleRaiseUp(event);
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }

        private void raiseupWakeupSystem() {
            if (BrightnessConfig.isPad() && RaiseUpWakeService.mHallState) {
                VLog.d(RaiseUpWakeService.TAG, "hallState is true, not wake up");
                return;
            }
            if (RaiseUpWakeService.this.raiseup_SDC) {
                VLog.d(RaiseUpWakeService.TAG, "RaiseupMSG_RAISEUP_DET_TRIGER");
                RaiseUpWakeService.this.isRaiseupDriger = true;
            }
            if (RaiseUpWakeService.this.mServiceHandler != null) {
                synchronized (RaiseUpWakeService.mObjectLock) {
                    if (!RaiseUpWakeService.this.mHasNotify) {
                        VLog.d(RaiseUpWakeService.TAG, "onSensorChanged delay awake up mHasNotify = " + RaiseUpWakeService.this.mHasNotify + ", mFaceUnlockEnable = " + RaiseUpWakeService.this.mFaceUnlockEnable + ", mFaceUnlockWhenScreenOn = " + RaiseUpWakeService.this.mFaceUnlockWhenScreenOn);
                        RaiseUpWakeService.this.mHasNotify = true;
                        if (RaiseUpWakeService.this.mFaceUnlockEnable && RaiseUpWakeService.this.mFaceUnlockWhenScreenOn) {
                            if (RaiseUpWakeService.this.mWakeupHandler != null) {
                                RaiseUpWakeService.this.mWakeupHandler.sendEmptyMessageDelayed(7, 200L);
                            } else {
                                VLog.e(RaiseUpWakeService.TAG, "mWakeupHandler is null, unable to wakeup");
                            }
                        } else if (RaiseUpWakeService.this.mWakeupHandler != null) {
                            RaiseUpWakeService.this.mWakeupHandler.sendEmptyMessage(7);
                        } else {
                            VLog.e(RaiseUpWakeService.TAG, "mWakeupHandler is null, can not wakeup");
                        }
                    }
                }
            }
        }
    }

    private class RaiseUpWakeServiceHandler extends Handler {
        public RaiseUpWakeServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    VLog.d(RaiseUpWakeService.TAG, "MSG_RAISEUP_DET_START");
                    return;
                case 2:
                    VLog.d(RaiseUpWakeService.TAG, "MSG_RAISEUP_DET_STOP");
                    return;
                case 3:
                    Message smsg = Message.obtain();
                    smsg.what = 16;
                    Integer IntegerActionType = new Integer(25);
                    smsg.obj = IntegerActionType;
                    synchronized (RaiseUpWakeService.mObjectLock) {
                        if (RaiseUpWakeService.this.mCallBackHandler != null) {
                            RaiseUpWakeService.this.mCallBackHandler.sendMessage(smsg);
                        }
                        if (RaiseUpWakeService.this.mServiceHandler != null) {
                            VLog.d(RaiseUpWakeService.TAG, "MSG_RAISEUP_STOP_RAISEUP_DET");
                            RaiseUpWakeService.this.mServiceHandler.removeMessages(4);
                            RaiseUpWakeService.this.mServiceHandler.sendEmptyMessage(4);
                        }
                    }
                    VLog.d(RaiseUpWakeService.TAG, "MSG_RAISEUP_DET_TRIGER");
                    return;
                case 4:
                    SystemProperties.get("ro.product.model.bbk", (String) null);
                    if (RaiseUpWakeService.this.mSensorManager != null && RaiseUpWakeService.this.raiseupRegistered) {
                        RaiseUpWakeService.this.mSensorManager.unregisterListener(RaiseUpWakeService.this.mRaiseupListener);
                        RaiseUpWakeService.this.raiseupRegistered = false;
                    }
                    VLog.d(RaiseUpWakeService.TAG, "MSG_RAISEUP_STOP_RAISEUP_DET");
                    return;
                case 5:
                case 6:
                default:
                    return;
                case 7:
                    RaiseUpWakeService.this.handleWakeup();
                    return;
            }
        }
    }

    public static RaiseUpWakeService getInstance() {
        return mSingleRaiseUpWakeService;
    }

    private RaiseUpWakeService() {
        this.mRaiseupListener = new MotionSensorEventListener();
        if (BrightnessImpl.isDoubleScreen()) {
            this.mBackProxListener = new MotionSensorEventListener();
            this.mFrontProxListener = new MotionSensorEventListener();
        } else {
            this.mProxListener = new MotionSensorEventListener();
            this.mHallListener = new MotionSensorEventListener();
        }
    }

    private static int getTypeRaiseupDetectValue() throws NoSuchFieldException, ClassNotFoundException {
        try {
            Class<?> sensorClass = Class.forName("android.hardware.Sensor");
            Field field = sensorClass.getDeclaredField("TYPE_RAISEUP_DETECT");
            return field.getInt(sensorClass);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    private static int getFrontProximityType() throws NoSuchFieldException, ClassNotFoundException {
        try {
            Class<?> sensorClass = Class.forName("android.hardware.Sensor");
            Field field = sensorClass.getDeclaredField("TYPE_PROXIMITYFRONT");
            return field.getInt(sensorClass);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    private static int getBackProximityType() throws NoSuchFieldException, ClassNotFoundException {
        try {
            Class<?> sensorClass = Class.forName("android.hardware.Sensor");
            Field field = sensorClass.getDeclaredField("TYPE_PROXIMITY_B");
            return field.getInt(sensorClass);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService RaiseupwakeService");
        if (this.raiseup_SDC) {
            VLog.d(TAG, "RaiseupstartMotionRecognitionService RaiseupwakeService");
        }
        if (!this.isRaiseUpWakeWorking) {
            this.mContext = context;
            this.isRaiseUpWakeWorking = true;
            if (this.raiseup_SDC) {
                this.accWorkingTimeCount = 0L;
                this.isRaiseupDriger = false;
            }
            this.mContentRv = this.mContext.getContentResolver();
            this.mCallBackHandler = handler;
            this.mServiceHandler = new RaiseUpWakeServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            this.pm = (PowerManager) this.mContext.getSystemService("power");
            this.mAWakeLock = this.pm.newWakeLock(805306394, TAG);
            if (this.mSensorManager != null) {
                mRaiseupType = getTypeRaiseupDetectValue();
                VLog.i(TAG, "raiseup type = " + mRaiseupType);
                if (mRaiseupType > 0) {
                    this.mSensorManager.registerListener(this.mRaiseupListener, this.mSensorManager.getDefaultSensor(mRaiseupType), 500000);
                    this.raiseupRegistered = true;
                } else {
                    VLog.e(TAG, "error raiseup type is not right ! type = " + mRaiseupType);
                    return false;
                }
            }
            if (BrightnessImpl.isDoubleScreen()) {
                mBackProximityType = getBackProximityType();
                if (mBackProximityType > 0 && this.mSensorManager != null) {
                    this.mSensorManager.registerListener(this.mBackProxListener, this.mSensorManager.getDefaultSensor(mBackProximityType), 500000);
                }
                mFrontProximityType = getFrontProximityType();
                if (mFrontProximityType > 0 && this.mSensorManager != null) {
                    this.mSensorManager.registerListener(this.mFrontProxListener, this.mSensorManager.getDefaultSensor(mFrontProximityType), 500000);
                }
                if (this.mSensorManager != null) {
                    this.mRaiseUpDisplayManager = (MultiDisplayManager) this.mContext.getSystemService(VTouchLiveTextManager.Constants.MULTIDISPLAY_SERVICE);
                }
            } else if (this.mSensorManager != null) {
                this.mSensorManager.registerListener(this.mProxListener, this.mSensorManager.getDefaultSensor(8), 500000);
                this.mSensorManager.registerListener(this.mHallListener, this.mSensorManager.getDefaultSensor(mHallType), 500000);
            }
            updateFaceUnlock();
            this.mFaceUnlockObserver = new ContentObserver(handler) { // from class: com.vivo.services.motion.RaiseUpWakeService.2
                @Override // android.database.ContentObserver
                public void onChange(boolean selfChange, Uri uri) {
                    if (Settings.System.getUriFor(RaiseUpWakeService.FACEUNLOCK_ENABLED).equals(uri)) {
                        if (RaiseUpWakeService.this.mContentRv != null) {
                            RaiseUpWakeService.this.mFaceUnlockEnable = Settings.System.getInt(RaiseUpWakeService.this.mContentRv, RaiseUpWakeService.FACEUNLOCK_ENABLED, 0) == 1;
                        } else {
                            RaiseUpWakeService.this.mFaceUnlockEnable = false;
                        }
                    } else if (Settings.System.getUriFor(RaiseUpWakeService.FACEUNLOCK_START_WHEN_SCREENON).equals(uri)) {
                        if (RaiseUpWakeService.this.mContentRv != null) {
                            RaiseUpWakeService.this.mFaceUnlockWhenScreenOn = Settings.System.getInt(RaiseUpWakeService.this.mContentRv, RaiseUpWakeService.FACEUNLOCK_START_WHEN_SCREENON, 1) == 1;
                        } else {
                            RaiseUpWakeService.this.mFaceUnlockWhenScreenOn = false;
                        }
                    }
                    VLog.d(RaiseUpWakeService.TAG, "face unlock state is faceunlock enable :" + RaiseUpWakeService.this.mFaceUnlockEnable + ", unlock when screenon = " + RaiseUpWakeService.this.mFaceUnlockWhenScreenOn);
                }
            };
            if (this.mContentRv != null) {
                this.mContentRv.registerContentObserver(Settings.System.getUriFor(FACEUNLOCK_ENABLED), true, this.mFaceUnlockObserver);
                this.mContentRv.registerContentObserver(Settings.System.getUriFor(FACEUNLOCK_START_WHEN_SCREENON), true, this.mFaceUnlockObserver);
            }
        }
        Message msg = Message.obtain();
        msg.what = 1;
        if (this.mServiceHandler != null) {
            this.mServiceHandler.sendMessage(msg);
        }
        this.mWakeupThread = new HandlerThread("raiseup_wakeup");
        this.mWakeupThread.start();
        this.mWakeupHandler = new Handler(this.mWakeupThread.getLooper()) { // from class: com.vivo.services.motion.RaiseUpWakeService.3
            @Override // android.os.Handler
            public void handleMessage(Message msg2) {
                VLog.d(RaiseUpWakeService.TAG, "mWakeupThread start " + msg2.what);
                switch (msg2.what) {
                    case 7:
                        RaiseUpWakeService.this.handleWakeup();
                        break;
                    case 8:
                        RaiseUpWakeService.this.notifyRaiseupDC(0);
                        break;
                    case 9:
                        RaiseUpWakeService.this.notifyRaiseupDC(1);
                        break;
                }
                VLog.d(RaiseUpWakeService.TAG, "mWakeupThread end " + msg2.what);
            }
        };
        this.mHasNotify = false;
        if (BrightnessImpl.isDoubleScreen()) {
            if (context != null) {
                this.mSmartScreenResolver = context.getContentResolver();
            }
            if (this.mSmartScreenResolver != null) {
                this.mSmartScreenResolver.registerContentObserver(Settings.System.getUriFor(DUAL_SCREEN_BRIGHTNESS_MODE), true, this.mSmartScreenContenObserver);
                try {
                    int defaultSetting = Settings.System.getIntForUser(this.mSmartScreenResolver, DUAL_SCREEN_BRIGHTNESS_MODE, 1, -2);
                    mSmartScreenValue = defaultSetting;
                } catch (SQLiteException e) {
                    e.printStackTrace();
                }
            }
        }
        this.mWakeupHandler.sendEmptyMessage(8);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyRaiseupDC(int value) {
        try {
            if (this.mContext != null) {
                Settings.System.putInt(this.mContext.getContentResolver(), "sdc_motion_raiseup", value);
            }
        } catch (Exception e) {
            VLog.e(TAG, "notifyRaiseupDC fail = " + e);
        }
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean stopMotionRecognitionService() {
        Message msg = Message.obtain();
        msg.what = 2;
        if (this.mServiceHandler != null) {
            this.mServiceHandler.sendMessage(msg);
        }
        VLog.d(TAG, "stopMotionRecognitionService " + this.isRaiseUpWakeWorking);
        if (this.raiseup_SDC) {
            VLog.d(TAG, "RaiseupstopMotionRecognitionService " + this.isRaiseUpWakeWorking);
        }
        if (this.isRaiseUpWakeWorking) {
            this.isRaiseUpWakeWorking = false;
            this.mServiceHandler.removeMessages(4);
            synchronized (mObjectLock) {
                this.mCallBackHandler = null;
                this.mServiceHandler = null;
            }
            if (this.mFaceUnlockObserver != null && this.mContentRv != null) {
                this.mContentRv.unregisterContentObserver(this.mFaceUnlockObserver);
            }
            this.mFaceUnlockObserver = null;
            if (this.mSensorManager != null) {
                if (this.raiseupRegistered) {
                    this.mSensorManager.unregisterListener(this.mRaiseupListener);
                    this.raiseupRegistered = false;
                }
                if (this.raiseup_SDC) {
                    this.stop_acc = SystemClock.elapsedRealtime();
                    VLog.d(TAG, "RaiseupACC dsiable. time is " + this.stop_acc + " raiseupRegistered " + this.raiseupRegistered);
                    if (this.isAccWorking) {
                        this.accWorkingTimeCount = this.stop_acc - this.start_acc;
                        VLog.d(TAG, "RaiseupACC accWorkingTimeCount is " + this.accWorkingTimeCount);
                        this.isAccWorking = false;
                    }
                }
                if (BrightnessImpl.isDoubleScreen()) {
                    if (this.mSensorManager != null) {
                        this.mSensorManager.unregisterListener(this.mBackProxListener);
                        this.mSensorManager.unregisterListener(this.mFrontProxListener);
                    }
                    this.mBackScreenRaiseUpTs = 0L;
                    this.mFrontScreenRaiseUpTs = 0L;
                    mFrontProximityValue = 0;
                    mBackProximityValue = 0;
                    mRaiseUpValue = 0;
                    this.mBackScreenFlipRaiseUpTs = 0L;
                    this.mFrontScreenFlipRaiseUpTs = 0L;
                    if (this.mRaiseUpDisplayManager != null) {
                        this.mRaiseUpDisplayManager = null;
                    }
                    this.mSmartScreenResolver.unregisterContentObserver(this.mSmartScreenContenObserver);
                    this.mSmartScreenResolver = null;
                    mSmartScreenValue = 1;
                } else {
                    this.mSensorManager.unregisterListener(this.mProxListener);
                    this.mSensorManager.unregisterListener(this.mHallListener);
                }
            }
            this.mHasNotify = false;
            if (this.mWakeupHandler != null) {
                this.mWakeupHandler.removeMessages(7);
            }
            if (this.mWakeupThread != null) {
                this.mWakeupThread.quitSafely();
            }
            this.mWakeupHandler = null;
            this.mWakeupThread = null;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleWakeup() {
        VLog.d(TAG, "handleWakeup send MSG_RAISEUP_DET_TRIGER");
        this.mHasNotify = false;
        synchronized (mObjectLock) {
            if (this.mServiceHandler != null) {
                this.mServiceHandler.sendEmptyMessage(3);
            }
        }
        VLog.d(TAG, "handleWakeup");
        this.mAWakeLock.acquire(1000L);
        if (this.mSensorManager != null && this.raiseupRegistered) {
            this.mSensorManager.unregisterListener(this.mRaiseupListener);
            this.raiseupRegistered = false;
        }
    }

    private void updateFaceUnlock() {
        if (this.mContext == null || this.mContentRv == null) {
            return;
        }
        VLog.d(TAG, "RAISEUP_SETTING_NAME raiseupSettingInit is " + raiseupSettingInit);
        if (!raiseupSettingInit) {
            raiseupSettingInit = true;
            this.isRaiseupSettingInit = Settings.System.getInt(this.mContentRv, RAISEUP_SETTING_NAME, 0) == 0;
            if (this.isRaiseupSettingInit) {
                Settings.System.putInt(this.mContentRv, RAISEUP_SETTING_NAME, 0);
                VLog.d(TAG, "RAISEUP_SETTING_NAME value is " + Settings.System.getInt(this.mContentRv, RAISEUP_SETTING_NAME, 1));
            }
        }
        this.mFaceUnlockEnable = Settings.System.getInt(this.mContentRv, FACEUNLOCK_ENABLED, 0) == 1;
        this.mFaceUnlockWhenScreenOn = Settings.System.getInt(this.mContentRv, FACEUNLOCK_START_WHEN_SCREENON, 1) == 1;
        VLog.d(TAG, "face unlock state is faceunlock enable :" + this.mFaceUnlockEnable + ", unlock when screenon = " + this.mFaceUnlockWhenScreenOn);
    }
}
