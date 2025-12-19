package com.vivo.framework.aon;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.framework.aon.IAonServiceCallback;
import java.io.FileDescriptor;

/* loaded from: classes.dex */
public interface IAonService extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.framework.aon.IAonService";

    void aonAuthenticate(IBinder iBinder, IAonServiceCallback iAonServiceCallback, int i, String str) throws RemoteException;

    void cancelAonAuthenticate(IBinder iBinder, String str) throws RemoteException;

    void cancelAonEnroll(IBinder iBinder, String str) throws RemoteException;

    void cancelGazeDetect(IBinder iBinder) throws RemoteException;

    void cancelPreview(IBinder iBinder) throws RemoteException;

    void enroll(int i, IAonServiceCallback iAonServiceCallback, IBinder iBinder, String str) throws RemoteException;

    int getAonWorkGazeDetectTime() throws RemoteException;

    int getAonWorkGestureTime() throws RemoteException;

    boolean hasEnrolledFaces(int i) throws RemoteException;

    boolean isHardwareDetected() throws RemoteException;

    void recognizeGesture(IBinder iBinder, IAonServiceCallback iAonServiceCallback, String str, int i) throws RemoteException;

    void remove(int i, IAonServiceCallback iAonServiceCallback, String str, IBinder iBinder, int[] iArr) throws RemoteException;

    void sendCommand(int i, int i2, int i3, String str) throws RemoteException;

    void sendHandle(FileDescriptor fileDescriptor) throws RemoteException;

    void setActiveUser(int i) throws RemoteException;

    void startGazeDetect(IBinder iBinder, IAonServiceCallback iAonServiceCallback, String str) throws RemoteException;

    void startPreview(IBinder iBinder, IAonServiceCallback iAonServiceCallback, String str) throws RemoteException;

    void stopRecognizeGesture(IBinder iBinder) throws RemoteException;

    public static class Default implements IAonService {
        @Override // com.vivo.framework.aon.IAonService
        public boolean isHardwareDetected() throws RemoteException {
            return false;
        }

        @Override // com.vivo.framework.aon.IAonService
        public boolean hasEnrolledFaces(int userId) throws RemoteException {
            return false;
        }

        @Override // com.vivo.framework.aon.IAonService
        public void sendHandle(FileDescriptor fd) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void sendCommand(int command, int extra, int param, String bundle) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void aonAuthenticate(IBinder token, IAonServiceCallback callback, int userId, String opPackageName) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void cancelAonAuthenticate(IBinder token, String opPackageName) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void remove(int userId, IAonServiceCallback callback, String opPackageName, IBinder token, int[] enrollmentIds) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void enroll(int userId, IAonServiceCallback callback, IBinder token, String opPackageName) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void cancelAonEnroll(IBinder token, String opPackageName) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void recognizeGesture(IBinder token, IAonServiceCallback callback, String opPackageName, int mode) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void stopRecognizeGesture(IBinder token) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void setActiveUser(int userId) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void startGazeDetect(IBinder token, IAonServiceCallback callback, String opPackageName) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void cancelGazeDetect(IBinder token) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void startPreview(IBinder token, IAonServiceCallback callback, String opPackageName) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public void cancelPreview(IBinder token) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonService
        public int getAonWorkGestureTime() throws RemoteException {
            return 0;
        }

        @Override // com.vivo.framework.aon.IAonService
        public int getAonWorkGazeDetectTime() throws RemoteException {
            return 0;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IAonService {
        static final int TRANSACTION_aonAuthenticate = 5;
        static final int TRANSACTION_cancelAonAuthenticate = 6;
        static final int TRANSACTION_cancelAonEnroll = 9;
        static final int TRANSACTION_cancelGazeDetect = 14;
        static final int TRANSACTION_cancelPreview = 16;
        static final int TRANSACTION_enroll = 8;
        static final int TRANSACTION_getAonWorkGazeDetectTime = 18;
        static final int TRANSACTION_getAonWorkGestureTime = 17;
        static final int TRANSACTION_hasEnrolledFaces = 2;
        static final int TRANSACTION_isHardwareDetected = 1;
        static final int TRANSACTION_recognizeGesture = 10;
        static final int TRANSACTION_remove = 7;
        static final int TRANSACTION_sendCommand = 4;
        static final int TRANSACTION_sendHandle = 3;
        static final int TRANSACTION_setActiveUser = 12;
        static final int TRANSACTION_startGazeDetect = 13;
        static final int TRANSACTION_startPreview = 15;
        static final int TRANSACTION_stopRecognizeGesture = 11;

        public Stub() {
            attachInterface(this, IAonService.DESCRIPTOR);
        }

        public static IAonService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IAonService.DESCRIPTOR);
            if (iin != null && (iin instanceof IAonService)) {
                return (IAonService) iin;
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
                data.enforceInterface(IAonService.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IAonService.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    boolean _result = isHardwareDetected();
                    reply.writeNoException();
                    reply.writeBoolean(_result);
                    return true;
                case 2:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    boolean _result2 = hasEnrolledFaces(_arg0);
                    reply.writeNoException();
                    reply.writeBoolean(_result2);
                    return true;
                case 3:
                    FileDescriptor _arg02 = data.readRawFileDescriptor();
                    data.enforceNoDataAvail();
                    sendHandle(_arg02);
                    reply.writeNoException();
                    return true;
                case 4:
                    int _arg03 = data.readInt();
                    int _arg1 = data.readInt();
                    int _arg2 = data.readInt();
                    String _arg3 = data.readString();
                    data.enforceNoDataAvail();
                    sendCommand(_arg03, _arg1, _arg2, _arg3);
                    reply.writeNoException();
                    return true;
                case 5:
                    IBinder _arg04 = data.readStrongBinder();
                    IAonServiceCallback _arg12 = IAonServiceCallback.Stub.asInterface(data.readStrongBinder());
                    int _arg22 = data.readInt();
                    String _arg32 = data.readString();
                    data.enforceNoDataAvail();
                    aonAuthenticate(_arg04, _arg12, _arg22, _arg32);
                    reply.writeNoException();
                    return true;
                case 6:
                    IBinder _arg05 = data.readStrongBinder();
                    String _arg13 = data.readString();
                    data.enforceNoDataAvail();
                    cancelAonAuthenticate(_arg05, _arg13);
                    reply.writeNoException();
                    return true;
                case 7:
                    int _arg06 = data.readInt();
                    IAonServiceCallback _arg14 = IAonServiceCallback.Stub.asInterface(data.readStrongBinder());
                    String _arg23 = data.readString();
                    IBinder _arg33 = data.readStrongBinder();
                    int[] _arg4 = data.createIntArray();
                    data.enforceNoDataAvail();
                    remove(_arg06, _arg14, _arg23, _arg33, _arg4);
                    reply.writeNoException();
                    return true;
                case 8:
                    int _arg07 = data.readInt();
                    IAonServiceCallback _arg15 = IAonServiceCallback.Stub.asInterface(data.readStrongBinder());
                    IBinder _arg24 = data.readStrongBinder();
                    String _arg34 = data.readString();
                    data.enforceNoDataAvail();
                    enroll(_arg07, _arg15, _arg24, _arg34);
                    reply.writeNoException();
                    return true;
                case 9:
                    IBinder _arg08 = data.readStrongBinder();
                    String _arg16 = data.readString();
                    data.enforceNoDataAvail();
                    cancelAonEnroll(_arg08, _arg16);
                    reply.writeNoException();
                    return true;
                case 10:
                    IBinder _arg09 = data.readStrongBinder();
                    IAonServiceCallback _arg17 = IAonServiceCallback.Stub.asInterface(data.readStrongBinder());
                    String _arg25 = data.readString();
                    int _arg35 = data.readInt();
                    data.enforceNoDataAvail();
                    recognizeGesture(_arg09, _arg17, _arg25, _arg35);
                    reply.writeNoException();
                    return true;
                case 11:
                    IBinder _arg010 = data.readStrongBinder();
                    data.enforceNoDataAvail();
                    stopRecognizeGesture(_arg010);
                    reply.writeNoException();
                    return true;
                case 12:
                    int _arg011 = data.readInt();
                    data.enforceNoDataAvail();
                    setActiveUser(_arg011);
                    reply.writeNoException();
                    return true;
                case 13:
                    IBinder _arg012 = data.readStrongBinder();
                    IAonServiceCallback _arg18 = IAonServiceCallback.Stub.asInterface(data.readStrongBinder());
                    String _arg26 = data.readString();
                    data.enforceNoDataAvail();
                    startGazeDetect(_arg012, _arg18, _arg26);
                    reply.writeNoException();
                    return true;
                case 14:
                    IBinder _arg013 = data.readStrongBinder();
                    data.enforceNoDataAvail();
                    cancelGazeDetect(_arg013);
                    reply.writeNoException();
                    return true;
                case 15:
                    IBinder _arg014 = data.readStrongBinder();
                    IAonServiceCallback _arg19 = IAonServiceCallback.Stub.asInterface(data.readStrongBinder());
                    String _arg27 = data.readString();
                    data.enforceNoDataAvail();
                    startPreview(_arg014, _arg19, _arg27);
                    reply.writeNoException();
                    return true;
                case 16:
                    IBinder _arg015 = data.readStrongBinder();
                    data.enforceNoDataAvail();
                    cancelPreview(_arg015);
                    reply.writeNoException();
                    return true;
                case 17:
                    int _result3 = getAonWorkGestureTime();
                    reply.writeNoException();
                    reply.writeInt(_result3);
                    return true;
                case 18:
                    int _result4 = getAonWorkGazeDetectTime();
                    reply.writeNoException();
                    reply.writeInt(_result4);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IAonService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IAonService.DESCRIPTOR;
            }

            @Override // com.vivo.framework.aon.IAonService
            public boolean isHardwareDetected() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public boolean hasEnrolledFaces(int userId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeInt(userId);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void sendHandle(FileDescriptor fd) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeRawFileDescriptor(fd);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void sendCommand(int command, int extra, int param, String bundle) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeInt(command);
                    _data.writeInt(extra);
                    _data.writeInt(param);
                    _data.writeString(bundle);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void aonAuthenticate(IBinder token, IAonServiceCallback callback, int userId, String opPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeStrongInterface(callback);
                    _data.writeInt(userId);
                    _data.writeString(opPackageName);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void cancelAonAuthenticate(IBinder token, String opPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeString(opPackageName);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void remove(int userId, IAonServiceCallback callback, String opPackageName, IBinder token, int[] enrollmentIds) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeInt(userId);
                    _data.writeStrongInterface(callback);
                    _data.writeString(opPackageName);
                    _data.writeStrongBinder(token);
                    _data.writeIntArray(enrollmentIds);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void enroll(int userId, IAonServiceCallback callback, IBinder token, String opPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeInt(userId);
                    _data.writeStrongInterface(callback);
                    _data.writeStrongBinder(token);
                    _data.writeString(opPackageName);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void cancelAonEnroll(IBinder token, String opPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeString(opPackageName);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void recognizeGesture(IBinder token, IAonServiceCallback callback, String opPackageName, int mode) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeStrongInterface(callback);
                    _data.writeString(opPackageName);
                    _data.writeInt(mode);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void stopRecognizeGesture(IBinder token) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void setActiveUser(int userId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeInt(userId);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void startGazeDetect(IBinder token, IAonServiceCallback callback, String opPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeStrongInterface(callback);
                    _data.writeString(opPackageName);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void cancelGazeDetect(IBinder token) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void startPreview(IBinder token, IAonServiceCallback callback, String opPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeStrongInterface(callback);
                    _data.writeString(opPackageName);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public void cancelPreview(IBinder token) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public int getAonWorkGestureTime() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonService
            public int getAonWorkGazeDetectTime() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IAonService.DESCRIPTOR);
                    this.mRemote.transact(18, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
