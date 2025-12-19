package com.vivo.framework.customcenter;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;
import vivo.app.customcenter.AbsYzfswjManager;
import vivo.app.customcenter.ICustomCenter;
import vivo.app.customcenter.IYzfswjManager;

/* loaded from: classes.dex */
public class YzfswjManager extends AbsYzfswjManager {
    private static final int MAX_LENGTH = 800000;
    private static final String TAG = "YzfswjManager";
    private static final int YZFSWJMANAGER_BINDER = 1;
    private static IYzfswjManager sService = null;
    private static YzfswjManager sInstance = null;
    private static final boolean AVAILABILITY = SystemProperties.getBoolean("ro.vivo.yzfswjmanager.enable", false);
    private static IBinder.DeathRecipient mDeathRecipient = new IBinder.DeathRecipient() { // from class: com.vivo.framework.customcenter.YzfswjManager.1
        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            VLog.d(YzfswjManager.TAG, "binderDied");
            if (YzfswjManager.sService == null) {
                return;
            }
            YzfswjManager.sService.asBinder().unlinkToDeath(YzfswjManager.mDeathRecipient, 0);
            YzfswjManager.sService = null;
        }
    };

    private YzfswjManager() {
        sService = getService();
    }

    public static YzfswjManager getInstance() {
        if (sInstance == null) {
            sInstance = new YzfswjManager();
        }
        return sInstance;
    }

    private static IYzfswjManager getService() throws RemoteException {
        IBinder b1;
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("customcenter");
        if (b == null) {
            VLog.e(TAG, "no customcenter in ServiceManager !!");
            return null;
        }
        ICustomCenter service = ICustomCenter.Stub.asInterface(b);
        try {
            b1 = service.queryBinder(1);
        } catch (RemoteException e) {
            VLog.e(TAG, "getService exception, no IYzfswjManager Service");
        }
        if (b1 == null) {
            return null;
        }
        sService = IYzfswjManager.Stub.asInterface(b1);
        sService.asBinder().linkToDeath(mDeathRecipient, 0);
        return sService;
    }

    public int writeFile(String path, byte[] content) throws RemoteException {
        if (path == null || content == null) {
            return -2;
        }
        if (content.length > MAX_LENGTH) {
            return -5;
        }
        int ret = -1;
        for (int i = 0; i < 3; i++) {
            IYzfswjManager sService2 = getService();
            if (sService2 != null) {
                try {
                    ret = sService2.writeFile(path, content);
                } catch (RemoteException e) {
                    VLog.e(TAG, "writeFile exception !!");
                    SystemClock.sleep(50L);
                }
                if (ret != -1) {
                    return ret;
                }
            }
        }
        return ret;
    }

    public int deleteFile(String path, boolean recursive) throws RemoteException {
        if (path == null) {
            return -2;
        }
        int ret = -1;
        for (int i = 0; i < 3; i++) {
            IYzfswjManager sService2 = getService();
            if (sService2 != null) {
                try {
                    ret = sService2.deleteFile(path, recursive);
                } catch (RemoteException e) {
                    VLog.e(TAG, "deleteFile exception !!");
                    SystemClock.sleep(50L);
                }
                if (ret != -1) {
                    return ret;
                }
            }
        }
        return ret;
    }

    public int addAttribution(String path, String pkgName, String content) throws RemoteException {
        if (path == null || pkgName == null || content == null) {
            return -2;
        }
        if (content.length() > MAX_LENGTH) {
            return -5;
        }
        int ret = -1;
        for (int i = 0; i < 3; i++) {
            IYzfswjManager sService2 = getService();
            if (sService2 != null) {
                try {
                    ret = sService2.addAttribution(path, pkgName, content);
                } catch (RemoteException e) {
                    VLog.e(TAG, "addAttribution exception !!");
                    SystemClock.sleep(50L);
                }
                if (ret != -1) {
                    return ret;
                }
            }
        }
        return ret;
    }

    public String getVersion() throws RemoteException {
        IYzfswjManager sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getVersion();
        } catch (RemoteException e) {
            VLog.e(TAG, "getVersion exception");
            return null;
        }
    }

    public int copy(String from, String to) throws RemoteException {
        if (from == null || to == null) {
            return -2;
        }
        int ret = -1;
        for (int i = 0; i < 3; i++) {
            IYzfswjManager sService2 = getService();
            if (sService2 != null) {
                try {
                    ret = sService2.copy(from, to);
                } catch (RemoteException e) {
                    VLog.e(TAG, "copy exception !!");
                    SystemClock.sleep(50L);
                }
                if (ret != -1) {
                    return ret;
                }
            }
        }
        return ret;
    }

    public int removeAttribution(String path, String packageName, boolean recursive) throws RemoteException {
        if (path == null || packageName == null) {
            return -2;
        }
        int ret = -1;
        for (int i = 0; i < 3; i++) {
            IYzfswjManager sService2 = getService();
            if (sService2 != null) {
                try {
                    ret = sService2.removeAttribution(path, packageName, recursive);
                } catch (RemoteException e) {
                    VLog.e(TAG, "removeAttribution exception !!");
                    SystemClock.sleep(50L);
                }
                if (ret != -1) {
                    return ret;
                }
            }
        }
        return ret;
    }

    public boolean isAvailable() {
        return AVAILABILITY;
    }

    public static boolean isAvailableStatic() {
        return AVAILABILITY;
    }
}
