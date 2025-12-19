package com.vivo.fingerprint.ui;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IDisplayStateListener extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.fingerprint.ui.IDisplayStateListener";
    public static final int VERSION = 1;

    void onDisplayStateChangeFinished(int i, float f, int i2) throws RemoteException;

    void onDisplayStateChangeStart(int i, float f, int i2) throws RemoteException;

    public static class Default implements IDisplayStateListener {
        @Override // com.vivo.fingerprint.ui.IDisplayStateListener
        public void onDisplayStateChangeStart(int state, float brightnessState, int lcmBrightness) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IDisplayStateListener
        public void onDisplayStateChangeFinished(int state, float brightnessState, int lcmBrightness) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IDisplayStateListener {
        static final int TRANSACTION_onDisplayStateChangeFinished = 2;
        static final int TRANSACTION_onDisplayStateChangeStart = 1;

        public Stub() {
            attachInterface(this, IDisplayStateListener.DESCRIPTOR);
        }

        public static IDisplayStateListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IDisplayStateListener.DESCRIPTOR);
            if (iin != null && (iin instanceof IDisplayStateListener)) {
                return (IDisplayStateListener) iin;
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
                data.enforceInterface(IDisplayStateListener.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IDisplayStateListener.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    float _arg1 = data.readFloat();
                    int _arg2 = data.readInt();
                    data.enforceNoDataAvail();
                    onDisplayStateChangeStart(_arg0, _arg1, _arg2);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    float _arg12 = data.readFloat();
                    int _arg22 = data.readInt();
                    data.enforceNoDataAvail();
                    onDisplayStateChangeFinished(_arg02, _arg12, _arg22);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IDisplayStateListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IDisplayStateListener.DESCRIPTOR;
            }

            @Override // com.vivo.fingerprint.ui.IDisplayStateListener
            public void onDisplayStateChangeStart(int state, float brightnessState, int lcmBrightness) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IDisplayStateListener.DESCRIPTOR);
                    _data.writeInt(state);
                    _data.writeFloat(brightnessState);
                    _data.writeInt(lcmBrightness);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IDisplayStateListener
            public void onDisplayStateChangeFinished(int state, float brightnessState, int lcmBrightness) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IDisplayStateListener.DESCRIPTOR);
                    _data.writeInt(state);
                    _data.writeFloat(brightnessState);
                    _data.writeInt(lcmBrightness);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
