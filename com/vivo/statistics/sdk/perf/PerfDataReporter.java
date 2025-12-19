package com.vivo.statistics.sdk.perf;

import com.vivo.common.utils.VLog;
import com.vivo.statistics.sdk.ArgPack;
import com.vivo.vdragdrop.constant.FrameworkVersionConstant;
import java.io.PrintWriter;

/* loaded from: classes.dex */
public class PerfDataReporter {
    public static final int SERIAL_NUM_FIRST = 0;
    public static final int SERIAL_NUM_LAST = Integer.MAX_VALUE;
    public static final int SERIAL_NUM_ONCE = -1;
    public static final String TAG = "PerfDataReporter";

    private static final class Instance {
        private static final PerfDataReporter INSTANCE = new PerfDataReporter();

        private Instance() {
        }
    }

    public static PerfDataReporter getInstance() {
        return Instance.INSTANCE;
    }

    public int getDataCenterVersionCode() {
        IPerfGatherServer reporter = GatherServerBinderMgr.getInstance().getPerfGatherServer();
        if (reporter != null) {
            try {
                return reporter.getDataCenterVersionCode();
            } catch (Exception e) {
                VLog.e(TAG, "getDataCenterVersionCode failed.", e);
                return -1;
            }
        }
        return -1;
    }

    public void reportOnce(String tag, int dataVer, Object... args) {
        IPerfGatherServer reporter = GatherServerBinderMgr.getInstance().getPerfGatherServer();
        if (reporter != null) {
            try {
                reporter.report(tag, dataVer, -1, new ArgPack(args));
            } catch (Exception e) {
                VLog.e(TAG, "reportOnce failed.", e);
            }
        }
    }

    public void reportSeries(String tag, int dataVer, int serialno, Object... args) {
        IPerfGatherServer reporter = GatherServerBinderMgr.getInstance().getPerfGatherServer();
        if (reporter != null) {
            try {
                reporter.report(tag, dataVer, serialno, new ArgPack(args));
            } catch (Exception e) {
                VLog.e(TAG, "reportSeries failed.", e);
            }
        }
    }

    public void dump(PrintWriter pw, String[] args) {
        if (args.length >= 1 && args[0].equalsIgnoreCase("--reportOnce")) {
            reportOnce(FrameworkVersionConstant.KEY_FRAME_WORK_VERSION_MAIN, 1, "hello world", 1, new int[]{1, 2, 3});
            return;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("--reportSeries")) {
            reportSeries(FrameworkVersionConstant.KEY_FRAME_WORK_VERSION_MAIN, 1, 0, "ni hao", 2, new int[]{1, 2, 3});
        } else if (args.length >= 1 && args[0].equalsIgnoreCase("--reportAndEndSeries")) {
            reportSeries(FrameworkVersionConstant.KEY_FRAME_WORK_VERSION_MAIN, 1, Integer.MAX_VALUE, "bye bye", 3, new int[]{1, 2, 3});
        }
    }
}
