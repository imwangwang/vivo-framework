package android.util;

import android.content.Context;
import com.vivo.framework.vperf.VivoPerfManager;
import vivo.app.VivoFrameworkFactory;
import vivo.app.vperf.AbsVivoPerfManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoApkSignatureVerifierImpl implements IVivoApkSignatureVerifier {
    private static final String TAG = "VivoApkSignatureVerifier";
    private static AbsVivoPerfManager sPerfBoost = null;
    private static boolean sIsPerfLockAcquired = false;

    public void verifyV1SignaturePerfBoost(boolean verifyFull) {
        if (sPerfBoost == null) {
            sPerfBoost = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoPerfManager((Context) null);
        }
        if (sPerfBoost != null && !sIsPerfLockAcquired && verifyFull) {
            sPerfBoost.perfHint(VivoPerfManager.VENDOR_HINT_PACKAGE_INSTALL_BOOST, (String) null, Integer.MAX_VALUE, -1);
            VSlog.d(TAG, "Perflock acquired for PackageInstall ");
            sIsPerfLockAcquired = true;
        }
    }

    public void verifyV1SignatureRelease() {
        if (sIsPerfLockAcquired && sPerfBoost != null) {
            sPerfBoost.perfLockRelease();
            sIsPerfLockAcquired = false;
            VSlog.d(TAG, "Perflock released for PackageInstall ");
        }
    }
}
