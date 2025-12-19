package com.vivo.sensor.SDC;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.UserHandle;
import android.view.KeyEvent;
import com.vivo.sensor.SDC.brightness.scene.BrightnessInfo;
import com.vivo.sensor.SDC.brightness.scene.MultiMode;
import com.vivo.sensor.SDC.brightness.scene.SceneBrightnessImpl;
import com.vivo.sensor.SDC.brightness.time.luxbrightness.LuxBrightnessImpl;
import com.vivo.sensor.SDC.brightness.time.mutimode.MutiModeImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.DataBaseManager;
import com.vivo.sensor.SDC.common.ListenBlueTooth;
import com.vivo.sensor.SDC.common.WifiState;
import com.vivo.sensor.SDC.fold.combination.FoldingForm;
import com.vivo.sensor.SDC.fold.single.SingleFoldImpl;
import com.vivo.sensor.SDC.mag.SceneDisturb;
import com.vivo.sensor.SDC.mems.drop.DropDepth;
import com.vivo.sensor.SDC.motion.MotionData;
import com.vivo.sensor.SDC.popup.PopupVibrate;
import com.vivo.sensor.SDC.proximity.anti.AntiProxStatus;
import com.vivo.sensor.SDC.proximity.call.ProximityException;
import com.vivo.sensor.SDC.proximity.cover.ProxCover;
import com.vivo.sensor.SDC.proximity.scene.ProxSceneInfo;
import com.vivo.sensor.SDC.sar.SarStatus;
import com.vivo.sensor.SDC.shake.AppJump;
import com.vivo.sensor.SDC.snslogger.LoggerManager;
import com.vivo.sensor.SDC.snslogger.gyro.GameGyroSettings;
import com.vivo.sensor.SDC.stability.SensorAlive;
import com.vivo.sensor.SDC.stability.SensorHubCrash;
import com.vivo.sensor.SDC.stability.SensorWakeTime;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.common.RoBuild;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes.dex */
public class SDCImpl {
    private static final String ACTION_DAY_END_CLOCK_TIMER = "android.intent.action.auto_bright.day.end";
    private static final String ACTION_DAY_START_CLOCK_TIMER = "android.intent.action.auto_bright.day.start";
    private static final String ACTION_GESTURE_END = "com.vivo.upslide.intent.action.GESTURE_END";
    private static final String ACTION_LOCKED_BOOT_COMPLETED = "android.intent.action.LOCKED_BOOT_COMPLETED";
    private static final String ACTION_OPTIMIZE_SILENT_RECORD_CLOCK_TIMER = "android.intent.action.auto_curve.optimized";
    private static final String INTENT_SDC_EIGHT_CLOCK = "android.intent.action.sdc.eight";
    private static final String INTENT_SDC_NIGHT_CLOCK = "android.intent.action.sdc.night";
    private static final String INTENT_SDC_NINE_CLOCK = "android.intent.action.sdc.nine";
    private static final int MSG_REGISTER_BROADCAST = 1;
    private static final int POLICY_BRIGHT = 3;
    private static final int POLICY_DIM = 2;
    private static final int POLICY_DOZE = 1;
    private static final int POLICY_OFF = 0;
    private static final String TAG = "SDCImpl";
    private static HandlerThread mThread;
    private static SDCImpl sInstance = null;
    private AntiProxStatus mAntiProxStatus;
    private AppJump mAppJump;
    private Context mContext;
    private DropDepth mDropDepth;
    private SDCImplHandler mHandler;
    private LoggerManager mLoggerManager;
    private LuxBrightnessImpl mLuxBrightnessImpl;
    private SceneDisturb mMagDisturb;
    private DataBaseManager mModeManager;
    private MotionData mMotionData;
    private MultiMode mMultiMode;
    private MutiModeImpl mMutiModeImpl;
    private PopupVibrate mPopupVibrate;
    private ProxCover mProxCover;
    private ProxSceneInfo mProxSceneInfo;
    private ProximityException mProximityException;
    private SarStatus mSarStatus;
    private SceneBrightnessImpl mSceneBrightnessImpl;
    private GameGyroSettings mSdcGameGyroSettings;
    private SensorAlive mSensorAlive;
    private SensorHubCrash mSensorHubCrash;
    private SensorWakeTime mSensorWakeTime;
    private SingleFoldImpl mSingleFoldImpl;
    private final BroadcastReceiver mBroadcastReceiver = new SDCImplReceiver();
    private IntentFilter mIntentFilter = null;
    private int mCurDisplayState = 0;

    public static SDCImpl getInstance(Context context) {
        if (!RoBuild.isReportBuiredPoint() || context == null) {
            return null;
        }
        if (sInstance == null) {
            synchronized (SDCImpl.class) {
                if (sInstance == null) {
                    sInstance = new SDCImpl(context);
                }
            }
        }
        return sInstance;
    }

    private SDCImpl(Context context) {
        this.mHandler = null;
        this.mContext = context;
        mThread = new HandlerThread(TAG);
        mThread.start();
        this.mHandler = new SDCImplHandler(mThread.getLooper());
        this.mModeManager = DataBaseManager.getInstance(this.mContext);
        this.mSceneBrightnessImpl = SceneBrightnessImpl.getInstance(this.mContext);
        this.mLuxBrightnessImpl = LuxBrightnessImpl.getInstance(this.mContext);
        this.mMutiModeImpl = MutiModeImpl.getInstance(this.mContext);
        this.mDropDepth = DropDepth.getInstance(this.mContext);
        this.mSensorHubCrash = SensorHubCrash.getInstance(this.mContext);
        this.mSensorWakeTime = SensorWakeTime.getInstance(this.mContext);
        this.mProximityException = ProximityException.getInstance(this.mContext);
        this.mLoggerManager = LoggerManager.getInstance(this.mContext);
        this.mPopupVibrate = PopupVibrate.getInstance(this.mContext);
        this.mMotionData = MotionData.getInstance(this.mContext);
        this.mProxCover = ProxCover.getInstance(this.mContext);
        this.mAntiProxStatus = AntiProxStatus.getInstance(this.mContext);
        this.mSensorAlive = SensorAlive.getInstance(this.mContext);
        this.mMagDisturb = SceneDisturb.getInstance(this.mContext);
        if (CommonInfo.isFoldDevice()) {
            this.mSingleFoldImpl = SingleFoldImpl.getInstance(this.mContext);
        }
        this.mAppJump = AppJump.getInstance(this.mContext);
        this.mSarStatus = new SarStatus(this.mContext);
        this.mMultiMode = MultiMode.getInstance(this.mContext);
        this.mProxSceneInfo = ProxSceneInfo.getInstance(this.mContext);
        this.mSdcGameGyroSettings = GameGyroSettings.getInstance(this.mContext);
        this.mHandler.sendEmptyMessage(1);
    }

    public static HandlerThread getThread() {
        return mThread;
    }

    public void onProximityLockChanged(int flags, String tag, String packageName, boolean acquired) {
        if ((flags & 32) != 0) {
            this.mProxSceneInfo.onProximityLockChanged(tag, packageName, acquired);
            if ("ProximitySensorManager".equals(tag)) {
                this.mProximityException.onChangeWakeLock(acquired);
                this.mAntiProxStatus.onChangeWakeLock(acquired);
            }
        }
    }

    public void onChangeWechatLock(int flags, String tag, boolean acquired, int lockHashCode) {
        if (tag != null && tag.contains("wechat") && (flags & 32) != 0) {
            this.mProximityException.onChangeWechatLock(lockHashCode, acquired);
        }
    }

    public void onWakeupKeyPressd(String key) {
    }

    public void onGotoSleep(int reason) {
        this.mProximityException.onGotoSleep(reason);
    }

    public void onPhoneStateChanged(int state) {
        CommonInfo.setCallingState(state);
        this.mProximityException.onPhoneStateChanged(state);
        this.mMotionData.onPhoneStateChanged(state);
    }

    public void onForegroundActivitiesChanged(String prePkg, String pkg, String type, String subType) {
        this.mProximityException.onForegroundActivitiesChanged(pkg);
        if (this.mSingleFoldImpl != null) {
            this.mSingleFoldImpl.onForegroundActivitiesChanged(pkg);
        }
        CommonInfo.onForegroundActivitiesChanged(prePkg, pkg, type, subType);
        this.mSceneBrightnessImpl.onForegroundActivitiesChanged();
        this.mLoggerManager.onForegroundActivitiesChanged(pkg);
        this.mAppJump.onForegroundActivitiesChanged(prePkg, pkg);
        this.mSdcGameGyroSettings.notifyCurrentForegroundPkg(pkg);
    }

    public void notifyBrightEvent(Map params) {
        this.mSceneBrightnessImpl.notifyBrightnessFloatChanged(params);
    }

    public void notifyNewLux(int finalLux, int originLux, boolean waitFirstLux, int cctLux) {
        this.mLuxBrightnessImpl.notifyNewLux(finalLux, originLux, waitFirstLux, cctLux);
        this.mSceneBrightnessImpl.notifyNewLux(finalLux);
    }

    public static void setMotionStatus(int motion) {
        BrightnessInfo.setMotionStatus(motion);
    }

    public void notifyStayStatus(int stay) {
        if (BrightnessInfo.getStayStatus() != stay && this.mMultiMode != null) {
            if (stay == 0) {
                this.mMultiMode.notifyModeChanged(85);
            } else if (stay == 1) {
                this.mMultiMode.notifyModeChanged(84);
            }
        }
        BrightnessInfo.setStayStatus(stay);
    }

    public void notifyLightSensorEnable(boolean enable) {
        this.mLuxBrightnessImpl.notifyLightSensorEnable(enable);
        if (!enable) {
            this.mSceneBrightnessImpl.notifyNewLux(-1);
        }
    }

    public void notifyBrightnessFromWindowManager(float initialBrightness, float actualBrightness) {
        this.mSceneBrightnessImpl.notifyBrightnessFromWindowManager(initialBrightness, actualBrightness);
    }

    public void setSystemControllerStatus(boolean isSystemController) {
        BrightnessInfo.setSystemControllerStatus(isSystemController);
    }

    public void notifyWindowPkg(String pkg) {
        BrightnessInfo.setWindowPkg(pkg);
    }

    public void gatherPopupVibCounts(int type) {
        this.mPopupVibrate.gatherCounts(type);
    }

    public void notifyAutoAdjustEnd() {
        this.mSceneBrightnessImpl.notifyAutoAdjustEnd();
    }

    public void notifyAnimateStatus(boolean animating, int rate) {
        BrightnessInfo.setAnimateStatus(animating, rate);
    }

    public void notifyChangeUpDownLux(int upLux, int downLux, int changeLux) {
        BrightnessInfo.setChangeUpDownLux(upLux, downLux, changeLux);
    }

    public void notifyChangeBrightnessLux(int changeOriginLux, int changeCCtLux) {
        BrightnessInfo.setChangeBrightnessLux(changeOriginLux, changeCCtLux);
    }

    public void notifyBrightnessChanged(int br255, int lcm, int nit) {
        this.mLuxBrightnessImpl.notifyBrightnessChanged(nit);
    }

    public void notifyAdjustBrightness(int lastLcm, int lcm, int lastNit, int nit, int rate, int reason) {
        this.mSceneBrightnessImpl.notifyAdjustBrightness(lastLcm, lcm, lastNit, nit, rate, reason);
    }

    public void notifySmartCalling() {
        this.mMotionData.notifySmartCalling();
    }

    public void notifyProxType(int type) {
        this.mSensorAlive.notifyProxType(type);
    }

    public void notifySceneStatus(boolean modified, boolean proximity) {
        BrightnessInfo.setSceneStatus(modified, proximity);
    }

    public void notifyOrientation(int portrait) {
        CommonInfo.setScreenOrientation(portrait);
    }

    public void notifyOptimized() {
        this.mMutiModeImpl.notifyOptimized();
    }

    public void notifyOptimizedParam(int lux, int preAlgoInt, int algoInt) {
        int preLcm = CurveConfig.algoInt2Lcm(preAlgoInt);
        int preNit = (int) CurveConfig.lcm2nit(preLcm);
        int lcm = CurveConfig.algoInt2Lcm(algoInt);
        int nit = (int) CurveConfig.lcm2nit(lcm);
        this.mSceneBrightnessImpl.notifyOptimizedParam(lux, preLcm, lcm, preNit, nit);
    }

    public void setOptimizedType(int optimizedType) {
        BrightnessInfo.setOptimizedType(optimizedType);
    }

    public void notifySarCaliOffset(int sartype, int caliType, int offset0, int offset1, int offset2) {
        this.mSarStatus.notifySarCaliOffset(sartype, caliType, offset0, offset1, offset2);
    }

    public void notifyRegisterSarFailed(int sartype) {
        this.mSarStatus.notifyRegisterSarFailed(sartype);
    }

    public void notifyCameraLightOpen() {
        this.mMutiModeImpl.notifyCameraLightOpen();
    }

    public void notifySdcReset(int time) {
        switch (time) {
            case 7:
                this.mMutiModeImpl.notifySdcReset();
                this.mLuxBrightnessImpl.notifySdcReset();
                break;
            case 9:
                this.mSensorHubCrash.notifySdcReset();
                this.mAntiProxStatus.notifySdcReset();
                if (this.mSingleFoldImpl != null) {
                    this.mSingleFoldImpl.notifySdcReset();
                }
                this.mSarStatus.notifySdcReset();
                break;
            case 20:
                this.mMotionData.notifySdcReset();
                this.mProximityException.notifySdcReset();
                break;
        }
    }

    public void antiProxStateChanged(int status) {
        this.mAntiProxStatus.antiProxStateChanged(status);
    }

    public void antiBlockWakeup(boolean enter, boolean blocked) {
        this.mAntiProxStatus.antiBlockWakeup(enter, blocked);
    }

    public void notifyChargeState(int chargeState) {
        this.mMagDisturb.notifyChargeState(chargeState);
    }

    public void notifySensorActiveInfo(int type, int enable) {
        this.mAppJump.notifySensorActiveInfo(type, enable);
        this.mMagDisturb.notifySensorActiveInfo(type, enable);
    }

    public void notifySensorRegisterInfo(String pkg, int type, int enable) {
        this.mMagDisturb.notifySensorRegisterInfo(pkg, type, enable);
        if (this.mSingleFoldImpl != null) {
            this.mSingleFoldImpl.notifySensorRegisterInfo(pkg, type, enable);
        }
        this.mAppJump.notifySensorRegisterInfo(pkg, type, enable);
    }

    public void notifyWalkStatus(int status) {
        this.mMagDisturb.notifyWalkStatus(status);
    }

    public void notifyGpsSpeed(float speed) {
        this.mMagDisturb.notifyGpsSpeed(speed);
    }

    public void notifyDevicestate(int state) {
        CommonInfo.setDeviceState(state);
        int foldState = -1;
        if (state == 0 || state == 101 || state == 102 || state == 103 || state == 104 || state == 105 || state == 106) {
            foldState = 0;
        } else if (state == 1 || state == 100) {
            foldState = 1;
        }
        if (CommonInfo.getFoldState() != foldState) {
            CommonInfo.setFoldState(foldState);
            FoldingForm.getInstance(this.mContext).updateFoldingForm();
            this.mMagDisturb.notifyFoldStateChanged();
            if (this.mSingleFoldImpl != null) {
                this.mSingleFoldImpl.notifyFoldState(foldState);
            }
        }
    }

    public void notifyWakeUpReason(int wakeUpReason) {
        CommonInfo.setWakeUpReason(wakeUpReason);
    }

    public void setPreAutoBrightness() {
        BrightnessInfo.setPreAutoBrightness();
    }

    public int getPreAutoLcm() {
        return BrightnessInfo.getPreAutoLcm();
    }

    public int getLastLcmBrightness() {
        return BrightnessInfo.getLastLcmBrightness();
    }

    public void setSmallWindowMode(int smallWindow) {
        this.mSceneBrightnessImpl.setSmallWindowMode(smallWindow);
    }

    public void notifyBrightnessChanged(String pkg) {
        this.mSceneBrightnessImpl.notifyBrightnessChanged(pkg);
    }

    public void notifyAudioTrackPkg(String pkg) {
        CommonInfo.notifyAudioTrackPkg(pkg);
        this.mProximityException.notifyAudioTrackPkg(pkg);
    }

    public void notifyAudioState(int device, int state) {
        CommonInfo.notifyAudioState(device, state);
        this.mProximityException.notifyAudioState(device, state);
        this.mProxSceneInfo.notifyAudioState(device, state);
    }

    public void notifyRealHardwareBrightness(int br) {
        this.mSceneBrightnessImpl.notifyRealHardwareBrightness(br);
    }

    public void notifyHBMState(boolean state) {
        this.mSceneBrightnessImpl.notifyHBMState(state);
    }

    public void notifyTouchHappened() {
        this.mAppJump.notifyTouchHappened();
    }

    public void notifyHolsterHallState(int state) {
        if (CommonInfo.getHolsterHallState() != state) {
            if (this.mSingleFoldImpl != null) {
                this.mSingleFoldImpl.notifyHolsterHallState(state);
            }
            CommonInfo.setHolsterHallState(state);
            FoldingForm.getInstance(this.mContext).updateFoldingForm();
            this.mMagDisturb.notifyHolsterHallStateChanged();
        }
    }

    public void notifyDisplayState(int state) {
        int state2 = state != 3 ? 0 : 3;
        if (this.mCurDisplayState == state2) {
            return;
        }
        this.mCurDisplayState = state2;
        if (3 == this.mCurDisplayState) {
            this.mSensorWakeTime.getWakeTime();
            this.mLoggerManager.notifyScreenOn();
            this.mSceneBrightnessImpl.notifyScreenState(true);
            this.mMotionData.notifyScreenState(true);
            this.mSarStatus.notifyScreenState(true);
            this.mProximityException.onScreenStateChanged(true);
            this.mMagDisturb.notifyScreenOn();
            if (this.mSingleFoldImpl != null) {
                this.mSingleFoldImpl.notifyScreenState(true);
                return;
            }
            return;
        }
        if (this.mCurDisplayState == 0) {
            this.mSceneBrightnessImpl.notifyScreenState(false);
            this.mMotionData.notifyScreenState(false);
            this.mSarStatus.notifyScreenState(false);
            this.mProximityException.onScreenStateChanged(false);
            if (this.mSingleFoldImpl != null) {
                this.mSingleFoldImpl.notifyScreenState(false);
            }
        }
    }

    public int getPastAverageLux() {
        return BrightnessInfo.getAverageLux(0);
    }

    public void notifyPemSleepModeChange(int pemSleepMode) {
        this.mSceneBrightnessImpl.notifyPemSleepModeChange(pemSleepMode);
    }

    public void notifyCarKitModeChange(boolean carKitMode) {
        this.mSceneBrightnessImpl.notifyCarKitModeChange(carKitMode);
    }

    public void notifyCarCastScreenModeChange(boolean carCastScreenMode) {
        this.mSceneBrightnessImpl.notifyCarCastScreenModeChange(carCastScreenMode);
    }

    public void notifyRiderModeChange(boolean riderMode) {
        this.mSceneBrightnessImpl.notifyRiderModeChange(riderMode);
    }

    public void notifySceneStatus(int type, float data) {
        this.mSceneBrightnessImpl.notifySceneStatus(type, data);
    }

    public void setAieScenarioStatus(int scenarioStatus) {
        this.mSceneBrightnessImpl.setAieScenarioStatus(scenarioStatus);
    }

    public void notifySarReportStatus(boolean forbid) {
        this.mSceneBrightnessImpl.notifySarReportStatus(forbid);
    }

    public void onKeyEvent(KeyEvent event, boolean showing) {
        this.mProximityException.onKeyEvent(event, showing);
    }

    public static void notifyProxLockState(boolean proxLock) {
        ProxSceneInfo.notifyProxLockState(proxLock);
    }

    public void notifyGameSdkInfo(int gyroStatus) {
        this.mSdcGameGyroSettings.notifyGameSdkInfo(gyroStatus);
    }

    public void notifyGameGyroSettingsMap(int type, HashMap<String, Integer> hashMap) {
        this.mSdcGameGyroSettings.notifyGameGyroSettingsMap(type, hashMap);
    }

    private class SDCImplHandler extends Handler {
        public SDCImplHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    SDCImpl.this.registerBroadCast();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerBroadCast() {
        this.mIntentFilter = new IntentFilter();
        this.mIntentFilter.addAction(ACTION_DAY_START_CLOCK_TIMER);
        this.mIntentFilter.addAction(INTENT_SDC_EIGHT_CLOCK);
        this.mIntentFilter.addAction(INTENT_SDC_NINE_CLOCK);
        this.mIntentFilter.addAction(ACTION_DAY_END_CLOCK_TIMER);
        this.mIntentFilter.addAction(INTENT_SDC_NIGHT_CLOCK);
        this.mIntentFilter.addAction("android.intent.action.ACTION_SHUTDOWN");
        this.mIntentFilter.addAction("android.intent.action.REBOOT");
        this.mIntentFilter.addAction("android.intent.action.BOOT_COMPLETED");
        this.mIntentFilter.addAction("android.intent.action.USER_SWITCHED");
        this.mIntentFilter.addAction(ACTION_OPTIMIZE_SILENT_RECORD_CLOCK_TIMER);
        this.mIntentFilter.addAction(ACTION_LOCKED_BOOT_COMPLETED);
        this.mIntentFilter.addAction(ACTION_GESTURE_END);
        this.mContext.registerReceiverAsUser(this.mBroadcastReceiver, UserHandle.ALL, this.mIntentFilter, null, this.mHandler, 2);
    }

    private final class SDCImplReceiver extends BroadcastReceiver {
        private SDCImplReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action;
            if (intent == null || (action = intent.getAction()) == null) {
                return;
            }
            if (action.equals("android.intent.action.BOOT_COMPLETED")) {
                SDCImpl.this.mSensorAlive.getAliveSensor();
                SDCImpl.this.mSensorWakeTime.initWakeTime();
                SDCImpl.this.mPopupVibrate.notifyBootCompletedBroadcast();
                SDCImpl.this.mMotionData.notifyRegisterSettingObserver();
                SDCImpl.this.mProxSceneInfo.handleBootComplete();
                SDCImpl.this.mSdcGameGyroSettings.notifyBootCompleted();
                return;
            }
            if (action.equals(SDCImpl.ACTION_LOCKED_BOOT_COMPLETED)) {
                CommonInfo.setBootCompleted(true);
                if (SDCImpl.this.mSingleFoldImpl != null) {
                    SDCImpl.this.mSingleFoldImpl.notifyBootCompleted();
                }
                ListenBlueTooth.getInstance(SDCImpl.this.mContext).notifyBootCompleted();
                WifiState.getInstance(SDCImpl.this.mContext).notifyBootCompleted();
                SDCImpl.this.mLoggerManager.notifyBootCompleted();
                return;
            }
            if (action.equals("android.intent.action.REBOOT") || action.equals("android.intent.action.ACTION_SHUTDOWN")) {
                SDCImpl.this.mPopupVibrate.notifyShutdownBroadcast();
                if (SDCImpl.this.mSingleFoldImpl != null) {
                    SDCImpl.this.mSingleFoldImpl.notifyShutdownReboot();
                }
                SDCImpl.this.mMutiModeImpl.notifyShutdownReboot();
                SDCImpl.this.mLuxBrightnessImpl.notifyShutdownReboot();
                return;
            }
            if (action.equals(SDCImpl.ACTION_DAY_START_CLOCK_TIMER)) {
                SDCImpl.this.mMutiModeImpl.notifyRecordVcode();
                SDCImpl.this.mLuxBrightnessImpl.notifyRecordLuxTravelVcode();
                SDCImpl.this.mSceneBrightnessImpl.notifyRecordVcode();
                return;
            }
            if (action.equals(SDCImpl.INTENT_SDC_EIGHT_CLOCK)) {
                SDCImpl.this.mLuxBrightnessImpl.notifyRecordBrTravelVcode();
                SDCImpl.this.mAppJump.notifyRecordVcode();
                return;
            }
            if (action.equals(SDCImpl.INTENT_SDC_NINE_CLOCK)) {
                SDCImpl.this.mSensorHubCrash.setCrashCount();
                SDCImpl.this.mAntiProxStatus.setAntiMode();
                SDCImpl.this.mProxCover.notifyRecordVcode();
                SDCImpl.this.mSensorWakeTime.fixedGetWakeTime();
                SDCImpl.this.mLoggerManager.notifyNeedRecordVcode();
                SDCImpl.this.mSdcGameGyroSettings.notifyNineClock();
                if (SDCImpl.this.mSingleFoldImpl != null) {
                    SDCImpl.this.mSingleFoldImpl.notifyRecordVcode();
                }
                SDCImpl.this.mSarStatus.notifySarVcode();
                return;
            }
            if (action.equals(SDCImpl.ACTION_DAY_END_CLOCK_TIMER)) {
                SDCImpl.this.mMotionData.setMotionVcode();
                SDCImpl.this.mProximityException.notifyRecordVcode();
                SDCImpl.this.mMagDisturb.notifyRecordVcode();
                return;
            }
            if (action.equals(SDCImpl.INTENT_SDC_NIGHT_CLOCK)) {
                if (SDCImpl.this.mSingleFoldImpl != null) {
                    SDCImpl.this.mSingleFoldImpl.notifyDateChange();
                }
                SDCImpl.this.mLuxBrightnessImpl.notifyRecordUsedTimeVcode();
                return;
            }
            if (action.equals("android.intent.action.USER_SWITCHED")) {
                SDCImpl.this.mModeManager.notifyUserChanged();
                SDCImpl.this.mMotionData.notifyUserChanged();
                SDCImpl.this.mSceneBrightnessImpl.notifyUserChanged();
            } else {
                if (action.equals(SDCImpl.ACTION_OPTIMIZE_SILENT_RECORD_CLOCK_TIMER)) {
                    SDCImpl.this.mMutiModeImpl.notifyOffOverThirtyMinutes();
                    return;
                }
                if (action.equals(SDCImpl.ACTION_GESTURE_END)) {
                    try {
                        String target = intent.getStringExtra("end_target");
                        if ("recents".equals(target)) {
                            SDCImpl.this.mAppJump.notifyGestureHappened();
                        }
                    } catch (Exception e) {
                        SElog.e(SDCImpl.TAG, "get end_target error " + e);
                    }
                }
            }
        }
    }
}
