package com.vivo.vdragdrop.ext;

import android.content.Context;
import com.vivo.vdragdrop.util.Logger;
import com.vivo.vdragdrop.util.ScreenUtils;

/* loaded from: classes.dex */
public class GlobalDragDropExt {
    public static final String FLAG_ATOMIC_WINDOW = "vivo_multi_task_mode";
    public static final String FLAG_COPILOT_WINDOW = "copilot_visibility_normal_setting";
    public static final String FLAG_FREE_FROM_WINDOW = "smartmultiwindow_freeform";
    public static final String FLAG_ISLAND_MODE = "vivo_trans_island_mode";
    public static final String FLAG_MULTI_WINDOW = "in_multi_window";
    public static final String FLAG_SYSTEM_NAVIGATION_ON = "system_navigation_wake_up_switch";
    private static final String TAG = "GlobalDragDropExt";

    private GlobalDragDropExt() {
        Logger.w(TAG, "GlobalDragDropExt construct in");
    }

    public static GlobalDragDropExt getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {
        private static final GlobalDragDropExt INSTANCE = new GlobalDragDropExt();

        private Holder() {
        }
    }

    public boolean isDragDropSupport(Context application) {
        if (application == null) {
            Logger.w(TAG, "[isDragDropSupport] application is null");
            return false;
        }
        return ScreenUtils.INSTANCE.isSupportBulk(application);
    }

    public void registerSettingObserver(Context application, OnSettingChangeObserver settingChangeObserver) {
        if (application == null) {
            Logger.w(TAG, "[registerSettingObserver] application is null");
        } else {
            ScreenUtils.INSTANCE.registerSettingObserverBulk(application, settingChangeObserver);
        }
    }

    public void unregisterSettingObserver(Context application) {
        if (application == null) {
            Logger.w(TAG, "[unregisterSettingObserver] start application is null");
        } else {
            ScreenUtils.INSTANCE.unregisterSettingObserverBulk(application);
        }
    }
}
