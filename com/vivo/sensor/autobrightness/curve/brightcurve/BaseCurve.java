package com.vivo.sensor.autobrightness.curve.brightcurve;

import com.vivo.sensor.common.SElog;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.util.ArrayList;

/* loaded from: classes.dex */
public abstract class BaseCurve {
    protected String TAG = "BaseCurve";
    protected ArrayList<ArrayList<Double>> downLuxParams;
    protected ArrayList<ArrayList<Integer>> luxThresSection;
    protected ArrayList<ArrayList<Double>> originBrightnessParams;
    protected ArrayList<Integer> originLuxSection;
    protected ArrayList<ArrayList<Double>> upLuxParams;
    protected static final double[] gameModeLux = {40.0d, 200.0d};
    protected static final double[] gameModeDownLux = {13.0d, 20.0d};
    protected static final int[][] lux_section = {new int[]{2, 50}, new int[]{30, 200}, new int[]{DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS, DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS}};

    public abstract double calcBrightness(double d);

    public abstract double calcDownLux(double d);

    public abstract double calcUpLux(double d);

    protected int clampLux(double lux) {
        if (lux > 10000.0d) {
            lux = 10000.0d;
        }
        if (lux < 0.0d) {
            lux = 0.0d;
        }
        return Math.round((float) lux);
    }

    public double calcLandScapeDownLux(double lux) {
        if (lux >= gameModeLux[0] && lux <= gameModeLux[1]) {
            double downLux = gameModeDownLux[0] + (((gameModeDownLux[1] - gameModeDownLux[0]) / (gameModeLux[1] - gameModeLux[0])) * lux);
            SElog.d(this.TAG, "LandscapeDownLux = " + downLux);
            return downLux;
        }
        return calcDownLux(lux);
    }
}
