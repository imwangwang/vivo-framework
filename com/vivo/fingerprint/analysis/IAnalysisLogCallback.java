package com.vivo.fingerprint.analysis;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SharedMemory;

/* loaded from: classes.dex */
public interface IAnalysisLogCallback extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.fingerprint.analysis.IAnalysisLogCallback";

    void onLogCapture(SharedMemory sharedMemory, int i, int i2) throws RemoteException;

    public static class Default implements IAnalysisLogCallback {
        @Override // com.vivo.fingerprint.analysis.IAnalysisLogCallback
        public void onLogCapture(SharedMemory snapshot, int type, int flags) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IAnalysisLogCallback {
        static final int TRANSACTION_onLogCapture = 1;

        public Stub() {
            attachInterface(this, IAnalysisLogCallback.DESCRIPTOR);
        }

        public static IAnalysisLogCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IAnalysisLogCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IAnalysisLogCallback)) {
                return (IAnalysisLogCallback) iin;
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
                data.enforceInterface(IAnalysisLogCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IAnalysisLogCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    SharedMemory _arg0 = (SharedMemory) data.readTypedObject(SharedMemory.CREATOR);
                    int _arg1 = data.readInt();
                    int _arg2 = data.readInt();
                    data.enforceNoDataAvail();
                    onLogCapture(_arg0, _arg1, _arg2);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IAnalysisLogCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IAnalysisLogCallback.DESCRIPTOR;
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisLogCallback
            public void onLogCapture(SharedMemory snapshot, int type, int flags) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAnalysisLogCallback.DESCRIPTOR);
                    _data.writeTypedObject(snapshot, 0);
                    _data.writeInt(type);
                    _data.writeInt(flags);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
