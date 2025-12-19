package com.vivo.sensor.config;

import android.os.SystemProperties;
import android.util.FtDeviceInfo;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class RootConfig {
    private static final String NETWORK_PATH = "/data/SensorConfig/";
    private static final String ORIGIN_PATH = "/system/etc/SensorConfig/";
    private static final String TAG = "RootConfig";
    private static String mBoardVersion;
    private static String mLcmId;
    private static final float LIGHT_THRESHOLD = Float.parseFloat(SystemProperties.get("persist.sys.light_threshold", "500"));
    private static float mLeakLightCurVal = getLightLeakCurVal();

    static {
        mLcmId = "unknown";
        mBoardVersion = "unknown";
        mLcmId = getLcmId();
        mBoardVersion = SystemProperties.get("ro.vendor.vivo.board_version").toLowerCase().trim();
    }

    private static class Singleton {
        private static final RootConfig INSTANCE = new RootConfig();

        private Singleton() {
        }
    }

    public static RootConfig getInstance() {
        return Singleton.INSTANCE;
    }

    private RootConfig() {
    }

    private static String getLcmId() throws IOException {
        String lcmId = getNodeString("/sys/lcm/lcm_id");
        if ("foldable".equals(FtDeviceInfo.getDeviceType()) || "flip".equals(FtDeviceInfo.getDeviceType())) {
            lcmId = getNodeString("/sys/lcm1/lcm_id");
        }
        if (lcmId == null) {
            VSlog.e(TAG, "read driver ic failed");
            return "unknown";
        }
        return lcmId.trim();
    }

    private static String getNodeString(String path) throws IOException {
        StringBuilder sb;
        FileInputStream inputStream = null;
        try {
            try {
                inputStream = new FileInputStream(path);
                byte[] buf = new byte[100];
                int len = inputStream.read(buf);
                String result = new String(buf, 0, len);
                try {
                    inputStream.close();
                    return result;
                } catch (Exception e) {
                    e = e;
                    sb = new StringBuilder();
                    VSlog.e(TAG, sb.append("exception: ").append(e).toString());
                    return null;
                }
            } catch (Exception e2) {
                VSlog.e(TAG, "exception: " + e2);
                if (inputStream == null) {
                    return null;
                }
                try {
                    inputStream.close();
                    return null;
                } catch (Exception e3) {
                    e = e3;
                    sb = new StringBuilder();
                    VSlog.e(TAG, sb.append("exception: ").append(e).toString());
                    return null;
                }
            }
        } catch (Throwable th) {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e4) {
                    VSlog.e(TAG, "exception: " + e4);
                }
            }
            throw th;
        }
    }

    public static String getFrameworkConfigPath() {
        String networkLcmPath = "/data/SensorConfig/SensorFrameworkConfig_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/SensorFrameworkConfig_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/SensorFrameworkConfig.json")) {
            return "/data/SensorConfig/SensorFrameworkConfig.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/SensorFrameworkConfig.json")) {
            return "/system/etc/SensorConfig/SensorFrameworkConfig.json";
        }
        return getExceptionPath("SensorFrameworkConfig");
    }

    public static String getProximityCaliPath() {
        String networkLcmPath = "/data/SensorConfig/SensorCaliConfig_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/SensorCaliConfig_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/SensorCaliConfig.json")) {
            return "/data/SensorConfig/SensorCaliConfig.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/SensorCaliConfig.json")) {
            return "/system/etc/SensorConfig/SensorCaliConfig.json";
        }
        return getExceptionPath("SensorCaliConfig");
    }

    public static String getLcmMapAlgoPath() {
        String networkLcmPath = "/data/SensorConfig/AutoBrightnessLcm2AgloBrLevel_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevel_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/AutoBrightnessLcm2AgloBrLevel.json")) {
            return "/data/SensorConfig/AutoBrightnessLcm2AgloBrLevel.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevel.json")) {
            return "/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevel.json";
        }
        return getExceptionPath("AutoBrightnessLcm2AgloBrLevel");
    }

    public static String getLcmMapAlgoVicoPath() {
        String networkLcmPath = "/data/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico.json")) {
            return "/data/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico.json";
        }
        if (!isPathExist(lcmIdPath)) {
            return "/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico.json";
        }
        return lcmIdPath;
    }

    public static String[] getLcmMapAlgoDrePath() {
        String[] originPath = new String[9];
        for (int i = 0; i < 9; i++) {
            originPath[i] = "/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevelDre_" + i + ".json";
        }
        return originPath;
    }

    public static String get255MapAlgoPath() {
        String networkLcmPath = "/data/SensorConfig/AutoBrightness255ToAgloBrLevel_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/AutoBrightness255ToAgloBrLevel_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/AutoBrightness255ToAgloBrLevel.json")) {
            return "/data/SensorConfig/AutoBrightness255ToAgloBrLevel.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/AutoBrightness255ToAgloBrLevel.json")) {
            return "/system/etc/SensorConfig/AutoBrightness255ToAgloBrLevel.json";
        }
        return getExceptionPath("AutoBrightness255ToAgloBrLevel");
    }

    public static String getBarConfigPath() {
        String networkLcmPath = "/data/SensorConfig/AutoBrightnessBarConfig_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/AutoBrightnessBarConfig_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/AutoBrightnessBarConfig.json")) {
            return "/data/SensorConfig/AutoBrightnessBarConfig.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/AutoBrightnessBarConfig.json")) {
            return "/system/etc/SensorConfig/AutoBrightnessBarConfig.json";
        }
        return getExceptionPath("AutoBrightnessBarConfig");
    }

    public static String getLcmMapNitPath() {
        String networkLcmPath = "/data/SensorConfig/AutoBrightnessNitMapLcm_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/AutoBrightnessNitMapLcm_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/AutoBrightnessNitMapLcm.json")) {
            return "/data/SensorConfig/AutoBrightnessNitMapLcm.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/AutoBrightnessNitMapLcm.json")) {
            return "/system/etc/SensorConfig/AutoBrightnessNitMapLcm.json";
        }
        return getExceptionPath("AutoBrightnessNitMapLcm");
    }

    public static String getIndependentBrightnessCurvePath() {
        String networkLcmPath = "/data/SensorConfig/IndependentBrightnessCurve_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/IndependentBrightnessCurve_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/IndependentBrightnessCurve.json")) {
            return "/data/SensorConfig/IndependentBrightnessCurve.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/IndependentBrightnessCurve.json")) {
            return "/system/etc/SensorConfig/IndependentBrightnessCurve.json";
        }
        return getExceptionPath("IndependentBrightnessCurve");
    }

    public static String getRampAnimatorPath() {
        String networkLcmPath = "/data/SensorConfig/RampAnimatorParam_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/RampAnimatorParam_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/RampAnimatorParam.json")) {
            return "/data/SensorConfig/RampAnimatorParam.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/RampAnimatorParam.json")) {
            return "/system/etc/SensorConfig/RampAnimatorParam.json";
        }
        return getExceptionPath("RampAnimatorParam");
    }

    public static String getSBDCoefPath() {
        if (isPathExist("/system/etc/SensorConfig/SBDCoef.json")) {
            return "/system/etc/SensorConfig/SBDCoef.json";
        }
        return getExceptionPath("SBDCoef");
    }

    private static float getLightLeakCurVal() throws NumberFormatException {
        String leakLight = SystemProperties.get("persist.sys.light_sensor_leak_cur_val", "0");
        float lightLeakCurVal = 0.0f;
        if (leakLight.contains("nan")) {
            VSlog.e(TAG, "light_sensor_leak_cur_val is Nan");
        } else {
            try {
                lightLeakCurVal = Float.parseFloat(leakLight);
            } catch (Exception e) {
                e.printStackTrace();
                VSlog.e(TAG, "error occured, leakLight" + leakLight);
            }
        }
        if (lightLeakCurVal < 0.0f) {
            return 0.0f;
        }
        return lightLeakCurVal;
    }

    public static float getLeakCompensation(int maxLcmBrightness, int currentBrightness) {
        if (currentBrightness - 1100 <= 0) {
            return 0.0f;
        }
        float compensation = (((mLeakLightCurVal / maxLcmBrightness) * (currentBrightness - 1100)) * 500.0f) / LIGHT_THRESHOLD;
        return compensation;
    }

    /* JADX WARN: Removed duplicated region for block: B:20:0x0051  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static boolean isPathExist(java.lang.String r7) throws java.io.IOException {
        /*
            java.lang.String r0 = "close exception: "
            java.lang.String r1 = "RootConfig"
            r2 = 0
            r3 = 0
            java.io.FileInputStream r4 = new java.io.FileInputStream     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
            r4.<init>(r7)     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
            r2 = r4
            r3 = 1
            r2.close()     // Catch: java.lang.Exception -> L12
        L11:
            goto L4f
        L12:
            r4 = move-exception
            java.lang.StringBuilder r5 = new java.lang.StringBuilder
            r5.<init>()
        L18:
            java.lang.StringBuilder r0 = r5.append(r0)
            java.lang.StringBuilder r0 = r0.append(r4)
            java.lang.String r0 = r0.toString()
            vivo.util.VSlog.e(r1, r0)
            goto L11
        L28:
            r4 = move-exception
            goto L62
        L2a:
            r4 = move-exception
            java.lang.StringBuilder r5 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L28
            r5.<init>()     // Catch: java.lang.Throwable -> L28
            java.lang.String r6 = "Exception e = "
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> L28
            java.lang.StringBuilder r5 = r5.append(r4)     // Catch: java.lang.Throwable -> L28
            java.lang.String r5 = r5.toString()     // Catch: java.lang.Throwable -> L28
            vivo.util.VSlog.i(r1, r5)     // Catch: java.lang.Throwable -> L28
            if (r2 == 0) goto L4f
            r2.close()     // Catch: java.lang.Exception -> L48
            goto L11
        L48:
            r4 = move-exception
            java.lang.StringBuilder r5 = new java.lang.StringBuilder
            r5.<init>()
            goto L18
        L4f:
            if (r3 == 0) goto L61
            java.lang.String r0 = "/data/SensorConfig/"
            boolean r0 = r7.contains(r0)
            if (r0 == 0) goto L61
            boolean r0 = com.vivo.sensor.config.FileCheck.isFileValid(r7)
            if (r0 != 0) goto L61
            r0 = 0
            return r0
        L61:
            return r3
        L62:
            if (r2 == 0) goto L7d
            r2.close()     // Catch: java.lang.Exception -> L68
            goto L7d
        L68:
            r5 = move-exception
            java.lang.StringBuilder r6 = new java.lang.StringBuilder
            r6.<init>()
            java.lang.StringBuilder r0 = r6.append(r0)
            java.lang.StringBuilder r0 = r0.append(r5)
            java.lang.String r0 = r0.toString()
            vivo.util.VSlog.e(r1, r0)
        L7d:
            throw r4
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.sensor.config.RootConfig.isPathExist(java.lang.String):boolean");
    }

    public static String getExceptionPath(String name) throws IOException {
        File directory = new File(ORIGIN_PATH);
        FileInputStream in = null;
        String regEx = name + ".*";
        Pattern pattern = Pattern.compile(regEx);
        String jsonName = name + ".json";
        try {
            String[] list = directory.list();
            int length = list.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    break;
                }
                String fileName = list[i];
                Matcher matcher = pattern.matcher(fileName);
                boolean ret = matcher.matches();
                if (!ret) {
                    i++;
                } else {
                    jsonName = fileName;
                    break;
                }
            }
            if (0 != 0) {
                in.close();
            }
        } catch (Exception e) {
            VSlog.i(TAG, "Exception e = " + e);
        }
        return ORIGIN_PATH + jsonName;
    }

    public static String getFeatureSensorPath() {
        String networkLcmPath = "/data/SensorConfig/FeatureSensorCompatibility_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/FeatureSensorCompatibility" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/FeatureSensorCompatibility.json")) {
            return "/data/SensorConfig/FeatureSensorCompatibility.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/FeatureSensorCompatibility.json")) {
            return "/system/etc/SensorConfig/FeatureSensorCompatibility.json";
        }
        return getExceptionPath("getSensorFeaturePath");
    }

    public static String getHopSwitchMonitorPath() {
        String networkLcmPath = "/data/SensorConfig/HopSwitchMonitor" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/HopSwitchMonitor" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/.json")) {
            return "/data/SensorConfig/.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/HopSwitchMonitor.json")) {
            return "/system/etc/SensorConfig/HopSwitchMonitor.json";
        }
        return getExceptionPath("HopSwitchMonitor");
    }
}
