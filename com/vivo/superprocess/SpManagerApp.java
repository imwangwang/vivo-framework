package com.vivo.superprocess;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.os.SystemProperties;

/* loaded from: classes.dex */
public class SpManagerApp implements IVivoSpManagerApp {
    private static final boolean SUPER_PROCESS_ENABLED = SystemProperties.getBoolean("sys.sps.enable", false);
    private volatile boolean mCurrentIsSuperProcess;
    private volatile String mCurrentProcessName;

    public void initialize(Context appContext, String processName, ApplicationInfo appInfo, Bundle coreSettings) {
        this.mCurrentProcessName = processName;
        this.mCurrentIsSuperProcess = "com.vivo.sps".equals(processName);
    }

    public boolean needEnhanceSuperProcessFeature() {
        return isCurrentSuperProcess() && isSuperProcessEnabled();
    }

    public boolean isCurrentSuperProcess() {
        return this.mCurrentIsSuperProcess;
    }

    public boolean isSuperProcessEnabled() {
        return SUPER_PROCESS_ENABLED;
    }

    public static SpManagerApp getInstance() {
        return Instance.INSTANCE;
    }

    private static class Instance {
        private static final SpManagerApp INSTANCE = new SpManagerApp();

        private Instance() {
        }
    }

    private SpManagerApp() {
    }
}
