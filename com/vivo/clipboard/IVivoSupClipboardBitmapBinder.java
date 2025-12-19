package com.vivo.clipboard;

import android.graphics.Bitmap;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;

/* loaded from: classes.dex */
public interface IVivoSupClipboardBitmapBinder extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.clipboard.IVivoSupClipboardBitmapBinder";

    Bitmap getBitmap() throws RemoteException;

    List<Bitmap> getBitmaps() throws RemoteException;

    public static class Default implements IVivoSupClipboardBitmapBinder {
        @Override // com.vivo.clipboard.IVivoSupClipboardBitmapBinder
        public Bitmap getBitmap() throws RemoteException {
            return null;
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardBitmapBinder
        public List<Bitmap> getBitmaps() throws RemoteException {
            return null;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoSupClipboardBitmapBinder {
        static final int TRANSACTION_getBitmap = 1;
        static final int TRANSACTION_getBitmaps = 2;

        public Stub() {
            attachInterface(this, IVivoSupClipboardBitmapBinder.DESCRIPTOR);
        }

        public static IVivoSupClipboardBitmapBinder asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoSupClipboardBitmapBinder.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoSupClipboardBitmapBinder)) {
                return (IVivoSupClipboardBitmapBinder) iin;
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
                data.enforceInterface(IVivoSupClipboardBitmapBinder.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoSupClipboardBitmapBinder.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    Bitmap _result = getBitmap();
                    reply.writeNoException();
                    reply.writeTypedObject(_result, 1);
                    return true;
                case 2:
                    List<Bitmap> _result2 = getBitmaps();
                    reply.writeNoException();
                    reply.writeTypedList(_result2, 1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoSupClipboardBitmapBinder {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoSupClipboardBitmapBinder.DESCRIPTOR;
            }

            @Override // com.vivo.clipboard.IVivoSupClipboardBitmapBinder
            public Bitmap getBitmap() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoSupClipboardBitmapBinder.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    Bitmap _result = (Bitmap) _reply.readTypedObject(Bitmap.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoSupClipboardBitmapBinder
            public List<Bitmap> getBitmaps() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoSupClipboardBitmapBinder.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    List<Bitmap> _result = _reply.createTypedArrayList(Bitmap.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
