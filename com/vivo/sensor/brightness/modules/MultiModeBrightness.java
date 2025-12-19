package com.vivo.sensor.brightness.modules;

import android.app.ActivityManager;
import android.content.Context;
import android.os.SystemProperties;
import android.provider.Settings;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.dimming.InvisibleDimmingController;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.sensor.implement.VivoSensorImpl;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.info.VivoSensorCallback;

/* loaded from: classes.dex */
public class MultiModeBrightness {
    public static final float BRIGHTNESS_OFF_FLOAT = -1.0f;
    public static final float DRVIER_MIN_BRIGHTNESS;
    public static final int LOW_POWER_MODE = 1;
    public static final int POWER_SAVE_MODE = 2;
    private static final String TAG = "MultiModeBrightness";
    private static final int TYPE_CAMERA_MODE = 2;
    private static final int TYPE_PEM_BRIGHT = 3;
    private static final int TYPE_POWER_SAVE = 1;
    private static final int TYPE_VICO_BRIGHTNESS = 4;
    private static final MultiModeBrightness instance;
    private static boolean isArdRPem = SystemProperties.get("persist.vivo.ArdR_Pem", "no").equals("yes");
    private static float mOverrideBrightnessForPem;
    private boolean isPowerSave = false;
    private boolean isCameraMode = false;
    private float powerSaveScale = 0.8f;
    private boolean isAIDriveMode = false;
    private int mAutoMode = 1;
    private float lastApparentlyBrightness = -1.0f;
    private float lastFinalApparentlyBrightness = -1.0f;
    private boolean isFirstPrintApparentlyBrightnessLog = true;
    private float colorTemperatureCoef = -1.0f;
    private float colorTemperatureBrightness = -1.0f;
    private Context mContext = AutomaticBrightnessController.getContext();

    static {
        DRVIER_MIN_BRIGHTNESS = isArdRPem ? CurveConfig.m255MapAlgo(10) : CurveConfig.lcm2Algo(CurveConfig.nit2Lcm(20.0d));
        instance = new MultiModeBrightness();
        mOverrideBrightnessForPem = -1.0f;
    }

    public static MultiModeBrightness getInstance() {
        return instance;
    }

    private MultiModeBrightness() {
    }

    public void powerSaveModeChange(boolean powerSave) {
        this.isPowerSave = powerSave;
        SElog.i(TAG, "powerSaveChange isPowerSave = " + this.isPowerSave);
        if (BrightnessConfig.useLcmSmooth()) {
            updateInvisibleBrightness(1);
            return;
        }
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.updateVivoSensorState(10);
        }
    }

    public void powerSaveScaleChange(float scale) {
        this.powerSaveScale = scale;
        SElog.i(TAG, "powerSaveScaleChange scale = " + scale);
        if (BrightnessConfig.useLcmSmooth()) {
            updateInvisibleBrightness(1);
            return;
        }
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.updateVivoSensorState(10);
        }
    }

    public void cameraModeChange(int cameraPromoteBrightnessMode) {
        this.isCameraMode = cameraPromoteBrightnessMode == 1;
        this.isFirstPrintApparentlyBrightnessLog = true;
        SElog.i(TAG, "cameraModeChange mode = " + cameraPromoteBrightnessMode + "; isCameraMode = " + this.isCameraMode);
    }

    public void vicoBrightChange() {
    }

    public void AIDriveModeChange(int mode) {
        if (mode == 1) {
            this.isAIDriveMode = true;
        } else {
            this.isAIDriveMode = false;
        }
        updateApparentBrightness();
        SElog.i(TAG, "AIdriveModeChange mode = " + mode + "; AIDriveMode = " + this.isAIDriveMode);
    }

    private void updateApparentBrightness() {
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.updateVivoSensorState(2);
        }
    }

    private void updateInvisibleBrightness(int flag) {
        InfoManager.getInstance(this.mContext).updateInvisibleBrightness(flag);
    }

    public float getBrightnessApparently(float brightness) {
        if (brightness == Float.NaN) {
            SElog.i(TAG, "brightness = " + brightness + ", just return");
            return brightness;
        }
        float finalBrightness = brightness;
        if (this.isCameraMode && !BrightnessInfo.isCameraUserDrag()) {
            finalBrightness = getCameraModeBrightness(brightness);
        }
        if (this.isAIDriveMode) {
            finalBrightness = getAIDriveModeBrightness(brightness);
        }
        if (BrightnessInfo.getAutoEnabledInfo() && SensorConfig.supportDynamicBrightness()) {
            finalBrightness = getDynamicBrightness(finalBrightness);
        }
        if (brightness <= 0.0f) {
            finalBrightness = brightness;
        }
        if (BrightnessConfig.useLcmSmooth()) {
            PemBrightness.getInstance().setApparentBrightness(finalBrightness);
        }
        if (printApparentlyBrightnessLog(brightness, finalBrightness)) {
            SElog.i(TAG, "getBrightnessApparently initial brightness = " + brightness + "; finalBrightness = " + finalBrightness + "; cameraMode = " + this.isCameraMode);
        }
        return finalBrightness;
    }

    private boolean printApparentlyBrightnessLog(float initialApparentlBrightness, float finalApparentlyBrightness) {
        boolean result = false;
        if (this.isFirstPrintApparentlyBrightnessLog || !BrightnessSynchronizer.floatEquals(initialApparentlBrightness, this.lastApparentlyBrightness) || !BrightnessSynchronizer.floatEquals(finalApparentlyBrightness, this.lastFinalApparentlyBrightness)) {
            this.isFirstPrintApparentlyBrightnessLog = false;
            result = true;
        }
        this.lastApparentlyBrightness = initialApparentlBrightness;
        this.lastFinalApparentlyBrightness = finalApparentlyBrightness;
        return result;
    }

    private float getCameraModeBrightness(float brightness) {
        if (CurveConfig.supportNit()) {
            return getCameraModeNit(brightness);
        }
        return getCameraModeLegacy(brightness);
    }

    private float getCameraModeNit(float brightness) {
        double targetNit;
        int lcm = CurveConfig.algo2Lcm(brightness);
        double curNit = CurveConfig.lcm2nit(lcm);
        double maxNit = CurveConfig.lcm2nit(BrightnessConfig.maxLcmBrightness());
        boolean isProjPromotion = BrightnessConfig.getCameraCurvePromotion();
        if (curNit <= 22.0d) {
            targetNit = 23.0d;
        } else if (curNit <= 55.0d) {
            targetNit = 90.0d;
        } else if (curNit <= 70.0d) {
            targetNit = 130.0d;
        } else if (curNit <= 116.0d) {
            targetNit = 220.0d;
        } else {
            if (curNit <= 166.0d) {
                targetNit = isProjPromotion ? 260.0d : 240.0d;
            } else if (curNit <= 190.0d) {
                targetNit = isProjPromotion ? 310.0d : 260.0d;
            } else if (curNit <= 250.0d) {
                targetNit = isProjPromotion ? 350.0d : 300.0d;
            } else {
                if (curNit <= 355.0d) {
                    targetNit = isProjPromotion ? 400.0d : 364.0d;
                } else if (curNit <= 380.0d) {
                    targetNit = isProjPromotion ? 430.0d : 400.0d;
                } else {
                    targetNit = maxNit;
                }
            }
        }
        int lcm2 = CurveConfig.nit2Lcm(targetNit);
        float target = CurveConfig.lcm2Algo(lcm2);
        return target;
    }

    private float getCameraModeLegacy(float brightness) {
        float target;
        float brightness2 = CurveConfig.algoMap255(brightness) / 255.0f;
        if (brightness2 <= 0.047058824f) {
            target = 0.050980393f;
        } else if (brightness2 <= 0.08627451f) {
            target = 0.15294118f;
        } else if (brightness2 <= 0.12941177f) {
            target = 0.23529412f;
        } else if (brightness2 <= 0.21176471f) {
            target = 0.42352942f;
        } else if (brightness2 <= 0.30588236f) {
            target = 0.4627451f;
        } else if (brightness2 <= 0.3529412f) {
            target = 0.5058824f;
        } else if (brightness2 <= 0.5882353f) {
            target = 0.5921569f;
        } else if (brightness2 <= 0.8156863f) {
            target = 0.8156863f;
        } else if (brightness2 <= 0.99607843f) {
            target = 0.9411765f;
        } else {
            target = 1.0f;
        }
        return CurveConfig.m255MapAlgo((int) (255.0f * target));
    }

    private float getAIDriveModeBrightness(float brightness) {
        if (brightness < DRVIER_MIN_BRIGHTNESS) {
            SElog.i(TAG, "reset brightness:" + brightness + " to:" + DRVIER_MIN_BRIGHTNESS);
            return DRVIER_MIN_BRIGHTNESS;
        }
        return brightness;
    }

    public float getPowerSaveBrightnessPack(float brightness) {
        if (this.isPowerSave) {
            return getPowerSaveBrightness(brightness);
        }
        return brightness;
    }

    public float getBrightnessInvisible(float brightness, int displayID, boolean finger) {
        if (brightness == Float.NaN) {
            SElog.i(TAG, "brightness = " + brightness + ", just return");
            return brightness;
        }
        float finalBrightness = brightness;
        if (BrightnessInfo.getDreBrightness()) {
            finalBrightness = AbsDreBrightness.getInstance().getDreBr(finalBrightness);
        }
        float finalBrightness2 = getPowerSaveBrightnessPack(finalBrightness);
        if (BrightnessInfo.getAutoCCTMode()) {
            finalBrightness2 = getColorTemperatureBrightness(finalBrightness2);
        }
        float finalBrightness3 = getSpecialInvisibleBrightness(GameBrightness.getInstance().getGameEyeProtectBrightness(ElderBrightness.getInstance(this.mContext).getElderBrightness(SBDBrightness.getInstance().getColorTemperatureSBDBrightness(finalBrightness2))), displayID);
        if (BrightnessConfig.isMultilevel()) {
            if (finger) {
                BrightnessInfo.setNeedPemjustScreenOn(true);
            }
            finalBrightness3 = PemBrightness.getInstance().getPemBrightness(finalBrightness3, finger);
        }
        if (!BrightnessSynchronizer.floatEquals(brightness, finalBrightness3)) {
            SElog.i(TAG, "getBrightnessInvisible initial displayID = " + displayID + "; brightness = " + brightness + "; finalBrightness = " + finalBrightness3 + "; cameraMode = " + this.isCameraMode + "; powerSave = " + this.isPowerSave + "; mOverrideBrightnessForPem = " + mOverrideBrightnessForPem);
        }
        return finalBrightness3;
    }

    public float getLcmBrightnessInvisible(float brightness, boolean invisibleBrightChange, int displayID) {
        if (brightness == Float.NaN) {
            SElog.i(TAG, "brightness = " + brightness + ", just return");
            return brightness;
        }
        float finalBrightness = getSpecialInvisibleBrightness(InvisibleDimmingController.getInstance(this.mContext).getInvisibleDimmingBrightness(brightness, invisibleBrightChange, displayID), displayID);
        if (brightness != finalBrightness) {
            SElog.i(TAG, "getBrightnessInvisible initial displayID = " + displayID + "; brightness = " + brightness + "; finalBrightness = " + finalBrightness + "; cameraMode = " + this.isCameraMode + "; powerSave = " + this.isPowerSave + "; mOverrideBrightnessForPem = " + mOverrideBrightnessForPem + "; AIdriveMode = " + this.isAIDriveMode);
        }
        return finalBrightness;
    }

    private float getPowerSaveBrightness(float brightness) {
        if (BrightnessSynchronizer.floatEquals(brightness, -1.0f)) {
            return brightness;
        }
        if (BrightnessImpl.supportNit()) {
            return getPowerSaveNit(brightness);
        }
        return brightness * this.powerSaveScale;
    }

    private float getPowerSaveNit(float brightness) {
        int lcm = CurveConfig.algo2Lcm(brightness);
        double nit = CurveConfig.lcm2nit(lcm);
        double powerSaveNit = this.powerSaveScale * nit;
        int powerLcm = CurveConfig.nit2Lcm(powerSaveNit);
        return CurveConfig.lcm2Algo(powerLcm);
    }

    public void setScreenBrightnessOverrideFromPem(int brightness) {
        if (brightness > 0) {
            mOverrideBrightnessForPem = CurveConfig.m255MapAlgo(brightness);
        } else {
            mOverrideBrightnessForPem = -1.0f;
        }
        SElog.d(TAG, "setScreenBrightnessOverrideFromPem = " + mOverrideBrightnessForPem);
        if (BrightnessConfig.useLcmSmooth()) {
            updateInvisibleBrightness(1);
            return;
        }
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.updateVivoSensorState(10);
        }
    }

    public float calcBrightnessForFingerprint() {
        float brightness = Settings.System.getFloatForUser(this.mContext.getContentResolver(), "screen_brightness_float", 0.2f, ActivityManager.getCurrentUser());
        if (this.isAIDriveMode) {
            brightness = getAIDriveModeBrightness(brightness);
        }
        if (this.isPowerSave) {
            brightness = getPowerSaveBrightness(brightness);
        }
        SElog.d(TAG, "calcBrightnessForFinger = " + brightness);
        return brightness;
    }

    public float getInvisibleBrightness4Finger(float brightness, boolean invisibleBrightChange, int displayID) {
        if (brightness == Float.NaN) {
            SElog.i(TAG, "brightness = " + brightness + ", just return");
            return brightness;
        }
        float finalBrightness = brightness;
        if (BrightnessConfig.isMultilevel()) {
            BrightnessInfo.setNeedPemjustScreenOn(true);
            finalBrightness = PemBrightness.getInstance().getLcmPemBrightness(finalBrightness, invisibleBrightChange);
        }
        float finalBrightness2 = getSpecialInvisibleBrightness(getPowerSaveBrightnessPack(finalBrightness), displayID);
        if (brightness != finalBrightness2) {
            SElog.i(TAG, "getInvisibleBrightness4Finger displayID = " + displayID + "; brightness = " + brightness + "; finalBrightness = " + finalBrightness2 + "; cameraMode = " + this.isCameraMode + "; powerSave = " + this.isPowerSave + "; mOverrideBrightnessForPem = " + mOverrideBrightnessForPem);
        }
        return finalBrightness2;
    }

    private float getSpecialInvisibleBrightness(float brightness, int displayID) {
        float finalBrightness = brightness;
        if (mOverrideBrightnessForPem > 0.0f && mOverrideBrightnessForPem < finalBrightness) {
            finalBrightness = mOverrideBrightnessForPem;
        }
        if (BrightnessInfo.isGameFrameRateMode() && finalBrightness < BrightnessConfig.gameOptimizedBright()) {
            finalBrightness = BrightnessConfig.gameOptimizedBright();
        }
        if (InfoImpl.mIsFlipPhone && displayID == 1) {
            finalBrightness = FlipIndependentBrightness.getInstance(this.mContext).getFlipFixedBrightness(finalBrightness);
        }
        return BrightnessSynchronizer.floatEquals(brightness, -1.0f) ? brightness : finalBrightness;
    }

    public void colorTemperatureCoefChange(float coef) {
        if (coef < 1.0d || coef > 1.4d) {
            return;
        }
        if (Math.abs(coef - this.colorTemperatureCoef) < 0.01d) {
            SElog.i(TAG, "color temperature coef change too tittle");
            return;
        }
        this.colorTemperatureCoef = coef;
        if (BrightnessConfig.useLcmSmooth()) {
            updateInvisibleBrightness(1);
            return;
        }
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.updateVivoSensorState(10);
        }
    }

    public float getColorTemperatureBrightness(float brightness) {
        Float finalBrightness;
        if (this.colorTemperatureCoef <= 1.0d || this.colorTemperatureCoef > 1.4d || BrightnessSynchronizer.floatEquals(brightness, -1.0f)) {
            return brightness;
        }
        Float.valueOf(0.0f);
        if (BrightnessImpl.supportNit()) {
            finalBrightness = Float.valueOf(getColorTemperatureNit(brightness));
        } else {
            finalBrightness = Float.valueOf(this.colorTemperatureCoef * brightness);
        }
        if (finalBrightness.floatValue() != this.colorTemperatureBrightness) {
            this.colorTemperatureBrightness = finalBrightness.floatValue();
            SElog.i(TAG, "getColorTemperatureBrightness brightness = " + brightness + " , finalBrightness = " + finalBrightness);
        }
        return finalBrightness.floatValue();
    }

    private float getColorTemperatureNit(float brightness) {
        int lcm = CurveConfig.algo2Lcm(brightness);
        double nit = CurveConfig.lcm2nit(lcm);
        double colorTemperatureNit = this.colorTemperatureCoef * nit;
        int colorTemperatureLcm = CurveConfig.nit2Lcm(colorTemperatureNit);
        return CurveConfig.lcm2Algo(colorTemperatureLcm);
    }

    private float getDynamicBrightness(float brightness) {
        float limitBrightness = CurveConfig.nit2Algo(BrightnessInfo.getDynamicBrightnessScale() * CurveConfig.lcm2nit(BrightnessConfig.maxLcmBrightness()));
        float virtualBrightness = Math.min(brightness, limitBrightness);
        float brightnesssAdj = VivoSensorImpl.getInstance(this.mContext).float2Adj(virtualBrightness);
        float visualBrightnessAdj = brightnesssAdj / BrightnessInfo.getDynamicBrightnessScale();
        if (visualBrightnessAdj > 1.0f) {
        }
        float brightness2 = VivoSensorImpl.getInstance(this.mContext).adj2Float(brightnesssAdj);
        return brightness2;
    }

    public void updateElderBrightness() {
        if (BrightnessConfig.useLcmSmooth()) {
            updateInvisibleBrightness(1);
            return;
        }
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.updateVivoSensorState(13);
        }
    }

    public void updateSBDBrightness() {
        if (BrightnessConfig.useLcmSmooth()) {
            updateInvisibleBrightness(1);
            return;
        }
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.updateVivoSensorState(14);
        }
    }

    public void updateGameEyeProtectBrightness() {
        if (BrightnessConfig.useLcmSmooth()) {
            updateInvisibleBrightness(1);
            return;
        }
        VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
        if (callback != null) {
            callback.updateVivoSensorState(15);
        }
    }
}
