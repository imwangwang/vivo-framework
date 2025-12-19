package com.bbk.appstore.frameworkassist;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IFrameworkAssistAidlInterface extends IInterface {
    public static final String DESCRIPTOR = "com.bbk.appstore.frameworkassist.IFrameworkAssistAidlInterface";

    int assist(String str, boolean z) throws RemoteException;

    boolean isSupportDecode() throws RemoteException;

    public static class Default implements IFrameworkAssistAidlInterface {
        @Override // com.bbk.appstore.frameworkassist.IFrameworkAssistAidlInterface
        public int assist(String filePath, boolean isEncode) throws RemoteException {
            return 0;
        }

        @Override // com.bbk.appstore.frameworkassist.IFrameworkAssistAidlInterface
        public boolean isSupportDecode() throws RemoteException {
            return false;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IFrameworkAssistAidlInterface {
        static final int TRANSACTION_assist = 1;
        static final int TRANSACTION_isSupportDecode = 2;

        public Stub() {
            attachInterface(this, IFrameworkAssistAidlInterface.DESCRIPTOR);
        }

        public static IFrameworkAssistAidlInterface asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IFrameworkAssistAidlInterface.DESCRIPTOR);
            if (iin != null && (iin instanceof IFrameworkAssistAidlInterface)) {
                return (IFrameworkAssistAidlInterface) iin;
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
                data.enforceInterface(IFrameworkAssistAidlInterface.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IFrameworkAssistAidlInterface.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    String _arg0 = data.readString();
                    boolean _arg1 = data.readBoolean();
                    data.enforceNoDataAvail();
                    int _result = assist(_arg0, _arg1);
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 2:
                    boolean _result2 = isSupportDecode();
                    reply.writeNoException();
                    reply.writeBoolean(_result2);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IFrameworkAssistAidlInterface {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IFrameworkAssistAidlInterface.DESCRIPTOR;
            }

            @Override // com.bbk.appstore.frameworkassist.IFrameworkAssistAidlInterface
            public int assist(String filePath, boolean isEncode) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFrameworkAssistAidlInterface.DESCRIPTOR);
                    _data.writeString(filePath);
                    _data.writeBoolean(isEncode);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.bbk.appstore.frameworkassist.IFrameworkAssistAidlInterface
            public boolean isSupportDecode() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFrameworkAssistAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
