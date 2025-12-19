package com.vivo.daemonService.vivoSoter;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface ISimauthService extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.daemonService.vivoSoter.ISimauthService";

    SimauthProcessResult simauthProcessCmd(int i, int i2, byte[] bArr) throws RemoteException;

    public static class Default implements ISimauthService {
        @Override // com.vivo.daemonService.vivoSoter.ISimauthService
        public SimauthProcessResult simauthProcessCmd(int code, int dataLen, byte[] data) throws RemoteException {
            return null;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements ISimauthService {
        static final int TRANSACTION_simauthProcessCmd = 1;

        public Stub() {
            attachInterface(this, ISimauthService.DESCRIPTOR);
        }

        public static ISimauthService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(ISimauthService.DESCRIPTOR);
            if (iin != null && (iin instanceof ISimauthService)) {
                return (ISimauthService) iin;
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
                data.enforceInterface(ISimauthService.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(ISimauthService.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    int _arg1 = data.readInt();
                    byte[] _arg2 = data.createByteArray();
                    data.enforceNoDataAvail();
                    SimauthProcessResult _result = simauthProcessCmd(_arg0, _arg1, _arg2);
                    reply.writeNoException();
                    reply.writeTypedObject(_result, 1);
                    reply.writeByteArray(_arg2);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements ISimauthService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return ISimauthService.DESCRIPTOR;
            }

            @Override // com.vivo.daemonService.vivoSoter.ISimauthService
            public SimauthProcessResult simauthProcessCmd(int code, int dataLen, byte[] data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ISimauthService.DESCRIPTOR);
                    _data.writeInt(code);
                    _data.writeInt(dataLen);
                    _data.writeByteArray(data);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    SimauthProcessResult _result = (SimauthProcessResult) _reply.readTypedObject(SimauthProcessResult.CREATOR);
                    _reply.readByteArray(data);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
