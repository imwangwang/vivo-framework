package com.vivo.daemonService.vivoSoter;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import com.vivo.common.utils.VLog;
import com.vivo.daemonService.vivoSoter.ISimauthService;

/* loaded from: classes.dex */
public class SimauthSdkWrapper {
    protected static final int DEFAULT_BLOCK_TIME = 2000;
    public static final int SERVICE_ERROR = -1000;
    private static final String TAG = "SimauthSdkWrapper";
    private Context mContext;
    protected ISimauthService mSimauthService;
    private boolean connected = false;
    private final Object lock = new Object();
    SyncJob syncJob = new SyncJob();
    private IBinder.DeathRecipient mDeathRecipient = new IBinder.DeathRecipient() { // from class: com.vivo.daemonService.vivoSoter.SimauthSdkWrapper.1
        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            if (SimauthSdkWrapper.this.mSimauthService == null) {
                return;
            }
            SimauthSdkWrapper.this.mSimauthService.asBinder().unlinkToDeath(SimauthSdkWrapper.this.mDeathRecipient, 0);
            SimauthSdkWrapper.this.mSimauthService = null;
            SimauthSdkWrapper.this.bindService(SimauthSdkWrapper.this.mContext);
        }
    };
    private ServiceConnection mServiceConnection = new ServiceConnection() { // from class: com.vivo.daemonService.vivoSoter.SimauthSdkWrapper.2
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName className, IBinder service) throws RemoteException {
            VLog.i(SimauthSdkWrapper.TAG, "onServiceConnected");
            synchronized (SimauthSdkWrapper.this.lock) {
                SimauthSdkWrapper.this.connected = true;
                SimauthSdkWrapper.this.lock.notifyAll();
            }
            try {
                service.linkToDeath(SimauthSdkWrapper.this.mDeathRecipient, 0);
                SimauthSdkWrapper.this.mSimauthService = ISimauthService.Stub.asInterface(service);
            } catch (RemoteException e) {
                VLog.e(SimauthSdkWrapper.TAG, "simauth: Binding deathRecipient is error - RemoteException" + e.toString());
            }
            VLog.i(SimauthSdkWrapper.TAG, "Binding is done - Service connected");
            SimauthSdkWrapper.this.syncJob.countDown();
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName className) {
            synchronized (SimauthSdkWrapper.this.lock) {
                SimauthSdkWrapper.this.connected = false;
                SimauthSdkWrapper.this.lock.notifyAll();
            }
            SimauthSdkWrapper.this.mSimauthService = null;
            SimauthSdkWrapper.this.syncJob.countDown();
            SimauthSdkWrapper.this.bindService(SimauthSdkWrapper.this.mContext);
        }
    };

    public SimauthSdkWrapper(Context context) {
        this.mContext = context;
        bindService(this.mContext);
    }

    public void bindServiceIfNeeded() throws InterruptedException {
        if (!this.connected) {
            this.syncJob.doAsSyncJob(2000L, new Runnable() { // from class: com.vivo.daemonService.vivoSoter.SimauthSdkWrapper.3
                @Override // java.lang.Runnable
                public void run() {
                    SimauthSdkWrapper.this.bindService(SimauthSdkWrapper.this.mContext);
                }
            });
        }
    }

    public void bindService(Context context) {
        Intent intent = new Intent();
        VLog.i(TAG, "bindService1");
        intent.setAction(ISimauthService.DESCRIPTOR);
        intent.setPackage("com.vivo.daemonService");
        context.bindService(intent, this.mServiceConnection, 1);
    }

    public void unbindService(Context context) {
    }

    public boolean isSuppportSoter() {
        VLog.i(TAG, "isSuppportSoter enter");
        return this.mSimauthService != null && this.connected;
    }

    public SimauthProcessResult simauthProcessCmd(int code, int dataLen, byte[] data) throws InterruptedException {
        VLog.i(TAG, "simauthProcessCmd enter");
        if (this.mContext == null) {
            VLog.w(TAG, "cq: context is null");
            return null;
        }
        bindServiceIfNeeded();
        if (this.mSimauthService == null) {
            VLog.w(TAG, "cq: mSimauthService is null");
            return null;
        }
        try {
            return this.mSimauthService.simauthProcessCmd(code, dataLen, data);
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }
}
