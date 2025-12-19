package com.vivo.statistics.sdk.perf;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
class GatherServerBinderMgr {
    private static final long MAX_CHECK_DELAY = 5000;
    private boolean mDeathListening;
    private long mFirstCheckTime;
    private boolean mHasChecked;
    private final DeathListener mLinster;
    private volatile IGatherServer mRemote;

    private static final class Instance {
        public static final GatherServerBinderMgr INSTANCE = new GatherServerBinderMgr();

        private Instance() {
        }
    }

    public static GatherServerBinderMgr getInstance() {
        return Instance.INSTANCE;
    }

    public IPerfGatherServer getPerfGatherServer() {
        if (this.mRemote != null) {
            return this.mRemote;
        }
        return getService();
    }

    private IGatherServer getService() {
        if (this.mHasChecked && this.mRemote == null) {
            return null;
        }
        if (this.mFirstCheckTime == 0) {
            this.mFirstCheckTime = SystemClock.uptimeMillis();
        }
        IBinder b = ServiceManager.checkService(IIGatherServer.SERVICE_NAME);
        if (b != null) {
            this.mHasChecked = true;
            leakToDeathIfNeed(b);
            this.mRemote = GatherServerStub.asInterface(b);
        } else {
            VLog.w(PerfDataReporter.TAG, "Can not get data_gather_server");
            if (SystemClock.uptimeMillis() - this.mFirstCheckTime > 5000) {
                this.mHasChecked = true;
                VLog.e(PerfDataReporter.TAG, "We've tried checking data_gather_server for 5000ms.");
            }
        }
        return this.mRemote;
    }

    private void leakToDeathIfNeed(IBinder binder) {
        synchronized (this) {
            if (!this.mDeathListening) {
                this.mDeathListening = true;
                try {
                    binder.linkToDeath(this.mLinster, 0);
                } catch (RemoteException e) {
                    e.printStackTrace();
                    this.mDeathListening = false;
                }
            }
        }
    }

    private class DeathListener implements IBinder.DeathRecipient {
        private DeathListener() {
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            VLog.e(PerfDataReporter.TAG, "Data Gather Server has died");
            synchronized (GatherServerBinderMgr.this) {
                GatherServerBinderMgr.this.mDeathListening = false;
                GatherServerBinderMgr.this.mRemote = null;
                GatherServerBinderMgr.this.mHasChecked = false;
                GatherServerBinderMgr.this.mFirstCheckTime = 0L;
            }
        }
    }

    private GatherServerBinderMgr() {
        this.mDeathListening = false;
        this.mFirstCheckTime = 0L;
        this.mHasChecked = false;
        this.mLinster = new DeathListener();
    }
}
