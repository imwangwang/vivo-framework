package com.vivo.clipboard;

import android.content.ClipData;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.UserHandle;
import com.vivo.clipboard.IVivoSupClipboard;
import com.vivo.clipboard.IVivoSupClipboardResult;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class VivoSupClipboardConnect {
    private static final String TAG = "VivoSupClipboardConnect";
    private static final String VIVO_SUP_CLIPBOARD_ACTION = "com.vivo.clipboard.action";
    private static final String VIVO_SUP_CLIPBOARD_CLASS = "com.vivo.clipboard.VivoSupClipboardService";
    private static final String VIVO_SUP_CLIPBOARD_PACKAGENAME = "com.vivo.clipboard.vivosupclipboard";
    private VivoSupClipboardCallback mCallback;
    private Context mContext;
    private IVivoSupClipboard mIVivoSupClipboardService;
    private Boolean isConnected = false;
    private final Object mLock = new Object();
    public final IVivoSupClipboardResult mVivoSupClipboardResult = new IVivoSupClipboardResult.Stub() { // from class: com.vivo.clipboard.VivoSupClipboardConnect.1
        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void sendResult(List<VivoSupClipData> result) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoSupClipboardConnect.TAG, "VivoSupClipboard Connect Result: " + result + " this:" + this + " mCallback:" + VivoSupClipboardConnect.this.mCallback);
            }
            if (VivoSupClipboardConnect.this.mCallback != null) {
                VivoSupClipboardConnect.this.mCallback.onResult(result);
            }
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void notifyProgress(int progress) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoSupClipboardConnect.TAG, "VivoSupClipboard Connect Progress: " + progress + " this:" + this);
            }
            if (VivoSupClipboardConnect.this.mCallback != null) {
                VivoSupClipboardConnect.this.mCallback.onProgress(progress);
            }
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void sendBitmapResult(String uriStr, IBinder bitmapBinder) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoSupClipboardConnect.TAG, "VivoSupClipboard Connect sendBitmapResult: " + bitmapBinder + " uriStr:" + uriStr + " this:" + this);
            }
            synchronized (VivoSupClipboardConnect.this.mCallbacks) {
                if (VivoSupClipboardConnect.this.mCallbacks != null && VivoSupClipboardConnect.this.mCallbacks.get(uriStr) != null) {
                    List<VivoSupClipboardCallback> callbacks = (List) VivoSupClipboardConnect.this.mCallbacks.get(uriStr);
                    for (int i = 0; i < callbacks.size(); i++) {
                        callbacks.get(i).onBitmapResult(bitmapBinder);
                    }
                    callbacks.clear();
                    VivoSupClipboardConnect.this.mCallbacks.remove(uriStr);
                }
            }
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void onLoadClipDataFailed(int errorCode, String errorMsg) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoSupClipboardConnect.TAG, "onLoadClipDataFailed errorCode: " + errorCode + " errorMsg:" + errorMsg);
            }
            if (VivoSupClipboardConnect.this.mCallback != null) {
                VivoSupClipboardConnect.this.mCallback.onLoadClipDataFailed(errorCode, errorMsg);
            }
            VivoSupClipboardConnect.this.disconnect();
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void onLoadClipDataSuccess(ClipData clipData) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoSupClipboardConnect.TAG, "onLoadClipDataSuccess Callback:" + VivoSupClipboardConnect.this.mCallback + " clipData: " + clipData.toString());
            }
            if (VivoSupClipboardConnect.this.mCallback != null) {
                VivoSupClipboardConnect.this.mCallback.onLoadClipDataSuccess(clipData);
            }
            VivoSupClipboardConnect.this.disconnect();
        }

        @Override // com.vivo.clipboard.IVivoSupClipboardResult
        public void onShowProgressDialog(String deviceName, String nickName) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoSupClipboardConnect.TAG, "onShowProgressDialog");
            }
            if (VivoSupClipboardConnect.this.mCallback != null) {
                VivoSupClipboardConnect.this.mCallback.showProgressDialog(deviceName, nickName);
            }
        }
    };
    private CountDownLatch mConnectSignal = new CountDownLatch(1);
    private SupClipboardServiceConnection mServiceConnection = new SupClipboardServiceConnection(this.mConnectSignal);
    private HashMap<String, List<VivoSupClipboardCallback>> mCallbacks = new HashMap<>();

    public VivoSupClipboardConnect(Context context) {
        this.mContext = context;
    }

    public void connect() {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "VivoSupClipboardManager connect: " + this);
        }
        bindServiceAsUser(0);
    }

    public void connectAsUser(int userId) {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "VivoSupClipboardManager connect: " + this);
        }
        bindServiceAsUser(userId);
    }

    public void disconnect() {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "VivoSupClipboardManager disconnect: " + this);
        }
        unbindService();
    }

    public boolean isConnected() {
        return this.isConnected.booleanValue();
    }

    public IVivoSupClipboard getSupClipboardService() {
        return this.mIVivoSupClipboardService;
    }

    public CountDownLatch getConnectSignal() {
        return this.mConnectSignal;
    }

    public void setVivoSupClipCallback(VivoSupClipboardCallback callback) {
        this.mCallback = callback;
    }

    public boolean addVivoSupClipCallback(String uriStr, VivoSupClipboardCallback callback) {
        synchronized (this.mCallbacks) {
            if (this.mCallbacks == null) {
                this.mCallbacks = new HashMap<>();
            }
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "addVivoSupClipCallback uriStr :" + uriStr + " callback: " + callback);
            }
            if (this.mCallbacks.get(uriStr) != null) {
                this.mCallbacks.get(uriStr).add(callback);
                return true;
            }
            List<VivoSupClipboardCallback> callbacks = new ArrayList<>();
            callbacks.add(callback);
            this.mCallbacks.put(uriStr, callbacks);
            return false;
        }
    }

    private void bindService() {
        Intent intent = new Intent();
        intent.setAction("android.service.clipboard.VivoSupClipboardService");
        intent.setPackage(VivoThemeZipFile.PKG_ANDROID);
        intent.setComponent(new ComponentName(VivoThemeZipFile.PKG_ANDROID, "vivo.app.clipboard.VivoSupClipboardService"));
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "bind service " + intent.toString());
        }
        this.mContext.bindService(intent, this.mServiceConnection, 1);
    }

    private void bindServiceAsUser(int userId) {
        Intent intent = new Intent();
        intent.setAction("android.service.clipboard.VivoSupClipboardService");
        intent.setPackage(VivoThemeZipFile.PKG_ANDROID);
        intent.setComponent(new ComponentName(VivoThemeZipFile.PKG_ANDROID, "vivo.app.clipboard.VivoSupClipboardService"));
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "bind service " + intent.toString());
        }
        this.mContext.bindServiceAsUser(intent, this.mServiceConnection, 1, UserHandle.of(userId));
    }

    private void unbindService() {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "unbind service " + this.mServiceConnection);
        }
        this.isConnected = false;
        this.mContext.unbindService(this.mServiceConnection);
    }

    private class SupClipboardServiceConnection implements ServiceConnection {
        private final CountDownLatch mConnectSignal;

        public SupClipboardServiceConnection(CountDownLatch connectSignal) {
            this.mConnectSignal = connectSignal;
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoSupClipboardConnect.TAG, "onServiceConnected: " + name);
            }
            synchronized (VivoSupClipboardConnect.this.mLock) {
                VivoSupClipboardConnect.this.mIVivoSupClipboardService = IVivoSupClipboard.Stub.asInterface(service);
                VivoSupClipboardConnect.this.isConnected = true;
                this.mConnectSignal.countDown();
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoSupClipboardConnect.TAG, "onServiceDisconnected: " + name);
            }
            synchronized (VivoSupClipboardConnect.this.mLock) {
                VivoSupClipboardConnect.this.mIVivoSupClipboardService = null;
            }
        }
    }
}
