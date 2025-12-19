package com.vivo.framework.configuration;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import vivo.app.configuration.AbsConfigurationManager;
import vivo.app.configuration.BaseConfig;
import vivo.app.configuration.ConfigurationObserver;
import vivo.app.configuration.ConfigurationReportObserver;
import vivo.app.configuration.ContentValuesList;
import vivo.app.configuration.IConfigurationManager;
import vivo.app.configuration.RawFileContent;
import vivo.app.configuration.StringList;
import vivo.app.configuration.Switch;

/* loaded from: classes.dex */
public class ConfigurationManager extends AbsConfigurationManager {
    private static final int MASK_CONTENTVALUESLIST = 3;
    private static final int MASK_RAWFILECONTENT = 0;
    private static final int MASK_STRINGLIST = 2;
    private static final int MASK_SWITCH = 1;
    private static final String TAG = "ConfigurationManager";
    private static IConfigurationManager sService = null;
    private static ConfigurationManager sInstance = null;

    private ConfigurationManager() {
        sService = getService();
    }

    public static ConfigurationManager getInstance() {
        if (sInstance == null) {
            sInstance = new ConfigurationManager();
        }
        return sInstance;
    }

    private static IConfigurationManager getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("configuration_service");
        if (b == null) {
            return null;
        }
        sService = IConfigurationManager.Stub.asInterface(b);
        return sService;
    }

    public RawFileContent getRawFileContent(String fileName) {
        IConfigurationManager service = getService();
        if (service == null) {
            return null;
        }
        try {
            RawFileContent rawfilecontent = service.getRawFileContent(fileName);
            return rawfilecontent;
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in getRawFileContent", e);
            return null;
        }
    }

    public Switch getSwitch(String fileName, String switchName) {
        IConfigurationManager service = getService();
        if (service == null) {
            return null;
        }
        try {
            return service.getSwitchState(switchName, fileName);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in getSwitchState", e);
            return null;
        }
    }

    public StringList getStringList(String fileName, String name) {
        IConfigurationManager service = getService();
        if (service == null) {
            return null;
        }
        try {
            return service.getStandardList(name, fileName);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in getStringList", e);
            return null;
        }
    }

    public ContentValuesList getContentValuesList(String fileName, String name) {
        IConfigurationManager service = getService();
        if (service == null) {
            return null;
        }
        try {
            return service.getContentValuesList(name, fileName);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in getContentValuesList", e);
            return null;
        }
    }

    private int getObjectType(BaseConfig config) {
        if (Switch.class.isInstance(config)) {
            return 1;
        }
        if (StringList.class.isInstance(config)) {
            return 2;
        }
        if (RawFileContent.class.isInstance(config)) {
            return 0;
        }
        return 3;
    }

    public boolean registerObserver(Object config, ConfigurationObserver observer) {
        if (config == null || observer == null || !BaseConfig.class.isInstance(config)) {
            VLog.d(TAG, "registerObserver invalid args");
            return false;
        }
        int type = getObjectType((BaseConfig) config);
        BaseConfig baseConfig = new BaseConfig((BaseConfig) config);
        IConfigurationManager service = getService();
        if (baseConfig.isInvalid() || service == null) {
            return false;
        }
        try {
            return service.registerCallback(baseConfig, type, observer);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in registerCallback", e);
            return false;
        }
    }

    public boolean registerReportObserver(ConfigurationReportObserver observer) {
        if (observer == null) {
            VLog.d(TAG, "registerReportObserver invalid args");
            return false;
        }
        IConfigurationManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            return service.registerReportCallback(observer);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in registerReportCallback", e);
            return false;
        }
    }

    public void unregisterObserver(Object config, ConfigurationObserver observer) {
        if (config == null || observer == null || !BaseConfig.class.isInstance(config)) {
            VLog.d(TAG, "unregisterObserver invalid args");
            return;
        }
        int type = getObjectType((BaseConfig) config);
        BaseConfig baseConfig = new BaseConfig((BaseConfig) config);
        IConfigurationManager service = getService();
        if (baseConfig.isInvalid() || service == null) {
            return;
        }
        try {
            service.unregisterCallback(baseConfig, type, observer);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in unregisterCallback", e);
        }
    }
}
