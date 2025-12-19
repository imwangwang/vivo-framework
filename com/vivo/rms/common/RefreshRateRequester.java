package com.vivo.rms.common;

import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.util.Log;
import android.view.Choreographer;
import android.view.Surface;
import com.vivo.common.utils.VLog;
import com.vivo.vspa.VspaManager;
import com.vivo.vspa.promotion.PromotionManager;

/* loaded from: classes.dex */
public class RefreshRateRequester {
    public static final int ANIMATION_PRIORITY = 100000;
    public static final String ANIMATION_SCENE = "Animation";
    public static final int APP_REQUEST_PRIORITY = 80000;
    public static final String APP_REQUEST_SCENE = "AppRequest";
    public static final int DISPLAY_MAX_FPS = 1000;
    public static final int DISPLAY_MIN_FPS = -1000;
    public static final int ENGINEER_MODE_PRIORITY = 110000;
    public static final String ENGINEER_MODE_SCENE = "EngineerMode";

    @Deprecated
    public static final int EXTRA_CONFIG_BITS_SHIFT = 8;

    @Deprecated
    public static final int EXTRA_DFPS_SHIFT = 16;

    @Deprecated
    public static final int EXTRA_FLAG_CONFIG_BITS = 4;

    @Deprecated
    public static final int EXTRA_FLAG_IGNORE_BRIGHTNESS = 16;

    @Deprecated
    public static final int EXTRA_FLAG_MASK = 255;

    @Deprecated
    public static final int EXTRA_FLAG_REJECT_OTHER_BITS = 8;

    @Deprecated
    public static final int EXTRA_FLAG_REQ_DFPS = 2;

    @Deprecated
    public static final int EXTRA_FLAG_USE_PRIVATE_FPS = 1;
    public static final int FIX_RATE_PRIORITY = 105000;
    public static final String FIX_RATE_SCENE = "FixRate";
    public static final int FLAG_FP_SET_APP_FPS = 128;
    public static final int FLAG_FP_SET_FLAGS = 512;
    public static final int FLAG_FP_SET_LIMIT_FPS = 256;
    public static final int FLAG_IGNORE_BRIGHTNESS = 8;
    public static final int FLAG_IGNORE_CLIENT_DEATH = 16;
    public static final int FLAG_IGNORE_FOCUS_STATE_IN_MAIN_SCREEN = 1024;
    public static final int FLAG_SKIP_SET_CONFIG = 64;

    @Deprecated
    public static final int FLAG_USE_APP_DFPS = 32;
    public static final int FLAG_USE_OWN_CONFIG_BITS = 1;
    public static final int FLAG_USE_PRIVATE_FPS = 2;
    public static final int FLAG_USE_VSYNC_DFPS = 4;
    public static final int FP_ARG1_APP_FPS_MASK = 255;
    public static final int FP_ARG1_LIMIT_FPS_SHIFT = 8;
    public static final int FP_ARG2_FLAGS_MASK = 65535;
    public static final int FP_ARG2_MASK_SHIFT = 16;
    public static final int FP_DYNAMIC_VSYNC_SF_IMMEDIATELY = 2048;
    public static final int FP_DYNAMIC_VSYNC_SF_NORMAL = 1024;
    public static final int FP_FLAGS_DEBUG = 256;
    public static final int FP_FLAGS_ENABLED = 1;
    public static final int FP_FLAGS_LIMIT_DEQUEUE_BUFFER = 32;
    public static final int FP_FLAGS_ONLY_FOR_FEATURE = 16;
    public static final int FP_FLAGS_ONLY_SURFACE_VIEW = 8;
    public static final int FP_FLAGS_OPT_BUFFER_JAM = 2;
    public static final int FP_FLAGS_OPT_SETTINGS_LIMIT = 4;
    public static final int FP_FLAGS_QUAD_BUFFER = 512;
    public static final int FP_FLAGS_SMOOTH_FIRST = 64;
    public static final int FP_FLAGS_TOUCH_SKIP_ENABLE = 4096;
    public static final int FP_FLAGS_USE_APP_VSYNC = 128;
    public static final boolean FRAME_PACING_SUPPORTED;
    public static final int MAX_ADJUSTER_PRIORITY = 100;
    public static final int MIN_ADJUSTER_PRIORITY = -100;
    public static final int POWER_PRIORITY = 90000;
    public static final String POWER_SCENE = "Power";
    public static final int PRIORITY_APP_REQUEST_DEFAULT = 0;
    public static final int PRIORITY_APP_REQUEST_FOR_APP_SET_FRAMERATE = 20;
    public static final int PRIORITY_APP_REQUEST_FOR_BENCH_MARK = 5;
    public static final int PRIORITY_APP_REQUEST_FOR_GAME_SDK = 40;
    public static final int PRIORITY_APP_REQUEST_FOR_VIDEO_CALL = 50;
    public static final int PRIORITY_APP_REQUEST_FOR_VIDEO_PLAY = 30;
    public static final int PRIORITY_APP_REQUEST_FOR_WINDOW_PREFERRED = 10;
    public static final int PRIORITY_FIX_RATE_FOR_SCREEN_RECORDER = 0;
    public static final int PRIORITY_POWER_FOR_THERMAL = 50;
    public static final int SETTING_MAX_FPS = 500;
    public static final int SETTING_MIN_FPS = -500;
    public static final int STATE_FGACTIVITY = 1;
    public static final int STATE_FOCUS = 1024;
    public static final int STATE_NONE = 0;
    public static final int STATE_VISIBLE = 8;
    private static int sIsV2;
    private static VivoFrameRateRequest sLastVivoFrameRateRequest;
    private static final boolean sSupported;
    private static final int MY_PID = Process.myPid();
    private static final Object HANDLE_LOCK = new Object();
    private static long sNextHandle = 0;
    public static final int VERSION = SystemProperties.getInt("debug.rms.refresh_rate_adjuster_version", 0);

    static {
        boolean z = false;
        FRAME_PACING_SUPPORTED = VERSION >= 220903;
        if (SystemProperties.getBoolean("persist.sys.vivo.refresh_rate_adjuster", true) && SystemProperties.getBoolean("persist.sys.vivo.refresh_rate_manager", true)) {
            z = true;
        }
        sSupported = z;
        sIsV2 = -1;
    }

    public static long acquire(String sceneName, String reason, int reqDisplay, int reqResolution, int reqFps, int reqDFps, int reqConfigBits, int reqStates, int priority, int duration, int client, int flags, int arg1, int arg2) {
        if (isV2Supported()) {
            return RmsManager.acquireRefreshRateV2(nextHandle(), sceneName, reason, reqDisplay, reqResolution, reqFps, reqDFps, reqConfigBits, reqStates, priority, duration, MY_PID, client, flags, arg1, arg2);
        }
        int extra = 0;
        int reqDFps2 = reqDFps & 255;
        int reqConfigBits2 = reqConfigBits & 255;
        int reqStates2 = reqStates & FP_ARG2_FLAGS_MASK;
        boolean dfps = (flags & 4) != 0;
        if ((flags & 2) != 0) {
            extra = 0 | 1;
        }
        if ((flags & 1) != 0) {
            extra |= 8;
        }
        if ((flags & 8) != 0) {
            extra |= 16;
        }
        if (reqConfigBits2 > 0) {
            extra = extra | (reqConfigBits2 << 8) | 4;
        }
        if (reqDFps2 >= reqFps) {
            reqDFps2 = 0;
        }
        if (reqDFps2 > 0) {
            extra = extra | (reqDFps2 << 16) | 2;
        }
        return RmsManager.acquireRefreshRate(nextHandle(), sceneName, reason, reqFps, priority, duration, MY_PID, client, reqStates2, dfps, extra);
    }

    public static boolean release(long handle) {
        if (handle <= 0) {
            return true;
        }
        return RmsManager.releaseRefreshRate(MY_PID, handle);
    }

    public static boolean createScene(String name, int priority, boolean powerFirst) {
        return RmsManager.createRefreshRateScene(name, priority, powerFirst);
    }

    public static void setDisplayConfigBits(int configBits, int configMasks) {
        RmsManager.setDisplayConfigBits(configBits, configMasks);
    }

    public static final float getRefreshRate() {
        return RmsManager.getRefreshRate();
    }

    public static final int getFixedRefreshRateConfigBits(int fps) {
        return RmsManager.getFixedRefreshRateConfigBits(fps);
    }

    public static boolean isV2Supported() {
        if (sIsV2 == -1) {
            sIsV2 = RmsManager.isV2Supported() ? 1 : 0;
        }
        return sIsV2 == 1;
    }

    public static int setVivoFrameRate(Choreographer choreographer, int frameRate, Surface surface, String reason, int flags) {
        if (!VspaManager.getInstance().isVivoFramerateEnable()) {
            return -1;
        }
        sLastVivoFrameRateRequest = new VivoFrameRateRequest(frameRate, surface, reason, flags);
        if (VspaManager.getInstance().isPromotionEnabled()) {
            if (Choreographer.getInstance() != choreographer) {
                return -1;
            }
            PromotionManager.getInstance().setVivoFrameRate(frameRate, reason);
            return 1;
        }
        return RmsManager.setVivoFrameRate(MY_PID, frameRate, reason, flags);
    }

    public static void setVivoFrameRate() {
        if (!VspaManager.getInstance().isVivoFramerateEnable() || sLastVivoFrameRateRequest == null) {
            return;
        }
        VLog.d("VivoVsyncRateManager", "setVivoFrameRate Promotion " + VspaManager.getInstance().isPromotionEnabled() + " frameRate=" + sLastVivoFrameRateRequest.framerate + ", reason =" + sLastVivoFrameRateRequest.reason + ", flags=" + sLastVivoFrameRateRequest.flags);
        if (VspaManager.getInstance().isPromotionEnabled()) {
            PromotionManager.getInstance().setVivoFrameRate(sLastVivoFrameRateRequest.framerate, sLastVivoFrameRateRequest.reason);
            RmsManager.setVivoFrameRate(MY_PID, 0, "null", 0);
        } else {
            RmsManager.setVivoFrameRate(MY_PID, sLastVivoFrameRateRequest.framerate, sLastVivoFrameRateRequest.reason, sLastVivoFrameRateRequest.flags);
        }
    }

    public static boolean isFeatureSupported() {
        return sSupported;
    }

    private static long nextHandle() {
        long j;
        synchronized (HANDLE_LOCK) {
            j = sNextHandle + 1;
            sNextHandle = j;
        }
        return j;
    }

    public static int buildFramePacingFlagsArg(int flags, int masks) {
        return (65535 & flags) | (masks << 16);
    }

    public static int buildFramePacingFpsArg(int appFps, int limitFps) {
        return (appFps & 255) | (limitFps << 8);
    }

    private static class RmsManager {
        private static final int ACQUIRE_REFRESH_RATE = 23;
        private static final int ACQUIRE_REFRESH_RATE_V2 = 31;
        private static final int CREATE_REFRESH_RATE_SCENE = 25;
        private static final int FIX_REFRESH_RATE_CONFIG_BITS = 32;
        private static final int GET_ACTIVE_REFRESH_RATE = 26;
        private static final int RELEASE_REFRESH_RATE = 24;
        private static final String SERVICE_NAME = "rms";
        private static final int SET_DISPLAY_CONFIG_BITS = 30;
        private static final int SET_VIVO_FRAMERATE = 33;
        private static final String TAG = "RmsManager";
        private static IBinder gRMS;

        private RmsManager() {
        }

        private static IBinder getDefault() {
            if (gRMS != null) {
                return gRMS;
            }
            synchronized (RmsManager.class) {
                if (gRMS == null) {
                    gRMS = ServiceManager.checkService(SERVICE_NAME);
                }
            }
            return gRMS;
        }

        public static long acquireRefreshRate(long handle, String sceneName, String reason, int fps, int priority, int duration, int caller, int client, int states, boolean dfps, int extra) throws Throwable {
            if (getDefault() == null) {
                return -1L;
            }
            Parcel data = Parcel.obtain();
            try {
                data.writeLong(handle);
                try {
                    data.writeString(sceneName);
                    try {
                        data.writeString(reason);
                    } catch (Exception e) {
                        e = e;
                        Log.e(TAG, "acquireRefreshRate failed: " + e);
                        data.recycle();
                        return -1L;
                    } catch (Throwable th) {
                        th = th;
                        data.recycle();
                        throw th;
                    }
                } catch (Exception e2) {
                    e = e2;
                    Log.e(TAG, "acquireRefreshRate failed: " + e);
                    data.recycle();
                    return -1L;
                } catch (Throwable th2) {
                    th = th2;
                    data.recycle();
                    throw th;
                }
            } catch (Exception e3) {
                e = e3;
            } catch (Throwable th3) {
                th = th3;
            }
            try {
                data.writeInt(fps);
                try {
                    data.writeInt(priority);
                } catch (Exception e4) {
                    e = e4;
                    Log.e(TAG, "acquireRefreshRate failed: " + e);
                    data.recycle();
                    return -1L;
                } catch (Throwable th4) {
                    th = th4;
                    data.recycle();
                    throw th;
                }
            } catch (Exception e5) {
                e = e5;
                Log.e(TAG, "acquireRefreshRate failed: " + e);
                data.recycle();
                return -1L;
            } catch (Throwable th5) {
                th = th5;
                data.recycle();
                throw th;
            }
            try {
                data.writeInt(duration);
                try {
                    data.writeInt(caller);
                } catch (Exception e6) {
                    e = e6;
                    Log.e(TAG, "acquireRefreshRate failed: " + e);
                    data.recycle();
                    return -1L;
                } catch (Throwable th6) {
                    th = th6;
                    data.recycle();
                    throw th;
                }
                try {
                    data.writeInt(client);
                    try {
                        data.writeInt(states);
                        data.writeInt(dfps ? 1 : 0);
                    } catch (Exception e7) {
                        e = e7;
                        Log.e(TAG, "acquireRefreshRate failed: " + e);
                        data.recycle();
                        return -1L;
                    } catch (Throwable th7) {
                        th = th7;
                        data.recycle();
                        throw th;
                    }
                } catch (Exception e8) {
                    e = e8;
                    Log.e(TAG, "acquireRefreshRate failed: " + e);
                    data.recycle();
                    return -1L;
                } catch (Throwable th8) {
                    th = th8;
                    data.recycle();
                    throw th;
                }
            } catch (Exception e9) {
                e = e9;
                Log.e(TAG, "acquireRefreshRate failed: " + e);
                data.recycle();
                return -1L;
            } catch (Throwable th9) {
                th = th9;
                data.recycle();
                throw th;
            }
            try {
                try {
                    data.writeInt(extra);
                    gRMS.transact(23, data, null, 1);
                    data.recycle();
                    return handle;
                } catch (Throwable th10) {
                    th = th10;
                    data.recycle();
                    throw th;
                }
            } catch (Exception e10) {
                e = e10;
                Log.e(TAG, "acquireRefreshRate failed: " + e);
                data.recycle();
                return -1L;
            }
        }

        public static long acquireRefreshRateV2(long handle, String sceneName, String reason, int reqDisplay, int reqResolution, int reqFps, int reqDFps, int reqConfigBits, int reqStates, int priority, int duration, int caller, int client, int flags, int arg1, int arg2) throws Throwable {
            if (getDefault() == null) {
                return -1L;
            }
            Parcel data = Parcel.obtain();
            try {
                data.writeLong(handle);
                data.writeString(sceneName);
            } catch (Exception e) {
                e = e;
            } catch (Throwable th) {
                th = th;
            }
            try {
                data.writeString(reason);
            } catch (Exception e2) {
                e = e2;
                Log.e(TAG, "acquireRefreshRateV2 failed: " + e);
                data.recycle();
                return -1L;
            } catch (Throwable th2) {
                th = th2;
                data.recycle();
                throw th;
            }
            try {
                data.writeInt(reqDisplay);
            } catch (Exception e3) {
                e = e3;
                Log.e(TAG, "acquireRefreshRateV2 failed: " + e);
                data.recycle();
                return -1L;
            } catch (Throwable th3) {
                th = th3;
                data.recycle();
                throw th;
            }
            try {
                data.writeInt(reqResolution);
                try {
                    data.writeInt(reqFps);
                    try {
                        data.writeInt(reqDFps);
                    } catch (Exception e4) {
                        e = e4;
                        Log.e(TAG, "acquireRefreshRateV2 failed: " + e);
                        data.recycle();
                        return -1L;
                    } catch (Throwable th4) {
                        th = th4;
                        data.recycle();
                        throw th;
                    }
                } catch (Exception e5) {
                    e = e5;
                    Log.e(TAG, "acquireRefreshRateV2 failed: " + e);
                    data.recycle();
                    return -1L;
                } catch (Throwable th5) {
                    th = th5;
                    data.recycle();
                    throw th;
                }
                try {
                    data.writeInt(reqConfigBits);
                    try {
                        data.writeInt(reqStates);
                    } catch (Exception e6) {
                        e = e6;
                        Log.e(TAG, "acquireRefreshRateV2 failed: " + e);
                        data.recycle();
                        return -1L;
                    } catch (Throwable th6) {
                        th = th6;
                        data.recycle();
                        throw th;
                    }
                } catch (Exception e7) {
                    e = e7;
                    Log.e(TAG, "acquireRefreshRateV2 failed: " + e);
                    data.recycle();
                    return -1L;
                } catch (Throwable th7) {
                    th = th7;
                    data.recycle();
                    throw th;
                }
            } catch (Exception e8) {
                e = e8;
                Log.e(TAG, "acquireRefreshRateV2 failed: " + e);
                data.recycle();
                return -1L;
            } catch (Throwable th8) {
                th = th8;
                data.recycle();
                throw th;
            }
            try {
                data.writeInt(priority);
            } catch (Exception e9) {
                e = e9;
                Log.e(TAG, "acquireRefreshRateV2 failed: " + e);
                data.recycle();
                return -1L;
            } catch (Throwable th9) {
                th = th9;
                data.recycle();
                throw th;
            }
            try {
                try {
                    data.writeInt(duration);
                    data.writeInt(caller);
                    data.writeInt(client);
                    data.writeInt(flags);
                    data.writeInt(arg1);
                    data.writeInt(arg2);
                    gRMS.transact(31, data, null, 1);
                    data.recycle();
                    return handle;
                } catch (Throwable th10) {
                    th = th10;
                    data.recycle();
                    throw th;
                }
            } catch (Exception e10) {
                e = e10;
                Log.e(TAG, "acquireRefreshRateV2 failed: " + e);
                data.recycle();
                return -1L;
            }
        }

        public static boolean releaseRefreshRate(int caller, long handle) {
            if (getDefault() == null) {
                return false;
            }
            Parcel data = Parcel.obtain();
            try {
                data.writeInt(caller);
                data.writeLong(handle);
                gRMS.transact(24, data, null, 1);
                return true;
            } catch (Exception e) {
                Log.e(TAG, "releaseRefreshRate failed: " + e);
                return false;
            } finally {
                data.recycle();
            }
        }

        public static boolean createRefreshRateScene(String name, int priority, boolean powerFirst) {
            if (getDefault() == null) {
                return false;
            }
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                data.writeString(name);
                data.writeInt(priority);
                data.writeInt(powerFirst ? 1 : 0);
                if (!gRMS.transact(25, data, reply, 0)) {
                    return false;
                }
                reply.readException();
                return reply.readInt() == 1;
            } catch (Exception e) {
                Log.e(TAG, "createRefreshRateScene failed: " + e);
                return false;
            } finally {
                data.recycle();
                reply.recycle();
            }
        }

        public static float getRefreshRate() {
            if (getDefault() == null) {
                return 0.0f;
            }
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                if (!gRMS.transact(26, data, reply, 0)) {
                    return 0.0f;
                }
                reply.readException();
                return reply.readFloat();
            } catch (Exception e) {
                Log.e(TAG, "createRefreshRateScene failed: " + e);
                return 0.0f;
            } finally {
                data.recycle();
                reply.recycle();
            }
        }

        public static int getFixedRefreshRateConfigBits(int fps) {
            if (getDefault() == null) {
                return 0;
            }
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                data.writeInt(fps);
                if (!gRMS.transact(32, data, reply, 0)) {
                    return 0;
                }
                reply.readException();
                return reply.readInt();
            } catch (RemoteException e) {
                e.printStackTrace();
                return 0;
            } finally {
                data.recycle();
            }
        }

        public static boolean isV2Supported() {
            if (getDefault() == null) {
                return false;
            }
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                if (!gRMS.transact(31, data, reply, 0)) {
                    return false;
                }
                data.recycle();
                reply.recycle();
                return true;
            } catch (Exception e) {
                Log.e(TAG, "createRefreshRateScene failed: " + e);
                return false;
            } finally {
                data.recycle();
                reply.recycle();
            }
        }

        public static void setDisplayConfigBits(int bits, int mask) {
            if (getDefault() == null) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                try {
                    data.writeInt(RefreshRateRequester.MY_PID);
                    data.writeInt(bits);
                    data.writeInt(mask);
                    gRMS.transact(30, data, null, 1);
                } catch (Exception e) {
                    Log.e(TAG, "createRefreshRateScene failed: " + e);
                }
            } finally {
                data.recycle();
            }
        }

        public static int setVivoFrameRate(int pid, int frameRate, String reason, int flags) {
            if (getDefault() == null) {
                return -1;
            }
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            int result = -1;
            try {
                try {
                    data.writeInt(pid);
                    data.writeInt(frameRate);
                    data.writeString(reason);
                    data.writeInt(flags);
                    gRMS.transact(33, data, reply, 1);
                    result = reply.readInt();
                } catch (Exception e) {
                    Log.e(TAG, "setvivoframerate failed: " + e);
                }
                return result;
            } finally {
                data.recycle();
                reply.recycle();
            }
        }
    }

    private static class VivoFrameRateRequest {
        public int flags;
        public int framerate;
        public String reason;
        public Surface surface;

        public VivoFrameRateRequest(int frameRate, Surface surface, String reason, int flags) {
            this.surface = null;
            this.framerate = frameRate;
            this.surface = surface;
            this.reason = reason;
            this.flags = flags;
        }
    }
}
