package com.vivo.sensor.SDC.brightness.time.luxbrightness;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class TimeAndTravel {
    private static final int DAYOFSECONDS = 86400;
    private static final int LIMITSIZE = 16384;
    private static final String TAG = "TimeAndTravel";
    private static TimeAndTravel sInstance = null;
    private Context mContext;
    private UsedTimeHandler mHandler;
    private SDCManager mVCD;
    private String mLastLuxLevel = Section.LEVEL_UNKNOW;
    private String mLastAutoBrightnssLevel = Section.LEVEL_UNKNOW;
    private int mLastLuxFoldState = -1;
    private String mLastBrightnssLevel = Section.LEVEL_UNKNOW;
    private int mLastBrightnssFoldState = -1;
    private boolean mLightEnable = false;
    private long mLuxLevelEnterTime = -1;
    private long mAutoBrightnessLevelEnterTime = -1;
    private long mBrightnessLevelEnterTime = -1;
    private HashMap<String, String> mLuxBrightnessUsedTimeMap = new HashMap<>();
    private HashMap<String, String> mFoldedLuxBrightnessUsedTimeMap = new HashMap<>();
    private HashMap<String, String> mUnFoldLuxBrightnessUsedTimeMap = new HashMap<>();
    private HashMap<String, String> mBrightnessUsedTimeMap = new HashMap<>();
    private HashMap<String, String> mFoldedBrightnessUsedTimeMap = new HashMap<>();
    private HashMap<String, String> mUnFoldBrightnessUsedTimeMap = new HashMap<>();
    private HashMap<String, String> mLuxTravelMap = new HashMap<>();
    private HashMap<String, String> mBrightnessTravelMap = new HashMap<>();

    public static TimeAndTravel getInstance(Context context) {
        if (sInstance == null) {
            synchronized (TimeAndTravel.class) {
                if (sInstance == null) {
                    sInstance = new TimeAndTravel(context);
                }
            }
        }
        return sInstance;
    }

    private TimeAndTravel(Context context) {
        this.mHandler = null;
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
        this.mHandler = new UsedTimeHandler(SDCImpl.getThread().getLooper());
    }

    public void initMap() {
        initDatabaseToMap("lux_brightness_used_time", this.mLuxBrightnessUsedTimeMap);
        initDatabaseToMap("folded_lux_brightness_used_time", this.mFoldedLuxBrightnessUsedTimeMap);
        initDatabaseToMap("unfold_lux_brightness_used_time", this.mUnFoldLuxBrightnessUsedTimeMap);
        initDatabaseToMap("brightness_used_time", this.mBrightnessUsedTimeMap);
        initDatabaseToMap("folded_brightness_used_time", this.mFoldedBrightnessUsedTimeMap);
        initDatabaseToMap("unfold_brightness_used_time", this.mUnFoldBrightnessUsedTimeMap);
        initDatabaseToMap("lux_travel", this.mLuxTravelMap);
        initDatabaseToMap("brightness_travel", this.mBrightnessTravelMap);
    }

    private void initDatabaseToMap(String databaseKey, HashMap<String, String> map) {
        if (map == null) {
            try {
                map = new HashMap<>();
            } catch (Exception e) {
                SElog.e(TAG, databaseKey + " init error " + e);
                return;
            }
        }
        String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), databaseKey);
        if (jsonStr != null && !"".equals(jsonStr)) {
            map.putAll(CommonInfo.jsonStringToMap(jsonStr));
        }
    }

    public void handleNewLux(int lux, int waitFirstLux) {
        String luxLevel = Section.binarySearch(Section.LUX_LEVEL_RANGE_MAP, lux);
        if (!this.mLastLuxLevel.equals(luxLevel)) {
            if (waitFirstLux == 0) {
                updateLuxBrightnessUsedTimeMap();
                updateLuxTravel();
            }
            this.mLastLuxLevel = luxLevel;
            this.mLuxLevelEnterTime = SystemClock.elapsedRealtime() / 1000;
            this.mLastLuxFoldState = CommonInfo.getFoldState();
            if (!this.mLastBrightnssLevel.equals(Section.LEVEL_UNKNOW)) {
                this.mLastAutoBrightnssLevel = this.mLastBrightnssLevel;
                this.mAutoBrightnessLevelEnterTime = this.mBrightnessLevelEnterTime;
            }
        }
    }

    public void handleNewBrightness(int brightness) {
        String brightnessLevel = Section.binarySearch(Section.BRIGHTNESS_LEVEL_RANGE_MAP, brightness);
        if (this.mLightEnable && !this.mLastAutoBrightnssLevel.equals(brightnessLevel)) {
            updateLuxBrightnessUsedTimeMap();
            this.mLastAutoBrightnssLevel = brightnessLevel;
            this.mLastLuxFoldState = CommonInfo.getFoldState();
            this.mAutoBrightnessLevelEnterTime = SystemClock.elapsedRealtime() / 1000;
        }
        if (!this.mLastBrightnssLevel.equals(brightnessLevel)) {
            updateBrightnessUsedTimeMap();
            updateBrightnessTravel();
            this.mLastBrightnssLevel = brightnessLevel;
            this.mLastBrightnssFoldState = CommonInfo.getFoldState();
            this.mBrightnessLevelEnterTime = SystemClock.elapsedRealtime() / 1000;
        }
    }

    public void handleLightSensorEnable(boolean enable) {
        this.mLightEnable = enable;
        if (!enable) {
            updateLuxBrightnessUsedTimeMap();
            if (!this.mLastLuxLevel.equals(Section.LEVEL_UNKNOW)) {
                updateLuxTravel();
            }
        }
        this.mLastLuxLevel = Section.LEVEL_UNKNOW;
        this.mLuxLevelEnterTime = -1L;
        this.mLastAutoBrightnssLevel = Section.LEVEL_UNKNOW;
        this.mAutoBrightnessLevelEnterTime = -1L;
        this.mLastLuxFoldState = CommonInfo.getFoldState();
    }

    public void notifyShutdownReboot() {
        updateLuxBrightnessUsedTimeMap();
        updateBrightnessUsedTimeMap();
        updateLuxTravel();
        updateBrightnessTravel();
    }

    private void updateLuxBrightnessUsedTimeMap() throws NumberFormatException {
        long time;
        long usedtime;
        if (this.mLastLuxLevel.equals(Section.LEVEL_UNKNOW) || this.mLastAutoBrightnssLevel.equals(Section.LEVEL_UNKNOW)) {
            return;
        }
        if (this.mAutoBrightnessLevelEnterTime > this.mLuxLevelEnterTime) {
            time = (SystemClock.elapsedRealtime() / 1000) - this.mAutoBrightnessLevelEnterTime;
        } else {
            long time2 = SystemClock.elapsedRealtime();
            time = (time2 / 1000) - this.mLuxLevelEnterTime;
        }
        updateFoldDeviceLuxBrightnessUsedTime(time);
        try {
            usedtime = Long.parseLong(this.mLuxBrightnessUsedTimeMap.get(this.mLastLuxLevel + this.mLastAutoBrightnssLevel));
        } catch (Exception e) {
            usedtime = 0;
        }
        this.mLuxBrightnessUsedTimeMap.put(this.mLastLuxLevel + this.mLastAutoBrightnssLevel, String.valueOf(usedtime + time));
        updateUsedTimeToDataBase(this.mLuxBrightnessUsedTimeMap, "lux_brightness_used_time");
    }

    private void updateFoldDeviceLuxBrightnessUsedTime(long time) throws NumberFormatException {
        long usedtime;
        long usedtime2;
        if (this.mLastLuxFoldState == 0) {
            try {
                usedtime = Long.parseLong(this.mFoldedLuxBrightnessUsedTimeMap.get(this.mLastLuxLevel + this.mLastAutoBrightnssLevel));
            } catch (Exception e) {
                usedtime = 0;
            }
            this.mFoldedLuxBrightnessUsedTimeMap.put(this.mLastLuxLevel + this.mLastAutoBrightnssLevel, String.valueOf(usedtime + time));
            updateUsedTimeToDataBase(this.mFoldedLuxBrightnessUsedTimeMap, "folded_lux_brightness_used_time");
            return;
        }
        if (this.mLastLuxFoldState == 1) {
            try {
                usedtime2 = Long.parseLong(this.mUnFoldLuxBrightnessUsedTimeMap.get(this.mLastLuxLevel + this.mLastAutoBrightnssLevel));
            } catch (Exception e2) {
                usedtime2 = 0;
            }
            this.mUnFoldLuxBrightnessUsedTimeMap.put(this.mLastLuxLevel + this.mLastAutoBrightnssLevel, String.valueOf(usedtime2 + time));
            updateUsedTimeToDataBase(this.mUnFoldLuxBrightnessUsedTimeMap, "unfold_lux_brightness_used_time");
        }
    }

    private void updateLuxTravel() {
        int interval = (int) ((SystemClock.elapsedRealtime() / 1000) - this.mLuxLevelEnterTime);
        if (interval > 10 && interval < DAYOFSECONDS) {
            this.mLuxTravelMap.put(String.valueOf(System.currentTimeMillis() / 1000), this.mLastLuxLevel + "-" + interval);
        }
        int size = updateTravelToDataBase(this.mLuxTravelMap, "lux_travel");
        if ((this.mLuxTravelMap.size() * 24) + size > 16384) {
            putLuxTravelVcode(false);
        }
    }

    private void updateBrightnessUsedTimeMap() throws NumberFormatException {
        long usedtime;
        if (this.mLastBrightnssLevel.equals(Section.LEVEL_UNKNOW)) {
            return;
        }
        long time = (SystemClock.elapsedRealtime() / 1000) - this.mBrightnessLevelEnterTime;
        updateFoldDeviceBrightnessUsedTime(time);
        try {
            usedtime = Long.parseLong(this.mBrightnessUsedTimeMap.get(this.mLastBrightnssLevel));
        } catch (Exception e) {
            usedtime = 0;
        }
        this.mBrightnessUsedTimeMap.put(this.mLastBrightnssLevel, String.valueOf(usedtime + time));
        updateUsedTimeToDataBase(this.mBrightnessUsedTimeMap, "brightness_used_time");
    }

    private void updateFoldDeviceBrightnessUsedTime(long time) throws NumberFormatException {
        long usedtime;
        long usedtime2;
        if (this.mLastBrightnssFoldState == 0) {
            try {
                usedtime = Long.parseLong(this.mFoldedBrightnessUsedTimeMap.get(this.mLastBrightnssLevel));
            } catch (Exception e) {
                usedtime = 0;
            }
            this.mFoldedBrightnessUsedTimeMap.put(this.mLastBrightnssLevel, String.valueOf(usedtime + time));
            updateUsedTimeToDataBase(this.mFoldedBrightnessUsedTimeMap, "folded_brightness_used_time");
            return;
        }
        if (this.mLastBrightnssFoldState == 1) {
            try {
                usedtime2 = Long.parseLong(this.mUnFoldBrightnessUsedTimeMap.get(this.mLastBrightnssLevel));
            } catch (Exception e2) {
                usedtime2 = 0;
            }
            this.mUnFoldBrightnessUsedTimeMap.put(this.mLastBrightnssLevel, String.valueOf(usedtime2 + time));
            updateUsedTimeToDataBase(this.mUnFoldBrightnessUsedTimeMap, "unfold_brightness_used_time");
        }
    }

    private void updateBrightnessTravel() {
        int interval = (int) ((SystemClock.elapsedRealtime() / 1000) - this.mBrightnessLevelEnterTime);
        if (interval > 10 && interval < DAYOFSECONDS) {
            this.mBrightnessTravelMap.put(String.valueOf(System.currentTimeMillis() / 1000), this.mLastBrightnssLevel + "-" + interval);
        }
        int size = updateTravelToDataBase(this.mBrightnessTravelMap, "brightness_travel");
        if ((this.mBrightnessTravelMap.size() * 23) + size > 16384) {
            putBrTravelVcode(false);
        }
    }

    private int updateTravelToDataBase(HashMap<String, String> map, String dataBaseKey) {
        int size = 0;
        try {
            JSONObject obj = new JSONObject(map);
            String jsonStr = obj.toString();
            if (jsonStr == null || "".equals(jsonStr)) {
                return 0;
            }
            size = jsonStr.length();
            Settings.System.putString(this.mContext.getContentResolver(), dataBaseKey, jsonStr);
            return size;
        } catch (Exception e) {
            SElog.e(TAG, "update " + dataBaseKey + " error " + e);
            return size;
        }
    }

    private void updateUsedTimeToDataBase(HashMap<String, String> map, String dataBaseKey) {
        if (map.isEmpty()) {
            return;
        }
        try {
            int what = Section.USED_TIME_MAP.get(dataBaseKey).intValue();
            JSONObject obj = new JSONObject(map);
            String value = obj.toString();
            Message msg = this.mHandler.obtainMessage(what);
            Bundle bundle = new Bundle();
            bundle.putString("dataBaseKey", dataBaseKey);
            bundle.putString("value", value);
            msg.setData(bundle);
            this.mHandler.removeMessages(what);
            this.mHandler.sendMessageDelayed(msg, 3000L);
        } catch (Exception e) {
            SElog.e(TAG, "handle key = " + dataBaseKey + "; error = " + e);
        }
    }

    private class UsedTimeHandler extends Handler {
        public UsedTimeHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            try {
                if (msg.what >= Section.USED_TIME_MAP.get("lux_brightness_used_time").intValue() && msg.what <= Section.USED_TIME_MAP.get("unfold_brightness_used_time").intValue()) {
                    Settings.System.putString(TimeAndTravel.this.mContext.getContentResolver(), msg.getData().getString("dataBaseKey"), msg.getData().getString("value"));
                }
            } catch (Exception e) {
                SElog.e(TimeAndTravel.TAG, "update msg = " + msg.what + "; error = " + e);
            }
        }
    }

    public void putUsedTimeVcode() {
        try {
            HashMap<String, String> vcodeParams = new HashMap<>();
            putMapVcode(vcodeParams, this.mLuxBrightnessUsedTimeMap, "luxBrightnessTime", "lux_brightness_used_time");
            putMapVcode(vcodeParams, this.mFoldedLuxBrightnessUsedTimeMap, "foldedLuxBrightnessTime", "folded_lux_brightness_used_time");
            putMapVcode(vcodeParams, this.mUnFoldLuxBrightnessUsedTimeMap, "unfoldLuxBrightnessTime", "unfold_lux_brightness_used_time");
            putMapVcode(vcodeParams, this.mBrightnessUsedTimeMap, "brightnessTime", "brightness_used_time");
            putMapVcode(vcodeParams, this.mFoldedBrightnessUsedTimeMap, "foldedBrightnessTime", "folded_brightness_used_time");
            putMapVcode(vcodeParams, this.mUnFoldBrightnessUsedTimeMap, "unfoldBrightnessTime", "unfold_brightness_used_time");
            if (!vcodeParams.isEmpty()) {
                this.mVCD.singleEvent(SDCManager.EventLuxBrightUseTime, System.currentTimeMillis(), 0L, vcodeParams);
            }
        } catch (Exception e) {
            SElog.e(TAG, "put used time vcode error" + e);
        }
    }

    public void putLuxTravelVcode(boolean recordNext) {
        try {
            HashMap<String, String> vcodeParams = new HashMap<>();
            if (!this.mLastLuxLevel.equals(Section.LEVEL_UNKNOW) && recordNext) {
                updateLuxTravel();
            }
            putMapVcode(vcodeParams, this.mLuxTravelMap, "luxTraval", "lux_travel");
            if (!vcodeParams.isEmpty()) {
                this.mVCD.singleEvent(SDCManager.EventLuxBrightUseTime, System.currentTimeMillis(), 0L, vcodeParams);
            }
        } catch (Exception e) {
            SElog.e(TAG, "put lux travel vcode error" + e);
        }
    }

    public void putBrTravelVcode(boolean recordNext) {
        try {
            HashMap<String, String> vcodeParams = new HashMap<>();
            if (recordNext) {
                updateBrightnessTravel();
            }
            putMapVcode(vcodeParams, this.mBrightnessTravelMap, "brightnessTravel", "brightness_travel");
            if (!vcodeParams.isEmpty()) {
                this.mVCD.singleEvent(SDCManager.EventLuxBrightUseTime, System.currentTimeMillis(), 0L, vcodeParams);
            }
        } catch (Exception e) {
            SElog.e(TAG, "put br travel vcode error" + e);
        }
    }

    private void putMapVcode(HashMap<String, String> vcodeParams, HashMap<String, String> map, String vcodeKey, String dataBaseKey) {
        if (map.size() == 0) {
            return;
        }
        try {
            JSONArray array = new JSONArray();
            for (Map.Entry<String, String> entry : map.entrySet()) {
                JSONObject obj = getJsonObjectByType(entry.getKey(), entry.getValue(), vcodeKey);
                if (obj != null) {
                    array.put(obj);
                }
            }
            if (array.length() > 0) {
                vcodeParams.put(vcodeKey, array.toString());
            }
            map.clear();
            Settings.System.putString(this.mContext.getContentResolver(), dataBaseKey, "");
        } catch (Exception e) {
            SElog.e(TAG, "putMapVcode error" + e);
        }
    }

    private JSONObject getJsonObjectByType(String key, String value, String vcodeKey) {
        if (key.contains(Section.LEVEL_UNKNOW)) {
            return null;
        }
        if (vcodeKey.equals("luxBrightnessTime") || vcodeKey.equals("foldedLuxBrightnessTime") || vcodeKey.equals("unfoldLuxBrightnessTime")) {
            return handleLuxBrightnessTime(key, value);
        }
        if (vcodeKey.equals("brightnessTime") || vcodeKey.equals("foldedBrightnessTime") || vcodeKey.equals("unfoldBrightnessTime")) {
            return handleBrightnessTime(key, value);
        }
        if (vcodeKey.equals("luxTraval")) {
            return handleLuxTravel(key, value);
        }
        if (vcodeKey.equals("brightnessTravel")) {
            return handleBrightnessTravel(key, value);
        }
        return null;
    }

    private JSONObject handleLuxBrightnessTime(String key, String value) throws JSONException {
        try {
            JSONObject json = new JSONObject();
            int luxPosition = key.indexOf("x");
            int brPosition = key.indexOf("n");
            int length = key.length();
            json.put("lux", key.substring(luxPosition + 1, brPosition));
            json.put("br", key.substring(brPosition, length));
            json.put("time", value);
            return json;
        } catch (Exception e) {
            SElog.e(TAG, "handleLuxBrightnessTime error" + e);
            return null;
        }
    }

    private JSONObject handleBrightnessTime(String key, String value) throws JSONException {
        try {
            JSONObject json = new JSONObject();
            int brPosition = key.indexOf("b");
            int length = key.length();
            json.put("br", key.substring(brPosition + 1, length));
            json.put("time", value);
            return json;
        } catch (Exception e) {
            SElog.e(TAG, "handleBrightnessTime error" + e);
            return null;
        }
    }

    private JSONObject handleLuxTravel(String key, String value) throws JSONException {
        try {
            JSONObject json = new JSONObject();
            int lux = value.indexOf("x");
            int interval = value.indexOf("-");
            int length = value.length();
            json.put("start", key);
            json.put("lux", value.substring(lux + 1, interval));
            json.put("time", value.substring(interval + 1, length));
            return json;
        } catch (Exception e) {
            SElog.e(TAG, "handleLuxTravel error" + e);
            return null;
        }
    }

    private JSONObject handleBrightnessTravel(String key, String value) throws JSONException {
        try {
            JSONObject json = new JSONObject();
            int lux = value.indexOf("b");
            int interval = value.indexOf("-");
            int length = value.length();
            json.put("start", key);
            json.put("br", value.substring(lux + 1, interval));
            json.put("time", value.substring(interval + 1, length));
            return json;
        } catch (Exception e) {
            SElog.e(TAG, "handleBrightnessTravel error" + e);
            return null;
        }
    }

    public void resetUsedTime() {
        try {
            this.mLuxBrightnessUsedTimeMap.clear();
            this.mBrightnessUsedTimeMap.clear();
            this.mLuxTravelMap.clear();
            this.mBrightnessTravelMap.clear();
            Settings.System.putString(this.mContext.getContentResolver(), "lux_brightness_used_time", "");
            Settings.System.putString(this.mContext.getContentResolver(), "folded_lux_brightness_used_time", "");
            Settings.System.putString(this.mContext.getContentResolver(), "unfold_lux_brightness_used_time", "");
            Settings.System.putString(this.mContext.getContentResolver(), "brightness_used_time", "");
            Settings.System.putString(this.mContext.getContentResolver(), "folded_brightness_used_time", "");
            Settings.System.putString(this.mContext.getContentResolver(), "unfold_brightness_used_time", "");
            Settings.System.putString(this.mContext.getContentResolver(), "lux_travel", "");
            Settings.System.putString(this.mContext.getContentResolver(), "brightness_travel", "");
        } catch (Exception e) {
            SElog.e(TAG, "resetUsedTime error" + e);
        }
    }
}
