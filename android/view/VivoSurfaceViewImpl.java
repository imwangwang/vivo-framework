package android.view;

import android.util.Log;
import com.vivo.vspa.promotion.MotionTrackingManager;

/* loaded from: classes.dex */
public class VivoSurfaceViewImpl implements IVivoSurfaceView {
    private static final String TAG = "VivoSurfaceViewImpl";
    private SurfaceView mSurfaceView;

    public VivoSurfaceViewImpl(SurfaceView view) {
        if (view == null) {
            Log.i(TAG, "container is " + view);
        }
        this.mSurfaceView = view;
    }

    public void createBlastSurfaceControls() {
        MotionTrackingManager.updateSurfaceViewInfo(this.mSurfaceView, this.mSurfaceView.mRequestedVisible);
    }

    public void releaseSurfaces() {
        MotionTrackingManager.updateSurfaceViewInfo(this.mSurfaceView, false);
    }

    public void setVisibility(int visibility) {
        MotionTrackingManager.updateSurfaceViewInfo(this.mSurfaceView, this.mSurfaceView.mRequestedVisible);
    }
}
