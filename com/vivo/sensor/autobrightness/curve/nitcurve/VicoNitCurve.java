package com.vivo.sensor.autobrightness.curve.nitcurve;

import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.SensorInfo;

/* loaded from: classes.dex */
public class VicoNitCurve extends BaseNitCurve {
    private static final double[][] LUX_NIT_OLED_V2_VICO;
    private static final double[][] LUX_NIT_OLED_V4_VICO = {new double[]{0.0d, 2.0d}, new double[]{5.0d, 18.5d}, new double[]{11.0d, 37.84d}, new double[]{18.0d, 51.18d}, new double[]{50.0d, 78.76d}, new double[]{66.0d, 87.32d}, new double[]{347.0d, 130.21d}, new double[]{603.0d, 145.3414d}, new double[]{651.0d, 150.5625d}, new double[]{829.0d, 168.9378d}, new double[]{1000.0d, 189.9293d}, new double[]{1543.0d, 224.73d}, new double[]{2000.0d, 275.0d}, new double[]{3000.0d, 350.0d}, new double[]{4000.0d, 400.0d}, new double[]{5000.0d, 450.0d}, new double[]{6000.0d, 500.0d}, new double[]{7000.0d, 550.0d}, new double[]{8000.0d, 600.0d}, new double[]{9000.0d, 700.0d}, new double[]{10000.0d, 800.0d}};
    private static final double[][] LUX_NIT_OLED_V5_VICO = {new double[]{0.0d, 2.0d}, new double[]{5.0d, 18.5d}, new double[]{11.0d, 37.84236289d}, new double[]{18.0d, 51.18389262d}, new double[]{50.0d, 78.76326875d}, new double[]{66.0d, 87.31945731d}, new double[]{347.0d, 130.2146509d}, new double[]{603.0d, 145.3414d}, new double[]{651.0d, 150.5625d}, new double[]{678.0d, 151.5649d}, new double[]{1000.0d, 189.9293d}, new double[]{1543.0d, 224.73d}, new double[]{2000.0d, 275.0d}, new double[]{3000.0d, 360.0d}, new double[]{4000.0d, 480.0d}, new double[]{5000.0d, 600.0d}, new double[]{6000.0d, 650.0d}, new double[]{7000.0d, 700.0d}, new double[]{8000.0d, 750.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 800.0d}};
    private static final double[][] LUX_NIT_OLED_V5_VICO_1000_NIT = {new double[]{0.0d, 2.0d}, new double[]{5.0d, 18.5d}, new double[]{11.0d, 37.84236289d}, new double[]{18.0d, 51.18389262d}, new double[]{50.0d, 78.76326875d}, new double[]{66.0d, 87.31945731d}, new double[]{347.0d, 130.2146509d}, new double[]{603.0d, 145.3414d}, new double[]{651.0d, 150.5625d}, new double[]{678.0d, 151.5649d}, new double[]{1000.0d, 189.9293d}, new double[]{1543.0d, 224.73d}, new double[]{2000.0d, 275.0d}, new double[]{3000.0d, 360.0d}, new double[]{4000.0d, 480.0d}, new double[]{5000.0d, 600.0d}, new double[]{6000.0d, 650.0d}, new double[]{7000.0d, 700.0d}, new double[]{8000.0d, 750.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 1000.0d}};
    private static VicoNitCurve instance = null;

    static {
        double[] dArr = new double[2];
        // fill-array-data instruction
        dArr[0] = 4000.0d;
        dArr[1] = 450.0d;
        LUX_NIT_OLED_V2_VICO = new double[][]{new double[]{0.0d, 2.0d}, new double[]{5.0d, 15.48d}, new double[]{11.0d, 31.68d}, new double[]{18.0d, 50.58d}, new double[]{50.0d, 71.665d}, new double[]{66.0d, 73.9972d}, new double[]{347.0d, 108.8974d}, new double[]{603.0d, 140.6926d}, new double[]{651.0d, 146.6542d}, new double[]{829.0d, 168.7618d}, new double[]{1000.0d, 190.0d}, new double[]{1543.0d, 225.838d}, new double[]{2000.0d, 256.0d}, new double[]{3000.0d, 376.0d}, dArr, new double[]{5000.0d, 500.0d}, new double[]{6000.0d, 560.0d}, new double[]{7000.0d, 620.0d}, new double[]{8000.0d, 680.0d}, new double[]{9000.0d, 740.0d}, new double[]{10000.0d, 800.0d}};
    }

    private VicoNitCurve() {
        try {
            this.TAG = "VicoNitCurve";
            initParam();
            String version = SensorInfo.getInstance().getVersion();
            SElog.d(this.TAG, "lux_nit version : " + version);
            if (version.contains("oled_v2")) {
                initNitBrightnessParam(LUX_NIT_OLED_V2_VICO);
            } else if (version.contains("oled_v4")) {
                initNitBrightnessParam(LUX_NIT_OLED_V4_VICO);
            } else if (version.contains("oled_v5")) {
                initNitBrightnessParam(LUX_NIT_OLED_V5_VICO);
            } else {
                initNitBrightnessParam(LUX_NIT_OLED_V5_VICO);
            }
            initDefaultThresNitParam();
            if (SensorInfo.getInstance().isFoldableProject()) {
                String unFoldVersion = SensorInfo.getInstance().getUnFoldVersion();
                if (unFoldVersion.contains("oled_v5_1000nit")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5_VICO_1000_NIT);
                } else if (unFoldVersion.contains("oled_v2")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V2_VICO);
                } else if (unFoldVersion.contains("oled_v4")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V4_VICO);
                } else if (unFoldVersion.contains("oled_v5")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5_VICO);
                } else {
                    initNitBrightnessParam(LUX_NIT_OLED_V5_VICO);
                }
                initDefaultThresNitParam();
            }
            printParam();
        } catch (Exception e) {
            SElog.d(this.TAG, "initParam error: " + e);
        }
    }

    public static VicoNitCurve getInstance() {
        if (instance == null) {
            instance = new VicoNitCurve();
        }
        return instance;
    }
}
