package com.vivo.sensor.NativeNotification;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.hardware.Sensor;
import android.hardware.SensorAdditionalInfo;
import android.hardware.SensorManager;
import android.hardware.display.DisplayManager;
import android.multidisplay.MultiDisplayManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.util.FtDeviceInfo;
import android.view.Display;
import android.view.WindowManager;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.factory.FactoryConfig;
import com.vivo.sensor.brightness.factory.NotifyBrightness;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.modules.AbsVicoBrightness;
import com.vivo.sensor.common.RoBuild;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.TimePeriod;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.sensoroperate.FactoryOperationImpl;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Calendar;
import vivo.app.clipboard.VTouchLiveTextManager;

/* loaded from: classes.dex */
class NativeNotificationManager {
    private static final String ACTION_BBK_LOG_CHANGE = "android.vivo.bbklog.action.CHANGED";
    private static final String ACTION_CLOSE_CAMERA = "com.android.camera.ACTION_CLOSE_CAMERA";
    private static final String ACTION_DAY_MID_CLOCK = "android.intent.action.auto_bright.day.mid";
    private static final String ACTION_DAY_START_CLOCK_TIMER = "android.intent.action.auto_bright.day.start";
    private static final String ACTION_OPEN_CAMERA = "com.android.camera.ACTION_OPEN_CAMERA";
    private static final String ACTION_PHONE_STATE_CHANGE = "android.intent.action.PHONE_STATE";
    private static final String ACTION_STATUSBAR_CHANGE = "vivo.intent.action.STATUS_BAR_STATE_CHANGED";
    private static final String INTENT_SDC_EIGHT_CLOCK = "android.intent.action.sdc.eight";
    private static final String INTENT_SDC_NIGHT_CLOCK = "android.intent.action.sdc.night";
    public static final int MSG_BOOT_COMPLETED = 4;
    public static final int MSG_NOTIFY_COMMON_INFO = 1;
    public static final int MSG_NOTIFY_GYRO_INFO = 5;
    public static final int MSG_NOTIFY_LIGHT_INFO = 2;
    public static final int MSG_NOTIFY_PROX_INFO = 3;
    private static final String TAG = "NativeNotification";
    private static final int TYPE_NOTIFY_COMMON = 268435457;
    private static final int TYPE_NOTIFY_GYRO = 268435460;
    private static final int TYPE_NOTIFY_PROXIMITY = 268435458;
    private static final int TYPE_NOTIFY_UNDERLIGHT = 268435459;
    public static final int TYPE_NOTIFY_UNDER_LIGHT_STATE = 268435462;
    private static NativeNotificationManager mInstance = null;
    private static NotifyHandler mNotifyHandler;
    private static ContentResolver mNotifyResolver;
    private static SettingsObserver mSettingObserver;
    private static HandlerThread mThread;
    private Sensor mAccSensor;
    private BatteryManager mBatteryManager;
    CommonNotification mCommon;
    private SensorAdditionalInfo mCommonAddtionInfo;
    private Context mContext;
    private DisplayManager mDisplayManager;
    private SensorAdditionalInfo mGyroAddtionInfo;
    private IntentFilter mIntentFilter;
    private SensorAdditionalInfo mLightAddtionInfo;
    LightNotification mLightNotify;
    private MultiDisplayManager mMultiDisplayManager;
    private SensorAdditionalInfo mProxAddtionInfo;
    ProximityNotification mProxNotify;
    private SDCImpl mSDCImpl;
    private SensorManager mSensorManager;
    private FactoryOperationImpl mVivoSensorTest;
    private WindowManager mWindowManager;
    private int[] mCommonState = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1};
    private int[] mProxState = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1};
    private int[] mLightState = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1};
    private int[] mGyroState = {-1, -1, -1, -1, -1, -1, -1};
    private final BroadcastReceiver mBroadcastReceiver = new NotifyBroadcastReceiver();
    private TimePeriod mTimePeriod = null;
    private int lastChargeState = -1;
    private int mDcstate = -1;

    static Handler getNotifyHandler() {
        return mNotifyHandler;
    }

    static HandlerThread getThread() {
        return mThread;
    }

    public static synchronized NativeNotificationManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new NativeNotificationManager(context);
        }
        return mInstance;
    }

    private NativeNotificationManager(Context context) throws NoSuchMethodException, SecurityException {
        this.mSDCImpl = null;
        this.mContext = context;
        startHandler();
        registerBroadCast();
        registerSettingProvider();
        initialSensorAddition();
        this.mLightNotify = LightNotification.getInstance(context);
        this.mProxNotify = ProximityNotification.getInstance(context);
        this.mCommon = CommonNotification.getInstance(context);
        this.mVivoSensorTest = FactoryOperationImpl.getInstance(context);
        this.mSDCImpl = SDCImpl.getInstance(context);
        getSmartListenMode();
        this.mBatteryManager = (BatteryManager) this.mContext.getSystemService("batterymanager");
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
        this.mMultiDisplayManager = (MultiDisplayManager) this.mContext.getSystemService(VTouchLiveTextManager.Constants.MULTIDISPLAY_SERVICE);
    }

    private void startHandler() {
        mThread = new HandlerThread("NativeNotificationManager");
        mThread.start();
        mNotifyHandler = new NotifyHandler(mThread.getLooper());
    }

    private void registerBroadCast() {
        this.mIntentFilter = new IntentFilter();
        this.mIntentFilter.addAction(ACTION_BBK_LOG_CHANGE);
        this.mIntentFilter.addAction(ACTION_DAY_MID_CLOCK);
        this.mIntentFilter.addAction("android.intent.action.BOOT_COMPLETED");
        this.mIntentFilter.addAction("android.intent.action.CONFIGURATION_CHANGED");
        this.mIntentFilter.addAction(ACTION_STATUSBAR_CHANGE);
        this.mIntentFilter.addAction(ACTION_OPEN_CAMERA);
        this.mIntentFilter.addAction(ACTION_CLOSE_CAMERA);
        this.mIntentFilter.addAction("android.intent.action.USER_SWITCHED");
        this.mIntentFilter.addAction("android.intent.action.BATTERY_CHANGED");
        this.mIntentFilter.addAction(ACTION_DAY_START_CLOCK_TIMER);
        this.mIntentFilter.addAction(INTENT_SDC_EIGHT_CLOCK);
        this.mIntentFilter.addAction(INTENT_SDC_NIGHT_CLOCK);
        this.mIntentFilter.addAction("android.intent.action.USER_PRESENT");
        this.mContext.registerReceiver(this.mBroadcastReceiver, this.mIntentFilter, 2);
    }

    private void registerSettingProvider() {
        mNotifyResolver = this.mContext.getContentResolver();
        mSettingObserver = new SettingsObserver(mNotifyHandler);
        mNotifyResolver.registerContentObserver(Settings.System.getUriFor("vivo_dc_dimming_enabled"), true, mSettingObserver, -1);
        mNotifyResolver.registerContentObserver(Settings.System.getUriFor("vivo_display_color_mode"), true, mSettingObserver, -1);
        mNotifyResolver.registerContentObserver(Settings.Secure.getUriFor(AbsVicoBrightness.DISPLAY_EYE_PROTECT), true, mSettingObserver, -1);
        mNotifyResolver.registerContentObserver(Settings.System.getUriFor("vivo_nightmode_used"), true, mSettingObserver, -1);
        mNotifyResolver.registerContentObserver(Settings.Secure.getUriFor("accessibility_display_inversion_enabled"), true, mSettingObserver, -1);
        mNotifyResolver.registerContentObserver(Settings.System.getUriFor("factory_gamma_mode"), true, mSettingObserver, -1);
        mNotifyResolver.registerContentObserver(Settings.System.getUriFor("vivo_auto_eye_cct_enable"), true, mSettingObserver, -1);
        if (FactoryConfig.isNotifyHopSettingsToDriver()) {
            mNotifyResolver.registerContentObserver(Settings.Secure.getUriFor("vivo_dc_18_pulse_state"), true, mSettingObserver, -1);
            mNotifyResolver.registerContentObserver(Settings.Secure.getUriFor("vivo_dc_1_pulse_state"), true, mSettingObserver, -1);
        }
        if (FactoryConfig.isNotifyHopSettingsToDriver() || BrightnessImpl.isUnderLight()) {
            mNotifyResolver.registerContentObserver(Settings.Secure.getUriFor("vivo_dc_dimming_pwm_state"), true, mSettingObserver, -1);
        }
        mNotifyResolver.registerContentObserver(Settings.System.getUriFor("motion_direct_prox"), true, mSettingObserver, -1);
        mNotifyResolver.registerContentObserver(Settings.System.getUriFor("bbk_smart_listen"), true, mSettingObserver, -1);
        mNotifyResolver.registerContentObserver(Settings.Secure.getUriFor("vivo_em_update_dark_cali"), true, mSettingObserver, -1);
        mNotifyResolver.registerContentObserver(Settings.System.getUriFor("minscreen_state_switch"), true, mSettingObserver, -1);
    }

    private void initialSensorAddition() throws NoSuchMethodException, SecurityException {
        this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
        this.mAccSensor = this.mSensorManager.getDefaultSensor(1);
        if (this.mAccSensor != null) {
            try {
                Constructor<SensorAdditionalInfo> constructor = SensorAdditionalInfo.class.getDeclaredConstructor(Sensor.class, Integer.TYPE, Integer.TYPE, int[].class, float[].class);
                constructor.setAccessible(true);
                this.mCommonAddtionInfo = constructor.newInstance(this.mAccSensor, Integer.valueOf(TYPE_NOTIFY_COMMON), 0, this.mCommonState, null);
                this.mProxAddtionInfo = constructor.newInstance(this.mAccSensor, Integer.valueOf(TYPE_NOTIFY_PROXIMITY), 0, this.mProxState, null);
                this.mLightAddtionInfo = constructor.newInstance(this.mAccSensor, Integer.valueOf(TYPE_NOTIFY_UNDERLIGHT), 0, this.mLightState, null);
                this.mGyroAddtionInfo = constructor.newInstance(this.mAccSensor, Integer.valueOf(TYPE_NOTIFY_GYRO), 0, this.mGyroState, null);
            } catch (Exception e) {
                SElog.e(TAG, "construct addtionInfo exception " + e);
            }
        }
    }

    private final class NotifyBroadcastReceiver extends BroadcastReceiver {
        private NotifyBroadcastReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) throws PackageManager.NameNotFoundException {
            if (intent == null) {
                return;
            }
            String action = intent.getAction();
            if (action.equals(NativeNotificationManager.ACTION_BBK_LOG_CHANGE)) {
                SElog.i(NativeNotificationManager.TAG, "BBK_LOG_CHANGE");
                NativeNotificationManager.this.notifyBbklog(intent);
                return;
            }
            if (action.equals("android.intent.action.BOOT_COMPLETED")) {
                if (RoBuild.isReportBuiredPoint()) {
                    NativeNotificationManager.this.mTimePeriod = TimePeriod.getInstance(NativeNotificationManager.this.mContext, InfoManager.getThread().getLooper());
                }
                NativeNotificationManager.this.mLightNotify.sendInitialMode();
                Message msg = NativeNotificationManager.mNotifyHandler.obtainMessage(4);
                int[] value = {0};
                msg.obj = value;
                NativeNotificationManager.mNotifyHandler.sendMessage(msg);
                NativeNotificationManager.this.sendDcState2Driver();
                NativeNotificationManager.this.handleAutoCCTModeChange();
                if (FactoryConfig.isNotifyHopSettingsToDriver()) {
                    NativeNotificationManager.this.handleDC_18_PULSEChange();
                    NativeNotificationManager.this.handleDC_1_PULSEChange();
                }
                if (FactoryConfig.isNotifyHopSettingsToDriver() || BrightnessImpl.isUnderLight()) {
                    NativeNotificationManager.this.handlePWMStateChange();
                    return;
                }
                return;
            }
            if (action.equals("android.intent.action.CONFIGURATION_CHANGED")) {
                NativeNotificationManager.this.notifyOriChange();
                return;
            }
            if (action.equals(NativeNotificationManager.ACTION_STATUSBAR_CHANGE)) {
                NativeNotificationManager.this.mLightNotify.notifyStatusBarChange();
                NativeNotificationManager.this.notifyOriChange();
                return;
            }
            if (action.equals(NativeNotificationManager.ACTION_OPEN_CAMERA) || action.equals(NativeNotificationManager.ACTION_CLOSE_CAMERA)) {
                if (BrightnessImpl.isUnderProx() || RoBuild.isReportBuiredPoint()) {
                    NativeNotificationManager.this.notifyCameraState(intent);
                    return;
                }
                return;
            }
            if (action.equals("android.intent.action.ACTION_POWER_CONNECTED")) {
                if (NativeNotificationManager.this.mCommon != null) {
                    NativeNotificationManager.this.mCommon.notifyUsbState(1);
                }
                SElog.e(NativeNotificationManager.TAG, "usb connected");
                return;
            }
            if (action.equals("android.intent.action.ACTION_POWER_DISCONNECTED")) {
                if (NativeNotificationManager.this.mCommon != null) {
                    NativeNotificationManager.this.mCommon.notifyUsbState(0);
                }
                SElog.e(NativeNotificationManager.TAG, "usb disconnected");
                return;
            }
            if (action.equals("android.intent.action.USER_SWITCHED")) {
                NativeNotificationManager.this.mLightNotify.sendInitialMode();
                NativeNotificationManager.this.operateDirectProx();
                NativeNotificationManager.this.getSmartListenMode();
                return;
            }
            if (action.equals("android.intent.action.BATTERY_CHANGED")) {
                NativeNotificationManager.this.handleBatteryChangeBroadcast(intent);
                return;
            }
            if (action.equals(NativeNotificationManager.ACTION_DAY_START_CLOCK_TIMER)) {
                if (NativeNotificationManager.this.mCommon != null) {
                    NativeNotificationManager.this.mCommon.notifySdcClock(7);
                }
            } else if (action.equals(NativeNotificationManager.INTENT_SDC_EIGHT_CLOCK)) {
                if (NativeNotificationManager.this.mCommon != null) {
                    NativeNotificationManager.this.mCommon.notifySdcClock(8);
                }
            } else if (action.equals(NativeNotificationManager.INTENT_SDC_NIGHT_CLOCK)) {
                if (NativeNotificationManager.this.mCommon != null) {
                    NativeNotificationManager.this.mCommon.notifySdcClock(23);
                }
            } else if (action.equals("android.intent.action.USER_PRESENT")) {
                NativeNotificationManager.this.mLightNotify.userPresent();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBatteryChangeBroadcast(Intent intent) {
        int plugged = intent.getIntExtra("plugged", 0);
        SElog.e(TAG, "ACTION_BATTERY_CHANGED plugged = " + plugged);
        int chargeState = 0;
        if (plugged == 0) {
            chargeState = 0;
        } else if (plugged == 1) {
            int engine = intent.getIntExtra("engine", 0);
            SElog.d(TAG, "ACTION_BATTERY_CHANGED engine = " + engine);
            if (engine > 0) {
                chargeState = 1;
            } else {
                chargeState = 3;
            }
        } else if (plugged == 2) {
            chargeState = 2;
        } else if (plugged == 4) {
            chargeState = 4;
        }
        if (this.lastChargeState != chargeState) {
            SElog.d(TAG, "ACTION_BATTERY_CHANGED chargeState = " + chargeState);
            notifyUsedTime();
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyChargeState(chargeState);
            }
            if (this.mCommon != null) {
                int state = chargeState == 4 ? 3 : chargeState;
                this.mCommon.notifyBatteryChargeState(state);
            }
            this.lastChargeState = chargeState;
        }
    }

    private void notifyUsedTime() {
        if (this.mTimePeriod != null) {
            if (this.mCommon != null) {
                this.mCommon.notifyUsedTime((int) this.mTimePeriod.getDays());
                return;
            }
            return;
        }
        SElog.e(TAG, "mTimePeriod is null");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCameraState(Intent intent) throws PackageManager.NameNotFoundException {
        String action = intent.getAction();
        int state = 0;
        if (ACTION_OPEN_CAMERA.equals(action)) {
            state = 1;
        }
        try {
            String pkg = intent.getStringExtra(DragAndDropConstantUtils.BundleKey.PACKAGE_NAME);
            ApplicationInfo info = this.mContext.getPackageManager().getApplicationInfo(pkg, 1);
            this.mProxNotify.notifyCameraState(info.uid, state);
        } catch (Exception e) {
            SElog.e(TAG, "parse info error");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyBbklog(Intent intent) {
        boolean status = "on".equals(intent.getStringExtra("adblog_status"));
        SElog.w(TAG, "*****SWITCH LOG TO " + status);
        NativeNotificationImpl.getInstance(this.mContext).notifyLogSwitch(status);
    }

    private final class SettingsObserver extends ContentObserver {
        public SettingsObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            try {
                LightNotification lightNotification = NativeNotificationManager.this.mLightNotify;
                if (Settings.System.getUriFor("vivo_display_color_mode").equals(uri)) {
                    ContentResolver contentResolver = NativeNotificationManager.mNotifyResolver;
                    LightNotification lightNotification2 = NativeNotificationManager.this.mLightNotify;
                    int mode = Settings.System.getIntForUser(contentResolver, "vivo_display_color_mode", 0, ActivityManager.getCurrentUser());
                    NativeNotificationManager.this.mLightNotify.notifyDisplayColorMode(mode);
                    return;
                }
                LightNotification lightNotification3 = NativeNotificationManager.this.mLightNotify;
                if (Settings.System.getUriFor("vivo_dc_dimming_enabled").equals(uri)) {
                    ContentResolver contentResolver2 = NativeNotificationManager.mNotifyResolver;
                    LightNotification lightNotification4 = NativeNotificationManager.this.mLightNotify;
                    int state = Settings.System.getIntForUser(contentResolver2, "vivo_dc_dimming_enabled", 0, ActivityManager.getCurrentUser());
                    NativeNotificationManager.this.mLightNotify.notifyDcState(state);
                    NativeNotificationManager.this.mDcstate = state;
                    NativeNotificationManager.this.sendDcState2Driver();
                    return;
                }
                LightNotification lightNotification5 = NativeNotificationManager.this.mLightNotify;
                if (Settings.System.getUriFor("vivo_nightmode_used").equals(uri)) {
                    ContentResolver contentResolver3 = NativeNotificationManager.mNotifyResolver;
                    LightNotification lightNotification6 = NativeNotificationManager.this.mLightNotify;
                    int mode2 = Settings.System.getIntForUser(contentResolver3, "vivo_nightmode_used", 0, ActivityManager.getCurrentUser());
                    NativeNotificationManager.this.mLightNotify.notifyNightMode(mode2);
                    return;
                }
                LightNotification lightNotification7 = NativeNotificationManager.this.mLightNotify;
                if (Settings.Secure.getUriFor(AbsVicoBrightness.DISPLAY_EYE_PROTECT).equals(uri)) {
                    ContentResolver contentResolver4 = NativeNotificationManager.mNotifyResolver;
                    LightNotification lightNotification8 = NativeNotificationManager.this.mLightNotify;
                    int enable = Settings.Secure.getIntForUser(contentResolver4, AbsVicoBrightness.DISPLAY_EYE_PROTECT, 0, ActivityManager.getCurrentUser());
                    NativeNotificationManager.this.mLightNotify.notifyEyeProtectSwitch(enable);
                    return;
                }
                LightNotification lightNotification9 = NativeNotificationManager.this.mLightNotify;
                if (Settings.Secure.getUriFor("accessibility_display_inversion_enabled").equals(uri)) {
                    ContentResolver contentResolver5 = NativeNotificationManager.mNotifyResolver;
                    LightNotification lightNotification10 = NativeNotificationManager.this.mLightNotify;
                    int colorReverse = Settings.Secure.getIntForUser(contentResolver5, "accessibility_display_inversion_enabled", 0, ActivityManager.getCurrentUser());
                    NativeNotificationManager.this.mLightNotify.notifyColorReverse(colorReverse);
                    return;
                }
                LightNotification lightNotification11 = NativeNotificationManager.this.mLightNotify;
                if (Settings.System.getUriFor("factory_gamma_mode").equals(uri)) {
                    NativeNotificationManager.this.handleFactoryGammaModeChange();
                    return;
                }
                LightNotification lightNotification12 = NativeNotificationManager.this.mLightNotify;
                if (Settings.System.getUriFor("vivo_auto_eye_cct_enable").equals(uri)) {
                    NativeNotificationManager.this.handleAutoCCTModeChange();
                    return;
                }
                LightNotification lightNotification13 = NativeNotificationManager.this.mLightNotify;
                if (Settings.Secure.getUriFor("vivo_dc_18_pulse_state").equals(uri)) {
                    NativeNotificationManager.this.handleDC_18_PULSEChange();
                    return;
                }
                LightNotification lightNotification14 = NativeNotificationManager.this.mLightNotify;
                if (Settings.Secure.getUriFor("vivo_dc_1_pulse_state").equals(uri)) {
                    NativeNotificationManager.this.handleDC_1_PULSEChange();
                    return;
                }
                LightNotification lightNotification15 = NativeNotificationManager.this.mLightNotify;
                if (Settings.Secure.getUriFor("vivo_dc_dimming_pwm_state").equals(uri)) {
                    NativeNotificationManager.this.handlePWMStateChange();
                    return;
                }
                ProximityNotification proximityNotification = NativeNotificationManager.this.mProxNotify;
                if (Settings.System.getUriFor("motion_direct_prox").equals(uri)) {
                    NativeNotificationManager.this.operateDirectProx();
                    return;
                }
                if (Settings.System.getUriFor("bbk_smart_listen").equals(uri)) {
                    NativeNotificationManager.this.getSmartListenMode();
                    return;
                }
                LightNotification lightNotification16 = NativeNotificationManager.this.mLightNotify;
                if (Settings.Secure.getUriFor("vivo_em_update_dark_cali").equals(uri)) {
                    ContentResolver contentResolver6 = NativeNotificationManager.mNotifyResolver;
                    LightNotification lightNotification17 = NativeNotificationManager.this.mLightNotify;
                    int state2 = Settings.Secure.getIntForUser(contentResolver6, "vivo_em_update_dark_cali", 0, ActivityManager.getCurrentUser());
                    if (state2 == 1) {
                        NativeNotificationManager.this.mLightNotify.notifyEmUpdateDarkCali(state2);
                    }
                    if (state2 == 2 || state2 == 3) {
                        NativeNotificationManager.this.mLightNotify.notifyEmTestScreenShot(state2);
                        return;
                    }
                    return;
                }
                LightNotification lightNotification18 = NativeNotificationManager.this.mLightNotify;
                if (Settings.System.getUriFor("minscreen_state_switch").equals(uri)) {
                    ContentResolver contentResolver7 = NativeNotificationManager.mNotifyResolver;
                    LightNotification lightNotification19 = NativeNotificationManager.this.mLightNotify;
                    int minscreenState = Settings.System.getIntForUser(contentResolver7, "minscreen_state_switch", 0, ActivityManager.getCurrentUser());
                    BrightnessInfo.setMinScreenState(minscreenState);
                    if (BrightnessImpl.isUnderLight()) {
                        NativeNotificationManager.this.mLightNotify.notifyMinscreenState(minscreenState);
                    }
                }
            } catch (Exception e) {
                SElog.e(NativeNotificationManager.TAG, "SettingsObserver failed: " + e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendDcState2Driver() {
        if (this.mDcstate == -1) {
            this.mDcstate = Settings.System.getIntForUser(mNotifyResolver, "vivo_dc_dimming_enabled", 0, ActivityManager.getCurrentUser());
        }
        SensorTestResult mTempRes = new SensorTestResult();
        int[] mTempTestArg = {this.mDcstate, this.mDcstate, 0};
        if (this.mVivoSensorTest != null) {
            this.mVivoSensorTest.vivoSensorTest(546, mTempRes, mTempTestArg, mTempTestArg.length);
            SElog.i(TAG, "sendDcState2Driver cali_data: data[0]" + mTempTestArg[0] + " mDcstate " + mTempTestArg[1]);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFactoryGammaModeChange() {
        String mode = Settings.System.getStringForUser(mNotifyResolver, "factory_gamma_mode", ActivityManager.getCurrentUser());
        if (mode != null) {
            int gammaMode = 1;
            if (mode.toLowerCase().trim().equals("gammab")) {
                gammaMode = 2;
            }
            sendGammaMode2Driver(gammaMode);
            this.mLightNotify.notifyGammaMode(gammaMode);
        }
    }

    private void sendGammaMode2Driver(int mode) {
        if ("flip".equals(FtDeviceInfo.getDeviceType())) {
            if (BrightnessInfo.getFlipXdrMode()) {
                mode = 3;
            }
            SensorTestResult mTempRes = new SensorTestResult();
            int[] mTempTestArg = {mode, 0, 0};
            if (this.mVivoSensorTest != null) {
                this.mVivoSensorTest.vivoSensorTest(553, mTempRes, mTempTestArg, mTempTestArg.length);
                SElog.i(TAG, "sendGammaMode2Driver arg: data[0]" + mTempTestArg[0] + " mode " + mode);
            }
        }
    }

    public void handleAutoCCTModeChange() {
        try {
            int mode = Settings.System.getIntForUser(mNotifyResolver, "vivo_auto_eye_cct_enable", 0, ActivityManager.getCurrentUser());
            BrightnessInfo.setAutoCCTMode(mode);
            int gammaMode = 1;
            if (mode == 1) {
                gammaMode = 1;
                sendGammaMode2Driver(1);
            } else if (mode == 0) {
                gammaMode = 2;
                sendGammaMode2Driver(2);
            }
            this.mLightNotify.notifyGammaMode(gammaMode);
        } catch (Exception e) {
            SElog.e(TAG, "handleAutoCCTModeChange failed: " + e);
        }
    }

    public void handleDC_18_PULSEChange() {
        try {
            if (BrightnessConfig.shouldSendDC18()) {
                int mode = Settings.Secure.getIntForUser(mNotifyResolver, "vivo_dc_18_pulse_state", 0, ActivityManager.getCurrentUser());
                notifyHopSettingsToDriver(VivoSensorTest.ALS_18_PLUSE_MODE, mode, 0);
                SElog.i(TAG, "send dc_18_pulse , mode = " + mode);
                FactoryConfig.setHopMode(mode);
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleAutoCCTModeChange failed: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDC_1_PULSEChange() {
        try {
            int flag = Settings.Secure.getIntForUser(mNotifyResolver, "vivo_dc_1_pulse_state", 0, ActivityManager.getCurrentUser());
            notifyHopSettingsToDriver(VivoSensorTest.ALS_NOTIFY_SCREEN_MODE, 1, flag);
            NotifyBrightness.getInstance(this.mContext).notifyLcmBrightness(BrightnessInfo.getRealLcmBrightness());
            SElog.i(TAG, "send dc_1_pulse , flag = " + flag);
        } catch (Exception e) {
            SElog.e(TAG, "handleAutoCCTModeChange failed: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePWMStateChange() {
        try {
            int flag = Settings.Secure.getIntForUser(mNotifyResolver, "vivo_dc_dimming_pwm_state", 0, ActivityManager.getCurrentUser());
            notifyHopSettingsToDriver(VivoSensorTest.ALS_NOTIFY_SCREEN_MODE, 2, flag);
            this.mLightNotify.notifyDcDimmingPWMState(flag);
            SElog.i(TAG, "send pwm mode, flag = " + flag);
        } catch (Exception e) {
            SElog.e(TAG, "handlePWMStateChange failed: " + e);
        }
    }

    private void notifyHopSettingsToDriver(int cmd, int type, int mode) {
        if (FactoryConfig.isNotifyHopSettingsToDriver() && this.mVivoSensorTest != null) {
            SensorTestResult mTempRes = new SensorTestResult();
            int[] mTempTestArg = {0, type, mode};
            this.mVivoSensorTest.vivoSensorTest(cmd, mTempRes, mTempTestArg, mTempTestArg.length);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void operateDirectProx() {
        if (SensorConfig.isEllipseUltra()) {
            return;
        }
        try {
            int enable = Settings.System.getIntForUser(mNotifyResolver, "motion_direct_prox", 0, ActivityManager.getCurrentUser());
            SElog.i(TAG, "MOTION_DIRECT_PROX enable = " + enable);
            if (enable == 1) {
                this.mProxNotify.registerProx();
                if (this.mSDCImpl != null) {
                    this.mSDCImpl.notifySmartCalling();
                }
            } else {
                this.mProxNotify.unRegisterProx();
            }
        } catch (Exception e) {
            SElog.e(TAG, "SettingsObserver failed: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getSmartListenMode() {
        try {
            int mode = Settings.System.getIntForUser(mNotifyResolver, "bbk_smart_listen", 0, ActivityManager.getCurrentUser());
            this.mProxNotify.notifySmartListenMode(mode);
        } catch (Exception e) {
            SElog.e(TAG, "SettingsObserver failed: " + e);
        }
    }

    private class NotifyHandler extends Handler {
        public NotifyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            if (BrightnessConfig.isPad() && msg.what == 3) {
                SElog.e(NativeNotificationManager.TAG, "pad not handle prox msg");
            }
            if (NativeNotificationManager.this.mCommonAddtionInfo == null || NativeNotificationManager.this.mLightAddtionInfo == null || NativeNotificationManager.this.mProxAddtionInfo == null || msg.obj == null) {
                SElog.e(NativeNotificationManager.TAG, "prox is null or msg.obj is null");
                return;
            }
            int[] value = (int[]) msg.obj;
            SElog.i(NativeNotificationManager.TAG, "handleMessage type = " + msg.what + "; pos = " + msg.arg1 + " value: " + Arrays.toString(value));
            switch (msg.what) {
                case 1:
                    NativeNotificationManager.this.mCommonAddtionInfo.intValues[0] = msg.arg1;
                    for (int i = 0; i < value.length; i++) {
                        if (msg.arg1 + i < NativeNotificationManager.this.mCommonState.length) {
                            NativeNotificationManager.this.mCommonAddtionInfo.intValues[msg.arg1 + i] = value[i];
                        }
                    }
                    NativeNotificationManager.this.mSensorManager.setOperationParameter(NativeNotificationManager.this.mCommonAddtionInfo);
                    break;
                case 2:
                    NativeNotificationManager.this.mLightAddtionInfo.intValues[0] = msg.arg1;
                    for (int i2 = 0; i2 < value.length; i2++) {
                        if (msg.arg1 + i2 < NativeNotificationManager.this.mLightState.length) {
                            NativeNotificationManager.this.mLightAddtionInfo.intValues[msg.arg1 + i2] = value[i2];
                        }
                    }
                    NativeNotificationManager.this.mSensorManager.setOperationParameter(NativeNotificationManager.this.mLightAddtionInfo);
                    clearTouchssState(NativeNotificationManager.this.mLightAddtionInfo.intValues[0]);
                    clearNeedSsInApp(NativeNotificationManager.this.mLightAddtionInfo.intValues[0]);
                    break;
                case 3:
                    NativeNotificationManager.this.mProxAddtionInfo.intValues[0] = msg.arg1;
                    for (int i3 = 0; i3 < value.length; i3++) {
                        if (msg.arg1 + i3 < NativeNotificationManager.this.mProxState.length) {
                            NativeNotificationManager.this.mProxAddtionInfo.intValues[msg.arg1 + i3] = value[i3];
                        }
                    }
                    NativeNotificationManager.this.mSensorManager.setOperationParameter(NativeNotificationManager.this.mProxAddtionInfo);
                    break;
                case 4:
                    handleShutdownTime();
                    break;
                case 5:
                    NativeNotificationManager.this.mGyroAddtionInfo.intValues[0] = msg.arg1;
                    for (int i4 = 0; i4 < value.length; i4++) {
                        if (msg.arg1 + i4 < NativeNotificationManager.this.mGyroState.length) {
                            NativeNotificationManager.this.mGyroAddtionInfo.intValues[msg.arg1 + i4] = value[i4];
                        }
                    }
                    NativeNotificationManager.this.mSensorManager.setOperationParameter(NativeNotificationManager.this.mGyroAddtionInfo);
                    break;
            }
        }

        private void handleShutdownTime() {
            try {
                long oldTime = Settings.System.getLongForUser(NativeNotificationManager.mNotifyResolver, "sdc_shutdown_time", -1L, ActivityManager.getCurrentUser());
                Settings.System.putLongForUser(NativeNotificationManager.mNotifyResolver, "sdc_shutdown_time", -1L, ActivityManager.getCurrentUser());
                long nowTime = System.currentTimeMillis();
                if (oldTime == -1) {
                    return;
                }
                Calendar calendar = Calendar.getInstance();
                int nowHour = calendar.get(11);
                int nowDay = calendar.get(5);
                calendar.setTimeInMillis(oldTime);
                int oldHour = calendar.get(11);
                int oldDay = calendar.get(5);
                boolean needReset = oldTime > nowTime || nowTime - oldTime > 86400000;
                boolean sameDay = oldDay == nowDay;
                if (needReset || ((!sameDay || oldHour < 7) && nowHour >= 7)) {
                    if (NativeNotificationManager.this.mCommon != null) {
                        NativeNotificationManager.this.mCommon.notifySdcReset(7);
                    }
                    if (NativeNotificationManager.this.mSDCImpl != null) {
                        NativeNotificationManager.this.mSDCImpl.notifySdcReset(7);
                    }
                }
                if ((needReset || ((!sameDay || oldHour < 8) && nowHour >= 8)) && NativeNotificationManager.this.mCommon != null) {
                    NativeNotificationManager.this.mCommon.notifySdcReset(8);
                }
                if (needReset || ((!sameDay || oldHour < 9) && nowHour >= 9)) {
                    if (NativeNotificationManager.this.mSDCImpl != null) {
                        NativeNotificationManager.this.mSDCImpl.notifySdcReset(9);
                    }
                    if (NativeNotificationManager.this.mCommon != null) {
                        NativeNotificationManager.this.mCommon.notifySdcReset(9);
                    }
                }
                if ((needReset || ((!sameDay || oldHour < 20) && nowHour >= 20)) && NativeNotificationManager.this.mSDCImpl != null) {
                    NativeNotificationManager.this.mSDCImpl.notifySdcReset(20);
                }
                if ((needReset || ((!sameDay || oldHour < 23) && nowHour >= 23)) && NativeNotificationManager.this.mCommon != null) {
                    NativeNotificationManager.this.mCommon.notifySdcReset(23);
                }
            } catch (Exception e) {
                SElog.e(NativeNotificationManager.TAG, "handleShutdownTime failed " + e);
            }
        }

        public void clearTouchssState(int postion) {
            if (postion == 14 && NativeNotificationManager.this.mLightAddtionInfo.intValues.length > 14) {
                NativeNotificationManager.this.mLightAddtionInfo.intValues[14] = -1;
            }
        }

        public void clearNeedSsInApp(int postion) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyOriChange() {
        int orientation = getScreenRotation();
        this.mLightNotify.oritationChanged(orientation);
    }

    private int getScreenRotation() {
        if (this.mWindowManager != null) {
            Display display = getDisplay(this.mContext, getFocusedDisplayId());
            if (display == null) {
                int rotation = this.mWindowManager.getDefaultDisplay().getRotation();
                return rotation;
            }
            int rotation2 = display.getRotation();
            return rotation2;
        }
        return 0;
    }

    private Display getDisplay(Context context, int displayId) {
        if (displayId == 4096) {
            Display display = this.mDisplayManager.getDisplay(displayId);
            return display;
        }
        Display display2 = this.mDisplayManager.getDisplay(0);
        return display2;
    }

    private int getFocusedDisplayId() {
        int displayId = 0;
        try {
            if (this.mMultiDisplayManager != null) {
                displayId = this.mMultiDisplayManager.getFocusedDisplayId();
            }
        } catch (Exception e) {
            SElog.d(TAG, "getFocusedDisplayId Exception : " + e.getMessage());
        }
        SElog.d(TAG, "Current displayId = " + displayId);
        return displayId;
    }
}
