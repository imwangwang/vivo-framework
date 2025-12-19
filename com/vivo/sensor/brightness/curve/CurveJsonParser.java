package com.vivo.sensor.brightness.curve;

import android.util.SparseDoubleArray;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class CurveJsonParser {
    private static final String TAG = "BrightConfig";
    static HashMap<Integer, String> section = new HashMap<Integer, String>() { // from class: com.vivo.sensor.brightness.curve.CurveJsonParser.1
        {
            put(1, "sectionone");
            put(2, "sectiontwo");
            put(3, "sectionthree");
            put(4, "sectionfour");
            put(5, "sectionfive");
            put(6, "sectionsix");
            put(7, "sectionseven");
            put(8, "sectioneight");
            put(9, "sectionnight");
            put(10, "sectionten");
            put(11, "sectioneleven");
            put(12, "sectiontwelve");
            put(13, "sectionthirteen");
            put(14, "sectionfourteen");
            put(15, "sectionfifteen");
            put(16, "sectionsixteen");
            put(17, "sectionseventeen");
            put(18, "sectioneightteen");
            put(19, "sectionnightteen");
            put(20, "sectiontwenty");
            put(21, "sectiontwentyone");
            put(22, "sectiontwentytwo");
            put(23, "sectiontwentythree");
            put(24, "sectiontwentyfour");
            put(25, "sectiontwentyfive");
            put(26, "sectiontwentysix");
            put(27, "sectiontwentyseven");
            put(28, "sectiontwentyeight");
            put(29, "sectiontwentynine");
            put(30, "sectionthirty");
            put(31, "sectionthirtyone");
            put(32, "sectionthirtytwo");
            put(33, "sectionthirtythree");
            put(34, "sectionthirtyfour");
            put(35, "sectionthirtyfive");
        }
    };

    public static void parseLcmMapAlgo(JSONObject json, String name, ArrayList<Integer> listInt, ArrayList<Float> listFloat) throws JSONException {
        ParseJsonUtil.getColInts(json, name, 2, listInt);
        ParseJsonUtil.getColFloats(json, name, 3, listFloat);
    }

    public static void parseAlgoMapLcmSecArray(JSONObject json, String name, ArrayList<Vector> list) {
        parseSectionArray(json, name, list);
    }

    public static void parseAlgoMapLcmSecPoint(JSONObject json, String name1, String name2, Vector<Integer> list) {
        ParseJsonUtil.getInts(json, name1, name2, list);
    }

    public static void parseMinLevel(JSONObject json, String name, Vector<Integer> list) {
        ParseJsonUtil.getInts(json, name, list);
    }

    public static void parseLcmMapAlgoVico(JSONObject json, String name, ArrayList<Integer> list) {
        ParseJsonUtil.getColInts(json, name, 2, list);
    }

    public static void parseAlgoMapLcmSecArrayVico(JSONObject json, String name, ArrayList<Vector> list) {
        parseSectionArray(json, name, list);
    }

    public static void parseAlgoMapLcmSecPointVico(JSONObject json, String name1, String name2, Vector<Integer> list) {
        ParseJsonUtil.getInts(json, name1, name2, list);
    }

    public static void parseAplMapNitDre(JSONObject[] json, String name, ArrayList<Float>[] list) throws JSONException {
        for (int i = 0; i < list.length; i++) {
            ParseJsonUtil.getColFloats(json[i], name, 2, list[i]);
        }
    }

    public static void parseAplMapNitSecArrayDre(JSONObject[] json, String name, ArrayList<Vector>[] list) {
        for (int i = 0; i < 3; i++) {
            parseSectionArray(json[i], name, list[i]);
        }
    }

    public static void parseAplMapNitSecPointDre(JSONObject[] json, String name1, String name2, Vector<Integer>[] list) {
        for (int i = 0; i < 3; i++) {
            ParseJsonUtil.getInts(json[i], name1, name2, list[i]);
        }
    }

    public static void parse255MapAlgo(JSONObject json, String name, ArrayList<Integer> list) {
        ParseJsonUtil.getColInts(json, name, 2, list);
    }

    public static void parseAlgoMap255SecArray(JSONObject json, String name, ArrayList<Vector> list) {
        parseSectionArray(json, name, list);
    }

    public static void parseAlgoMap255SecPoint(JSONObject json, String name1, String name2, Vector<Integer> list) {
        ParseJsonUtil.getInts(json, name1, name2, list);
    }

    public static void parseLcmMapNit(JSONObject json, String name, SparseDoubleArray map) throws JSONException {
        JSONArray array;
        JSONArray arrayHead;
        try {
            if (!json.has(name) || (array = json.getJSONArray(name)) == null || (arrayHead = array.getJSONArray(0)) == null) {
                return;
            }
            int firstKey = arrayHead.getInt(0);
            while (firstKey != 0) {
                firstKey--;
                map.put(firstKey, 0.0d);
            }
            ParseJsonUtil.getMap(json, name, map);
        } catch (Exception e) {
            SElog.i(TAG, "getJsonArray: " + name + " failed: " + e);
        }
    }

    public static boolean parseNitMapLcm(SparseDoubleArray map, ArrayList<Integer> lcmArray, ArrayList<Double> nitArray) {
        if (map == null) {
            return false;
        }
        boolean supportNit = false;
        if (map.size() > 0) {
            supportNit = true;
            int length = map.size();
            for (int i = 0; i < length; i++) {
                insertToArrayOrderByAsc(Integer.valueOf(map.keyAt(i)), lcmArray);
                insertToArrayOrderByAsc(Double.valueOf(map.get(map.keyAt(i))), nitArray);
            }
        }
        return supportNit;
    }

    public static void parseRiderLux2Algo(JSONObject json, String luxSectionName, String lux2AlgoParams, ArrayList<Integer> riderLuxSection, ArrayList<ArrayList<Double>> riderLux2AlgoParams) throws JSONException {
        ParseJsonUtil.getInts(json, luxSectionName, riderLuxSection);
        ParseJsonUtil.getArrayDoubleLists(json, lux2AlgoParams, riderLux2AlgoParams);
    }

    public static void parseRiderAlgo2Lux(JSONObject json, String algoSectionName, String algo2LuxParams, ArrayList<Integer> riderAlgoSection, ArrayList<ArrayList<Double>> riderAlgo2LuxParams) throws JSONException {
        ParseJsonUtil.getInts(json, algoSectionName, riderAlgoSection);
        ParseJsonUtil.getArrayDoubleLists(json, algo2LuxParams, riderAlgo2LuxParams);
    }

    public static void parseRiderNitCurve(JSONObject json, String luxNitCurveName, ArrayList<ArrayList<Double>> riderLuxNitCurve) throws JSONException {
        ParseJsonUtil.getArrayDoubleLists(json, luxNitCurveName, riderLuxNitCurve);
    }

    private static void parseSectionArray(JSONObject json, String name, ArrayList<Vector> list) {
        JSONObject jsonObj;
        try {
            if (json.has(name) && (jsonObj = json.getJSONObject(name)) != null) {
                int i = 1;
                while (true) {
                    String sec = section.get(Integer.valueOf(i));
                    if (jsonObj.has(sec)) {
                        ParseJsonUtil.getVector(jsonObj, sec, list);
                        i++;
                    } else {
                        return;
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "parseSectionArray failed = " + e);
        }
    }

    private static <T extends Comparable> void insertToArrayOrderByAsc(T e, ArrayList<T> array) {
        if (array.size() == 0) {
            array.add(e);
            return;
        }
        int length = array.size();
        for (int i = length - 1; i >= 0; i--) {
            T t = array.get(i);
            int result = e.compareTo(t);
            if (result >= 0) {
                array.add(i + 1, e);
                return;
            } else {
                if (i == 0 && result < 0) {
                    array.add(0, e);
                    return;
                }
            }
        }
    }
}
