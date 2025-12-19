package vendor.vivo.hardware.biometrics.fingerprint;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import vendor.vivo.hardware.biometrics.fingerprint.IFingerprintClientCallbackExt;

/* loaded from: classes.dex */
public interface IFingerprintExt extends IInterface {
    public static final String DESCRIPTOR = "vendor$vivo$hardware$biometrics$fingerprint$IFingerprintExt".replace('$', '.');
    public static final String HASH = "68b2eb3d6b5ff136e90b9cc50ae5251da679d96d";
    public static final int VERSION = 2;

    String getInterfaceHash() throws RemoteException;

    int getInterfaceVersion() throws RemoteException;

    long getLockoutExpiredTime(int i) throws RemoteException;

    int getLockoutFailedAttempts(int i) throws RemoteException;

    int sendCommandWithBundle(int i, long j, long j2, String str) throws RemoteException;

    long setNotify(IFingerprintClientCallbackExt iFingerprintClientCallbackExt) throws RemoteException;

    long setTouchEventCallback(IFingerprintClientCallbackExt iFingerprintClientCallbackExt) throws RemoteException;

    public static class Default implements IFingerprintExt {
        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
        public int sendCommandWithBundle(int command, long arg0, long arg1, String bundle) throws RemoteException {
            return 0;
        }

        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
        public long setNotify(IFingerprintClientCallbackExt clientCallback) throws RemoteException {
            return 0L;
        }

        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
        public long setTouchEventCallback(IFingerprintClientCallbackExt clientCallback) throws RemoteException {
            return 0L;
        }

        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
        public int getLockoutFailedAttempts(int gid) throws RemoteException {
            return 0;
        }

        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
        public long getLockoutExpiredTime(int gid) throws RemoteException {
            return 0L;
        }

        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
        public int getInterfaceVersion() {
            return 0;
        }

        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
        public String getInterfaceHash() {
            return "";
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IFingerprintExt {
        static final int TRANSACTION_getInterfaceHash = 16777214;
        static final int TRANSACTION_getInterfaceVersion = 16777215;
        static final int TRANSACTION_getLockoutExpiredTime = 5;
        static final int TRANSACTION_getLockoutFailedAttempts = 4;
        static final int TRANSACTION_sendCommandWithBundle = 1;
        static final int TRANSACTION_setNotify = 2;
        static final int TRANSACTION_setTouchEventCallback = 3;

        public Stub() {
            markVintfStability();
            attachInterface(this, DESCRIPTOR);
        }

        public static IFingerprintExt asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IFingerprintExt)) {
                return (IFingerprintExt) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public static String getDefaultTransactionName(int transactionCode) {
            switch (transactionCode) {
                case 1:
                    return "sendCommandWithBundle";
                case 2:
                    return "setNotify";
                case 3:
                    return "setTouchEventCallback";
                case 4:
                    return "getLockoutFailedAttempts";
                case 5:
                    return "getLockoutExpiredTime";
                case TRANSACTION_getInterfaceHash /* 16777214 */:
                    return "getInterfaceHash";
                case 16777215:
                    return "getInterfaceVersion";
                default:
                    return null;
            }
        }

        public String getTransactionName(int transactionCode) {
            return getDefaultTransactionName(transactionCode);
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            String descriptor = DESCRIPTOR;
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(descriptor);
            }
            if (code == 1598968902) {
                reply.writeString(descriptor);
                return true;
            }
            if (code == 16777215) {
                reply.writeNoException();
                reply.writeInt(getInterfaceVersion());
                return true;
            }
            if (code == TRANSACTION_getInterfaceHash) {
                reply.writeNoException();
                reply.writeString(getInterfaceHash());
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    long _arg1 = data.readLong();
                    long _arg2 = data.readLong();
                    String _arg3 = data.readString();
                    data.enforceNoDataAvail();
                    int _result = sendCommandWithBundle(_arg0, _arg1, _arg2, _arg3);
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 2:
                    IFingerprintClientCallbackExt _arg02 = IFingerprintClientCallbackExt.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    long _result2 = setNotify(_arg02);
                    reply.writeNoException();
                    reply.writeLong(_result2);
                    return true;
                case 3:
                    IFingerprintClientCallbackExt _arg03 = IFingerprintClientCallbackExt.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    long _result3 = setTouchEventCallback(_arg03);
                    reply.writeNoException();
                    reply.writeLong(_result3);
                    return true;
                case 4:
                    int _arg04 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result4 = getLockoutFailedAttempts(_arg04);
                    reply.writeNoException();
                    reply.writeInt(_result4);
                    return true;
                case 5:
                    int _arg05 = data.readInt();
                    data.enforceNoDataAvail();
                    long _result5 = getLockoutExpiredTime(_arg05);
                    reply.writeNoException();
                    reply.writeLong(_result5);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IFingerprintExt {
            private IBinder mRemote;
            private int mCachedVersion = -1;
            private String mCachedHash = "-1";

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return DESCRIPTOR;
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
            public int sendCommandWithBundle(int command, long arg0, long arg1, String bundle) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(command);
                    _data.writeLong(arg0);
                    _data.writeLong(arg1);
                    _data.writeString(bundle);
                    boolean _status = this.mRemote.transact(1, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method sendCommandWithBundle is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
            public long setNotify(IFingerprintClientCallbackExt clientCallback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeStrongInterface(clientCallback);
                    boolean _status = this.mRemote.transact(2, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method setNotify is unimplemented.");
                    }
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
            public long setTouchEventCallback(IFingerprintClientCallbackExt clientCallback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeStrongInterface(clientCallback);
                    boolean _status = this.mRemote.transact(3, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method setTouchEventCallback is unimplemented.");
                    }
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
            public int getLockoutFailedAttempts(int gid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(gid);
                    boolean _status = this.mRemote.transact(4, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method getLockoutFailedAttempts is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
            public long getLockoutExpiredTime(int gid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeInt(gid);
                    boolean _status = this.mRemote.transact(5, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method getLockoutExpiredTime is unimplemented.");
                    }
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
            public int getInterfaceVersion() throws RemoteException {
                if (this.mCachedVersion == -1) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(16777215, data, reply, 0);
                        reply.readException();
                        this.mCachedVersion = reply.readInt();
                    } finally {
                        reply.recycle();
                        data.recycle();
                    }
                }
                return this.mCachedVersion;
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintExt
            public synchronized String getInterfaceHash() throws RemoteException {
                if ("-1".equals(this.mCachedHash)) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(Stub.TRANSACTION_getInterfaceHash, data, reply, 0);
                        reply.readException();
                        this.mCachedHash = reply.readString();
                        reply.recycle();
                        data.recycle();
                    } catch (Throwable th) {
                        reply.recycle();
                        data.recycle();
                        throw th;
                    }
                }
                return this.mCachedHash;
            }
        }

        public int getMaxTransactionId() {
            return TRANSACTION_getInterfaceHash;
        }
    }
}
