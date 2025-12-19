package com.vivo.aiengine.aiengineserver;

import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/* compiled from: AIEngineServerNative.java */
/* loaded from: classes.dex */
class AIEngineServerProxy implements IAIEngineServer {
    private final IBinder mRemote;

    AIEngineServerProxy(IBinder remote) {
        this.mRemote = remote;
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this.mRemote;
    }

    @Override // com.vivo.aiengine.aiengineserver.IAIEngineServer
    public void transfer(int dataType, Bundle data) throws RemoteException {
        Parcel _data = Parcel.obtain();
        try {
            _data.writeInterfaceToken(IAIEngineServer.DESCRIPTOR);
            _data.writeInt(dataType);
            if (data != null) {
                _data.writeInt(1);
                data.writeToParcel(_data, 0);
            } else {
                _data.writeInt(0);
            }
            this.mRemote.transact(1, _data, null, 1);
        } finally {
            _data.recycle();
        }
    }
}
