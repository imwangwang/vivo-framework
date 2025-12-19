package com.vivo.gamewatch.common;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class GameWatchManager {
    public static final String TAG = "GameWatchManager";
    private static final GameWatchManager sInstance = new GameWatchManager();
    private static IGameWatch sIGameWatch = null;
    private static DeathToDo sDeathToDo = new DeathToDo();

    private GameWatchManager() {
    }

    public static GameWatchManager getInstance() {
        return sInstance;
    }

    public IGameWatch getService() {
        synchronized (GameWatchManager.class) {
            if (sIGameWatch != null) {
                return sIGameWatch;
            }
            IBinder b = ServiceManager.checkService(IGameWatch.SERVER_NAME);
            if (b == null) {
                return null;
            }
            try {
                b.linkToDeath(sDeathToDo, 0);
                sIGameWatch = GameWatchProxy.asInterface(b);
            } catch (RemoteException e) {
                VLog.e(TAG, "getService exception", e);
            }
            return sIGameWatch;
        }
    }

    public void gather(String tag, Object... args) {
        IGameWatch service = getService();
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
        IGameWatch service = getService();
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
        IGameWatch service = getService();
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
        IGameWatch service = getService();
        if (service == null) {
            return;
        }
        try {
            service.endGather(tag, new ArgPack(args));
        } catch (RemoteException e) {
            VLog.e(TAG, "endGather exception", e);
        }
    }

    public Object[] execute(String tag, Object... args) {
        IGameWatch service = getService();
        if (service != null) {
            try {
                ArgPack argPack = service.execute(tag, new ArgPack(args));
                if (argPack != null) {
                    return argPack.getObjects();
                }
                return null;
            } catch (RemoteException e) {
                VLog.e(TAG, "execute exception", e);
                return null;
            }
        }
        return null;
    }

    private static class DeathToDo implements IBinder.DeathRecipient {
        private DeathToDo() {
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            synchronized (GameWatchManager.class) {
                VLog.i(GameWatchManager.TAG, "binderDied sIGameWatch = " + GameWatchManager.sIGameWatch);
                if (GameWatchManager.sIGameWatch == null) {
                    return;
                }
                GameWatchManager.sIGameWatch.asBinder().unlinkToDeath(GameWatchManager.sDeathToDo, 0);
                GameWatchManager.sIGameWatch = null;
            }
        }
    }
}
