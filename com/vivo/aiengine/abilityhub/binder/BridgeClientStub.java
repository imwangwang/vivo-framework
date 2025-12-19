package com.vivo.aiengine.abilityhub.binder;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.aiengine.abilityhub.BridgeResponse;
import com.vivo.aiengine.abilityhub.IBridgeClient;

/* loaded from: classes.dex */
public abstract class BridgeClientStub extends Binder implements IBridgeClient, IInterface {
    private static final String DESCRIPTOR = "com.vivo.aiengine.abilityhub.IBridgeClient";
    static final int TRANSACTION_onCallback = 1;

    public BridgeClientStub() {
        attachInterface(this, DESCRIPTOR);
    }

    public static IBridgeClient asInterface(IBinder obj) {
        if (obj == null) {
            return null;
        }
        IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
        if (iin != null && (iin instanceof IBridgeClient)) {
            return (IBridgeClient) iin;
        }
        return new Proxy(obj);
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this;
    }

    @Override // android.os.Binder
    public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        BridgeResponse _arg0;
        switch (code) {
            case 1:
                data.enforceInterface(DESCRIPTOR);
                if (data.readInt() != 0) {
                    _arg0 = BridgeResponse.CREATOR.createFromParcel(data);
                } else {
                    _arg0 = null;
                }
                try {
                    onCallback(_arg0);
                    return true;
                } catch (Exception e) {
                    throw new RemoteException(e.getMessage());
                }
            case 1598968902:
                reply.writeString(DESCRIPTOR);
                return true;
            default:
                return super.onTransact(code, data, reply, flags);
        }
    }

    private static class Proxy implements IBridgeClient, IInterface {
        private IBinder mRemote;

        Proxy(IBinder remote) {
            this.mRemote = remote;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this.mRemote;
        }

        public String getInterfaceDescriptor() {
            return BridgeClientStub.DESCRIPTOR;
        }

        @Override // com.vivo.aiengine.abilityhub.IBridgeClient
        public void onCallback(BridgeResponse response) throws RemoteException {
            Parcel _data = Parcel.obtain();
            try {
                _data.writeInterfaceToken(BridgeClientStub.DESCRIPTOR);
                if (response != null) {
                    _data.writeInt(1);
                    response.writeToParcel(_data, 0);
                } else {
                    _data.writeInt(0);
                }
                this.mRemote.transact(1, _data, null, 1);
            } finally {
                _data.recycle();
            }
        }
    }
}
