package com.vivo.sensor.autobrightness.curve.usercurve;

import com.vivo.sensor.autobrightness.curve.brightcurve.BaseCurve;
import com.vivo.sensor.common.SElog;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.lang.reflect.Array;

/* loaded from: classes.dex */
public class UserModifyCurve implements IUserModifyCurve {
    private static final String TAG = "UserModifyCurve";
    private static final String USER_MODIFY_VERSION = "1";
    protected BaseCurve mOriginCurve;
    protected double[][] recordLuxBr = (double[][]) Array.newInstance((Class<?>) Double.TYPE, 10, 4);
    protected double[] luxSection = new double[16];
    protected double[] brSection = new double[16];
    protected double[][] slopeBr = (double[][]) Array.newInstance((Class<?>) Double.TYPE, 15, 2);
    protected double[] mDragCurveSlope = {150.0d, 150.0d, 150.0d, 6.0d, 6.0d, 6.0d, 8.0d, 8.0d, 8.0d, 8.0d, 8.0d, 8.0d, 8.0d, 8.0d, 8.0d};

    public UserModifyCurve(BaseCurve originCurve) {
        this.mOriginCurve = originCurve;
        resetParam();
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void resetParam() {
        setNegativeArray(this.recordLuxBr);
        setNegativeArray(this.luxSection);
        setNegativeArray(this.brSection);
        setNegativeArray(this.slopeBr);
    }

    protected void setNegativeArray(double[] array) {
        for (int i = 0; i < array.length; i++) {
            array[i] = -1.0d;
        }
    }

    protected void setNegativeArray(int[][] array) {
        for (int[] iArr : array) {
            for (int j = 0; j < array[0].length; j++) {
                iArr[j] = -1;
            }
        }
    }

    protected void setNegativeArray(double[][] array) {
        for (double[] dArr : array) {
            for (int j = 0; j < array[0].length; j++) {
                dArr[j] = -1.0d;
            }
        }
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public String getLuxSecStr() {
        String str = "";
        for (int i = 0; i < this.luxSection.length; i++) {
            str = str + this.luxSection[i] + ",";
        }
        return str;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public String getBrSecStr() {
        String str = "";
        for (int i = 0; i < this.brSection.length; i++) {
            str = str + this.brSection[i] + ",";
        }
        return str;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public String getSlopeBrStr() {
        String str = "";
        for (int i = 0; i < this.slopeBr.length; i++) {
            str = str + this.slopeBr[i][0] + "," + this.slopeBr[i][1] + ";";
        }
        return str;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void setCurveParam(String brStr, String luxStr, String slopeBrStr) {
        setCurveLuxBr(brStr, this.brSection);
        setCurveLuxBr(luxStr, this.luxSection);
        setCurveSlopeBr(slopeBrStr, this.slopeBr);
        printLog();
    }

    protected void setCurveLuxBr(String str, double[] sec) {
        try {
            String[] temp = str.split("\\,");
            for (int i = 0; i < temp.length; i++) {
                sec[i] = Double.valueOf(temp[i]).doubleValue();
            }
        } catch (Exception e) {
            SElog.i(TAG, "setCurveLuxBr str: " + str + "; failed: " + e);
        }
    }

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

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public double calcBrightness(double lux) {
        double br = 30.0d;
        double lux2 = clampLux(lux);
        for (int i = 0; i < this.slopeBr.length; i++) {
            if (lux2 >= this.luxSection[i] && lux2 <= this.luxSection[i + 1]) {
                br = Math.floor((this.slopeBr[i][0] * lux2) + this.slopeBr[i][1]);
            }
        }
        return br;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public double calcUpLux(double Lux) {
        double originUpLux;
        double upLux;
        double upStep;
        int lux = clampLux(Lux);
        double originUpLux2 = this.mOriginCurve.calcUpLux(lux);
        double origin30LuxBr = this.mOriginCurve.calcBrightness(30.0d);
        double currentUserBr = calcBrightness(lux);
        double upUserBr = calcBrightness(originUpLux2);
        if (lux < 10000 && currentUserBr < 16383.0d) {
            if (currentUserBr > origin30LuxBr) {
                originUpLux = originUpLux2;
                upLux = this.mOriginCurve.calcBrightness(250.0d) - this.mOriginCurve.calcBrightness(40.0d);
                upStep = 10.0d;
            } else {
                originUpLux = originUpLux2;
                upLux = this.mOriginCurve.calcBrightness(5.0d) - this.mOriginCurve.calcBrightness(2.0d);
                upStep = 3.0d;
            }
            while (upUserBr - currentUserBr <= upLux && upUserBr < 16383.0d && originUpLux < 1000.0d) {
                double originUpLux3 = originUpLux + upStep;
                upUserBr = calcBrightness(originUpLux3);
                originUpLux = originUpLux3;
            }
            if (originUpLux > 10000.0d || upUserBr >= 16383.0d) {
                return 10000.0d;
            }
            return originUpLux;
        }
        return 10001.0d;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public double calcDownLux(double Lux) {
        double originDownLux;
        double downLux;
        double downStep;
        double originDownLux2 = this.mOriginCurve.calcDownLux(Lux);
        double origin30LuxBr = this.mOriginCurve.calcBrightness(30.0d);
        double downUserBr = calcBrightness(originDownLux2);
        double currentUserBr = calcBrightness(Lux);
        if (currentUserBr > origin30LuxBr) {
            originDownLux = originDownLux2;
            downLux = this.mOriginCurve.calcBrightness(250.0d) - this.mOriginCurve.calcBrightness(40.0d);
            downStep = 10.0d;
        } else {
            originDownLux = originDownLux2;
            downLux = this.mOriginCurve.calcBrightness(4.0d) - this.mOriginCurve.calcBrightness(2.0d);
            downStep = 1.0d;
        }
        while (Math.abs(downUserBr - currentUserBr) <= downLux && originDownLux >= 0.0d) {
            double originDownLux3 = originDownLux - downStep;
            downUserBr = calcBrightness(originDownLux3);
            originDownLux = originDownLux3;
        }
        if (originDownLux < 0.0d) {
            return -1.0d;
        }
        return originDownLux;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public double calcUpNit(double Lux, double nit) {
        return nit;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public double calcDownNit(double Lux, double nit) {
        return nit;
    }

    public double calcLuxFromNit(double lux, double nit, boolean upDown) {
        return lux;
    }

    public double calcLandScapeDownLux(double Lux) {
        double originDownLux;
        double downLux;
        double downStep;
        double originDownLux2 = this.mOriginCurve.calcLandScapeDownLux(Lux);
        double origin30LuxBr = this.mOriginCurve.calcBrightness(30.0d);
        double downUserBr = calcBrightness(originDownLux2);
        double currentUserBr = calcBrightness(Lux);
        if (currentUserBr > origin30LuxBr) {
            originDownLux = originDownLux2;
            downLux = this.mOriginCurve.calcBrightness(250.0d) - this.mOriginCurve.calcBrightness(40.0d);
            downStep = 10.0d;
        } else {
            originDownLux = originDownLux2;
            downLux = this.mOriginCurve.calcBrightness(4.0d) - this.mOriginCurve.calcBrightness(2.0d);
            downStep = 1.0d;
        }
        while (Math.abs(downUserBr - currentUserBr) <= downLux && originDownLux >= 0.0d) {
            double originDownLux3 = originDownLux - downStep;
            downUserBr = calcBrightness(originDownLux3);
            originDownLux = originDownLux3;
        }
        if (originDownLux < 0.0d) {
            return -1.0d;
        }
        return originDownLux;
    }

    protected int clampLux(double lux) {
        int clampLux = Math.round((float) lux);
        if (lux < 0.0d) {
            clampLux = 0;
        }
        if (lux > 10000.0d) {
            return DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
        }
        return clampLux;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void setModifyInfo(double Lux, int brightness, double nit) {
        SElog.i(TAG, "setModifyInfo: lux = " + Lux + "; br = " + brightness);
        int lux = clampLux(Lux);
        insertLuxPoint(lux, brightness);
        deleteIncorrentPoint(lux, brightness);
        generateUserLuxBr(lux, brightness);
        calcUserCurveSlope();
        adjustUserCurveSlope(lux);
        printLog();
    }

    protected void insertLuxPoint(int lux, int brightness) {
        double[] luxSection = {0.0d, 10.0d, 50.0d, 215.0d, 600.0d, 1200.0d, 3500.0d, 5000.0d, 7500.0d, 10001.0d};
        for (int i = 0; i < luxSection.length; i++) {
            if (lux <= luxSection[i]) {
                this.recordLuxBr[i][0] = lux;
                this.recordLuxBr[i][1] = brightness;
                return;
            }
        }
    }

    protected void deleteIncorrentPoint(int lux, int brightness) {
        deletePointByBright(lux, brightness);
        deletePointByLux(lux, brightness);
    }

    protected void deletePointByBright(int lux, int brightness) {
        int pos = getLuxPosition(this.recordLuxBr, lux);
        if (pos == -1) {
            return;
        }
        for (int i = 0; i < pos; i++) {
            if (this.recordLuxBr[i][1] > brightness) {
                this.recordLuxBr[i][0] = -1.0d;
                this.recordLuxBr[i][1] = -1.0d;
            }
        }
        for (int i2 = pos + 1; i2 > this.recordLuxBr.length; i2++) {
            if (this.recordLuxBr[i2][1] < brightness) {
                this.recordLuxBr[i2][0] = -1.0d;
                this.recordLuxBr[i2][1] = -1.0d;
            }
        }
    }

    protected void deletePointByLux(int lux, int brightness) {
        int[] luxInterval = {5, 10, 30, 120, 400, 600, 1000, 1000, 1000, 2000, 3000};
        int pos = getLuxPosition(this.recordLuxBr, lux);
        if (pos != -1) {
            if (pos - 1 > -1 && this.recordLuxBr[pos - 1][0] != -1.0d) {
                double deltaLux = this.recordLuxBr[pos][0] - this.recordLuxBr[pos - 1][0];
                if (deltaLux < luxInterval[pos - 1]) {
                    this.recordLuxBr[pos - 1][0] = -1.0d;
                    this.recordLuxBr[pos - 1][1] = -1.0d;
                }
            }
            if (pos + 1 < this.recordLuxBr.length - 1) {
                double deltaLux2 = this.recordLuxBr[pos + 1][0] - this.recordLuxBr[pos][0];
                if (deltaLux2 < luxInterval[pos]) {
                    this.recordLuxBr[pos + 1][0] = -1.0d;
                    this.recordLuxBr[pos + 1][1] = -1.0d;
                }
            }
        }
    }

    protected void deletePointByThreshold(int lux, int brightness) {
        int pos = getLuxPosition(this.recordLuxBr, lux);
        if (pos == -1) {
            return;
        }
        for (int i = 0; i < this.recordLuxBr.length; i++) {
            if (i != pos && this.recordLuxBr[i][0] != -1.0d && this.recordLuxBr[i][1] != -1.0d) {
                double upBr = this.mOriginCurve.calcBrightness(this.mOriginCurve.calcUpLux(lux));
                double downBr = this.mOriginCurve.calcBrightness(this.mOriginCurve.calcDownLux(lux));
                if (this.recordLuxBr[i][1] > upBr || this.recordLuxBr[i][1] < downBr) {
                    this.recordLuxBr[i][0] = -1.0d;
                    this.recordLuxBr[i][1] = -1.0d;
                }
            }
        }
    }

    protected void generateUserLuxBr(int lux, int modifyBr) {
        double[] tempLuxSec = {0.0d, 10.0d, 50.0d, 215.0d, 600.0d, 1200.0d, 2000.0d, 3000.0d, 4000.0d, 5000.0d, 7500.0d, 10000.0d, 10001.0d};
        double[][] tempLuxBr = (double[][]) Array.newInstance((Class<?>) Double.TYPE, tempLuxSec.length, 2);
        replaceRecordWithTemp(tempLuxSec, tempLuxBr);
        insertSpecialLux(tempLuxBr, 20, 13);
        insertSpecialLux(tempLuxBr, 10, 14);
        insertSpecialLux(tempLuxBr, 600, 15);
        sortLuxBr();
        deleteUserIncorrectPoint(lux, modifyBr);
    }

    protected void replaceRecordWithTemp(double[] tempLuxSec, double[][] tempLuxBr) {
        for (int i = 0; i < tempLuxBr.length; i++) {
            tempLuxBr[i][0] = tempLuxSec[i];
            tempLuxBr[i][1] = this.mOriginCurve.calcBrightness(tempLuxSec[i]);
        }
        for (int i2 = 0; i2 < this.recordLuxBr.length; i2++) {
            if (this.recordLuxBr[i2][0] != -1.0d && this.recordLuxBr[i2][1] != -1.0d) {
                int j = 0;
                while (true) {
                    if (j >= tempLuxBr.length) {
                        break;
                    }
                    if (this.recordLuxBr[i2][0] > tempLuxBr[j][0]) {
                        j++;
                    } else {
                        tempLuxBr[j][0] = this.recordLuxBr[i2][0];
                        tempLuxBr[j][1] = this.recordLuxBr[i2][1];
                        break;
                    }
                }
            }
        }
        for (int i3 = 0; i3 < tempLuxSec.length; i3++) {
            this.luxSection[i3] = tempLuxBr[i3][0];
            this.brSection[i3] = tempLuxBr[i3][1];
        }
    }

    protected void insertSpecialLux(double[][] tempLuxBr, int keyLux, int endPostion) {
        if (endPostion > this.luxSection.length - 1 || endPostion < 0) {
            return;
        }
        int pos = getLuxPosition(tempLuxBr, keyLux);
        if (pos == -1) {
            this.luxSection[endPostion] = keyLux;
            this.brSection[endPostion] = this.mOriginCurve.calcBrightness(keyLux);
        }
    }

    protected void sortLuxBr() {
        for (int i = 0; i < this.luxSection.length; i++) {
            for (int j = 1; j < this.luxSection.length - i; j++) {
                if (this.luxSection[j - 1] > this.luxSection[j]) {
                    double temp_lux = this.luxSection[j - 1];
                    double temp_br = this.brSection[j - 1];
                    this.luxSection[j - 1] = this.luxSection[j];
                    this.brSection[j - 1] = this.brSection[j];
                    this.luxSection[j] = temp_lux;
                    this.brSection[j] = temp_br;
                }
            }
        }
    }

    protected void deleteUserIncorrectPoint(int lux, int modifyBr) {
        int pos = getLuxPosition(this.luxSection, lux);
        if (pos == -1) {
            return;
        }
        for (int i = 0; i < pos; i++) {
            if (this.brSection[i] > modifyBr) {
                this.brSection[i] = modifyBr;
            }
        }
        for (int i2 = pos + 1; i2 < this.brSection.length; i2++) {
            if (this.brSection[i2] < modifyBr) {
                this.brSection[i2] = modifyBr;
            }
        }
        sortBrArray(this.brSection);
    }

    protected void sortBrArray(double[] array) {
        for (int i = 1; i < array.length; i++) {
            if (array[i - 1] > array[i]) {
                array[i] = array[i - 1];
            }
        }
    }

    protected void calcUserCurveSlope() {
        for (int i = 1; i < this.luxSection.length && i <= this.slopeBr.length; i++) {
            double brightness = this.brSection[i] - this.brSection[i - 1];
            double lux = this.luxSection[i] - this.luxSection[i - 1];
            if (this.luxSection[i - 1] != this.luxSection[i]) {
                this.slopeBr[i - 1][0] = brightness / lux;
                this.slopeBr[i - 1][1] = this.brSection[i] - (this.luxSection[i] * this.slopeBr[i - 1][0]);
            } else {
                this.slopeBr[i - 1][0] = 0.0d;
                this.slopeBr[i - 1][1] = this.luxSection[i];
            }
        }
    }

    protected void adjustUserCurveSlope(int lux) {
        int pos = getLuxPosition(this.luxSection, lux);
        if (pos == -1 || pos > this.slopeBr.length - 1) {
            return;
        }
        adjustSmallerLuxSlope(this.mDragCurveSlope, pos);
        adjustLargerLuxSlope(this.mDragCurveSlope, pos);
    }

    protected void adjustSmallerLuxSlope(double[] temp_slope, int pos) {
        for (int i = pos; i > 0; i--) {
            if (this.slopeBr[i - 1][0] > temp_slope[i - 1]) {
                this.brSection[i - 1] = (int) (this.brSection[i] - (temp_slope[i - 1] * (this.luxSection[i] - this.luxSection[i - 1])));
                this.slopeBr[i - 1][0] = temp_slope[i - 1];
                this.slopeBr[i - 1][1] = (int) (this.brSection[i] - (temp_slope[i - 1] * this.luxSection[i]));
                if (i > 1) {
                    if (this.luxSection[i - 2] != this.luxSection[i - 1]) {
                        this.slopeBr[i - 2][0] = (this.brSection[i - 1] - this.brSection[i - 2]) / (this.luxSection[i - 1] - this.luxSection[i - 2]);
                        this.slopeBr[i - 2][1] = this.brSection[i - 1] - (this.slopeBr[i - 2][0] * this.luxSection[i - 1]);
                    } else {
                        this.slopeBr[i - 2][0] = 0.0d;
                        this.slopeBr[i - 2][1] = this.brSection[i - 1];
                    }
                }
            }
        }
    }

    protected void adjustLargerLuxSlope(double[] temp_slope, int pos) {
        for (int i = pos; i < this.slopeBr.length; i++) {
            if (i > 0 && this.slopeBr[i][0] > temp_slope[i - 1]) {
                this.brSection[i + 1] = (int) (this.brSection[i] + (temp_slope[i - 1] * (this.luxSection[i + 1] - this.luxSection[i])));
                this.slopeBr[i][0] = temp_slope[i - 1];
                this.slopeBr[i][1] = this.brSection[i] - (this.slopeBr[i][0] * this.luxSection[i]);
                if (i < this.slopeBr.length - 1) {
                    if (this.luxSection[i + 1] != this.luxSection[i + 2]) {
                        this.slopeBr[i + 1][0] = (this.brSection[i + 2] - this.brSection[i + 1]) / (this.luxSection[i + 2] - this.luxSection[i + 1]);
                        this.slopeBr[i + 1][1] = this.brSection[i + 1] - (this.slopeBr[i + 1][0] * this.luxSection[i + 1]);
                    } else {
                        this.slopeBr[i + 1][0] = 0.0d;
                        this.slopeBr[i + 1][1] = this.brSection[i + 1];
                    }
                }
            }
        }
    }

    protected int getLuxPosition(double[][] array, int lux) {
        for (int i = 0; i < array.length; i++) {
            if (Math.abs(lux - array[i][0]) < 1.0E-4d) {
                int pos = i;
                return pos;
            }
        }
        return -1;
    }

    protected int getLuxPosition(double[] array, int lux) {
        for (int i = 0; i < array.length; i++) {
            if (Math.abs(lux - array[i]) < 1.0E-4d) {
                int pos = i;
                return pos;
            }
        }
        return -1;
    }

    protected void printLog() {
        String log = "";
        for (int i = 0; i < this.recordLuxBr.length; i++) {
            log = log + "[" + i + "] = " + this.recordLuxBr[i][0] + ", " + this.recordLuxBr[i][1] + "; ";
        }
        SElog.i(TAG, "recordLuxBr : " + log);
        String log2 = "";
        for (int i2 = 0; i2 < this.luxSection.length; i2++) {
            log2 = log2 + this.luxSection[i2] + "; ";
        }
        SElog.i(TAG, "luxSec = " + log2);
        String log3 = "";
        for (int i3 = 0; i3 < this.brSection.length; i3++) {
            log3 = log3 + this.brSection[i3] + "; ";
        }
        SElog.i(TAG, "brSec = " + log3);
        String log4 = "";
        for (int i4 = 0; i4 < this.slopeBr.length; i4++) {
            log4 = log4 + "[" + i4 + "] = " + this.slopeBr[i4][0] + ", " + this.slopeBr[i4][1] + "; ";
        }
        SElog.i(TAG, "slopeBr: " + log4);
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void setUseDynamicCurve(boolean flag) {
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public double handleFloatCurve(double originBrightness, double lux) {
        return originBrightness;
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public void setLimmitSlope(boolean needlimit) {
    }

    @Override // com.vivo.sensor.autobrightness.curve.usercurve.IUserModifyCurve
    public String getVersion() {
        return "1";
    }

    public void setCurveMaxNit(double maxNit) {
    }
}
