package vivo.app.backup.utils;

import android.app.ActivityThread;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageManager;
import android.util.Slog;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/* loaded from: classes.dex */
public class PackageManagerUtil {
    private static final String TAG = "PackageManagerUtil";
    private static IPackageManager mPM;
    private static Method mtdGetApplicationEnabledSetting;
    private static Method mtdGetApplicationInfo;
    private static Method mtdInstallExistingPackageAsUser;
    private static Method mtdIsPackageAvailable;
    private static Method mtdSetApplicationEnabledSetting;

    static {
        mPM = null;
        mPM = ActivityThread.getPackageManager();
        if (mPM != null) {
            for (Method method : mPM.getClass().getMethods()) {
                if ("isPackageAvailable".equals(method.getName())) {
                    mtdIsPackageAvailable = method;
                }
                if ("getApplicationInfo".equals(method.getName())) {
                    mtdGetApplicationInfo = method;
                }
                if ("installExistingPackageAsUser".equals(method.getName()) && "public".equals(Modifier.toString(method.getModifiers()))) {
                    mtdInstallExistingPackageAsUser = method;
                }
                if ("getApplicationEnabledSetting".equals(method.getName())) {
                    mtdGetApplicationEnabledSetting = method;
                }
                if ("setApplicationEnabledSetting".equals(method.getName())) {
                    mtdSetApplicationEnabledSetting = method;
                }
            }
        }
    }

    public static boolean isPackageAvailable(String packageName, int userId) {
        try {
            if (mPM == null || mtdIsPackageAvailable == null) {
                Slog.e(TAG, "isPackageAvailable mPM: " + mPM + ", mtdIsPackageAvailable: " + mtdIsPackageAvailable);
                return false;
            }
            return Boolean.valueOf(String.valueOf(mtdIsPackageAvailable.invoke(mPM, packageName, Integer.valueOf(userId)))).booleanValue();
        } catch (Exception e) {
            Slog.e(TAG, "isPackageAvailable failed", e);
            return false;
        }
    }

    public static ApplicationInfo getApplicationInfo(String packageName, int flags, int userId) {
        try {
            if (mPM == null || mtdGetApplicationInfo == null) {
                return null;
            }
            ApplicationInfo ai = (ApplicationInfo) mtdGetApplicationInfo.invoke(mPM, packageName, Integer.valueOf(flags), Integer.valueOf(userId));
            return ai;
        } catch (Exception e) {
            Slog.e(TAG, "getApplicationInfo failed", e);
            return null;
        }
    }

    public static int installExistingPackageAsUser(String packageName, int userId) {
        try {
            if (mPM != null && mtdInstallExistingPackageAsUser != null) {
                int result = Integer.valueOf(String.valueOf(mtdInstallExistingPackageAsUser.invoke(mPM, packageName, Integer.valueOf(userId), 34, 0, null))).intValue();
                Slog.i(TAG, "installExistingPackageAsUser " + result);
                return result;
            }
        } catch (Exception e) {
            Slog.e(TAG, "installExistingPackageAsUser failed", e);
        }
        return 0;
    }

    public static int getApplicationEnabledSetting(String packageName, int userId) {
        try {
            if (mPM != null && mtdGetApplicationEnabledSetting != null) {
                int result = Integer.valueOf(String.valueOf(mtdGetApplicationEnabledSetting.invoke(mPM, packageName, Integer.valueOf(userId)))).intValue();
                Slog.i(TAG, "getApplicationEnabledSetting " + result);
                return result;
            }
            return 0;
        } catch (Exception e) {
            Slog.e(TAG, "getApplicationEnabledSetting failed", e);
            return 0;
        }
    }

    public static void setApplicationEnabledSetting(String packageName, int newState, int flags, int userId, String callingPackage) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        try {
            if (mPM != null && mtdSetApplicationEnabledSetting != null) {
                mtdSetApplicationEnabledSetting.invoke(mPM, packageName, Integer.valueOf(newState), Integer.valueOf(flags), Integer.valueOf(userId), callingPackage);
            }
        } catch (Exception e) {
            Slog.e(TAG, "setApplicationEnabledSetting failed", e);
        }
    }
}
