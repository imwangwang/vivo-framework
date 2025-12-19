package com.vivo.smartmultiwindow;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoSplitWMShell extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.smartmultiwindow.IVivoSplitWMShell";

    void execute(int i, Bundle bundle) throws RemoteException;

    public static class Default implements IVivoSplitWMShell {
        @Override // com.vivo.smartmultiwindow.IVivoSplitWMShell
        public void execute(int changed, Bundle data) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoSplitWMShell {
        static final int TRANSACTION_execute = 1;

        public Stub() {
            attachInterface(this, IVivoSplitWMShell.DESCRIPTOR);
        }

        public static IVivoSplitWMShell asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoSplitWMShell.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoSplitWMShell)) {
                return (IVivoSplitWMShell) iin;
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
                data.enforceInterface(IVivoSplitWMShell.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoSplitWMShell.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    Bundle _arg1 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    data.enforceNoDataAvail();
                    execute(_arg0, _arg1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoSplitWMShell {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoSplitWMShell.DESCRIPTOR;
            }

            @Override // com.vivo.smartmultiwindow.IVivoSplitWMShell
            public void execute(int changed, Bundle data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSplitWMShell.DESCRIPTOR);
                    _data.writeInt(changed);
                    _data.writeTypedObject(data, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
