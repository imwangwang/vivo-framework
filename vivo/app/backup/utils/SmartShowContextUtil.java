package vivo.app.backup.utils;

import android.util.Slog;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public class SmartShowContextUtil {
    private static final String TAG = "SmartShowContextUtil";
    public static final int TYPE_CLONE_SECOND = 1;
    public static final int TYPE_SECOND_ACCOUNT = 8;
    public static final int TYPE_SECOND_NOTIFICATION = 4;
    public static final int TYPE_SECOND_SHARED = 2;
    private static Object mShowContext = null;

    public static Object getSmartShowContext() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        if (mShowContext == null) {
            try {
                Class<?> clz = Class.forName("android.content.SmartShowContext");
                Method mtdGetInstance = clz.getMethod("getInstance", new Class[0]);
                mShowContext = mtdGetInstance.invoke(null, new Object[0]);
            } catch (ClassNotFoundException e) {
                Slog.d(TAG, "android.content.SmartShowContext not found!");
                mShowContext = null;
            } catch (IllegalAccessException e2) {
                Slog.d(TAG, "inoke getInstance IllegalAccessException");
            } catch (NoSuchMethodException e3) {
                Slog.d(TAG, "Cant get method getInstance in SmartShowContext");
                mShowContext = null;
            } catch (InvocationTargetException e4) {
                Slog.d(TAG, "invoke getInstance InvocationTargetException");
            }
        }
        return mShowContext;
    }

    public static boolean isDualInstanceEnabled(String pkg, int uid, int type) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        if (getSmartShowContext() == null) {
            return false;
        }
        try {
            Class<?> clz = Class.forName("android.content.ISmartShowContext");
            Method mtdIsDualInstanceEnabled = clz.getMethod("isDualInstanceEnabled", String.class, Integer.TYPE, Integer.TYPE);
            boolean enabled = ((Boolean) mtdIsDualInstanceEnabled.invoke(mShowContext, pkg, Integer.valueOf(uid), Integer.valueOf(type))).booleanValue();
            return enabled;
        } catch (ClassNotFoundException e) {
            Slog.d(TAG, "android.content.ISmartShowContext not found!");
            return false;
        } catch (IllegalAccessException e2) {
            Slog.d(TAG, "inoke isDualInstanceEnabled IllegalAccessException", e2);
            return false;
        } catch (NoSuchMethodException e3) {
            Slog.d(TAG, "Cant get method isDualInstanceEnabled in ISmartShowContext");
            return false;
        } catch (InvocationTargetException e4) {
            Slog.d(TAG, "invoke isDualInstanceEnabled InvocationTargetException", e4);
            return false;
        }
    }

    public static boolean saveConfig(String pkg, int uid, int type, boolean enabled) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        if (getSmartShowContext() == null) {
            return false;
        }
        try {
            Class<?> clz = Class.forName("android.content.ISmartShowContext");
            Method mtdSaveConfig = clz.getMethod("saveConfig", String.class, Integer.TYPE, Integer.TYPE, Boolean.TYPE);
            boolean ret = ((Boolean) mtdSaveConfig.invoke(mShowContext, pkg, Integer.valueOf(uid), Integer.valueOf(type), Boolean.valueOf(enabled))).booleanValue();
            return ret;
        } catch (ClassNotFoundException e) {
            Slog.d(TAG, "android.content.ISmartShowContext not found!");
            return false;
        } catch (IllegalAccessException e2) {
            Slog.d(TAG, "inoke saveConfig IllegalAccessException", e2);
            return false;
        } catch (NoSuchMethodException e3) {
            Slog.d(TAG, "Cant get method saveConfig in ISmartShowContext");
            return false;
        } catch (InvocationTargetException e4) {
            Slog.d(TAG, "invoke saveConfig InvocationTargetException", e4);
            return false;
        }
    }
}
