package com.vivo.pem.usage;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Messenger;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IUsageRestrictionManager extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.pem.usage.IUsageRestrictionManager";

    Messenger getUsageRestrictionMessenger() throws RemoteException;

    void setAppStandbyBucket(String str, int i, int i2, int i3) throws RemoteException;

    void setAppStandbyBuckets(Bundle bundle, int i, int i2) throws RemoteException;

    public static class Default implements IUsageRestrictionManager {
        @Override // com.vivo.pem.usage.IUsageRestrictionManager
        public Messenger getUsageRestrictionMessenger() throws RemoteException {
            return null;
        }

        @Override // com.vivo.pem.usage.IUsageRestrictionManager
        public void setAppStandbyBucket(String packageName, int bucket, int userId, int reason) throws RemoteException {
        }

        @Override // com.vivo.pem.usage.IUsageRestrictionManager
        public void setAppStandbyBuckets(Bundle appBuckets, int userId, int reason) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IUsageRestrictionManager {
        static final int TRANSACTION_getUsageRestrictionMessenger = 1;
        static final int TRANSACTION_setAppStandbyBucket = 2;
        static final int TRANSACTION_setAppStandbyBuckets = 3;

        public Stub() {
            attachInterface(this, IUsageRestrictionManager.DESCRIPTOR);
        }

        public static IUsageRestrictionManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IUsageRestrictionManager.DESCRIPTOR);
            if (iin != null && (iin instanceof IUsageRestrictionManager)) {
                return (IUsageRestrictionManager) iin;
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
                data.enforceInterface(IUsageRestrictionManager.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IUsageRestrictionManager.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    Messenger _result = getUsageRestrictionMessenger();
                    reply.writeNoException();
                    reply.writeTypedObject(_result, 1);
                    return true;
                case 2:
                    String _arg0 = data.readString();
                    int _arg1 = data.readInt();
                    int _arg2 = data.readInt();
                    int _arg3 = data.readInt();
                    data.enforceNoDataAvail();
                    setAppStandbyBucket(_arg0, _arg1, _arg2, _arg3);
                    reply.writeNoException();
                    return true;
                case 3:
                    Bundle _arg02 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    int _arg12 = data.readInt();
                    int _arg22 = data.readInt();
                    data.enforceNoDataAvail();
                    setAppStandbyBuckets(_arg02, _arg12, _arg22);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IUsageRestrictionManager {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IUsageRestrictionManager.DESCRIPTOR;
            }

            @Override // com.vivo.pem.usage.IUsageRestrictionManager
            public Messenger getUsageRestrictionMessenger() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IUsageRestrictionManager.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    Messenger _result = (Messenger) _reply.readTypedObject(Messenger.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.pem.usage.IUsageRestrictionManager
            public void setAppStandbyBucket(String packageName, int bucket, int userId, int reason) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IUsageRestrictionManager.DESCRIPTOR);
                    _data.writeString(packageName);
                    _data.writeInt(bucket);
                    _data.writeInt(userId);
                    _data.writeInt(reason);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.pem.usage.IUsageRestrictionManager
            public void setAppStandbyBuckets(Bundle appBuckets, int userId, int reason) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IUsageRestrictionManager.DESCRIPTOR);
                    _data.writeTypedObject(appBuckets, 0);
                    _data.writeInt(userId);
                    _data.writeInt(reason);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
