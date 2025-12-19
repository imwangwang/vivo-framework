package com.android.internal.policy;

import android.os.SystemProperties;
import android.view.SurfaceControl;
import android.view.SurfaceView;
import android.view.WindowManager;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class NavigationBarBlurBackground {
    private static final boolean ENABLE = SystemProperties.getBoolean("debug.navblur.enable", true);
    private static final int FLAG_CHIN_PARENT = 2;
    private WeakReference<SurfaceView> mNavImmersiveRelatedSurfaceView;
    private String mTagLog = "NavBlurBackground/" + System.identityHashCode(this);
    private boolean mLogTagUpdated = false;
    private int mBottomInset = 0;
    private boolean mShowing = false;
    private ArrayList<WeakReference<SurfaceView>> mAttachingSurfaceViews = new ArrayList<>();
    private boolean mWaitingSurfaceViewValid = false;

    public void updateLogTag(WindowManager.LayoutParams params) {
        if (!this.mLogTagUpdated && params != null) {
            String[] split = params.getTitle().toString().split("\\.");
            if (split.length > 0) {
                this.mTagLog += "[" + split[split.length - 1] + "]";
                this.mLogTagUpdated = true;
            }
        }
    }

    public void addAttachingSurfaceView(SurfaceView sv) {
        this.mAttachingSurfaceViews.add(new WeakReference<>(sv));
    }

    public void removeAttachingSurfaceView(SurfaceView sv) {
        Iterator<WeakReference<SurfaceView>> iterator = this.mAttachingSurfaceViews.iterator();
        while (iterator.hasNext()) {
            SurfaceView currSv = iterator.next().get();
            if (currSv == null || currSv == sv) {
                iterator.remove();
            }
        }
    }

    public void showSurfaceViewNavBlurBackground(SurfaceView sv) {
        if (ENABLE && sv.getBlastSurfaceControl().isValid()) {
            VSlog.d(this.mTagLog, "show sv navblur: " + sv.toString());
            showNavBlurBackground(sv.getBlastSurfaceControl(), 200.0f, 0);
        }
    }

    private void showNavBlurBackground(SurfaceControl sampleSurface, float blurRadius, int flags) {
        if (sampleSurface.isValid()) {
            SurfaceControl.Transaction t = new SurfaceControl.Transaction();
            t.setChinEffect(sampleSurface, flags);
            t.apply();
            return;
        }
        VSlog.w(this.mTagLog, "sc is invalid");
    }
}
