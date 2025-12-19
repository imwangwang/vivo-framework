package com.vivo.fingerprint.ui;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.view.DisplayInfo;
import com.vivo.fingerprint.ui.IDisplayStateListener;
import com.vivo.fingerprint.ui.IFingerprintUi;
import com.vivo.fingerprint.ui.ISystemKeyListener;
import java.util.List;

/* loaded from: classes.dex */
public interface IFingerprintUiManager extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.fingerprint.ui.IFingerprintUiManager";
    public static final int VERSION = 3;

    int brightnessFloatToInt(float f) throws RemoteException;

    float brightnessIntToFloat(int i) throws RemoteException;

    int getCurrentLcmBrightness() throws RemoteException;

    DisplayInfo getRealDisplayInfo(int i) throws RemoteException;

    List<WindowStatus> getWindowList() throws RemoteException;

    void registerDisplayStateListener(IDisplayStateListener iDisplayStateListener) throws RemoteException;

    void registerFingerprintUi(IFingerprintUi iFingerprintUi) throws RemoteException;

    void registerSystemKeyListener(ISystemKeyListener iSystemKeyListener) throws RemoteException;

    void restoreBrightness(long j) throws RemoteException;

    void sendHbmStateForSensor(boolean z, boolean z2) throws RemoteException;

    void sendMessageForSensor(int i, int i2) throws RemoteException;

    boolean setTempBrightness(long j, float f) throws RemoteException;

    void unregisterDisplayStateListener(IDisplayStateListener iDisplayStateListener) throws RemoteException;

    void unregisterSystemKeyListener(ISystemKeyListener iSystemKeyListener) throws RemoteException;

    void updateDoubleFingerprintVerifyApps(String[] strArr) throws RemoteException;

    public static class Default implements IFingerprintUiManager {
        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public void registerFingerprintUi(IFingerprintUi callback) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public void registerDisplayStateListener(IDisplayStateListener listener) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public void unregisterDisplayStateListener(IDisplayStateListener listener) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public void registerSystemKeyListener(ISystemKeyListener listener) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public void unregisterSystemKeyListener(ISystemKeyListener listener) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public int getCurrentLcmBrightness() throws RemoteException {
            return 0;
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public int brightnessFloatToInt(float brightnessState) throws RemoteException {
            return 0;
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public float brightnessIntToFloat(int brightness) throws RemoteException {
            return 0.0f;
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public boolean setTempBrightness(long displayId, float brightnessState) throws RemoteException {
            return false;
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public void restoreBrightness(long displayId) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public List<WindowStatus> getWindowList() throws RemoteException {
            return null;
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public void updateDoubleFingerprintVerifyApps(String[] doubleFingerprintVerifyApps) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public DisplayInfo getRealDisplayInfo(int displayId) throws RemoteException {
            return null;
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public void sendHbmStateForSensor(boolean state, boolean isScreenOn) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
        public void sendMessageForSensor(int type, int value) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IFingerprintUiManager {
        static final int TRANSACTION_brightnessFloatToInt = 12;
        static final int TRANSACTION_brightnessIntToFloat = 13;
        static final int TRANSACTION_getCurrentLcmBrightness = 11;
        static final int TRANSACTION_getRealDisplayInfo = 23;
        static final int TRANSACTION_getWindowList = 21;
        static final int TRANSACTION_registerDisplayStateListener = 2;
        static final int TRANSACTION_registerFingerprintUi = 1;
        static final int TRANSACTION_registerSystemKeyListener = 4;
        static final int TRANSACTION_restoreBrightness = 15;
        static final int TRANSACTION_sendHbmStateForSensor = 26;
        static final int TRANSACTION_sendMessageForSensor = 27;
        static final int TRANSACTION_setTempBrightness = 14;
        static final int TRANSACTION_unregisterDisplayStateListener = 3;
        static final int TRANSACTION_unregisterSystemKeyListener = 5;
        static final int TRANSACTION_updateDoubleFingerprintVerifyApps = 22;

        public Stub() {
            attachInterface(this, IFingerprintUiManager.DESCRIPTOR);
        }

        public static IFingerprintUiManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IFingerprintUiManager.DESCRIPTOR);
            if (iin != null && (iin instanceof IFingerprintUiManager)) {
                return (IFingerprintUiManager) iin;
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
                data.enforceInterface(IFingerprintUiManager.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IFingerprintUiManager.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    IFingerprintUi _arg0 = IFingerprintUi.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerFingerprintUi(_arg0);
                    reply.writeNoException();
                    return true;
                case 2:
                    IDisplayStateListener _arg02 = IDisplayStateListener.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerDisplayStateListener(_arg02);
                    reply.writeNoException();
                    return true;
                case 3:
                    IDisplayStateListener _arg03 = IDisplayStateListener.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    unregisterDisplayStateListener(_arg03);
                    reply.writeNoException();
                    return true;
                case 4:
                    ISystemKeyListener _arg04 = ISystemKeyListener.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerSystemKeyListener(_arg04);
                    reply.writeNoException();
                    return true;
                case 5:
                    ISystemKeyListener _arg05 = ISystemKeyListener.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    unregisterSystemKeyListener(_arg05);
                    reply.writeNoException();
                    return true;
                case 6:
                case 7:
                case 8:
                case 9:
                case 10:
                case 16:
                case 17:
                case 18:
                case 19:
                case 20:
                case 24:
                case 25:
                default:
                    return super.onTransact(code, data, reply, flags);
                case 11:
                    int _result = getCurrentLcmBrightness();
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 12:
                    float _arg06 = data.readFloat();
                    data.enforceNoDataAvail();
                    int _result2 = brightnessFloatToInt(_arg06);
                    reply.writeNoException();
                    reply.writeInt(_result2);
                    return true;
                case 13:
                    int _arg07 = data.readInt();
                    data.enforceNoDataAvail();
                    float _result3 = brightnessIntToFloat(_arg07);
                    reply.writeNoException();
                    reply.writeFloat(_result3);
                    return true;
                case 14:
                    long _arg08 = data.readLong();
                    float _arg1 = data.readFloat();
                    data.enforceNoDataAvail();
                    boolean _result4 = setTempBrightness(_arg08, _arg1);
                    reply.writeNoException();
                    reply.writeBoolean(_result4);
                    return true;
                case 15:
                    long _arg09 = data.readLong();
                    data.enforceNoDataAvail();
                    restoreBrightness(_arg09);
                    reply.writeNoException();
                    return true;
                case 21:
                    List<WindowStatus> _result5 = getWindowList();
                    reply.writeNoException();
                    reply.writeTypedList(_result5, 1);
                    return true;
                case 22:
                    String[] _arg010 = data.createStringArray();
                    data.enforceNoDataAvail();
                    updateDoubleFingerprintVerifyApps(_arg010);
                    reply.writeNoException();
                    return true;
                case 23:
                    int _arg011 = data.readInt();
                    data.enforceNoDataAvail();
                    DisplayInfo _result6 = getRealDisplayInfo(_arg011);
                    reply.writeNoException();
                    reply.writeTypedObject(_result6, 1);
                    return true;
                case 26:
                    boolean _arg012 = data.readBoolean();
                    boolean _arg12 = data.readBoolean();
                    data.enforceNoDataAvail();
                    sendHbmStateForSensor(_arg012, _arg12);
                    reply.writeNoException();
                    return true;
                case 27:
                    int _arg013 = data.readInt();
                    int _arg13 = data.readInt();
                    data.enforceNoDataAvail();
                    sendMessageForSensor(_arg013, _arg13);
                    reply.writeNoException();
                    return true;
            }
        }

        private static class Proxy implements IFingerprintUiManager {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IFingerprintUiManager.DESCRIPTOR;
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public void registerFingerprintUi(IFingerprintUi callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public void registerDisplayStateListener(IDisplayStateListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public void unregisterDisplayStateListener(IDisplayStateListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public void registerSystemKeyListener(ISystemKeyListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public void unregisterSystemKeyListener(ISystemKeyListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public int getCurrentLcmBrightness() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public int brightnessFloatToInt(float brightnessState) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeFloat(brightnessState);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public float brightnessIntToFloat(int brightness) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeInt(brightness);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                    float _result = _reply.readFloat();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public boolean setTempBrightness(long displayId, float brightnessState) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeLong(displayId);
                    _data.writeFloat(brightnessState);
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public void restoreBrightness(long displayId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeLong(displayId);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public List<WindowStatus> getWindowList() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    this.mRemote.transact(21, _data, _reply, 0);
                    _reply.readException();
                    List<WindowStatus> _result = _reply.createTypedArrayList(WindowStatus.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public void updateDoubleFingerprintVerifyApps(String[] doubleFingerprintVerifyApps) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeStringArray(doubleFingerprintVerifyApps);
                    this.mRemote.transact(22, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public DisplayInfo getRealDisplayInfo(int displayId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeInt(displayId);
                    this.mRemote.transact(23, _data, _reply, 0);
                    _reply.readException();
                    DisplayInfo _result = (DisplayInfo) _reply.readTypedObject(DisplayInfo.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public void sendHbmStateForSensor(boolean state, boolean isScreenOn) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeBoolean(state);
                    _data.writeBoolean(isScreenOn);
                    this.mRemote.transact(26, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.ui.IFingerprintUiManager
            public void sendMessageForSensor(int type, int value) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IFingerprintUiManager.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(value);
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
