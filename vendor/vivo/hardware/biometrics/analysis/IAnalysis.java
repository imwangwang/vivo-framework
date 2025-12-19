package vendor.vivo.hardware.biometrics.analysis;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import vendor.vivo.hardware.biometrics.analysis.IAnalysisClientCallback;

/* loaded from: classes.dex */
public interface IAnalysis extends IInterface {
    public static final String DESCRIPTOR = "vendor$vivo$hardware$biometrics$analysis$IAnalysis".replace('$', '.');
    public static final String HASH = "2553c4f5a8136f192b8462e7a8d0972e9cc58507";
    public static final int VERSION = 1;

    String getInterfaceHash() throws RemoteException;

    int getInterfaceVersion() throws RemoteException;

    void insertStub(long j, String str, String str2, String str3) throws RemoteException;

    void insertStubAsync(long j, String str, String str2, String str3) throws RemoteException;

    boolean isSessionEnabeld(String str) throws RemoteException;

    boolean isSessionExist(String str) throws RemoteException;

    void registerSession(String str, String str2, int i) throws RemoteException;

    int setClientCallback(IAnalysisClientCallback iAnalysisClientCallback) throws RemoteException;

    void setSessionEnabled(String str, boolean z) throws RemoteException;

    void unregisterSession(String str) throws RemoteException;

    public static class Default implements IAnalysis {
        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public void insertStub(long timestamp, String name, String value, String target) throws RemoteException {
        }

        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public void insertStubAsync(long timestamp, String name, String value, String target) throws RemoteException {
        }

        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public boolean isSessionEnabeld(String name) throws RemoteException {
            return false;
        }

        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public boolean isSessionExist(String name) throws RemoteException {
            return false;
        }

        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public void registerSession(String name, String xmlData, int flags) throws RemoteException {
        }

        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public int setClientCallback(IAnalysisClientCallback clientCallback) throws RemoteException {
            return 0;
        }

        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public void setSessionEnabled(String name, boolean enabled) throws RemoteException {
        }

        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public void unregisterSession(String name) throws RemoteException {
        }

        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public int getInterfaceVersion() {
            return 0;
        }

        @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
        public String getInterfaceHash() {
            return "";
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IAnalysis {
        static final int TRANSACTION_getInterfaceHash = 16777214;
        static final int TRANSACTION_getInterfaceVersion = 16777215;
        static final int TRANSACTION_insertStub = 1;
        static final int TRANSACTION_insertStubAsync = 2;
        static final int TRANSACTION_isSessionEnabeld = 3;
        static final int TRANSACTION_isSessionExist = 4;
        static final int TRANSACTION_registerSession = 5;
        static final int TRANSACTION_setClientCallback = 6;
        static final int TRANSACTION_setSessionEnabled = 7;
        static final int TRANSACTION_unregisterSession = 8;

        public Stub() {
            markVintfStability();
            attachInterface(this, DESCRIPTOR);
        }

        public static IAnalysis asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IAnalysis)) {
                return (IAnalysis) iin;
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
                    return "insertStub";
                case 2:
                    return "insertStubAsync";
                case 3:
                    return "isSessionEnabeld";
                case 4:
                    return "isSessionExist";
                case 5:
                    return "registerSession";
                case 6:
                    return "setClientCallback";
                case 7:
                    return "setSessionEnabled";
                case 8:
                    return "unregisterSession";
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
                    long _arg0 = data.readLong();
                    String _arg1 = data.readString();
                    String _arg2 = data.readString();
                    String _arg3 = data.readString();
                    data.enforceNoDataAvail();
                    insertStub(_arg0, _arg1, _arg2, _arg3);
                    reply.writeNoException();
                    return true;
                case 2:
                    long _arg02 = data.readLong();
                    String _arg12 = data.readString();
                    String _arg22 = data.readString();
                    String _arg32 = data.readString();
                    data.enforceNoDataAvail();
                    insertStubAsync(_arg02, _arg12, _arg22, _arg32);
                    return true;
                case 3:
                    String _arg03 = data.readString();
                    data.enforceNoDataAvail();
                    boolean _result = isSessionEnabeld(_arg03);
                    reply.writeNoException();
                    reply.writeBoolean(_result);
                    return true;
                case 4:
                    String _arg04 = data.readString();
                    data.enforceNoDataAvail();
                    boolean _result2 = isSessionExist(_arg04);
                    reply.writeNoException();
                    reply.writeBoolean(_result2);
                    return true;
                case 5:
                    String _arg05 = data.readString();
                    String _arg13 = data.readString();
                    int _arg23 = data.readInt();
                    data.enforceNoDataAvail();
                    registerSession(_arg05, _arg13, _arg23);
                    reply.writeNoException();
                    return true;
                case 6:
                    IAnalysisClientCallback _arg06 = IAnalysisClientCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    int _result3 = setClientCallback(_arg06);
                    reply.writeNoException();
                    reply.writeInt(_result3);
                    return true;
                case 7:
                    String _arg07 = data.readString();
                    boolean _arg14 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setSessionEnabled(_arg07, _arg14);
                    reply.writeNoException();
                    return true;
                case 8:
                    String _arg08 = data.readString();
                    data.enforceNoDataAvail();
                    unregisterSession(_arg08);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IAnalysis {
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

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
            public void insertStub(long timestamp, String name, String value, String target) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeLong(timestamp);
                    _data.writeString(name);
                    _data.writeString(value);
                    _data.writeString(target);
                    boolean _status = this.mRemote.transact(1, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method insertStub is unimplemented.");
                    }
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
            public void insertStubAsync(long timestamp, String name, String value, String target) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeLong(timestamp);
                    _data.writeString(name);
                    _data.writeString(value);
                    _data.writeString(target);
                    boolean _status = this.mRemote.transact(2, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method insertStubAsync is unimplemented.");
                    }
                } finally {
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
            public boolean isSessionEnabeld(String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeString(name);
                    boolean _status = this.mRemote.transact(3, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method isSessionEnabeld is unimplemented.");
                    }
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
            public boolean isSessionExist(String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeString(name);
                    boolean _status = this.mRemote.transact(4, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method isSessionExist is unimplemented.");
                    }
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
            public void registerSession(String name, String xmlData, int flags) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeString(name);
                    _data.writeString(xmlData);
                    _data.writeInt(flags);
                    boolean _status = this.mRemote.transact(5, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method registerSession is unimplemented.");
                    }
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
            public int setClientCallback(IAnalysisClientCallback clientCallback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeStrongInterface(clientCallback);
                    boolean _status = this.mRemote.transact(6, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method setClientCallback is unimplemented.");
                    }
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
            public void setSessionEnabled(String name, boolean enabled) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeString(name);
                    _data.writeBoolean(enabled);
                    boolean _status = this.mRemote.transact(7, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method setSessionEnabled is unimplemented.");
                    }
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
            public void unregisterSession(String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeString(name);
                    boolean _status = this.mRemote.transact(8, _data, _reply, 0);
                    if (!_status) {
                        throw new RemoteException("Method unregisterSession is unimplemented.");
                    }
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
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

            @Override // vendor.vivo.hardware.biometrics.analysis.IAnalysis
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
