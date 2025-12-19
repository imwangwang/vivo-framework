package com.vivo.common.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class MiscUtils {
    private static final int MAX_LOG_LENGTH = 3800;
    private static final String TAG = "MiscUtils";

    public static void showSlogCompletion(String tag, String log) {
        if (log != null && log.length() > MAX_LOG_LENGTH) {
            String show = log.substring(0, MAX_LOG_LENGTH);
            VSlog.e(tag, show);
            if (log.length() - MAX_LOG_LENGTH > MAX_LOG_LENGTH) {
                String partLog = log.substring(MAX_LOG_LENGTH, log.length());
                showSlogCompletion(tag, partLog);
                return;
            } else {
                String surplusLog = log.substring(MAX_LOG_LENGTH, log.length());
                VSlog.e(tag, surplusLog);
                return;
            }
        }
        VSlog.e(tag, log);
    }

    public static String execCommand(String command) throws IOException {
        Runtime runtime = Runtime.getRuntime();
        InputStream inputstream = null;
        InputStreamReader inputstreamreader = null;
        BufferedReader bufferedreader = null;
        StringBuilder sb = new StringBuilder();
        try {
            Process proc = runtime.exec(command);
            if (proc == null) {
                return "";
            }
            try {
                try {
                    inputstream = proc.getInputStream();
                    inputstreamreader = new InputStreamReader(inputstream);
                    bufferedreader = new BufferedReader(inputstreamreader);
                    while (true) {
                        String line = bufferedreader.readLine();
                        if (line == null) {
                            break;
                        }
                        sb.append(line);
                        sb.append('\n');
                    }
                    bufferedreader.close();
                    inputstreamreader.close();
                } catch (Throwable th) {
                    if (bufferedreader != null) {
                        bufferedreader.close();
                    }
                    if (inputstreamreader != null) {
                        inputstreamreader.close();
                    }
                    if (inputstream != null) {
                        inputstream.close();
                    }
                    throw th;
                }
            } catch (IOException e) {
                e.printStackTrace();
                if (bufferedreader != null) {
                    bufferedreader.close();
                }
                if (inputstreamreader != null) {
                    inputstreamreader.close();
                }
                if (inputstream != null) {
                }
            }
            if (inputstream != null) {
                inputstream.close();
            }
            try {
                if (proc.waitFor() != 0) {
                    System.err.println("exit value = " + proc.exitValue());
                }
            } catch (InterruptedException e2) {
                System.err.println(e2);
            }
            return sb.toString();
        } catch (IOException e3) {
            e3.printStackTrace();
            return "";
        }
    }

    public static void dumpMeminfo(String tag) {
        try {
            String meminfo = execCommand("dumpsys -t 6 meminfo");
            showSlogCompletion(tag, meminfo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
