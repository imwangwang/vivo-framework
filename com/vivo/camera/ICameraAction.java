package com.vivo.camera;

import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface ICameraAction extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.camera.ICameraAction";

    void actionNotify(Intent intent) throws RemoteException;

    public static class Default implements ICameraAction {
        @Override // com.vivo.camera.ICameraAction
        public void actionNotify(Intent intent) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements ICameraAction {
        static final int TRANSACTION_actionNotify = 1;

        public Stub() {
            attachInterface(this, ICameraAction.DESCRIPTOR);
        }

        public static ICameraAction asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(ICameraAction.DESCRIPTOR);
            if (iin != null && (iin instanceof ICameraAction)) {
                return (ICameraAction) iin;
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
                data.enforceInterface(ICameraAction.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(ICameraAction.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    Intent _arg0 = (Intent) data.readTypedObject(Intent.CREATOR);
                    data.enforceNoDataAvail();
                    actionNotify(_arg0);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements ICameraAction {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return ICameraAction.DESCRIPTOR;
            }

            @Override // com.vivo.camera.ICameraAction
            public void actionNotify(Intent intent) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(ICameraAction.DESCRIPTOR);
                    _data.writeTypedObject(intent, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
