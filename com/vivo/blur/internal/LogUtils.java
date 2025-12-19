package com.vivo.blur.internal;

import com.vivo.blur.VivoBlur;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class LogUtils {
    public static final int BLURVIEW_STATE_COMPOSITION_COMPLETED = 5;
    public static final int BLURVIEW_STATE_COMPOSITION_READY = 3;
    public static final int BLURVIEW_STATE_FRAME_AVAILABLE = 6;
    public static final int BLURVIEW_STATE_FRAME_ON_SCREEN = 7;
    public static final int BLURVIEW_STATE_LAYER_HAS_DRAW = 2;
    public static final int BLURVIEW_STATE_LAYER_UPDATED = 1;
    public static final int BLURVIEW_STATE_PREPARE_COMPOSITION = 4;
    private static final boolean DEBUG = VivoBlur.ENABLE_LOG;

    public static void i(String tag, String msg) {
        if (DEBUG) {
            VLog.i(tag, msg);
        }
    }

    public static void d(String tag, String msg) {
        if (DEBUG) {
            VLog.d(tag, msg);
        }
    }

    public static void i(String tag, String msg, Exception e) {
        if (DEBUG) {
            VLog.i(tag, msg, e);
        }
    }

    public static void d(String tag, String msg, Exception e) {
        if (DEBUG) {
            VLog.i(tag, msg, e);
        }
    }

    public static void w(String tag, String msg) {
        if (DEBUG) {
            VLog.w(tag, msg);
        }
    }

    public static void w(String tag, String msg, Exception e) {
        if (DEBUG) {
            VLog.w(tag, msg, e);
        }
    }

    public static void e(String tag, String msg) {
        VLog.e(tag, msg);
    }

    public static void e(String tag, String msg, Exception e) {
        VLog.e(tag, msg, e);
    }
}
