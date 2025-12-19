package com.vivo.sensor.autobrightness.curve.usercurve;

import com.vivo.sensor.autobrightness.curve.brightcurve.BaseCurve;
import com.vivo.sensor.common.SElog;
import com.vivo.vdragdrop.DragAndDropConstantUtils;

/* loaded from: classes.dex */
public class UserModifyCurveV3 extends UserModifyCurve {
    private static final String TAG = "UserModifyCurveV3";
    private final double MAX_CURVE_NIT;
    private final double MIN_CURVE_NIT;
    private final String USER_MODIFY_VERSION;
    private int checkCount;
    private final double[][] downThresNitParams;
    private final int[] luxThresholdSection;
    private double[][] mCurrentCurveSlopeParams;
    private int mCurrentDragLuxIndex;
    private double[] mCurrentNitSection;
    private double mCurveMaxNit;
    private final double[][] mDragCurveModelBelow30LuxFor10Lux;
    private double mDragLux;
    private double mDragNit;
    private final int[] mFixedDragLuxSection;
    private double[][] mFixedDragRecord;
    private final double[][] mFixedLimitedCurveSlopeParams;
    private final double[] mFixedLuxSection;
    private int mLuxSectionIndex;
    private double[][] mOriginCurveSlopeParams;
    private final double[][] mOriginDragRecord;
    private final double[] mOriginNitSection;
    private double[][] mPreCurveSlopeParams;
    private double[] mPreNitSection;
    private final double[][] upThresNitParams;

    public UserModifyCurveV3(BaseCurve originCurve) {
        super(originCurve);
        this.USER_MODIFY_VERSION = "3";
        this.mFixedLuxSection = new double[]{0.0d, 10.0d, 20.0d, 30.0d, 100.0d, 300.0d, 600.0d, 2000.0d, 3000.0d, 8000.0d, 10000.0d};
        this.mCurrentNitSection = new double[]{2.0d, 35.0d, 53.0d, 83.0d, 96.0d, 102.0d, 128.0d, 275.0d, 350.0d, 600.0d, 800.0d};
        this.mPreNitSection = new double[]{2.0d, 35.0d, 53.0d, 83.0d, 96.0d, 102.0d, 128.0d, 275.0d, 350.0d, 600.0d, 800.0d};
        this.mOriginNitSection = new double[]{2.0d, 35.0d, 53.0d, 83.0d, 96.0d, 102.0d, 128.0d, 275.0d, 350.0d, 600.0d, 800.0d};
        this.mOriginCurveSlopeParams = new double[][]{new double[]{3.3d, 2.0d}, new double[]{1.8d, 17.0d}, new double[]{3.0d, -7.0d}, new double[]{0.1d, 80.0d}, new double[]{0.06d, 84.0d}, new double[]{0.09d, 74.0d}, new double[]{0.105d, 65.0d}, new double[]{0.075d, 125.0d}, new double[]{0.05d, 200.0d}, new double[]{0.07d, 100.0d}};
        this.mPreCurveSlopeParams = new double[][]{new double[]{3.3d, 2.0d}, new double[]{1.8d, 17.0d}, new double[]{3.0d, -7.0d}, new double[]{0.1d, 80.0d}, new double[]{0.06d, 84.0d}, new double[]{0.09d, 74.0d}, new double[]{0.105d, 65.0d}, new double[]{0.075d, 125.0d}, new double[]{0.05d, 200.0d}, new double[]{0.07d, 100.0d}};
        this.mCurrentCurveSlopeParams = new double[][]{new double[]{3.3d, 2.0d}, new double[]{1.8d, 17.0d}, new double[]{3.0d, -7.0d}, new double[]{0.1d, 80.0d}, new double[]{0.06d, 84.0d}, new double[]{0.09d, 74.0d}, new double[]{0.105d, 65.0d}, new double[]{0.075d, 125.0d}, new double[]{0.05d, 200.0d}, new double[]{0.07d, 100.0d}};
        this.mFixedLimitedCurveSlopeParams = new double[][]{new double[]{0.3d, 11.0d}, new double[]{0.3d, 20.0d}, new double[]{0.3d, 10.0d}, new double[]{0.03d, 0.9d}, new double[]{0.05d, 0.9d}, new double[]{0.05d, 0.9d}, new double[]{0.05d, 0.9d}, new double[]{0.01d, 0.25d}, new double[]{0.01d, 0.25d}, new double[]{0.01d, 0.25d}};
        this.mFixedDragLuxSection = new int[]{300, DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_FAIL};
        this.mFixedDragRecord = new double[][]{new double[]{-1.0d, -1.0d}, new double[]{-1.0d, -1.0d}};
        this.mOriginDragRecord = new double[][]{new double[]{-1.0d, -1.0d}, new double[]{-1.0d, -1.0d}};
        this.mCurveMaxNit = -1.0d;
        this.mDragCurveModelBelow30LuxFor10Lux = new double[][]{new double[]{2.0d, 2.0d, 2.0d, 7.0d}, new double[]{2.0d, 2.0d, 5.0d, 10.0d}, new double[]{2.0d, 35.0d, 53.0d, 83.0d}, new double[]{30.0d, 43.0d, 65.0d, 97.0d}, new double[]{40.0d, 56.0d, 80.0d, 106.0d}, new double[]{60.0d, 75.0d, 92.0d, 106.0d}, new double[]{80.0d, 97.0d, 106.0d, 124.0d}, new double[]{100.0d, 135.0d, 165.0d, 200.0d}, new double[]{80.0d, 97.0d, 106.0d, 124.0d}, new double[]{150.0d, 200.0d, 250.0d, 300.0d}, new double[]{200.0d, 270.0d, 340.0d, 410.0d}, new double[]{300.0d, 390.0d, 480.0d, 570.0d}, new double[]{400.0d, 500.0d, 600.0d, 700.0d}, new double[]{500.0d, 650.0d, 800.0d, 800.0d}, new double[]{800.0d, 800.0d, 800.0d, 800.0d}};
        this.luxThresholdSection = new int[]{10, 20, 50, 450, DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS};
        this.upThresNitParams = new double[][]{new double[]{0.0d, 1.95d}, new double[]{-0.005d, 2.0d}, new double[]{-0.005d, 2.0d}, new double[]{0.0d, 1.75d}, new double[]{0.0d, 1.75d}};
        this.downThresNitParams = new double[][]{new double[]{0.0d, 0.65d}, new double[]{0.0d, 0.65d}, new double[]{0.0d, 0.65d}, new double[]{2.5E-4d, 0.6375d}, new double[]{0.0d, 0.75d}};
        this.MAX_CURVE_NIT = 800.0d;
        this.MIN_CURVE_NIT = 2.0d;
        this.mCurrentDragLuxIndex = -1;
        this.mDragLux = -1.0d;
        this.mDragNit = -1.0d;
        this.mLuxSectionIndex = -1;
        this.checkCount = 1;
        initialCurveParams();
    }

    private void initialCurveParams() {
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void setModifyInfo(double dragLux, int dragBrightness, double dragNit) {
        double dragLux2 = clampLux(dragLux);
        copyNitSection(this.mCurrentNitSection, this.mPreNitSection);
        updateDragRecord(dragLux2, dragNit);
        updateDragCurve(dragLux2, dragNit);
        printLog();
    }

    private void updateDragRecord(double dragLux, double dragNit) {
        int i = 0;
        while (true) {
            if (i >= this.mFixedDragLuxSection.length) {
                break;
            }
            if (dragLux >= this.mFixedDragLuxSection[i]) {
                i++;
            } else {
                this.mFixedDragRecord[i][0] = dragLux;
                this.mFixedDragRecord[i][1] = dragNit;
                this.mCurrentDragLuxIndex = i;
                break;
            }
        }
        int i2 = this.mCurrentDragLuxIndex;
        if (i2 == 0) {
            if (this.mFixedDragRecord[1][1] < dragNit || this.mFixedDragRecord[1][0] < 1.5d * dragLux) {
                this.mFixedDragRecord[1][0] = -1.0d;
                this.mFixedDragRecord[1][1] = -1.0d;
                return;
            }
            return;
        }
        if (this.mCurrentDragLuxIndex == 1) {
            if (this.mFixedDragRecord[0][1] > dragNit || this.mFixedDragRecord[0][0] > 0.5d * dragLux) {
                this.mFixedDragRecord[0][0] = -1.0d;
                this.mFixedDragRecord[0][1] = -1.0d;
            }
        }
    }

    private void updateDragCurve(double dragLux, double dragNit) {
        SElog.d(TAG, "updateDragCurve = " + dragLux + ", " + dragNit);
        if (dragLux != this.mDragLux && dragNit != this.mDragNit) {
            this.checkCount = 1;
        } else {
            this.checkCount = 0;
        }
        this.mDragLux = dragLux;
        this.mDragNit = dragNit;
        this.mLuxSectionIndex = getLuxSectionIndex(dragLux);
        if (this.mLuxSectionIndex < 5) {
            if (this.mLuxSectionIndex < 3) {
                updateLevelOneDragCurve();
                updateLevelTwoDragCurve();
            } else {
                updateLevelTwoDragCurve();
                updateLevelOneDragCurve();
            }
            updateLevelThreeDragCurve();
        } else if (this.mLuxSectionIndex < 7) {
            updateLevelTwoDragCurve();
            updateLevelOneDragCurve();
            updateLevelThreeDragCurve();
        } else {
            updateLevelThreeDragCurve();
            updateLevelTwoDragCurve();
            updateLevelOneDragCurve();
        }
        if (this.checkCount > 0 && !checkMonotonicCurve()) {
            SElog.d(TAG, "checkMonotonicCurve failed");
            this.checkCount = 0;
            updateDragCurve(dragLux, dragNit);
        }
    }

    private void updateLevelOneDragCurve() {
        double tempSlope;
        double tempSlope2;
        double limitedSlope;
        double limitedIntercept;
        double tempSlope3 = -1.0d;
        double limitedSlope2 = -1.0d;
        double limitedIntercept2 = -1.0d;
        if (this.mFixedDragRecord[0][0] < this.mFixedLuxSection[0] || this.mFixedDragRecord[0][0] >= this.mFixedLuxSection[3]) {
            double diffNit = this.mCurrentNitSection[3] - this.mOriginNitSection[3];
            double tempSlope4 = -1.0d;
            for (int i = 2; i >= 1; i--) {
                tempSlope4 = this.mOriginCurveSlopeParams[i][0] + (((0.15d * diffNit) * (3 - i)) / (this.mFixedLuxSection[i + 1] - this.mFixedLuxSection[i]));
                double limitedSlope3 = getLimitedSlope(tempSlope4, i);
                this.mCurrentCurveSlopeParams[i][0] = limitedSlope3;
                this.mCurrentCurveSlopeParams[i][1] = this.mCurrentNitSection[i + 1] - (this.mCurrentCurveSlopeParams[i][0] * this.mFixedLuxSection[i + 1]);
                this.mCurrentNitSection[i] = getLimitedCurveNit((this.mCurrentCurveSlopeParams[i][0] * this.mFixedLuxSection[i]) + this.mCurrentCurveSlopeParams[i][1]);
                if (this.mCurrentNitSection[i] == this.mCurrentNitSection[i + 1]) {
                    this.mCurrentCurveSlopeParams[i][0] = 0.0d;
                    this.mCurrentCurveSlopeParams[i][1] = this.mCurrentNitSection[i];
                }
            }
            if (this.mCurrentNitSection[1] <= 40.0d) {
                double tempSlope5 = (this.mCurrentNitSection[1] - this.mOriginNitSection[0]) / (this.mFixedLuxSection[1] - this.mFixedLuxSection[0]);
                tempSlope = getLimitedSlope(tempSlope5, 0);
            } else {
                tempSlope = Math.max(getLimitedSlope(tempSlope4, 0), this.mCurrentNitSection[1] / (this.mFixedLuxSection[1] * 3.0d));
            }
            this.mCurrentCurveSlopeParams[0][0] = tempSlope;
            this.mCurrentCurveSlopeParams[0][1] = this.mCurrentNitSection[1] - (this.mCurrentCurveSlopeParams[0][0] * this.mFixedLuxSection[1]);
            this.mCurrentNitSection[0] = getLimitedCurveNit((this.mCurrentCurveSlopeParams[0][0] * this.mFixedLuxSection[0]) + this.mCurrentCurveSlopeParams[0][1]);
            if (this.mCurrentNitSection[0] == this.mCurrentNitSection[1]) {
                this.mCurrentCurveSlopeParams[0][0] = 0.0d;
                this.mCurrentCurveSlopeParams[0][1] = this.mCurrentNitSection[0];
            }
            SElog.d(TAG, "mLuxSectionIndex > 3, 0 - 30lux");
            printLog();
            return;
        }
        if (this.mDragLux >= this.mFixedLuxSection[3]) {
            double tempSlope6 = (this.mCurrentNitSection[3] - this.mFixedDragRecord[0][1]) / (this.mFixedLuxSection[3] - this.mFixedLuxSection[0]);
            for (int i2 = 2; i2 >= 0; i2--) {
                double limitedSlope4 = getLimitedSlope(tempSlope6, i2);
                double limitedIntercept3 = this.mCurrentNitSection[i2 + 1] - (this.mFixedLuxSection[i2 + 1] * limitedSlope4);
                updateDragCurveForSection(limitedSlope4, limitedIntercept3, i2 + 1, i2);
            }
            SElog.d(TAG, "mLuxSectionIndex > 3, 0 - 30lux");
            printLog();
            return;
        }
        int i3 = 0;
        for (int i4 = 1; i3 < this.mDragCurveModelBelow30LuxFor10Lux.length - i4; i4 = 1) {
            double mPredictDragNitDownThres = this.mDragCurveModelBelow30LuxFor10Lux[i3][this.mLuxSectionIndex] + (((this.mDragLux - this.mFixedLuxSection[this.mLuxSectionIndex]) * (this.mDragCurveModelBelow30LuxFor10Lux[i3][this.mLuxSectionIndex + i4] - this.mDragCurveModelBelow30LuxFor10Lux[i3][this.mLuxSectionIndex])) / (this.mFixedLuxSection[this.mLuxSectionIndex + i4] - this.mFixedLuxSection[this.mLuxSectionIndex]));
            tempSlope2 = tempSlope3;
            double mPredictDragNitUpThres = this.mDragCurveModelBelow30LuxFor10Lux[i3 + 1][this.mLuxSectionIndex] + (((this.mDragLux - this.mFixedLuxSection[this.mLuxSectionIndex]) * (this.mDragCurveModelBelow30LuxFor10Lux[i3 + 1][this.mLuxSectionIndex + 1] - this.mDragCurveModelBelow30LuxFor10Lux[i3 + 1][this.mLuxSectionIndex])) / (this.mFixedLuxSection[this.mLuxSectionIndex + 1] - this.mFixedLuxSection[this.mLuxSectionIndex]));
            if (this.mDragNit < mPredictDragNitDownThres || (mPredictDragNitUpThres - this.mDragNit <= 1.0E-6d && mPredictDragNitDownThres < 800.0d)) {
                i3++;
                tempSlope3 = tempSlope2;
                limitedSlope2 = limitedSlope2;
                limitedIntercept2 = limitedIntercept2;
            } else {
                double posParam = (this.mDragNit - mPredictDragNitDownThres) / (mPredictDragNitUpThres - mPredictDragNitDownThres);
                int j = 0;
                while (j < 3) {
                    this.mCurrentNitSection[j] = getLimitedCurveNit(this.mDragCurveModelBelow30LuxFor10Lux[i3][j] + ((this.mDragCurveModelBelow30LuxFor10Lux[i3 + 1][j] - this.mDragCurveModelBelow30LuxFor10Lux[i3][j]) * posParam));
                    this.mCurrentNitSection[j + 1] = getLimitedCurveNit(this.mDragCurveModelBelow30LuxFor10Lux[i3][j + 1] + ((this.mDragCurveModelBelow30LuxFor10Lux[i3 + 1][j + 1] - this.mDragCurveModelBelow30LuxFor10Lux[i3][j + 1]) * posParam));
                    this.mCurrentCurveSlopeParams[j][0] = (this.mCurrentNitSection[j + 1] - this.mCurrentNitSection[j]) / (this.mFixedLuxSection[j + 1] - this.mFixedLuxSection[j]);
                    this.mCurrentCurveSlopeParams[j][1] = this.mCurrentNitSection[j] - (this.mCurrentCurveSlopeParams[j][0] * this.mFixedLuxSection[j]);
                    j++;
                    limitedSlope2 = limitedSlope2;
                    limitedIntercept2 = limitedIntercept2;
                }
                limitedSlope = limitedSlope2;
                limitedIntercept = limitedIntercept2;
                SElog.d(TAG, "mLuxSectionIndex < 3, 0 - 30lux");
                printLog();
            }
        }
        tempSlope2 = tempSlope3;
        limitedSlope = limitedSlope2;
        limitedIntercept = limitedIntercept2;
        SElog.d(TAG, "mLuxSectionIndex < 3, 0 - 30lux");
        printLog();
    }

    private void updateLevelTwoDragCurve() {
        double tempSlope;
        if (this.mLuxSectionIndex < 3) {
            if (this.mFixedDragRecord[1][0] < 0.0d) {
                double tempSlope2 = (this.mOriginNitSection[6] - this.mCurrentNitSection[3]) / (this.mFixedLuxSection[6] - this.mFixedLuxSection[3]);
                double limitedSlope = getLimitedSlope(tempSlope2, 3);
                double limitedIntercept = this.mCurrentNitSection[3] - (this.mFixedLuxSection[3] * limitedSlope);
                updateDragCurveForSection(limitedSlope, limitedIntercept, 3, 6);
                double tempSlope3 = (this.mOriginNitSection[7] - this.mCurrentNitSection[6]) / (this.mFixedLuxSection[7] - this.mFixedLuxSection[6]);
                double limitedSlope2 = getLimitedSlope(tempSlope3, 6);
                double limitedIntercept2 = this.mCurrentNitSection[6] - (this.mFixedLuxSection[6] * limitedSlope2);
                updateDragCurveForSection(limitedSlope2, limitedIntercept2, 6, 7);
            } else if (this.mFixedDragRecord[1][0] > this.mFixedLuxSection[7]) {
                double tempSlope4 = (this.mPreNitSection[6] - this.mCurrentNitSection[3]) / (this.mFixedLuxSection[6] - this.mFixedLuxSection[3]);
                double limitedSlope3 = getLimitedSlope(tempSlope4, 3);
                double limitedIntercept3 = this.mCurrentNitSection[3] - (this.mFixedLuxSection[3] * limitedSlope3);
                updateDragCurveForSection(limitedSlope3, limitedIntercept3, 3, 6);
                double tempSlope5 = (this.mPreNitSection[7] - this.mCurrentNitSection[6]) / (this.mFixedLuxSection[7] - this.mFixedLuxSection[6]);
                double limitedSlope4 = getLimitedSlope(tempSlope5, 6);
                double limitedIntercept4 = this.mCurrentNitSection[6] - (this.mFixedLuxSection[6] * limitedSlope4);
                updateDragCurveForSection(limitedSlope4, limitedIntercept4, 6, 7);
            } else if (this.mFixedDragRecord[1][1] > this.mCurrentNitSection[3]) {
                double tempSlope6 = (this.mFixedDragRecord[1][1] - this.mCurrentNitSection[3]) / (this.mFixedDragRecord[1][0] - this.mFixedLuxSection[3]);
                double limitedSlope5 = getLimitedSlope(tempSlope6, 3);
                double limitedIntercept5 = this.mCurrentNitSection[3] - (this.mFixedLuxSection[3] * limitedSlope5);
                updateDragCurveForSection(limitedSlope5, limitedIntercept5, 3, 7);
            }
            SElog.d(TAG, "mLuxSectionIndex < 3, 30 - 2000lux");
            printLog();
            return;
        }
        if (this.mLuxSectionIndex < 5) {
            if (this.mFixedDragRecord[1][0] < 0.0d) {
                double tempSlope7 = (this.mOriginNitSection[6] - this.mFixedDragRecord[0][1]) / (this.mFixedLuxSection[6] - this.mFixedDragRecord[0][0]);
                double limitedSlope6 = getLimitedSlope(tempSlope7, 3);
                double limitedIntercept6 = this.mDragNit - (this.mDragLux * limitedSlope6);
                updateDragCurveForSection(limitedSlope6, limitedIntercept6, 3, 6);
                double tempSlope8 = (this.mOriginNitSection[7] - this.mCurrentNitSection[6]) / (this.mFixedLuxSection[7] - this.mFixedLuxSection[6]);
                double limitedSlope7 = getLimitedSlope(tempSlope8, 6);
                double limitedIntercept7 = this.mCurrentNitSection[6] - (this.mFixedLuxSection[6] * limitedSlope7);
                updateDragCurveForSection(limitedSlope7, limitedIntercept7, 6, 7);
            } else if (this.mFixedDragRecord[1][0] <= this.mFixedLuxSection[7]) {
                double tempSlope9 = (this.mFixedDragRecord[1][1] - this.mFixedDragRecord[0][1]) / (this.mFixedDragRecord[1][0] - this.mFixedDragRecord[0][0]);
                double limitedSlope8 = getLimitedSlope(tempSlope9, 3);
                double limitedIntercept8 = this.mDragNit - (this.mDragLux * limitedSlope8);
                updateDragCurveForSection(limitedSlope8, limitedIntercept8, 3, 7);
            } else {
                double tempSlope10 = (this.mPreNitSection[6] - this.mFixedDragRecord[0][1]) / (this.mFixedLuxSection[6] - this.mFixedDragRecord[0][0]);
                double limitedSlope9 = getLimitedSlope(tempSlope10, 3);
                double limitedIntercept9 = this.mDragNit - (this.mDragLux * limitedSlope9);
                if (Math.abs(tempSlope10 - limitedSlope9) < 1.0E-4d) {
                    updateDragCurveForSection(limitedSlope9, limitedIntercept9, 3, 7);
                } else {
                    updateDragCurveForSection(limitedSlope9, limitedIntercept9, 3, 6);
                    double tempSlope11 = (this.mPreNitSection[7] - this.mCurrentNitSection[6]) / (this.mFixedLuxSection[7] - this.mFixedLuxSection[6]);
                    double limitedSlope10 = getLimitedSlope(tempSlope11, 6);
                    double limitedIntercept10 = this.mCurrentNitSection[6] - (this.mFixedLuxSection[6] * limitedSlope10);
                    updateDragCurveForSection(limitedSlope10, limitedIntercept10, 6, 7);
                }
            }
            SElog.d(TAG, "mLuxSectionIndex < 5, 30 - 2000lux");
            printLog();
            return;
        }
        if (this.mLuxSectionIndex < 7) {
            if (this.mFixedDragRecord[0][0] >= 0.0d) {
                if (this.mFixedDragRecord[0][0] < 3.0d) {
                    tempSlope = (this.mDragNit - this.mPreNitSection[3]) / (this.mDragLux - this.mFixedLuxSection[3]);
                } else {
                    double tempSlope12 = this.mDragNit;
                    tempSlope = (tempSlope12 - this.mFixedDragRecord[0][1]) / (this.mDragLux - this.mFixedDragRecord[0][0]);
                }
                double limitedSlope11 = getLimitedSlope(tempSlope, 3);
                double limitedIntercept11 = this.mDragNit - (this.mDragLux * limitedSlope11);
                updateDragCurveForSection(limitedSlope11, limitedIntercept11, 3, 7);
            } else {
                double tempSlope13 = this.mDragNit;
                double limitedSlope12 = getLimitedSlope((tempSlope13 - this.mOriginNitSection[3]) / (this.mDragLux - this.mFixedLuxSection[3]), 3);
                double limitedIntercept12 = this.mDragNit - (this.mDragLux * limitedSlope12);
                updateDragCurveForSection(limitedSlope12, limitedIntercept12, 3, 7);
            }
            SElog.d(TAG, "mLuxSectionIndex < 7, 30 - 2000lux");
            printLog();
            return;
        }
        if (this.mFixedDragRecord[0][0] >= 0.0d) {
            double tempSlope14 = this.mFixedDragRecord[0][0] < 3.0d ? (this.mCurrentNitSection[7] - this.mPreNitSection[3]) / (this.mFixedLuxSection[7] - this.mFixedLuxSection[3]) : (this.mCurrentNitSection[7] - this.mFixedDragRecord[0][1]) / (this.mFixedLuxSection[7] - this.mFixedDragRecord[0][0]);
            double limitedSlope13 = getLimitedSlope(tempSlope14, 3);
            double limitedIntercept13 = this.mCurrentNitSection[7] - (this.mFixedLuxSection[7] * limitedSlope13);
            updateDragCurveForSection(limitedSlope13, limitedIntercept13, 3, 7);
        } else {
            double tempSlope15 = (this.mCurrentNitSection[7] - this.mOriginNitSection[3]) / (this.mFixedLuxSection[7] - this.mFixedLuxSection[3]);
            double limitedSlope14 = getLimitedSlope(tempSlope15, 3);
            double limitedIntercept14 = this.mCurrentNitSection[7] - (this.mFixedLuxSection[7] * limitedSlope14);
            updateDragCurveForSection(limitedSlope14, limitedIntercept14, 3, 7);
        }
        SElog.d(TAG, "mLuxSectionIndex > 7, 30 - 2000lux");
        printLog();
    }

    private void updateLevelThreeDragCurve() {
        double tempSlope = -1.0d;
        double limitedSlope = -1.0d;
        double limitedIntercept = -1.0d;
        if (this.mLuxSectionIndex < 5) {
            if (this.mFixedDragRecord[1][0] > this.mFixedLuxSection[7]) {
                double limitedSlope2 = getLimitedSlope((this.mFixedDragRecord[1][1] - this.mCurrentNitSection[7]) / (this.mFixedDragRecord[1][0] - this.mFixedLuxSection[7]), 7);
                double limitedIntercept2 = this.mCurrentNitSection[7] - (this.mFixedLuxSection[7] * limitedSlope2);
                int endIndex = 7;
                while (endIndex <= this.mFixedLuxSection.length - 1 && this.mFixedDragRecord[1][0] > this.mFixedLuxSection[endIndex]) {
                    endIndex++;
                }
                updateDragCurveForSection(limitedSlope2, limitedIntercept2, 7, endIndex);
                for (int i = endIndex; i < this.mFixedLuxSection.length - 1; i++) {
                    double limitedSlope3 = getLimitedSlope((this.mPreNitSection[i + 1] - this.mCurrentNitSection[i]) / (this.mFixedLuxSection[i + 1] - this.mFixedLuxSection[i]), i);
                    updateDragCurveForSection(limitedSlope3, this.mCurrentNitSection[i] - (this.mFixedLuxSection[i] * limitedSlope3), i, i + 1);
                }
            } else if (this.mFixedDragRecord[1][0] > 0.0d) {
                int i2 = 7;
                while (i2 < this.mFixedLuxSection.length - 1) {
                    double tempSlope2 = (this.mPreNitSection[i2 + 1] - this.mCurrentNitSection[i2]) / (this.mFixedLuxSection[i2 + 1] - this.mFixedLuxSection[i2]);
                    double limitedSlope4 = getLimitedSlope(tempSlope2, i2);
                    double limitedIntercept3 = this.mCurrentNitSection[i2] - (this.mFixedLuxSection[i2] * limitedSlope4);
                    updateDragCurveForSection(limitedSlope4, limitedIntercept3, i2, i2 + 1);
                    i2++;
                    tempSlope = tempSlope2;
                    limitedSlope = limitedSlope4;
                    limitedIntercept = limitedIntercept3;
                }
            } else {
                int i3 = 7;
                while (i3 < this.mFixedLuxSection.length - 1) {
                    double tempSlope3 = (this.mOriginNitSection[i3 + 1] - this.mCurrentNitSection[i3]) / (this.mFixedLuxSection[i3 + 1] - this.mFixedLuxSection[i3]);
                    double limitedSlope5 = getLimitedSlope(tempSlope3, i3);
                    double limitedIntercept4 = this.mCurrentNitSection[i3] - (this.mFixedLuxSection[i3] * limitedSlope5);
                    updateDragCurveForSection(limitedSlope5, limitedIntercept4, i3, i3 + 1);
                    i3++;
                    tempSlope = tempSlope3;
                    limitedSlope = limitedSlope5;
                    limitedIntercept = limitedIntercept4;
                }
            }
            SElog.d(TAG, "mLuxSectionIndex < 5, 2000 - 10000lux");
            printLog();
            return;
        }
        if (this.mLuxSectionIndex < 7) {
            int i4 = 7;
            while (i4 < this.mFixedLuxSection.length - 1) {
                double tempSlope4 = (this.mOriginNitSection[i4 + 1] - this.mCurrentNitSection[i4]) / (this.mFixedLuxSection[i4 + 1] - this.mFixedLuxSection[i4]);
                double limitedSlope6 = getLimitedSlope(tempSlope4, i4);
                double limitedIntercept5 = this.mCurrentNitSection[i4] - (this.mFixedLuxSection[i4] * limitedSlope6);
                updateDragCurveForSection(limitedSlope6, limitedIntercept5, i4, i4 + 1);
                i4++;
                tempSlope = tempSlope4;
                limitedSlope = limitedSlope6;
                limitedIntercept = limitedIntercept5;
            }
            SElog.d(TAG, "mLuxSectionIndex > 5, 2000 - 10000lux");
            printLog();
            return;
        }
        double limitedSlope7 = getLimitedSlope((this.mDragNit - this.mOriginNitSection[7]) / (this.mFixedDragRecord[1][0] - this.mFixedLuxSection[7]), 7);
        double limitedIntercept6 = this.mDragNit - (this.mDragLux * limitedSlope7);
        int endIndex2 = 7;
        while (endIndex2 < this.mFixedLuxSection.length - 1 && this.mFixedDragRecord[1][0] > this.mFixedLuxSection[endIndex2]) {
            endIndex2++;
        }
        updateDragCurveForSection(limitedSlope7, limitedIntercept6, 7, endIndex2);
        for (int i5 = endIndex2; i5 < this.mFixedLuxSection.length - 1; i5++) {
            double limitedSlope8 = getLimitedSlope((this.mOriginNitSection[i5 + 1] - this.mCurrentNitSection[i5]) / (this.mFixedLuxSection[i5 + 1] - this.mFixedLuxSection[i5]), i5);
            updateDragCurveForSection(limitedSlope8, this.mCurrentNitSection[i5] - (this.mFixedLuxSection[i5] * limitedSlope8), i5, i5 + 1);
        }
        SElog.d(TAG, "mLuxSectionIndex > 7, 2000 - 10000lux");
        printLog();
    }

    private void updateDragCurveForSection(double limitedSlope, double limitedIntercept, int startSectionIndex, int endSectionIndex) {
        if (endSectionIndex > startSectionIndex) {
            for (int i = startSectionIndex; i < endSectionIndex; i++) {
                this.mCurrentCurveSlopeParams[i][0] = limitedSlope;
                this.mCurrentCurveSlopeParams[i][1] = limitedIntercept;
                this.mCurrentNitSection[i] = getLimitedCurveNit((this.mCurrentCurveSlopeParams[i][0] * this.mFixedLuxSection[i]) + this.mCurrentCurveSlopeParams[i][1]);
                this.mCurrentNitSection[i + 1] = getLimitedCurveNit((this.mCurrentCurveSlopeParams[i][0] * this.mFixedLuxSection[i + 1]) + this.mCurrentCurveSlopeParams[i][1]);
                if (this.mCurrentNitSection[i] == this.mCurrentNitSection[i + 1]) {
                    this.mCurrentCurveSlopeParams[i][0] = 0.0d;
                    this.mCurrentCurveSlopeParams[i][1] = this.mCurrentNitSection[i];
                }
            }
            return;
        }
        for (int i2 = endSectionIndex; i2 < startSectionIndex; i2++) {
            this.mCurrentCurveSlopeParams[i2][0] = limitedSlope;
            this.mCurrentCurveSlopeParams[i2][1] = limitedIntercept;
            this.mCurrentNitSection[i2] = getLimitedCurveNit((this.mCurrentCurveSlopeParams[i2][0] * this.mFixedLuxSection[i2]) + this.mCurrentCurveSlopeParams[i2][1]);
            this.mCurrentNitSection[i2 + 1] = getLimitedCurveNit((this.mCurrentCurveSlopeParams[i2][0] * this.mFixedLuxSection[i2 + 1]) + this.mCurrentCurveSlopeParams[i2][1]);
            if (this.mCurrentNitSection[i2] == this.mCurrentNitSection[i2 + 1]) {
                this.mCurrentCurveSlopeParams[i2][0] = 0.0d;
                this.mCurrentCurveSlopeParams[i2][1] = this.mCurrentNitSection[i2];
            }
        }
    }

    private int getLuxSectionIndex(double dragLux) {
        int luxSectionIndex = 0;
        int i = 0;
        while (true) {
            if (i < this.mFixedLuxSection.length - 1) {
                if (dragLux < this.mFixedLuxSection[i] || dragLux >= this.mFixedLuxSection[i + 1]) {
                    i++;
                } else {
                    luxSectionIndex = i;
                    break;
                }
            } else {
                break;
            }
        }
        if (Math.abs(dragLux - this.mFixedLuxSection[this.mFixedLuxSection.length - 1]) < 1.0E-4d) {
            luxSectionIndex = this.mFixedLuxSection.length - 1;
        }
        SElog.d(TAG, "getLuxSectionIndex = " + luxSectionIndex);
        return luxSectionIndex;
    }

    private double getLimitedSlope(double tempSlope, int luxScetionIndex) {
        if (tempSlope > this.mFixedLimitedCurveSlopeParams[luxScetionIndex][1]) {
            double limitedSlope = this.mFixedLimitedCurveSlopeParams[luxScetionIndex][1];
            return limitedSlope;
        }
        if (tempSlope >= this.mFixedLimitedCurveSlopeParams[luxScetionIndex][0]) {
            return tempSlope;
        }
        double limitedSlope2 = this.mFixedLimitedCurveSlopeParams[luxScetionIndex][0];
        return limitedSlope2;
    }

    private boolean copyNitSection(double[] currentNitSection, double[] preNitSection) {
        if (currentNitSection == null || preNitSection == null || currentNitSection.length != preNitSection.length) {
            return false;
        }
        for (int i = 0; i < currentNitSection.length; i++) {
            preNitSection[i] = currentNitSection[i];
        }
        return true;
    }

    private boolean copySlopeParams(double[][] currentCurveSlopeParams, double[][] preCurveSlopeParams) {
        if (currentCurveSlopeParams == null || preCurveSlopeParams == null || currentCurveSlopeParams.length != preCurveSlopeParams.length) {
            return false;
        }
        for (int i = 0; i < currentCurveSlopeParams.length; i++) {
            try {
                for (int j = 0; j < currentCurveSlopeParams[0].length; j++) {
                    preCurveSlopeParams[i][j] = currentCurveSlopeParams[i][j];
                }
            } catch (Exception e) {
                return true;
            }
        }
        return true;
    }

    private double getLimitedCurveNit(double currentNit) {
        if (currentNit >= 800.0d) {
            return 800.0d;
        }
        if (currentNit <= 2.0d) {
            return 2.0d;
        }
        return currentNit;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public String getVersion() {
        return "3";
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public String getLuxSecStr() {
        String str = "";
        for (int i = 0; i < this.mFixedLuxSection.length; i++) {
            str = str + this.mFixedLuxSection[i] + ",";
        }
        return str;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public String getBrSecStr() {
        String str = "";
        for (int i = 0; i < this.mCurrentNitSection.length; i++) {
            str = str + this.mCurrentNitSection[i] + ",";
        }
        return str;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public String getSlopeBrStr() {
        String str = "";
        for (int i = 0; i < this.mCurrentCurveSlopeParams.length; i++) {
            str = str + this.mCurrentCurveSlopeParams[i][0] + "," + this.mCurrentCurveSlopeParams[i][1] + ";";
        }
        return str;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void setCurveParam(String nitStr, String luxStr, String slopeBrStr) {
        setCurveLuxBr(nitStr, this.mCurrentNitSection);
        setCurveSlopeBr(slopeBrStr, this.mCurrentCurveSlopeParams);
        printLog();
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve
    protected void setCurveLuxBr(String str, double[] sec) {
        try {
            String[] temp = str.split("\\,");
            for (int i = 0; i < temp.length; i++) {
                sec[i] = Double.parseDouble(temp[i]);
            }
        } catch (Exception e) {
            SElog.i(TAG, "setCurveLuxBr str: " + str + "; failed: " + e);
        }
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve
    protected void setCurveSlopeBr(String str, double[][] sec) {
        try {
            String[] temp1 = str.split("\\;");
            for (int i = 0; i < temp1.length; i++) {
                String[] temp2 = temp1[i].split("\\,");
                for (int j = 0; j < temp2.length; j++) {
                    sec[i][j] = Double.valueOf(temp2[j]).doubleValue();
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "setCurveSlopeBr str: " + str + "; failed: " + e);
        }
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve
    protected void printLog() {
        String log = "";
        for (int i = 0; i < this.mFixedDragRecord.length; i++) {
            log = log + "[" + i + "] = " + this.mFixedDragRecord[i][0] + ", " + this.mFixedDragRecord[i][1] + "; ";
        }
        SElog.i(TAG, "recordLuxBr : " + log);
        String log2 = "";
        for (int i2 = 0; i2 < this.mFixedLuxSection.length; i2++) {
            log2 = log2 + this.mFixedLuxSection[i2] + "; ";
        }
        SElog.i(TAG, "luxSec = " + log2);
        String log3 = "";
        for (int i3 = 0; i3 < this.mCurrentNitSection.length; i3++) {
            log3 = log3 + this.mCurrentNitSection[i3] + "; ";
        }
        SElog.i(TAG, "brSec = " + log3);
        String log4 = "";
        for (int i4 = 0; i4 < this.mCurrentCurveSlopeParams.length; i4++) {
            log4 = log4 + "[" + i4 + "] = " + this.mCurrentCurveSlopeParams[i4][0] + ", " + this.mCurrentCurveSlopeParams[i4][1] + "; ";
        }
        SElog.i(TAG, "slopeBr: " + log4);
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void resetParam() {
        copyNitSection(this.mOriginNitSection, this.mPreNitSection);
        copyNitSection(this.mOriginNitSection, this.mCurrentNitSection);
        copySlopeParams(this.mOriginCurveSlopeParams, this.mCurrentCurveSlopeParams);
        copySlopeParams(this.mOriginCurveSlopeParams, this.mPreCurveSlopeParams);
        copySlopeParams(this.mOriginDragRecord, this.mFixedDragRecord);
        this.mDragLux = -1.0d;
        this.mDragNit = -1.0d;
        this.mLuxSectionIndex = -1;
        SElog.d(TAG, "reset Param");
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public double calcBrightness(double Lux) {
        int lux = clampLux(Lux);
        for (int i = 0; i < this.slopeBr.length; i++) {
            if (lux >= this.mFixedLuxSection[i] && lux <= this.mFixedLuxSection[i + 1]) {
                double br = (lux * this.mCurrentCurveSlopeParams[i][0]) + this.mCurrentCurveSlopeParams[i][1];
                return br;
            }
        }
        return 30.0d;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public double calcUpNit(double lux, double nit) {
        double upThresNit = 0.0d;
        double lux2 = clampLux(lux);
        int i = 0;
        while (true) {
            if (i >= this.luxThresholdSection.length) {
                break;
            }
            if (lux2 > this.luxThresholdSection[i]) {
                i++;
            } else {
                upThresNit = ((this.upThresNitParams[i][0] * lux2) + this.upThresNitParams[i][1]) * nit;
                break;
            }
        }
        SElog.i(TAG, "calcUpNit lux = " + lux2 + ", nit = " + nit + ", upThresNit = " + upThresNit);
        printLog();
        return upThresNit;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve, com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public double calcDownNit(double lux, double nit) {
        double downThresNit = 0.0d;
        int i = 0;
        while (true) {
            if (i >= this.luxThresholdSection.length) {
                break;
            }
            if (lux > this.luxThresholdSection[i]) {
                i++;
            } else {
                downThresNit = ((this.downThresNitParams[i][0] * lux) + this.downThresNitParams[i][1]) * nit;
                break;
            }
        }
        SElog.i(TAG, "calcDownNit lux = " + lux + ", nit = " + nit + ", downThresNit = " + downThresNit);
        return downThresNit;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve
    public double calcLuxFromNit(double lux, double nit, boolean upDown) {
        double resultLux = getLuxFromNit(nit, upDown);
        double curveMaxNit = this.mCurveMaxNit > 0.0d ? this.mCurveMaxNit : this.mCurrentNitSection[this.mCurrentNitSection.length - 1];
        if (nit < this.mCurrentNitSection[0]) {
            resultLux = -1.0d;
        } else if (nit > curveMaxNit) {
            resultLux = getLuxFromNit(curveMaxNit, upDown);
        }
        if (upDown && (Math.abs(10000.0d - lux) < 1.0E-4d || calcBrightness(lux) >= curveMaxNit)) {
            resultLux = 10001.0d;
        }
        SElog.d(TAG, "calcLuxFromNit lux =" + lux + ", nit = " + nit + ", resultLux = " + resultLux);
        return resultLux;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve
    public void setCurveMaxNit(double maxNit) {
        this.mCurveMaxNit = Math.min(maxNit, 800.0d);
    }

    private double getLuxFromNit(double nit, boolean upDown) {
        for (int i = 0; i < this.mCurrentNitSection.length - 1; i++) {
            if (nit >= this.mCurrentNitSection[i] && nit <= this.mCurrentNitSection[i + 1]) {
                if (this.mCurrentCurveSlopeParams[i][0] == 0.0d) {
                    if (upDown) {
                        double resultLux = this.mCurrentNitSection[i];
                        return resultLux;
                    }
                    double resultLux2 = this.mCurrentNitSection[i + 1];
                    return resultLux2;
                }
                double resultLux3 = (nit - this.mCurrentCurveSlopeParams[i][1]) / this.mCurrentCurveSlopeParams[i][0];
                return resultLux3;
            }
        }
        return -1.0d;
    }

    private boolean checkMonotonicCurve() {
        boolean isMonotonicIncreasing = true;
        int i = 0;
        while (true) {
            if (i >= this.mCurrentNitSection.length - 1) {
                break;
            }
            if (this.mCurrentNitSection[i] <= this.mCurrentNitSection[i + 1]) {
                i++;
            } else {
                isMonotonicIncreasing = false;
                break;
            }
        }
        if (isMonotonicIncreasing || this.mFixedDragRecord[0][1] <= 0.0d || this.mFixedDragRecord[1][1] <= 0.0d) {
            return true;
        }
        if (this.mDragLux < this.mFixedDragLuxSection[0]) {
            this.mFixedDragRecord[1][0] = -1.0d;
            this.mFixedDragRecord[1][1] = -1.0d;
        } else {
            this.mFixedDragRecord[0][0] = -1.0d;
            this.mFixedDragRecord[0][1] = -1.0d;
        }
        return false;
    }
}
