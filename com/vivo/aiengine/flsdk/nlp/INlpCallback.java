package com.vivo.aiengine.flsdk.nlp;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.aiengine.flsdk.FlResponse;

/* loaded from: classes.dex */
public interface INlpCallback extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.aiengine.flsdk.nlp.INlpCallback";

    void onCallback(FlResponse flResponse) throws RemoteException;

    public static class Default implements INlpCallback {
        @Override // com.vivo.aiengine.flsdk.nlp.INlpCallback
        public void onCallback(FlResponse resp) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements INlpCallback {
        static final int TRANSACTION_onCallback = 1;

        public Stub() {
            attachInterface(this, INlpCallback.DESCRIPTOR);
        }

        public static INlpCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(INlpCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof INlpCallback)) {
                return (INlpCallback) iin;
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
                data.enforceInterface(INlpCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(INlpCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    FlResponse _arg0 = (FlResponse) data.readTypedObject(FlResponse.CREATOR);
                    data.enforceNoDataAvail();
                    onCallback(_arg0);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements INlpCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return INlpCallback.DESCRIPTOR;
            }

            @Override // com.vivo.aiengine.flsdk.nlp.INlpCallback
            public void onCallback(FlResponse resp) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(INlpCallback.DESCRIPTOR);
                    _data.writeTypedObject(resp, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
