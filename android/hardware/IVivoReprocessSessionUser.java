package android.hardware;

import android.hardware.params.VivoReprocessCaptureRequest;
import android.hardware.params.VivoReprocessInputConfiguration;
import android.hardware.params.VivoReprocessOutputConfiguration;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.view.Surface;

/* loaded from: classes.dex */
public interface IVivoReprocessSessionUser extends IInterface {
    public static final String DESCRIPTOR = "android.hardware.IVivoReprocessSessionUser";

    void addConfigReprocessParam(int i, int i2, VivoReprocessCaptureRequest vivoReprocessCaptureRequest) throws RemoteException;

    int addInputStream(VivoReprocessInputConfiguration vivoReprocessInputConfiguration) throws RemoteException;

    int addOutputStream(VivoReprocessOutputConfiguration vivoReprocessOutputConfiguration) throws RemoteException;

    void close() throws RemoteException;

    void deleteStream(String str) throws RemoteException;

    void endConfigure() throws RemoteException;

    void flush() throws RemoteException;

    Surface getInputSurface(int i) throws RemoteException;

    void submitRequestList(VivoReprocessCaptureRequest[] vivoReprocessCaptureRequestArr) throws RemoteException;

    public static class Default implements IVivoReprocessSessionUser {
        @Override // android.hardware.IVivoReprocessSessionUser
        public void close() throws RemoteException {
        }

        @Override // android.hardware.IVivoReprocessSessionUser
        public int addOutputStream(VivoReprocessOutputConfiguration configuration) throws RemoteException {
            return 0;
        }

        @Override // android.hardware.IVivoReprocessSessionUser
        public int addInputStream(VivoReprocessInputConfiguration configuration) throws RemoteException {
            return 0;
        }

        @Override // android.hardware.IVivoReprocessSessionUser
        public void addConfigReprocessParam(int physicalCameraId, int groupId, VivoReprocessCaptureRequest param) throws RemoteException {
        }

        @Override // android.hardware.IVivoReprocessSessionUser
        public void deleteStream(String surfaceId) throws RemoteException {
        }

        @Override // android.hardware.IVivoReprocessSessionUser
        public void endConfigure() throws RemoteException {
        }

        @Override // android.hardware.IVivoReprocessSessionUser
        public void submitRequestList(VivoReprocessCaptureRequest[] requestList) throws RemoteException {
        }

        @Override // android.hardware.IVivoReprocessSessionUser
        public void flush() throws RemoteException {
        }

        @Override // android.hardware.IVivoReprocessSessionUser
        public Surface getInputSurface(int surfaceGroupId) throws RemoteException {
            return null;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoReprocessSessionUser {
        static final int TRANSACTION_addConfigReprocessParam = 4;
        static final int TRANSACTION_addInputStream = 3;
        static final int TRANSACTION_addOutputStream = 2;
        static final int TRANSACTION_close = 1;
        static final int TRANSACTION_deleteStream = 5;
        static final int TRANSACTION_endConfigure = 6;
        static final int TRANSACTION_flush = 8;
        static final int TRANSACTION_getInputSurface = 9;
        static final int TRANSACTION_submitRequestList = 7;

        public Stub() {
            attachInterface(this, IVivoReprocessSessionUser.DESCRIPTOR);
        }

        public static IVivoReprocessSessionUser asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoReprocessSessionUser.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoReprocessSessionUser)) {
                return (IVivoReprocessSessionUser) iin;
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
                data.enforceInterface(IVivoReprocessSessionUser.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoReprocessSessionUser.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    close();
                    reply.writeNoException();
                    return true;
                case 2:
                    VivoReprocessOutputConfiguration _arg0 = (VivoReprocessOutputConfiguration) data.readTypedObject(VivoReprocessOutputConfiguration.CREATOR);
                    data.enforceNoDataAvail();
                    int _result = addOutputStream(_arg0);
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 3:
                    VivoReprocessInputConfiguration _arg02 = (VivoReprocessInputConfiguration) data.readTypedObject(VivoReprocessInputConfiguration.CREATOR);
                    data.enforceNoDataAvail();
                    int _result2 = addInputStream(_arg02);
                    reply.writeNoException();
                    reply.writeInt(_result2);
                    return true;
                case 4:
                    int _arg03 = data.readInt();
                    int _arg1 = data.readInt();
                    VivoReprocessCaptureRequest _arg2 = (VivoReprocessCaptureRequest) data.readTypedObject(VivoReprocessCaptureRequest.CREATOR);
                    data.enforceNoDataAvail();
                    addConfigReprocessParam(_arg03, _arg1, _arg2);
                    reply.writeNoException();
                    return true;
                case 5:
                    String _arg04 = data.readString();
                    data.enforceNoDataAvail();
                    deleteStream(_arg04);
                    reply.writeNoException();
                    return true;
                case 6:
                    endConfigure();
                    reply.writeNoException();
                    return true;
                case 7:
                    VivoReprocessCaptureRequest[] _arg05 = (VivoReprocessCaptureRequest[]) data.createTypedArray(VivoReprocessCaptureRequest.CREATOR);
                    data.enforceNoDataAvail();
                    submitRequestList(_arg05);
                    reply.writeNoException();
                    return true;
                case 8:
                    flush();
                    reply.writeNoException();
                    return true;
                case 9:
                    int _arg06 = data.readInt();
                    data.enforceNoDataAvail();
                    Surface _result3 = getInputSurface(_arg06);
                    reply.writeNoException();
                    reply.writeTypedObject(_result3, 1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoReprocessSessionUser {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoReprocessSessionUser.DESCRIPTOR;
            }

            @Override // android.hardware.IVivoReprocessSessionUser
            public void close() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionUser.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoReprocessSessionUser
            public int addOutputStream(VivoReprocessOutputConfiguration configuration) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionUser.DESCRIPTOR);
                    _data.writeTypedObject(configuration, 0);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoReprocessSessionUser
            public int addInputStream(VivoReprocessInputConfiguration configuration) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionUser.DESCRIPTOR);
                    _data.writeTypedObject(configuration, 0);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoReprocessSessionUser
            public void addConfigReprocessParam(int physicalCameraId, int groupId, VivoReprocessCaptureRequest param) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionUser.DESCRIPTOR);
                    _data.writeInt(physicalCameraId);
                    _data.writeInt(groupId);
                    _data.writeTypedObject(param, 0);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoReprocessSessionUser
            public void deleteStream(String surfaceId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionUser.DESCRIPTOR);
                    _data.writeString(surfaceId);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoReprocessSessionUser
            public void endConfigure() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionUser.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoReprocessSessionUser
            public void submitRequestList(VivoReprocessCaptureRequest[] requestList) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionUser.DESCRIPTOR);
                    _data.writeTypedArray(requestList, 0);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoReprocessSessionUser
            public void flush() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionUser.DESCRIPTOR);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoReprocessSessionUser
            public Surface getInputSurface(int surfaceGroupId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoReprocessSessionUser.DESCRIPTOR);
                    _data.writeInt(surfaceGroupId);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    Surface _result = (Surface) _reply.readTypedObject(Surface.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
