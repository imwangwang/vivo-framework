package com.vivo.sensor.brightness.dimming;

import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class DimmingConfig {
    private static final String TAG = "DimmingConfig";
    private static int dimmingSpeed = -1;
    private static int mPanelDimmingSpeed = 1;
    private static int mPanelDimmingSpeed2 = 1;
    private static int mHighLevelFlag = -1;
    private static int mLowLevelFlag = -1;

    static {
        parsePredictConfig();
    }

    public static boolean supportPredictDimming() {
        return dimmingSpeed > 0 && BrightnessInfo.getDimmingDisableSwitch() == 0;
    }

    public static int getDimmingSpeed() {
        return dimmingSpeed;
    }

    public static int getPanelDimmingSpeed() {
        return mPanelDimmingSpeed;
    }

    public static int getPanelDimmingSpeed2() {
        return mPanelDimmingSpeed2;
    }

    public static int getHighLevelFlag() {
        return mHighLevelFlag;
    }

    public static int getLowLevelFlag() {
        return mLowLevelFlag;
    }

    private static void parsePredictConfig() {
        try {
            String path = RootConfig.getFrameworkConfigPath();
            JSONObject json = ParseJsonUtil.parseJsonObj(path);
            if (json == null) {
                return;
            }
            dimmingSpeed = ParseJsonUtil.getKeyInt(json, "DimmingSpeed");
            mPanelDimmingSpeed = ParseJsonUtil.getKeyInt(json, "PanelDimmingSpeed60HZ");
            mPanelDimmingSpeed2 = ParseJsonUtil.getKeyInt(json, "PanelDimmingSpeed120HZ");
            mHighLevelFlag = ParseJsonUtil.getKeyInt(json, "HighLevelFlag");
            mLowLevelFlag = ParseJsonUtil.getKeyInt(json, "LowLevelFlag");
            SElog.i(TAG, "DimmingSpeed = " + dimmingSpeed + "; mPanelDimmingSpeed = " + mPanelDimmingSpeed + "; mPanelDimmingSpeed2 = " + mPanelDimmingSpeed2 + "; mHighLevelFlag = " + mHighLevelFlag + "; mLowLevelFlag = " + mLowLevelFlag);
        } catch (Exception e) {
            SElog.i(TAG, "parseRampJson failed: " + e);
        }
    }
}
