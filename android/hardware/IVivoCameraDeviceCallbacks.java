package android.hardware;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoCameraDeviceCallbacks extends IInterface {
    public static final String DESCRIPTOR = "android.hardware.IVivoCameraDeviceCallbacks";

    void onBufferCallback(long j, ParcelFileDescriptor parcelFileDescriptor, int i, int i2, int i3, int i4, int i5, int i6) throws RemoteException;

    void onCaptureFrameDone(long j) throws RemoteException;

    void onDeviceUpdate(int i) throws RemoteException;

    void onVIFInfoUpdate(long j, int i, int i2) throws RemoteException;

    void onVIFPartialResultCallback(VIFResult vIFResult) throws RemoteException;

    void onVIFResultCallback(VIFResult vIFResult) throws RemoteException;

    void onVOPCaptureDone(int i, long j, int i2, int i3, int i4) throws RemoteException;

    void onVivoNotifyCallback(int i, int i2) throws RemoteException;

    public static class Default implements IVivoCameraDeviceCallbacks {
        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onDeviceUpdate(int status) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVIFInfoUpdate(long requestId, int size, int type) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVOPCaptureDone(int imgReaderId, long vivoRequestId, int frameNumber, int status, int jpegSize) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVivoNotifyCallback(int type, int sub_type) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onBufferCallback(long captureId, ParcelFileDescriptor fd, int size, int width, int height, int stride, int scanlines, int format) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVIFResultCallback(VIFResult vifResult) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onCaptureFrameDone(long captureId) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVIFPartialResultCallback(VIFResult vifResult) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoCameraDeviceCallbacks {
        static final int TRANSACTION_onBufferCallback = 5;
        static final int TRANSACTION_onCaptureFrameDone = 7;
        static final int TRANSACTION_onDeviceUpdate = 1;
        static final int TRANSACTION_onVIFInfoUpdate = 2;
        static final int TRANSACTION_onVIFPartialResultCallback = 8;
        static final int TRANSACTION_onVIFResultCallback = 6;
        static final int TRANSACTION_onVOPCaptureDone = 3;
        static final int TRANSACTION_onVivoNotifyCallback = 4;

        public Stub() {
            attachInterface(this, IVivoCameraDeviceCallbacks.DESCRIPTOR);
        }

        public static IVivoCameraDeviceCallbacks asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoCameraDeviceCallbacks.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoCameraDeviceCallbacks)) {
                return (IVivoCameraDeviceCallbacks) iin;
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
                data.enforceInterface(IVivoCameraDeviceCallbacks.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoCameraDeviceCallbacks.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    onDeviceUpdate(_arg0);
                    return true;
                case 2:
                    long _arg02 = data.readLong();
                    int _arg1 = data.readInt();
                    int _arg2 = data.readInt();
                    data.enforceNoDataAvail();
                    onVIFInfoUpdate(_arg02, _arg1, _arg2);
                    return true;
                case 3:
                    int _arg03 = data.readInt();
                    long _arg12 = data.readLong();
                    int _arg22 = data.readInt();
                    int _arg3 = data.readInt();
                    int _arg4 = data.readInt();
                    data.enforceNoDataAvail();
                    onVOPCaptureDone(_arg03, _arg12, _arg22, _arg3, _arg4);
                    return true;
                case 4:
                    int _arg04 = data.readInt();
                    int _arg13 = data.readInt();
                    data.enforceNoDataAvail();
                    onVivoNotifyCallback(_arg04, _arg13);
                    return true;
                case 5:
                    long _arg05 = data.readLong();
                    ParcelFileDescriptor _arg14 = (ParcelFileDescriptor) data.readTypedObject(ParcelFileDescriptor.CREATOR);
                    int _arg23 = data.readInt();
                    int _arg32 = data.readInt();
                    int _arg42 = data.readInt();
                    int _arg5 = data.readInt();
                    int _arg6 = data.readInt();
                    int _arg7 = data.readInt();
                    data.enforceNoDataAvail();
                    onBufferCallback(_arg05, _arg14, _arg23, _arg32, _arg42, _arg5, _arg6, _arg7);
                    return true;
                case 6:
                    VIFResult _arg06 = (VIFResult) data.readTypedObject(VIFResult.CREATOR);
                    data.enforceNoDataAvail();
                    onVIFResultCallback(_arg06);
                    return true;
                case 7:
                    long _arg07 = data.readLong();
                    data.enforceNoDataAvail();
                    onCaptureFrameDone(_arg07);
                    return true;
                case 8:
                    VIFResult _arg08 = (VIFResult) data.readTypedObject(VIFResult.CREATOR);
                    data.enforceNoDataAvail();
                    onVIFPartialResultCallback(_arg08);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoCameraDeviceCallbacks {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoCameraDeviceCallbacks.DESCRIPTOR;
            }

            @Override // android.hardware.IVivoCameraDeviceCallbacks
            public void onDeviceUpdate(int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceCallbacks.DESCRIPTOR);
                    _data.writeInt(status);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceCallbacks
            public void onVIFInfoUpdate(long requestId, int size, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceCallbacks.DESCRIPTOR);
                    _data.writeLong(requestId);
                    _data.writeInt(size);
                    _data.writeInt(type);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceCallbacks
            public void onVOPCaptureDone(int imgReaderId, long vivoRequestId, int frameNumber, int status, int jpegSize) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceCallbacks.DESCRIPTOR);
                    _data.writeInt(imgReaderId);
                    _data.writeLong(vivoRequestId);
                    _data.writeInt(frameNumber);
                    _data.writeInt(status);
                    _data.writeInt(jpegSize);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceCallbacks
            public void onVivoNotifyCallback(int type, int sub_type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceCallbacks.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(sub_type);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceCallbacks
            public void onBufferCallback(long captureId, ParcelFileDescriptor fd, int size, int width, int height, int stride, int scanlines, int format) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceCallbacks.DESCRIPTOR);
                    _data.writeLong(captureId);
                    _data.writeTypedObject(fd, 0);
                    _data.writeInt(size);
                    _data.writeInt(width);
                    _data.writeInt(height);
                    _data.writeInt(stride);
                    _data.writeInt(scanlines);
                    _data.writeInt(format);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceCallbacks
            public void onVIFResultCallback(VIFResult vifResult) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceCallbacks.DESCRIPTOR);
                    _data.writeTypedObject(vifResult, 0);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceCallbacks
            public void onCaptureFrameDone(long captureId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceCallbacks.DESCRIPTOR);
                    _data.writeLong(captureId);
                    this.mRemote.transact(7, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraDeviceCallbacks
            public void onVIFPartialResultCallback(VIFResult vifResult) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraDeviceCallbacks.DESCRIPTOR);
                    _data.writeTypedObject(vifResult, 0);
                    this.mRemote.transact(8, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
