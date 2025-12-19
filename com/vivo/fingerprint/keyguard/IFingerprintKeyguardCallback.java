package com.vivo.fingerprint.keyguard;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IFingerprintKeyguardCallback extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback";

    void onMessageFromFingerprint(String str, int i) throws RemoteException;

    void prepareDisplay() throws RemoteException;

    void requestDraw(boolean z) throws RemoteException;

    void setDisplayState(int i) throws RemoteException;

    void setFingerprintWakingUp(boolean z) throws RemoteException;

    void setNeedBlockBrightness(boolean z) throws RemoteException;

    void setNodeBacklight(int i, int i2, boolean z) throws RemoteException;

    void unlock(int i) throws RemoteException;

    void updateDisplay() throws RemoteException;

    public static class Default implements IFingerprintKeyguardCallback {
        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
        public void unlock(int keyguardState) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
        public void onMessageFromFingerprint(String msg, int arg) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
        public void prepareDisplay() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
        public void setDisplayState(int state) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
        public void updateDisplay() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
        public void requestDraw(boolean open) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
        public void setNeedBlockBrightness(boolean blockBrightness) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
        public void setFingerprintWakingUp(boolean fingerprintWakingUp) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
        public void setNodeBacklight(int reason, int backlight, boolean deviceFold) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IFingerprintKeyguardCallback {
        static final int TRANSACTION_onMessageFromFingerprint = 11;
        static final int TRANSACTION_prepareDisplay = 21;
        static final int TRANSACTION_requestDraw = 24;
        static final int TRANSACTION_setDisplayState = 22;
        static final int TRANSACTION_setFingerprintWakingUp = 26;
        static final int TRANSACTION_setNeedBlockBrightness = 25;
        static final int TRANSACTION_setNodeBacklight = 27;
        static final int TRANSACTION_unlock = 2;
        static final int TRANSACTION_updateDisplay = 23;

        public Stub() {
            attachInterface(this, IFingerprintKeyguardCallback.DESCRIPTOR);
        }

        public static IFingerprintKeyguardCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IFingerprintKeyguardCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IFingerprintKeyguardCallback)) {
                return (IFingerprintKeyguardCallback) iin;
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
                data.enforceInterface(IFingerprintKeyguardCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IFingerprintKeyguardCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 2:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    unlock(_arg0);
                    return true;
                case 11:
                    String _arg02 = data.readString();
                    int _arg1 = data.readInt();
                    data.enforceNoDataAvail();
                    onMessageFromFingerprint(_arg02, _arg1);
                    reply.writeNoException();
                    return true;
                case 21:
                    prepareDisplay();
                    reply.writeNoException();
                    return true;
                case 22:
                    int _arg03 = data.readInt();
                    data.enforceNoDataAvail();
                    setDisplayState(_arg03);
                    reply.writeNoException();
                    return true;
                case 23:
                    updateDisplay();
                    reply.writeNoException();
                    return true;
                case 24:
                    boolean _arg04 = data.readBoolean();
                    data.enforceNoDataAvail();
                    requestDraw(_arg04);
                    reply.writeNoException();
                    return true;
                case 25:
                    boolean _arg05 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setNeedBlockBrightness(_arg05);
                    reply.writeNoException();
                    return true;
                case 26:
                    boolean _arg06 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setFingerprintWakingUp(_arg06);
                    reply.writeNoException();
                    return true;
                case 27:
                    int _arg07 = data.readInt();
                    int _arg12 = data.readInt();
                    boolean _arg2 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setNodeBacklight(_arg07, _arg12, _arg2);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IFingerprintKeyguardCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IFingerprintKeyguardCallback.DESCRIPTOR;
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
            public void unlock(int keyguardState) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardCallback.DESCRIPTOR);
                    _data.writeInt(keyguardState);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
            public void onMessageFromFingerprint(String msg, int arg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardCallback.DESCRIPTOR);
                    _data.writeString(msg);
                    _data.writeInt(arg);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
            public void prepareDisplay() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardCallback.DESCRIPTOR);
                    this.mRemote.transact(21, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
            public void setDisplayState(int state) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardCallback.DESCRIPTOR);
                    _data.writeInt(state);
                    this.mRemote.transact(22, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
            public void updateDisplay() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardCallback.DESCRIPTOR);
                    this.mRemote.transact(23, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
            public void requestDraw(boolean open) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardCallback.DESCRIPTOR);
                    _data.writeBoolean(open);
                    this.mRemote.transact(24, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
            public void setNeedBlockBrightness(boolean blockBrightness) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardCallback.DESCRIPTOR);
                    _data.writeBoolean(blockBrightness);
                    this.mRemote.transact(25, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
            public void setFingerprintWakingUp(boolean fingerprintWakingUp) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardCallback.DESCRIPTOR);
                    _data.writeBoolean(fingerprintWakingUp);
                    this.mRemote.transact(26, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback
            public void setNodeBacklight(int reason, int backlight, boolean deviceFold) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardCallback.DESCRIPTOR);
                    _data.writeInt(reason);
                    _data.writeInt(backlight);
                    _data.writeBoolean(deviceFold);
                    this.mRemote.transact(27, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
