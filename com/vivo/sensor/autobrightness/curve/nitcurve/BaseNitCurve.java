package com.vivo.sensor.autobrightness.curve.nitcurve;

import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.SensorInfo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

/* loaded from: classes.dex */
public abstract class BaseNitCurve {
    protected static final String LCD_V3_VERSION = "lcd_v3";
    protected static final double[][] LUX_NIT_LCD_V3;
    protected static final String OLED_V2_VERSION = "oled_v2";
    protected static final String OLED_V4_VERSION = "oled_v4";
    protected static final String OLED_V5_1000_NIT_VERSION = "oled_v5_1000nit";
    protected static final String OLED_V5_VERSION = "oled_v5";
    protected String TAG = "BaseNitCurve";
    protected ArrayList<ArrayList<Double>> downNitThresParams;
    protected ArrayList<ArrayList<Double>> luxNitParams;
    protected ArrayList<ArrayList<Double>> luxNitParamsUnFold;
    protected ArrayList<Double> luxNitSection;
    protected ArrayList<Double> luxNitSectionUnFold;
    protected ArrayList<ArrayList<Double>> nitLuxParams;
    protected ArrayList<ArrayList<Double>> nitLuxParamsUnFold;
    protected ArrayList<Double> nitLuxSection;
    protected ArrayList<Double> nitLuxSectionUnFold;
    protected ArrayList<Double> nitThresSection;
    protected ArrayList<ArrayList<Double>> upNitThresParams;
    protected static final double[][] LUX_NIT_OLED_V2 = {new double[]{0.0d, 2.0d}, new double[]{10.0d, 29.0d}, new double[]{20.0d, 56.0d}, new double[]{30.0d, 61.0d}, new double[]{50.0d, 71.7d}, new double[]{80.0d, 75.7d}, new double[]{200.0d, 90.6d}, new double[]{400.0d, 115.5d}, new double[]{800.0d, 165.2d}, new double[]{1000.0d, 190.0d}, new double[]{2000.0d, 256.0d}, new double[]{3000.0d, 376.0d}, new double[]{4000.0d, 450.0d}, new double[]{5000.0d, 500.0d}, new double[]{6000.0d, 560.0d}, new double[]{7000.0d, 620.0d}, new double[]{8000.0d, 680.0d}, new double[]{9000.0d, 740.0d}, new double[]{10000.0d, 800.0d}};
    protected static final double[][] LUX_NIT_OLED_V4 = {new double[]{0.0d, 2.0d}, new double[]{10.0d, 35.0d}, new double[]{20.0d, 53.0d}, new double[]{30.0d, 83.0d}, new double[]{50.0d, 85.0d}, new double[]{80.0d, 88.0d}, new double[]{200.0d, 96.0d}, new double[]{400.0d, 110.0d}, new double[]{800.0d, 145.0d}, new double[]{1000.0d, 165.0d}, new double[]{2000.0d, 275.0d}, new double[]{3000.0d, 350.0d}, new double[]{4000.0d, 400.0d}, new double[]{5000.0d, 450.0d}, new double[]{6000.0d, 500.0d}, new double[]{7000.0d, 550.0d}, new double[]{8000.0d, 600.0d}, new double[]{9000.0d, 700.0d}, new double[]{10000.0d, 800.0d}};
    protected static final double[][] LUX_NIT_OLED_V5 = {new double[]{0.0d, 2.0d}, new double[]{10.0d, 35.0d}, new double[]{20.0d, 53.0d}, new double[]{30.0d, 83.0d}, new double[]{50.0d, 85.0d}, new double[]{80.0d, 88.0d}, new double[]{200.0d, 96.0d}, new double[]{400.0d, 110.0d}, new double[]{800.0d, 145.0d}, new double[]{1000.0d, 165.0d}, new double[]{2000.0d, 275.0d}, new double[]{3000.0d, 360.0d}, new double[]{4000.0d, 480.0d}, new double[]{5000.0d, 600.0d}, new double[]{6000.0d, 650.0d}, new double[]{7000.0d, 700.0d}, new double[]{8000.0d, 750.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 800.0d}};
    protected static final double[][] LUX_NIT_OLED_V5_1000_NIT = {new double[]{0.0d, 2.0d}, new double[]{10.0d, 35.0d}, new double[]{20.0d, 53.0d}, new double[]{30.0d, 83.0d}, new double[]{50.0d, 85.0d}, new double[]{80.0d, 88.0d}, new double[]{200.0d, 96.0d}, new double[]{400.0d, 110.0d}, new double[]{800.0d, 145.0d}, new double[]{1000.0d, 165.0d}, new double[]{2000.0d, 275.0d}, new double[]{3000.0d, 360.0d}, new double[]{4000.0d, 480.0d}, new double[]{5000.0d, 600.0d}, new double[]{6000.0d, 650.0d}, new double[]{7000.0d, 700.0d}, new double[]{8000.0d, 750.0d}, new double[]{9000.0d, 800.0d}, new double[]{10000.0d, 1000.0d}};
    protected static final double[] luxThresholdSection = {10.0d, 20.0d, 50.0d, 450.0d, 10000.0d};
    protected static final double[][] upThresNitParams = {new double[]{0.0d, 1.95d}, new double[]{-0.005d, 2.0d}, new double[]{-0.005d, 2.0d}, new double[]{0.0d, 1.75d}, new double[]{0.0d, 1.75d}};
    protected static final double[][] downThresNitParams = {new double[]{0.0d, 0.35d}, new double[]{0.0d, 0.35d}, new double[]{0.00667d, 0.2166d}, new double[]{5.0E-4d, 0.525d}, new double[]{0.0d, 0.75d}};

    static {
        double[] dArr = new double[2];
        // fill-array-data instruction
        dArr[0] = 6000.0d;
        dArr[1] = 556.0d;
        LUX_NIT_LCD_V3 = new double[][]{new double[]{0.0d, 2.0d}, new double[]{10.0d, 35.0d}, new double[]{20.0d, 67.0d}, new double[]{30.0d, 99.0d}, new double[]{50.0d, 102.0d}, new double[]{80.0d, 105.0d}, new double[]{200.0d, 115.0d}, new double[]{400.0d, 134.0d}, new double[]{800.0d, 172.0d}, new double[]{1000.0d, 191.0d}, new double[]{2000.0d, 291.0d}, new double[]{3000.0d, 391.0d}, new double[]{4000.0d, 446.0d}, new double[]{5000.0d, 501.0d}, dArr, new double[]{7000.0d, 611.0d}, new double[]{8000.0d, 666.0d}, new double[]{9000.0d, 740.0d}, new double[]{10000.0d, 800.0d}};
    }

    protected void initParam() {
        this.nitThresSection = new ArrayList<>();
        this.upNitThresParams = new ArrayList<>();
        this.downNitThresParams = new ArrayList<>();
        this.luxNitSection = new ArrayList<>();
        this.luxNitParams = new ArrayList<>();
        this.nitLuxSection = new ArrayList<>();
        this.nitLuxParams = new ArrayList<>();
        if (SensorInfo.getInstance().isFoldableProject()) {
            this.luxNitSectionUnFold = new ArrayList<>();
            this.luxNitParamsUnFold = new ArrayList<>();
            this.nitLuxSectionUnFold = new ArrayList<>();
            this.nitLuxParamsUnFold = new ArrayList<>();
        }
    }

    protected void initNitBrightnessParam(double[][] lux_nit) {
        for (int i = 1; i < lux_nit.length; i++) {
            this.luxNitSection.add(Double.valueOf(lux_nit[i][0]));
            double k = (lux_nit[i][1] - lux_nit[i - 1][1]) / (lux_nit[i][0] - lux_nit[i - 1][0]);
            double b = lux_nit[i][1] - (lux_nit[i][0] * k);
            this.luxNitParams.add(new ArrayList<>(Arrays.asList(Double.valueOf(k), Double.valueOf(b))));
        }
        for (int i2 = 1; i2 < lux_nit.length && lux_nit[i2][1] != lux_nit[i2 - 1][1]; i2++) {
            this.nitLuxSection.add(Double.valueOf(lux_nit[i2][1]));
            double k2 = (lux_nit[i2][0] - lux_nit[i2 - 1][0]) / (lux_nit[i2][1] - lux_nit[i2 - 1][1]);
            double b2 = lux_nit[i2][0] - (lux_nit[i2][1] * k2);
            this.nitLuxParams.add(new ArrayList<>(Arrays.asList(Double.valueOf(k2), Double.valueOf(b2))));
        }
    }

    protected void initNitBrightnessParamUnFold(double[][] lux_nit) {
        for (int i = 1; i < lux_nit.length; i++) {
            this.luxNitSectionUnFold.add(Double.valueOf(lux_nit[i][0]));
            double k = (lux_nit[i][1] - lux_nit[i - 1][1]) / (lux_nit[i][0] - lux_nit[i - 1][0]);
            double b = lux_nit[i][1] - (lux_nit[i][0] * k);
            this.luxNitParamsUnFold.add(new ArrayList<>(Arrays.asList(Double.valueOf(k), Double.valueOf(b))));
        }
        for (int i2 = 1; i2 < lux_nit.length && lux_nit[i2][1] != lux_nit[i2 - 1][1]; i2++) {
            this.nitLuxSectionUnFold.add(Double.valueOf(lux_nit[i2][1]));
            double k2 = (lux_nit[i2][0] - lux_nit[i2 - 1][0]) / (lux_nit[i2][1] - lux_nit[i2 - 1][1]);
            double b2 = lux_nit[i2][0] - (lux_nit[i2][1] * k2);
            this.nitLuxParamsUnFold.add(new ArrayList<>(Arrays.asList(Double.valueOf(k2), Double.valueOf(b2))));
        }
    }

    protected void initDefaultThresNitParam() {
        for (double d : luxThresholdSection) {
            this.nitThresSection.add(Double.valueOf(d));
        }
        for (double[] subArray : upThresNitParams) {
            ArrayList<Double> subList = new ArrayList<>();
            for (double value : subArray) {
                subList.add(Double.valueOf(value));
            }
            this.upNitThresParams.add(subList);
        }
        for (double[] subArray2 : downThresNitParams) {
            ArrayList<Double> subList2 = new ArrayList<>();
            for (double value2 : subArray2) {
                subList2.add(Double.valueOf(value2));
            }
            this.downNitThresParams.add(subList2);
        }
    }

    public double calcNitBrightness(double lux) {
        if (SensorInfo.getInstance().getDeviceState() > 0) {
            return calcNitBrightnessUnFold(lux);
        }
        for (int i = 0; i < this.luxNitSection.size(); i++) {
            if (lux <= this.luxNitSection.get(i).doubleValue()) {
                double nit = (this.luxNitParams.get(i).get(0).doubleValue() * lux) + this.luxNitParams.get(i).get(1).doubleValue();
                return nit;
            }
        }
        return 800.0d;
    }

    public double calcNitBrightnessUnFold(double lux) {
        for (int i = 0; i < this.luxNitSectionUnFold.size(); i++) {
            if (lux <= this.luxNitSectionUnFold.get(i).doubleValue()) {
                double nit = (this.luxNitParamsUnFold.get(i).get(0).doubleValue() * lux) + this.luxNitParamsUnFold.get(i).get(1).doubleValue();
                return nit;
            }
        }
        return 1000.0d;
    }

    public double calcDefaultUpNit(double lux, double nit) {
        double lux2 = clampLux(lux);
        for (int i = 0; i < this.nitThresSection.size(); i++) {
            if (lux2 <= this.nitThresSection.get(i).doubleValue()) {
                double upThresNit = ((this.upNitThresParams.get(i).get(0).doubleValue() * lux2) + this.upNitThresParams.get(i).get(1).doubleValue()) * nit;
                return upThresNit;
            }
        }
        return 0.0d;
    }

    public double calcDefaultDownNit(double lux, double nit) {
        for (int i = 0; i < this.nitThresSection.size(); i++) {
            if (lux <= this.nitThresSection.get(i).doubleValue()) {
                double downThresNit = ((this.downNitThresParams.get(i).get(0).doubleValue() * lux) + this.downNitThresParams.get(i).get(1).doubleValue()) * nit;
                return downThresNit;
            }
        }
        return 0.0d;
    }

    public double calcLuxFromNit(double lux, double nit, boolean upDown) {
        if (SensorInfo.getInstance().getDeviceState() > 0) {
            return calcLuxFromNitUnFold(lux, nit, upDown);
        }
        double resultLux = lux;
        int i = 0;
        while (true) {
            if (i >= this.nitLuxSection.size()) {
                break;
            }
            if (nit > this.nitLuxSection.get(i).doubleValue()) {
                i++;
            } else {
                resultLux = (this.nitLuxParams.get(i).get(0).doubleValue() * nit) + this.nitLuxParams.get(i).get(1).doubleValue();
                break;
            }
        }
        if (nit < 2.0d) {
            resultLux = -1.0d;
        } else if (nit > this.nitLuxSection.get(this.nitLuxSection.size() - 1).doubleValue()) {
            resultLux = 10000.0d;
        }
        if (!upDown) {
            return resultLux;
        }
        if (Math.abs(10000.0d - lux) < 1.0E-4d || calcNitBrightness(lux) >= this.nitLuxSection.get(this.nitLuxSection.size() - 1).doubleValue()) {
            return 10001.0d;
        }
        return resultLux;
    }

    public double calcLuxFromNitUnFold(double lux, double nit, boolean upDown) {
        double resultLux = lux;
        int i = 0;
        while (true) {
            if (i >= this.nitLuxSectionUnFold.size()) {
                break;
            }
            if (nit > this.nitLuxSectionUnFold.get(i).doubleValue()) {
                i++;
            } else {
                resultLux = (this.nitLuxParamsUnFold.get(i).get(0).doubleValue() * nit) + this.nitLuxParamsUnFold.get(i).get(1).doubleValue();
                break;
            }
        }
        if (nit < 2.0d) {
            resultLux = -1.0d;
        } else if (nit > this.nitLuxSectionUnFold.get(this.nitLuxSectionUnFold.size() - 1).doubleValue()) {
            resultLux = 10000.0d;
        }
        if (!upDown) {
            return resultLux;
        }
        if (Math.abs(10000.0d - lux) < 1.0E-4d || calcNitBrightness(lux) >= this.nitLuxSectionUnFold.get(this.nitLuxSectionUnFold.size() - 1).doubleValue()) {
            return 10001.0d;
        }
        return resultLux;
    }

    protected double clampLux(double lux) {
        if (lux > 10000.0d) {
            lux = 10000.0d;
        }
        if (lux < 0.0d) {
            return 0.0d;
        }
        return lux;
    }

    protected void printParam() {
        StringBuffer sb = new StringBuffer("");
        sb.append(" luxNitSection: " + this.luxNitSection.toString() + "\n luxNitParams: " + this.luxNitParams.toString() + "\n nitLuxSection: " + this.nitLuxSection.toString() + "\n nitLuxParams: " + this.nitLuxParams.toString() + "\n nitThresSection: " + this.nitThresSection.toString() + "\n upNitThresParams: " + this.upNitThresParams.toString() + "\n downNitThresParams: " + this.downNitThresParams.toString());
        if (SensorInfo.getInstance().isFoldableProject()) {
            sb.append("\nUnFold:\n luxNitSectionUnFold: " + this.luxNitSectionUnFold.toString() + "\n luxNitParamsUnFold: " + this.luxNitParamsUnFold.toString() + "\n nitLuxSectionUnFold: " + this.nitLuxSectionUnFold.toString() + "\n nitLuxParamsUnFold: " + this.nitLuxParamsUnFold.toString());
        }
        SElog.d(this.TAG, "" + ((Object) sb));
    }

    protected void copyParamFrom(BaseNitCurve baseNitCurve) {
        Iterator<Double> it = baseNitCurve.luxNitSection.iterator();
        while (it.hasNext()) {
            Double subArray = it.next();
            this.luxNitSection.add(subArray);
        }
        Iterator<ArrayList<Double>> it2 = baseNitCurve.luxNitParams.iterator();
        while (it2.hasNext()) {
            ArrayList<Double> subList = it2.next();
            ArrayList<Double> newList = new ArrayList<>(subList);
            this.luxNitParams.add(newList);
        }
        Iterator<Double> it3 = baseNitCurve.nitLuxSection.iterator();
        while (it3.hasNext()) {
            Double subArray2 = it3.next();
            this.nitLuxSection.add(subArray2);
        }
        Iterator<ArrayList<Double>> it4 = baseNitCurve.nitLuxParams.iterator();
        while (it4.hasNext()) {
            ArrayList<Double> subList2 = it4.next();
            ArrayList<Double> newList2 = new ArrayList<>(subList2);
            this.nitLuxParams.add(newList2);
        }
        Iterator<Double> it5 = baseNitCurve.nitThresSection.iterator();
        while (it5.hasNext()) {
            Double subArray3 = it5.next();
            this.nitThresSection.add(subArray3);
        }
        Iterator<ArrayList<Double>> it6 = baseNitCurve.upNitThresParams.iterator();
        while (it6.hasNext()) {
            ArrayList<Double> subList3 = it6.next();
            ArrayList<Double> newList3 = new ArrayList<>(subList3);
            this.upNitThresParams.add(newList3);
        }
        Iterator<ArrayList<Double>> it7 = baseNitCurve.downNitThresParams.iterator();
        while (it7.hasNext()) {
            ArrayList<Double> subList4 = it7.next();
            ArrayList<Double> newList4 = new ArrayList<>(subList4);
            this.downNitThresParams.add(newList4);
        }
        if (SensorInfo.getInstance().isFoldableProject()) {
            Iterator<Double> it8 = baseNitCurve.luxNitSectionUnFold.iterator();
            while (it8.hasNext()) {
                Double subArray4 = it8.next();
                this.luxNitSectionUnFold.add(subArray4);
            }
            Iterator<ArrayList<Double>> it9 = baseNitCurve.luxNitParamsUnFold.iterator();
            while (it9.hasNext()) {
                ArrayList<Double> subList5 = it9.next();
                ArrayList<Double> newList5 = new ArrayList<>(subList5);
                this.luxNitParamsUnFold.add(newList5);
            }
            Iterator<Double> it10 = baseNitCurve.nitLuxSectionUnFold.iterator();
            while (it10.hasNext()) {
                Double subArray5 = it10.next();
                this.nitLuxSectionUnFold.add(subArray5);
            }
            Iterator<ArrayList<Double>> it11 = baseNitCurve.nitLuxParamsUnFold.iterator();
            while (it11.hasNext()) {
                ArrayList<Double> subList6 = it11.next();
                ArrayList<Double> newList6 = new ArrayList<>(subList6);
                this.nitLuxParamsUnFold.add(newList6);
            }
        }
    }
}
