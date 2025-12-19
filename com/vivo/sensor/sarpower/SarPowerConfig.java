package com.vivo.sensor.sarpower;

import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SarPowerConfig {
    private static String TAG = "SarPowerConfig";
    private static boolean isMtkSupportDsiCommand = false;
    private static boolean isEngineModeRejectReduceSar = true;
    private static boolean isEngineModeForbidSarCali = false;
    private static boolean isUseGsm900 = false;
    private static Integer channelLow = -1;
    private static Integer channelHigh = -1;

    static {
        parseFrameworkConfig();
    }

    public static boolean isMtkSupportDsiCommand() {
        return isMtkSupportDsiCommand;
    }

    public static boolean isEngineModeRejectReduceSar() {
        return isEngineModeRejectReduceSar;
    }

    public static boolean isEngineModeForbidSarCali() {
        return isEngineModeForbidSarCali;
    }

    public static boolean isUseGsm900() {
        return isUseGsm900;
    }

    public static int getGsmChannelLow() {
        return channelLow.intValue();
    }

    public static int getGsmChannelHigh() {
        return channelHigh.intValue();
    }

    private static void parseFrameworkConfig() throws JSONException {
        try {
            String path = RootConfig.getFrameworkConfigPath();
            JSONObject json = ParseJsonUtil.parseJsonObj(path);
            if (json == null) {
                return;
            }
            isMtkSupportDsiCommand = ParseJsonUtil.getKeyInt(json, "MtkSupportDsiCommand") == 1;
            isEngineModeRejectReduceSar = ParseJsonUtil.getKeyInt(json, "EngineModeRejectReduceSar") != 0;
            isEngineModeForbidSarCali = ParseJsonUtil.getKeyInt(json, "engineModeForbidSarCali") == 1;
            if (json.has("UseGsm")) {
                isUseGsm900 = true;
                JSONObject channel = json.getJSONObject("UseGsm");
                if (channel.has("channelLow")) {
                    channelLow = Integer.valueOf(channel.getInt("channelLow"));
                }
                if (channel.has("channelHigh")) {
                    channelHigh = Integer.valueOf(channel.getInt("channelHigh"));
                }
            }
            SElog.i(TAG, "isMtkSupportDsiCommand = " + isMtkSupportDsiCommand + ", isEngineModeRejectReduceSar = " + isEngineModeRejectReduceSar + ", isEngineModeForbidSarCali = " + isEngineModeForbidSarCali + ", isUseGsm900 = " + isUseGsm900 + ", channelLow = " + channelLow.toString() + ", channelHigh = " + channelHigh.toString());
        } catch (Exception e) {
            SElog.i(TAG, "parseRampJson failed: " + e);
        }
    }
}
