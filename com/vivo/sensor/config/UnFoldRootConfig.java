package com.vivo.sensor.config;

import android.os.SystemProperties;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class UnFoldRootConfig {
    private static final String NETWORK_PATH = "/data/SensorConfig/";
    private static final String ORIGIN_PATH = "/system/etc/SensorConfig/";
    private static final String TAG = "UnFoldRootConfig";
    private static String mBoardVersion;
    private static String mLcmId;
    private static String mUnfoldLcmId = "unknown";

    static {
        mLcmId = "unknown";
        mBoardVersion = "unknown";
        mLcmId = getLcmId();
        mBoardVersion = SystemProperties.get("ro.vendor.vivo.board_version").toLowerCase().trim();
    }

    private static class Singleton {
        private static final UnFoldRootConfig INSTANCE = new UnFoldRootConfig();

        private Singleton() {
        }
    }

    public static UnFoldRootConfig getInstance() {
        return Singleton.INSTANCE;
    }

    private UnFoldRootConfig() {
    }

    public static String getLcmId() throws IOException {
        String lcmId = getNodeString("/sys/lcm/lcm_id");
        if (lcmId == null) {
            VSlog.e(TAG, "read driver ic failed");
            return "unknown";
        }
        return lcmId.trim();
    }

    public static String getUnfoldLcmId() throws IOException {
        if (mUnfoldLcmId.equals("unknown")) {
            String lcmId = getNodeString("/sys/lcm1/lcm_id");
            if (lcmId == null) {
                VSlog.e(TAG, "read driver ic failed");
                return "unknown";
            }
            mUnfoldLcmId = lcmId.trim();
        }
        return mUnfoldLcmId;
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

    public static String getLcmMapAlgoPathUnFold() {
        String networkLcmPath = "/data/SensorConfig/AutoBrightnessLcm2AgloBrLevel_UnFold_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevel_UnFold_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/AutoBrightnessLcm2AgloBrLevel_UnFold.json")) {
            return "/data/SensorConfig/AutoBrightnessLcm2AgloBrLevel_UnFold.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevel_UnFold.json")) {
            return "/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevel_UnFold.json";
        }
        return getExceptionPath("AutoBrightnessLcm2AgloBrLevel");
    }

    public static String getLcmMapAlgoVicoPathUnFold() {
        String networkLcmPath = "/data/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico_UnFold_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico_UnFold_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico_UnFold.json")) {
            return "/data/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico_UnFold.json";
        }
        if (!isPathExist(lcmIdPath)) {
            return "/system/etc/SensorConfig/AutoBrightnessLcm2AgloBrLevelVico_UnFold.json";
        }
        return lcmIdPath;
    }

    public static String get255MapAlgoPathUnFold() {
        String networkLcmPath = "/data/SensorConfig/AutoBrightness255ToAgloBrLevel_UnFold_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/AutoBrightness255ToAgloBrLeve_UnFold_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/AutoBrightness255ToAgloBrLevel_UnFold.json")) {
            return "/data/SensorConfig/AutoBrightness255ToAgloBrLevel_UnFold.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/AutoBrightness255ToAgloBrLevel_UnFold.json")) {
            return "/system/etc/SensorConfig/AutoBrightness255ToAgloBrLevel_UnFold.json";
        }
        return getExceptionPath("AutoBrightness255ToAgloBrLevel");
    }

    public static String getLcmMapNitPathUnFold() {
        String networkLcmPath = "/data/SensorConfig/AutoBrightnessNitMapLcm_UnFold_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/AutoBrightnessNitMapLcm_UnFold_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/AutoBrightnessNitMapLcm_UnFold.json")) {
            return "/data/SensorConfig/AutoBrightnessNitMapLcm_UnFold.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/AutoBrightnessNitMapLcm_UnFold.json")) {
            return "/system/etc/SensorConfig/AutoBrightnessNitMapLcm_UnFold.json";
        }
        return getExceptionPath("AutoBrightnessNitMapLcm");
    }

    public static String getIndependentBrightnessCurvePath() {
        String networkLcmPath = "/data/SensorConfig/IndependentBrightnessCurve_UnFold_" + mLcmId + ".json";
        String lcmIdPath = "/system/etc/SensorConfig/IndependentBrightnessCurve_UnFold_" + mLcmId + ".json";
        if (isPathExist(networkLcmPath)) {
            return networkLcmPath;
        }
        if (isPathExist("/data/SensorConfig/IndependentBrightnessCurve_UnFold.json")) {
            return "/data/SensorConfig/IndependentBrightnessCurve_UnFold.json";
        }
        if (isPathExist(lcmIdPath)) {
            return lcmIdPath;
        }
        if (isPathExist("/system/etc/SensorConfig/IndependentBrightnessCurve_UnFold.json")) {
            return "/system/etc/SensorConfig/IndependentBrightnessCurve_UnFold.json";
        }
        return getExceptionPath("IndependentBrightnessCurve");
    }

    /* JADX WARN: Removed duplicated region for block: B:20:0x0051  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static boolean isPathExist(java.lang.String r7) throws java.io.IOException {
        /*
            java.lang.String r0 = "close exception: "
            java.lang.String r1 = "UnFoldRootConfig"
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
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.sensor.config.UnFoldRootConfig.isPathExist(java.lang.String):boolean");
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
}
