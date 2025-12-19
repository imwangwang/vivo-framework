package com.vivo.sensor.brightness.sdc;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.info.apptype.AppTypeCallback;
import com.vivo.sensor.brightness.info.apptype.AppTypeInfo;
import com.vivo.sensor.brightness.info.apptype.AppTypeManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes.dex */
public class UserModifyRecorder {
    private static final int MSG_BRIGHTNESS_FLOAT_CHANGE = 3;
    private static final int MSG_BRIGHTNESS_MODE_CHANGE = 4;
    private static final int MSG_GET_INIT_STATUS = 1;
    private static final int MSG_REGISTER_SETTINGS = 2;
    private static final String TAG = "UserModifyRecorder";
    private Context mContext;
    private SDCImpl mSDCImpl;
    private static Object mLock = new Object();
    private static UserModifyRecorder mInstance = null;
    private Handler mHandler = null;
    private AppTypeManager mAppTypeManager = null;
    private int mSettingAlgo = -1;
    private int mSettingLcm = -1;
    private int mSettingNit = -1;
    private int mBacklightMode = -1;
    private String mPrePkg = "unknown";
    private String mPreAn = "unknown";
    private String mPkg = "unknown";
    private String mAn = "unknown";
    AppTypeInfo mAppTypeInfo = null;
    private AppTypeCallback mCallback = new AppTypeCallback() { // from class: com.vivo.sensor.brightness.sdc.UserModifyRecorder.1
        @Override // com.vivo.sensor.brightness.info.apptype.AppTypeCallback
        public void notifyAppType(AppTypeInfo info) {
            UserModifyRecorder.this.mAppTypeInfo = info;
            if (UserModifyRecorder.this.mPrePkg.equals(UserModifyRecorder.this.mPkg) || UserModifyRecorder.this.mSDCImpl == null) {
                return;
            }
            UserModifyRecorder.this.mSDCImpl.onForegroundActivitiesChanged(UserModifyRecorder.this.mPrePkg, UserModifyRecorder.this.mPkg, String.valueOf(UserModifyRecorder.this.mAppTypeInfo.type), UserModifyRecorder.this.getSubType());
        }
    };

    public static UserModifyRecorder getInstance(Context context) {
        if (mInstance == null) {
            synchronized (mLock) {
                if (mInstance == null) {
                    mInstance = new UserModifyRecorder(context);
                }
            }
        }
        return mInstance;
    }

    private UserModifyRecorder(Context context) {
        this.mContext = null;
        this.mSDCImpl = null;
        this.mContext = context;
        startHandler();
        initialize();
        this.mSDCImpl = SDCImpl.getInstance(context);
    }

    public void notifyBrightnessFloatChange(float algoFloat, String changeBy) {
        Message msg = Message.obtain();
        msg.what = 3;
        msg.arg1 = BrightnessImpl.algoFloat2AlgoInt(algoFloat);
        msg.arg2 = BrightnessImpl.algo2Lcm(algoFloat);
        msg.obj = changeBy;
        this.mHandler.removeMessages(3);
        this.mHandler.sendMessage(msg);
    }

    public void notifyBrightnessModeChange(int mode) {
        Message msg = Message.obtain();
        msg.what = 4;
        msg.arg1 = mode;
        this.mHandler.removeMessages(4);
        this.mHandler.sendMessage(msg);
    }

    public void onForegroundActivitiesChanged(String activity, String app) {
        if (app.equals("com.android.permissioncontroller")) {
            return;
        }
        this.mPrePkg = this.mPkg;
        this.mPreAn = this.mAn;
        this.mPkg = app;
        this.mAn = activity;
    }

    private void startHandler() {
        this.mHandler = new UserModifyHandler(AutomaticBrightnessController.getInfoThread().getLooper());
        this.mAppTypeManager = AppTypeManager.getInstance(this.mContext, AutomaticBrightnessController.getInfoThread().getLooper());
        this.mAppTypeManager.registerCallBack(this.mCallback);
        this.mAppTypeInfo = new AppTypeInfo(1);
        this.mAppTypeInfo.type = -1;
        this.mAppTypeInfo.superType = -1;
        this.mAppTypeInfo.subType[0] = -1;
    }

    private void initialize() {
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessageDelayed(1, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    private class UserModifyHandler extends Handler {
        public UserModifyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    UserModifyRecorder.this.getInitStatus();
                    break;
                case 3:
                    UserModifyRecorder.this.handleBrightnessFloatChange(msg.arg1, msg.arg2, (String) msg.obj);
                    break;
                case 4:
                    UserModifyRecorder.this.handleBrightnessModeChange(msg.arg1);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getInitStatus() {
        try {
            ContentResolver resolver = this.mContext.getContentResolver();
            this.mBacklightMode = Settings.System.getIntForUser(resolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
            float brightness = Settings.System.getFloatForUser(resolver, "screen_brightness_float", 0.4f, ActivityManager.getCurrentUser());
            String changeBy = Settings.System.getStringForUser(resolver, "brightness_adj_change_by", ActivityManager.getCurrentUser());
            notifyBrightnessFloatChange(brightness, changeBy);
        } catch (Exception e) {
            SElog.e(TAG, "getInitStatus failed: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBrightnessFloatChange(int algo, int lcm, String changeBy) {
        try {
            ContentResolver resolver = this.mContext.getContentResolver();
            String offBy = Settings.System.getStringForUser(resolver, "screen_brightness_mode_off_by", ActivityManager.getCurrentUser());
            if (offBy == null || offBy.equals("")) {
                offBy = "unknown";
            }
            int curSettingNit = (int) BrightnessImpl.lcm2nit(lcm);
            Map<String, String> map = new HashMap<>();
            map.put("pSet", String.valueOf(this.mSettingAlgo));
            map.put("Set", String.valueOf(algo));
            map.put("pLcm", String.valueOf(this.mSettingLcm));
            map.put("Lcm", String.valueOf(lcm));
            map.put("pNit", String.valueOf(this.mSettingNit));
            map.put("nit", String.valueOf(curSettingNit));
            map.put("pMod", String.valueOf(this.mBacklightMode));
            map.put("Mod", String.valueOf(this.mBacklightMode));
            map.put("Pkg", this.mPkg);
            map.put("pPkg", this.mPrePkg);
            map.put("An", this.mAn);
            map.put("pAn", this.mPreAn);
            map.put("cBy", changeBy);
            map.put("oBy", offBy);
            map.put("apptype", String.valueOf(this.mAppTypeInfo.type));
            map.put("subtype", getSubType());
            if (this.mSettingAlgo == -1) {
                map.put("Rea", "boot");
            } else {
                map.put("Rea", "user");
            }
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyBrightEvent(map);
            }
            this.mSettingAlgo = algo;
            this.mSettingLcm = lcm;
            this.mSettingNit = curSettingNit;
        } catch (Exception e) {
            SElog.e(TAG, "handleBrightnessFloatChange failed: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBrightnessModeChange(int mode) {
        try {
            ContentResolver resolver = this.mContext.getContentResolver();
            String offBy = Settings.System.getStringForUser(resolver, "screen_brightness_mode_off_by", ActivityManager.getCurrentUser());
            if (offBy == null || offBy.equals("")) {
                offBy = "unknown";
            }
            Map<String, String> map = new HashMap<>();
            map.put("pMod", String.valueOf(this.mBacklightMode));
            map.put("Mod", String.valueOf(mode));
            map.put("oBy", offBy);
            map.put("pSet", String.valueOf(this.mSettingAlgo));
            map.put("Set", String.valueOf(this.mSettingAlgo));
            map.put("pLcm", String.valueOf(this.mSettingLcm));
            map.put("Lcm", String.valueOf(this.mSettingLcm));
            map.put("pNit", String.valueOf(this.mSettingNit));
            map.put("nit", String.valueOf(this.mSettingNit));
            map.put("Pkg", this.mPkg);
            map.put("pPkg", this.mPrePkg);
            map.put("An", this.mAn);
            map.put("pAn", this.mPreAn);
            map.put("cBy", offBy);
            map.put("apptype", String.valueOf(this.mAppTypeInfo.type));
            map.put("subtype", getSubType());
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyBrightEvent(map);
            }
            this.mBacklightMode = mode;
        } catch (Exception e) {
            SElog.e(TAG, "handleBrightnessModeChange failed: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getSubType() {
        String subType = "";
        int len = this.mAppTypeInfo.subType.length;
        for (int i = 0; i < len - 1; i++) {
            subType = subType + this.mAppTypeInfo.subType[i] + ",";
        }
        return len > 0 ? subType + this.mAppTypeInfo.subType[len - 1] : subType;
    }
}
