package com.vivo.vdragdrop.util;

import android.text.TextUtils;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public class ProductUtils {
    private static final String DEVICE_TYPE_FLIP = "flip";
    private static final String DEVICE_TYPE_FOLDABLE = "foldable";
    private static final String DEVICE_TYPE_PHONE = "phone";
    private static final String DEVICE_TYPE_TABLET = "tablet";
    private static final String TAG = "ProductUtils";
    private static String sDeviceType;

    public static String getDeviceType() throws NoSuchMethodException, SecurityException {
        try {
            Method method = Class.forName("android.util.FtDeviceInfo").getDeclaredMethod("getDeviceType", new Class[0]);
            method.setAccessible(true);
            sDeviceType = (String) method.invoke(null, new Object[0]);
        } catch (Exception e) {
            Logger.e(TAG, "[getDeviceType], Exception is " + e);
            sDeviceType = DEVICE_TYPE_PHONE;
        }
        return sDeviceType;
    }

    public static boolean isPhone() {
        return TextUtils.equals(TextUtils.isEmpty(sDeviceType) ? getDeviceType() : sDeviceType, DEVICE_TYPE_PHONE);
    }

    public static boolean isPad() {
        return TextUtils.equals(TextUtils.isEmpty(sDeviceType) ? getDeviceType() : sDeviceType, DEVICE_TYPE_TABLET);
    }

    public static boolean isFold() {
        return TextUtils.equals(TextUtils.isEmpty(sDeviceType) ? getDeviceType() : sDeviceType, DEVICE_TYPE_FOLDABLE);
    }

    public static boolean isFlip() {
        return TextUtils.equals(TextUtils.isEmpty(sDeviceType) ? getDeviceType() : sDeviceType, DEVICE_TYPE_FLIP);
    }
}
