package android.telephony.vturbo;

import android.app.PendingIntent;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.telephony.vturbo.IVTurboNetworkInfoListener;

/* loaded from: classes.dex */
public interface IVTurboNetwork extends IInterface {
    public static final String DESCRIPTOR = "android.telephony.vturbo.IVTurboNetwork";

    int checkAuthenticated(int i) throws RemoteException;

    int getCurProcDualDataUsable() throws RemoteException;

    Bundle getNetworkCarrierInfo() throws RemoteException;

    Bundle getNetworkQoEInfo() throws RemoteException;

    Bundle getNetworkSystemInfo() throws RemoteException;

    String getVTurboNetworkVersion() throws RemoteException;

    Bundle getVTurboSatelliteAvailability(int i) throws RemoteException;

    int listenWithEventList(int i, IVTurboNetworkInfoListener iVTurboNetworkInfoListener) throws RemoteException;

    void receiveBeidouMessage(String[] strArr, PendingIntent pendingIntent) throws RemoteException;

    void sendBeidouMessage(String[] strArr, String str, double d, double d2, PendingIntent pendingIntent) throws RemoteException;

    public static class Default implements IVTurboNetwork {
        @Override // android.telephony.vturbo.IVTurboNetwork
        public int checkAuthenticated(int licenses) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.vturbo.IVTurboNetwork
        public String getVTurboNetworkVersion() throws RemoteException {
            return null;
        }

        @Override // android.telephony.vturbo.IVTurboNetwork
        public int listenWithEventList(int events, IVTurboNetworkInfoListener callback) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.vturbo.IVTurboNetwork
        public Bundle getNetworkQoEInfo() throws RemoteException {
            return null;
        }

        @Override // android.telephony.vturbo.IVTurboNetwork
        public Bundle getNetworkCarrierInfo() throws RemoteException {
            return null;
        }

        @Override // android.telephony.vturbo.IVTurboNetwork
        public Bundle getNetworkSystemInfo() throws RemoteException {
            return null;
        }

        @Override // android.telephony.vturbo.IVTurboNetwork
        public int getCurProcDualDataUsable() throws RemoteException {
            return 0;
        }

        @Override // android.telephony.vturbo.IVTurboNetwork
        public Bundle getVTurboSatelliteAvailability(int satelliteType) throws RemoteException {
            return null;
        }

        @Override // android.telephony.vturbo.IVTurboNetwork
        public void sendBeidouMessage(String[] receiveMobileList, String text, double longitude, double latitude, PendingIntent sentIntent) throws RemoteException {
        }

        @Override // android.telephony.vturbo.IVTurboNetwork
        public void receiveBeidouMessage(String[] filterList, PendingIntent receiveIntent) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVTurboNetwork {
        static final int TRANSACTION_checkAuthenticated = 1;
        static final int TRANSACTION_getCurProcDualDataUsable = 7;
        static final int TRANSACTION_getNetworkCarrierInfo = 5;
        static final int TRANSACTION_getNetworkQoEInfo = 4;
        static final int TRANSACTION_getNetworkSystemInfo = 6;
        static final int TRANSACTION_getVTurboNetworkVersion = 2;
        static final int TRANSACTION_getVTurboSatelliteAvailability = 8;
        static final int TRANSACTION_listenWithEventList = 3;
        static final int TRANSACTION_receiveBeidouMessage = 10;
        static final int TRANSACTION_sendBeidouMessage = 9;

        public Stub() {
            attachInterface(this, IVTurboNetwork.DESCRIPTOR);
        }

        public static IVTurboNetwork asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVTurboNetwork.DESCRIPTOR);
            if (iin != null && (iin instanceof IVTurboNetwork)) {
                return (IVTurboNetwork) iin;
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
                data.enforceInterface(IVTurboNetwork.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVTurboNetwork.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result = checkAuthenticated(_arg0);
                    reply.writeNoException();
                    reply.writeInt(_result);
                    return true;
                case 2:
                    String _result2 = getVTurboNetworkVersion();
                    reply.writeNoException();
                    reply.writeString(_result2);
                    return true;
                case 3:
                    int _arg02 = data.readInt();
                    IVTurboNetworkInfoListener _arg1 = IVTurboNetworkInfoListener.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    int _result3 = listenWithEventList(_arg02, _arg1);
                    reply.writeNoException();
                    reply.writeInt(_result3);
                    return true;
                case 4:
                    Bundle _result4 = getNetworkQoEInfo();
                    reply.writeNoException();
                    reply.writeTypedObject(_result4, 1);
                    return true;
                case 5:
                    Bundle _result5 = getNetworkCarrierInfo();
                    reply.writeNoException();
                    reply.writeTypedObject(_result5, 1);
                    return true;
                case 6:
                    Bundle _result6 = getNetworkSystemInfo();
                    reply.writeNoException();
                    reply.writeTypedObject(_result6, 1);
                    return true;
                case 7:
                    int _result7 = getCurProcDualDataUsable();
                    reply.writeNoException();
                    reply.writeInt(_result7);
                    return true;
                case 8:
                    int _arg03 = data.readInt();
                    data.enforceNoDataAvail();
                    Bundle _result8 = getVTurboSatelliteAvailability(_arg03);
                    reply.writeNoException();
                    reply.writeTypedObject(_result8, 1);
                    return true;
                case 9:
                    String[] _arg04 = data.createStringArray();
                    String _arg12 = data.readString();
                    double _arg2 = data.readDouble();
                    double _arg3 = data.readDouble();
                    PendingIntent _arg4 = (PendingIntent) data.readTypedObject(PendingIntent.CREATOR);
                    data.enforceNoDataAvail();
                    sendBeidouMessage(_arg04, _arg12, _arg2, _arg3, _arg4);
                    reply.writeNoException();
                    return true;
                case 10:
                    String[] _arg05 = data.createStringArray();
                    PendingIntent _arg13 = (PendingIntent) data.readTypedObject(PendingIntent.CREATOR);
                    data.enforceNoDataAvail();
                    receiveBeidouMessage(_arg05, _arg13);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVTurboNetwork {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVTurboNetwork.DESCRIPTOR;
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public int checkAuthenticated(int licenses) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    _data.writeInt(licenses);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public String getVTurboNetworkVersion() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public int listenWithEventList(int events, IVTurboNetworkInfoListener callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    _data.writeInt(events);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public Bundle getNetworkQoEInfo() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    Bundle _result = (Bundle) _reply.readTypedObject(Bundle.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public Bundle getNetworkCarrierInfo() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    Bundle _result = (Bundle) _reply.readTypedObject(Bundle.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public Bundle getNetworkSystemInfo() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    Bundle _result = (Bundle) _reply.readTypedObject(Bundle.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public int getCurProcDualDataUsable() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public Bundle getVTurboSatelliteAvailability(int satelliteType) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    _data.writeInt(satelliteType);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    Bundle _result = (Bundle) _reply.readTypedObject(Bundle.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public void sendBeidouMessage(String[] receiveMobileList, String text, double longitude, double latitude, PendingIntent sentIntent) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    _data.writeStringArray(receiveMobileList);
                    _data.writeString(text);
                    _data.writeDouble(longitude);
                    _data.writeDouble(latitude);
                    _data.writeTypedObject(sentIntent, 0);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.vturbo.IVTurboNetwork
            public void receiveBeidouMessage(String[] filterList, PendingIntent receiveIntent) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVTurboNetwork.DESCRIPTOR);
                    _data.writeStringArray(filterList);
                    _data.writeTypedObject(receiveIntent, 0);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
