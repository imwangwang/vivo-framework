package android.telephony.vturbo;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVTurboNetworkInfoListener extends IInterface {
    public static final String DESCRIPTOR = "android.telephony.vturbo.IVTurboNetworkInfoListener";

    void onVTurboNetworkInfoChanged(int i, Bundle bundle) throws RemoteException;

    public static class Default implements IVTurboNetworkInfoListener {
        @Override // android.telephony.vturbo.IVTurboNetworkInfoListener
        public void onVTurboNetworkInfoChanged(int msgId, Bundle networkInfo) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVTurboNetworkInfoListener {
        static final int TRANSACTION_onVTurboNetworkInfoChanged = 1;

        public Stub() {
            attachInterface(this, IVTurboNetworkInfoListener.DESCRIPTOR);
        }

        public static IVTurboNetworkInfoListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVTurboNetworkInfoListener.DESCRIPTOR);
            if (iin != null && (iin instanceof IVTurboNetworkInfoListener)) {
                return (IVTurboNetworkInfoListener) iin;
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
                data.enforceInterface(IVTurboNetworkInfoListener.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVTurboNetworkInfoListener.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    Bundle _arg1 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    data.enforceNoDataAvail();
                    onVTurboNetworkInfoChanged(_arg0, _arg1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVTurboNetworkInfoListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVTurboNetworkInfoListener.DESCRIPTOR;
            }

            @Override // android.telephony.vturbo.IVTurboNetworkInfoListener
            public void onVTurboNetworkInfoChanged(int msgId, Bundle networkInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVTurboNetworkInfoListener.DESCRIPTOR);
                    _data.writeInt(msgId);
                    _data.writeTypedObject(networkInfo, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
