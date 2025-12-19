package com.vivo.aiengine.aiengineserver;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public abstract class AIEngineServerNative extends Binder implements IAIEngineServer {
    public AIEngineServerNative() {
        attachInterface(this, IAIEngineServer.DESCRIPTOR);
    }

    public static IAIEngineServer asInterface(IBinder obj) {
        if (obj == null) {
            return null;
        }
        IInterface iin = obj.queryLocalInterface(IAIEngineServer.DESCRIPTOR);
        if (iin instanceof IAIEngineServer) {
            return (IAIEngineServer) iin;
        }
        return new AIEngineServerProxy(obj);
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this;
    }

    @Override // android.os.Binder
    public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        Bundle _arg1;
        switch (code) {
            case 1:
                data.enforceInterface(IAIEngineServer.DESCRIPTOR);
                int _arg0 = data.readInt();
                if (data.readInt() != 0) {
                    _arg1 = (Bundle) Bundle.CREATOR.createFromParcel(data);
                } else {
                    _arg1 = null;
                }
                transfer(_arg0, _arg1);
                return true;
            case 1598968902:
                reply.writeString(IAIEngineServer.DESCRIPTOR);
                return true;
            default:
                return super.onTransact(code, data, reply, flags);
        }
    }
}
