package com.vivo.framework.themeicon;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.IBinder;
import android.os.ServiceManager;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.List;
import vivo.app.themeicon.AbsThemeIconManager;
import vivo.app.themeicon.IThemeIconManager;
import vivo.app.themeicon.IconColorListener;
import vivo.app.themeicon.SystemColorExtListener;
import vivo.app.themeicon.SystemColorListener;
import vivo.app.themeicon.SystemColorShadesParam;
import vivo.app.themeicon.SystemColorWheelListener;
import vivo.app.themeicon.SystemFilletListener;
import vivo.app.themeicon.SystemFontSizeListener;
import vivo.app.themeicon.SystemShadowListener;

/* loaded from: classes.dex */
public class ThemeIconManager extends AbsThemeIconManager {
    private static final int MASK_TYPE_UNKNOWN = -1;
    private static final String TAG = "ThemeIconManager";
    private final boolean DEBUG_THEME_CUSTOM = SystemProperties.getBoolean("persist.sys.debug.themeCustom", false);
    private final boolean DEBUG_THEME_CUSTOM_TRACE = SystemProperties.getBoolean("persist.sys.debug.themeCustom.trace", false);
    private static IThemeIconManager sService = null;
    private static ThemeIconManager sInstance = null;

    private ThemeIconManager() {
        sService = getService();
    }

    public static ThemeIconManager getInstance() {
        if (sInstance == null) {
            synchronized (ThemeIconManager.class) {
                if (sInstance == null) {
                    sInstance = new ThemeIconManager();
                }
            }
        }
        return sInstance;
    }

    private static IThemeIconManager getService() {
        IBinder b;
        if (sService == null) {
            synchronized (ThemeIconManager.class) {
                if (sService == null && (b = ServiceManager.getService("theme_icon_service")) != null) {
                    sService = IThemeIconManager.Stub.asInterface(b);
                }
            }
        }
        return sService;
    }

    public int getMaskType(String packageName) {
        IThemeIconManager service = getService();
        if (service == null) {
            return -1;
        }
        try {
            return service.getMaskType(packageName);
        } catch (Exception e) {
            VLog.e(TAG, "getMaskType exception", e);
            return -1;
        }
    }

    public boolean isMaskToastString(String packageName) {
        IThemeIconManager service = getService();
        if (service == null) {
            return true;
        }
        try {
            return service.isMaskToastString(packageName);
        } catch (Exception e) {
            VLog.e(TAG, "isInToastWhiteAppList exception", e);
            return true;
        }
    }

    public String getThemePath() {
        return getThemePath(0, -2);
    }

    public boolean isInThemeCustomPrimaryColor(String color) {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("isInThemeCustomPrimaryColor");
            if (service != null) {
                return service.isInThemeCustomPrimaryColor(color);
            }
            return false;
        } catch (Exception e) {
            VLog.e(TAG, "isInThemeCustomPrimaryColor exception", e);
            return false;
        }
    }

    public List<String> getThemeCustomPrimaryColorList() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getThemeCustomPrimaryColorList");
            if (service != null) {
                return service.getThemeCustomPrimaryColorList();
            }
            return null;
        } catch (Exception e) {
            VLog.e(TAG, "getThemeCustomPrimaryColorList exception", e);
            return null;
        }
    }

    public boolean isInThemeCustomSecondaryColor(String color) {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("isInThemeCustomSecondaryColor");
            if (service != null) {
                return service.isInThemeCustomSecondaryColor(color);
            }
            return false;
        } catch (Exception e) {
            VLog.e(TAG, "isInThemeCustomSecondaryColor exception", e);
            return false;
        }
    }

    public List<String> getThemeCustomSecondaryColorList() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getThemeCustomSecondaryColorList");
            if (service != null) {
                return service.getThemeCustomSecondaryColorList();
            }
            return null;
        } catch (Exception e) {
            VLog.e(TAG, "getThemeCustomSecondaryColorList exception", e);
            return null;
        }
    }

    public boolean isInThemeCustomFillet(String fillet) {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("isInThemeCustomFillet");
            if (service != null) {
                return service.isInThemeCustomFillet(fillet);
            }
            return false;
        } catch (Exception e) {
            VLog.e(TAG, "isInThemeCustomFillet exception", e);
            return false;
        }
    }

    public List<String> getThemeCustomFilletList() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getThemeCustomFilletList");
            if (service != null) {
                return service.getThemeCustomFilletList();
            }
            return null;
        } catch (Exception e) {
            VLog.e(TAG, "getThemeCustomFilletList exception", e);
            return null;
        }
    }

    public boolean isInThemeCustomShadow(String shadow) {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("isInThemeCustomShadow");
            if (service != null) {
                return service.isInThemeCustomShadow(shadow);
            }
            return false;
        } catch (Exception e) {
            VLog.e(TAG, "isInThemeCustomShadow exception", e);
            return false;
        }
    }

    public boolean isInThemeCustomFontSize(String fontSize) {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("isInThemeCustomFontSize");
            if (service != null) {
                return service.isInThemeCustomFontSize(fontSize);
            }
            return false;
        } catch (Exception e) {
            VLog.e(TAG, "isInThemeCustomFontSize exception", e);
            return false;
        }
    }

    public boolean pickColorForIcon(Bitmap srcBitmap) {
        IThemeIconManager service = getService();
        if (srcBitmap != null && service != null) {
            try {
                debugThemeCustom("pickColorForIcon", ", srcBitmap = " + srcBitmap);
                return service.pickColorForIcon(srcBitmap);
            } catch (Exception e) {
                VLog.e(TAG, "pickColorForIcon exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean pickColorForSystem(Bitmap srcBitmap) {
        IThemeIconManager service = getService();
        if (srcBitmap != null && service != null) {
            try {
                debugThemeCustom("pickColorForSystem", ", srcBitmap = " + srcBitmap);
                return service.pickColorForSystem(srcBitmap);
            } catch (Exception e) {
                VLog.e(TAG, "pickColorForSystem exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean setColorForIcon(int backColor, int foreColor, int mainColor, boolean isBackColorBright, boolean isMonoStyle) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("setColorForIcon", ", backColor = " + backColor + ", foreColor = " + foreColor + ", mainColor = " + mainColor + ", isBackColorBright = " + isBackColorBright + ", isMonoStyle = " + isMonoStyle);
                return service.setColorForIcon(backColor, foreColor, mainColor, isBackColorBright, isMonoStyle);
            } catch (Exception e) {
                VLog.e(TAG, "setColorForIcon exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean setColorModeForIcon(int mode) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("setColorModeForIcon", ", mode = " + mode);
                return service.setColorModeForIcon(mode);
            } catch (Exception e) {
                VLog.e(TAG, "setColorModeForIcon exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean setColorForSystem(int primaryColor, int secondaryColor) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("setColorForSystem", ", primaryColor = " + primaryColor + ", secondaryColor = " + secondaryColor);
                return service.setColorForSystem(primaryColor, secondaryColor);
            } catch (Exception e) {
                VLog.e(TAG, "setColorForSystem exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean setColorModeForSystem(int mode) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("setColorModeForSystem", ", mode = " + mode);
                return service.setColorModeForSystem(mode);
            } catch (Exception e) {
                VLog.e(TAG, "setColorModeForSystem exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean setFilletForSystem(int level, int fillet) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("setFilletForSystem", ", level = " + level + ", fillet = " + fillet);
                return service.setFilletForSystem(level, fillet);
            } catch (Exception e) {
                VLog.e(TAG, "setFilletForSystem exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean setShadowForSystem(int shadow) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("setShadowForSystem", ", shadow = " + shadow);
                return service.setShadowForSystem(shadow);
            } catch (Exception e) {
                VLog.e(TAG, "setShadowForSystem exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean setFontSizeForSystem(int fontSize) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("setFontSizeForSystem", ", fontSize = " + fontSize);
                return service.setFontSizeForSystem(fontSize);
            } catch (Exception e) {
                VLog.e(TAG, "setFontSizeForSystem exception", e);
                return false;
            }
        }
        return false;
    }

    public int getSystemPrimaryColor() {
        int color = -1;
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                color = service.getSystemPrimaryColor();
            } catch (Exception e) {
                VLog.e(TAG, "getSystemPrimaryColor exception", e);
            }
        }
        debugThemeCustom("getSystemPrimaryColor", ", color = " + Integer.toHexString(color));
        return color;
    }

    public int getSystemSecondaryColor() {
        int color = -1;
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                color = service.getSystemSecondaryColor();
            } catch (Exception e) {
                VLog.e(TAG, "getSystemSecondaryColor exception", e);
            }
        }
        debugThemeCustom("getSystemSecondaryColor", ", color = " + Integer.toHexString(color));
        return color;
    }

    public int getSystemFillet() {
        int fillet = -1;
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                fillet = service.getSystemFillet();
            } catch (Exception e) {
                VLog.e(TAG, "getSystemFillet exception", e);
            }
        }
        debugThemeCustom("getSystemFillet", ", fillet = " + String.valueOf(fillet));
        return fillet;
    }

    public int getSystemFilletLevel() {
        int fillet = -1;
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                fillet = service.getSystemFilletLevel();
            } catch (Exception e) {
                VLog.e(TAG, "getSystemFilletLevel exception", e);
            }
        }
        debugThemeCustom("getSystemFilletLevel", ", fillet = " + String.valueOf(fillet));
        return fillet;
    }

    public int getSystemShadow() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getSystemShadow");
            if (service == null) {
                return -1;
            }
            int shadow = service.getSystemShadow();
            return shadow;
        } catch (Exception e) {
            VLog.e(TAG, "getSystemShadow exception", e);
            return -1;
        }
    }

    public int getSystemFontSize() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getSystemFontSize");
            if (service == null) {
                return -1;
            }
            int fontSize = service.getSystemFontSize();
            return fontSize;
        } catch (Exception e) {
            VLog.e(TAG, "getSystemFontSize exception", e);
            return -1;
        }
    }

    public int getIconBackColor() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getIconBackColor");
            if (service == null) {
                return -1;
            }
            int color = service.getIconBackColor();
            return color;
        } catch (Exception e) {
            VLog.e(TAG, "getIconBackColor exception", e);
            return -1;
        }
    }

    public int getIconForeColor() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getIconForeColor");
            if (service == null) {
                return -1;
            }
            int color = service.getIconForeColor();
            return color;
        } catch (Exception e) {
            VLog.e(TAG, "getIconForeColor exception", e);
            return -1;
        }
    }

    public int getIconMainColor() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getIconMainColor");
            if (service == null) {
                return -1;
            }
            int color = service.getIconMainColor();
            return color;
        } catch (Exception e) {
            VLog.e(TAG, "getIconMainColor exception", e);
            return -1;
        }
    }

    public boolean getIconIsBackColorBright() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getIconIsBackColorBright");
            if (service == null) {
                return false;
            }
            boolean isBackColorBright = service.getIconIsBackColorBright();
            return isBackColorBright;
        } catch (Exception e) {
            VLog.e(TAG, "getIconIsBackColorBright exception", e);
            return false;
        }
    }

    public boolean getIconIsMonoStyle() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getIconIsMonoStyle");
            if (service == null) {
                return false;
            }
            boolean isMonoStyle = service.getIconIsMonoStyle();
            return isMonoStyle;
        } catch (Exception e) {
            VLog.e(TAG, "getIconIsMonoStyle exception", e);
            return false;
        }
    }

    public int getSystemColorMode() {
        int mode = -1;
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                mode = service.getSystemColorMode();
            } catch (Exception e) {
                VLog.e(TAG, "getSystemColorMode exception", e);
            }
        }
        debugThemeCustom("getSystemColorMode", ", mode = " + String.valueOf(mode));
        return mode;
    }

    public int getSystemColorPreMode() {
        int mode = -1;
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                mode = service.getSystemColorPreMode();
            } catch (Exception e) {
                VLog.e(TAG, "getSystemColorPreMode exception", e);
            }
        }
        debugThemeCustom("getSystemColorPreMode", ", mode = " + String.valueOf(mode));
        return mode;
    }

    public int getIconColorMode() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getIconColorMode");
            if (service == null) {
                return -1;
            }
            int mode = service.getIconColorMode();
            return mode;
        } catch (Exception e) {
            VLog.e(TAG, "getIconColorMode exception", e);
            return -1;
        }
    }

    public int getIconColorPreMode() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getIconColorPreMode");
            if (service == null) {
                return -1;
            }
            int mode = service.getIconColorPreMode();
            return mode;
        } catch (Exception e) {
            VLog.e(TAG, "getIconColorPreMode exception", e);
            return -1;
        }
    }

    public boolean registerSystemColorChangeListener(SystemColorListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("registerSystemColorChangeListener", ", callback = " + callback);
                return service.registerSystemColorChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "registerSystemColorChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean unregisterSystemColorChangeListener(SystemColorListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("unregisterSystemColorChangeListener", ", callback = " + callback);
                return service.unregisterSystemColorChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "unregisterSystemColorChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean registerIconColorChangeListener(IconColorListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("registerIconColorChangeListener", ", callback = " + callback);
                return service.registerIconColorChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "registerIconColorChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean unregisterIconColorChangeListener(IconColorListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("unregisterIconColorChangeListener", ", callback = " + callback);
                return service.unregisterIconColorChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "unregisterIconColorChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean registerSystemFilletChangeListener(SystemFilletListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                VLog.i(TAG, "registerSystemFilletChangeListener callback = " + callback);
                return service.registerSystemFilletChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "registerSystemFilletChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean unregisterSystemFilletChangeListener(SystemFilletListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                VLog.i(TAG, "unregisterSystemFilletChangeListener callback = " + callback);
                return service.unregisterSystemFilletChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "unregisterSystemFilletChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean registerSystemShadowChangeListener(SystemShadowListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("registerSystemShadowChangeListener", ", callback = " + callback);
                return service.registerSystemShadowChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "registerSystemShadowChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean unregisterSystemShadowChangeListener(SystemShadowListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("unregisterSystemShadowChangeListener", ", callback = " + callback);
                return service.unregisterSystemShadowChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "unregisterSystemShadowChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean registerSystemFontSizeChangeListener(SystemFontSizeListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("registerSystemFontSizeChangeListener", ", callback = " + callback);
                return service.registerSystemFontSizeChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "registerSystemFontSizeChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean unregisterSystemFontSizeChangeListener(SystemFontSizeListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("unregisterSystemFontSizeChangeListener", ", callback = " + callback);
                return service.unregisterSystemFontSizeChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "unregisterSystemFontSizeChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    private void debugThemeCustom(String func) {
        debugThemeCustom(func, "");
    }

    private void debugThemeCustom(String func, String info) {
        if (this.DEBUG_THEME_CUSTOM_TRACE) {
            VLog.i(TAG, func + info, new RuntimeException().fillInStackTrace());
        } else if (this.DEBUG_THEME_CUSTOM) {
            VLog.i(TAG, func + info);
        }
    }

    public Bundle getThemeCustomParasBundle(String packageName) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                return service.getThemeCustomParasBundle(packageName);
            } catch (Exception e) {
                VLog.e(TAG, "getThemeCustomParasBundle exception = ", e);
                return null;
            }
        }
        return null;
    }

    public boolean setColorPreModeForSystem(int mode) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("setColorPreModeForSystem", ", mode = " + mode);
                return service.setColorPreModeForSystem(mode);
            } catch (Exception e) {
                VLog.e(TAG, "setColorPreModeForSystem exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean setColorPreModeForIcon(int mode) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("setColorPreModeForIcon", ", mode = " + mode);
                return service.setColorPreModeForIcon(mode);
            } catch (Exception e) {
                VLog.e(TAG, "setColorPreModeForIcon exception", e);
                return false;
            }
        }
        return false;
    }

    public int getThemeConfigIconSize() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getThemeConfigIconSize");
            if (service == null) {
                return -1;
            }
            int size = service.getThemeConfigIconSize();
            return size;
        } catch (Exception e) {
            VLog.e(TAG, "getThemeConfigIconSize exception", e);
            return -1;
        }
    }

    public int getThemeConfigIconStyle() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getThemeConfigIconStyle");
            if (service == null) {
                return -1;
            }
            int style = service.getThemeConfigIconStyle();
            return style;
        } catch (Exception e) {
            VLog.e(TAG, "getThemeConfigIconStyle exception", e);
            return -1;
        }
    }

    public int getThemeConfigIconRadius() {
        IThemeIconManager service = getService();
        try {
            debugThemeCustom("getThemeConfigIconRadius");
            if (service == null) {
                return -1;
            }
            int radius = service.getThemeConfigIconStyle();
            return radius;
        } catch (Exception e) {
            VLog.e(TAG, "getThemeConfigIconRadius exception", e);
            return -1;
        }
    }

    public boolean setColorInfoForSystemMY(int primaryColor, int secondaryColor, int accent_color, int system_palette, int color_index, String theme_style, String color_source, int color_both) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                try {
                    try {
                        try {
                            debugThemeCustom("setColorInfoForSystemMY", ", primaryColor = " + Integer.toHexString(primaryColor) + ", secondaryColor = " + Integer.toHexString(secondaryColor) + ", accent_color = " + Integer.toHexString(accent_color) + ", system_palette = " + Integer.toHexString(system_palette) + ", color_index = " + String.valueOf(color_index) + ", theme_style = " + theme_style + ", color_source = " + color_source + ", color_both = " + String.valueOf(color_both));
                            return service.setColorInfoForSystemMY(primaryColor, secondaryColor, accent_color, system_palette, color_index, theme_style, color_source, color_both);
                        } catch (Exception e) {
                            e = e;
                            VLog.e(TAG, "setColorInfoForSystemMY exception = " + e.toString());
                            return false;
                        }
                    } catch (Exception e2) {
                        e = e2;
                    }
                } catch (Exception e3) {
                    e = e3;
                    VLog.e(TAG, "setColorInfoForSystemMY exception = " + e.toString());
                    return false;
                }
            } catch (Exception e4) {
                e = e4;
            }
        } else {
            return false;
        }
    }

    public String getSystemMYColorInfo() {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                String result = service.getSystemMYColorInfo();
                debugThemeCustom("getSystemMYColorInfo", ", result = " + result);
                return result;
            } catch (Exception e) {
                VLog.e(TAG, "getSystemMYColorInfo exception = " + e.toString());
                return null;
            }
        }
        return null;
    }

    public boolean isEnableSystemColorMode() {
        boolean isEnable = false;
        IThemeIconManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            isEnable = service.isEnableSystemColorMode();
            debugThemeCustom("isEnableSystemColorMode", ", isEnable = " + String.valueOf(isEnable));
            return isEnable;
        } catch (Exception e) {
            VLog.e(TAG, "isEnableSystemColorMode exception = " + e.toString());
            return isEnable;
        }
    }

    public boolean registerSystemColorExtChangeListener(SystemColorExtListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("registerSystemColorExtChangeListener", ", callback = " + callback);
                return service.registerSystemColorExtChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "registerSystemColorExtChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean unregisterSystemColorExtChangeListener(SystemColorExtListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                debugThemeCustom("unregisterSystemColorExtChangeListener", ", callback = " + callback);
                return service.unregisterSystemColorExtChangeListener(callback);
            } catch (Exception e) {
                VLog.e(TAG, "unregisterSystemColorExtChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public int[] getSystemColorWheelIntArray() {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                int[] result = service.getSystemColorWheelIntArray();
                debugThemeCustom("getSystemColorWheelIntArray", ", result = " + (result != null ? Arrays.toString(result) : "null"));
                return result;
            } catch (Exception e) {
                VLog.e(TAG, "getSystemColorWheelIntArray exception = " + e);
            }
        }
        return new int[15];
    }

    public int[] getSystemShadesByPrimaryColor(int primaryColor) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                debugThemeCustom("getSystemShadesByPrimaryColor", ", primaryColor = " + Integer.toHexString(primaryColor));
                return service.getSystemShadesByPrimaryColor(primaryColor);
            } catch (Exception e) {
                VLog.e(TAG, "getSystemShadesByPrimaryColor exception = " + e);
            }
        }
        return new int[15];
    }

    public int[][] getSystemShadesByPrimaryColors(int[] primaryColors) {
        if (primaryColors == null || primaryColors.length < 1) {
            return (int[][]) Array.newInstance((Class<?>) Integer.TYPE, 1, 15);
        }
        IThemeIconManager service = getService();
        int[][] ints = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, primaryColors.length, 15);
        if (service != null) {
            try {
                int[] intArray = service.getSystemShadesByPrimaryColors(primaryColors);
                if (intArray != null && intArray.length == primaryColors.length * 15) {
                    for (int i = 0; i < primaryColors.length; i++) {
                        System.arraycopy(intArray, i * 15, ints[i], 0, 15);
                    }
                }
                debugThemeCustom("getSystemShadesByPrimaryColors", ", primaryColors = " + (primaryColors != null ? Arrays.toString(primaryColors) : "null") + ", intArray = " + (intArray != null ? Arrays.toString(intArray) : "null"));
            } catch (Exception e) {
                VLog.e(TAG, "getSystemShadesByPrimaryColors exception = " + e);
            }
        }
        return ints;
    }

    public boolean setColorWheelForSystemMY(int[] colorWheel, int primaryColor, int secondaryColor, int accent_color, int system_palette, int color_index, String theme_style, String color_source, int color_both) {
        IThemeIconManager service = getService();
        if (service != null) {
            try {
                try {
                    try {
                        try {
                            debugThemeCustom("setColorWheelForSystemMY", ", primaryColor = " + Integer.toHexString(primaryColor) + ", secondaryColor = " + Integer.toHexString(secondaryColor) + ", accent_color = " + Integer.toHexString(accent_color) + ", system_palette = " + Integer.toHexString(system_palette) + ", color_index = " + String.valueOf(color_index) + ", theme_style = " + theme_style + ", color_source = " + color_source + ", color_both = " + String.valueOf(color_both) + ", colorWheel = " + (colorWheel != null ? Arrays.toString(colorWheel) : "null"));
                            return service.setColorWheelForSystemMY(colorWheel, primaryColor, secondaryColor, accent_color, system_palette, color_index, theme_style, color_source, color_both);
                        } catch (Exception e) {
                            e = e;
                            VLog.e(TAG, "setColorWheelForSystemMY exception = " + e);
                            return false;
                        }
                    } catch (Exception e2) {
                        e = e2;
                    }
                } catch (Exception e3) {
                    e = e3;
                    VLog.e(TAG, "setColorWheelForSystemMY exception = " + e);
                    return false;
                }
            } catch (Exception e4) {
                e = e4;
            }
        } else {
            return false;
        }
    }

    public boolean registerSystemColorWheelChangeListener(SystemColorWheelListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                boolean result = service.registerSystemColorWheelChangeListener(callback);
                VLog.i(TAG, "registerSystemColorWheelChangeListener result = " + String.valueOf(result) + ", callback = " + callback);
                return result;
            } catch (Exception e) {
                VLog.e(TAG, "registerSystemColorWheelChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public boolean unregisterSystemColorWheelChangeListener(SystemColorWheelListener callback) {
        IThemeIconManager service = getService();
        if (callback != null && service != null) {
            try {
                boolean result = service.unregisterSystemColorWheelChangeListener(callback);
                VLog.i(TAG, "unregisterSystemColorWheelChangeListener result = " + String.valueOf(result) + ", callback = " + callback);
                return result;
            } catch (Exception e) {
                VLog.e(TAG, "unregisterSystemColorWheelChangeListener exception", e);
                return false;
            }
        }
        return false;
    }

    public SystemColorShadesParam getSystemColorWheelShadesParam() {
        IThemeIconManager service = getService();
        SystemColorShadesParam param = new SystemColorShadesParam();
        if (service != null) {
            try {
                param.setColorShadesParam(service.getSystemColorWheelIntArray());
                param.setSystemColorMode(service.getSystemColorMode());
                debugThemeCustom("getSystemColorWheelShadesParam", ", param = " + param.toHexString());
            } catch (Exception e) {
                VLog.e(TAG, "getSystemColorWheelShadesParam exception = " + e);
            }
        }
        return param;
    }

    public String getThemePath(int mode) {
        return getThemePath(mode, -2);
    }

    public String getThemePath(int mode, int userId) {
        IThemeIconManager service = getService();
        if (service == null) {
            return null;
        }
        try {
            return service.getThemePath(mode, userId);
        } catch (Exception e) {
            VLog.e(TAG, "getThemePath mode = " + String.valueOf(mode) + ", userId = " + String.valueOf(userId) + ", exception", e);
            return null;
        }
    }
}
