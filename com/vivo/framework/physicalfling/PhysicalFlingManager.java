package com.vivo.framework.physicalfling;

import android.os.IBinder;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import vivo.app.physicalfling.AbsPhysicalFlingManager;
import vivo.app.physicalfling.IPhysicalFlingManager;

/* loaded from: classes.dex */
public class PhysicalFlingManager extends AbsPhysicalFlingManager {
    private static final String TAG = "PhysicalFlingManager";
    private static volatile IPhysicalFlingManager sService = null;
    private static volatile PhysicalFlingManager sInstance = null;

    private PhysicalFlingManager() {
        sService = getService();
    }

    public static PhysicalFlingManager getInstance() {
        if (sInstance == null) {
            synchronized (PhysicalFlingManager.class) {
                if (sInstance == null) {
                    sInstance = new PhysicalFlingManager();
                }
            }
        }
        return sInstance;
    }

    private static IPhysicalFlingManager getService() {
        IBinder ibinder;
        if (sService == null) {
            synchronized (PhysicalFlingManager.class) {
                if (sService == null && (ibinder = ServiceManager.getService("physical_fling_service")) != null) {
                    sService = IPhysicalFlingManager.Stub.asInterface(ibinder);
                }
            }
        }
        return sService;
    }

    public boolean isSupportPhysicalFling(String packageName) {
        IPhysicalFlingManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            return service.isSupportPhysicalFling(packageName);
        } catch (Exception e) {
            VLog.e(TAG, "is support physical fling exception", e);
            return false;
        }
    }
}
