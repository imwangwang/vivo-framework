package com.vivo.fingerprint.external;

import android.os.Process;
import android.text.TextUtils;
import android.util.Log;

/* loaded from: classes.dex */
public final class VSlog {
    private static final String DEBUG = "D";
    private static final String ERROR = "E";
    private static final String INFO = "I";
    private static final String VERBOSE = "V";
    private static final String WARN = "W";
    private static final String WTF = "WTF";

    public static int v(String tag, String msg) {
        Slog.localLog(getFormatContent(VERBOSE, tag, msg, null));
        return vivo.util.VSlog.v(tag, msg);
    }

    public static int v(String tag, String msg, Throwable tr) {
        Slog.localLog(getFormatContent(VERBOSE, tag, msg, tr));
        return vivo.util.VSlog.v(tag, msg, tr);
    }

    public static int d(String tag, String msg) {
        Slog.localLog(getFormatContent(DEBUG, tag, msg, null));
        return vivo.util.VSlog.d(tag, msg);
    }

    public static int d(String tag, String msg, Throwable tr) {
        Slog.localLog(getFormatContent(DEBUG, tag, msg, tr));
        return vivo.util.VSlog.d(tag, msg, tr);
    }

    public static int i(String tag, String msg) {
        Slog.localLog(getFormatContent(INFO, tag, msg, null));
        return vivo.util.VSlog.i(tag, msg);
    }

    public static int i(String tag, String msg, Throwable tr) {
        Slog.localLog(getFormatContent(INFO, tag, msg, tr));
        return vivo.util.VSlog.i(tag, msg, tr);
    }

    public static int w(String tag, String msg) {
        Slog.localLog(getFormatContent(WARN, tag, msg, null));
        return vivo.util.VSlog.w(tag, msg);
    }

    public static int w(String tag, String msg, Throwable tr) {
        Slog.localLog(getFormatContent(WARN, tag, msg, tr));
        return vivo.util.VSlog.w(tag, msg, tr);
    }

    public static int w(String tag, Throwable tr) {
        Slog.localLog(getFormatContent(WARN, tag, null, tr));
        return vivo.util.VSlog.w(tag, tr);
    }

    public static int e(String tag, String msg) {
        Slog.localLog(getFormatContent(ERROR, tag, msg, null));
        return vivo.util.VSlog.e(tag, msg);
    }

    public static int e(String tag, String msg, Throwable tr) {
        Slog.localLog(getFormatContent(ERROR, tag, msg, tr));
        return vivo.util.VSlog.e(tag, msg, tr);
    }

    public static int wtf(String tag, String msg) {
        Slog.localLog(getFormatContent(WTF, tag, msg, null));
        return vivo.util.VSlog.wtf(tag, msg);
    }

    public static int wtf(String tag, Throwable tr) {
        Slog.localLog(getFormatContent(WTF, tag, null, tr));
        return vivo.util.VSlog.wtf(tag, tr);
    }

    public static int wtf(String tag, String msg, Throwable tr) {
        Slog.localLog(getFormatContent(WTF, tag, msg, tr));
        return vivo.util.VSlog.wtf(tag, msg, tr);
    }

    private static String getFormatContent(String prior, String tag, String msg, Throwable tr) {
        StringBuilder sb = new StringBuilder(200);
        sb.append(Process.myPid());
        sb.append("  ");
        sb.append(Process.myTid());
        sb.append(" ");
        sb.append(prior);
        sb.append(" ");
        sb.append("_V_" + tag);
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
