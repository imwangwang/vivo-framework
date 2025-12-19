package com.vivo.vcodetransbase.utils;

import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class IoUtils {
    public static void closeQuietly(String tag, AutoCloseable closeable) throws Exception {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (RuntimeException rethrown) {
                throw rethrown;
            } catch (Exception e) {
                VLog.e(tag == null ? "Unknown" : tag, "Error: ", e);
            }
        }
    }

    public static void closeSafety(String tag, AutoCloseable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Throwable tr) {
                VLog.e(tag == null ? "Unknown" : tag, "Error: ", tr);
            }
        }
    }
}
