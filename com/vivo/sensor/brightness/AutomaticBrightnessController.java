package com.vivo.sensor.brightness;

import android.content.Context;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.display.DisplayManagerInternal;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.common.adj.BrightnessAdjust;
import com.vivo.rms.common.RefreshRateRequester;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.NetworkConfig.ConfigUpdateManager;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneChangeReason;
import com.vivo.sensor.brightness.cover.LightCoverManager;
import com.vivo.sensor.brightness.curve.CurveManager;
import com.vivo.sensor.brightness.curve.LearnedDarkBrightness;
import com.vivo.sensor.brightness.curve.PolicyManager;
import com.vivo.sensor.brightness.dimming.DimmingPredict;
import com.vivo.sensor.brightness.dimming.PanelDimmingSimulator;
import com.vivo.sensor.brightness.factory.NotifyBrightness;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.lux.LuxManager;
import com.vivo.sensor.brightness.min.MinimumBrightness;
import com.vivo.sensor.brightness.modules.AbsDreBrightness;
import com.vivo.sensor.brightness.modules.AbsVicoBrightness;
import com.vivo.sensor.brightness.modules.AnimateBrightness;
import com.vivo.sensor.brightness.modules.FingerprintController;
import com.vivo.sensor.brightness.modules.FlipIndependentBrightness;
import com.vivo.sensor.brightness.modules.GameBrightness;
import com.vivo.sensor.brightness.modules.ManualBrightness;
import com.vivo.sensor.brightness.modules.MultiModeBrightness;
import com.vivo.sensor.brightness.modules.PemBrightness;
import com.vivo.sensor.brightness.modules.PocketModeBrightness;
import com.vivo.sensor.brightness.modules.WindowBrightness;
import com.vivo.sensor.common.RoBuild;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.info.VivoSensorCallback;
import com.vivo.sensor.miscellaneity.hallSwitchMonitor;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.SensorTestResultCallback;

/* loaded from: classes.dex */
public class AutomaticBrightnessController {
    private static final int MSG_DISABLE_PROX_SENSOR = 7;
    private static final int MSG_ENABLE_LIGHT_SENSOR = 1;
    private static final int MSG_ENABLE_PROX_SENSOR = 2;
    private static final int MSG_GET_ALS_RAWDATA = 4;
    private static final int MSG_SENSOR_TEST_CALLBACK = 5;
    private static final int MSG_SET_BOOT_BRIGHTNESS = 6;
    private static final int MSG_SET_BRIGHT_OVER_TIME = 3;
    private static final String TAG = "AutomaticBrightnessController";
    private static HandlerThread infoThread;
    private static HandlerThread luxThread;
    private static Context mContext;
    private AbsDreBrightness mAbsDreBrightness;
    private AnimateBrightness mAnimateBrightness;
    private BrightnessAdjust mBrightnessAdjust;
    private CurveManager mCurveManager;
    private BrightnessListener mEventListener;
    private FingerprintController mFingerController;
    private GameBrightness mGameBrightness;
    private AutoBrightnessHandler mHandler;
    private IntentFilter mIntentFilter;
    private Sensor mLightSensor;
    private boolean mLightSensorRegitsered;
    private LuxManager mLuxManager;
    private MultiModeBrightness mMultiMode;
    private NotifyBrightness mNotifyBrightness;
    private PemBrightness mPemBrightness;
    private PocketModeBrightness mPocketMode;
    private PolicyManager mPolicy;
    private boolean mProxEnabled;
    private Sensor mProxSensor;
    private SensorManager mSensorManager;
    private AbsVicoBrightness mVicoBrightness;
    private WindowBrightness mWindowBrightness;
    private static final String platform = SystemProperties.get("ro.vivo.product.solution", "unkown").toLowerCase();
    private static boolean mCalcNewBrightness = false;
    private static AutomaticBrightnessController mInstance = null;
    private PanelDimmingSimulator mPanelDimmingSimulator = null;
    private DimmingPredict mDimmingPredict = null;
    private ConfigUpdateManager mConfigUpdateManager = null;
    private int logCount = 0;
    private boolean mLightSensorEnabled = false;
    private boolean mReadyOn = false;
    private boolean mScreenTurnOn = false;
    private float mFaceFillLightLux = -1.0f;
    private long mScreenOnTs = -1;
    private boolean mScreenOn = false;
    private float mLastAlgo = -1.0f;
    private float mCurAlgo = -1.0f;
    private boolean mAutoAdjust = false;
    private boolean mIsGameLock = false;
    private boolean mWaitingNewBrightness = false;
    private boolean mLastMode = false;
    private boolean mUseFrontLightOnly = true;
    private SDCImpl mSDCImpl = null;
    private hallSwitchMonitor mHallSwitchMonitor = null;
    private SensorTestResultCallback mAlsRawDataCallback = new SensorTestResultCallback() { // from class: com.vivo.sensor.brightness.AutomaticBrightnessController.1
        @Override // com.vivo.sensor.sensoroperate.SensorTestResultCallback
        public void operateResult(SensorTestResult result) {
            SElog.d(AutomaticBrightnessController.TAG, "mAlsRawDataCallback, result:" + result.string());
            if (result.mSuccess == 0 || result.mTestVal[0] < 0.0d) {
                SElog.d(AutomaticBrightnessController.TAG, "get als raw data failed!");
                return;
            }
            if (BrightnessInfo.getRealLcmBrightness() > 0) {
                SElog.d(AutomaticBrightnessController.TAG, "screen already lit up!");
                return;
            }
            float[] eventValues = new float[9];
            eventValues[0] = NotifyBrightness.calibrateAlsRawData(result.mTestVal[0]);
            eventValues[7] = result.mMinBase[0];
            eventValues[8] = result.mMinBase[1];
            if (AutomaticBrightnessController.this.mLightSensor != null) {
                Message msg = Message.obtain();
                Bundle b = new Bundle();
                b.putFloatArray("EventValues", eventValues);
                b.putLong("EventTimestamp", SystemClock.elapsedRealtime());
                msg.setData(b);
                msg.what = 5;
                AutomaticBrightnessController.this.mHandler.sendMessage(msg);
            }
        }
    };

    public static synchronized AutomaticBrightnessController getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new AutomaticBrightnessController(context);
        }
        return mInstance;
    }

    private AutomaticBrightnessController(Context context) {
        mContext = context;
        initSensor();
        startHandler();
        initClass(context);
    }

    private void initSensor() {
        this.mEventListener = new BrightnessListener();
        this.mSensorManager = (SensorManager) mContext.getSystemService("sensor");
        this.mLightSensor = this.mSensorManager.getDefaultSensor(5);
        this.mProxSensor = this.mSensorManager.getDefaultSensor(8);
    }

    private void startHandler() {
        luxThread = new HandlerThread("BrightnessLux");
        luxThread.setPriority(10);
        luxThread.start();
        this.mHandler = new AutoBrightnessHandler(luxThread.getLooper());
        infoThread = new HandlerThread("BrightnessInfo");
        infoThread.start();
    }

    private void initClass(Context context) {
        this.mCurveManager = CurveManager.getInstance(context);
        this.mPolicy = PolicyManager.getInstance(context);
        this.mFingerController = FingerprintController.getInstance();
        this.mMultiMode = MultiModeBrightness.getInstance();
        this.mLuxManager = LuxManager.getInstance();
        this.mAnimateBrightness = AnimateBrightness.getInstance();
        this.mWindowBrightness = WindowBrightness.getInstance();
        this.mGameBrightness = GameBrightness.getInstance();
        this.mPemBrightness = PemBrightness.getInstance();
        this.mPocketMode = PocketModeBrightness.getInstance();
        this.mNotifyBrightness = NotifyBrightness.getInstance(context);
        this.mHallSwitchMonitor = new hallSwitchMonitor(context);
        this.mDimmingPredict = DimmingPredict.getInstance(context, infoThread.getLooper());
        this.mBrightnessAdjust = BrightnessAdjust.getInstance(context);
        this.mSDCImpl = SDCImpl.getInstance(context);
        this.mPanelDimmingSimulator = PanelDimmingSimulator.getInstance(context);
        this.mConfigUpdateManager = ConfigUpdateManager.getInstance(context);
        this.mVicoBrightness = AbsVicoBrightness.getInstance(context, infoThread.getLooper());
        this.mAbsDreBrightness = AbsDreBrightness.getInstance(context, infoThread.getLooper());
    }

    private void setProxSensorEnabled() {
        Message msg = Message.obtain();
        msg.what = 2;
        this.mHandler.sendMessageAtFrontOfQueue(msg);
    }

    public static Context getContext() {
        return mContext;
    }

    public static HandlerThread getLuxThread() {
        return luxThread;
    }

    public static HandlerThread getInfoThread() {
        return infoThread;
    }

    public void setFingerprintLightSensor(boolean enabled) {
        this.mFingerController.setFingerprintLightSensor(enabled);
    }

    public void getFingerprintBrightness() {
        this.mFingerController.getFingerprintBrightness();
    }

    public float getBrightnessInvisible(float brightness, int displayID) {
        return this.mMultiMode.getBrightnessInvisible(brightness, displayID, false);
    }

    public float getLcmBrightnessInvisible(float brightness, boolean invisibleBrightChange, int displayID) {
        return this.mMultiMode.getLcmBrightnessInvisible(brightness, invisibleBrightChange, displayID);
    }

    public boolean isCurrentDisplaySupportPDS(int displayId) {
        return this.mPanelDimmingSimulator.isCurrentDisplaySupport(displayId);
    }

    public float getManualBrightness(float brightnessState) {
        return ManualBrightness.getInstance().getManualBrightness(brightnessState);
    }

    public void notifyGetAutoBrightness() {
        this.mWaitingNewBrightness = BrightnessInfo.isWaitingFirstLux();
        this.mAnimateBrightness.notifyGetAutoBrightness();
    }

    public float getAnimateBrightness(float brightnessState, int state, boolean slowChange, DisplayManagerInternal.DisplayPowerRequest powerRequest) {
        return this.mAnimateBrightness.getAnimateBrightness(brightnessState, state, slowChange, powerRequest);
    }

    public int getAnimateRate(int state, boolean slowChange) {
        int rate = this.mAnimateBrightness.getAnimateRate(state, slowChange);
        if (this.mSDCImpl != null && this.mAutoAdjust) {
            this.mAutoAdjust = false;
            int lastLcm = getLastLcm();
            int lcm = BrightnessImpl.algo2Lcm(this.mCurAlgo);
            this.mSDCImpl.notifyAdjustBrightness(lastLcm, lcm, (int) BrightnessImpl.lcm2nit(lastLcm), (int) BrightnessImpl.lcm2nit(lcm), rate, SceneChangeReason.getChangeReason());
            SceneChangeReason.setChangeReason(-1);
        }
        if (this.mWaitingNewBrightness) {
            if (rate >= 0) {
                SElog.d(TAG, "getAnimateRate brightness need sync = " + this.mWaitingNewBrightness);
            }
            this.mWaitingNewBrightness = false;
            return -1;
        }
        return rate;
    }

    private int getLastLcm() {
        int lastLcm = BrightnessImpl.algo2Lcm(this.mLastAlgo);
        switch (SceneChangeReason.getChangeReason()) {
            case 3:
            case 27:
                int lastLcm2 = this.mSDCImpl.getPreAutoLcm();
                return lastLcm2;
            case 18:
            case 19:
                int lastLcm3 = this.mSDCImpl.getLastLcmBrightness();
                return lastLcm3;
            default:
                return lastLcm;
        }
    }

    public float getOverrideBrightness(float brightnessState, boolean override) {
        return this.mWindowBrightness.getOverrideBrightness(brightnessState, override);
    }

    public boolean changeUseAutoBrightness(boolean useAutoBrightness) {
        return this.mGameBrightness.changeUseAutoBrightness(useAutoBrightness);
    }

    public static void calcNewBrightness() {
        mCalcNewBrightness = true;
    }

    public static boolean getCalcNewBrightnessStatus() {
        return mCalcNewBrightness;
    }

    public void screenStateChanged(int state) {
        switch (state) {
            case 1:
                this.mFingerController.handleScreenOff();
                this.mReadyOn = true;
                this.mFaceFillLightLux = -1.0f;
                this.mScreenOn = false;
                break;
            case 2:
                this.mFingerController.setFingerprintLightSensor(false);
                BrightnessInfo.setNeedPemjustScreenOn(true);
                this.mScreenTurnOn = true;
                this.mScreenOn = true;
                this.mScreenOnTs = SystemClock.elapsedRealtime();
                break;
        }
        this.mAnimateBrightness.screenStateChanged(state);
        this.mPocketMode.screenStateChanged(state);
        ManualBrightness.getInstance().screenStateChanged(state);
        WindowBrightness.getInstance().screenStateChanged(state);
    }

    public void notifyAnimateStatus(boolean animating, float target, float current) {
        BrightnessInfo.setAnimateStatus(animating, target, current);
    }

    public void setLightSensorEnabled(boolean z) {
        if (z == this.mLightSensorEnabled && this.mLightSensorEnabled == this.mLightSensorRegitsered) {
            return;
        }
        if (z != this.mLightSensorEnabled) {
            setWaitingFirstLux(z);
            BrightnessInfo.setAutoEnabledInfo(z);
            if (InfoImpl.mIsFlipPhone) {
                InfoManager.getInstance(mContext).setFoldAngleSensorEnable(z);
            }
            if (SensorConfig.supportDynamicBrightness()) {
                this.mLuxManager.setAutoEnable(z);
            }
            this.mLightSensorEnabled = z;
        }
        Message messageObtain = Message.obtain();
        messageObtain.what = 1;
        messageObtain.arg1 = z ? 1 : 0;
        this.mHandler.sendMessage(messageObtain);
    }

    private class AutoBrightnessHandler extends Handler {
        public AutoBrightnessHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    AutomaticBrightnessController.this.handleEnableLight(msg.arg1);
                    break;
                case 2:
                    if (AutomaticBrightnessController.this.mProxSensor != null) {
                        AutomaticBrightnessController.this.mSensorManager.registerListener(AutomaticBrightnessController.this.mEventListener, AutomaticBrightnessController.this.mProxSensor, 2, AutomaticBrightnessController.this.mHandler);
                        AutomaticBrightnessController.this.mProxEnabled = true;
                        break;
                    }
                    break;
                case 3:
                    AutomaticBrightnessController.this.setBrightnessOverTime();
                    break;
                case 4:
                    AutomaticBrightnessController.this.mNotifyBrightness.getAlsRawData(AutomaticBrightnessController.this.mAlsRawDataCallback);
                    break;
                case 5:
                    float[] eventValues = msg.getData().getFloatArray("EventValues");
                    long eventTimestamp = msg.getData().getLong("EventTimestamp");
                    SensorEvent fakeEvent = new SensorEvent(AutomaticBrightnessController.this.mLightSensor, 3, eventTimestamp, eventValues);
                    AutomaticBrightnessController.this.handleNewLux(fakeEvent);
                    break;
                case 6:
                    AutomaticBrightnessController.this.updateVivoSensorState(11);
                    break;
                case 7:
                    if (AutomaticBrightnessController.this.mProxSensor != null) {
                        AutomaticBrightnessController.this.mSensorManager.unregisterListener(AutomaticBrightnessController.this.mEventListener, AutomaticBrightnessController.this.mProxSensor);
                        AutomaticBrightnessController.this.mProxEnabled = false;
                        break;
                    }
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleEnableLight(int enable) {
        boolean enabled = enable == 1;
        if (platform.equals("mtk") && BrightnessInfo.isWaitingFirstLux()) {
            getAlsRawDataInFastMode(enabled);
        }
        enableLightInner(enabled);
    }

    private void getAlsRawDataInFastMode(boolean enabled) {
        if (enabled) {
            this.mHandler.sendEmptyMessageDelayed(4, BrightnessConfig.getMtkRawLuxTime());
        } else {
            this.mHandler.removeMessages(4);
        }
    }

    private void enableLightInner(boolean enabled) {
        if (this.mLightSensor != null) {
            if (enabled) {
                if (!this.mLightSensorRegitsered) {
                    this.mSensorManager.registerListener(this.mEventListener, this.mLightSensor, RefreshRateRequester.APP_REQUEST_PRIORITY, this.mHandler);
                    this.mLightSensorRegitsered = true;
                }
                if (!BrightnessInfo.getWindowStatus()) {
                    calcNewBrightness();
                }
            } else if (!SensorConfig.supportDynamicBrightness() || ((!this.mScreenOn || !BrightnessInfo.isAutoMode() || !BrightnessInfo.getWindowStatus()) && this.mLightSensorRegitsered)) {
                this.mSensorManager.unregisterListener(this.mEventListener, this.mLightSensor);
                this.mLuxManager.resetOptimizedLux();
                this.mLightSensorRegitsered = false;
            }
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyLightSensorEnable(enabled);
                return;
            }
            return;
        }
        setWaitingFirstLux(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setBrightnessOverTime() {
        BrightnessImpl.setAutoBrightness(BrightnessImpl.getAutoBrightness() < 0.0f ? BrightnessInfo.getCurrentBrightFloat() : BrightnessImpl.getAutoBrightness());
        setWaitingFirstLux(false);
        updateVivoSensorState(4);
    }

    private void setWaitingFirstLux(boolean enable) {
        if (enable && this.mReadyOn) {
            this.mReadyOn = false;
            BrightnessInfo.setWaitingFirstLux(true);
            this.mCurveManager.setUseDynamicCurve(true);
            this.mHandler.sendEmptyMessageDelayed(3, BrightnessConfig.getScreenOnWaitLux());
            return;
        }
        BrightnessInfo.setWaitingFirstLux(false);
    }

    private class BrightnessListener implements SensorEventListener {
        private BrightnessListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch (event.sensor.getType()) {
                case 5:
                    LightCoverManager.getInstance(AutomaticBrightnessController.mContext).setCctCover(event.values);
                    AutomaticBrightnessController.this.handleNewLux(event);
                    break;
                case 8:
                    AutomaticBrightnessController.this.handleProximity(event.values[0]);
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleProximity(float distance) {
        InfoImpl.setProximity(distance);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNewLux(SensorEvent event) {
        boolean logPrint = false;
        if (!luxValid(event)) {
            SElog.d(TAG, "lux not Valid");
            return;
        }
        event.values[0] = this.mFingerController.getFingerprintLux(event.values[0]);
        float lux = this.mLuxManager.getOptimizedLux(event);
        notifyScreenshotForCct(event.values[0], lux);
        float lux2 = this.mLuxManager.getFaceFillLightLux(this.mScreenOnTs, 1000, this.mFaceFillLightLux, lux);
        if (BrightnessInfo.isSupportVico() && this.mVicoBrightness != null) {
            this.mVicoBrightness.notifyNewLux((int) lux2, this.mCurveManager.getUserSetting());
        }
        if (BrightnessInfo.isSupportDre()) {
            this.mAbsDreBrightness.notifyDreLux((int) lux2);
        }
        if (!RoBuild.isReportBuiredPoint()) {
            this.mLuxManager.handlePastLux(lux2);
        }
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyNewLux(lux2 < 10000.0f ? (int) lux2 : (int) event.values[0], (int) event.values[0], BrightnessInfo.isWaitingFirstLux(), event.values.length > 7 ? (int) event.values[7] : 0);
            SDCImpl.setMotionStatus(event.values.length > 8 ? ((int) event.values[8]) % 100 : 0);
            this.mSDCImpl.notifySceneStatus(this.mCurveManager.getUserSetting(), InfoImpl.getProximity() < 5.0f);
        }
        updateLuxState(lux2);
        boolean changeBrightness = this.mPolicy.needChangeBrightness(lux2);
        boolean lastCalcNewBrightness = mCalcNewBrightness;
        BrightnessInfo.setDynamicBrightnessScale(this.mLuxManager.updateDynamicBrightnessScale(lux2, changeBrightness || mCalcNewBrightness));
        if (changeBrightness || mCalcNewBrightness) {
            this.mCurveManager.handleSystemUICloseAutoMode(lux2);
            this.mCurveManager.handlePemSleepModeBrightness(lux2);
            float brightness = this.mCurveManager.calcNewBrightness(lux2);
            if (BrightnessInfo.getAutoEnabledInfo() && this.mSDCImpl != null) {
                this.mSDCImpl.notifyChangeBrightnessLux((int) event.values[0], event.values.length > 7 ? (int) event.values[7] : 0);
            }
            BrightnessInfo.setNewLuxBrighness(true);
            BrightnessInfo.setBrightnessBarDrag(false);
            this.mIsGameLock = this.mGameBrightness.isLockBrightness();
            if (!this.mIsGameLock || mCalcNewBrightness) {
                setSDCBrightInfo(brightness);
                updateAutoBrightness(brightness);
            }
            logPrint = true;
            mCalcNewBrightness = false;
        } else if (BrightnessInfo.getDynamicBrightnessScaleChanged()) {
            updateVivoSensorState(1);
        }
        MinimumBrightness.getInstance().handleCancelDarkUserModifed((int) lux2, BrightnessImpl.algoFloat2AlgoInt(BrightnessImpl.getAutoBrightness()));
        printNewLuxLog(event, lux2, logPrint, lastCalcNewBrightness);
    }

    private boolean luxValid(SensorEvent event) {
        if (BrightnessSynchronizer.floatEquals(event.values[0], -65535.0f)) {
            return false;
        }
        if (platform.equals("mtk") && !this.mLuxManager.useThisLux(event)) {
            SElog.d(TAG, "cct value is invalid, waiting next lux");
            return false;
        }
        if (mCalcNewBrightness && !this.mWindowBrightness.isValidLux(SystemClock.elapsedRealtime(), event.values[0])) {
            return false;
        }
        if (!BrightnessInfo.isAutoMode()) {
            SElog.d(TAG, "auto mode already closed, don't update lux");
            return false;
        }
        return true;
    }

    private void updateLuxState(float lux) {
        BrightnessInfo.setCurrentLux(Math.round(lux));
        if (BrightnessInfo.isWaitingFirstLux()) {
            this.mPemBrightness.updatePemScaleWhenScreenOn();
            if (this.mScreenTurnOn) {
                this.mFaceFillLightLux = lux;
                this.mScreenTurnOn = false;
            }
        }
        if (BrightnessConfig.isUseLearnedDarkBrightness()) {
            LearnedDarkBrightness.getInstance().notifyLux((int) lux);
        }
    }

    public void updateAutoBrightness(float brightness) {
        BrightnessImpl.setAutoBrightness(brightness);
        setWaitingFirstLux(false);
        updateVivoSensorState(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVivoSensorState(int flag) {
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.updateVivoSensorState(flag);
        }
    }

    private void setSDCBrightInfo(float brightness) {
        this.mLastAlgo = BrightnessImpl.getAutoBrightness();
        this.mCurAlgo = brightness;
        this.mAutoAdjust = true;
    }

    private void notifyScreenshotForCct(float originLux, float lux) {
        boolean useFrontLightOnly;
        if (BrightnessImpl.isUnderLight()) {
            if ((originLux <= BrightnessInfo.getDownLux() && lux > BrightnessInfo.getDownLux() && lux < BrightnessInfo.getUpLux()) || (lux >= BrightnessInfo.getUpLux() && originLux > BrightnessInfo.getDownLux() && originLux < BrightnessInfo.getUpLux())) {
                useFrontLightOnly = false;
            } else {
                useFrontLightOnly = true;
            }
            if (this.mUseFrontLightOnly != useFrontLightOnly) {
                this.mUseFrontLightOnly = useFrontLightOnly;
                NativeNotificationImpl.getInstance(mContext).notifyScreenshotForCCT(useFrontLightOnly);
            }
        }
    }

    private void printNewLuxLog(SensorEvent event, float lux, boolean logPrint, boolean lastCalcNewBrightness) {
        if (logPrint || this.logCount > 5) {
            this.logCount = 0;
            SElog.i(TAG, "handleNewLux origin = " + event.values[0] + "; finalLux = " + lux + "; brightness = " + BrightnessImpl.getAutoBrightness() + "; mReadyOn = " + this.mReadyOn + "; " + BrightnessInfo.printInfo() + "; mCalcNewBrightness = " + lastCalcNewBrightness + "; userSetting = " + this.mCurveManager.getUserSetting() + "; lockBrightness = " + this.mIsGameLock);
        }
        this.logCount++;
    }

    public void setScreenBrightnessOverrideFromPem(int brightness) {
        this.mMultiMode.setScreenBrightnessOverrideFromPem(brightness);
    }

    public void notifyFrameLcmBr(int newLcmBr) {
        this.mDimmingPredict.notifyFrameLcmBr(newLcmBr);
    }

    public float float2Adj(float brightnessFloat) {
        return this.mBrightnessAdjust.float2Adj(brightnessFloat, false);
    }

    public float adj2Float(float brightnessFloatAdj) {
        return this.mBrightnessAdjust.adj2Float(brightnessFloatAdj);
    }

    public boolean switchFlipIndependentBr() {
        return FlipIndependentBrightness.getInstance(mContext).switchFlipIndBr(this.mScreenOnTs);
    }

    public void setBootTime() {
        this.mAnimateBrightness.setBootTime();
    }

    public void updateVivoSensorStateWhenBoot() {
        this.mHandler.sendEmptyMessageDelayed(6, 100L);
    }

    public void notifyLastModeStatus(int status) {
        if (status == 1) {
            this.mLastMode = true;
            if (this.mProxEnabled) {
                Message msg = Message.obtain();
                msg.what = 7;
                this.mHandler.sendMessageAtFrontOfQueue(msg);
                return;
            }
            return;
        }
        if (status == 0) {
            this.mLastMode = false;
        }
    }

    public void notifyOverThreshold(boolean isOverThreshold) {
        if (isOverThreshold && !this.mProxEnabled && !this.mLastMode) {
            Message msg = Message.obtain();
            msg.what = 2;
            this.mHandler.sendMessageAtFrontOfQueue(msg);
        } else if (!isOverThreshold && this.mProxEnabled) {
            Message msg2 = Message.obtain();
            msg2.what = 7;
            this.mHandler.sendMessageAtFrontOfQueue(msg2);
        }
    }

    public void updateThresLux(float currentLux) {
        this.mCurveManager.updateThresLux(currentLux);
    }

    public void updateSystemSettings() {
        this.mFingerController.updateSystemSettings();
    }

    public void notifySystemBrightnessBarAdj(float adj, int rate) {
        this.mWindowBrightness.notifySystemBrightnessBarAdj(adj, rate);
    }

    public void notifyScreenOnAdj(float adj) {
        this.mWindowBrightness.notifyScreenOnAdj(adj);
    }
}
