package com.vivo.clipboard;

import android.content.ClipData;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;

/* loaded from: classes.dex */
public interface IVivoSupClipboardResult extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.clipboard.IVivoSupClipboardResult";

    void notifyProgress(int i) throws RemoteException;

    void onLoadClipDataFailed(int i, String str) throws RemoteException;

    void onLoadClipDataSuccess(ClipData clipData) throws RemoteException;

    void onShowProgressDialog(String str, String str2) throws RemoteException;

    void sendBitmapResult(String str, IBinder iBinder) throws RemoteException;

    void sendResult(List<VivoSupClipData> list) throws RemoteException;

    public static class Default implements IVivoSupClipboardResult {
        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void sendResult(List<VivoSupClipData> result) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void notifyProgress(int progress) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void sendBitmapResult(String uriStr, IBinder bitmapBinder) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void onLoadClipDataFailed(int errorCode, String errorMsg) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void onLoadClipDataSuccess(ClipData clipData) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void onShowProgressDialog(String deviceName, String nickName) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoSupClipboardResult {
        static final int TRANSACTION_notifyProgress = 2;
        static final int TRANSACTION_onLoadClipDataFailed = 4;
        static final int TRANSACTION_onLoadClipDataSuccess = 5;
        static final int TRANSACTION_onShowProgressDialog = 6;
        static final int TRANSACTION_sendBitmapResult = 3;
        static final int TRANSACTION_sendResult = 1;

        public Stub() {
            attachInterface(this, IVivoSupClipboardResult.DESCRIPTOR);
        }

        public static IVivoSupClipboardResult asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoSupClipboardResult.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoSupClipboardResult)) {
                return (IVivoSupClipboardResult) iin;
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
                data.enforceInterface(IVivoSupClipboardResult.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoSupClipboardResult.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    List<VivoSupClipData> _arg0 = data.createTypedArrayList(VivoSupClipData.CREATOR);
                    data.enforceNoDataAvail();
                    sendResult(_arg0);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    data.enforceNoDataAvail();
                    notifyProgress(_arg02);
                    return true;
                case 3:
                    String _arg03 = data.readString();
                    IBinder _arg1 = data.readStrongBinder();
                    data.enforceNoDataAvail();
                    sendBitmapResult(_arg03, _arg1);
                    return true;
                case 4:
                    int _arg04 = data.readInt();
                    String _arg12 = data.readString();
                    data.enforceNoDataAvail();
                    onLoadClipDataFailed(_arg04, _arg12);
                    return true;
                case 5:
                    ClipData _arg05 = (ClipData) data.readTypedObject(ClipData.CREATOR);
                    data.enforceNoDataAvail();
                    onLoadClipDataSuccess(_arg05);
                    return true;
                case 6:
                    String _arg06 = data.readString();
                    String _arg13 = data.readString();
                    data.enforceNoDataAvail();
                    onShowProgressDialog(_arg06, _arg13);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoSupClipboardResult {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoSupClipboardResult.DESCRIPTOR;
            }

            @Override // com.vivo.clipboard.IVivoSupClipboardResult
            public void sendResult(List<VivoSupClipData> result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboardResult.DESCRIPTOR);
                    _data.writeTypedList(result, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboardResult
            public void notifyProgress(int progress) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboardResult.DESCRIPTOR);
                    _data.writeInt(progress);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboardResult
            public void sendBitmapResult(String uriStr, IBinder bitmapBinder) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboardResult.DESCRIPTOR);
                    _data.writeString(uriStr);
                    _data.writeStrongBinder(bitmapBinder);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboardResult
            public void onLoadClipDataFailed(int errorCode, String errorMsg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboardResult.DESCRIPTOR);
                    _data.writeInt(errorCode);
                    _data.writeString(errorMsg);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboardResult
            public void onLoadClipDataSuccess(ClipData clipData) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboardResult.DESCRIPTOR);
                    _data.writeTypedObject(clipData, 0);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboardResult
            public void onShowProgressDialog(String deviceName, String nickName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboardResult.DESCRIPTOR);
                    _data.writeString(deviceName);
                    _data.writeString(nickName);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
