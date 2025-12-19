package android.view;

import android.os.Handler;
import android.os.Message;
import android.view.DisplayEventReceiver;
import com.vivo.perf.bigdata.SlideBigData;
import com.vivo.rms.common.RefreshRateRequester;
import com.vivo.vspa.AppDataCollect;
import com.vivo.vspa.VspaManager;
import com.vivo.vspa.loadaware.ConsecutiveFrame;
import com.vivo.vspa.loadaware.LoadWareManager;
import com.vivo.vspa.promotion.MotionTrackingManager;
import com.vivo.vspa.promotion.PromotionManager;

/* loaded from: classes.dex */
public class VivoChoreographerImpl implements IVivoChoreographer {
    private Choreographer mChoreographer;

    public VivoChoreographerImpl(Choreographer choreographer) {
        this.mChoreographer = choreographer;
    }

    public boolean doFrameAtFront(Handler handler, Message msg) {
        return VspaManager.getInstance().doFrameAtFront(handler, msg);
    }

    public void onVSync(long timestampNanos, DisplayEventReceiver.VsyncEventData vsyncData) {
        PromotionManager.getInstance().onVSync(this.mChoreographer, timestampNanos, vsyncData);
        if (Choreographer.getInstance() == this.mChoreographer) {
            LoadWareManager.getInstance().onVSync(timestampNanos, vsyncData);
        }
    }

    public void updateAppVSyncRate(long frameIntervalNanos) {
        if (Choreographer.getInstance() == this.mChoreographer) {
            MotionTrackingManager.markDoFrameEnd(frameIntervalNanos);
            PromotionManager.getInstance().updateNextVSyncRate();
        }
    }

    public void markAnimationsEnd() {
        MotionTrackingManager.updateFrameDuration();
    }

    public void doCallbacksEnd(int callbackType) {
        switch (callbackType) {
            case 0:
                MotionTrackingManager.setMotionEventExecuted();
                break;
        }
    }

    public int setVivoFrameRate(int frameRate, Surface surface, String reason, int flags) {
        return RefreshRateRequester.setVivoFrameRate(this.mChoreographer, frameRate, surface, reason, flags);
    }

    public boolean isPromotionEnabled() {
        return VspaManager.getInstance().isPromotionEnabled();
    }

    public boolean isVivoFramerateEnable() {
        return VspaManager.getInstance().isVivoFramerateEnable();
    }

    public void onDoPreRenderFrameStart(long timestampNanos, DisplayEventReceiver.VsyncEventData vsyncData) {
        if (Choreographer.getInstance() == this.mChoreographer) {
            LoadWareManager.getInstance().onDoPreRenderFrameStart(timestampNanos, vsyncData);
        }
    }

    public void doFrameEnd(long timestampNanos, DisplayEventReceiver.VsyncEventData vsyncData) {
        if (Choreographer.getInstance() == this.mChoreographer) {
            LoadWareManager.getInstance().doFrameEnd(timestampNanos, vsyncData);
            SlideBigData.getInstance().doFrameEnd(timestampNanos, vsyncData);
            ConsecutiveFrame.getInstance().notifyConsecutiveFrame(timestampNanos);
        }
    }

    public void doFrame(boolean begin) {
        AppDataCollect.getInstance().doFrame(begin);
    }
}
