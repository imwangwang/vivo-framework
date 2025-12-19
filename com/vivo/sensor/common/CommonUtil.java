package com.vivo.sensor.common;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.IActivityTaskManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.SystemProperties;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class CommonUtil {
    private static final String MTK_PLATFORM = "ro.mediatek.platform";
    private static final String[] PLATFORMS = {"6592", "6735", "6750", "6752", "8916", "8929", "8939", "8974"};
    private static final String QCOM_PLATFORM = "ro.board.platform";
    private static final String TAG = "CommonUtil";

    public static boolean isExport() {
        if ("yes".equalsIgnoreCase(getProperty("ro.vivo.product.overseas", "no"))) {
            return true;
        }
        return false;
    }

    public static boolean isSecure() {
        if ("yes".equalsIgnoreCase(getProperty("persist.vivo.unifiedconfig.sec", "no"))) {
            return true;
        }
        return false;
    }

    public static boolean isLogCtrlOpen() {
        if ("yes".equalsIgnoreCase(getProperty("persist.sys.log.ctrl", "no"))) {
            return true;
        }
        return false;
    }

    public static boolean isRemindPlatform() {
        String platform = getProperty(QCOM_PLATFORM, "").toLowerCase(Locale.getDefault());
        if (TextTool.isNull(platform)) {
            platform = getProperty(MTK_PLATFORM, "").toLowerCase(Locale.getDefault());
        }
        if (TextTool.isNull(platform)) {
            return false;
        }
        for (int i = 0; i < PLATFORMS.length; i++) {
            if (platform.contains(PLATFORMS[i])) {
                return true;
            }
        }
        return false;
    }

    public static String getMachineModel() {
        return getProperty("ro.product.model", "");
    }

    private static String getProperty(String key, String def) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        String value = null;
        try {
            Class<?> clazz = Class.forName("android.os.SystemProperties");
            Method method = clazz.getDeclaredMethod("get", String.class, String.class);
            value = (String) method.invoke(clazz, key, def);
        } catch (Exception e) {
            SElog.e(TAG, "read system property failed!", e);
        }
        if (TextTool.isEmpty(value)) {
            return def;
        }
        return value;
    }

    public static boolean isAppInstalled(Context context, String packagename) throws PackageManager.NameNotFoundException {
        PackageInfo packageInfo = null;
        try {
            packageInfo = context.getPackageManager().getPackageInfo(packagename, 0);
        } catch (PackageManager.NameNotFoundException e) {
            SElog.e(TAG, packagename + " app is not install.", e);
        }
        return packageInfo != null;
    }

    public static String getTitle(Context context, String pkgName) {
        try {
            PackageManager pm = context.getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkgName, 128)).toString();
        } catch (Exception e) {
            SElog.e(TAG, "get title fail.");
            return "";
        }
    }

    public static String getVersionName(Context context, String pkgName) {
        try {
            PackageManager pm = context.getPackageManager();
            return pm.getPackageInfo(pkgName, 0).versionName;
        } catch (Exception e) {
            SElog.e(TAG, "get versionName fail.");
            return "";
        }
    }

    public static int getVersionCode(Context context, String pkgName) {
        try {
            PackageManager pm = context.getPackageManager();
            return pm.getPackageInfo(pkgName, 0).versionCode;
        } catch (Exception e) {
            SElog.e(TAG, "get versionName fail.");
            return -1;
        }
    }

    public static long getMidNightTime(long limitTime) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(limitTime);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        return calendar.getTimeInMillis();
    }

    public static long getTime(int hour, int minute, int second, int milliSecond) {
        return getCalendar(hour, minute, second, milliSecond).getTimeInMillis();
    }

    public static Calendar getCalendar(int hour, int minute, int second, int milliSecond) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(11, hour);
        calendar.set(12, minute);
        calendar.set(13, second);
        calendar.set(14, milliSecond);
        return calendar;
    }

    public static boolean isLuxGreatChange(float currentLux, float preLux) {
        float currentLux2 = currentLux <= 32.0f ? 2.0f : currentLux;
        float preLux2 = preLux > 32.0f ? preLux : 2.0f;
        double clog = Math.log(currentLux2) / Math.log(2.0d);
        double plog = Math.log(preLux2) / Math.log(2.0d);
        SElog.d(TAG, "isLuxGreatChange current: log2(" + currentLux2 + ")=" + clog + " preLux = log2(" + preLux2 + ")=" + plog + " diff:" + Math.abs(clog - plog));
        if (Math.abs(clog - plog) > 6.0d || Math.abs(currentLux2 - preLux2) >= 3000.0f) {
            return true;
        }
        return false;
    }

    public static int getReflectTypeInt(String clzName, String fieldName, int defValue) throws NoSuchFieldException, ClassNotFoundException {
        try {
            Class<?> sensorClass = Class.forName(clzName);
            Field field = sensorClass.getDeclaredField(fieldName);
            return field.getInt(sensorClass);
        } catch (Exception e) {
            e.printStackTrace();
            SElog.d(TAG, "getReflectTypeInt clz:" + clzName + " field:" + fieldName + " def:" + defValue);
            return defValue;
        }
    }

    public boolean isAuto(int mode) {
        return mode == 1;
    }

    public static boolean isChangedBySystemApp(String changeBy) {
        if (changeBy == null) {
            return false;
        }
        String[] SystemApp = {"com.android.systemui", "com.android.settings", "com.vivo.upslide", "com.vivo.agent", "com.google.android.marvin.talkback"};
        for (String app : SystemApp) {
            if (app.equals(changeBy)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isChangedByAutoBrightness(String changeBy) {
        return VivoThemeZipFile.PKG_ANDROID.equals(changeBy);
    }

    public static boolean isInList(String pkg, String[] list) {
        if (pkg == null || list == null) {
            return false;
        }
        for (String name : list) {
            if (pkg.equals(name)) {
                return true;
            }
        }
        return false;
    }

    public static boolean setSystemPropertiesValue(String key, String val) {
        try {
            SystemProperties.set(key, val);
            return true;
        } catch (Exception e) {
            SElog.e(TAG, "error to set " + key + " as " + val);
            return false;
        }
    }

    public static String getSystemPropertiesValue(String key, String def) {
        try {
            String valueOfKey = SystemProperties.get(key, def);
            return valueOfKey;
        } catch (Exception e) {
            SElog.e(TAG, "error to get " + key);
            return def;
        }
    }

    public static long getNowOfDay(Calendar calendar) {
        return (((((calendar.get(11) * 60) + calendar.get(12)) * 60) + calendar.get(13)) * 1000) + calendar.get(14);
    }

    public static boolean isAppInFreeformModeOrMultiWindow(String pkg) {
        try {
            IActivityTaskManager atm = ActivityTaskManager.getService();
            ActivityTaskManager.RootTaskInfo info = atm.getFocusedRootTaskInfo();
            String app = info.topActivity.getPackageName();
            if ("com.android.permissioncontroller".equals(app)) {
                app = info.baseActivity.getPackageName();
                SElog.i(TAG, "get baseActivity " + app);
            }
            if (app.contains(pkg)) {
                if (info.configuration.windowConfiguration.getWindowingMode() == 106) {
                    SElog.i(TAG, "pkg:" + pkg + " is in freeform");
                    return true;
                }
                if (info.configuration.windowConfiguration.getWindowingMode() == 6) {
                    SElog.i(TAG, "pkg:" + pkg + " is in multi window");
                    return true;
                }
            }
            List<ActivityManager.RunningTaskInfo> tasks = ActivityTaskManager.getService().getTasks(3, false, false, -1);
            if (!tasks.isEmpty()) {
                for (int i = 0; i < tasks.size(); i++) {
                    if (tasks.get(i).topActivity.toShortString().contains(pkg) && tasks.get(i).isVisible()) {
                        if (tasks.get(i).configuration.windowConfiguration.getWindowingMode() == 106) {
                            SElog.i(TAG, "pkg:" + pkg + " is in freeform");
                            return true;
                        }
                        if (tasks.get(i).configuration.windowConfiguration.getWindowingMode() == 6) {
                            SElog.i(TAG, "pkg:" + pkg + " is in multi window");
                            return true;
                        }
                    }
                }
            }
            return false;
        } catch (Exception e) {
            SElog.i(TAG, "isTopAppInFreeformMode failed: " + e);
            return false;
        }
    }
}
