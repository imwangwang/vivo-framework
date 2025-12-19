package com.vivo.sensor.common;

import android.util.SparseDoubleArray;
import java.util.ArrayList;
import java.util.Vector;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ParseJsonUtil {
    private static final String TAG = "ParseJsonUtil";

    public static JSONObject parseJsonObj(String path) {
        try {
            String jsonData = JsonObjectOperate.readJson(path);
            if (jsonData == null) {
                SElog.i(TAG, path + " is null! return!");
                return null;
            }
            return new JSONObject(jsonData);
        } catch (Exception e) {
            SElog.i(TAG, "parseJsonObj fail. path = " + path + "; exception = " + e);
            return null;
        }
    }

    public static JSONArray parseJsonArray(String path) {
        try {
            String jsonData = JsonObjectOperate.readJson(path);
            if (jsonData == null) {
                SElog.i(TAG, path + " is null! return!");
                return null;
            }
            return new JSONArray(jsonData);
        } catch (Exception e) {
            SElog.i(TAG, "parseJsonArray fail. path = " + path + "; exception = " + e);
            return null;
        }
    }

    public static int getKeyInt(JSONObject json, String name) {
        try {
            if (!json.has(name)) {
                return -1;
            }
            return json.getInt(name);
        } catch (Exception e) {
            SElog.i(TAG, "getKeyInt failed: " + e);
            return -1;
        }
    }

    public static int getKeyInt(JSONObject json, String name, int default_value) {
        try {
            if (json.has(name)) {
                return json.getInt(name);
            }
            return default_value;
        } catch (Exception e) {
            SElog.i(TAG, "getKeyInt failed: " + e);
            return default_value;
        }
    }

    public static double getKeyDouble(JSONObject json, String name) {
        try {
            if (!json.has(name)) {
                return -1.0d;
            }
            return json.getDouble(name);
        } catch (Exception e) {
            SElog.i(TAG, "getKeyDouble failed: " + e);
            return -1.0d;
        }
    }

    public static void getInts(JSONObject json, String name, ArrayList<Integer> list) {
        JSONArray array;
        try {
            if (!json.has(name) || (array = json.getJSONArray(name)) == null) {
                return;
            }
            for (int i = 0; i < array.length(); i++) {
                list.add(Integer.valueOf(array.getInt(i)));
            }
        } catch (Exception e) {
            SElog.i(TAG, "getInts: " + name + " failed: " + e);
        }
    }

    public static void getInts(JSONObject json, String name, Vector<Integer> list) {
        JSONArray array;
        try {
            if (!json.has(name) || (array = json.getJSONArray(name)) == null) {
                return;
            }
            for (int i = 0; i < array.length(); i++) {
                list.add(Integer.valueOf(array.getInt(i)));
            }
        } catch (Exception e) {
            SElog.i(TAG, "getInts: " + name + " failed: " + e);
        }
    }

    public static void getFloats(JSONObject json, String name, Vector<Float> list) {
        JSONArray array;
        try {
            if (!json.has(name) || (array = json.getJSONArray(name)) == null) {
                return;
            }
            for (int i = 0; i < array.length(); i++) {
                list.add(Float.valueOf((float) array.getDouble(i)));
            }
        } catch (Exception e) {
            SElog.i(TAG, "getFloats: " + name + " failed: " + e);
        }
    }

    public static void getInts(JSONObject json, String name1, String name2, Vector<Integer> list) {
        JSONObject jsonObj;
        JSONArray array;
        try {
            if (!json.has(name1) || (jsonObj = json.getJSONObject(name1)) == null || !jsonObj.has(name2) || (array = jsonObj.getJSONArray(name2)) == null) {
                return;
            }
            for (int i = 0; i < array.length(); i++) {
                list.add(Integer.valueOf(array.getInt(i)));
            }
        } catch (Exception e) {
            SElog.i(TAG, "getInts: " + name1 + " , " + name2 + " failed: " + e);
        }
    }

    public static void getColInts(JSONObject json, String name, int col, ArrayList<Integer> list) {
        JSONArray array;
        try {
            if (json.has(name) && (array = json.getJSONArray(name)) != null && array.getJSONArray(0).length() >= col) {
                for (int i = 0; i < array.length(); i++) {
                    list.add(Integer.valueOf(array.getJSONArray(i).getInt(col - 1)));
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "getColInts: " + name + " failed: " + e);
        }
    }

    public static void getColFloats(JSONObject json, String name, int col, ArrayList<Float> list) throws JSONException {
        JSONArray array;
        try {
            if (json.has(name) && (array = json.getJSONArray(name)) != null && array.getJSONArray(0).length() >= col) {
                for (int i = 0; i < array.length(); i++) {
                    double value = array.getJSONArray(i).getDouble(col - 1);
                    list.add(Float.valueOf((float) value));
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "getColFloats: " + name + " failed: " + e);
        }
    }

    public static void getDoubles(JSONObject json, String name1, String name2, Vector<Double> list) {
        JSONObject jsonObj;
        JSONArray array;
        try {
            if (!json.has(name1) || (jsonObj = json.getJSONObject(name1)) == null || !jsonObj.has(name2) || (array = jsonObj.getJSONArray(name2)) == null) {
                return;
            }
            for (int i = 0; i < array.length(); i++) {
                list.add(Double.valueOf(array.getDouble(i)));
            }
        } catch (Exception e) {
            SElog.i(TAG, "getDoubles: " + name1 + " , " + name2 + " failed: " + e);
        }
    }

    public static void getVector(JSONObject json, String name, ArrayList<Vector> list) {
        JSONArray array;
        try {
            if (!json.has(name) || (array = json.getJSONArray(name)) == null) {
                return;
            }
            Vector<Double> temp = new Vector<>(2);
            for (int i = 0; i < array.length(); i++) {
                temp.add(Double.valueOf(array.getDouble(i)));
            }
            int i2 = temp.size();
            if (i2 > 0) {
                list.add(temp);
            }
        } catch (Exception e) {
            SElog.i(TAG, "getVector: " + name + " failed: " + e);
        }
    }

    public static void getVectors(JSONObject json, String name, ArrayList<Vector> list) throws JSONException {
        JSONArray array1;
        try {
            if (!json.has(name) || (array1 = json.getJSONArray(name)) == null) {
                return;
            }
            for (int i = 0; i < array1.length(); i++) {
                JSONArray array2 = array1.getJSONArray(i);
                Vector<Double> temp = new Vector<>(2);
                for (int j = 0; j < array2.length(); j++) {
                    temp.add(Double.valueOf(array2.getDouble(j)));
                }
                int j2 = temp.size();
                if (j2 > 0) {
                    list.add(temp);
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "getVectors: " + name + " failed: " + e);
        }
    }

    public static void getMap(JSONObject json, String name, SparseDoubleArray map) {
        JSONArray array1;
        JSONArray array2;
        try {
            if (!json.has(name) || (array1 = json.getJSONArray(name)) == null) {
                return;
            }
            for (int i = 0; i < array1.length() && (array2 = array1.getJSONArray(i)) != null; i++) {
                map.put(array2.getInt(0), array2.getDouble(1));
            }
        } catch (Exception e) {
            SElog.i(TAG, "getMap: " + name + " failed: " + e);
        }
    }

    public static void getArrayDoubleLists(JSONObject json, String name, ArrayList<ArrayList<Double>> list) throws JSONException {
        JSONArray array1;
        try {
            if (!json.has(name) || (array1 = json.getJSONArray(name)) == null) {
                return;
            }
            for (int i = 0; i < array1.length(); i++) {
                JSONArray array2 = array1.getJSONArray(i);
                ArrayList<Double> temp = new ArrayList<>();
                for (int j = 0; j < array2.length(); j++) {
                    temp.add(Double.valueOf(array2.getDouble(j)));
                }
                int j2 = temp.size();
                if (j2 > 0) {
                    list.add(temp);
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "getArrayDoubleLists: " + name + " failed: " + e);
        }
    }

    public static void getStringVectors(JSONObject json, String name, ArrayList<Vector<String>> list) throws JSONException {
        JSONArray array1;
        try {
            if (!json.has(name) || (array1 = json.getJSONArray(name)) == null) {
                return;
            }
            for (int i = 0; i < array1.length(); i++) {
                JSONArray array2 = array1.getJSONArray(i);
                Vector<String> temp = new Vector<>(2);
                for (int j = 0; j < array2.length(); j++) {
                    temp.add(array2.getString(j));
                }
                int j2 = temp.size();
                if (j2 > 0) {
                    list.add(temp);
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "getVectors: " + name + " failed: " + e);
        }
    }
}
