package com.vivo.common.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.SurfaceTexture;
import android.os.Handler;
import android.os.Message;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.util.AttributeSet;
import android.util.Log;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.BlurRenderer;
import java.io.IOException;
import java.lang.ref.WeakReference;

/* loaded from: classes.dex */
public class BlurRenderView extends GLTextureView {
    private static final String TAG = "BlurRenderView";
    private static final String VERSION = "1.0.0.3";
    private float mAdjustBright;
    private float mBrightMin;
    private Context mContext;
    private GpuBlurHandler mGpuBlurHandler;
    private GpuRendererListener mGpuRendererListener;
    private long mHandle;
    private boolean mIsRenderThreadLaunchFinished;
    private boolean mIsResumeState;
    private boolean mIsSetRenderSource;
    private OnRenderListener mOnRenderListener;
    private BlurRenderEngine mRenderEngine;
    private BlurRenderer mRenderer;
    private int mTargetScaledHeight;
    private int mTargetScaledWidth;
    private final WeakReference<BlurRenderView> mThisWeakRef;
    private ViewAlphaChangedRunnable mViewAlphaChangedRunnable;
    private ViewRenderAgainRunnable mViewRenderAgainRunnable;

    public interface OnRenderListener {
        void onBlurRadiusChanged(int i);

        void onFirstFrameFinished();

        void onRenderReady();
    }

    public BlurRenderView(Context context, AttributeSet attrs) throws InterruptedException {
        super(context, attrs);
        this.mContext = null;
        this.mThisWeakRef = new WeakReference<>(this);
        this.mRenderer = null;
        this.mTargetScaledWidth = 0;
        this.mTargetScaledHeight = 0;
        this.mGpuBlurHandler = null;
        this.mViewAlphaChangedRunnable = null;
        this.mViewRenderAgainRunnable = null;
        this.mBrightMin = 0.0f;
        this.mAdjustBright = 0.0f;
        this.mRenderEngine = null;
        this.mHandle = 0L;
        this.mIsResumeState = true;
        this.mIsRenderThreadLaunchFinished = false;
        this.mIsSetRenderSource = false;
        this.mGpuRendererListener = null;
        this.mOnRenderListener = null;
        Log.d(TAG, "test gpu blur GpuTextureRenderView constructor(attrs) VERSION:1.0.0.3<--");
        setEGLContextClientVersion(2);
        this.mContext = context.getApplicationContext();
        this.mRenderEngine = new BlurRenderEngine();
        this.mRenderer = new BlurRenderer(this.mContext, this.mRenderEngine);
        setRenderer(this.mRenderer);
        setRenderMode(0);
        onPause();
        this.mGpuBlurHandler = new GpuBlurHandler();
        this.mViewAlphaChangedRunnable = new ViewAlphaChangedRunnable(this.mThisWeakRef);
        this.mViewRenderAgainRunnable = new ViewRenderAgainRunnable(this.mThisWeakRef);
        this.mGpuRendererListener = new GpuRendererListener(this.mThisWeakRef);
        this.mRenderer.setGpuRendererListener(this.mGpuRendererListener);
    }

    @Override // com.vivo.common.widget.GLTextureView
    public void enableDebugLog(boolean isEnableDebugLog) {
        super.enableDebugLog(isEnableDebugLog);
    }

    @Override // com.vivo.common.widget.GLTextureView, android.view.TextureView.SurfaceTextureListener
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        super.onSurfaceTextureAvailable(surface, width, height);
        Log.d(TAG, "test gpu blur GpuTextureRenderView onSurfaceTextureAvailable mHandle: " + this.mHandle);
        setAlpha(0.0f);
    }

    @Override // com.vivo.common.widget.GLTextureView, android.view.TextureView.SurfaceTextureListener
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        Log.d(TAG, "test gpu blur GpuTextureRenderView onSurfaceTextureDestroyed mHandle: " + this.mHandle);
        setAlpha(0.0f);
        return super.onSurfaceTextureDestroyed(surface);
    }

    public static void doStackBlur(Bitmap bitmap, int width, int height, int radius, float bright) throws IOException {
        if (bitmap.getConfig() == Bitmap.Config.RGBA_F16) {
            Log.d(TAG, "test gpu blur GpuTextureRenderView doStackBlur Bitmap: " + bitmap.getConfig());
            try {
                bitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);
            } catch (Exception e) {
                Log.e(TAG, "test gpu blur GpuTextureRenderView doStackBlur Bitmap copy: " + e);
                e.printStackTrace();
            }
        }
        BlurRenderer.doStackBlur(bitmap, width, height, radius, bright);
    }

    public void setRenderListener(OnRenderListener listener) {
        this.mOnRenderListener = listener;
    }

    public void setRenderScript(RenderScript rs, ScriptIntrinsicBlur sBlur) {
    }

    public void create() {
        Log.d(TAG, "test gpu blur GpuTextureRenderView create mRenderer: " + this.mRenderer);
        if (this.mRenderer == null) {
            return;
        }
        if (this.mRenderEngine == null) {
            this.mRenderEngine = new BlurRenderEngine();
            this.mRenderer.setRenderEngine(this.mRenderEngine);
        }
        this.mHandle = this.mRenderEngine.nativeCreateEngine();
        this.mRenderer.setBlurHandle(this.mHandle);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long obtainBlurHandle() {
        return this.mHandle;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public BlurRenderEngine obtainRenderEngine() {
        return this.mRenderEngine;
    }

    public void setBright(float bright, float progress) {
        if (this.mRenderEngine == null) {
            return;
        }
        this.mBrightMin = bright;
        this.mRenderEngine.nativeSetBright(this.mHandle, bright, progress);
    }

    @Override // com.vivo.common.widget.GLTextureView
    public void onResume() {
        Log.d(TAG, "test gpu blur GpuTextureRenderView onResume mIsResumeState: " + this.mIsResumeState + ", mHandle: " + this.mHandle);
        if (!this.mIsResumeState) {
            super.onResume();
            this.mIsResumeState = true;
            if (this.mViewAlphaChangedRunnable != null) {
                this.mViewAlphaChangedRunnable.setRenderBlurRadius(0);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void triggerAlphaChange(int radius) {
        if (this.mViewAlphaChangedRunnable == null || this.mGpuBlurHandler == null) {
            return;
        }
        int lastRadius = this.mViewAlphaChangedRunnable.getRenderBlurRadius();
        Log.d(TAG, "test gpu blur GpuTextureRenderView triggerAlphaChange radius: " + radius + ", lastRadius: " + lastRadius + ", mHandle: " + this.mHandle + ", VERSION:" + VERSION);
        if (lastRadius != radius) {
            this.mViewAlphaChangedRunnable.setRenderBlurRadius(radius);
            this.mGpuBlurHandler.removeCallbacks(this.mViewAlphaChangedRunnable);
            this.mGpuBlurHandler.post(this.mViewAlphaChangedRunnable);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void triggerRenderAgain() {
        if (this.mViewRenderAgainRunnable == null || this.mGpuBlurHandler == null) {
            return;
        }
        Log.d(TAG, "test gpu blur GpuTextureRenderView triggerRenderAgain mHandle: " + this.mHandle);
        this.mGpuBlurHandler.removeCallbacks(this.mViewRenderAgainRunnable);
        this.mGpuBlurHandler.post(this.mViewRenderAgainRunnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAdjustBright(float bright) {
        this.mAdjustBright = bright;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setRenderThreadLaunchState(boolean isFnished) {
        this.mIsRenderThreadLaunchFinished = isFnished;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isRenderThreadLaunchFinished() {
        return this.mIsRenderThreadLaunchFinished;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public OnRenderListener getRenderListener() {
        return this.mOnRenderListener;
    }

    private static class GpuRendererListener implements BlurRenderer.IGpuRendererListener {
        private WeakReference<BlurRenderView> mBlurRenderViewWeakRef;

        GpuRendererListener(WeakReference<BlurRenderView> vivoTextureRenderViewWeakRef) {
            this.mBlurRenderViewWeakRef = null;
            this.mBlurRenderViewWeakRef = vivoTextureRenderViewWeakRef;
        }

        @Override // com.vivo.common.widget.BlurRenderer.IGpuRendererListener
        public void notifyAnalyzeDataFinished(int radius) {
            Log.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView notifyAnalyzeDataFinished <--");
            BlurRenderView view = this.mBlurRenderViewWeakRef.get();
            if (view != null && radius > 0) {
                boolean isRenderThreadLaunchFinished = view.isRenderThreadLaunchFinished();
                Log.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView GpuRendererListener isRenderThreadLaunchFinished: " + isRenderThreadLaunchFinished);
                if (isRenderThreadLaunchFinished) {
                    view.requestRender();
                }
            }
        }

        @Override // com.vivo.common.widget.BlurRenderer.IGpuRendererListener
        public void notifyObtainAdjustBright() {
            BlurRenderView view = this.mBlurRenderViewWeakRef.get();
            if (view == null) {
                return;
            }
            long handle = view.obtainBlurHandle();
            BlurRenderEngine engine = view.obtainRenderEngine();
            if (engine == null) {
                return;
            }
            float bright = engine.nativeGetAdjustBright(handle);
            Log.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView notifyObtainAdjustBright bright: " + bright + ", handle: " + handle);
            view.setAdjustBright(bright);
        }

        @Override // com.vivo.common.widget.BlurRenderer.IGpuRendererListener
        public void notifySurfaceChanged() {
            Log.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView notifySurfaceChanged <--");
            BlurRenderView view = this.mBlurRenderViewWeakRef.get();
            if (view == null) {
                return;
            }
            Log.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView notifySurfaceChanged mHandle: " + view.obtainBlurHandle());
            view.setRenderThreadLaunchState(true);
            OnRenderListener listener = view.getRenderListener();
            if (listener != null) {
                listener.onRenderReady();
            }
        }

        @Override // com.vivo.common.widget.BlurRenderer.IGpuRendererListener
        public void notifyFrameRenderFinished(int radius) {
            BlurRenderView view = this.mBlurRenderViewWeakRef.get();
            if (view == null) {
                return;
            }
            view.triggerAlphaChange(radius);
        }

        @Override // com.vivo.common.widget.BlurRenderer.IGpuRendererListener
        public void notifyFirstFrameRenderFinished() {
            Log.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView notifyFirstFrameRenderFinished <--");
            BlurRenderView view = this.mBlurRenderViewWeakRef.get();
            if (view == null) {
                return;
            }
            OnRenderListener listener = view.getRenderListener();
            Log.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView notifyFirstFrameRenderFinished mHandle: " + view.obtainBlurHandle() + ", listener: " + listener);
            if (listener != null) {
                listener.onFirstFrameFinished();
            }
        }

        @Override // com.vivo.common.widget.BlurRenderer.IGpuRendererListener
        public void notifyRenderAgain() {
            Log.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView notifyRenderAgain <--");
            BlurRenderView view = this.mBlurRenderViewWeakRef.get();
            if (view == null) {
                return;
            }
            view.triggerRenderAgain();
        }
    }

    public void setRenderSource(Bitmap bitmap, int renderWindowWidth, int renderWindowHeight, float scaleRatio) throws InterruptedException {
        if (bitmap == null || bitmap.isRecycled()) {
            return;
        }
        this.mTargetScaledWidth = (int) ((renderWindowWidth * scaleRatio) + 0.5f);
        this.mTargetScaledHeight = (int) ((renderWindowHeight * scaleRatio) + 0.5f);
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float wScaleRatio = this.mTargetScaledWidth / width;
        float hScaleRatio = this.mTargetScaledHeight / height;
        Log.d(TAG, "test gpu blur GpuTextureRenderView setRenderSource width: " + width + ", height: " + height + ", wScaleRatio: " + wScaleRatio + ", hScaleRatio: " + hScaleRatio);
        if (this.mRenderer != null) {
            if (bitmap.getConfig() == Bitmap.Config.RGBA_F16) {
                Log.d(TAG, "test gpu blur GpuTextureRenderView setRenderSource Bitmap: " + bitmap.getConfig());
                try {
                    bitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);
                } catch (Exception e) {
                    Log.e(TAG, "test gpu blur GpuTextureRenderView setRenderSource Bitmap copy: " + e);
                    e.printStackTrace();
                }
            }
            this.mRenderer.setRenderSource(bitmap, wScaleRatio, hScaleRatio);
        }
        this.mIsSetRenderSource = true;
    }

    private static class GpuBlurHandler extends Handler {
        private GpuBlurHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
        }
    }

    private static class ViewAlphaChangedRunnable implements Runnable {
        private WeakReference<BlurRenderView> mBlurRenderViewWeakRef;
        private int mRenderRadius = 0;

        ViewAlphaChangedRunnable(WeakReference<BlurRenderView> blurRenderViewWeakRef) {
            this.mBlurRenderViewWeakRef = blurRenderViewWeakRef;
        }

        void setRenderBlurRadius(int radius) {
            this.mRenderRadius = radius;
        }

        int getRenderBlurRadius() {
            return this.mRenderRadius;
        }

        @Override // java.lang.Runnable
        public void run() {
            BlurRenderView view = this.mBlurRenderViewWeakRef.get();
            if (view == null) {
                return;
            }
            Log.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView ViewAlphaChangedRunnable mRenderRadius: " + this.mRenderRadius + ", alpha: " + view.getAlpha() + ", visibility: " + view.getVisibility());
            OnRenderListener listener = view.getRenderListener();
            if (listener != null) {
                listener.onBlurRadiusChanged(this.mRenderRadius);
            }
        }
    }

    private static class ViewRenderAgainRunnable implements Runnable {
        private WeakReference<BlurRenderView> mBlurRenderViewWeakRef;

        ViewRenderAgainRunnable(WeakReference<BlurRenderView> blurRenderViewWeakRef) {
            this.mBlurRenderViewWeakRef = blurRenderViewWeakRef;
        }

        @Override // java.lang.Runnable
        public void run() {
            BlurRenderView view = this.mBlurRenderViewWeakRef.get();
            if (view == null) {
                return;
            }
            VLog.d(BlurRenderView.TAG, "test gpu blur GpuTextureRenderView ViewRenderAgainRunnable visibility: " + view.getVisibility());
            view.requestRender();
        }
    }

    public void setBlurRadius(int radius) {
        Log.d(TAG, "test gpu blur GpuTextureRenderView setBlurRadius radius: " + radius + ", mIsRenderThreadLaunchFinished: " + this.mIsRenderThreadLaunchFinished + ", mHandle: " + this.mHandle + ", mRenderer: " + this.mRenderer + ", mIsSetRenderSource: " + this.mIsSetRenderSource);
        if (!this.mIsRenderThreadLaunchFinished || !this.mIsSetRenderSource || this.mRenderer == null) {
            return;
        }
        int tempRadius = (int) (radius * 1.1f);
        this.mRenderer.setBlurRadius(tempRadius);
        requestRender();
    }

    @Override // com.vivo.common.widget.GLTextureView
    public void onPause() throws InterruptedException {
        Log.d(TAG, "test gpu blur GpuTextureRenderView onPause mIsResumeState: " + this.mIsResumeState + ", mHandle: " + this.mHandle + " change super.onPause(), VERSION:" + VERSION);
        if (this.mIsResumeState) {
            this.mIsResumeState = false;
            this.mIsRenderThreadLaunchFinished = false;
            this.mIsSetRenderSource = false;
            if (this.mGpuBlurHandler != null) {
                this.mGpuBlurHandler.removeCallbacks(this.mViewAlphaChangedRunnable);
            }
            if (this.mViewAlphaChangedRunnable != null) {
                this.mViewAlphaChangedRunnable.setRenderBlurRadius(0);
            }
            if (this.mGpuBlurHandler != null) {
                this.mGpuBlurHandler.removeCallbacks(this.mViewRenderAgainRunnable);
            }
            super.onPause();
            if (this.mRenderer != null) {
                this.mRenderer.onPause();
            }
            this.mAdjustBright = this.mBrightMin;
        }
    }

    public void release() {
        Log.d(TAG, "test gpu blur GpuTextureRenderView release mHandle: " + this.mHandle);
        this.mIsResumeState = false;
        this.mIsRenderThreadLaunchFinished = false;
        if (this.mRenderer != null) {
            this.mRenderer.release();
        }
        if (this.mRenderEngine != null) {
            this.mRenderEngine.nativeDestroyEngine(this.mHandle);
            this.mRenderEngine = null;
        }
        this.mHandle = 0L;
    }
}
