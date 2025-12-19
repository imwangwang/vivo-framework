package com.vivo.sensor.SDC.common;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneBrightnessImpl;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class WifiState {
    private static final String TAG = "WifiState";
    private static WifiState sInstance = null;
    private Context mContext;
    private WifiStateHandler mHandler;
    private SceneBrightnessImpl mSceneBrightnessImpl;
    private ConnectivityManager mConnectivityManager = null;
    private final BroadcastReceiver mBroadcastReceiver = new BluetoothReceiver();

    public static WifiState getInstance(Context context) {
        if (sInstance == null) {
            synchronized (WifiState.class) {
                if (sInstance == null) {
                    sInstance = new WifiState(context);
                }
            }
        }
        return sInstance;
    }

    private WifiState(Context context) {
        this.mContext = null;
        this.mHandler = null;
        this.mSceneBrightnessImpl = null;
        this.mContext = context;
        this.mHandler = new WifiStateHandler(SDCImpl.getThread().getLooper());
        this.mSceneBrightnessImpl = SceneBrightnessImpl.getInstance(this.mContext);
    }

    public void notifyBootCompleted() {
        this.mConnectivityManager = (ConnectivityManager) this.mContext.getSystemService("connectivity");
        registerBroadCast();
    }

    public void registerBroadCast() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.wifi.STATE_CHANGE");
        this.mContext.registerReceiver(this.mBroadcastReceiver, intentFilter, null, this.mHandler, 2);
    }

    private final class BluetoothReceiver extends BroadcastReceiver {
        private BluetoothReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }
            String action = intent.getAction();
            if ("android.net.wifi.STATE_CHANGE".equals(action)) {
                WifiState.this.handleNetworkStateChanged(intent);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNetworkStateChanged(Intent intent) {
        try {
            NetworkInfo info = (NetworkInfo) intent.getParcelableExtra("networkInfo");
            NetworkInfo.State state = info.getState();
            if (state == NetworkInfo.State.CONNECTED && info.getType() == 1) {
                this.mSceneBrightnessImpl.setWifiStatus(true);
            } else {
                this.mSceneBrightnessImpl.setWifiStatus(false);
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleNetworkStateChanged failed " + e);
        }
    }

    private class WifiStateHandler extends Handler {
        public WifiStateHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            int i = msg.what;
        }
    }
}
