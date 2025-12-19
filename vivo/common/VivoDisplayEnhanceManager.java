package vivo.common;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import java.util.ArrayList;
import java.util.List;
import vivo.common.IVivoDisplayEnhanceManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoDisplayEnhanceManager extends AbsVivoDisplayEnhanceManager {
    private static final String TAG = "VivoDisplayEnhanceManager";
    private static IVivoDisplayEnhanceManager mService = null;

    public VivoDisplayEnhanceManager() {
        if (mService == null) {
            IBinder mBinder = ServiceManager.getService("vivo_display_enhance");
            if (mBinder == null) {
                VSlog.e(TAG, "fail to get vivo_display_enhance");
            } else {
                mService = IVivoDisplayEnhanceManager.Stub.asInterface(mBinder);
                VSlog.d(TAG, "get vivo_display_enhance ok");
            }
        }
    }

    public void setDisplayEnhanceState(int type, int state) {
        if (mService == null) {
            return;
        }
        try {
            mService.setDisplayEnhanceState(type, state);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setDisplayEnhanceState:" + e);
        }
    }

    public int getDisplayEnhanceState(int type) {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.getDisplayEnhanceState(type);
        } catch (RemoteException e) {
            VSlog.e(TAG, "getDisplayEnhanceState:" + e);
            return -1;
        }
    }

    public List<String> getSupportAppList(int type) {
        if (mService == null) {
            return new ArrayList();
        }
        try {
            return mService.getSupportAppList(type);
        } catch (RemoteException e) {
            VSlog.e(TAG, "getSupportAppList:" + e);
            return new ArrayList();
        }
    }

    public int getPackageSettingState(int type, String name) {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.getPackageSettingState(type, name);
        } catch (RemoteException e) {
            VSlog.e(TAG, "getPackageSettingState:" + e);
            return -1;
        }
    }

    public void setPackageSettingState(int type, String name, int state) {
        if (mService == null) {
            return;
        }
        try {
            mService.setPackageSettingState(type, name, state);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setPackageSettingState:" + e);
        }
    }

    public int setDisplayEnhanceConfigure(int type, int[] values, int count) {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.setDisplayEnhanceConfigure(type, values, count);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setDisplayEnhanceConfigure:" + e);
            return -1;
        }
    }

    public int getDisplayEnhanceConfigure(int type, int[] values, int count) {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.getDisplayEnhanceConfigure(type, values, count);
        } catch (RemoteException e) {
            VSlog.e(TAG, "getDisplayEnhanceConfigure:" + e);
            return -1;
        }
    }

    public void sendCommandToIC(Bundle bundle) {
        if (mService == null) {
            return;
        }
        try {
            mService.sendCommandToIC(bundle);
        } catch (RemoteException e) {
            VSlog.e(TAG, "sendCommandToIC:" + e);
        }
    }

    public void registerIcStateCallback(IVivoDisplayEnhanceCallback callback) {
        if (mService == null) {
            return;
        }
        try {
            mService.registerIcStateCallback(callback);
        } catch (RemoteException e) {
            VSlog.e(TAG, "registerIcStateCallback:" + e);
        }
    }

    public void unregisterIcStateCallback(IVivoDisplayEnhanceCallback callback) {
        if (mService == null) {
            return;
        }
        try {
            mService.unregisterIcStateCallback(callback);
        } catch (RemoteException e) {
            VSlog.e(TAG, "unregisterIcStateCallback:" + e);
        }
    }

    public int getCurrentIcState() {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.getCurrentIcState();
        } catch (RemoteException e) {
            VSlog.e(TAG, "sendCommandToIC:" + e);
            return -1;
        }
    }

    public int setMTKMFRCConfigure(int type, int[] values, int count) {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.setMTKMFRCConfigure(type, values, count);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setMTKMFRCConfigure:" + e);
            return -1;
        }
    }

    public int getMTKMFRCConfigure(int type, int[] values, int count) {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.getMTKMFRCConfigure(type, values, count);
        } catch (RemoteException e) {
            VSlog.e(TAG, "getMTKMFRCConfigure:" + e);
            return -1;
        }
    }

    public int setDisplayEnhanceConfigureVGpu(int type, int[] values, int count) {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.setDisplayEnhanceConfigureVGpu(type, values, count);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setDisplayEnhanceConfigureVGpu:" + e);
            return -1;
        }
    }

    public int getDisplayEnhanceMemcFps() {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.getDisplayEnhanceMemcFps();
        } catch (RemoteException e) {
            VSlog.e(TAG, "getDisplayEnhanceMemcFps:" + e);
            return -1;
        }
    }

    public int getDisplayEnhanceStepAllow() {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.getDisplayEnhanceStepAllow();
        } catch (RemoteException e) {
            VSlog.e(TAG, "getDisplayEnhanceStepAllow:" + e);
            return -1;
        }
    }
}
