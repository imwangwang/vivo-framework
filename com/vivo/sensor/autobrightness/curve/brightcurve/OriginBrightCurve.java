package com.vivo.sensor.autobrightness.curve.brightcurve;

import com.vivo.sensor.common.SElog;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.util.ArrayList;
import java.util.Arrays;

/* loaded from: classes.dex */
public class OriginBrightCurve extends BaseCurve {
    private static final int[][] lux_section = {new int[]{2, 50}, new int[]{30, 200}, new int[]{DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS, DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS}};
    private static final double[][] brightness_calc = {new double[]{150.0d, 1.0d}, new double[]{1.1918d, 4465.0d}};
    private static final double[][] upLux_calc = {new double[]{2.0d, 3.0d}, new double[]{3.5185d, 0.56d}, new double[]{1.5d, 60.0d}};
    private static final double[][] downLux_calc = {new double[]{0.334d, -1.0d}, new double[]{0.1154d, 10.0d}, new double[]{0.5d, -67.0d}};
    private static OriginBrightCurve instance = null;

    private OriginBrightCurve() {
        try {
            this.TAG = "OriginBrightCurve";
            initParam();
        } catch (Exception e) {
            SElog.d(this.TAG, "initParam error: " + e);
        }
    }

    public static OriginBrightCurve getInstance() {
        if (instance == null) {
            instance = new OriginBrightCurve();
        }
        return instance;
    }

    protected void initParam() {
        this.luxThresSection = new ArrayList<>();
        this.upLuxParams = new ArrayList<>();
        this.downLuxParams = new ArrayList<>();
        this.originLuxSection = new ArrayList<>(Arrays.asList(30, Integer.valueOf(DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS)));
        this.originBrightnessParams = new ArrayList<>();
        for (int[] subArray : lux_section) {
            ArrayList<Integer> subList = new ArrayList<>();
            for (int value : subArray) {
                subList.add(Integer.valueOf(value));
            }
            this.luxThresSection.add(subList);
        }
        for (double[] subArray2 : upLux_calc) {
            ArrayList<Double> subList2 = new ArrayList<>();
            for (double value2 : subArray2) {
                subList2.add(Double.valueOf(value2));
            }
            this.upLuxParams.add(subList2);
        }
        for (double[] subArray3 : downLux_calc) {
            ArrayList<Double> subList3 = new ArrayList<>();
            for (double value3 : subArray3) {
                subList3.add(Double.valueOf(value3));
            }
            this.downLuxParams.add(subList3);
        }
        for (double[] subArray4 : brightness_calc) {
            ArrayList<Double> subList4 = new ArrayList<>();
            for (double value4 : subArray4) {
                subList4.add(Double.valueOf(value4));
            }
            this.originBrightnessParams.add(subList4);
        }
    }

    @Override // com.vivo.sensor.autobrightness.curve.brightcurve.BaseCurve
    public double calcBrightness(double Lux) {
        int lux = clampLux((float) Lux);
        double d = 16383;
        if (lux < lux_section[1][0]) {
            double brightness = (lux * brightness_calc[0][0]) + brightness_calc[0][1];
            return brightness;
        }
        double brightness2 = lux;
        return (brightness2 * brightness_calc[1][0]) + brightness_calc[1][1];
    }

    @Override // com.vivo.sensor.autobrightness.curve.brightcurve.BaseCurve
    public double calcUpLux(double Lux) {
        int lux = clampLux(Lux);
        double upLux = 100000.0d;
        int i = 0;
        while (true) {
            if (i >= lux_section.length) {
                break;
            }
            if (lux > lux_section[i][0]) {
                i++;
            } else {
                upLux = (lux * upLux_calc[i][0]) + upLux_calc[i][1];
                break;
            }
        }
        double br = calcBrightness(lux);
        if (lux < 10000 && upLux > 10000.0d) {
            return 10000.0d;
        }
        if (lux >= 10000 || br >= 16383.0d) {
            return 10001.0d;
        }
        return upLux;
    }

    @Override // com.vivo.sensor.autobrightness.curve.brightcurve.BaseCurve
    public double calcDownLux(double Lux) {
        int lux = clampLux((float) Lux);
        for (int i = 0; i < lux_section.length; i++) {
            if (lux <= lux_section[i][1]) {
                double downLux = (lux * downLux_calc[i][0]) + downLux_calc[i][1];
                return downLux;
            }
        }
        return -1.0d;
    }
}
