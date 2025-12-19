package android.app;

import android.os.Bundle;
import android.os.IRemoteCallback;
import android.os.RemoteException;
import java.util.List;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoActivityManagerImpl implements IVivoActivityManager {
    private static final String TAG = "VivoActivityManagerImpl";
    private ActivityManager mActivityManager;

    public VivoActivityManagerImpl(ActivityManager activityManager) {
        this.mActivityManager = activityManager;
    }

    public void dummy() {
    }

    public int forceFreezePackage(String packageName, long delay, long unFreezeTime, int flag) {
        if (flag == Integer.MAX_VALUE) {
            setFrozenEnable(true);
            return 1;
        }
        if (flag == 2147483646) {
            setFrozenEnable(false);
            return 1;
        }
        if (flag == 2147483645) {
            try {
                ActivityManager.getService().setVmrEnable(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return 1;
        }
        if (flag == 2147483644) {
            try {
                ActivityManager.getService().setVmrEnable(false);
            } catch (Exception e2) {
                e2.printStackTrace();
            }
            return 1;
        }
        return forceFreezePackage(packageName);
    }

    public int forceFreezePackage(String packageName, int flag) {
        try {
            ActivityManager.getService().requestFrozenFlag(packageName, true, flag);
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int forceFreezePackageAsUser(String packageName, int flag, int uid) {
        try {
            ActivityManager.getService().requestFrozenFlagAsUser(packageName, true, flag, uid);
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int forceFreezePackage(String packageName) {
        try {
            ActivityManager.getService().requestFrozen(packageName, true);
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int forceUnfreezePackage(String packageName) {
        try {
            ActivityManager.getService().requestFrozen(packageName, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int forceUnfreezePackageAsUser(String packageName, int uid) {
        try {
            ActivityManager.getService().requestFrozenFlagAsUser(packageName, false, -1, uid);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void setFrozenEnable(boolean frozenEnable) {
        try {
            ActivityManager.getService().setFrozenEnable(frozenEnable);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isFrozenEnable() {
        try {
            return ActivityManager.getService().isFrozenEnable();
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isFrozenPackage(String packageName) {
        try {
            return ActivityManager.getService().isFrozenPackage(packageName);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isFrozenPackage(String packageName, int uid) {
        try {
            return ActivityManager.getService().isFrozenPackageWithUid(packageName, uid);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isFrozenPackageByLong(String packageName, int uid) {
        try {
            return ActivityManager.getService().isFrozenPackageByLong(packageName, uid);
        } catch (RemoteException e) {
            VSlog.e(TAG, "isFrozenPackageByLong happened exception : " + e);
            return false;
        }
    }

    public boolean setCallerWhiteList(List<String> pkgNames) {
        try {
            return ActivityManager.getService().setCallerWhiteList(pkgNames);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setBeCalledWhiteList(List<String> pkgNames) {
        try {
            return ActivityManager.getService().setBeCalledWhiteList(pkgNames);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setInterfaceWhiteList(List<String> pkgNames) {
        try {
            return ActivityManager.getService().setInterfaceWhiteList(pkgNames);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setFrozenPkgBlacklist(List<String> pkgNames, int len, int add, int fromWhich) {
        try {
            return ActivityManager.getService().setFrozenPkgBlacklist(pkgNames, len, add, fromWhich);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setFrozenPkgWhitelist(List<String> pkgNames, int len, int add, int fromWhich) {
        try {
            return ActivityManager.getService().setFrozenPkgWhitelist(pkgNames, len, add, fromWhich);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setQuickFrozenEnable(boolean frozenEnable, long downloadThd) {
        try {
            return ActivityManager.getService().setQuickFrozenEnable(frozenEnable, downloadThd);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void notifyQuickFrozenPause(boolean pause) {
        try {
            ActivityManager.getService().notifyQuickFrozenPause(pause);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void notifyUnFreezePerSupport(String type, boolean support) {
        try {
            ActivityManager.getService().notifyUnFreezePerSupport(type, support);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean setPackageList(String type, Bundle data) {
        try {
            return ActivityManager.getService().setPackageList(type, data);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean vPushLongLinkStateChanged(Bundle data, int type) {
        try {
            return ActivityManager.getService().vPushLongLinkStateChanged(data, type);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void registerCallbackForFrozen(IRemoteCallback callback, int type) {
        try {
            ActivityManager.getService().registerCallbackForFrozen(callback, type);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void notifyIMFrozenSupport(boolean support) {
        try {
            ActivityManager.getService().notifyIMFrozenSupport(support);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void notifyIMFrozenAlarmSupport(boolean support) {
        try {
            ActivityManager.getService().notifyIMFrozenAlarmSupport(support);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void updateUiSpecialList(String pkgName) {
        try {
            ActivityManager.getService().updateUiSpecialList(pkgName);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void setRmsDumpState(int state, int uid, String packageName) {
        try {
            ActivityManager.getService().setRmsDumpState(state, uid, packageName);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean reportEventToFrozen(int eventType, Bundle message) {
        try {
            return ActivityManager.getService().reportEventToFrozen(eventType, message);
        } catch (Exception e) {
            VSlog.e(TAG, "failed to report event: " + e);
            return false;
        }
    }
}
