package com.vivo.perf.bigdata;

import com.vivo.common.utils.VLog;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

/* loaded from: classes.dex */
public class FileUtils {
    private static int DEFAULT_FILE_LINESIZE = 128;
    public static final String subTAG = "FileUtils";

    public static String readLocalLine(String path) {
        return readLocalLine(path, DEFAULT_FILE_LINESIZE);
    }

    public static String readLocalLine(String path, int lineSize) {
        return readLocalLine(new File(path), lineSize);
    }

    public static String readLocalLine(File file, int lineSize) throws Exception {
        if (file == null || !file.exists()) {
            return null;
        }
        String line = null;
        BufferedReader reader = null;
        FileReader fr = null;
        try {
            try {
                fr = new FileReader(file);
                reader = new BufferedReader(fr, lineSize);
                line = reader.readLine();
            } catch (Exception e) {
                VLog.e(subTAG, "Exception!!!  file=" + file.getPath() + "  e=" + e.getMessage());
            }
            return line;
        } finally {
            closeQuietly(reader);
            closeQuietly(fr);
        }
    }

    public static void closeQuietly(AutoCloseable closeable) throws Exception {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (RuntimeException rethrown) {
                throw rethrown;
            } catch (Exception e) {
            }
        }
    }
}
