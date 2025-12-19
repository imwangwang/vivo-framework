package com.vivo.common.brightmapping;

import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import java.util.Vector;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class MappingConfigParser {
    private static final String TAG = "MappingConfigParser";

    public static int getProgressMinInner() {
        return 1;
    }

    public static int getProgressMaxInner() {
        if (BrightnessImpl.isMultilevel()) {
            return 64 * 466;
        }
        return 466;
    }

    public static void parseBrightnessBar(String BarPath, Vector<Double> mBrightnessBar) {
        JSONObject json = ParseJsonUtil.parseJsonObj(BarPath);
        ParseJsonUtil.getDoubles(json, "brightnessbar", "barsectionone", mBrightnessBar);
        SElog.i(TAG, "parseBrightnessBar = " + mBrightnessBar);
    }
}
