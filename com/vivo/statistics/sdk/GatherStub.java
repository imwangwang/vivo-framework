package com.vivo.statistics.sdk;

import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public abstract class GatherStub extends Binder implements IGather {
    public GatherStub() {
        attachInterface(this, IGather.DESCRIPTOR);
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
        return this;
    }

    @Override // android.os.Binder
    public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        switch (code) {
            case 1:
                String tag = data.readString();
                ArgPack argPack = ArgPack.CREATOR.createFromParcel(data);
                gather(tag, argPack);
                reply.writeNoException();
                return true;
            case 2:
                String[] tags = data.createStringArray();
                ArgPack[] argPacks = ArgPack.createArgArray(data);
                gathers(tags, argPacks);
                return true;
            case 3:
                String tag2 = data.readString();
                ArgPack honey = ArgPack.CREATOR.createFromParcel(data);
                beginGather(tag2, honey);
                return true;
            case 4:
                String tag3 = data.readString();
                ArgPack args = ArgPack.CREATOR.createFromParcel(data);
                endGather(tag3, args);
                return true;
            default:
                return super.onTransact(code, data, reply, flags);
        }
    }
}
