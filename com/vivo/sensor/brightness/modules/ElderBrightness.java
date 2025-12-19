package com.vivo.sensor.brightness.modules;

import android.content.ContentResolver;
import android.content.Context;
import android.util.FtFeature;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ElderBrightness {
    private static final String ADD_ELDER_LEVEL = "accessibility_display_daltonizer_elder_level";
    private static final String ADD_ELDER_NAME = "Elder";
    private static final String ADD_ELDER_PATH = "system/etc/SensorConfig/Elder.json";
    private static final String ADD_ENABLED = "accessibility_display_daltonizer_enabled";
    private static final String ADD_FUNC = "accessibility_display_daltonizer";
    private static final String TAG = "ElderBrightness";
    private static boolean mElderCompensate;
    private static ContentResolver mResolver;
    private static boolean mSupportElder;
    private static ElderBrightness mInstance = null;
    private static int mElderMode = 0;
    private static int mElderLevel = 0;
    private static boolean isElderFileExist = false;
    private static ArrayList<Double> nit_list = new ArrayList<>();
    private static ArrayList<double[]> ratio_list = new ArrayList<>();
    private static Object mLock = new Object();

    public static synchronized ElderBrightness getInstance(Context context) {
        ElderBrightness elderBrightness;
        synchronized (mLock) {
            if (mInstance == null) {
                mInstance = new ElderBrightness(context);
            }
            elderBrightness = mInstance;
        }
        return elderBrightness;
    }

    private ElderBrightness(Context context) throws JSONException {
        mResolver = context.getContentResolver();
        initParam();
    }

    private void initParam() throws JSONException {
        JSONArray array;
        mSupportElder = FtFeature.getFeatureAttribute("vivo.hardware.color.correction", "elder_mode_support", "false").equals("true");
        mElderCompensate = FtFeature.getFeatureAttribute("vivo.hardware.color.correction", "elder_bright_compensate", "false").equals("true");
        JSONObject elderJson = ParseJsonUtil.parseJsonObj(ADD_ELDER_PATH);
        if (elderJson == null) {
            isElderFileExist = false;
            SElog.d(TAG, " Elder file not exists.");
            return;
        }
        isElderFileExist = true;
        try {
            if (elderJson.has(ADD_ELDER_NAME) && (array = elderJson.getJSONArray(ADD_ELDER_NAME)) != null && array.getJSONArray(0).length() == 11) {
                for (int i = 0; i < array.length(); i++) {
                    double nit = array.getJSONArray(i).getDouble(0);
                    nit_list.add(Double.valueOf(nit));
                    double[] ratio = new double[11];
                    for (int j = 0; j < 10; j++) {
                        ratio[j] = array.getJSONArray(i).getDouble(j + 1);
                    }
                    ratio_list.add(ratio);
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "initParam failed: " + e);
        }
    }

    public void notifyStateChanged(int enable, int func, int level) {
        SElog.d(TAG, "notifyStateChanged enable = " + enable + ", func = " + func + ", level = " + level);
        if (enable == 1 && func == 14) {
            mElderMode = 1;
        } else {
            mElderMode = 0;
        }
        if (level < 0 || level > 9) {
            SElog.d(TAG, "level is invalid!");
            mElderLevel = 0;
        } else {
            mElderLevel = level;
        }
        MultiModeBrightness.getInstance().updateElderBrightness();
    }

    public float getElderBrightness(float brightness) {
        if (!mSupportElder || !mElderCompensate || mElderMode == 0 || !isElderFileExist || !BrightnessImpl.supportNit()) {
            SElog.d(TAG, "mSupportElder = " + mSupportElder + "; mElderCompensate = " + mElderCompensate + "; mElderMode = " + mElderMode + "; isElderFileExist = " + isElderFileExist + "; BrightnessImpl.supportNit() = " + BrightnessImpl.supportNit());
            return brightness;
        }
        int lcm = CurveConfig.algo2Lcm(brightness);
        double nit = CurveConfig.lcm2nit(lcm);
        for (int i = 0; i < nit_list.size(); i++) {
            if (nit < nit_list.get(i).doubleValue() || i == nit_list.size() - 1) {
                double[] ratio = ratio_list.get(i);
                double finalNit = ratio[mElderLevel] * nit;
                float finalBr = CurveConfig.nit2Algo(finalNit);
                SElog.d(TAG, "getElderBrightness [br, finalBr] = [" + brightness + ", " + finalBr + "], [nit, finalNit] = [" + nit + ", " + finalNit + "], ratio = " + ratio[mElderLevel] + ", level = " + mElderLevel);
                return finalBr;
            }
        }
        return brightness;
    }
}
