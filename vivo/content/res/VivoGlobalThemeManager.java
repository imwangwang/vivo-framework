package vivo.content.res;

import android.app.ActivityManagerNative;
import android.app.IActivityManager;
import android.content.res.Configuration;
import android.os.Binder;
import android.widget.IVigourTierConfig;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoGlobalThemeManager {
    private static String TAG = "VivoGlobalThemeManager";

    public static boolean updateThemeConfiguration(int themeId) {
        IActivityManager am = ActivityManagerNative.getDefault();
        if (am == null) {
            return true;
        }
        long token = Binder.clearCallingIdentity();
        try {
            try {
                Configuration config = new Configuration();
                config.setThemeId(themeId);
                am.updateConfiguration(config);
                return true;
            } catch (Exception e) {
                VLog.d(TAG, "updateThemeConfiguration error");
                Binder.restoreCallingIdentity(token);
                return false;
            }
        } finally {
            Binder.restoreCallingIdentity(token);
        }
    }

    public static boolean updateThemeParameterConfiguration(long themeParameter) {
        if (IVigourTierConfig.RESOURCES_DEBUG) {
            VLog.d(TAG, "updateThemeParameterConfiguration themeParameter = " + themeParameter);
        }
        IActivityManager am = ActivityManagerNative.getDefault();
        if (am == null) {
            return true;
        }
        long token = Binder.clearCallingIdentity();
        try {
            try {
                Configuration config = new Configuration();
                config.setThemeParameter(themeParameter);
                am.updateConfiguration(config);
                return true;
            } catch (Exception e) {
                VLog.d(TAG, "updateThemeParameterConfiguration error = " + e);
                Binder.restoreCallingIdentity(token);
                return false;
            }
        } finally {
            Binder.restoreCallingIdentity(token);
        }
    }
}
