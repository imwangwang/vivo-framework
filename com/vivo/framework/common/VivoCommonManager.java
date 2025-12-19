package com.vivo.framework.common;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import vivo.app.common.AbsVivoCommonManager;
import vivo.app.common.IVivoCommon;

/* loaded from: classes.dex */
public class VivoCommonManager extends AbsVivoCommonManager {
    private static final String TAG = "VivoCommonManager";
    private static IVivoCommon sService = null;
    private static VivoCommonManager sInstance = null;

    private VivoCommonManager() {
        sService = getService();
    }

    public static VivoCommonManager getInstance() {
        if (sInstance == null) {
            sInstance = new VivoCommonManager();
        }
        return sInstance;
    }

    private static IVivoCommon getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_common_service");
        if (b == null) {
            return null;
        }
        sService = IVivoCommon.Stub.asInterface(b);
        return sService;
    }

    public void ping(String msg) {
        IVivoCommon service = getService();
        if (service == null) {
            return;
        }
        try {
            service.ping(msg);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in ping", e);
        }
    }

    public String doCommonJob(String msg) {
        IVivoCommon service = getService();
        if (service == null) {
            return null;
        }
        try {
            return service.doCommonJob(msg);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in ping", e);
            return null;
        }
    }
}
