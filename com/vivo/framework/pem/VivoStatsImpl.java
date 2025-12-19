package com.vivo.framework.pem;

import android.content.Context;
import android.os.Handler;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.os.SystemProperties;
import com.android.internal.app.IBatteryStats;
import com.android.internal.display.BrightnessSynchronizer;
import com.android.internal.os.IVivoStats;
import com.vivo.common.utils.VLog;
import com.vivo.framework.pem.VivoStats;
import com.vivo.sensor.implement.SensorConfig;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import vivo.app.VivoFrameworkFactory;
import vivo.app.pem.AbsVivoEventManager;

/* loaded from: classes.dex */
public class VivoStatsImpl implements IVivoStats {
    private static final int MSG_BRIGHTNESS = 2;
    public static final int MSG_MAX = 60;
    public static final String TAG = "VivoStats";
    private static VivoStatsImpl _instance;
    public static boolean DEBUG = true;
    public static Handler mHandler = null;
    public static final boolean[] run = new boolean[60];
    private static int mInstancePri = -1;
    private static boolean mArdRPem = SystemProperties.get("persist.vivo.ArdR_Pem", "no").equals("yes");
    private static int mUid = -1;
    private static String mPkgName = null;
    private static HashMap<IVivoStats.NoteDrawInfo, IVivoStats.NoteDrawInfo> mDrawMap = new HashMap<>();
    private static final IBatteryStats mBatteryStats = IBatteryStats.Stub.asInterface(ServiceManager.getService("batterystats"));
    private AbsVivoEventManager mVivoEventManager = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoEventManager((Context) null);
    private final ConcurrentHashMap<Long, SurfaceSizeHolder> mSurfaceMap = new ConcurrentHashMap<>();
    private final Object mOperationLock = new Object();
    private boolean mEnableWallpaperEnterAnimator = true;
    private final Runnable mNoteRun = new Runnable() { // from class: com.vivo.framework.pem.VivoStatsImpl.1
        @Override // java.lang.Runnable
        public void run() {
            if (VivoStatsImpl.mDrawMap.isEmpty()) {
                return;
            }
            VivoStatsImpl.mHandler.postDelayed(this, 30000L);
            long curTime = SystemClock.elapsedRealtime();
            StringBuilder ctx = new StringBuilder("draw=");
            synchronized (VivoStatsImpl.mDrawMap) {
                for (IVivoStats.NoteDrawInfo info : VivoStatsImpl.mDrawMap.values()) {
                    if (info.mDrawCnt > 0) {
                        ctx.append(info.mDrawCnt).append("+").append(info.mTime).append("+").append(info.mTag).append(";");
                    }
                    info.mDrawCnt = 0;
                    info.mTime = curTime;
                }
            }
            if (ctx.length() > 6) {
                ctx.deleteCharAt(ctx.length() - 1);
                ctx.append(",uid=").append(VivoStatsImpl.mUid).append(",pkg=").append(VivoStatsImpl.mPkgName);
                if (VivoStatsImpl.this.mVivoEventManager != null) {
                    VivoStatsImpl.this.mVivoEventManager.noteEvent("POWER_ID_DRAW_CNT", ctx.toString());
                }
            }
        }
    };

    private static class SurfaceSizeHolder {
        int height;
        int pid;
        int width;

        SurfaceSizeHolder(int inWidth, int inHeight, int inPid) {
            this.width = inWidth;
            this.height = inHeight;
            this.pid = inPid;
        }

        void replaceSize(int outWidth, int outHeight) {
            this.width = outWidth;
            this.height = outHeight;
        }

        public int getPid() {
            return this.pid;
        }
    }

    public static VivoStatsImpl getInstance() {
        if (_instance == null) {
            _instance = new VivoStatsImpl(0);
            mUid = Process.myUid();
        }
        return _instance;
    }

    public VivoStatsImpl(int curPri) {
        if (curPri > mInstancePri) {
            VLog.v(TAG, "VivoStats instance, mInstancePri = " + mInstancePri + ", curPri = " + curPri);
            _instance = this;
            mInstancePri = curPri;
        }
    }

    public int note(int what, int arg1, int arg2) {
        if (what < 60) {
            if (run[what]) {
                mHandler.sendMessage(mHandler.obtainMessage(what, arg1, arg2));
            }
            if (DEBUG) {
                VLog.v(TAG, "note what = " + what + ", arg1 = " + arg1 + ", arg2 = " + arg2);
                return 0;
            }
            return 0;
        }
        return VivoStats.getInstance().noteInner(what, arg1, arg2);
    }

    public int note(int what, int arg1, long arg2) {
        if (what < 60) {
            if (run[what]) {
                mHandler.sendMessage(mHandler.obtainMessage(what, arg1, 0, Long.valueOf(arg2)));
            }
            if (DEBUG) {
                VLog.v(TAG, "note what = " + what + ", arg1 = " + arg1 + ", arg2 = " + arg2);
            }
            return 0;
        }
        return VivoStats.getInstance().noteInner(what, arg1, arg2);
    }

    public void noteBatteryState(int plugType, int level) {
        if (VivoStats.mPlugType != plugType) {
            VivoStats.mPlugType = plugType;
            if (run[9]) {
                mHandler.sendMessage(mHandler.obtainMessage(9, plugType, level));
            }
            if (DEBUG) {
                VLog.v(TAG, "noteBatteryState plugType = " + plugType + ", level = " + level);
            }
        }
        if (VivoStats.mLevel != level) {
            VivoStats.mLevel = level;
            if (run[10]) {
                mHandler.sendMessage(mHandler.obtainMessage(10, plugType, level));
            }
            if (DEBUG) {
                VLog.v(TAG, "noteBatteryState plugType = " + plugType + ", level = " + level);
            }
        }
    }

    public void noteScreenBrightness(int br) {
        int brightness;
        if (mArdRPem) {
            brightness = SensorConfig.algoMap255(BrightnessSynchronizer.brightnessIntToFloat(br));
        } else {
            brightness = br;
        }
        if (DEBUG) {
            VLog.v(TAG, "noteScreenBrightness google br = " + br + "; pem br = " + brightness + "; pie br = " + ((int) SensorConfig.br255ToNit(brightness)));
        }
        String content = "brightness=" + brightness + ",nit=" + ((int) SensorConfig.br255ToNit(brightness));
        if (this.mVivoEventManager != null) {
            this.mVivoEventManager.noteEvent("POWER_ID_BRIGHTNESS", content);
        }
        if (run[2]) {
            mHandler.sendMessage(mHandler.obtainMessage(2, brightness, 0));
        }
        VivoStats.mBrightness = brightness;
    }

    public void noteWhich(int which, int arg1, int arg2, String name) {
        if (DEBUG) {
            VLog.v(TAG, "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", name = " + name);
        }
        if (run[which]) {
            mHandler.post(new VivoStats.WhichMsgRun(which, arg1, arg2, name));
        }
    }

    public void noteWhich(int which, int arg1, int arg2, String str1, String str2) {
        if (DEBUG) {
            VLog.v(TAG, "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", str1 = " + str1 + ", str2 = " + str2);
        }
        if (run[which]) {
            mHandler.post(new VivoStats.WhichMsgRunTwo(which, arg1, arg2, str1, str2));
        }
    }

    public int noteWhich(int which, int arg1, int arg2, int arg3) {
        if (DEBUG) {
            VLog.v(TAG, "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3);
        }
        if (which == 16) {
            String content1 = "uid=" + arg2 + ",start=" + arg1;
            if (this.mVivoEventManager != null) {
                this.mVivoEventManager.noteEvent("POWER_ID_RECORD_STATE", content1);
            }
        }
        if (run[which]) {
            mHandler.post(new VivoStats.WhichMsgRunThree(which, arg1, arg2, arg3));
            return 123;
        }
        return 123;
    }

    public void noteWhich(int which, int arg1, int arg2, int arg3, String name) {
        if (DEBUG) {
            VLog.v(TAG, "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3 + ", name = " + name);
        }
        if (run[which]) {
            mHandler.post(new VivoStats.WhichMsgRunThreeInt(which, arg1, arg2, arg3, name));
        }
    }

    public void noteWhich(int which, int arg1, int arg2, int arg3, String str1, String str2) {
        if (DEBUG) {
            VLog.v(TAG, "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3 + ", str1 = " + str1 + ", str2 = " + str2);
        }
        if (run[which]) {
            mHandler.post(new VivoStats.WhichMsgRunThreeIntTwo(which, arg1, arg2, arg3, str1, str2));
        }
    }

    public void noteWhich(int which, int arg1, int arg2, int arg3, long arg4, String name) {
        if (DEBUG) {
            VLog.v(TAG, "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3 + ", name = " + name);
        }
        if (run[which]) {
            mHandler.post(new VivoStats.WhichMsgRunFourIntOneLong(which, arg1, arg2, arg3, arg4, name));
        }
        if (which == 49) {
            String content = obtainEvent("pkgName=" + name, "pid=" + arg3, "surfaceID=" + arg4);
            String content2 = arg2 == -1 ? obtainEvent(content, "state=" + arg1) : obtainEvent(content, "width=" + arg1, "heigth=" + arg2);
            if (this.mVivoEventManager != null) {
                this.mVivoEventManager.noteEvent("POWER_ID_VIDEO_SURFACE_CHANGED", content2);
            }
        }
    }

    private String obtainEvent(String... args) {
        StringBuilder sb = new StringBuilder();
        int length = args.length;
        for (int i = 0; i < length; i++) {
            sb.append(args[i]);
            if (i < length - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

    public void noteWhich(int which, int arg1, int arg2, int arg3, int arg4, int arg5) {
        if (DEBUG) {
            VLog.v(TAG, "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3 + ", arg4 = " + arg4 + ", arg5 = " + arg5);
        }
        if (run[which]) {
            mHandler.post(new VivoStats.WhichMsgRunFiveInt(which, arg1, arg2, arg3, arg4, arg5));
        }
    }

    public void noteWhich(int which, int facing, int isVideo, int isOpen, String packageName, int previewWidth, int previewHeight, int fps) {
        if (DEBUG) {
            VLog.v(TAG, "noteWhich " + which + ", facing = " + facing + ", isVideo = " + isVideo + ", isOpen = " + isOpen + ", packageName = " + packageName + ", previewWidth = " + previewWidth + ", previewHeight = " + previewHeight + ", fps = " + fps);
        }
        if (run[which]) {
            mHandler.post(new VivoStats.WhichMsgRunCamera(which, facing, isVideo, isOpen, packageName, previewWidth, previewHeight, fps));
        }
    }

    public HashMap<String, Double> getPowerProfileResId(HashMap<String, Double> powerItemMap, String key, double value) {
        powerItemMap.put(key, Double.valueOf(value));
        return powerItemMap;
    }

    public static void noteSurfaceStats(int what, int arg1, int arg2, int arg3, long arg4, String name) {
        if (mBatteryStats != null) {
            try {
                if (DEBUG) {
                    try {
                        try {
                        } catch (RemoteException e) {
                            e = e;
                            VLog.e(TAG, "noteSurfaceStats failed: ", e);
                            return;
                        }
                        try {
                        } catch (RemoteException e2) {
                            e = e2;
                            VLog.e(TAG, "noteSurfaceStats failed: ", e);
                            return;
                        }
                    } catch (RemoteException e3) {
                        e = e3;
                    }
                    try {
                    } catch (RemoteException e4) {
                        e = e4;
                        VLog.e(TAG, "noteSurfaceStats failed: ", e);
                        return;
                    }
                    try {
                        try {
                            try {
                                VLog.d(TAG, "noteSurfaceStats, what = " + what + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3 + ", arg4 = " + arg4 + ", name = " + name);
                            } catch (RemoteException e5) {
                                e = e5;
                                VLog.e(TAG, "noteSurfaceStats failed: ", e);
                                return;
                            }
                        } catch (RemoteException e6) {
                            e = e6;
                            VLog.e(TAG, "noteSurfaceStats failed: ", e);
                            return;
                        }
                    } catch (RemoteException e7) {
                        e = e7;
                        VLog.e(TAG, "noteSurfaceStats failed: ", e);
                        return;
                    }
                }
                mBatteryStats.noteVideoSurfaceChanged(what, arg1, arg2, arg3, arg4, name);
            } catch (RemoteException e8) {
                e = e8;
            }
        }
    }

    public void updateSurfaceByCreated(Context context, long surfaceId, int pid) {
        synchronized (this.mOperationLock) {
            if (context == null) {
                return;
            }
            if (DEBUG) {
                VLog.v(TAG, "updateSurfaceByCreated pkgName : " + context.getPackageName() + ", surfaceId : " + surfaceId);
            }
            this.mSurfaceMap.put(Long.valueOf(surfaceId), new SurfaceSizeHolder(0, 0, pid));
        }
    }

    public void updateSurfaceByChanged(Context context, int surfaceWidth, int surfaceHeight, long surfaceId) {
        synchronized (this.mOperationLock) {
            if (context == null) {
                return;
            }
            String pkgName = context.getPackageName();
            if (DEBUG) {
                VLog.v(TAG, "updateSurfaceByChanged pkgName : " + pkgName + ", surfaceWidth : " + surfaceWidth + ", surfaceHeight: " + surfaceHeight + ", surfaceId : " + surfaceId);
            }
            SurfaceSizeHolder holder = this.mSurfaceMap.get(Long.valueOf(surfaceId));
            if (holder != null) {
                holder.replaceSize(surfaceWidth, surfaceHeight);
                noteSurfaceStats(49, surfaceWidth, surfaceHeight, holder.getPid(), surfaceId, pkgName);
            } else if (DEBUG) {
                VLog.e(TAG, "holder is null so no need to noteStats changed, surfaceMap size : " + this.mSurfaceMap.size());
            }
        }
    }

    public void updateSurfaceByDestroyedOrInVisible(Context context, long surfaceId, int state) {
        synchronized (this.mOperationLock) {
            if (context == null) {
                return;
            }
            if (DEBUG) {
                VLog.v(TAG, "updateSurfaceByDestroyed pkg: " + context.getPackageName() + ", surfaceId : " + surfaceId);
            }
            SurfaceSizeHolder holder = this.mSurfaceMap.get(Long.valueOf(surfaceId));
            if (holder != null) {
                noteSurfaceStats(49, state, -1, holder.getPid(), surfaceId, context.getPackageName());
                if (state == -1) {
                    this.mSurfaceMap.remove(Long.valueOf(surfaceId));
                }
                if (DEBUG) {
                    VLog.v(TAG, "surfaceMap size : " + this.mSurfaceMap.size());
                }
            } else if (DEBUG) {
                VLog.e(TAG, "holder is null so no need to noteStats destroy, surfaceMap size : " + this.mSurfaceMap.size());
            }
        }
    }

    public void releaseSurface(long surfaceId) {
        synchronized (this.mOperationLock) {
            SurfaceSizeHolder holder = this.mSurfaceMap.get(Long.valueOf(surfaceId));
            if (holder != null) {
                this.mSurfaceMap.remove(Long.valueOf(surfaceId));
                if (DEBUG) {
                    VLog.v(TAG, "release surface, id = " + surfaceId);
                }
            } else if (DEBUG) {
                VLog.e(TAG, "holder is null so no need to release surface, surfaceMap size : " + this.mSurfaceMap.size());
            }
        }
    }

    public void setWallpaperEnterAnimatorEnable(boolean enable) {
        this.mEnableWallpaperEnterAnimator = enable;
    }

    public boolean getWallpaperEnterAnimatorEnable() {
        return this.mEnableWallpaperEnterAnimator;
    }

    public void initDrawVisible(String pkgName, IVivoStats.NoteDrawInfo info) {
        if (mPkgName == null) {
            mPkgName = pkgName;
            if (mHandler == null) {
                mHandler = new Handler();
            }
        }
        noteDrawVisible(info, true);
    }

    public void noteDrawVisible(IVivoStats.NoteDrawInfo info, boolean visible) {
        if (visible) {
            info.mDrawCnt = 0;
            info.mTime = SystemClock.elapsedRealtime();
            if (mDrawMap.isEmpty() && !mHandler.hasCallbacks(this.mNoteRun)) {
                long delay = (((info.mTime / 30000) + 1) * 30000) - info.mTime;
                if (delay < 1000) {
                    delay += 30000;
                }
                mHandler.postDelayed(this.mNoteRun, delay);
            }
            synchronized (mDrawMap) {
                mDrawMap.put(info, info);
            }
            return;
        }
        synchronized (mDrawMap) {
            mDrawMap.remove(info);
        }
        if (mDrawMap.isEmpty()) {
            mHandler.removeCallbacks(this.mNoteRun);
        }
        if (info.mDrawCnt > 0) {
            String ctx = "uid=" + mUid + ",pkg=" + mPkgName + ",draw=" + info.mDrawCnt + "+" + info.mTime + "+" + info.mTag;
            if (this.mVivoEventManager != null) {
                this.mVivoEventManager.noteEvent("POWER_ID_DRAW_CNT", ctx);
            }
        }
    }
}
