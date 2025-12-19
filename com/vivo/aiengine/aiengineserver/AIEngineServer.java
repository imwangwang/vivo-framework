package com.vivo.aiengine.aiengineserver;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class AIEngineServer {
    public static final int DATA_TYPE_ACTIVITY_STATE = 1;
    public static final int DATA_TYPE_WINDOWING_MODE = 2;
    private static final String TAG = "AIEngineServer";
    public static final int VERSION = 1;
    private final IBinder.DeathRecipient mDeathRecipient;
    private final Object mLock;
    private IBinder mServer;

    private AIEngineServer() {
        this.mLock = new Object();
        this.mDeathRecipient = new IBinder.DeathRecipient() { // from class: com.vivo.aiengine.aiengineserver.AIEngineServer.1
            @Override // android.os.IBinder.DeathRecipient
            public void binderDied() {
                synchronized (AIEngineServer.this.mLock) {
                    if (AIEngineServer.this.mServer != null) {
                        AIEngineServer.this.mServer.unlinkToDeath(this, 0);
                        AIEngineServer.this.mServer = null;
                    }
                }
            }
        };
    }

    public void transfer(int dataType, Bundle data) {
        IAIEngineServer service = getService();
        if (service == null) {
            return;
        }
        try {
            service.transfer(dataType, data);
        } catch (RemoteException e) {
            VLog.e(TAG, "transfer", e);
        }
    }

    private IAIEngineServer getService() {
        synchronized (this.mLock) {
            if (this.mServer == null) {
                this.mServer = ServiceManager.checkService(IAIEngineServer.AIENGINE_SERVER);
                if (this.mServer == null) {
                    VLog.e(TAG, "aiengine_servernot found, maybe crash or upgrading");
                    return null;
                }
                try {
                    this.mServer.linkToDeath(this.mDeathRecipient, 0);
                } catch (RemoteException e) {
                }
            }
            return AIEngineServerNative.asInterface(this.mServer);
        }
    }

    public static AIEngineServer getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {
        private static final AIEngineServer INSTANCE = new AIEngineServer();

        private Holder() {
        }
    }
}
