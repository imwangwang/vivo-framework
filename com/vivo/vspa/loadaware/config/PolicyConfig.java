package com.vivo.vspa.loadaware.config;

import android.os.Bundle;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.vivo.vspa.loadaware.LoadWareManager;
import java.io.File;
import java.util.Set;

/* loaded from: classes.dex */
public class PolicyConfig {
    public static final int BINDER_CODE_SET_CONFIGS = 20240605;
    private static final String BUNDLE_KEY_CONSECUTIVE_FRAME_POLICY_ENABLED = "ConsecutiveFramePolicyEnabled";
    private static final String BUNDLE_KEY_MULTI_WINDOW_VIDEO_POLICY_ENABLED = "multiWindowVideoPolicyEnabled";
    private static final String BUNDLE_KEY_SETTINGS_DEBUG = "debug";
    private static final String BUNDLE_KEY_SETTINGS_POLICY_SWITCH_ACTIVITY_NAME = "policySwitchActivity";
    private static final String BUNDLE_KEY_SETTINGS_POLICY_SWITCH_DEFAULT = "policySwitch";
    public static final int POLICY_INDEX_ALL = 1;
    public static final int POLICY_INDEX_BUFFER_OPT = 4;
    public static final int POLICY_INDEX_LOAD_AWARE = 32;
    public static final int POLICY_INDEX_PRE_ANIMATION = 2;
    public static final int POLICY_INDEX_RENDER_OPT = 16;
    public static final int POLICY_INDEX_TOUCH_OPT = 8;
    public static final ArrayMap<String, Integer> sActivityPolicy = new ArrayMap<>();
    public static final ArrayMap<String, Integer> sActivityDeadline = new ArrayMap<>();
    public static final boolean SUPPORT_LOAD_WARE = new File("/proc/fas/monitor").exists();
    public static boolean DEBUG = SystemProperties.getBoolean("persist.vivo.qos.slide_debug_app", false);
    public static int DEFAULT_POLICY_SWITCH = SystemProperties.getInt("persist.vivo.qos.slide_policy", 29);

    public static boolean getPolicySwitch(int policyValue, int policyIndex) {
        return policyValue >= 0 && policyIndex >= 0 && (policyValue & policyIndex) != 0;
    }

    public static boolean getPolicySwitchByActivity(String activityName, int policyIndex) {
        Integer policySwitch;
        if (!TextUtils.isEmpty(activityName) && (policySwitch = sActivityPolicy.get(activityName)) != null) {
            return getPolicySwitch(policySwitch.intValue(), policyIndex);
        }
        return getPolicySwitch(DEFAULT_POLICY_SWITCH, policyIndex);
    }

    public static void setConfigs(Bundle settings) {
        Bundle map;
        int policySwitch;
        int policySwitch2;
        if (settings != null) {
            try {
                if (settings.containsKey(BUNDLE_KEY_SETTINGS_POLICY_SWITCH_DEFAULT) && (policySwitch2 = settings.getInt(BUNDLE_KEY_SETTINGS_POLICY_SWITCH_DEFAULT, -1)) >= 0) {
                    DEFAULT_POLICY_SWITCH = policySwitch2;
                }
                if (settings.containsKey(BUNDLE_KEY_SETTINGS_POLICY_SWITCH_ACTIVITY_NAME) && (map = settings.getBundle(BUNDLE_KEY_SETTINGS_POLICY_SWITCH_ACTIVITY_NAME)) != null) {
                    Set<String> keys = map.keySet();
                    for (String activityName : keys) {
                        if (!TextUtils.isEmpty(activityName) && (policySwitch = map.getInt(activityName)) >= 0) {
                            sActivityPolicy.put(activityName, Integer.valueOf(policySwitch));
                        }
                    }
                }
                if (settings.containsKey(BUNDLE_KEY_SETTINGS_DEBUG)) {
                    DEBUG = settings.getBoolean(BUNDLE_KEY_SETTINGS_DEBUG, false);
                }
                if (settings.containsKey(BUNDLE_KEY_MULTI_WINDOW_VIDEO_POLICY_ENABLED)) {
                    boolean enabled = settings.getBoolean(BUNDLE_KEY_MULTI_WINDOW_VIDEO_POLICY_ENABLED, false);
                    LoadWareManager.getInstance().startLoadWare(enabled, LoadWareManager.START_REASON_MULTI_WINDOW_VIDEO);
                }
                boolean enabled2 = settings.containsKey(BUNDLE_KEY_CONSECUTIVE_FRAME_POLICY_ENABLED);
                if (enabled2) {
                    boolean enabled3 = settings.getBoolean(BUNDLE_KEY_CONSECUTIVE_FRAME_POLICY_ENABLED, false);
                    LoadWareManager.getInstance().startLoadWare(enabled3, LoadWareManager.START_REASON_CONSECUTIVE_FRAME);
                }
            } catch (Exception e) {
            }
        }
    }
}
