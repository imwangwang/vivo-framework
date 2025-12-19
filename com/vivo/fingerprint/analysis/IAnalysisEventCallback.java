package com.vivo.fingerprint.analysis;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IAnalysisEventCallback extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.fingerprint.analysis.IAnalysisEventCallback";

    void onSessionEvent(int i, String str, String str2, int i2) throws RemoteException;

    void onSessionFinished(AnalysisSession analysisSession) throws RemoteException;

    public static class Default implements IAnalysisEventCallback {
        @Override // com.vivo.fingerprint.analysis.IAnalysisEventCallback
        public void onSessionFinished(AnalysisSession session) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisEventCallback
        public void onSessionEvent(int action, String sessionName, String eventName, int flags) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IAnalysisEventCallback {
        static final int TRANSACTION_onSessionEvent = 2;
        static final int TRANSACTION_onSessionFinished = 1;

        public Stub() {
            attachInterface(this, IAnalysisEventCallback.DESCRIPTOR);
        }

        public static IAnalysisEventCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IAnalysisEventCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IAnalysisEventCallback)) {
                return (IAnalysisEventCallback) iin;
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
                data.enforceInterface(IAnalysisEventCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IAnalysisEventCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    AnalysisSession _arg0 = (AnalysisSession) data.readTypedObject(AnalysisSession.CREATOR);
                    data.enforceNoDataAvail();
                    onSessionFinished(_arg0);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    String _arg1 = data.readString();
                    String _arg2 = data.readString();
                    int _arg3 = data.readInt();
                    data.enforceNoDataAvail();
                    onSessionEvent(_arg02, _arg1, _arg2, _arg3);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IAnalysisEventCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IAnalysisEventCallback.DESCRIPTOR;
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisEventCallback
            public void onSessionFinished(AnalysisSession session) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAnalysisEventCallback.DESCRIPTOR);
                    _data.writeTypedObject(session, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.analysis.IAnalysisEventCallback
            public void onSessionEvent(int action, String sessionName, String eventName, int flags) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IAnalysisEventCallback.DESCRIPTOR);
                    _data.writeInt(action);
                    _data.writeString(sessionName);
                    _data.writeString(eventName);
                    _data.writeInt(flags);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
