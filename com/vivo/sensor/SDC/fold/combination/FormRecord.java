package com.vivo.sensor.SDC.fold.combination;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.SDC.fold.single.Holster;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class FormRecord {
    private static final int APP_REASON = 1;
    private static final int CAMERA_REASON = 3;
    private static final int FOLD_REASON = 2;
    private static final int LIMITSIZE = 16384;
    private static final int MSG_INIT_PARAMS = 1;
    private static final int MSG_PUT_FORM_VCODE = 4;
    private static final int MSG_UPDATE_APP_USE_INFO = 2;
    private static final int MSG_UPDATE_RECORD = 3;
    private static String TAG = "FormRecord";
    private static FormRecord sInstance = null;
    private Context mContext;
    private SDCManager mVCD;
    private HashMap<String, String> mRecordMap = new HashMap<>();
    private String mLastPkgName = "unknow";
    private long mStartRecordRealTime = -1;
    private String mStartRecordSysTime = "-1";
    private boolean mLastScreenOn = true;
    private int mLastFoldingForm = 0;
    private int mLastCameraForm = 0;
    private FormRecordHandler mHandler = new FormRecordHandler(SDCImpl.getThread().getLooper());

    public static FormRecord getInstance(Context context) {
        if (sInstance == null) {
            synchronized (FormRecord.class) {
                if (sInstance == null) {
                    sInstance = new FormRecord(context);
                }
            }
        }
        return sInstance;
    }

    private FormRecord(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(context);
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyScreenState(boolean screenOn) {
        if (CommonInfo.getDeviceState() == -1) {
            this.mLastScreenOn = screenOn;
            return;
        }
        if (!screenOn) {
            handleAppUseInfo();
        } else {
            this.mStartRecordRealTime = SystemClock.elapsedRealtime() / 1000;
            this.mStartRecordSysTime = CommonInfo.getCurrentSystemTime(System.currentTimeMillis());
        }
        this.mLastScreenOn = screenOn;
    }

    public void notifyFoldingFormChanged(int last, int current) {
        if (CommonInfo.getDeviceState() == 100) {
            return;
        }
        long time = (SystemClock.elapsedRealtime() / 1000) - this.mStartRecordRealTime;
        if (this.mLastScreenOn) {
            String curSysTime = CommonInfo.getCurrentSystemTime(System.currentTimeMillis());
            if (time > 10 && this.mStartRecordRealTime != -1) {
                String record = "2_" + this.mStartRecordSysTime + "_" + curSysTime;
                String record2 = (record + "_" + last + "_0") + "_-1_-1_-1_" + Holster.hasHolster() + "_" + this.mLastPkgName;
                this.mHandler.removeMessages(3);
                Message msg = this.mHandler.obtainMessage(3);
                msg.obj = record2;
                this.mHandler.sendMessage(msg);
            }
            this.mStartRecordRealTime = SystemClock.elapsedRealtime() / 1000;
            this.mStartRecordSysTime = curSysTime;
        }
        this.mLastFoldingForm = current;
    }

    public void notifyCameraFormChanged(int last, int current) {
        long time = (SystemClock.elapsedRealtime() / 1000) - this.mStartRecordRealTime;
        if (this.mLastScreenOn) {
            String curSysTime = CommonInfo.getCurrentSystemTime(System.currentTimeMillis());
            if (time > 10 && this.mStartRecordRealTime != -1) {
                String record = "3_" + this.mStartRecordSysTime + "_" + curSysTime;
                String record2 = (record + "_0_" + last) + "_" + RegisterSensor.getGravityData() + "_" + Holster.hasHolster() + "_" + this.mLastPkgName;
                this.mHandler.removeMessages(3);
                Message msg = this.mHandler.obtainMessage(3);
                msg.obj = record2;
                this.mHandler.sendMessage(msg);
            }
            this.mStartRecordRealTime = SystemClock.elapsedRealtime() / 1000;
            this.mStartRecordSysTime = curSysTime;
        }
        this.mLastCameraForm = current;
    }

    public void onForegroundActivitiesChanged(String pkg) {
        if (this.mLastPkgName.equals(pkg) || !this.mLastScreenOn || CommonInfo.getDeviceState() == -1) {
            this.mLastPkgName = pkg;
        } else {
            handleAppUseInfo();
            this.mLastPkgName = pkg;
        }
    }

    public void handleAppUseInfo() {
        Message msg = this.mHandler.obtainMessage(2);
        msg.obj = this.mLastPkgName;
        this.mHandler.sendMessage(msg);
    }

    public void notifyRecordVcode() {
        this.mHandler.sendEmptyMessage(4);
    }

    private class FormRecordHandler extends Handler {
        public FormRecordHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    FormRecord.this.initFormRecord();
                    break;
                case 2:
                    FormRecord.this.updateAppUseInfo((String) msg.obj);
                    break;
                case 3:
                    FormRecord.this.updateRecord((String) msg.obj);
                    break;
                case 4:
                    FormRecord.this.putFormVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initFormRecord() {
        try {
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), "fold_form_sdc");
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mRecordMap.putAll(CommonInfo.jsonStringToMap(jsonStr));
            }
        } catch (Exception e) {
            SElog.e(TAG, "initRecordMap exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAppUseInfo(String pkgName) {
        try {
            long curRealTime = SystemClock.elapsedRealtime() / 1000;
            String curSysTime = CommonInfo.getCurrentSystemTime(System.currentTimeMillis());
            if (!pkgName.equals("unknow") && this.mStartRecordRealTime != -1) {
                long time = curRealTime - this.mStartRecordRealTime;
                if (time > 10) {
                    String record = "1_" + this.mStartRecordSysTime + "_" + curSysTime;
                    updateRecord((CommonInfo.getDeviceState() == 100 ? record + "_0_" + this.mLastCameraForm : record + "_" + this.mLastFoldingForm + "_0") + "_-1_-1_-1_" + Holster.hasHolster() + "_" + pkgName);
                }
            }
            this.mStartRecordRealTime = curRealTime;
            this.mStartRecordSysTime = curSysTime;
            if (!this.mLastScreenOn) {
                this.mStartRecordRealTime = -1L;
                this.mStartRecordSysTime = "-1";
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateAppUseInfo error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRecord(String record) {
        this.mRecordMap.put(String.valueOf(this.mRecordMap.size()), record);
        updateRecordToDatabase();
    }

    private void updateRecordToDatabase() {
        try {
            JSONObject obj = new JSONObject(this.mRecordMap);
            String jsonStr = obj.toString();
            if (jsonStr != null && !"".equals(jsonStr)) {
                Settings.System.putString(this.mContext.getContentResolver(), "fold_form_sdc", jsonStr);
                if (jsonStr.length() > 16384) {
                    putFormVcode();
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateRecordToDatabase exception: " + e);
        }
    }

    private void initRecordMap() {
        try {
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), "fold_form_sdc");
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mRecordMap.putAll(CommonInfo.jsonStringToMap(jsonStr));
            }
        } catch (Exception e) {
            SElog.e(TAG, "initRecordMap exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putFormVcode() {
        if (this.mRecordMap.size() == 0) {
            return;
        }
        try {
            String result = "[";
            int index = 1;
            for (Map.Entry<String, String> entry : this.mRecordMap.entrySet()) {
                int index2 = index + 1;
                if (index == 1) {
                    result = result + "{" + entry.getValue() + "}";
                } else {
                    result = result + ",{" + entry.getValue() + "}";
                }
                index = index2;
            }
            String result2 = result + "]";
            this.mRecordMap.clear();
            Settings.System.putString(this.mContext.getContentResolver(), "fold_form_sdc", "");
            if (result2.length() > 2) {
                HashMap<String, String> params = new HashMap<>();
                params.put("info", result2);
                this.mVCD.singleEvent(SDCManager.EventFoldForm, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "putFormVcode error " + e);
        }
    }
}
