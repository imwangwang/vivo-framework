package com.vivo.framework.artkeeper;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import java.util.List;
import vivo.app.artkeeper.AbsVivoArtKeeperManager;
import vivo.app.artkeeper.IVivoArtKeeperManager;
import vivo.app.artkeeper.IVivoDexoptStatusCallback;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoArtKeeperManager extends AbsVivoArtKeeperManager {
    private static final String TAG = "VivoArtKeeperManager";
    private static IVivoArtKeeperManager sService = null;
    private static VivoArtKeeperManager sInstance = null;

    public VivoArtKeeperManager() {
        sService = getService();
    }

    public static synchronized VivoArtKeeperManager getInstance() {
        if (sInstance == null) {
            sInstance = new VivoArtKeeperManager();
        }
        return sInstance;
    }

    public static IVivoArtKeeperManager getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_art_keeper_service");
        if (b == null) {
            return null;
        }
        sService = IVivoArtKeeperManager.Stub.asInterface(b);
        return sService;
    }

    public boolean prepareUsableProfileMethodTask(String packageName, String md5, boolean forceDownload, int timeOut, boolean block) {
        if (packageName == null || md5 == null) {
            VSlog.e(TAG, "illegal parameter");
            return false;
        }
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            boolean result = service.prepareUsableProfileMethodTask(packageName, md5, forceDownload, timeOut, block);
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in prepareUsableProfileMethodTask", e);
            return false;
        }
    }

    public boolean isArtppSupported() {
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            boolean result = service.isArtppSupported();
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in isArtppSupported", e);
            return false;
        }
    }

    public int createDexMetadata(String packageName) {
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            return -1;
        }
        try {
            int result = service.createDexMetadata(packageName);
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in createDexMetadata", e);
            return -1;
        }
    }

    public int removeDexMetadata(String packageName) {
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            return -1;
        }
        try {
            int result = service.removeDexMetadata(packageName);
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in removeDexMetadata", e);
            return -1;
        }
    }

    public boolean isSupportedSdkVersion(int sdkVersion) {
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            boolean result = service.isSupportedSdkVersion(sdkVersion);
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in isSupportedSdkVersion", e);
            return false;
        }
    }

    public List<String> getDexoptPackages() {
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            VSlog.d(TAG, "VivoArtKeeperManager getDexoptPackages() return null");
            return null;
        }
        try {
            List<String> result = service.getDexoptPackages();
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in getDexoptPackages", e);
            return null;
        }
    }

    public boolean startDexoptJob(IVivoDexoptStatusCallback callback) {
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            boolean result = service.startDexoptJob(callback);
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in startDexoptJob", e);
            return false;
        }
    }

    public boolean notifyDexoptForegroundStatus(boolean foreground) {
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            boolean result = service.notifyDexoptForegroundStatus(foreground);
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in notifyDexoptForegroundStatus", e);
            return false;
        }
    }

    public int getDexoptEstimatedTimeInMinutes() {
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            return -1;
        }
        try {
            int result = service.getDexoptEstimatedTimeInMinutes();
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in getDexoptEstimatedTimeInMinutes", e);
            return -1;
        }
    }

    public boolean cancelDexoptJob() {
        IVivoArtKeeperManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            boolean result = service.cancelDexoptJob();
            return result;
        } catch (RemoteException e) {
            VSlog.e(TAG, "Dead object in cancelDexoptJob", e);
            return false;
        }
    }
}
