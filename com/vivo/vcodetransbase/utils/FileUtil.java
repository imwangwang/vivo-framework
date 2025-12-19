package com.vivo.vcodetransbase.utils;

import android.text.TextUtils;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

/* loaded from: classes.dex */
public class FileUtil {
    public static String readFile(String tag, File path) throws Exception {
        if (!path.exists()) {
            return null;
        }
        FileReader fr = null;
        BufferedReader br = null;
        try {
            fr = new FileReader(path);
            br = new BufferedReader(fr);
            StringBuilder sb = new StringBuilder();
            while (true) {
                String line = br.readLine();
                if (line == null) {
                    return sb.toString();
                }
                sb.append(line);
            }
        } catch (Exception e) {
            VLog.i(tag, "", e);
            return null;
        } finally {
            IoUtils.closeQuietly(tag, br);
            IoUtils.closeQuietly(tag, fr);
        }
    }

    public static String getFileName(String path) {
        int index;
        if (!TextUtils.isEmpty(path) && (index = path.lastIndexOf(VivoRemoteClipConstans.UNIX_SEPARATOR)) < path.length() - 1) {
            return path.substring(index + 1);
        }
        return null;
    }
}
