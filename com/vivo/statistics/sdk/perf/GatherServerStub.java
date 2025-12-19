package com.vivo.statistics.sdk.perf;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.statistics.sdk.ArgPack;

/* loaded from: classes.dex */
public abstract class GatherServerStub extends Binder implements IGatherServer {
    public GatherServerStub() {
        attachInterface(this, IIGatherServer.DESCRIPTOR);
    }

    public static IGatherServer asInterface(IBinder obj) {
        if (obj == null) {
            return null;
        }
        IInterface local = obj.queryLocalInterface(IIGatherServer.DESCRIPTOR);
        if (local instanceof IGatherServer) {
            return (IGatherServer) local;
        }
        return new GatherServerProxy(obj);
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this;
    }

    @Override // android.os.Binder
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        switch (code) {
            case 1:
                int version = getDataCenterVersionCode();
                reply.writeNoException();
                reply.writeInt(version);
                return true;
            case 2:
                data.enforceInterface(IIGatherServer.DESCRIPTOR);
                String tag = data.readString();
                int dataVer = data.readInt();
                int serialno = data.readInt();
                ArgPack argPack = ArgPack.CREATOR.createFromParcel(data);
                report(tag, dataVer, serialno, argPack);
                return true;
            case 1598968902:
                reply.writeString(IIGatherServer.DESCRIPTOR);
                return true;
            default:
                return super.onTransact(code, data, reply, flags);
        }
    }
}
