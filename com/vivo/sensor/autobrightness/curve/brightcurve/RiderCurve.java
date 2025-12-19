package com.vivo.sensor.autobrightness.curve.brightcurve;

import com.vivo.aod.Constants;
import com.vivo.common.provider.Calendar;
import com.vivo.sensor.common.JsonObjectOperate;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.SensorInfo;
import com.vivo.sensor.config.RootConfig;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.util.ArrayList;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class RiderCurve extends BaseCurve {
    private static final String LCD_V3_VERSION = "lcd_v3";
    private static final String OLED_V4_VERSION = "oled_v4";
    private static final String OLED_V5_VERSION = "oled_v5";
    private static final int[][] LUX_THRES_SECTION = {new int[]{2, 50}, new int[]{30, 200}, new int[]{DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS, DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS}};
    private static final int[] LUX_BRIGHTNESS_SECTION_V3 = {30, 50, 80, 100, 200, 500, Calendar.CalendarsColumns.ROOT_ACCESS, 1000, 2000, 3000, 6000, 8000, 9000, DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS};
    private static final int[] LUX_BRIGHTNESS_SECTION_V4 = {10, 20, 30, 80, 100, 200, 400, 500, Calendar.CalendarsColumns.ROOT_ACCESS, 1000, 2000, 3000, 6000, 8000, DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS};
    private static final int[] LUX_BRIGHTNESS_SECTION_V5 = {10, 20, 30, 80, 100, 200, 400, 500, Calendar.CalendarsColumns.ROOT_ACCESS, 1000, 2000, 3000, 6000, 8000, 9000, DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS};
    private static final double[][] LUX_ALGO_LCD_V3 = {new double[]{142.5667d, 687.0d}, new double[]{1.7d, 4913.0d}, new double[]{1.8d, 4908.0d}, new double[]{1.5d, 4932.0d}, new double[]{1.41d, 4941.0d}, new double[]{1.4167d, 4939.6667d}, new double[]{2.1533d, 4571.3333d}, new double[]{2.125d, 4594.0d}, new double[]{1.512d, 5207.0d}, new double[]{1.64d, 4951.0d}, new double[]{1.598d, 5077.0d}, new double[]{0.429d, 12091.0d}, new double[]{0.446d, 11955.0d}, new double[]{0.429d, 12107.8309d}};
    private static final double[][] LUX_ALGO_OLED_V4 = {new double[]{198.0d, 383.0d}, new double[]{201.0d, 353.0d}, new double[]{64.8d, 3077.0d}, new double[]{2.24d, 4953.8d}, new double[]{2.2d, 4957.0d}, new double[]{1.39d, 5038.0d}, new double[]{1.37d, 5042.0d}, new double[]{1.31d, 5066.0d}, new double[]{2.2833d, 4579.3333d}, new double[]{1.965d, 4834.0d}, new double[]{2.114d, 4685.0d}, new double[]{1.886d, 5141.0d}, new double[]{1.4643d, 6406.0d}, new double[]{0.3305d, 13209.0d}, new double[]{0.265d, 13733.0d}};
    private static final double[][] LUX_ALGO_OLED_V5 = {new double[]{198.0d, 383.0d}, new double[]{201.0d, 353.0d}, new double[]{64.8d, 3077.0d}, new double[]{2.24d, 4953.8d}, new double[]{2.2d, 4957.0d}, new double[]{1.39d, 5038.0d}, new double[]{1.37d, 5042.0d}, new double[]{1.31d, 5066.0d}, new double[]{2.2833d, 4579.3333d}, new double[]{1.965d, 4834.0d}, new double[]{1.507d, 5292.0d}, new double[]{0.795d, 6716.0d}, new double[]{1.235d, 5396.0d}, new double[]{0.7625d, 8231.0d}, new double[]{0.8609d, 7444.1131d}, new double[]{0.0d, 16383.0d}};
    private static final double[][] UP_LUX_LIMIT = {new double[]{3.0d, 3.0d}, new double[]{5.0d, -1.0d}, new double[]{2.0d, 89.0d}};
    private static final double[][] DOWN_LUX_LIMIT = {new double[]{0.08d, -1.0d}, new double[]{0.02d, 2.0d}, new double[]{0.1d, -14.0d}};
    private static RiderCurve instance = null;

    private RiderCurve() {
        try {
            this.TAG = "RiderCurve";
            initParam();
            String version = SensorInfo.getInstance().getVersion();
            SElog.d(this.TAG, "lux_algo version : " + version);
            if (version.contains(OLED_V4_VERSION)) {
                initLuxBrightnessParam(LUX_BRIGHTNESS_SECTION_V4, LUX_ALGO_OLED_V4);
            } else if (version.contains(OLED_V5_VERSION)) {
                initLuxBrightnessParam(LUX_BRIGHTNESS_SECTION_V5, LUX_ALGO_OLED_V5);
            } else if (version.contains(LCD_V3_VERSION)) {
                initLuxBrightnessParam(LUX_BRIGHTNESS_SECTION_V3, LUX_ALGO_LCD_V3);
            } else {
                initLuxBrightnessParam(LUX_BRIGHTNESS_SECTION_V4, LUX_ALGO_OLED_V4);
            }
            printParam();
        } catch (Exception e) {
            SElog.d(this.TAG, "initParam error: " + e);
        }
    }

    public static RiderCurve getInstance() {
        if (instance == null) {
            instance = new RiderCurve();
        }
        return instance;
    }

    protected void initParam() {
        this.luxThresSection = new ArrayList<>();
        this.upLuxParams = new ArrayList<>();
        this.downLuxParams = new ArrayList<>();
        for (int[] subArray : LUX_THRES_SECTION) {
            ArrayList<Integer> subList = new ArrayList<>();
            for (int value : subArray) {
                subList.add(Integer.valueOf(value));
            }
            this.luxThresSection.add(subList);
        }
        for (double[] subArray2 : UP_LUX_LIMIT) {
            ArrayList<Double> subList2 = new ArrayList<>();
            for (double value2 : subArray2) {
                subList2.add(Double.valueOf(value2));
            }
            this.upLuxParams.add(subList2);
        }
        for (double[] subArray3 : DOWN_LUX_LIMIT) {
            ArrayList<Double> subList3 = new ArrayList<>();
            for (double value3 : subArray3) {
                subList3.add(Double.valueOf(value3));
            }
            this.downLuxParams.add(subList3);
        }
    }

    private String getVersion() throws JSONException {
        try {
            String path = RootConfig.getLcmMapAlgoPath();
            String jsonData = JsonObjectOperate.readJson(path);
            JSONObject jsonObj = new JSONObject(jsonData);
            String version = jsonObj.getString(Constants.Key.VERSION);
            return version;
        } catch (Exception e) {
            SElog.d(this.TAG, "getVersion error: " + e);
            return "default";
        }
    }

    private void initLuxBrightnessParam(int[] luxSection, double[][] luxAlgo) {
        this.originLuxSection = new ArrayList<>();
        this.originBrightnessParams = new ArrayList<>();
        for (int i : luxSection) {
            this.originLuxSection.add(Integer.valueOf(i));
        }
        for (double[] subArray : luxAlgo) {
            ArrayList<Double> subList = new ArrayList<>();
            for (double value : subArray) {
                subList.add(Double.valueOf(value));
            }
            this.originBrightnessParams.add(subList);
        }
    }

    @Override // com.vivo.sensor.autobrightness.curve.brightcurve.BaseCurve
    public double calcBrightness(double Lux) {
        int lux = clampLux(Lux);
        double brightness = 16383.0f;
        int i = 0;
        while (true) {
            if (i >= this.originLuxSection.size()) {
                break;
            }
            if (lux > this.originLuxSection.get(i).intValue()) {
                i++;
            } else {
                brightness = (lux * this.originBrightnessParams.get(i).get(0).doubleValue()) + this.originBrightnessParams.get(i).get(1).doubleValue();
                break;
            }
        }
        return Math.min(16383.0f, (float) brightness);
    }

    @Override // com.vivo.sensor.autobrightness.curve.brightcurve.BaseCurve
    public double calcUpLux(double Lux) {
        int lux = clampLux(Lux);
        double upLux = 100000.0d;
        int i = 0;
        while (true) {
            if (i >= this.luxThresSection.size()) {
                break;
            }
            if (lux > this.luxThresSection.get(i).get(0).intValue()) {
                i++;
            } else {
                upLux = (lux * this.upLuxParams.get(i).get(0).doubleValue()) + this.upLuxParams.get(i).get(0).doubleValue();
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
        for (int i = 0; i < this.luxThresSection.size(); i++) {
            if (lux <= this.luxThresSection.get(i).get(1).intValue()) {
                double downLux = (lux * this.downLuxParams.get(i).get(0).doubleValue()) + this.downLuxParams.get(i).get(1).doubleValue();
                return downLux;
            }
        }
        return -1.0d;
    }

    protected void printParam() {
        StringBuffer sb = new StringBuffer("");
        sb.append(" luxThresSection: " + this.luxThresSection.toString() + "\n upLuxParams: " + this.upLuxParams.toString() + "\n downLuxParams: " + this.downLuxParams.toString() + "\n originLuxSection: " + this.originLuxSection.toString() + "\n originBrightnessParams: " + this.originBrightnessParams.toString());
        SElog.d(this.TAG, "" + ((Object) sb));
    }
}
