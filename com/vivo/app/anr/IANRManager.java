package com.vivo.app.anr;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IANRManager extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.app.anr.IANRManager";

    void requestDumpSelf(String str, boolean z) throws RemoteException;

    void setMonitorLevel(String str, int i) throws RemoteException;

    public static class Default implements IANRManager {
        @Override // com.vivo.app.anr.IANRManager
        public void requestDumpSelf(String packageName, boolean hasBinderCall) throws RemoteException {
        }

        @Override // com.vivo.app.anr.IANRManager
        public void setMonitorLevel(String packageName, int level) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IANRManager {
        static final int TRANSACTION_requestDumpSelf = 1;
        static final int TRANSACTION_setMonitorLevel = 2;

        public Stub() {
            attachInterface(this, IANRManager.DESCRIPTOR);
        }

        public static IANRManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IANRManager.DESCRIPTOR);
            if (iin != null && (iin instanceof IANRManager)) {
                return (IANRManager) iin;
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
                data.enforceInterface(IANRManager.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IANRManager.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    String _arg0 = data.readString();
                    boolean _arg1 = data.readBoolean();
                    data.enforceNoDataAvail();
                    requestDumpSelf(_arg0, _arg1);
                    reply.writeNoException();
                    return true;
                case 2:
                    String _arg02 = data.readString();
                    int _arg12 = data.readInt();
                    data.enforceNoDataAvail();
                    setMonitorLevel(_arg02, _arg12);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IANRManager {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IANRManager.DESCRIPTOR;
            }

            @Override // com.vivo.app.anr.IANRManager
            public void requestDumpSelf(String packageName, boolean hasBinderCall) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IANRManager.DESCRIPTOR);
                    _data.writeString(packageName);
                    _data.writeBoolean(hasBinderCall);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.app.anr.IANRManager
            public void setMonitorLevel(String packageName, int level) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IANRManager.DESCRIPTOR);
                    _data.writeString(packageName);
                    _data.writeInt(level);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
