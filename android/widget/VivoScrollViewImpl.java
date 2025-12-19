package android.widget;

import android.app.ActivityManager;
import android.content.Context;
import android.view.ViewRootImpl;
import com.vivo.framework.vperf.VivoScrollOptimizer;
import com.vivo.vspa.VspaManager;
import com.vivo.vspa.promotion.MotionTrackingManager;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import vivo.app.VivoFrameworkFactory;
import vivo.app.vperf.AbsVivoPerfManager;

/* loaded from: classes.dex */
public class VivoScrollViewImpl implements IVivoScrollView {
    private static final String TAG = "VivoScrollViewImpl";
    private static AbsVivoPerfManager mPerf = null;
    private final WeakReference<ViewRootImpl> mViewRootImpl;

    public VivoScrollViewImpl(Context context) {
        this.mViewRootImpl = new WeakReference<>(getViewRootImpl(context));
        if (mPerf == null) {
            mPerf = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoPerfManager((Context) null);
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:10:0x0019, code lost:
    
        if (r3 == null) goto L13;
     */
    /* JADX WARN: Code restructure failed: missing block: B:11:0x001b, code lost:
    
        r0 = r3.getViewRootImpl();
     */
    /* JADX WARN: Code restructure failed: missing block: B:12:0x001f, code lost:
    
        return r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:13:0x0020, code lost:
    
        return null;
     */
    /* JADX WARN: Code restructure failed: missing block: B:7:0x000a, code lost:
    
        r1 = (android.app.Activity) r4;
        r2 = r1.getWindow();
     */
    /* JADX WARN: Code restructure failed: missing block: B:8:0x0013, code lost:
    
        if ((r2 instanceof com.android.internal.policy.PhoneWindow) == false) goto L13;
     */
    /* JADX WARN: Code restructure failed: missing block: B:9:0x0015, code lost:
    
        r3 = r2.peekDecorView();
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static android.view.ViewRootImpl getViewRootImpl(android.content.Context r4) {
        /*
        L1:
            r0 = 0
            boolean r1 = r4 instanceof android.content.ContextWrapper     // Catch: java.lang.Exception -> L2b
            if (r1 == 0) goto L2a
            boolean r1 = r4 instanceof android.app.Activity     // Catch: java.lang.Exception -> L2b
            if (r1 == 0) goto L21
            r1 = r4
            android.app.Activity r1 = (android.app.Activity) r1     // Catch: java.lang.Exception -> L2b
            android.view.Window r2 = r1.getWindow()     // Catch: java.lang.Exception -> L2b
            boolean r3 = r2 instanceof com.android.internal.policy.PhoneWindow     // Catch: java.lang.Exception -> L2b
            if (r3 == 0) goto L20
            android.view.View r3 = r2.peekDecorView()     // Catch: java.lang.Exception -> L2b
            if (r3 == 0) goto L20
            android.view.ViewRootImpl r0 = r3.getViewRootImpl()     // Catch: java.lang.Exception -> L2b
            return r0
        L20:
            return r0
        L21:
            r1 = r4
            android.content.ContextWrapper r1 = (android.content.ContextWrapper) r1     // Catch: java.lang.Exception -> L2b
            android.content.Context r0 = r1.getBaseContext()     // Catch: java.lang.Exception -> L2b
            r4 = r0
            goto L1
        L2a:
            goto L44
        L2b:
            r1 = move-exception
            java.lang.StringBuilder r2 = new java.lang.StringBuilder
            r2.<init>()
            java.lang.String r3 = "Unable to getViewRootImpl"
            java.lang.StringBuilder r2 = r2.append(r3)
            java.lang.StringBuilder r2 = r2.append(r1)
            java.lang.String r2 = r2.toString()
            java.lang.String r3 = "VivoScrollViewImpl"
            android.util.Log.e(r3, r2)
        L44:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: android.widget.VivoScrollViewImpl.getViewRootImpl(android.content.Context):android.view.ViewRootImpl");
    }

    public void setFlingFlagStart() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (mPerf != null && !VspaManager.getInstance().isOverScrollPreRenderDisable()) {
            mPerf.setFlingFlag(1);
        }
        ViewRootImpl viewRoot = this.mViewRootImpl != null ? this.mViewRootImpl.get() : null;
        MotionTrackingManager.onFlingStatusChangedSingle(viewRoot, true);
    }

    public void setFlingFlagEnd() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (mPerf != null && !VspaManager.getInstance().isOverScrollPreRenderDisable()) {
            mPerf.setFlingFlag(0);
        }
        ViewRootImpl viewRoot = this.mViewRootImpl != null ? this.mViewRootImpl.get() : null;
        MotionTrackingManager.onFlingStatusChangedSingle(viewRoot, false);
        ActivityManager.notifyScrollStatus(0, 0);
    }

    public long update(long startTime, long time) {
        return time - startTime;
    }

    public void onScrollFlingUpdate(float velocity, double distance, float realVelocity) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        VivoScrollOptimizer.setVelocity(velocity);
        ViewRootImpl viewRoot = this.mViewRootImpl != null ? this.mViewRootImpl.get() : null;
        MotionTrackingManager.onFlingUpdateSingle(viewRoot, velocity, realVelocity, distance);
    }

    public void setScrollerStartTime(long startTime) {
        MotionTrackingManager.setScrollerStartTime(startTime);
    }
}
