package android.hardware;

import android.hardware.params.VivoReprocessCaptureResult;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoReprocessSessionCallbacks extends IInterface {
    public static final String DESCRIPTOR = "android.hardware.IVivoReprocessSessionCallbacks";
    public static final int ERROR_REPROCESS_REQUEST = 1;
    public static final int ERROR_REPROCESS_SESSION = 0;
    public static final int ERROR_REPROCESS_SESSION_INTERNAL_ERROR = -1;

    void onReprocessError(int i, int i2) throws RemoteException;

    void onResultReceived(VivoReprocessCaptureResult[] vivoReprocessCaptureResultArr) throws RemoteException;

    public static class Default implements IVivoReprocessSessionCallbacks {
        @Override // android.hardware.IVivoReprocessSessionCallbacks
        public void onReprocessError(int errorCode, int requestId) throws RemoteException {
        }

        @Override // android.hardware.IVivoReprocessSessionCallbacks
        public void onResultReceived(VivoReprocessCaptureResult[] resultList) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoReprocessSessionCallbacks {
        static final int TRANSACTION_onReprocessError = 1;
        static final int TRANSACTION_onResultReceived = 2;

        public Stub() {
            attachInterface(this, IVivoReprocessSessionCallbacks.DESCRIPTOR);
        }

        public static IVivoReprocessSessionCallbacks asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoReprocessSessionCallbacks.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoReprocessSessionCallbacks)) {
                return (IVivoReprocessSessionCallbacks) iin;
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
                data.enforceInterface(IVivoReprocessSessionCallbacks.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoReprocessSessionCallbacks.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    int _arg1 = data.readInt();
                    data.enforceNoDataAvail();
                    onReprocessError(_arg0, _arg1);
                    return true;
                case 2:
                    VivoReprocessCaptureResult[] _arg02 = (VivoReprocessCaptureResult[]) data.createTypedArray(VivoReprocessCaptureResult.CREATOR);
                    data.enforceNoDataAvail();
                    onResultReceived(_arg02);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoReprocessSessionCallbacks {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoReprocessSessionCallbacks.DESCRIPTOR;
            }

            @Override // android.hardware.IVivoReprocessSessionCallbacks
            public void onReprocessError(int errorCode, int requestId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionCallbacks.DESCRIPTOR);
                    _data.writeInt(errorCode);
                    _data.writeInt(requestId);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoReprocessSessionCallbacks
            public void onResultReceived(VivoReprocessCaptureResult[] resultList) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionCallbacks.DESCRIPTOR);
                    _data.writeTypedArray(resultList, 0);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
