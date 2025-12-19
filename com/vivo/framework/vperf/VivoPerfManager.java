package com.vivo.framework.vperf;

import android.content.Context;
import android.graphics.BLASTBufferQueue;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.util.Log;
import android.view.Choreographer;
import android.view.Surface;
import com.vivo.common.utils.VLog;
import dalvik.system.PathClassLoader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import vivo.app.vperf.AbsVivoPerfManager;

/* loaded from: classes.dex */
public class VivoPerfManager extends AbsVivoPerfManager {
    private static final String PLATFORM_MTK = "MTK";
    private static final String PLATFORM_QCOM = "QCOM";
    private static final String PLATFORM_SAMSUNG = "SAMSUNG";
    private static final String TAG = "VivoPerfManager";
    public static final int UXE_EVENT_BINDAPP = 2;
    public static final int UXE_EVENT_DISPLAYED_ACT = 3;
    public static final int UXE_EVENT_GAME = 5;
    public static final int UXE_EVENT_KILL = 4;
    public static final int UXE_EVENT_PKG_INSTALL = 8;
    public static final int UXE_EVENT_PKG_UNINSTALL = 7;
    public static final int UXE_EVENT_SUB_LAUNCH = 6;
    public static final int UXE_TRIGGER = 1;
    private static final String UXPERFORMANCE_CLASS = "com.qualcomm.qti.UxPerformance";
    public static final int VENDOR_FEEDBACK_LAUNCH_END_POINT = 5634;
    public static final int VENDOR_FEEDBACK_WORKLOAD_TYPE = 5633;
    public static final int VENDOR_HINT_ACTIVITY_BOOST = 4228;
    public static final int VENDOR_HINT_ANIM_BOOST = 4227;
    public static final int VENDOR_HINT_APP_UPDATE = 4242;
    public static final int VENDOR_HINT_BOOST_RENDERTHREAD = 4246;
    public static final int VENDOR_HINT_DRAG_BOOST = 4231;
    public static final int VENDOR_HINT_FIRST_DRAW = 4162;
    public static final int VENDOR_HINT_FIRST_LAUNCH_BOOST = 4225;
    public static final int VENDOR_HINT_KILL = 4243;
    public static final int VENDOR_HINT_MTP_BOOST = 4230;
    public static final int VENDOR_HINT_PACKAGE_INSTALL_BOOST = 4232;
    public static final int VENDOR_HINT_PERFORMANCE_MODE = 4241;
    public static final int VENDOR_HINT_ROTATION_ANIM_BOOST = 4240;
    public static final int VENDOR_HINT_ROTATION_LATENCY_BOOST = 4233;
    public static final int VENDOR_HINT_SCROLL_BOOST = 4224;
    public static final int VENDOR_HINT_SUBSEQ_LAUNCH_BOOST = 4226;
    public static final int VENDOR_HINT_TAP_EVENT = 4163;
    public static final int VENDOR_HINT_TOUCH_BOOST = 4229;
    public static final int VENDOR_T_API_LEVEL = 32;
    public final int board_api_lvl;
    public final int board_first_api_lvl;
    private Object mUxPerf;
    private VPerformance mVPerformance;
    private static final String PLATFORM_SOLUTION = SystemProperties.get("ro.vivo.product.solution");
    private static boolean sUxIsLoaded = false;
    private static Class<?> sUxPerfClass = null;
    private static Method sUxIOPStart = null;

    public class Scroll {
        public static final int HORIZONTAL = 2;
        public static final int PANEL_VIEW = 3;
        public static final int PREFILING = 4;
        public static final int VERTICAL = 1;

        public Scroll() {
        }
    }

    public class Launch {
        public static final int BOOST_GAME = 4;
        public static final int BOOST_V1 = 1;
        public static final int BOOST_V2 = 2;
        public static final int BOOST_V3 = 3;
        public static final int RESERVED_1 = 5;
        public static final int RESERVED_2 = 6;
        public static final int TYPE_SERVICE_START = 100;
        public static final int TYPE_START_PROC = 101;

        public Launch() {
        }
    }

    public class Draw {
        public static final int EVENT_TYPE_V1 = 1;

        public Draw() {
        }
    }

    public class WorkloadType {
        public static final int APP = 1;
        public static final int BROWSER = 3;
        public static final int GAME = 2;
        public static final int NOT_KNOWN = 0;
        public static final int PREPROAPP = 4;

        public WorkloadType() {
        }
    }

    public class VivoCommondFuncion {
        public static final int GET_VERSION = 1;
        public static final int NOT_KNOWN = 0;

        public VivoCommondFuncion() {
        }
    }

    public static VivoPerfManager getInstance(Context context) {
        return new VivoPerfManager(context);
    }

    public VivoPerfManager() {
        this.board_first_api_lvl = SystemProperties.getInt("ro.board.first_api_level", 0);
        this.board_api_lvl = SystemProperties.getInt("ro.board.api_level", 0);
        this.mUxPerf = null;
        this.mVPerformance = new VPerformance();
        initFunctions();
        try {
            if (sUxPerfClass != null) {
                this.mUxPerf = sUxPerfClass.newInstance();
            }
        } catch (Exception e) {
            VLog.e(TAG, "VivoPerfManager() : Exception_1 = " + e);
        }
    }

    public VivoPerfManager(Context context) {
        this.board_first_api_lvl = SystemProperties.getInt("ro.board.first_api_level", 0);
        this.board_api_lvl = SystemProperties.getInt("ro.board.api_level", 0);
        this.mUxPerf = null;
        if (context == null) {
            this.mVPerformance = new VPerformance();
        } else {
            this.mVPerformance = new VPerformance(context);
        }
        initFunctions();
        try {
            if (sUxPerfClass != null) {
                this.mUxPerf = sUxPerfClass.newInstance();
            }
        } catch (Exception e) {
            VLog.e(TAG, "VivoPerfManager() : Exception_3 = " + e);
        }
    }

    public VivoPerfManager(boolean isUntrustedDomain) {
        this.board_first_api_lvl = SystemProperties.getInt("ro.board.first_api_level", 0);
        this.board_api_lvl = SystemProperties.getInt("ro.board.api_level", 0);
        this.mUxPerf = null;
        this.mVPerformance = new VPerformance(isUntrustedDomain);
        initFunctions();
        try {
            if (sUxPerfClass != null) {
                this.mUxPerf = sUxPerfClass.newInstance();
            }
        } catch (Exception e) {
            VLog.e(TAG, "VivoPerfManager() : Exception_5 = " + e);
        }
    }

    private void initFunctions() {
        synchronized (VivoPerfManager.class) {
            if (!sUxIsLoaded) {
                try {
                    sUxPerfClass = Class.forName(UXPERFORMANCE_CLASS);
                    Class[] argUxClasses = {Integer.TYPE, String.class, String.class};
                    sUxIOPStart = sUxPerfClass.getDeclaredMethod("perfIOPrefetchStart", argUxClasses);
                    sUxIsLoaded = true;
                } catch (Exception e) {
                }
            }
        }
    }

    public int setPerfPath(int pid, String pkg_name, String path, String value) {
        return this.mVPerformance.setPerfPath(pid, pkg_name, path, value);
    }

    public int perfLockAcquire(int duration, int... list) {
        int ret = this.mVPerformance.perfLockAcquire(duration, list);
        return ret;
    }

    public int perfLockRelease() throws RemoteException {
        int ret = this.mVPerformance.perfLockRelease();
        return ret;
    }

    public int perfLockReleaseHandler(int handle) throws RemoteException {
        int ret = this.mVPerformance.perfLockReleaseHandler(handle);
        return ret;
    }

    public int perfHint(int hint, String userDataStr) {
        return perfHint(hint, userDataStr, -1, -1);
    }

    public int perfHint(int hint, String userDataStr, int userData) {
        return perfHint(hint, userDataStr, userData, -1);
    }

    public int perfHint(int hint, String userDataStr, int userData1, int userData2) {
        int ret = this.mVPerformance.perfHint(hint, userDataStr, userData1, userData2);
        return ret;
    }

    public int perfGetFeedback(int req, String userDataStr) throws RemoteException {
        int ret = this.mVPerformance.perfGetFeedback(req, userDataStr);
        return ret;
    }

    public int perfIOPrefetchStart(int pid, String pkgName, String codePath) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        int ret = this.mVPerformance.perfIOPrefetchStart(pid, pkgName, codePath);
        if (!sUxIsLoaded) {
            return ret;
        }
        try {
            Object retVal = sUxIOPStart.invoke(this.mUxPerf, Integer.valueOf(pid), pkgName, codePath);
            return ((Integer) retVal).intValue();
        } catch (Exception e) {
            VLog.e(TAG, "Ux Perf Exception " + e);
            return ret;
        }
    }

    public int perfIOPrefetchStop() {
        int ret = this.mVPerformance.perfIOPrefetchStop();
        return ret;
    }

    public int perfUXEngine_events(int opcode, int pid, String pkgName, int lat) {
        return perfUXEngine_events(opcode, pid, pkgName, lat, null);
    }

    public int perfUXEngine_events(int opcode, int pid, String pkgName, int lat, String codePath) {
        int ret = this.mVPerformance.perfUXEngine_events(opcode, pid, pkgName, lat, codePath);
        return ret;
    }

    public String perfUXEngine_trigger(int opcode) {
        String ret = this.mVPerformance.perfUXEngine_trigger(opcode);
        return ret;
    }

    public String perfGetProp(String prop_name, String def_val) {
        String ret = this.mVPerformance.perfGetProp(prop_name, def_val);
        return ret;
    }

    public int perfLockAcqAndRelease(int handle, int duration, int numArgs, int reserveNumArgs, int... list) {
        int ret = this.mVPerformance.perfLockAcqAndRelease(handle, duration, numArgs, reserveNumArgs, list);
        return ret;
    }

    public int perfLockAcqAndRelease(int duration, int... list) {
        if (list == null || list.length <= 0) {
            return -1;
        }
        int ret = this.mVPerformance.perfLockAcqAndRelease(duration, list);
        return ret;
    }

    public void perfEvent(int eventId, String pkg_name) {
        perfEvent(eventId, pkg_name, 0, new int[0]);
    }

    public void perfEvent(int eventId, String pkg_name, int numArgs, int... list) {
        this.mVPerformance.perfEvent(eventId, pkg_name, numArgs, list);
    }

    public int perfHintAcqRel(int handle, int hint, String pkg_name) {
        return perfHintAcqRel(handle, hint, pkg_name, -1, -1, 0, new int[0]);
    }

    public int perfHintAcqRel(int handle, int hint, String pkg_name, int duration) {
        return perfHintAcqRel(handle, hint, pkg_name, duration, -1, 0, new int[0]);
    }

    public int perfHintAcqRel(int handle, int hint, String pkg_name, int duration, int hintType) {
        return perfHintAcqRel(handle, hint, pkg_name, duration, hintType, 0, new int[0]);
    }

    public int perfHintAcqRel(int handle, int hint, String pkg_name, int duration, int hintType, int numArgs, int... list) {
        return this.mVPerformance.perfHintAcqRel(handle, hint, pkg_name, duration, hintType, numArgs, list);
    }

    public int perfHintRenew(int handle, int hint, String pkg_name) {
        return perfHintRenew(handle, hint, pkg_name, -1, -1, 0, new int[0]);
    }

    public int perfHintRenew(int handle, int hint, String pkg_name, int duration) {
        return perfHintRenew(handle, hint, pkg_name, duration, -1, 0, new int[0]);
    }

    public int perfHintRenew(int handle, int hint, String pkg_name, int duration, int hintType) {
        return perfHintRenew(handle, hint, pkg_name, duration, hintType, 0, new int[0]);
    }

    public int perfHintRenew(int handle, int hint, String pkg_name, int duration, int hintType, int numArgs, int... list) {
        return this.mVPerformance.perfHintRenew(handle, hint, pkg_name, duration, hintType, numArgs, list);
    }

    public int perfAppLaunchIOBoost(int pid, String pkg_name, String code_path, int start_type, int... args) {
        return this.mVPerformance.perfAppLaunchIOBoost(pid, pkg_name, code_path, start_type, args);
    }

    public int perfAppLaunchIOCaculate(int pid, String pkg_name, boolean is_start, boolean coolboot) {
        return this.mVPerformance.perfAppLaunchIOCaculate(pid, pkg_name, is_start, coolboot);
    }

    public void setFrameInterval(long frameIntervalNanos) throws ClassNotFoundException {
        VivoScrollOptimizer.setFrameInterval(frameIntervalNanos);
    }

    public void setBLASTBufferQueue(BLASTBufferQueue blastBufferQueue) {
        VivoScrollOptimizer.setBLASTBufferQueue(blastBufferQueue);
    }

    public void setSurface(Surface surface) {
        VivoScrollOptimizer.setSurface(surface);
    }

    public void setMotionType(int eventType) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        VivoScrollOptimizer.setMotionType(eventType);
    }

    public void setVsyncTime(long vsyncTimeNanos) {
        VivoScrollOptimizer.setVsyncTime(vsyncTimeNanos);
    }

    public void setUITaskStatus(boolean running) {
        VivoScrollOptimizer.setUITaskStatus(running);
    }

    public void setFlingFlag(int flag) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        VivoScrollOptimizer.setFlingFlag(flag);
    }

    public boolean shouldUseVsync(boolean defaultVsyncFlag) {
        return VivoScrollOptimizer.shouldUseVsync();
    }

    public long getFrameDelay(long defaultDelay, long lastFrameTimeNanos) {
        return VivoScrollOptimizer.getFrameDelay(defaultDelay, lastFrameTimeNanos);
    }

    public long getAdjustedAnimationClock(long frameTimeNanos) {
        return VivoScrollOptimizer.getAdjustedAnimationClock(frameTimeNanos);
    }

    public void setDoframeEnd(long frameTimeNanos) {
        VivoScrollOptimizer.setDoframeEnd(frameTimeNanos);
    }

    public void setDoframeBegin(Choreographer choreographer) {
        VivoScrollOptimizer.setDoframeBegin(choreographer);
    }

    public boolean isFling() {
        return VivoScrollOptimizer.isFling();
    }

    public boolean isPreAnim() {
        return VivoScrollOptimizer.isPreAnim();
    }

    public void onRequestNextVsync() {
        VivoScrollOptimizer.onRequestNextVsync();
    }

    public void setVsyncIndexFull(boolean vsyncIndexFull) {
        VivoScrollOptimizer.setVsyncIndexFull(vsyncIndexFull);
    }

    public void setAngle(boolean isAngle) {
        VivoScrollOptimizer.setAngle(isAngle);
    }

    public void perfLockAcquireAsync(int duration, int... list) {
        this.mVPerformance.perfLockAcquireAsync(duration, list);
    }

    public void perfHintAsync(int hint, String userDataStr) {
        this.mVPerformance.perfHintAsync(hint, userDataStr, -1, -1);
    }

    public void perfHintAsync(int hint, String userDataStr, int userData) {
        this.mVPerformance.perfHintAsync(hint, userDataStr, userData, -1);
    }

    public void perfHintAsync(int hint, String userDataStr, int userData1, int userData2) {
        this.mVPerformance.perfHintAsync(hint, userDataStr, userData1, userData2);
    }

    public String perfCommon(int feature, int... params) {
        return this.mVPerformance.perfCommon(feature, params);
    }

    public String getVperfVersion() {
        return this.mVPerformance.perfCommon(1, null);
    }

    public String perfDump(int feature) {
        return this.mVPerformance.perfDump(feature);
    }

    public static class ScrollOptimizer {
        public static final int FLING_END = 0;
        public static final int FLING_START = 1;
        private static final String QXPERFORMANCE_JAR = "/system/framework/QXPerformance.jar";
        private static final String SCROLL_OPT_CLASS = "com.qualcomm.qti.QXPerformance.ScrollOptimizer";
        private static final String SCROLL_OPT_PROP = "ro.vendor.perf.scroll_opt";
        private static boolean sScrollOptProp = false;
        private static boolean sScrollOptEnable = false;
        private static boolean sQXIsLoaded = false;
        private static Class<?> sQXPerfClass = null;
        private static Method sSetFrameInterval = null;
        private static Method sSetBLASTBufferQueue = null;
        private static Method sSetMotionType = null;
        private static Method sSetVsyncTime = null;
        private static Method sSetUITaskStatus = null;
        private static Method sSetFlingFlag = null;
        private static Method sShouldUseVsync = null;
        private static Method sGetFrameDelay = null;
        private static Method sGetAdjustedAnimationClock = null;

        private static void initQXPerfFuncs() {
            if (sQXIsLoaded) {
                return;
            }
            try {
                sScrollOptProp = SystemProperties.getBoolean(SCROLL_OPT_PROP, false);
                if (!sScrollOptProp) {
                    sQXIsLoaded = true;
                    sScrollOptEnable = false;
                    return;
                }
                PathClassLoader qXPerfClassLoader = new PathClassLoader(QXPERFORMANCE_JAR, ClassLoader.getSystemClassLoader());
                sQXPerfClass = qXPerfClassLoader.loadClass(SCROLL_OPT_CLASS);
                Class[] argClasses = {Long.TYPE};
                sSetFrameInterval = sQXPerfClass.getMethod("setFrameInterval", argClasses);
                Class[] argClasses2 = {BLASTBufferQueue.class};
                sSetBLASTBufferQueue = sQXPerfClass.getMethod("setBLASTBufferQueue", argClasses2);
                Class[] argClasses3 = {Integer.TYPE};
                sSetMotionType = sQXPerfClass.getMethod("setMotionType", argClasses3);
                Class[] argClasses4 = {Long.TYPE};
                sSetVsyncTime = sQXPerfClass.getMethod("setVsyncTime", argClasses4);
                Class[] argClasses5 = {Boolean.TYPE};
                sSetUITaskStatus = sQXPerfClass.getMethod("setUITaskStatus", argClasses5);
                Class[] argClasses6 = {Integer.TYPE};
                sSetFlingFlag = sQXPerfClass.getMethod("setFlingFlag", argClasses6);
                sShouldUseVsync = sQXPerfClass.getMethod("shouldUseVsync", new Class[0]);
                Class[] argClasses7 = {Long.TYPE};
                sGetFrameDelay = sQXPerfClass.getMethod("getFrameDelay", argClasses7);
                Class[] argClasses8 = {Long.TYPE};
                sGetAdjustedAnimationClock = sQXPerfClass.getMethod("getAdjustedAnimationClock", argClasses8);
                sQXIsLoaded = true;
            } catch (Exception e) {
                Log.e(VivoPerfManager.TAG, "initQXPerfFuncs failed");
                e.printStackTrace();
            }
        }

        public static void vivoSetFrameInterval(long frameIntervalNanos) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            initQXPerfFuncs();
            if (sScrollOptProp && sSetFrameInterval != null) {
                try {
                    sSetFrameInterval.invoke(null, Long.valueOf(frameIntervalNanos));
                    sScrollOptEnable = true;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        public static void vivoSetBLASTBufferQueue(BLASTBufferQueue blastBufferQueue) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (sScrollOptEnable && sSetBLASTBufferQueue != null) {
                try {
                    sSetBLASTBufferQueue.invoke(null, blastBufferQueue);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        public static void vivoSetMotionType(int eventType) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (sScrollOptEnable && sSetMotionType != null) {
                try {
                    sSetMotionType.invoke(null, Integer.valueOf(eventType));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        public static void vivoSetVsyncTime(long vsyncTimeNanos) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (sScrollOptEnable && sSetVsyncTime != null) {
                try {
                    sSetVsyncTime.invoke(null, Long.valueOf(vsyncTimeNanos));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        public static void vivoSetUITaskStatus(boolean running) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (sScrollOptEnable && sSetUITaskStatus != null) {
                try {
                    sSetUITaskStatus.invoke(null, Boolean.valueOf(running));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        public static void vivoSetFlingFlag(int flag) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (sScrollOptEnable && sSetFlingFlag != null) {
                try {
                    sSetFlingFlag.invoke(null, Integer.valueOf(flag));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        public static boolean vivoShouldUseVsync(boolean defaultVsyncFlag) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (!sScrollOptEnable || sShouldUseVsync == null) {
                return defaultVsyncFlag;
            }
            try {
                Object retVal = sShouldUseVsync.invoke(null, new Object[0]);
                boolean useVsync = ((Boolean) retVal).booleanValue();
                return useVsync;
            } catch (Exception e) {
                e.printStackTrace();
                return defaultVsyncFlag;
            }
        }

        public static long vivoGetFrameDelay(long defaultDelay, long lastFrameTimeNanos) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (!sScrollOptEnable || sGetFrameDelay == null) {
                return defaultDelay;
            }
            try {
                Object retVal = sGetFrameDelay.invoke(null, Long.valueOf(lastFrameTimeNanos));
                long frameDelay = ((Long) retVal).longValue();
                return frameDelay;
            } catch (Exception e) {
                e.printStackTrace();
                return defaultDelay;
            }
        }

        public static long vivoGetAdjustedAnimationClock(long frameTimeNanos) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (!sScrollOptEnable || sGetAdjustedAnimationClock == null) {
                return frameTimeNanos;
            }
            try {
                Object retVal = sGetAdjustedAnimationClock.invoke(null, Long.valueOf(frameTimeNanos));
                long newFrameTimeNanos = ((Long) retVal).longValue();
                return newFrameTimeNanos;
            } catch (Exception e) {
                e.printStackTrace();
                return frameTimeNanos;
            }
        }
    }
}
