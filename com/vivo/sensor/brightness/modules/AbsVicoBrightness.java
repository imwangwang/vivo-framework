package com.vivo.sensor.brightness.modules;

import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.FtDeviceInfo;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.cover.LightCoverManager;
import com.vivo.sensor.brightness.curve.CurveManager;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.info.apptype.AppTypeCallback;
import com.vivo.sensor.brightness.info.apptype.AppTypeManager;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Calendar;

/* loaded from: classes.dex */
public abstract class AbsVicoBrightness {
    public static final String ACTION_RESET_VICO_TIME_POLICY = "android.intent.action.auto_bright.vico.time.policy";
    public static final String ACTION_RESET_VICO_USER_MODIFY = "android.intent.action.auto_bright.vico.modify";
    public static final int DELAY_TIME = 60000;
    public static final int DEVICE_STATE_FOLD = 0;
    public static final int DEVICE_STATE_UNFOLD = 1;
    public static final String DISPLAY_EYE_PROTECT = "night_display_activated";
    public static final String ENFORCE_EXIT_VICO = "enforce_exit_vico";
    public static final int FIVE_MINUTES = 300000;
    public static final String KEY_POWER_SAVE_TYPE = "power_save_type";
    public static final String LOW_POWER = "low_power";
    public static final int MSG_CACULATE_BRIGHTNESS = 5;
    public static final int MSG_GET_AUTO_MODE = 12;
    public static final int MSG_GET_SAVE_TYPE = 10;
    public static final int MSG_GET_TEMPERATURE = 8;
    public static final int MSG_GET_VICO_MODE = 11;
    public static final int MSG_HANDLE_SCREEN_OFF = 14;
    public static final int MSG_HANDLE_SCREEN_ON = 13;
    public static final int MSG_LUX_OVER_THRES_3_SECONDS_EXIT = 15;
    public static final int MSG_PLATFORM_NAME = 1;
    public static final int MSG_REGISTER_OBSERVER = 3;
    public static final int MSG_SET_VICO_BRIGHTNESS_NIT = 6;
    public static final int MSG_SET_VICO_USED_TIME = 7;
    public static final int RESET_TIME = 600000;
    public static final String TAG = "AbsVicoBrightness";
    public static final int TEN_MINUTES = 600000;
    public static final int THIRTY_MINUTES = 1800000;
    public static final String VICO_BRIGHTNESS_NIT = "vico_brightness_nit";
    private static final String VICO_BRIGHTNESS_TIME = "vico_brightness_time";
    public AlarmManager mAlarmManager;
    public AppTypeManager mAppTypeManager;
    public AppTypeCallback mCallback;
    public Context mContext;
    public CurveManager mCurveManager;
    public VicoHandler mHandler;
    public static AbsVicoBrightness mInstance = null;
    public static int DelayTime = 5;
    public ContentObserver mSettingObserver = null;
    public ContentResolver mContentResolver = null;
    public IntentFilter mIntentFilter = null;
    public PendingIntent mResetVicoModifyIntent = null;
    public PendingIntent mResetVicoTimeIntent = null;
    public boolean mVicoEnable = false;
    public boolean mNeedModifyBrightness = false;
    public int mVicoUsedTime = 0;
    public long mSceenOffTime = -1;
    public float mVicoBrightnessNit = 0.0f;
    public long mVicoLuxTimeStamp = -1;
    public long mNotVicoLuxTimeStamp = -1;
    public boolean mFirstEnterVico = true;
    public boolean mFirstExitVico = true;
    public boolean mUseAutoBrightness = false;
    public boolean mSaveMode = false;
    public boolean mLimitTemperature = false;
    public boolean mWhiteList = true;
    public boolean mUserModify = false;
    public String mPlatform = "unkown";
    public int mLogCount = 0;
    private int mDeviceState = 1;

    public static synchronized AbsVicoBrightness getInstance(Context context, Looper looper) {
        if (mInstance == null) {
            if (BrightnessConfig.getVicoVersion() != 2 && BrightnessConfig.getVicoVersion() == 1) {
                mInstance = new VicoBrightnessV1(context, looper);
            } else {
                mInstance = new VicoBrightnessV2(context, looper);
            }
        }
        return mInstance;
    }

    public AbsVicoBrightness(Context context, Looper looper) {
        this.mContext = null;
        this.mHandler = null;
        this.mAppTypeManager = null;
        this.mAlarmManager = null;
        this.mContext = context;
        this.mHandler = new VicoHandler(looper);
        this.mAppTypeManager = AppTypeManager.getInstance(this.mContext, looper);
        this.mAlarmManager = (AlarmManager) this.mContext.getSystemService("alarm");
        this.mAppTypeManager.registerCallBack(this.mCallback);
        this.mCurveManager = CurveManager.getInstance(this.mContext);
        this.mHandler.sendEmptyMessage(1);
        this.mHandler.sendEmptyMessage(3);
    }

    public boolean isLauncher() {
        String curPkg = BrightnessImpl.getForegroundPkg();
        if (curPkg == null) {
            return false;
        }
        return curPkg.contains("launcher");
    }

    public void vicoScreenOn() {
        this.mHandler.sendEmptyMessage(13);
    }

    public void vicoScreenOff() {
        this.mHandler.sendEmptyMessage(14);
    }

    public void vicoBootCompleted() {
        this.mAppTypeManager.getAllAppType();
        this.mHandler.sendEmptyMessage(8);
        this.mHandler.sendEmptyMessage(12);
        this.mHandler.sendEmptyMessage(10);
        this.mHandler.sendEmptyMessage(11);
    }

    public void vicoUserSwitched() {
        this.mHandler.sendEmptyMessage(12);
        this.mHandler.sendEmptyMessage(10);
        this.mHandler.sendEmptyMessage(11);
    }

    public void vicoResetVicoTimePolicy() {
        closeVicoTimePolicy();
    }

    public void getVicoMode() {
        this.mHandler.sendEmptyMessage(11);
    }

    public void getAutoMode() {
        this.mHandler.sendEmptyMessage(12);
    }

    public void getSaveTypeVico() {
        this.mHandler.sendEmptyMessage(10);
    }

    public PendingIntent getPendingIntent(String action) {
        Intent intent = new Intent(action);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, 67108864);
        return pendingIntent;
    }

    public void cancelResetVicoModifyAlarm() {
        if (this.mResetVicoModifyIntent != null) {
            this.mAlarmManager.cancel(this.mResetVicoModifyIntent);
        }
        if (this.mResetVicoTimeIntent != null) {
            this.mAlarmManager.cancel(this.mResetVicoTimeIntent);
        }
    }

    public String execRunShellWithResult(String cmd) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Class<?> ServiceManager = Class.forName("android.os.ServiceManager");
            Method getService = ServiceManager.getMethod("getService", String.class);
            Object service = getService.invoke(ServiceManager, "vivo_daemon.service");
            Class<?> VivoDmServiceProxy = Class.forName("com.vivo.services.daemon.VivoDmServiceProxy");
            Method asInterface = VivoDmServiceProxy.getMethod("asInterface", IBinder.class);
            Object dmService = asInterface.invoke(VivoDmServiceProxy, service);
            Method runShell = VivoDmServiceProxy.getMethod("runShellWithResult", String.class);
            String result = (String) runShell.invoke(dmService, cmd);
            return result;
        } catch (Exception e) {
            SElog.e(TAG, "run cmd failed", e);
            return "";
        }
    }

    public void notifyNewLux(int lux, boolean userModify) {
        if (this.mLogCount > 10) {
            SElog.d(TAG, "notifyNewLux mVicoEnable = " + this.mVicoEnable + "; userModify = " + userModify + "; mLimitTemperature = " + this.mLimitTemperature + "; mSaveMode = " + this.mSaveMode);
            this.mLogCount = 0;
        } else {
            this.mLogCount++;
        }
        this.mUserModify = userModify;
        if (!this.mVicoEnable) {
            return;
        }
        if (userModify) {
            handleUserModifyBrightness();
        } else {
            if (this.mLimitTemperature || this.mSaveMode) {
                return;
            }
            handleVicoLux(lux);
        }
    }

    public void handleUserModifyBrightness() {
        if (this.mNeedModifyBrightness) {
            this.mNeedModifyBrightness = false;
            this.mVicoUsedTime = 0;
            setVicoTime();
        }
    }

    public void handleVicoLux(int lux) {
        if (lux > 150 && lux < 1500) {
            handleEnterVico();
        } else if (lux < 75 || lux > 2000) {
            handleExitVico();
        } else {
            this.mHandler.removeMessages(5);
        }
    }

    public void handleEnterVico() {
        if (this.mWhiteList && handleVicoLuxDelayTime()) {
            if (!this.mNeedModifyBrightness) {
                this.mVicoUsedTime = 0;
                setVicoTime();
                this.mNeedModifyBrightness = true;
            }
            notifyCaculateVicoBrightness();
        }
        if (!this.mWhiteList) {
            this.mHandler.removeMessages(5);
        }
        if (this.mNeedModifyBrightness) {
            this.mFirstExitVico = true;
        }
    }

    public void handleExitVico() {
        boolean isCover = LightCoverManager.getInstance(this.mContext).isLightCover();
        if (this.mNeedModifyBrightness && isCover && this.mWhiteList) {
            this.mFirstExitVico = true;
            return;
        }
        if (this.mNeedModifyBrightness && handleNotVicoLuxDelayTime()) {
            closeVicoTimePolicy();
        }
        if (!this.mNeedModifyBrightness) {
            this.mFirstEnterVico = true;
        }
    }

    public boolean handleVicoLuxDelayTime() {
        long current = SystemClock.elapsedRealtime();
        if (this.mFirstEnterVico) {
            this.mFirstEnterVico = false;
            this.mVicoLuxTimeStamp = current;
        }
        return current - this.mVicoLuxTimeStamp > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS;
    }

    public boolean handleNotVicoLuxDelayTime() {
        long current = SystemClock.elapsedRealtime();
        if (this.mFirstExitVico) {
            this.mFirstExitVico = false;
            this.mNotVicoLuxTimeStamp = current;
        }
        return current - this.mNotVicoLuxTimeStamp > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS;
    }

    public void closeVicoTimePolicy() {
        SElog.d(TAG, "closeVicoTimePolicy");
        this.mHandler.removeMessages(5);
        this.mNeedModifyBrightness = false;
        this.mVicoUsedTime = 0;
        setVicoTime();
        this.mVicoBrightnessNit = 0.0f;
        this.mHandler.sendEmptyMessage(6);
        this.mHandler.sendEmptyMessage(7);
    }

    public void getVicoState() {
        int eyeProtect = getEyeProtectState();
        float vicoNit = Settings.System.getFloatForUser(this.mContext.getContentResolver(), VICO_BRIGHTNESS_NIT, Float.NaN, ActivityManager.getCurrentUser());
        int exitVico = Settings.System.getIntForUser(this.mContext.getContentResolver(), ENFORCE_EXIT_VICO, 0, ActivityManager.getCurrentUser());
        boolean vicoEnable = false;
        if (BrightnessInfo.isSupportVico() && eyeProtect == 1 && exitVico == 0) {
            vicoEnable = true;
        }
        SElog.d(TAG, "getVicoState eyeProtect = " + eyeProtect + "; exitVico=" + exitVico + "; vicoEnable=" + vicoEnable);
        PemBrightness.getInstance().onVicoBrightnessChanged(vicoNit, vicoEnable);
    }

    public void resetVicoModify() {
        int eyeProtect = getEyeProtectState();
        if (eyeProtect == 1 && this.mCurveManager.getUserSetting() && this.mCurveManager.getRestoreCurveByVico()) {
            this.mCurveManager.resetCurrentCurve();
        }
    }

    public class VicoHandler extends Handler {
        public VicoHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    AbsVicoBrightness.this.getPlatform();
                    break;
                case 5:
                    AbsVicoBrightness.this.caculateVicoBrightness();
                    break;
                case 6:
                    AbsVicoBrightness.this.updateVicoBrightnessNit();
                    break;
                case 7:
                    AbsVicoBrightness.this.updateVicoUsedTime();
                    break;
                case 8:
                    AbsVicoBrightness.this.getTemperature();
                    break;
                case 10:
                    AbsVicoBrightness.this.getSaveType();
                    break;
                case 11:
                    AbsVicoBrightness.this.getVicoBrightnessMode();
                    break;
                case 12:
                    AbsVicoBrightness.this.getAutoBrightnessMode();
                    break;
                case 13:
                    AbsVicoBrightness.this.handleScreenOn();
                    break;
                case 14:
                    AbsVicoBrightness.this.handleScreenOff();
                    break;
                case 15:
                    AbsVicoBrightness.this.handleExitVico();
                    break;
            }
        }
    }

    public void getPlatform() {
        this.mPlatform = SystemProperties.get("ro.vivo.product.platform", "unkown").toLowerCase();
    }

    public void caculateVicoBrightness() {
        if (!this.mNeedModifyBrightness) {
            return;
        }
        this.mVicoUsedTime++;
        setVicoTime();
        if (this.mVicoUsedTime <= 60) {
            this.mVicoBrightnessNit = (float) ((this.mVicoUsedTime * (-0.0556d) * this.mVicoUsedTime) + (this.mVicoUsedTime * 4.4371d));
            SElog.d(TAG, "current vicoBrightness: " + this.mVicoBrightnessNit + " mVicoUsedTime: " + this.mVicoUsedTime);
            this.mHandler.sendEmptyMessage(6);
            notifyCaculateVicoBrightness();
        }
    }

    public void updateVicoBrightnessNit() {
        try {
            Settings.System.putFloatForUser(this.mContext.getContentResolver(), VICO_BRIGHTNESS_NIT, this.mVicoBrightnessNit, ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.i(TAG, "updateVicoBrightnessNit failed: " + e);
        }
    }

    public void updateVicoUsedTime() {
        try {
            Settings.System.putIntForUser(this.mContext.getContentResolver(), VICO_BRIGHTNESS_TIME, this.mVicoUsedTime, ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.i(TAG, "updateVicoUsedTime failed: " + e);
        }
    }

    public void getTemperature() {
        if (!this.mVicoEnable) {
            return;
        }
        int temperature = FtDeviceInfo.getBoardTempure();
        SElog.d(TAG, "tempature is " + temperature);
        int status = 1;
        try {
            if (temperature > 43) {
                this.mLimitTemperature = true;
                closeVicoTimePolicy();
            } else {
                this.mLimitTemperature = false;
                if (!this.mSaveMode) {
                    status = 0;
                }
            }
            Settings.System.putIntForUser(this.mContext.getContentResolver(), ENFORCE_EXIT_VICO, status, ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.e(TAG, "get temperature failed", e);
        }
        if (!this.mHandler.hasMessages(8)) {
            this.mHandler.sendEmptyMessageDelayed(8, 10000L);
        }
    }

    public void getSaveType() {
        int status = 1;
        int lowPowerValue = 0;
        try {
            this.mSaveMode = false;
            int powerSaveTypeValue = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), KEY_POWER_SAVE_TYPE, 1, ActivityManager.getCurrentUser());
            if (InfoImpl.OVERSEA) {
                lowPowerValue = Settings.Global.getInt(this.mContext.getContentResolver(), LOW_POWER, 0);
            }
            this.mSaveMode = lowPowerValue == 1 || powerSaveTypeValue == 2;
            if (this.mSaveMode) {
                closeVicoTimePolicy();
            } else if (!this.mLimitTemperature) {
                status = 0;
            }
            Settings.System.putIntForUser(this.mContext.getContentResolver(), ENFORCE_EXIT_VICO, status, ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.e(TAG, "getSaveType failed: " + e);
        }
    }

    public void getVicoBrightnessMode() {
        int eyeProtect = getEyeProtectState();
        boolean curVicoEnable = false;
        if (eyeProtect == 1) {
            curVicoEnable = true;
        }
        if (!curVicoEnable) {
            closeVicoTimePolicy();
        } else {
            if (this.mVicoEnable != curVicoEnable) {
                this.mVicoUsedTime = 0;
                setVicoTime();
            }
            if (!this.mHandler.hasMessages(8)) {
                this.mHandler.sendEmptyMessage(8);
            }
            notifyCaculateVicoBrightness();
        }
        this.mVicoEnable = curVicoEnable;
    }

    public void getAutoBrightnessMode() {
        int auto = Settings.System.getIntForUser(this.mContext.getContentResolver(), "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
        this.mUseAutoBrightness = auto != 0;
        if (!this.mUseAutoBrightness) {
            this.mNeedModifyBrightness = false;
            this.mVicoUsedTime = 0;
            setVicoTime();
        } else {
            this.mVicoBrightnessNit = 0.0f;
            this.mHandler.sendEmptyMessage(6);
            this.mHandler.sendEmptyMessage(7);
        }
    }

    public void handleScreenOn() {
        if (this.mVicoEnable) {
            cancelResetVicoModifyAlarm();
            this.mHandler.removeMessages(8);
            this.mHandler.sendEmptyMessage(8);
            long screenOffTime = SystemClock.elapsedRealtime() - this.mSceenOffTime;
            if (this.mSceenOffTime != -1 && screenOffTime > 600000) {
                this.mVicoUsedTime = 0;
                setVicoTime();
                this.mVicoBrightnessNit = 0.0f;
                this.mHandler.sendEmptyMessage(6);
                this.mHandler.sendEmptyMessage(7);
            }
            notifyCaculateVicoBrightness();
        }
    }

    public void handleScreenOff() {
        this.mSceenOffTime = SystemClock.elapsedRealtime();
        this.mHandler.removeMessages(5);
        this.mHandler.removeMessages(8);
        if (this.mVicoEnable) {
            if (this.mResetVicoModifyIntent == null) {
                this.mResetVicoModifyIntent = getPendingIntent(ACTION_RESET_VICO_USER_MODIFY);
            }
            if (this.mResetVicoTimeIntent == null) {
                this.mResetVicoTimeIntent = getPendingIntent(ACTION_RESET_VICO_TIME_POLICY);
            }
            Calendar calendar = Calendar.getInstance();
            long now = calendar.getTimeInMillis();
            cancelResetVicoModifyAlarm();
            this.mAlarmManager.setExact(0, 1800000 + now, this.mResetVicoModifyIntent);
            this.mAlarmManager.setExact(0, 600000 + now, this.mResetVicoTimeIntent);
        }
    }

    public void notifyCaculateVicoBrightness() {
        if (!this.mHandler.hasMessages(5)) {
            Message msg = Message.obtain();
            msg.what = 5;
            this.mHandler.sendMessageDelayed(msg, 60000L);
        }
    }

    public int getEyeProtectState() {
        int state = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), DISPLAY_EYE_PROTECT, 0, ActivityManager.getCurrentUser());
        return state;
    }

    public void setVicoTime() {
        BrightnessInfo.setVicoTime(this.mVicoUsedTime);
    }

    public void notifyfoldStateChaged(int state) {
        this.mDeviceState = state;
        if (InfoImpl.mIsFlipPhone) {
            if (state == 0 && BrightnessInfo.isSupportVico()) {
                handleScreenOff();
            } else if (state == 1 && BrightnessInfo.isSupportVico()) {
                handleScreenOn();
            }
        }
    }

    public boolean filpAndFolded() {
        if (InfoImpl.mIsFlipPhone) {
            if (this.mDeviceState == 1) {
                BrightnessInfo.setFlipAndFoldedState(false);
                return false;
            }
            if (this.mDeviceState == 0) {
                BrightnessInfo.setFlipAndFoldedState(true);
                return true;
            }
        }
        return false;
    }

    public void setDelayTime(int delayTime) {
        if (this.mVicoUsedTime > 0) {
            SElog.d(TAG, "vico is running, can not set delaytime");
        } else if (delayTime > 0) {
            DelayTime = delayTime;
            SElog.d(TAG, "set delaytime " + delayTime);
        }
    }
}
