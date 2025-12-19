package com.vivo.framework.backup;

import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import java.util.List;
import java.util.Map;
import java.util.Random;
import vivo.app.backup.AbsVivoBackupManager;
import vivo.app.backup.IPackageBackupRestoreObserver;
import vivo.app.backup.IVivoBackupManager;

/* loaded from: classes.dex */
public class VivoBackupManager extends AbsVivoBackupManager {
    public static final int SINGLE_USER_TYPE_DEFAULT = 0;
    public static final int SINGLE_USER_TYPE_DUAL = 2;
    public static final int SINGLE_USER_TYPE_MAIN = 1;
    private static final String TAG = "VivoBackupManager";
    private static IVivoBackupManager sService = null;
    private static VivoBackupManager sInstance = null;

    private VivoBackupManager() {
        sService = getService();
    }

    public static VivoBackupManager getInstance() {
        if (sInstance == null) {
            sInstance = new VivoBackupManager();
        }
        return sInstance;
    }

    private static IVivoBackupManager getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_backup_service");
        if (b == null) {
            return null;
        }
        sService = IVivoBackupManager.Stub.asInterface(b);
        return sService;
    }

    public boolean backupPackage(String pkgName, ParcelFileDescriptor fd, IPackageBackupRestoreObserver observer) {
        return backupPackage(pkgName, fd, observer, false, false, false, false, false, false);
    }

    public boolean backupPackage(String pkgName, ParcelFileDescriptor fd, IPackageBackupRestoreObserver observer, boolean includeApks, boolean includeObbs, boolean includeShared, boolean doWidgets, boolean compress, boolean doKeyValue) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "backupPackages, Service == null");
            return false;
        }
        try {
            return service.backupPackage(pkgName, fd, observer, includeApks, includeObbs, includeShared, doWidgets, false, false, compress, doKeyValue);
        } catch (RemoteException e) {
            VLog.e(TAG, "backupPackages couldn't connect!");
            return false;
        }
    }

    public boolean restoreBackupFile(ParcelFileDescriptor fd, String[] cmdList, IPackageBackupRestoreObserver observer) {
        Random rand = new Random();
        String pkgName = "RandomPkg" + rand.nextInt(1000);
        return restoreBackupFile(pkgName, fd, cmdList, observer);
    }

    public boolean restoreBackupFile(String pkgName, ParcelFileDescriptor fd, String[] cmdList, IPackageBackupRestoreObserver observer) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "restoreBackupFile, Service == null");
            return false;
        }
        try {
            return service.restoreBackupFile(pkgName, fd, cmdList, observer);
        } catch (RemoteException e) {
            VLog.e(TAG, "restoreBackupFile couldn't connect!");
            return false;
        }
    }

    public boolean backupPackageByZip(String pkgName, ParcelFileDescriptor writeFile, boolean enableDual, String[] dirs, IPackageBackupRestoreObserver observer) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "backupPackageByZip, Service == null");
            return false;
        }
        try {
            return service.backupPackageByZip(pkgName, writeFile, enableDual, dirs, observer);
        } catch (RemoteException e) {
            VLog.e(TAG, "backupPackageByZip couldn't connect!");
            return false;
        }
    }

    public boolean backupPackageByZipExpandExternal(String pkgName, ParcelFileDescriptor writeFile, boolean isExternal, String[] dirs, IPackageBackupRestoreObserver observer) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "backupPackageByZipExpandExternal, Service == null");
            return false;
        }
        try {
            return service.backupPackageByZipExpandExternal(pkgName, writeFile, isExternal, dirs, observer);
        } catch (RemoteException e) {
            VLog.e(TAG, "backupPackageByZipExpandExternal couldn't connect!");
            return false;
        }
    }

    public boolean restorePackageByZip(String pkgName, ParcelFileDescriptor readFile, boolean enableDual, String[] cmdList, IPackageBackupRestoreObserver observer) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "restorePackageByZip, Service == null");
            return false;
        }
        try {
            return service.restorePackageByZip(pkgName, readFile, enableDual, cmdList, observer);
        } catch (RemoteException e) {
            VLog.e(TAG, "restorePackageByZip couldn't connect!");
            return false;
        }
    }

    public boolean restoreNoClearByZip(String pkgName, ParcelFileDescriptor readFile, boolean enableDual, String[] cmdList, IPackageBackupRestoreObserver observer, List<String> oldPath, List<String> newPath, int bufferSize) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "restoreNoClearByZip, Service == null");
            return false;
        }
        try {
            return service.restoreNoClearByZip(pkgName, readFile, enableDual, cmdList, observer, oldPath, newPath, bufferSize);
        } catch (RemoteException e) {
            VLog.e(TAG, "restoreNoClearByZip couldn't connect!");
            return false;
        }
    }

    public boolean checkSupportFeature(int feature) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "checkSupportFeature, Service == null");
            return false;
        }
        try {
            return service.checkSupportFeature(feature);
        } catch (RemoteException e) {
            VLog.e(TAG, "checkSupportFeature couldn't connect!");
            return false;
        }
    }

    public boolean isRunningFromVivoBackup(int fd) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "isRunningFromVivoBackup, Service == null");
            return false;
        }
        try {
            return service.isRunningFromVivoBackup(fd);
        } catch (RemoteException e) {
            VLog.e(TAG, "isRunningFromVivoBackup couldn't connect!");
            return false;
        }
    }

    public boolean isDualPackageEnabled(String pkgName) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "isDualPackageEnabled, Service == null");
            return false;
        }
        try {
            return service.isDualPackageEnabled(pkgName);
        } catch (RemoteException e) {
            VLog.e(TAG, "isDualPackageEnabled couldn't connect!");
            return false;
        }
    }

    public boolean enableDualPackage(String pkgName) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "enableDualPackage, Service == null");
            return false;
        }
        try {
            return service.enableDualPackage(pkgName);
        } catch (RemoteException e) {
            VLog.e(TAG, "enableDualPackage couldn't connect!");
            return false;
        }
    }

    public int getDualUserId() {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getDualUserId, Service == null");
            return -1;
        }
        try {
            return service.getDualUserId();
        } catch (RemoteException e) {
            VLog.e(TAG, "getDualUserId couldn't connect!");
            return -1;
        }
    }

    public boolean startConfirmationUi(int token, String action, int fd) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "startConfirmationUi, Service == null");
            return false;
        }
        try {
            return service.startConfirmationUi(token, action, fd);
        } catch (RemoteException e) {
            VLog.e(TAG, "startConfirmationUi couldn't connect!");
            return false;
        }
    }

    public void addBackupCompleteSize(long size, int fd) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "addBackupCompleteSize, Service == null");
            return;
        }
        try {
            service.addBackupCompleteSize(size, fd);
        } catch (RemoteException e) {
            VLog.e(TAG, "addBackupCompleteSize couldn't connect!");
        }
    }

    public void postRestoreCompleteSize(long size, int fd) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "postRestoreCompleteSize, Service == null");
            return;
        }
        try {
            service.postRestoreCompleteSize(size, fd);
        } catch (RemoteException e) {
            VLog.e(TAG, "postRestoreCompleteSize couldn't connect!");
        }
    }

    public String[] getRestoreCmdList(int fd) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getRestoreCmdList, Service == null");
            return null;
        }
        try {
            return service.getRestoreCmdList(fd);
        } catch (RemoteException e) {
            VLog.e(TAG, "getRestoreCmdList couldn't connect!");
            return null;
        }
    }

    public void onError(int error, int fd) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.onError(error, fd);
        } catch (RemoteException e) {
            VLog.e(TAG, "onError couldn't connect!");
        }
    }

    public void putFdByToken(int token, int fd) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.putFdByToken(token, fd);
        } catch (RemoteException e) {
            VLog.e(TAG, "putFdByToken couldn't connect!");
        }
    }

    public int getFdByToken(int token) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return -1;
        }
        try {
            return service.getFdByToken(token);
        } catch (RemoteException e) {
            VLog.e(TAG, "getFdByToken couldn't connect!");
            return -1;
        }
    }

    public void removeToken(int token) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.removeToken(token);
        } catch (RemoteException e) {
            VLog.e(TAG, "removeToken couldn't connect!");
        }
    }

    public int getFdByPkg(String pkg) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return -1;
        }
        try {
            return service.getFdByPkg(pkg);
        } catch (RemoteException e) {
            VLog.e(TAG, "getFdByPkg couldn't connect!");
            return -1;
        }
    }

    public void setDualUserByPkg(String pkg, boolean isDualUser) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.setDualUserByPkg(pkg, isDualUser);
        } catch (RemoteException e) {
            VLog.e(TAG, "setDualUserByPkg couldn't connect!");
        }
    }

    public boolean isDualUserByPkg(String pkg) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return false;
        }
        try {
            return service.isDualUserByPkg(pkg);
        } catch (RemoteException e) {
            VLog.e(TAG, "isDualUserByPkg couldn't connect!");
            return false;
        }
    }

    public int getSingleUserType(String pkg) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return 0;
        }
        try {
            return service.getSingleUserType(pkg);
        } catch (RemoteException e) {
            VLog.e(TAG, "getSingleUserType can not connect");
            return 0;
        }
    }

    public boolean setSingleUserType(String pkg, int type) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return false;
        }
        try {
            return service.setSingleUserType(pkg, type);
        } catch (RemoteException e) {
            VLog.e(TAG, "setSingleUserType can not connect");
            return false;
        }
    }

    public void setDirFullBackupEnable(boolean isEnabled) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.setDirFullBackupEnable(isEnabled);
        } catch (RemoteException e) {
            VLog.e(TAG, "setDirFullBackupEnable couldn't connect!");
        }
    }

    public void setDirFullBackupEnableByPackage(String pkgName, boolean isEnabled) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.setDirFullBackupEnableByPackage(pkgName, isEnabled);
        } catch (RemoteException e) {
            VLog.e(TAG, "setDirFullBackupEnableByPackage couldn't connect!");
        }
    }

    public boolean getDirFullBackupEnable() {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return false;
        }
        try {
            return service.getDirFullBackupEnable();
        } catch (RemoteException e) {
            VLog.e(TAG, "getDirFullBackupEnable couldn't connect!");
            return false;
        }
    }

    public boolean getDirFullBackupEnableByPackage(String pkgName) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return false;
        }
        try {
            return service.getDirFullBackupEnableByPackage(pkgName);
        } catch (RemoteException e) {
            VLog.e(TAG, "getDirFullBackupEnableByPackage couldn't connect!");
            return false;
        }
    }

    public void setVivoBackupDir(Map customizeBackupDirMap) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.setVivoBackupDir(customizeBackupDirMap);
        } catch (RemoteException e) {
            VLog.e(TAG, "setVivoBackupDir couldn't connect!");
        }
    }

    public void setVivoBackupDirByPackage(String pkgName, Map customizeBackupDirMap) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.setVivoBackupDirByPackage(pkgName, customizeBackupDirMap);
        } catch (RemoteException e) {
            VLog.e(TAG, "setVivoBackupDirByPackage couldn't connect!");
        }
    }

    public void setVivoRestoreDir(Map customizeRestoreDirMap) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.setVivoRestoreDir(customizeRestoreDirMap);
        } catch (RemoteException e) {
            VLog.e(TAG, "setVivoRestoreDir couldn't connect!");
        }
    }

    public void setVivoRestoreDirByPackage(String pkgName, Map customizeRestoreDirMap) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return;
        }
        try {
            service.setVivoRestoreDirByPackage(pkgName, customizeRestoreDirMap);
        } catch (RemoteException e) {
            VLog.e(TAG, "setVivoRestoreDirByPackage couldn't connect!");
        }
    }

    public List<String> getDataDataExcludeDirByPackage(String pkgName) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return null;
        }
        try {
            return service.getDataDataExcludeDirByPackage(pkgName);
        } catch (RemoteException e) {
            VLog.e(TAG, "getDataDataExcludeDirByPackage couldn't connect!");
            return null;
        }
    }

    public List<String> getAndroidDataExcludeDirByPackage(String pkgName) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return null;
        }
        try {
            return service.getAndroidDataExcludeDirByPackage(pkgName);
        } catch (RemoteException e) {
            VLog.e(TAG, "getAndroidDataExcludeDirByPackage couldn't connect!");
            return null;
        }
    }

    public List<String> getDataDataRestoreIgnoreDirByPackage(String pkgName) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return null;
        }
        try {
            return service.getDataDataRestoreIgnoreDirByPackage(pkgName);
        } catch (RemoteException e) {
            VLog.e(TAG, "getDataDataRestoreIgnoreDirByPackage couldn't connect!");
            return null;
        }
    }

    public List<String> getAndroidDataRestoreIgnoreDirByPackage(String pkgName) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "onError, Service == null");
            return null;
        }
        try {
            return service.getAndroidDataRestoreIgnoreDirByPackage(pkgName);
        } catch (RemoteException e) {
            VLog.e(TAG, "getAndroidDataRestoreIgnoreDirByPackage couldn't connect!");
            return null;
        }
    }

    public boolean setRestoreSkipWaitSp(boolean b) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setRestoreSkipWaitSp onError, Service == null");
            return false;
        }
        try {
            return service.setRestoreSkipWaitSp(b);
        } catch (RemoteException e) {
            VLog.e(TAG, "setRestoreSkipWaitSp couldn't connect!");
            return false;
        }
    }

    public boolean isRestoreSkipWaitSp() {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "isRestoreSkipWaitSp onError, Service == null");
            return false;
        }
        try {
            return service.isRestoreSkipWaitSp();
        } catch (RemoteException e) {
            VLog.e(TAG, "isRestoreSkipWaitSp couldn't connect!");
            return false;
        }
    }

    public boolean setPackageDataCleared(String pkgName) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setPackageDataCleared onError, Service == null");
            return false;
        }
        try {
            return service.setPackageDataCleared(pkgName);
        } catch (RemoteException e) {
            VLog.e(TAG, "setRestoreIgnoreWaitSp couldn't connect!");
            return false;
        }
    }

    public boolean isPackageDataCleared(String pkg) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "isPackageDataCleared onError, Service == null");
            return false;
        }
        try {
            boolean result = service.isPackageDataCleared(pkg);
            return result;
        } catch (RemoteException e) {
            VLog.e(TAG, "isPackageDataCleared couldn't connect!");
            return false;
        }
    }

    public boolean setParallelBackupEnable(boolean enable) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setParallelBackupEnable onError, Service == null");
            return false;
        }
        try {
            return service.setParallelBackupEnable(enable);
        } catch (RemoteException e) {
            VLog.e(TAG, "setParallelBackupEnable couldn't connect!");
            return false;
        }
    }

    public boolean isParallelBackupEnabled() {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "isParallelBackupEnabled onError, Service == null");
            return false;
        }
        try {
            boolean result = service.isParallelBackupEnabled();
            return result;
        } catch (RemoteException e) {
            VLog.e(TAG, "isParallelBackupEnabled couldn't connect!");
            return false;
        }
    }

    public boolean setFileFilterFlag(int flag) {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setFileFilterFlag onError, Service == null");
            return false;
        }
        try {
            return service.setFileFilterFlag(flag);
        } catch (RemoteException e) {
            VLog.e(TAG, "setFileFilterFlag couldn't connect!");
            return false;
        }
    }

    public int getFileFilterFlag() {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getFileFilterFlag onError, Service == null");
            return 0;
        }
        try {
            int result = service.getFileFilterFlag();
            return result;
        } catch (RemoteException e) {
            VLog.e(TAG, "getFileFilterFlag couldn't connect!");
            return 0;
        }
    }

    public boolean isDataDataFileFilterEnable() {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "isDataDataFileFilterEnable onError, Service == null");
            return false;
        }
        try {
            boolean result = service.isDataDataFileFilterEnable();
            return result;
        } catch (RemoteException e) {
            VLog.e(TAG, "isDataDataFileFilterEnable couldn't connect!");
            return false;
        }
    }

    public boolean isAndroidDataFileFilterEnable() {
        IVivoBackupManager service = getService();
        if (service == null) {
            VLog.e(TAG, "isAndroidDataFileFilterEnable onError, Service == null");
            return false;
        }
        try {
            boolean result = service.isAndroidDataFileFilterEnable();
            return result;
        } catch (RemoteException e) {
            VLog.e(TAG, "isAndroidDataFileFilterEnable couldn't connect!");
            return false;
        }
    }
}
