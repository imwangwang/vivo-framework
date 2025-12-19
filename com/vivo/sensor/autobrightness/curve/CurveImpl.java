package com.vivo.sensor.autobrightness.curve;

import com.vivo.sensor.autobrightness.curve.brightcurve.BaseCurve;
import com.vivo.sensor.autobrightness.curve.brightcurve.OriginBrightCurve;
import com.vivo.sensor.autobrightness.curve.brightcurve.RiderCurve;
import com.vivo.sensor.autobrightness.curve.nitcurve.BaseNitCurve;
import com.vivo.sensor.autobrightness.curve.nitcurve.OriginNitCurve;
import com.vivo.sensor.autobrightness.curve.nitcurve.PersonalNitCurveA;
import com.vivo.sensor.autobrightness.curve.nitcurve.PersonalNitCurveB;
import com.vivo.sensor.autobrightness.curve.nitcurve.PersonalNitCurveC;
import com.vivo.sensor.autobrightness.curve.nitcurve.PersonalNitCurveD;
import com.vivo.sensor.autobrightness.curve.nitcurve.RiderNitCurve;
import com.vivo.sensor.autobrightness.curve.nitcurve.VicoNitCurve;
import com.vivo.sensor.autobrightness.curve.scenecurve.CameraNitCurve;
import com.vivo.sensor.autobrightness.curve.scenecurve.DriveNitCurve;
import com.vivo.sensor.autobrightness.curve.scenecurve.GameNitCurve;
import com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurve;
import com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurveV2;
import com.vivo.sensor.autobrightness.curve.usercurve.UserModifyCurveV3;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class CurveImpl {
    public static final String CAMERA_SCENE_CURVE_NAME = "_camera";
    public static final String DRIVE_SCENE_CURVE_NAME = "_drive";
    public static final String GAME_SCENE_CURVE_NAME = "_game";
    public static final String PERSONAL_A_CURVE_NAME = "personalA";
    public static final String PERSONAL_B_CURVE_NAME = "personalB";
    public static final String PERSONAL_C_CURVE_NAME = "personalC";
    public static final String PERSONAL_D_CURVE_NAME = "personalD";
    public static final String RIDER_BASE_CURVE_NAME = "rider";
    private static final String TAG = "CurveImpl";
    public static final String VICO_BASE_CURVE_NAME = "vico";
    private static int deviceState = -1;
    private boolean isDisplayLandscape;
    private boolean isUserSettings;
    private String mCurveName;
    private int mCurveVersion;
    private BaseCurve mOriginCurve;
    private BaseNitCurve mOriginNitCurve;
    private boolean mSupportDragCurveUseNit;
    private boolean mSupportOrignCurveUserNit;
    private UserModifyCurve mUserCurve;
    private boolean useNitThreshold;

    public CurveImpl(int ver) {
        this.isUserSettings = false;
        this.isDisplayLandscape = false;
        this.useNitThreshold = false;
        this.mCurveVersion = -1;
        this.mCurveName = "default";
        this.mSupportOrignCurveUserNit = false;
        this.mSupportDragCurveUseNit = false;
        this.mOriginCurve = OriginBrightCurve.getInstance();
        this.mOriginNitCurve = OriginNitCurve.getInstance();
        this.mUserCurve = getUserCurve(this.mOriginCurve, ver);
    }

    public CurveImpl(int ver, String curveName) {
        this.isUserSettings = false;
        this.isDisplayLandscape = false;
        this.useNitThreshold = false;
        this.mCurveVersion = -1;
        this.mCurveName = "default";
        this.mSupportOrignCurveUserNit = false;
        this.mSupportDragCurveUseNit = false;
        this.mOriginCurve = getOriginBrightCurve(curveName);
        this.mOriginNitCurve = getOriginNitCurve(curveName);
        this.mUserCurve = getUserCurve(this.mOriginCurve, ver);
        this.mCurveName = curveName;
    }

    public CurveImpl(int ver, String baseCurveName, String sceneCurveName) {
        this.isUserSettings = false;
        this.isDisplayLandscape = false;
        this.useNitThreshold = false;
        this.mCurveVersion = -1;
        this.mCurveName = "default";
        this.mSupportOrignCurveUserNit = false;
        this.mSupportDragCurveUseNit = false;
        this.mOriginCurve = getOriginBrightCurve(baseCurveName);
        if ("_camera".equals(sceneCurveName)) {
            this.mOriginNitCurve = new CameraNitCurve(getOriginNitCurve(baseCurveName));
        } else if ("_game".equals(sceneCurveName)) {
            this.mOriginNitCurve = new GameNitCurve(getOriginNitCurve(baseCurveName));
        } else if ("_drive".equals(sceneCurveName)) {
            this.mOriginNitCurve = new DriveNitCurve(getOriginNitCurve(baseCurveName));
        } else {
            this.mOriginNitCurve = OriginNitCurve.getInstance();
        }
        SElog.d(TAG, "CurveImpl baseCurveName: " + baseCurveName + "; sceneCurveName:" + sceneCurveName);
        this.mUserCurve = getUserCurve(this.mOriginCurve, ver);
        this.mCurveName = baseCurveName + sceneCurveName;
    }

    private BaseCurve getOriginBrightCurve(String curveName) {
        if ("rider".equals(curveName)) {
            return RiderCurve.getInstance();
        }
        return OriginBrightCurve.getInstance();
    }

    public BaseNitCurve getOriginNitCurve(String curveName) {
        if ("rider".equals(curveName)) {
            return RiderNitCurve.getInstance();
        }
        if (PERSONAL_A_CURVE_NAME.equals(curveName)) {
            return PersonalNitCurveA.getInstance();
        }
        if (PERSONAL_B_CURVE_NAME.equals(curveName)) {
            return PersonalNitCurveB.getInstance();
        }
        if (PERSONAL_C_CURVE_NAME.equals(curveName)) {
            return PersonalNitCurveC.getInstance();
        }
        if (PERSONAL_D_CURVE_NAME.equals(curveName)) {
            return PersonalNitCurveD.getInstance();
        }
        if ("vico".equals(curveName)) {
            return VicoNitCurve.getInstance();
        }
        return OriginNitCurve.getInstance();
    }

    public UserModifyCurve getUserCurve(BaseCurve curve, int ver) {
        this.mCurveVersion = ver;
        if (ver == 2) {
            return new UserModifyCurveV2(curve);
        }
        if (ver == 3) {
            this.mSupportDragCurveUseNit = true;
            return new UserModifyCurveV3(curve);
        }
        return new UserModifyCurve(curve);
    }

    public double calcOriginBrightness(double lux) {
        return this.mOriginCurve.calcBrightness(lux);
    }

    public double calcOriginBrightnessNit(double lux) {
        return this.mOriginNitCurve.calcNitBrightness(lux);
    }

    public double calcBrightness(double lux) {
        if (this.isUserSettings) {
            double brightness = this.mUserCurve.calcBrightness(lux);
            return handleFloatCurve(brightness, (int) lux);
        }
        double brightness2 = this.mOriginCurve.calcBrightness(lux);
        return brightness2;
    }

    public double calcNitBrightness(double lux) {
        if (this.isUserSettings) {
            double brightness = this.mUserCurve.calcBrightness(lux);
            return handleFloatCurve(brightness, (int) lux);
        }
        double brightness2 = this.mOriginNitCurve.calcNitBrightness(lux);
        return brightness2;
    }

    public double calcUpLux(double lux) {
        double lux2 = Math.round(lux);
        if (this.isUserSettings) {
            return this.mUserCurve.calcUpLux(lux2);
        }
        return this.mOriginCurve.calcUpLux(lux2);
    }

    public double calcDownLux(double lux) {
        double lux2 = Math.round(lux);
        if (this.isDisplayLandscape) {
            if (this.isUserSettings) {
                return this.mUserCurve.calcLandScapeDownLux(lux2);
            }
            return this.mOriginCurve.calcLandScapeDownLux(lux2);
        }
        if (this.isUserSettings) {
            return this.mUserCurve.calcDownLux(lux2);
        }
        return this.mOriginCurve.calcDownLux(lux2);
    }

    public double calcUpNit(double lux, double nit) {
        double lux2 = Math.round(lux);
        if (this.isUserSettings) {
            return this.mUserCurve.calcUpNit(lux2, nit);
        }
        return this.mOriginNitCurve.calcDefaultUpNit(lux2, nit);
    }

    public double calcDownNit(double lux, double nit) {
        double lux2 = Math.round(lux);
        if (this.isUserSettings) {
            return this.mUserCurve.calcDownNit(lux2, nit);
        }
        return this.mOriginNitCurve.calcDefaultDownNit(lux2, nit);
    }

    public double calcLuxFromNit(double lux, double nit, boolean upDown) {
        if (this.isUserSettings) {
            return this.mUserCurve.calcLuxFromNit(lux, nit, upDown);
        }
        return this.mOriginNitCurve.calcLuxFromNit(lux, nit, upDown);
    }

    public void setUserModifyInfo(double lux, int modifyBr, double modifyNit) {
        this.isUserSettings = true;
        this.mUserCurve.setModifyInfo(lux, modifyBr, modifyNit);
    }

    public void setUserSettings(boolean flag) {
        this.isUserSettings = flag;
    }

    public boolean getUserSetting() {
        return this.isUserSettings;
    }

    public String getBrSecStr() {
        return this.mUserCurve.getBrSecStr();
    }

    public String getLuxSecStr() {
        return this.mUserCurve.getLuxSecStr();
    }

    public String getSlopeBrStr() {
        return this.mUserCurve.getSlopeBrStr();
    }

    public String getVersion() {
        return this.mUserCurve.getVersion();
    }

    public void setCurveParam(String brStr, String luxStr, String slopeBrStr) {
        this.mUserCurve.setCurveParam(brStr, luxStr, slopeBrStr);
    }

    public void resetParam() {
        this.mUserCurve.resetParam();
    }

    public void setUseDynamicCurve(boolean flag) {
        this.mUserCurve.setUseDynamicCurve(flag);
    }

    public double handleFloatCurve(double originBrightness, int lux) {
        return this.mUserCurve.handleFloatCurve(originBrightness, lux);
    }

    public void setLimmitSlope(boolean needlimit) {
        this.mUserCurve.setLimmitSlope(needlimit);
    }

    public void setDisplayLandscape(boolean landscape) {
        this.isDisplayLandscape = landscape;
    }

    public void setUseNitThreshold(boolean nitThreshold) {
        this.useNitThreshold = nitThreshold;
    }

    public boolean getUseNitThreshold() {
        return this.useNitThreshold;
    }

    public static int getDeviceState() {
        return deviceState;
    }

    public static void setDeviceState(int state) {
        deviceState = state;
    }

    public boolean getSupportDragCurveUseNit() {
        return this.mSupportDragCurveUseNit;
    }

    public void setCurveMaxNit(double maxNit) {
        this.mUserCurve.setCurveMaxNit(maxNit);
    }

    public String getCurveName() {
        return this.mCurveName;
    }
}
