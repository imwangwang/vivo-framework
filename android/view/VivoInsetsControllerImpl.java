package android.view;

import android.content.Context;
import android.os.Trace;
import com.vivo.rms.common.RefreshRateRequester;
import vivo.app.VivoFrameworkFactory;
import vivo.app.vperf.AbsVivoPerfManager;

/* loaded from: classes.dex */
public class VivoInsetsControllerImpl implements IVivoInsetsController {
    static final String TAG = "VivoInsetsControllerImpl";
    private String mMethodName = null;
    private AbsVivoPerfManager mPerfAnim;

    public VivoInsetsControllerImpl() {
        this.mPerfAnim = null;
        this.mPerfAnim = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoPerfManager((Context) null);
    }

    public void animationOnReadyBoost(int duration) {
        if (duration <= 0) {
            duration = 1000;
        }
        traceAnimation(duration, true);
        this.mPerfAnim.perfLockAcquireAsync(duration, new int[]{-268172288, 3});
        traceAnimation(duration, false);
    }

    private void traceAnimation(int duration, boolean begin) {
        this.mMethodName = "animationOnReadyBoost duration " + duration;
        if (begin) {
            Trace.asyncTraceBegin(8L, this.mMethodName, 0);
        } else {
            Trace.asyncTraceEnd(8L, this.mMethodName, 0);
            this.mMethodName = null;
        }
    }

    public long onInsetsAnimationStart() {
        long handle = RefreshRateRequester.acquire(RefreshRateRequester.ANIMATION_SCENE, "InsetsController for ActivityInTaskAnimation", -1, 0, 0, 0, 0, 0, 0, 3000, 0, 0, 0, 0);
        traceInsetsControllerAnimation(handle, true);
        return handle;
    }

    public void onInsetsAnimationEnd(long handle) {
        traceInsetsControllerAnimation(handle, false);
        RefreshRateRequester.release(handle);
    }

    private void traceInsetsControllerAnimation(long handle, boolean begin) {
        if (begin) {
            Trace.asyncTraceBegin(8L, "InsetsController_ " + handle, (int) handle);
        } else {
            Trace.asyncTraceEnd(8L, "InsetsController_ " + handle, (int) handle);
        }
    }
}
