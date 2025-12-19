package com.vivo.clipboard;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;

/* loaded from: classes.dex */
public interface IVivoClipIntercept extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.clipboard.IVivoClipIntercept";

    void updataClipInterceptData(VivoClipInterceptData vivoClipInterceptData) throws RemoteException;

    void updataClipInterceptDatas(List<VivoClipInterceptData> list) throws RemoteException;

    public static class Default implements IVivoClipIntercept {
        @Override // com.vivo.clipboard.IVivoClipIntercept
        public void updataClipInterceptData(VivoClipInterceptData data) throws RemoteException {
        }

        @Override // com.vivo.clipboard.IVivoClipIntercept
        public void updataClipInterceptDatas(List<VivoClipInterceptData> datas) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoClipIntercept {
        static final int TRANSACTION_updataClipInterceptData = 1;
        static final int TRANSACTION_updataClipInterceptDatas = 2;

        public Stub() {
            attachInterface(this, IVivoClipIntercept.DESCRIPTOR);
        }

        public static IVivoClipIntercept asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoClipIntercept.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoClipIntercept)) {
                return (IVivoClipIntercept) iin;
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
                data.enforceInterface(IVivoClipIntercept.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoClipIntercept.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    VivoClipInterceptData _arg0 = (VivoClipInterceptData) data.readTypedObject(VivoClipInterceptData.CREATOR);
                    data.enforceNoDataAvail();
                    updataClipInterceptData(_arg0);
                    return true;
                case 2:
                    List<VivoClipInterceptData> _arg02 = data.createTypedArrayList(VivoClipInterceptData.CREATOR);
                    data.enforceNoDataAvail();
                    updataClipInterceptDatas(_arg02);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoClipIntercept {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoClipIntercept.DESCRIPTOR;
            }

            @Override // com.vivo.clipboard.IVivoClipIntercept
            public void updataClipInterceptData(VivoClipInterceptData data) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoClipIntercept.DESCRIPTOR);
                    _data.writeTypedObject(data, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.clipboard.IVivoClipIntercept
            public void updataClipInterceptDatas(List<VivoClipInterceptData> datas) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoClipIntercept.DESCRIPTOR);
                    _data.writeTypedList(datas, 0);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
