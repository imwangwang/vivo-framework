package android.app.backup;

import android.os.Environment;
import android.os.Process;
import java.io.File;
import java.io.IOException;
import vivo.app.backup.AbsVivoBackupManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoFullBackupImpl implements IVivoFullBackup {
    private static final String TAG = "VIVO_BACKUP_VivoFullBackupImpl";
    private File VIVO_BACKUP_EXTERNAL_DIR;

    public boolean isRunningFromVivoBackupByPkg(String pkg) {
        int fd;
        AbsVivoBackupManager vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager();
        if (vivoBackupManager != null && (fd = vivoBackupManager.getFdByPkg(pkg)) != -1) {
            VSlog.d(TAG, "isRunningFromVivoBackupByPkg fd = " + fd + ", pkg = " + pkg);
            return vivoBackupManager.isRunningFromVivoBackup(fd);
        }
        return false;
    }

    public String getVivoBackupExternalDir() {
        if (this.VIVO_BACKUP_EXTERNAL_DIR == null) {
            return null;
        }
        try {
            return this.VIVO_BACKUP_EXTERNAL_DIR.getCanonicalPath();
        } catch (IOException e) {
            VSlog.d(TAG, "getVivoBackupExternalDir fail: ", e);
            return null;
        }
    }

    public void setVivoBackupExternalDir(String pkg) {
        if (Process.myUid() != 1000) {
            File[] edadDirs = Environment.buildExternalStorageAppDataDirs(pkg);
            if (edadDirs != null && edadDirs.length > 0) {
                this.VIVO_BACKUP_EXTERNAL_DIR = edadDirs[0];
                return;
            } else {
                this.VIVO_BACKUP_EXTERNAL_DIR = null;
                return;
            }
        }
        this.VIVO_BACKUP_EXTERNAL_DIR = null;
    }

    public String getTreeToken() {
        return VivoBackupFrameworkCommonUtil.VIVO_BACKUP_MANAGED_EXTERNAL_TREE_TOKEN;
    }
}
