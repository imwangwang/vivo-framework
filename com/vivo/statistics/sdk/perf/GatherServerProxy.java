package com.vivo.statistics.sdk.perf;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.statistics.sdk.ArgPack;

/* loaded from: classes.dex */
class GatherServerProxy implements IGatherServer {
    private final IBinder mRemote;

    public GatherServerProxy(IBinder remote) {
        this.mRemote = remote;
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return null;
    }

    @Override // com.vivo.statistics.sdk.perf.IPerfGatherServer
    public int getDataCenterVersionCode() throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            this.mRemote.transact(1, data, reply, 0);
            reply.readException();
            int version = reply.readInt();
            return version;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    @Override // com.vivo.statistics.sdk.perf.IPerfGatherServer
    public void report(String tag, int dataVer, int serialno, ArgPack argPack) throws RemoteException {
        Parcel data = Parcel.obtain();
        try {
            data.writeInterfaceToken(IIGatherServer.DESCRIPTOR);
            data.writeString(tag);
            data.writeInt(dataVer);
            data.writeInt(serialno);
            argPack.writeToParcel(data, 0);
            this.mRemote.transact(2, data, null, 1);
        } finally {
            data.recycle();
        }
    }
}
