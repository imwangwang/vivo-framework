package android.app;

import android.os.Bundle;
import android.os.IInterface;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoAppAysncBinder extends IInterface {
    public static final String DESCRIPTOR = "android.app.IVivoAppAysncBinder";
    public static final int ON_TRANSACTION_DONE = 2;

    void onTransactionDone(String str, int i, int i2, Bundle bundle) throws RemoteException;
}
