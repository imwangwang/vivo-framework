package com.vivo.game;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IGameManagerCallback extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.game.IGameManagerCallback";

    void onMEMCEnabled(int i, int i2) throws RemoteException;

    void onMEMCInfo(String str, String str2) throws RemoteException;

    void onVAAEnabled(int i, int i2) throws RemoteException;

    void onVSREnabled(int i, int i2) throws RemoteException;

    public static class Default implements IGameManagerCallback {
        @Override // com.vivo.game.IGameManagerCallback
        public void onVSREnabled(int enabled, int type) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManagerCallback
        public void onMEMCEnabled(int enabled, int type) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManagerCallback
        public void onMEMCInfo(String key, String value) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManagerCallback
        public void onVAAEnabled(int enabled, int type) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IGameManagerCallback {
        static final int TRANSACTION_onMEMCEnabled = 2;
        static final int TRANSACTION_onMEMCInfo = 3;
        static final int TRANSACTION_onVAAEnabled = 4;
        static final int TRANSACTION_onVSREnabled = 1;

        public Stub() {
            attachInterface(this, IGameManagerCallback.DESCRIPTOR);
        }

        public static IGameManagerCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IGameManagerCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IGameManagerCallback)) {
                return (IGameManagerCallback) iin;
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
                data.enforceInterface(IGameManagerCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IGameManagerCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    int _arg1 = data.readInt();
                    data.enforceNoDataAvail();
                    onVSREnabled(_arg0, _arg1);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    int _arg12 = data.readInt();
                    data.enforceNoDataAvail();
                    onMEMCEnabled(_arg02, _arg12);
                    return true;
                case 3:
                    String _arg03 = data.readString();
                    String _arg13 = data.readString();
                    data.enforceNoDataAvail();
                    onMEMCInfo(_arg03, _arg13);
                    return true;
                case 4:
                    int _arg04 = data.readInt();
                    int _arg14 = data.readInt();
                    data.enforceNoDataAvail();
                    onVAAEnabled(_arg04, _arg14);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IGameManagerCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IGameManagerCallback.DESCRIPTOR;
            }

            @Override // com.vivo.game.IGameManagerCallback
            public void onVSREnabled(int enabled, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IGameManagerCallback.DESCRIPTOR);
                    _data.writeInt(enabled);
                    _data.writeInt(type);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManagerCallback
            public void onMEMCEnabled(int enabled, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IGameManagerCallback.DESCRIPTOR);
                    _data.writeInt(enabled);
                    _data.writeInt(type);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManagerCallback
            public void onMEMCInfo(String key, String value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IGameManagerCallback.DESCRIPTOR);
                    _data.writeString(key);
                    _data.writeString(value);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManagerCallback
            public void onVAAEnabled(int enabled, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IGameManagerCallback.DESCRIPTOR);
                    _data.writeInt(enabled);
                    _data.writeInt(type);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
