package com.vivo.framework.systemdefence;

import android.content.pm.ApplicationInfo;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.List;
import vivo.app.systemdefence.AbsSystemDefenceManager;
import vivo.app.systemdefence.ISystemDefenceManager;

/* loaded from: classes.dex */
public class SystemDefenceManager extends AbsSystemDefenceManager {
    public static final int EXCEPTION_TYPE_SYSTEM_DEFENCE = 42;
    public static final int SUBTYPE_QQ_DBCORRUPT = 1;
    public static final int SUBTYPE_WX_DBCORRUPT = 2;
    private static SystemDefenceManager sInstance;
    private final String TAG = "SystemDefenceManager";
    private ISystemDefenceManager mService = getService();

    public static SystemDefenceManager getInstance() {
        if (sInstance == null) {
            synchronized (SystemDefenceManager.class) {
                if (sInstance == null) {
                    sInstance = new SystemDefenceManager();
                }
            }
        }
        return sInstance;
    }

    private SystemDefenceManager() {
    }

    private ISystemDefenceManager getService() {
        if (this.mService != null) {
            return this.mService;
        }
        IBinder b = ServiceManager.getService("system_defence_service");
        if (b == null) {
            return null;
        }
        this.mService = ISystemDefenceManager.Stub.asInterface(b);
        return this.mService;
    }

    public void onSetActivityResumed(String packageName, String recordInfo, int pid, ApplicationInfo appInfo) {
        if (this.mService == null) {
            this.mService = getService();
        }
        if (this.mService == null) {
            return;
        }
        try {
            this.mService.onSetActivityResumed(packageName, recordInfo, pid, appInfo);
        } catch (RemoteException e) {
            VLog.e("SystemDefenceManager", "onSetActivityResumed :", e);
        }
    }

    public boolean isNeteaseGameRatioEnable() {
        if (this.mService == null) {
            this.mService = getService();
        }
        if (this.mService == null) {
            return false;
        }
        try {
            return this.mService.isNeteaseGameRatioEnable();
        } catch (RemoteException e) {
            VLog.e("SystemDefenceManager", "isNeteaseGameRatioEnable :", e);
            return false;
        }
    }

    public boolean isNeteaseGameRatioModel() {
        if (this.mService == null) {
            this.mService = getService();
        }
        if (this.mService == null) {
            return false;
        }
        try {
            return this.mService.isNeteaseGameRatioModel();
        } catch (RemoteException e) {
            VLog.e("SystemDefenceManager", "isNeteaseGameRatioModel :", e);
            return false;
        }
    }

    public float getNeteaseGameRatio(String pkgName) {
        if (this.mService == null) {
            this.mService = getService();
        }
        if (this.mService == null) {
            return 0.0f;
        }
        try {
            return this.mService.getNeteaseGameRatio(pkgName);
        } catch (RemoteException e) {
            VLog.e("SystemDefenceManager", "getNeteaseGameRatio :", e);
            return 0.0f;
        }
    }

    public boolean isUseArt2(String pkgName) {
        if (this.mService == null) {
            this.mService = getService();
        }
        if (this.mService == null) {
            return false;
        }
        try {
            boolean isUseArt2 = this.mService.isUseArt2(pkgName);
            return isUseArt2;
        } catch (RemoteException e) {
            VLog.e("SystemDefenceManager", "isUseArt2 :", e);
            return false;
        }
    }

    public List<String> getUseArt2AppList() {
        List<String> useArt2AppList = new ArrayList<>();
        if (this.mService == null) {
            this.mService = getService();
        }
        if (this.mService == null) {
            return useArt2AppList;
        }
        try {
            return this.mService.getUseArt2AppList();
        } catch (RemoteException e) {
            VLog.e("SystemDefenceManager", "getUseArt2AppList :", e);
            return useArt2AppList;
        }
    }
}
