package com.vivo.aiengine.sdk.fw;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.text.TextUtils;
import android.util.Pair;
import com.vivo.aiengine.abilityhub.BridgeRequest;
import com.vivo.aiengine.abilityhub.BridgeResponse;
import com.vivo.aiengine.abilityhub.IMixBridgeServer;
import com.vivo.aiengine.sdk.fw.BridgeManager;
import com.vivo.aiengine.sdk.fw.bean.Request;
import com.vivo.aiengine.sdk.fw.bean.Response;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONException;

/* loaded from: classes.dex */
public class AieAbilityManager {
    private final String mBusinessId;
    private Handler mCallbackHandler;
    private volatile boolean mIsInit;
    private String mPkgName;
    private String mTag;
    private final Set<IConnectionListener> mConnectionListeners = ConcurrentHashMap.newKeySet();
    private final Map<Integer, Set<IAbilityCallback>> mChangeListeners = new ConcurrentHashMap();
    private final Map<Integer, Set<IAbilityCallback>> mQueryListeners = new ConcurrentHashMap();
    private final BridgeManager.OnBridgeListener mBridgeListener = new AnonymousClass1();
    private final BridgeManager mBridgeManager = BridgeManager.getInstance();

    private AieAbilityManager(String businessId) {
        this.mBusinessId = businessId;
        this.mTag = "AISDK-" + this.mBusinessId;
    }

    public void setTag(String tag) {
        this.mTag = "AISDK-" + tag;
    }

    public static AieAbilityManager create(String businessId) {
        return new AieAbilityManager(businessId);
    }

    public boolean init(Context context, Handler callbackHandler) {
        if (context == null || callbackHandler == null) {
            VLog.e(this.mTag, "context or callbackHandler is null.");
            return false;
        }
        synchronized (this) {
            if (this.mIsInit) {
                VLog.d(this.mTag, "multiple init.");
                return true;
            }
            this.mCallbackHandler = callbackHandler;
            this.mPkgName = context.getPackageName();
            this.mBridgeManager.init(context.getApplicationContext(), this.mBusinessId, this.mBridgeListener);
            this.mIsInit = true;
            return true;
        }
    }

    /* renamed from: com.vivo.aiengine.sdk.fw.AieAbilityManager$1, reason: invalid class name */
    class AnonymousClass1 implements BridgeManager.OnBridgeListener {
        AnonymousClass1() {
        }

        @Override // com.vivo.aiengine.sdk.fw.BridgeManager.OnBridgeListener
        public void onConnected() {
            AieAbilityManager.this.mCallbackHandler.post(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.AieAbilityManager$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onConnected$0();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onConnected$0() {
            for (IConnectionListener listener : AieAbilityManager.this.mConnectionListeners) {
                try {
                    listener.onConnected();
                } catch (Exception e) {
                    VLog.e(AieAbilityManager.this.mTag, "connected listener execute error. " + e);
                }
            }
        }

        @Override // com.vivo.aiengine.sdk.fw.BridgeManager.OnBridgeListener
        public void onDisconnected(final int code, final String msg) {
            AieAbilityManager.this.mCallbackHandler.post(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.AieAbilityManager$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onDisconnected$1(code, msg);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onDisconnected$1(int code, String msg) {
            for (IConnectionListener listener : AieAbilityManager.this.mConnectionListeners) {
                try {
                    listener.onDisconnected(code, msg);
                } catch (Exception e) {
                    VLog.e(AieAbilityManager.this.mTag, "disconnected listener execute error. " + e);
                }
            }
        }

        @Override // com.vivo.aiengine.sdk.fw.BridgeManager.OnBridgeListener
        public void onBridgeCallback(BridgeResponse bridgeResponse) {
            if (bridgeResponse == null) {
                VLog.e(AieAbilityManager.this.mTag, "response is null.");
                return;
            }
            int respCode = bridgeResponse.getRespCode();
            if (respCode != 200) {
                VLog.e(AieAbilityManager.this.mTag, "callbacks respCode: " + respCode + ", respMsg: " + bridgeResponse.getRespMsg());
            }
            int callbackId = bridgeResponse.getCallbackId();
            VLog.d(AieAbilityManager.this.mTag, "bridge callback, id: " + callbackId);
            Set<IAbilityCallback> changeCallbacks = (Set) AieAbilityManager.this.mChangeListeners.get(Integer.valueOf(callbackId));
            AieAbilityManager.this.exeAbilityCallback(bridgeResponse, callbackId, changeCallbacks);
            Set<IAbilityCallback> queryCallbacks = (Set) AieAbilityManager.this.mQueryListeners.remove(Integer.valueOf(callbackId));
            AieAbilityManager.this.exeAbilityCallback(bridgeResponse, callbackId, queryCallbacks);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void exeAbilityCallback(final BridgeResponse bridgeResponse, int callbackId, final Set<IAbilityCallback> callbacks) {
        if (callbacks != null) {
            VLog.d(this.mTag, "match callback, id: " + callbackId);
            this.mCallbackHandler.post(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.AieAbilityManager$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() throws JSONException {
                    this.f$0.lambda$exeAbilityCallback$0(callbacks, bridgeResponse);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$exeAbilityCallback$0(Set callbacks, BridgeResponse bridgeResponse) throws JSONException {
        Iterator it = callbacks.iterator();
        while (it.hasNext()) {
            IAbilityCallback callback = (IAbilityCallback) it.next();
            Response response = BridgeDataConverter.convertResponse(bridgeResponse);
            try {
                callback.onResult(response);
            } catch (Exception e) {
                VLog.e(this.mTag, "ability callback execute error. " + e);
            }
        }
    }

    public boolean addConnectionListener(final IConnectionListener listener) {
        if (listener != null) {
            if (isConnected()) {
                this.mCallbackHandler.post(new Runnable() { // from class: com.vivo.aiengine.sdk.fw.AieAbilityManager$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$addConnectionListener$1(listener);
                    }
                });
            }
            return this.mConnectionListeners.add(listener);
        }
        VLog.e(this.mTag, "add listener is null.");
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$addConnectionListener$1(IConnectionListener listener) {
        try {
            listener.onConnected();
        } catch (Exception e) {
            VLog.e(this.mTag, "connected listener execute error. " + e);
        }
    }

    public boolean removeConnectionListener(IConnectionListener listener) {
        if (listener != null) {
            return this.mConnectionListeners.remove(listener);
        }
        VLog.e(this.mTag, "remove listener is null.");
        return false;
    }

    public void tryConnect() {
        this.mBridgeManager.tryConnect();
    }

    public boolean isConnected() {
        if (!this.mIsInit) {
            VLog.e(this.mTag, "no init.");
        }
        return this.mIsInit && this.mBridgeManager.isConnected();
    }

    private void addCallback(Map<Integer, Set<IAbilityCallback>> array, int callbackId, IAbilityCallback callback) {
        Set<IAbilityCallback> callbacks = array.get(Integer.valueOf(callbackId));
        if (callbacks == null) {
            callbacks = ConcurrentHashMap.newKeySet();
            array.put(Integer.valueOf(callbackId), callbacks);
        }
        callbacks.add(callback);
    }

    private Pair<Boolean, Response> isIllegalCall() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            return new Pair<>(true, new Response(Constants.CODE_CLIENT_ILLEGAL, "cannot call in main thread."));
        }
        if (!this.mIsInit) {
            return new Pair<>(true, new Response(Constants.CODE_CLIENT_ILLEGAL, "no init."));
        }
        return new Pair<>(false, null);
    }

    private Pair<Boolean, Response> isIllegalCall(Request request) {
        boolean isIllegalRequest = request == null || TextUtils.isEmpty(request.getAbilityId());
        if (isIllegalRequest) {
            return new Pair<>(true, new Response(Constants.CODE_PARAMS_ILLEGAL, "request and abilityId cannot is null."));
        }
        return isIllegalCall();
    }

    public Response subscribe(Request request, IAbilityCallback callback) {
        Pair<Boolean, Response> illegalCall = isIllegalCall(request);
        if (((Boolean) illegalCall.first).booleanValue()) {
            VLog.e(this.mTag, "subscribe illegal call, " + ((Response) illegalCall.second).getRespMsg());
            return (Response) illegalCall.second;
        }
        VLog.d(this.mTag, "subscribe, businessId: " + this.mBusinessId + ", abilityId: " + request.getAbilityId());
        IMixBridgeServer bridgeServer = this.mBridgeManager.getBridgeServer();
        if (this.mBridgeManager.isCreateBridge()) {
            ArrayList<BridgeRequest> requestList = new ArrayList<>();
            try {
                BridgeRequest bridgeRequest = BridgeDataConverter.convertSubscribeRequest(request, this.mPkgName, this.mBusinessId);
                requestList.add(bridgeRequest);
                if (callback != null) {
                    addCallback(this.mChangeListeners, bridgeRequest.getCallbackId(), callback);
                }
                BridgeResponse response = bridgeServer.subscribe(requestList);
                int respCode = response.getRespCode();
                if (respCode != 200) {
                    VLog.e(this.mTag, "subscribe respCode: " + respCode + ", respMsg: " + response.getRespMsg() + ", result: " + response.getPayload());
                }
                return BridgeDataConverter.convertResponse(response);
            } catch (Exception e) {
                VLog.e(this.mTag, "subscribe error." + e);
                return new Response(Constants.CODE_UNEXPECTED_ERROR, "subscribe execute error.");
            }
        }
        VLog.e(this.mTag, "subscribe, no connected.");
        return new Response(Constants.CODE_NOT_CONNECTED, "server not connected");
    }

    public Response unsubscribe(Request request) {
        Pair<Boolean, Response> illegalCall = isIllegalCall(request);
        if (((Boolean) illegalCall.first).booleanValue()) {
            VLog.e(this.mTag, "unsubscribe illegal call, " + ((Response) illegalCall.second).getRespMsg());
            return (Response) illegalCall.second;
        }
        VLog.d(this.mTag, "unsubscribe, businessId: " + this.mBusinessId + ", abilityId: " + request.getAbilityId());
        IMixBridgeServer bridgeServer = this.mBridgeManager.getBridgeServer();
        if (bridgeServer != null) {
            ArrayList<BridgeRequest> requests = new ArrayList<>();
            try {
                BridgeRequest bridgeRequest = BridgeDataConverter.convertSubscribeRequest(request, this.mPkgName, this.mBusinessId);
                this.mChangeListeners.remove(Integer.valueOf(bridgeRequest.getCallbackId()));
                requests.add(bridgeRequest);
                BridgeResponse response = bridgeServer.unsubscribe(requests);
                int respCode = response.getRespCode();
                if (respCode != 200) {
                    VLog.e(this.mTag, "unsubscribe respCode: " + respCode + ", respMsg: " + response.getRespMsg());
                }
                return BridgeDataConverter.convertResponse(response);
            } catch (Exception e) {
                VLog.e(this.mTag, "unsubscribe error." + e);
                return new Response(Constants.CODE_UNEXPECTED_ERROR, "unsubscribe execute error.");
            }
        }
        VLog.e(this.mTag, "unsubscribe, no connected.");
        return new Response(Constants.CODE_NOT_CONNECTED, "server not connected");
    }

    public Response unsubscribeAll() {
        Pair<Boolean, Response> illegalCall = isIllegalCall();
        if (((Boolean) illegalCall.first).booleanValue()) {
            VLog.e(this.mTag, "unsubscribeAll illegal call, " + ((Response) illegalCall.second).getRespMsg());
            return (Response) illegalCall.second;
        }
        VLog.d(this.mTag, "unsubscribeAll");
        this.mChangeListeners.clear();
        IMixBridgeServer bridgeServer = this.mBridgeManager.getBridgeServer();
        if (bridgeServer != null) {
            try {
                BridgeResponse response = bridgeServer.unsubscribeAll(this.mPkgName, Process.myPid());
                int respCode = response.getRespCode();
                if (respCode != 200) {
                    VLog.e(this.mTag, "unsubscribeAll respCode: " + respCode + ", respMsg: " + response.getRespMsg());
                }
                return BridgeDataConverter.convertResponse(response);
            } catch (Exception e) {
                VLog.e(this.mTag, "unsubscribeAll error." + e);
                return new Response(Constants.CODE_UNEXPECTED_ERROR, "unsubscribeAll execute error.");
            }
        }
        VLog.e(this.mTag, "unsubscribeAll, no init or has been released.");
        return new Response(Constants.CODE_NOT_CONNECTED, "server not connected");
    }

    public Response querySync(Request request) {
        Pair<Boolean, Response> illegalCall = isIllegalCall(request);
        if (((Boolean) illegalCall.first).booleanValue()) {
            VLog.e(this.mTag, "querySync illegal call, " + ((Response) illegalCall.second).getRespMsg());
            return (Response) illegalCall.second;
        }
        VLog.d(this.mTag, "querySync, businessId: " + this.mBusinessId + ", abilityId: " + request.getAbilityId());
        IMixBridgeServer bridgeServer = this.mBridgeManager.getBridgeServer();
        if (bridgeServer != null) {
            try {
                BridgeRequest bridgeRequest = BridgeDataConverter.convertQueryRequest(request, this.mPkgName, this.mBusinessId);
                BridgeResponse response = bridgeServer.querySync(bridgeRequest);
                int respCode = response.getRespCode();
                if (respCode != 200) {
                    VLog.e(this.mTag, "querySync respCode: " + respCode + ", respMsg: " + response.getRespMsg());
                }
                return BridgeDataConverter.convertResponse(response);
            } catch (Exception e) {
                VLog.e(this.mTag, "querySync error." + e);
                return new Response(Constants.CODE_UNEXPECTED_ERROR, "querySync execute error.");
            }
        }
        VLog.e(this.mTag, "querySync, no connected.");
        return new Response(Constants.CODE_NOT_CONNECTED, "server not connected");
    }

    public void queryAsync(Request request, IAbilityCallback callback) {
        Pair<Boolean, Response> illegalCall = isIllegalCall(request);
        if (((Boolean) illegalCall.first).booleanValue()) {
            VLog.e(this.mTag, "queryAsync illegal call." + ((Response) illegalCall.second).getRespMsg());
            if (callback != null) {
                callback.onResult((Response) illegalCall.second);
                return;
            }
            return;
        }
        VLog.d(this.mTag, "queryAsync, businessId: " + this.mBusinessId + ", abilityId: " + request.getAbilityId());
        IMixBridgeServer bridgeServer = this.mBridgeManager.getBridgeServer();
        if (this.mBridgeManager.isCreateBridge()) {
            try {
                BridgeRequest bridgeRequest = BridgeDataConverter.convertQueryRequest(request, this.mPkgName, this.mBusinessId);
                if (callback != null) {
                    addCallback(this.mQueryListeners, bridgeRequest.getCallbackId(), callback);
                }
                bridgeServer.queryAsync(bridgeRequest);
                return;
            } catch (Exception e) {
                VLog.e(this.mTag, "queryAsync error." + e);
                if (callback != null) {
                    callback.onResult(new Response(Constants.CODE_UNEXPECTED_ERROR, "queryAsync execute error."));
                    return;
                }
                return;
            }
        }
        VLog.e(this.mTag, "queryAsync, no connected.");
        if (callback != null) {
            callback.onResult(new Response(Constants.CODE_NOT_CONNECTED, "server not connected"));
        }
    }

    public void release() {
        synchronized (this) {
            if (this.mIsInit) {
                VLog.i(this.mTag, "release, mIsBind: " + this.mBridgeManager.isBind() + ", isConnected: " + this.mBridgeManager.isConnected());
                this.mQueryListeners.clear();
                this.mChangeListeners.clear();
                this.mConnectionListeners.clear();
                this.mBridgeManager.release(this.mBusinessId);
                this.mIsInit = false;
            }
        }
    }
}
