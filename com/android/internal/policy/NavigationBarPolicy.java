package com.android.internal.policy;

import android.os.FtBuild;
import android.view.WindowManager;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public abstract class NavigationBarPolicy {
    public static int DEFAULT_COLOR = -1;
    public static int DEFAULT_COLOR_GESTURE = DEFAULT_COLOR;
    public static int APPLY_COLOR_NONE = 0;
    public static int APPLY_COLOR_NOT_MATCH = 1;
    public static int APPLY_COLOR_FULL = 2;
    public static boolean sIsVosProduct = "vos".equals(FtBuild.getOsName());

    public static boolean hasNavigationBarWindow(Object win, WindowManager.LayoutParams attrs) {
        if (sIsVosProduct) {
            return false;
        }
        int type = attrs.type;
        if (type == 2011 || type == 2012) {
            return true;
        }
        return (type < 1 || type > 1999) ? type == 2003 || type == 2008 : win == null || getWinAppToken(win) != null;
    }

    public static boolean forceImmersive(WindowManager.LayoutParams attrs) {
        return attrs.type == 2011 || attrs.type == 2012;
    }

    private static Object getWinAppToken(Object win) throws NoSuchMethodException, SecurityException {
        try {
            Class clz = win.getClass();
            Method method = clz.getDeclaredMethod("getAppToken", null);
            method.setAccessible(true);
            return method.invoke(win, null);
        } catch (Exception e) {
            return null;
        }
    }
}
