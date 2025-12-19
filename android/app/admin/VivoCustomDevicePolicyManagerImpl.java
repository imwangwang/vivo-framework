package android.app.admin;

import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import java.util.List;

/* loaded from: classes.dex */
public class VivoCustomDevicePolicyManagerImpl implements IVivoCustomDevicePolicyManager {
    static final String TAG = "VivoDevicePolicyManagerImpl";
    private Context mContext;
    private IDevicePolicyManager mService;

    public VivoCustomDevicePolicyManagerImpl(Context context, IDevicePolicyManager dpm) {
        this.mService = null;
        if (dpm == null) {
            Log.i(TAG, "container is " + dpm);
        }
        this.mService = dpm;
        this.mContext = context;
    }

    private int myUserId() {
        return this.mContext.getUserId();
    }

    public void updateProjectInfo() {
        if (this.mService != null) {
            try {
                this.mService.updateProjectInfo();
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public int getCustomType() {
        if (this.mService != null) {
            try {
                return this.mService.getCustomType();
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return 0;
    }

    public String getCustomShortName() {
        if (this.mService != null) {
            try {
                return this.mService.getCustomShortName();
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public String getEmmShortName() {
        if (this.mService != null) {
            try {
                return this.mService.getEmmShortName();
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public List<String> getCustomPkgs() {
        if (this.mService != null) {
            try {
                return this.mService.getCustomPkgs();
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public String getEmmFromCota() {
        if (this.mService != null) {
            try {
                return this.mService.getEmmFromCota();
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public void checkCallingEmmPermission(ComponentName admin, String permission) {
        if (this.mService != null) {
            try {
                this.mService.checkCallingEmmPermission(admin, permission);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public void setEmmBlackList(List<String> pkgs, boolean add, int userHandle) {
        if (this.mService != null) {
            try {
                this.mService.setEmmBlackList(pkgs, add, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public List<String> getEmmBlackList(int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.getEmmBlackList(userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public boolean setEmmDisabledList(List<String> pkgs, boolean add, int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.setEmmDisabledList(pkgs, add, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return false;
    }

    public List<String> getEmmDisabledList(int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.getEmmDisabledList(userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public void setEmmPackage(String packageName, Bundle info, boolean add, int userHandle) {
        if (this.mService != null) {
            try {
                this.mService.setEmmPackage(packageName, info, add, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public List<String> getEmmPackage(int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.getEmmPackage(userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public void registerPolicyCallback(IVivoPolicyManagerCallback callback) {
        if (this.mService != null) {
            try {
                this.mService.registerPolicyCallback(callback);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public void unregisterPolicyCallback(IVivoPolicyManagerCallback callback) {
        if (this.mService != null) {
            try {
                this.mService.unregisterPolicyCallback(callback);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public void registerCallStateCallback(IVivoCallStateCallback callback) {
        if (this.mService != null) {
            try {
                this.mService.registerCallStateCallback(callback);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public void unregisterCallStateCallback(IVivoCallStateCallback callback) {
        if (this.mService != null) {
            try {
                this.mService.unregisterCallStateCallback(callback);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public boolean setVivoAdmin(ComponentName policyReceiver, boolean enable) {
        return setVivoAdmin(policyReceiver, enable, myUserId());
    }

    public boolean setVivoAdmin(ComponentName policyReceiver, boolean enable, int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.setVivoAdmin(policyReceiver, enable, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return false;
    }

    public ComponentName getVivoAdmin() {
        return getVivoAdmin(myUserId());
    }

    public ComponentName getVivoAdmin(int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.getVivoAdmin(userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public boolean setRestrictionPolicy(ComponentName admin, int policyId, int policy) {
        return setRestrictionPolicy(admin, policyId, policy, myUserId());
    }

    public boolean setRestrictionPolicy(ComponentName admin, int policyId, int policy, int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.setRestrictionPolicy(admin, policyId, policy, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return false;
    }

    public int getRestrictionPolicy(ComponentName admin, int policyId) {
        return getRestrictionPolicy(admin, policyId, myUserId());
    }

    public int getRestrictionPolicy(ComponentName admin, int policyId, int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.getRestrictionPolicy(admin, policyId, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return -1;
    }

    public boolean setRestrictionInfoList(ComponentName admin, int listId, List<String> keys, boolean isAdd) {
        return setRestrictionInfoList(admin, listId, keys, isAdd, myUserId());
    }

    public boolean setRestrictionInfoList(ComponentName admin, int listId, List<String> keys, boolean isAdd, int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.setRestrictionInfoList(admin, listId, keys, isAdd, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return false;
    }

    public List<String> getRestrictionInfoList(ComponentName admin, int listId) {
        return getRestrictionInfoList(admin, listId, myUserId());
    }

    public List<String> getRestrictionInfoList(ComponentName admin, int listId, int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.getRestrictionInfoList(admin, listId, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public boolean invokeDeviceTransaction(ComponentName admin, int transId, Bundle data) {
        return invokeDeviceTransaction(admin, transId, data, myUserId());
    }

    public boolean invokeDeviceTransaction(ComponentName admin, int transId, Bundle data, int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.invokeDeviceTransaction(admin, transId, data, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return false;
    }

    public Bundle getInfoDeviceTransaction(ComponentName admin, int transId, Bundle data) {
        return getInfoDeviceTransaction(admin, transId, data, myUserId());
    }

    public Bundle getInfoDeviceTransaction(ComponentName admin, int transId, Bundle data, int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.getInfoDeviceTransaction(admin, transId, data, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public void reportExceptionInfo(int infoId, Bundle data) {
        reportExceptionInfo(infoId, data, myUserId());
    }

    public void reportExceptionInfo(int infoId, Bundle data, int userHandle) {
        if (this.mService != null) {
            try {
                this.mService.reportExceptionInfo(infoId, data, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public void reportInfo(int infoId, Bundle data) {
        reportInfo(infoId, data, myUserId());
    }

    public void reportInfo(int infoId, Bundle data, int userHandle) {
        if (this.mService != null) {
            try {
                this.mService.reportInfo(infoId, data, userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public List<String> getExceptionInfo(int userHandle) {
        if (this.mService != null) {
            try {
                return this.mService.getExceptionInfo(userHandle);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return null;
    }
}
