package com.vivo.aiengine.abilityhub.binder;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.aiengine.abilityhub.BridgeRequest;
import com.vivo.aiengine.abilityhub.BridgeResponse;
import com.vivo.aiengine.abilityhub.IBridgeClient;
import com.vivo.aiengine.abilityhub.IMixBridgeServer;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;

/* loaded from: classes.dex */
public abstract class MixBridgeServerStub extends Binder implements IMixBridgeServer, IInterface {
    private static final String DESCRIPTOR = "com.vivo.aiengine.abilityhub.IMixBridgeServer";
    static final int TRANSACTION_createBridge = 1;
    static final int TRANSACTION_destroyBridge = 2;
    static final int TRANSACTION_queryAsync = 7;
    static final int TRANSACTION_querySync = 6;
    static final int TRANSACTION_subscribe = 3;
    static final int TRANSACTION_unsubscribe = 4;
    static final int TRANSACTION_unsubscribeAll = 5;

    public MixBridgeServerStub() {
        attachInterface(this, DESCRIPTOR);
    }

    public static IMixBridgeServer asInterface(IBinder obj) {
        if (obj == null) {
            return null;
        }
        IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
        if (iin != null && (iin instanceof IMixBridgeServer)) {
            return (IMixBridgeServer) iin;
        }
        return new Proxy(obj);
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this;
    }

    @Override // android.os.Binder
    public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        BridgeRequest _arg0;
        BridgeRequest _arg02;
        try {
            switch (code) {
                case 1:
                    data.enforceInterface(DESCRIPTOR);
                    IBridgeClient _arg03 = BridgeClientStub.asInterface(data.readStrongBinder());
                    String _arg1 = data.readString();
                    int _arg2 = data.readInt();
                    BridgeResponse _result = createBridge(_arg03, _arg1, _arg2);
                    reply.writeNoException();
                    if (_result != null) {
                        reply.writeInt(1);
                        _result.writeToParcel(reply, 1);
                    } else {
                        reply.writeInt(0);
                    }
                    return true;
                case 2:
                    data.enforceInterface(DESCRIPTOR);
                    String _arg04 = data.readString();
                    int _arg12 = data.readInt();
                    BridgeResponse _result2 = destroyBridge(_arg04, _arg12);
                    reply.writeNoException();
                    if (_result2 != null) {
                        reply.writeInt(1);
                        _result2.writeToParcel(reply, 1);
                    } else {
                        reply.writeInt(0);
                    }
                    return true;
                case 3:
                    data.enforceInterface(DESCRIPTOR);
                    ArrayList<BridgeRequest> _arg05 = data.createTypedArrayList(BridgeRequest.CREATOR);
                    BridgeResponse _result3 = subscribe(_arg05);
                    reply.writeNoException();
                    if (_result3 != null) {
                        reply.writeInt(1);
                        _result3.writeToParcel(reply, 1);
                    } else {
                        reply.writeInt(0);
                    }
                    return true;
                case 4:
                    data.enforceInterface(DESCRIPTOR);
                    ArrayList<BridgeRequest> _arg06 = data.createTypedArrayList(BridgeRequest.CREATOR);
                    BridgeResponse _result4 = unsubscribe(_arg06);
                    reply.writeNoException();
                    if (_result4 != null) {
                        reply.writeInt(1);
                        _result4.writeToParcel(reply, 1);
                    } else {
                        reply.writeInt(0);
                    }
                    return true;
                case 5:
                    data.enforceInterface(DESCRIPTOR);
                    String _arg07 = data.readString();
                    int _arg13 = data.readInt();
                    BridgeResponse _result5 = unsubscribeAll(_arg07, _arg13);
                    reply.writeNoException();
                    if (_result5 != null) {
                        reply.writeInt(1);
                        _result5.writeToParcel(reply, 1);
                    } else {
                        reply.writeInt(0);
                    }
                    return true;
                case 6:
                    data.enforceInterface(DESCRIPTOR);
                    if (data.readInt() != 0) {
                        _arg0 = BridgeRequest.CREATOR.createFromParcel(data);
                    } else {
                        _arg0 = null;
                    }
                    BridgeResponse _result6 = querySync(_arg0);
                    reply.writeNoException();
                    if (_result6 != null) {
                        reply.writeInt(1);
                        _result6.writeToParcel(reply, 1);
                    } else {
                        reply.writeInt(0);
                    }
                    return true;
                case 7:
                    data.enforceInterface(DESCRIPTOR);
                    if (data.readInt() != 0) {
                        _arg02 = BridgeRequest.CREATOR.createFromParcel(data);
                    } else {
                        _arg02 = null;
                    }
                    queryAsync(_arg02);
                    return true;
                case 1598968902:
                    reply.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        } catch (Exception e) {
            throw new RemoteException(e.getMessage());
        }
    }

    private static class Proxy implements IMixBridgeServer, IInterface {
        private IBinder mRemote;

        Proxy(IBinder remote) {
            this.mRemote = remote;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this.mRemote;
        }

        public String getInterfaceDescriptor() {
            return MixBridgeServerStub.DESCRIPTOR;
        }

        @Override // com.vivo.aiengine.abilityhub.IMixBridgeServer
        public BridgeResponse createBridge(IBridgeClient bridgeCallback, String pkgName, int pid) throws RemoteException {
            BridgeResponse _result;
            Parcel _data = Parcel.obtain();
            Parcel _reply = Parcel.obtain();
            try {
                _data.writeInterfaceToken(MixBridgeServerStub.DESCRIPTOR);
                IBinder binder = null;
                if (bridgeCallback != null) {
                    if (bridgeCallback instanceof BridgeClientStub) {
                        binder = ((BridgeClientStub) bridgeCallback).asBinder();
                    } else {
                        VLog.d("BridgeServerV2Stub", "bridgeCallback not AIDL interface");
                    }
                }
                _data.writeStrongBinder(binder);
                _data.writeString(pkgName);
                _data.writeInt(pid);
                this.mRemote.transact(1, _data, _reply, 0);
                _reply.readException();
                if (_reply.readInt() != 0) {
                    _result = BridgeResponse.CREATOR.createFromParcel(_reply);
                } else {
                    _result = null;
                }
                return _result;
            } finally {
                _reply.recycle();
                _data.recycle();
            }
        }

        @Override // com.vivo.aiengine.abilityhub.IMixBridgeServer
        public BridgeResponse destroyBridge(String pkgName, int pid) throws RemoteException {
            BridgeResponse _result;
            Parcel _data = Parcel.obtain();
            Parcel _reply = Parcel.obtain();
            try {
                _data.writeInterfaceToken(MixBridgeServerStub.DESCRIPTOR);
                _data.writeString(pkgName);
                _data.writeInt(pid);
                this.mRemote.transact(2, _data, _reply, 0);
                _reply.readException();
                if (_reply.readInt() != 0) {
                    _result = BridgeResponse.CREATOR.createFromParcel(_reply);
                } else {
                    _result = null;
                }
                return _result;
            } finally {
                _reply.recycle();
                _data.recycle();
            }
        }

        @Override // com.vivo.aiengine.abilityhub.IMixBridgeServer
        public BridgeResponse subscribe(ArrayList<BridgeRequest> requestList) throws RemoteException {
            BridgeResponse _result;
            Parcel _data = Parcel.obtain();
            Parcel _reply = Parcel.obtain();
            try {
                _data.writeInterfaceToken(MixBridgeServerStub.DESCRIPTOR);
                _data.writeTypedList(requestList);
                this.mRemote.transact(3, _data, _reply, 0);
                _reply.readException();
                if (_reply.readInt() != 0) {
                    _result = BridgeResponse.CREATOR.createFromParcel(_reply);
                } else {
                    _result = null;
                }
                return _result;
            } finally {
                _reply.recycle();
                _data.recycle();
            }
        }

        @Override // com.vivo.aiengine.abilityhub.IMixBridgeServer
        public BridgeResponse unsubscribe(ArrayList<BridgeRequest> requestList) throws RemoteException {
            BridgeResponse _result;
            Parcel _data = Parcel.obtain();
            Parcel _reply = Parcel.obtain();
            try {
                _data.writeInterfaceToken(MixBridgeServerStub.DESCRIPTOR);
                _data.writeTypedList(requestList);
                this.mRemote.transact(4, _data, _reply, 0);
                _reply.readException();
                if (_reply.readInt() != 0) {
                    _result = BridgeResponse.CREATOR.createFromParcel(_reply);
                } else {
                    _result = null;
                }
                return _result;
            } finally {
                _reply.recycle();
                _data.recycle();
            }
        }

        @Override // com.vivo.aiengine.abilityhub.IMixBridgeServer
        public BridgeResponse unsubscribeAll(String pkgName, int pid) throws RemoteException {
            BridgeResponse _result;
            Parcel _data = Parcel.obtain();
            Parcel _reply = Parcel.obtain();
            try {
                _data.writeInterfaceToken(MixBridgeServerStub.DESCRIPTOR);
                _data.writeString(pkgName);
                _data.writeInt(pid);
                this.mRemote.transact(5, _data, _reply, 0);
                _reply.readException();
                if (_reply.readInt() != 0) {
                    _result = BridgeResponse.CREATOR.createFromParcel(_reply);
                } else {
                    _result = null;
                }
                return _result;
            } finally {
                _reply.recycle();
                _data.recycle();
            }
        }

        @Override // com.vivo.aiengine.abilityhub.IMixBridgeServer
        public BridgeResponse querySync(BridgeRequest request) throws RemoteException {
            BridgeResponse _result;
            Parcel _data = Parcel.obtain();
            Parcel _reply = Parcel.obtain();
            try {
                _data.writeInterfaceToken(MixBridgeServerStub.DESCRIPTOR);
                if (request != null) {
                    _data.writeInt(1);
                    request.writeToParcel(_data, 0);
                } else {
                    _data.writeInt(0);
                }
                this.mRemote.transact(6, _data, _reply, 0);
                _reply.readException();
                if (_reply.readInt() != 0) {
                    _result = BridgeResponse.CREATOR.createFromParcel(_reply);
                } else {
                    _result = null;
                }
                return _result;
            } finally {
                _reply.recycle();
                _data.recycle();
            }
        }

        @Override // com.vivo.aiengine.abilityhub.IMixBridgeServer
        public void queryAsync(BridgeRequest request) throws RemoteException {
            Parcel _data = Parcel.obtain();
            try {
                _data.writeInterfaceToken(MixBridgeServerStub.DESCRIPTOR);
                if (request != null) {
                    _data.writeInt(1);
                    request.writeToParcel(_data, 0);
                } else {
                    _data.writeInt(0);
                }
                this.mRemote.transact(7, _data, null, 1);
            } finally {
                _data.recycle();
            }
        }
    }
}
