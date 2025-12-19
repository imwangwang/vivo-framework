package android.telephony;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoWechatScenarioCallback extends IInterface {
    public static final String DESCRIPTOR = "android.telephony.IVivoWechatScenarioCallback";

    void onMuseumMiniProgramScenarioChanged(int i) throws RemoteException;

    public static class Default implements IVivoWechatScenarioCallback {
        @Override // android.telephony.IVivoWechatScenarioCallback
        public void onMuseumMiniProgramScenarioChanged(int scenarios) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoWechatScenarioCallback {
        static final int TRANSACTION_onMuseumMiniProgramScenarioChanged = 1;

        public Stub() {
            attachInterface(this, IVivoWechatScenarioCallback.DESCRIPTOR);
        }

        public static IVivoWechatScenarioCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoWechatScenarioCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoWechatScenarioCallback)) {
                return (IVivoWechatScenarioCallback) iin;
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
                data.enforceInterface(IVivoWechatScenarioCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoWechatScenarioCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    onMuseumMiniProgramScenarioChanged(_arg0);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoWechatScenarioCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoWechatScenarioCallback.DESCRIPTOR;
            }

            @Override // android.telephony.IVivoWechatScenarioCallback
            public void onMuseumMiniProgramScenarioChanged(int scenarios) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoWechatScenarioCallback.DESCRIPTOR);
                    _data.writeInt(scenarios);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
