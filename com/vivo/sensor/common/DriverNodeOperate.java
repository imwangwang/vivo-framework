package com.vivo.sensor.common;

import java.io.FileInputStream;
import java.io.IOException;

/* loaded from: classes.dex */
public class DriverNodeOperate {
    private static final int MAX_SIZE = 100;
    private static final String TAG = "DriverNodeOperate";

    public DriverNodeOperate() {
        SElog.d(TAG, "Init DriverNodeOperate");
    }

    public static boolean isPathExist(String Path) throws IOException {
        StringBuilder sb;
        FileInputStream inputStream = null;
        boolean isExist = false;
        try {
            isExist = true;
        } catch (Exception e) {
            if (0 != 0) {
                try {
                    inputStream.close();
                } catch (Exception e2) {
                    e = e2;
                    sb = new StringBuilder();
                    SElog.e(TAG, sb.append("close exception: ").append(e).toString());
                    return isExist;
                }
            }
        } catch (Throwable th) {
            if (0 != 0) {
                try {
                    inputStream.close();
                } catch (Exception e3) {
                    SElog.e(TAG, "close exception: " + e3);
                }
            }
            throw th;
        }
        try {
            new FileInputStream(Path).close();
        } catch (Exception e4) {
            e = e4;
            sb = new StringBuilder();
            SElog.e(TAG, sb.append("close exception: ").append(e).toString());
            return isExist;
        }
        return isExist;
    }

    public static String getString(String path) throws IOException {
        StringBuilder sb;
        FileInputStream inputStream = null;
        try {
            try {
                inputStream = new FileInputStream(path);
                byte[] buf = new byte[100];
                int len = inputStream.read(buf);
                String result = new String(buf, 0, len);
                try {
                    inputStream.close();
                    return result;
                } catch (Exception e) {
                    e = e;
                    sb = new StringBuilder();
                    SElog.e(TAG, sb.append("exception: ").append(e).toString());
                    return null;
                }
            } catch (Exception e2) {
                SElog.e(TAG, "exception: " + e2);
                if (inputStream == null) {
                    return null;
                }
                try {
                    inputStream.close();
                    return null;
                } catch (Exception e3) {
                    e = e3;
                    sb = new StringBuilder();
                    SElog.e(TAG, sb.append("exception: ").append(e).toString());
                    return null;
                }
            }
        } catch (Throwable th) {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e4) {
                    SElog.e(TAG, "exception: " + e4);
                }
            }
            throw th;
        }
    }
}
