package com.vivo.sensor.brightness.factory;

import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import com.vivo.sensor.config.UnFoldRootConfig;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class FactoryConfig {
    private static final String DEFAULT_LCM_LEVEL_JSON_NAME = "lcmBrightnessLevel";
    private static final String LCM_BRIGHTNESS = "LcmBrightnessLevel";
    private static final String LCM_BRIGHTNESS_PATH = "/system/etc/SensorConfig/LcmBrightnessLevel.json";
    private static final String SENSOR_CONFIG_DIR = "/system/etc/SensorConfig/";
    private static final String SENSOR_SUFFIX = ".json";
    private static String TAG = "FactoryConfig";
    public static ConcurrentHashMap<String, ArrayList<Integer>> mLcmBrightnessLevelMap = new ConcurrentHashMap<>();
    private static boolean mNotifyLcmBrightnessToDriver = false;
    private static boolean mNotifyXdrModeToDriver = false;
    private static boolean mNotifyHopSettingsToDriver = false;
    private static int mHopMode = -1;
    private static boolean mIsAod = false;
    private static VivoSensorTest mVivoSensorTest = VivoSensorTest.getInstance();
    private static SensorTestResult mResult = new SensorTestResult();
    private static int[] mArgs = new int[3];
    private static float[] mTestVal = new float[3];
    private static float[] mDefBase = new float[3];
    private static float[] mMinBase = new float[3];
    private static float[] mMaxBase = new float[3];

    static {
        parseFrameworkConfig();
        parseLcmBrightnessJson();
        getLightIc();
    }

    public static boolean isNotifyLcmBrightnessToDriver() {
        return mNotifyLcmBrightnessToDriver;
    }

    public static boolean isNotifyXdrModeToDriver() {
        return mNotifyXdrModeToDriver;
    }

    public static boolean isNotifyHopSettingsToDriver() {
        return mNotifyHopSettingsToDriver;
    }

    private static void parseFrameworkConfig() {
        try {
            String path = RootConfig.getFrameworkConfigPath();
            JSONObject json = ParseJsonUtil.parseJsonObj(path);
            if (json == null) {
                return;
            }
            if (json.has("NotifyLcmBrightnessToDriverList")) {
                mNotifyLcmBrightnessToDriver = ParseJsonUtil.getKeyInt(json, "NotifyLcmBrightnessToDriverList") == 1;
            }
            if (json.has("NotifyXdrModeToDriver")) {
                mNotifyXdrModeToDriver = ParseJsonUtil.getKeyInt(json, "NotifyXdrModeToDriver") == 1;
            }
            if (json.has("NotifyHopSettingsToDriver")) {
                mNotifyHopSettingsToDriver = ParseJsonUtil.getKeyInt(json, "NotifyHopSettingsToDriver") == 1;
            }
            SElog.i(TAG, "mNotifyLcmBrightnessToDriver = " + mNotifyLcmBrightnessToDriver + "; mNotifyXdrModeToDriver = " + mNotifyXdrModeToDriver + "mNotifyHopSettingsToDriver = " + mNotifyHopSettingsToDriver);
        } catch (Exception e) {
            SElog.i(TAG, "parseRampJson failed: " + e);
        }
    }

    private static void getLightIc() {
        mVivoSensorTest.vivoSensorTest(21, mResult, mArgs, 0);
        mResult.getAllTestResult(mTestVal, mDefBase, mMinBase, mMaxBase);
        SElog.i(TAG, "getLightIc: " + mTestVal[0]);
    }

    public static void setHopMode(int hopMode) {
        mHopMode = hopMode;
    }

    private static void parseLcmBrightnessJson() {
        SElog.e(TAG, "parseLcmBrightnessJson");
        try {
            String path = getLcmBrightnessJsonPath();
            JSONObject jsonObj = ParseJsonUtil.parseJsonObj(path);
            if (jsonObj != null) {
                Iterator iterator = jsonObj.keys();
                while (iterator.hasNext()) {
                    String key = iterator.next().toString();
                    ArrayList<Integer> list = new ArrayList<>();
                    ParseJsonUtil.getInts(jsonObj, key, list);
                    mLcmBrightnessLevelMap.put(key, list);
                }
                SElog.i(TAG, "mLcmBrightnessLevelMap = " + mLcmBrightnessLevelMap);
            }
        } catch (Exception e) {
            SElog.e(TAG, "parseLcmBrightnessJson parseLcmBrightnessJson conf null or has an exception: " + e);
        }
        if (mLcmBrightnessLevelMap.size() == 0) {
            mLcmBrightnessLevelMap.put(DEFAULT_LCM_LEVEL_JSON_NAME, new ArrayList<>());
        }
    }

    private static String getLcmBrightnessJsonPath() throws IOException {
        String lcmIdPath = LCM_BRIGHTNESS_PATH;
        String lcmId = UnFoldRootConfig.getLcmId();
        if (!lcmId.equals("unknown")) {
            lcmIdPath = "/system/etc/SensorConfig/LcmBrightnessLevel_" + lcmId + SENSOR_SUFFIX;
        }
        if (UnFoldRootConfig.isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        return LCM_BRIGHTNESS_PATH;
    }

    public static int getLcmBrightnessLevel(int backlight) {
        String JsonName;
        int lcmBrightnessLv = 0;
        String lightIcId = String.valueOf(mTestVal[0]);
        String LightIcIdJson = "lcmBrightnessLevel_lightindex" + lightIcId;
        String lcmIdHopmodeJson = "lcmBrightnessLevel_hop" + mHopMode;
        String lcmIdLightIcIdHopmodeJson = "lcmBrightnessLevel_lightindex" + lightIcId + "_hop" + mHopMode;
        String lcmIdLightIcIdAodJson = "lcmBrightnessLevel_lightindex" + lightIcId + "_aod";
        if (mIsAod && mLcmBrightnessLevelMap.containsKey(lcmIdLightIcIdAodJson)) {
            JsonName = lcmIdLightIcIdAodJson;
        } else if (mIsAod && mLcmBrightnessLevelMap.containsKey("lcmBrightnessLevel_aod")) {
            JsonName = "lcmBrightnessLevel_aod";
        } else if (mLcmBrightnessLevelMap.containsKey(lcmIdLightIcIdHopmodeJson)) {
            JsonName = lcmIdLightIcIdHopmodeJson;
        } else if (mLcmBrightnessLevelMap.containsKey(lcmIdHopmodeJson)) {
            JsonName = lcmIdHopmodeJson;
        } else if (mLcmBrightnessLevelMap.containsKey(LightIcIdJson)) {
            JsonName = LightIcIdJson;
        } else {
            JsonName = DEFAULT_LCM_LEVEL_JSON_NAME;
        }
        SElog.i(TAG, "getLcmBrightnessLevel JsonName " + JsonName);
        ArrayList<Integer> lcmBrightnessLevelist = mLcmBrightnessLevelMap.get(JsonName);
        if (lcmBrightnessLevelist == null) {
            return 0;
        }
        if (lcmBrightnessLevelist.size() == 0) {
            if (backlight == 0) {
                return 0;
            }
            return 1023;
        }
        int i = 0;
        while (true) {
            if (i >= lcmBrightnessLevelist.size()) {
                break;
            }
            if (backlight > lcmBrightnessLevelist.get(i).intValue()) {
                i++;
            } else {
                lcmBrightnessLv = lcmBrightnessLevelist.get(i).intValue();
                break;
            }
        }
        int i2 = lcmBrightnessLevelist.size();
        if (backlight > lcmBrightnessLevelist.get(i2 - 1).intValue()) {
            int lcmBrightnessLv2 = lcmBrightnessLevelist.get(lcmBrightnessLevelist.size() - 1).intValue();
            return lcmBrightnessLv2;
        }
        return lcmBrightnessLv;
    }

    public static int getLcmBrightnessLevel(int backlight, int sensorType) throws IOException {
        int lcmBrightnessLv = 0;
        if (mLcmBrightnessLevelMap == null) {
            return 0;
        }
        String lcmId = "";
        if (sensorType == 66551) {
            lcmId = UnFoldRootConfig.getUnfoldLcmId();
        }
        String lcmBrightnessLevelName = DEFAULT_LCM_LEVEL_JSON_NAME + sensorType;
        if (mLcmBrightnessLevelMap.containsKey(lcmBrightnessLevelName + lcmId)) {
            lcmBrightnessLevelName = lcmBrightnessLevelName + lcmId;
        }
        ArrayList<Integer> lcmBrightnessLevelist = mLcmBrightnessLevelMap.get(lcmBrightnessLevelName);
        if (lcmBrightnessLevelist == null) {
            return 0;
        }
        if (lcmBrightnessLevelist.size() == 0) {
            if (backlight == 0) {
                return 0;
            }
            return 1023;
        }
        int i = 0;
        while (true) {
            if (i >= lcmBrightnessLevelist.size()) {
                break;
            }
            if (backlight > lcmBrightnessLevelist.get(i).intValue()) {
                i++;
            } else {
                lcmBrightnessLv = lcmBrightnessLevelist.get(i).intValue();
                break;
            }
        }
        int i2 = lcmBrightnessLevelist.size();
        if (backlight > lcmBrightnessLevelist.get(i2 - 1).intValue()) {
            int lcmBrightnessLv2 = lcmBrightnessLevelist.get(lcmBrightnessLevelist.size() - 1).intValue();
            return lcmBrightnessLv2;
        }
        return lcmBrightnessLv;
    }

    public static void setAodMode(boolean isAod) {
        mIsAod = isAod;
    }
}
