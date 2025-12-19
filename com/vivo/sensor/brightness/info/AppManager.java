package com.vivo.sensor.brightness.info;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.IActivityTaskManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveSwitch;
import com.vivo.sensor.brightness.info.apptype.AppTypeManager;
import com.vivo.sensor.brightness.modules.GameBrightness;
import com.vivo.sensor.brightness.sdc.UserModifyRecorder;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.gyro.GameModeGyroEnhance;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.proximity.ProxDelayTime;
import com.vivo.sensor.sensoroperate.ProximityOperation;
import com.vivo.vdragdrop.DragAndDropConstantUtils;

/* loaded from: classes.dex */
public class AppManager {
    private static final int MSG_APP_CHANGED = 1;
    public static final String TAG = "AutoAppManager";
    private static String mForegroundPkg = "unknown";
    private static AppManager mInstance = null;
    private int mAutoMode;
    private GameBrightness mGameBrightness;
    private GameModeGyroEnhance mGameModeGyroEnhance;
    private AppHandler mHandler;
    private String mAutoModeClosedPkg = null;
    private Context mContext = AutomaticBrightnessController.getContext();
    private CurveSwitch mCurveSwitch = CurveSwitch.getInstance(this.mContext);
    private AutoList mAutoList = AutoList.getInstance();
    private ProximityOperation mProxOps = ProximityOperation.getInstance(this.mContext);
    private InfoManager mInfoManager = InfoManager.getInstance(this.mContext);
    private AppTypeManager mAppTypeManager = AppTypeManager.getInstance(this.mContext, AutomaticBrightnessController.getInfoThread().getLooper());

    public static synchronized AppManager getInstance() {
        if (mInstance == null) {
            mInstance = new AppManager();
        }
        return mInstance;
    }

    private AppManager() {
        this.mAutoMode = 0;
        startHandler();
        this.mAutoMode = Settings.System.getIntForUser(this.mContext.getContentResolver(), "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
        this.mGameModeGyroEnhance = GameModeGyroEnhance.getInstance(this.mContext);
        this.mGameBrightness = GameBrightness.getInstance();
    }

    private void startHandler() {
        this.mHandler = new AppHandler(AutomaticBrightnessController.getInfoThread().getLooper());
    }

    public void appChange(int pid, int uid, boolean foregroundActivities, String packageName, String processName) {
        Message msg = this.mHandler.obtainMessage(1);
        msg.arg1 = pid;
        msg.arg2 = uid;
        msg.obj = Boolean.valueOf(foregroundActivities);
        Bundle bundle = new Bundle();
        bundle.putString(DragAndDropConstantUtils.BundleKey.PACKAGE_NAME, processName);
        bundle.putString("processName", processName);
        msg.setData(bundle);
        this.mHandler.sendMessage(msg);
    }

    public void notifyAutoModeClosed(String pkg) {
        if (this.mAutoMode == 0) {
            return;
        }
        if (this.mAutoList.isAutoModeChangeWhiteList(pkg)) {
            this.mAutoMode = 0;
            return;
        }
        this.mAutoMode = 0;
        this.mAutoModeClosedPkg = pkg;
        SElog.i(TAG, "auto brightness mode was closed by pkg = " + pkg);
    }

    public void notifyAutoModeOpened() {
        this.mAutoMode = 1;
    }

    private class AppHandler extends Handler {
        public AppHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws PackageManager.NameNotFoundException {
            switch (msg.what) {
                case 1:
                    AppManager.this.handleAppChange(msg.arg1, msg.arg2, ((Boolean) msg.obj).booleanValue(), msg.getData());
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAppChange(int pid, int uid, boolean foregroundActivities, Bundle bundle) throws PackageManager.NameNotFoundException {
        String uidName = getAppByUid(uid);
        String topName = getTopApp();
        String packageName = bundle.getString(DragAndDropConstantUtils.BundleKey.PACKAGE_NAME);
        String processName = bundle.getString("processName");
        if (!mForegroundPkg.equals(topName)) {
            handlePhoneAppChanged(topName);
            ProxDelayTime.appChange(topName);
            if (this.mAutoModeClosedPkg != null && !this.mAutoModeClosedPkg.equals(topName)) {
                this.mAutoModeClosedPkg = null;
                Settings.System.putIntForUser(this.mContext.getContentResolver(), "screen_brightness_mode", 1, ActivityManager.getCurrentUser());
            }
        }
        this.mGameModeGyroEnhance.NotifyProcessInfo(topName, uid, foregroundActivities);
        this.mCurveSwitch.appChange(topName);
        this.mGameBrightness.appChange(topName);
        mForegroundPkg = topName;
        SElog.i(TAG, "uidName = " + uidName + "; topName = " + topName + "; foregroundActivities = " + foregroundActivities + "; packageName = " + packageName + "; processName = " + processName);
    }

    private String getAppByUid(int uid) {
        String app = this.mContext.getPackageManager().getNameForUid(uid);
        if (app == null) {
            return "unknown";
        }
        return app;
    }

    public String getTopApp() throws PackageManager.NameNotFoundException {
        String app = "unknown";
        IActivityTaskManager atm = ActivityTaskManager.getService();
        try {
            ActivityTaskManager.RootTaskInfo info = atm.getFocusedRootTaskInfo();
            app = info.topActivity.getPackageName();
            String activity = info.topActivity.getClassName();
            if (!mForegroundPkg.equals(app)) {
                ApplicationInfo ai = this.mContext.getPackageManager().getApplicationInfo(app, 1);
                this.mAppTypeManager.getAppType(ai.uid);
            }
            UserModifyRecorder.getInstance(this.mContext).onForegroundActivitiesChanged(activity, app);
        } catch (Exception e) {
            SElog.i(TAG, "getTopApp failed: " + e);
        }
        return app;
    }

    private void handlePhoneAppChanged(String app) {
        int state = this.mAutoList.getPhoneAppState(app);
        if (!BrightnessImpl.isUnderProx() && !this.mInfoManager.isCallingState()) {
            this.mProxOps.appNameChanged(app);
        }
        NativeNotificationImpl.getInstance(this.mContext).phoneAppChanged(state);
    }

    private void isNoTransitionApp(String app) {
        if (BrightnessImpl.isUnderLight()) {
            boolean flag = this.mAutoList.isNoTransitionApp(app);
            if (flag) {
                NativeNotificationImpl.getInstance(this.mContext).phoneAppChanged(1);
            }
        }
    }

    public static String getForegroundPkg() {
        return mForegroundPkg;
    }
}
