package com.vivo.fingerprint;

import android.os.Build;
import android.os.Process;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.LocalLog;
import android.util.Log;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public final class Slog {
    private static final String DEBUG = "D";
    private static final String ERROR = "E";
    private static final String INFO = "I";
    private static final int MAX_LINE = 2000;
    private static final String VERBOSE = "V";
    private static final String WARN = "W";
    private static final String WTF = "WTF";
    private static final LocalLog mLocalLog = new LocalLog(2000);

    private static boolean useAndroidLog() {
        return Build.IS_DEBUGGABLE || SystemProperties.getBoolean("persist.sys.log.fingerprint", false);
    }

    public static int v(String tag, String msg) {
        localLog(getFormatContent(VERBOSE, tag, msg, null));
        return android.util.Slog.v(tag, msg);
    }

    public static int v(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(VERBOSE, tag, msg, tr));
        return android.util.Slog.v(tag, msg, tr);
    }

    public static int verb(String tag, String msg) {
        localLog(getFormatContent(VERBOSE, tag, msg, null));
        return useAndroidLog() ? android.util.Slog.v(tag, msg) : VSlog.v(tag, msg);
    }

    public static int verb(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(VERBOSE, tag, msg, null));
        return useAndroidLog() ? android.util.Slog.v(tag, msg, tr) : VSlog.v(tag, msg, tr);
    }

    public static int d(String tag, String msg) {
        localLog(getFormatContent(DEBUG, tag, msg, null));
        return android.util.Slog.d(tag, msg);
    }

    public static int d(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(DEBUG, tag, msg, tr));
        return android.util.Slog.d(tag, msg, tr);
    }

    public static int debug(String tag, String msg) {
        localLog(getFormatContent(DEBUG, tag, msg, null));
        return useAndroidLog() ? android.util.Slog.d(tag, msg) : VSlog.d(tag, msg);
    }

    public static int debug(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(DEBUG, tag, msg, null));
        return useAndroidLog() ? android.util.Slog.d(tag, msg, tr) : VSlog.d(tag, msg, tr);
    }

    public static int i(String tag, String msg) {
        localLog(getFormatContent(INFO, tag, msg, null));
        return android.util.Slog.i(tag, msg);
    }

    public static int i(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(INFO, tag, msg, tr));
        return android.util.Slog.i(tag, msg, tr);
    }

    public static int info(String tag, String msg) {
        localLog(getFormatContent(INFO, tag, msg, null));
        return useAndroidLog() ? android.util.Slog.i(tag, msg) : VSlog.i(tag, msg);
    }

    public static int w(String tag, String msg) {
        localLog(getFormatContent(WARN, tag, msg, null));
        return android.util.Slog.w(tag, msg);
    }

    public static int w(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(WARN, tag, msg, tr));
        return android.util.Slog.w(tag, msg, tr);
    }

    public static int w(String tag, Throwable tr) {
        localLog(getFormatContent(WARN, tag, null, tr));
        return android.util.Slog.w(tag, tr);
    }

    public static int warning(String tag, String msg) {
        localLog(getFormatContent(WARN, tag, msg, null));
        return useAndroidLog() ? android.util.Slog.w(tag, msg) : VSlog.w(tag, msg);
    }

    public static int warning(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(WARN, tag, msg, tr));
        return useAndroidLog() ? android.util.Slog.w(tag, msg, tr) : VSlog.w(tag, msg, tr);
    }

    public static int e(String tag, String msg) {
        localLog(getFormatContent(ERROR, tag, msg, null));
        return android.util.Slog.e(tag, msg);
    }

    public static int e(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(ERROR, tag, msg, tr));
        return android.util.Slog.e(tag, msg, tr);
    }

    public static int error(String tag, String msg) {
        localLog(getFormatContent(ERROR, tag, msg, null));
        return useAndroidLog() ? android.util.Slog.e(tag, msg) : VSlog.e(tag, msg);
    }

    public static int error(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(ERROR, tag, msg, tr));
        return useAndroidLog() ? android.util.Slog.e(tag, msg, tr) : VSlog.e(tag, msg, tr);
    }

    public static int wtf(String tag, String msg) {
        localLog(getFormatContent(WTF, tag, msg, null));
        return android.util.Slog.wtf(tag, msg);
    }

    public static int wtf(String tag, Throwable tr) {
        localLog(getFormatContent(WTF, tag, null, tr));
        return android.util.Slog.wtf(tag, tr);
    }

    public static int wtf(String tag, String msg, Throwable tr) {
        localLog(getFormatContent(WTF, tag, msg, tr));
        return android.util.Slog.wtf(tag, msg, tr);
    }

    private static void localLog(String message) {
        mLocalLog.log(message);
    }

    public static void dump(FileDescriptor fd, PrintWriter pw, String[] args) {
        mLocalLog.dump(fd, pw, args);
    }

    private static String getFormatContent(String prior, String tag, String msg, Throwable tr) {
        StringBuilder sb = new StringBuilder(200);
        sb.append(Process.myPid());
        sb.append("  ");
        sb.append(Process.myTid());
        sb.append(" ");
        sb.append(prior);
        sb.append(" ");
        sb.append(tag);
        sb.append(": ");
        if (!TextUtils.isEmpty(msg)) {
            sb.append(msg);
        }
        if (tr != null) {
            String trb = Log.getStackTraceString(tr);
            sb.append("\n");
            sb.append(trb);
        }
        String trb2 = sb.toString();
        return trb2;
    }
}
