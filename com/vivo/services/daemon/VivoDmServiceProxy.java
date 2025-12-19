package com.vivo.services.daemon;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public class VivoDmServiceProxy implements IVivoDmService {
    private IBinder mRemote;

    public static VivoDmServiceProxy asInterface(IBinder obj) {
        if (obj == null) {
            return null;
        }
        VivoDmServiceProxy in = (VivoDmServiceProxy) obj.queryLocalInterface(IVivoDmService.descriptor);
        if (in != null) {
            return in;
        }
        return new VivoDmServiceProxy(obj);
    }

    public VivoDmServiceProxy(IBinder remote) {
        this.mRemote = remote;
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this.mRemote;
    }

    @Override // com.vivo.services.daemon.IVivoDmService
    public int runShell(String shell) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        data.writeInterfaceToken(IVivoDmService.descriptor);
        data.writeString(shell);
        this.mRemote.transact(1, data, reply, 0);
        int ret = reply.readInt();
        reply.recycle();
        data.recycle();
        return ret;
    }

    @Override // com.vivo.services.daemon.IVivoDmService
    public String runShellWithResult(String shell) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        data.writeInterfaceToken(IVivoDmService.descriptor);
        data.writeString(shell);
        this.mRemote.transact(3, data, reply, 0);
        String ret = reply.readString();
        reply.recycle();
        data.recycle();
        return ret;
    }

    @Override // com.vivo.services.daemon.IVivoDmService
    public int runShellFile(String path) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        data.writeInterfaceToken(IVivoDmService.descriptor);
        data.writeString(path);
        this.mRemote.transact(2, data, reply, 0);
        int ret = reply.readInt();
        reply.recycle();
        data.recycle();
        return ret;
    }

    @Override // com.vivo.services.daemon.IVivoDmService
    public int collectSystemInfo(String type) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        data.writeInterfaceToken(IVivoDmService.descriptor);
        data.writeString(type);
        this.mRemote.transact(4, data, reply, 1);
        int ret = reply.readInt();
        reply.recycle();
        data.recycle();
        return ret;
    }
}
