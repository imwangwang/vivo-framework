package com.vivo.sensor.common;

import vivo.util.VSlog;

/* loaded from: classes.dex */
public class SElog {
    private static final String TAG_PREFIX = "Sensor_";
    private static boolean mIsBbklog = true;

    public static void setBbklog(boolean log) {
        mIsBbklog = log;
    }

    private SElog() {
    }

    private static String vTag(String tag) {
        StringBuilder newTag = new StringBuilder(TAG_PREFIX);
        return newTag.append(tag).toString();
    }

    public static int v(String tag, String msg) {
        if (mIsBbklog) {
            return VSlog.v(vTag(tag), msg);
        }
        return 0;
    }

    public static int v(String tag, String msg, Throwable tr) {
        if (mIsBbklog) {
            return VSlog.v(vTag(tag), msg, tr);
        }
        return 0;
    }

    public static int d(String tag, String msg) {
        if (mIsBbklog) {
            return VSlog.d(vTag(tag), msg);
        }
        return 0;
    }

    public static int d(String tag, String msg, Throwable tr) {
        if (mIsBbklog) {
            return VSlog.d(vTag(tag), msg, tr);
        }
        return 0;
    }

    public static int i(String tag, String msg) {
        if (mIsBbklog) {
            return VSlog.i(vTag(tag), msg);
        }
        return 0;
    }

    public static int i(String tag, String msg, Throwable tr) {
        if (mIsBbklog) {
            return VSlog.i(vTag(tag), msg, tr);
        }
        return 0;
    }

    public static int w(String tag, String msg) {
        if (mIsBbklog) {
            return VSlog.w(vTag(tag), msg);
        }
        return 0;
    }

    public static int w(String tag, String msg, Throwable tr) {
        if (mIsBbklog) {
            return VSlog.w(vTag(tag), msg, tr);
        }
        return 0;
    }

    public static int w(String tag, Throwable tr) {
        if (mIsBbklog) {
            return VSlog.w(vTag(tag), tr);
        }
        return 0;
    }

    public static int e(String tag, String msg) {
        if (mIsBbklog) {
            return VSlog.e(vTag(tag), msg);
        }
        return 0;
    }

    public static int e(String tag, String msg, Throwable tr) {
        if (mIsBbklog) {
            return VSlog.e(vTag(tag), msg, tr);
        }
        return 0;
    }

    public static int wtf(String tag, String msg) {
        return VSlog.wtf(vTag(tag), msg);
    }

    public static void wtfQuiet(String tag, String msg) {
        VSlog.wtfQuiet(vTag(tag), msg);
    }

    public static int wtfStack(String tag, String msg) {
        return VSlog.wtfStack(vTag(tag), msg);
    }

    public static int wtf(String tag, Throwable tr) {
        return VSlog.wtf(vTag(tag), tr);
    }

    public static int wtf(String tag, String msg, Throwable tr) {
        return VSlog.wtf(vTag(tag), msg, tr);
    }

    public static int println(int priority, String tag, String msg) {
        return VSlog.println(priority, vTag(tag), msg);
    }
}
