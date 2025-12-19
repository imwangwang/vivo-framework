package com.vivo.perf.bigdata;

import android.app.ActivityThread;
import android.os.SystemProperties;
import com.vivo.statistics.sdk.GatherManager;

/* loaded from: classes.dex */
public class SQLiteTrace {
    private static final String TAG_SQLITE_TIMEOUT = "sqlite_timeout";
    private static final int FG_TIMEOUT = SystemProperties.getInt("persist.rms.sqlite_fg", 500);
    private static final int BG_TIMEOUT = SystemProperties.getInt("persist.rms.sqlite_bg", 2000);

    public static void sSQLiteTrace(long cost, String sql) {
        int timeout = Jank.getInstance().isFg() ? FG_TIMEOUT : BG_TIMEOUT;
        if (Jank.DISABLE || cost < timeout || Thread.currentThread().getId() != Jank.getInstance().getMainThreadId() || GatherManager.getInstance().getService() == null) {
            return;
        }
        GatherManager.getInstance().gather(TAG_SQLITE_TIMEOUT, ActivityThread.currentPackageName(), ActivityThread.currentProcessName(), sql, Boolean.valueOf(Jank.getInstance().isFg()), true, Integer.valueOf((int) cost), Long.valueOf(System.currentTimeMillis()));
    }
}
