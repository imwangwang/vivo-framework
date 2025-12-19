package com.vivo.perf.bigdata;

import android.app.ActivityThread;
import android.os.IBinder;
import android.os.SystemProperties;
import com.vivo.statistics.sdk.GatherManager;

/* loaded from: classes.dex */
public class TransactTrace {
    private static final String TAG_TRANSACT_TIMEOUT = "transact_timeout";
    private static final int FG_TIMEOUT = SystemProperties.getInt("persist.rms.transact_fg", 1000);
    private static final int BG_TIMEOUT = SystemProperties.getInt("persist.rms.transact_bg", 5000);

    public static boolean isTraceTransact(int flags) {
        return (Jank.DISABLE || flags != 0 || ActivityThread.isSystem()) ? false : true;
    }

    public static void traceTransact(IBinder binder, int code, int flags, long cost) {
        int timeout = Jank.getInstance().isFg() ? FG_TIMEOUT : BG_TIMEOUT;
        if (cost < timeout || Thread.currentThread().getId() != Jank.getInstance().getMainThreadId()) {
            return;
        }
        try {
            GatherManager.getInstance().gather(TAG_TRANSACT_TIMEOUT, ActivityThread.currentPackageName(), ActivityThread.currentProcessName(), binder.getInterfaceDescriptor(), Boolean.valueOf(Jank.getInstance().isFg()), Integer.valueOf(code), Integer.valueOf((int) cost), Long.valueOf(System.currentTimeMillis()));
        } catch (Exception e) {
        }
    }
}
