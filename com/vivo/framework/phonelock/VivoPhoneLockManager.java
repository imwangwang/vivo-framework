package com.vivo.framework.phonelock;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import vivo.app.phonelock.AbsVivoPhoneLockManager;
import vivo.app.phonelock.IVivoPhoneLockService;

/* loaded from: classes.dex */
public class VivoPhoneLockManager extends AbsVivoPhoneLockManager {
    public static final String PHONELOCK_SERVICE = "phonelock_service";
    private static final String TAG = "VivoPhoneLockManager";
    private static final VivoPhoneLockManager sInstance = new VivoPhoneLockManager();
    private static IVivoPhoneLockService sService = null;

    private VivoPhoneLockManager() {
        getService();
    }

    public static VivoPhoneLockManager getInstance() {
        return sInstance;
    }

    private static IVivoPhoneLockService getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService(PHONELOCK_SERVICE);
        if (b == null) {
            return null;
        }
        sService = IVivoPhoneLockService.Stub.asInterface(b);
        return sService;
    }

    public int setPhoneLockFieldWithToken(String key, String value, String token) {
        VLog.d(TAG, "setPhoneLockFieldWithToken");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setPhoneLockFieldWithToken(key, value, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public String getPhoneLockField(String key, String defaultValue) {
        VLog.d(TAG, "getPhoneLockField");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return "-1";
        }
        try {
            return sService2.getPhoneLockField(key, defaultValue);
        } catch (RemoteException e) {
            e.printStackTrace();
            return "-1";
        }
    }

    public String getPhoneLockFieldForShow(String key, String defaultValue) {
        VLog.d(TAG, "getPhoneLockFieldForShow");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return "-1";
        }
        try {
            return sService2.getPhoneLockFieldForShow(key, defaultValue);
        } catch (RemoteException e) {
            e.printStackTrace();
            return "-1";
        }
    }

    public int setPhoneLockByteWithToken(String key, byte[] value, String token) {
        VLog.d(TAG, "setPhoneLockByteWithToken");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setPhoneLockByteWithToken(key, value, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public byte[] getPhoneLockByte(String key, byte[] defaultValue) {
        VLog.d(TAG, "getPhoneLockByte");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getPhoneLockByte(key, defaultValue);
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public int setPhoneLockEnable(String enable, String token) {
        VLog.d(TAG, "setPhoneLockEnable");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setPhoneLockEnable(enable, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int isPhoneLockedEnable() {
        VLog.d(TAG, "isPhoneLockedEnable");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.isPhoneLockedEnable();
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int isPhoneLocked() {
        VLog.d(TAG, "isPhoneLocked");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.isPhoneLocked();
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int setPhoneLockPwWithAuth(String password, String token) {
        VLog.d(TAG, "setPhoneLockPwWithAuth");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setPhoneLockPwWithAuth(password, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int verifyPhoneLockPwWithAuth(String password, String token) {
        VLog.d(TAG, "verifyPhoneLockPwWithAuth");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.verifyPhoneLockPwWithAuth(password, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int verifyPhoneLockPw(String password) {
        VLog.d(TAG, "verifyPhoneLockPw");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.verifyPhoneLockPw(password);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int setSimLockedEnable(String enable, String token) {
        VLog.d(TAG, "setSimLockedEnable");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setSimLockedEnable(enable, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int isSimLockedEnable() {
        VLog.d(TAG, "isSimLockedEnable");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.isSimLockedEnable();
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int isSimLocked() {
        VLog.d(TAG, "isSimLocked");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.isSimLocked();
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int setSimLockPwWithAuth(String pin, String token) {
        VLog.d(TAG, "setSimLockPwWithAuth");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setSimLockPwWithAuth(pin, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int verifySimLock(String pin) {
        VLog.d(TAG, "verifySimLock");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.verifySimLock(pin);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public String getTokenForAuth(String key) {
        VLog.d(TAG, "getTokenForAuth");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return "-1";
        }
        try {
            return sService2.getTokenForAuth(key);
        } catch (RemoteException e) {
            e.printStackTrace();
            return "-1";
        }
    }

    public int isPhoneActivated() {
        VLog.d(TAG, "isPhoneActivated");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.isPhoneActivated();
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int setPhoneActivate(String isActivate, String token) {
        VLog.d(TAG, "setPhoneActivate");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setPhoneActivate(isActivate, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public String getCustomize() {
        VLog.d(TAG, "getCustomize");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return "-1";
        }
        try {
            return sService2.getCustomize();
        } catch (RemoteException e) {
            e.printStackTrace();
            return "-1";
        }
    }

    public String getCommercial() {
        VLog.d(TAG, "getCommercial");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return "-1";
        }
        try {
            return sService2.getCommercial();
        } catch (RemoteException e) {
            e.printStackTrace();
            return "-1";
        }
    }

    public int setCommercial(String value, String token) {
        VLog.d(TAG, "setCommercial");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setCommercial(value, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int isSimLockNeedPassword() {
        VLog.d(TAG, "isSimLockNeedPassword");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.isSimLockNeedPassword();
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int setSimLockNeedPassword(String isNeed, String token) {
        VLog.d(TAG, "setSimLockNeedPassword");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setSimLockNeedPassword(isNeed, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public byte[] getPhoneLockBuffer() {
        VLog.d(TAG, "getPhoneLockBuffer");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getPhoneLockBuffer();
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getPhoneLockFieldFromBuffer(byte[] buffer, String field) {
        VLog.d(TAG, "getPhoneLockFieldFromBuffer");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getPhoneLockFieldFromBuffer(buffer, field);
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getDeviceInfo(String field, String defaultValue) {
        VLog.d(TAG, "get Device Info");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getDeviceInfo(field, defaultValue);
        } catch (RemoteException e) {
            e.printStackTrace();
            return defaultValue;
        }
    }

    public int setCommonFieldWithToken(String key, String value, String token) {
        VLog.d(TAG, "setCommonFieldWithToken");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setCommonFieldWithToken(key, value, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public String getCommonField(String key, String defaultValue) {
        VLog.d(TAG, "getCommonField");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getCommonField(key, defaultValue);
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public int setCommonByteWithToken(String key, byte[] value, String token) {
        VLog.d(TAG, "setCommonByteWithToken");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return -1;
        }
        try {
            return sService2.setCommonByteWithToken(key, value, token);
        } catch (RemoteException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public byte[] getCommonByte(String key, byte[] defaultValue) {
        VLog.d(TAG, "getCommonByte");
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getCommonByte(key, defaultValue);
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getCountryInfo() {
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getCountryInfo();
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean setCountryInfo(String info) {
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return false;
        }
        try {
            return sService2.setCountryInfo(info);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getFieldOperateError() {
        IVivoPhoneLockService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getFieldOperateError();
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }
}
