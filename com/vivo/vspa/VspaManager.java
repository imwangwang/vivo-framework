package com.vivo.vspa;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.Pair;
import android.view.VivoVulkanGlManagerSetting;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.vspa.loadaware.LoadWareManager;
import com.vivo.vspa.loadaware.SlideIdentify;
import com.vivo.vspa.promotion.FrameRatePolicyManager;
import com.vivo.vspa.promotion.MotionTrackingManager;
import com.vivo.vspa.promotion.PromotionManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

/* loaded from: classes.dex */
public class VspaManager {
    public static final int BINDER_CODE_SET_CONFIGS = 20231211;
    public static final int FLAG_CONSECUTIVE_FRAME = 256;
    public static final int FLAG_DISABLE_OVERSCROLL_PRERENDER_OPT = 128;
    public static final int FLAG_DO_FRAME_FRONT = 1;
    public static final int FLAG_GAME_SERVER = 2;
    public static final int FLAG_GAME_SWAP_MODEL = 16;
    public static final int FLAG_HWUI_PRERENDER_OPT = 32;
    public static final int FLAG_PRERENDER_OPT = 8;
    public static final int FLAG_SCROLL_OPT = 4;
    public static final int FLAG_VIVO_FRAMERATE_ENABLE = 64;
    public static final String KEY_BROADCAST_ACTION_FILTER = "__key_broadcast_action_filter";
    public static final String KEY_GRAB_TICKETS = "__key_grab_tickets";
    public static final String KEY_HWUI_IGNORE_VIEW = "__key_hwui_ignore_view";
    public static final String KEY_MOTION_TRACKING_MODE = "__key_tracking_mode";
    public static final String KEY_SKIP_UI_FRAME_BY_ACTIVITY = "__key_skip_ui_frame_by_activity";
    public static final String KEY_TEXT_VIEW_FILTER = "__key_text_view_filter";
    public static final String KEY_TOUCH_SCROLL_VIEW = "__key_touch_scroll_view";
    public static final String KEY_VGT_MTR_ARGS = "__key_vgt_mtr_values";
    public static final String KEY_VIEW_HARDWARE_ACC_BY_ACTIVITY = "__key_view_hardware_acc_by_activity";
    public static final String KEY_VIEW_HARDWARE_ACC_BY_VIEW = "__key_view_hardware_acc_by_view";
    private static final String KEY_VIVO_FRAMERATE_ENABLE = "__key_vivo_framerate_enable";
    public static final String KEY_VSPA_BUNDLES = "__key_vspa_bundles";
    public static final String KEY_VSPA_FLAGS = "__key_vspa_flags";
    public static final String KEY_VSPA_LISTS = "__key_vspa_lists";
    public static final String KEY_VULKAN_MANAGER_SETTING_LIST = "_key_vulkan_manager_settings_list";
    public static final String KEY_WINDOW_HARDWARE_ACC = "__key_window_hardware_acc";
    public static final String TAG = "VSPA";
    private int mFlags = 0;
    private Handler mMainHandler = null;
    private static final boolean MTR_EANBLED = SystemProperties.getBoolean("persist.debug.vgt_mtr_enabled", true);
    private static final String MTR_PROC = SystemProperties.get("persist.sys.vgt_mtr_proc");
    private static final HashMap<String, String> VSPA_VUKAN_GL_APP_LIST = new HashMap<>();
    private static final HashMap<String, ArrayList<String>> VSPA_LISTS = new HashMap<>();
    private static final HashMap<String, ArrayList<Pair<ArrayList<String>, String>>> VSPA_BUNDLES = new HashMap<>();

    public static final native int binderAddRestrictedNode(IBinder iBinder, String str);

    public static final native int binderSetParam(int i, int i2, int i3);

    public static final native int binderSetProcGroup(IBinder iBinder, int i);

    public static final native int setMonitor(int i, int i2, int i3, int i4, long j, long j2, long j3, int i5);

    public static final native void vgtInitMTR(String str, boolean z, String str2);

    public static final native void vgtUpdateMTR(int i);

    private static class Instance {
        private static final VspaManager INSTANCE = new VspaManager();

        private Instance() {
        }
    }

    public static VspaManager getInstance() {
        return Instance.INSTANCE;
    }

    public boolean isNeedScrollOpt() {
        return (this.mFlags & 4) != 0;
    }

    public void initialize(Context appContext, String processName, ApplicationInfo appInfo, Bundle coreSettings) {
        this.mMainHandler = new Handler(Looper.getMainLooper());
        ComposerService.initialize();
        parseLists(coreSettings);
        parseBundles(coreSettings);
        GameSdkServer.getInstance().initialize(appContext, appInfo);
        AppDoFrameFront.getInstance().initialize(appInfo);
        initMTR(processName, appInfo);
        doSwapModel();
        PromotionManager.getInstance().initialize(appContext, processName, appInfo, coreSettings);
        VivoVulkanGlManagerSetting.getInstance().initialize(appContext, processName, appInfo, VSPA_VUKAN_GL_APP_LIST);
        SlideIdentify.getInstance().initialize(processName, appInfo);
        LoadWareManager.getInstance().initialize(appContext, processName, appInfo, coreSettings);
        QoSClient.getInstance().initialize();
        AppDataCollect.getInstance().initialize(processName, appInfo);
    }

    public void setConfigs(final Bundle settings) {
        if (this.mMainHandler != null) {
            this.mMainHandler.post(new Runnable() { // from class: com.vivo.vspa.VspaManager.1
                @Override // java.lang.Runnable
                public void run() {
                    VspaManager.this.parseBundles(settings);
                    VspaManager.this.dispatchAppConfig();
                }
            });
        }
    }

    public void resumeActivity(Activity activity) {
        AppDoFrameFront.getInstance().resumeActivity(activity);
        PromotionManager.getInstance().resumeActivity(activity);
    }

    public void initThreadedRenderer(String title) {
        AppDoFrameFront.getInstance().initThreadedRenderer(title);
    }

    public boolean doFrameAtFront(Handler handler, Message msg) {
        return AppDoFrameFront.getInstance().doFrameAtFront(handler, msg);
    }

    private void parseLists(Bundle coreSettings) {
        if (coreSettings != null) {
            this.mFlags = coreSettings.getInt(KEY_VSPA_FLAGS, 0);
            coreSettings.remove(KEY_VSPA_FLAGS);
            Bundle data = coreSettings.getBundle(KEY_VSPA_LISTS);
            if (data != null) {
                Set<String> keySet = data.keySet();
                for (String key : keySet) {
                    ArrayList<String> list = data.getStringArrayList(key);
                    if (list != null) {
                        VSPA_LISTS.put(key, list);
                    }
                }
            }
            coreSettings.remove(KEY_VSPA_LISTS);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void parseBundles(Bundle coreSettings) {
        if (coreSettings != null) {
            Bundle data = coreSettings.getBundle(KEY_VSPA_BUNDLES);
            if (data != null) {
                for (String key : data.keySet()) {
                    Bundle appConfig = data.getBundle(key);
                    if (appConfig != null) {
                        if (KEY_VULKAN_MANAGER_SETTING_LIST.equals(key)) {
                            initVulkanGLAppList(appConfig);
                        } else {
                            ArrayList<Pair<ArrayList<String>, String>> list = new ArrayList<>();
                            for (String value : appConfig.keySet()) {
                                ArrayList<String> actList = appConfig.getStringArrayList(value);
                                if (actList != null) {
                                    list.add(new Pair<>(actList, value));
                                }
                            }
                            if (!list.isEmpty()) {
                                VSPA_BUNDLES.put(key, list);
                            }
                        }
                    }
                }
            }
            coreSettings.remove(KEY_VSPA_BUNDLES);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dispatchAppConfig() {
        MotionTrackingManager.dispatchAppConfig();
    }

    public String getConfigByActivityName(String key, String actName) {
        ArrayList<Pair<ArrayList<String>, String>> list;
        if (key == null || actName == null || (list = VSPA_BUNDLES.get(key)) == null || list.isEmpty()) {
            return null;
        }
        String targetValue = null;
        Iterator<Pair<ArrayList<String>, String>> it = list.iterator();
        while (it.hasNext()) {
            Pair<ArrayList<String>, String> config = it.next();
            ArrayList<String> actList = (ArrayList) config.first;
            String value = (String) config.second;
            if (actList != null && !actList.isEmpty()) {
                if (actList.size() == 1 && actList.get(0).equals("*")) {
                    targetValue = value;
                }
                if (actList.contains(actName)) {
                    return value;
                }
            } else {
                return targetValue;
            }
        }
        return targetValue;
    }

    public boolean isPromotionEnabled() {
        return FrameRatePolicyManager.getInstance().isPromotionEnabled();
    }

    public boolean forceWindowHardwareAccelerated(String appName) {
        ArrayList<String> list;
        if (appName == null || (list = VSPA_LISTS.get(KEY_WINDOW_HARDWARE_ACC)) == null || list.isEmpty()) {
            return false;
        }
        int index = appName.lastIndexOf(46);
        if (index <= 0 || index >= appName.length() - 1 || !list.contains(appName.substring(index + 1))) {
            return list.contains("*");
        }
        return true;
    }

    public boolean forceViewHardwareAccelerated(String activityName, String viewName) {
        ArrayList<String> list;
        if (activityName != null) {
            ArrayList<String> list2 = VSPA_LISTS.get(KEY_VIEW_HARDWARE_ACC_BY_ACTIVITY);
            if (list2 == null || list2.isEmpty()) {
                return false;
            }
            return list2.contains(activityName) || list2.contains("*");
        }
        if (viewName == null || (list = VSPA_LISTS.get(KEY_VIEW_HARDWARE_ACC_BY_VIEW)) == null || list.isEmpty()) {
            return false;
        }
        return list.contains(viewName) || list.contains("*");
    }

    public boolean isConsecutiveFrame() {
        if ((this.mFlags & 256) != 0) {
            return true;
        }
        return false;
    }

    public boolean isPreRenderOpt() {
        return (this.mFlags & 8) != 0;
    }

    public boolean isHwuiPreRenderOpt() {
        return (this.mFlags & 32) != 0;
    }

    public boolean isOverScrollPreRenderDisable() {
        return (this.mFlags & 128) != 0;
    }

    public boolean isTextViewFilter(String text) {
        ArrayList<String> list;
        return (TextUtils.isEmpty(text) || (list = VSPA_LISTS.get(KEY_TEXT_VIEW_FILTER)) == null || list.isEmpty() || !list.contains(text)) ? false : true;
    }

    public void doSwapModel() {
        if ((this.mFlags & 16) != 0) {
            Build.swapBuildModelForGame();
        }
    }

    public void initMTR(String procName, ApplicationInfo appInfo) {
        int index;
        if (!MTR_EANBLED) {
            return;
        }
        boolean debuggable = (appInfo.flags & 2) != 0;
        ArrayList<String> list = VSPA_LISTS.get(KEY_VGT_MTR_ARGS);
        if (list != null && !list.isEmpty()) {
            vgtInitMTR(procName, debuggable, list.get(0));
            return;
        }
        if (MTR_PROC != null && (index = MTR_PROC.indexOf(VivoRemoteClipConstans.UNIX_SEPARATOR)) != -1 && index < MTR_PROC.length() - 1) {
            String name = MTR_PROC.substring(0, index);
            String args = MTR_PROC.substring(index + 1);
            if (name.equals(procName)) {
                vgtInitMTR(procName, debuggable, args);
            }
        }
    }

    public void setThreadRT(int timeout, int pid, int tid, boolean set) {
        QoSClient.getInstance().setThreadRT(timeout, pid, tid, set);
    }

    public boolean isNeedDoFrameFront() {
        return (this.mFlags & 1) != 0;
    }

    public boolean isNeedGameServer() {
        return (this.mFlags & 2) != 0;
    }

    public boolean isVivoFramerateEnable() {
        return (this.mFlags & 64) != 0;
    }

    public static void initVulkanGLAppList(Bundle bundle) {
        for (String packageName : bundle.keySet()) {
            if (packageName != null) {
                VSPA_VUKAN_GL_APP_LIST.put(packageName, bundle.getString(packageName));
            }
        }
    }
}
