package com.vivo.statistics.sdk;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class GatherManager {
    public static final boolean DEBUG = false;
    public static final String TAG = "rms_statistics_GatherManager";
    private static GatherManager sInstance = null;
    private static IGather sIGather = null;
    private static DeathToDo sDeathToDo = new DeathToDo();

    private GatherManager() {
    }

    public static GatherManager getInstance() {
        if (sInstance == null) {
            sInstance = new GatherManager();
        }
        return sInstance;
    }

    public IGather getService() {
        synchronized (GatherManager.class) {
            if (sIGather != null) {
                return sIGather;
            }
            IBinder b = ServiceManager.checkService(IGather.SERVER_NAME);
            if (b == null) {
                return null;
            }
            try {
                b.linkToDeath(sDeathToDo, 0);
                sIGather = GatherProxy.asInterface(b);
            } catch (RemoteException e) {
            }
            return sIGather;
        }
    }

    public void gather(String tag, Object... args) {
        IGather service = getService();
        if (service == null) {
            return;
        }
        try {
            service.gather(tag, new ArgPack(args));
        } catch (RemoteException e) {
            VLog.e(TAG, "gather exception", e);
        }
    }

    public void gathers(String[] tags, ArgPack[] argPacks) {
        IGather service = getService();
        if (service == null) {
            return;
        }
        try {
            service.gathers(tags, argPacks);
        } catch (RemoteException e) {
            VLog.e(TAG, "gathers exception", e);
        }
    }

    public void beginGather(String tag, Object... args) {
        IGather service = getService();
        if (service == null) {
            return;
        }
        try {
            service.beginGather(tag, new ArgPack(args));
        } catch (RemoteException e) {
            VLog.e(TAG, "beginGather exception", e);
        }
    }

    public void endGather(String tag, Object... args) {
        IGather service = getService();
        if (service == null) {
            return;
        }
        try {
            service.endGather(tag, new ArgPack(args));
        } catch (RemoteException e) {
            VLog.e(TAG, "endGather exception", e);
        }
    }

    private static class DeathToDo implements IBinder.DeathRecipient {
        private DeathToDo() {
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            synchronized (GatherManager.class) {
                if (GatherManager.sIGather == null) {
                    return;
                }
                GatherManager.sIGather.asBinder().unlinkToDeath(GatherManager.sDeathToDo, 0);
                GatherManager.sIGather = null;
            }
        }
    }
}
