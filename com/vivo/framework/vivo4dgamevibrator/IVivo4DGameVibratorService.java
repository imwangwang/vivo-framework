package com.vivo.framework.vivo4dgamevibrator;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public interface IVivo4DGameVibratorService extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService";

    void dualCarVibrate(int i, int i2, long j, long j2) throws RemoteException;

    void dualVibrate(float f, int i, long j, long j2) throws RemoteException;

    void funcOn(boolean z) throws RemoteException;

    void funcOnWithCar(boolean z, int i) throws RemoteException;

    void funcOnWithGun(boolean z, int i) throws RemoteException;

    void gameEvent(String str, int i) throws RemoteException;

    void gameVibratorType(int i) throws RemoteException;

    List get4DGameSkillSupportPkgs() throws RemoteException;

    Map get4DGameVibSupportPkgNames() throws RemoteException;

    Map get4DGameVibSupportPkgs() throws RemoteException;

    void qqCarVibrate(int i, long j, long j2) throws RemoteException;

    void vibrate(int i, long j, long j2) throws RemoteException;

    public static class Default implements IVivo4DGameVibratorService {
        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public void vibrate(int mod, long callTimeMillis, long vibrateMillis) throws RemoteException {
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public void dualVibrate(float channel, int direction, long callTimeMillis, long vibrateMillis) throws RemoteException {
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public void dualCarVibrate(int type, int channel, long callTimeMillis, long vibrateMillis) throws RemoteException {
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public void qqCarVibrate(int channel, long callTimeMillis, long vibrateMillis) throws RemoteException {
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public void funcOn(boolean on) throws RemoteException {
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public void funcOnWithGun(boolean on, int gunType) throws RemoteException {
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public void gameEvent(String gamePkgs, int event) throws RemoteException {
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public void gameVibratorType(int type) throws RemoteException {
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public Map get4DGameVibSupportPkgs() throws RemoteException {
            return null;
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public Map get4DGameVibSupportPkgNames() throws RemoteException {
            return null;
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public void funcOnWithCar(boolean on, int mode) throws RemoteException {
        }

        @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
        public List get4DGameSkillSupportPkgs() throws RemoteException {
            return null;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivo4DGameVibratorService {
        static final int TRANSACTION_dualCarVibrate = 3;
        static final int TRANSACTION_dualVibrate = 2;
        static final int TRANSACTION_funcOn = 5;
        static final int TRANSACTION_funcOnWithCar = 11;
        static final int TRANSACTION_funcOnWithGun = 6;
        static final int TRANSACTION_gameEvent = 7;
        static final int TRANSACTION_gameVibratorType = 8;
        static final int TRANSACTION_get4DGameSkillSupportPkgs = 12;
        static final int TRANSACTION_get4DGameVibSupportPkgNames = 10;
        static final int TRANSACTION_get4DGameVibSupportPkgs = 9;
        static final int TRANSACTION_qqCarVibrate = 4;
        static final int TRANSACTION_vibrate = 1;

        public Stub() {
            attachInterface(this, IVivo4DGameVibratorService.DESCRIPTOR);
        }

        public static IVivo4DGameVibratorService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivo4DGameVibratorService.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivo4DGameVibratorService)) {
                return (IVivo4DGameVibratorService) iin;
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
                data.enforceInterface(IVivo4DGameVibratorService.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivo4DGameVibratorService.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    long _arg1 = data.readLong();
                    long _arg2 = data.readLong();
                    data.enforceNoDataAvail();
                    vibrate(_arg0, _arg1, _arg2);
                    reply.writeNoException();
                    return true;
                case 2:
                    float _arg02 = data.readFloat();
                    int _arg12 = data.readInt();
                    long _arg22 = data.readLong();
                    long _arg3 = data.readLong();
                    data.enforceNoDataAvail();
                    dualVibrate(_arg02, _arg12, _arg22, _arg3);
                    reply.writeNoException();
                    return true;
                case 3:
                    int _arg03 = data.readInt();
                    int _arg13 = data.readInt();
                    long _arg23 = data.readLong();
                    long _arg32 = data.readLong();
                    data.enforceNoDataAvail();
                    dualCarVibrate(_arg03, _arg13, _arg23, _arg32);
                    reply.writeNoException();
                    return true;
                case 4:
                    int _arg04 = data.readInt();
                    long _arg14 = data.readLong();
                    long _arg24 = data.readLong();
                    data.enforceNoDataAvail();
                    qqCarVibrate(_arg04, _arg14, _arg24);
                    reply.writeNoException();
                    return true;
                case 5:
                    boolean _arg05 = data.readBoolean();
                    data.enforceNoDataAvail();
                    funcOn(_arg05);
                    reply.writeNoException();
                    return true;
                case 6:
                    boolean _arg06 = data.readBoolean();
                    int _arg15 = data.readInt();
                    data.enforceNoDataAvail();
                    funcOnWithGun(_arg06, _arg15);
                    reply.writeNoException();
                    return true;
                case 7:
                    String _arg07 = data.readString();
                    int _arg16 = data.readInt();
                    data.enforceNoDataAvail();
                    gameEvent(_arg07, _arg16);
                    reply.writeNoException();
                    return true;
                case 8:
                    int _arg08 = data.readInt();
                    data.enforceNoDataAvail();
                    gameVibratorType(_arg08);
                    reply.writeNoException();
                    return true;
                case 9:
                    Map _result = get4DGameVibSupportPkgs();
                    reply.writeNoException();
                    reply.writeMap(_result);
                    return true;
                case 10:
                    Map _result2 = get4DGameVibSupportPkgNames();
                    reply.writeNoException();
                    reply.writeMap(_result2);
                    return true;
                case 11:
                    boolean _arg09 = data.readBoolean();
                    int _arg17 = data.readInt();
                    data.enforceNoDataAvail();
                    funcOnWithCar(_arg09, _arg17);
                    reply.writeNoException();
                    return true;
                case 12:
                    List _result3 = get4DGameSkillSupportPkgs();
                    reply.writeNoException();
                    reply.writeList(_result3);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivo4DGameVibratorService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivo4DGameVibratorService.DESCRIPTOR;
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public void vibrate(int mod, long callTimeMillis, long vibrateMillis) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    _data.writeInt(mod);
                    _data.writeLong(callTimeMillis);
                    _data.writeLong(vibrateMillis);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public void dualVibrate(float channel, int direction, long callTimeMillis, long vibrateMillis) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    _data.writeFloat(channel);
                    _data.writeInt(direction);
                    _data.writeLong(callTimeMillis);
                    _data.writeLong(vibrateMillis);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public void dualCarVibrate(int type, int channel, long callTimeMillis, long vibrateMillis) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(channel);
                    _data.writeLong(callTimeMillis);
                    _data.writeLong(vibrateMillis);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public void qqCarVibrate(int channel, long callTimeMillis, long vibrateMillis) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    _data.writeInt(channel);
                    _data.writeLong(callTimeMillis);
                    _data.writeLong(vibrateMillis);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public void funcOn(boolean on) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    _data.writeBoolean(on);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public void funcOnWithGun(boolean on, int gunType) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    _data.writeBoolean(on);
                    _data.writeInt(gunType);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public void gameEvent(String gamePkgs, int event) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    _data.writeString(gamePkgs);
                    _data.writeInt(event);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public void gameVibratorType(int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    _data.writeInt(type);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public Map get4DGameVibSupportPkgs() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    ClassLoader cl = getClass().getClassLoader();
                    Map _result = _reply.readHashMap(cl);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public Map get4DGameVibSupportPkgNames() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    ClassLoader cl = getClass().getClassLoader();
                    Map _result = _reply.readHashMap(cl);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public void funcOnWithCar(boolean on, int mode) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    _data.writeBoolean(on);
                    _data.writeInt(mode);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.framework.vivo4dgamevibrator.IVivo4DGameVibratorService
            public List get4DGameSkillSupportPkgs() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivo4DGameVibratorService.DESCRIPTOR);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    ClassLoader cl = getClass().getClassLoader();
                    List _result = _reply.readArrayList(cl);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
