package com.vivo.framework.aon;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IAonServiceCallback extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.framework.aon.IAonServiceCallback";

    void onAONFrameUpdate() throws RemoteException;

    void onAuthentication(int i, int i2, int i3) throws RemoteException;

    void onEnroll(int i, int i2) throws RemoteException;

    void onError(int i, int i2) throws RemoteException;

    void onGazeDetect(int i, int i2, int i3) throws RemoteException;

    void onGesture(int i, int i2, int i3, int[] iArr, int i4, int i5) throws RemoteException;

    public static class Default implements IAonServiceCallback {
        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onAuthentication(int faceCount, int result, int otherMessage) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onEnroll(int result, int otherMessage) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onError(int error, int aonStatus) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onGesture(int sGestureState, int dGestureState, int handDetect, int[] handrect, int handProportion, int otherMessage) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onGazeDetect(int faceNum, int gazeResult, int otherMessage) throws RemoteException {
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onAONFrameUpdate() throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IAonServiceCallback {
        static final int TRANSACTION_onAONFrameUpdate = 6;
        static final int TRANSACTION_onAuthentication = 1;
        static final int TRANSACTION_onEnroll = 2;
        static final int TRANSACTION_onError = 3;
        static final int TRANSACTION_onGazeDetect = 5;
        static final int TRANSACTION_onGesture = 4;

        public Stub() {
            attachInterface(this, IAonServiceCallback.DESCRIPTOR);
        }

        public static IAonServiceCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IAonServiceCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IAonServiceCallback)) {
                return (IAonServiceCallback) iin;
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
                data.enforceInterface(IAonServiceCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IAonServiceCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    int _arg1 = data.readInt();
                    int _arg2 = data.readInt();
                    data.enforceNoDataAvail();
                    onAuthentication(_arg0, _arg1, _arg2);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    int _arg12 = data.readInt();
                    data.enforceNoDataAvail();
                    onEnroll(_arg02, _arg12);
                    return true;
                case 3:
                    int _arg03 = data.readInt();
                    int _arg13 = data.readInt();
                    data.enforceNoDataAvail();
                    onError(_arg03, _arg13);
                    return true;
                case 4:
                    int _arg04 = data.readInt();
                    int _arg14 = data.readInt();
                    int _arg22 = data.readInt();
                    int[] _arg3 = data.createIntArray();
                    int _arg4 = data.readInt();
                    int _arg5 = data.readInt();
                    data.enforceNoDataAvail();
                    onGesture(_arg04, _arg14, _arg22, _arg3, _arg4, _arg5);
                    return true;
                case 5:
                    int _arg05 = data.readInt();
                    int _arg15 = data.readInt();
                    int _arg23 = data.readInt();
                    data.enforceNoDataAvail();
                    onGazeDetect(_arg05, _arg15, _arg23);
                    return true;
                case 6:
                    onAONFrameUpdate();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IAonServiceCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IAonServiceCallback.DESCRIPTOR;
            }

            @Override // com.vivo.framework.aon.IAonServiceCallback
            public void onAuthentication(int faceCount, int result, int otherMessage) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAonServiceCallback.DESCRIPTOR);
                    _data.writeInt(faceCount);
                    _data.writeInt(result);
                    _data.writeInt(otherMessage);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonServiceCallback
            public void onEnroll(int result, int otherMessage) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAonServiceCallback.DESCRIPTOR);
                    _data.writeInt(result);
                    _data.writeInt(otherMessage);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonServiceCallback
            public void onError(int error, int aonStatus) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAonServiceCallback.DESCRIPTOR);
                    _data.writeInt(error);
                    _data.writeInt(aonStatus);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonServiceCallback
            public void onGesture(int sGestureState, int dGestureState, int handDetect, int[] handrect, int handProportion, int otherMessage) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAonServiceCallback.DESCRIPTOR);
                    _data.writeInt(sGestureState);
                    _data.writeInt(dGestureState);
                    _data.writeInt(handDetect);
                    _data.writeIntArray(handrect);
                    _data.writeInt(handProportion);
                    _data.writeInt(otherMessage);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonServiceCallback
            public void onGazeDetect(int faceNum, int gazeResult, int otherMessage) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAonServiceCallback.DESCRIPTOR);
                    _data.writeInt(faceNum);
                    _data.writeInt(gazeResult);
                    _data.writeInt(otherMessage);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.aon.IAonServiceCallback
            public void onAONFrameUpdate() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAonServiceCallback.DESCRIPTOR);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
