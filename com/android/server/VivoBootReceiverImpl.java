package com.android.server;

import android.os.FileUtils;
import android.os.SystemProperties;
import com.vivo.sensor.config.FileCheck;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoBootReceiverImpl implements IVivoBootReceiver {
    private static final String TAG = "VivoBootReceiverImpl";
    private static final String TAG_TOMBSTONE = "SYSTEM_TOMBSTONE";

    public void appendDropBoxSystemHeaders(StringBuilder sb) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        Date timestamp = new Date();
        String vivoVersion = SystemProperties.get(FileCheck.PERSIST_LOCAL_VERSION, "Unavailable");
        sb.append("Time: ").append(sdf.format(timestamp)).append("\n");
        sb.append("Softversion: ").append(vivoVersion).append("\n");
    }

    /* JADX WARN: Removed duplicated region for block: B:53:0x0097 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:60:? A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void addErrorToDropBoxByLogcat(java.lang.String r21, java.lang.StringBuilder r22, int r23) throws java.lang.Throwable {
        /*
            r20 = this;
            java.lang.String r0 = "SYSTEM_TOMBSTONE"
            r1 = r21
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L9d
            r2 = 0
            java.lang.ProcessBuilder r0 = new java.lang.ProcessBuilder     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            java.lang.String r3 = "/system/bin/timeout"
            java.lang.String r4 = "-k"
            java.lang.String r5 = "15s"
            java.lang.String r6 = "10s"
            java.lang.String r7 = "/system/bin/logcat"
            java.lang.String r8 = "-v"
            java.lang.String r9 = "threadtime"
            java.lang.String r10 = "-b"
            java.lang.String r11 = "events"
            java.lang.String r12 = "-b"
            java.lang.String r13 = "system"
            java.lang.String r14 = "-b"
            java.lang.String r15 = "main"
            java.lang.String r16 = "-b"
            java.lang.String r17 = "radio"
            java.lang.String r18 = "-t"
            java.lang.String r19 = java.lang.String.valueOf(r23)     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            java.lang.String[] r3 = new java.lang.String[]{r3, r4, r5, r6, r7, r8, r9, r10, r11, r12, r13, r14, r15, r16, r17, r18, r19}     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            r0.<init>(r3)     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            r3 = 1
            java.lang.ProcessBuilder r0 = r0.redirectErrorStream(r3)     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            java.lang.Process r0 = r0.start()     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            r3 = r0
            java.io.OutputStream r0 = r3.getOutputStream()     // Catch: java.io.IOException -> L4d java.lang.Throwable -> L7d
            r0.close()     // Catch: java.io.IOException -> L4d java.lang.Throwable -> L7d
            goto L4e
        L4d:
            r0 = move-exception
        L4e:
            java.io.InputStream r0 = r3.getErrorStream()     // Catch: java.io.IOException -> L56 java.lang.Throwable -> L7d
            r0.close()     // Catch: java.io.IOException -> L56 java.lang.Throwable -> L7d
            goto L57
        L56:
            r0 = move-exception
        L57:
            java.io.InputStreamReader r0 = new java.io.InputStreamReader     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            java.io.InputStream r4 = r3.getInputStream()     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            r0.<init>(r4)     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            r2 = r0
            r0 = 8192(0x2000, float:1.14794E-41)
            char[] r0 = new char[r0]     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
        L65:
            int r4 = r2.read(r0)     // Catch: java.lang.Throwable -> L7d java.io.IOException -> L82
            r5 = r4
            if (r4 <= 0) goto L75
            r4 = 0
            r6 = r22
            r6.append(r0, r4, r5)     // Catch: java.io.IOException -> L73 java.lang.Throwable -> L93
            goto L65
        L73:
            r0 = move-exception
            goto L85
        L75:
            r6 = r22
            r2.close()     // Catch: java.io.IOException -> L7b
            goto L9f
        L7b:
            r0 = move-exception
            goto L9f
        L7d:
            r0 = move-exception
            r6 = r22
        L80:
            r3 = r0
            goto L95
        L82:
            r0 = move-exception
            r6 = r22
        L85:
            java.lang.String r3 = "VivoBootReceiverImpl"
            java.lang.String r4 = "Error running logcat"
            vivo.util.VSlog.e(r3, r4, r0)     // Catch: java.lang.Throwable -> L93
            if (r2 == 0) goto L9f
            r2.close()     // Catch: java.io.IOException -> L7b
            goto L9f
        L93:
            r0 = move-exception
            goto L80
        L95:
            if (r2 == 0) goto L9c
            r2.close()     // Catch: java.io.IOException -> L9b
            goto L9c
        L9b:
            r0 = move-exception
        L9c:
            throw r3
        L9d:
            r6 = r22
        L9f:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.android.server.VivoBootReceiverImpl.addErrorToDropBoxByLogcat(java.lang.String, java.lang.StringBuilder, int):void");
    }

    public void addErrorToDropBoxByEXP(String tag, StringBuilder sb) throws IOException {
        if (!TAG_TOMBSTONE.equals(tag)) {
            return;
        }
        sb.append("\n--------- beginning of kernel\n");
        InputStreamReader inputKernel = null;
        try {
            try {
                try {
                    Process kernelProc = new ProcessBuilder("/system/bin/dmesg", "-ST").redirectErrorStream(true).start();
                    try {
                        kernelProc.getOutputStream().close();
                    } catch (IOException e) {
                    }
                    try {
                        kernelProc.getErrorStream().close();
                    } catch (IOException e2) {
                    }
                    inputKernel = new InputStreamReader(kernelProc.getInputStream());
                    char[] buf = new char[8192];
                    while (true) {
                        int num = inputKernel.read(buf);
                        if (num <= 0) {
                            inputKernel.close();
                            return;
                        }
                        sb.append(buf, 0, num);
                    }
                } catch (IOException e3) {
                    VSlog.e(TAG, "Error running logcat", e3);
                    if (inputKernel != null) {
                        inputKernel.close();
                    }
                }
            } catch (IOException e4) {
            }
        } catch (Throwable th) {
            if (0 != 0) {
                try {
                    inputKernel.close();
                } catch (IOException e5) {
                }
            }
            throw th;
        }
    }

    public void addFdLeaklogToDropbox(File file, File logfile, StringBuilder sb) throws IOException {
        VSlog.i(TAG, "add FdLeak log To Dropbox.");
        try {
            sb.append(FileUtils.readTextFile(logfile, 5898240, "[[TRUNCATED]]\n"));
        } catch (Exception e) {
            VSlog.e(TAG, "Error reading " + logfile, e);
        }
        logfile.delete();
        readOpenFilesInfoFromTombstone(file, 300, sb);
    }

    public static void readOpenFilesInfoFromTombstone(File sourceFile, int totalReadLine, StringBuilder sb) throws IOException {
        int lineCount = getLineCount(sourceFile);
        if (lineCount > totalReadLine) {
            readOpenFilesInfoFromTombstone(sourceFile, lineCount - totalReadLine, totalReadLine, sb);
        }
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:35:0x0063 -> B:72:0x007d). Please report as a decompilation issue!!! */
    public static void readOpenFilesInfoFromTombstone(File sourceFile, int fromLineNumber, int totalReadLine, StringBuilder sb) throws IOException {
        FileReader in = null;
        LineNumberReader reader = null;
        String s = "";
        if (fromLineNumber < 0 || totalReadLine <= 0) {
            return;
        }
        int lines = 0;
        int i = 0;
        boolean isFoundOpenfilesStr = false;
        try {
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            try {
                in = new FileReader(sourceFile);
                reader = new LineNumberReader(in);
                while (s != null) {
                    lines++;
                    s = reader.readLine();
                    if (!isFoundOpenfilesStr && s != null && s.contains("open files:")) {
                        isFoundOpenfilesStr = true;
                        sb.append("open files:").append("\n");
                    }
                    if (lines - fromLineNumber >= 0 && i < totalReadLine && isFoundOpenfilesStr) {
                        i++;
                        if (s != null && s.startsWith("    fd ")) {
                            sb.append(s).append("\n");
                        }
                    }
                }
                try {
                    reader.close();
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
                in.close();
            } catch (Exception e3) {
                e3.printStackTrace();
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (Exception e4) {
                        e4.printStackTrace();
                    }
                }
                if (in == null) {
                } else {
                    in.close();
                }
            }
        } finally {
        }
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:8:0x0020 -> B:23:0x0030). Please report as a decompilation issue!!! */
    public static int getLineCount(File sourceFile) {
        LineNumberReader lineNumberReader = null;
        int lineNumber = 0;
        try {
            try {
                try {
                    lineNumberReader = new LineNumberReader(new FileReader(sourceFile));
                    lineNumberReader.skip(Long.MAX_VALUE);
                    lineNumber = lineNumberReader.getLineNumber();
                    lineNumberReader.close();
                } catch (Exception e) {
                    e.printStackTrace();
                    if (lineNumberReader != null) {
                        lineNumberReader.close();
                    }
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
            return lineNumber;
        } catch (Throwable th) {
            if (lineNumberReader != null) {
                try {
                    lineNumberReader.close();
                } catch (Exception e3) {
                    e3.printStackTrace();
                }
            }
            throw th;
        }
    }
}
