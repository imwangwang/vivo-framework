package com.vivo.sensor.SDC.mag;

import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class DisturbInfo {
    public static final int ANGLE_CHANGE = 4;
    public static final int CAMERA_CHANGE = 5;
    public static final int CCM_CHANGE = 12;
    public static final int CHARGE_CHANGE = 8;
    public static final int ENTER_MAP = 1;
    public static final int FOLD_CHANGED = 3;
    public static final int HOLSTER_CHANGE = 7;
    public static final int KEY_CHANGE = 10;
    public static final int MAG_CHANGED = 2;
    public static final int MOTOR_CHANGE = 11;
    public static final int NAVIGATION_CHANGE = 6;
    public static final int PLACE_CHANGE = 9;
    private static String TAG = "DisturbInfo";

    public class GpsSpeed {
        public int realTime = -1;
        public float speed = 0.0f;

        public GpsSpeed() {
        }
    }

    public class MapEnterInfo {
        public String enterTime;
        public String exitTime;
        public int maxMagIntensity;
        public String pkg;
        public int type;

        public MapEnterInfo() {
            this.pkg = "";
            this.type = -1;
            this.enterTime = "0";
            this.exitTime = "0";
            this.maxMagIntensity = 0;
        }

        public MapEnterInfo(MapEnterInfo info) {
            this.pkg = info.pkg;
            this.type = info.type;
            this.enterTime = info.enterTime;
            this.exitTime = info.exitTime;
            this.maxMagIntensity = info.maxMagIntensity;
        }

        public String toString() {
            return this.pkg + "_" + this.type + "_" + this.enterTime + "_" + this.exitTime + "_" + this.maxMagIntensity;
        }
    }

    public class UseMapStatusInfo {
        public int accuracy;
        public int angle;
        public int cameraForm;
        public int ccm;
        public String changeTime;
        public int charge;
        public int fold;
        public int foldingForm;
        public int formChange;
        public String gravity;
        public int hasHolster;
        public int holsterHall;
        public int key;
        public int magIntensity;
        public int motor;
        public int navigation;
        public int place;
        public int reason;
        public float speed;
        public String temprature;

        public UseMapStatusInfo() {
            this.changeTime = "-1";
            this.reason = -1;
            this.magIntensity = -1;
            this.accuracy = 0;
            this.navigation = 0;
            this.speed = 0.0f;
            this.temprature = "0";
            this.foldingForm = 0;
            this.formChange = 0;
            this.cameraForm = 0;
            this.gravity = "-1_-1_-1";
            this.hasHolster = 0;
            this.fold = -1;
            this.holsterHall = -1;
            this.angle = -1;
            this.charge = 0;
            this.motor = 0;
            this.key = -1;
            this.ccm = 0;
            this.place = 0;
        }

        public UseMapStatusInfo(UseMapStatusInfo info) {
            this.changeTime = info.changeTime;
            this.reason = info.reason;
            this.magIntensity = info.magIntensity;
            this.accuracy = info.accuracy;
            this.navigation = info.navigation;
            this.speed = info.speed;
            this.temprature = info.temprature;
            this.foldingForm = info.foldingForm;
            this.formChange = info.formChange;
            this.cameraForm = info.cameraForm;
            this.gravity = info.gravity;
            this.hasHolster = info.hasHolster;
            this.fold = info.fold;
            this.holsterHall = info.holsterHall;
            this.angle = info.angle;
            this.charge = info.charge;
            this.motor = info.motor;
            this.key = info.key;
            this.ccm = info.ccm;
            this.place = info.place;
        }

        public String toString() {
            return this.changeTime + "_" + this.reason + "_" + this.magIntensity + "_" + this.accuracy + "_" + this.navigation + "_" + this.speed + "_" + this.temprature + "_" + this.foldingForm + "_" + this.formChange + "_" + this.cameraForm + "_" + this.gravity + "_" + this.hasHolster + "_" + this.fold + "_" + this.holsterHall + "_" + this.angle + "_" + this.charge + "_" + this.motor + "_" + this.key + "_" + this.ccm + "_" + this.place;
        }
    }

    public static ConcurrentHashMap<String, String> jsonStringToMap(String jsonStr) throws JSONException {
        ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();
        try {
            JSONObject jObject = new JSONObject(jsonStr);
            Iterator<?> keys = jObject.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                String exitTime = key.split("_")[3];
                if (!exitTime.equals("0")) {
                    String value = jObject.getString(key);
                    map.put(key, value);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "error to jsonStringToMap " + e);
        }
        return map;
    }

    public static ConcurrentHashMap<String, ArrayList<String>> jsonStringToMapList(String jsonStr) throws JSONException {
        ConcurrentHashMap<String, ArrayList<String>> map = new ConcurrentHashMap<>();
        try {
            JSONObject jObject = new JSONObject(jsonStr);
            Iterator<?> keys = jObject.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                String exitTime = key.split("_")[3];
                if (!exitTime.equals("0")) {
                    String value = jObject.getString(key);
                    ArrayList<String> result = new ArrayList<>(Arrays.asList(value.replace("[", "").replace("]", "").replace("\"", "").split(",")));
                    map.put(key, result);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "error to jsonStringToMapList " + e);
        }
        return map;
    }
}
