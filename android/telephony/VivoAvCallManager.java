package android.telephony;

import android.content.Context;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.IRemoteCallback;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.telephony.VivoAvCallManager;
import android.telephony.vturbo.VTurboNetworkConstants;
import com.android.internal.telephony.ITelephony;
import com.android.internal.util.FunctionalUtils;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/* loaded from: classes.dex */
public class VivoAvCallManager {
    public static final int EVENT_LISTEN_PHONE_PROCESS = 1;
    private static final String TAG = "VivoAvCallManager";
    private static VivoAvCallManager sInstance;
    private final Context mContext;
    private ITelephony mITelephony;
    private boolean mPhoneProcessLive;
    private final VivoTelephonyManager mVivoTelephonyManager;
    private final HashMap<AvCallLifeListener, SceneRemoteCallback> mLifeListeners = new HashMap<>();
    private final HashMap<AvCallQosListener, QosRemoteCallback> mQosListeners = new HashMap<>();
    private final HashSet<PhoneProcessListen> mPhoneProcessListeners = new HashSet<>();
    private final Object mLock = new Object();
    private Handler mMainHandler = new Handler(Looper.getMainLooper()) { // from class: android.telephony.VivoAvCallManager.1
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case 1:
                    VivoAvCallManager.this.listenPhoneProcessLive();
                    break;
            }
        }
    };
    private final IBinder.DeathRecipient mDeathRecipient = new AnonymousClass2();

    /* JADX INFO: Access modifiers changed from: private */
    static class SceneRemoteCallback extends IRemoteCallback.Stub {
        private final AvCallLifeListener mAvCallLifeListener;
        private final Executor mExecutor;

        public SceneRemoteCallback(AvCallLifeListener listener, Executor executor) {
            this.mExecutor = executor;
            this.mAvCallLifeListener = listener;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$sendResult$1(final Bundle data) throws Exception {
            this.mExecutor.execute(new Runnable() { // from class: android.telephony.VivoAvCallManager$SceneRemoteCallback$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$sendResult$0(data);
                }
            });
        }

        public void sendResult(final Bundle data) throws RemoteException {
            Binder.withCleanCallingIdentity(new FunctionalUtils.ThrowingRunnable() { // from class: android.telephony.VivoAvCallManager$SceneRemoteCallback$$ExternalSyntheticLambda0
                public final void runOrThrow() throws Exception {
                    this.f$0.lambda$sendResult$1(data);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* renamed from: onSceneEvent, reason: merged with bridge method [inline-methods] */
        public void lambda$sendResult$0(Bundle data) {
            String type = data.getString("type", "");
            boolean scentStart = data.getBoolean("scentStart", false);
            if (Objects.equals(type, "sceneLife")) {
                SceneInfo sceneInfo = SceneInfo.create(data);
                if (scentStart) {
                    this.mAvCallLifeListener.onSceneBegin(sceneInfo);
                } else {
                    this.mAvCallLifeListener.onSceneEnd(sceneInfo);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static class QosRemoteCallback extends IRemoteCallback.Stub {
        private final AvCallQosListener mAvCallQosListener;
        private final Executor mExecutor;

        public QosRemoteCallback(AvCallQosListener listener, Executor executor) {
            this.mExecutor = executor;
            this.mAvCallQosListener = listener;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$sendResult$1(final Bundle data) throws Exception {
            this.mExecutor.execute(new Runnable() { // from class: android.telephony.VivoAvCallManager$QosRemoteCallback$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$sendResult$0(data);
                }
            });
        }

        public void sendResult(final Bundle data) throws RemoteException {
            Binder.withCleanCallingIdentity(new FunctionalUtils.ThrowingRunnable() { // from class: android.telephony.VivoAvCallManager$QosRemoteCallback$$ExternalSyntheticLambda1
                public final void runOrThrow() throws Exception {
                    this.f$0.lambda$sendResult$1(data);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* renamed from: onQosEvent, reason: merged with bridge method [inline-methods] */
        public void lambda$sendResult$0(Bundle data) {
            String type = data.getString("type", "");
            if (Objects.equals(type, "stuckEvent")) {
                StuckInfo stuckInfo = StuckInfo.create(data);
                if (stuckInfo.isStuckFound()) {
                    this.mAvCallQosListener.onStuckFound(stuckInfo);
                } else if (stuckInfo.isStuckBegin()) {
                    this.mAvCallQosListener.onStuckBegin(stuckInfo);
                } else if (stuckInfo.isStuckEnd()) {
                    this.mAvCallQosListener.onStuckEnd(stuckInfo);
                }
            }
        }
    }

    public static VivoAvCallManager getInstance(Context context) {
        if (sInstance == null) {
            synchronized (VivoAvCallManager.class) {
                if (sInstance == null) {
                    sInstance = new VivoAvCallManager(context);
                }
            }
        }
        return sInstance;
    }

    private VivoAvCallManager(Context context) {
        this.mContext = context;
        this.mVivoTelephonyManager = VivoTelephonyManager.getInstance(context);
        listenPhoneProcessLive();
    }

    /* renamed from: android.telephony.VivoAvCallManager$2, reason: invalid class name */
    class AnonymousClass2 implements IBinder.DeathRecipient {
        AnonymousClass2() {
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            Rlog.e(VivoAvCallManager.TAG, "binderDied");
            synchronized (VivoAvCallManager.this.mLock) {
                VivoAvCallManager.this.mPhoneProcessLive = false;
                VivoAvCallManager.this.mITelephony.asBinder().unlinkToDeath(VivoAvCallManager.this.mDeathRecipient, 0);
                VivoAvCallManager.this.mITelephony = null;
                VivoAvCallManager.this.mLifeListeners.clear();
                VivoAvCallManager.this.mQosListeners.clear();
                VivoAvCallManager.this.mPhoneProcessListeners.forEach(new Consumer() { // from class: android.telephony.VivoAvCallManager$2$$ExternalSyntheticLambda1
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        VivoAvCallManager.PhoneProcessListen phoneProcessListen = (VivoAvCallManager.PhoneProcessListen) obj;
                        phoneProcessListen.invokeFromExecutor(new Runnable() { // from class: android.telephony.VivoAvCallManager$2$$ExternalSyntheticLambda0
                            @Override // java.lang.Runnable
                            public final void run() {
                                phoneProcessListen.onPhoneStateChanged(false);
                            }
                        });
                    }
                });
            }
            VivoAvCallManager.this.mMainHandler.sendEmptyMessage(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void listenPhoneProcessLive() {
        synchronized (this.mLock) {
            if (this.mITelephony != null) {
                return;
            }
            this.mITelephony = ITelephony.Stub.asInterface(ServiceManager.getService("phone"));
            if (this.mITelephony != null) {
                try {
                    this.mITelephony.asBinder().linkToDeath(this.mDeathRecipient, 0);
                    this.mPhoneProcessLive = true;
                    this.mPhoneProcessListeners.forEach(new Consumer() { // from class: android.telephony.VivoAvCallManager$$ExternalSyntheticLambda1
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            VivoAvCallManager.PhoneProcessListen phoneProcessListen = (VivoAvCallManager.PhoneProcessListen) obj;
                            phoneProcessListen.invokeFromExecutor(new Runnable() { // from class: android.telephony.VivoAvCallManager$$ExternalSyntheticLambda0
                                @Override // java.lang.Runnable
                                public final void run() {
                                    phoneProcessListen.onPhoneStateChanged(true);
                                }
                            });
                        }
                    });
                } catch (Exception e) {
                    Rlog.e(TAG, "listenPhoneProcessLive error:" + e);
                }
            }
            if (!this.mPhoneProcessLive) {
                this.mMainHandler.sendEmptyMessageDelayed(1, 1000L);
            }
        }
    }

    public void registerPhoneProcessListen(final PhoneProcessListen listener) {
        synchronized (this.mLock) {
            this.mPhoneProcessListeners.add(listener);
            if (this.mPhoneProcessLive) {
                listener.invokeFromExecutor(new Runnable() { // from class: android.telephony.VivoAvCallManager$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        listener.onPhoneStateChanged(true);
                    }
                });
            }
        }
    }

    public void unregisterPhoneProcessListen(PhoneProcessListen listener) {
        synchronized (this.mLock) {
            this.mPhoneProcessListeners.remove(listener);
        }
    }

    public boolean registerAvCallSceneCallback(AvCallLifeListener listener, Executor executor) {
        Rlog.d(TAG, "registerAvCallSceneCallback listener:" + listener + ", executor:" + executor);
        try {
            if (this.mLifeListeners.containsKey(listener)) {
                logw("registerAvCallSceneCallback error for Duplicate registration:" + listener);
                return true;
            }
            IRemoteCallback sceneRemoteCallback = new SceneRemoteCallback(listener, executor);
            this.mLifeListeners.put(listener, sceneRemoteCallback);
            return this.mVivoTelephonyManager.registerAvCallSceneCallback(sceneRemoteCallback);
        } catch (Exception e) {
            Rlog.e(TAG, "registerAvCallSceneCallback e:" + e);
            return false;
        }
    }

    public void unregisterAvCallSceneCallback(AvCallLifeListener listener) {
        logd("unregisterAvCallSceneCallback listener:" + listener);
        try {
            IRemoteCallback iRemoteCallback = (SceneRemoteCallback) this.mLifeListeners.remove(listener);
            if (iRemoteCallback == null) {
                logw("unregisterAvCallSceneCallback error for listener does not exist:" + listener);
            } else {
                this.mVivoTelephonyManager.unregisterAvCallSceneCallback(iRemoteCallback);
            }
        } catch (Exception e) {
            loge("unregisterAvCallSceneCallback e:" + e);
        }
    }

    public boolean registerAvCallStuckCallback(AvCallQosListener listener, Executor executor) {
        logd("registerAvCallStuckCallback listener:" + listener + ", executor:" + executor);
        try {
            IRemoteCallback qosRemoteCallback = new QosRemoteCallback(listener, executor);
            this.mQosListeners.put(listener, qosRemoteCallback);
            return this.mVivoTelephonyManager.registerAvCallStuckCallback(qosRemoteCallback);
        } catch (Exception e) {
            loge("registerAvCallStuckCallback e:" + e);
            return false;
        }
    }

    public void unregisterAvCallStuckCallback(AvCallQosListener listener) {
        logd("unregisterAvCallStuckCallback listener:" + listener);
        try {
            this.mVivoTelephonyManager.unregisterAvCallStuckCallback((QosRemoteCallback) this.mQosListeners.remove(listener));
        } catch (Exception e) {
            loge("unregisterAvCallStuckCallback e:" + e);
        }
    }

    public static class AvCallLifeListener {
        public void onSceneBegin(SceneInfo sceneInfo) {
        }

        public void onSceneEnd(SceneInfo rawSceneInfo) {
        }
    }

    public static class AvCallQosListener {
        public void onStuckFound(StuckInfo stuckInfo) {
        }

        public void onStuckBegin(StuckInfo stuckInfo) {
        }

        public void onStuckEnd(StuckInfo stuckInfo) {
        }
    }

    public static class PhoneProcessListen {
        private Executor mExecutor;

        public PhoneProcessListen(Executor executor) {
            Objects.requireNonNull(executor);
            this.mExecutor = executor;
        }

        public void invokeFromExecutor(Runnable runnable) {
            this.mExecutor.execute(runnable);
        }

        public void onPhoneStateChanged(boolean live) {
        }
    }

    public static class SceneInfo {
        private final String mPkgName;
        private final int mSceneType;
        private final int mUid;

        public static SceneInfo create(Bundle data) {
            int uid = data.getInt("uid", -1);
            String pkgName = data.getString("pkgName", "");
            int sceneType = data.getInt(VTurboNetworkConstants.KEY_SCENETYPE, -1);
            return new SceneInfo(uid, pkgName, sceneType);
        }

        private SceneInfo(int uid, String pkgName, int sceneType) {
            this.mUid = uid;
            this.mPkgName = pkgName;
            this.mSceneType = sceneType;
        }

        public int getUid() {
            return this.mUid;
        }

        public String getPkgName() {
            return this.mPkgName;
        }

        public int getSceneType() {
            return this.mSceneType;
        }

        public String toString() {
            return "SceneInfo{mUid=" + this.mUid + ", mPkgName='" + this.mPkgName + "', mSceneType=" + this.mSceneType + '}';
        }
    }

    public static class StuckInfo {
        private final int mMainType;
        private final String mPkgName;
        private final int mStuckStage;
        private final int mStuckType;
        private final int mSubType;
        private final int mUid;

        public static StuckInfo create(Bundle data) {
            int uid = data.getInt("uid", -1);
            String pkgName = data.getString("pkgName", "");
            int stuckType = data.getInt("stuckType", -1);
            int stuckStage = data.getInt("stuckStage", -1);
            int mainType = data.getInt("mainType", -1);
            int subType = data.getInt("subType", -1);
            return new StuckInfo(uid, pkgName, stuckType, stuckStage, mainType, subType);
        }

        private StuckInfo(int uid, String pkgName, int stuckType, int stuckStage, int mainType, int subType) {
            this.mUid = uid;
            this.mPkgName = pkgName;
            this.mStuckType = stuckType;
            this.mStuckStage = stuckStage;
            this.mMainType = mainType;
            this.mSubType = subType;
        }

        public int getUid() {
            return this.mUid;
        }

        public String getPkgName() {
            return this.mPkgName;
        }

        public int getStuckType() {
            return this.mStuckType;
        }

        public int getStuckStage() {
            return this.mStuckStage;
        }

        public int getMainType() {
            return this.mMainType;
        }

        public int getSubType() {
            return this.mSubType;
        }

        public boolean isStuckFound() {
            return this.mStuckStage == 1;
        }

        public boolean isStuckBegin() {
            return this.mStuckStage == 2;
        }

        public boolean isStuckEnd() {
            return this.mStuckStage == 3;
        }

        public String toString() {
            return "StuckInfo{mUid=" + this.mUid + ", mPkgName='" + this.mPkgName + "', mStuckType=" + this.mStuckType + ", mStuckStage=" + this.mStuckStage + ", mMainType=" + this.mMainType + ", mSubType=" + this.mSubType + '}';
        }
    }

    private static void logd(String s) {
        Rlog.d(TAG, s);
    }

    private static void logi(String s) {
        Rlog.i(TAG, s);
    }

    private static void logw(String s) {
        Rlog.w(TAG, s);
    }

    private static void loge(String s) {
        Rlog.e(TAG, s);
    }
}
