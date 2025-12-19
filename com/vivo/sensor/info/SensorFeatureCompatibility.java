package com.vivo.sensor.info;

import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SensorFeatureCompatibility {
    private static final String FEATURE_SENSOR_COMPATIBILITY = "FeatureSensorCompatibility";
    private static final String JSON_PROPERTY_REGULAR = "regular";
    private static final String JSON_PROPERTY_SENSOR = "sensor";
    private static final String TAG = "SensorFeature";
    private static HashMap<String, String[]> sSensorFeatureMap = new HashMap<>();

    static {
        parseSensorFeature();
    }

    public static ArrayList<String> getUnsupportedSensorFeature(String boardVersion) {
        ArrayList<String> sensors = new ArrayList<>();
        for (String sensor : sSensorFeatureMap.keySet()) {
            String[] regulars = sSensorFeatureMap.get(sensor);
            boolean isMatch = false;
            int length = regulars.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    break;
                }
                String regular = regulars[i];
                Pattern pattern = Pattern.compile(regular);
                Matcher matcher = pattern.matcher(boardVersion);
                if (!matcher.matches()) {
                    i++;
                } else {
                    isMatch = true;
                    break;
                }
            }
            if (!isMatch) {
                sensors.add(sensor);
            }
        }
        SElog.d(TAG, "unsupported sensor feature -> " + sensors);
        return sensors;
    }

    private static void parseSensorFeature() throws JSONException {
        try {
            String path = RootConfig.getFeatureSensorPath();
            JSONArray array = ParseJsonUtil.parseJsonArray(path);
            if (array != null && array.length() != 0) {
                for (int i = 0; i < array.length(); i++) {
                    JSONObject object = array.getJSONObject(i);
                    if (object.has(JSON_PROPERTY_SENSOR) && object.has(JSON_PROPERTY_REGULAR)) {
                        String sensor = object.getString(JSON_PROPERTY_SENSOR);
                        JSONArray regularArray = object.getJSONArray(JSON_PROPERTY_REGULAR);
                        String[] regulars = new String[regularArray.length()];
                        for (int j = 0; j < regularArray.length(); j++) {
                            regulars[j] = regularArray.getString(j);
                            SElog.d(TAG, "sensor: " + sensor + " regular -> " + regulars[j]);
                        }
                        sSensorFeatureMap.put(sensor, regulars);
                    }
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "parseSensorFeature failed: " + e);
        }
    }
}
