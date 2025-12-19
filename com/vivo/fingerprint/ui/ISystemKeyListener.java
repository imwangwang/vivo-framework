package com.vivo.fingerprint.ui;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.view.KeyEvent;

/* loaded from: classes.dex */
public interface ISystemKeyListener extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.fingerprint.ui.ISystemKeyListener";
    public static final int VERSION = 1;

    void onKey(int i, KeyEvent keyEvent) throws RemoteException;

    public static class Default implements ISystemKeyListener {
        @Override // com.vivo.fingerprint.ui.ISystemKeyListener
        public void onKey(int action, KeyEvent event) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements ISystemKeyListener {
        static final int TRANSACTION_onKey = 1;

        public Stub() {
            attachInterface(this, ISystemKeyListener.DESCRIPTOR);
        }

        public static ISystemKeyListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(ISystemKeyListener.DESCRIPTOR);
            if (iin != null && (iin instanceof ISystemKeyListener)) {
                return (ISystemKeyListener) iin;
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
                data.enforceInterface(ISystemKeyListener.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(ISystemKeyListener.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    KeyEvent _arg1 = (KeyEvent) data.readTypedObject(KeyEvent.CREATOR);
                    data.enforceNoDataAvail();
                    onKey(_arg0, _arg1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements ISystemKeyListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return ISystemKeyListener.DESCRIPTOR;
            }

            @Override // com.vivo.fingerprint.ui.ISystemKeyListener
            public void onKey(int action, KeyEvent event) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(ISystemKeyListener.DESCRIPTOR);
                    _data.writeInt(action);
                    _data.writeTypedObject(event, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
