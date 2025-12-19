package com.vivo.sensor.antimisoperation;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.display.DisplayManagerInternal;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.SystemProperties;
import android.os.WorkSource;
import android.util.FtFeature;
import com.vivo.rms.common.RefreshRateRequester;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.modules.AbsVicoBrightness;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.VivoSensorCallback;

/* loaded from: classes.dex */
public class AntiMisoperation {
    private static final int MSG_ACQUIRE_WAKELOCK = 4;
    private static final int MSG_ANTI_MOVED = 2;
    private static final int MSG_ANTI_WAKE_SYSTEM = 3;
    private static final int MSG_DISABLE_SENSOR = 1;
    private static final int MSG_ENABLE_SENSOR = 0;
    private static final int MSG_RELEASE_WAKELOCK = 5;
    private static final String TAG = "AntiMisoperation";
    private static AntiHandler mAntiHandler;
    private static AntiMisoperation mInstance = null;
    private static HandlerThread thread;
    private VivoSensorCallback.PMSCallback mCallback;
    private Context mContext;
    private DisplayManagerInternal.DisplayPowerRequest mDisplayPowerRequest;
    private Sensor mProxSensor;
    private SDCImpl mSDCImpl;
    private SensorManager mSensorManager;
    private PowerManager.WakeLock mWakeLock;
    private int callerUid = -1;
    private int QQLockHashCode = 0;
    private boolean isPhoneIdle = true;
    public boolean isProxNegative = true;
    private boolean isQQAcquireLock = false;
    public boolean mMonitorEnabled = false;
    private boolean mProxEnabled = false;
    private String mForegroundPkg = "unknown";
    private SensorEventListener mSensorListener = new SensorEventListener() { // from class: com.vivo.sensor.antimisoperation.AntiMisoperation.1
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            AntiMisoperation.this.isProxNegative = event.values[0] > 0.0f;
            if (AntiMisoperation.this.mSDCImpl != null) {
                AntiMisoperation.this.mSDCImpl.antiProxStateChanged((int) event.values[0]);
            }
            if (AntiMisoperation.this.getTriggered() && AntiMisoperation.this.isProxNegative) {
                if (AntiMisoperation.this.mWakeLock.isHeld()) {
                    SElog.d(AntiMisoperation.TAG, "onSensorChanged proximity negative after triggered, logout");
                    AntiMisoperation.mAntiHandler.removeMessages(2);
                    AntiMisoperation.mAntiHandler.sendEmptyMessage(2);
                    return;
                }
                SElog.d(AntiMisoperation.TAG, "onSensorChanged proximity negative when wakeLock is not Held");
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private boolean mUseAntiMisoperation = false;

    public static synchronized AntiMisoperation getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new AntiMisoperation(context);
        }
        return mInstance;
    }

    private AntiMisoperation(Context context) {
        this.mSDCImpl = null;
        this.mContext = context;
        startHandler();
        initAntiWakeLock();
        getSensor();
        this.mSDCImpl = SDCImpl.getInstance(this.mContext);
        SElog.i(TAG, "AntiMisoperation Init Complete!");
    }

    private boolean useAntiMisoperation() {
        String mOpEntry = SystemProperties.get("ro.vivo.op.entry", "no");
        String osName = SystemProperties.get("ro.vivo.os.name", "fos");
        String tierLevel = SystemProperties.get("ro.system.vivo.tierlevel", "1");
        if (mOpEntry.equals("CMCC") || mOpEntry.contains("_RW")) {
            return false;
        }
        if (osName.equals("vos") && tierLevel.equals("1")) {
            return false;
        }
        return true;
    }

    private void startHandler() {
        thread = new HandlerThread(TAG);
        thread.start();
        mAntiHandler = new AntiHandler(thread.getLooper());
    }

    private void initAntiWakeLock() {
        PowerManager pm = (PowerManager) this.mContext.getSystemService("power");
        this.mWakeLock = pm.newWakeLock(1, "AntiMisoperationWakeLock");
        this.mWakeLock.setReferenceCounted(false);
    }

    private void getSensor() {
        this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
        if (this.mSensorManager != null) {
            this.mProxSensor = this.mSensorManager.getDefaultSensor(8);
        }
    }

    public void notifyPhoneState(int phoneState) {
        if (phoneState == 0) {
            this.isPhoneIdle = true;
        } else {
            this.isPhoneIdle = false;
        }
    }

    public void setPMSCallback(DisplayManagerInternal.DisplayPowerRequest request, VivoSensorCallback.PMSCallback callback) {
        this.mDisplayPowerRequest = request;
        this.mCallback = callback;
    }

    public boolean getTriggered() {
        if (this.mMonitorEnabled && this.mProxEnabled) {
            return true;
        }
        return false;
    }

    public void screenStateChanged(int state) {
        if (state == 1) {
            enableMonitor(true);
        }
        if (state == 2) {
            enableMonitor(false);
        }
        SElog.i(TAG, "screenStateChanged = " + state);
    }

    public void enableMonitor(boolean enable) {
        if (!isUseAnti() || this.mCallback == null || this.callerUid == getPkgUid("com.iqoo.engineermode")) {
            return;
        }
        if (enable) {
            if (!this.isPhoneIdle) {
                return;
            }
            if (this.mDisplayPowerRequest != null && this.mDisplayPowerRequest.useProximitySensor) {
                return;
            }
        }
        if (enable != this.mMonitorEnabled) {
            setProximityEnabled(enable);
            this.mMonitorEnabled = enable;
            SElog.i(TAG, "enableMonitor = " + enable);
        }
    }

    public boolean isUseAnti() {
        return this.mUseAntiMisoperation;
    }

    private int getPkgUid(String pkg) throws PackageManager.NameNotFoundException {
        try {
            PackageManager pm = this.mContext.getPackageManager();
            ApplicationInfo ai = pm.getApplicationInfo(pkg, 1);
            int uid = ai.uid;
            return uid;
        } catch (Exception e) {
            SElog.e(TAG, "getPkgUid failed: " + e);
            return 0;
        }
    }

    private void setProximityEnabled(boolean enable) {
        if (enable == this.mProxEnabled) {
            return;
        }
        this.mProxEnabled = enable;
        if (enable) {
            mAntiHandler.removeMessages(0);
            mAntiHandler.sendEmptyMessage(0);
        } else {
            mAntiHandler.removeMessages(1);
            mAntiHandler.sendEmptyMessage(1);
        }
    }

    public void onReleaseWakelock(int lockHashCode) {
        if (!isUseAnti()) {
            return;
        }
        if (lockHashCode == this.QQLockHashCode) {
            SElog.d(TAG, "released lock in onReleaseWakelock");
            this.isQQAcquireLock = false;
        }
        if (getTriggered() && this.mCallback != null && this.mMonitorEnabled && this.mCallback.countBrightFullLocks() == 0) {
            notifyAcquireAntiWakeLock(false);
        }
    }

    private void notifyAcquireAntiWakeLock(boolean enable) {
        if (enable) {
            mAntiHandler.removeMessages(4);
            mAntiHandler.sendEmptyMessage(4);
        } else {
            mAntiHandler.removeMessages(5);
            mAntiHandler.sendEmptyMessage(5);
        }
    }

    public boolean onAcquireWakeLock(int flags, String tag, String packageName, WorkSource ws, int uid, int pid, int lockHashCode) throws PackageManager.NameNotFoundException {
        if (!isUseAnti() || !isScreenOff() || !this.mMonitorEnabled) {
            return false;
        }
        if (isBrightLock(flags)) {
            this.callerUid = getCallerUid(tag, ws);
            isQQWakeLock(uid, lockHashCode);
            SElog.i(TAG, "onAcquireWakeLock tag = " + tag + ";ws = " + ws + ";uid = " + uid + ";lock = " + lockHashCode + "; callerUid =" + this.callerUid);
            if (inWhiteList(tag) || isProximityWakelock(flags) || this.isProxNegative) {
                enableMonitor(false);
                return false;
            }
            if (this.callerUid == getPkgUid("com.android.BBKClock") || this.callerUid == getPkgUid("com.android.deskclock")) {
                logoutAntiMisoperation();
                return false;
            }
            notifyAcquireAntiWakeLock(true);
            return true;
        }
        if (!isSmartWake(flags, tag)) {
            return false;
        }
        enableMonitor(false);
        return false;
    }

    private boolean isBrightLock(int flags) {
        int bright = flags & 15;
        if (bright == 10 || bright == 6) {
            return true;
        }
        return false;
    }

    private int getCallerUid(String tag, WorkSource ws) {
        if (!tag.equals("WindowManager") || ws == null || ws.size() == 0) {
            return -1;
        }
        int uid = ws.get(0);
        return uid;
    }

    private void isQQWakeLock(int uid, int lockHashCode) throws PackageManager.NameNotFoundException {
        int qqUid = getPkgUid("com.tencent.mobileqq");
        if (uid == qqUid) {
            SElog.d(TAG, "acquired lock in onAcquireWakeLock");
            this.isQQAcquireLock = true;
            this.QQLockHashCode = lockHashCode;
        }
    }

    private void logoutAntiMisoperation() {
        mAntiHandler.removeMessages(3);
        mAntiHandler.sendEmptyMessage(3);
    }

    private boolean isScreenOff() {
        if (this.mDisplayPowerRequest != null) {
            return this.mDisplayPowerRequest.policy == 0 || this.mDisplayPowerRequest.policy == 1;
        }
        SElog.i(TAG, "mDisplayPowerRequest is null");
        return false;
    }

    private boolean inWhiteList(String pkg) {
        String[] whiteList_NoCase = {"keyguard", "camera:press_game_key_start_camera"};
        String[] whileList = {"BBKCrontab", "AlarmClock", "VoiceAssistantActivity-PWM", "PhoneGlobals", "RaiseUpWakeService", "PhoneApp", "InCallWakeLockController", "SmartWake", "vivo_hall_bright", "MSimPhoneGlobals", "PhoneAppCrystal", RefreshRateRequester.ENGINEER_MODE_SCENE, "CalendarAlertWakeLock", "com.android.BBKClock", "com.vivo.agent", "com.vivo.virtualbutton:wakeUp", "whatsapp", "jp.naver.line"};
        for (String name : whileList) {
            if (pkg.contains(name)) {
                return true;
            }
        }
        for (String name2 : whiteList_NoCase) {
            if (pkg.toLowerCase().contains(name2.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private boolean isProximityWakelock(int flags) {
        return (flags & 32) != 0;
    }

    private boolean isSmartWake(int flag, String tag) {
        int par = flag & 15;
        boolean isPartialWake = (par & 1) != 0;
        boolean isSmartWake = false;
        if (tag.contains("SmartWakeLogoutAntiMisoperation")) {
            isSmartWake = true;
        }
        return isSmartWake && isPartialWake;
    }

    public boolean isBlockWakeUp(String opPackageName) {
        if (!isUseAnti()) {
            return false;
        }
        this.mForegroundPkg = BrightnessImpl.getForegroundPkg();
        return (isUnBlockAppWakeUp(this.mForegroundPkg) || isQQWakeUp(this.mForegroundPkg)) ? false : true;
    }

    boolean isUnBlockAppWakeUp(String foregroundPkg) {
        String[] unBlockList = {"com.whatsapp", "jp.naver.line.android", "com.android.BBKClock", "com.android.deskclock"};
        boolean ret = false;
        if (!FtFeature.isFeatureSupport("vivo.hardware.popupcamera") && foregroundPkg != null) {
            for (String name : unBlockList) {
                if (name.contains(foregroundPkg)) {
                    SElog.d(TAG, "isUnBlockAppWakeUp is false, foregroundPkg : " + foregroundPkg);
                    ret = true;
                }
            }
        }
        return ret;
    }

    boolean isQQWakeUp(String foregroundPkg) {
        boolean ret = false;
        if (foregroundPkg != null && foregroundPkg.contains("com.tencent.mobileqq")) {
            SElog.d(TAG, "isBlockWakeUp is false, ForegroundPkg contains");
            ret = true;
        }
        if (this.isQQAcquireLock || this.callerUid == getPkgUid("com.tencent.mobileqq")) {
            SElog.d(TAG, "isBlockWakeUp is false, AcquireLock = " + this.isQQAcquireLock + "; calledUid = " + this.callerUid);
            return true;
        }
        return ret;
    }

    private class AntiHandler extends Handler {
        public AntiHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 0:
                    AntiMisoperation.this.registerSensorListener(true);
                    break;
                case 1:
                    AntiMisoperation.this.registerSensorListener(false);
                    break;
                case 2:
                    AntiMisoperation.this.wakeUpSystem("android.server.power:AntiMis-onTrigger");
                    break;
                case 3:
                    AntiMisoperation.this.wakeUpSystem("android.server.power:AntiMis-onLogout");
                    break;
                case 4:
                    AntiMisoperation.this.acquiredAntiWakeLock();
                    break;
                case 5:
                    AntiMisoperation.this.releaseAntiWakeLock();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerSensorListener(boolean enable) {
        if (enable && this.mProxSensor != null) {
            this.mSensorManager.registerListener(this.mSensorListener, this.mProxSensor, 3, mAntiHandler);
            return;
        }
        if (this.mSensorListener != null) {
            this.mSensorManager.unregisterListener(this.mSensorListener, this.mProxSensor);
        }
        this.isProxNegative = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void wakeUpSystem(String details) {
        this.mCallback.wakeUpSystem(details);
        if (this.mDisplayPowerRequest != null && this.mWakeLock.isHeld() && this.mDisplayPowerRequest.policy == 3) {
            this.mWakeLock.release();
            enableMonitor(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void acquiredAntiWakeLock() {
        if (this.mWakeLock != null && !this.mWakeLock.isHeld()) {
            this.mWakeLock.acquire(AbsVicoBrightness.DELAY_TIME * 2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void releaseAntiWakeLock() {
        if (this.mWakeLock != null && this.mWakeLock.isHeld()) {
            this.mWakeLock.release();
        }
    }
}
