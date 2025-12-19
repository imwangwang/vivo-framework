package android.app;

import android.os.Bundle;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.android.internal.statusbar.IStatusBarService;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoStatusBarManagerImpl implements IVivoStatusBarManager {
    static final String TAG = "VivoStatusBarManagerImpl";
    private IStatusBarService mService;
    private StatusBarManager mStatusBarManager;

    public VivoStatusBarManagerImpl(StatusBarManager statusBarManager) {
        if (statusBarManager == null) {
            VLog.i(TAG, "container is " + statusBarManager);
        }
        this.mStatusBarManager = statusBarManager;
    }

    public void dummy() {
    }

    public void setStatusBarIconColor(boolean whiteStyle) {
        try {
            IStatusBarService svc = getService();
            if (svc != null) {
                svc.setStatusBarIconColor(whiteStyle);
            }
        } catch (RemoteException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void setSimcardFlow(String flow1, String flow2) {
        try {
            IStatusBarService svc = getService();
            if (svc != null) {
                svc.setSimcardFlow(flow1, flow2);
            }
        } catch (RemoteException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void setNetworkSpeed(String speed) {
        try {
            IStatusBarService svc = getService();
            if (svc != null) {
                svc.setNetworkSpeed(speed);
            }
        } catch (RemoteException ex) {
            throw new RuntimeException(ex);
        }
    }

    private synchronized IStatusBarService getService() {
        if (this.mService == null) {
            this.mService = IStatusBarService.Stub.asInterface(ServiceManager.getService("statusbar"));
            if (this.mService == null) {
                VLog.w("StatusBarManager", "warning: no STATUS_BAR_SERVICE");
            }
        }
        return this.mService;
    }

    public void setSimcardFlowExtension(Bundle flowBundle) {
        try {
            IStatusBarService svc = getService();
            if (svc != null) {
                svc.setSimcardFlowExtension(flowBundle);
            }
        } catch (RemoteException ex) {
            throw new RuntimeException(ex);
        }
    }
}
