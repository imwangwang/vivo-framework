package android.os.storage;

import android.os.Binder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.storage.IStorageManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoStorageManagerImpl implements IVivoStorageManager {
    static final String TAG = "VivoStorageManagerImpl";
    private static volatile IStorageManager sStorageManager = null;

    public int checkFileExists(String filePath) {
        int result = -1;
        if (sStorageManager == null) {
            sStorageManager = IStorageManager.Stub.asInterface(ServiceManager.getService("mount"));
        }
        if (sStorageManager == null) {
            VSlog.w(TAG, "sStorageManager is null.");
            return -1;
        }
        long token = Binder.clearCallingIdentity();
        try {
            try {
                result = sStorageManager.checkFileExists(filePath);
            } catch (RemoteException e) {
                VSlog.w(TAG, "catch remoteException in checkFileExists " + e.toString());
            }
            return result;
        } finally {
            Binder.restoreCallingIdentity(token);
        }
    }
}
