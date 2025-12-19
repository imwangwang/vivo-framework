package com.vivo.sensor.brightness.info;

import android.app.ActivityManager;
import android.app.ActivityManagerNative;
import android.app.IActivityManager;
import android.app.IVivoProcessObserver;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.FtFeature;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.adj.BrightnessAdjust;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneChangeReason;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.cover.LightCoverManager;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.curve.CurveManager;
import com.vivo.sensor.brightness.curve.CurveSwitch;
import com.vivo.sensor.brightness.curve.LearnedDarkBrightness;
import com.vivo.sensor.brightness.curve.optimization.CurveOptimizedTime;
import com.vivo.sensor.brightness.dimming.PanelDimmingSimulator;
import com.vivo.sensor.brightness.lux.LuxManager;
import com.vivo.sensor.brightness.min.MinimumBrightness;
import com.vivo.sensor.brightness.modules.AbsDreBrightness;
import com.vivo.sensor.brightness.modules.AbsVicoBrightness;
import com.vivo.sensor.brightness.modules.AnimateBrightness;
import com.vivo.sensor.brightness.modules.ElderBrightness;
import com.vivo.sensor.brightness.modules.FlipIndependentBrightness;
import com.vivo.sensor.brightness.modules.GameBrightness;
import com.vivo.sensor.brightness.modules.LastModeBrightness;
import com.vivo.sensor.brightness.modules.MultiModeBrightness;
import com.vivo.sensor.brightness.modules.PemBrightness;
import com.vivo.sensor.brightness.modules.PocketModeBrightness;
import com.vivo.sensor.brightness.modules.SBDBrightness;
import com.vivo.sensor.brightness.modules.WindowBrightness;
import com.vivo.sensor.brightness.sdc.UserModifyRecorder;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.SensorSceneManager;
import com.vivo.sensor.gyro.GameModeGyroEnhance;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.info.VivoSensorCallback;
import com.vivo.sensor.proximity.ProxInfoManager;
import com.vivo.sensor.sensoroperate.FactoryOperationImpl;
import com.vivo.sensor.sensoroperate.LightOperation;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.TrueNorthOperation;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class AutoInfoManager {
    private static final String ACTION_AI_SCENE = "autobrightness.scene.event.action";
    private static final String ACTION_BLUETOOTH_CONNECTION_STATE_CHANGED = "android.bluetooth.a2dp.profile.action.AVRCP_CONNECTION_STATE_CHANGED";
    private static final String ACTION_DAY_MID_CLOCK = "android.intent.action.auto_bright.day.mid";
    private static final String ACTION_OPTIMIZED_CURVE = "android.intent.action.auto_curve.optimized";
    private static final String ACTION_RESET_VICO_TIME_POLICY = "android.intent.action.auto_bright.vico.time.policy";
    private static final String ACTION_RESET_VICO_USER_MODIFY = "android.intent.action.auto_bright.vico.modify";
    private static final String ACTION_SUPER_PWR = "intent.action.super_power_save";
    private static final String ACTION_SUPER_PWR_SEND = "intent.action.super_power_save_send";
    public static final String ACTION_USB_DEVICE_ATTACHED = "android.hardware.usb.action.USB_DEVICE_ATTACHED";
    public static final String ACTION_USB_DEVICE_DETACHED = "android.hardware.usb.action.USB_DEVICE_DETACHED";
    private static final String ADD_ELDER_LEVEL = "accessibility_display_daltonizer_elder_level";
    private static final String ADD_ENABLED = "accessibility_display_daltonizer_enabled";
    private static final String ADD_FUNC = "accessibility_display_daltonizer";
    private static final String AI_DRIVE_MODE = "drive_mode_enabled";
    private static final String AUTO_ENHANCE_BRIGHTNESS = "vivo_career_mode_auto_enhance_brightness_toggle_state";
    private static final String CAMERA_BRIGHT = "cam_bright";
    private static final String CAMERA_MODE = "cam_bright_mode";
    private static final String CAREER_MODE = "vivo_career_mode_toggle_state";
    private static final String CHILD_MODE = "vivo_children_mode_enable";
    private static final String CHILD_MODE_PKG_NAME = "com.vivo.childrenmode";
    private static final String COLOR_TEMPERATURE_COEF = "color_temperature_coef";
    private static final String COLOR_TEMPERATURE_COEF_SBD = "color_temperature_coef_sbd";
    private static final String DC_DIM_MODE = "vivo_dc_dimming_enabled";
    private static final String DISPLAY_EYE_PROTECT = "night_display_activated";
    private static final String DRE_MODE_ENABLED = "vivo_vico_color_temperature_mode";
    private static final String ENFORCE_EXIT_VICO = "enforce_exit_vico";
    private static final String FILTER_GYRO_PKG_AND_COEF = "filter_gyro_parameter";
    private static final String FLIP_BRIGHTNESS_INDEPENDENT_MODE = "vivo_flip_brightness_independent_settings";
    private static final String GAME_CUBE_ENABLE = "game_do_not_disturb";
    private static final String GAME_FRAME_RATE = "gamewatch_game_target_fps";
    private static final String GAME_GYRO_DATA_PREDICTION = "vivo_game_gyro_data_prediction";
    private static final String GAME_GYRO_DELAY_PROMOTION = "vivo_game_gyro_dealy_promotion";
    private static final String GAME_GYRO_PROMOTION = "vivo_game_gyro_promotion";
    private static final String GAME_GYRO_SHAKE_PROMOTION = "vivo_game_gyro_anti_shake_promotion";
    private static final String GAME_MODE = "is_game_mode";
    private static final String GAME_SDK_FPS = "sdk_game_target_fps";
    private static final String IMANAGER_BRIGHT_ALLOW = "isecure_bright_allow";
    private static final String KEY_ANTI_FATIGUE = "anti_fatigue_brightness";
    private static final String KEY_POWER_SAVE_TYPE = "power_save_type";
    private static final String LOCK_GAME_BRIGHTNESS = "lock_screen_bright_on";
    private static final String LOW_POWER = "low_power";
    private static final int MSG_REGISTER_BROADCAST = 1;
    private static final int MSG_REGISTER_PROCESS_OBSERVER = 4;
    private static final int MSG_REGISTER_SETTINGS = 2;
    private static final int MSG_RESET_VICO_MODIFY = 5;
    private static final int MSG_UPDATE_MUNUAL_INFO = 3;
    private static final String PEM_BRIGHT = "brightness_for_pem";
    private static final String PEM_RATE = "pem_brightness_rate";
    private static final String PEM_SLEEP_MODE = "pem_in_sleepmode";
    private static final String PERSONAL_CURVE_CASE = "vivo_personalized_brightness_case";
    private static final String PERSONAL_CURVE_ENABLE = "vivo_personalized_brightness_enable";
    private static final String POWER_SAVE = "power_save_type";
    private static final String POWER_SAVE_SCALE = "pem_down_brightness_percent";
    private static final String REFRESH_RATE_MODE = "vivo_screen_refresh_rate_mode";
    private static final String SENSOR_HUB_LOG_SWITCH = "sensorhublogswitch";
    private static final String SENSOR_LOG_DEBUG = "sensor_log_debug";
    private static final String SYSTEM_UI = "com.android.systemui";
    public static final String TAG = "AutoInfoManager";
    private static final String TRUENORTH_QUTERNINO = "true_north_quternion";
    private static final String TRUENORTH_TS1 = "true_north_ts_1";
    private static final String TRUENORTH_TS2 = "true_north_ts_2";
    private static final String VICO_BRIGHTNESS_NIT = "vico_brightness_nit";
    private static final String VICO_DELAY_TIME = "vico_brightness_effective_delay_time";
    private static final String VIVO_CAST_SCREEN_SETTINGS_VALUE = "sys.vivo.carlife_state";
    private static final String VIVO_SMOOTH_PANELDIMMING_DISABLE = "vivo_smooth_paneldimming_disable";
    private static ContentObserver mContentObserver;
    private static Context mContext;
    private static SensorInfoHandler mHandler;
    private static ContentResolver mResolver;
    private static SettingsObserver mSettingObserver;
    private static HandlerThread thread;
    private AbsDreBrightness mAbsDreBrightness;
    private IActivityManager mActivityManager;
    private AppManager mAppManager;
    private AutomaticBrightnessController mAutoController;
    private AutoList mAutoList;
    private BrightnessAdjust mBrightnessAdjust;
    private CurveManager mCurveManager;
    private ElderBrightness mElderBrightness;
    private FlipIndependentBrightness mFlipIndBr;
    private GameModeGyroEnhance mGameModeGyroEnhance;
    private IntentFilter mIntentFilter;
    private LightCoverManager mLightCoverManager;
    private MultiModeBrightness mMultiMode;
    private PocketModeBrightness mPocketMode;
    private SBDBrightness mSBDBrightness;
    private SDCImpl mSDCImpl;
    private TrueNorthOperation mTrueNorthOps;
    private AbsVicoBrightness mVicoMode;
    private static final boolean mIsProfessionModeSupport = FtFeature.isFeatureSupport("vivo.software.professionmode");
    private static AutoInfoManager mInstance = null;
    private final BroadcastReceiver mBroadcastReceiver = new SensorInfoBroadCastReceiver();
    private PanelDimmingSimulator mPanelDimmingSimulator = null;
    private LightOperation mLightOps = null;
    private Uri mConnectedUri = Uri.parse("content://com.vivo.car.networking.screen/is_car_connected");
    private int mCameraMode = -1;
    private UserModifyRecorder mUserModifyRecorder = null;
    private float mPowerSaveScale = 0.8f;
    private long mLastUserDragTs = -1;
    private int mUserDragLux = -1;
    private boolean mOtgAttached = false;
    private boolean mAIDriveMode = false;
    private boolean mCarKitMode = false;
    private boolean mCarCastScreenMode = false;
    private boolean mDriveMode = false;
    private boolean mRiderMode = false;
    private int mLastUserId = 0;
    private IVivoProcessObserver mProcessObserver = new IVivoProcessObserver.Stub() { // from class: com.vivo.sensor.brightness.info.AutoInfoManager.2
        public void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities, String packageName, String processName, ComponentName cpn) {
            AutoInfoManager.this.mAppManager.appChange(pid, uid, foregroundActivities, packageName, processName);
            ProxInfoManager.getInstance(AutoInfoManager.mContext).handleAppChange();
        }

        public void onForegroundServicesChanged(int pid, int uid, int serviceTypes, String packageName, String processName) {
        }

        public void onProcessDied(int pid, int uid, String packageName, String processName) {
        }

        public void onProcessCreated(int pid, int uid, String packageName, String processName) {
        }
    };

    public static AutoInfoManager getInstance(Context context) {
        if (mInstance == null) {
            synchronized (AutoInfoManager.class) {
                if (mInstance == null) {
                    mInstance = new AutoInfoManager(context);
                }
            }
        }
        return mInstance;
    }

    private AutoInfoManager(Context context) {
        this.mSDCImpl = null;
        mContext = context;
        this.mActivityManager = ActivityManagerNative.getDefault();
        initRefference();
        startHandler();
        initBroadCast();
        initSettings();
        initProcessObserver();
        this.mAppManager = AppManager.getInstance();
        this.mSDCImpl = SDCImpl.getInstance(context);
        SensorSceneManager.getInstance(context).initialize();
        this.mBrightnessAdjust = BrightnessAdjust.getInstance(context);
        if (BrightnessInfo.isSupportVico()) {
            mHandler.sendEmptyMessageDelayed(5, 0L);
        }
    }

    private void initRefference() {
        this.mAutoController = AutomaticBrightnessController.getInstance(mContext);
        this.mAutoList = AutoList.getInstance();
        this.mCurveManager = CurveManager.getInstance(mContext);
        this.mMultiMode = MultiModeBrightness.getInstance();
        this.mPocketMode = PocketModeBrightness.getInstance();
        this.mPanelDimmingSimulator = PanelDimmingSimulator.getInstance(mContext);
        this.mGameModeGyroEnhance = GameModeGyroEnhance.getInstance(mContext);
        this.mTrueNorthOps = TrueNorthOperation.getInstance(mContext);
        this.mUserModifyRecorder = UserModifyRecorder.getInstance(mContext);
        this.mVicoMode = AbsVicoBrightness.getInstance(mContext, AutomaticBrightnessController.getInfoThread().getLooper());
        this.mFlipIndBr = FlipIndependentBrightness.getInstance(mContext);
        this.mLightOps = LightOperation.getInstance(mContext);
        this.mLightCoverManager = LightCoverManager.getInstance(mContext);
        this.mAbsDreBrightness = AbsDreBrightness.getInstance(mContext, AutomaticBrightnessController.getInfoThread().getLooper());
        this.mElderBrightness = ElderBrightness.getInstance(mContext);
        this.mSBDBrightness = SBDBrightness.getInstance();
    }

    private void startHandler() {
        mHandler = new SensorInfoHandler(AutomaticBrightnessController.getInfoThread().getLooper());
    }

    private void initBroadCast() {
        mHandler.removeMessages(1);
        mHandler.sendEmptyMessageDelayed(1, 0L);
    }

    private void initSettings() {
        mHandler.removeMessages(2);
        mHandler.sendEmptyMessageDelayed(2, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    private void initProcessObserver() {
        mHandler.removeMessages(4);
        mHandler.sendEmptyMessageDelayed(4, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    private class SensorInfoHandler extends Handler {
        public SensorInfoHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    AutoInfoManager.this.registerBroadCast();
                    break;
                case 2:
                    AutoInfoManager.this.registerSettingsProvider();
                    AutoInfoManager.this.initHighLightThresholdProgress();
                    AutoInfoManager.this.initGameOptimizeProgress();
                    AutoInfoManager.this.initDisablePanelDimming();
                    AutoInfoManager.this.handleCareerModeAutoEnhanceBrightness(false);
                    break;
                case 3:
                    AutoInfoManager.this.updateMunalCurve(msg.arg1, msg.arg2);
                    break;
                case 4:
                    AutoInfoManager.this.registerProcessObserver();
                    break;
                case 5:
                    AutoInfoManager.this.mVicoMode.resetVicoModify();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerBroadCast() {
        this.mIntentFilter = new IntentFilter();
        this.mIntentFilter.addAction("android.intent.action.BOOT_COMPLETED");
        this.mIntentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
        this.mIntentFilter.addAction("android.intent.action.DATE_CHANGED");
        this.mIntentFilter.addAction("android.intent.action.TIME_SET");
        this.mIntentFilter.addAction(ACTION_AI_SCENE);
        this.mIntentFilter.addAction(ACTION_SUPER_PWR);
        this.mIntentFilter.addAction(ACTION_SUPER_PWR_SEND);
        this.mIntentFilter.addAction("android.intent.action.SCREEN_OFF");
        this.mIntentFilter.addAction("android.intent.action.SCREEN_ON");
        this.mIntentFilter.addAction(ACTION_OPTIMIZED_CURVE);
        this.mIntentFilter.addAction("android.intent.action.USER_SWITCHED");
        this.mIntentFilter.addAction("android.intent.action.auto_bright.vico.modify");
        this.mIntentFilter.addAction("android.intent.action.auto_bright.vico.time.policy");
        if (BrightnessConfig.otgRestrictBrightness()) {
            this.mIntentFilter.addAction(ACTION_USB_DEVICE_ATTACHED);
            this.mIntentFilter.addAction(ACTION_USB_DEVICE_DETACHED);
        }
        this.mIntentFilter.addAction("android.bluetooth.a2dp.profile.action.CONNECTION_STATE_CHANGED");
        mContext.registerReceiver(this.mBroadcastReceiver, this.mIntentFilter, null, mHandler, 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerSettingsProvider() {
        mResolver = mContext.getContentResolver();
        mSettingObserver = new SettingsObserver(mHandler);
        mContentObserver = new ContentObserver(mHandler) { // from class: com.vivo.sensor.brightness.info.AutoInfoManager.1
            @Override // android.database.ContentObserver
            public void onChange(boolean selfChange) {
                super.onChange(selfChange);
                AutoInfoManager.this.handleCarCastScreenMode();
            }
        };
        mResolver.registerContentObserver(Settings.System.getUriFor("screen_brightness_float"), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor("screen_brightness_mode"), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(AbsVicoBrightness.KEY_POWER_SAVE_TYPE), true, mSettingObserver, -1);
        if (InfoImpl.OVERSEA) {
            mResolver.registerContentObserver(Settings.Global.getUriFor("low_power"), true, mSettingObserver, -1);
        }
        mResolver.registerContentObserver(Settings.System.getUriFor(POWER_SAVE_SCALE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(PEM_BRIGHT), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Global.getUriFor(CAMERA_MODE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(AI_DRIVE_MODE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(GAME_MODE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(GAME_FRAME_RATE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(DC_DIM_MODE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(LOCK_GAME_BRIGHTNESS), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(CHILD_MODE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor("vico_brightness_nit"), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor("enforce_exit_vico"), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor("vivo_screen_auto_brightness_adj"), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor("night_display_activated"), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(VIVO_SMOOTH_PANELDIMMING_DISABLE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(AbsVicoBrightness.KEY_POWER_SAVE_TYPE), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(FILTER_GYRO_PKG_AND_COEF), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Global.getUriFor(TRUENORTH_QUTERNINO), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(KEY_ANTI_FATIGUE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Global.getUriFor(REFRESH_RATE_MODE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(SENSOR_HUB_LOG_SWITCH), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(COLOR_TEMPERATURE_COEF), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(VICO_DELAY_TIME), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(DRE_MODE_ENABLED), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(PEM_SLEEP_MODE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(SENSOR_LOG_DEBUG), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor("vivo_game_gyro_promotion"), true, mSettingObserver, -1);
        mResolver.registerContentObserver(this.mConnectedUri, true, mContentObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(CAREER_MODE), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(AUTO_ENHANCE_BRIGHTNESS), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(ADD_ENABLED), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(ADD_FUNC), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(ADD_ELDER_LEVEL), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.Secure.getUriFor(COLOR_TEMPERATURE_COEF_SBD), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(GAME_CUBE_ENABLE), false, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(GAME_GYRO_DELAY_PROMOTION), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(GAME_GYRO_SHAKE_PROMOTION), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(GAME_GYRO_DATA_PREDICTION), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(GAME_SDK_FPS), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(PERSONAL_CURVE_ENABLE), true, mSettingObserver, -1);
        mResolver.registerContentObserver(Settings.System.getUriFor(PERSONAL_CURVE_CASE), true, mSettingObserver, -1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initHighLightThresholdProgress() {
        float highLightThresholdProgress = this.mBrightnessAdjust.float2Adj(0.8f, true);
        SElog.i(TAG, "highLightThresholdProgress initial: " + highLightThresholdProgress);
        Settings.System.putFloatForUser(mResolver, "lcm_highbrightness_float", highLightThresholdProgress, ActivityManager.getCurrentUser());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initGameOptimizeProgress() {
        float gameOptimizeProgress = this.mBrightnessAdjust.float2Adj(BrightnessConfig.gameOptimizedBright(), false);
        SElog.i(TAG, "GameOptimizeProgress initial: " + gameOptimizeProgress);
        Settings.System.putFloatForUser(mResolver, "game_optimize_brightness", gameOptimizeProgress, ActivityManager.getCurrentUser());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initDisablePanelDimming() {
        SElog.i(TAG, "initDisablePanelDimming: 0");
        Settings.Secure.putIntForUser(mResolver, VIVO_SMOOTH_PANELDIMMING_DISABLE, 0, ActivityManager.getCurrentUser());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMunalCurve(int pastLux, int brightness) {
        if (BrightnessConfig.isUnderLight()) {
            int currentLux = LuxManager.getInstance().getPastAverageLux();
            if (currentLux - pastLux > 100 || pastLux - currentLux > 50) {
                pastLux = currentLux;
            }
        }
        BrightnessInfo.setUserDrag(false);
        BrightnessInfo.setBrightnessBarDrag(false);
        this.mCurveManager.setUserModifyInfo(pastLux, brightness);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerProcessObserver() {
        try {
            this.mActivityManager.registerVivoProcessObserver(this.mProcessObserver, 1);
        } catch (Exception e) {
            SElog.i(TAG, "registerProcessObserver failed: " + e);
        }
    }

    private void unregisterProcessObserver() {
        try {
            this.mActivityManager.unregisterVivoProcessObserver(this.mProcessObserver);
        } catch (Exception e) {
            SElog.i(TAG, "unregisterProcessObserver failed: " + e);
        }
    }

    private final class SensorInfoBroadCastReceiver extends BroadcastReceiver {
        private SensorInfoBroadCastReceiver() {
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Removed duplicated region for block: B:7:0x0029  */
        @Override // android.content.BroadcastReceiver
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void onReceive(android.content.Context r7, android.content.Intent r8) {
            /*
                Method dump skipped, instructions count: 438
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vivo.sensor.brightness.info.AutoInfoManager.SensorInfoBroadCastReceiver.onReceive(android.content.Context, android.content.Intent):void");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBootComplete() {
        SElog.i(TAG, "handleBootComplete");
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null && (this.mLightCoverManager.getLightCoverType() == 2 || BrightnessConfig.useLightCoverTouch())) {
            callback.registerLightCover();
        }
        MinimumBrightness.getInstance().notifyBootComplete();
        try {
            int mode = Settings.System.getIntForUser(mResolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
            AnimateBrightness.getInstance().autoModeChange(mode);
            BrightnessInfo.setAutoMode(mode);
            if (mode == 0) {
                BrightnessInfo.setWaitingFirstLux(false);
                BrightnessImpl.setAutoBrightness(-1.0f);
            }
            handleCameraMode();
            handlePowerSave();
            handlePowerSaveScale();
            Settings.Global.putInt(mResolver, IMANAGER_BRIGHT_ALLOW, 1);
            if (BrightnessInfo.isSupportVico()) {
                this.mVicoMode.vicoBootCompleted();
            }
            this.mVicoMode.getVicoState();
            String value = Settings.System.getStringForUser(mResolver, "screen_brightness_float", ActivityManager.getCurrentUser());
            if (value == null) {
                SElog.e(TAG, "SCREEN_BRIGHTNESS_FLOAT = null");
                Settings.System.putFloatForUser(mResolver, "screen_brightness_float", 0.4f, ActivityManager.getCurrentUser());
            }
            BrightnessInfo.setCurrentBrightFloat(Settings.System.getFloatForUser(mResolver, "screen_brightness_float", 0.4f, ActivityManager.getCurrentUser()));
            this.mLastUserId = ActivityManager.getCurrentUser();
            handleSensorLogSwitch();
            this.mGameModeGyroEnhance.parseGameSdkFpsMap(Settings.System.getStringForUser(mResolver, GAME_SDK_FPS, ActivityManager.getCurrentUser()));
            this.mGameModeGyroEnhance.initGameGrypDelayPromotionMap(Settings.System.getStringForUser(mResolver, GAME_GYRO_DELAY_PROMOTION, ActivityManager.getCurrentUser()));
            this.mGameModeGyroEnhance.initGameGrypAntiShakePromotionMap(Settings.System.getStringForUser(mResolver, GAME_GYRO_SHAKE_PROMOTION, ActivityManager.getCurrentUser()));
            handleGameGyroDataPrediction();
            handleDreEnable();
            handlePemBright();
            handleElderBrightness();
            handleGameEyeProtect();
            initSBDSettings();
        } catch (Exception e) {
            SElog.e(TAG, "handleBootComplete failed = " + e);
        }
        LastModeBrightness.getInstance().addLastModeStatusListener(mContext);
        SElog.d(TAG, "BootComplete!");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSceneChange(Intent intent) {
        try {
            int scene = intent.getIntExtra("type", 0);
            MinimumBrightness.getInstance().updateSceneType(scene);
        } catch (Exception e) {
            SElog.e(TAG, "handleSceneChange failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSuperPwrChange(Intent intent) {
        try {
            if (!intent.getExtra("sps_action").equals("start")) {
                intent.getExtra("sps_action").equals("entered");
            }
        } catch (Exception e) {
            SElog.i(TAG, "handleSuperPwrChange failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenOff() {
        if (BrightnessInfo.isSupportVico()) {
            this.mVicoMode.vicoScreenOff();
        }
        BrightnessInfo.setUserDrag(false);
        BrightnessInfo.setBrightnessBarDrag(false);
        if (BrightnessInfo.isCameraMode()) {
            BrightnessInfo.setCameraUserDrag(false);
        }
        if (BrightnessInfo.needOptimizedCurve()) {
            CurveOptimizedTime.getInstance(mContext).setOptimizedAlarm();
        }
        if (BrightnessConfig.isUseLearnedDarkBrightness()) {
            LearnedDarkBrightness.getInstance().notifySscreenOff();
        }
        if (BrightnessConfig.useLcmSmooth()) {
            InfoManager.getInstance(mContext).updateInvisibleBrightness(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenOn() {
        CurveOptimizedTime.getInstance(mContext).cancelOptimizedAlarm();
        if (BrightnessConfig.isUseLearnedDarkBrightness()) {
            LearnedDarkBrightness.getInstance().notifySscreenOn();
        }
        if (BrightnessInfo.isSupportVico() && !this.mVicoMode.filpAndFolded()) {
            this.mVicoMode.vicoScreenOn();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOptimizedCurve() {
        if (BrightnessInfo.needOptimizedCurve()) {
            CurveSwitch.getInstance(mContext).optimizedCurve();
            SElog.i(TAG, "handleOptimizedCurve!");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUserSwitch() {
        SElog.i(TAG, "handleUserSwitch , currentUser : " + ActivityManager.getCurrentUser());
        handlePersonalCurveChanged();
        handleVicoEnable();
        CurveSwitch.getInstance(mContext).handleUserSwitch();
        int mode = Settings.System.getIntForUser(mResolver, "screen_brightness_mode", 1, ActivityManager.getCurrentUser());
        handleAIDriveModeChange();
        handleCameraMode();
        BrightnessInfo.setAutoMode(mode);
        AnimateBrightness.getInstance().autoModeChange(mode);
        if (mode == 1) {
            AutomaticBrightnessController.calcNewBrightness();
        }
        InfoImpl.getDPCCallback().updateVivoSensorState(5);
        handlePowerSave();
        handlePowerSaveScale();
        handleDreEnable();
        handleSyncAdj();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOtgAttached(boolean attached) {
        SElog.i(TAG, "handleOtgAttached = " + attached);
        if (this.mOtgAttached && !attached && !BrightnessInfo.getLoopRunningFlag()) {
            float br = BrightnessInfo.getCurrentBrightFloat();
            if (br > 0.76d) {
                int lcm = CurveConfig.algo2Lcm(br);
                float newBr = CurveConfig.lcm2Algo(lcm - 2);
                SElog.d(TAG, "before otg br = " + br + ", lcm=" + lcm + ", newBr = " + newBr);
                Settings.System.putFloatForUser(mResolver, "screen_brightness_float", newBr, ActivityManager.getCurrentUser());
                Settings.System.putStringForUser(mResolver, "screen_brightness_change_by", "root", ActivityManager.getCurrentUser());
            }
        }
        this.mOtgAttached = attached;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBluetoothStateChange(Intent intent) {
        BluetoothDevice btDevice = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
        int btState = intent.getIntExtra("android.bluetooth.profile.extra.STATE", 0);
        SElog.d(TAG, "btDevice: " + (btDevice != null ? btDevice.toString() : "null") + " ,btState: " + btState);
        if (btState == 2) {
            if (btDevice != null && btDevice.isCarKitDevice()) {
                this.mCarKitMode = true;
            }
        } else if (btState == 0 || btState == 3) {
            this.mCarKitMode = false;
        }
        handleDriveModeChange(this.mAIDriveMode, this.mCarKitMode, this.mCarCastScreenMode);
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyCarKitModeChange(this.mCarKitMode);
        }
    }

    private final class SettingsObserver extends ContentObserver {
        public SettingsObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            try {
                if (Settings.System.getUriFor("screen_brightness_float").equals(uri)) {
                    AutoInfoManager.this.handleScreenBrightnessFloat();
                } else if (Settings.System.getUriFor("screen_brightness_mode").equals(uri)) {
                    AutoInfoManager.this.handleAutoMode();
                    AutoInfoManager.this.handleCameraMode();
                    AutoInfoManager.this.handleCareerModeAutoEnhanceBrightness(true);
                } else if (Settings.Global.getUriFor(AutoInfoManager.CAMERA_MODE).equals(uri)) {
                    AutoInfoManager.this.handleCameraMode();
                } else if (Settings.Secure.getUriFor(AbsVicoBrightness.KEY_POWER_SAVE_TYPE).equals(uri) || Settings.Global.getUriFor("low_power").equals(uri)) {
                    AutoInfoManager.this.handlePowerSave();
                    AutoInfoManager.this.mVicoMode.getSaveTypeVico();
                } else if (Settings.System.getUriFor(AutoInfoManager.PEM_BRIGHT).equals(uri)) {
                    AutoInfoManager.this.handlePemBright();
                } else if (Settings.System.getUriFor(AutoInfoManager.POWER_SAVE_SCALE).equals(uri)) {
                    AutoInfoManager.this.handlePowerSaveScale();
                } else if (Settings.System.getUriFor(AutoInfoManager.AI_DRIVE_MODE).equals(uri)) {
                    AutoInfoManager.this.handleAIDriveModeChange();
                } else if (Settings.System.getUriFor(AutoInfoManager.GAME_MODE).equals(uri)) {
                    AutoInfoManager.this.handleGameModeChange();
                    AutoInfoManager.this.handleGameFrameRateChange();
                } else if (Settings.System.getUriFor(AutoInfoManager.GAME_FRAME_RATE).equals(uri) || Settings.System.getUriFor(AutoInfoManager.DC_DIM_MODE).equals(uri)) {
                    AutoInfoManager.this.handleGameFrameRateChange();
                } else if (Settings.System.getUriFor(AutoInfoManager.LOCK_GAME_BRIGHTNESS).equals(uri)) {
                    AutoInfoManager.this.handleLockBrightnessChange();
                } else if (Settings.Secure.getUriFor(AutoInfoManager.CHILD_MODE).equals(uri)) {
                    AutoInfoManager.this.handleChildModeChange();
                } else if (uri.equals(Settings.Secure.getUriFor("night_display_activated"))) {
                    AutoInfoManager.this.mVicoMode.getVicoState();
                    AutoInfoManager.this.mVicoMode.getVicoMode();
                    AutoInfoManager.this.handleDreEnable();
                    AutoInfoManager.this.handleGameEyeProtect();
                    AutoInfoManager.this.mSBDBrightness.notifyEyeProtectState(Settings.Secure.getIntForUser(AutoInfoManager.mResolver, "night_display_activated", 0, ActivityManager.getCurrentUser()));
                } else if (!uri.equals(Settings.System.getUriFor(AbsVicoBrightness.KEY_POWER_SAVE_TYPE))) {
                    if (uri.equals(Settings.System.getUriFor("vico_brightness_nit")) || uri.equals(Settings.System.getUriFor("enforce_exit_vico"))) {
                        AutoInfoManager.this.mVicoMode.getVicoState();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.KEY_ANTI_FATIGUE))) {
                        AutoInfoManager.this.handleVicoEnable();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.FILTER_GYRO_PKG_AND_COEF))) {
                        AutoInfoManager.this.handleGameModeGyroEnhanceChanged();
                    } else if (Settings.System.getUriFor("vivo_screen_auto_brightness_adj").equals(uri)) {
                        AutoInfoManager.this.handleAdjChanged();
                    } else if (uri.equals(Settings.Global.getUriFor(AutoInfoManager.TRUENORTH_QUTERNINO))) {
                        AutoInfoManager.this.handleTrueNorth();
                    } else if (uri.equals(Settings.Secure.getUriFor(AutoInfoManager.VIVO_SMOOTH_PANELDIMMING_DISABLE))) {
                        AutoInfoManager.this.handleDisableDimming();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.FLIP_BRIGHTNESS_INDEPENDENT_MODE))) {
                        AutoInfoManager.this.mFlipIndBr.handleFlipIndependentMode(false);
                    } else if (uri.equals(Settings.Global.getUriFor(AutoInfoManager.REFRESH_RATE_MODE))) {
                        AutoInfoManager.this.handleRefreshRateMode();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.SENSOR_HUB_LOG_SWITCH))) {
                        AutoInfoManager.this.handleSensorLogSwitch();
                    } else if (uri.equals(Settings.Secure.getUriFor(AutoInfoManager.COLOR_TEMPERATURE_COEF))) {
                        AutoInfoManager.this.handleColorTempetatureCoef();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.VICO_DELAY_TIME))) {
                        AutoInfoManager.this.handleVicoDelayTimeChange();
                    } else if (uri.equals(Settings.Secure.getUriFor(AutoInfoManager.DRE_MODE_ENABLED))) {
                        AutoInfoManager.this.handleDreEnable();
                        AutoInfoManager.this.mSBDBrightness.notifyIntelligentEyeProtectState(Settings.Secure.getIntForUser(AutoInfoManager.mResolver, AutoInfoManager.DRE_MODE_ENABLED, 0, ActivityManager.getCurrentUser()));
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.PEM_SLEEP_MODE))) {
                        AutoInfoManager.this.handlePemSleepModeChange();
                    } else if (uri.equals(Settings.Secure.getUriFor(AutoInfoManager.SENSOR_LOG_DEBUG))) {
                        AutoInfoManager.this.handleSensorLogDebugChange();
                    } else if (uri.equals(Settings.System.getUriFor("vivo_game_gyro_promotion"))) {
                        AutoInfoManager.this.handleGameGyroPromotion();
                    } else if (uri.equals(Settings.Secure.getUriFor(AutoInfoManager.CAREER_MODE)) || uri.equals(Settings.Secure.getUriFor(AutoInfoManager.AUTO_ENHANCE_BRIGHTNESS))) {
                        AutoInfoManager.this.handleCareerModeAutoEnhanceBrightness(false);
                    } else if (uri.equals(Settings.Secure.getUriFor(AutoInfoManager.ADD_ENABLED)) || uri.equals(Settings.Secure.getUriFor(AutoInfoManager.ADD_FUNC)) || uri.equals(Settings.Secure.getUriFor(AutoInfoManager.ADD_ELDER_LEVEL))) {
                        AutoInfoManager.this.handleElderBrightness();
                    } else if (uri.equals(Settings.Secure.getUriFor(AutoInfoManager.COLOR_TEMPERATURE_COEF_SBD))) {
                        AutoInfoManager.this.handleColorTempetatureCoefSBD();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.GAME_CUBE_ENABLE))) {
                        AutoInfoManager.this.handleGameCubeChange();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.GAME_GYRO_DELAY_PROMOTION))) {
                        AutoInfoManager.this.handleGameGyroDelayPromotion();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.GAME_GYRO_SHAKE_PROMOTION))) {
                        AutoInfoManager.this.handleGameGyroAntiShakePromotion();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.GAME_GYRO_DATA_PREDICTION))) {
                        AutoInfoManager.this.handleGameGyroDataPrediction();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.GAME_SDK_FPS))) {
                        AutoInfoManager.this.handleGameFpsChange();
                    } else if (uri.equals(Settings.System.getUriFor(AutoInfoManager.PERSONAL_CURVE_ENABLE)) || uri.equals(Settings.System.getUriFor(AutoInfoManager.PERSONAL_CURVE_CASE))) {
                        AutoInfoManager.this.handlePersonalCurveChanged();
                    }
                }
            } catch (Exception e) {
                SElog.e(AutoInfoManager.TAG, "SettingsObserver failed: " + e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenBrightnessFloat() {
        float brightness = Settings.System.getFloatForUser(mResolver, "screen_brightness_float", 0.4f, ActivityManager.getCurrentUser());
        BrightnessInfo.setCurrentBrightFloat(brightness);
        this.mFlipIndBr.updateFlipIndBr(brightness);
        String changeBy = Settings.System.getStringForUser(mResolver, "screen_brightness_change_by", ActivityManager.getCurrentUser());
        String adjChangeBy = Settings.System.getStringForUser(mResolver, "brightness_adj_change_by", ActivityManager.getCurrentUser());
        if (changeBy == null || changeBy.equals("")) {
            changeBy = "unknown";
        }
        if (!changeBy.equals(VivoThemeZipFile.PKG_ANDROID) && this.mAutoList.isAdjWhiteList(changeBy) && !BrightnessInfo.getAutoEnabledInfo()) {
            float adj = AutomaticBrightnessController.getInstance(mContext).float2Adj(brightness);
            Settings.System.putFloatForUser(mResolver, "vivo_screen_auto_brightness_adj", adj, ActivityManager.getCurrentUser());
        }
        if (BrightnessConfig.isUseLearnedDarkBrightness()) {
            LearnedDarkBrightness.getInstance().notifyBrightness(brightness);
        }
        if (this.mUserModifyRecorder != null) {
            this.mUserModifyRecorder.notifyBrightnessFloatChange(brightness, adjChangeBy);
        }
        sendUpdateMualCurve(changeBy, brightness, adjChangeBy);
        updateMualBrightness(changeBy, brightness, adjChangeBy);
    }

    private int handleUserDragLux() {
        if (!BrightnessConfig.isUnderLight()) {
            return LuxManager.getInstance().getPastAverageLux();
        }
        long now = SystemClock.elapsedRealtime();
        if (now - this.mLastUserDragTs > 100 || this.mUserDragLux == -1) {
            this.mUserDragLux = LuxManager.getInstance().getPastAverageLux();
        }
        this.mLastUserDragTs = now;
        return this.mUserDragLux;
    }

    private void sendUpdateMualCurve(String changeBy, float brightness, String adjChangeBy) {
        if ((this.mAutoList.isChangeByUser(changeBy) || this.mAutoList.isAdjWhiteList(adjChangeBy)) && isMualBrightnessValid(adjChangeBy)) {
            if (BrightnessInfo.isCameraMode()) {
                BrightnessInfo.setCameraUserDrag(true);
            }
            BrightnessInfo.setUserDrag(true);
            Message msg = Message.obtain();
            msg.what = 3;
            int pastLux = handleUserDragLux();
            msg.arg1 = pastLux >= 0 ? pastLux : BrightnessInfo.getCurrentLux();
            msg.arg2 = CurveConfig.algoFloat2AlgoInt(brightness);
            mHandler.removeMessages(3);
            mHandler.sendMessageDelayed(msg, 500L);
        }
    }

    private void updateMualBrightness(String changeBy, float brightness, String adjChangeBy) {
        if ((this.mAutoList.isAutoChangeWhiteList(changeBy) || this.mAutoList.isAdjWhiteList(adjChangeBy)) && isMualBrightnessValid(adjChangeBy)) {
            BrightnessImpl.setAutoBrightness(brightness);
            VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
            if (callback != null) {
                callback.updateVivoSensorState(6);
            }
        }
    }

    private boolean isMualBrightnessValid(String pkg) {
        return BrightnessInfo.getAutoEnabledInfo() && (!"com.android.settings".equals(pkg) || "com.android.settings".equals(BrightnessImpl.getForegroundPkg()));
    }

    private void updateWindowBrightness(String changeBy, float brightness) {
        if (this.mAutoList.isAutoChangeWhiteList(changeBy) && !changeBy.equals(VivoThemeZipFile.PKG_ANDROID)) {
            WindowBrightness.getInstance().updateWindowBrightness(brightness);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAutoMode() {
        int mode = Settings.System.getIntForUser(mResolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
        if (this.mUserModifyRecorder != null) {
            this.mUserModifyRecorder.notifyBrightnessModeChange(mode);
        }
        String offBy = Settings.System.getStringForUser(mResolver, "screen_brightness_mode_off_by", ActivityManager.getCurrentUser());
        if (mode == 0) {
            if (!CHILD_MODE_PKG_NAME.equals(offBy)) {
                if (SYSTEM_UI.equals(offBy) && BrightnessConfig.getUserModifyVer() >= 3) {
                    BrightnessInfo.setSystemUICloseAutoMode(true);
                } else {
                    this.mCurveManager.resetCurrentCurve();
                }
                MinimumBrightness.getInstance().setDarkUserModified(false);
            }
            BrightnessInfo.setUserDrag(false);
            BrightnessInfo.setBrightnessBarDrag(false);
            BrightnessInfo.setWaitingFirstLux(false);
            if (BrightnessInfo.isCameraMode()) {
                BrightnessInfo.setCameraUserDrag(false);
            }
            mHandler.removeMessages(3);
            BrightnessImpl.setAutoBrightness(-1.0f);
            this.mAppManager.notifyAutoModeClosed(offBy);
        } else {
            this.mAppManager.notifyAutoModeOpened();
            AutomaticBrightnessController.calcNewBrightness();
        }
        recoverBrightnessAdj(BrightnessInfo.isAutoMode(), mode == 1, offBy);
        WindowBrightness.getInstance().autoModeChange(offBy);
        AnimateBrightness.getInstance().autoModeChange(mode);
        BrightnessInfo.setAutoMode(mode);
        if (BrightnessInfo.isSupportVico()) {
            this.mVicoMode.getAutoMode();
        }
        if (BrightnessInfo.isSupportDre()) {
            this.mAbsDreBrightness.notifyAutoMode();
        }
        this.mLightCoverManager.handleAutoMode(mode);
    }

    private void recoverBrightnessAdj(boolean lastMode, boolean mode, String offBy) {
        if (lastMode && mode && "com.android.settings".equals(offBy) && !"com.android.settings".equals(BrightnessImpl.getForegroundPkg())) {
            float adj = AutomaticBrightnessController.getInstance(mContext).float2Adj(BrightnessImpl.getAutoBrightness());
            Settings.System.putFloatForUser(mResolver, "screen_brightness_float", BrightnessImpl.getAutoBrightness(), ActivityManager.getCurrentUser());
            Settings.System.putFloatForUser(mResolver, "vivo_screen_auto_brightness_adj", adj, ActivityManager.getCurrentUser());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCameraMode() {
        int cameraMode = Settings.Global.getInt(mResolver, CAMERA_MODE, 0);
        int autoBrightnessMode = Settings.System.getIntForUser(mResolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
        int cameraPromoteBrightnessMode = (cameraMode == 1 && autoBrightnessMode == 1) ? 1 : 0;
        if (this.mCameraMode == cameraPromoteBrightnessMode) {
            return;
        }
        if (this.mCameraMode != -1) {
            AnimateBrightness.getInstance().cameraModeChange(cameraPromoteBrightnessMode);
        }
        this.mCameraMode = cameraPromoteBrightnessMode;
        this.mMultiMode.cameraModeChange(cameraPromoteBrightnessMode);
        BrightnessInfo.setCameraMode(cameraPromoteBrightnessMode == 1);
        CurveSwitch.getInstance(mContext).onCameraModeChanged();
        if (cameraPromoteBrightnessMode == 0) {
            BrightnessInfo.setCameraUserDrag(false);
        }
        if (cameraPromoteBrightnessMode > 0) {
            Settings.Global.putInt(mResolver, CAMERA_BRIGHT, InfoImpl.getCurrentLcm());
        } else {
            Settings.Global.putInt(mResolver, CAMERA_BRIGHT, -1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePowerSave() {
        int lowPowerValue = 0;
        boolean z = true;
        int powerSaveTypeValue = Settings.Secure.getIntForUser(mResolver, AbsVicoBrightness.KEY_POWER_SAVE_TYPE, 1, ActivityManager.getCurrentUser());
        if (InfoImpl.OVERSEA) {
            lowPowerValue = Settings.Global.getInt(mResolver, "low_power", 0);
        }
        if (lowPowerValue != 1 && powerSaveTypeValue != 2) {
            z = false;
        }
        boolean powerSaveMode = z;
        this.mMultiMode.powerSaveModeChange(powerSaveMode);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePowerSaveScale() {
        float scale = Settings.System.getFloatForUser(mResolver, POWER_SAVE_SCALE, this.mPowerSaveScale, ActivityManager.getCurrentUser());
        this.mMultiMode.powerSaveScaleChange(scale);
        this.mPowerSaveScale = scale;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePemBright() {
        int scale = 0;
        int pemRate = 0;
        try {
            scale = Settings.System.getIntForUser(mResolver, PEM_BRIGHT, 0, ActivityManager.getCurrentUser());
            pemRate = Settings.Global.getInt(mResolver, PEM_RATE, 0);
        } catch (Exception e) {
            SElog.i(TAG, "handlePemBright failed = " + e);
        }
        if (AnimateBrightness.getInstance().isJustScreenOn()) {
            SElog.i(TAG, "screen on time < 1s, don't set pem bright");
        } else {
            BrightnessInfo.setPemRate(pemRate);
            PemBrightness.getInstance().pemBrightChange(scale, pemRate);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAIDriveModeChange() {
        int AIDriveMode = Settings.System.getIntForUser(mResolver, AI_DRIVE_MODE, 0, ActivityManager.getCurrentUser());
        this.mAIDriveMode = AIDriveMode == 1;
        handleDriveModeChange(this.mAIDriveMode, this.mCarKitMode, this.mCarCastScreenMode);
        this.mMultiMode.AIDriveModeChange(AIDriveMode);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameModeChange() {
        int mode = Settings.System.getIntForUser(mResolver, GAME_MODE, 0, ActivityManager.getCurrentUser());
        GameBrightness.getInstance().gameModeChange(mode);
        CurveSwitch.getInstance(mContext).gameModeChange();
        ProxInfoManager.getInstance(mContext).handleGameModeChange(mode);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameFrameRateChange() {
        boolean gameFrameRateMode = false;
        boolean gameCrack = 90 == Settings.System.getIntForUser(mResolver, GAME_FRAME_RATE, 0, ActivityManager.getCurrentUser());
        boolean gameMode = 1 == Settings.System.getIntForUser(mResolver, GAME_MODE, 0, ActivityManager.getCurrentUser());
        boolean dcDimMode = 1 == Settings.System.getIntForUser(mResolver, DC_DIM_MODE, 0, ActivityManager.getCurrentUser());
        if (gameCrack && gameMode && dcDimMode) {
            gameFrameRateMode = true;
        }
        BrightnessInfo.setGameFrameRateMode(gameFrameRateMode);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleLockBrightnessChange() {
        int lock = Settings.System.getIntForUser(mResolver, LOCK_GAME_BRIGHTNESS, 0, ActivityManager.getCurrentUser());
        GameBrightness.getInstance().lockBrightnessChange(lock);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleChildModeChange() {
        boolean mode = false;
        try {
            String value = Settings.Secure.getStringForUser(mResolver, CHILD_MODE, ActivityManager.getCurrentUser());
            if (value.equals("true")) {
                mode = true;
            }
        } catch (Exception e) {
            SElog.i(TAG, "handleChildModeChange failed = " + e);
        }
        CurveSwitch.getInstance(mContext).childModeChange(mode);
        BrightnessInfo.setChildMode(mode);
        AutomaticBrightnessController.calcNewBrightness();
        SceneChangeReason.setChangeReason(mode ? 18 : 19);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVicoEnable() {
        try {
            int vicoEnabled = Settings.System.getIntForUser(mResolver, KEY_ANTI_FATIGUE, ActivityManager.getCurrentUser());
            BrightnessInfo.setVicoEnable(vicoEnabled == 1);
            CurveSwitch.getInstance(mContext).vicoModeChange(vicoEnabled == 1);
            SElog.i(TAG, "handleVicoEnable vicoEnabled = " + vicoEnabled);
            this.mVicoMode.getVicoState();
            this.mVicoMode.getVicoMode();
        } catch (Exception e) {
            SElog.i(TAG, "handleVicoEnable failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVicoDelayTimeChange() {
        try {
            int delayTime = Settings.System.getIntForUser(mResolver, VICO_DELAY_TIME, ActivityManager.getCurrentUser());
            SElog.i(TAG, "handleVicoDelayTimeChange  = " + delayTime);
            this.mVicoMode.setDelayTime(delayTime);
        } catch (Exception e) {
            SElog.i(TAG, "handleVicoDelayTimeChange failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDreEnable() {
        try {
            if (BrightnessInfo.isSupportDre()) {
                this.mAbsDreBrightness.handleDreEnable();
            }
        } catch (Exception e) {
            SElog.i(TAG, "handleDreEnable failed = " + e);
        }
    }

    private void handleSyncAdj() {
        try {
            float lastAdj = Settings.System.getFloatForUser(mResolver, "vivo_screen_auto_brightness_adj", this.mLastUserId);
            this.mLastUserId = ActivityManager.getCurrentUser();
            Settings.System.putFloatForUser(mResolver, "vivo_screen_auto_brightness_adj", lastAdj, this.mLastUserId);
        } catch (Settings.SettingNotFoundException e) {
            SElog.i(TAG, "handleSyncAdj failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameEyeProtect() {
        try {
            int eyeProtectState = Settings.Secure.getIntForUser(mResolver, "night_display_activated", 0, ActivityManager.getCurrentUser());
            GameBrightness.getInstance().setEyeProtectMode(eyeProtectState);
        } catch (Exception e) {
            SElog.i(TAG, "handleGameEyeProtect failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameModeGyroEnhanceChanged() throws NumberFormatException {
        String parameter;
        String packageName = "";
        int x = 0;
        int y = 0;
        try {
            parameter = Settings.System.getStringForUser(mResolver, FILTER_GYRO_PKG_AND_COEF, ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.i(TAG, "handleGameModeGyroEnhanceChanged failed = " + e);
        }
        if (parameter.equals("")) {
            return;
        }
        String[] strs = parameter.split(",");
        packageName = strs[0];
        x = Integer.parseInt(strs[1]);
        y = Integer.parseInt(strs[2]);
        if (x < 100 || y < 100) {
            return;
        }
        this.mGameModeGyroEnhance.NotifyGyroInfo(packageName, x, y);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameGyroPromotion() throws NumberFormatException {
        String param;
        String pkg = "";
        int state = 0;
        try {
            param = Settings.System.getStringForUser(mResolver, "vivo_game_gyro_promotion", ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.i(TAG, "handle game gyro promotion err = " + e);
        }
        if (param != null && !param.equals("")) {
            String[] params = param.split("@");
            if (params != null && params.length > 1) {
                state = Integer.parseInt(params[0]);
                pkg = params[1];
            }
            this.mGameModeGyroEnhance.notifyGyroPromotionInfo(pkg, state);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAdjChanged() {
        String adjChangeBy = Settings.System.getStringForUser(mResolver, "brightness_adj_change_by", ActivityManager.getCurrentUser());
        if (SYSTEM_UI.equals(adjChangeBy) || "com.android.settings".equals(adjChangeBy)) {
            BrightnessInfo.setBrightnessBarDrag(true);
        }
        if (this.mAutoList.isAdjWhiteList(adjChangeBy)) {
            float adj = Settings.System.getFloatForUser(mResolver, "vivo_screen_auto_brightness_adj", 0.0f, ActivityManager.getCurrentUser());
            WindowBrightness.getInstance().updateApplicationProgressBar(adj, adjChangeBy);
            float algoBrightness = this.mBrightnessAdjust.adj2Float(adj);
            SElog.i(TAG, "adj2Float progress: " + adj + "; algoBrightness " + algoBrightness);
            Settings.System.putFloatForUser(mResolver, "screen_brightness_float", algoBrightness, ActivityManager.getCurrentUser());
            this.mFlipIndBr.updateFlipIndBr(algoBrightness);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTrueNorth() {
        try {
            String trueNorthMessage = Settings.Global.getString(mResolver, TRUENORTH_QUTERNINO);
            String trueNorthTs1 = Settings.Global.getString(mResolver, TRUENORTH_TS1);
            String trueNorthTs2 = Settings.Global.getString(mResolver, TRUENORTH_TS2);
            SElog.i(TAG, "handleTrueNorth value = " + trueNorthMessage + "; trueNorthTs1 = " + trueNorthTs1 + "; trueNorthTs2 = " + trueNorthTs2);
            if (!trueNorthMessage.equals("0,0,0,0")) {
                this.mTrueNorthOps.sendTrueNorthMessagesToDriver(trueNorthMessage, trueNorthTs1, trueNorthTs2);
                Settings.Global.putString(mResolver, TRUENORTH_QUTERNINO, "0,0,0,0");
            }
        } catch (Exception e) {
            SElog.i(TAG, "handleTrueNorth failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDisableDimming() {
        try {
            int dimmingDisableSwitch = Settings.Secure.getIntForUser(mResolver, VIVO_SMOOTH_PANELDIMMING_DISABLE, 0, ActivityManager.getCurrentUser());
            BrightnessInfo.setDimmingDisableSwitch(dimmingDisableSwitch);
            this.mPanelDimmingSimulator.disablePanelDimming(dimmingDisableSwitch);
            SElog.i(TAG, "dimmingDisableSwitch = " + dimmingDisableSwitch);
        } catch (Exception e) {
            SElog.i(TAG, "dimmingDisableSwitch failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRefreshRateMode() {
        try {
            int refreshRateMode = Settings.Global.getInt(mResolver, REFRESH_RATE_MODE, -1);
            if (refreshRateMode == 60) {
                this.mLightOps.notifyRefreshRate(refreshRateMode);
            } else {
                this.mLightOps.notifyRefreshRate(120);
            }
            SElog.i(TAG, "refreshRateMode = " + refreshRateMode);
        } catch (Exception e) {
            SElog.i(TAG, "refreshRateMode failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSensorLogSwitch() {
        int[] cmd = {0, 0, 0};
        SensorTestResult result = new SensorTestResult();
        FactoryOperationImpl mFactory = FactoryOperationImpl.getInstance(mContext);
        try {
            int sensorLogSwitch = Settings.System.getIntForUser(mResolver, SENSOR_HUB_LOG_SWITCH, 0, ActivityManager.getCurrentUser());
            cmd[0] = sensorLogSwitch;
            SElog.i(TAG, "handleSensorLogSwitch = " + sensorLogSwitch);
            if (mFactory != null) {
                mFactory.vivoSensorTest(VivoSensorTest.SENSOR_ISLAND_CONTROLL, result, cmd, 0L);
            }
        } catch (Exception e) {
            SElog.e(TAG, "Get Setting SENSOR_LOG_SWITCH Failed:" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleColorTempetatureCoef() {
        float colorTemperatureCoef = Settings.Secure.getFloat(mResolver, COLOR_TEMPERATURE_COEF, -1.0f);
        SElog.i(TAG, "colorTemperatureCoef = " + colorTemperatureCoef);
        this.mMultiMode.colorTemperatureCoefChange(colorTemperatureCoef);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePemSleepModeChange() {
        try {
            int pemSleepMode = Settings.System.getIntForUser(mResolver, PEM_SLEEP_MODE, 0, ActivityManager.getCurrentUser());
            BrightnessInfo.setPemSleepMode(pemSleepMode);
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyPemSleepModeChange(pemSleepMode);
            }
            SElog.i(TAG, "set PemSleepMode = " + pemSleepMode);
        } catch (Exception e) {
            SElog.i(TAG, "handlePemSleepModeChange failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSensorLogDebugChange() {
        try {
            int sensorLogDebug = Settings.Secure.getIntForUser(mResolver, SENSOR_LOG_DEBUG, 0, ActivityManager.getCurrentUser());
            BrightnessInfo.setSensorLogDebug(sensorLogDebug);
            SElog.i(TAG, "sensorLogDebug = " + sensorLogDebug);
        } catch (Exception e) {
            SElog.i(TAG, "handleSensorLogDebugChange failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCarCastScreenMode() {
        try {
            String castValue = SystemProperties.get(VIVO_CAST_SCREEN_SETTINGS_VALUE, "unkown").toLowerCase().trim();
            this.mCarCastScreenMode = "1".equals(castValue);
            SElog.d(TAG, "carCastScreenMode changed = " + this.mCarCastScreenMode);
            handleDriveModeChange(this.mAIDriveMode, this.mCarKitMode, this.mCarCastScreenMode);
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyCarCastScreenModeChange(this.mCarCastScreenMode);
            }
        } catch (Exception e) {
            SElog.i(TAG, "handleCarCastScreenMode failed = " + e);
        }
    }

    private void handleDriveModeChange(boolean AIDriveMode, boolean carKitMode, boolean carCastScreenMode) {
        boolean driveMode = AIDriveMode || carKitMode || carCastScreenMode;
        if (BrightnessConfig.supportDriveModeCurve() && driveMode != this.mDriveMode) {
            this.mDriveMode = driveMode;
            CurveSwitch.getInstance(mContext).driveModeChange(this.mDriveMode);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCareerModeAutoEnhanceBrightness(boolean autoModeChange) {
        if (mIsProfessionModeSupport) {
            try {
                int autoMode = Settings.System.getIntForUser(mResolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
                int careerMode = Settings.Secure.getIntForUser(mResolver, CAREER_MODE, 0, ActivityManager.getCurrentUser());
                int autoEnhanceBrightness = Settings.Secure.getIntForUser(mResolver, AUTO_ENHANCE_BRIGHTNESS, 1, ActivityManager.getCurrentUser());
                String offBy = Settings.System.getStringForUser(mResolver, "screen_brightness_mode_off_by", ActivityManager.getCurrentUser());
                boolean riderMode = autoMode == 1 && careerMode == 1 && autoEnhanceBrightness == 1;
                SElog.e(TAG, "handleCareerModeAutoEnhanceBrightness autoMode = " + autoMode + " careerMode = " + careerMode + " autoEnhanceBrightness = " + autoEnhanceBrightness + " riderMode = " + riderMode + " mRiderMode = " + this.mRiderMode);
                if (this.mSDCImpl != null) {
                    this.mSDCImpl.notifyRiderModeChange(riderMode);
                }
                if (autoModeChange) {
                    if (autoMode == 1) {
                        if ("com.vivo.daemonService".equals(offBy) && careerMode == 1 && autoEnhanceBrightness == 1) {
                            float brightness = Settings.System.getFloatForUser(mResolver, "screen_brightness_float", 0.4f, ActivityManager.getCurrentUser());
                            BrightnessInfo.setNotRiderCloseAutoBrightness(brightness);
                            SElog.e(TAG, "handleCareerModeAutoEnhanceBrightness set = " + brightness);
                        }
                    } else if (BrightnessInfo.isExitRider()) {
                        Settings.System.putFloatForUser(mResolver, "screen_brightness_float", BrightnessInfo.getNotRiderCloseAutoBrightness(), ActivityManager.getCurrentUser());
                        float adj = AutomaticBrightnessController.getInstance(mContext).float2Adj(BrightnessInfo.getNotRiderCloseAutoBrightness());
                        Settings.System.putFloatForUser(mResolver, "vivo_screen_auto_brightness_adj", adj, ActivityManager.getCurrentUser());
                        BrightnessInfo.setAutoEnabledInfo(false);
                        BrightnessInfo.setExitRider(false);
                    }
                }
                BrightnessInfo.setRiderMode(riderMode);
                if (riderMode != this.mRiderMode) {
                    if ("com.vivo.daemonService".equals(offBy)) {
                        BrightnessInfo.setExitRider(this.mRiderMode);
                    }
                    this.mRiderMode = riderMode;
                    CurveSwitch.getInstance(mContext).riderModeChange(riderMode);
                }
            } catch (Exception e) {
                SElog.e(TAG, "handleCareerModeAutoEnhanceBrightness failed = " + e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleElderBrightness() {
        int ADDEnabled = Settings.Secure.getInt(mResolver, ADD_ENABLED, 0);
        int ADDFunc = Settings.Secure.getInt(mResolver, ADD_FUNC, 0);
        int ADDElderLevel = Settings.Secure.getInt(mResolver, ADD_ELDER_LEVEL, 0);
        this.mElderBrightness.notifyStateChanged(ADDEnabled, ADDFunc, ADDElderLevel);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleColorTempetatureCoefSBD() {
        float colorTemperatureCoefSBD = Settings.Secure.getFloat(mResolver, COLOR_TEMPERATURE_COEF_SBD, -1.0f);
        SElog.i(TAG, "colorTemperatureCoefSBD = " + colorTemperatureCoefSBD);
        this.mSBDBrightness.colorTemperatureCoefSBDChange(colorTemperatureCoefSBD);
    }

    private void initSBDSettings() {
        int eyeProtectState = Settings.Secure.getIntForUser(mResolver, "night_display_activated", 0, ActivityManager.getCurrentUser());
        int intelligentEyeProtectState = Settings.Secure.getIntForUser(mResolver, DRE_MODE_ENABLED, 0, ActivityManager.getCurrentUser());
        if (FtFeature.isFeatureSupport("vivo.vicomode.color.temperature") && FtFeature.getFeatureAttribute("vivo.vicomode.color.temperature", "sbd_bright_compensate", "false").equals("true")) {
            this.mSBDBrightness.notifySBDExist(true);
        }
        this.mSBDBrightness.notifyEyeProtectState(eyeProtectState);
        this.mSBDBrightness.notifyIntelligentEyeProtectState(intelligentEyeProtectState);
        SElog.i(TAG, "initSBDSettings eyeProtectState = " + eyeProtectState + " , intelligentEyeProtectState = " + intelligentEyeProtectState);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameCubeChange() {
        try {
            int enable = Settings.System.getIntForUser(mResolver, GAME_CUBE_ENABLE, ActivityManager.getCurrentUser());
            this.mGameModeGyroEnhance.updateGameCubeStatus(enable);
        } catch (Exception e) {
            SElog.i(TAG, "update game cube status err = " + e);
        }
        handleGameGyroDelayPromotion();
        handleGameGyroAntiShakePromotion();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameGyroDelayPromotion() {
        try {
            String status = Settings.System.getStringForUser(mResolver, GAME_GYRO_DELAY_PROMOTION, ActivityManager.getCurrentUser());
            int param = this.mGameModeGyroEnhance.updateGameGryoDelayPromotionMap(status);
            this.mGameModeGyroEnhance.notifyGameGyroDelayPromotionInfo(param);
        } catch (Exception e) {
            SElog.i(TAG, "handle game gyro delay promotion err = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameGyroAntiShakePromotion() {
        try {
            String status = Settings.System.getStringForUser(mResolver, GAME_GYRO_SHAKE_PROMOTION, ActivityManager.getCurrentUser());
            int param = this.mGameModeGyroEnhance.updateGameGryoAntiShakePromotionMap(status);
            this.mGameModeGyroEnhance.notifyGameGyroShakePromotionInfo(param);
        } catch (Exception e) {
            SElog.i(TAG, "handle game gyro shake promotion err = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameGyroDataPrediction() {
        try {
            int enable = Settings.System.getIntForUser(mResolver, GAME_GYRO_DATA_PREDICTION, ActivityManager.getCurrentUser());
            this.mGameModeGyroEnhance.notifyGameGyroDataPrediction(enable);
        } catch (Exception e) {
            SElog.i(TAG, "handle game gyro shake promotion err = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameFpsChange() {
        try {
            String status = Settings.System.getStringForUser(mResolver, GAME_SDK_FPS, ActivityManager.getCurrentUser());
            this.mGameModeGyroEnhance.handleGameSdkChange(status);
        } catch (Exception e) {
            SElog.i(TAG, "handle game sdk change err = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePersonalCurveChanged() {
        try {
            if (mResolver == null) {
                mResolver = mContext.getContentResolver();
            }
            int enable = Settings.System.getIntForUser(mResolver, PERSONAL_CURVE_ENABLE, ActivityManager.getCurrentUser());
            int type = enable == 1 ? Settings.System.getIntForUser(mResolver, PERSONAL_CURVE_CASE, ActivityManager.getCurrentUser()) : 0;
            CurveSwitch.getInstance(mContext).personalCurveChanged(type);
        } catch (Exception e) {
            SElog.e(TAG, "handlePersonalCurveChanged err = " + e);
        }
    }
}
