package com.vivo.clipboard;

import android.content.ClipData;
import android.net.Uri;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.clipboard.IVivoSupClipboardResult;
import java.util.List;

/* loaded from: classes.dex */
public interface IVivoSupClipboard extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.clipboard.IVivoSupClipboard";

    void cancelLoadRemotePrimaryClip(int i) throws RemoteException;

    void getBitmapFromUri(Uri uri, int i, IVivoSupClipboardResult iVivoSupClipboardResult) throws RemoteException;

    void getBitmapFromUris(List<Uri> list, int i, IVivoSupClipboardResult iVivoSupClipboardResult) throws RemoteException;

    void hideClipboard(int i) throws RemoteException;

    void loadRemoteClipData(ClipData clipData, int i, IVivoSupClipboardResult iVivoSupClipboardResult) throws RemoteException;

    void setPrimaryClip(ClipData clipData, int i, IVivoSupClipboardResult iVivoSupClipboardResult) throws RemoteException;

    void showClipboard(int i) throws RemoteException;

    void wakeupClipboardRemote(int i) throws RemoteException;

    public static class Default implements IVivoSupClipboard {
        @Override // com.vivo.clipboard.IVivoSupClipboard
        public void setPrimaryClip(ClipData clipData, int userId, IVivoSupClipboardResult result) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboard
        public void showClipboard(int userId) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboard
        public void hideClipboard(int userId) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboard
        public void getBitmapFromUri(Uri uri, int userId, IVivoSupClipboardResult result) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboard
        public void getBitmapFromUris(List<Uri> uris, int userId, IVivoSupClipboardResult result) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboard
        public void wakeupClipboardRemote(int userId) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboard
        public void loadRemoteClipData(ClipData clipData, int userId, IVivoSupClipboardResult result) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoSupClipboard
        public void cancelLoadRemotePrimaryClip(int userId) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoSupClipboard {
        static final int TRANSACTION_cancelLoadRemotePrimaryClip = 8;
        static final int TRANSACTION_getBitmapFromUri = 4;
        static final int TRANSACTION_getBitmapFromUris = 5;
        static final int TRANSACTION_hideClipboard = 3;
        static final int TRANSACTION_loadRemoteClipData = 7;
        static final int TRANSACTION_setPrimaryClip = 1;
        static final int TRANSACTION_showClipboard = 2;
        static final int TRANSACTION_wakeupClipboardRemote = 6;

        public Stub() {
            attachInterface(this, IVivoSupClipboard.DESCRIPTOR);
        }

        public static IVivoSupClipboard asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoSupClipboard.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoSupClipboard)) {
                return (IVivoSupClipboard) iin;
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
                data.enforceInterface(IVivoSupClipboard.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoSupClipboard.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    ClipData _arg0 = (ClipData) data.readTypedObject(ClipData.CREATOR);
                    int _arg1 = data.readInt();
                    IVivoSupClipboardResult _arg2 = IVivoSupClipboardResult.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    setPrimaryClip(_arg0, _arg1, _arg2);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    data.enforceNoDataAvail();
                    showClipboard(_arg02);
                    return true;
                case 3:
                    int _arg03 = data.readInt();
                    data.enforceNoDataAvail();
                    hideClipboard(_arg03);
                    return true;
                case 4:
                    Uri _arg04 = (Uri) data.readTypedObject(Uri.CREATOR);
                    int _arg12 = data.readInt();
                    IVivoSupClipboardResult _arg22 = IVivoSupClipboardResult.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    getBitmapFromUri(_arg04, _arg12, _arg22);
                    return true;
                case 5:
                    List<Uri> _arg05 = data.createTypedArrayList(Uri.CREATOR);
                    int _arg13 = data.readInt();
                    IVivoSupClipboardResult _arg23 = IVivoSupClipboardResult.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    getBitmapFromUris(_arg05, _arg13, _arg23);
                    return true;
                case 6:
                    int _arg06 = data.readInt();
                    data.enforceNoDataAvail();
                    wakeupClipboardRemote(_arg06);
                    return true;
                case 7:
                    ClipData _arg07 = (ClipData) data.readTypedObject(ClipData.CREATOR);
                    int _arg14 = data.readInt();
                    IVivoSupClipboardResult _arg24 = IVivoSupClipboardResult.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    loadRemoteClipData(_arg07, _arg14, _arg24);
                    return true;
                case 8:
                    int _arg08 = data.readInt();
                    data.enforceNoDataAvail();
                    cancelLoadRemotePrimaryClip(_arg08);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoSupClipboard {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoSupClipboard.DESCRIPTOR;
            }

            @Override // com.vivo.clipboard.IVivoSupClipboard
            public void setPrimaryClip(ClipData clipData, int userId, IVivoSupClipboardResult result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboard.DESCRIPTOR);
                    _data.writeTypedObject(clipData, 0);
                    _data.writeInt(userId);
                    _data.writeStrongInterface(result);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboard
            public void showClipboard(int userId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboard.DESCRIPTOR);
                    _data.writeInt(userId);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboard
            public void hideClipboard(int userId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboard.DESCRIPTOR);
                    _data.writeInt(userId);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboard
            public void getBitmapFromUri(Uri uri, int userId, IVivoSupClipboardResult result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboard.DESCRIPTOR);
                    _data.writeTypedObject(uri, 0);
                    _data.writeInt(userId);
                    _data.writeStrongInterface(result);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboard
            public void getBitmapFromUris(List<Uri> uris, int userId, IVivoSupClipboardResult result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboard.DESCRIPTOR);
                    _data.writeTypedList(uris, 0);
                    _data.writeInt(userId);
                    _data.writeStrongInterface(result);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboard
            public void wakeupClipboardRemote(int userId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboard.DESCRIPTOR);
                    _data.writeInt(userId);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboard
            public void loadRemoteClipData(ClipData clipData, int userId, IVivoSupClipboardResult result) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboard.DESCRIPTOR);
                    _data.writeTypedObject(clipData, 0);
                    _data.writeInt(userId);
                    _data.writeStrongInterface(result);
                    this.mRemote.transact(7, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboard
            public void cancelLoadRemotePrimaryClip(int userId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSupClipboard.DESCRIPTOR);
                    _data.writeInt(userId);
                    this.mRemote.transact(8, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
