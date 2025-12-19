package com.vivo.sensor.SDC.common;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.curve.UserCurve;
import com.vivo.sensor.SDC.brightness.scene.BrightnessInfo;
import com.vivo.sensor.SDC.brightness.scene.HighTemperature;
import com.vivo.sensor.SDC.brightness.scene.MultiMode;
import com.vivo.sensor.SDC.brightness.time.mutimode.MutiModeImpl;
import com.vivo.sensor.SDC.snslogger.LoggerManager;
import com.vivo.sensor.brightness.modules.AbsVicoBrightness;
import com.vivo.sensor.common.SElog;
import com.vivo.vdragdrop.ext.GlobalDragDropExt;

/* loaded from: classes.dex */
public class DataBaseManager {
    private static final int MSG_INIT_BROADCAST_DATABASE = 1;
    private static final int MSG_USER_CHANGED = 2;
    private static final String TAG = "ModeManager";
    private static SettingsObserver mSettingObserver;
    private static DataBaseManager sInstance = null;
    private BatteryManager mBatteryManager;
    private ContentResolver mContentResolver;
    private Context mContext;
    private MultiMode mMultiMode;
    private MutiModeImpl mMutiModeImpl;
    private final BroadcastReceiver mBroadcastReceiver = new ModeReceiver();
    private IntentFilter mIntentFilter = null;
    private ModeHandler mHandler = new ModeHandler(SDCImpl.getThread().getLooper());

    public static DataBaseManager getInstance(Context context) {
        if (sInstance == null) {
            synchronized (DataBaseManager.class) {
                if (sInstance == null) {
                    sInstance = new DataBaseManager(context);
                }
            }
        }
        return sInstance;
    }

    private DataBaseManager(Context context) {
        this.mContext = context;
        this.mMutiModeImpl = MutiModeImpl.getInstance(context);
        this.mMultiMode = MultiMode.getInstance(context);
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyUserChanged() {
        this.mHandler.sendEmptyMessage(2);
    }

    private class ModeHandler extends Handler {
        public ModeHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    DataBaseManager.this.initBroadcastObserver();
                    break;
                case 2:
                    DataBaseManager.this.getInitMode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initBroadcastObserver() {
        this.mBatteryManager = (BatteryManager) this.mContext.getSystemService("batterymanager");
        mSettingObserver = new SettingsObserver(this.mHandler);
        this.mContentResolver = this.mContext.getContentResolver();
        ListenTaskStack.getInstance(this.mContext).registerTaskStackListener();
        registerBroadCast();
        registerObserver();
    }

    private void registerBroadCast() {
        this.mIntentFilter = new IntentFilter();
        this.mIntentFilter.addAction("android.intent.action.BATTERY_CHANGED");
        this.mContext.registerReceiver(this.mBroadcastReceiver, this.mIntentFilter, null, this.mHandler, 2);
        getBatteryLevel();
    }

    private final class ModeReceiver extends BroadcastReceiver {
        private ModeReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }
            String action = intent.getAction();
            if ("android.intent.action.BATTERY_CHANGED".equals(action)) {
                int level = intent.getIntExtra("level", -1);
                BrightnessInfo.setBatteryLevel(level);
            }
        }
    }

    private void getBatteryLevel() {
        try {
            int batteryLevel = this.mBatteryManager.getIntProperty(4);
            BrightnessInfo.setBatteryLevel(batteryLevel);
        } catch (Exception e) {
            SElog.e(TAG, "get battery level exception:" + e);
        }
    }

    private void registerObserver() {
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("screen_brightness_mode"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor(AbsVicoBrightness.KEY_POWER_SAVE_TYPE), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("brightness_for_pem"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Global.getUriFor("cam_bright_mode"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("vivo_nightmode_used"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor(AbsVicoBrightness.DISPLAY_EYE_PROTECT), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("accelerometer_rotation"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("is_game_mode"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("lock_screen_bright_on"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("vivo_children_mode_enable"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("vivo_children_mode_enable"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("face_super_power_mode"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor(AbsVicoBrightness.VICO_BRIGHTNESS_NIT), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("drive_mode_enabled"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor(GlobalDragDropExt.FLAG_MULTI_WINDOW), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("vivo_auto_eye_cct_enable"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("anti_fatigue_brightness"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("vivo_flip_brightness_independent_settings"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Global.getUriFor("vivo_phone_app_ui_state"), false, mSettingObserver, -1);
        for (int index = 0; index < AppList.CURVElIST.length; index++) {
            this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor(AppList.CURVElIST[index] + "_slopeBr"), true, mSettingObserver, -1);
        }
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("vivo_career_mode_toggle_state"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("vivo_career_mode_auto_enhance_brightness_toggle_state"), true, mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("vivo_increase_screen_bright"), true, mSettingObserver, -1);
        getInitMode();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getInitMode() {
        try {
            int screenBrightnessMode = Settings.System.getIntForUser(this.mContentResolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
            int lowPowerType = Settings.System.getIntForUser(this.mContentResolver, AbsVicoBrightness.KEY_POWER_SAVE_TYPE, 1, ActivityManager.getCurrentUser());
            int camMode = Settings.Global.getInt(this.mContentResolver, "cam_bright_mode", 0);
            int nightMode = Settings.System.getIntForUser(this.mContentResolver, "vivo_nightmode_used", 0, ActivityManager.getCurrentUser());
            int protectedEyeMode = Settings.Secure.getIntForUser(this.mContentResolver, AbsVicoBrightness.DISPLAY_EYE_PROTECT, 0, ActivityManager.getCurrentUser());
            int accRotation = Settings.System.getIntForUser(this.mContentResolver, "accelerometer_rotation", 1, ActivityManager.getCurrentUser());
            String childrenMode = Settings.Secure.getStringForUser(this.mContentResolver, "vivo_children_mode_enable", ActivityManager.getCurrentUser());
            if (childrenMode == null) {
                childrenMode = Settings.System.getStringForUser(this.mContentResolver, "vivo_children_mode_enable", ActivityManager.getCurrentUser());
            }
            int brightnessForPem = Settings.System.getIntForUser(this.mContentResolver, "brightness_for_pem", 0, ActivityManager.getCurrentUser());
            float vicoNit = Settings.System.getFloatForUser(this.mContentResolver, AbsVicoBrightness.VICO_BRIGHTNESS_NIT, 0.0f, ActivityManager.getCurrentUser());
            int savePowerMode = Settings.Secure.getIntForUser(this.mContentResolver, "face_super_power_mode", 0, ActivityManager.getCurrentUser());
            int driverMode = Settings.System.getIntForUser(this.mContentResolver, "drive_mode_enabled", 0, ActivityManager.getCurrentUser());
            int splitScreenMode = Settings.System.getInt(this.mContentResolver, GlobalDragDropExt.FLAG_MULTI_WINDOW, 0);
            int autoEyeCctEnable = Settings.System.getIntForUser(this.mContentResolver, "vivo_auto_eye_cct_enable", 0, ActivityManager.getCurrentUser());
            int vicoMode = Settings.System.getIntForUser(this.mContentResolver, "anti_fatigue_brightness", 0, ActivityManager.getCurrentUser());
            int flipsub = Settings.System.getIntForUser(this.mContentResolver, "vivo_flip_brightness_independent_settings", 0, ActivityManager.getCurrentUser());
            int pemSleepMode = Settings.System.getIntForUser(this.mContext.getContentResolver(), "pem_in_sleepmode", 0, ActivityManager.getCurrentUser());
            int careerMode = Settings.Secure.getIntForUser(this.mContentResolver, "vivo_career_mode_toggle_state", 0, ActivityManager.getCurrentUser());
            int autoEnhanceBrightness = Settings.Secure.getIntForUser(this.mContentResolver, "vivo_career_mode_auto_enhance_brightness_toggle_state", 1, ActivityManager.getCurrentUser());
            int sunIncreaseBrightness = Settings.Secure.getIntForUser(this.mContentResolver, "vivo_increase_screen_bright", 0, ActivityManager.getCurrentUser());
            int callingUI = Settings.Global.getInt(this.mContentResolver, "vivo_phone_app_ui_state", 0);
            BrightnessInfo.setAutoMode(screenBrightnessMode);
            int autoEnhanceBrightness2 = lowPowerType == 2 ? 2 : 0;
            BrightnessInfo.setCorrespondingMode(2, autoEnhanceBrightness2);
            BrightnessInfo.setCorrespondingMode(3, camMode);
            BrightnessInfo.setCorrespondingMode(4, nightMode);
            BrightnessInfo.setCorrespondingMode(5, protectedEyeMode);
            BrightnessInfo.setCorrespondingMode(6, "true".equals(childrenMode) ? 1 : 0);
            BrightnessInfo.setCorrespondingMode(7, savePowerMode);
            BrightnessInfo.setCorrespondingMode(8, driverMode);
            BrightnessInfo.setCorrespondingMode(9, autoEyeCctEnable);
            BrightnessInfo.setBrightnessForPem(brightnessForPem);
            BrightnessInfo.setVicoNit((int) vicoNit);
            BrightnessInfo.setSplitScreenMode(splitScreenMode);
            BrightnessInfo.setVicoMode(vicoMode);
            BrightnessInfo.setFlipSubMode(flipsub);
            BrightnessInfo.setPemSleepMode(pemSleepMode);
            BrightnessInfo.setCareerMode(careerMode);
            BrightnessInfo.setAutoEnhanceBrightness(autoEnhanceBrightness);
            BrightnessInfo.setSunIncreaseBrightness(sunIncreaseBrightness);
            CommonInfo.setCallingUI(callingUI);
            handleGameStatus();
            this.mMutiModeImpl.initialize(accRotation);
        } catch (Exception e) {
            SElog.e(TAG, "get init mode exception:" + e);
        }
    }

    private final class SettingsObserver extends ContentObserver {
        public SettingsObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            if (DataBaseManager.this.isUserCurve(uri)) {
                return;
            }
            if (Settings.System.getUriFor("screen_brightness_mode").equals(uri)) {
                DataBaseManager.this.handleScreenBrightnessModeChange();
            } else if (Settings.System.getUriFor("is_game_mode").equals(uri) || Settings.System.getUriFor("lock_screen_bright_on").equals(uri)) {
                DataBaseManager.this.handleGameStatus();
            } else {
                DataBaseManager.this.handleModeChanged(uri);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isUserCurve(Uri uri) {
        for (int index = 0; index < AppList.CURVElIST.length; index++) {
            if (Settings.Secure.getUriFor(AppList.CURVElIST[index] + "_slopeBr").equals(uri)) {
                UserCurve.getInstance(this.mContext).notifyUserCurve(index);
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenBrightnessModeChange() {
        try {
            int mode = Settings.System.getIntForUser(this.mContentResolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
            String offBy = Settings.System.getStringForUser(this.mContentResolver, "screen_brightness_mode_off_by", ActivityManager.getCurrentUser());
            BrightnessInfo.setAutoMode(mode);
            BrightnessInfo.setModeOffBy(offBy);
            if (1 == mode && BrightnessInfo.isStatusBarOrSetting(offBy)) {
                BrightnessInfo.setOpenAutoTime(SystemClock.elapsedRealtime());
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleScreenBrightnessModeChange Exception = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGameStatus() {
        try {
            int lockBrightness = 0;
            int mode = Settings.System.getIntForUser(this.mContentResolver, "is_game_mode", 0, ActivityManager.getCurrentUser());
            int lock = Settings.System.getIntForUser(this.mContentResolver, "lock_screen_bright_on", 0, ActivityManager.getCurrentUser());
            if (mode == 1 && lock == 1) {
                lockBrightness = 1;
            }
            if (mode != BrightnessInfo.getGameMode()) {
                this.mMultiMode.notifyModeChanged(mode == 1 ? 37 : 38);
                LoggerManager.getInstance(this.mContext).notifyGameModeChanged(mode);
            }
            if (lockBrightness != BrightnessInfo.getLockBrightness()) {
                this.mMultiMode.notifyModeChanged(lockBrightness == 1 ? 39 : 40);
            }
            BrightnessInfo.setGameMode(mode);
            BrightnessInfo.setLockBrightness(lockBrightness);
            this.mMutiModeImpl.notifyGameStatusChanged(mode, lockBrightness);
        } catch (Exception e) {
            SElog.e(TAG, "handleGameStatus exception:" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleModeChanged(Uri uri) {
        if (Settings.System.getUriFor(AbsVicoBrightness.KEY_POWER_SAVE_TYPE).equals(uri)) {
            handleLowPowerSaveChanged();
            return;
        }
        if (Settings.Global.getUriFor("cam_bright_mode").equals(uri)) {
            handleCameraModeChanged();
            return;
        }
        if (Settings.System.getUriFor("vivo_nightmode_used").equals(uri)) {
            handleNightModeChanged();
            return;
        }
        if (Settings.Secure.getUriFor(AbsVicoBrightness.DISPLAY_EYE_PROTECT).equals(uri)) {
            handleProtectedEyeChanged();
            return;
        }
        if (Settings.System.getUriFor("accelerometer_rotation").equals(uri)) {
            handleAccRotationChanged();
            return;
        }
        if (Settings.Secure.getUriFor("vivo_children_mode_enable").equals(uri)) {
            handleChildrenModeChanged();
            return;
        }
        if (Settings.System.getUriFor("vivo_children_mode_enable").equals(uri)) {
            handleChildrenModeChanged();
            return;
        }
        if (Settings.Secure.getUriFor("face_super_power_mode").equals(uri)) {
            handleSavePowerChanged();
            return;
        }
        if (Settings.System.getUriFor("drive_mode_enabled").equals(uri)) {
            handleDriverModeChanged();
            return;
        }
        if (Settings.System.getUriFor("vivo_auto_eye_cct_enable").equals(uri)) {
            handleAutoEyeCctChanged();
            return;
        }
        if (Settings.System.getUriFor(GlobalDragDropExt.FLAG_MULTI_WINDOW).equals(uri)) {
            handleSplitScreenChanged();
            return;
        }
        if (Settings.System.getUriFor("brightness_for_pem").equals(uri)) {
            handleBrightnessPemChanged();
            return;
        }
        if (Settings.System.getUriFor(AbsVicoBrightness.VICO_BRIGHTNESS_NIT).equals(uri)) {
            handleVicoNitChanged();
            return;
        }
        if (Settings.System.getUriFor("anti_fatigue_brightness").equals(uri)) {
            handleVicoModeChanged();
            return;
        }
        if (Settings.System.getUriFor("vivo_flip_brightness_independent_settings").equals(uri)) {
            handleFlipSubChanged();
            return;
        }
        if (Settings.Secure.getUriFor("vivo_career_mode_toggle_state").equals(uri)) {
            handleCareerModeChanged();
            return;
        }
        if (Settings.Secure.getUriFor("vivo_career_mode_auto_enhance_brightness_toggle_state").equals(uri)) {
            handleAutoEnhanceBrightnessChanged();
        } else if (Settings.System.getUriFor("vivo_phone_app_ui_state").equals(uri)) {
            handleCallingUIChanged();
        } else if (Settings.Secure.getUriFor("vivo_increase_screen_bright").equals(uri)) {
            handleSunIncreaseBrightnessChanged();
        }
    }

    private void handleLowPowerSaveChanged() {
        try {
            int mode = Settings.System.getIntForUser(this.mContentResolver, AbsVicoBrightness.KEY_POWER_SAVE_TYPE, 1, ActivityManager.getCurrentUser()) == 2 ? 2 : 0;
            if (BrightnessInfo.getLowPowerMode() == mode) {
                return;
            }
            this.mMultiMode.notifyModeChanged(mode == 2 ? 12 : 13);
            BrightnessInfo.setCorrespondingMode(2, mode);
            this.mMutiModeImpl.handleModeByType(2, mode, true, false);
        } catch (Exception e) {
            SElog.e(TAG, "handleLowPowerSaveChanged exception:" + e);
        }
    }

    private void handleCameraModeChanged() {
        try {
            int mode = Settings.Global.getInt(this.mContentResolver, "cam_bright_mode", 0);
            if (BrightnessInfo.getCamMode() == mode) {
                return;
            }
            this.mMultiMode.notifyModeChanged(mode == 1 ? 10 : 11);
            BrightnessInfo.setCorrespondingMode(3, mode);
            this.mMutiModeImpl.handleModeByType(3, mode, true, false);
        } catch (Exception e) {
            SElog.e(TAG, "handleCameraModeChanged exception:" + e);
        }
    }

    private void handleNightModeChanged() {
        try {
            int mode = Settings.System.getIntForUser(this.mContext.getContentResolver(), "vivo_nightmode_used", 0, ActivityManager.getCurrentUser());
            if (BrightnessInfo.getNightMode() == mode) {
                return;
            }
            this.mMultiMode.notifyModeChanged(mode == 1 ? 16 : 17);
            BrightnessInfo.setCorrespondingMode(4, mode);
            this.mMutiModeImpl.handleModeByType(4, mode, true, false);
        } catch (Exception e) {
            SElog.e(TAG, "handleNightModeChanged exception:" + e);
        }
    }

    private void handleProtectedEyeChanged() {
        try {
            int mode = Settings.Secure.getIntForUser(this.mContentResolver, AbsVicoBrightness.DISPLAY_EYE_PROTECT, 0, ActivityManager.getCurrentUser());
            if (BrightnessInfo.getProtectedEyeMode() == mode) {
                return;
            }
            this.mMultiMode.notifyModeChanged(mode == 1 ? 14 : 15);
            BrightnessInfo.setCorrespondingMode(5, mode);
            this.mMutiModeImpl.handleModeByType(5, mode, true, false);
        } catch (Exception e) {
            SElog.e(TAG, "handleProtectedEyeChanged exception:" + e);
        }
    }

    private void handleAccRotationChanged() {
        try {
            int mode = Settings.System.getIntForUser(this.mContentResolver, "accelerometer_rotation", 1, ActivityManager.getCurrentUser());
            this.mMutiModeImpl.handleModeByType(16, mode, true, false);
        } catch (Exception e) {
            SElog.e(TAG, "handleAccRotationChanged exception:" + e);
        }
    }

    private void handleChildrenModeChanged() {
        try {
            String childrenMode = Settings.Secure.getStringForUser(this.mContentResolver, "vivo_children_mode_enable", ActivityManager.getCurrentUser());
            if (childrenMode == null) {
                childrenMode = Settings.System.getStringForUser(this.mContentResolver, "vivo_children_mode_enable", ActivityManager.getCurrentUser());
            }
            int mode = "true".equals(childrenMode) ? 1 : 0;
            if (BrightnessInfo.getChildrenMode() == mode) {
                return;
            }
            BrightnessInfo.setCorrespondingMode(6, mode);
            this.mMultiMode.notifyModeChanged(mode == 1 ? 18 : 19);
        } catch (Exception e) {
            SElog.e(TAG, "handleChildrenModeChanged exception:" + e);
        }
    }

    private void handleSavePowerChanged() {
        try {
            int mode = Settings.Secure.getIntForUser(this.mContentResolver, "face_super_power_mode", 0, ActivityManager.getCurrentUser());
            if (BrightnessInfo.getSavePowerMode() == mode) {
                return;
            }
            BrightnessInfo.setCorrespondingMode(7, mode);
            this.mMultiMode.notifyModeChanged(mode == 1 ? 20 : 21);
        } catch (Exception e) {
            SElog.e(TAG, "handleSavePowerChanged exception:" + e);
        }
    }

    private void handleDriverModeChanged() {
        try {
            int mode = Settings.System.getIntForUser(this.mContentResolver, "drive_mode_enabled", 0, ActivityManager.getCurrentUser());
            if (BrightnessInfo.getDriverMode() == mode) {
                return;
            }
            this.mMultiMode.notifyModeChanged(mode == 1 ? 22 : 23);
            BrightnessInfo.setCorrespondingMode(8, mode);
        } catch (Exception e) {
            SElog.e(TAG, "handleDriverModeChanged exception:" + e);
        }
    }

    private void handleAutoEyeCctChanged() {
        try {
            int mode = Settings.System.getIntForUser(this.mContentResolver, "vivo_auto_eye_cct_enable", 0, ActivityManager.getCurrentUser());
            if (BrightnessInfo.getAutoEyeCctEnable() == mode) {
                return;
            }
            this.mMultiMode.notifyModeChanged(mode == 1 ? 24 : 25);
            BrightnessInfo.setCorrespondingMode(9, mode);
        } catch (Exception e) {
            SElog.e(TAG, "handleAutoEyeCctChanged exception:" + e);
        }
    }

    private void handleSplitScreenChanged() {
        try {
            int mode = Settings.System.getInt(this.mContentResolver, GlobalDragDropExt.FLAG_MULTI_WINDOW, 0);
            if (BrightnessInfo.getSplitScreenMode() == mode) {
                return;
            }
            BrightnessInfo.setSplitScreenMode(mode);
            this.mMultiMode.notifyModeChanged(mode == 1 ? 34 : 35);
        } catch (Exception e) {
            SElog.e(TAG, "handleSplitScreenChanged exception:" + e);
        }
    }

    private void handleBrightnessPemChanged() {
        try {
            int brightnessForPem = Settings.System.getIntForUser(this.mContentResolver, "brightness_for_pem", 0, ActivityManager.getCurrentUser());
            BrightnessInfo.setBrightnessForPem(brightnessForPem);
            if (CommonInfo.getTemperature() >= 43 && brightnessForPem > 0) {
                HighTemperature.getInstance(this.mContext).notifyPemChanged(9);
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleBrightnessPemChanged exception:" + e);
        }
    }

    private void handleVicoNitChanged() {
        try {
            float vicoNit = Settings.System.getFloatForUser(this.mContentResolver, AbsVicoBrightness.VICO_BRIGHTNESS_NIT, 0.0f, ActivityManager.getCurrentUser());
            BrightnessInfo.setVicoNit((int) vicoNit);
        } catch (Exception e) {
            SElog.e(TAG, "handleVicoNitChanged exception:" + e);
        }
    }

    private void handleVicoModeChanged() {
        try {
            int vicoMode = Settings.System.getIntForUser(this.mContentResolver, "anti_fatigue_brightness", 0, ActivityManager.getCurrentUser());
            BrightnessInfo.setVicoMode(vicoMode);
        } catch (Exception e) {
            SElog.e(TAG, "handleVicoModeChanged exception:" + e);
        }
    }

    private void handleFlipSubChanged() {
        try {
            int flipsub = Settings.System.getIntForUser(this.mContentResolver, "vivo_flip_brightness_independent_settings", 0, ActivityManager.getCurrentUser());
            BrightnessInfo.setFlipSubMode(flipsub);
        } catch (Exception e) {
            SElog.e(TAG, "handleFlipSubChanged exception:" + e);
        }
    }

    private void handleCareerModeChanged() {
        try {
            int careerMode = Settings.Secure.getIntForUser(this.mContentResolver, "vivo_career_mode_toggle_state", 0, ActivityManager.getCurrentUser());
            BrightnessInfo.setCareerMode(careerMode);
        } catch (Exception e) {
            SElog.e(TAG, "handleCareerModeChanged exception:" + e);
        }
    }

    private void handleAutoEnhanceBrightnessChanged() {
        try {
            int autoEnhanceBrightness = Settings.Secure.getIntForUser(this.mContentResolver, "vivo_career_mode_auto_enhance_brightness_toggle_state", 1, ActivityManager.getCurrentUser());
            BrightnessInfo.setAutoEnhanceBrightness(autoEnhanceBrightness);
        } catch (Exception e) {
            SElog.e(TAG, "handleAutoEnhanceBrightnessChanged exception:" + e);
        }
    }

    private void handleCallingUIChanged() {
        try {
            int callingUI = Settings.Global.getInt(this.mContentResolver, "vivo_phone_app_ui_state", 0);
            CommonInfo.setCallingUI(callingUI);
        } catch (Exception e) {
            SElog.e(TAG, "handleCallingUIChanged exception:" + e);
        }
    }

    private void handleSunIncreaseBrightnessChanged() {
        try {
            int sunIncreaseBrightness = Settings.Secure.getIntForUser(this.mContentResolver, "vivo_increase_screen_bright", 0, ActivityManager.getCurrentUser());
            if (BrightnessInfo.getSunIncreaseBrightness() == sunIncreaseBrightness) {
                return;
            }
            BrightnessInfo.setSunIncreaseBrightness(sunIncreaseBrightness);
            this.mMultiMode.notifyModeChanged(sunIncreaseBrightness == 1 ? 88 : 89);
        } catch (Exception e) {
            SElog.e(TAG, "handleSunIncreaseBrightnessChanged exception:" + e);
        }
    }
}
