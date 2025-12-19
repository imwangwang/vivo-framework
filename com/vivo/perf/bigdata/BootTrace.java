package com.vivo.perf.bigdata;

import android.os.SystemClock;
import com.vivo.common.utils.VLog;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Locale;

/* loaded from: classes.dex */
public class BootTrace {
    private static final String BOOTPROF_FILE = "/data/system/perfdata/boottime/bootprof.txt";
    private static final String TAG = "BootTrace";
    private static final String TAG_SYSYTEM_BOOT_TIME = "system_boot_time";
    private static File bootprofFile;
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss:SSS", Locale.US);

    private static class Instance {
        private static final BootTrace INSTANCE = new BootTrace();

        private Instance() {
        }
    }

    private BootTrace() {
    }

    public static BootTrace getInstance() {
        return Instance.INSTANCE;
    }

    public void addBootEvent(String bootevent) throws IOException {
        bootprofFile = new File(BOOTPROF_FILE);
        FileOutputStream fos = null;
        try {
            try {
                try {
                    try {
                        if (!bootprofFile.exists()) {
                            bootprofFile.createNewFile();
                            bootprofFile.setWritable(true, false);
                            bootprofFile.setReadable(true, false);
                        }
                        String ctime = sdf.format(Long.valueOf(System.currentTimeMillis() + 28800000));
                        fos = new FileOutputStream(bootprofFile, true);
                        fos.write((ctime + ";" + bootevent + ";" + SystemClock.uptimeMillis() + "\n").getBytes());
                        fos.flush();
                        fos.close();
                    } catch (Throwable th) {
                        if (0 != 0) {
                            try {
                                fos.close();
                            } catch (IOException e) {
                                VLog.e(TAG, "Failure close /data/system/perfdata/boottime/bootprof.txt entry", e);
                            }
                        }
                        throw th;
                    }
                } catch (FileNotFoundException e2) {
                    VLog.e(TAG, "Failure open /data/system/perfdata/boottime/bootprof.txt, not found!", e2);
                    if (fos != null) {
                        fos.close();
                    }
                }
            } catch (IOException e3) {
                VLog.e(TAG, "Failure open /data/system/perfdata/boottime/bootprof.txt  entry", e3);
                if (fos != null) {
                    fos.close();
                }
            }
        } catch (IOException e4) {
            VLog.e(TAG, "Failure close /data/system/perfdata/boottime/bootprof.txt entry", e4);
        }
    }

    public void addBootEvent(String bootevent, boolean delexist) throws IOException {
        if (delexist) {
            bootprofFile = new File(BOOTPROF_FILE);
            if (bootprofFile.exists()) {
                bootprofFile.delete();
            }
        }
        addBootEvent(bootevent);
    }

    public void beginBootTrace(Object... args) {
    }
}
