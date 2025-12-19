package com.vivo.sensor.common;

import android.os.SystemProperties;

/* loaded from: classes.dex */
public class RoBuild {
    private static final String COUNTRYCODE;
    private static final boolean DEMO;
    private static final boolean EUROPE;
    private static final boolean INDIA;
    private static final String UNKNOWN = "unknown";
    private static final String PLATFORM_INFO = SystemProperties.get("ro.vivo.product.solution", UNKNOWN).toLowerCase().trim();
    private static final boolean SAMSUNG = PLATFORM_INFO.equals("samsung");
    private static final boolean QCOM = PLATFORM_INFO.equals("qcom");
    private static final boolean MTK = PLATFORM_INFO.equals("mtk");
    private static final boolean OVERSEAS = SystemProperties.get("ro.vivo.product.overseas", UNKNOWN).toLowerCase().trim().equals("yes");
    private static final String PRODUCT_MODEL = SystemProperties.get("ro.vivo.product.model", UNKNOWN).toLowerCase().trim();
    private static final String BBK_MODEL = SystemProperties.get("ro.product.model.bbk", UNKNOWN).toLowerCase().trim();
    private static final String PLATFORM_NAME = SystemProperties.get("ro.vivo.product.platform", UNKNOWN).toLowerCase().trim();
    private static final String OPENTRY = SystemProperties.get("ro.vivo.op.entry", "no").toLowerCase().trim();
    private static final String OSNAME = SystemProperties.get("ro.vivo.os.name", "fos").toLowerCase().trim();
    private static final String TIER_LEVEL = SystemProperties.get("ro.system.vivo.tierlevel", "1");
    private static final int DP_LEVEL = SystemProperties.getInt("ro.system.vivo.dp.level", 0);
    private static final String COUNTRYREGION = SystemProperties.get("ro.product.country.region", UNKNOWN).toUpperCase().trim();
    private static final String CUSTOMIZE = SystemProperties.get("ro.product.customize.bbk", UNKNOWN).toUpperCase().trim();

    static {
        COUNTRYCODE = (UNKNOWN.equals(COUNTRYREGION) || "N".equals(COUNTRYREGION)) ? CUSTOMIZE : COUNTRYREGION;
        INDIA = "IN".equals(COUNTRYCODE);
        EUROPE = DP_LEVEL == 100;
        DEMO = SystemProperties.get("ro.device.demo", "0").trim().equals("1");
    }

    public static boolean isSamsungPlatform() {
        return SAMSUNG;
    }

    public static boolean isQCOMPlatform() {
        return QCOM;
    }

    public static boolean isMTKPlatform() {
        return MTK;
    }

    public static boolean isOverSeas() {
        return OVERSEAS;
    }

    public static String getProductName() {
        return PRODUCT_MODEL;
    }

    public static String getPlatformName() {
        return PLATFORM_NAME;
    }

    public static boolean isIndia() {
        return INDIA;
    }

    public static boolean isEurope() {
        return EUROPE;
    }

    public static boolean isReportBuiredPoint() {
        return true;
    }

    public static boolean isDemoMode() {
        return DEMO;
    }
}
