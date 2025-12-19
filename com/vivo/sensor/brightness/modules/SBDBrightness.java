package com.vivo.sensor.brightness.modules;

import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SBDBrightness {
    private static final float BRIGHTNESS_OFF_FLOAT = -1.0f;
    private static final String TAG = "SBDBrightness";
    private static SBDBrightness mInstance = null;
    private static Object mLock = new Object();
    private boolean mIsSBDFeatureExist = false;
    private boolean isSBDFileExist = false;
    private int mEyeProtectState = -1;
    private int mIntelligentEyeProtect = -1;
    private float mColorTemperatureCoefSBD = -1.0f;
    private float mColorTemperatureSBDBrightness = -1.0f;
    private ArrayList<Double> mNitMapCoefKeys = new ArrayList<>();
    private ArrayList<Double> mNitMapCoefValues = new ArrayList<>();

    public static synchronized SBDBrightness getInstance() {
        SBDBrightness sBDBrightness;
        synchronized (mLock) {
            if (mInstance == null) {
                mInstance = new SBDBrightness();
            }
            sBDBrightness = mInstance;
        }
        return sBDBrightness;
    }

    private SBDBrightness() {
        initParam();
    }

    private void initParam() {
        JSONArray array;
        JSONArray nit2Coef;
        String path = RootConfig.getSBDCoefPath();
        JSONObject json = ParseJsonUtil.parseJsonObj(path);
        if (json == null) {
            this.isSBDFileExist = false;
            SElog.d(TAG, "sbd file not exists.");
            return;
        }
        this.isSBDFileExist = true;
        try {
            if (!json.has("NitMapCoef") || (array = json.getJSONArray("NitMapCoef")) == null) {
                return;
            }
            for (int i = 0; i < array.length() && (nit2Coef = array.getJSONArray(i)) != null; i++) {
                this.mNitMapCoefKeys.add(Double.valueOf(nit2Coef.getDouble(0)));
                this.mNitMapCoefValues.add(Double.valueOf(nit2Coef.getDouble(1)));
            }
        } catch (Exception e) {
            SElog.d(TAG, "getDoubles: NitMapCoef failed: " + e);
        }
    }

    public void colorTemperatureCoefSBDChange(float coef) {
        if (coef < 1.0d || coef > 1.4d) {
            return;
        }
        if (Math.abs(coef - this.mColorTemperatureCoefSBD) < 0.01d) {
            SElog.d(TAG, "color temperature coef sbd change too tittle");
        } else {
            this.mColorTemperatureCoefSBD = coef;
            MultiModeBrightness.getInstance().updateSBDBrightness();
        }
    }

    public float getColorTemperatureSBDBrightness(float brightness) {
        if (!this.isSBDFileExist || !BrightnessImpl.supportNit() || !this.mIsSBDFeatureExist || this.mEyeProtectState != 1 || this.mIntelligentEyeProtect != 1 || this.mColorTemperatureCoefSBD <= 1.0d || this.mColorTemperatureCoefSBD > 1.4d || BrightnessSynchronizer.floatEquals(brightness, -1.0f)) {
            return brightness;
        }
        Float.valueOf(0.0f);
        Float finalBrightness = Float.valueOf(getColorTemperatureSBDNit(brightness));
        if (finalBrightness.floatValue() != this.mColorTemperatureSBDBrightness) {
            this.mColorTemperatureSBDBrightness = finalBrightness.floatValue();
            SElog.d(TAG, "getColorTemperatureSBDBrightness brightness = " + brightness + " , finalBrightness = " + finalBrightness);
        }
        return finalBrightness.floatValue();
    }

    private float getColorTemperatureSBDNit(float brightness) {
        int lcm = CurveConfig.algo2Lcm(brightness);
        double nit = CurveConfig.lcm2nit(lcm);
        float coef = nit2Coef(nit);
        double colorTemperatureSBDNit = this.mColorTemperatureCoefSBD * nit * coef;
        int colorTemperatureSBDLcm = CurveConfig.nit2Lcm(colorTemperatureSBDNit);
        SElog.d(TAG, "getColorTemperatureSBDNit mColorTemperatureCoefSBD = " + this.mColorTemperatureCoefSBD + " , coef = " + coef);
        return CurveConfig.lcm2Algo(colorTemperatureSBDLcm);
    }

    private float nit2Coef(double nit) {
        double coef = 1.0d;
        try {
            int length = this.mNitMapCoefKeys.size();
            if (nit <= this.mNitMapCoefKeys.get(0).doubleValue()) {
                coef = this.mNitMapCoefValues.get(0).doubleValue();
            } else if (nit >= this.mNitMapCoefKeys.get(length - 1).doubleValue()) {
                coef = this.mNitMapCoefValues.get(length - 1).doubleValue();
            } else {
                int start = 0;
                int end = length - 1;
                while (end - start > 1) {
                    int middle = ((end - start) / 2) + start;
                    if (nit > this.mNitMapCoefKeys.get(middle).doubleValue()) {
                        start = middle;
                    } else {
                        end = middle;
                    }
                }
                if (start != end) {
                    double delta1 = Math.abs(nit - this.mNitMapCoefKeys.get(start).doubleValue());
                    double delta2 = Math.abs(nit - this.mNitMapCoefKeys.get(end).doubleValue());
                    coef = (delta1 > delta2 ? this.mNitMapCoefValues.get(end) : this.mNitMapCoefValues.get(start)).doubleValue();
                } else {
                    coef = this.mNitMapCoefValues.get(start).doubleValue();
                }
            }
        } catch (Exception e) {
            SElog.d(TAG, "nit2Coef failed = " + e);
        }
        return (float) coef;
    }

    public void notifyEyeProtectState(int state) {
        this.mEyeProtectState = state;
        SElog.d(TAG, "notifyEyeProtectState mEyeProtectState = " + this.mEyeProtectState);
    }

    public void notifyIntelligentEyeProtectState(int state) {
        this.mIntelligentEyeProtect = state;
        SElog.d(TAG, "notifyIntelligentEyeProtectState mIntelligentEyeProtect = " + this.mIntelligentEyeProtect);
    }

    public void notifySBDExist(boolean isSBDExist) {
        this.mIsSBDFeatureExist = true;
        SElog.d(TAG, "mIsSBDFeatureExist = " + this.mIsSBDFeatureExist);
    }
}
