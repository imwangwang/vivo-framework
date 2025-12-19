package android.telephony;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IGetDeviceIdDoneCallback extends IInterface {
    public static final String DESCRIPTOR = "android.telephony.IGetDeviceIdDoneCallback";

    void onNotifyGetDeviceIdDone(String str, String str2) throws RemoteException;

    public static class Default implements IGetDeviceIdDoneCallback {
        @Override // android.telephony.IGetDeviceIdDoneCallback
        public void onNotifyGetDeviceIdDone(String imei, String meid) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IGetDeviceIdDoneCallback {
        static final int TRANSACTION_onNotifyGetDeviceIdDone = 1;

        public Stub() {
            attachInterface(this, IGetDeviceIdDoneCallback.DESCRIPTOR);
        }

        public static IGetDeviceIdDoneCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IGetDeviceIdDoneCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IGetDeviceIdDoneCallback)) {
                return (IGetDeviceIdDoneCallback) iin;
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
                data.enforceInterface(IGetDeviceIdDoneCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IGetDeviceIdDoneCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    String _arg0 = data.readString();
                    String _arg1 = data.readString();
                    data.enforceNoDataAvail();
                    onNotifyGetDeviceIdDone(_arg0, _arg1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IGetDeviceIdDoneCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IGetDeviceIdDoneCallback.DESCRIPTOR;
            }

            @Override // android.telephony.IGetDeviceIdDoneCallback
            public void onNotifyGetDeviceIdDone(String imei, String meid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IGetDeviceIdDoneCallback.DESCRIPTOR);
                    _data.writeString(imei);
                    _data.writeString(meid);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
