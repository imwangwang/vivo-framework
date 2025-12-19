package android.telephony;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoVideoStallCallback extends IInterface {
    public static final String DESCRIPTOR = "android.telephony.IVivoVideoStallCallback";

    void onVideoRecover(String str) throws RemoteException;

    void onVideoScenarioChanged(int i) throws RemoteException;

    void onVideoStall(String str) throws RemoteException;

    public static class Default implements IVivoVideoStallCallback {
        @Override // android.telephony.IVivoVideoStallCallback
        public void onVideoScenarioChanged(int scenarios) throws RemoteException {
        }

        @Override // android.telephony.IVivoVideoStallCallback
        public void onVideoStall(String videoStallInfo) throws RemoteException {
        }

        @Override // android.telephony.IVivoVideoStallCallback
        public void onVideoRecover(String videoRecoverInfo) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoVideoStallCallback {
        static final int TRANSACTION_onVideoRecover = 3;
        static final int TRANSACTION_onVideoScenarioChanged = 1;
        static final int TRANSACTION_onVideoStall = 2;

        public Stub() {
            attachInterface(this, IVivoVideoStallCallback.DESCRIPTOR);
        }

        public static IVivoVideoStallCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoVideoStallCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoVideoStallCallback)) {
                return (IVivoVideoStallCallback) iin;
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
                data.enforceInterface(IVivoVideoStallCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoVideoStallCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    onVideoScenarioChanged(_arg0);
                    return true;
                case 2:
                    String _arg02 = data.readString();
                    data.enforceNoDataAvail();
                    onVideoStall(_arg02);
                    return true;
                case 3:
                    String _arg03 = data.readString();
                    data.enforceNoDataAvail();
                    onVideoRecover(_arg03);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoVideoStallCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoVideoStallCallback.DESCRIPTOR;
            }

            @Override // android.telephony.IVivoVideoStallCallback
            public void onVideoScenarioChanged(int scenarios) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoVideoStallCallback.DESCRIPTOR);
                    _data.writeInt(scenarios);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoVideoStallCallback
            public void onVideoStall(String videoStallInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoVideoStallCallback.DESCRIPTOR);
                    _data.writeString(videoStallInfo);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoVideoStallCallback
            public void onVideoRecover(String videoRecoverInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoVideoStallCallback.DESCRIPTOR);
                    _data.writeString(videoRecoverInfo);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
