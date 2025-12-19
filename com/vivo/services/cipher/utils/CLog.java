package com.vivo.services.cipher.utils;

import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class CLog {
    public static void v(String tag, String msg) {
        VLog.v(tag, msg);
    }

    public static void v(String tag, SecurityKeyConfigure configure, String msg) {
        VLog.v(tag, configure.getShortPackageName() + ": " + msg);
    }

    public static void d(String tag, String msg) {
        VLog.d(tag, msg);
    }

    public static void d(String tag, SecurityKeyConfigure configure, String msg) {
        VLog.d(tag, configure.getShortPackageName() + ": " + msg);
    }

    public static void i(String tag, String msg) {
        VLog.i(tag, msg);
    }

    public static void i(String tag, SecurityKeyConfigure configure, String msg) {
        VLog.i(tag, configure.getShortPackageName() + ": " + msg);
    }

    public static void w(String tag, String msg) {
        VLog.w(tag, msg);
    }

    public static void w(String tag, SecurityKeyConfigure configure, String msg) {
        VLog.w(tag, configure.getShortPackageName() + ": " + msg);
    }

    public static void e(String tag, String msg) {
        VLog.e(tag, msg);
    }

    public static void e(String tag, SecurityKeyConfigure configure, String msg) {
        VLog.e(tag, configure.getShortPackageName() + ": " + msg);
    }

    public static void e(String tag, String msg, Throwable tr) {
        VLog.e(tag, msg, tr);
    }
}
