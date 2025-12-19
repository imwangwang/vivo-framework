package com.vivo.sensor.SDC.snslogger.gyro.calibration;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.AppList;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class GameCameraMap {
    private static final float EPSILON = 1.0E-5f;
    private static final int GYRO_CALI_DELAY = 1080;
    private static final int LIMITSIZE = 16384;
    private static final int MSG_ENTER_TIGGER = 1;
    private static final int MSG_EXIT_TIGGER = 2;
    private static final int MSG_GET_GYRO_CALI_DATA = 4;
    private static final int MSG_INIT_PARAMS = 5;
    private static final int MSG_PUT_CALI_VCODE = 6;
    private static final int MSG_UNREGISTER_LOGGER = 3;
    private static final String TAG = "GameCameraMap";
    private static GameCameraMap sInstance = null;
    private Context mContext;
    private Sensor mLoggerSensor;
    private GyroCaliListener mSensorListener;
    private SensorManager mSensorManager;
    private SDCManager mVCD;
    private String mLastPkg = "unknown";
    private String mLastGamePkg = "unknown";
    private int mLastGameMode = -1;
    private boolean mLoggerRegistered = false;
    private ConcurrentHashMap<String, ArrayList<String>> mGyroCaliList = new ConcurrentHashMap<>();
    private HashMap<String, String> mGyroCali = new HashMap<>();
    private HashMap<String, String> mRecordMap = new HashMap<>();
    private GyroCaliHandler mHandler = new GyroCaliHandler(SDCImpl.getThread().getLooper());

    public static GameCameraMap getInstance(Context context) {
        if (sInstance == null) {
            synchronized (GameCameraMap.class) {
                if (sInstance == null) {
                    sInstance = new GameCameraMap(context);
                }
            }
        }
        return sInstance;
    }

    private GameCameraMap(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
        this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
        this.mHandler.sendEmptyMessage(5);
    }

    public void onForegroundActivitiesChanged(String pkg) {
        if (!this.mLastPkg.equals(pkg)) {
            long time = System.currentTimeMillis() / 1000;
            if (needGyroCali(pkg) && !needGyroCali(this.mLastPkg)) {
                Message msg = this.mHandler.obtainMessage(1);
                msg.arg1 = (int) time;
                msg.obj = pkg;
                this.mHandler.sendMessage(msg);
            } else if (!needGyroCali(pkg) && needGyroCali(this.mLastPkg)) {
                Message msg2 = this.mHandler.obtainMessage(2);
                msg2.arg1 = (int) time;
                msg2.obj = this.mLastPkg;
                this.mHandler.sendMessage(msg2);
            }
            this.mLastPkg = pkg;
        }
    }

    private boolean needGyroCali(String pkg) {
        if (AppList.appListContainsPkg(pkg, 3) || AppList.appListContainsPkg(pkg, 4)) {
            return true;
        }
        return false;
    }

    public void notifyGameModeChanged(int mode) {
        if (this.mLastGameMode != mode) {
            long time = System.currentTimeMillis() / 1000;
            if (mode == 1) {
                this.mLastGamePkg = this.mLastPkg;
                Message msg = this.mHandler.obtainMessage(1);
                msg.arg1 = (int) time;
                msg.obj = this.mLastPkg;
                this.mHandler.sendMessage(msg);
            } else if (mode == 0) {
                Message msg2 = this.mHandler.obtainMessage(2);
                msg2.arg1 = (int) time;
                msg2.obj = this.mLastGamePkg;
                this.mHandler.sendMessage(msg2);
            }
            this.mLastGameMode = mode;
        }
    }

    public void putRecordVcode() {
        this.mHandler.sendEmptyMessage(6);
    }

    private class GyroCaliHandler extends Handler {
        public GyroCaliHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    GameCameraMap.this.handleGyroCaliEnter(msg.arg1, (String) msg.obj);
                    break;
                case 2:
                    GameCameraMap.this.handleGyroCaliExit(msg.arg1, (String) msg.obj);
                    break;
                case 3:
                    GameCameraMap.this.unregisterVivoLogger();
                    break;
                case 4:
                    GameCameraMap.this.getGyroCaliData((String) msg.obj);
                    break;
                case 5:
                    GameCameraMap.this.initRecordMap();
                    break;
                case 6:
                    GameCameraMap.this.putGyroCaliVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGyroCaliEnter(int enterTime, String pkg) {
        String key = pkg + "_" + CommonInfo.getCurrentSystemTime(enterTime * 1000) + "_0";
        ArrayList<String> value = new ArrayList<>();
        this.mGyroCaliList.put(key, value);
        Message msg = this.mHandler.obtainMessage(4);
        msg.obj = pkg;
        this.mHandler.sendMessageDelayed(msg, 60000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGyroCaliExit(int exitTime, String pkg) {
        unregisterVivoLogger();
        this.mHandler.removeEqualMessages(4, pkg);
        try {
            for (Map.Entry<String, ArrayList<String>> entry : this.mGyroCaliList.entrySet()) {
                if (entry.getKey().contains(pkg)) {
                    String[] keys = entry.getKey().split("_");
                    if (keys[2].equals("0")) {
                        ArrayList<String> value = entry.getValue();
                        this.mGyroCaliList.remove(CommonInfo.stringArrayToStr(keys));
                        if (value.size() > 0) {
                            keys[2] = CommonInfo.getCurrentSystemTime(exitTime * 1000);
                            String record = CommonInfo.stringArrayToStr(keys) + CommonInfo.arrayListToString(entry.getValue());
                            this.mRecordMap.put(String.valueOf(this.mRecordMap.size()), record);
                            updateRecordToDatabase();
                        }
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleGyroCaliExit error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getGyroCaliData(String pkg) {
        registerVivoLogger();
        Message msg = this.mHandler.obtainMessage(4);
        msg.obj = pkg;
        this.mHandler.sendMessageDelayed(msg, 600000L);
    }

    private void registerVivoLogger() {
        if (!this.mLoggerRegistered && this.mSensorManager != null) {
            this.mLoggerRegistered = true;
            if (this.mLoggerSensor == null) {
                this.mLoggerSensor = this.mSensorManager.getDefaultSensor(66566);
            }
            if (this.mSensorListener == null) {
                this.mSensorListener = new GyroCaliListener();
            }
            if (this.mSensorListener != null) {
                this.mSensorManager.registerListener(this.mSensorListener, this.mLoggerSensor, GYRO_CALI_DELAY, this.mHandler);
            }
            this.mHandler.sendEmptyMessageDelayed(3, 60000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterVivoLogger() {
        this.mGyroCali.clear();
        if (this.mLoggerRegistered && this.mSensorManager != null && this.mSensorListener != null) {
            this.mLoggerRegistered = false;
            this.mSensorManager.unregisterListener(this.mSensorListener);
        }
    }

    private class GyroCaliListener implements SensorEventListener {
        final int gyroCali;

        private GyroCaliListener() {
            this.gyroCali = 10;
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch ((int) event.values[0]) {
                case 10:
                    GameCameraMap.this.handleGyroCaliData(event);
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGyroCaliData(SensorEvent event) {
        int type = (int) event.values[1];
        if (type < 37 || type > 41) {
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
            unregisterVivoLogger();
            addGyroCaliValue(record2);
        }
    }

    private void addGyroCaliValue(String record) {
        try {
            for (Map.Entry<String, ArrayList<String>> entry : this.mGyroCaliList.entrySet()) {
                String[] keys = entry.getKey().split("_");
                ArrayList<String> value = entry.getValue();
                if (keys[2].equals("0")) {
                    value.add(record);
                    this.mGyroCaliList.put(entry.getKey(), value);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "addGyroCaliValue exception " + e);
        }
    }

    private void updateRecordToDatabase() {
        try {
            JSONObject obj = new JSONObject(this.mRecordMap);
            String jsonStr = obj.toString();
            if (jsonStr != null && !"".equals(jsonStr)) {
                Settings.System.putString(this.mContext.getContentResolver(), "game_gyro_cali_sdc", jsonStr);
                if (jsonStr.length() > 16384) {
                    putGyroCaliVcode();
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateRecordToDatabase exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initRecordMap() {
        try {
            this.mGyroCali.clear();
            this.mGyroCaliList.clear();
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), "game_gyro_cali_sdc");
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mRecordMap.putAll(CommonInfo.jsonStringToMap(jsonStr));
            }
        } catch (Exception e) {
            SElog.e(TAG, "initRecordMap exception: " + e);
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
            Settings.System.putString(this.mContext.getContentResolver(), "game_gyro_cali_sdc", "");
            if (result2.length() > 2) {
                HashMap<String, String> params = new HashMap<>();
                params.put("info", result2);
                this.mVCD.singleEvent(SDCManager.EventGameGyroCali, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "putGyroCaliVcode error " + e);
        }
    }
}
