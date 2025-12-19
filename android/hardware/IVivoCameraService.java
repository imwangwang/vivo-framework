package android.hardware;

import android.hardware.IVivoCameraDeviceCallbacks;
import android.hardware.IVivoCameraDeviceUser;
import android.hardware.IVivoReprocessSessionCallbacks;
import android.hardware.IVivoReprocessSessionUser;
import android.hardware.camera2.impl.CameraMetadataNative;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoCameraService extends IInterface {
    public static final String DESCRIPTOR = "android.hardware.IVivoCameraService";

    int GetJsonConfigInfo(ParcelFileDescriptor parcelFileDescriptor, String str) throws RemoteException;

    int GetJsonConfigInfoSize(String str, int i) throws RemoteException;

    int closeCamera(int i) throws RemoteException;

    IVivoCameraDeviceUser connectDevice(IVivoCameraDeviceCallbacks iVivoCameraDeviceCallbacks, String str, int i) throws RemoteException;

    IVivoReprocessSessionUser createReprocessSession(IVivoReprocessSessionCallbacks iVivoReprocessSessionCallbacks, String str, String str2, int i) throws RemoteException;

    String getAttentionResult() throws RemoteException;

    String getBackgroundAPPInfo() throws RemoteException;

    String getBestFaceResult() throws RemoteException;

    String getCameraType(long j) throws RemoteException;

    String getDistanceResult() throws RemoteException;

    String getEyeGazeResult() throws RemoteException;

    String getFatigueResult() throws RemoteException;

    int getInfo(int i) throws RemoteException;

    long getProviderTagid() throws RemoteException;

    int openCamera(int i, CameraMetadataNative cameraMetadataNative) throws RemoteException;

    void restartProcess(int i) throws RemoteException;

    void setValue(int i, int i2) throws RemoteException;

    public static class Default implements IVivoCameraService {
        @Override // android.hardware.IVivoCameraService
        public IVivoCameraDeviceUser connectDevice(IVivoCameraDeviceCallbacks callbacks, String opPackageName, int clientUid) throws RemoteException {
            return null;
        }

        @Override // android.hardware.IVivoCameraService
        public int getInfo(int type) throws RemoteException {
            return 0;
        }

        @Override // android.hardware.IVivoCameraService
        public int GetJsonConfigInfoSize(String file_path, int size) throws RemoteException {
            return 0;
        }

        @Override // android.hardware.IVivoCameraService
        public int GetJsonConfigInfo(ParcelFileDescriptor imagefd, String file_path) throws RemoteException {
            return 0;
        }

        @Override // android.hardware.IVivoCameraService
        public void setValue(int type, int value) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraService
        public String getBestFaceResult() throws RemoteException {
            return null;
        }

        @Override // android.hardware.IVivoCameraService
        public String getEyeGazeResult() throws RemoteException {
            return null;
        }

        @Override // android.hardware.IVivoCameraService
        public String getFatigueResult() throws RemoteException {
            return null;
        }

        @Override // android.hardware.IVivoCameraService
        public String getAttentionResult() throws RemoteException {
            return null;
        }

        @Override // android.hardware.IVivoCameraService
        public String getDistanceResult() throws RemoteException {
            return null;
        }

        @Override // android.hardware.IVivoCameraService
        public String getCameraType(long timestamp) throws RemoteException {
            return null;
        }

        @Override // android.hardware.IVivoCameraService
        public String getBackgroundAPPInfo() throws RemoteException {
            return null;
        }

        @Override // android.hardware.IVivoCameraService
        public IVivoReprocessSessionUser createReprocessSession(IVivoReprocessSessionCallbacks callbacks, String cameraId, String opPackageName, int clientUid) throws RemoteException {
            return null;
        }

        @Override // android.hardware.IVivoCameraService
        public void restartProcess(int type) throws RemoteException {
        }

        @Override // android.hardware.IVivoCameraService
        public int openCamera(int logicalCameraId, CameraMetadataNative sessionParams) throws RemoteException {
            return 0;
        }

        @Override // android.hardware.IVivoCameraService
        public int closeCamera(int logicalCameraId) throws RemoteException {
            return 0;
        }

        @Override // android.hardware.IVivoCameraService
        public long getProviderTagid() throws RemoteException {
            return 0L;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoCameraService {
        static final int TRANSACTION_GetJsonConfigInfo = 4;
        static final int TRANSACTION_GetJsonConfigInfoSize = 3;
        static final int TRANSACTION_closeCamera = 16;
        static final int TRANSACTION_connectDevice = 1;
        static final int TRANSACTION_createReprocessSession = 13;
        static final int TRANSACTION_getAttentionResult = 9;
        static final int TRANSACTION_getBackgroundAPPInfo = 12;
        static final int TRANSACTION_getBestFaceResult = 6;
        static final int TRANSACTION_getCameraType = 11;
        static final int TRANSACTION_getDistanceResult = 10;
        static final int TRANSACTION_getEyeGazeResult = 7;
        static final int TRANSACTION_getFatigueResult = 8;
        static final int TRANSACTION_getInfo = 2;
        static final int TRANSACTION_getProviderTagid = 17;
        static final int TRANSACTION_openCamera = 15;
        static final int TRANSACTION_restartProcess = 14;
        static final int TRANSACTION_setValue = 5;

        public Stub() {
            attachInterface(this, IVivoCameraService.DESCRIPTOR);
        }

        public static IVivoCameraService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoCameraService.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoCameraService)) {
                return (IVivoCameraService) iin;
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
                data.enforceInterface(IVivoCameraService.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoCameraService.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    IVivoCameraDeviceCallbacks _arg0 = IVivoCameraDeviceCallbacks.Stub.asInterface(data.readStrongBinder());
                    String _arg1 = data.readString();
                    int _arg2 = data.readInt();
                    data.enforceNoDataAvail();
                    IVivoCameraDeviceUser _result = connectDevice(_arg0, _arg1, _arg2);
                    reply.writeNoException();
                    reply.writeStrongInterface(_result);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result2 = getInfo(_arg02);
                    reply.writeNoException();
                    reply.writeInt(_result2);
                    return true;
                case 3:
                    String _arg03 = data.readString();
                    int _arg12 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result3 = GetJsonConfigInfoSize(_arg03, _arg12);
                    reply.writeNoException();
                    reply.writeInt(_result3);
                    return true;
                case 4:
                    ParcelFileDescriptor _arg04 = (ParcelFileDescriptor) data.readTypedObject(ParcelFileDescriptor.CREATOR);
                    String _arg13 = data.readString();
                    data.enforceNoDataAvail();
                    int _result4 = GetJsonConfigInfo(_arg04, _arg13);
                    reply.writeNoException();
                    reply.writeInt(_result4);
                    return true;
                case 5:
                    int _arg05 = data.readInt();
                    int _arg14 = data.readInt();
                    data.enforceNoDataAvail();
                    setValue(_arg05, _arg14);
                    return true;
                case 6:
                    String _result5 = getBestFaceResult();
                    reply.writeNoException();
                    reply.writeString(_result5);
                    return true;
                case 7:
                    String _result6 = getEyeGazeResult();
                    reply.writeNoException();
                    reply.writeString(_result6);
                    return true;
                case 8:
                    String _result7 = getFatigueResult();
                    reply.writeNoException();
                    reply.writeString(_result7);
                    return true;
                case 9:
                    String _result8 = getAttentionResult();
                    reply.writeNoException();
                    reply.writeString(_result8);
                    return true;
                case 10:
                    String _result9 = getDistanceResult();
                    reply.writeNoException();
                    reply.writeString(_result9);
                    return true;
                case 11:
                    long _arg06 = data.readLong();
                    data.enforceNoDataAvail();
                    String _result10 = getCameraType(_arg06);
                    reply.writeNoException();
                    reply.writeString(_result10);
                    return true;
                case 12:
                    String _result11 = getBackgroundAPPInfo();
                    reply.writeNoException();
                    reply.writeString(_result11);
                    return true;
                case 13:
                    IVivoReprocessSessionCallbacks _arg07 = IVivoReprocessSessionCallbacks.Stub.asInterface(data.readStrongBinder());
                    String _arg15 = data.readString();
                    String _arg22 = data.readString();
                    int _arg3 = data.readInt();
                    data.enforceNoDataAvail();
                    IVivoReprocessSessionUser _result12 = createReprocessSession(_arg07, _arg15, _arg22, _arg3);
                    reply.writeNoException();
                    reply.writeStrongInterface(_result12);
                    return true;
                case 14:
                    int _arg08 = data.readInt();
                    data.enforceNoDataAvail();
                    restartProcess(_arg08);
                    return true;
                case 15:
                    int _arg09 = data.readInt();
                    CameraMetadataNative _arg16 = (CameraMetadataNative) data.readTypedObject(CameraMetadataNative.CREATOR);
                    data.enforceNoDataAvail();
                    int _result13 = openCamera(_arg09, _arg16);
                    reply.writeNoException();
                    reply.writeInt(_result13);
                    return true;
                case 16:
                    int _arg010 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result14 = closeCamera(_arg010);
                    reply.writeNoException();
                    reply.writeInt(_result14);
                    return true;
                case 17:
                    long _result15 = getProviderTagid();
                    reply.writeNoException();
                    reply.writeLong(_result15);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoCameraService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoCameraService.DESCRIPTOR;
            }

            @Override // android.hardware.IVivoCameraService
            public IVivoCameraDeviceUser connectDevice(IVivoCameraDeviceCallbacks callbacks, String opPackageName, int clientUid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeStrongInterface(callbacks);
                    _data.writeString(opPackageName);
                    _data.writeInt(clientUid);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    IVivoCameraDeviceUser _result = IVivoCameraDeviceUser.Stub.asInterface(_reply.readStrongBinder());
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public int getInfo(int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeInt(type);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public int GetJsonConfigInfoSize(String file_path, int size) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeString(file_path);
                    _data.writeInt(size);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public int GetJsonConfigInfo(ParcelFileDescriptor imagefd, String file_path) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeTypedObject(imagefd, 0);
                    _data.writeString(file_path);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public void setValue(int type, int value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(value);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public String getBestFaceResult() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public String getEyeGazeResult() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public String getFatigueResult() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public String getAttentionResult() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public String getDistanceResult() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public String getCameraType(long timestamp) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeLong(timestamp);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public String getBackgroundAPPInfo() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public IVivoReprocessSessionUser createReprocessSession(IVivoReprocessSessionCallbacks callbacks, String cameraId, String opPackageName, int clientUid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeStrongInterface(callbacks);
                    _data.writeString(cameraId);
                    _data.writeString(opPackageName);
                    _data.writeInt(clientUid);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                    IVivoReprocessSessionUser _result = IVivoReprocessSessionUser.Stub.asInterface(_reply.readStrongBinder());
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public void restartProcess(int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeInt(type);
                    this.mRemote.transact(14, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public int openCamera(int logicalCameraId, CameraMetadataNative sessionParams) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeInt(logicalCameraId);
                    _data.writeTypedObject(sessionParams, 0);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public int closeCamera(int logicalCameraId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    _data.writeInt(logicalCameraId);
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.hardware.IVivoCameraService
            public long getProviderTagid() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoCameraService.DESCRIPTOR);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
