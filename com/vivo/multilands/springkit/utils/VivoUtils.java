package com.vivo.multilands.springkit.utils;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;
import com.vivo.sensor.brightness.info.apptype.AppTypeInfo;
import java.lang.reflect.Method;
import java.util.Locale;

/* loaded from: classes.dex */
public class VivoUtils {
    private static final String TAG = "VivoUtils";

    public static String getPropertyString(String key, String defaultValue) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        try {
            Class<?> clazz = Class.forName("android.os.SystemProperties");
            Method get = clazz.getMethod("get", String.class, String.class);
            String value = (String) get.invoke(clazz, key, defaultValue);
            return value;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static float getPropertyFloat(String key, float defaultValue) {
        return Float.parseFloat(getPropertyString(key, String.valueOf(defaultValue)));
    }

    public static boolean isRtl() {
        return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == 1;
    }

    public static int getRefreshRate(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService("window");
        Display display = wm.getDefaultDisplay();
        float rate = display.getRefreshRate();
        Log.d("getRefreshRate", "rate=" + rate);
        if (rate >= 20.0f && rate < 59.0f) {
            return 30;
        }
        if (rate >= 59.0f && rate < 65.0f) {
            return 60;
        }
        if (rate >= 65.0f && rate < 90.0f) {
            return 72;
        }
        if (rate >= 90.0f && rate < 120.0f) {
            return 90;
        }
        if (rate >= 120.0f && rate < 140.0f) {
            return 120;
        }
        if (rate >= 140.0f && rate < 150.0f) {
            return AppTypeInfo.TYPE_SUB_CLOCK;
        }
        return (int) rate;
    }
}
