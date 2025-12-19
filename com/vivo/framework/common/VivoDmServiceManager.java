package com.vivo.framework.common;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import com.vivo.services.daemon.VivoDmServiceProxy;

/* loaded from: classes.dex */
public class VivoDmServiceManager {
    private static final String TAG = "VivoDmServiceManager";
    private static VivoDmServiceProxy sService = null;
    private static VivoDmServiceManager sInstance = null;

    private VivoDmServiceManager() {
        sService = getService();
    }

    public static VivoDmServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new VivoDmServiceManager();
        }
        return sInstance;
    }

    private static VivoDmServiceProxy getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_daemon.service");
        if (b == null) {
            return null;
        }
        sService = VivoDmServiceProxy.asInterface(b);
        return sService;
    }

    public int runShell(String shell) throws RemoteException {
        VivoDmServiceProxy service = getService();
        if (service == null) {
            return -1;
        }
        try {
            int ret = service.runShell(shell);
            return ret;
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in runShell", e);
            return -1;
        }
    }

    public String runShellWithResult(String shell) throws RemoteException {
        VivoDmServiceProxy service = getService();
        if (service == null) {
            return null;
        }
        try {
            String ret = service.runShellWithResult(shell);
            return ret;
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in runShellWithResult", e);
            return null;
        }
    }

    public int runShellFile(String path) throws RemoteException {
        VivoDmServiceProxy service = getService();
        if (service == null) {
            return -1;
        }
        try {
            int ret = service.runShellFile(path);
            return ret;
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in runShellFile", e);
            return -1;
        }
    }

    public int collectSystemInfo(String type) throws RemoteException {
        VivoDmServiceProxy service = getService();
        if (service == null) {
            return -1;
        }
        try {
            int ret = service.collectSystemInfo(type);
            return ret;
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in collectSystemInfo", e);
            return -1;
        }
    }
}
