package com.vivo.sensor.autobrightness.curve.nitcurve;

import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.SensorInfo;

/* loaded from: classes.dex */
public class RiderNitCurve extends BaseNitCurve {
    private static RiderNitCurve instance = null;
    protected static final double[][] LUX_NIT_LCD_V3 = {new double[]{0.0d, 15.0d}, new double[]{30.0d, 135.0d}, new double[]{100.0d, 145.0d}, new double[]{500.0d, 190.0d}, new double[]{1000.0d, 280.0d}, new double[]{2000.0d, 400.0d}, new double[]{6000.0d, 700.0d}, new double[]{10000.0d, 800.0d}};
    protected static final double[][] LUX_NIT_OLED_V4 = {new double[]{0.0d, 10.0d}, new double[]{30.0d, 115.0d}, new double[]{100.0d, 125.0d}, new double[]{500.0d, 170.0d}, new double[]{1000.0d, 270.0d}, new double[]{2000.0d, 385.0d}, new double[]{6000.0d, 700.0d}, new double[]{10000.0d, 800.0d}};
    protected static final double[][] LUX_NIT_OLED_V5 = {new double[]{0.0d, 10.0d}, new double[]{30.0d, 115.0d}, new double[]{100.0d, 125.0d}, new double[]{500.0d, 170.0d}, new double[]{1000.0d, 270.0d}, new double[]{2000.0d, 385.0d}, new double[]{6000.0d, 700.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 800.0d}};
    protected static final double[][] LUX_NIT_OLED_V5_1000NIT = {new double[]{0.0d, 10.0d}, new double[]{30.0d, 115.0d}, new double[]{100.0d, 125.0d}, new double[]{500.0d, 170.0d}, new double[]{1000.0d, 270.0d}, new double[]{2000.0d, 385.0d}, new double[]{6000.0d, 700.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 800.0d}};

    private RiderNitCurve() {
        try {
            this.TAG = "RiderNitCurve";
            initParam();
            String version = SensorInfo.getInstance().getVersion();
            SElog.d(this.TAG, "lux_nit version : " + version);
            if (version.contains("oled_v4")) {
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
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5_1000NIT);
                } else if (unFoldVersion.contains("oled_v4")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V4);
                } else if (unFoldVersion.contains("oled_v5")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5);
                } else if (unFoldVersion.contains("lcd_v3")) {
                    initNitBrightnessParamUnFold(LUX_NIT_LCD_V3);
                } else {
                    initNitBrightnessParam(LUX_NIT_OLED_V4);
                }
            }
            printParam();
        } catch (Exception e) {
            SElog.d(this.TAG, "initParam error: " + e);
        }
    }

    public static RiderNitCurve getInstance() {
        if (instance == null) {
            instance = new RiderNitCurve();
        }
        return instance;
    }
}
