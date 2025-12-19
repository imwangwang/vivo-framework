package android.app;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public abstract class AppAsyncBinderImpl extends Binder implements IVivoAppAysncBinder {
    public static IVivoAppAysncBinder asInterface(IBinder obj) {
        if (obj == null) {
            return null;
        }
        IVivoAppAysncBinder asyncBinder = (IVivoAppAysncBinder) obj.queryLocalInterface(IVivoAppAysncBinder.DESCRIPTOR);
        if (asyncBinder != null) {
            return asyncBinder;
        }
        return new AppAsyncBinderImplProxy(obj);
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this;
    }

    private static class AppAsyncBinderImplProxy implements IVivoAppAysncBinder {
        private IBinder mRemote;

        public AppAsyncBinderImplProxy(IBinder mRemote) {
            this.mRemote = mRemote;
        }

        @Override // android.app.IVivoAppAysncBinder
        public void onTransactionDone(String owner, int transactionId, int sequenceId, Bundle other) throws RemoteException {
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                data.writeString(owner);
                data.writeInt(transactionId);
                data.writeInt(sequenceId);
                data.writeBundle(other);
                this.mRemote.transact(2, data, reply, 1);
                reply.readException();
            } finally {
                data.recycle();
                reply.recycle();
            }
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this.mRemote;
        }
    }
}
