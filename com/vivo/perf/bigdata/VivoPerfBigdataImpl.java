package com.vivo.perf.bigdata;

import android.app.Activity;
import android.content.ComponentName;
import android.content.pm.ActivityInfo;
import android.os.IBinder;
import android.os.SystemProperties;
import com.vivo.perf.bigdata.Jank;
import java.io.IOException;

/* loaded from: classes.dex */
public class VivoPerfBigdataImpl implements IVivoPerfBigdata {
    public static final boolean isPerfBigdataEnable = SystemProperties.getBoolean("persist.rms.bigdata_enable", true);

    private static class Instance {
        private static final VivoPerfBigdataImpl INSTANCE = new VivoPerfBigdataImpl();

        private Instance() {
        }
    }

    private VivoPerfBigdataImpl() {
    }

    public static VivoPerfBigdataImpl getInstance() {
        return Instance.INSTANCE;
    }

    public void resumeActivity(Activity activity) {
        if (isPerfBigdataEnable) {
            Jank.getInstance().resumeActivity(activity.getClass().getName());
        }
    }

    public void pauseActivity(Activity activity) {
        Jank.AppDisplayDetailInfo appDisplayDetailInfo = new Jank.AppDisplayDetailInfo(activity.getPackageName(), activity.getComponentName().flattenToShortString(), activity.getLocalClassName());
        if (isPerfBigdataEnable) {
            Jank.getInstance().pauseActivity(appDisplayDetailInfo);
        }
    }

    public void pauseActivity(ActivityInfo activityInfo) {
        Jank.AppDisplayDetailInfo appDisplayDetailInfo = new Jank.AppDisplayDetailInfo(activityInfo.packageName, new ComponentName(activityInfo.packageName, activityInfo.name).flattenToShortString(), activityInfo.name);
        if (isPerfBigdataEnable) {
            Jank.getInstance().pauseActivity(appDisplayDetailInfo);
        }
    }

    public void handleEventTimeout(int event, long cost) {
        if (isPerfBigdataEnable) {
            Jank.getInstance().handleEventTimeout(event, cost);
        }
    }

    public void handleBroadcastTimeout(String action, boolean order, long cost) {
        if (isPerfBigdataEnable) {
            Jank.getInstance().handleBroadcastTimeout(action, order, cost);
        }
    }

    public boolean isTraceTransact(int flags) {
        if (isPerfBigdataEnable) {
            return TransactTrace.isTraceTransact(flags);
        }
        return false;
    }

    public void traceTransact(IBinder binder, int code, int flags, long cost) {
        if (isPerfBigdataEnable) {
            TransactTrace.traceTransact(binder, code, flags, cost);
        }
    }

    public void dropFrames(int skippedFrames, long vsync) {
        if (isPerfBigdataEnable) {
            Jank.getInstance().dropFrames(skippedFrames, vsync);
        }
    }

    public void sSQLiteTrace(long cost, String sql) {
        if (isPerfBigdataEnable) {
            SQLiteTrace.sSQLiteTrace(cost, sql);
        }
    }

    public void setListViewState(int state, long duration) {
        if (isPerfBigdataEnable) {
            Jank.getInstance().setListViewState(state, duration);
        }
    }

    public void destroyActivity(String className) {
        if (isPerfBigdataEnable) {
            Jank.getInstance().destroyActivity(className);
        }
    }

    public void stopActivity(String className) {
        if (isPerfBigdataEnable) {
            Jank.getInstance().stopActivity(className);
        }
    }

    public void beginLaunchApp(String packageName, String className) {
        if (isPerfBigdataEnable) {
            Jank.getInstance().beginLaunchApp(packageName, className);
        }
    }

    public void setLaunchStatus(boolean coolBoot) {
        if (isPerfBigdataEnable) {
            Jank.getInstance().setLaunchStatus(coolBoot);
        }
    }

    public void addBootEvent(String bootevent) throws IOException {
        if (isPerfBigdataEnable) {
            BootTrace.getInstance().addBootEvent(bootevent);
        }
    }

    public void addBootEvent(String bootevent, boolean delexist) throws IOException {
        if (isPerfBigdataEnable) {
            BootTrace.getInstance().addBootEvent(bootevent, delexist);
        }
    }

    public void beginBootTrace() {
        if (isPerfBigdataEnable) {
            BootTrace.getInstance().beginBootTrace(new Object[0]);
        }
    }
}
