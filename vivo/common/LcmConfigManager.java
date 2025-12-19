package vivo.common;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import vivo.common.ILcmConfigManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class LcmConfigManager extends AbsLcmConfigManager {
    private static final String TAG = "LcmConfigManager";
    private static ILcmConfigManager mService = null;

    private void getLcmConfigManagerService() {
        IBinder mBinder = ServiceManager.getService("vivo_lcm_config_service");
        if (mBinder == null) {
            VSlog.e(TAG, "fail to get vivo_lcm_config_service");
        } else {
            mService = ILcmConfigManager.Stub.asInterface(mBinder);
            VSlog.d(TAG, "get vivo_lcm_config_service ok");
        }
    }

    public LcmConfigManager() {
        if (mService == null) {
            getLcmConfigManagerService();
        }
    }

    public boolean isFeatureSupport() {
        if (mService == null) {
            VSlog.e(TAG, "service is null");
            return false;
        }
        try {
            return mService.isFeatureSupport();
        } catch (RemoteException e) {
            VSlog.e(TAG, "isFeatureSupport:" + e);
            return false;
        }
    }

    public String getFeatureVersion() {
        if (mService == null) {
            VSlog.e(TAG, "service is null");
            return null;
        }
        try {
            return mService.getFeatureVersion();
        } catch (RemoteException e) {
            VSlog.e(TAG, "getFeatureVersion:" + e);
            return null;
        }
    }

    public boolean hasFeature(String feature) {
        if (mService == null) {
            VSlog.e(TAG, "service is null");
            return false;
        }
        try {
            return mService.hasFeature(feature);
        } catch (RemoteException e) {
            VSlog.e(TAG, "hasFeature:" + e);
            return false;
        }
    }

    public String getFeatureAttribute(String feature, String attr, String defaultValue) {
        if (mService == null) {
            VSlog.e(TAG, "service is null");
            return null;
        }
        try {
            return mService.getFeatureAttribute(feature, attr, defaultValue);
        } catch (RemoteException e) {
            VSlog.e(TAG, "getFeatureAttribute:" + e);
            return null;
        }
    }

    public boolean isPropSupport() {
        if (mService == null) {
            VSlog.e(TAG, "service is null");
            return false;
        }
        try {
            return mService.isPropSupport();
        } catch (RemoteException e) {
            VSlog.e(TAG, "isPropSupport:" + e);
            return false;
        }
    }

    public String getPropVersion() {
        if (mService == null) {
            VSlog.e(TAG, "service is null");
            return null;
        }
        try {
            return mService.getPropVersion();
        } catch (RemoteException e) {
            VSlog.e(TAG, "getPropVersion:" + e);
            return null;
        }
    }

    public String getProp(String prop, String defaultValue) {
        if (mService == null) {
            VSlog.e(TAG, "service is null");
            return null;
        }
        try {
            return mService.getProp(prop, defaultValue);
        } catch (RemoteException e) {
            VSlog.e(TAG, "getProp:" + e);
            return null;
        }
    }

    public boolean setProp(String prop, String value) {
        if (mService == null) {
            VSlog.e(TAG, "service is null");
            return false;
        }
        try {
            return mService.setProp(prop, value);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setProp:" + e);
            return false;
        }
    }
}
