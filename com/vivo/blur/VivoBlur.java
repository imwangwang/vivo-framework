package com.vivo.blur;

import android.os.Build;
import android.os.SystemProperties;
import android.view.Display;

/* loaded from: classes.dex */
public class VivoBlur {
    public static final int BLUR_API_LEVEL = 2;
    public static final float BLUR_DEFAULT_RADIUS = 0.0f;
    public static final String BLUR_SERVICE_ACTION = "vivo.intent.action.SYSTEM_BLUR_SERVICE";
    public static final String BLUR_SERVICE_PACKAGE = "com.vivo.systemblur.server";
    public static final int BLUR_TYPE_VIEW = 2;
    public static final int BLUR_TYPE_WINDOW = 1;
    private static final boolean DEBUGGABLE;
    public static final boolean DEBUG_INVALIDATE;
    public static final boolean ENABLE_BLUR;
    public static final boolean ENABLE_LOG;
    public static final boolean ENABLE_LOG_ALL;
    public static final int FLAG_ONLY_ROUND_CORNER_BOTTOM = 2;
    public static final int FLAG_ONLY_ROUND_CORNER_TOP = 1;
    public static final boolean IS_FOLD_SCREEN_DEVICE;
    public static final int LAYER_FOR_BLUR_VIEW = -99;
    public static final int LAYER_FOR_BLUR_WINDOW = -100;
    public static final int MAX_BLUR_SESSION_FPS = 240;
    public static final int MAX_BLUR_SF_FPS = 240;
    public static final boolean SYNC_BLUR;

    static {
        boolean z = true;
        DEBUGGABLE = "yes".equals(SystemProperties.get("persist.sys.log.ctrl", "no")) || Build.TYPE.equals("eng");
        ENABLE_BLUR = SystemProperties.getBoolean("debug.blur.enable", true);
        SYNC_BLUR = SystemProperties.getBoolean("debug.blur.sync", false);
        ENABLE_LOG_ALL = SystemProperties.getBoolean("debug.blur.log", false);
        if (!DEBUGGABLE && !ENABLE_LOG_ALL) {
            z = false;
        }
        ENABLE_LOG = z;
        DEBUG_INVALIDATE = SystemProperties.getBoolean("debug.blur.invalidate", false);
        IS_FOLD_SCREEN_DEVICE = "foldable".equals(SystemProperties.get("ro.vivo.device.type", ""));
    }

    public static boolean isUnfoldState(Display display) {
        return (!IS_FOLD_SCREEN_DEVICE || display == null || "local:secondary".equals(display.getUniqueId())) ? false : true;
    }
}
