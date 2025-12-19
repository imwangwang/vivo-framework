package com.vivo.framework.sarpower;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import vivo.app.sarpower.AbsVivoSarPowerStateManager;
import vivo.app.sarpower.IVivoSarPowerState;

/* loaded from: classes.dex */
public class VivoSarPowerStateManager extends AbsVivoSarPowerStateManager {
    private static final String TAG = "VivoSarPowerStateManager";
    private static IVivoSarPowerState sService = null;
    private static VivoSarPowerStateManager sInstance = null;

    private VivoSarPowerStateManager() {
        sService = getService();
    }

    public static VivoSarPowerStateManager getInstance() {
        if (sInstance == null) {
            sInstance = new VivoSarPowerStateManager();
        }
        return sInstance;
    }

    private static IVivoSarPowerState getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_sar_power_state_service");
        if (b == null) {
            VLog.e(TAG, "getService vivo_sar_power_state_service return null");
            return null;
        }
        sService = IVivoSarPowerState.Stub.asInterface(b);
        return sService;
    }

    public int sarPowerSwitchEnable(int enable) {
        IVivoSarPowerState service = getService();
        if (service == null) {
            VLog.e(TAG, "sarPowerSwitchEnable service = null");
            return -1;
        }
        try {
            int ret = service.sarPowerSwitchEnable(enable);
            return ret;
        } catch (RemoteException e) {
            VLog.e(TAG, "sarPowerSwitchEnable failed", e);
            return -1;
        }
    }
}
