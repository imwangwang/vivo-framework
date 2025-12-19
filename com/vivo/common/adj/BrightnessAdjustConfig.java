package com.vivo.common.adj;

import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import java.util.Vector;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class BrightnessAdjustConfig {
    private static final String TAG = "BrightnessAdjustConfig";
    private static String barPath = RootConfig.getBarConfigPath();
    private static String barPathUnfold = RootConfig.getBarConfigPath().substring(0, RootConfig.getBarConfigPath().indexOf(".json")) + "_UnFold.json";
    private static Vector<Double> mBrightnessBar = new Vector<>(3);
    private static Vector<Double> mBrightnessBarUnflod = new Vector<>(3);

    static {
        parseBrightnessBar(barPath, mBrightnessBar);
        parseBrightnessBar(barPathUnfold, mBrightnessBarUnflod);
    }

    public static Vector<Double> getBrightnessBarParam() {
        return mBrightnessBar;
    }

    public static Vector<Double> getBrightnessBarParamUnflod() {
        return mBrightnessBarUnflod;
    }

    private static void parseBrightnessBar(String path, Vector<Double> brightnessBar) {
        JSONObject json = ParseJsonUtil.parseJsonObj(path);
        ParseJsonUtil.getDoubles(json, "brightnessbar", "barsectionone", brightnessBar);
        SElog.i(TAG, "parseBrightnessBar = " + brightnessBar);
    }
}
