package com.vivo.framework.aivirus;

import android.app.ActivityThread;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.os.RemoteException;
import android.os.SystemClock;
import android.telephony.ims.VivoImsReasonInfo;
import android.text.TextUtils;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import vivo.app.aivirus.AbsVivoBehaviorEngManager;
import vivo.app.aivirus.BehaviorPolicy;
import vivo.app.aivirus.IBehaviorExtraCallback;
import vivo.app.aivirus.IBehaviorPolicyCallback;

/* loaded from: classes.dex */
public abstract class AbstractBehaviorProcessor implements IBehaviorProcessor {
    private static final String TAG = "AbstractBehaviorProcessor";
    static final int TYPE_REMOTE = 0;
    static final int TYPE_SYSTEM = 1;

    public static AbstractBehaviorProcessor newInstance(Integer type) {
        if (type.intValue() == 0) {
            return new RemoteBehaviorProcessor();
        }
        if (type.intValue() == 1) {
            return new SystemBehaviorProcessor();
        }
        throw new IllegalArgumentException("type is invalid");
    }

    void sendBehaviorInner(int uid, int action) {
        VivoBehaviorEngManager.getInstance().getBehaviorRegistrar().sendBehavior(uid, action);
    }

    void sendBehaviorRealtimeInner(int uid, int action, Bundle bundle) {
        VivoBehaviorEngManager.getInstance().getBehaviorRegistrar().sendBehaviorRealtime(uid, action, bundle);
    }

    void sendBehaviorRealtimeInner(String pkgName, int action, Bundle bundle) {
        VivoBehaviorEngManager.getInstance().getBehaviorRegistrar().sendBehaviorRealtime(pkgName, action, bundle);
    }

    public static class RemoteBehaviorProcessor extends AbstractBehaviorProcessor {
        private static final String TAG = "RemoteBehaviorProcessor";
        private ProcessThread mProcessorThread = new ProcessThread(this);

        public RemoteBehaviorProcessor() {
            this.mProcessorThread.start();
        }

        @Override // com.vivo.framework.aivirus.IBehaviorProcessor
        public void sendBehavior(int uid, int action) {
            sendBehavior(null, uid, action, null);
        }

        @Override // com.vivo.framework.aivirus.IBehaviorProcessor
        public void sendBehaviorRealtime(int uid, int action, Bundle bundle) {
            if (uid < 10000) {
                return;
            }
            sendBehavior(null, uid, action, bundle);
        }

        @Override // com.vivo.framework.aivirus.IBehaviorProcessor
        public void sendBehaviorRealtime(String packageName, int action, Bundle bundle) {
            sendBehavior(packageName, -1, action, bundle);
        }

        public void sendBehavior(String pkg, int uid, int action, Bundle bundle) {
            if (this.mProcessorThread != null && !this.mProcessorThread.isEventDrop()) {
                try {
                    Message message = Message.obtain();
                    message.what = 0;
                    message.obj = new BehaviorEvent(pkg, uid, action, bundle);
                    this.mProcessorThread.sendMessage(message);
                } catch (Exception e) {
                    LogUtils.e(TAG, "put BehaviorEvent failed:" + e.getMessage());
                }
            }
        }
    }

    static class ProcessThread extends Thread {
        private static final int MAX_TRY_COUNT = 3;
        private static final int MSG_BEHAVIOR_EVENT_ADD = 0;
        private static final int MSG_BEHAVIOR_EVENT_FINISH = 1;
        private static final int QUEUE_MAX = 32;
        private static final int STATE_ACTIVE = 0;
        private static final int STATE_FINISHED = 2;
        private static final int STATE_FINISHING = 1;
        private static final String TAG = "ProcessThread";
        protected BehaviorPolicy mBehaviorPolicy;
        private IBehaviorPolicyCallback mBehaviorPolicyCallback;
        private final BlockingQueue<Message> mBehaviorQueue;
        private boolean mIsServer;
        private MediaProviderFactory mMediaProviderFactory;
        int mMyUid;
        private final RemoteBehaviorProcessor mProcessor;
        private volatile int mThreadState;
        private int mTryCount;

        private ProcessThread(RemoteBehaviorProcessor processor) {
            super("VBE-behavior-client");
            this.mThreadState = 0;
            this.mBehaviorQueue = new LinkedBlockingQueue(32);
            this.mIsServer = false;
            this.mMyUid = Process.myUid();
            this.mTryCount = 0;
            this.mProcessor = processor;
        }

        public void sendMessage(Message message) {
            try {
                this.mBehaviorQueue.offer(message);
            } catch (Exception e) {
                LogUtils.e(TAG, "sendMessage e" + e.getMessage());
            }
        }

        private void scheduleProcessorFinished() {
            long lastRecordTime = this.mBehaviorPolicy.getLastRecordTime(this.mMyUid);
            long elapsedRealtime = SystemClock.elapsedRealtime();
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.vivo.framework.aivirus.AbstractBehaviorProcessor.ProcessThread.1
                @Override // java.lang.Runnable
                public void run() {
                    ProcessThread.this.finish();
                }
            }, lastRecordTime - elapsedRealtime > 0 ? lastRecordTime - elapsedRealtime : 0L);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void finish() {
            if (!isEventDrop()) {
                try {
                    this.mThreadState = 1;
                    Message message = Message.obtain();
                    message.what = 1;
                    sendMessage(message);
                } catch (Exception e) {
                    LogUtils.e(TAG, "put EndEvent failed:" + e.getMessage());
                }
            }
        }

        private boolean initBehaviorPolicy() {
            try {
                if (this.mBehaviorPolicy == null) {
                    LogUtils.i(TAG, "mIsServer:" + this.mIsServer + ",pkg:" + ActivityThread.currentPackageName());
                    this.mBehaviorPolicy = VivoBehaviorEngManager.getInstance().getBehaviorRegistrar().getBehaviorPolicy(!this.mIsServer);
                    if (!this.mIsServer) {
                        scheduleProcessorFinished();
                    } else {
                        registerBehaviorPolicyChanged();
                    }
                }
            } catch (Exception e) {
                LogUtils.e(TAG, "initBehaviorPolicy error:" + e.getMessage());
            }
            return this.mBehaviorPolicy != null;
        }

        private boolean isEnableNow() {
            if (isEventDrop()) {
                return false;
            }
            if (this.mIsServer) {
                return true;
            }
            if (this.mBehaviorPolicy != null) {
                return this.mBehaviorPolicy.isBehaviorsValid(this.mMyUid);
            }
            return false;
        }

        public boolean isEventDrop() {
            return this.mThreadState != 0;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() throws InterruptedException {
            this.mIsServer = VivoBehaviorEngManager.getInstance().isServer();
            if (!this.mIsServer) {
                initBehaviorPolicy();
            }
            while (isEnableNow()) {
                try {
                    Message message = this.mBehaviorQueue.take();
                    if (message.what == 0) {
                        Object obj = message.obj;
                        if (obj instanceof BehaviorEvent) {
                            BehaviorEvent event = (BehaviorEvent) obj;
                            int uid = event.getUid();
                            int action = event.getAction();
                            if (AbsVivoBehaviorEngManager.isRealtimeAction(action)) {
                                if (action == 9001) {
                                    if (event.getBundle() != null) {
                                        if (this.mMediaProviderFactory == null) {
                                            this.mMediaProviderFactory = new MediaProviderFactory();
                                        }
                                        Bundle bundle = event.getBundle();
                                        if (bundle != null) {
                                            this.mMediaProviderFactory.add(uid, bundle.getString("path", null));
                                        }
                                    }
                                } else if (!TextUtils.isEmpty(event.getPackageName())) {
                                    this.mProcessor.sendBehaviorRealtimeInner(event.getPackageName(), action, event.getBundle());
                                } else {
                                    this.mProcessor.sendBehaviorRealtimeInner(uid, action, event.getBundle());
                                }
                            } else {
                                boolean initBehaviorPolicy = initBehaviorPolicy();
                                if (initBehaviorPolicy) {
                                    if (this.mBehaviorPolicy.isBehaviorsValid(uid)) {
                                        this.mProcessor.sendBehaviorInner(uid, action);
                                        this.mBehaviorPolicy.reduceCount(uid);
                                    }
                                } else {
                                    throw new RuntimeException("initBehaviorPolicy fail");
                                }
                            }
                        }
                    }
                    this.mTryCount = 0;
                } catch (Exception e) {
                    LogUtils.e(TAG, "take from behavior queue failed:" + e.getMessage());
                    if (this.mIsServer && this.mTryCount < 3) {
                        this.mTryCount++;
                    }
                }
            }
            try {
                this.mBehaviorQueue.clear();
                unregisterBehaviorPolicyChanged();
                if (this.mMediaProviderFactory != null) {
                    this.mMediaProviderFactory.unregisterBehaviorExtraChangedCallBack();
                }
            } catch (Exception e2) {
                LogUtils.e(TAG, "ProcessThread release failed:" + e2.getMessage());
            }
            this.mThreadState = 2;
        }

        private void registerBehaviorPolicyChanged() {
            this.mBehaviorPolicyCallback = new IBehaviorPolicyCallback.Stub() { // from class: com.vivo.framework.aivirus.AbstractBehaviorProcessor.ProcessThread.2
                public void onPolicyChanged(BehaviorPolicy behaviorPolicy) {
                    ProcessThread.this.mBehaviorPolicy = behaviorPolicy;
                }
            };
            VivoBehaviorEngManager.getInstance().getBehaviorRegistrar().registerBehaviorPolicyChangedCallBack(this.mBehaviorPolicyCallback);
        }

        private void unregisterBehaviorPolicyChanged() {
            if (this.mIsServer & (this.mBehaviorPolicyCallback != null)) {
                VivoBehaviorEngManager.getInstance().getBehaviorRegistrar().unregisterBehaviorPolicyChangedCallBack(this.mBehaviorPolicyCallback);
            }
        }

        private class MediaProviderFactory {
            private IBehaviorExtraCallback mIBehaviorExtraCallback;
            private int mLastUid;
            private int mMpCount = 0;
            private int mMpCountDiff = 0;
            private long mMpTime = 0;
            private long mMpInterval = 0;
            private final LinkedHashMap<Integer, Long> mKeySendMap = new LinkedHashMap<>();
            private final Queue<Element> mMpQueue = new ArrayDeque();
            private HashMap<String, Integer> mPathDiffMap = new HashMap<>();
            private int mCounter = 0;

            public MediaProviderFactory() {
                this.mIBehaviorExtraCallback = new IBehaviorExtraCallback.Stub() { // from class: com.vivo.framework.aivirus.AbstractBehaviorProcessor.ProcessThread.MediaProviderFactory.1
                    public void onExtraChanged(Bundle bundle) throws RemoteException {
                        MediaProviderFactory.this.initParams(bundle);
                    }
                };
                VivoBehaviorEngManager.getInstance().getBehaviorRegistrar().registerBehaviorExtraChangedCallBack(this.mIBehaviorExtraCallback);
                initParams(VivoBehaviorEngManager.getInstance().getBehaviorRegistrar().getBehaviorExtra());
            }

            public void unregisterBehaviorExtraChangedCallBack() {
                VivoBehaviorEngManager.getInstance().getBehaviorRegistrar().unregisterBehaviorExtraChangedCallBack(this.mIBehaviorExtraCallback);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public synchronized void initParams(Bundle bundle) {
                if (bundle == null) {
                    this.mMpCount = 0;
                    this.mMpCountDiff = 0;
                    this.mMpTime = 0L;
                    this.mMpInterval = 0L;
                } else {
                    this.mMpCount = bundle.getInt("mp_count", 0);
                    this.mMpCountDiff = bundle.getInt("mp_count_diff", 0);
                    this.mMpTime = bundle.getLong("mp_time", 0L);
                    this.mMpInterval = bundle.getLong("mp_interval", 0L);
                }
                this.mKeySendMap.clear();
                this.mMpQueue.clear();
                this.mLastUid = 0;
            }

            public synchronized void add(int uid, String path) {
                Long lastTime;
                if (this.mMpCount != 0 && this.mMpTime != 0 && !TextUtils.isEmpty(path)) {
                    if (uid == this.mLastUid) {
                        this.mCounter++;
                    } else {
                        this.mCounter = 1;
                    }
                    this.mLastUid = uid;
                    Element element = null;
                    if (this.mMpQueue.size() >= this.mMpCount) {
                        element = this.mMpQueue.remove();
                    }
                    long elapsedRealtime = SystemClock.elapsedRealtime();
                    if (element == null) {
                        element = new Element(uid, path, elapsedRealtime);
                    } else {
                        element.setUid(uid);
                        element.setPath(path);
                        element.setTime(elapsedRealtime);
                    }
                    this.mMpQueue.offer(element);
                    if (this.mCounter >= this.mMpCount && ((lastTime = this.mKeySendMap.get(Integer.valueOf(uid))) == null || elapsedRealtime - lastTime.longValue() > this.mMpInterval)) {
                        isValid(elapsedRealtime);
                    }
                }
            }

            private void isValid(long elapsedRealtime) {
                Element firstElement = this.mMpQueue.element();
                if (elapsedRealtime - firstElement.time <= this.mMpTime) {
                    this.mPathDiffMap.clear();
                    for (Element element : this.mMpQueue) {
                        if (element != null) {
                            this.mPathDiffMap.put(element.getPath(), 1);
                        }
                    }
                    int diffSize = this.mPathDiffMap.entrySet().size();
                    if (diffSize >= this.mMpCountDiff) {
                        recordKey(firstElement.getUid(), elapsedRealtime);
                        ProcessThread.this.mProcessor.sendBehaviorRealtimeInner(firstElement.getUid(), VivoImsReasonInfo.CODE_SIP_400_BAD_REQUEST, (Bundle) null);
                    } else {
                        this.mCounter -= this.mMpCountDiff - diffSize;
                    }
                }
            }

            private void recordKey(int key, long elapsedRealtime) {
                Iterator<Map.Entry<Integer, Long>> iterator = this.mKeySendMap.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<Integer, Long> next = iterator.next();
                    if (elapsedRealtime - next.getValue().longValue() <= this.mMpInterval) {
                        break;
                    } else {
                        iterator.remove();
                    }
                }
                this.mKeySendMap.put(Integer.valueOf(key), Long.valueOf(elapsedRealtime));
            }
        }

        private static class Element {
            private String path;
            private long time;
            private int uid;

            public Element(int uid, String path, long time) {
                this.uid = uid;
                this.path = path;
                this.time = time;
            }

            public int getUid() {
                return this.uid;
            }

            public long getTime() {
                return this.time;
            }

            public void setUid(int uid) {
                this.uid = uid;
            }

            public void setTime(long time) {
                this.time = time;
            }

            public String getPath() {
                return this.path;
            }

            public void setPath(String path) {
                this.path = path;
            }

            public String toString() {
                return "Element{uid='" + this.uid + "', time=" + this.time + '}';
            }
        }
    }

    public static class SystemBehaviorProcessor extends AbstractBehaviorProcessor {
        private static final String TAG = "SystemBehaviorProcessor";

        @Override // com.vivo.framework.aivirus.IBehaviorProcessor
        public void sendBehavior(int uid, int action) {
            sendBehaviorInner(uid, action);
        }

        @Override // com.vivo.framework.aivirus.IBehaviorProcessor
        public void sendBehaviorRealtime(int uid, int action, Bundle bundle) {
            sendBehaviorRealtimeInner(uid, action, bundle);
        }

        @Override // com.vivo.framework.aivirus.IBehaviorProcessor
        public void sendBehaviorRealtime(String packageName, int action, Bundle bundle) {
            sendBehaviorRealtimeInner(packageName, action, bundle);
        }
    }
}
