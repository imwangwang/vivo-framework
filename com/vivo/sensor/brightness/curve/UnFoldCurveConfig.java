package com.vivo.sensor.brightness.curve;

import android.util.FtFeature;
import android.util.SparseDoubleArray;
import com.android.internal.telephony.VivoRILConstants;
import com.vivo.common.utils.VLog;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.UnFoldRootConfig;
import java.util.ArrayList;
import java.util.Vector;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class UnFoldCurveConfig {
    private static final String TAG = "UnFoldBrightConfig";
    private static float[] mRealLcmNitList;
    private static final boolean mSupportUnifiedMapping = FtFeature.isFeatureSupport("vivo.software.brightness.unified_mapping");
    private static int maxAlgoBrightness = -1;
    private static boolean mSupportNit = false;
    private static boolean mNormalJson = true;
    private static int minLcmBrightness = 10;
    private static ArrayList<Integer> lcmMapAlgo = new ArrayList<>();
    private static ArrayList<Float> lcmMapAlgoFloat = new ArrayList<>();
    private static ArrayList<Integer> lcmMapAlgoVico = new ArrayList<>();
    private static ArrayList<Float> lcmMapAlgoVicoFloat = new ArrayList<>();
    private static ArrayList<Integer> m255MapAlgo = new ArrayList<>();
    private static SparseDoubleArray lcmMapNit = new SparseDoubleArray();
    private static ArrayList<Integer> lcmMapNitKeys = new ArrayList<>();
    private static ArrayList<Double> lcmMapNitValues = new ArrayList<>();
    private static ArrayList<Vector> algoMapLcm = new ArrayList<>();
    private static ArrayList<Vector> algoMapLcmVico = new ArrayList<>();
    private static ArrayList<Vector> algoMap255 = new ArrayList<>();
    private static Vector<Integer> algoMapLcmSecPoint = new Vector<>(15);
    private static Vector<Integer> algoMapLcmSecPointVico = new Vector<>(15);
    private static Vector<Integer> algoMap255SecPoint = new Vector<>(15);
    private static Vector<Integer> mMinLevel = new Vector<>(15);
    private static double mSmoothThresholdNit = 0.0d;

    static {
        parseUnfoldCurveJson();
    }

    public static int algoFloat2AlgoInt(float algo) {
        if (mNormalJson) {
            return (int) (maxAlgoBrightness() * algo);
        }
        return 500;
    }

    public static int algo2Lcm(float algo) {
        if (mNormalJson) {
            return algo <= 0.0f ? (int) algo : algo2LcmMulti(maxAlgoBrightness() * algo);
        }
        return 500;
    }

    public static int algoInt2Lcm(int algo) {
        if (mNormalJson) {
            return algo2LcmMulti(algo);
        }
        return 500;
    }

    private static int algo2LcmMulti(float algo) {
        if (lcmMapAlgoFloat.isEmpty()) {
            algo = (int) algo;
        }
        boolean isVico = BrightnessInfo.getVicoBrightness();
        int lcm = CurveConfig.calcLevelFromAlgo(isVico ? algoMapLcmVico : algoMapLcm, isVico ? algoMapLcmSecPointVico : algoMapLcmSecPoint, algo);
        if (lcm > BrightnessConfig.maxLcmBrightness(1) || lcm == -1) {
            lcm = BrightnessConfig.maxLcmBrightness(1);
        }
        if (lcm < minLcmBrightness && minLcmBrightness > 0) {
            return minLcmBrightness;
        }
        return lcm;
    }

    public static int getMinBrightnessLevel(int pos) {
        if (pos < 0) {
            return -1;
        }
        if (!mNormalJson) {
            return 500;
        }
        int lcm = 0;
        try {
            if (pos > mMinLevel.size() - 1) {
                lcm = mMinLevel.get(mMinLevel.size() - 1).intValue();
            } else {
                lcm = mMinLevel.get(pos).intValue();
            }
        } catch (Exception e) {
            SElog.i(TAG, "getMinBrightnessLevel failed = " + e);
        }
        return lcm2AlgoInt(lcm);
    }

    public static float lcm2Algo(int lcm) {
        if (mNormalJson) {
            return lcm2AlgoMulti(lcm);
        }
        return 500.0f;
    }

    private static float lcm2AlgoMulti(int lcm) {
        if (!lcmMapAlgoFloat.isEmpty()) {
            return lcm2AlgoFloat(lcm);
        }
        int algoInt = lcm2AlgoInt(lcm);
        if (algoInt / maxAlgoBrightness() > 1.0f) {
            return 1.0f;
        }
        return algoInt / maxAlgoBrightness();
    }

    private static int lcm2AlgoInt(int lcm) {
        if (lcm <= 0) {
            return 0;
        }
        try {
            if (lcm > BrightnessConfig.maxLcmBrightness(1)) {
                return maxAlgoBrightness();
            }
            return ((!BrightnessInfo.getVicoBrightness() || lcmMapAlgoVico.size() <= 1) ? lcmMapAlgo.get(lcm - 1) : lcmMapAlgoVico.get(lcm - 1)).intValue();
        } catch (Exception e) {
            SElog.i(TAG, "lcm2AlgoInt failed = " + e);
            return maxAlgoBrightness();
        }
    }

    private static float lcm2AlgoFloat(int lcm) {
        if (lcm <= 0) {
            return 0.0f;
        }
        try {
            if (lcm > BrightnessConfig.maxLcmBrightness(1)) {
                return 1.0f;
            }
            float algoFloat = ((!BrightnessInfo.getVicoBrightness() || lcmMapAlgoVicoFloat.size() <= 1) ? lcmMapAlgoFloat.get(lcm - 1) : lcmMapAlgoVicoFloat.get(lcm - 1)).floatValue();
            if (algoFloat / maxAlgoBrightness() > 1.0f) {
                return 1.0f;
            }
            return algoFloat / maxAlgoBrightness();
        } catch (Exception e) {
            SElog.i(TAG, "lcm2AlgoInt failed = " + e);
            return 1.0f;
        }
    }

    private static float lcm2Algo255(int lcm) {
        if (lcm < 0) {
            return 0.0f;
        }
        return lcm / BrightnessConfig.maxLcmBrightness(1);
    }

    public static int maxAlgoBrightness() {
        ArrayList<Integer> arrayList;
        ArrayList<Integer> arrayList2;
        if (!mNormalJson) {
            return VivoRILConstants.RIL_REQUEST_SET_PHB_MEM_STORAGE;
        }
        if (maxAlgoBrightness == -1) {
            if (!BrightnessInfo.getVicoBrightness() || lcmMapAlgoVico.size() <= 1) {
                arrayList = lcmMapAlgo;
                arrayList2 = lcmMapAlgo;
            } else {
                arrayList = lcmMapAlgoVico;
                arrayList2 = lcmMapAlgoVico;
            }
            maxAlgoBrightness = arrayList.get(arrayList2.size() - 1).intValue();
        }
        return maxAlgoBrightness;
    }

    public static boolean supportNit() {
        return mSupportNit;
    }

    public static double algoInt2Nit(int algo) {
        return lcm2nit(algoInt2Lcm(algo));
    }

    public static int nit2algoInt(double nit) {
        return lcm2AlgoInt(nit2Lcm(nit));
    }

    public static double algoFloat2Nit(float algoFloat) {
        return algoInt2Nit(algoFloat2AlgoInt(algoFloat));
    }

    public static double lcm2nit(int lcm) {
        try {
            if (!mSupportNit) {
                return -1.0d;
            }
            if (lcm <= 0) {
                return 0.0d;
            }
            double nitValue = lcmMapNit.get(Math.min(Math.max(0, lcm), BrightnessConfig.maxLcmBrightness(1)));
            return nitValue;
        } catch (Exception e) {
            SElog.i(TAG, "lcm2nit map failed = " + e);
            return 0.10000000149011612d;
        }
    }

    public static int nit2Lcm(double nit) {
        if (nit <= 0.0d) {
            return 0;
        }
        float lcm = -1.0f;
        if (!mSupportNit) {
            return (int) (-1.0f);
        }
        try {
            int length = lcmMapNitValues.size();
            if (nit < lcmMapNitValues.get(0).doubleValue()) {
                lcm = lcmMapNitKeys.get(0).intValue();
            } else if (nit >= lcmMapNitValues.get(length - 1).doubleValue() || Math.abs(nit - lcmMapNitValues.get(length - 1).doubleValue()) < 0.01d) {
                lcm = lcmMapNitKeys.get(length - 1).intValue();
            } else {
                int start = 0;
                int end = length - 1;
                while (end - start > 1) {
                    int middle = ((end - start) / 2) + start;
                    if (nit > lcmMapNitValues.get(middle).doubleValue()) {
                        start = middle;
                    } else {
                        end = middle;
                    }
                }
                if (start != end) {
                    double delta1 = Math.abs(nit - lcmMapNitValues.get(start).doubleValue());
                    double delta2 = Math.abs(nit - lcmMapNitValues.get(end).doubleValue());
                    lcm = (delta1 > delta2 ? lcmMapNitKeys.get(end) : lcmMapNitKeys.get(start)).intValue();
                } else {
                    lcm = lcmMapNitKeys.get(start).intValue();
                }
            }
            if (lcm < mMinLevel.get(0).intValue()) {
                lcm = mMinLevel.get(0).intValue();
            }
        } catch (Exception e) {
            SElog.i(TAG, "calcLevelFromAlgo failed = " + e);
        }
        if (BrightnessConfig.maxLcmBrightness(1) - lcm < 1 / BrightnessConfig.maxLcmBrightness(1)) {
            lcm = BrightnessConfig.maxLcmBrightness(1);
        }
        return (int) lcm;
    }

    public static int algoMap255(float algo) {
        if (!mNormalJson) {
            return 500;
        }
        int br = (int) (maxAlgoBrightness() * algo);
        return algoMap255Multi(br);
    }

    public static int algoMap255Multi(int algo) {
        int br = CurveConfig.calcLevelFromAlgo(algoMap255, algoMap255SecPoint, algo);
        return Math.max(0, Math.min(br, 255));
    }

    public static float m255MapAlgo(int br) {
        if (!mNormalJson) {
            return 500.0f;
        }
        if (br <= 0) {
            return br;
        }
        return m255MapAlgo.get(Math.max(1, Math.min(br, 255)) - 1).intValue() / maxAlgoBrightness();
    }

    public static float nit2NitFloat(double nit) {
        if (mSupportUnifiedMapping) {
            if (mRealLcmNitList == null) {
                return 0.5f;
            }
            int len = mRealLcmNitList.length;
            if (len > 0) {
                return (float) (nit / mRealLcmNitList[len - 1]);
            }
            return -1.0f;
        }
        try {
            return (float) (nit / lcmMapNitValues.get(lcmMapNitValues.size() - 1).doubleValue());
        } catch (Exception e) {
            SElog.i(TAG, "nit2nitFloat failed = " + e);
            return -1.0f;
        }
    }

    public static double nitFloat2Nit(float nit) {
        if (mSupportUnifiedMapping) {
            if (mRealLcmNitList == null) {
                return 100.0d;
            }
            int len = mRealLcmNitList.length;
            if (len > 0) {
                return mRealLcmNitList[len - 1] * nit;
            }
            return -1.0d;
        }
        try {
            return nit * lcmMapNitValues.get(lcmMapNitValues.size() - 1).doubleValue();
        } catch (Exception e) {
            SElog.i(TAG, "nitFloat2nit failed = " + e);
            return -1.0d;
        }
    }

    public static float nitFloat2Algo(float nit) {
        return lcm2Algo(nit2Lcm(nitFloat2Nit(nit)));
    }

    public static void setRealLcmNitList(float[] realLcmNitList) {
        int len = realLcmNitList.length;
        if (len > 0) {
            SElog.i(TAG, "setRealLcmNitList max = " + realLcmNitList[len - 1] + " len " + len);
            mRealLcmNitList = new float[len];
            for (int index = 0; index < len; index++) {
                mRealLcmNitList[index] = realLcmNitList[index];
                if (index == 0 || index == len - 1) {
                    SElog.i(TAG, "setRealLcmNitList = " + index + "; value = " + realLcmNitList[index]);
                }
            }
        }
    }

    public static boolean isRealLcmNitListExist() {
        return mRealLcmNitList != null;
    }

    public static void setSmoothThresholdNit(double nit) {
        mSmoothThresholdNit = nit;
    }

    public static float nit2LcmFloat(double nit) {
        if (mSupportUnifiedMapping) {
            if (mRealLcmNitList == null) {
                return 0.5f;
            }
            int len = mRealLcmNitList.length;
            if (len <= 0) {
                return -1.0f;
            }
            if (nit < mRealLcmNitList[0]) {
                return 0.0f;
            }
            if (nit > mRealLcmNitList[len - 1]) {
                return 1.0f;
            }
            int start = 0;
            int end = len - 1;
            while (end - start > 1) {
                int middle = ((end - start) / 2) + start;
                if (nit > mRealLcmNitList[middle]) {
                    start = middle;
                } else {
                    end = middle;
                }
            }
            if (len == 1) {
                return 1.0f;
            }
            if (start != end) {
                double delta1 = Math.abs(nit - mRealLcmNitList[start]);
                double delta2 = Math.abs(nit - mRealLcmNitList[end]);
                if (nit >= mSmoothThresholdNit || nit <= 0.0d) {
                    return (delta1 > delta2 ? end : start) / (len - 1);
                }
                return end / (len - 1);
            }
            return start / (len - 1);
        }
        return -1.0f;
    }

    public static double lcmFloat2Nit(float lcmFloat) {
        if (mSupportUnifiedMapping) {
            if (mRealLcmNitList == null) {
                return 100.0d;
            }
            int len = mRealLcmNitList.length;
            if (len > 0) {
                int lcm = (int) ((len - 1) * lcmFloat);
                if (lcm < 0) {
                    return mRealLcmNitList[0];
                }
                if (lcm > len - 1) {
                    return mRealLcmNitList[len - 1];
                }
                return mRealLcmNitList[lcm];
            }
            return -1.0d;
        }
        return -1.0d;
    }

    public static int nit2RealLcm(double nit) {
        if (mSupportUnifiedMapping) {
            if (mRealLcmNitList == null) {
                return 500;
            }
            return (int) (nit2LcmFloat(nit) * (mRealLcmNitList.length - 1));
        }
        return -1;
    }

    public static double realLcm2Nit(int lcm) {
        if (mSupportUnifiedMapping) {
            if (mRealLcmNitList == null) {
                return 100.0d;
            }
            int len = mRealLcmNitList.length;
            if (len > 0) {
                if (lcm < 0) {
                    return mRealLcmNitList[0];
                }
                if (lcm > len - 1) {
                    return mRealLcmNitList[len - 1];
                }
                return mRealLcmNitList[lcm];
            }
            return -1.0d;
        }
        return -1.0d;
    }

    public static boolean isSmoothNit(double nit) {
        return nit < mSmoothThresholdNit;
    }

    public static float getMaxNormalNitFloat() {
        if (mSupportUnifiedMapping) {
            if (mRealLcmNitList == null) {
                return 0.5f;
            }
            return ((float) lcmMapNit.get(BrightnessConfig.maxLcmBrightness(1))) / mRealLcmNitList[mRealLcmNitList.length - 1];
        }
        return -1.0f;
    }

    private static void parseUnfoldCurveJson() throws JSONException {
        String lcmPath = UnFoldRootConfig.getLcmMapAlgoPathUnFold();
        String m255Path = UnFoldRootConfig.get255MapAlgoPathUnFold();
        String nitPath = UnFoldRootConfig.getLcmMapNitPathUnFold();
        String lcmPathVico = UnFoldRootConfig.getLcmMapAlgoVicoPathUnFold();
        UnFoldRootConfig.getIndependentBrightnessCurvePath();
        JSONObject lcmJson = ParseJsonUtil.parseJsonObj(lcmPath);
        JSONObject m255Json = ParseJsonUtil.parseJsonObj(m255Path);
        JSONObject nitJson = ParseJsonUtil.parseJsonObj(nitPath);
        JSONObject lcmJsonVico = ParseJsonUtil.parseJsonObj(lcmPathVico);
        boolean supportVico = isVicoExist(lcmJsonVico);
        parseLcmAlgo(lcmJson);
        if (supportVico) {
            parseLcmAlgoVico(lcmJsonVico);
        }
        parse255Algo(m255Json);
        parseLcmNit(nitJson);
        if (algoMapLcm.size() < 2 && BrightnessConfig.isMultilevel()) {
            mNormalJson = false;
        }
        VLog.i(TAG, "algoMapLcmSecPoint = " + algoMapLcmSecPoint + "; algoMapLcmSecPointVico = " + algoMapLcmSecPointVico + "; algoMapLcm = " + algoMapLcm + "; mMinLevel = " + mMinLevel + "; algoMap255Sec = " + algoMap255SecPoint + "; mNormalJson = " + mNormalJson + "; supportVico = " + supportVico);
        if (mSupportNit) {
            VLog.i(TAG, "lcmMapNitKeys = " + lcmMapNitKeys + "; lcmMapNitValues = " + lcmMapNitValues);
        }
    }

    private static boolean isVicoExist(JSONObject lcmVicoJson) {
        if (lcmVicoJson != null) {
            BrightnessInfo.setSupportVico(true);
            return true;
        }
        return false;
    }

    private static void parseLcmAlgo(JSONObject json) throws JSONException {
        CurveJsonParser.parseLcmMapAlgo(json, "LcmMapAlgoBrLevel", lcmMapAlgo, lcmMapAlgoFloat);
        CurveJsonParser.parseAlgoMapLcmSecArray(json, "AlgoMapLcmBrLevel", algoMapLcm);
        CurveJsonParser.parseAlgoMapLcmSecPoint(json, "AlgoMapLcmBrLevel", "sectionkeypoint", algoMapLcmSecPoint);
        algoMapLcmSecPoint.add(16383);
        CurveJsonParser.parseMinLevel(json, "minBrightnessLevel", mMinLevel);
        if (mMinLevel.size() > 0) {
            minLcmBrightness = mMinLevel.get(0).intValue();
        } else {
            minLcmBrightness = -1;
        }
    }

    private static void parseLcmAlgoVico(JSONObject json) throws JSONException {
        CurveJsonParser.parseLcmMapAlgo(json, "LcmMapAlgoBrLevel", lcmMapAlgoVico, lcmMapAlgoVicoFloat);
        CurveJsonParser.parseAlgoMapLcmSecArray(json, "AlgoMapLcmBrLevel", algoMapLcmVico);
        CurveJsonParser.parseAlgoMapLcmSecPoint(json, "AlgoMapLcmBrLevel", "sectionkeypoint", algoMapLcmSecPointVico);
        algoMapLcmSecPointVico.add(16383);
    }

    private static void parse255Algo(JSONObject json) {
        CurveJsonParser.parse255MapAlgo(json, "LcmMapAlgoBrLevel", m255MapAlgo);
        CurveJsonParser.parseAlgoMap255SecArray(json, "AlgoMap255BrLevel", algoMap255);
        CurveJsonParser.parseAlgoMap255SecPoint(json, "AlgoMap255BrLevel", "sectionkeypoint", algoMap255SecPoint);
        algoMap255SecPoint.add(16383);
    }

    private static void parseLcmNit(JSONObject json) throws JSONException {
        CurveJsonParser.parseLcmMapNit(json, "LcmMapNit", lcmMapNit);
        mSupportNit = CurveJsonParser.parseNitMapLcm(lcmMapNit, lcmMapNitKeys, lcmMapNitValues);
    }
}
