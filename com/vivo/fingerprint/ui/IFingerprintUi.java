package com.vivo.fingerprint.ui;

import android.graphics.Rect;
import android.hardware.fingerprint.Fingerprint;
import android.hardware.fingerprint.IUdfpsOverlayControllerCallback;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IFingerprintUi extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.fingerprint.ui.IFingerprintUi";
    public static final int VERSION = 3;

    void hideUdfpsOverlay(int i, int i2) throws RemoteException;

    void onAcquired(int i, int i2, int i3) throws RemoteException;

    void onAuthenticated(Fingerprint fingerprint, boolean z) throws RemoteException;

    void onAutoBrightness(int i, boolean z) throws RemoteException;

    void onEnrollmentProgress(int i, int i2) throws RemoteException;

    void onFingerprintSensorPropertiesChanged() throws RemoteException;

    void setImeWindowStatus(IBinder iBinder, int i, int i2, boolean z) throws RemoteException;

    void setWindowStatus(String str, String str2, String str3, int i, int i2, Rect rect, boolean z, int i3, int i4, boolean z2) throws RemoteException;

    void showUdfpsOverlay(String str, int i, int i2, int i3, IUdfpsOverlayControllerCallback iUdfpsOverlayControllerCallback) throws RemoteException;

    void showUdfpsOverlayAndRequestId(String str, int i, int i2, int i3, IUdfpsOverlayControllerCallback iUdfpsOverlayControllerCallback, long j) throws RemoteException;

    public static class Default implements IFingerprintUi {
        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void showUdfpsOverlay(String owner, int sensorId, int ownerType, int reason, IUdfpsOverlayControllerCallback callback) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void hideUdfpsOverlay(int sensorId, int reason) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void onEnrollmentProgress(int sensorId, int remaining) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void onAcquired(int sensorId, int acquiredInfo, int vendorCode) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void onAuthenticated(Fingerprint identifier, boolean authenticated) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void onAutoBrightness(int lcmBrightness, boolean useAutoBrightness) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void setImeWindowStatus(IBinder token, int vis, int backDisposition, boolean showImeSwitcher) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void setWindowStatus(String token, String owner, String title, int type, int layer, Rect rect, boolean shown, int format, int flags, boolean ownerCanAddInternalSystemWindow) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void onFingerprintSensorPropertiesChanged() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUi
        public void showUdfpsOverlayAndRequestId(String owner, int sensorId, int ownerType, int reason, IUdfpsOverlayControllerCallback callback, long requestId) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IFingerprintUi {
        static final int TRANSACTION_hideUdfpsOverlay = 3;
        static final int TRANSACTION_onAcquired = 5;
        static final int TRANSACTION_onAuthenticated = 6;
        static final int TRANSACTION_onAutoBrightness = 7;
        static final int TRANSACTION_onEnrollmentProgress = 4;
        static final int TRANSACTION_onFingerprintSensorPropertiesChanged = 22;
        static final int TRANSACTION_setImeWindowStatus = 9;
        static final int TRANSACTION_setWindowStatus = 21;
        static final int TRANSACTION_showUdfpsOverlay = 2;
        static final int TRANSACTION_showUdfpsOverlayAndRequestId = 23;

        public Stub() {
            attachInterface(this, IFingerprintUi.DESCRIPTOR);
        }

        public static IFingerprintUi asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IFingerprintUi.DESCRIPTOR);
            if (iin != null && (iin instanceof IFingerprintUi)) {
                return (IFingerprintUi) iin;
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
                data.enforceInterface(IFingerprintUi.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IFingerprintUi.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 2:
                    String _arg0 = data.readString();
                    int _arg1 = data.readInt();
                    int _arg2 = data.readInt();
                    int _arg3 = data.readInt();
                    IUdfpsOverlayControllerCallback _arg4 = IUdfpsOverlayControllerCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    showUdfpsOverlay(_arg0, _arg1, _arg2, _arg3, _arg4);
                    return true;
                case 3:
                    int _arg02 = data.readInt();
                    int _arg12 = data.readInt();
                    data.enforceNoDataAvail();
                    hideUdfpsOverlay(_arg02, _arg12);
                    return true;
                case 4:
                    int _arg03 = data.readInt();
                    int _arg13 = data.readInt();
                    data.enforceNoDataAvail();
                    onEnrollmentProgress(_arg03, _arg13);
                    return true;
                case 5:
                    int _arg04 = data.readInt();
                    int _arg14 = data.readInt();
                    int _arg22 = data.readInt();
                    data.enforceNoDataAvail();
                    onAcquired(_arg04, _arg14, _arg22);
                    return true;
                case 6:
                    Fingerprint _arg05 = (Fingerprint) data.readTypedObject(Fingerprint.CREATOR);
                    boolean _arg15 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onAuthenticated(_arg05, _arg15);
                    return true;
                case 7:
                    int _arg06 = data.readInt();
                    boolean _arg16 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onAutoBrightness(_arg06, _arg16);
                    return true;
                case 9:
                    IBinder _arg07 = data.readStrongBinder();
                    int _arg17 = data.readInt();
                    int _arg23 = data.readInt();
                    boolean _arg32 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setImeWindowStatus(_arg07, _arg17, _arg23, _arg32);
                    return true;
                case 21:
                    String _arg08 = data.readString();
                    String _arg18 = data.readString();
                    String _arg24 = data.readString();
                    int _arg33 = data.readInt();
                    int _arg42 = data.readInt();
                    Rect _arg5 = (Rect) data.readTypedObject(Rect.CREATOR);
                    boolean _arg6 = data.readBoolean();
                    int _arg7 = data.readInt();
                    int _arg8 = data.readInt();
                    boolean _arg9 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setWindowStatus(_arg08, _arg18, _arg24, _arg33, _arg42, _arg5, _arg6, _arg7, _arg8, _arg9);
                    return true;
                case 22:
                    onFingerprintSensorPropertiesChanged();
                    return true;
                case 23:
                    String _arg09 = data.readString();
                    int _arg19 = data.readInt();
                    int _arg25 = data.readInt();
                    int _arg34 = data.readInt();
                    IUdfpsOverlayControllerCallback _arg43 = IUdfpsOverlayControllerCallback.Stub.asInterface(data.readStrongBinder());
                    long _arg52 = data.readLong();
                    data.enforceNoDataAvail();
                    showUdfpsOverlayAndRequestId(_arg09, _arg19, _arg25, _arg34, _arg43, _arg52);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IFingerprintUi {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IFingerprintUi.DESCRIPTOR;
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void showUdfpsOverlay(String owner, int sensorId, int ownerType, int reason, IUdfpsOverlayControllerCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    _data.writeString(owner);
                    _data.writeInt(sensorId);
                    _data.writeInt(ownerType);
                    _data.writeInt(reason);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void hideUdfpsOverlay(int sensorId, int reason) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    _data.writeInt(sensorId);
                    _data.writeInt(reason);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void onEnrollmentProgress(int sensorId, int remaining) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    _data.writeInt(sensorId);
                    _data.writeInt(remaining);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void onAcquired(int sensorId, int acquiredInfo, int vendorCode) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    _data.writeInt(sensorId);
                    _data.writeInt(acquiredInfo);
                    _data.writeInt(vendorCode);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void onAuthenticated(Fingerprint identifier, boolean authenticated) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    _data.writeTypedObject(identifier, 0);
                    _data.writeBoolean(authenticated);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void onAutoBrightness(int lcmBrightness, boolean useAutoBrightness) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    _data.writeInt(lcmBrightness);
                    _data.writeBoolean(useAutoBrightness);
                    this.mRemote.transact(7, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void setImeWindowStatus(IBinder token, int vis, int backDisposition, boolean showImeSwitcher) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    _data.writeStrongBinder(token);
                    _data.writeInt(vis);
                    _data.writeInt(backDisposition);
                    _data.writeBoolean(showImeSwitcher);
                    this.mRemote.transact(9, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void setWindowStatus(String token, String owner, String title, int type, int layer, Rect rect, boolean shown, int format, int flags, boolean ownerCanAddInternalSystemWindow) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    _data.writeString(token);
                    _data.writeString(owner);
                    _data.writeString(title);
                    _data.writeInt(type);
                    _data.writeInt(layer);
                    _data.writeTypedObject(rect, 0);
                    _data.writeBoolean(shown);
                    _data.writeInt(format);
                    _data.writeInt(flags);
                    _data.writeBoolean(ownerCanAddInternalSystemWindow);
                    this.mRemote.transact(21, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void onFingerprintSensorPropertiesChanged() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    this.mRemote.transact(22, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUi
            public void showUdfpsOverlayAndRequestId(String owner, int sensorId, int ownerType, int reason, IUdfpsOverlayControllerCallback callback, long requestId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintUi.DESCRIPTOR);
                    _data.writeString(owner);
                    _data.writeInt(sensorId);
                    _data.writeInt(ownerType);
                    _data.writeInt(reason);
                    _data.writeStrongInterface(callback);
                    _data.writeLong(requestId);
                    this.mRemote.transact(23, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
