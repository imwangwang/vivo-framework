package com.vivo.aod;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IAodListener extends IInterface {
    public static final int AOD_READY = 1;
    public static final int AOD_STATE = 2;
    public static final String DESCRIPTOR = "com.vivo.aod.IAodListener";

    void onChanged(int i, String str) throws RemoteException;

    public static class Default implements IAodListener {
        @Override // com.vivo.aod.IAodListener
        public void onChanged(int type, String data) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IAodListener {
        static final int TRANSACTION_onChanged = 1;

        public Stub() {
            attachInterface(this, IAodListener.DESCRIPTOR);
        }

        public static IAodListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IAodListener.DESCRIPTOR);
            if (iin != null && (iin instanceof IAodListener)) {
                return (IAodListener) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(IAodListener.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IAodListener.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    String _arg1 = data.readString();
                    data.enforceNoDataAvail();
                    onChanged(_arg0, _arg1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IAodListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IAodListener.DESCRIPTOR;
            }

            @Override // com.vivo.aod.IAodListener
            public void onChanged(int type, String data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAodListener.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeString(data);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
