package com.vivo.common.doubleinstance;

import com.vivo.common.utils.VLog;
import java.util.ArrayList;

/* loaded from: classes.dex */
public final class DoubleInstanceConfig {
    private static final String ACTIVITY_WITHOUT_CHOOSER = "ActivityWithoutChooser";
    private static final String ACTIVITY_WITH_CHOOSER = "ActivityWithChooser";
    private static final String BLACK_APP_PACKAGE_NAME = "BlackAppPackageName";
    private static final String BROADCAST_TO_DOUBLE_USER = "BroadcastToDoubleUser";
    private static final String BROADCAST_TO_OWNER_USER = "BroadcastToOwnerUser";
    private static final String INSTANCE_SWITCHER = "InstanceSwitcher";
    private static final String PACKAGE_WITHOUT_CHOOSER = "PackageWithoutChooser";
    private static final String QUERY_MATCHED_INTENT_ACTION = "QueryMatchedIntentAction";
    private static final String QUERY_MATCHED_INTENT_SCHEME = "QueryMatchedIntentScheme";
    private static final String SETTINGS_USE_OWNER_USER = "SettingsUseOwnerUser";
    private static final String SHARE_ACTION_WITHOUT_CHOOSER = "ActionWithoutChooser";
    private static final String SUPPOERTED_APP_PACKAGE_NAME = "SupportedAppPackageName";
    private static final String SYSTEM_APP_IN_DOUBLE_USER = "SystemAppInDoubleUser";
    private static final String TAG = "DoubleInstanceConfig";
    public static final int TYPE_ACTION_WITHOUT_CHOOSER = 13;
    public static final int TYPE_ACTIVITY_WITHOUT_CHOOSER = 2;
    public static final int TYPE_ACTIVITY_WITH_CHOOSER = 4;
    public static final int TYPE_BROADCAST_TO_DOUBLE_USER = 9;
    public static final int TYPE_BROADCAST_TO_OWNER_USER = 8;
    public static final int TYPE_INSTANCE_SWITCHER = 5;
    public static final int TYPE_PACKAGE_WITHOUT_CHOOSER = 3;
    public static final int TYPE_QUERY_MATCHED_INTENT_ACTION = 11;
    public static final int TYPE_QUERY_MATCHED_INTENT_SCHEME = 12;
    public static final int TYPE_SETTINGS_USE_OWNER_USER = 10;
    public static final int TYPE_SUPPOERTED_APP_PACKAGE_NAME = 1;
    public static final int TYPE_SYSTEM_APP_IN_DOUBLE_USER = 7;
    private static DoubleInstanceConfig sDoubleInstanceConfig;
    private ConfigChange mConfigChange;
    private boolean mDoubleInstanceEnabled = false;
    private ArrayList<String> mSupportedAppPackageName = new ArrayList<>();
    private ArrayList<String> mBlackAppPackageName = new ArrayList<>();
    private ArrayList<String> mActivityWithoutChooser = new ArrayList<>();
    private ArrayList<String> mPackageWithoutChooser = new ArrayList<>();
    private ArrayList<String> mActivityWithChooser = new ArrayList<>();
    private ArrayList<String> mInstanceSwitcher = new ArrayList<>();
    private ArrayList<String> mSystemAppInDoubleUser = new ArrayList<>();
    private ArrayList<String> mBroadcastToOwnerUser = new ArrayList<>();
    private ArrayList<String> mBroadcastToDoubleUser = new ArrayList<>();
    private ArrayList<String> mSettingsUseOwnerUser = new ArrayList<>();
    private ArrayList<String> mMatchedIntentActions = new ArrayList<>();
    private ArrayList<String> mMatchedIntentSchemes = new ArrayList<>();
    private ArrayList<String> mActionWihoutChooser = new ArrayList<>();

    public interface ConfigChange {
        void updateData();
    }

    public void registerConfigChangeListener(ConfigChange configChange) {
        VLog.d(TAG, "registerConfigChangeListener");
        this.mConfigChange = configChange;
    }

    public static DoubleInstanceConfig getInstance() {
        if (sDoubleInstanceConfig == null) {
            synchronized (DoubleInstanceConfig.class) {
                if (sDoubleInstanceConfig == null) {
                    sDoubleInstanceConfig = new DoubleInstanceConfig();
                }
            }
        }
        return sDoubleInstanceConfig;
    }

    private DoubleInstanceConfig() {
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:50:0x00d1  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void setDoubleInstanceConfig(boolean r6, java.util.Map<java.lang.String, java.util.ArrayList<java.lang.String>> r7) {
        /*
            Method dump skipped, instructions count: 550
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.doubleinstance.DoubleInstanceConfig.setDoubleInstanceConfig(boolean, java.util.Map):void");
    }

    public ArrayList<String> getDoubleInstanceConfig(int type) {
        switch (type) {
            case 1:
                return this.mSupportedAppPackageName;
            case 2:
                return this.mActivityWithoutChooser;
            case 3:
                return this.mPackageWithoutChooser;
            case 4:
                return this.mActivityWithChooser;
            case 5:
                return this.mInstanceSwitcher;
            case 6:
            default:
                return null;
            case 7:
                return this.mSystemAppInDoubleUser;
            case 8:
                return this.mBroadcastToOwnerUser;
            case 9:
                return this.mBroadcastToDoubleUser;
            case 10:
                return this.mSettingsUseOwnerUser;
            case 11:
                return this.mMatchedIntentActions;
            case 12:
                return this.mMatchedIntentSchemes;
            case 13:
                return this.mActionWihoutChooser;
        }
    }

    public ArrayList<String> getSupportedAppPackageName() {
        return this.mSupportedAppPackageName;
    }

    public ArrayList<String> getBlackAppPackageName() {
        return this.mBlackAppPackageName;
    }

    public ArrayList<String> getActivityWithoutChooser() {
        return this.mActivityWithoutChooser;
    }

    public ArrayList<String> getPackageWithoutChooser() {
        return this.mPackageWithoutChooser;
    }

    public ArrayList<String> getActivityWithChooser() {
        return this.mActivityWithChooser;
    }

    public ArrayList<String> getInstanceSwitcher() {
        return this.mInstanceSwitcher;
    }

    public ArrayList<String> getSystemAppInDoubleUser() {
        return this.mSystemAppInDoubleUser;
    }

    public ArrayList<String> getBroadcastToOwnerUser() {
        return this.mBroadcastToOwnerUser;
    }

    public ArrayList<String> getBroadcastToDoubleUser() {
        return this.mBroadcastToDoubleUser;
    }
}
