package com.vivo.sensor.SDC.snslogger.gyro.calibration;

import android.content.Context;
import android.hardware.SensorEvent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class GyroNormalCali {
    private static final float EPSILON = 1.0E-5f;
    private static final int LIMITSIZE = 16384;
    private static final int MSG_INIT_PARAMS = 1;
    private static final int MSG_PUT_CALI_VCODE = 2;
    private static final String TAG = "NormalGyroCali";
    private static GyroNormalCali sInstance = null;
    private Context mContext;
    private SDCManager mVCD;
    private boolean mNeedRecordData = false;
    private HashMap<String, String> mRecordMap = new HashMap<>();
    private HashMap<String, String> mGyroCali = new HashMap<>();
    private GyroCaliHandler mHandler = new GyroCaliHandler(SDCImpl.getThread().getLooper());

    public static GyroNormalCali getInstance(Context context) {
        if (sInstance == null) {
            synchronized (GyroNormalCali.class) {
                if (sInstance == null) {
                    sInstance = new GyroNormalCali(context);
                }
            }
        }
        return sInstance;
    }

    private GyroNormalCali(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
    }

    public void notifyBootCompleted() {
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyRecordGyroCaliData(boolean record) {
        this.mNeedRecordData = record;
    }

    public void handleGyroCaliData(SensorEvent event) {
        int type;
        if (!this.mNeedRecordData || (type = (int) event.values[1]) < 37 || type > 41) {
            return;
        }
        String value = "0_0_0_0_0_0_0_0_0_0_0_0_0";
        try {
            String[] gyroArray = new String[13];
            for (int index = 0; index < 13; index++) {
                if (Math.abs(event.values[index + 2] + 1.0f) < EPSILON || Math.abs(event.values[index + 2]) < EPSILON || Math.abs(event.values[index + 2] - ((int) event.values[index + 2])) < EPSILON) {
                    gyroArray[index] = String.valueOf((int) event.values[index + 2]);
                } else {
                    DecimalFormat df = new DecimalFormat("##0.00000");
                    gyroArray[index] = df.format(event.values[index + 2]);
                }
            }
            value = CommonInfo.stringArrayToStr(gyroArray);
        } catch (Exception e) {
            SElog.e(TAG, "handleGyroCaliData error" + e);
        }
        restoreGyroCali(type, value);
    }

    public void putRecordVcode() {
        this.mHandler.removeMessages(2);
        this.mHandler.sendEmptyMessage(2);
    }

    private class GyroCaliHandler extends Handler {
        public GyroCaliHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    GyroNormalCali.this.initRecordMap();
                    break;
                case 2:
                    GyroNormalCali.this.putGyroCaliVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initRecordMap() {
        try {
            this.mGyroCali.clear();
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), "normal_gyro_cali_sdc");
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mRecordMap.putAll(CommonInfo.jsonStringToMap(jsonStr));
            }
        } catch (Exception e) {
            SElog.e(TAG, "initRecordMap exception: " + e);
        }
    }

    private void restoreGyroCali(int type, String value) {
        if (type == 37) {
            this.mGyroCali.put("drift", value);
        } else if (type == 38) {
            this.mGyroCali.put("newwatn1", value);
        } else if (type == 39) {
            this.mGyroCali.put("newwatn2", value);
        } else if (type == 40) {
            this.mGyroCali.put("oldwatn1", value);
        } else if (type == 41) {
            this.mGyroCali.put("oldwatn2", value);
        }
        if (this.mGyroCali.size() == 5) {
            String record = "" + CommonInfo.getCurrentSystemTime(System.currentTimeMillis());
            String record2 = record + "*" + this.mGyroCali.get("drift") + "*" + this.mGyroCali.get("newwatn1") + "_" + this.mGyroCali.get("newwatn2") + "*" + this.mGyroCali.get("oldwatn1") + "_" + this.mGyroCali.get("oldwatn2");
            this.mGyroCali.clear();
            this.mNeedRecordData = false;
            this.mRecordMap.put(String.valueOf(this.mRecordMap.size()), record2);
            updateRecordToDatabase();
        }
    }

    private void updateRecordToDatabase() {
        try {
            JSONObject obj = new JSONObject(this.mRecordMap);
            String jsonStr = obj.toString();
            if (jsonStr != null && !"".equals(jsonStr)) {
                Settings.System.putString(this.mContext.getContentResolver(), "normal_gyro_cali_sdc", jsonStr);
                if (jsonStr.length() > 16384) {
                    putGyroCaliVcode();
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateRecordToDatabase exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putGyroCaliVcode() {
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
            this.mGyroCali.clear();
            this.mNeedRecordData = false;
            Settings.System.putString(this.mContext.getContentResolver(), "normal_gyro_cali_sdc", "");
            if (result2.length() > 2) {
                HashMap<String, String> params = new HashMap<>();
                params.put("info", result2);
                this.mVCD.singleEvent(SDCManager.EventNormalGyroCali, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "putGyroCaliVcode error " + e);
        }
    }
}
