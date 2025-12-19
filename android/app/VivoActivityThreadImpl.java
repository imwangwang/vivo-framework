package android.app;

import android.app.IVivoActivityThread;
import android.app.anr.ANRManager;
import android.app.anr.ANRMonitor;
import android.app.backup.VivoBackupFrameworkCommonUtil;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageManager;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.hardware.display.DisplayManagerGlobal;
import android.net.LocalServerSocket;
import android.net.LocalSocket;
import android.net.LocalSocketAddress;
import android.os.Binder;
import android.os.Bundle;
import android.os.Looper;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import android.os.RemoteException;
import android.os.StrictMode;
import android.os.SystemClock;
import android.os.Trace;
import android.os.UserHandle;
import android.util.VivoFreeformUtil;
import android.view.SurfaceControl;
import android.view.blur.IVivoBlurRender;
import com.vivo.common.utils.VLog;
import com.vivo.framework.vperf.VPerfControl;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.game.sr.GICaptureManager;
import com.vivo.perf.bigdata.JavaHeapGcWatcher;
import com.vivo.superprocess.SpManagerApp;
import com.vivo.vspa.AppDataCollect;
import com.vivo.vspa.AppThreadCmd;
import com.vivo.vspa.QoSClient;
import com.vivo.vspa.VspaManager;
import com.vivo.vspa.loadaware.config.PolicyConfig;
import com.vivo.vspa.promotion.PromotionManager;
import java.io.Closeable;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileDescriptor;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import libcore.io.IoUtils;
import vivo.accessibilityenhance.IViewAnalyzerCompat;
import vivo.accessibilityenhance.ViewAnalyzerFactoryCompat;
import vivo.app.VivoFrameworkFactory;
import vivo.app.backup.AbsVivoBackupManager;
import vivo.app.vivoscreenshot.IVivoScreenshotClient;
import vivo.app.vivoscreenshot.IVivoScreenshotManager;
import vivo.app.vivoscreenshot.VivoLongScreenShotUtils;
import vivo.app.vperf.AbsVivoPerfManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoActivityThreadImpl implements IVivoActivityThread {
    private static final int PRELOAD_BIND_APPLICATION = 2;
    private static final int PRELOAD_CONTINUE = 3;
    private static final int PRELOAD_FINISH = 4;
    private static final int PRELOAD_INIT = 1;
    static final String TAG = "VivoActivityThreadImpl";
    private static final String TAG_VIVOFIREWALL = "VivoFirewall";
    private ActivityThread mActivityThread;
    private LocalServerSocket mPreloadSocket;
    private long st_bindApp;
    private AbsVivoPerfManager ux_perf = null;
    private int mPreloadStatus = 0;
    private String mSocketName = null;
    private LinkedList<IVivoActivityThread.BlockEvent> mRecentBlockRecords = new LinkedList<>();
    public int mBringupContinuousSwitch = 0;
    final ArrayList<TracingApplication> mAllTracingApplications = new ArrayList<>();
    private final VivoScreenshotManager mVivoScreenshotManager = new VivoScreenshotManager();
    private final CopyOnWriteArrayList<IVivoBlurRender.WallpaperSurfaceChangeListener> mWallpaperChangeListeners = new CopyOnWriteArrayList<>();

    public VivoActivityThreadImpl(ActivityThread activityThread) {
        if (activityThread == null) {
            VSlog.w(TAG, "container is " + activityThread);
        }
        this.mActivityThread = activityThread;
    }

    public boolean isRunningFromVivoBackupByPkg(String pkg) {
        int fd;
        AbsVivoBackupManager vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager();
        if (vivoBackupManager != null && (fd = vivoBackupManager.getFdByPkg(pkg)) != -1) {
            VSlog.d(TAG, "isRunningFromVivoBackupByPkg fd = " + fd + ", pkg = " + pkg);
            return vivoBackupManager.isRunningFromVivoBackup(fd);
        }
        return false;
    }

    public void initialize(ActivityThread activityThread, Context appContext, String processName, ApplicationInfo appInfo) {
        SpManagerApp.getInstance().initialize(appContext, processName, appInfo, activityThread.mCoreSettings);
        VspaManager.getInstance().initialize(appContext, processName, appInfo, activityThread.mCoreSettings);
        JavaHeapGcWatcher.addGcWatcher(new Runnable() { // from class: android.app.VivoActivityThreadImpl.1
            @Override // java.lang.Runnable
            public void run() {
                JavaHeapGcWatcher.getInstance().dealGC();
            }
        });
    }

    public void init(Context appContext) {
        GICaptureManager.getInstance().init(appContext);
    }

    public void updateProcessState(int processState) {
        GICaptureManager.getInstance().updateProcessState(processState);
    }

    public void onVSREnabled(int enabled, int type) {
        GICaptureManager.getInstance().onVSREnabled(enabled, type);
    }

    public void onMEMCEnabled(int enabled, int type) {
    }

    public void onMEMCInfo(String key, String value) {
    }

    public void onPromotionFpsUpdate(int refreshRate) {
        DisplayManagerGlobal.getInstance().updatePromotionFps(refreshRate);
    }

    public int getBringupContinuousSwitch() {
        return this.mBringupContinuousSwitch;
    }

    public void setBringupContinuousSwitch(int value) {
        this.mBringupContinuousSwitch = value;
    }

    public LinkedList<IVivoActivityThread.BlockEvent> getRecentBlockRecords() {
        return this.mRecentBlockRecords;
    }

    public boolean needEnhanceSuperProcessFeature() {
        return SpManagerApp.getInstance().needEnhanceSuperProcessFeature();
    }

    public Application getCallerApplication(Application initialApplication, ArrayList<Application> allApplications) {
        StackTraceElement[] stackTraceElements = null;
        synchronized (allApplications) {
            Iterator<Application> it = allApplications.iterator();
            while (it.hasNext()) {
                Application app = it.next();
                if (!initialApplication.getPackageName().equals(app.getPackageName())) {
                    if (stackTraceElements == null) {
                        try {
                            stackTraceElements = Thread.currentThread().getStackTrace();
                        } catch (Exception e) {
                            VSlog.e("SpManager", "getStackTrace Failed!", e);
                        }
                        if (stackTraceElements == null) {
                            break;
                        }
                    }
                    int count = 0;
                    ClassLoader appLoader = app.getClassLoader();
                    for (StackTraceElement stackTraceElement : stackTraceElements) {
                        try {
                            if (appLoader.loadClass(stackTraceElement.getClassName()) == null) {
                                break;
                            }
                            count++;
                        } catch (ClassNotFoundException e2) {
                        }
                    }
                    if (count > 0 && count == stackTraceElements.length) {
                        return app;
                    }
                }
            }
            return null;
        }
    }

    public void registerToSuperProcessIfNeeded(Application app) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (needEnhanceSuperProcessFeature() && app != null) {
            try {
                ClassLoader cl = app.getClassLoader();
                Class superSdkClass = cl.loadClass("com.sp.sdk.SuperSdk");
                Method getInstanceMethod = superSdkClass.getDeclaredMethod("getInstance", null);
                getInstanceMethod.setAccessible(true);
                Object instance = getInstanceMethod.invoke(null, null);
                Method registerMethod = superSdkClass.getDeclaredMethod("register", Application.class);
                registerMethod.setAccessible(true);
                registerMethod.invoke(instance, app);
            } catch (Exception e) {
            }
        }
    }

    private class TracingApplication {
        Application application;
        boolean called;

        private TracingApplication(Application app, boolean called) {
            this.application = app;
            this.called = called;
        }
    }

    public Application makeApplicationForProviderIfNeed(Context context, ApplicationInfo ai, ArrayList<Application> allApplications) throws PackageManager.NameNotFoundException {
        if (needEnhanceSuperProcessFeature()) {
            VSlog.d("SpManager", "get application for " + ai.packageName);
            synchronized (allApplications) {
                Iterator<Application> it = allApplications.iterator();
                while (it.hasNext()) {
                    Application app = it.next();
                    if (app.getPackageName().equals(ai.packageName)) {
                        VSlog.i("SpManager", "find application for " + ai.packageName + " on allApplications");
                        return app;
                    }
                }
                Iterator<TracingApplication> it2 = this.mAllTracingApplications.iterator();
                while (it2.hasNext()) {
                    TracingApplication app2 = it2.next();
                    if (app2.application.getPackageName().equals(ai.packageName)) {
                        VSlog.i("SpManager", "find application for " + ai.packageName + " on all Tracing Applications");
                        return app2.application;
                    }
                }
                try {
                    context.createPackageContext(ai.packageName, 1);
                    LoadedApk packageInfo = this.mActivityThread.peekPackageInfo(ai.packageName, true);
                    if (packageInfo != null) {
                        VSlog.d("SpManager", "make application for " + ai.packageName);
                        boolean z = false;
                        Application a = packageInfo.makeApplication(false, (Instrumentation) null);
                        if (a != null) {
                            this.mAllTracingApplications.add(new TracingApplication(a, z));
                            return a;
                        }
                    } else {
                        VSlog.w("SpManager", "make application for provider failed!");
                    }
                } catch (PackageManager.NameNotFoundException e) {
                    VSlog.w("SpManager", "create package context for " + ai.packageName + " not found.");
                    return null;
                }
            }
        }
        return null;
    }

    public void callApplicationOnCreate(Instrumentation instrumentation) throws Exception {
        if (instrumentation == null) {
            return;
        }
        Iterator<TracingApplication> it = this.mAllTracingApplications.iterator();
        while (it.hasNext()) {
            TracingApplication tapp = it.next();
            if (!tapp.called) {
                instrumentation.callApplicationOnCreate(tapp.application);
                tapp.called = true;
            }
        }
    }

    public class VivoScreenshotManager extends IVivoScreenshotManager.Stub {
        private VivoLongScreenShotUtils mVivoLongScreenShotUtils;

        public VivoScreenshotManager() {
        }

        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            int callingUid = Binder.getCallingUid();
            long origId = Binder.clearCallingIdentity();
            VLog.w("VivoScreenshotManager", "callingUid = " + callingUid);
            try {
                if (isSystemApp(callingUid)) {
                    return super.onTransact(code, data, reply, flags);
                }
                VLog.w("VivoScreenshotManager", "calling is from thirdParty, uid = " + callingUid);
                return false;
            } catch (Exception e) {
                VLog.w("VivoScreenshotManager", "calling method failed", e);
                return false;
            } finally {
                Binder.restoreCallingIdentity(origId);
            }
        }

        private boolean isSystemApp(int callingUid) {
            String[] packages;
            IPackageManager pm = ActivityThread.getPackageManager();
            try {
                packages = pm.getPackagesForUid(callingUid);
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (packages != null && packages.length != 0) {
                for (String pkgName : packages) {
                    PackageInfo packageInfo = pm.getPackageInfo(pkgName, 16384L, UserHandle.getUserId(callingUid));
                    if (packageInfo != null && (packageInfo.applicationInfo.flags & 1) != 0) {
                        return true;
                    }
                }
                return false;
            }
            return false;
        }

        public synchronized boolean bindConnection(IVivoScreenshotClient binder, int displayId) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            return this.mVivoLongScreenShotUtils.bindConnection(binder, displayId);
        }

        public synchronized String getWindowName() {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            return this.mVivoLongScreenShotUtils.getWindowName();
        }

        public synchronized void setXOffsetEnable(boolean enable) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.setXOffsetEnable(enable);
        }

        public synchronized void setIsEndEnable(boolean enable) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.setIsEndEnable(enable);
        }

        public synchronized void setStopDrawEnable(boolean enable) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.setStopDrawEnable(enable);
        }

        public synchronized void setForceMoveDis(int dis, float percent) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.setForceMoveDis(dis, percent);
        }

        public synchronized void setKeepTouchStartY(boolean keepTouchStartY) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.setKeepTouchStartY(keepTouchStartY);
        }

        public synchronized void setForceStartPos(int x, int y) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.setForceStartPos(x, y);
        }

        public synchronized void setWaitTimeForCallBack(long time) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.setWaitTimeForCallBack(time);
        }

        public synchronized void setListenToBottomSettings() {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.setListenToBottomSettings();
        }

        public synchronized boolean longScreenShot(int command, boolean bool) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            return this.mVivoLongScreenShotUtils.longScreenShot(command, bool);
        }

        public synchronized void deliverWindows(Rect[] windows) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.deliverWindows(windows);
        }

        public synchronized void stopDispatchTouchEvent(boolean stop) {
            if (this.mVivoLongScreenShotUtils == null) {
                this.mVivoLongScreenShotUtils = new VivoLongScreenShotUtils();
            }
            this.mVivoLongScreenShotUtils.stopDispatchTouchEvent(stop);
        }
    }

    public IVivoScreenshotManager getVivoScreenshotManager() {
        return this.mVivoScreenshotManager;
    }

    public boolean dumpPromotion(FileDescriptor fd, String[] args) {
        return PromotionManager.getInstance().dump(fd, args);
    }

    public boolean isKeepFrozenProvider(ContentProviderHolder holder, int userId, IApplicationThread caller) {
        String callPkg = ActivityThread.currentPackageName();
        String holderPkg = (holder == null || holder.info == null) ? null : holder.info.packageName;
        if (holderPkg == null || holderPkg.equals(callPkg)) {
            return false;
        }
        try {
            if (ActivityManagerNative.getDefault().isKeepFrozen(caller, holderPkg, userId, 4, "acquireExistingProvider")) {
                VLog.d(TAG, "acquireExistingProvider is intercepted by frozen");
                return true;
            }
        } catch (Exception e) {
        }
        return false;
    }

    public void handleActivityLaunchFail(ComponentName component, String crashReason) {
        String className = component.getClassName();
        String packageName = component.getPackageName();
        if (packageName != null && packageName.equals(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN) && className != null && className.contains("com.tencent.mm.plugin.scanner.ui.BaseScanUI")) {
            VSlog.e(TAG, "handleActivityLaunchFail () : " + crashReason);
            try {
                ActivityManagerNative.getDefault().notifyWechatScanCrash(crashReason);
            } catch (Exception e) {
            }
        }
    }

    public void initANRManager(ApplicationInfo info, Context context, Looper looper, int enableLevel) {
        if (ANRManager.resolveMonitorLevelWithApply(info.packageName, enableLevel) != 0) {
            looper.prepareForANRMonitor();
            ANRMonitor.init(context, looper);
        }
    }

    public boolean ignoreUpdateConfigForVivoFreeformIfNeed(Activity activity, Configuration newConfig) {
        boolean diffOrientation;
        if (activity == null || activity.mCurrentConfig == null || newConfig == null || newConfig.windowConfiguration == null || activity.mCurrentConfig.diff(newConfig) == 0 || activity.mCurrentConfig.windowConfiguration == null) {
            return false;
        }
        Rect configBounds = newConfig.windowConfiguration.getBounds();
        Rect currentConfigBounds = activity.mCurrentConfig.windowConfiguration.getBounds();
        int configWindowingMode = newConfig.windowConfiguration.getWindowingMode();
        int currentConfigWindowingMode = activity.mCurrentConfig.windowConfiguration.getWindowingMode();
        int oldOrientation = activity.mCurrentConfig.windowConfiguration.getRotation();
        int newOrientation = newConfig.windowConfiguration.getRotation();
        if (oldOrientation == newOrientation) {
            diffOrientation = false;
        } else {
            diffOrientation = true;
        }
        if (diffOrientation || configWindowingMode != 106 || currentConfigWindowingMode != 106 || configBounds == null || currentConfigBounds == null || configBounds.width() != currentConfigBounds.width() || configBounds.height() != currentConfigBounds.height()) {
            return false;
        }
        VSlog.d(TAG, "ignoreUpdateConfigForVivoFreeformIfNeed pkg=" + activity.getPackageName());
        return true;
    }

    public boolean forceReportConfigForVivoFreeform(Activity activity, Configuration newConfig) {
        if (activity == null || activity.mCurrentConfig == null || newConfig == null || !newConfig.windowConfiguration.inVivoFreeformWindowingMode()) {
            return false;
        }
        String name = activity.getComponentName() != null ? activity.getComponentName().getClassName() : "";
        if (!"com.google.android.apps.youtube.app.watchwhile.InternalMainActivity".equals(name)) {
            return false;
        }
        VSlog.d(TAG, "forceReportConfigForVivoFreeform  " + name);
        activity.dispatchMultiWindowModeChanged(true, newConfig);
        return true;
    }

    public boolean isVivoFreeformNeedSupportMultiWindow(Activity activity, int windowingMode) {
        if (WindowConfiguration.isVivoFreeformWindowingMode(windowingMode)) {
            if (!VivoFreeformUtil.LIST_VIVOFREEFORM_NEED_SUPPORT_MULTIWINDOW_MODE.contains(activity.getPackageName())) {
                if (activity.getComponentName() != null && VivoFreeformUtil.LIST_VIVOFREEFORM_NEED_SUPPORT_MULTIWINDOW_MODE.contains(activity.getComponentName().flattenToShortString())) {
                    return true;
                }
                return false;
            }
            return true;
        }
        return false;
    }

    public void dumpANRMonitor(ParcelFileDescriptor pfd, String packageName) {
        try {
            try {
                ANRMonitor monitor = ANRMonitor.getInstance();
                if (monitor != null) {
                    monitor.dumpSelf(pfd);
                } else {
                    VLog.w(TAG, "Got a null monitor, current level is " + ANRManager.getMonitorLevel(packageName));
                }
            } catch (IOException e) {
                VLog.w(TAG, "dump ANRMonitor failed", e);
            }
        } finally {
            IoUtils.closeQuietly(pfd);
        }
    }

    public Object getActivityAnalyzer(Activity activity, Bundle bundle) throws IllegalAccessException, InstantiationException, IllegalArgumentException, InvocationTargetException {
        VSlog.i(TAG, "getActivityAnalyzer");
        if (activity == null) {
            VSlog.w(TAG, "getActivityAnalyzer,activity is null");
            return null;
        }
        if (bundle == null) {
            VSlog.w(TAG, "getActivityAnalyzer,bundle is null");
            return null;
        }
        long startTime = SystemClock.uptimeMillis();
        int activityId = bundle.getInt(ViewAnalyzerFactoryCompat.ACTIVITY_ID);
        IViewAnalyzerCompat viewAnalyzerCompat = ViewAnalyzerFactoryCompat.constructViewAnalyzer(activityId, activity);
        VSlog.i(TAG, "getActivityAnalyzer,time consume is:" + (SystemClock.uptimeMillis() - startTime));
        return viewAnalyzerCompat;
    }

    public void analyzeActivity(Activity activity, Bundle bundle, Object obj) {
        VSlog.i(TAG, "analyze activity");
        if (activity == null) {
            VSlog.w(TAG, "analyzeActivity,activity is null");
            return;
        }
        if (bundle == null) {
            VSlog.w(TAG, "analyzeActivity,Bundle is null");
            return;
        }
        if (obj == null) {
            VSlog.w(TAG, "analyzeActivity,obj is null");
            return;
        }
        try {
            int activityId = bundle.getInt(ViewAnalyzerFactoryCompat.ACTIVITY_ID);
            IViewAnalyzerCompat viewAnalyzerCompat = (IViewAnalyzerCompat) obj;
            viewAnalyzerCompat.refreshInfo(activity, activityId);
            viewAnalyzerCompat.analyzeActivity(bundle);
        } catch (Exception e) {
            VSlog.e(TAG, "analyzeActivity exception:", e);
        }
    }

    public void handleBindApplicationBoostMarBeginTime() {
        if (VPerfControl.isAPISupport()) {
            this.st_bindApp = SystemClock.uptimeMillis();
        }
    }

    public void handleBindApplicationBoostInit(ContextImpl appContext) {
        if (VPerfControl.isAPISupport() && !Process.isIsolated()) {
            int old_mask = StrictMode.allowThreadDiskWritesMask();
            try {
                this.ux_perf = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoPerfManager(appContext);
            } finally {
                StrictMode.setThreadPolicyMask(old_mask);
            }
        }
    }

    public void handleBindApplicationBoost(ContextImpl appContext) {
        String pkgDir;
        if (VPerfControl.isAPISupport()) {
            long end_bindApp = SystemClock.uptimeMillis();
            int bindApp_dur = (int) (end_bindApp - this.st_bindApp);
            String pkg_name = null;
            if (appContext != null) {
                pkg_name = appContext.getPackageName();
            }
            if (this.ux_perf != null && !Process.isIsolated() && pkg_name != null) {
                try {
                    String codePath = appContext.getPackageCodePath();
                    String pkgDir2 = codePath.substring(0, codePath.lastIndexOf(47));
                    pkgDir = pkgDir2;
                } catch (Exception e) {
                    VSlog.e(TAG, "HeavyGameThread () : Exception_1 = " + e);
                    pkgDir = null;
                }
                if (!VPerfControl.isLessAndoidT()) {
                    this.ux_perf.perfEvent(4256, pkg_name, 2, new int[]{bindApp_dur, 0});
                } else {
                    this.ux_perf.perfUXEngine_events(2, 0, pkg_name, bindApp_dur, pkgDir);
                }
            }
        }
    }

    public void setPreloadStatus(int status) {
        this.mPreloadStatus = status;
    }

    public void setPreloadAction(int type) throws IOException {
        switch (type) {
            case 1:
                initPreloadedSocket();
                break;
            case 2:
                preloadBindApplicationStop();
                break;
            case 3:
                preloadBindApplicationContinue();
                break;
            case 4:
                finishPreload();
                break;
        }
    }

    private void initPreloadedSocket() {
        if (this.mPreloadStatus == 1) {
            UUID uuid = UUID.randomUUID();
            this.mSocketName = uuid.toString();
            try {
                this.mPreloadSocket = new LocalServerSocket(this.mSocketName);
            } catch (IOException e) {
                VSlog.e(TAG, "initPreloadedSocket Error");
            }
            this.mPreloadStatus = 2;
            VSlog.i(TAG, "initPreloadedSocket mSocketName=" + this.mSocketName);
        }
    }

    private void preloadBindApplicationStop() throws IOException {
        if (this.mPreloadStatus == 2) {
            if (this.mPreloadSocket != null && this.mSocketName != null) {
                LocalSocket session = null;
                DataOutputStream out = null;
                DataInputStream in = null;
                try {
                    try {
                        VSlog.i(TAG, "preloadBindApplicationStop mSocketName=" + this.mSocketName);
                        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
                        StrictMode.setThreadPolicy(policy);
                        session = this.mPreloadSocket.accept();
                        VSlog.w(TAG, "accept socket mSocketName=" + this.mSocketName);
                        out = new DataOutputStream(session.getOutputStream());
                        in = new DataInputStream(session.getInputStream());
                        out.writeInt(1);
                        in.readInt();
                    } catch (IOException e) {
                        VSlog.e(TAG, "accept socket Error");
                    }
                } finally {
                    closeStream(in);
                    closeStream(out);
                    closeStream(session);
                    closeStream(this.mPreloadSocket);
                }
            }
            this.mPreloadStatus = 3;
            VSlog.i(TAG, "preloadBindApplicationStop mPreloadStatus=" + this.mPreloadStatus);
        }
    }

    private void preloadBindApplicationContinue() throws IOException {
        if (this.mPreloadStatus == 2) {
            if (this.mSocketName != null) {
                LocalSocket client = null;
                DataOutputStream out = null;
                DataInputStream in = null;
                try {
                    try {
                        client = new LocalSocket();
                        VSlog.i(TAG, "preloadBindApplicationContinue mSocketName=" + this.mSocketName);
                        client.connect(new LocalSocketAddress(this.mSocketName));
                        client.setSoTimeout(200);
                        out = new DataOutputStream(client.getOutputStream());
                        in = new DataInputStream(client.getInputStream());
                        out.writeInt(1);
                        in.readInt();
                    } catch (IOException e) {
                        VSlog.e(TAG, "connect socket Error");
                    }
                } finally {
                    closeStream(in);
                    closeStream(out);
                    closeStream(client);
                }
            }
            this.mPreloadStatus = 3;
            VSlog.i(TAG, "preloadBindApplicationContinue end mPreloadStatus=" + this.mPreloadStatus);
        }
    }

    private void finishPreload() {
        if (this.mPreloadStatus > 0) {
            VSlog.i(TAG, "finishPreload");
            this.mPreloadStatus = 0;
        }
    }

    private void closeStream(Closeable io) throws IOException {
        if (io != null) {
            try {
                io.close();
            } catch (IOException e) {
                VSlog.e(TAG, "closeStream Error");
            }
        }
    }

    public boolean onTransact(ActivityThread thread, int code, Parcel data, Parcel reply, int flags) {
        if (201908 == code) {
            AppThreadCmd.execute(thread, data, reply);
            return true;
        }
        if (20231211 == code) {
            VspaManager.getInstance().setConfigs(data.readBundle());
            return true;
        }
        if (202308 == code) {
            PromotionManager.getInstance().setConfigs(data.readBundle());
            return true;
        }
        if (20240605 == code) {
            PolicyConfig.setConfigs(data.readBundle());
            return true;
        }
        return false;
    }

    public void resumeActivity(Activity activity) {
        VspaManager.getInstance().resumeActivity(activity);
        JavaHeapGcWatcher.getInstance().updateProcessState(true);
    }

    public void pauseActivityBegin(Activity activity) {
        PromotionManager.getInstance().pauseActivityBegin(activity);
        JavaHeapGcWatcher.getInstance().updateProcessState(false);
    }

    public void setThreadRT(boolean set, int tid) {
        VspaManager.getInstance().setThreadRT(20, Process.myTid(), tid, set);
    }

    public void boostThread(int tid, boolean enable, int type, boolean isSetSvp, int svpFunc, boolean isSetRT, int rtFunc, int timeout) {
        QoSClient.getInstance().boostThread(tid, enable, type, isSetSvp, svpFunc, isSetRT, rtFunc, timeout);
    }

    public void handleBindApplication(ApplicationInfo applicationInfo, boolean begin) {
        AppDataCollect.getInstance().handleBindApplication(applicationInfo, begin);
    }

    public void onActivityStart() {
        AppDataCollect.getInstance().onActivityStart();
    }

    public void onWallpaperVisibilityChanged(final boolean visible, final SurfaceControl surfaceControl, final Rect wallpaperFrame) {
        this.mActivityThread.getHandler().post(new Runnable() { // from class: android.app.VivoActivityThreadImpl.2
            @Override // java.lang.Runnable
            public void run() {
                Trace.traceBegin(4096L, "VivoActivityThreadImpl.onWallpaperVisibilityChanged");
                Iterator it = VivoActivityThreadImpl.this.mWallpaperChangeListeners.iterator();
                while (it.hasNext()) {
                    IVivoBlurRender.WallpaperSurfaceChangeListener listener = (IVivoBlurRender.WallpaperSurfaceChangeListener) it.next();
                    listener.onWallpaperSurfaceChanged(visible, surfaceControl, wallpaperFrame);
                }
                Trace.traceEnd(4096L);
            }
        });
    }

    public void registerWallpaperChangeListener(IVivoBlurRender.WallpaperSurfaceChangeListener listener) {
        this.mWallpaperChangeListeners.addIfAbsent(listener);
    }

    public void unregisterWallpaperChangeListener(IVivoBlurRender.WallpaperSurfaceChangeListener listener) {
        this.mWallpaperChangeListeners.remove(listener);
    }
}
