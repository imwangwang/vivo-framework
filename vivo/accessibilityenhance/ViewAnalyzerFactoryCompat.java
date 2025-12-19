package vivo.accessibilityenhance;

import android.app.Activity;
import android.app.AppGlobals;
import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.StrictMode;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class ViewAnalyzerFactoryCompat {
    public static final String ACTIVITY_ID = "activityId";
    private static final String TAG = "ViewAnalyzerFactoryCompat";
    public static int versionCode = 15;

    private static Application getApplication() {
        return AppGlobals.getInitialApplication();
    }

    private static Class<?> getClassByName(PackageInfo packageInfo) {
        Application app;
        if (packageInfo == null || (app = getApplication()) == null) {
            return null;
        }
        try {
            Context appContext = app.createPackageContext(packageInfo.packageName, 3);
            return Class.forName("com.vivo.accessibilityenhance.ViewAnalyzerCompat", true, appContext.getClassLoader());
        } catch (Exception e) {
            VSlog.e(TAG, "getClassByName ClassNotFoundException：", e);
            return null;
        }
    }

    private static synchronized Class<IViewAnalyzerCompat> getViewAnalyzerClassCompat() throws ClassNotFoundException {
        Class classByName;
        synchronized (ViewAnalyzerFactoryCompat.class) {
            long start = System.currentTimeMillis();
            classByName = getClassByName(getPackageInfoByName());
            VSlog.d(TAG, "getViewAnalyzerClassCompat time consume:" + (System.currentTimeMillis() - start));
        }
        return classByName;
        return classByName;
    }

    public static IViewAnalyzerCompat constructViewAnalyzer(int activityId, Activity activity) throws IllegalAccessException, InstantiationException, IllegalArgumentException, InvocationTargetException {
        IViewAnalyzerCompat viewAnalyzer = null;
        StrictMode.ThreadPolicy prePolicy = StrictMode.allowThreadDiskReads();
        try {
            try {
                Class<IViewAnalyzerCompat> cls = getViewAnalyzerClassCompat();
                Constructor<?> constructor = cls.getConstructor(Integer.TYPE, Activity.class);
                constructor.setAccessible(true);
                viewAnalyzer = constructor.newInstance(Integer.valueOf(activityId), activity);
            } catch (Exception e) {
                VSlog.e(TAG, "constructViewAnalyzerCompat Exception:", e);
            }
            StrictMode.setThreadPolicy(prePolicy);
            VSlog.d(TAG, "constructViewAnalyzerCompat viewAnalyzer is " + viewAnalyzer);
            return viewAnalyzer;
        } catch (Throwable th) {
            StrictMode.setThreadPolicy(prePolicy);
            throw th;
        }
    }

    private static PackageInfo getPackageInfoByName() throws PackageManager.NameNotFoundException {
        PackageManager pm;
        Application app = getApplication();
        if (app == null || (pm = app.getPackageManager()) == null) {
            return null;
        }
        try {
            PackageInfo packageInfo = pm.getPackageInfo("com.vivo.accessibilityenhance", 128);
            return packageInfo;
        } catch (Exception e) {
            VSlog.e(TAG, "getPackageInfo Exception:", e);
            return null;
        }
    }
}
