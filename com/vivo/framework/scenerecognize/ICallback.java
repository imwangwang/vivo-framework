package com.vivo.framework.scenerecognize;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface ICallback extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.framework.scenerecognize.ICallback";

    void onAccuracyChanged(int i, int i2) throws RemoteException;

    void onSceneStatusChanged(int i, SceneEvent sceneEvent) throws RemoteException;

    public static class Default implements ICallback {
        @Override // com.vivo.framework.scenerecognize.ICallback
        public void onSceneStatusChanged(int type, SceneEvent event) throws RemoteException {
        }

        @Override // com.vivo.framework.scenerecognize.ICallback
        public void onAccuracyChanged(int type, int accuracy) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements ICallback {
        static final int TRANSACTION_onAccuracyChanged = 2;
        static final int TRANSACTION_onSceneStatusChanged = 1;

        public Stub() {
            attachInterface(this, ICallback.DESCRIPTOR);
        }

        public static ICallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(ICallback.DESCRIPTOR);
            if (iin != null && (iin instanceof ICallback)) {
                return (ICallback) iin;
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
                data.enforceInterface(ICallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(ICallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    SceneEvent _arg1 = (SceneEvent) data.readTypedObject(SceneEvent.CREATOR);
                    data.enforceNoDataAvail();
                    onSceneStatusChanged(_arg0, _arg1);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    int _arg12 = data.readInt();
                    data.enforceNoDataAvail();
                    onAccuracyChanged(_arg02, _arg12);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements ICallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return ICallback.DESCRIPTOR;
            }

            @Override // com.vivo.framework.scenerecognize.ICallback
            public void onSceneStatusChanged(int type, SceneEvent event) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(ICallback.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(event, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.scenerecognize.ICallback
            public void onAccuracyChanged(int type, int accuracy) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(ICallback.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(accuracy);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
