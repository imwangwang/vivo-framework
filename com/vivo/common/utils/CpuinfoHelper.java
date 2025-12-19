package com.vivo.common.utils;

import com.android.internal.util.FastPrintWriter;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.FileReader;
import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class CpuinfoHelper {
    private static final String CPU_CORE_INFO_PATTERN = "/sys/devices/system/cpu/cpu";
    private static final String CPU_INFO_BASE_PATH = "/sys/devices/system/cpu/";

    public static class CpuCoreInfo {
        public int core;
        public int cpuinfo_max_freq;
        public int cpuinfo_min_freq;
        public int online;
        public int scaling_cur_freq;

        public String toString() {
            return "cpu" + this.core + "{ online=" + this.online + " scaling_cur_freq=" + this.scaling_cur_freq + " cpuinfo_max_freq=" + this.cpuinfo_max_freq + " cpuinfo_min_freq=" + this.cpuinfo_min_freq + " }";
        }
    }

    public static int getCpuNumCores() {
        try {
            File dir = new File(CPU_INFO_BASE_PATH);
            File[] files = dir.listFiles(new FileFilter() { // from class: com.vivo.common.utils.CpuinfoHelper.1CpuFilter
                @Override // java.io.FileFilter
                public boolean accept(File pathname) {
                    if (Pattern.matches("cpu[0-9]", pathname.getName())) {
                        return true;
                    }
                    return false;
                }
            });
            return files.length;
        } catch (Exception e) {
            return 1;
        }
    }

    private static String readLine(File file) throws IOException {
        BufferedReader reader = null;
        try {
            try {
                reader = new BufferedReader(new FileReader(file));
                String line = reader.readLine();
                try {
                    reader.close();
                } catch (Exception e) {
                }
                return line;
            } catch (Throwable th) {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (Exception e2) {
                    }
                }
                throw th;
            }
        } catch (Exception e3) {
            e3.printStackTrace();
            if (reader == null) {
                return null;
            }
            try {
                reader.close();
                return null;
            } catch (Exception e4) {
                return null;
            }
        }
    }

    private static int getIntFromFile(String filename) throws NumberFormatException {
        try {
            File file = new File(filename);
            if (!file.exists()) {
                return -1;
            }
            String content = readLine(file);
            int result = Integer.parseInt(content, 10);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public static String printCurrentCpuStatus() {
        StringWriter sw = new StringWriter();
        FastPrintWriter fastPrintWriter = new FastPrintWriter(sw, false, 128);
        List<CpuCoreInfo> cpus = getCpuCoreInfos();
        for (CpuCoreInfo cpu : cpus) {
            fastPrintWriter.print(cpu);
            fastPrintWriter.print("\n");
        }
        fastPrintWriter.flush();
        return sw.toString();
    }

    public static CpuCoreInfo getCpuCoreInfo(int cpuNo) {
        CpuCoreInfo cpu = new CpuCoreInfo();
        File cpuBaseDir = new File(CPU_CORE_INFO_PATTERN + cpuNo);
        if (cpuBaseDir.exists()) {
            cpu.core = cpuNo;
            cpu.online = getIntFromFile(CPU_CORE_INFO_PATTERN + cpuNo + "/online");
            cpu.scaling_cur_freq = getIntFromFile(CPU_CORE_INFO_PATTERN + cpuNo + "/cpufreq/scaling_cur_freq");
            cpu.cpuinfo_max_freq = getIntFromFile(CPU_CORE_INFO_PATTERN + cpuNo + "/cpufreq/cpuinfo_max_freq");
            cpu.cpuinfo_min_freq = getIntFromFile(CPU_CORE_INFO_PATTERN + cpuNo + "/cpufreq/cpuinfo_min_freq");
            return cpu;
        }
        return null;
    }

    public static List<CpuCoreInfo> getCpuCoreInfos() {
        int coreNum = getCpuNumCores();
        List<CpuCoreInfo> cpus = new ArrayList<>();
        for (int i = 0; i < coreNum; i++) {
            CpuCoreInfo cpu = getCpuCoreInfo(i);
            if (cpu != null) {
                cpus.add(cpu);
            }
        }
        return cpus;
    }
}
