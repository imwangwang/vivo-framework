package com.vivo.sensor.SDC.common;

import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;

/* loaded from: classes.dex */
public class ListenBlueTooth {
    private static final int MSG_BLUETOOTHDEVICE_CHANGED = 1;
    private static final String TAG = "ListenBlueTooth";
    private static ListenBlueTooth sInstance = null;
    private Context mContext;
    private BlueToothHandler mHandler;
    private BluetoothAdapter mBluetoothAdapter = null;
    private BluetoothA2dp mBluetoothA2dp = null;
    private boolean mHasCarKitDevice = false;
    private final BroadcastReceiver mBroadcastReceiver = new BluetoothReceiver();
    private BluetoothProfile.ServiceListener mProfileListener = new BluetoothProfile.ServiceListener() { // from class: com.vivo.sensor.SDC.common.ListenBlueTooth.1
        @Override // android.bluetooth.BluetoothProfile.ServiceListener
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            if (profile == 2) {
                ListenBlueTooth.this.mBluetoothA2dp = (BluetoothA2dp) proxy;
                ListenBlueTooth.this.mHandler.removeMessages(1);
                ListenBlueTooth.this.mHandler.sendEmptyMessage(1);
            }
        }

        @Override // android.bluetooth.BluetoothProfile.ServiceListener
        public void onServiceDisconnected(int profile) {
            if (profile == 2) {
                ListenBlueTooth.this.mHandler.removeMessages(1);
                ListenBlueTooth.this.mHandler.sendEmptyMessage(1);
            }
        }
    };

    public static ListenBlueTooth getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ListenBlueTooth.class) {
                if (sInstance == null) {
                    sInstance = new ListenBlueTooth(context);
                }
            }
        }
        return sInstance;
    }

    private ListenBlueTooth(Context context) {
        this.mHandler = null;
        this.mContext = context;
        this.mHandler = new BlueToothHandler(SDCImpl.getThread().getLooper());
    }

    public void notifyBootCompleted() {
        BluetoothManager manager = (BluetoothManager) this.mContext.getSystemService("bluetooth");
        this.mBluetoothAdapter = manager.getAdapter();
        if (this.mBluetoothAdapter != null) {
            this.mBluetoothAdapter.getProfileProxy(this.mContext, this.mProfileListener, 2);
        }
    }

    public void registerBroadCast() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.bluetooth.a2dp.profile.action.CONNECTION_STATE_CHANGED");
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
            if ("android.bluetooth.a2dp.profile.action.CONNECTION_STATE_CHANGED".equals(action)) {
                ListenBlueTooth.this.handleBluetoothDeviceChanged();
            }
        }
    }

    private class BlueToothHandler extends Handler {
        public BlueToothHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    ListenBlueTooth.this.handleBluetoothDeviceChanged();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:10:0x0028, code lost:
    
        r5.mHasCarKitDevice = true;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void handleBluetoothDeviceChanged() {
        /*
            r5 = this;
            r0 = 0
            r5.mHasCarKitDevice = r0
            android.bluetooth.BluetoothA2dp r0 = r5.mBluetoothA2dp     // Catch: java.lang.Exception -> L2e
            java.util.List r0 = r0.getConnectedDevices()     // Catch: java.lang.Exception -> L2e
            java.util.Iterator r1 = r0.iterator()     // Catch: java.lang.Exception -> L2e
        Ld:
            boolean r2 = r1.hasNext()     // Catch: java.lang.Exception -> L2e
            if (r2 == 0) goto L2d
            java.lang.Object r2 = r1.next()     // Catch: java.lang.Exception -> L2e
            android.bluetooth.BluetoothDevice r2 = (android.bluetooth.BluetoothDevice) r2     // Catch: java.lang.Exception -> L2e
            android.bluetooth.BluetoothA2dp r3 = r5.mBluetoothA2dp     // Catch: java.lang.Exception -> L2e
            int r3 = r3.getConnectionState(r2)     // Catch: java.lang.Exception -> L2e
            r4 = 2
            if (r3 != r4) goto L2c
            boolean r4 = r2.isCarKitDevice()     // Catch: java.lang.Exception -> L2e
            if (r4 == 0) goto L2c
            r1 = 1
            r5.mHasCarKitDevice = r1     // Catch: java.lang.Exception -> L2e
            goto L2d
        L2c:
            goto Ld
        L2d:
            goto L47
        L2e:
            r0 = move-exception
            java.lang.StringBuilder r1 = new java.lang.StringBuilder
            r1.<init>()
            java.lang.String r2 = "handleBluetoothDeviceChanged error"
            java.lang.StringBuilder r1 = r1.append(r2)
            java.lang.StringBuilder r1 = r1.append(r0)
            java.lang.String r1 = r1.toString()
            java.lang.String r2 = "ListenBlueTooth"
            com.vivo.sensor.common.SElog.e(r2, r1)
        L47:
            android.content.Context r0 = r5.mContext
            com.vivo.sensor.SDC.mag.SceneDisturb r0 = com.vivo.sensor.SDC.mag.SceneDisturb.getInstance(r0)
            r0.notifyBlueToothChanged()
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.sensor.SDC.common.ListenBlueTooth.handleBluetoothDeviceChanged():void");
    }

    public boolean hasCarKitDevice() {
        return this.mHasCarKitDevice;
    }
}
