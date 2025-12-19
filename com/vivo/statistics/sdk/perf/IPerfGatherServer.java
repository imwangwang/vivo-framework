package com.vivo.statistics.sdk.perf;

import android.os.RemoteException;
import com.vivo.statistics.sdk.ArgPack;

/* loaded from: classes.dex */
public interface IPerfGatherServer extends IIGatherServer {
    public static final int TRANSACTION_getDataCenterVersionCode = 1;
    public static final int TRANSACTION_report = 2;

    int getDataCenterVersionCode() throws RemoteException;

    void report(String str, int i, int i2, ArgPack argPack) throws RemoteException;
}
