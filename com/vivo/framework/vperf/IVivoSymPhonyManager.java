package com.vivo.framework.vperf;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoSymPhonyManager extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.framework.vperf.IVivoSymPhonyManager";

    void perfAppLaunchIOBoost(int i, String str, String str2, int i2, int[] iArr) throws RemoteException;

    void perfAppLaunchIOCaculate(int i, String str, boolean z, boolean z2) throws RemoteException;

    int setClientBinder(IBinder iBinder) throws RemoteException;

    public static class Default implements IVivoSymPhonyManager {
        @Override // com.vivo.framework.vperf.IVivoSymPhonyManager
        public void perfAppLaunchIOBoost(int pid, String pkg_name, String code_path, int start_type, int[] args) throws RemoteException {
        }

        @Override // com.vivo.framework.vperf.IVivoSymPhonyManager
        public int setClientBinder(IBinder client) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.vperf.IVivoSymPhonyManager
        public void perfAppLaunchIOCaculate(int pid, String pkg_name, boolean is_start, boolean coolboot) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoSymPhonyManager {
        static final int TRANSACTION_perfAppLaunchIOBoost = 1;
        static final int TRANSACTION_perfAppLaunchIOCaculate = 3;
        static final int TRANSACTION_setClientBinder = 2;

        public Stub() {
            attachInterface(this, IVivoSymPhonyManager.DESCRIPTOR);
        }

        public static IVivoSymPhonyManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoSymPhonyManager.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoSymPhonyManager)) {
                return (IVivoSymPhonyManager) iin;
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
                data.enforceInterface(IVivoSymPhonyManager.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoSymPhonyManager.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    String _arg1 = data.readString();
                    String _arg2 = data.readString();
                    int _arg3 = data.readInt();
                    int[] _arg4 = data.createIntArray();
                    data.enforceNoDataAvail();
                    perfAppLaunchIOBoost(_arg0, _arg1, _arg2, _arg3, _arg4);
                    return true;
                case 2:
                    IBinder _arg02 = data.readStrongBinder();
                    data.enforceNoDataAvail();
                    int _result = setClientBinder(_arg02);
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 3:
                    int _arg03 = data.readInt();
                    String _arg12 = data.readString();
                    boolean _arg22 = data.readBoolean();
                    boolean _arg32 = data.readBoolean();
                    data.enforceNoDataAvail();
                    perfAppLaunchIOCaculate(_arg03, _arg12, _arg22, _arg32);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoSymPhonyManager {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoSymPhonyManager.DESCRIPTOR;
            }

            @Override // com.vivo.framework.vperf.IVivoSymPhonyManager
            public void perfAppLaunchIOBoost(int pid, String pkg_name, String code_path, int start_type, int[] args) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSymPhonyManager.DESCRIPTOR);
                    _data.writeInt(pid);
                    _data.writeString(pkg_name);
                    _data.writeString(code_path);
                    _data.writeInt(start_type);
                    _data.writeIntArray(args);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoSymPhonyManager
            public int setClientBinder(IBinder client) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoSymPhonyManager.DESCRIPTOR);
                    _data.writeStrongBinder(client);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vperf.IVivoSymPhonyManager
            public void perfAppLaunchIOCaculate(int pid, String pkg_name, boolean is_start, boolean coolboot) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSymPhonyManager.DESCRIPTOR);
                    _data.writeInt(pid);
                    _data.writeString(pkg_name);
                    _data.writeBoolean(is_start);
                    _data.writeBoolean(coolboot);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
