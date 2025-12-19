package com.vivo.aiengine.sdk.fw;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.text.TextUtils;
import com.vivo.aiengine.abilityhub.BridgeResponse;
import com.vivo.aiengine.abilityhub.IBridgeClient;
import com.vivo.aiengine.abilityhub.IMixBridgeServer;
import com.vivo.aiengine.abilityhub.binder.BridgeClientStub;
import com.vivo.aiengine.abilityhub.binder.MixBridgeServerStub;
import com.vivo.common.utils.VLog;
import com.vivo.intentionplus.server.IIntentionPlus;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
class BridgeManager {
    private static final String ACTION_INTENTION_PLUS = "vivo.intent.action.BIND_INTENTION_PLUS_SERVICE";
    private static final String AIE_PACKAGE_NAME = "com.vivo.aiengine";
    private static final int CODE_BINDER_AWARENESS = 2;
    private static final String TAG = "AISDK-BridgeManager";
    private final IBridgeClient mBridgeClient;
    private IMixBridgeServer mBridgeServer;
    private Map<String, OnBridgeListener> mConnectionListenerMap;
    private Context mContext;
    private Handler mHandler;
    private HandlerThread mHandlerThread;
    private boolean mIsBind;
    private boolean mIsCreateBridge;
    private String mPackageName;
    private int mPid;
    private final ServiceConnection mServiceConnection;

    interface OnBridgeListener {
        void onBridgeCallback(BridgeResponse bridgeResponse);

        void onConnected();

        void onDisconnected(int i, String str);
    }

    private BridgeManager() {
        this.mPid = -1;
        this.mServiceConnection = new AnonymousClass1();
        this.mBridgeClient = new AnonymousClass2();
    }

    private static final class Holder {
        private static final BridgeManager INSTANCE = new BridgeManager();

        private Holder() {
        }
    }

    static BridgeManager getInstance() {
        return Holder.INSTANCE;
    }

    boolean init(final Context context, final String businessId, final OnBridgeListener listener) {
        if (context == null) {
            VLog.e(TAG, "context is null.");
            return false;
        }
        if (TextUtils.isEmpty(businessId)) {
            VLog.e(TAG, "businessId is empty.");
            return false;
        }
        if (listener == null) {
            VLog.e(TAG, "listener is null.");
            return false;
        }
        this.mContext = context;
        synchronized (this) {
            if (this.mHandlerThread == null) {
                this.mHandlerThread = new HandlerThread("AieAbilityHandler");
                this.mHandlerThread.start();
                this.mHandler = new Handler(this.mHandlerThread.getLooper());
            }
            this.mHandler.post(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.BridgeManager$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$init$0(businessId, listener, context);
                }
            });
        }
        VLog.i(TAG, "init finish. sdk version, code: 1000, name: 1.0.0.0, mIsBind: " + this.mIsBind + ", isConnected: " + isConnected());
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$init$0(String businessId, OnBridgeListener listener, Context context) {
        if (this.mConnectionListenerMap != null) {
            VLog.d(TAG, "multiple business init.");
            this.mConnectionListenerMap.put(businessId, listener);
            return;
        }
        if (this.mConnectionListenerMap == null) {
            this.mConnectionListenerMap = new ConcurrentHashMap();
            this.mConnectionListenerMap.put(businessId, listener);
        }
        connect();
        if (this.mPackageName == null) {
            this.mPackageName = context.getPackageName();
        }
        if (this.mPid < 0) {
            this.mPid = Process.myPid();
        }
    }

    void tryConnect() {
        postHandler(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.BridgeManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.connect();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connect() {
        if (!isConnected()) {
            try {
                Intent intent = new Intent(ACTION_INTENTION_PLUS);
                intent.setPackage(AIE_PACKAGE_NAME);
                this.mIsBind = this.mContext.bindService(intent, this.mServiceConnection, 1);
                VLog.d(TAG, "bind: " + this.mIsBind);
            } catch (Throwable e) {
                VLog.e(TAG, "bind error. " + e);
                onDisconnectedCallback(Constants.CODE_NONSUPPORT, e.getMessage());
            }
        }
    }

    /* renamed from: com.vivo.aiengine.sdk.fw.BridgeManager$1, reason: invalid class name */
    class AnonymousClass1 implements ServiceConnection {
        AnonymousClass1() {
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) {
            VLog.d(BridgeManager.TAG, "service connected.");
            final IIntentionPlus intentionPlus = IIntentionPlus.Stub.asInterface(service);
            if (intentionPlus == null) {
                VLog.e(BridgeManager.TAG, "intentionPlus is null");
                BridgeManager.this.postHandler(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.BridgeManager$1$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onServiceConnected$0();
                    }
                });
            } else {
                BridgeManager.this.postHandler(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.BridgeManager$1$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() throws RemoteException {
                        this.f$0.lambda$onServiceConnected$1(intentionPlus);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onServiceConnected$0() {
            BridgeManager.this.onDisconnectedCallback(Constants.CODE_NONSUPPORT, "cannot bind service, unsupported server.");
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onServiceConnected$1(IIntentionPlus intentionPlus) throws RemoteException {
            IBinder binder = null;
            try {
                binder = intentionPlus.queryBinder(2);
            } catch (Exception e) {
                VLog.e(BridgeManager.TAG, "get server error. " + e);
            }
            IMixBridgeServer bridgeServer = MixBridgeServerStub.asInterface(binder);
            if (bridgeServer == null) {
                VLog.e(BridgeManager.TAG, "bridgeServer is null");
                BridgeManager.this.onDisconnectedCallback(Constants.CODE_NONSUPPORT, "bridgeServer is null");
                return;
            }
            BridgeManager.this.mBridgeServer = bridgeServer;
            if (!BridgeManager.this.mIsCreateBridge) {
                BridgeManager.this.mIsCreateBridge = BridgeManager.this.createBridge();
                VLog.i(BridgeManager.TAG, "create bridge finish, mIsCreateBridge = " + BridgeManager.this.mIsCreateBridge);
            }
            BridgeManager.this.onConnectedCallback();
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            VLog.d(BridgeManager.TAG, "service disconnected");
            BridgeManager.this.postHandler(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.BridgeManager$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onServiceDisconnected$2();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onServiceDisconnected$2() {
            BridgeManager.this.mBridgeServer = null;
            BridgeManager.this.mIsCreateBridge = false;
            VLog.i(BridgeManager.TAG, "delete bridge finish");
            BridgeManager.this.onDisconnectedCallback(Constants.CODE_SERVER_ABNORMAL, "the server terminates abnormally.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void postHandler(Runnable runnable) {
        if (this.mHandler != null) {
            this.mHandler.post(runnable);
        } else {
            VLog.e(TAG, "mHandler is null.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDisconnectedCallback(int code, String message) {
        if (this.mConnectionListenerMap != null) {
            for (OnBridgeListener listener : this.mConnectionListenerMap.values()) {
                if (listener != null) {
                    listener.onDisconnected(code, message);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onConnectedCallback() {
        if (this.mConnectionListenerMap != null) {
            for (OnBridgeListener listener : this.mConnectionListenerMap.values()) {
                if (listener != null) {
                    listener.onConnected();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean createBridge() {
        boolean isSuccess = false;
        try {
            BridgeResponse response = this.mBridgeServer.createBridge(this.mBridgeClient, this.mPackageName, this.mPid);
            int respCode = response.getRespCode();
            isSuccess = respCode == 200;
            if (!isSuccess) {
                VLog.e(TAG, "create bridge fail. respCode: " + respCode + ", respMsg: " + response.getRespMsg());
            }
        } catch (Exception e) {
            VLog.e(TAG, "create bridge error." + e);
        }
        return isSuccess;
    }

    /* renamed from: com.vivo.aiengine.sdk.fw.BridgeManager$2, reason: invalid class name */
    class AnonymousClass2 extends BridgeClientStub {
        AnonymousClass2() {
        }

        @Override // com.vivo.aiengine.abilityhub.IBridgeClient
        public void onCallback(final BridgeResponse response) {
            BridgeManager.this.postHandler(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.BridgeManager$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onCallback$0(response);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onCallback$0(BridgeResponse response) {
            if (BridgeManager.this.mConnectionListenerMap != null) {
                for (OnBridgeListener listener : BridgeManager.this.mConnectionListenerMap.values()) {
                    if (listener != null) {
                        listener.onBridgeCallback(response);
                    }
                }
            }
        }
    }

    private void disconnect() {
        if (isConnected()) {
            try {
                BridgeResponse response = this.mBridgeServer.destroyBridge(this.mPackageName, this.mPid);
                int respCode = response.getRespCode();
                if (respCode != 200) {
                    VLog.e(TAG, "destroy bridge fail. respCode: " + respCode + ", respMsg: " + response.getRespMsg() + ", thread id: " + Thread.currentThread().getId());
                }
            } catch (Exception e) {
                VLog.e(TAG, "destroy bridge error. " + e);
            }
            this.mBridgeServer = null;
            this.mIsCreateBridge = false;
        }
        if (this.mIsBind) {
            try {
                this.mContext.unbindService(this.mServiceConnection);
            } catch (Throwable th) {
                VLog.e(TAG, "unbind error.");
            }
            this.mIsBind = false;
        }
    }

    IMixBridgeServer getBridgeServer() {
        return this.mBridgeServer;
    }

    boolean isConnected() {
        boolean isConnected = this.mBridgeServer != null;
        if (!isConnected) {
            VLog.d(TAG, "bridge server not connected。");
        }
        return isConnected;
    }

    boolean isBind() {
        return this.mIsBind;
    }

    boolean isCreateBridge() {
        if (!this.mIsCreateBridge) {
            postHandler(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.BridgeManager$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$isCreateBridge$1();
                }
            });
        }
        return this.mIsCreateBridge;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$isCreateBridge$1() {
        if (isConnected()) {
            this.mIsCreateBridge = createBridge();
        }
    }

    void release(final String businessId) {
        if (TextUtils.isEmpty(businessId)) {
            VLog.e(TAG, "businessId cannot is empty.");
        } else {
            postHandler(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.BridgeManager$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$release$2(businessId);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$release$2(String businessId) {
        if (this.mConnectionListenerMap != null) {
            this.mConnectionListenerMap.remove(businessId);
            if (this.mConnectionListenerMap.isEmpty()) {
                this.mConnectionListenerMap = null;
                disconnect();
                synchronized (this) {
                    if (this.mHandlerThread != null) {
                        this.mHandlerThread.quit();
                        this.mHandlerThread = null;
                        this.mHandler = null;
                    }
                }
                VLog.i(TAG, "release finish, businessId: " + businessId);
            }
        }
    }
}
