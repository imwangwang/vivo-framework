package com.vivo.sensor.SDC.motion;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;

/* loaded from: classes.dex */
public class MotionData {
    private static final int CALL_STATE_DIALING = 2;
    private static final int CALL_STATE_IDLE = 0;
    private static final int CALL_STATE_OFFHOOK = 3;
    private static final int CALL_STATE_RINGING = 1;
    private static final int GET_MOTION_STATUS_BY_TYPE = 10;
    private static final int MOTION_DATA_MESSAGE_REMIND_TYPE = 1;
    private static final int MOTION_DATA_RAISEUP_TYPE = 8;
    private static final int MOTION_DATA_SCREENDIABLETOVIEWSETTING_TYPE = 3;
    private static final int MOTION_DATA_SMART_CONVERT_TYPE = 5;
    private static final int MOTION_DATA_SMART_LISTEN_TYPE = 6;
    private static final int MOTION_DATA_SMART_PHONE_TYPE = 7;
    private static final int MOTION_DATA_SMART_TOUCH__TYPE = 4;
    private static final int MOTION_DATA_SMART_UNLOCK_TYPE = 2;
    private static final int MSG_GET_ALL_SETTING_VALUE = 2;
    private static final int MSG_JUST_RECORD = 100;
    private static final int MSG_PUT_MOTION_COUNT = 3;
    private static final int MSG_REGISTER_SETTING_OBSERVER = 1;
    private static final int MSG_RESET_USED_TIME = 11;
    private static final int MSG_SET_MOTION_VCODE = 4;
    private static final int POCKET_MISTOUCH_INDEX = 9;
    private static final int RECORD_MOTION_STATUS = 9;
    private static final String TAG = "MotionData";
    private static final int UPDATE_CALL_REGISTER_COUNT = 8;
    private static final int UPDATE_MOTION_COUNT = 5;
    private static final int UPDATE_RAISEUP_EVENT_COUNT = 6;
    private static final int UPDATE_RAISEUP_REGISTER_COUNT = 7;
    private static ContentResolver mDataResolver;
    private static SDCManager mVCD;
    private static final String[] SettingObserverGroup = {"bbk_smart_remind", "bbk_smart_unlock", "bbk_screen_disable_to_view_setting", "bbk_smart_touch_setting", "bbk_smart_convert", "bbk_smart_listen", "bbk_smart_phone", "bbk_raiseup_wake_enable_setting", "accelerometer_rotation", "vivo_pocket_mistouch", "anti_fatigue_brightness", "vivo_flip_brightness_independent_settings", "vivo_auto_eye_cct_enable"};
    private static int[] mMotionCount = new int[SettingObserverGroup.length * 2];
    private static int[] mTiggerCount = {0, 0, 0, 0, 0, 0, 0, 0};
    private static MotionData sInstance = null;
    private int mPhoneState = 0;
    private boolean mRecordEvent = false;
    private Handler mHandler;
    private ContentObserver mMotionDataContentObserver = new ContentObserver(this.mHandler) { // from class: com.vivo.sensor.SDC.motion.MotionData.1
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            try {
                if (!Settings.System.getUriFor("sdc_motion_type").equals(uri)) {
                    if (Settings.System.getUriFor("sdc_motion_raiseup").equals(uri)) {
                        int raiseup = Settings.System.getInt(MotionData.mDataResolver, "sdc_motion_raiseup", -1);
                        if (raiseup == 0) {
                            MotionData.this.notifyRaiseUpRegister();
                        }
                        if (raiseup == 1) {
                            MotionData.this.notifyRaiseUpEvent();
                        }
                        return;
                    }
                    for (int type = 0; type < MotionData.SettingObserverGroup.length; type++) {
                        if (Settings.System.getUriFor(MotionData.SettingObserverGroup[type]).equals(uri)) {
                            Message msg = MotionData.this.mHandler.obtainMessage(10);
                            msg.arg1 = type;
                            MotionData.this.mHandler.sendMessage(msg);
                            MotionData.this.mHandler.sendEmptyMessage(9);
                        }
                    }
                    return;
                }
                int type2 = Settings.System.getInt(MotionData.mDataResolver, "sdc_motion_type", -1);
                if (type2 != -1) {
                    MotionData.this.setMotionCount(type2);
                }
            } catch (Exception e) {
                SElog.e(MotionData.TAG, "onChange fail = " + e);
            }
        }
    };

    public static MotionData getInstance(Context context) {
        if (sInstance == null) {
            synchronized (MotionData.class) {
                if (sInstance == null) {
                    sInstance = new MotionData(context);
                }
            }
        }
        return sInstance;
    }

    private MotionData(Context context) {
        startMotionHandler(context);
        mDataResolver = context.getContentResolver();
        mVCD = SDCManager.getInstance(context);
    }

    private void startMotionHandler(Context context) {
        this.mHandler = new MotionHandler(SDCImpl.getThread().getLooper());
    }

    public void notifyRegisterSettingObserver() {
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyRaiseUpEvent() {
        this.mHandler.sendEmptyMessage(6);
    }

    public void notifyRaiseUpRegister() {
        this.mHandler.sendEmptyMessage(7);
    }

    public void onPhoneStateChanged(int state) {
        this.mPhoneState = state;
    }

    public void notifySmartCalling() {
        this.mHandler.sendEmptyMessage(8);
    }

    public void notifyUserChanged() {
        this.mHandler.sendEmptyMessage(2);
    }

    public void notifyScreenState(boolean screenOn) {
        this.mRecordEvent = false;
        if (screenOn) {
            this.mRecordEvent = true;
        }
    }

    public void setMotionCount(int type) {
        if (type != 100) {
            Message msg = this.mHandler.obtainMessage(5);
            msg.arg1 = type;
            this.mHandler.sendMessage(msg);
        }
    }

    public void notifySdcReset() {
        this.mHandler.sendEmptyMessage(11);
    }

    public void setMotionVcode() {
        this.mHandler.sendEmptyMessage(4);
    }

    class MotionHandler extends Handler {
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    MotionData.this.registerSettingObserver();
                    break;
                case 2:
                    MotionData.this.getAllSettingValues();
                    break;
                case 4:
                    MotionData.this.putMotionVcode();
                    break;
                case 5:
                    MotionData.this.updateMotionCount(msg.arg1);
                    break;
                case 6:
                    MotionData.this.updateRaiseUpEventCount();
                    break;
                case 7:
                    MotionData.this.updateRaiseUpRegisterCount();
                    break;
                case 8:
                    MotionData.this.updateCallRegisterCount();
                    break;
                case 9:
                    MotionData.this.recordMotionStatus();
                    break;
                case 10:
                    MotionData.this.getMotionStatusByType(msg.arg1);
                    break;
                case 11:
                    MotionData.this.resetTriggerCount();
                    break;
            }
        }

        MotionHandler(Looper looper) {
            super(looper);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerSettingObserver() {
        if (mDataResolver == null) {
            return;
        }
        for (int i = 0; i < SettingObserverGroup.length; i++) {
            mDataResolver.registerContentObserver(Settings.System.getUriFor(SettingObserverGroup[i]), true, this.mMotionDataContentObserver, -1);
        }
        mDataResolver.registerContentObserver(Settings.System.getUriFor("sdc_motion_type"), true, this.mMotionDataContentObserver, -1);
        mDataResolver.registerContentObserver(Settings.System.getUriFor("sdc_motion_raiseup"), true, this.mMotionDataContentObserver, -1);
        this.mHandler.sendEmptyMessageDelayed(2, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getAllSettingValues() {
        int i = 0;
        while (i < SettingObserverGroup.length) {
            try {
                int defaultValue = i == 9 ? 1 : 0;
                mMotionCount[i * 2] = Settings.System.getIntForUser(mDataResolver, SettingObserverGroup[i], defaultValue, ActivityManager.getCurrentUser());
                i++;
            } catch (Exception e) {
                for (int i2 = 0; i2 < SettingObserverGroup.length; i2++) {
                    mMotionCount[i2 * 2] = 0;
                }
                SElog.e(TAG, "getAllSettingValues falied = " + e);
            }
        }
        initTiggerCount();
        recordMotionStatus();
    }

    private void initTiggerCount() {
        try {
            String value = SystemProperties.get("persist.vivo.sdc.motion.count", "unknown");
            if (!value.equals("unknown")) {
                String[] tiggerCount = value.split("-");
                if (tiggerCount.length >= 8) {
                    for (int i = 0; i < 8; i++) {
                        mTiggerCount[i] = Integer.parseInt(tiggerCount[i]);
                    }
                }
                return;
            }
            String data = Settings.System.getString(mDataResolver, "callSdcData");
            if (data == null) {
                data = "0-0-0";
            }
            String[] str = data.split("-");
            for (int i2 = 0; i2 < 3; i2++) {
                mTiggerCount[i2] = Integer.parseInt(str[i2]);
            }
            mTiggerCount[3] = Settings.System.getInt(mDataResolver, "raiseupEvent", 0);
            mTiggerCount[4] = Settings.System.getInt(mDataResolver, "raiseupRegister", 0);
        } catch (Exception e) {
            SElog.e(TAG, "init tigger count fail = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putMotionVcode() {
        try {
            String motionTemp = Settings.System.getString(mDataResolver, "vivoMotionData");
            if (motionTemp == null) {
                motionTemp = "0-0-0-0-0-0-0-0-0-0-0-0-0";
            }
            String[] motionStr = motionTemp.split("-");
            int len = SettingObserverGroup.length > motionStr.length ? motionStr.length : SettingObserverGroup.length;
            for (int i = 0; i < len; i++) {
                mMotionCount[(i * 2) + 1] = Integer.parseInt(motionStr[i]);
            }
            if (SettingObserverGroup.length > motionStr.length) {
                for (int k = motionStr.length; k < SettingObserverGroup.length; k++) {
                    mMotionCount[(k * 2) + 1] = 0;
                }
            }
            String tiggerCount = SystemProperties.get("persist.vivo.sdc.motion.count", "unknown");
            HashMap<String, String> params = new HashMap<>();
            params.put("motiondata", CommonInfo.intArrayToStr(mMotionCount));
            params.put("motionstatus", "count-" + tiggerCount);
            mVCD.singleEvent(SDCManager.EventMotion, System.currentTimeMillis(), 0L, params);
            resetTriggerCount();
        } catch (Exception e) {
            SElog.e(TAG, "motion falied = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetTriggerCount() {
        for (int i = 0; i < SettingObserverGroup.length; i++) {
            try {
                mMotionCount[(i * 2) + 1] = 0;
            } catch (Exception e) {
                SElog.e(TAG, "resetTriggerCount fail = " + e);
                return;
            }
        }
        for (int i2 = 0; i2 < mTiggerCount.length; i2++) {
            mTiggerCount[i2] = 0;
        }
        Settings.System.putString(mDataResolver, "vivoMotionData", "0-0-0-0-0-0-0-0-0-0-0-0-0");
        updateTiggerCountValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMotionCount(int type) {
        try {
            Settings.System.putInt(mDataResolver, "sdc_motion_type", -1);
            String motionTemp = Settings.System.getString(mDataResolver, "vivoMotionData");
            if (motionTemp == null) {
                motionTemp = "0-0-0-0-0-0-0-0-0-0-0-0-0";
            }
            String[] motionStr = motionTemp.split("-");
            int len = SettingObserverGroup.length > motionStr.length ? motionStr.length : SettingObserverGroup.length;
            for (int i = 0; i < len; i++) {
                mMotionCount[(i * 2) + 1] = Integer.parseInt(motionStr[i]);
            }
            if (SettingObserverGroup.length > motionStr.length) {
                for (int k = motionStr.length; k < SettingObserverGroup.length; k++) {
                    mMotionCount[(k * 2) + 1] = 0;
                }
            }
            int[] iArr = mMotionCount;
            int i2 = (type * 2) - 1;
            iArr[i2] = iArr[i2] + 1;
            int[] motionTrigger = new int[SettingObserverGroup.length];
            for (int i3 = 0; i3 < SettingObserverGroup.length; i3++) {
                motionTrigger[i3] = mMotionCount[(i3 * 2) + 1];
            }
            String motionStr2 = CommonInfo.intArrayToStr(motionTrigger);
            Settings.System.putString(mDataResolver, "vivoMotionData", motionStr2);
        } catch (Exception e) {
            SElog.e(TAG, "updateMotionCount failed = " + e);
        }
        updateRemindCount(type);
    }

    private void updateRemindCount(int type) {
        if (type != 1) {
            return;
        }
        int[] iArr = mTiggerCount;
        iArr[6] = iArr[6] + 1;
        if (CommonInfo.getDeviceState() == 0) {
            int[] iArr2 = mTiggerCount;
            iArr2[7] = iArr2[7] + 1;
        }
        updateTiggerCountValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRaiseUpEventCount() {
        try {
            Settings.System.putInt(mDataResolver, "sdc_motion_raiseup", -1);
            if (this.mRecordEvent) {
                return;
            }
            int[] iArr = mTiggerCount;
            iArr[3] = iArr[3] + 1;
            if (CommonInfo.getDeviceState() == 0) {
                int[] iArr2 = mTiggerCount;
                iArr2[5] = iArr2[5] + 1;
            }
            updateTiggerCountValue();
            this.mRecordEvent = true;
        } catch (Exception e) {
            SElog.e(TAG, "updateRaiseUpEventCount failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRaiseUpRegisterCount() {
        try {
            Settings.System.putInt(mDataResolver, "sdc_motion_raiseup", -1);
            int[] iArr = mTiggerCount;
            iArr[4] = iArr[4] + 1;
            updateTiggerCountValue();
        } catch (Exception e) {
            SElog.e(TAG, "updateRaiseUpTiggerCount failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCallRegisterCount() {
        if (this.mPhoneState == 0) {
            int[] iArr = mTiggerCount;
            iArr[2] = iArr[2] + 1;
        } else if (this.mPhoneState == 1) {
            int[] iArr2 = mTiggerCount;
            iArr2[1] = iArr2[1] + 1;
        } else {
            int[] iArr3 = mTiggerCount;
            iArr3[0] = iArr3[0] + 1;
        }
        updateTiggerCountValue();
    }

    private void updateTiggerCountValue() {
        try {
            String value = "" + mTiggerCount[0];
            for (int i = 1; i < mTiggerCount.length; i++) {
                value = value + "-" + mTiggerCount[i];
            }
            SystemProperties.set("persist.vivo.sdc.motion.count", value);
        } catch (Exception e) {
            SElog.e(TAG, "update tigger count value fail = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getMotionStatusByType(int type) {
        int defaultValue = type == 9 ? 1 : 0;
        try {
            mMotionCount[type * 2] = Settings.System.getIntForUser(mDataResolver, SettingObserverGroup[type], defaultValue, ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.e(TAG, "get motion status exception:" + type);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recordMotionStatus() {
        int[] motionStatus = new int[SettingObserverGroup.length];
        for (int i = 0; i < SettingObserverGroup.length; i++) {
            motionStatus[i] = mMotionCount[i * 2];
        }
        HashMap<String, String> params = new HashMap<>();
        params.put("motionstatus", "status-" + CommonInfo.intArrayToStr(motionStatus));
        mVCD.singleEvent(SDCManager.EventMotion, System.currentTimeMillis(), 0L, params);
    }
}
