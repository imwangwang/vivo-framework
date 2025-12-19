package com.vivo.sensor.brightness.factory;

import android.content.Context;
import android.os.SystemProperties;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.sensoroperate.FactoryOperationImpl;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.SensorTestResultCallback;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import java.util.function.BiConsumer;
import org.json.JSONArray;
import org.json.JSONException;

/* loaded from: classes.dex */
public class NotifyBrightness {
    private static final int ALS_GET_RAWDATA = 201;
    private static final int ALS_SET_NOTIFY_BRIGHTNESS = 25;
    private static final int DEVICE_STATE_FOLD = 0;
    private static final int DEVICE_STATE_UNFOLD = 1;
    private static final int LIGHT_A = 66553;
    private static final int LIGHT_B = 66551;
    private static final int LIGHT_C = 66583;
    private static final int MAG_SET_NOTIFY_BRIGHTNESS = 73;
    private static final int SENSOR_COMMAND_ALS_SET_NOTIFY_BRIGHTNESS = 27;
    private static final String TAG = "NotifyBrightnessToDriver";
    private static final int XDR_REAL_BRIGHTNESS_FLAG = 99999;
    private Context mContext;
    private FactoryOperationImpl mFactory;
    private int mLastHop = -1;
    private int mPreLcmBrightnessLv = -1;
    private static final int[] foldScreenLightArray = lightSensorJudge();
    private static int[] mFoldScreenPreLcmLevel = {0, 0, 0};
    private static NotifyBrightness instance = null;
    private static float lightThreshold = Float.parseFloat(SystemProperties.get("persist.sys.light_threshold", "500"));
    private static int mRealLcmBrightness = -1;
    private static int mLastNormalBrightness = -1;
    private static final String platform = SystemProperties.get("ro.vivo.product.solution", "unkown").toLowerCase();
    private static Map<Integer, ArrayList<Vector<String>>> mHopMapDisplayConfig = new HashMap();

    public static synchronized NotifyBrightness getInstance(Context context) {
        if (instance == null) {
            instance = new NotifyBrightness(context);
        }
        return instance;
    }

    private NotifyBrightness(Context context) throws JSONException {
        this.mContext = null;
        this.mContext = context;
        this.mFactory = FactoryOperationImpl.getInstance(context);
        parseHopMapDisplayConfig();
    }

    public boolean notifyLcmBrightness(int backlight) {
        boolean fromXdr = backlight == XDR_REAL_BRIGHTNESS_FLAG;
        SElog.d(TAG, "notifyLcmBrightness backlight = " + backlight + "; mRealLcmBrightness = " + mRealLcmBrightness + "; origin = " + mLastNormalBrightness);
        if (fromXdr) {
            if (mRealLcmBrightness == -1) {
                return false;
            }
            backlight = mRealLcmBrightness;
        } else {
            mLastNormalBrightness = backlight;
            if (mRealLcmBrightness > 0) {
                return false;
            }
        }
        BrightnessInfo.setRealLcmBrightness(backlight);
        if (!FactoryConfig.isNotifyLcmBrightnessToDriver()) {
            return true;
        }
        if (!InfoImpl.mIsFoldPhone) {
            int lcmBrightnessLv = FactoryConfig.getLcmBrightnessLevel(backlight);
            if (lcmBrightnessLv != this.mPreLcmBrightnessLv) {
                SElog.i(TAG, " notifyLcmBrightness lv:" + this.mPreLcmBrightnessLv + " to lv:" + lcmBrightnessLv);
                this.mPreLcmBrightnessLv = lcmBrightnessLv;
                notifyBrightnessToDriver(lcmBrightnessLv);
            }
            return true;
        }
        return notifyLcmBrightnessFoldScreen(backlight);
    }

    private boolean notifyLcmBrightnessFoldScreen(int backlight) throws IOException {
        for (int i = 0; i < foldScreenLightArray.length; i++) {
            int lcmBrightnessLv = 0;
            if ((InfoImpl.getDeviceState() == 0 && (foldScreenLightArray[i] == LIGHT_A || foldScreenLightArray[i] == LIGHT_C)) || (InfoImpl.getDeviceState() == 1 && foldScreenLightArray[i] == LIGHT_B)) {
                if (mFoldScreenPreLcmLevel[i] != 0) {
                    SElog.i(TAG, "notifyLcmBrightness lv:" + mFoldScreenPreLcmLevel[i] + " to lv:0, type:" + foldScreenLightArray[i]);
                    mFoldScreenPreLcmLevel[i] = 0;
                    notifyBrightnessToDriver(0, foldScreenLightArray[i]);
                }
            } else {
                lcmBrightnessLv = FactoryConfig.getLcmBrightnessLevel(backlight, foldScreenLightArray[i]);
            }
            if (lcmBrightnessLv != mFoldScreenPreLcmLevel[i]) {
                SElog.i(TAG, "notifyLcmBrightness lv:" + mFoldScreenPreLcmLevel[i] + " to lv:" + lcmBrightnessLv + ", type:" + foldScreenLightArray[i]);
                mFoldScreenPreLcmLevel[i] = lcmBrightnessLv;
                notifyBrightnessToDriver(lcmBrightnessLv, foldScreenLightArray[i]);
            }
        }
        return true;
    }

    private void notifyBrightnessToDriver(int brightness) {
        SensorTestResult mTempRes = new SensorTestResult();
        int[] mTempTestArg = {27, brightness, 0};
        if (this.mFactory != null) {
            this.mFactory.vivoSensorTest(25, mTempRes, mTempTestArg, 0L);
            if (platform.equals("mtk")) {
                this.mFactory.vivoSensorTest(73, mTempRes, mTempTestArg, 0L);
            }
        }
        SElog.d(TAG, "notifyBrightnessToDriver cmd_type: data[0]" + mTempTestArg[0] + " brightness " + mTempTestArg[1]);
    }

    private void notifyBrightnessToDriver(int brightness, int sensorType) {
        SensorTestResult mTempRes = new SensorTestResult();
        int[] mTempTestArg = {27, brightness, sensorType};
        if (this.mFactory != null) {
            this.mFactory.vivoSensorTest(25, mTempRes, mTempTestArg, 0L);
        }
        SElog.d(TAG, "notifyBrightnessToDriver cmd_type: data[0]" + mTempTestArg[0] + " brightness " + mTempTestArg[1]);
    }

    public void getAlsRawData(SensorTestResultCallback callback) {
        SensorTestResult result = new SensorTestResult();
        result.mTestVal[0] = -1.0f;
        int[] cmd = {201, 0, 0};
        if (this.mFactory != null) {
            this.mFactory.vivoSensorTest(cmd[0], result, cmd, 0L, callback);
        }
    }

    public static float calibrateAlsRawData(float alsRawData) {
        if (lightThreshold < 0.0f) {
            lightThreshold = 500.0f;
        }
        return (500.0f * alsRawData) / lightThreshold;
    }

    public void notifyRealHardwareBrightness(int br) {
        mRealLcmBrightness = br;
        if (InfoImpl.mIsFlipPhone && InfoImpl.getDeviceState() == 0) {
            return;
        }
        if (FactoryConfig.isNotifyXdrModeToDriver()) {
            notifyXdrModeToDriver(br > 0);
        }
        if (br == -1) {
            notifyLcmBrightness(mLastNormalBrightness);
        } else {
            notifyLcmBrightness(XDR_REAL_BRIGHTNESS_FLAG);
        }
    }

    public void notifyLcmBrightnesssLvAfterRestart() {
        if (!InfoImpl.mIsFoldPhone) {
            notifyBrightnessToDriver(this.mPreLcmBrightnessLv);
        } else {
            for (int i = 0; i < foldScreenLightArray.length; i++) {
                notifyBrightnessToDriver(mFoldScreenPreLcmLevel[i], foldScreenLightArray[i]);
            }
        }
        int i2 = this.mLastHop;
        if (i2 != -1) {
            notifyHopToDriver(this.mLastHop, 2000L);
        }
    }

    public void notifyDisplayConfigChange(final int fps, final int configBits) {
        if (fps < 0 || configBits < 0 || mHopMapDisplayConfig.isEmpty()) {
            return;
        }
        if (!InfoImpl.mIsFoldPhone || InfoImpl.getDeviceState() == 0) {
            try {
                mHopMapDisplayConfig.forEach(new BiConsumer() { // from class: com.vivo.sensor.brightness.factory.NotifyBrightness$$ExternalSyntheticLambda0
                    @Override // java.util.function.BiConsumer
                    public final void accept(Object obj, Object obj2) throws NumberFormatException {
                        this.f$0.lambda$notifyDisplayConfigChange$0(fps, configBits, (Integer) obj, (ArrayList) obj2);
                    }
                });
            } catch (Exception e) {
                SElog.e(TAG, "notifyDisplayConfigChange configBits map error", e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyDisplayConfigChange$0(int fps, int configBits, Integer hop, ArrayList displayConfigVector) throws NumberFormatException {
        int opConfigBits;
        for (int i = 0; i < displayConfigVector.size(); i++) {
            int opFps = Integer.parseInt((String) ((Vector) displayConfigVector.get(i)).get(0));
            String opConfigBitsStr = (String) ((Vector) displayConfigVector.get(i)).get(1);
            if (opConfigBitsStr.contains("0x") && opConfigBitsStr.length() > 2) {
                opConfigBits = Integer.parseInt(opConfigBitsStr.substring(2), 16);
            } else {
                opConfigBits = Integer.parseInt(opConfigBitsStr);
            }
            if (fps == opFps && configBits == opConfigBits) {
                if (hop.intValue() != this.mLastHop) {
                    NativeNotificationImpl.getInstance(this.mContext).notifyLightScreenHop(hop.intValue());
                    notifyHopToDriver(hop.intValue(), 0L);
                    notifyLcmBrightness(BrightnessInfo.getRealLcmBrightness());
                }
                FactoryConfig.setHopMode(hop.intValue());
                return;
            }
        }
    }

    private void notifyHopToDriver(int hop, long delay) {
        SensorTestResult mTempRes = new SensorTestResult();
        int[] mTempTestArg = {hop, 0, 0};
        int cmd = VivoSensorTest.ALS_NOTIFY_HOP;
        if (InfoImpl.mIsFoldPhone) {
            cmd = VivoSensorTest.ALS_NOTIFY_HOP_SECOND;
        }
        int cmd2 = cmd;
        if (this.mFactory != null) {
            this.mFactory.vivoSensorTest(cmd2, mTempRes, mTempTestArg, delay);
        }
        this.mLastHop = hop;
        BrightnessInfo.setHopMode(hop);
        SElog.d(TAG, "notifyHopToDriver cmd_type: " + Integer.toHexString(cmd2) + " hop " + mTempTestArg[0]);
    }

    private static void parseHopMapDisplayConfig() throws JSONException {
        String path = RootConfig.getHopSwitchMonitorPath();
        JSONArray hopJsonArray = ParseJsonUtil.parseJsonArray(path);
        if (hopJsonArray != null) {
            for (int i = 0; i < hopJsonArray.length(); i++) {
                try {
                    int hop = hopJsonArray.getJSONObject(i).getInt("hop");
                    hopJsonArray.getJSONObject(i).getJSONArray("displayConfig");
                    ArrayList<Vector<String>> displayConfig = new ArrayList<>(10);
                    ParseJsonUtil.getStringVectors(hopJsonArray.getJSONObject(i), "displayConfig", displayConfig);
                    if (mHopMapDisplayConfig.containsKey(Integer.valueOf(hop))) {
                        SElog.d(TAG, "parseHopMapDisplayConfig json hop repeat");
                    } else {
                        mHopMapDisplayConfig.put(Integer.valueOf(hop), displayConfig);
                    }
                } catch (JSONException e) {
                    SElog.e(TAG, "parseHopMapDisplayConfig error ", e);
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private void notifyXdrModeToDriver(boolean xdrEnable) {
        if (xdrEnable != BrightnessInfo.getFlipXdrMode()) {
            BrightnessInfo.setFlipXdrMode(xdrEnable);
            NativeNotificationImpl.getInstance(this.mContext).notifyStateInfoAfterRestart();
        }
    }

    private static int[] lightSensorJudge() {
        String lightThreshold2 = SystemProperties.get("ro.vivo.hardware.version", "abc");
        SElog.d(TAG, "lightThreshold product" + lightThreshold2);
        if (lightThreshold2.contains("PD2337") || lightThreshold2.contains("PD2303")) {
            int[] LightIC = {LIGHT_A, LIGHT_B};
            return LightIC;
        }
        int[] LightIC2 = {LIGHT_A, LIGHT_B, LIGHT_C};
        return LightIC2;
    }
}
