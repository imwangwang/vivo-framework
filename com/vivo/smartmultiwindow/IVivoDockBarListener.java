package com.vivo.smartmultiwindow;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoDockBarListener extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.smartmultiwindow.IVivoDockBarListener";

    void onDraggingStatusChanged(int i) throws RemoteException;

    public static class Default implements IVivoDockBarListener {
        @Override // com.vivo.smartmultiwindow.IVivoDockBarListener
        public void onDraggingStatusChanged(int statusCode) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoDockBarListener {
        static final int TRANSACTION_onDraggingStatusChanged = 1;

        public Stub() {
            attachInterface(this, IVivoDockBarListener.DESCRIPTOR);
        }

        public static IVivoDockBarListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoDockBarListener.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoDockBarListener)) {
                return (IVivoDockBarListener) iin;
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
                data.enforceInterface(IVivoDockBarListener.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoDockBarListener.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    onDraggingStatusChanged(_arg0);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoDockBarListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoDockBarListener.DESCRIPTOR;
            }

            @Override // com.vivo.smartmultiwindow.IVivoDockBarListener
            public void onDraggingStatusChanged(int statusCode) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoDockBarListener.DESCRIPTOR);
                    _data.writeInt(statusCode);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
