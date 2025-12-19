package com.vivo.statistics.sdk;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public class GatherProxy implements IGather {
    private IBinder mRemote;

    public GatherProxy(IBinder remote) {
        this.mRemote = remote;
    }

    public static IGather asInterface(IBinder obj) {
        if (obj == null) {
            return null;
        }
        IGather in = (IGather) obj.queryLocalInterface(IGather.DESCRIPTOR);
        if (in != null) {
            return in;
        }
        return new GatherProxy(obj);
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this.mRemote;
    }

    public String getInterfaceDescriptor() {
        return IGather.DESCRIPTOR;
    }

    @Override // com.vivo.statistics.sdk.IGather
    public void gather(String tag, ArgPack argPack) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeString(tag);
            argPack.writeToParcel(data, 0);
            this.mRemote.transact(1, data, reply, 1);
            reply.readException();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    @Override // com.vivo.statistics.sdk.IGather
    public void gathers(String[] tags, ArgPack[] argPacks) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeStringArray(tags);
            ArgPack.writeArgArray(argPacks, data);
            this.mRemote.transact(2, data, reply, 1);
            reply.readException();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    @Override // com.vivo.statistics.sdk.IGather
    public void beginGather(String tag, ArgPack argPack) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeString(tag);
            argPack.writeToParcel(data, 0);
            this.mRemote.transact(3, data, reply, 1);
            reply.readException();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    @Override // com.vivo.statistics.sdk.IGather
    public void endGather(String tag, ArgPack argPack) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeString(tag);
            argPack.writeToParcel(data, 0);
            this.mRemote.transact(4, data, reply, 1);
            reply.readException();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }
}
