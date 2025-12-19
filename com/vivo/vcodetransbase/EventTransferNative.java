package com.vivo.vcodetransbase;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.vcodetransbase.ashmem.ASharedMemoryCompat;
import java.util.Map;

/* loaded from: classes.dex */
public abstract class EventTransferNative extends Binder implements IEventTransfer {
    public static IEventTransfer asInterface(IBinder obj) {
        if (obj == null) {
            return null;
        }
        IInterface iin = obj.queryLocalInterface(IEventTransfer.DESCRIPTOR);
        if (iin instanceof IEventTransfer) {
            return (IEventTransfer) iin;
        }
        return new EventTransferProxy(obj);
    }

    public EventTransferNative() {
        attachInterface(this, IEventTransfer.DESCRIPTOR);
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this;
    }

    @Override // android.os.Binder
    public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        switch (code) {
            case 1:
                data.enforceInterface(IEventTransfer.DESCRIPTOR);
                String _arg0 = data.readString();
                String _arg1 = data.readString();
                long _arg2 = data.readLong();
                long _arg3 = data.readLong();
                Map _arg4 = data.readHashMap(getClass().getClassLoader());
                singleEvent(_arg0, _arg1, _arg2, _arg3, _arg4);
                return true;
            case 2:
                data.enforceInterface(IEventTransfer.DESCRIPTOR);
                String _arg02 = data.readString();
                String _arg12 = data.readString();
                ClassLoader cl = getClass().getClassLoader();
                Map _arg22 = data.readHashMap(cl);
                Map _arg32 = data.readHashMap(cl);
                traceEvent(_arg02, _arg12, _arg22, _arg32);
                return true;
            case 3:
                data.enforceInterface(IEventTransfer.DESCRIPTOR);
                String _arg03 = data.readString();
                String _arg13 = data.readString();
                String _arg23 = data.readString();
                int _arg42 = data.readInt();
                byte[] _arg33 = data.createByteArray();
                dataEvent(_arg03, _arg13, _arg23, _arg33, _arg42);
                return true;
            case 4:
                data.enforceInterface(IEventTransfer.DESCRIPTOR);
                String _arg04 = data.readString();
                String _arg14 = data.readString();
                String _arg24 = data.readString();
                simpleEvent(_arg04, _arg14, _arg24);
                return true;
            case 5:
                data.enforceInterface(IEventTransfer.DESCRIPTOR);
                String _arg05 = data.readString();
                String _arg15 = data.readString();
                Map _arg34 = data.readHashMap(getClass().getClassLoader());
                dispatchEvent(_arg05, _arg15, _arg34);
                return true;
            case 6:
                data.enforceInterface(IEventTransfer.DESCRIPTOR);
                String _arg06 = data.readString();
                String _arg16 = data.readString();
                String _arg25 = data.readString();
                ASharedMemoryCompat asm = ASharedMemoryCompat.CREATOR.createFromParcel(data);
                byte[] _arg35 = asm.getData();
                int _arg43 = _arg35 != null ? _arg35.length : 0;
                dataEventAShMem(_arg06, _arg16, _arg25, _arg35, _arg43);
                return true;
            case 101:
                data.enforceInterface(IEventTransfer.DESCRIPTOR);
                Bundle _arg07 = null;
                if (data.readInt() != 0) {
                    _arg07 = (Bundle) Bundle.CREATOR.createFromParcel(data);
                }
                traceActivityState(_arg07);
                return true;
            case 1598968902:
                reply.writeString(IEventTransfer.DESCRIPTOR);
                return true;
            default:
                return super.onTransact(code, data, reply, flags);
        }
    }
}
