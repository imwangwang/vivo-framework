package com.vivo.fingerprint;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.fingerprint.FingerprintManager;
import android.hardware.fingerprint.FingerprintSensorPropertiesInternal;
import android.os.FileUtils;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.FtDeviceInfo;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public final class FingerprintConfig {
    public static final int DISPLAY_PRIMARY = 0;
    public static final int DISPLAY_SECONDARY = 2;
    public static final int SECOND_DISPLAY_ID = 1;
    private static final String TAG = "FingerprintConfig";
    private static final String UNKNOWN = "unknown";
    private static String sModuleType = UNKNOWN;
    private static String sManufacturer = UNKNOWN;
    private static String sModuleName = UNKNOWN;
    private static String sModuleFullName = UNKNOWN;
    private static final String PRODUCT = getProp("ro.product.model.bbk");
    private static final String PROP_PRODUCT_BOARD_VERSION = getProp("ro.vendor.vivo.board_version");
    private static final String PRODUCT_HARDWARE_PCB = getProp("ro.boot.vivo.hardware.pcb.detect");
    private static final boolean FOLDABLE_DEVICE = TextUtils.equals(FtDeviceInfo.getDeviceType(), "foldable");
    private static final boolean FLIP_DEVICE = TextUtils.equals(FtDeviceInfo.getDeviceType(), "flip");
    private static final boolean PAD_DEVICE = TextUtils.equals(FtDeviceInfo.getDeviceType(), "tablet");
    private static List<ProjectBoardItem> SAME_PROJECT_LIST = Arrays.asList(new ProjectBoardItem("pd2135", "1", "pd2133"), new ProjectBoardItem("pd2134", "1", "pd2132"));
    private static List<ProjectBoardItem> SAME_PROJECT_LIST_END_WITH = Arrays.asList(new ProjectBoardItem("pd2309", "0", "pd2359"));

    public static String getFingerprintModuleName() {
        return sModuleFullName;
    }

    public static String getModuleType() {
        return sModuleType;
    }

    public static String getManufacturer() {
        return sManufacturer;
    }

    public static String getModuleName() {
        return sModuleName;
    }

    public static boolean isOpticalFingerprint() {
        return false;
    }

    public static boolean isSideFingerprint() {
        return false;
    }

    public static boolean isFingerprintOptical(Context context) {
        return getFingerprintType(context) == 3;
    }

    public static int getFingerprintType(Context context) {
        PackageManager pm = context.getPackageManager();
        if (pm.hasSystemFeature("android.hardware.fingerprint")) {
            FingerprintManager fm = (FingerprintManager) context.getSystemService(FingerprintManager.class);
            List<FingerprintSensorPropertiesInternal> sensorProperties = fm.getSensorPropertiesInternal();
            if (sensorProperties.size() > 0) {
                FingerprintSensorPropertiesInternal property = sensorProperties.get(0);
                return property.sensorType;
            }
        }
        return 0;
    }

    public static boolean isFoldableDevice() {
        return FOLDABLE_DEVICE;
    }

    public static boolean isFlipDevice() {
        return FLIP_DEVICE;
    }

    public static boolean isPadDevice() {
        return PAD_DEVICE;
    }

    public static String getRealProject() {
        for (ProjectBoardItem item : SAME_PROJECT_LIST) {
            if (PRODUCT.startsWith(item.project) && PROP_PRODUCT_BOARD_VERSION.startsWith(item.distinguishLetter)) {
                return item.realProject;
            }
        }
        for (ProjectBoardItem item2 : SAME_PROJECT_LIST_END_WITH) {
            if (PRODUCT.startsWith(item2.project) && PROP_PRODUCT_BOARD_VERSION.endsWith(item2.distinguishLetter)) {
                return item2.realProject;
            }
        }
        if (!TextUtils.isEmpty(PRODUCT_HARDWARE_PCB) && PRODUCT_HARDWARE_PCB.startsWith("hw_")) {
            return PRODUCT_HARDWARE_PCB.substring(3);
        }
        return PRODUCT;
    }

    private static String getProp(String key) {
        return SystemProperties.get(key, UNKNOWN).toLowerCase(Locale.ENGLISH);
    }

    public static boolean isLocalHbm() {
        return readNodeParamBooleanValue("/sys/lcm/panel_info", "local_hbm");
    }

    /* JADX WARN: Code restructure failed: missing block: B:11:0x002c, code lost:
    
        r0 = r8.split(com.vivo.services.cipher.utils.Contants.QSTRING_EQUAL);
     */
    /* JADX WARN: Code restructure failed: missing block: B:12:0x0032, code lost:
    
        if (r0.length < 2) goto L19;
     */
    /* JADX WARN: Code restructure failed: missing block: B:13:0x0034, code lost:
    
        com.vivo.fingerprint.Slog.d(com.vivo.fingerprint.FingerprintConfig.TAG, r11 + ": " + r0[1]);
     */
    /* JADX WARN: Code restructure failed: missing block: B:14:0x005b, code lost:
    
        return java.lang.Boolean.parseBoolean(r0[1].trim());
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static boolean readNodeParamBooleanValue(java.lang.String r10, java.lang.String r11) {
        /*
            java.lang.String r0 = "="
            java.lang.String r1 = "FingerprintConfig"
            r2 = 0
            java.io.File r3 = new java.io.File     // Catch: java.lang.Throwable -> L60
            r3.<init>(r10)     // Catch: java.lang.Throwable -> L60
            java.lang.String r4 = readFile(r3)     // Catch: java.lang.Throwable -> L60
            boolean r5 = android.text.TextUtils.isEmpty(r4)     // Catch: java.lang.Throwable -> L60
            if (r5 != 0) goto L5f
            java.lang.String r5 = ","
            java.lang.String[] r5 = r4.split(r5)     // Catch: java.lang.Throwable -> L60
            int r6 = r5.length     // Catch: java.lang.Throwable -> L60
            r7 = r2
        L1c:
            if (r7 >= r6) goto L5f
            r8 = r5[r7]     // Catch: java.lang.Throwable -> L60
            boolean r9 = r8.contains(r11)     // Catch: java.lang.Throwable -> L60
            if (r9 == 0) goto L5c
            boolean r9 = r8.contains(r0)     // Catch: java.lang.Throwable -> L60
            if (r9 == 0) goto L5c
            java.lang.String[] r0 = r8.split(r0)     // Catch: java.lang.Throwable -> L60
            int r6 = r0.length     // Catch: java.lang.Throwable -> L60
            r7 = 2
            if (r6 < r7) goto L5f
            java.lang.StringBuilder r6 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L60
            r6.<init>()     // Catch: java.lang.Throwable -> L60
            java.lang.StringBuilder r6 = r6.append(r11)     // Catch: java.lang.Throwable -> L60
            java.lang.String r7 = ": "
            java.lang.StringBuilder r6 = r6.append(r7)     // Catch: java.lang.Throwable -> L60
            r7 = 1
            r9 = r0[r7]     // Catch: java.lang.Throwable -> L60
            java.lang.StringBuilder r6 = r6.append(r9)     // Catch: java.lang.Throwable -> L60
            java.lang.String r6 = r6.toString()     // Catch: java.lang.Throwable -> L60
            com.vivo.fingerprint.Slog.d(r1, r6)     // Catch: java.lang.Throwable -> L60
            r6 = r0[r7]     // Catch: java.lang.Throwable -> L60
            java.lang.String r6 = r6.trim()     // Catch: java.lang.Throwable -> L60
            boolean r1 = java.lang.Boolean.parseBoolean(r6)     // Catch: java.lang.Throwable -> L60
            return r1
        L5c:
            int r7 = r7 + 1
            goto L1c
        L5f:
            goto L66
        L60:
            r0 = move-exception
            java.lang.String r3 = "StringIndexOutOfBoundsException | NumberFormatException"
            com.vivo.fingerprint.Slog.w(r1, r3)
        L66:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.fingerprint.FingerprintConfig.readNodeParamBooleanValue(java.lang.String, java.lang.String):boolean");
    }

    private static String readFile(File file) {
        try {
            String line = FileUtils.readTextFile(file, 0, null);
            return line;
        } catch (IOException e) {
            Slog.w(TAG, "can't read file:" + e.getMessage());
            return "";
        }
    }

    private static final class ProjectBoardItem {
        String distinguishLetter;
        String project;
        String realProject;

        ProjectBoardItem(String project, String distinguishLetter, String realProject) {
            this.project = project;
            this.distinguishLetter = distinguishLetter;
            this.realProject = realProject;
        }
    }
}
