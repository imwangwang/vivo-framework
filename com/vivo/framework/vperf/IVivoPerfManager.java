package com.vivo.framework.vperf;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoPerfManager extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.framework.vperf.IVivoPerfManager";

    double getPerfHalVer() throws RemoteException;

    void perfEvent(int i, String str, int i2, int i3, int[] iArr) throws RemoteException;

    int perfGetFeedbackExtn(int i, String str, int i2, int i3, int[] iArr) throws RemoteException;

    String perfGetProp(String str, String str2) throws RemoteException;

    int perfHint(int i, String str, int i2, int i3, int i4) throws RemoteException;

    int perfHintAcqRel(int i, int i2, String str, int i3, int i4, int i5, int i6, int[] iArr) throws RemoteException;

    int perfHintRenew(int i, int i2, String str, int i3, int i4, int i5, int i6, int[] iArr) throws RemoteException;

    int perfLockAcqAndRelease(int i, int i2, int i3, int i4, int[] iArr) throws RemoteException;

    int perfLockAcquire(int i, int[] iArr) throws RemoteException;

    int perfLockRelease() throws RemoteException;

    int perfLockReleaseHandler(int i) throws RemoteException;

    int perfUXEngine_events(int i, int i2, String str, int i3) throws RemoteException;

    int setClientBinder(IBinder iBinder) throws RemoteException;

    public static class Default implements IVivoPerfManager {
        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int perfLockRelease() throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int perfLockReleaseHandler(int handle) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int perfHint(int hint, String userDataStr, int userData1, int userData2, int tid) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int perfLockAcquire(int duration, int[] list) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int perfUXEngine_events(int opcode, int pid, String pkg_name, int lat) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int setClientBinder(IBinder client) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public String perfGetProp(String prop_name, String def_val) throws RemoteException {
            return null;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int perfLockAcqAndRelease(int handle, int duration, int numArgs, int reserveNumArgs, int[] list) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int perfGetFeedbackExtn(int req, String pkg_name, int tid, int numArgs, int[] list) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public void perfEvent(int evendId, String pkg_name, int tid, int numArgs, int[] list) throws RemoteException {
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int perfHintAcqRel(int handle, int hint, String pkg_name, int duration, int type, int tid, int numArgs, int[] list) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public int perfHintRenew(int handle, int hint, String pkg_name, int duration, int type, int tid, int numArgs, int[] list) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoPerfManager
        public double getPerfHalVer() throws RemoteException {
            return 0.0d;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoPerfManager {
        static final int TRANSACTION_getPerfHalVer = 13;
        static final int TRANSACTION_perfEvent = 10;
        static final int TRANSACTION_perfGetFeedbackExtn = 9;
        static final int TRANSACTION_perfGetProp = 7;
        static final int TRANSACTION_perfHint = 3;
        static final int TRANSACTION_perfHintAcqRel = 11;
        static final int TRANSACTION_perfHintRenew = 12;
        static final int TRANSACTION_perfLockAcqAndRelease = 8;
        static final int TRANSACTION_perfLockAcquire = 4;
        static final int TRANSACTION_perfLockRelease = 1;
        static final int TRANSACTION_perfLockReleaseHandler = 2;
        static final int TRANSACTION_perfUXEngine_events = 5;
        static final int TRANSACTION_setClientBinder = 6;

        public Stub() {
            attachInterface(this, IVivoPerfManager.DESCRIPTOR);
        }

        public static IVivoPerfManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoPerfManager.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoPerfManager)) {
                return (IVivoPerfManager) iin;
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
                data.enforceInterface(IVivoPerfManager.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoPerfManager.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _result = perfLockRelease();
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 2:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result2 = perfLockReleaseHandler(_arg0);
                    reply.writeNoException();
                    reply.writeInt(_result2);
                    return true;
                case 3:
                    int _arg02 = data.readInt();
                    String _arg1 = data.readString();
                    int _arg2 = data.readInt();
                    int _arg3 = data.readInt();
                    int _arg4 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result3 = perfHint(_arg02, _arg1, _arg2, _arg3, _arg4);
                    reply.writeNoException();
                    reply.writeInt(_result3);
                    return true;
                case 4:
                    int _arg03 = data.readInt();
                    int[] _arg12 = data.createIntArray();
                    data.enforceNoDataAvail();
                    int _result4 = perfLockAcquire(_arg03, _arg12);
                    reply.writeNoException();
                    reply.writeInt(_result4);
                    return true;
                case 5:
                    int _arg04 = data.readInt();
                    int _arg13 = data.readInt();
                    String _arg22 = data.readString();
                    int _arg32 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result5 = perfUXEngine_events(_arg04, _arg13, _arg22, _arg32);
                    reply.writeNoException();
                    reply.writeInt(_result5);
                    return true;
                case 6:
                    IBinder _arg05 = data.readStrongBinder();
                    data.enforceNoDataAvail();
                    int _result6 = setClientBinder(_arg05);
                    reply.writeNoException();
                    reply.writeInt(_result6);
                    return true;
                case 7:
                    String _arg06 = data.readString();
                    String _arg14 = data.readString();
                    data.enforceNoDataAvail();
                    String _result7 = perfGetProp(_arg06, _arg14);
                    reply.writeNoException();
                    reply.writeString(_result7);
                    return true;
                case 8:
                    int _arg07 = data.readInt();
                    int _arg15 = data.readInt();
                    int _arg23 = data.readInt();
                    int _arg33 = data.readInt();
                    int[] _arg42 = data.createIntArray();
                    data.enforceNoDataAvail();
                    int _result8 = perfLockAcqAndRelease(_arg07, _arg15, _arg23, _arg33, _arg42);
                    reply.writeNoException();
                    reply.writeInt(_result8);
                    return true;
                case 9:
                    int _arg08 = data.readInt();
                    String _arg16 = data.readString();
                    int _arg24 = data.readInt();
                    int _arg34 = data.readInt();
                    int[] _arg43 = data.createIntArray();
                    data.enforceNoDataAvail();
                    int _result9 = perfGetFeedbackExtn(_arg08, _arg16, _arg24, _arg34, _arg43);
                    reply.writeNoException();
                    reply.writeInt(_result9);
                    return true;
                case 10:
                    int _arg09 = data.readInt();
                    String _arg17 = data.readString();
                    int _arg25 = data.readInt();
                    int _arg35 = data.readInt();
                    int[] _arg44 = data.createIntArray();
                    data.enforceNoDataAvail();
                    perfEvent(_arg09, _arg17, _arg25, _arg35, _arg44);
                    reply.writeNoException();
                    return true;
                case 11:
                    int _arg010 = data.readInt();
                    int _arg18 = data.readInt();
                    String _arg26 = data.readString();
                    int _arg36 = data.readInt();
                    int _arg45 = data.readInt();
                    int _arg5 = data.readInt();
                    int _arg6 = data.readInt();
                    int[] _arg7 = data.createIntArray();
                    data.enforceNoDataAvail();
                    int _result10 = perfHintAcqRel(_arg010, _arg18, _arg26, _arg36, _arg45, _arg5, _arg6, _arg7);
                    reply.writeNoException();
                    reply.writeInt(_result10);
                    return true;
                case 12:
                    int _arg011 = data.readInt();
                    int _arg19 = data.readInt();
                    String _arg27 = data.readString();
                    int _arg37 = data.readInt();
                    int _arg46 = data.readInt();
                    int _arg52 = data.readInt();
                    int _arg62 = data.readInt();
                    int[] _arg72 = data.createIntArray();
                    data.enforceNoDataAvail();
                    int _result11 = perfHintRenew(_arg011, _arg19, _arg27, _arg37, _arg46, _arg52, _arg62, _arg72);
                    reply.writeNoException();
                    reply.writeInt(_result11);
                    return true;
                case 13:
                    double _result12 = getPerfHalVer();
                    reply.writeNoException();
                    reply.writeDouble(_result12);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoPerfManager {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoPerfManager.DESCRIPTOR;
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int perfLockRelease() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int perfLockReleaseHandler(int handle) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeInt(handle);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int perfHint(int hint, String userDataStr, int userData1, int userData2, int tid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeInt(hint);
                    _data.writeString(userDataStr);
                    _data.writeInt(userData1);
                    _data.writeInt(userData2);
                    _data.writeInt(tid);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int perfLockAcquire(int duration, int[] list) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeInt(duration);
                    _data.writeIntArray(list);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int perfUXEngine_events(int opcode, int pid, String pkg_name, int lat) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeInt(opcode);
                    _data.writeInt(pid);
                    _data.writeString(pkg_name);
                    _data.writeInt(lat);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int setClientBinder(IBinder client) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeStrongBinder(client);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public String perfGetProp(String prop_name, String def_val) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeString(prop_name);
                    _data.writeString(def_val);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int perfLockAcqAndRelease(int handle, int duration, int numArgs, int reserveNumArgs, int[] list) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeInt(handle);
                    _data.writeInt(duration);
                    _data.writeInt(numArgs);
                    _data.writeInt(reserveNumArgs);
                    _data.writeIntArray(list);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int perfGetFeedbackExtn(int req, String pkg_name, int tid, int numArgs, int[] list) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeInt(req);
                    _data.writeString(pkg_name);
                    _data.writeInt(tid);
                    _data.writeInt(numArgs);
                    _data.writeIntArray(list);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public void perfEvent(int evendId, String pkg_name, int tid, int numArgs, int[] list) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeInt(evendId);
                    _data.writeString(pkg_name);
                    _data.writeInt(tid);
                    _data.writeInt(numArgs);
                    _data.writeIntArray(list);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int perfHintAcqRel(int handle, int hint, String pkg_name, int duration, int type, int tid, int numArgs, int[] list) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeInt(handle);
                    _data.writeInt(hint);
                    _data.writeString(pkg_name);
                    _data.writeInt(duration);
                    _data.writeInt(type);
                    _data.writeInt(tid);
                    _data.writeInt(numArgs);
                    _data.writeIntArray(list);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public int perfHintRenew(int handle, int hint, String pkg_name, int duration, int type, int tid, int numArgs, int[] list) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    _data.writeInt(handle);
                    _data.writeInt(hint);
                    _data.writeString(pkg_name);
                    _data.writeInt(duration);
                    _data.writeInt(type);
                    _data.writeInt(tid);
                    _data.writeInt(numArgs);
                    _data.writeIntArray(list);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoPerfManager
            public double getPerfHalVer() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoPerfManager.DESCRIPTOR);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                    double _result = _reply.readDouble();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
