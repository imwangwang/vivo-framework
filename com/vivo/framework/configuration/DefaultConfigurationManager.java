package com.vivo.framework.configuration;

import com.vivo.common.utils.VLog;
import vivo.app.configuration.ConfigurationObserver;
import vivo.app.configuration.ContentValuesList;
import vivo.app.configuration.StringList;
import vivo.app.configuration.Switch;

/* loaded from: classes.dex */
public class DefaultConfigurationManager {
    private static final String DEFAULT_POLICY_CONTENTVALUESLIST = "/data/bbkcore/system_customlist_1.0.xml";
    private static final String DEFAULT_POLICY_STRINGLIST = "/data/bbkcore/system_list_1.0.xml";
    private static final String DEFAULT_POLICY_SWITCH = "/data/bbkcore/system_switch_1.0.xml";
    private static final String TAG = "DefaultConfigurationManager";
    private static ConfigurationManager manager = null;
    private static DefaultConfigurationManager sInstance = null;

    private DefaultConfigurationManager() {
        manager = ConfigurationManager.getInstance();
    }

    public static synchronized DefaultConfigurationManager getInstance() {
        if (sInstance == null) {
            sInstance = new DefaultConfigurationManager();
        }
        return sInstance;
    }

    public Switch getSwitch(String switchName) {
        try {
            return manager.getSwitch(DEFAULT_POLICY_SWITCH, switchName);
        } catch (Exception e) {
            VLog.e(TAG, "Exception in getSwitch", e);
            return null;
        }
    }

    public StringList getStringList(String name) {
        try {
            return manager.getStringList(DEFAULT_POLICY_STRINGLIST, name);
        } catch (Exception e) {
            VLog.e(TAG, "Exception in getStringList", e);
            return null;
        }
    }

    public ContentValuesList getContentValuesList(String name) {
        try {
            return manager.getContentValuesList(DEFAULT_POLICY_CONTENTVALUESLIST, name);
        } catch (Exception e) {
            VLog.e(TAG, "Exception in getContentValuesList", e);
            return null;
        }
    }

    public boolean registerObserver(Object config, ConfigurationObserver observer) {
        if (config == null || observer == null) {
            VLog.e(TAG, "invalid args");
            return false;
        }
        try {
            return manager.registerObserver(config, observer);
        } catch (Exception e) {
            VLog.e(TAG, "Exception in registerObserver", e);
            return false;
        }
    }

    public void unregisterObserver(Object config, ConfigurationObserver observer) {
        if (config == null || observer == null) {
            VLog.e(TAG, "invalid args");
            return;
        }
        try {
            manager.unregisterObserver(config, observer);
        } catch (Exception e) {
            VLog.e(TAG, "Exception in unregisterObserver", e);
        }
    }
}
