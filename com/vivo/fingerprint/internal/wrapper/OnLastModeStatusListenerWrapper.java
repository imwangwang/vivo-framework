package com.vivo.fingerprint.internal.wrapper;

import android.content.Context;
import android.os.OnLastModeStatusListener;
import android.os.PowerManager;
import java.util.concurrent.Executor;

/* loaded from: classes.dex */
public class OnLastModeStatusListenerWrapper {
    protected final Context mContext;
    private Listener mListener = new Listener();

    public OnLastModeStatusListenerWrapper(Context context) {
        this.mContext = context;
    }

    public void register() {
        PowerManager pm = (PowerManager) this.mContext.getSystemService("power");
        pm.addLastModeStatusListener(this.mListener);
    }

    public void register(Executor executor) {
        PowerManager pm = (PowerManager) this.mContext.getSystemService("power");
        pm.addLastModeStatusListener(executor, this.mListener);
    }

    public void unregister() {
        PowerManager pm = (PowerManager) this.mContext.getSystemService("power");
        pm.removeLastModeStatusListener(this.mListener);
    }

    public void onLastModeStatusChanged(int status, int keepTime) {
    }

    private class Listener implements OnLastModeStatusListener {
        private Listener() {
        }

        public void onLastModeStatusChanged(int status, int keepTime) {
            OnLastModeStatusListenerWrapper.this.onLastModeStatusChanged(status, keepTime);
        }
    }
}
