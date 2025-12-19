package com.vivo.framework.capacitykey;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import vivo.app.capacitykey.AbsCapacityKeyManager;
import vivo.app.capacitykey.ICapacityKey;

/* loaded from: classes.dex */
public class CapacityKeyManager extends AbsCapacityKeyManager {
    private static final String TAG = "CapacityKeyManager";
    private static ICapacityKey sService = null;
    private static CapacityKeyManager sInstance = null;

    public static CapacityKeyManager getInstance() {
        if (sInstance == null) {
            sInstance = new CapacityKeyManager();
        }
        return sInstance;
    }

    private CapacityKeyManager() {
        IBinder b = ServiceManager.getService("capacitykey_service");
        if (b != null) {
            sService = ICapacityKey.Stub.asInterface(b);
        }
    }

    private static ICapacityKey getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("capacitykey_service");
        if (b == null) {
            return null;
        }
        sService = ICapacityKey.Stub.asInterface(b);
        return sService;
    }

    public void CapacityLcdBacklightStateSet(boolean isScreenOn) {
        ICapacityKey service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return;
        }
        try {
            service.CapacityLcdBacklightStateSet(isScreenOn);
        } catch (RemoteException e) {
            VLog.e(TAG, "CapacityLcdBacklightStateSet exception", e);
        }
    }

    public void transCapacityInfo(String CapacityInfo) {
        ICapacityKey service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return;
        }
        try {
            service.transCapacityInfo(CapacityInfo);
        } catch (RemoteException e) {
            VLog.e(TAG, "transCapacityInfo exception", e);
        }
    }

    public int setSensitivity(int index, int sensitivity) {
        if (sService == null) {
            VLog.e(TAG, "service is NULL");
            return -1;
        }
        try {
            return sService.setSensitivity(index, sensitivity);
        } catch (RemoteException e) {
            VLog.e(TAG, "setSensitivity exception", e);
            return -1;
        }
    }

    public void notifyCapacityState(String str) {
        if (sService == null) {
            VLog.e(TAG, "service is NULL");
            return;
        }
        try {
            sService.notifyCapacityState(str);
        } catch (RemoteException e) {
            VLog.e(TAG, "notifyCapacityState exception", e);
        }
    }
}
