package com.vivo.framework.vperf;

import android.app.ActivityThread;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.os.Trace;
import android.util.Log;
import com.vivo.common.utils.VLog;
import com.vivo.framework.vperf.IVivoPerfManager;
import com.vivo.framework.vperf.IVivoSymPhonyManager;
import java.io.File;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class VPerformance {
    private static final boolean DEBUG = false;
    public static final int FD_COUNT_HINT_CAP = 18;
    public static final int GAME = 2;
    private static final String PERF_SERVICE_BINDER_NAME = "vendor.vivoperfservice";
    public static final int REQUEST_FAILED = -1;
    public static final int REQUEST_SUCCEEDED = 0;
    private static final String SYMPHONY_SERVICE_BINDER_NAME = "vendor.vivosymphonyservice";
    private static final int SizeforHeavyGame = 524288000;
    private static final String TAG = "VPerformance";
    public static final int TYPE_START_PROC = 101;
    public static final int VENDOR_APP_LAUNCH_HINT = 4225;
    public static final int VENDOR_FEEDBACK_WORKLOAD_TYPE = 5633;
    private static IBinder clientBinder = null;
    private static IBinder clientSymphonyBinder = null;
    private static Context mContext = null;
    private static Context mGlobalContext = null;
    private static Intent mIntent = null;
    private static IVivoPerfManager sPerfService = null;
    private static IBinder sPerfServiceBinder = null;
    private static PerfServiceDeathRecipient sPerfServiceDeathRecipient = null;
    private static final boolean sPerfServiceDisabled = false;
    private static SymPhonyServiceDeathRecipient sSymPhonyServiceDeathRecipient;
    private static IVivoSymPhonyManager sSymphonyService;
    private static IBinder sSymphonyServiceBinder;
    private static boolean sLoaded = false;
    private static boolean sIsPlatformOrPrivApp = true;
    private static boolean sIsUntrustedDomain = false;
    private static Boolean sIsChecked = false;
    private static boolean hg_plug = false;
    private static boolean propflag = false;
    private static boolean RestrictUnTrustedAppAccess = false;
    private static final boolean IS_OVERSEAS = "yes".equals(SystemProperties.get("ro.vivo.product.overseas", "no"));
    private final Object mLock = new Object();
    private int UXE_EVENT_BINDAPP = 2;
    private final Object mCheckLock = new Object();
    public HeavyGameThread HGDThread = null;
    private int mHandle = 0;

    private native int native_perf_app_launch_io_boost(int i, String str, String str2);

    private native String native_perf_common(int i);

    private native String native_perf_common_params(int i, int[] iArr);

    private native String native_perf_dump(int i);

    private native void native_perf_event(int i, String str, int i2, int[] iArr);

    private native int native_perf_get_feedback(int i, String str);

    private native int native_perf_get_feedback_extn(int i, String str, int i2, int[] iArr);

    private native double native_perf_get_hal_ver();

    private native String native_perf_get_prop(String str, String str2);

    private native int native_perf_hint(int i, String str, int i2, int i3);

    private native int native_perf_hint_acq_rel(int i, int i2, String str, int i3, int i4, int i5, int[] iArr);

    private native int native_perf_hint_async(int i, String str, int i2, int i3);

    private native int native_perf_hint_renew(int i, int i2, String str, int i3, int i4, int i5, int[] iArr);

    private native int native_perf_io_prefetch_start(int i, String str, String str2);

    private native int native_perf_io_prefetch_stop();

    private native int native_perf_lock_acq(int i, int i2, int[] iArr);

    private native int native_perf_lock_acq_async(int i, int i2, int[] iArr);

    private native int native_perf_lock_acq_rel(int i, int i2, int i3, int i4, int[] iArr);

    private native int native_perf_lock_rel(int i);

    private native int native_perf_uxEngine_events(int i, int i2, String str, int i3);

    private native String native_perf_uxEngine_trigger(int i);

    private native int native_set_perf_path(int i, String str, String str2, String str3);

    public VPerformance() {
        mIntent = new Intent();
        mIntent.addFlags(32);
        mIntent.setAction("com.qualcomm.qti.workloadclassifier.APP_LAUNCH");
        mGlobalContext = ActivityThread.currentActivityThread().getSystemContext();
    }

    public VPerformance(Context context) {
        mContext = context;
        if (context == null) {
            return;
        }
        synchronized (VPerformance.class) {
            if (!sLoaded) {
                connectPerfServiceLocked();
                if (sPerfService == null) {
                    VLog.e(TAG, "VPerf service is unavailable.");
                } else {
                    sLoaded = true;
                }
            }
        }
        checkAppPlatformSigned(context);
    }

    public VPerformance(boolean isUntrusterdDomain) {
        sIsUntrustedDomain = isUntrusterdDomain;
    }

    private void connectPerfServiceLocked() throws RemoteException {
        if (sPerfService != null) {
            return;
        }
        VLog.i(TAG, "Connecting to vperf service.");
        sPerfServiceBinder = ServiceManager.getService(PERF_SERVICE_BINDER_NAME);
        if (sPerfServiceBinder == null) {
            VLog.e(TAG, "Perf service is now down, set sPerfService as null.");
            return;
        }
        try {
            sPerfServiceDeathRecipient = new PerfServiceDeathRecipient();
            sPerfServiceBinder.linkToDeath(sPerfServiceDeathRecipient, 0);
            if (sPerfServiceBinder != null) {
                sPerfService = IVivoPerfManager.Stub.asInterface(sPerfServiceBinder);
            }
            if (sPerfService != null) {
                try {
                    clientBinder = new Binder();
                    sPerfService.setClientBinder(clientBinder);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
            if (!IS_OVERSEAS) {
                VLog.i(TAG, "Connecting to symphonyservice service.");
                initSymphonyService();
            }
        } catch (RemoteException e2) {
            VLog.e(TAG, "Perf service is now down, leave sPerfService as null.");
        }
    }

    public int setPerfPath(int pid, String pkg_name, String path, String value) {
        int ret = -1;
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            ret = native_set_perf_path(pid, pkg_name, path, value);
        }
        if (ret <= 0) {
            return -1;
        }
        return ret;
    }

    public int perfLockAcquire(int duration, int... list) {
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            this.mHandle = native_perf_lock_acq(this.mHandle, duration, list);
        } else {
            synchronized (this.mLock) {
                try {
                    try {
                        if (sPerfService == null) {
                            return -1;
                        }
                        this.mHandle = sPerfService.perfLockAcquire(duration, list);
                    } catch (RemoteException e) {
                        VLog.e(TAG, "Error calling perfLockAcquire", e);
                        return -1;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        if (this.mHandle <= 0) {
            return -1;
        }
        return this.mHandle;
    }

    public int perfLockRelease() throws RemoteException {
        int retValue;
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            int retValue2 = native_perf_lock_rel(this.mHandle);
            this.mHandle = 0;
            return retValue2;
        }
        synchronized (this.mLock) {
            try {
                try {
                    if (sPerfService != null) {
                        retValue = sPerfService.perfLockReleaseHandler(this.mHandle);
                    } else {
                        retValue = -1;
                    }
                } catch (RemoteException e) {
                    VLog.e(TAG, "Error calling perfLockRelease", e);
                    return -1;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return retValue;
    }

    public int perfLockReleaseHandler(int _handle) throws RemoteException {
        int retValue;
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            return native_perf_lock_rel(_handle);
        }
        synchronized (this.mLock) {
            try {
                try {
                    if (sPerfService != null) {
                        retValue = sPerfService.perfLockReleaseHandler(_handle);
                    } else {
                        retValue = -1;
                    }
                } catch (RemoteException e) {
                    VLog.e(TAG, "Error calling perfLockRelease(handle)", e);
                    return -1;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return retValue;
    }

    private class SendGameLaunchBroadcast implements Runnable {
        public String pkgName;

        public SendGameLaunchBroadcast(String pkgName) {
            this.pkgName = pkgName;
        }

        @Override // java.lang.Runnable
        public void run() {
            int appType;
            if (VPerformance.mGlobalContext != null && VPerformance.mIntent != null && (appType = VPerformance.this.perfGetFeedback(5633, this.pkgName)) == 2) {
                VPerformance.mIntent.putExtra("PKG_NAME", this.pkgName);
                VPerformance.mIntent.putExtra("APP_TYP", appType);
                VPerformance.mGlobalContext.sendBroadcast(VPerformance.mIntent);
            }
        }
    }

    public int perfHint(int hint, String userDataStr, int userData1, int userData2) {
        if (mGlobalContext != null && mIntent != null && hint == 4225 && userData2 == 101) {
            new Thread(new SendGameLaunchBroadcast(userDataStr)).start();
        }
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            this.mHandle = native_perf_hint(hint, userDataStr, userData1, userData2);
        } else {
            synchronized (this.mLock) {
                try {
                    try {
                        if (sPerfService == null) {
                            return -1;
                        }
                        this.mHandle = sPerfService.perfHint(hint, userDataStr, userData1, userData2, Process.myTid());
                    } catch (RemoteException e) {
                        VLog.e(TAG, "Error calling perfHint", e);
                        return -1;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        if (this.mHandle <= 0) {
            return -1;
        }
        return this.mHandle;
    }

    public int perfAppLaunchIOBoost(int pid, String pkg_name, String code_path, int start_type, int... args) {
        if (IS_OVERSEAS) {
            return -1;
        }
        synchronized (this.mLock) {
            if (sSymphonyService == null) {
                initSymphonyService();
            }
            if (sSymphonyService != null) {
                VLog.e(TAG, "perfAppLaunchIOBoost");
                try {
                    sSymphonyService.perfAppLaunchIOBoost(pid, pkg_name, code_path, start_type, args);
                } catch (Exception e) {
                    VLog.e(TAG, "Error calling perfLockIoLoad", e);
                }
            }
        }
        return 1;
    }

    public int perfAppLaunchIOCaculate(int pid, String pkg_name, boolean is_start, boolean coolboot) {
        if (IS_OVERSEAS) {
            return -1;
        }
        synchronized (this.mLock) {
            if (sSymphonyService == null) {
                initSymphonyService();
            }
            if (sSymphonyService != null) {
                VLog.e(TAG, "perfAppLaunchIOCaculate");
                try {
                    sSymphonyService.perfAppLaunchIOCaculate(pid, pkg_name, is_start, coolboot);
                } catch (Exception e) {
                    VLog.e(TAG, "Error calling perfLockIoLoad", e);
                }
            }
        }
        return 1;
    }

    private void initSymphonyService() throws RemoteException {
        if (IS_OVERSEAS) {
            return;
        }
        VLog.i(TAG, "Connecting to symphonyservice service.");
        sSymphonyServiceBinder = ServiceManager.getService(SYMPHONY_SERVICE_BINDER_NAME);
        if (sSymphonyServiceBinder == null) {
            VLog.e(TAG, "symphony service is now down, set symphonyservice as null.");
            return;
        }
        try {
            sSymPhonyServiceDeathRecipient = new SymPhonyServiceDeathRecipient();
            sSymphonyServiceBinder.linkToDeath(sSymPhonyServiceDeathRecipient, 0);
        } catch (RemoteException e) {
            VLog.e(TAG, "SymPhony service is now down, leave sSymPhonyService as null.");
        }
        if (sSymphonyServiceBinder != null) {
            sSymphonyService = IVivoSymPhonyManager.Stub.asInterface(sSymphonyServiceBinder);
        }
    }

    public void perfLockAcquireAsync(int duration, int... list) {
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            native_perf_lock_acq_async(this.mHandle, duration, list);
            return;
        }
        synchronized (this.mLock) {
            try {
                try {
                    if (sPerfService != null) {
                        this.mHandle = sPerfService.perfLockAcquire(duration, list);
                    }
                } catch (RemoteException e) {
                    VLog.e(TAG, "Error calling perfLockAcquire", e);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void perfHintAsync(int hint, String userDataStr, int userData1, int userData2) {
        if (mGlobalContext != null && mIntent != null && hint == 4225 && userData2 == 101) {
            new Thread(new SendGameLaunchBroadcast(userDataStr)).start();
        }
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            native_perf_hint_async(hint, userDataStr, userData1, userData2);
            return;
        }
        synchronized (this.mLock) {
            try {
                try {
                    if (sPerfService != null) {
                        sPerfService.perfHint(hint, userDataStr, userData1, userData2, Process.myTid());
                    }
                } catch (RemoteException e) {
                    VLog.e(TAG, "Error calling perfHint", e);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public String perfCommon(int feature, int[] list) {
        if (list != null) {
            VLog.e(TAG, "perfCommon length=" + list.length);
        }
        String ret = native_perf_common_params(feature, list);
        return ret;
    }

    public String perfDump(int feature) {
        String ret = native_perf_dump(feature);
        return ret;
    }

    public int perfGetFeedback(int req, String userDataStr) throws RemoteException {
        int mInfo;
        if (!VPerfControl.isAPISupport()) {
            return -1;
        }
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            mInfo = native_perf_get_feedback(req, userDataStr);
        } else {
            synchronized (this.mLock) {
                try {
                    try {
                        if (sPerfService == null) {
                            return -1;
                        }
                        mInfo = sPerfService.perfHint(req, userDataStr, 0, 0, Process.myTid());
                    } catch (RemoteException e) {
                        Log.e(TAG, "Error calling perfHint", e);
                        return -1;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        if (mInfo <= 0) {
            return -1;
        }
        return mInfo;
    }

    public int perfIOPrefetchStart(int PId, String Pkg_name, String Code_path) {
        if (!VPerfControl.isAPISupport()) {
            return -1;
        }
        return native_perf_io_prefetch_start(PId, Pkg_name, Code_path);
    }

    public int perfIOPrefetchStop() {
        if (!VPerfControl.isAPISupport()) {
            return -1;
        }
        return native_perf_io_prefetch_stop();
    }

    public int perfUXEngine_events(int opcode, int pid, String pkg_name, int lat, String CodePath) {
        if (!VPerfControl.isAPISupport()) {
            return -1;
        }
        if (!propflag) {
            hg_plug = Boolean.parseBoolean(perfGetProp("ro.vendor.perf.wlc.heavygame", "false"));
            propflag = true;
        }
        if (opcode == this.UXE_EVENT_BINDAPP) {
            synchronized (this.mLock) {
                try {
                    try {
                        if (sPerfService == null) {
                            return -1;
                        }
                        this.mHandle = sPerfService.perfUXEngine_events(opcode, pid, pkg_name, lat);
                        if (!hg_plug && CodePath != null && perfGetFeedback(5633, pkg_name) == 2) {
                            perfHeavyGameClassify(pid, pkg_name, CodePath);
                        }
                        return -1;
                    } catch (RemoteException e) {
                        VLog.e(TAG, "Error calling perfHint", e);
                        return -1;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        this.mHandle = native_perf_uxEngine_events(opcode, pid, pkg_name, lat);
        if (this.mHandle <= 0) {
            return -1;
        }
        return this.mHandle;
    }

    public int perfLockAcqAndRelease(int handle, int duration, int numArgs, int reserveNumArgs, int... list) {
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            this.mHandle = native_perf_lock_acq_rel(handle, duration, numArgs, reserveNumArgs, list);
        } else {
            synchronized (this.mLock) {
                try {
                    try {
                        if (sPerfService == null) {
                            return -1;
                        }
                        this.mHandle = sPerfService.perfLockAcqAndRelease(handle, duration, numArgs, reserveNumArgs, list);
                    } catch (RemoteException e) {
                        Log.e(TAG, "Error calling perfLockAcqAndRelease", e);
                        return -1;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        if (this.mHandle <= 0) {
            return -1;
        }
        return this.mHandle;
    }

    public int perfLockAcqAndRelease(int duration, int... list) {
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            this.mHandle = native_perf_lock_acq_rel(this.mHandle, duration, list.length, 0, list);
        } else {
            synchronized (this.mLock) {
                try {
                    try {
                        if (sPerfService == null) {
                            return -1;
                        }
                        this.mHandle = sPerfService.perfLockAcqAndRelease(this.mHandle, duration, list.length, 0, list);
                    } catch (RemoteException e) {
                        Log.e(TAG, "Error calling perfLockAcqAndRelease", e);
                        return -1;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        if (this.mHandle <= 0) {
            return -1;
        }
        return this.mHandle;
    }

    public int perfAppLaunchIOBoost(int pid, String pkgName, String codePath) {
        return native_perf_app_launch_io_boost(pid, pkgName, codePath);
    }

    public String perfUXEngine_trigger(int opcode) {
        if (!VPerfControl.isAPISupport()) {
            return "";
        }
        return native_perf_uxEngine_trigger(opcode);
    }

    public void perfEvent(int eventId, String pkg_name, int numArgs, int... list) {
        if (!VPerfControl.isAPISupport()) {
            return;
        }
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            native_perf_event(eventId, pkg_name, numArgs, list);
            return;
        }
        synchronized (this.mLock) {
            try {
                try {
                    if (sPerfService != null) {
                        sPerfService.perfEvent(eventId, pkg_name, Process.myTid(), numArgs, list);
                    }
                } catch (RemoteException e) {
                    Log.e(TAG, "Error calling perfEvent", e);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public int perfHintAcqRel(int handle, int hint, String pkg_name, int duration, int type, int numArgs, int... list) {
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            this.mHandle = native_perf_hint_acq_rel(handle, hint, pkg_name, duration, type, numArgs, list);
        } else {
            synchronized (this.mLock) {
                try {
                    try {
                        if (sPerfService == null) {
                            return -1;
                        }
                        this.mHandle = sPerfService.perfHintAcqRel(handle, hint, pkg_name, duration, type, Process.myTid(), numArgs, list);
                    } catch (RemoteException e) {
                        Log.e(TAG, "Error calling perfHintAcqRel", e);
                        return -1;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        if (this.mHandle <= 0) {
            return -1;
        }
        return this.mHandle;
    }

    public int perfHintRenew(int handle, int hint, String pkg_name, int duration, int type, int numArgs, int... list) {
        if (sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            this.mHandle = native_perf_hint_renew(handle, hint, pkg_name, duration, type, numArgs, list);
        } else {
            synchronized (this.mLock) {
                try {
                    try {
                        if (sPerfService == null) {
                            return -1;
                        }
                        this.mHandle = sPerfService.perfHintRenew(handle, hint, pkg_name, duration, type, Process.myTid(), numArgs, list);
                    } catch (RemoteException e) {
                        Log.e(TAG, "Error calling perfHintRenew", e);
                        return -1;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        if (this.mHandle <= 0) {
            return -1;
        }
        return this.mHandle;
    }

    private void checkAppPlatformSigned(Context context) {
        synchronized (this.mCheckLock) {
            if (context != null) {
                if (!sIsChecked.booleanValue()) {
                    try {
                        PackageInfo pkg = context.getPackageManager().getPackageInfo(context.getPackageName(), 64);
                        PackageInfo sys = context.getPackageManager().getPackageInfo(VivoThemeZipFile.PKG_ANDROID, 64);
                        boolean z = false;
                        if ((pkg != null && pkg.signatures != null && pkg.signatures.length > 0 && sys.signatures[0].equals(pkg.signatures[0])) || (pkg != null && pkg.applicationInfo.isPrivilegedApp())) {
                            z = true;
                        }
                        sIsPlatformOrPrivApp = z;
                    } catch (PackageManager.NameNotFoundException e) {
                        VLog.e(TAG, "packageName is not found.");
                        sIsPlatformOrPrivApp = true;
                    }
                    sIsChecked = true;
                }
            }
        }
    }

    private final class PerfServiceDeathRecipient implements IBinder.DeathRecipient {
        private PerfServiceDeathRecipient() {
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            synchronized (VPerformance.this.mLock) {
                VLog.e(VPerformance.TAG, "VPerf Service died.");
                if (VPerformance.sPerfServiceBinder != null) {
                    VPerformance.sPerfServiceBinder.unlinkToDeath(this, 0);
                }
                VPerformance.sPerfServiceBinder = null;
                VPerformance.sPerfService = null;
            }
        }
    }

    private final class SymPhonyServiceDeathRecipient implements IBinder.DeathRecipient {
        private SymPhonyServiceDeathRecipient() {
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            synchronized (VPerformance.this.mLock) {
                VLog.e(VPerformance.TAG, "SymPhony Service died.");
                if (VPerformance.sSymphonyServiceBinder != null) {
                    VPerformance.sSymphonyServiceBinder.unlinkToDeath(this, 0);
                }
                VPerformance.sSymphonyServiceBinder = null;
                VPerformance.sSymphonyService = null;
            }
        }
    }

    public String perfGetProp(String prop_name, String def_val) {
        if (VPerfControl.isAPISupport() && sIsPlatformOrPrivApp && !sIsUntrustedDomain) {
            return native_perf_get_prop(prop_name, def_val);
        }
        return def_val;
    }

    private int perfHeavyGameClassify(int PId, String PkgName, String CodePath) {
        this.HGDThread = new HeavyGameThread(PId, PkgName, CodePath);
        if (this.HGDThread != null) {
            new Thread(this.HGDThread).start();
            return 0;
        }
        return 0;
    }

    private class HeavyGameThread implements Runnable {
        public String CodePath;
        public int PId;
        public String PkgName;

        public HeavyGameThread(int PId, String PkgName, String CodePath) {
            this.CodePath = CodePath;
            this.PkgName = PkgName;
            this.PId = PId;
        }

        private long getFolderSize(File folder) {
            File[] files;
            long size = 0;
            try {
                files = folder.listFiles();
            } catch (Exception e) {
                VLog.e(VPerformance.TAG, "getFolderSize() : Exception_1 = " + e);
            }
            if (files == null) {
                VLog.e(VPerformance.TAG, "Fail to get file list " + folder.getName());
                return 0L;
            }
            int count = files.length;
            for (int i = 0; i < count; i++) {
                if (files[i].isFile()) {
                    size += files[i].length();
                    if (size >= 524288000) {
                        break;
                    }
                } else {
                    size += getFolderSize(files[i]);
                    if (size >= 524288000) {
                        break;
                    }
                }
            }
            return size;
        }

        @Override // java.lang.Runnable
        public void run() {
            Trace.traceBegin(64L, "HeavyGameThread");
            String[] DirList = {"/data/data/" + this.PkgName, "/sdcard/Android/data/" + this.PkgName, "/sdcard/Android/obb/" + this.PkgName, this.CodePath};
            long totalSize = 0;
            for (String str : DirList) {
                try {
                    File folder = new File(str);
                    Long Size = Long.valueOf(getFolderSize(folder));
                    totalSize += Size.longValue();
                    if (totalSize >= 524288000) {
                        break;
                    }
                } catch (Exception e) {
                    VLog.e(VPerformance.TAG, "HeavyGameThread () : Exception_1 = " + e);
                }
            }
            synchronized (VPerformance.this.mLock) {
                try {
                    try {
                        if (VPerformance.sPerfService != null) {
                            VPerformance.this.mHandle = VPerformance.sPerfService.perfHint(4165, this.PkgName, totalSize > 524288000 ? 1 : 0, 0, Process.myTid());
                            Trace.traceEnd(64L);
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                } catch (RemoteException e2) {
                    VLog.e(VPerformance.TAG, "Error calling perfHint", e2);
                }
            }
        }
    }
}
