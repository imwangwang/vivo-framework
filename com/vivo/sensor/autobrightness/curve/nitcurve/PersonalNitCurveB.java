package com.vivo.sensor.autobrightness.curve.nitcurve;

import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.SensorInfo;

/* loaded from: classes.dex */
public class PersonalNitCurveB extends BaseNitCurve {
    private static final double[][] LUX_NIT_OLED_V5_PERSONAL_B;
    private static final double[][] LUX_NIT_OLED_V5_PERSONAL_B_1000_NIT = {new double[]{0.0d, 2.0d}, new double[]{5.0d, 18.5d}, new double[]{10.0d, 33.04d}, new double[]{30.0d, 56.38d}, new double[]{75.0d, 71.1d}, new double[]{100.0d, 76.14d}, new double[]{200.0d, 85.56d}, new double[]{300.0d, 89.5d}, new double[]{600.0d, 108.94d}, new double[]{800.0d, 118.67d}, new double[]{2000.0d, 275.0352d}, new double[]{3000.0d, 360.0d}, new double[]{4000.0d, 480.0d}, new double[]{5000.0d, 600.0d}, new double[]{6000.0d, 650.0d}, new double[]{7000.0d, 700.0d}, new double[]{8000.0d, 750.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 1000.0d}};
    private static PersonalNitCurveB instance = null;

    static {
        double[] dArr = new double[2];
        // fill-array-data instruction
        dArr[0] = 6000.0d;
        dArr[1] = 650.0d;
        LUX_NIT_OLED_V5_PERSONAL_B = new double[][]{new double[]{0.0d, 2.0d}, new double[]{5.0d, 18.5d}, new double[]{10.0d, 33.04d}, new double[]{30.0d, 56.38d}, new double[]{75.0d, 71.1d}, new double[]{100.0d, 76.14d}, new double[]{200.0d, 85.56d}, new double[]{300.0d, 89.5d}, new double[]{600.0d, 108.94d}, new double[]{800.0d, 118.67d}, new double[]{2000.0d, 275.0352d}, new double[]{3000.0d, 360.0d}, new double[]{4000.0d, 480.0d}, new double[]{5000.0d, 600.0d}, dArr, new double[]{7000.0d, 700.0d}, new double[]{8000.0d, 750.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 800.0d}};
    }

    private PersonalNitCurveB() {
        try {
            this.TAG = "PersonalNitCurveB";
            initParam();
            initNitBrightnessParam(LUX_NIT_OLED_V5_PERSONAL_B);
            initDefaultThresNitParam();
            if (SensorInfo.getInstance().isFoldableProject()) {
                String unFoldVersion = SensorInfo.getInstance().getUnFoldVersion();
                if (unFoldVersion.contains("oled_v5_1000nit")) {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5_PERSONAL_B_1000_NIT);
                } else {
                    initNitBrightnessParamUnFold(LUX_NIT_OLED_V5_PERSONAL_B);
                }
            }
            printParam();
        } catch (Exception e) {
            SElog.d(this.TAG, "initParam error: " + e);
        }
    }

    public static PersonalNitCurveB getInstance() {
        if (instance == null) {
            instance = new PersonalNitCurveB();
        }
        return instance;
    }
}
