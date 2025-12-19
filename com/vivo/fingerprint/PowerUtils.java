package com.vivo.fingerprint;

import android.os.FileUtils;
import android.os.SystemClock;
import java.io.IOException;

/* loaded from: classes.dex */
public class PowerUtils {
    private static final String NODE_BL_LEVEL = "/sys/lcm/bl_level";
    private static final String NODE_BL_LEVEL_FOLD = "/sys/lcm1/bl_level";
    private static final String NODE_HBM = "/sys/lcm/oled_hbm";
    private static final String TAG = "PowerUtils";

    private static boolean writeBuffer(String path, String value) {
        debug("write p:" + path + ", v:" + value, new Object[0]);
        boolean exec = false;
        long start = SystemClock.elapsedRealtime();
        try {
            FileUtils.stringToFile(path, value);
            exec = true;
        } catch (IOException e) {
            error("write failed: %s", e.getMessage());
        }
        debug("writeBuffer cost " + (SystemClock.elapsedRealtime() - start), new Object[0]);
        return exec;
    }

    public static void closeHbmAndSetLights(int brightness) {
        writeBuffer(NODE_HBM, Integer.toString(brightness, 10));
    }

    public static void sendLcmToSetBl(boolean deviceFold) {
        if (deviceFold) {
            writeBuffer(NODE_BL_LEVEL_FOLD, "0x10000000");
        } else {
            writeBuffer(NODE_BL_LEVEL, "0x10000000");
        }
    }

    public static void setNodeBacklight(int backlight, boolean deviceFold) {
        if (deviceFold) {
            writeNote(NODE_BL_LEVEL_FOLD, backlight);
        } else {
            writeNote(NODE_BL_LEVEL, backlight);
        }
    }

    private static void writeNote(String path, int v) {
        String value = Integer.toString(v, 10);
        writeBuffer(path, value);
    }

    private static void debug(String format, Object... args) {
        Slog.debug(TAG, String.format(format, args));
    }

    private static void info(String format, Object... args) {
        Slog.info(TAG, String.format(format, args));
    }

    private static void warning(String format, Object... args) {
        Slog.warning(TAG, String.format(format, args));
    }

    private static void error(String format, Object... args) {
        Slog.error(TAG, String.format(format, args));
    }
}
