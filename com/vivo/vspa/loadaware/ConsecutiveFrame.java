package com.vivo.vspa.loadaware;

import android.util.Log;
import com.vivo.vspa.AppBridgeUtils;
import com.vivo.vspa.VspaManager;

/* loaded from: classes.dex */
public class ConsecutiveFrame {
    private static final int CONSECUTIVE_FRAME = 250;
    private static final String TAG = "ConsecutiveFrame";
    private static final long TWO_FRAME_INTERVAL = 23000000;
    private int mConsecutiveFrame;
    private boolean mConsecutiveFrameStart;
    private long mLastTime;

    private ConsecutiveFrame() {
        this.mConsecutiveFrame = 0;
        this.mLastTime = 0L;
        this.mConsecutiveFrameStart = false;
    }

    private static class ConsecutiveFrameInstance {
        private static final ConsecutiveFrame INSTANCE = new ConsecutiveFrame();

        private ConsecutiveFrameInstance() {
        }
    }

    public static ConsecutiveFrame getInstance() {
        return ConsecutiveFrameInstance.INSTANCE;
    }

    public void notifyConsecutiveFrame(long timestampNanos) {
        if (this.mLastTime != 0) {
            long elapsed = timestampNanos - this.mLastTime;
            this.mConsecutiveFrame = elapsed < TWO_FRAME_INTERVAL ? this.mConsecutiveFrame + 1 : 0;
            this.mConsecutiveFrame = this.mConsecutiveFrame >= CONSECUTIVE_FRAME ? CONSECUTIVE_FRAME : this.mConsecutiveFrame;
        }
        this.mLastTime = timestampNanos;
        if (this.mConsecutiveFrame >= CONSECUTIVE_FRAME && !this.mConsecutiveFrameStart) {
            if (VspaManager.getInstance().isConsecutiveFrame()) {
                AppBridgeUtils.notifyToSystemService(3005, true, null, null, true);
                Log.i("ConsecutiveFrame", "notifyConsecutiveFrameToQoS true");
            }
            this.mConsecutiveFrameStart = true;
            return;
        }
        if (this.mConsecutiveFrame < CONSECUTIVE_FRAME && this.mConsecutiveFrameStart) {
            if (VspaManager.getInstance().isConsecutiveFrame()) {
                AppBridgeUtils.notifyToSystemService(3005, false, null, null, true);
                Log.i("ConsecutiveFrame", "notifyConsecutiveFrameToQoS false");
            }
            this.mConsecutiveFrameStart = false;
        }
    }
}
