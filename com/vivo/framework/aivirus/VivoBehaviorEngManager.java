package com.vivo.framework.aivirus;

import android.app.ActivityThread;
import android.content.pm.IPackageManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Process;
import android.os.ServiceManager;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.vivo.fingerprint.FingerprintConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import vivo.app.aivirus.AbsVivoBehaviorEngManager;
import vivo.app.aivirus.BehaviorPolicy;
import vivo.app.aivirus.IAppBehaviorCallback;
import vivo.app.aivirus.IBehaviorExtraCallback;
import vivo.app.aivirus.IBehaviorPolicyCallback;
import vivo.app.aivirus.IVivoBehaviorEngService;

/* loaded from: classes.dex */
public class VivoBehaviorEngManager extends AbsVivoBehaviorEngManager implements IBehaviorProcessor {
    private static final int DETECT_TIMES_LIMIT = 11;
    private static final String TAG = "VBEmanager";
    public static final String TAG_DANGER_VECTOR_LIST = "danger_list";
    public static final String TAG_DETECT_INTERVAL = "detect_interval";
    public static final String TAG_FIRST_TRIGGER_TIME = "trigger_time";
    public static final String TAG_PACKAGE_LIMIT = "package_limit";
    public static final String TAG_VECTOR_LIMIT = "vector_limit";
    public static final String TAG_VECTOR_TRIGGER_QUANTITY = "trigger_quantity";
    private int detectTimeInterval;
    private int fisrtTriggerTime;
    private volatile IBehaviorProcessor mBehaviorProcessor;
    private final BehaviorRegistrar mBehaviorRegistrar;
    private ArrayList<Integer> mDangerVectorList;
    private volatile Boolean mIsServer;
    private Handler mNotifyHandler;
    private HandlerThread mNotifyThread;
    private LinkedBlockingQueue<String> mPackageFilter;
    private VivoBehaviorEngListener mVBEListener;
    private ArrayMap<String, VivoAction> mVectorMap;
    private int pkgLimit;
    private int vectorLimit;
    private int vectorTriggerNO;
    public static VivoBehaviorEngManager sInstance = null;
    private static IVivoBehaviorEngService sService = null;
    private static boolean isVBEEnable = false;
    private static IPackageManager mPM = null;

    public static VivoBehaviorEngManager getInstance(IVivoBehaviorEngService service) {
        synchronized (VivoBehaviorEngManager.class) {
            if (sInstance == null) {
                sInstance = new VivoBehaviorEngManager(service);
            }
        }
        return sInstance;
    }

    private VivoBehaviorEngManager(IVivoBehaviorEngService service) {
        this.pkgLimit = 5;
        this.vectorLimit = 500;
        this.detectTimeInterval = 30000;
        this.vectorTriggerNO = 10;
        this.fisrtTriggerTime = 5;
        this.mDangerVectorList = new ArrayList<>(Arrays.asList(Integer.valueOf(FingerprintConstants.ACQUIRED_UNOFFICIAL_FILM), 1007, 1053, 1005));
        this.mNotifyThread = null;
        this.mBehaviorRegistrar = new BehaviorRegistrar();
        sService = service;
    }

    public VivoBehaviorEngManager() {
        this.pkgLimit = 5;
        this.vectorLimit = 500;
        this.detectTimeInterval = 30000;
        this.vectorTriggerNO = 10;
        this.fisrtTriggerTime = 5;
        this.mDangerVectorList = new ArrayList<>(Arrays.asList(Integer.valueOf(FingerprintConstants.ACQUIRED_UNOFFICIAL_FILM), 1007, 1053, 1005));
        this.mNotifyThread = null;
        this.mBehaviorRegistrar = new BehaviorRegistrar();
        sService = getService();
    }

    public static VivoBehaviorEngManager getInstance() {
        if (sInstance == null) {
            sInstance = new VivoBehaviorEngManager();
        }
        return sInstance;
    }

    static IVivoBehaviorEngService getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_behavior_service");
        if (b == null) {
            return null;
        }
        sService = IVivoBehaviorEngService.Stub.asInterface(b);
        return sService;
    }

    public void initVBEManager(Bundle bundle) throws SecurityException {
        LogUtils.d(TAG, "initVBEManager");
        if (isVBEEnable) {
            LogUtils.d(TAG, "initVBEManager  isVBEEnable  true");
            return;
        }
        LogUtils.d(TAG, "initVBEManager  isVBEEnable  false");
        if (sService == null) {
            LogUtils.d(TAG, "initVBEManager  null == sService");
            sService = getService();
        }
        LogUtils.d(TAG, "initVBEManager  null != sService");
        this.pkgLimit = bundle.getInt(TAG_PACKAGE_LIMIT);
        this.vectorLimit = bundle.getInt(TAG_VECTOR_LIMIT);
        this.vectorTriggerNO = bundle.getInt(TAG_VECTOR_TRIGGER_QUANTITY);
        this.detectTimeInterval = bundle.getInt(TAG_DETECT_INTERVAL);
        this.fisrtTriggerTime = bundle.getInt(TAG_FIRST_TRIGGER_TIME);
        this.mPackageFilter = new LinkedBlockingQueue<>(this.pkgLimit);
        this.mVectorMap = new ArrayMap<>(this.vectorLimit);
        mPM = ActivityThread.getPackageManager();
        this.mNotifyThread = new HandlerThread("VBE-action-notify");
        this.mNotifyThread.start();
        this.mNotifyHandler = this.mNotifyThread.getThreadHandler();
        isVBEEnable = true;
    }

    public void disableVBEManager() {
        sService = null;
        if (this.mPackageFilter != null) {
            this.mPackageFilter.clear();
            this.mPackageFilter = null;
        }
        if (this.mVectorMap != null) {
            this.mVectorMap.clear();
            this.mVectorMap = null;
        }
        if (this.mNotifyThread != null) {
            this.mNotifyThread.quit();
            this.mNotifyThread = null;
        }
        if (mPM != null) {
            mPM = null;
        }
        if (this.mNotifyHandler != null) {
            this.mNotifyHandler = null;
        }
        isVBEEnable = false;
    }

    public void setAction(String callingApp, int uid, int actionId) {
        if (uid < 10000 && uid > 0) {
            return;
        }
        sendBehavior(uid, actionId);
        sService = getService();
        if (sService != null) {
            try {
                sService.notifyAction(callingApp, uid, actionId);
            } catch (Exception e) {
                LogUtils.e(TAG, "setAction Remote E:" + e);
            }
        }
    }

    public void notifyAction(String callingApp, int uid, int actionId) {
        setAction(callingApp, uid, actionId);
    }

    public void handleAction(String callingApp, int uid, int actionId) {
        if ((uid >= 10000 || uid <= 0) && isVBEEnable && this.mNotifyHandler != null && sService != null) {
            this.mNotifyHandler.post(new NotifyRunnable(actionId, callingApp, uid));
        }
    }

    private class NotifyRunnable implements Runnable {
        private int mActiondId;
        private String mCallingApp;
        private int mCallingUid;

        public NotifyRunnable(int actionId, String callingApp, int callingUid) {
            this.mActiondId = actionId;
            this.mCallingApp = callingApp;
            this.mCallingUid = callingUid;
        }

        @Override // java.lang.Runnable
        public void run() {
            String[] packages;
            try {
                String packageName = this.mCallingApp;
                if (packageName == null && this.mCallingUid != -1 && (packages = VivoBehaviorEngManager.mPM.getPackagesForUid(this.mCallingUid)) != null && packages.length > 0) {
                    packageName = packages[0];
                }
                if ("com.antiy.behaviortriggertest".equals(packageName)) {
                    LogUtils.d(VivoBehaviorEngManager.TAG, "actionId:" + this.mActiondId);
                    return;
                }
                if (VivoBehaviorEngManager.this.mPackageFilter != null && VivoBehaviorEngManager.this.mPackageFilter.contains(packageName)) {
                    long origId = Binder.clearCallingIdentity();
                    try {
                        try {
                            VivoBehaviorEngManager.this.addAction(packageName, this.mActiondId);
                        } catch (Exception e) {
                            LogUtils.e(VivoBehaviorEngManager.TAG, "notifyAction Exception E:" + e);
                            Binder.restoreCallingIdentity(origId);
                        }
                    } finally {
                        Binder.restoreCallingIdentity(origId);
                    }
                }
            } catch (Exception re) {
                LogUtils.e(VivoBehaviorEngManager.TAG, "App Process of Activity Listener died when notifyLaunchActivity!" + re);
            }
        }
    }

    public void addAction(String packageName, int actionId) {
        synchronized (this) {
            if (this.mVectorMap == null) {
                return;
            }
            VivoAction bvivoAction = this.mVectorMap.get(packageName);
            long current = System.currentTimeMillis();
            if (bvivoAction.getStartTime() == 0) {
                bvivoAction.setStartTime(current);
            }
            if (bvivoAction.getActionSize() < this.vectorLimit) {
                bvivoAction.addAction(actionId);
            } else {
                if (this.mPackageFilter.contains(packageName)) {
                    LogUtils.d(TAG, "Reach action limit and delete: " + packageName);
                    this.mPackageFilter.remove(packageName);
                }
                if (this.mVectorMap.containsKey(packageName)) {
                    this.mVectorMap.remove(packageName);
                }
            }
            if (this.mDangerVectorList.contains(Integer.valueOf(actionId))) {
                LogUtils.d(TAG, "Danger Vector Id:" + actionId);
                readToTrigger(Long.valueOf(current), packageName, bvivoAction);
                return;
            }
            if (bvivoAction.getActionSize() == this.vectorTriggerNO) {
                LogUtils.d(TAG, "aivirus trigger reason: frequency");
                readToTrigger(Long.valueOf(current), packageName, bvivoAction);
            } else if (bvivoAction.getDetectTimes() == 0 && current - bvivoAction.getStartTime() >= this.fisrtTriggerTime * 1000) {
                LogUtils.d(TAG, "aivirus trigger reason: first time");
                readToTrigger(Long.valueOf(current), packageName, bvivoAction);
            } else if (current - bvivoAction.getStartTime() >= calculate(bvivoAction.getDetectTimes()) * 60 * 1000) {
                readToTrigger(Long.valueOf(current), packageName, bvivoAction);
            }
        }
    }

    private void readToTrigger(Long currentTime, String packageName, VivoAction bveVector) {
        if (TextUtils.isEmpty(packageName) || bveVector == null) {
            return;
        }
        if (currentTime.longValue() - bveVector.getLastDetectTime() >= this.detectTimeInterval) {
            LogUtils.d(TAG, "aivirus triggerDetect:" + packageName + " detectTimes:" + bveVector.getDetectTimes());
            this.mVBEListener.onNewAction(packageName, bveVector.getDetectVectors());
            bveVector.setLastDetectTime(currentTime.longValue());
            bveVector.setDetectTimes();
        }
        if (bveVector.getDetectTimes() >= 11) {
            if (this.mPackageFilter.contains(packageName)) {
                LogUtils.d(TAG, "Reach times limit and delete: " + packageName);
                this.mPackageFilter.remove(packageName);
            }
            if (this.mVectorMap.containsKey(packageName)) {
                this.mVectorMap.remove(packageName);
            }
        }
    }

    public void addFilterPkg(String packageName) {
        String firstPkgName;
        if (TextUtils.isEmpty(packageName)) {
            return;
        }
        synchronized (this) {
            if (this.mPackageFilter.contains(packageName)) {
                return;
            }
            if (this.mPackageFilter.remainingCapacity() == 0 && (firstPkgName = this.mPackageFilter.peek()) != null) {
                delFilterPkg(firstPkgName);
            }
            if (this.mPackageFilter.offer(packageName)) {
                VivoAction bveVector = new VivoAction();
                bveVector.setStartTime(System.currentTimeMillis());
                this.mVectorMap.put(packageName, bveVector);
            }
            LogUtils.d(TAG, "PackageFilter added finish:" + this.mPackageFilter);
        }
    }

    public void delFilterPkg(String packageName) {
        if (TextUtils.isEmpty(packageName)) {
            return;
        }
        synchronized (this) {
            if (this.mPackageFilter.contains(packageName)) {
                this.mPackageFilter.remove(packageName);
            }
            if (this.mVectorMap.containsKey(packageName)) {
                this.mVectorMap.remove(packageName);
            }
            LogUtils.d(TAG, "PackageFilter delated finish:" + this.mPackageFilter);
        }
    }

    public void setOnBVEListener(VivoBehaviorEngListener listener) {
        this.mVBEListener = listener;
    }

    public String getFilterPkg() {
        return this.mPackageFilter.toString();
    }

    private static int calculate(int n) {
        if (n == 0) {
            return 1;
        }
        return calculate(n - 1) * 2;
    }

    private void initEngine() {
        if (this.mBehaviorProcessor == null) {
            synchronized (VivoBehaviorEngManager.class) {
                if (this.mBehaviorProcessor == null) {
                    int behaviorProcessorType = (Process.myUid() == 1000 && "system_server".equals(Process.myProcessName())) ? 1 : 0;
                    this.mBehaviorProcessor = AbstractBehaviorProcessor.newInstance(Integer.valueOf(behaviorProcessorType));
                }
            }
        }
    }

    @Override // com.vivo.framework.aivirus.IBehaviorProcessor
    public void sendBehavior(int uid, int action) {
        initEngine();
        this.mBehaviorProcessor.sendBehavior(uid, action);
    }

    @Override // com.vivo.framework.aivirus.IBehaviorProcessor
    public void sendBehaviorRealtime(int uid, int action, Bundle bundle) {
        initEngine();
        this.mBehaviorProcessor.sendBehaviorRealtime(uid, action, bundle);
    }

    @Override // com.vivo.framework.aivirus.IBehaviorProcessor
    public void sendBehaviorRealtime(String packageName, int action, Bundle bundle) {
        initEngine();
        this.mBehaviorProcessor.sendBehaviorRealtime(packageName, action, bundle);
    }

    public BehaviorRegistrar getBehaviorRegistrar() {
        return this.mBehaviorRegistrar;
    }

    public boolean isServer() {
        if (this.mIsServer == null) {
            if (ActivityThread.currentIsSystemApp()) {
                this.mIsServer = Boolean.valueOf(List.of("android.process.acore", "com.amap.android.location", "com.vivo.connbase", "com.android.mms:smartsms", "com.android.phone", "com.vivo.daemonService", "com.android.providers.media.module").contains(Process.myProcessName()));
            } else {
                this.mIsServer = false;
            }
        }
        return this.mIsServer.booleanValue();
    }

    public void setServer(boolean server) {
        this.mIsServer = Boolean.valueOf(server);
    }

    public static class BehaviorRegistrar {
        private static final String TAG = "BehaviorRegistrar";

        public void initCollector(Bundle bundle) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.initCollector(bundle);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "initCollector error:" + e);
            }
        }

        public void destroyCollector() {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.destroyCollector();
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "destroyCollector error:" + e);
            }
        }

        public void addMonitoredUid(int uid) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.addMonitoredUid(uid);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "destroyCollector error:" + e);
            }
        }

        public void removeMonitoredUid(int uid) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.removeMonitoredUid(uid);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "destroyCollector error:" + e);
            }
        }

        public BehaviorPolicy getBehaviorPolicy(boolean isApp) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    return service.getBehaviorPolicy(isApp);
                }
                return null;
            } catch (Exception e) {
                LogUtils.d(TAG, "getBehaviorPolicy error:" + e);
                return null;
            }
        }

        public void sendBehavior(int uid, int action) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.sendBehavior(uid, action);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "sendBehavior error:" + e);
            }
        }

        public void sendBehaviorRealtime(int uid, int action, Bundle bundle) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.sendBehaviorRealtime(uid, action, bundle);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "sendBehaviorRealtime error:" + e);
            }
        }

        public void sendBehaviorRealtime(String pkg, int action, Bundle bundle) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.sendBehaviorRealtimeForPkg(pkg, action, bundle);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "sendBehaviorRealtime error:" + e);
            }
        }

        public void registerAppBehaviorCallback(IAppBehaviorCallback appBehaviorCallback) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.registerAppBehaviorCallback(appBehaviorCallback);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "registerAppBehaviorCallback error:" + e);
            }
        }

        public void unregisterAppBehaviorCallback(IAppBehaviorCallback appBehaviorCallback) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.unregisterAppBehaviorCallback(appBehaviorCallback);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "unregisterAppBehaviorCallback error:" + e);
            }
        }

        public void registerBehaviorPolicyChangedCallBack(IBehaviorPolicyCallback behaviorPolicyCallback) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.registerBehaviorPolicyChangedCallBack(behaviorPolicyCallback);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "registerBehaviorPolicyChangedCallBack error:" + e);
            }
        }

        public void unregisterBehaviorPolicyChangedCallBack(IBehaviorPolicyCallback behaviorPolicyCallback) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.unregisterBehaviorPolicyChangedCallBack(behaviorPolicyCallback);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "unregisterBehaviorPolicyChangedCallBack error:" + e);
            }
        }

        public Bundle getBehaviorExtra() {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    return service.getBehaviorExtra();
                }
                return null;
            } catch (Exception e) {
                LogUtils.d(TAG, "getBehaviorExtra error:" + e);
                return null;
            }
        }

        public void registerBehaviorExtraChangedCallBack(IBehaviorExtraCallback behaviorExtraCallback) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.registerBehaviorExtraChangedCallBack(behaviorExtraCallback);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "registerBehaviorExtraChangedCallBack error:" + e);
            }
        }

        public void unregisterBehaviorExtraChangedCallBack(IBehaviorExtraCallback behaviorExtraCallback) {
            try {
                IVivoBehaviorEngService service = VivoBehaviorEngManager.getService();
                if (service != null) {
                    service.unregisterBehaviorExtraChangedCallBack(behaviorExtraCallback);
                }
            } catch (Exception e) {
                LogUtils.d(TAG, "unregisterBehaviorExtraChangedCallBack error:" + e);
            }
        }
    }
}
