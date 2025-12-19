package com.vivo.gamewatch.common;

import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public abstract class GameWatchStub extends Binder implements IGameWatch {
    public GameWatchStub() {
        attachInterface(this, IGameWatch.DESCRIPTOR);
    }

    public static IGameWatch asInterface(IBinder obj) {
        if (obj == null) {
            return null;
        }
        IGameWatch in = (IGameWatch) obj.queryLocalInterface(IGameWatch.DESCRIPTOR);
        if (in != null) {
            return in;
        }
        return new GameWatchProxy(obj);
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
            case 5:
                String tag4 = data.readString();
                ArgPack args2 = ArgPack.CREATOR.createFromParcel(data);
                ArgPack ret = execute(tag4, args2);
                if (ret != null) {
                    ret.writeToParcel(reply, 0);
                }
                return true;
            default:
                return super.onTransact(code, data, reply, flags);
        }
    }
}
