package com.vivo.vspa;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class AppDoFrameFront {
    private static final boolean DEBUG = SystemProperties.getBoolean("persist.sys.debug.do_frame_front", false);
    private static final int MAX_DOFRAME_DURATION = SystemProperties.getInt("persist.sys.debug.do_frame_t", 5000);
    private static final int MSG_DO_FRAME = 0;
    private static final String PORP_SWITCH = "persist.sys.do_frame_front";
    private String mPkgName;
    private boolean mDoFrameAtFront = false;
    private long mCreateTime = 0;
    private boolean mNeedDoFrameFront = false;

    private static class Instance {
        private static final AppDoFrameFront INSTANCE = new AppDoFrameFront();

        private Instance() {
        }
    }

    public static AppDoFrameFront getInstance() {
        return Instance.INSTANCE;
    }

    public void initialize(ApplicationInfo appInfo) {
        if (appInfo != null) {
            this.mPkgName = appInfo.packageName;
            this.mNeedDoFrameFront = VspaManager.getInstance().isNeedDoFrameFront();
            if (DEBUG) {
                VLog.d(VspaManager.TAG, String.format("AppDoFrameFront initialize %s mNeedDoFrameFront=%s", this.mPkgName, String.valueOf(this.mNeedDoFrameFront)));
            }
        }
    }

    public void resumeActivity(Activity activity) {
        if (!this.mNeedDoFrameFront) {
            return;
        }
        if (this.mCreateTime == 0) {
            this.mCreateTime = SystemClock.uptimeMillis();
        }
        if (!isTimeout()) {
            boolean hasPermissionsRequest = activity.hasPermissionsRequest();
            String className = activity.getClass().getName();
            if (!hasPermissionsRequest) {
                this.mDoFrameAtFront = true;
            }
            if (DEBUG) {
                VLog.d(VspaManager.TAG, String.format("AppDoFrameFront resumeActivity=%s hasPermissionsRequest=%s", className, String.valueOf(hasPermissionsRequest)));
            }
        }
    }

    public void initThreadedRenderer(String title) {
        if (this.mNeedDoFrameFront && !isTimeout()) {
            this.mDoFrameAtFront = true;
            if (DEBUG) {
                VLog.d(VspaManager.TAG, String.format("AppDoFrameFront initThreadedRenderer %s", title));
            }
        }
    }

    public boolean doFrameAtFront(Handler handler, Message msg) {
        if (!isDoFrameAtFront()) {
            return false;
        }
        if (DEBUG) {
            VLog.d(VspaManager.TAG, "AppDoFrameFront doFrameAtFront=" + this.mPkgName);
        }
        if (msg != null) {
            handler.sendMessageAtFrontOfQueue(msg);
        } else {
            Message msg2 = handler.obtainMessage(0);
            msg2.setAsynchronous(true);
            handler.sendMessageAtFrontOfQueue(msg2);
        }
        return true;
    }

    private boolean isDoFrameAtFront() {
        if (!this.mDoFrameAtFront) {
            return false;
        }
        this.mDoFrameAtFront = false;
        return SystemProperties.getBoolean(PORP_SWITCH, true);
    }

    private boolean isTimeout() {
        return this.mCreateTime == 0 || SystemClock.uptimeMillis() - this.mCreateTime > ((long) MAX_DOFRAME_DURATION);
    }
}
