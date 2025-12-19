package android.hardware;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoCameraDeviceUser extends IInterface {
    public static final String DESCRIPTOR = "android.hardware.IVivoCameraDeviceUser";

    void Get3ADebugInfo(ParcelFileDescriptor parcelFileDescriptor, int i) throws RemoteException;

    void GetConfigInfo(ParcelFileDescriptor parcelFileDescriptor, String str) throws RemoteException;

    int GetConfigInfoSize(String str) throws RemoteException;

    int GetCurrent3AInfoSize() throws RemoteException;

    void disconnect() throws RemoteException;

    void initialize() throws RemoteException;

    public static class Default implements IVivoCameraDeviceUser {
        @Override // android.hardware.IVivoCameraDeviceUser
        public void disconnect() throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceUser
        public void initialize() throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceUser
        public void Get3ADebugInfo(ParcelFileDescriptor imagefd, int index) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceUser
        public int GetCurrent3AInfoSize() throws RemoteException {
            return 0;
        }

        @Override // android.hardware.IVivoCameraDeviceUser
        public void GetConfigInfo(ParcelFileDescriptor imagefd, String file_path) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceUser
        public int GetConfigInfoSize(String file_path) throws RemoteException {
            return 0;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoCameraDeviceUser {
        static final int TRANSACTION_Get3ADebugInfo = 3;
        static final int TRANSACTION_GetConfigInfo = 5;
        static final int TRANSACTION_GetConfigInfoSize = 6;
        static final int TRANSACTION_GetCurrent3AInfoSize = 4;
        static final int TRANSACTION_disconnect = 1;
        static final int TRANSACTION_initialize = 2;

        public Stub() {
            attachInterface(this, IVivoCameraDeviceUser.DESCRIPTOR);
        }

        public static IVivoCameraDeviceUser asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoCameraDeviceUser.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoCameraDeviceUser)) {
                return (IVivoCameraDeviceUser) iin;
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
                data.enforceInterface(IVivoCameraDeviceUser.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoCameraDeviceUser.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    disconnect();
                    reply.writeNoException();
                    return true;
                case 2:
                    initialize();
                    reply.writeNoException();
                    return true;
                case 3:
                    ParcelFileDescriptor _arg0 = (ParcelFileDescriptor) data.readTypedObject(ParcelFileDescriptor.CREATOR);
                    int _arg1 = data.readInt();
                    data.enforceNoDataAvail();
                    Get3ADebugInfo(_arg0, _arg1);
                    reply.writeNoException();
                    return true;
                case 4:
                    int _result = GetCurrent3AInfoSize();
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 5:
                    ParcelFileDescriptor _arg02 = (ParcelFileDescriptor) data.readTypedObject(ParcelFileDescriptor.CREATOR);
                    String _arg12 = data.readString();
                    data.enforceNoDataAvail();
                    GetConfigInfo(_arg02, _arg12);
                    reply.writeNoException();
                    return true;
                case 6:
                    String _arg03 = data.readString();
                    data.enforceNoDataAvail();
                    int _result2 = GetConfigInfoSize(_arg03);
                    reply.writeNoException();
                    reply.writeInt(_result2);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoCameraDeviceUser {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoCameraDeviceUser.DESCRIPTOR;
            }

            @Override // android.hardware.IVivoCameraDeviceUser
            public void disconnect() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceUser.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceUser
            public void initialize() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceUser.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceUser
            public void Get3ADebugInfo(ParcelFileDescriptor imagefd, int index) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceUser.DESCRIPTOR);
                    _data.writeTypedObject(imagefd, 0);
                    _data.writeInt(index);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceUser
            public int GetCurrent3AInfoSize() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceUser.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceUser
            public void GetConfigInfo(ParcelFileDescriptor imagefd, String file_path) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceUser.DESCRIPTOR);
                    _data.writeTypedObject(imagefd, 0);
                    _data.writeString(file_path);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceUser
            public int GetConfigInfoSize(String file_path) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceUser.DESCRIPTOR);
                    _data.writeString(file_path);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
