package com.vivo.vdragdrop.util;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import java.util.List;

/* loaded from: classes.dex */
public class PackageUtils {
    public static final int INVALID_DISPLAY_ID = -1;
    private static final String TAG = "PackageUtils";

    public static long getVersionCode(Context context, String pkgName) {
        PackageInfo packageInfo = getPackageInfo(context, pkgName);
        if (packageInfo != null) {
            return packageInfo.versionCode;
        }
        return 0L;
    }

    public static String getVersionName(Context context) {
        PackageInfo packageInfo = getPackageInfo(context, getPackageName(context));
        return packageInfo != null ? packageInfo.versionName : "";
    }

    public static String getVersionName(Context context, String packageName) {
        PackageInfo packageInfo = getPackageInfo(context, packageName);
        return packageInfo != null ? packageInfo.versionName : "";
    }

    private static PackageInfo getPackageInfo(Context context, String pkgName) {
        PackageManager packageManager = context.getPackageManager();
        if (packageManager != null) {
            try {
                return packageManager.getPackageInfo(pkgName, 0);
            } catch (PackageManager.NameNotFoundException e) {
                Logger.e(TAG, "[getPackageInfo] NameNotFoundException " + e);
                return null;
            }
        }
        return null;
    }

    public static String getPackageName(Context context) {
        try {
            String packageName = context.getApplicationContext().getPackageName();
            return packageName;
        } catch (Exception e) {
            Logger.e(TAG, "[getPackageName] exception " + e);
            return "";
        }
    }

    public static ComponentName getCurComponentName(Context context) {
        return getCurComponentName(context, null, -1);
    }

    public static ComponentName getCurComponentName(Context context, String callerProcess) {
        return getCurComponentName(context, callerProcess, -1);
    }

    public static ComponentName getCurComponentName(Context context, int displayId) {
        return getCurComponentName(context, null, displayId);
    }

    public static ComponentName getCurComponentName(Context context, String callerProcess, int displayId) {
        Logger.d(TAG, "[getCurComponentName] start " + callerProcess + ", displayId is " + displayId);
        try {
            ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
            if (activityManager == null) {
                return null;
            }
            int maxNum = displayId != -1 ? Integer.MAX_VALUE : 1;
            List<ActivityManager.RunningTaskInfo> runningTaskList = activityManager.getRunningTasks(maxNum);
            if (runningTaskList.size() <= 0) {
                Logger.w(TAG, "[getCurComponentName] maxNum is " + maxNum + ", runningTaskList is empty");
                return null;
            }
            if (maxNum == 1) {
                ComponentName curComponentName = runningTaskList.get(0).topActivity;
                return curComponentName;
            }
            for (ActivityManager.RunningTaskInfo taskInfo : runningTaskList) {
                Integer id = getDisplayIdSafely(taskInfo);
                if (id.intValue() == displayId) {
                    ComponentName curComponentName2 = taskInfo.topActivity;
                    return curComponentName2;
                }
            }
            return null;
        } catch (Throwable throwable) {
            Logger.e(TAG, "[getCurComponentName], throwable = " + throwable);
            return null;
        }
    }

    private static Integer getDisplayIdSafely(ActivityManager.RunningTaskInfo taskInfo) {
        try {
            Integer id = (Integer) ReflectUtils.getObjectPublicField(taskInfo, "displayId");
            return id;
        } catch (Exception e) {
            Logger.e(TAG, "[getDisplayIdSafely] Exception = " + e);
            return null;
        }
    }

    public static boolean isAppInstalled(Context context, String packageName) {
        try {
            return getPackageInfo(context, packageName) != null;
        } catch (Exception e) {
            Logger.e(TAG, "[isAppInstalled] Exception =" + e);
            return false;
        }
    }

    public static void uninstallAppSilent(Context context, String packageName) throws Exception {
        Logger.d(TAG, "[uninstallApp] start, " + packageName);
        PackageManager packageManager = context.getPackageManager();
        Class<?> observerClazz = ReflectUtils.getClass("android.content.pm.IPackageDeleteObserver");
        ReflectUtils.callObjectMethod(packageManager, "deletePackage", new Class[]{String.class, observerClazz, Integer.TYPE}, packageName, null, 0);
    }
}
