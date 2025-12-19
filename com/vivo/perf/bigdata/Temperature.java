package com.vivo.perf.bigdata;

import android.os.SystemClock;
import com.vivo.common.utils.VLog;
import java.io.File;

/* loaded from: classes.dex */
public class Temperature {
    private static final String REGEX = "case_therm|board_therm|quiet_therm|mtktsAP|quiet-therm-adc|skin-therm|ap_ntc";
    private static final String SAMSUNG_THERMAL = "/sys/class/hwmon/hwmon0/temp1_input";
    private static final String THERMAL_DIR = "/sys/class/thermal/";
    private static final int UPDATE_TIME = 30000;
    private static long sLastUpdateTime = 0;
    public static final String subTAG = "Temperature";
    private static final File TEMP_FILE = getTempFile();
    private static int sLastTemp = 0;

    public static int getTemp() throws Exception {
        if (TEMP_FILE == null) {
            VLog.w(subTAG, "temp file == null");
            return -1;
        }
        if (isTimeout()) {
            update();
        }
        return sLastTemp;
    }

    private static boolean isTimeout() {
        return sLastUpdateTime == 0 || SystemClock.uptimeMillis() - sLastUpdateTime >= 30000;
    }

    public static void update() throws Exception {
        sLastUpdateTime = SystemClock.uptimeMillis();
        String str = FileUtils.readLocalLine(TEMP_FILE, 32);
        if (str == null || str.length() == 0) {
            sLastTemp = -1;
            return;
        }
        try {
            int temp = Integer.parseInt(str);
            sLastTemp = temp > 1000 ? temp / 1000 : temp;
        } catch (Exception e) {
            VLog.i(subTAG, "parse error", e);
        }
    }

    private static File getTempFile() {
        File[] dirs;
        File dir = new File(THERMAL_DIR);
        if (dir.exists() && dir.isDirectory() && (dirs = dir.listFiles()) != null && dirs.length != 0) {
            for (File file : dirs) {
                if (file.isDirectory()) {
                    String path = file.getAbsolutePath();
                    File temp = new File(path + "/temp");
                    File type = new File(path + "/type");
                    if (temp.exists() && type.exists()) {
                        String typeId = FileUtils.readLocalLine(type.toString());
                        VLog.i(subTAG, "thermal path:" + path + "  typeId:" + typeId);
                        if (typeId != null && typeId.matches(REGEX)) {
                            return temp;
                        }
                    }
                }
            }
            return null;
        }
        return null;
    }
}
