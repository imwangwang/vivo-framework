package com.vivo.sensor.brightness.modules;

import android.util.FtFeature;
import com.vivo.aod.Constants;
import com.vivo.sensor.SDC.brightness.scene.SceneChangeReason;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.VivoSensorCallback;
import java.util.HashMap;
import java.util.Iterator;

/* loaded from: classes.dex */
public class GameBrightness {
    private static final String TAG = "GameBrightness";
    private static final GameBrightness instance = new GameBrightness();
    private boolean mSupportGameEyeProtect;
    private boolean mGameMode = false;
    private boolean mLockBrightness = false;
    private float mGameEyeProtectRatio = 1.0f;
    private int mEyeProtect = 0;
    private String mPkg = "";
    private HashMap<String, Float> ratioMap = new HashMap<String, Float>() { // from class: com.vivo.sensor.brightness.modules.GameBrightness.1
        {
            put("com.tencent.tmgp.sgame", Float.valueOf(1.0147f));
            put("com.tencent.tmgp.pubgmhd", Float.valueOf(1.0475f));
            put("com.miHoYo.Yuanshen", Float.valueOf(1.0095f));
        }
    };

    public static GameBrightness getInstance() {
        return instance;
    }

    private GameBrightness() {
        this.mSupportGameEyeProtect = false;
        this.mSupportGameEyeProtect = FtFeature.getFeatureAttribute("vivo.software.game.eyepro", Constants.Key.VERSION, "0").equals("2.0");
    }

    public void gameModeChange(int mode) {
        if (mode == 0) {
            this.mGameMode = false;
        } else {
            this.mGameMode = true;
        }
        BrightnessInfo.setGameMode(this.mGameMode);
        SElog.i(TAG, "gameModeChange = " + mode);
    }

    public void lockBrightnessChange(int lock) {
        if (lock == 0) {
            this.mLockBrightness = false;
            AutomaticBrightnessController.calcNewBrightness();
            SceneChangeReason.setChangeReason(40);
            VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
            if (callback != null) {
                callback.updateVivoSensorState(3);
            }
        } else {
            this.mLockBrightness = true;
        }
        SElog.i(TAG, "lockBrightnessChange = " + lock);
    }

    public boolean isLockBrightness() {
        return this.mLockBrightness && this.mGameMode;
    }

    public boolean changeUseAutoBrightness(boolean useAutoBrightness) {
        return useAutoBrightness;
    }

    public float getGameEyeProtectBrightness(float brightness) {
        if (!this.mSupportGameEyeProtect || !this.mGameMode || !BrightnessImpl.supportNit()) {
            SElog.d(TAG, "mGameMode = " + this.mGameMode + "; mSupportGameEyeProtect = " + this.mSupportGameEyeProtect + "; BrightnessImpl.supportNit() = " + BrightnessImpl.supportNit());
            return brightness;
        }
        int lcm = CurveConfig.algo2Lcm(brightness);
        double nit = CurveConfig.lcm2nit(lcm);
        double finalNit = this.mGameEyeProtectRatio * nit;
        float finalBr = CurveConfig.nit2Algo(finalNit);
        SElog.d(TAG, "getGameEyeProtectBrightness [br, finalBr] = [" + brightness + ", " + finalBr + "], [nit, finalNit] = [" + nit + ", " + finalNit + "], ratio = " + this.mGameEyeProtectRatio);
        return finalBr;
    }

    public void appChange(String pkg) {
        this.mPkg = pkg;
        changeRatio();
    }

    public void setEyeProtectMode(int mode) {
        this.mEyeProtect = mode;
        changeRatio();
    }

    private void changeRatio() {
        try {
            if (!this.mSupportGameEyeProtect || !this.mGameMode || this.mEyeProtect != 1) {
                this.mGameEyeProtectRatio = 1.0f;
            } else {
                this.mGameEyeProtectRatio = 1.0f;
                Iterator<String> it = this.ratioMap.keySet().iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    String key = it.next();
                    if (this.mPkg.contains(key)) {
                        this.mGameEyeProtectRatio = this.ratioMap.get(key).floatValue();
                        break;
                    }
                }
            }
            SElog.d(TAG, "mGameEyeProtectRatio change to " + this.mGameEyeProtectRatio);
            MultiModeBrightness.getInstance().updateGameEyeProtectBrightness();
        } catch (Exception e) {
            SElog.i(TAG, "changeRatio failed = " + e);
        }
    }
}
