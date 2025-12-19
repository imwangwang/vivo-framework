package vendor.vivo.hardware.biometrics.fingerprint;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IFingerprintClientCallbackExt extends IInterface {
    public static final String DESCRIPTOR = "vendor$vivo$hardware$biometrics$fingerprint$IFingerprintClientCallbackExt".replace('$', '.');
    public static final String HASH = "68b2eb3d6b5ff136e90b9cc50ae5251da679d96d";
    public static final int VERSION = 2;

    String getInterfaceHash() throws RemoteException;

    int getInterfaceVersion() throws RemoteException;

    void onCommandResponseWithBundle(long j, int i, int i2, int i3, String str) throws RemoteException;

    void onTouchEvent(long j, TouchEvent touchEvent) throws RemoteException;

    public static class Default implements IFingerprintClientCallbackExt {
        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintClientCallbackExt
        public void onCommandResponseWithBundle(long deviceId, int command, int arg0, int arg1, String bundle) throws RemoteException {
        }

        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintClientCallbackExt
        public void onTouchEvent(long sensorId, TouchEvent event) throws RemoteException {
        }

        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintClientCallbackExt
        public int getInterfaceVersion() {
            return 0;
        }

        @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintClientCallbackExt
        public String getInterfaceHash() {
            return "";
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IFingerprintClientCallbackExt {
        static final int TRANSACTION_getInterfaceHash = 16777214;
        static final int TRANSACTION_getInterfaceVersion = 16777215;
        static final int TRANSACTION_onCommandResponseWithBundle = 1;
        static final int TRANSACTION_onTouchEvent = 2;

        public Stub() {
            markVintfStability();
            attachInterface(this, DESCRIPTOR);
        }

        public static IFingerprintClientCallbackExt asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IFingerprintClientCallbackExt)) {
                return (IFingerprintClientCallbackExt) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public static String getDefaultTransactionName(int transactionCode) {
            switch (transactionCode) {
                case 1:
                    return "onCommandResponseWithBundle";
                case 2:
                    return "onTouchEvent";
                case TRANSACTION_getInterfaceHash /* 16777214 */:
                    return "getInterfaceHash";
                case 16777215:
                    return "getInterfaceVersion";
                default:
                    return null;
            }
        }

        public String getTransactionName(int transactionCode) {
            return getDefaultTransactionName(transactionCode);
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            String descriptor = DESCRIPTOR;
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(descriptor);
            }
            if (code == 1598968902) {
                reply.writeString(descriptor);
                return true;
            }
            if (code != 16777215) {
                if (code == TRANSACTION_getInterfaceHash) {
                    reply.writeNoException();
                    reply.writeString(getInterfaceHash());
                    return true;
                }
                switch (code) {
                    case 1:
                        long _arg0 = data.readLong();
                        int _arg1 = data.readInt();
                        int _arg2 = data.readInt();
                        int _arg3 = data.readInt();
                        String _arg4 = data.readString();
                        data.enforceNoDataAvail();
                        onCommandResponseWithBundle(_arg0, _arg1, _arg2, _arg3, _arg4);
                        return true;
                    case 2:
                        long _arg02 = data.readLong();
                        TouchEvent _arg12 = (TouchEvent) data.readTypedObject(TouchEvent.CREATOR);
                        data.enforceNoDataAvail();
                        onTouchEvent(_arg02, _arg12);
                        return true;
                    default:
                        return super.onTransact(code, data, reply, flags);
                }
            }
            reply.writeNoException();
            reply.writeInt(getInterfaceVersion());
            return true;
        }

        private static class Proxy implements IFingerprintClientCallbackExt {
            private IBinder mRemote;
            private int mCachedVersion = -1;
            private String mCachedHash = "-1";

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return DESCRIPTOR;
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintClientCallbackExt
            public void onCommandResponseWithBundle(long deviceId, int command, int arg0, int arg1, String bundle) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeLong(deviceId);
                    _data.writeInt(command);
                    _data.writeInt(arg0);
                    _data.writeInt(arg1);
                    _data.writeString(bundle);
                    boolean _status = this.mRemote.transact(1, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method onCommandResponseWithBundle is unimplemented.");
                    }
                } finally {
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintClientCallbackExt
            public void onTouchEvent(long sensorId, TouchEvent event) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(DESCRIPTOR);
                    _data.writeLong(sensorId);
                    _data.writeTypedObject(event, 0);
                    boolean _status = this.mRemote.transact(2, _data, null, 1);
                    if (!_status) {
                        throw new RemoteException("Method onTouchEvent is unimplemented.");
                    }
                } finally {
                    _data.recycle();
                }
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintClientCallbackExt
            public int getInterfaceVersion() throws RemoteException {
                if (this.mCachedVersion == -1) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(16777215, data, reply, 0);
                        reply.readException();
                        this.mCachedVersion = reply.readInt();
                    } finally {
                        reply.recycle();
                        data.recycle();
                    }
                }
                return this.mCachedVersion;
            }

            @Override // vendor.vivo.hardware.biometrics.fingerprint.IFingerprintClientCallbackExt
            public synchronized String getInterfaceHash() throws RemoteException {
                if ("-1".equals(this.mCachedHash)) {
                    Parcel data = Parcel.obtain(asBinder());
                    Parcel reply = Parcel.obtain();
                    try {
                        data.writeInterfaceToken(DESCRIPTOR);
                        this.mRemote.transact(Stub.TRANSACTION_getInterfaceHash, data, reply, 0);
                        reply.readException();
                        this.mCachedHash = reply.readString();
                        reply.recycle();
                        data.recycle();
                    } catch (Throwable th) {
                        reply.recycle();
                        data.recycle();
                        throw th;
                    }
                }
                return this.mCachedHash;
            }
        }

        public int getMaxTransactionId() {
            return TRANSACTION_getInterfaceHash;
        }
    }
}
