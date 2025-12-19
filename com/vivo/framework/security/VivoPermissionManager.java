package com.vivo.framework.security;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.os.Binder;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.StatFs;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.util.ArraySet;
import android.util.Singleton;
import com.android.internal.util.ArrayUtils;
import com.vivo.common.utils.VLog;
import com.vivo.rms.common.RefreshRateRequester;
import com.vivo.services.security.client.IVivoPermissionCallback;
import com.vivo.services.security.client.VivoPermissionInfo;
import com.vivo.services.security.client.VivoPermissionType;
import com.vivo.services.security.client.permissionRecord.PermissionRecordInfo;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import vivo.app.security.AbsVivoPermissionManager;
import vivo.app.security.IVivoPermissionService;
import vivo.app.security.IVivoSensorPrivacyService;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class VivoPermissionManager extends AbsVivoPermissionManager {
    public static final String ACTION_KEY_PACKAGE = "package";
    public static final String ACTION_PACKAGE_PERMISSION_ADDED = "com.vivo.services.security.client.PACKAGE_PERMISSION_ADDED";
    public static final String ACTION_PACKAGE_PERMISSION_REMOVED = "com.vivo.services.security.client.PACKAGE_PERMISSION_REMOVED";
    public static final String ACTION_PACKAGE_PERMISSION_REPLACED = "com.vivo.services.security.client.PACKAGE_PERMISSION_REPLACED";
    public static final String CLASS_PERMISSION_MANAGER = "com.vivo.services.security.client.VivoPermissionManager";
    public static final String CLASS_PERMISSION_SERVICE = "com.vivo.services.security.server.VivoPermissionService";
    public static final int DATABASE_STATE_CREAT = 2;
    public static final int DATABASE_STATE_NORMAL = 1;
    public static final int DATABASE_STATE_UNKNOWN = 0;
    public static final int DATABASE_STATE_UPGRADE = 3;
    public static final String INTENT_KEY_ACTIVITY = "ResolvedActivityName";
    public static final String INTENT_KEY_FLAG = "ResolvedIntentFlag";
    public static final String INTENT_KEY_PACKAGE = "ResolvedPackageName";
    public static final String KEY_VIVO_LOG_CTRL = "persist.sys.log.ctrl";
    public static final String PROP_MONITOR_BUILD_IN_APPS = "persist.sys.monitor.apps";
    public static final String PROP_MONITOR_SYSTEM_APP = "persist.sys.monitor.system_app";
    public static final String PROP_MONITOR_SYSTEM_UID = "persist.sys.monitor.system_uid";
    private static final String TAG = "VPM";
    public static final String VIVO_PERMISSION_SERVICE = "vivo_permission_service";
    public static final String VIVO_SENSOR_PRIVACY_SERVICE = "vivo_sensor_privacy_service";
    private static VivoPermissionManager mInstance;
    private Context mContext;
    private PackageManager mPackageManager;
    private Handler mUiHandler;
    private static final boolean DEBUG_VPM = SystemProperties.get("persist.sys.debug.vpm", "no").equals("yes");
    private static final boolean DEBUG_STACK = SystemProperties.get("persist.sys.debug.vpm_s", "no").equals("yes");
    private static final boolean DEBUG_PERFORMANCE = SystemProperties.get("persist.sys.debug.vpm_pe", "no").equals("yes");
    private static final boolean DEBUG_PACKAGES = SystemProperties.get("persist.sys.debug.vpm_pa", "no").equals("yes");
    private static final boolean DEBUG_NEED_VPM = SystemProperties.get("persist.sys.debug.vpm_need", "yes").equals("yes");
    public static final String PROP_BUILD_TYPE = AbsVivoPermissionManager.PROP_BUILD_TYPE;
    public static final boolean ENG = AbsVivoPermissionManager.ENG;
    public static final String PROP_OS_VERSION = AbsVivoPermissionManager.PROP_OS_VERSION;
    private static final boolean PROP_OS_VERSION_DEBUG = "1".equals(SystemProperties.get("persist.sys.debug.vpmos", "0"));
    public static final boolean IS_LOG_CTRL_OPEN = AbsVivoPermissionManager.IS_LOG_CTRL_OPEN;
    public static int FILE_DELETE_REFUSE = -1;
    public static int FILE_DELETE_RECYCLE = 0;
    public static int FILE_DELETE_AGREE = 1;
    private static VivoPermissionManager mVPM = null;
    private static String mProjectName = null;
    private static String mNetEntry = null;
    private static String mCMCCTest = null;
    private static String mOverSeas = null;
    private static String mMonitorSystemApp = null;
    private static String mMonitorSystemUid = null;
    private static String mMonitorBuildInApps = null;
    private static String mNeedVPM = null;
    private static Float mOSVer = null;
    private static final Singleton<IVivoPermissionService> sDefaultVPS = new Singleton<IVivoPermissionService>() { // from class: com.vivo.framework.security.VivoPermissionManager.1
        /* JADX INFO: Access modifiers changed from: protected */
        public IVivoPermissionService create() {
            IBinder b = ServiceManager.getService(VivoPermissionManager.VIVO_PERMISSION_SERVICE);
            IVivoPermissionService vps = IVivoPermissionService.Stub.asInterface(b);
            return vps;
        }
    };
    private static final Singleton<IVivoSensorPrivacyService> sDefaultVSPS = new Singleton<IVivoSensorPrivacyService>() { // from class: com.vivo.framework.security.VivoPermissionManager.2
        /* JADX INFO: Access modifiers changed from: protected */
        public IVivoSensorPrivacyService create() {
            IBinder b = ServiceManager.getService(VivoPermissionManager.VIVO_SENSOR_PRIVACY_SERVICE);
            IVivoSensorPrivacyService vsps = IVivoSensorPrivacyService.Stub.asInterface(b);
            return vsps;
        }
    };
    private static final ArraySet<String> mBlankPermission = new ArraySet<>();

    static {
        mBlankPermission.add("android.permission.READ_CONTACTS");
        mBlankPermission.add("android.permission.READ_SMS");
        mBlankPermission.add("android.permission.READ_CALL_LOG");
        mBlankPermission.add("android.permission.READ_CALENDAR");
    }

    public void printfDebug(String msg) {
        if (DEBUG_VPM) {
            VLog.d(TAG, msg);
        }
    }

    public void printfInfo(String msg) {
        VLog.i(TAG, msg);
    }

    public void printfError(String msg) {
        if (needVPM()) {
            VLog.e(TAG, msg);
        }
    }

    public void debugPerformance(String msg) {
        if (DEBUG_PERFORMANCE) {
            printfDebug(msg);
        }
    }

    public void debugPackages(String[] packages) {
        if (DEBUG_PACKAGES && packages != null && packages.length > 0) {
            for (String str : packages) {
                printfDebug("package=" + str);
            }
        }
    }

    public void debugStack(String divider) {
        if (DEBUG_STACK) {
            printfDebug("===============Begin:" + divider + "===============");
            Map<Thread, StackTraceElement[]> ts = Thread.getAllStackTraces();
            StackTraceElement[] ste = ts.get(Thread.currentThread());
            for (StackTraceElement s : ste) {
                printfDebug(s.toString());
            }
            printfDebug("===============End:" + divider + "===============");
        }
    }

    public IVivoPermissionService getDefaultVPS() {
        if (!needVPM()) {
            return null;
        }
        return (IVivoPermissionService) sDefaultVPS.get();
    }

    /* renamed from: getVPM, reason: merged with bridge method [inline-methods] */
    public VivoPermissionManager m730getVPM() {
        if (mVPM == null) {
            mVPM = getInstance();
        }
        return mVPM;
    }

    /* JADX WARN: Removed duplicated region for block: B:13:0x0026 A[Catch: NumberFormatException -> 0x002d, TRY_LEAVE, TryCatch #0 {NumberFormatException -> 0x002d, blocks: (B:10:0x0018, B:12:0x001c, B:13:0x0026), top: B:26:0x0018 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public float getOSVersion() {
        /*
            r4 = this;
            java.lang.Float r0 = com.vivo.framework.security.VivoPermissionManager.mOSVer
            if (r0 == 0) goto Lb
            java.lang.Float r0 = com.vivo.framework.security.VivoPermissionManager.mOSVer
            float r0 = r0.floatValue()
            return r0
        Lb:
            java.lang.String r0 = com.vivo.framework.security.VivoPermissionManager.PROP_OS_VERSION
            r1 = 0
            if (r0 == 0) goto L31
            java.lang.String r2 = "_"
            java.lang.String[] r1 = r0.split(r2)
            if (r1 == 0) goto L26
            int r2 = r1.length     // Catch: java.lang.NumberFormatException -> L2d
            r3 = 2
            if (r2 < r3) goto L26
            r2 = 1
            r2 = r1[r2]     // Catch: java.lang.NumberFormatException -> L2d
            java.lang.Float r2 = java.lang.Float.valueOf(r2)     // Catch: java.lang.NumberFormatException -> L2d
            com.vivo.framework.security.VivoPermissionManager.mOSVer = r2     // Catch: java.lang.NumberFormatException -> L2d
            goto L2c
        L26:
            java.lang.Float r2 = java.lang.Float.valueOf(r0)     // Catch: java.lang.NumberFormatException -> L2d
            com.vivo.framework.security.VivoPermissionManager.mOSVer = r2     // Catch: java.lang.NumberFormatException -> L2d
        L2c:
            goto L31
        L2d:
            r2 = move-exception
            r2.printStackTrace()
        L31:
            java.lang.Float r2 = com.vivo.framework.security.VivoPermissionManager.mOSVer
            if (r2 != 0) goto L3d
            r2 = 1065353216(0x3f800000, float:1.0)
            java.lang.Float r2 = java.lang.Float.valueOf(r2)
            com.vivo.framework.security.VivoPermissionManager.mOSVer = r2
        L3d:
            boolean r2 = com.vivo.framework.security.VivoPermissionManager.PROP_OS_VERSION_DEBUG
            if (r2 == 0) goto L49
            r2 = 1077936128(0x40400000, float:3.0)
            java.lang.Float r2 = java.lang.Float.valueOf(r2)
            com.vivo.framework.security.VivoPermissionManager.mOSVer = r2
        L49:
            java.lang.StringBuilder r2 = new java.lang.StringBuilder
            r2.<init>()
            java.lang.String r3 = "getOSVersion mOSVer="
            java.lang.StringBuilder r2 = r2.append(r3)
            java.lang.Float r3 = com.vivo.framework.security.VivoPermissionManager.mOSVer
            java.lang.StringBuilder r2 = r2.append(r3)
            java.lang.String r2 = r2.toString()
            r4.printfInfo(r2)
            java.lang.Float r2 = com.vivo.framework.security.VivoPermissionManager.mOSVer
            float r2 = r2.floatValue()
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.security.VivoPermissionManager.getOSVersion():float");
    }

    public String getProjectName() {
        if (mProjectName != null && mProjectName.length() > 0) {
            return mProjectName;
        }
        mProjectName = SystemProperties.get("ro.vivo.product.model", "");
        if (mProjectName != null && mProjectName.length() > 0) {
            printfInfo("getProjectName ro.vivo.product.model=" + mProjectName);
            return mProjectName;
        }
        mProjectName = SystemProperties.get("ro.product.model.bbk", "");
        printfInfo("getProjectName ro.product.model.bbk=" + mProjectName);
        return mProjectName;
    }

    public boolean isSecurityLevelOne() {
        return false;
    }

    public boolean isNetEntry() {
        if (mNetEntry != null && mNetEntry.length() > 0) {
            return "yes".equals(mNetEntry);
        }
        mNetEntry = SystemProperties.get("ro.vivo.net.entry", "no");
        if ("yes".equals(mNetEntry)) {
            printfInfo("isNetEntry yes ro.vivo.net.entry=" + mNetEntry);
            return true;
        }
        mNetEntry = SystemProperties.get("ro.product.net.entry.bbk", "no");
        if ("yes".equals(mNetEntry)) {
            printfInfo("isNetEntry yes ro.product.net.entry.bbk=" + mNetEntry);
            return true;
        }
        printfInfo("isNetEntry no");
        return false;
    }

    public boolean isCMCCTest() {
        if (mCMCCTest != null && mCMCCTest.length() > 0) {
            return "cmcc".equals(mCMCCTest) || "yes".equals(mCMCCTest);
        }
        mCMCCTest = SystemProperties.get("ro.vivo.op.entry", "null");
        if ("cmcc".equals(mCMCCTest)) {
            printfInfo("isCMCCTest yes ro.vivo.op.entry=" + mCMCCTest);
            return true;
        }
        mCMCCTest = SystemProperties.get("ro.cmcc.test", "no");
        if ("yes".equals(mCMCCTest)) {
            printfInfo("isCMCCTest yes ro.cmcc.test=" + mCMCCTest);
            return true;
        }
        printfInfo("isCMCCTest no");
        return false;
    }

    public boolean isOverSeas() {
        if (mOverSeas != null && mOverSeas.length() > 0) {
            return "yes".equals(mOverSeas);
        }
        mOverSeas = SystemProperties.get("ro.vivo.product.overseas", "no");
        if ("yes".equals(mOverSeas)) {
            printfInfo("isOverSeas yes ro.vivo.product.overseas=" + mOverSeas);
            return true;
        }
        printfInfo("isOverSeas no");
        return false;
    }

    public boolean isRuntimePermission(Context context, String permission) throws PackageManager.NameNotFoundException {
        try {
            PermissionInfo info = context.getPackageManager().getPermissionInfo(permission, 0);
            return (info.protectionLevel & 15) == 1;
        } catch (PackageManager.NameNotFoundException nnfe) {
            VLog.e(TAG, "No such permission: " + permission, nnfe);
            return false;
        }
    }

    public boolean needMonitorBuildInApps() {
        if (mMonitorBuildInApps != null && mMonitorBuildInApps.length() > 0) {
            return "yes".equals(mMonitorBuildInApps);
        }
        mMonitorBuildInApps = SystemProperties.get(PROP_MONITOR_BUILD_IN_APPS, "no");
        printfInfo("needMonitorBuildInAppspersist.sys.monitor.apps=" + mMonitorBuildInApps);
        return "yes".equals(mMonitorBuildInApps);
    }

    public boolean needMonitorSystemApp() {
        if (mMonitorSystemApp != null && mMonitorSystemApp.length() > 0) {
            return "yes".equals(mMonitorSystemApp);
        }
        mMonitorSystemApp = SystemProperties.get(PROP_MONITOR_SYSTEM_APP, "no");
        printfInfo("needMonitorSystemApppersist.sys.monitor.system_app=" + mMonitorSystemApp);
        return "yes".equals(mMonitorSystemApp);
    }

    public boolean needMonitorSystemUid() {
        if (mMonitorSystemUid != null && mMonitorSystemUid.length() > 0) {
            return "yes".equals(mMonitorSystemUid);
        }
        mMonitorSystemUid = SystemProperties.get(PROP_MONITOR_SYSTEM_UID, "no");
        printfInfo("needMonitorSystemUidpersist.sys.monitor.system_uid=" + mMonitorSystemUid);
        return "yes".equals(mMonitorSystemUid);
    }

    public boolean configInSA() {
        String project = getProjectName();
        if (project.equals("PD1304B")) {
            return true;
        }
        return false;
    }

    public boolean needVPM() {
        if (mNeedVPM != null && mNeedVPM.length() > 0) {
            return "yes".equals(mNeedVPM);
        }
        if (ENG && !DEBUG_NEED_VPM) {
            printfInfo("needVPM debug mode---------------------------------");
            mNeedVPM = "no";
            return false;
        }
        float osVer = getOSVersion();
        printfInfo("needVPM yes project=" + getProjectName() + " osVer=" + osVer);
        mNeedVPM = "yes";
        return true;
    }

    @Deprecated
    public boolean checkPermission(Context context, String permission) {
        return checkCallingVivoPermission(permission);
    }

    @Deprecated
    public boolean checkPermissionExt(String permission) {
        return checkCallingVivoPermission(permission);
    }

    public int checkCallingVivoBlankPermission(String permission) {
        if (isOverSeas()) {
            return 1;
        }
        if (isSupportNewBlankPermission()) {
            return checkCallingVivoNewBlankPermission(permission);
        }
        return checkVivoBlankPermissionWithCB(permission, Binder.getCallingPid(), Binder.getCallingUid(), null);
    }

    public int checkVivoBlankPermissionWithCB(String permission, int pid, int uid, IVivoPermissionCallback cb) {
        IVivoPermissionService vps;
        debugStack("checkVivoBlankPermissionWithCB:permission=" + permission);
        debugPerformance("debugPerformance Begin:checkVivoBlankPermissionWithCB");
        enforcePermissionName(permission);
        int result = -1;
        try {
            vps = getDefaultVPS();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        if (vps == null) {
            printfError("VivoPermissionService is null!");
            return 1;
        }
        result = vps.checkBlankPermission(permission, pid, uid, cb);
        debugPerformance("debugPerformance End:checkVivoBlankPermissionWithCB");
        return result;
    }

    public int checkCallingVivoNewBlankPermission(String permission) {
        debugStack("checkCallingVivoNewBlankPermission:permission=" + permission);
        if (permission == null || permission.length() == 0 || !mBlankPermission.contains(permission)) {
            printfError("permission name is error");
            return 2097152;
        }
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return 2097152;
            }
            int result = vps.checkCallingVivoNewBlankPermission(permission, Binder.getCallingPid(), Binder.getCallingUid());
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return 2097152;
        }
    }

    public boolean checkNewBlankPermission(String permission, String packageName, int userId) {
        if (isOverSeas()) {
            return false;
        }
        debugStack("checkNewBlankPermission:permission=" + permission + ", packageName=" + packageName + ", userId=" + userId);
        if (permission == null || permission.length() == 0 || !mBlankPermission.contains(permission)) {
            printfError("permission name is error");
            return false;
        }
        enforcePackageName(packageName);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return false;
            }
            boolean result = vps.checkNewBlankPermission(permission, packageName, userId);
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void enableNewBlankPermission(String packageName, String permission, boolean result, int userId) {
        debugStack("enableNewBlankPermission:permission=" + permission + ", packageName=" + packageName + ", result=" + result + ", userId=" + userId);
        enforcePackageName(packageName);
        if (permission == null || permission.length() == 0 || !mBlankPermission.contains(permission)) {
            printfError("permission name is error");
            return;
        }
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.enableNewBlankPermission(packageName, permission, result, userId);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean checkCallingVivoLANPermission(String permission) {
        return isOverSeas() || checkVivoLANPermissionWithCB(permission, Binder.getCallingPid(), Binder.getCallingUid(), null) == 1;
    }

    public int checkVivoLANPermissionWithCB(String permission, int pid, int uid, IVivoPermissionCallback cb) {
        IVivoPermissionService vps;
        debugStack("checkVivoLANPermissionWithCB:permission=" + permission);
        debugPerformance("debugPerformance Begin:checkVivoLANPermissionWithCB");
        enforcePermissionName(permission);
        int result = -1;
        try {
            vps = getDefaultVPS();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        if (vps == null) {
            printfError("VivoPermissionService is null!");
            return 1;
        }
        result = vps.checkLANPermission(permission, pid, uid, cb);
        debugPerformance("debugPerformance End:checkVivoLANPermissionWithCB");
        return result;
    }

    public String checkAppFilter(int userId, String sourceApp, String toApp) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return "allow";
            }
            String result = vps.checkAppFilter(userId, sourceApp, toApp);
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void saveAppFilterRole(int userId, String sourceApp, String toApp, String role) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.saveAppFilterRole(userId, sourceApp, toApp, role);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void doForClearRole(int userId, String sourceApp) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.doForClearRole(userId, sourceApp);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void shutdownVivoAppFilter() {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.shutdownVivoAppFilter();
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void readAppFilterRole() {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.readAppFilterRole();
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean checkCallingVivoPermission(String permission) {
        return checkVivoPermission(permission, Binder.getCallingPid(), Binder.getCallingUid());
    }

    public boolean checkVivoPermission(String permission, int pid, int uid) {
        return checkVivoPermissionWithCB(permission, pid, uid, null) == 1;
    }

    public int checkVivoPermissionWithCB(String permission, int pid, int uid, IVivoPermissionCallback cb) {
        IVivoPermissionService vps;
        if (isOverSeas()) {
            return 1;
        }
        debugStack("checkVivoPermissionWithCB:permission=" + permission);
        debugPerformance("debugPerformance Begin:checkVivoPermissionWithCB");
        enforcePermissionName(permission);
        int result = -1;
        try {
            vps = getDefaultVPS();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        if (vps == null) {
            printfError("VivoPermissionService is null!");
            return 1;
        }
        result = vps.checkPermission(permission, pid, uid, cb);
        debugPerformance("debugPerformance End:checkVivoPermissionWithCB");
        return result;
    }

    public boolean isCheckingPermission(int pid) {
        debugStack("isCheckingPermission:pid=" + pid);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return false;
            }
            return vps.isCheckingPermission(pid);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public PackageInfo getCallingPackageInfo(Context context, int callingUid) {
        return getCallingPackageInfo(context, callingUid, null);
    }

    public PackageInfo getCallingPackageInfo(Context context, int callingUid, String[] pkgList) {
        PackageManager pm = context.getPackageManager();
        String[] packageNames = pm.getPackagesForUid(callingUid);
        if (packageNames == null || packageNames.length == 0) {
            printfError("Can't get calling app package name!");
            return null;
        }
        debugPackages(packageNames);
        PackageInfo appInfo = null;
        int size = packageNames.length;
        for (int i = 0; i < size; i++) {
            if (pkgList != null) {
                try {
                    if (!ArrayUtils.contains(pkgList, packageNames[i])) {
                    }
                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
            }
            appInfo = pm.getPackageInfoAsUser(packageNames[i], 64, UserHandle.getUserId(callingUid));
            if (appInfo == null) {
                continue;
            } else {
                printfDebug("Success:getPackageInfo()-->packageName=" + packageNames[i]);
                break;
            }
        }
        if (appInfo == null) {
            printfError("Can't get calling app package info!");
        }
        return appInfo;
    }

    public ApplicationInfo getCallingAppInfo(Context context) {
        PackageInfo pi = getCallingPackageInfo(context, Binder.getCallingUid());
        if (pi == null) {
            return null;
        }
        return pi.applicationInfo;
    }

    public String getCallingAppName(Context context) {
        ApplicationInfo ai = getCallingAppInfo(context);
        if (ai == null) {
            return null;
        }
        return ai.loadLabel(context.getPackageManager()).toString();
    }

    public boolean isSystemAppCalling(Context context) {
        ApplicationInfo ai;
        int callingUid = Binder.getCallingUid();
        if (callingUid == 0 || callingUid == 1000 || (ai = getCallingAppInfo(context)) == null) {
            return true;
        }
        return isSystemApp(ai);
    }

    public boolean isSystemApp(ApplicationInfo ai) {
        if (ai != null) {
            return ((ai.flags & 1) == 0 && (ai.flags & 128) == 0) ? false : true;
        }
        throw new IllegalArgumentException("Invalid ApplicationInfo");
    }

    public boolean isVivoApp(Context context, String packageName) {
        PackageManager pm = context.getPackageManager();
        if (pm != null) {
            long identity = Binder.clearCallingIdentity();
            try {
                try {
                    PackageInfo pi = pm.getPackageInfo(packageName, 0);
                    Binder.restoreCallingIdentity(identity);
                    if ((pi != null && pi.applicationInfo != null && (pi.applicationInfo.isSystemApp() || pi.applicationInfo.isUpdatedSystemApp())) || pm.checkSignatures(VivoThemeZipFile.PKG_ANDROID, packageName) == 0 || pm.checkSignatures("com.android.providers.contacts", packageName) == 0 || pm.checkSignatures("com.android.providers.media", packageName) == 0) {
                        return true;
                    }
                } catch (PackageManager.NameNotFoundException e) {
                    printfError("No package: " + packageName + "  error = " + e);
                    Binder.restoreCallingIdentity(identity);
                    return false;
                }
            } catch (Throwable th) {
                Binder.restoreCallingIdentity(identity);
                throw th;
            }
        }
        return false;
    }

    public int getCallingAppPermisson(Context context, VivoPermissionType vpType) {
        VivoPermissionManager vpm;
        VivoPermissionInfo vpi;
        ApplicationInfo ai = getCallingAppInfo(context);
        if (ai == null || ai.packageName == null || ai.packageName.length() <= 0 || (vpm = m730getVPM()) == null || (vpi = vpm.getAppPermission(ai.packageName)) == null) {
            return 1;
        }
        int result = vpi.getPermissionResult(vpType.getVPTypeId());
        if (result != 2 && result != 1 && result != 3) {
            printfError("getCallingAppPermisson-->error result=" + result);
            return 1;
        }
        return result;
    }

    public ActivityInfo resolveActivityForVivoPermission(Context context, Intent intent, ActivityInfo aInfo) {
        return aInfo;
    }

    public VivoPermissionManager() {
        this.mContext = null;
        this.mUiHandler = null;
        this.mPackageManager = null;
    }

    public VivoPermissionManager(Context context, Handler uiHandler) {
        this.mContext = null;
        this.mUiHandler = null;
        this.mPackageManager = null;
        this.mContext = context;
        this.mUiHandler = uiHandler;
        this.mPackageManager = context.getPackageManager();
    }

    private static void enforcePackageName(String packageName) {
        if (packageName == null || packageName.length() == 0) {
            throw new IllegalArgumentException("Invalid packageName");
        }
    }

    private static void enforcePermissionName(String permName) {
        if (permName == null || permName.length() == 0) {
            throw new IllegalArgumentException("Invalid PermissionName");
        }
    }

    private static void enforceValidTypeId(int vpTypeId) {
        if (!VivoPermissionType.isValidTypeId(vpTypeId)) {
            throw new IllegalArgumentException("Invalid vpTypeId");
        }
    }

    private static void enforcePermissionResult(int premResult) {
        if (!VivoPermissionInfo.isValidPermissionResult(premResult)) {
            throw new IllegalArgumentException("Invalid vpTypeId");
        }
    }

    public List<VivoPermissionInfo> getSpecifiedPermAppList(int vpTypeId) {
        enforceValidTypeId(vpTypeId);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return null;
            }
            List<VivoPermissionInfo> result = vps.getSpecifiedPermAppList(vpTypeId);
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<VivoPermissionInfo> getTrustedAppList() {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return null;
            }
            List<VivoPermissionInfo> result = vps.getTrustedAppList();
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<VivoPermissionInfo> getMonitorAppList() {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return null;
            }
            List<VivoPermissionInfo> result = vps.getMonitorAppList();
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public VivoPermissionInfo getAppPermission(String packageName) {
        enforcePackageName(packageName);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return null;
            }
            VivoPermissionInfo result = vps.getAppPermission(packageName);
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setAppPermissionExt(VivoPermissionInfo vpi) {
        if (vpi == null) {
            return;
        }
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.setAppPermissionExt(vpi);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void setAppPermission(String packageName, int vpTypeId, int result) {
        enforcePackageName(packageName);
        enforceValidTypeId(vpTypeId);
        enforcePermissionResult(result);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.setAppPermission(packageName, vpTypeId, result);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void setWhiteListApp(String packageName, boolean enable) {
        enforcePackageName(packageName);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.setWhiteListApp(packageName, enable);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void setBlackListApp(String packageName, boolean enable) {
        enforcePackageName(packageName);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.setBlackListApp(packageName, enable);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void noteStartActivityProcess(String packageName) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.noteStartActivityProcess(packageName);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isBuildInThirdPartApp(String packageName) {
        enforcePackageName(packageName);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return false;
            }
            boolean result = vps.isBuildInThirdPartApp(packageName);
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isVivoImeiPkg(String packageName) {
        enforcePackageName(packageName);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return false;
            }
            boolean result = vps.isVivoImeiPkg(packageName);
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getVPMVersion() {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return 1;
            }
            int version = vps.getVPMVersion();
            return version;
        } catch (RemoteException e) {
            e.printStackTrace();
            return 1;
        }
    }

    public int getVPMDataBaseState() {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return 0;
            }
            int state = vps.getVPMDataBaseState();
            return state;
        } catch (RemoteException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int checkOnePermission(String packageName, String perm, int uid) {
        if (packageName == null || packageName.length() == 0 || perm == null || perm.length() == 0) {
            printfError("packageName or perm is null!");
            return 1;
        }
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return 1;
            }
            return vps.checkOnePermission(packageName, perm, uid);
        } catch (RemoteException e) {
            e.printStackTrace();
            return 1;
        }
    }

    public boolean setOnePermission(String packageName, String perm, int uid, boolean granted) {
        if (packageName == null || packageName.length() == 0 || perm == null || perm.length() == 0) {
            printfError("packageName or perm is null!");
            return false;
        }
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return false;
            }
            return vps.setOnePermission(packageName, perm, uid, granted);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setOnePermissionExt(String packageName, String perm, int uid, int result) {
        enforcePermissionResult(result);
        if (packageName == null || packageName.length() == 0 || perm == null || perm.length() == 0) {
            printfError("packageName or perm is null!");
            return false;
        }
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return false;
            }
            return vps.setOnePermissionExt(packageName, perm, uid, result);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<PermissionRecordInfo> queryByUid(int uid, String pkgName, long startTime, int limit, int offset) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return new ArrayList(0);
            }
            return vps.queryByUid(uid, pkgName, startTime, limit, offset);
        } catch (RemoteException e) {
            e.printStackTrace();
            return new ArrayList(0);
        }
    }

    public List<PermissionRecordInfo> queryLimit(long startTime, int limit, int offset) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return new ArrayList(0);
            }
            return vps.queryLimit(startTime, limit, offset);
        } catch (RemoteException e) {
            e.printStackTrace();
            return new ArrayList(0);
        }
    }

    public List<PermissionRecordInfo> queryByOps(int[] ops, long startTime, int limit, int offset) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return new ArrayList(0);
            }
            return vps.queryByOps(ops, startTime, limit, offset);
        } catch (RemoteException e) {
            e.printStackTrace();
            return new ArrayList(0);
        }
    }

    public static VivoPermissionManager getInstance() {
        if (mInstance != null) {
            return mInstance;
        }
        mInstance = new VivoPermissionManager();
        return mInstance;
    }

    public void startWatching() {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            }
            vps.startWatching();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void stopWatching() {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            }
            vps.stopWatching();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void notePermissionRecord(int uid, String packageName, int result, int code) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.notePermissionRecord(uid, packageName, result, code);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public List<String> getPermissionWhiteList(int vpTypeId) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return null;
            }
            return vps.getPermissionWhiteList(vpTypeId);
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setPermissionConfig(int op, int result, int userId) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.setPermissionConfig(op, result, userId);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isLauncherIconApp(String packageName) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return false;
            }
            return vps.isLauncherIconApp(packageName);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Map getPermissionConfig(int userId) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return null;
            }
            return vps.getPermissionConfig(userId);
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void deleteRecord(int op, String packageName, int userId) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.deleteRecord(op, packageName, userId);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public int countByUid(int uid, String pkgName, long startTime) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return 0;
            }
            return vps.countByUid(uid, pkgName, startTime);
        } catch (RemoteException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public void noteScreenShot(int uid, String packageName, int result) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.noteScreenShot(uid, packageName, result);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void setXspacePrivacy(String func, boolean enable) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.setXspacePrivacy(func, enable);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isSensorPrivacyEnabled(int uid, String packageName) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return true;
            }
            return vps.isSensorPrivacyEnabled(uid, packageName);
        } catch (RemoteException e) {
            e.printStackTrace();
            return true;
        }
    }

    public void setMainSpacePrivacy(String func, boolean enable) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.setMainSpacePrivacy(func, enable);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isXspaceSensorPrivacyEnabled(String func) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return true;
            }
            return vps.isXspaceSensorPrivacyEnabled(func);
        } catch (RemoteException e) {
            e.printStackTrace();
            return true;
        }
    }

    public boolean isMainSpaceSensorPrivacyEnabled(String func) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return true;
            }
            return vps.isMainSpaceSensorPrivacyEnabled(func);
        } catch (RemoteException e) {
            e.printStackTrace();
            return true;
        }
    }

    private static long getAvailableSpace() {
        String state = Environment.getExternalStorageState();
        if ("checking".equals(state)) {
            return -1L;
        }
        if (!"mounted".equals(state)) {
            return -2L;
        }
        long identity = Binder.clearCallingIdentity();
        try {
            try {
                File sampleDir = Environment.getExternalStorageDirectory();
                StatFs stat = new StatFs(sampleDir.getAbsolutePath());
                return stat.getAvailableBlocksLong() * stat.getBlockSizeLong();
            } catch (Exception e) {
                VLog.e(TAG, "Fail to access external storage", e);
                Binder.restoreCallingIdentity(identity);
                return -3L;
            }
        } finally {
            Binder.restoreCallingIdentity(identity);
        }
    }

    public IVivoSensorPrivacyService getDefaultVSPS() {
        return (IVivoSensorPrivacyService) sDefaultVSPS.get();
    }

    public boolean isStealthModeSensorPrivacyEnabled(int sensor, String packageName) {
        try {
            IVivoSensorPrivacyService vsps = getDefaultVSPS();
            if (vsps == null) {
                printfError("VivoSensorPrivacyService is null!");
                return false;
            }
            return vsps.isStealthModeSensorPrivacyEnabled(sensor, packageName);
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void notifySOSState(int userId, boolean state) {
        try {
            IVivoSensorPrivacyService vsps = getDefaultVSPS();
            if (vsps == null) {
                printfError("VivoSensorPrivacyService is null!");
            } else {
                vsps.notifySOSState(userId, state);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void setSensroPrivacyByCar(int sensor, boolean enabled) {
        try {
            IVivoSensorPrivacyService vsps = getDefaultVSPS();
            if (vsps == null) {
                printfError("VivoSensorPrivacyService is null!");
            } else {
                vsps.setSensroPrivacyByCar(sensor, enabled);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isSOSOngoing() {
        try {
            IVivoSensorPrivacyService vsps = getDefaultVSPS();
            if (vsps == null) {
                printfError("VivoSensorPrivacyService is null!");
                return false;
            }
            return vsps.isSOSOngoing();
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean checkCallerMacPermission(String iface) {
        int callingUid;
        if (isOverSeas()) {
            return true;
        }
        try {
            callingUid = Binder.getCallingUid();
        } catch (Exception e) {
        }
        if (callingUid % RefreshRateRequester.ANIMATION_PRIORITY < 10000) {
            return true;
        }
        if (isSystemAppCalling(this.mContext)) {
            return true;
        }
        long identity = Binder.clearCallingIdentity();
        try {
            boolean isRandomMac = SystemProperties.getBoolean("persist.vivo.wifimacrandom", true);
            Binder.restoreCallingIdentity(identity);
            return isRandomMac;
        } catch (Exception e2) {
            Binder.restoreCallingIdentity(identity);
            return false;
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(identity);
            throw th;
        }
    }

    public VivoPermissionInfo getAppPermissionForUserId(String packageName, int userId) {
        enforcePackageName(packageName);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return null;
            }
            VivoPermissionInfo result = vps.getAppPermissionForUserId(packageName, userId);
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setAppPermissionForUserId(String packageName, int vpTypeId, int result, int userId) {
        enforcePackageName(packageName);
        enforceValidTypeId(vpTypeId);
        enforcePermissionResult(result);
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.setAppPermissionForUserId(packageName, vpTypeId, result, userId);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public List<VivoPermissionInfo> getTrustedAppListForUserId(int userId) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return null;
            }
            List<VivoPermissionInfo> result = vps.getTrustedAppListForUserId(userId);
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<VivoPermissionInfo> getMonitorAppListForUserId(int userId) {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return null;
            }
            List<VivoPermissionInfo> result = vps.getMonitorAppListForUserId(userId);
            return result;
        } catch (RemoteException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setAppPermissionExtForUserId(VivoPermissionInfo vpi, int userId) {
        if (vpi == null) {
            return;
        }
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
            } else {
                vps.setAppPermissionExtForUserId(vpi, userId);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isSupportNewBlankPermission() {
        try {
            IVivoPermissionService vps = getDefaultVPS();
            if (vps == null) {
                printfError("VivoPermissionService is null!");
                return false;
            }
            return vps.isSupportNewBlankPermission();
        } catch (RemoteException e) {
            e.printStackTrace();
            return false;
        }
    }
}
