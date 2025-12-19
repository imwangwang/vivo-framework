package com.vivo.aiengine.aiengineserver;

import android.os.Bundle;
import android.os.IInterface;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IAIEngineServer extends IInterface {
    public static final String AIENGINE_SERVER = "aiengine_server";
    public static final String DESCRIPTOR = "com.vivo.aiengine.aiengineserver.IAIEngineServer";
    public static final int TRANSACTION_transfer = 1;

    void transfer(int i, Bundle bundle) throws RemoteException;
}
