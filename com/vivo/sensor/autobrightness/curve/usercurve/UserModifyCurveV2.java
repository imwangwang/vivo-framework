package com.vivo.sensor.autobrightness.curve.usercurve;

import android.view.blur.BlurMaterial;
import com.vivo.sensor.autobrightness.curve.brightcurve.BaseCurve;
import com.vivo.sensor.common.SElog;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;

/* loaded from: classes.dex */
public class UserModifyCurveV2 extends UserModifyCurve {
    private static final String TAG = "UserModifyCurveV2";
    private static final String USER_MODIFY_VERSION = "2";
    private LinkedHashMap<Integer, ArrayList<Float>> mFitSlopeMap;
    private boolean mIsSlopeExceed;
    private boolean mLimmitSlope;
    private boolean mReGenrateFloatCurve;
    private double[] mScreenOnDragCurve;
    private boolean mUserDynamicCurve;
    private static int LIMIT_EXCEED_HOLD = 350;
    private static final int[] FIT_SLOPE_BR_SECTION = {11447, 7821, 5851, 4802, 0};

    public UserModifyCurveV2(BaseCurve originCurve) {
        super(originCurve);
        this.mIsSlopeExceed = false;
        this.mScreenOnDragCurve = new double[4];
        this.mReGenrateFloatCurve = true;
        this.mUserDynamicCurve = false;
        this.mLimmitSlope = true;
        this.mFitSlopeMap = new LinkedHashMap<>();
        initFitSlopeByLuxAndBr();
    }

    private void initFitSlopeByLuxAndBr() {
        Float fValueOf = Float.valueOf(350.0f);
        Float fValueOf2 = Float.valueOf(300.0f);
        Float fValueOf3 = Float.valueOf(250.0f);
        Float fValueOf4 = Float.valueOf(200.0f);
        Float fValueOf5 = Float.valueOf(150.0f);
        ArrayList<Float> list_10_lux = new ArrayList<>(Arrays.asList(fValueOf, fValueOf2, fValueOf3, fValueOf4, fValueOf5));
        this.mFitSlopeMap.put(10, list_10_lux);
        ArrayList<Float> list_20_lux = new ArrayList<>(Arrays.asList(fValueOf2, fValueOf2, fValueOf3, fValueOf4, fValueOf5));
        this.mFitSlopeMap.put(20, list_20_lux);
        ArrayList<Float> list_50_lux = new ArrayList<>(Arrays.asList(fValueOf5, Float.valueOf(115.0f), Float.valueOf(90.0f), Float.valueOf(75.0f), Float.valueOf(60.0f)));
        this.mFitSlopeMap.put(50, list_50_lux);
        Float fValueOf6 = Float.valueOf(12.0f);
        Float fValueOf7 = Float.valueOf(10.0f);
        Float fValueOf8 = Float.valueOf(8.0f);
        ArrayList<Float> list_215_lux = new ArrayList<>(Arrays.asList(fValueOf6, fValueOf7, fValueOf7, fValueOf8, fValueOf8));
        this.mFitSlopeMap.put(Integer.valueOf(BlurMaterial.COMMON_WIDGET_MATERIAL_LIGHT_15), list_215_lux);
        Float fValueOf9 = Float.valueOf(7.0f);
        Float fValueOf10 = Float.valueOf(6.0f);
        ArrayList<Float> list_600_lux = new ArrayList<>(Arrays.asList(fValueOf7, fValueOf8, fValueOf9, fValueOf10, fValueOf10));
        this.mFitSlopeMap.put(600, list_600_lux);
        Float fValueOf11 = Float.valueOf(3.0f);
        Float fValueOf12 = Float.valueOf(2.5f);
        Float fValueOf13 = Float.valueOf(2.0f);
        ArrayList<Float> list_1200_lux = new ArrayList<>(Arrays.asList(fValueOf11, fValueOf11, fValueOf12, fValueOf13, fValueOf13));
        this.mFitSlopeMap.put(1200, list_1200_lux);
        ArrayList<Float> list_2000_lux = new ArrayList<>(Arrays.asList(fValueOf11, fValueOf11, fValueOf12, fValueOf13, fValueOf13));
        this.mFitSlopeMap.put(2000, list_2000_lux);
        Float fValueOf14 = Float.valueOf(1.1918f);
        ArrayList<Float> list_3000_lux = new ArrayList<>(Arrays.asList(fValueOf11, fValueOf11, fValueOf13, fValueOf14, fValueOf14));
        this.mFitSlopeMap.put(3000, list_3000_lux);
        ArrayList<Float> list_5000_lux = new ArrayList<>(Arrays.asList(fValueOf11, fValueOf13, Float.valueOf(1.5f), fValueOf14, fValueOf14));
        this.mFitSlopeMap.put(5000, list_5000_lux);
        ArrayList<Float> list_10000_lux = new ArrayList<>(Arrays.asList(fValueOf14, fValueOf14, fValueOf14, fValueOf14, fValueOf14));
        this.mFitSlopeMap.put(Integer.valueOf(DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS), list_10000_lux);
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public String getVersion() {
        return "2";
    }

    public double handleFloatCurve(double originBrightness, int lux) {
        if (this.mUserDynamicCurve) {
            if (this.mIsSlopeExceed) {
                generateScreenOnDragCurve(lux);
                if (lux > this.mScreenOnDragCurve[3] && lux < this.mScreenOnDragCurve[2]) {
                    originBrightness = (int) calcScreenOnDragBrightness(lux);
                    SElog.i(TAG, "calcScreenOnDragBrightness:" + originBrightness + " lux:" + lux);
                }
            }
            this.mUserDynamicCurve = false;
        }
        if (lux <= this.mScreenOnDragCurve[3] || lux >= this.mScreenOnDragCurve[2]) {
            this.mReGenrateFloatCurve = true;
        }
        return originBrightness;
    }

    public double calcScreenOnDragBrightness(float lux) {
        double brightness = (this.mScreenOnDragCurve[0] * lux) + this.mScreenOnDragCurve[1];
        return brightness;
    }

    public void generateScreenOnDragCurve(float calcLux) {
        if (this.mIsSlopeExceed && this.mReGenrateFloatCurve && calcLux > 10.0f && calcLux <= 20.0f) {
            double calcBrightness = calcBrightness(calcLux);
            double temp_slope = fitSectionLuxCurveSlope(calcLux, calcBrightness);
            double bias = calcBrightness - (calcLux * temp_slope);
            this.mScreenOnDragCurve[0] = temp_slope;
            this.mScreenOnDragCurve[1] = bias;
            this.mScreenOnDragCurve[2] = this.mOriginCurve.calcUpLux(calcLux);
            this.mScreenOnDragCurve[3] = this.mOriginCurve.calcDownLux(calcLux);
            if (this.mScreenOnDragCurve[2] > 40.0d) {
                this.mScreenOnDragCurve[2] = 40.0d;
            }
            SElog.i(TAG, "lux: " + calcLux + " mScreenOnDragCurve:" + this.mScreenOnDragCurve[0] + " " + this.mScreenOnDragCurve[1] + " " + this.mScreenOnDragCurve[2] + " " + this.mScreenOnDragCurve[3]);
            setReGenrateFloatCurve(false);
        }
    }

    public void setModifyInfo(float dragLux, int dragBrightness, double dragNit) {
        SElog.i(TAG, "setModifyInfo: lux = " + dragLux + "; br = " + dragBrightness + ", nit = " + dragNit);
        int lux = clampLux(dragLux);
        insertLuxPoint(lux, dragBrightness);
        deleteIncorrentPoint(lux, dragBrightness);
        generateUserLuxBr(lux, dragBrightness);
        calcUserCurveSlope();
        adjustUserCurveSlope(lux);
        printLog();
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve
    protected void adjustUserCurveSlope(int lux) {
        int pos = getLuxPosition(this.luxSection, lux);
        if (pos == -1 || pos > this.slopeBr.length - 1) {
            return;
        }
        dynamicAjustUpUserCurveSlope(lux);
        adjustSmallerLuxSlope(this.mDragCurveSlope, pos);
        adjustLargerLuxSlope(this.mDragCurveSlope, pos);
        judgeSloepExceed();
    }

    private void judgeSloepExceed() {
        for (int i = 0; i < this.slopeBr.length; i++) {
            if (i + 1 < this.luxSection.length && this.slopeBr[i][0] > LIMIT_EXCEED_HOLD && i > 0 && this.luxSection[i + 1] > 10.0d && this.luxSection[i + 1] <= 20.0d) {
                this.mIsSlopeExceed = true;
                return;
            }
            this.mIsSlopeExceed = false;
        }
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void setLimmitSlope(boolean needlimit) {
        this.mLimmitSlope = needlimit;
    }

    private void dynamicAjustUpUserCurveSlope(int lux) {
        String log = " ";
        bindSectionLuxAndSlope();
        int pos = getLuxPosition(this.luxSection, lux);
        if (pos == -1 || pos > this.slopeBr.length - 1 || this.brSection[pos] < this.mOriginCurve.calcBrightness(lux)) {
            return;
        }
        for (int i = pos; i > 0; i--) {
            if (lux >= 50 && this.luxSection[i] <= 20.0d && this.luxSection[i] > 10.0d && this.mLimmitSlope) {
                this.mDragCurveSlope[i - 1] = 2500.0d;
            } else {
                this.brSection[i] = calcBrightness(this.luxSection[i]);
                double temp_slope = fitSectionLuxCurveSlope(this.luxSection[i], this.brSection[i]);
                this.mDragCurveSlope[i - 1] = temp_slope;
                if (this.slopeBr[i - 1][0] > this.mDragCurveSlope[i - 1]) {
                    this.slopeBr[i - 1][0] = this.mDragCurveSlope[i - 1];
                    this.slopeBr[i - 1][1] = this.brSection[i] - (this.slopeBr[i - 1][0] * this.luxSection[i]);
                    this.brSection[i - 1] = (int) ((this.slopeBr[i - 1][0] * this.luxSection[i - 1]) + this.slopeBr[i - 1][1]);
                    calcUserCurveSlope();
                }
            }
            log = log + " [" + (i - 1) + "] = " + this.mDragCurveSlope[i - 1] + "; ";
        }
        SElog.d(TAG, "Temp mDragCurveSlope:" + log + "  mLimmitSlope = " + this.mLimmitSlope);
    }

    protected void bindSectionLuxAndSlope() {
        for (int i = 1; i < this.luxSection.length; i++) {
            if (this.luxSection[i] <= 20.0d) {
                this.mDragCurveSlope[i - 1] = 150.0d;
            } else if (this.luxSection[i] <= 50.0d) {
                this.mDragCurveSlope[i - 1] = 60.0d;
            } else if (this.luxSection[i] <= 215.0d) {
                this.mDragCurveSlope[i - 1] = 7.5d;
            } else if (this.luxSection[i] <= 600.0d) {
                this.mDragCurveSlope[i - 1] = 6.0d;
            } else if (this.luxSection[i] <= 1200.0d) {
                this.mDragCurveSlope[i - 1] = 3.0d;
            } else if (this.luxSection[i] <= 2000.0d) {
                this.mDragCurveSlope[i - 1] = 2.0d;
            } else if (this.luxSection[i] <= 3000.0d) {
                this.mDragCurveSlope[i - 1] = 2.0d;
            } else if (this.luxSection[i] <= 5000.0d) {
                this.mDragCurveSlope[i - 1] = 2.0d;
            } else if (this.luxSection[i] <= 10000.0d) {
                this.mDragCurveSlope[i - 1] = 1.1918d;
            } else {
                this.mDragCurveSlope[i - 1] = 1.1918d;
            }
        }
    }

    private double fitSectionLuxCurveSlope(double lux, double sectionBrightness) {
        try {
            Iterator<Integer> it = this.mFitSlopeMap.keySet().iterator();
            while (it.hasNext()) {
                int lux_key = it.next().intValue();
                if (lux <= lux_key) {
                    for (int i = 0; i < FIT_SLOPE_BR_SECTION.length; i++) {
                        if (sectionBrightness >= FIT_SLOPE_BR_SECTION[i]) {
                            ArrayList<Float> slop_list = this.mFitSlopeMap.get(Integer.valueOf(lux_key));
                            if (i >= slop_list.size()) {
                                return 6.0d;
                            }
                            double tempSectionSlope = slop_list.get(i).floatValue();
                            return tempSectionSlope;
                        }
                    }
                    return 6.0d;
                }
            }
            return 6.0d;
        } catch (Exception e) {
            return 6.0d;
        }
    }

    private void setReGenrateFloatCurve(boolean flag) {
        this.mReGenrateFloatCurve = flag;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void setUseDynamicCurve(boolean flag) {
        this.mUserDynamicCurve = flag;
    }
}
