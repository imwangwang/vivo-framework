package com.vivo.vspa;

import android.content.pm.ApplicationInfo;
import android.os.Bundle;

/* loaded from: classes.dex */
public class AppDataCollect {
    public static final String ACTIVITY_SWITCH_ANIM_BEGIN = "activity_switch_anim_begin";
    public static final String ACTIVITY_SWITCH_ANIM_END = "activity_switch_anim_end";
    public static final String BIND_APPLICATION_BEGIN = "bindApplication_begin";
    public static final String BIND_APPLICATION_END = "bindApplication_end";
    private static final String BUNDLE_KEY_PACKAGE_NAME = "packageName";
    public static final String DO_FRAME_DURATION = "first_doFrame_duration";
    public static final String DO_FRAME_END = "first_doFrame_end";
    public static final String TYPE = "type";
    public static final int TYPE_ACTIVITY_SWITCH = 2;
    public static final int TYPE_APP_START = 1;
    private long bindApplicationBeginTime;
    private long bindApplicationEndTime;
    private long firstDoFrameBeginTime;
    private ApplicationInfo mAppInfo;
    private String mProcessName;
    private boolean isInit = false;
    private boolean isOnActivityStart = false;
    private long activitySwitchBeginTime = -1;
    private long activitySwitchEndTime = -1;

    public static AppDataCollect getInstance() {
        return AppDataCollectInstance.INSTANCE;
    }

    private static class AppDataCollectInstance {
        private static final AppDataCollect INSTANCE = new AppDataCollect();

        private AppDataCollectInstance() {
        }
    }

    public void initialize(String processName, ApplicationInfo appInfo) {
        this.mProcessName = processName;
        this.mAppInfo = appInfo;
        this.isInit = true;
    }

    public void handleBindApplication(ApplicationInfo applicationInfo, boolean begin) {
        if (begin) {
            this.bindApplicationBeginTime = System.currentTimeMillis();
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putString("packageName", this.mProcessName);
        setBundleToSystemServer(3003, true, bundle, null, true);
        this.bindApplicationEndTime = System.currentTimeMillis();
    }

    public void onActivityStart() {
        this.isOnActivityStart = true;
    }

    public void doFrame(boolean begin) {
        if (this.isInit && this.mAppInfo != null && this.isOnActivityStart) {
            if (begin) {
                this.firstDoFrameBeginTime = System.currentTimeMillis();
                return;
            }
            long firstDoFrameEndTime = System.currentTimeMillis();
            Bundle bundle = new Bundle();
            bundle.putString("packageName", this.mProcessName);
            bundle.putLong(BIND_APPLICATION_BEGIN, this.bindApplicationBeginTime);
            bundle.putLong(BIND_APPLICATION_END, this.bindApplicationEndTime);
            bundle.putLong(DO_FRAME_DURATION, firstDoFrameEndTime - this.firstDoFrameBeginTime);
            bundle.putLong(DO_FRAME_END, System.currentTimeMillis());
            bundle.putInt("type", 1);
            setBundleToSystemServer(3003, false, bundle, null, true);
            resetData();
        }
    }

    public void activitySwitchAnim(boolean begin) {
        if (begin) {
            this.activitySwitchBeginTime = System.currentTimeMillis();
            return;
        }
        if (this.activitySwitchBeginTime > 0) {
            this.activitySwitchEndTime = System.currentTimeMillis();
            Bundle bundle = new Bundle();
            bundle.putString("packageName", this.mProcessName);
            bundle.putLong(ACTIVITY_SWITCH_ANIM_BEGIN, this.activitySwitchBeginTime);
            bundle.putLong(ACTIVITY_SWITCH_ANIM_END, this.activitySwitchEndTime);
            bundle.putInt("type", 2);
            setBundleToSystemServer(3003, false, bundle, null, true);
            this.activitySwitchBeginTime = -1L;
            this.activitySwitchEndTime = -1L;
        }
    }

    private void resetData() {
        this.isOnActivityStart = false;
        this.bindApplicationBeginTime = 0L;
        this.bindApplicationEndTime = 0L;
    }

    private void setBundleToSystemServer(int bridgeId, boolean begin, Bundle bundle, Bundle will, boolean oneway) {
        try {
            AppBridgeUtils.notifyToSystemService(bridgeId, begin, bundle, will, oneway);
        } catch (Error e) {
        }
    }
}
