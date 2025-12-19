package com.vivo.framework.nightpearl;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import com.vivo.framework.nightpearl.INightPearlManager;
import vivo.app.nightpearl.AbsNightPearlManager;

/* loaded from: classes.dex */
public final class NightPearlManager extends AbsNightPearlManager {
    private static final String TAG = NightPearlManager.class.getSimpleName();
    private static NightPearlManager mNightPearlManager;
    private INightPearlManager mService;

    private NightPearlManager() {
        checkService();
    }

    public static NightPearlManager getInstance() {
        if (mNightPearlManager == null) {
            mNightPearlManager = new NightPearlManager();
        }
        return mNightPearlManager;
    }

    private INightPearlManager checkService() {
        IBinder b = ServiceManager.checkService("night_pearl_service");
        this.mService = INightPearlManager.Stub.asInterface(b);
        return this.mService;
    }

    public void onBacklightStateChanged(int state, int brightness) {
        checkService();
        if (this.mService != null) {
            try {
                this.mService.onBacklightStateChanged(state, brightness);
                return;
            } catch (RemoteException e) {
                VLog.e(TAG, "onBacklightStateChanged :", e);
                return;
            }
        }
        VLog.e(TAG, "onBacklightStateChanged mService is null.");
    }

    public void onShowOff(int reason) {
        checkService();
        if (this.mService != null) {
            try {
                this.mService.onShowOff(reason);
                return;
            } catch (RemoteException e) {
                VLog.e(TAG, "onShowOff :", e);
                return;
            }
        }
        VLog.e(TAG, "onShowOff mService is null.");
    }

    public boolean isNightPearlShowing() {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.isNightPearlShowing();
            } catch (RemoteException e) {
                VLog.e(TAG, "isNightPearlShowing :", e);
                return false;
            }
        }
        VLog.e(TAG, "isNightPearlShowing mService is null.");
        return false;
    }

    public void onDrawFinished() {
        checkService();
        if (this.mService != null) {
            try {
                this.mService.onDrawFinished();
                return;
            } catch (RemoteException e) {
                VLog.e(TAG, "onDrawFinished :", e);
                return;
            }
        }
        VLog.e(TAG, "onDrawFinished mService is null.");
    }

    public void linkToDeath(IBinder.DeathRecipient deathRecipient, int flags) throws RemoteException {
        try {
            checkService();
            if (this.mService != null) {
                this.mService.asBinder().linkToDeath(deathRecipient, flags);
            }
        } catch (RemoteException e) {
            VLog.d(TAG, "linkToDeath RemoteException");
        }
    }

    public boolean unlinkToDeath(IBinder.DeathRecipient deathRecipient, int flags) {
        checkService();
        if (this.mService != null) {
            return this.mService.asBinder().unlinkToDeath(deathRecipient, flags);
        }
        return false;
    }
}
