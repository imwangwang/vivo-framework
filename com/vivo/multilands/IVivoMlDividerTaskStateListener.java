package com.vivo.multilands;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoMlDividerTaskStateListener extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.multilands.IVivoMlDividerTaskStateListener";

    void onNavHeightChanged(int i, int i2, boolean z) throws RemoteException;

    void onPermissionActivityStarted(boolean z) throws RemoteException;

    void onTaskFragmentTransitionFinished(int i) throws RemoteException;

    void onTaskFragmentTransitionStarted(int i) throws RemoteException;

    void onTaskFragmentsAllDrawn() throws RemoteException;

    public static class Default implements IVivoMlDividerTaskStateListener {
        @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
        public void onTaskFragmentTransitionStarted(int transType) throws RemoteException {
        }

        @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
        public void onTaskFragmentTransitionFinished(int transType) throws RemoteException {
        }

        @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
        public void onTaskFragmentsAllDrawn() throws RemoteException {
        }

        @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
        public void onNavHeightChanged(int height, int navPos, boolean isNavVisible) throws RemoteException {
        }

        @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
        public void onPermissionActivityStarted(boolean started) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoMlDividerTaskStateListener {
        static final int TRANSACTION_onNavHeightChanged = 4;
        static final int TRANSACTION_onPermissionActivityStarted = 5;
        static final int TRANSACTION_onTaskFragmentTransitionFinished = 2;
        static final int TRANSACTION_onTaskFragmentTransitionStarted = 1;
        static final int TRANSACTION_onTaskFragmentsAllDrawn = 3;

        public Stub() {
            attachInterface(this, IVivoMlDividerTaskStateListener.DESCRIPTOR);
        }

        public static IVivoMlDividerTaskStateListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoMlDividerTaskStateListener.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoMlDividerTaskStateListener)) {
                return (IVivoMlDividerTaskStateListener) iin;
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
                data.enforceInterface(IVivoMlDividerTaskStateListener.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoMlDividerTaskStateListener.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    onTaskFragmentTransitionStarted(_arg0);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    data.enforceNoDataAvail();
                    onTaskFragmentTransitionFinished(_arg02);
                    return true;
                case 3:
                    onTaskFragmentsAllDrawn();
                    return true;
                case 4:
                    int _arg03 = data.readInt();
                    int _arg1 = data.readInt();
                    boolean _arg2 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onNavHeightChanged(_arg03, _arg1, _arg2);
                    return true;
                case 5:
                    boolean _arg04 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onPermissionActivityStarted(_arg04);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoMlDividerTaskStateListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoMlDividerTaskStateListener.DESCRIPTOR;
            }

            @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
            public void onTaskFragmentTransitionStarted(int transType) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoMlDividerTaskStateListener.DESCRIPTOR);
                    _data.writeInt(transType);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
            public void onTaskFragmentTransitionFinished(int transType) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoMlDividerTaskStateListener.DESCRIPTOR);
                    _data.writeInt(transType);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
            public void onTaskFragmentsAllDrawn() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoMlDividerTaskStateListener.DESCRIPTOR);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
            public void onNavHeightChanged(int height, int navPos, boolean isNavVisible) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoMlDividerTaskStateListener.DESCRIPTOR);
                    _data.writeInt(height);
                    _data.writeInt(navPos);
                    _data.writeBoolean(isNavVisible);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.multilands.IVivoMlDividerTaskStateListener
            public void onPermissionActivityStarted(boolean started) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoMlDividerTaskStateListener.DESCRIPTOR);
                    _data.writeBoolean(started);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
