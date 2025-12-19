package com.vivo.aiengine.flsdk.nlp;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.aiengine.flsdk.FlRequest;
import com.vivo.aiengine.flsdk.FlResponse;
import com.vivo.aiengine.flsdk.nlp.INlpCallback;

/* loaded from: classes.dex */
public interface INlpRequest extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.aiengine.flsdk.nlp.INlpRequest";

    void asyncRequest(FlRequest flRequest, INlpCallback iNlpCallback) throws RemoteException;

    FlResponse request(FlRequest flRequest) throws RemoteException;

    public static class Default implements INlpRequest {
        @Override // com.vivo.aiengine.flsdk.nlp.INlpRequest
        public FlResponse request(FlRequest request) throws RemoteException {
            return null;
        }

        @Override // com.vivo.aiengine.flsdk.nlp.INlpRequest
        public void asyncRequest(FlRequest request, INlpCallback callback) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements INlpRequest {
        static final int TRANSACTION_asyncRequest = 2;
        static final int TRANSACTION_request = 1;

        public Stub() {
            attachInterface(this, INlpRequest.DESCRIPTOR);
        }

        public static INlpRequest asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(INlpRequest.DESCRIPTOR);
            if (iin != null && (iin instanceof INlpRequest)) {
                return (INlpRequest) iin;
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
                data.enforceInterface(INlpRequest.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(INlpRequest.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    FlRequest _arg0 = (FlRequest) data.readTypedObject(FlRequest.CREATOR);
                    data.enforceNoDataAvail();
                    FlResponse _result = request(_arg0);
                    reply.writeNoException();
                    reply.writeTypedObject(_result, 1);
                    return true;
                case 2:
                    FlRequest _arg02 = (FlRequest) data.readTypedObject(FlRequest.CREATOR);
                    INlpCallback _arg1 = INlpCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    asyncRequest(_arg02, _arg1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements INlpRequest {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return INlpRequest.DESCRIPTOR;
            }

            @Override // com.vivo.aiengine.flsdk.nlp.INlpRequest
            public FlResponse request(FlRequest request) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(INlpRequest.DESCRIPTOR);
                    _data.writeTypedObject(request, 0);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    FlResponse _result = (FlResponse) _reply.readTypedObject(FlResponse.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.aiengine.flsdk.nlp.INlpRequest
            public void asyncRequest(FlRequest request, INlpCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(INlpRequest.DESCRIPTOR);
                    _data.writeTypedObject(request, 0);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
