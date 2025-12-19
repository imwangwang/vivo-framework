package android.app.backup;

import vivo.app.VivoFrameworkFactory;
import vivo.app.backup.AbsVivoBackupManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoBackupFrameworkCommonUtil {
    public static final String COMMON_TAG = "VIVO_BACKUP_";
    public static final String TAG = "VIVO_BACKUP_VivoBackupFrameworkCommonUtil";
    public static final String VIVO_BACKUP_MANAGED_EXTERNAL_TREE_TOKEN = "e_a";

    public static AbsVivoBackupManager getVivoBackupManager() {
        VivoFrameworkFactory frameworkFactoryImpl = VivoFrameworkFactory.getFrameworkFactoryImpl();
        if (frameworkFactoryImpl == null) {
            VSlog.e(TAG, "Fatal error: getFrameworkFactoryImpl = null");
            return null;
        }
        AbsVivoBackupManager vivoBackupManager = frameworkFactoryImpl.getVivoBackupManager();
        if (vivoBackupManager == null) {
            VSlog.e(TAG, "Fatal error: getVivoBackupManager = null");
            return null;
        }
        return vivoBackupManager;
    }
}
