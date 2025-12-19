package com.vivo.sensor.autobrightness.curve.nitcurve;

import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.SensorInfo;

/* loaded from: classes.dex */
public class OriginNitCurve extends BaseNitCurve {
    private static OriginNitCurve instance = null;

    private OriginNitCurve() {
        try {
            this.TAG = "OriginNitCurve";
            initParam();
            String version = SensorInfo.getInstance().getVersion();
            SElog.d(this.TAG, "lux_nit version : " + version);
            if (version.contains("oled_v2")) {
                initNitBrightnessParam(LUX_NIT_OLED_V2);
            } else if (version.contains("oled_v4")) {
                initNitBrightnessParam(LUX_NIT_OLED_V4);
            } else if (version.contains("oled_v5")) {
                initNitBrightnessParam(LUX_NIT_OLED_V5);
            } else if (version.contains("lcd_v3")) {
                initNitBrightnessParam(LUX_NIT_LCD_V3);
            } else {
                initNitBrightnessParam(LUX_NIT_OLED_V4);
            }
            initDefaultThresNitParam();
            if (SensorInfo.getInstance().isFoldableProject()) {
                String unFoldVersion = SensorInfo.getInstance().getUnFoldVersion();
                if (unFoldVersion.contains("oled_v5_1000nit")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5_1000_NIT);
                } else if (unFoldVersion.contains("oled_v2")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V2);
                } else if (unFoldVersion.contains("oled_v4")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V4);
                } else if (!unFoldVersion.contains("oled_v5") && unFoldVersion.contains("lcd_v3")) {
                    initNitBrightnessParamUnFold(LUX_NIT_LCD_V3);
                } else {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5);
                }
            }
            printParam();
        } catch (Exception e) {
            SElog.d(this.TAG, "initParam error: " + e);
        }
    }

    public static OriginNitCurve getInstance() {
        if (instance == null) {
            instance = new OriginNitCurve();
        }
        return instance;
    }
}
