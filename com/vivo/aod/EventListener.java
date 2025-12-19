package com.vivo.aod;

import android.os.IBinder;
import android.os.RemoteException;
import com.vivo.aod.IAodListener;

/* loaded from: classes.dex */
public abstract class EventListener {

    interface Distributor {
        void broadcast(Object... objArr);
    }

    public abstract void onChanged(int i, String str);

    IBinder create(final Distributor distributor) {
        return new IAodListener.Stub() { // from class: com.vivo.aod.EventListener.1
            @Override // com.vivo.aod.IAodListener
            public void onChanged(int type, String data) throws RemoteException {
                distributor.broadcast(Integer.valueOf(type), data);
            }
        };
    }

    void onReceive(Object... args) {
        onChanged(((Integer) args[0]).intValue(), (String) args[1]);
    }
}
