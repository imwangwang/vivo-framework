package com.vivo.framework.nightpearl;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface INightPearlManager extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.framework.nightpearl.INightPearlManager";

    boolean isNightPearlShowing() throws RemoteException;

    void onBacklightStateChanged(int i, int i2) throws RemoteException;

    void onDrawFinished() throws RemoteException;

    void onShowOff(int i) throws RemoteException;

    boolean test() throws RemoteException;

    public static class Default implements INightPearlManager {
        @Override // com.vivo.framework.nightpearl.INightPearlManager
        public boolean test() throws RemoteException {
            return false;
        }

        @Override // com.vivo.framework.nightpearl.INightPearlManager
        public void onBacklightStateChanged(int state, int brightness) throws RemoteException {
        }

        @Override // com.vivo.framework.nightpearl.INightPearlManager
        public void onShowOff(int reason) throws RemoteException {
        }

        @Override // com.vivo.framework.nightpearl.INightPearlManager
        public boolean isNightPearlShowing() throws RemoteException {
            return false;
        }

        @Override // com.vivo.framework.nightpearl.INightPearlManager
        public void onDrawFinished() throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements INightPearlManager {
        static final int TRANSACTION_isNightPearlShowing = 4;
        static final int TRANSACTION_onBacklightStateChanged = 2;
        static final int TRANSACTION_onDrawFinished = 5;
        static final int TRANSACTION_onShowOff = 3;
        static final int TRANSACTION_test = 1;

        public Stub() {
            attachInterface(this, INightPearlManager.DESCRIPTOR);
        }

        public static INightPearlManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(INightPearlManager.DESCRIPTOR);
            if (iin != null && (iin instanceof INightPearlManager)) {
                return (INightPearlManager) iin;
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
                data.enforceInterface(INightPearlManager.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(INightPearlManager.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    boolean _result = test();
                    reply.writeNoException();
                    reply.writeBoolean(_result);
                    return true;
                case 2:
                    int _arg0 = data.readInt();
                    int _arg1 = data.readInt();
                    data.enforceNoDataAvail();
                    onBacklightStateChanged(_arg0, _arg1);
                    reply.writeNoException();
                    return true;
                case 3:
                    int _arg02 = data.readInt();
                    data.enforceNoDataAvail();
                    onShowOff(_arg02);
                    reply.writeNoException();
                    return true;
                case 4:
                    boolean _result2 = isNightPearlShowing();
                    reply.writeNoException();
                    reply.writeBoolean(_result2);
                    return true;
                case 5:
                    onDrawFinished();
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements INightPearlManager {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return INightPearlManager.DESCRIPTOR;
            }

            @Override // com.vivo.framework.nightpearl.INightPearlManager
            public boolean test() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(INightPearlManager.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.nightpearl.INightPearlManager
            public void onBacklightStateChanged(int state, int brightness) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(INightPearlManager.DESCRIPTOR);
                    _data.writeInt(state);
                    _data.writeInt(brightness);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.nightpearl.INightPearlManager
            public void onShowOff(int reason) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(INightPearlManager.DESCRIPTOR);
                    _data.writeInt(reason);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.nightpearl.INightPearlManager
            public boolean isNightPearlShowing() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(INightPearlManager.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.nightpearl.INightPearlManager
            public void onDrawFinished() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(INightPearlManager.DESCRIPTOR);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
