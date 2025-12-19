package com.vivo.sensor.brightness.curve;

import android.app.ActivityManager;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.info.apptype.AppTypeCallback;
import com.vivo.sensor.brightness.info.apptype.AppTypeInfo;
import com.vivo.sensor.brightness.info.apptype.AppTypeManager;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class LearnedDarkBrightness {
    private static final int DARK_LUX = 2;
    private static final int MSG_INITIALIZE_BRIGHTNESS_RECORD = 1;
    private static final int MSG_UPDATE_APPTYPE = 4;
    private static final int MSG_UPDATE_BRIGHTNESS = 3;
    private static final int MSG_UPDATE_LUX = 2;
    private static final long ONE_MINUTE = 60000;
    private static final long ONE_NIGHT = 36000000;
    private static final int RECORD_COUNT_MAX = 3;
    private static final long RECORD_TIME = 604800000;
    private static final String TAG = "LearnedDarkBrightness";
    private static final String brightnessRecordPath = "/system/etc/SensorConfig/BrightnessRecord.json";
    private SimpleDateFormat hourDateFormat;
    private AppTypeManager mAppTypeManager;
    private Context mContext;
    private BrightnessRecordHandler mHandler;
    private Looper mLooper;
    private SimpleDateFormat timeDateFormat;
    private static final Uri BRIGHTNESS_FLOAT_URI = Settings.System.getUriFor("screen_brightness_float");
    private static final int[] appTypeBalckList = {13, 121, 128, AppTypeInfo.TYPE_SUB_SHORTVIDEO};
    private static LearnedDarkBrightness mInstance = null;
    private boolean isScreenOn = true;
    private boolean mIsRecordApp = true;
    private long mLastTimeMillis = 0;
    private int mCurrentBrightnessLevel = -1;
    private int mLastBrightnessLevel = -1;
    private int mCurrentLux = -1;
    private int mLastLux = -1;
    private int mRecordCount = 0;
    private HashMap<String, String> mBrightnessMap = new HashMap<>();
    private AppTypeCallback mCallback = new AppTypeCallback() { // from class: com.vivo.sensor.brightness.curve.LearnedDarkBrightness.1
        @Override // com.vivo.sensor.brightness.info.apptype.AppTypeCallback
        public void notifyAppType(AppTypeInfo info) {
            int i = info.type;
            boolean isRecordApp = LearnedDarkBrightness.this.mIsRecordApp;
            LearnedDarkBrightness.this.mIsRecordApp = LearnedDarkBrightness.this.isrecordApp(info);
            if (LearnedDarkBrightness.this.mIsRecordApp ^ isRecordApp) {
                LearnedDarkBrightness.this.mHandler.sendEmptyMessage(4);
            }
        }
    };

    public static synchronized LearnedDarkBrightness getInstance() {
        if (mInstance == null) {
            mInstance = new LearnedDarkBrightness();
        }
        return mInstance;
    }

    private LearnedDarkBrightness() {
        this.mContext = null;
        this.mLooper = null;
        this.mAppTypeManager = null;
        this.mContext = AutomaticBrightnessController.getContext();
        if (InfoManager.getThread() != null) {
            this.mLooper = InfoManager.getThread().getLooper();
        }
        this.mHandler = new BrightnessRecordHandler(this.mLooper);
        this.mHandler.sendEmptyMessageDelayed(1, 0L);
        this.timeDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        this.hourDateFormat = new SimpleDateFormat("HH");
        this.mAppTypeManager = AppTypeManager.getInstance(this.mContext, this.mLooper);
        this.mAppTypeManager.registerCallBack(this.mCallback);
    }

    public void notifyLux(int lux) {
        if (this.mCurrentLux == lux) {
            return;
        }
        this.mLastLux = this.mCurrentLux;
        this.mCurrentLux = lux;
        if (this.isScreenOn && (isDarkLux(this.mCurrentLux) ^ isDarkLux(this.mLastLux))) {
            SElog.d(TAG, "notifyLux last = " + this.mLastLux + ", current = " + this.mCurrentLux);
            this.mHandler.sendEmptyMessage(2);
        }
    }

    public void notifySscreenOn() {
        SElog.d(TAG, "notifySscreenOn");
        this.isScreenOn = true;
        this.mHandler.sendEmptyMessage(2);
    }

    public void notifySscreenOff() {
        SElog.d(TAG, "notifySscreenOff");
        this.mLastLux = this.mCurrentLux;
        this.mCurrentLux = -1;
        this.isScreenOn = false;
        this.mHandler.sendEmptyMessage(2);
    }

    public void notifyBrightness(float brightnessFloat) {
        int brightnessLevel = getBrightnessLevel(brightnessFloat);
        if (this.mCurrentBrightnessLevel == brightnessLevel || brightnessLevel < 0) {
            return;
        }
        this.mLastBrightnessLevel = this.mCurrentBrightnessLevel;
        this.mCurrentBrightnessLevel = brightnessLevel;
        if (!this.isScreenOn) {
            return;
        }
        long ts = System.currentTimeMillis();
        if (ts - this.mLastTimeMillis < 10000) {
            this.mLastTimeMillis = ts;
        } else {
            SElog.d(TAG, "notifyBrightness lastbrightness = " + this.mLastBrightnessLevel + ", current Brightness = " + this.mCurrentBrightnessLevel);
            this.mHandler.sendEmptyMessage(3);
        }
    }

    public int getLearnedDarkBrightness() {
        long currentTimeMillis = System.currentTimeMillis();
        return checkBrightnessRecordTimeOut(currentTimeMillis);
    }

    private class BrightnessRecordHandler extends Handler {
        public BrightnessRecordHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    LearnedDarkBrightness.this.initilizeBrightnessRecord();
                    break;
                case 2:
                case 3:
                case 4:
                    LearnedDarkBrightness.this.updateBrightnessRecord(msg.what);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initilizeBrightnessRecord() {
        try {
            String jsonData = Settings.Secure.getStringForUser(AutomaticBrightnessController.getContext().getContentResolver(), "learned_brightness_level", ActivityManager.getCurrentUser());
            if (jsonData != null && !"".equals(jsonData)) {
                JsonToHashMap(jsonData, this.mBrightnessMap);
            }
        } catch (Exception e) {
            SElog.e(TAG, "read json failed", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isrecordApp(AppTypeInfo info) {
        boolean isrecordApp = this.mIsRecordApp;
        if (info != null) {
            int type = info.type;
            isrecordApp = true;
            String subTypes = "";
            if (info.superType == 1000) {
                isrecordApp = false;
            } else if (type == 100) {
                for (int subtype : info.subType) {
                    subTypes = subTypes + subtype + " + ";
                    int i = 0;
                    while (true) {
                        if (i >= appTypeBalckList.length) {
                            break;
                        }
                        if (appTypeBalckList[i] != subtype) {
                            i++;
                        } else {
                            isrecordApp = false;
                            break;
                        }
                    }
                }
            }
            SElog.d(TAG, "appType = " + type + ", subType = " + subTypes + "sup = " + info.superType + ", isrecordApp = " + isrecordApp);
        }
        return isrecordApp;
    }

    private int getBrightnessLevel(float brightnessFloat) {
        int nit = (int) CurveConfig.algoFloat2Nit(brightnessFloat);
        if (nit <= 0) {
            return -1;
        }
        if (nit <= 10) {
            return nit;
        }
        if (nit <= 30) {
            return ((int) Math.ceil((nit - 10) / 4.0d)) + 10;
        }
        if (nit <= 100) {
            return ((int) Math.ceil((nit - 30) / 20.0d)) + 15;
        }
        return 20;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBrightnessRecord(int changeType) {
        long currentTimeMillis = System.currentTimeMillis();
        if (needUpdateRecord(changeType, currentTimeMillis)) {
            updateRecordMap(changeType, currentTimeMillis);
            this.mRecordCount++;
            if (this.mRecordCount >= 3 && updateRecordJson()) {
                this.mRecordCount = 0;
            }
        }
        this.mLastTimeMillis = System.currentTimeMillis();
    }

    private boolean needUpdateRecord(int changeType, long currentTimeMillis) {
        if (((changeType != 2 || !isDarkLux(this.mLastLux) || !this.mIsRecordApp) && ((changeType != 3 || !isDarkLux(this.mCurrentLux) || !this.mIsRecordApp) && (changeType != 4 || !isDarkLux(this.mCurrentLux) || this.mIsRecordApp))) || currentTimeMillis - this.mLastTimeMillis <= ONE_MINUTE || !isAtNight(currentTimeMillis, this.mLastTimeMillis) || this.mCurrentBrightnessLevel <= 0) {
            return false;
        }
        return true;
    }

    private void updateRecordMap(int changeType, long currentTimeMillis) {
        if (this.mBrightnessMap != null) {
            StringBuilder sb = new StringBuilder();
            int brightnessLevel = this.mCurrentBrightnessLevel;
            if (changeType == 3) {
                brightnessLevel = this.mLastBrightnessLevel;
            }
            String brightnessLevelString = String.valueOf(brightnessLevel);
            if (this.mBrightnessMap.containsKey(brightnessLevelString)) {
                sb.append(this.mBrightnessMap.get(brightnessLevelString));
                sb.append(";");
                sb.append(this.mLastTimeMillis).append(",").append(currentTimeMillis - this.mLastTimeMillis);
                this.mBrightnessMap.put(brightnessLevelString, sb.toString());
            } else {
                sb.append(this.mLastTimeMillis).append(",").append(currentTimeMillis - this.mLastTimeMillis);
                this.mBrightnessMap.put(brightnessLevelString, sb.toString());
            }
            SElog.d(TAG, "new record satrt: " + this.timeDateFormat.format(new Date(this.mLastTimeMillis)) + ", end: " + this.timeDateFormat.format(new Date(currentTimeMillis)) + ", brihtness:" + brightnessLevel);
        }
    }

    private boolean updateRecordJson() {
        try {
            JSONObject jsonObject = new JSONObject(this.mBrightnessMap);
            SElog.d(TAG, "map = " + jsonObject.toString());
            boolean result = writeJson(jsonObject.toString());
            return result;
        } catch (Exception e) {
            SElog.d(TAG, "parse map failede", e);
            return false;
        }
    }

    private int checkBrightnessRecordTimeOut(long currentTimeMillis) {
        int mostUsedBrightnessLevel = -1;
        long mostUsedTime = 0;
        try {
            Iterator<Map.Entry<String, String>> entries = this.mBrightnessMap.entrySet().iterator();
            while (entries.hasNext()) {
                Map.Entry<String, String> entry = entries.next();
                if (entry.getValue() == null || entry.getValue().equals("")) {
                    entries.remove();
                } else {
                    long usedTime = filterRecordMap(entry, currentTimeMillis);
                    if (usedTime > mostUsedTime) {
                        mostUsedBrightnessLevel = Integer.parseInt(entry.getKey());
                        mostUsedTime = usedTime;
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "failed to parse hash map", e);
        }
        String now = this.timeDateFormat.format(new Date(currentTimeMillis));
        SElog.d(TAG, "update LearnedDarkBrightness = " + mostUsedBrightnessLevel + ", duration = " + mostUsedTime + ", now = " + now);
        return getBrightnessAlgoInt(mostUsedBrightnessLevel);
    }

    private long filterRecordMap(Map.Entry<String, String> entry, long currentTimeMillis) throws NumberFormatException {
        String str;
        long usedTime = 0;
        if (entry.getValue() != null) {
            String str2 = "";
            if (!entry.getValue().equals("")) {
                StringBuffer sb = new StringBuffer();
                String[] data = entry.getValue().split(";");
                int i = 0;
                while (i < data.length) {
                    if (str2.equals(data[i])) {
                        str = str2;
                    } else if (!data[i].contains(",")) {
                        str = str2;
                    } else {
                        String[] record = data[i].split(",");
                        long startTime = Long.parseLong(record[0]);
                        long duration = Long.parseLong(record[1]);
                        String now = this.timeDateFormat.format(new Date(startTime));
                        str = str2;
                        SElog.d(TAG, "bright = " + entry.getKey() + ", start time = " + now + ", dur = " + duration);
                        if (duration > 0 && currentTimeMillis - Long.parseLong(record[0]) < RECORD_TIME) {
                            if (duration > RECORD_TIME) {
                                duration = RECORD_TIME;
                            }
                            usedTime += duration;
                            if (i != 0) {
                                sb.append(";");
                            }
                            sb.append(startTime).append(",").append(duration);
                        }
                    }
                    i++;
                    str2 = str;
                }
                this.mBrightnessMap.put(entry.getKey(), sb.toString());
            }
        }
        return usedTime;
    }

    private boolean isDarkLux(int lux) {
        if (lux >= 0 && lux <= 2) {
            return true;
        }
        return false;
    }

    private boolean isAtNight(long currentTimeMillis, long lastTimeMillis) throws NumberFormatException {
        int currentHour = Integer.parseInt(this.hourDateFormat.format(new Date(currentTimeMillis)));
        int lastHour = Integer.parseInt(this.hourDateFormat.format(new Date(lastTimeMillis)));
        if (currentHour >= 20 || ((currentHour >= 0 && currentHour <= 6) || lastHour >= 20 || (lastHour >= 0 && lastHour <= 6))) {
            return true;
        }
        if (lastHour < 20 && currentHour > 6 && currentTimeMillis - lastTimeMillis > ONE_NIGHT) {
            return true;
        }
        return false;
    }

    private int getBrightnessAlgoInt(int brightnessLevel) {
        double nit;
        if (brightnessLevel <= 10) {
            nit = brightnessLevel;
        } else if (brightnessLevel <= 15) {
            nit = ((brightnessLevel - 11) * 4) + 10 + 2;
        } else {
            nit = brightnessLevel <= 19 ? ((brightnessLevel - 16) * 20) + 30 + 10 : 100.0d;
        }
        return CurveConfig.nit2algoInt(0.8d * nit);
    }

    private boolean writeJson(String jsonData) {
        try {
            Settings.Secure.putStringForUser(AutomaticBrightnessController.getContext().getContentResolver(), "learned_brightness_level", jsonData, ActivityManager.getCurrentUser());
            return true;
        } catch (Exception e) {
            SElog.e(TAG, "write json failed", e);
            return false;
        }
    }

    private void JsonToHashMap(String jsonData, HashMap<String, String> map) {
        StringBuilder sb;
        try {
            try {
                JSONObject jsonObject = new JSONObject(jsonData);
                Iterator iterator = jsonObject.keys();
                while (iterator.hasNext()) {
                    String key = iterator.next().toString();
                    String value = jsonObject.optString(key);
                    this.mBrightnessMap.put(key, value);
                }
                sb = new StringBuilder();
            } catch (Exception e) {
                SElog.d(TAG, "failed to initialize map");
                sb = new StringBuilder();
            }
            SElog.d(TAG, sb.append("initialize map = ").append(this.mBrightnessMap.toString()).toString());
        } catch (Throwable th) {
            SElog.d(TAG, "initialize map = " + this.mBrightnessMap.toString());
            throw th;
        }
    }
}
