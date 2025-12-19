package com.vivo.framework.aivirus;

import android.os.Build;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public final class LogUtils {
    public static final boolean DEBUG = SystemProperties.getBoolean("debug.secure.debug", false);
    public static final boolean IS_ENG = Build.TYPE.equals("eng");
    public static final boolean IS_LOG_CTRL_OPEN = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes");
    public static final String KEY_VIVO_LOG_CTRL = "persist.sys.log.ctrl";

    public static void v(String tag, String msg) {
        if (IS_ENG || IS_LOG_CTRL_OPEN || DEBUG) {
            VLog.v(tag, msg);
        }
    }

    public static void d(String tag, String msg) {
        if (IS_ENG || IS_LOG_CTRL_OPEN || DEBUG) {
            VLog.d(tag, msg);
        }
    }

    public static void i(String tag, String msg) {
        VLog.i(tag, msg);
    }

    public static void w(String tag, String msg) {
        VLog.w(tag, msg);
    }

    public static void e(String tag, String msg) {
        VLog.e(tag, msg);
    }
}
