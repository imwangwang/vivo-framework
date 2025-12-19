package com.vivo.sensor.SDC.sar;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SarStatus {
    private static final int LIMITSIZE = 9216;
    private static final int MSG_INIT_SAR_STATUS_VALUE = 1;
    private static final int MSG_PUT_SARB_INVALID = 8;
    private static final int MSG_PUT_SAR_VCODE = 7;
    private static final int MSG_RESET_SAR_STATUS_VALUE = 6;
    private static final int MSG_SARA_STATUS_UPDATE = 2;
    private static final int MSG_SARB_STATUS_UPDATE = 3;
    private static final int MSG_UPDATE_SAR_CALI_COUNT = 4;
    private static final int MSG_UPDATE_SAR_INVALID_PROPERTY = 5;
    private static final String SARAOFFSETLIST = "sar_a_offset_list";
    private static final String SARASTATUSLIST = "sar_a_status_list";
    private static final String SARBOFFSETLIST = "sar_b_offset_list";
    private static final String SARBSTATUSLIST = "sar_b_status_list";
    private static final String TAG = "SarStatus";
    private Context mContext;
    private SDCManager mVCD;
    private SensorManager mSensorManager = null;
    private Sensor mSarASensor = null;
    private Sensor mSarBSensor = null;
    private int mLastSarAState = -2;
    private int mLastSarBState = -2;
    private long mLastSarAStatusChangeTime = -1;
    private long mLastSarBStatusChangeTime = -1;
    private long mLastSarAScreenOnTime = -1;
    private long mLastSarBScreenOnTime = -1;
    private int mLastSarAStatusChangeDateTime = -1;
    private int mLastSarBStatusChangeDateTime = -1;
    private int mSarAInvalidCount = 0;
    private int mSarBInvalidCount = 0;
    private int mLastSarAOnTime = 0;
    private int mLastSarBOnTime = 0;
    private boolean mScreenState = false;
    private HashMap<String, String> mSarAOffestMap = new HashMap<>();
    private HashMap<String, String> mSarBOffestMap = new HashMap<>();
    private HashMap<String, String> mSarAStatusMap = new HashMap<>();
    private HashMap<String, String> mSarBStatusMap = new HashMap<>();
    private SensorEventListener mSarASensorListener = new SensorEventListener() { // from class: com.vivo.sensor.SDC.sar.SarStatus.1
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            int sarAState = (int) event.values[0];
            if (SarStatus.this.mLastSarAState != sarAState) {
                long current = SystemClock.elapsedRealtime() / 1000;
                if (SarStatus.this.mLastSarAState != -2) {
                    int total = (int) (current - SarStatus.this.mLastSarAStatusChangeTime);
                    if (SarStatus.this.mScreenState) {
                        SarStatus.this.mLastSarAOnTime += (int) (current - SarStatus.this.mLastSarAScreenOnTime);
                    }
                    if (sarAState == -1) {
                        SarStatus.this.mSarAInvalidCount++;
                    }
                    Message msg = SarStatus.this.mHandler.obtainMessage(2);
                    SarStatusData data = SarStatus.this.new SarStatusData(SarStatus.this.mLastSarAState, total, SarStatus.this.mScreenState, SarStatus.this.mLastSarAOnTime, SarStatus.this.mLastSarAStatusChangeDateTime);
                    msg.obj = data;
                    SarStatus.this.mHandler.sendMessage(msg);
                }
                SarStatus.this.mLastSarAStatusChangeTime = current;
                SarStatus.this.mLastSarAStatusChangeDateTime = (int) (System.currentTimeMillis() / 1000);
                SarStatus.this.mLastSarAState = sarAState;
                SarStatus.this.mLastSarAOnTime = 0;
                if (SarStatus.this.mScreenState) {
                    SarStatus.this.mLastSarAScreenOnTime = current;
                }
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private SensorEventListener mSarBSensorListener = new SensorEventListener() { // from class: com.vivo.sensor.SDC.sar.SarStatus.2
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            int sarBState = (int) event.values[0];
            if (SarStatus.this.mLastSarBState != sarBState) {
                long current = SystemClock.elapsedRealtime() / 1000;
                if (SarStatus.this.mLastSarBState != -2) {
                    int total = (int) (current - SarStatus.this.mLastSarBStatusChangeTime);
                    if (SarStatus.this.mScreenState) {
                        SarStatus.this.mLastSarBOnTime += (int) (current - SarStatus.this.mLastSarBScreenOnTime);
                    }
                    if (sarBState == -1) {
                        SarStatus.this.mSarBInvalidCount++;
                    }
                    Message msg = SarStatus.this.mHandler.obtainMessage(3);
                    SarStatusData data = SarStatus.this.new SarStatusData(SarStatus.this.mLastSarBState, total, SarStatus.this.mScreenState, SarStatus.this.mLastSarBOnTime, SarStatus.this.mLastSarBStatusChangeDateTime);
                    msg.obj = data;
                    SarStatus.this.mHandler.sendMessage(msg);
                }
                SarStatus.this.mLastSarBStatusChangeTime = current;
                SarStatus.this.mLastSarBStatusChangeDateTime = (int) (System.currentTimeMillis() / 1000);
                SarStatus.this.mLastSarBState = sarBState;
                SarStatus.this.mLastSarBOnTime = 0;
                if (SarStatus.this.mScreenState) {
                    SarStatus.this.mLastSarBScreenOnTime = current;
                }
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private SarStatusHandler mHandler = new SarStatusHandler(SDCImpl.getThread().getLooper());

    public SarStatus(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mContext = context;
        registerSarSensor();
        this.mHandler.sendEmptyMessage(1);
    }

    private void registerSarSensor() {
        this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
        this.mSarASensor = this.mSensorManager.getDefaultSensor(66559, true);
        this.mSarBSensor = this.mSensorManager.getDefaultSensor(66560, true);
        if (this.mSarASensor != null) {
            SElog.d(TAG, "register SarASensor");
            this.mSensorManager.registerListener(this.mSarASensorListener, this.mSarASensor, 3);
        }
        if (this.mSarBSensor != null) {
            SElog.d(TAG, "register SarBSensor");
            this.mSensorManager.registerListener(this.mSarBSensorListener, this.mSarBSensor, 3);
        }
    }

    public void notifySarCaliOffset(int sartype, int caliType, int offset0, int offset1, int offset2) {
        Message msg = this.mHandler.obtainMessage(4);
        msg.arg1 = sartype;
        String mapValue = "" + (System.currentTimeMillis() / 1000) + "-" + caliType + "-" + offset0 + "-" + offset1 + "-" + offset2;
        msg.obj = mapValue;
        this.mHandler.sendMessage(msg);
    }

    public void notifyRegisterSarFailed(int sartype) {
        if (sartype == 1) {
            this.mSarAInvalidCount++;
        } else if (sartype == 2) {
            this.mSarBInvalidCount++;
        }
        this.mHandler.sendEmptyMessageDelayed(5, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    public void notifySdcReset() {
        this.mHandler.sendEmptyMessage(6);
    }

    public void notifyScreenState(boolean screenOn) {
        if (this.mScreenState != screenOn) {
            long current = SystemClock.elapsedRealtime() / 1000;
            if (screenOn) {
                this.mLastSarAScreenOnTime = current;
                this.mLastSarBScreenOnTime = current;
            } else {
                this.mLastSarAOnTime += (int) (current - this.mLastSarAScreenOnTime);
                this.mLastSarBOnTime += (int) (current - this.mLastSarBScreenOnTime);
            }
            this.mScreenState = screenOn;
        }
    }

    public void notifySarVcode() {
        this.mHandler.sendEmptyMessage(7);
    }

    private class SarStatusHandler extends Handler {
        public SarStatusHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    SarStatus.this.initSarStatusValue();
                    break;
                case 2:
                    SarStatus.this.handleSarAStatusChanged((SarStatusData) msg.obj);
                    break;
                case 3:
                    SarStatus.this.handleSarBStatusChanged((SarStatusData) msg.obj);
                    break;
                case 4:
                    SarStatus.this.updateSarCaliOffset(msg);
                    break;
                case 5:
                    SarStatus.this.updateSarInvalidProperty();
                    break;
                case 6:
                    SarStatus.this.resetSarStatusValue();
                    break;
                case 7:
                    SarStatus.this.putSarVcode();
                    break;
                case 8:
                    SarStatus.this.putSarBInvalidVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initSarStatusValue() {
        try {
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), SARAOFFSETLIST);
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mSarAOffestMap.putAll(jsonStringToMap(jsonStr));
            }
            String jsonStr2 = Settings.System.getString(this.mContext.getContentResolver(), SARBOFFSETLIST);
            if (jsonStr2 != null && !"".equals(jsonStr2)) {
                this.mSarBOffestMap.putAll(jsonStringToMap(jsonStr2));
            }
            String jsonStr3 = Settings.System.getString(this.mContext.getContentResolver(), SARASTATUSLIST);
            if (jsonStr3 != null && !"".equals(jsonStr3)) {
                this.mSarAStatusMap.putAll(jsonStringToMap(jsonStr3));
            }
            String jsonStr4 = Settings.System.getString(this.mContext.getContentResolver(), SARBSTATUSLIST);
            if (jsonStr4 != null && !"".equals(jsonStr4)) {
                this.mSarBStatusMap.putAll(jsonStringToMap(jsonStr4));
            }
            String value = SystemProperties.get("persist.vivo.sdc.sar.invalid", "unknown");
            if (!value.equals("unknown")) {
                String[] invalid = value.split("_");
                if (invalid.length >= 2) {
                    this.mSarAInvalidCount = Integer.parseInt(invalid[0]);
                    this.mSarBInvalidCount = Integer.parseInt(invalid[1]);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, " init sar status error " + e);
        }
    }

    private HashMap<String, String> jsonStringToMap(String jsonStr) throws JSONException {
        HashMap<String, String> map = new HashMap<>();
        try {
            JSONObject jObject = new JSONObject(jsonStr);
            Iterator<?> keys = jObject.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                String value = jObject.getString(key);
                map.put(key, value);
            }
        } catch (Exception e) {
            SElog.e(TAG, "error to jsonStringToMap " + e);
        }
        return map;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSarAStatusChanged(SarStatusData data) {
        try {
            String mapValue = "" + data.tiggerTime + "-" + data.status + "-" + data.totalTime + "-" + data.onTime + "-" + (data.screenState ? 1 : 0);
            int key = this.mSarAStatusMap.size() + 1;
            this.mSarAStatusMap.put(String.valueOf(key), mapValue);
            JSONObject obj = new JSONObject(this.mSarAStatusMap);
            String jsonStr = obj.toString();
            Settings.System.putString(this.mContext.getContentResolver(), SARASTATUSLIST, jsonStr);
            if (jsonStr.length() - (key * 6) > LIMITSIZE) {
                putSarADistanceVcode();
            }
            updateSarInvalidProperty();
        } catch (Exception e) {
            SElog.e(TAG, "update sar a status value fail " + e);
        }
    }

    private void putSarADistanceVcode() {
        try {
            HashMap<String, String> params = new HashMap<>();
            String value = putMapVcode(this.mSarAStatusMap, "distance", SARASTATUSLIST);
            if (value != null) {
                params.put("distance", "sarA_" + value);
                this.mVCD.singleEvent(SDCManager.EventSarDistance, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "put sar a distance vcode exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSarBStatusChanged(SarStatusData data) {
        try {
            String mapValue = "" + data.tiggerTime + "-" + data.status + "-" + data.totalTime + "-" + data.onTime + "-" + (data.screenState ? 1 : 0);
            int key = this.mSarBStatusMap.size() + 1;
            this.mSarBStatusMap.put(String.valueOf(key), mapValue);
            JSONObject obj = new JSONObject(this.mSarBStatusMap);
            String jsonStr = obj.toString();
            Settings.System.putString(this.mContext.getContentResolver(), SARBSTATUSLIST, jsonStr);
            if (jsonStr.length() - (key * 6) > LIMITSIZE) {
                putSarBDistanceVcode();
            }
            updateSarInvalidProperty();
        } catch (Exception e) {
            SElog.e(TAG, "update sar b status value fail " + e);
        }
    }

    private void putSarBDistanceVcode() {
        try {
            HashMap<String, String> params = new HashMap<>();
            String value = putMapVcode(this.mSarBStatusMap, "distance", SARBSTATUSLIST);
            if (value != null) {
                params.put("distance", "sarB_" + value);
                this.mVCD.singleEvent(SDCManager.EventSarDistance, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "put sar b distance vcode exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetSarStatusValue() {
        this.mSarAOffestMap.clear();
        this.mSarBOffestMap.clear();
        Settings.System.putString(this.mContext.getContentResolver(), SARAOFFSETLIST, "");
        Settings.System.putString(this.mContext.getContentResolver(), SARBOFFSETLIST, "");
        this.mSarAStatusMap.clear();
        this.mSarBStatusMap.clear();
        Settings.System.putString(this.mContext.getContentResolver(), SARASTATUSLIST, "");
        Settings.System.putString(this.mContext.getContentResolver(), SARBSTATUSLIST, "");
        this.mSarAInvalidCount = 0;
        this.mSarBInvalidCount = 0;
        updateSarInvalidProperty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSarCaliOffset(Message msg) {
        try {
            int sartype = msg.arg1;
            String mapValue = (String) msg.obj;
            if (sartype == 1) {
                int key = this.mSarAOffestMap.size() + 1;
                this.mSarAOffestMap.put(String.valueOf(key), mapValue);
                JSONObject obj = new JSONObject(this.mSarAOffestMap);
                String jsonStr = obj.toString();
                Settings.System.putString(this.mContext.getContentResolver(), SARAOFFSETLIST, jsonStr);
                if (jsonStr.length() - (key * 6) > LIMITSIZE) {
                    putSarACalibrationVcode();
                }
            } else if (sartype == 2) {
                int key2 = this.mSarBOffestMap.size() + 1;
                this.mSarBOffestMap.put(String.valueOf(key2), mapValue);
                JSONObject obj2 = new JSONObject(this.mSarBOffestMap);
                String jsonStr2 = obj2.toString();
                Settings.System.putString(this.mContext.getContentResolver(), SARBOFFSETLIST, jsonStr2);
                if (jsonStr2.length() - (key2 * 6) > LIMITSIZE) {
                    putSarBCalibrationVcode();
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "update sar cali offset value fail " + e);
        }
    }

    private void putSarACalibrationVcode() {
        try {
            HashMap<String, String> params = new HashMap<>();
            String value = putMapVcode(this.mSarAOffestMap, "calibration", SARAOFFSETLIST);
            if (value != null) {
                params.put("calibration", "sarA_" + value);
                this.mVCD.singleEvent(SDCManager.EventSarCalibration, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "put sar a calibration vcode exception: " + e);
        }
    }

    private void putSarBCalibrationVcode() {
        try {
            HashMap<String, String> params = new HashMap<>();
            String value = putMapVcode(this.mSarBOffestMap, "calibration", SARBOFFSETLIST);
            if (value != null) {
                params.put("calibration", "sarB_" + value);
                this.mVCD.singleEvent(SDCManager.EventSarCalibration, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "put sar b calibration vcode exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putSarVcode() {
        putCalibrationVcode();
        putDistanceVcode();
        putSarAInvalidVcode();
    }

    private void putCalibrationVcode() {
        try {
            HashMap<String, String> params = new HashMap<>();
            String sarA = putMapVcode(this.mSarAOffestMap, "calibration", SARAOFFSETLIST);
            String sarB = putMapVcode(this.mSarBOffestMap, "calibration", SARBOFFSETLIST);
            String value = sarA != null ? "sarA_" + sarA : "";
            if (sarB != null) {
                value = value + "sarB_" + sarB;
            }
            String value2 = value;
            if (value2.length() > 0) {
                params.put("calibration", value2);
                this.mVCD.singleEvent(SDCManager.EventSarCalibration, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "put sar calibration vcode exception: " + e);
        }
    }

    private void putDistanceVcode() {
        try {
            HashMap<String, String> params = new HashMap<>();
            String sarA = putMapVcode(this.mSarAStatusMap, "distance", SARASTATUSLIST);
            String sarB = putMapVcode(this.mSarBStatusMap, "distance", SARBSTATUSLIST);
            String value = sarA != null ? "sarA_" + sarA : "";
            if (sarB != null) {
                value = value + "sarB_" + sarB;
            }
            String value2 = value;
            if (value2.length() > 0) {
                params.put("distance", value2);
                this.mVCD.singleEvent(SDCManager.EventSarDistance, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "put sar distance vcode exception: " + e);
        }
    }

    private String putMapVcode(HashMap<String, String> map, String vcodeKey, String dataBaseKey) {
        if (map.size() == 0) {
            return null;
        }
        try {
            String result = "[";
            int index = 1;
            for (Map.Entry<String, String> entry : map.entrySet()) {
                result = result + "{" + entry.getValue() + "}";
                int index2 = index + 1;
                if (index < map.size()) {
                    result = result + ",";
                }
                index = index2;
            }
            String result2 = result + "]";
            map.clear();
            Settings.System.putString(this.mContext.getContentResolver(), dataBaseKey, "");
            return result2;
        } catch (Exception e) {
            SElog.e(TAG, "putMapVcode error" + e);
            return null;
        }
    }

    private void putSarAInvalidVcode() {
        if (this.mSarAInvalidCount == 0) {
            return;
        }
        try {
            HashMap<String, String> params = new HashMap<>();
            params.put("sensor", "1");
            params.put("type", "1");
            params.put("count", String.valueOf(this.mSarAInvalidCount));
            this.mVCD.singleEvent(SDCManager.EventSarInvalid, System.currentTimeMillis(), 0L, params);
            this.mSarAInvalidCount = 0;
            updateSarInvalidProperty();
            this.mHandler.sendEmptyMessageDelayed(8, 185000L);
        } catch (Exception e) {
            SElog.e(TAG, "put sar a invalid vcode exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putSarBInvalidVcode() {
        if (this.mSarBInvalidCount == 0) {
            return;
        }
        try {
            HashMap<String, String> params = new HashMap<>();
            params.put("sensor", "2");
            params.put("type", "1");
            params.put("count", String.valueOf(this.mSarBInvalidCount));
            this.mVCD.singleEvent(SDCManager.EventSarInvalid, System.currentTimeMillis(), 0L, params);
            this.mSarBInvalidCount = 0;
            updateSarInvalidProperty();
        } catch (Exception e) {
            SElog.e(TAG, "put sar b invalid vcode exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSarInvalidProperty() {
        try {
            String value = "" + this.mSarAInvalidCount + "_" + this.mSarBInvalidCount;
            SystemProperties.set("persist.vivo.sdc.sar.invalid", value);
        } catch (Exception e) {
            SElog.e(TAG, "update sar invalid property exception: " + e);
        }
    }

    class SarStatusData {
        private int onTime;
        private boolean screenState;
        private int status;
        private int tiggerTime;
        private int totalTime;

        public SarStatusData(int status, int totalTime, boolean screenState, int onTime, int tiggerTime) {
            this.status = status;
            this.totalTime = totalTime;
            this.screenState = screenState;
            this.onTime = onTime;
            this.tiggerTime = tiggerTime;
        }
    }
}
