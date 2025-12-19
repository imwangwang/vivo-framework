package com.vivo.clipboard;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.SystemProperties;
import com.vivo.clipboard.IVivoClipIntercept;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.common.utils.VLog;
import java.util.concurrent.CountDownLatch;

/* loaded from: classes.dex */
public class VivoClipInterceptConnect {
    private static final String CLIP_INTERCEPT_DATA_ACTION = "com.vivo.clipboard.intercept.data";
    private static final String CLIP_INTERCEPT_DATA_PACKAGENAME = "com.iqoo.secure";
    private static final String CLIP_INTERCEPT_DATA_PACKAGENAME_SYS = "vigour.test.clip.pkgname";
    private static final String TAG = "VivoClipInterceptConnect";
    private String mClipTempPackageName;
    private Context mContext;
    private IVivoClipIntercept mVivoClipInterceptService;
    private Boolean isConnected = false;
    private final Object mLock = new Object();
    private CountDownLatch mConnectSignal = new CountDownLatch(1);
    private ClipInterceptServiceConnection mServiceConnection = new ClipInterceptServiceConnection(this.mConnectSignal);

    public VivoClipInterceptConnect(Context context) {
        this.mClipTempPackageName = VivoSupClipData.ClipLabel.VIVO_SUP_CLIP_LABEL_NONE;
        this.mContext = context;
        if (VivoClipboardDebugConfig.DEBUG) {
            this.mClipTempPackageName = SystemProperties.get(CLIP_INTERCEPT_DATA_PACKAGENAME_SYS, this.mClipTempPackageName);
        }
    }

    public void connect() {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "VivoClipInterceptConnect connect: " + this);
        }
        bindService();
    }

    public void disconnect() {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "VivoClipInterceptConnect disconnect: " + this);
        }
        unbindService();
    }

    public boolean isConnected() {
        return this.isConnected.booleanValue();
    }

    public IVivoClipIntercept getService() {
        return this.mVivoClipInterceptService;
    }

    public CountDownLatch getConnectSignal() {
        return this.mConnectSignal;
    }

    private void bindService() {
        Intent intent = new Intent();
        intent.setAction(CLIP_INTERCEPT_DATA_ACTION);
        if (this.mClipTempPackageName != null && !this.mClipTempPackageName.equals(VivoSupClipData.ClipLabel.VIVO_SUP_CLIP_LABEL_NONE)) {
            intent.setPackage(this.mClipTempPackageName);
        } else {
            intent.setPackage(CLIP_INTERCEPT_DATA_PACKAGENAME);
        }
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "bind service " + intent.toString());
        }
        this.mContext.bindService(intent, this.mServiceConnection, 1);
    }

    private void unbindService() {
        this.isConnected = false;
        this.mContext.unbindService(this.mServiceConnection);
    }

    private class ClipInterceptServiceConnection implements ServiceConnection {
        private final CountDownLatch mConnectSignal;

        public ClipInterceptServiceConnection(CountDownLatch connectSignal) {
            this.mConnectSignal = connectSignal;
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoClipInterceptConnect.TAG, "onServiceConnected: " + name);
            }
            synchronized (VivoClipInterceptConnect.this.mLock) {
                VivoClipInterceptConnect.this.mVivoClipInterceptService = IVivoClipIntercept.Stub.asInterface(service);
                VivoClipInterceptConnect.this.isConnected = true;
                this.mConnectSignal.countDown();
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoClipInterceptConnect.TAG, "onServiceDisconnected: " + name);
            }
            synchronized (VivoClipInterceptConnect.this.mLock) {
                VivoClipInterceptConnect.this.mVivoClipInterceptService = null;
            }
        }
    }
}
