package com.vivo.framework.scenerecognize;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.framework.scenerecognize.ICallback;

/* loaded from: classes.dex */
public interface ISceneRecognize extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.framework.scenerecognize.ISceneRecognize";

    boolean checkSceneExist(int i, boolean z) throws RemoteException;

    int[] getSceneList(boolean z) throws RemoteException;

    boolean isPkgInWhiteList(String str, int i) throws RemoteException;

    boolean registerSceneListener(ICallback iCallback, SceneParams sceneParams, boolean z, String str, String str2, int i) throws RemoteException;

    void unregisterSceneListener(ICallback iCallback, int i, boolean z, String str, String str2, int i2) throws RemoteException;

    public static class Default implements ISceneRecognize {
        @Override // com.vivo.framework.scenerecognize.ISceneRecognize
        public boolean registerSceneListener(ICallback callback, SceneParams paras, boolean wakeUp, String pkg, String className, int pid) throws RemoteException {
            return false;
        }

        @Override // com.vivo.framework.scenerecognize.ISceneRecognize
        public void unregisterSceneListener(ICallback callback, int type, boolean wakeUp, String pkg, String className, int pid) throws RemoteException {
        }

        @Override // com.vivo.framework.scenerecognize.ISceneRecognize
        public boolean isPkgInWhiteList(String pkg, int type) throws RemoteException {
            return false;
        }

        @Override // com.vivo.framework.scenerecognize.ISceneRecognize
        public boolean checkSceneExist(int scene, boolean wakeUp) throws RemoteException {
            return false;
        }

        @Override // com.vivo.framework.scenerecognize.ISceneRecognize
        public int[] getSceneList(boolean wakeUp) throws RemoteException {
            return null;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements ISceneRecognize {
        static final int TRANSACTION_checkSceneExist = 4;
        static final int TRANSACTION_getSceneList = 5;
        static final int TRANSACTION_isPkgInWhiteList = 3;
        static final int TRANSACTION_registerSceneListener = 1;
        static final int TRANSACTION_unregisterSceneListener = 2;

        public Stub() {
            attachInterface(this, ISceneRecognize.DESCRIPTOR);
        }

        public static ISceneRecognize asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(ISceneRecognize.DESCRIPTOR);
            if (iin != null && (iin instanceof ISceneRecognize)) {
                return (ISceneRecognize) iin;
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
                data.enforceInterface(ISceneRecognize.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(ISceneRecognize.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    ICallback _arg0 = ICallback.Stub.asInterface(data.readStrongBinder());
                    SceneParams _arg1 = (SceneParams) data.readTypedObject(SceneParams.CREATOR);
                    boolean _arg2 = data.readBoolean();
                    String _arg3 = data.readString();
                    String _arg4 = data.readString();
                    int _arg5 = data.readInt();
                    data.enforceNoDataAvail();
                    boolean _result = registerSceneListener(_arg0, _arg1, _arg2, _arg3, _arg4, _arg5);
                    reply.writeNoException();
                    reply.writeBoolean(_result);
                    return true;
                case 2:
                    ICallback _arg02 = ICallback.Stub.asInterface(data.readStrongBinder());
                    int _arg12 = data.readInt();
                    boolean _arg22 = data.readBoolean();
                    String _arg32 = data.readString();
                    String _arg42 = data.readString();
                    int _arg52 = data.readInt();
                    data.enforceNoDataAvail();
                    unregisterSceneListener(_arg02, _arg12, _arg22, _arg32, _arg42, _arg52);
                    reply.writeNoException();
                    return true;
                case 3:
                    String _arg03 = data.readString();
                    int _arg13 = data.readInt();
                    data.enforceNoDataAvail();
                    boolean _result2 = isPkgInWhiteList(_arg03, _arg13);
                    reply.writeNoException();
                    reply.writeBoolean(_result2);
                    return true;
                case 4:
                    int _arg04 = data.readInt();
                    boolean _arg14 = data.readBoolean();
                    data.enforceNoDataAvail();
                    boolean _result3 = checkSceneExist(_arg04, _arg14);
                    reply.writeNoException();
                    reply.writeBoolean(_result3);
                    return true;
                case 5:
                    boolean _arg05 = data.readBoolean();
                    data.enforceNoDataAvail();
                    int[] _result4 = getSceneList(_arg05);
                    reply.writeNoException();
                    reply.writeIntArray(_result4);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements ISceneRecognize {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return ISceneRecognize.DESCRIPTOR;
            }

            @Override // com.vivo.framework.scenerecognize.ISceneRecognize
            public boolean registerSceneListener(ICallback callback, SceneParams paras, boolean wakeUp, String pkg, String className, int pid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ISceneRecognize.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    _data.writeTypedObject(paras, 0);
                    _data.writeBoolean(wakeUp);
                    _data.writeString(pkg);
                    _data.writeString(className);
                    _data.writeInt(pid);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.scenerecognize.ISceneRecognize
            public void unregisterSceneListener(ICallback callback, int type, boolean wakeUp, String pkg, String className, int pid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ISceneRecognize.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    _data.writeInt(type);
                    _data.writeBoolean(wakeUp);
                    _data.writeString(pkg);
                    _data.writeString(className);
                    _data.writeInt(pid);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.scenerecognize.ISceneRecognize
            public boolean isPkgInWhiteList(String pkg, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ISceneRecognize.DESCRIPTOR);
                    _data.writeString(pkg);
                    _data.writeInt(type);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.scenerecognize.ISceneRecognize
            public boolean checkSceneExist(int scene, boolean wakeUp) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ISceneRecognize.DESCRIPTOR);
                    _data.writeInt(scene);
                    _data.writeBoolean(wakeUp);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.scenerecognize.ISceneRecognize
            public int[] getSceneList(boolean wakeUp) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ISceneRecognize.DESCRIPTOR);
                    _data.writeBoolean(wakeUp);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    int[] _result = _reply.createIntArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
