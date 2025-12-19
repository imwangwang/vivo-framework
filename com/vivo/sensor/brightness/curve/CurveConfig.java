package com.vivo.sensor.brightness.curve;

import android.util.FtFeature;
import android.util.SparseDoubleArray;
import com.android.internal.telephony.VivoRILConstants;
import com.vivo.common.utils.VLog;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import com.vivo.sensor.info.InfoManager;
import java.util.ArrayList;
import java.util.Vector;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class CurveConfig {
    private static final String TAG = "BrightConfig";
    private static float[] mRealLcmNitList;
    private static int maxAlgoBrightness = -1;
    private static boolean mSupportNit = false;
    private static boolean mNormalJson = true;
    private static int minLcmBrightness = 10;
    private static ArrayList<Integer> lcmMapAlgo = new ArrayList<>();
    private static ArrayList<Float> lcmMapAlgoFloat = new ArrayList<>();
    private static ArrayList<Integer> lcmMapAlgoVico = new ArrayList<>();
    private static ArrayList<Float> lcmMapAlgoVicoFloat = new ArrayList<>();
    private static ArrayList<Float>[] aplMapNitDre = {new ArrayList<>(), new ArrayList<>(), new ArrayList<>()};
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
    private static final boolean mSupportUnifiedMapping = FtFeature.isFeatureSupport("vivo.software.brightness.unified_mapping");
    private static double mSmoothThresholdNit = 0.0d;

    static {
        parseCurveJson();
    }

    public static int algoFloat2AlgoInt(float algo) {
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.algoFloat2AlgoInt(algo);
        }
        if (!mNormalJson) {
            return 500;
        }
        if (BrightnessConfig.isMultilevel()) {
            return (int) (maxAlgoBrightness() * algo);
        }
        int lcm = algo2Lcm(algo);
        int br = OldBacklightCurve.lcm2AlgoInt(lcm);
        int finalAlgo = m255MapAlgo.get(br - 1).intValue();
        return finalAlgo;
    }

    public static int m255Map2AlgoInt(int brightness) {
        if (brightness == 0) {
            return 0;
        }
        if (brightness > 255) {
            brightness = 255;
        }
        if (brightness < 1 || brightness - 1 >= m255MapAlgo.size() || m255MapAlgo == null) {
            return 0;
        }
        int newBrightness = m255MapAlgo.get(brightness - 1).intValue();
        return newBrightness;
    }

    public static int algo2Lcm(float algo) {
        return InfoManager.getDeviceState() > 0 ? UnFoldCurveConfig.algo2Lcm(algo) : algo2LcmInternal(algo);
    }

    public static int algo2Lcm(float algo, int deviceState) {
        return deviceState > 0 ? UnFoldCurveConfig.algo2Lcm(algo) : algo2LcmInternal(algo);
    }

    private static int algo2LcmInternal(float algo) {
        if (!mNormalJson) {
            return 500;
        }
        if (algo <= 0.0f) {
            return (int) algo;
        }
        if (BrightnessConfig.isMultilevel()) {
            return algoInt2LcmInternal(maxAlgoBrightness() * algo);
        }
        return OldBacklightCurve.algo2Lcm(algo);
    }

    public static int algoInt2Lcm(int algo) {
        return InfoManager.getDeviceState() > 0 ? UnFoldCurveConfig.algoInt2Lcm(algo) : algoInt2LcmInternal(algo);
    }

    public static int algoInt2Lcm(int algo, int deviceState) {
        return deviceState > 0 ? UnFoldCurveConfig.algoInt2Lcm(algo) : algoInt2LcmInternal(algo);
    }

    private static int algoInt2LcmInternal(float algo) {
        if (!mNormalJson) {
            return 500;
        }
        if (BrightnessConfig.isMultilevel()) {
            return algo2LcmMulti(algo);
        }
        return OldBacklightCurve.algoInt2Lcm((int) algo);
    }

    private static int algo2LcmMulti(float algo) {
        if (lcmMapAlgoFloat.isEmpty()) {
            algo = (int) algo;
        }
        boolean useVicoJson = (algoMapLcmVico.isEmpty() || algoMapLcmSecPointVico.isEmpty() || !BrightnessInfo.getVicoEnable() || BrightnessInfo.getFlipAndFoldedState() || !BrightnessInfo.isSupportVico()) ? false : true;
        int lcm = calcLevelFromAlgo(useVicoJson ? algoMapLcmVico : algoMapLcm, useVicoJson ? algoMapLcmSecPointVico : algoMapLcmSecPoint, algo);
        if (lcm > BrightnessConfig.maxLcmBrightness(0) || lcm == -1) {
            lcm = BrightnessConfig.maxLcmBrightness(0);
        }
        if (lcm < minLcmBrightness && minLcmBrightness > 0) {
            return minLcmBrightness;
        }
        return lcm;
    }

    public static double[] apl2NitDre(int apl, int apl2) {
        return apl2NitDre(apl, apl2, 0);
    }

    public static double[] apl2NitDre(int apl, int apl2, int drePolicy) {
        double[] nit = new double[3];
        switch (drePolicy) {
            case 0:
                nit[0] = aplMapNitDre[0].get(apl).floatValue();
                nit[1] = aplMapNitDre[1].get(apl).floatValue();
                nit[2] = aplMapNitDre[2].get(apl2).floatValue();
                break;
            case 1:
                if (aplMapNitDre.length == 9) {
                    nit[0] = aplMapNitDre[3].get(apl).floatValue();
                    nit[1] = aplMapNitDre[4].get(apl).floatValue();
                    nit[2] = aplMapNitDre[5].get(apl2).floatValue();
                    break;
                }
                break;
            case 2:
                if (aplMapNitDre.length == 9) {
                    nit[0] = aplMapNitDre[6].get(apl).floatValue();
                    nit[1] = aplMapNitDre[7].get(apl).floatValue();
                    nit[2] = aplMapNitDre[8].get(apl2).floatValue();
                    break;
                }
                break;
            default:
                nit[0] = aplMapNitDre[0].get(apl).floatValue();
                nit[1] = aplMapNitDre[1].get(apl).floatValue();
                nit[2] = aplMapNitDre[2].get(apl2).floatValue();
                break;
        }
        for (int i = 0; i < 3; i++) {
            if (nit[i] <= 0.0d || nit[i] > 10.0d) {
                nit[i] = 2.0d;
            }
        }
        return nit;
    }

    public static int calcLevelFromAlgo(ArrayList<Vector> list, Vector<Integer> secPoint, float algo) {
        for (int i = 0; i < secPoint.size(); i++) {
            try {
                if (algo <= secPoint.get(i).intValue()) {
                    Vector<Double> coef = list.get(i);
                    int brightness = (int) ((algo * coef.get(0).doubleValue()) + coef.get(1).doubleValue());
                    return brightness;
                }
            } catch (Exception e) {
                SElog.i(TAG, "calcLevelFromAlgo failed = " + e);
                return -1;
            }
        }
        return -1;
    }

    public static int getMinBrightnessLevel(int pos) {
        if (mMinLevel.size() == 0) {
            return 2;
        }
        if (pos < 0) {
            return -1;
        }
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.getMinBrightnessLevel(pos);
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
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.lcm2Algo(lcm);
        }
        if (!mNormalJson) {
            return 500.0f;
        }
        if (BrightnessConfig.isMultilevel()) {
            return lcm2AlgoMulti(lcm);
        }
        return OldBacklightCurve.lcm2Algo(lcm);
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
            if (lcm > BrightnessConfig.maxLcmBrightness(0)) {
                return maxAlgoBrightness();
            }
            return ((!BrightnessInfo.getVicoEnable() || BrightnessInfo.getFlipAndFoldedState() || lcmMapAlgoVico.size() <= 1) ? lcmMapAlgo.get(lcm - 1) : lcmMapAlgoVico.get(lcm - 1)).intValue();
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
            if (lcm > BrightnessConfig.maxLcmBrightness(0)) {
                return 1.0f;
            }
            float algoFloat = ((!BrightnessInfo.getVicoEnable() || BrightnessInfo.getFlipAndFoldedState() || lcmMapAlgoVicoFloat.size() <= 1) ? lcmMapAlgoFloat.get(lcm - 1) : lcmMapAlgoVicoFloat.get(lcm - 1)).floatValue();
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
        return lcm / BrightnessConfig.maxLcmBrightness(0);
    }

    public static int maxAlgoBrightness() {
        ArrayList<Integer> arrayList;
        ArrayList<Integer> arrayList2;
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.maxAlgoBrightness();
        }
        if (!mNormalJson) {
            return VivoRILConstants.RIL_REQUEST_SET_PHB_MEM_STORAGE;
        }
        if (BrightnessConfig.isMultilevel()) {
            if (maxAlgoBrightness == -1) {
                if (!BrightnessInfo.getVicoEnable() || BrightnessInfo.getFlipAndFoldedState() || lcmMapAlgoVico.size() <= 1) {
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
        return 255;
    }

    public static boolean supportNit() {
        return InfoManager.getDeviceState() > 0 ? UnFoldCurveConfig.supportNit() : mSupportNit;
    }

    public static double algoInt2Nit(int algo) {
        return InfoManager.getDeviceState() > 0 ? UnFoldCurveConfig.algoInt2Nit(algo) : lcm2nit(algoInt2Lcm(algo));
    }

    public static int nit2algoInt(double nit) {
        return InfoManager.getDeviceState() > 0 ? UnFoldCurveConfig.nit2algoInt(nit) : lcm2AlgoInt(nit2Lcm(nit));
    }

    public static double algoFloat2Nit(float algoFloat) {
        return InfoManager.getDeviceState() > 0 ? UnFoldCurveConfig.algoFloat2Nit(algoFloat) : algoInt2Nit(algoFloat2AlgoInt(algoFloat));
    }

    public static double lcm2nit(int lcm) {
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.lcm2nit(lcm);
        }
        try {
            if (!mSupportNit) {
                return -1.0d;
            }
            if (lcm <= 0) {
                return 0.0d;
            }
            double nitValue = lcmMapNit.get(Math.min(Math.max(0, lcm), BrightnessConfig.maxLcmBrightness(0)));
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
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.nit2Lcm(nit);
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
        if (BrightnessConfig.maxLcmBrightness(0) - lcm < 1 / BrightnessConfig.maxLcmBrightness(0)) {
            lcm = BrightnessConfig.maxLcmBrightness(0);
        }
        return (int) lcm;
    }

    public static int algoMap255(float algo) {
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.algoMap255(algo);
        }
        if (!mNormalJson) {
            return 500;
        }
        if (BrightnessConfig.isMultilevel()) {
            int br = (int) (maxAlgoBrightness() * algo);
            return algoMap255Multi(br);
        }
        int br2 = (int) (255.0f * algo);
        return Math.max(0, Math.min(br2, 255));
    }

    public static int algoMap255Multi(int algo) {
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.algoMap255Multi(algo);
        }
        int br = calcLevelFromAlgo(algoMap255, algoMap255SecPoint, algo);
        if (algo == maxAlgoBrightness()) {
            br = 255;
        }
        return Math.max(0, Math.min(br, 255));
    }

    public static float m255MapAlgo(int br) {
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.m255MapAlgo(br);
        }
        if (!mNormalJson) {
            return 500.0f;
        }
        if (br <= 0) {
            return br;
        }
        int br2 = Math.max(1, Math.min(br, 255));
        if (BrightnessConfig.isMultilevel()) {
            return m255MapAlgo.get(br2 - 1).intValue() / maxAlgoBrightness();
        }
        return br2 / 255.0f;
    }

    public static double maxNit() {
        double maxNit = lcmMapNitValues.get(lcmMapNitValues.size() - 1).doubleValue();
        VLog.i(TAG, "maxNit = " + maxNit);
        return maxNit;
    }

    public static float nit2Algo(double nit) {
        int lcm = nit2Lcm(nit);
        float algo = lcm2Algo(lcm);
        VLog.i(TAG, "nit2Algo nit = " + nit + " , lcm = " + lcm + " , algo = " + algo);
        return algo;
    }

    public static float nit2NitFloat(double nit) {
        if (!mSupportNit) {
            return -1.0f;
        }
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.nit2NitFloat(nit);
        }
        if (mSupportUnifiedMapping) {
            if (mRealLcmNitList == null) {
                return 0.5f;
            }
            int len = mRealLcmNitList.length;
            if (len > 0) {
                return (float) (nit / mRealLcmNitList[len - 1]);
            }
        } else {
            try {
                return (float) (nit / lcmMapNitValues.get(lcmMapNitValues.size() - 1).doubleValue());
            } catch (Exception e) {
                SElog.i(TAG, "nit2nitFloat failed = " + e);
            }
        }
        return -1.0f;
    }

    public static double nitFloat2Nit(float nit) {
        if (!mSupportNit) {
            return -1.0d;
        }
        if (InfoManager.getDeviceState() > 0) {
            return UnFoldCurveConfig.nitFloat2Nit(nit);
        }
        if (mSupportUnifiedMapping) {
            if (mRealLcmNitList == null) {
                return 100.0d;
            }
            int len = mRealLcmNitList.length;
            if (len > 0) {
                return mRealLcmNitList[len - 1] * nit;
            }
        } else {
            try {
                return nit * lcmMapNitValues.get(lcmMapNitValues.size() - 1).doubleValue();
            } catch (Exception e) {
                SElog.i(TAG, "nitFloat2nit failed = " + e);
            }
        }
        return -1.0d;
    }

    public static boolean isSmoothNit(double nit) {
        if (mSupportNit) {
            return InfoManager.getDeviceState() > 0 ? UnFoldCurveConfig.isSmoothNit(nit) : nit < mSmoothThresholdNit;
        }
        return false;
    }

    public static float nitFloat2Algo(float nit) {
        if (mSupportNit) {
            return InfoManager.getDeviceState() > 0 ? UnFoldCurveConfig.nitFloat2Algo(nit) : lcm2Algo(nit2Lcm(nitFloat2Nit(nit)));
        }
        return -1.0f;
    }

    public static void setRealLcmNitList(float[] realLcmNitList, boolean unfold) {
        if (realLcmNitList == null) {
            return;
        }
        if (unfold) {
            UnFoldCurveConfig.setRealLcmNitList(realLcmNitList);
            return;
        }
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

    public static boolean isRealLcmNitListExist(boolean unfold) {
        return unfold ? UnFoldCurveConfig.isRealLcmNitListExist() : mRealLcmNitList != null;
    }

    public static void setDeviceState(boolean unfold) {
        InfoManager.setDeviceState(unfold);
    }

    public static void setSmoothThresholdNit(double nit, boolean unfold) {
        if (unfold) {
            UnFoldCurveConfig.setSmoothThresholdNit(nit);
        } else {
            mSmoothThresholdNit = nit;
        }
    }

    public static boolean supportUnifiedMapping() {
        return mSupportUnifiedMapping;
    }

    public static float nit2LcmFloat(double nit) {
        if (mSupportUnifiedMapping) {
            if (InfoManager.getDeviceState() > 0) {
                return UnFoldCurveConfig.nit2LcmFloat(nit);
            }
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
            if (InfoManager.getDeviceState() > 0) {
                return UnFoldCurveConfig.lcmFloat2Nit(lcmFloat);
            }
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
            if (InfoManager.getDeviceState() > 0) {
                return UnFoldCurveConfig.nit2RealLcm(nit);
            }
            if (mRealLcmNitList == null) {
                return 500;
            }
            return (int) (nit2LcmFloat(nit) * (mRealLcmNitList.length - 1));
        }
        return -1;
    }

    public static double realLcm2Nit(int lcm) {
        if (mSupportUnifiedMapping) {
            if (InfoManager.getDeviceState() > 0) {
                return UnFoldCurveConfig.realLcm2Nit(lcm);
            }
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

    public static float getMaxNormalNitFloat() {
        if (mSupportUnifiedMapping) {
            if (InfoManager.getDeviceState() > 0) {
                return UnFoldCurveConfig.getMaxNormalNitFloat();
            }
            if (mRealLcmNitList == null) {
                return 0.5f;
            }
            return ((float) lcmMapNit.get(BrightnessConfig.maxLcmBrightness(0))) / mRealLcmNitList[mRealLcmNitList.length - 1];
        }
        return -1.0f;
    }

    private static void parseCurveJson() throws JSONException {
        String lcmPath = RootConfig.getLcmMapAlgoPath();
        String m255Path = RootConfig.get255MapAlgoPath();
        String nitPath = RootConfig.getLcmMapNitPath();
        RootConfig.getIndependentBrightnessCurvePath();
        String lcmPathVico = RootConfig.getLcmMapAlgoVicoPath();
        JSONObject lcmJson = ParseJsonUtil.parseJsonObj(lcmPath);
        JSONObject m255Json = ParseJsonUtil.parseJsonObj(m255Path);
        JSONObject nitJson = ParseJsonUtil.parseJsonObj(nitPath);
        JSONObject lcmJsonVico = ParseJsonUtil.parseJsonObj(lcmPathVico);
        boolean supportVico = isVicoExist(lcmJsonVico);
        parseLcmAlgo(lcmJson);
        if (supportVico) {
            parseLcmAlgoVico(lcmJsonVico);
        }
        boolean supportDre = parseDreJson();
        parse255Algo(m255Json);
        parseLcmNit(nitJson);
        if (algoMapLcm.size() < 2 && BrightnessConfig.isMultilevel()) {
            mNormalJson = false;
        }
        VLog.i(TAG, "algoMapLcmSecPoint = " + algoMapLcmSecPoint + "; algoMapLcmSecPointVico = " + algoMapLcmSecPointVico + "; algoMapLcm = " + algoMapLcm + "; mMinLevel = " + mMinLevel + "; algoMap255Sec = " + algoMap255SecPoint + "; mNormalJson = " + mNormalJson + "; supportVico = " + supportVico + "; supportDre = " + supportDre);
        if (mSupportNit) {
            VLog.i(TAG, "lcmMapNitKeys = " + lcmMapNitKeys + "; lcmMapNitValues = " + lcmMapNitValues);
        }
    }

    private static boolean parseDreJson() throws JSONException {
        boolean isDreV2 = FtFeature.getFeatureAttribute("vivo.vicomode.color.temperature", "dark_sleep_v2", "false").equals("true");
        boolean isDreV1 = FtFeature.getFeatureAttribute("vivo.vicomode.color.temperature", "dark_sleep", "false").equals("true");
        if (!FtFeature.isFeatureSupport("vivo.vicomode.color.temperature") || !(isDreV1 | isDreV2)) {
            SElog.d(TAG, "parseDreJson failed" + FtFeature.isFeatureSupport("vivo.vicomode.color.temperature") + isDreV1 + isDreV2);
            return false;
        }
        String[] lcmPathDre = RootConfig.getLcmMapAlgoDrePath();
        int curveNum = 9;
        if (isDreV1 && !isDreV2) {
            curveNum = 3;
        }
        if (lcmPathDre.length < curveNum) {
            return false;
        }
        JSONObject[] lcmJsonDre = new JSONObject[curveNum];
        for (int i = 0; i < curveNum; i++) {
            lcmJsonDre[i] = ParseJsonUtil.parseJsonObj(lcmPathDre[i]);
        }
        boolean supportDre = isDreExist(lcmJsonDre);
        if (supportDre) {
            parseAplNitDre(lcmJsonDre);
        }
        return supportDre;
    }

    private static boolean isVicoExist(JSONObject lcmVicoJson) {
        if (lcmVicoJson != null) {
            BrightnessInfo.setSupportVico(true);
            return true;
        }
        return false;
    }

    private static boolean isDreExist(JSONObject[] lcmDreJson) {
        for (JSONObject jsonObject : lcmDreJson) {
            if (jsonObject == null) {
                return false;
            }
        }
        BrightnessInfo.setSupportDre(true);
        return true;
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

    private static void parseAplNitDre(JSONObject[] json) throws JSONException {
        aplMapNitDre = new ArrayList[json.length];
        for (int i = 0; i < json.length; i++) {
            aplMapNitDre[i] = new ArrayList<>();
        }
        CurveJsonParser.parseAplMapNitDre(json, "AplMapNitBrLevel", aplMapNitDre);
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
