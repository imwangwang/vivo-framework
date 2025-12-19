package com.vivo.sensor.autobrightness.curve.nitcurve;

import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.SensorInfo;

/* loaded from: classes.dex */
public class PersonalNitCurveD extends BaseNitCurve {
    private static final double[][] LUX_NIT_OLED_V5_PERSONAL_D;
    private static final double[][] LUX_NIT_OLED_V5_PERSONAL_D_1000_NIT = {new double[]{0.0d, 2.0d}, new double[]{5.0d, 18.5d}, new double[]{10.0d, 39.3813d}, new double[]{30.0d, 64.6509675d}, new double[]{75.0d, 80.84752235d}, new double[]{100.0d, 91.454762d}, new double[]{200.0d, 107.0649237d}, new double[]{300.0d, 116.6491872d}, new double[]{600.0d, 139.076854d}, new double[]{800.0d, 154.312515d}, new double[]{2000.0d, 275.0352d}, new double[]{3000.0d, 360.0d}, new double[]{4000.0d, 480.0d}, new double[]{5000.0d, 600.0d}, new double[]{6000.0d, 650.0d}, new double[]{7000.0d, 700.0d}, new double[]{8000.0d, 750.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 1000.0d}};
    private static PersonalNitCurveD instance = null;

    static {
        double[] dArr = new double[2];
        // fill-array-data instruction
        dArr[0] = 6000.0d;
        dArr[1] = 650.0d;
        LUX_NIT_OLED_V5_PERSONAL_D = new double[][]{new double[]{0.0d, 2.0d}, new double[]{5.0d, 18.5d}, new double[]{10.0d, 39.3813d}, new double[]{30.0d, 64.6509675d}, new double[]{75.0d, 80.84752235d}, new double[]{100.0d, 91.454762d}, new double[]{200.0d, 107.0649237d}, new double[]{300.0d, 116.6491872d}, new double[]{600.0d, 139.076854d}, new double[]{800.0d, 154.312515d}, new double[]{2000.0d, 275.0352d}, new double[]{3000.0d, 360.0d}, new double[]{4000.0d, 480.0d}, new double[]{5000.0d, 600.0d}, dArr, new double[]{7000.0d, 700.0d}, new double[]{8000.0d, 750.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 800.0d}};
    }

    private PersonalNitCurveD() {
        try {
            this.TAG = "PersonalNitCurveD";
            initParam();
            initNitBrightnessParam(LUX_NIT_OLED_V5_PERSONAL_D);
            initDefaultThresNitParam();
            if (SensorInfo.getInstance().isFoldableProject()) {
                String unFoldVersion = SensorInfo.getInstance().getUnFoldVersion();
                if (unFoldVersion.contains("oled_v5_1000nit")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5_PERSONAL_D_1000_NIT);
                } else {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5_PERSONAL_D);
                }
            }
            printParam();
        } catch (Exception e) {
            SElog.d(this.TAG, "initParam error: " + e);
        }
    }

    public static PersonalNitCurveD getInstance() {
        if (instance == null) {
            instance = new PersonalNitCurveD();
        }
        return instance;
    }
}
