package com.vivo.aod;

import android.graphics.Bitmap;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IAodManager extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.aod.IAodManager";

    int clearBitmaps() throws RemoteException;

    int clearConfigs() throws RemoteException;

    String getValue(String str) throws RemoteException;

    int registerListener(IBinder iBinder) throws RemoteException;

    int setBitmap(Bundle bundle, Bitmap bitmap) throws RemoteException;

    int setConfigs(Bundle bundle) throws RemoteException;

    int setUdBitmap(Bundle bundle, Bitmap bitmap) throws RemoteException;

    int setValue(String str, String str2) throws RemoteException;

    int unregisterListener(IBinder iBinder) throws RemoteException;

    public static class Default implements IAodManager {
        @Override // com.vivo.aod.IAodManager
        public int setConfigs(Bundle configs) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.aod.IAodManager
        public int setBitmap(Bundle head, Bitmap bitmap) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.aod.IAodManager
        public int setUdBitmap(Bundle head, Bitmap bitmap) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.aod.IAodManager
        public int clearConfigs() throws RemoteException {
            return 0;
        }

        @Override // com.vivo.aod.IAodManager
        public int clearBitmaps() throws RemoteException {
            return 0;
        }

        @Override // com.vivo.aod.IAodManager
        public int registerListener(IBinder listener) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.aod.IAodManager
        public int unregisterListener(IBinder listener) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.aod.IAodManager
        public String getValue(String key) throws RemoteException {
            return null;
        }

        @Override // com.vivo.aod.IAodManager
        public int setValue(String key, String value) throws RemoteException {
            return 0;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IAodManager {
        static final int TRANSACTION_clearBitmaps = 5;
        static final int TRANSACTION_clearConfigs = 4;
        static final int TRANSACTION_getValue = 8;
        static final int TRANSACTION_registerListener = 6;
        static final int TRANSACTION_setBitmap = 2;
        static final int TRANSACTION_setConfigs = 1;
        static final int TRANSACTION_setUdBitmap = 3;
        static final int TRANSACTION_setValue = 9;
        static final int TRANSACTION_unregisterListener = 7;

        public Stub() {
            attachInterface(this, IAodManager.DESCRIPTOR);
        }

        public static IAodManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IAodManager.DESCRIPTOR);
            if (iin != null && (iin instanceof IAodManager)) {
                return (IAodManager) iin;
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
                data.enforceInterface(IAodManager.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IAodManager.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    Bundle _arg0 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    data.enforceNoDataAvail();
                    int _result = setConfigs(_arg0);
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 2:
                    Bundle _arg02 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    Bitmap _arg1 = (Bitmap) data.readTypedObject(Bitmap.CREATOR);
                    data.enforceNoDataAvail();
                    int _result2 = setBitmap(_arg02, _arg1);
                    reply.writeNoException();
                    reply.writeInt(_result2);
                    return true;
                case 3:
                    Bundle _arg03 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    Bitmap _arg12 = (Bitmap) data.readTypedObject(Bitmap.CREATOR);
                    data.enforceNoDataAvail();
                    int _result3 = setUdBitmap(_arg03, _arg12);
                    reply.writeNoException();
                    reply.writeInt(_result3);
                    return true;
                case 4:
                    int _result4 = clearConfigs();
                    reply.writeNoException();
                    reply.writeInt(_result4);
                    return true;
                case 5:
                    int _result5 = clearBitmaps();
                    reply.writeNoException();
                    reply.writeInt(_result5);
                    return true;
                case 6:
                    IBinder _arg04 = data.readStrongBinder();
                    data.enforceNoDataAvail();
                    int _result6 = registerListener(_arg04);
                    reply.writeNoException();
                    reply.writeInt(_result6);
                    return true;
                case 7:
                    IBinder _arg05 = data.readStrongBinder();
                    data.enforceNoDataAvail();
                    int _result7 = unregisterListener(_arg05);
                    reply.writeNoException();
                    reply.writeInt(_result7);
                    return true;
                case 8:
                    String _arg06 = data.readString();
                    data.enforceNoDataAvail();
                    String _result8 = getValue(_arg06);
                    reply.writeNoException();
                    reply.writeString(_result8);
                    return true;
                case 9:
                    String _arg07 = data.readString();
                    String _arg13 = data.readString();
                    data.enforceNoDataAvail();
                    int _result9 = setValue(_arg07, _arg13);
                    reply.writeNoException();
                    reply.writeInt(_result9);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IAodManager {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IAodManager.DESCRIPTOR;
            }

            @Override // com.vivo.aod.IAodManager
            public int setConfigs(Bundle configs) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAodManager.DESCRIPTOR);
                    _data.writeTypedObject(configs, 0);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.aod.IAodManager
            public int setBitmap(Bundle head, Bitmap bitmap) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAodManager.DESCRIPTOR);
                    _data.writeTypedObject(head, 0);
                    _data.writeTypedObject(bitmap, 0);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.aod.IAodManager
            public int setUdBitmap(Bundle head, Bitmap bitmap) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAodManager.DESCRIPTOR);
                    _data.writeTypedObject(head, 0);
                    _data.writeTypedObject(bitmap, 0);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.aod.IAodManager
            public int clearConfigs() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAodManager.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.aod.IAodManager
            public int clearBitmaps() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAodManager.DESCRIPTOR);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.aod.IAodManager
            public int registerListener(IBinder listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAodManager.DESCRIPTOR);
                    _data.writeStrongBinder(listener);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.aod.IAodManager
            public int unregisterListener(IBinder listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAodManager.DESCRIPTOR);
                    _data.writeStrongBinder(listener);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.aod.IAodManager
            public String getValue(String key) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAodManager.DESCRIPTOR);
                    _data.writeString(key);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.aod.IAodManager
            public int setValue(String key, String value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAodManager.DESCRIPTOR);
                    _data.writeString(key);
                    _data.writeString(value);
                    this.mRemote.transact(9, _data, _reply, 0);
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
