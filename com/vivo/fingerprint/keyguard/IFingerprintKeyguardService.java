package com.vivo.fingerprint.keyguard;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.view.KeyEvent;
import com.vivo.fingerprint.keyguard.IFingerprintKeyguardCallback;

/* loaded from: classes.dex */
public interface IFingerprintKeyguardService extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.fingerprint.keyguard.IFingerprintKeyguardService";

    void onBootCompleted(Bundle bundle) throws RemoteException;

    void onBootMessageDialogShown(boolean z) throws RemoteException;

    void onCredentialVerified(int i) throws RemoteException;

    void onFaceAuthenticated(int i) throws RemoteException;

    void onFingerprintCanBeTouch(boolean z) throws RemoteException;

    void onFingerprintRemoved(int i) throws RemoteException;

    void onFingerprintWakeUpFinished() throws RemoteException;

    void onFinishedGoingToSleep(int i, boolean z) throws RemoteException;

    void onFinishedWakingUp() throws RemoteException;

    void onInteractiveChanged(boolean z) throws RemoteException;

    void onKeyguardMsgChanged(String str, String str2, String str3) throws RemoteException;

    void onKeyguardOccluded(boolean z) throws RemoteException;

    void onKeyguardShown(boolean z) throws RemoteException;

    void onMotionEventAction(boolean z) throws RemoteException;

    void onScreenTurnedOff() throws RemoteException;

    void onScreenTurnedOn() throws RemoteException;

    void onScreenTurningOff() throws RemoteException;

    void onScreenTurningOn() throws RemoteException;

    void onSoftKeyboardShown(boolean z) throws RemoteException;

    void onStartedGoingToSleep(int i) throws RemoteException;

    void onStartedWakingUp(int i) throws RemoteException;

    void onSystemKey(KeyEvent keyEvent, boolean z) throws RemoteException;

    void onSystemReady() throws RemoteException;

    void onTakeScreenshot() throws RemoteException;

    void setCurrentUser(int i) throws RemoteException;

    void setKeyguardCallback(IFingerprintKeyguardCallback iFingerprintKeyguardCallback, boolean z) throws RemoteException;

    public static class Default implements IFingerprintKeyguardService {
        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void setKeyguardCallback(IFingerprintKeyguardCallback callback, boolean keyguardServiceConnected) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onBootCompleted(Bundle savedInstanceState) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onSystemReady() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void setCurrentUser(int userId) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onStartedGoingToSleep(int reason) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onFinishedGoingToSleep(int reason, boolean cameraGestureTriggered) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onStartedWakingUp(int reason) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onFinishedWakingUp() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onScreenTurningOn() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onScreenTurnedOn() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onScreenTurningOff() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onScreenTurnedOff() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onKeyguardShown(boolean showing) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onKeyguardOccluded(boolean occluded) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onSoftKeyboardShown(boolean showing) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onTakeScreenshot() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onFingerprintRemoved(int remain) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onSystemKey(KeyEvent event, boolean showing) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onBootMessageDialogShown(boolean showing) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onFaceAuthenticated(int status) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onCredentialVerified(int stage) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onInteractiveChanged(boolean interactive) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onFingerprintWakeUpFinished() throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onFingerprintCanBeTouch(boolean canBeTouch) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onMotionEventAction(boolean isDown) throws RemoteException {
        }

        @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
        public void onKeyguardMsgChanged(String msgType, String msg, String extra) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IFingerprintKeyguardService {
        static final int TRANSACTION_onBootCompleted = 2;
        static final int TRANSACTION_onBootMessageDialogShown = 23;
        static final int TRANSACTION_onCredentialVerified = 25;
        static final int TRANSACTION_onFaceAuthenticated = 24;
        static final int TRANSACTION_onFingerprintCanBeTouch = 28;
        static final int TRANSACTION_onFingerprintRemoved = 21;
        static final int TRANSACTION_onFingerprintWakeUpFinished = 27;
        static final int TRANSACTION_onFinishedGoingToSleep = 6;
        static final int TRANSACTION_onFinishedWakingUp = 8;
        static final int TRANSACTION_onInteractiveChanged = 26;
        static final int TRANSACTION_onKeyguardMsgChanged = 30;
        static final int TRANSACTION_onKeyguardOccluded = 14;
        static final int TRANSACTION_onKeyguardShown = 13;
        static final int TRANSACTION_onMotionEventAction = 29;
        static final int TRANSACTION_onScreenTurnedOff = 12;
        static final int TRANSACTION_onScreenTurnedOn = 10;
        static final int TRANSACTION_onScreenTurningOff = 11;
        static final int TRANSACTION_onScreenTurningOn = 9;
        static final int TRANSACTION_onSoftKeyboardShown = 15;
        static final int TRANSACTION_onStartedGoingToSleep = 5;
        static final int TRANSACTION_onStartedWakingUp = 7;
        static final int TRANSACTION_onSystemKey = 22;
        static final int TRANSACTION_onSystemReady = 3;
        static final int TRANSACTION_onTakeScreenshot = 16;
        static final int TRANSACTION_setCurrentUser = 4;
        static final int TRANSACTION_setKeyguardCallback = 1;

        public Stub() {
            attachInterface(this, IFingerprintKeyguardService.DESCRIPTOR);
        }

        public static IFingerprintKeyguardService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IFingerprintKeyguardService.DESCRIPTOR);
            if (iin != null && (iin instanceof IFingerprintKeyguardService)) {
                return (IFingerprintKeyguardService) iin;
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
                data.enforceInterface(IFingerprintKeyguardService.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IFingerprintKeyguardService.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    IFingerprintKeyguardCallback _arg0 = IFingerprintKeyguardCallback.Stub.asInterface(data.readStrongBinder());
                    boolean _arg1 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setKeyguardCallback(_arg0, _arg1);
                    return true;
                case 2:
                    Bundle _arg02 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    data.enforceNoDataAvail();
                    onBootCompleted(_arg02);
                    return true;
                case 3:
                    onSystemReady();
                    return true;
                case 4:
                    int _arg03 = data.readInt();
                    data.enforceNoDataAvail();
                    setCurrentUser(_arg03);
                    return true;
                case 5:
                    int _arg04 = data.readInt();
                    data.enforceNoDataAvail();
                    onStartedGoingToSleep(_arg04);
                    return true;
                case 6:
                    int _arg05 = data.readInt();
                    boolean _arg12 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onFinishedGoingToSleep(_arg05, _arg12);
                    return true;
                case 7:
                    int _arg06 = data.readInt();
                    data.enforceNoDataAvail();
                    onStartedWakingUp(_arg06);
                    return true;
                case 8:
                    onFinishedWakingUp();
                    return true;
                case 9:
                    onScreenTurningOn();
                    return true;
                case 10:
                    onScreenTurnedOn();
                    return true;
                case 11:
                    onScreenTurningOff();
                    return true;
                case 12:
                    onScreenTurnedOff();
                    return true;
                case 13:
                    boolean _arg07 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onKeyguardShown(_arg07);
                    return true;
                case 14:
                    boolean _arg08 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onKeyguardOccluded(_arg08);
                    return true;
                case 15:
                    boolean _arg09 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onSoftKeyboardShown(_arg09);
                    return true;
                case 16:
                    onTakeScreenshot();
                    return true;
                case 17:
                case 18:
                case 19:
                case 20:
                default:
                    return super.onTransact(code, data, reply, flags);
                case 21:
                    int _arg010 = data.readInt();
                    data.enforceNoDataAvail();
                    onFingerprintRemoved(_arg010);
                    return true;
                case 22:
                    KeyEvent _arg011 = (KeyEvent) data.readTypedObject(KeyEvent.CREATOR);
                    boolean _arg13 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onSystemKey(_arg011, _arg13);
                    return true;
                case 23:
                    boolean _arg012 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onBootMessageDialogShown(_arg012);
                    return true;
                case 24:
                    int _arg013 = data.readInt();
                    data.enforceNoDataAvail();
                    onFaceAuthenticated(_arg013);
                    return true;
                case 25:
                    int _arg014 = data.readInt();
                    data.enforceNoDataAvail();
                    onCredentialVerified(_arg014);
                    return true;
                case 26:
                    boolean _arg015 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onInteractiveChanged(_arg015);
                    return true;
                case 27:
                    onFingerprintWakeUpFinished();
                    return true;
                case 28:
                    boolean _arg016 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onFingerprintCanBeTouch(_arg016);
                    return true;
                case 29:
                    boolean _arg017 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onMotionEventAction(_arg017);
                    return true;
                case 30:
                    String _arg018 = data.readString();
                    String _arg14 = data.readString();
                    String _arg2 = data.readString();
                    data.enforceNoDataAvail();
                    onKeyguardMsgChanged(_arg018, _arg14, _arg2);
                    return true;
            }
        }

        private static class Proxy implements IFingerprintKeyguardService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IFingerprintKeyguardService.DESCRIPTOR;
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void setKeyguardCallback(IFingerprintKeyguardCallback callback, boolean keyguardServiceConnected) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    _data.writeBoolean(keyguardServiceConnected);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onBootCompleted(Bundle savedInstanceState) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeTypedObject(savedInstanceState, 0);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onSystemReady() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void setCurrentUser(int userId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeInt(userId);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onStartedGoingToSleep(int reason) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeInt(reason);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onFinishedGoingToSleep(int reason, boolean cameraGestureTriggered) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeInt(reason);
                    _data.writeBoolean(cameraGestureTriggered);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onStartedWakingUp(int reason) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeInt(reason);
                    this.mRemote.transact(7, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onFinishedWakingUp() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    this.mRemote.transact(8, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onScreenTurningOn() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    this.mRemote.transact(9, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onScreenTurnedOn() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    this.mRemote.transact(10, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onScreenTurningOff() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    this.mRemote.transact(11, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onScreenTurnedOff() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    this.mRemote.transact(12, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onKeyguardShown(boolean showing) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeBoolean(showing);
                    this.mRemote.transact(13, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onKeyguardOccluded(boolean occluded) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeBoolean(occluded);
                    this.mRemote.transact(14, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onSoftKeyboardShown(boolean showing) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeBoolean(showing);
                    this.mRemote.transact(15, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onTakeScreenshot() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    this.mRemote.transact(16, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onFingerprintRemoved(int remain) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeInt(remain);
                    this.mRemote.transact(21, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onSystemKey(KeyEvent event, boolean showing) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeTypedObject(event, 0);
                    _data.writeBoolean(showing);
                    this.mRemote.transact(22, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onBootMessageDialogShown(boolean showing) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeBoolean(showing);
                    this.mRemote.transact(23, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onFaceAuthenticated(int status) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeInt(status);
                    this.mRemote.transact(24, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onCredentialVerified(int stage) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeInt(stage);
                    this.mRemote.transact(25, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onInteractiveChanged(boolean interactive) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeBoolean(interactive);
                    this.mRemote.transact(26, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onFingerprintWakeUpFinished() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    this.mRemote.transact(27, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onFingerprintCanBeTouch(boolean canBeTouch) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeBoolean(canBeTouch);
                    this.mRemote.transact(28, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onMotionEventAction(boolean isDown) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeBoolean(isDown);
                    this.mRemote.transact(29, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.fingerprint.keyguard.IFingerprintKeyguardService
            public void onKeyguardMsgChanged(String msgType, String msg, String extra) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IFingerprintKeyguardService.DESCRIPTOR);
                    _data.writeString(msgType);
                    _data.writeString(msg);
                    _data.writeString(extra);
                    this.mRemote.transact(30, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
