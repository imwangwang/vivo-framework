package com.vivo.sensor.brightness.curve;

import android.os.SystemProperties;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.DriverNodeOperate;
import com.vivo.sensor.common.JsonObjectOperate;
import com.vivo.sensor.common.SElog;
import com.vivo.services.cipher.utils.SecurityKeyException;
import java.util.Vector;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class OldBacklightCurve {
    private static final String PATH = "/system/etc/SensorConfig/BacklightCurve.json";
    private static final String TAG = "OldBacklightCurve";
    private static final String mProject = SystemProperties.get("ro.product.model.bbk", "unkown").toLowerCase();
    private static Vector<Integer> mSec1 = new Vector<>(5);
    private static Vector<Integer> mSec1Coef = new Vector<>(5);
    private static int mSec2 = -1;
    private static Vector<Double> mSec2Coef = new Vector<>(5);
    private static int mSec3 = -1;
    private static Vector<Double> mSec3Coef = new Vector<>(5);
    private static int mSec4 = -1;
    private static Vector<Double> mSec4Coef = new Vector<>(5);
    private static int ALGO_MAP_LCM_LOW = 25;
    private static int ALGO_MAP_LCM_MIDDLE = 100;
    private static int ALGO_MAP_LCM_HIGH = SecurityKeyException.SK_ERROR_CRYPTO_HEADER;
    private static int ALGO_MAP_LCM_MAX = 256;
    private static int[] m255MapLcm = new int[ALGO_MAP_LCM_MAX];

    static {
        parseBacklightJson();
        initBrightnessMap();
    }

    public static int algoInt2Lcm(int algo) {
        int br = CurveConfig.algoMap255Multi(algo);
        return getTargetLcm(br);
    }

    public static int algo2Lcm(float algo) {
        int br = (int) (255.0f * algo);
        return getTargetLcm(br);
    }

    private static int getTargetLcm(int algo) {
        for (int i = 0; i < mSec1.size(); i++) {
            if (algo <= mSec1.get(i).intValue()) {
                int brightness = mSec1Coef.get(i).intValue();
                return brightness;
            }
        }
        int i2 = mSec2;
        if (algo <= i2) {
            return calcTargetLcm(algo, mSec2Coef);
        }
        if (algo <= mSec3) {
            return calcTargetLcm(algo, mSec3Coef);
        }
        if (algo <= mSec4) {
            return calcTargetLcm(algo, mSec4Coef);
        }
        return BrightnessConfig.maxLcmBrightness();
    }

    private static int calcTargetLcm(int algo, Vector<Double> coef) {
        double newBrightness = 0.0d;
        int count = coef.size() - 1;
        for (int i = 0; i < coef.size(); i++) {
            newBrightness += coef.get(i).doubleValue() * Math.pow(algo, count);
            count--;
        }
        int i2 = (int) newBrightness;
        return i2;
    }

    public static float lcm2Algo(int lcm) {
        return lcm2AlgoInt(lcm) / 255.0f;
    }

    public static int lcm2AlgoInt(int lcm) {
        int begin;
        int end;
        if (lcm < m255MapLcm[ALGO_MAP_LCM_LOW]) {
            begin = 0;
            end = ALGO_MAP_LCM_LOW;
        } else if (lcm < m255MapLcm[ALGO_MAP_LCM_MIDDLE]) {
            begin = ALGO_MAP_LCM_LOW;
            end = ALGO_MAP_LCM_MIDDLE;
        } else if (lcm < m255MapLcm[ALGO_MAP_LCM_HIGH]) {
            begin = ALGO_MAP_LCM_MIDDLE;
            end = ALGO_MAP_LCM_HIGH;
        } else {
            begin = ALGO_MAP_LCM_HIGH;
            end = ALGO_MAP_LCM_MAX - 1;
        }
        int brightness = end;
        while (true) {
            if (brightness < begin) {
                break;
            }
            if (lcm == m255MapLcm[brightness]) {
                brightness--;
                break;
            }
            if (lcm > m255MapLcm[brightness]) {
                break;
            }
            brightness--;
        }
        return Math.max(0, Math.min(brightness + 1, 255));
    }

    private static void parseBacklightJson() {
        try {
            String originJson = JsonObjectOperate.readJson(PATH);
            JSONArray confList = new JSONArray(originJson);
            JSONObject obj = getMatchParam(confList);
            parseSec1Value(obj);
            parseSec2Value(obj);
            parseSec3Value(obj);
            parseSec4Value(obj);
        } catch (Exception e) {
            SElog.i(TAG, "parseBacklightJson failed = " + e);
        }
        SElog.i(TAG, "mSec1Coef = " + mSec1Coef + "; mSec2Coef = " + mSec2Coef + "; mSec3Coef = " + mSec3Coef + "; mSec4Coef = " + mSec4Coef);
    }

    private static JSONObject getMatchParam(JSONArray projectArray) {
        try {
            JSONObject projectObj = getMatchProject(projectArray);
            JSONObject lcmObj = getMatchBacklight(projectObj);
            return lcmObj;
        } catch (Exception e) {
            SElog.i(TAG, "getMatchJson failed = " + e);
            return null;
        }
    }

    private static JSONObject getMatchProject(JSONArray projectArray) throws JSONException {
        for (int i = 0; i < projectArray.length(); i++) {
            try {
                JSONObject obj = projectArray.getJSONObject(i);
                JSONArray projectList = obj.getJSONArray("project");
                if (projectArray == null || projectList.length() < 1) {
                    SElog.e(TAG, "parseConf found null/empty project");
                } else {
                    for (int j = 0; j < projectList.length(); j++) {
                        if (mProject.startsWith(projectList.getString(j))) {
                            return obj;
                        }
                    }
                }
            } catch (Exception e) {
                SElog.i(TAG, "getMatchProject failed = " + e);
            }
        }
        SElog.i(TAG, "can't find match project " + mProject);
        return null;
    }

    private static JSONObject getMatchBacklight(JSONObject originObj) throws JSONException {
        try {
            if (!originObj.has("lcm")) {
                return originObj;
            }
            JSONArray lcmArray = originObj.getJSONArray("lcm");
            for (int i = 0; i < lcmArray.length(); i++) {
                JSONObject obj = lcmArray.getJSONObject(i);
                if (obj.has("backlightPath")) {
                    obj = parseBacklightIdJson(obj);
                }
                if (obj.has("displayPath")) {
                    obj = parseDisplayIdJson(obj);
                }
                if (obj != null) {
                    return obj;
                }
            }
            return null;
        } catch (Exception e) {
            SElog.i(TAG, "getMatchBacklight failed = " + e);
            return null;
        }
    }

    private static JSONObject parseBacklightIdJson(JSONObject lcmObj) throws JSONException {
        try {
            if (!lcmObj.has("backlightPath")) {
                return lcmObj;
            }
            String path = lcmObj.getString("backlightPath");
            String realBacklightId = DriverNodeOperate.getString(path).trim();
            JSONArray jsonBacklightId = lcmObj.getJSONArray("backlightId");
            for (int i = 0; i < jsonBacklightId.length(); i++) {
                if (realBacklightId.equals(jsonBacklightId.getString(i).trim())) {
                    return lcmObj;
                }
            }
            return null;
        } catch (Exception e) {
            SElog.i(TAG, "parseBacklightIdJson failed = " + e);
            return null;
        }
    }

    private static JSONObject parseDisplayIdJson(JSONObject lcmObj) throws JSONException {
        try {
            if (!lcmObj.has("DisplayId")) {
                return lcmObj;
            }
            String path = lcmObj.getString("displayPath");
            String realDisplayId = DriverNodeOperate.getString(path).trim();
            JSONArray jsonDisplayId = lcmObj.getJSONArray("DisplayId");
            for (int i = 0; i < jsonDisplayId.length(); i++) {
                if (realDisplayId.equals(jsonDisplayId.getString(i).trim())) {
                    return lcmObj;
                }
            }
            return null;
        } catch (Exception e) {
            SElog.i(TAG, "parseDisplayJson failed = " + e);
            return null;
        }
    }

    private static void parseSec1Value(JSONObject config) throws JSONException {
        try {
            if (config.has("sec1") && config.has("sec1Value")) {
                JSONArray sec1 = config.getJSONArray("sec1");
                for (int i = 0; i < sec1.length(); i++) {
                    mSec1.add(Integer.valueOf(Integer.parseInt(sec1.getString(i))));
                }
                JSONArray sec1Value = config.getJSONArray("sec1Value");
                for (int i2 = 0; i2 < sec1Value.length(); i2++) {
                    mSec1Coef.add(Integer.valueOf(sec1Value.getString(i2)));
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "parseSec1Value failed = " + e);
        }
    }

    private static void parseSec2Value(JSONObject config) throws JSONException {
        try {
            if (config.has("sec2") && config.has("sec2Value")) {
                JSONArray sec2 = config.getJSONArray("sec2");
                mSec2 = Integer.parseInt(sec2.getString(0));
                JSONArray sec2Value = config.getJSONArray("sec2Value");
                for (int i = 0; i < sec2Value.length(); i++) {
                    mSec2Coef.add(Double.valueOf(sec2Value.getString(i)));
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "parseSec2Value failed = " + e);
        }
    }

    private static void parseSec3Value(JSONObject config) throws JSONException {
        try {
            if (config.has("sec3") && config.has("sec3Value")) {
                JSONArray sec3 = config.getJSONArray("sec3");
                mSec3 = Integer.parseInt(sec3.getString(0));
                JSONArray sec3Value = config.getJSONArray("sec3Value");
                for (int i = 0; i < sec3Value.length(); i++) {
                    mSec3Coef.add(Double.valueOf(sec3Value.getString(i)));
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "parseSec3Value failed = " + e);
        }
    }

    private static void parseSec4Value(JSONObject config) throws JSONException {
        try {
            if (config.has("sec4") && config.has("sec4Value")) {
                JSONArray sec4 = config.getJSONArray("sec4");
                mSec4 = Integer.parseInt(sec4.getString(0));
                JSONArray sec4Value = config.getJSONArray("sec4Value");
                for (int i = 0; i < sec4Value.length(); i++) {
                    mSec4Coef.add(Double.valueOf(sec4Value.getString(i)));
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "parseSec4Value failed = " + e);
        }
    }

    private static void initBrightnessMap() {
        for (int i = 0; i < ALGO_MAP_LCM_MAX; i++) {
            m255MapLcm[i] = algo2Lcm(i / 255.0f);
        }
    }
}
