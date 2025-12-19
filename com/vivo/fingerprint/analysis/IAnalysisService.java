package com.vivo.fingerprint.analysis;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SharedMemory;
import com.vivo.fingerprint.analysis.IAnalysisEventCallback;
import com.vivo.fingerprint.analysis.IAnalysisLogCallback;

/* loaded from: classes.dex */
public interface IAnalysisService extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.fingerprint.analysis.IAnalysisService";

    SharedMemory captureLog(int i) throws RemoteException;

    boolean captureLogAsync(int i, IAnalysisLogCallback iAnalysisLogCallback) throws RemoteException;

    String dumpStackTraces(int i, int i2, int i3, String str, String str2) throws RemoteException;

    SharedMemory dumpStackTracesAsSharedMemory(int i, int i2, int i3) throws RemoteException;

    void insertStub(long j, String str, String str2, String str3) throws RemoteException;

    void insertStubAsync(long j, String str, String str2, String str3) throws RemoteException;

    boolean isSessionEnabled(String str) throws RemoteException;

    boolean isSessionExist(String str) throws RemoteException;

    void registerEventCallback(IBinder iBinder, String str, IAnalysisEventCallback iAnalysisEventCallback) throws RemoteException;

    void registerSession(IBinder iBinder, String str, String str2, int i) throws RemoteException;

    void setSessionEnabled(String str, boolean z) throws RemoteException;

    void unregisterEventCallback(IBinder iBinder, String str) throws RemoteException;

    void unregisterSession(String str) throws RemoteException;

    public static class Default implements IAnalysisService {
        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public void insertStub(long timeStamp, String name, String value, String target) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public void insertStubAsync(long timeStamp, String name, String value, String target) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public void registerEventCallback(IBinder token, String name, IAnalysisEventCallback callback) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public void unregisterEventCallback(IBinder token, String name) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public void registerSession(IBinder token, String name, String xmlData, int flags) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public void unregisterSession(String name) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public void setSessionEnabled(String name, boolean enabled) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public boolean isSessionExist(String name) throws RemoteException {
            return false;
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public boolean isSessionEnabled(String name) throws RemoteException {
            return false;
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public boolean captureLogAsync(int type, IAnalysisLogCallback cb) throws RemoteException {
            return false;
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public SharedMemory captureLog(int type) throws RemoteException {
            return null;
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public String dumpStackTraces(int type, int pid, int timeoutSeconds, String dir, String file) throws RemoteException {
            return null;
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisService
        public SharedMemory dumpStackTracesAsSharedMemory(int type, int pid, int timeoutSeconds) throws RemoteException {
            return null;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IAnalysisService {
        static final int TRANSACTION_captureLog = 11;
        static final int TRANSACTION_captureLogAsync = 10;
        static final int TRANSACTION_dumpStackTraces = 12;
        static final int TRANSACTION_dumpStackTracesAsSharedMemory = 13;
        static final int TRANSACTION_insertStub = 1;
        static final int TRANSACTION_insertStubAsync = 2;
        static final int TRANSACTION_isSessionEnabled = 9;
        static final int TRANSACTION_isSessionExist = 8;
        static final int TRANSACTION_registerEventCallback = 3;
        static final int TRANSACTION_registerSession = 5;
        static final int TRANSACTION_setSessionEnabled = 7;
        static final int TRANSACTION_unregisterEventCallback = 4;
        static final int TRANSACTION_unregisterSession = 6;

        public Stub() {
            attachInterface(this, IAnalysisService.DESCRIPTOR);
        }

        public static IAnalysisService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IAnalysisService.DESCRIPTOR);
            if (iin != null && (iin instanceof IAnalysisService)) {
                return (IAnalysisService) iin;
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
                data.enforceInterface(IAnalysisService.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IAnalysisService.DESCRIPTOR);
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
                    IBinder _arg03 = data.readStrongBinder();
                    String _arg13 = data.readString();
                    IAnalysisEventCallback _arg23 = IAnalysisEventCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerEventCallback(_arg03, _arg13, _arg23);
                    reply.writeNoException();
                    return true;
                case 4:
                    IBinder _arg04 = data.readStrongBinder();
                    String _arg14 = data.readString();
                    data.enforceNoDataAvail();
                    unregisterEventCallback(_arg04, _arg14);
                    reply.writeNoException();
                    return true;
                case 5:
                    IBinder _arg05 = data.readStrongBinder();
                    String _arg15 = data.readString();
                    String _arg24 = data.readString();
                    int _arg33 = data.readInt();
                    data.enforceNoDataAvail();
                    registerSession(_arg05, _arg15, _arg24, _arg33);
                    reply.writeNoException();
                    return true;
                case 6:
                    String _arg06 = data.readString();
                    data.enforceNoDataAvail();
                    unregisterSession(_arg06);
                    reply.writeNoException();
                    return true;
                case 7:
                    String _arg07 = data.readString();
                    boolean _arg16 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setSessionEnabled(_arg07, _arg16);
                    reply.writeNoException();
                    return true;
                case 8:
                    String _arg08 = data.readString();
                    data.enforceNoDataAvail();
                    boolean _result = isSessionExist(_arg08);
                    reply.writeNoException();
                    reply.writeBoolean(_result);
                    return true;
                case 9:
                    String _arg09 = data.readString();
                    data.enforceNoDataAvail();
                    boolean _result2 = isSessionEnabled(_arg09);
                    reply.writeNoException();
                    reply.writeBoolean(_result2);
                    return true;
                case 10:
                    int _arg010 = data.readInt();
                    IAnalysisLogCallback _arg17 = IAnalysisLogCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    boolean _result3 = captureLogAsync(_arg010, _arg17);
                    reply.writeNoException();
                    reply.writeBoolean(_result3);
                    return true;
                case 11:
                    int _arg011 = data.readInt();
                    data.enforceNoDataAvail();
                    SharedMemory _result4 = captureLog(_arg011);
                    reply.writeNoException();
                    reply.writeTypedObject(_result4, 1);
                    return true;
                case 12:
                    int _arg012 = data.readInt();
                    int _arg18 = data.readInt();
                    int _arg25 = data.readInt();
                    String _arg34 = data.readString();
                    String _arg4 = data.readString();
                    data.enforceNoDataAvail();
                    String _result5 = dumpStackTraces(_arg012, _arg18, _arg25, _arg34, _arg4);
                    reply.writeNoException();
                    reply.writeString(_result5);
                    return true;
                case 13:
                    int _arg013 = data.readInt();
                    int _arg19 = data.readInt();
                    int _arg26 = data.readInt();
                    data.enforceNoDataAvail();
                    SharedMemory _result6 = dumpStackTracesAsSharedMemory(_arg013, _arg19, _arg26);
                    reply.writeNoException();
                    reply.writeTypedObject(_result6, 1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IAnalysisService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IAnalysisService.DESCRIPTOR;
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public void insertStub(long timeStamp, String name, String value, String target) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeLong(timeStamp);
                    _data.writeString(name);
                    _data.writeString(value);
                    _data.writeString(target);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public void insertStubAsync(long timeStamp, String name, String value, String target) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeLong(timeStamp);
                    _data.writeString(name);
                    _data.writeString(value);
                    _data.writeString(target);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public void registerEventCallback(IBinder token, String name, IAnalysisEventCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeString(name);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public void unregisterEventCallback(IBinder token, String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeString(name);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public void registerSession(IBinder token, String name, String xmlData, int flags) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeString(name);
                    _data.writeString(xmlData);
                    _data.writeInt(flags);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public void unregisterSession(String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeString(name);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public void setSessionEnabled(String name, boolean enabled) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeString(name);
                    _data.writeBoolean(enabled);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public boolean isSessionExist(String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeString(name);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public boolean isSessionEnabled(String name) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeString(name);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public boolean captureLogAsync(int type, IAnalysisLogCallback cb) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeStrongInterface(cb);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public SharedMemory captureLog(int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeInt(type);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    SharedMemory _result = (SharedMemory) _reply.readTypedObject(SharedMemory.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public String dumpStackTraces(int type, int pid, int timeoutSeconds, String dir, String file) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(pid);
                    _data.writeInt(timeoutSeconds);
                    _data.writeString(dir);
                    _data.writeString(file);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisService
            public SharedMemory dumpStackTracesAsSharedMemory(int type, int pid, int timeoutSeconds) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAnalysisService.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(pid);
                    _data.writeInt(timeoutSeconds);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                    SharedMemory _result = (SharedMemory) _reply.readTypedObject(SharedMemory.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
