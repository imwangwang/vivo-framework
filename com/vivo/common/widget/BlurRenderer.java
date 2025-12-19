package com.vivo.common.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.util.Log;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.GLTextureView;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class BlurRenderer implements GLTextureView.Renderer {
    private static final String TAG = "BlurRenderer";
    protected Context mContext;
    private BlurRenderEngine mRenderEngine;
    private final WeakReference<BlurRenderer> mThisWeakRef = new WeakReference<>(this);
    protected Object mSyncObject = new Object();
    private Object mAnalyzeSyncObject = new Object();
    protected Bitmap mRenderSrcBitmap = null;
    protected Bitmap mRsBlurBitmap = null;
    protected int mBlurRadius = 0;
    private Thread mAnalyzeThread = null;
    protected IGpuRendererListener mGpuRendererListener = null;
    private long mHandle = 0;

    public interface IGpuRendererListener {
        void notifyAnalyzeDataFinished(int i);

        void notifyFirstFrameRenderFinished();

        void notifyFrameRenderFinished(int i);

        void notifyObtainAdjustBright();

        void notifyRenderAgain();

        void notifySurfaceChanged();
    }

    public BlurRenderer(Context context, BlurRenderEngine engine) {
        this.mContext = null;
        this.mRenderEngine = null;
        this.mContext = context;
        this.mRenderEngine = engine;
    }

    public void setRenderEngine(BlurRenderEngine engine) {
        this.mRenderEngine = engine;
    }

    public void setBlurHandle(long handle) {
        this.mHandle = handle;
    }

    public Object getSyncObject() {
        return this.mSyncObject;
    }

    public void setGpuRendererListener(IGpuRendererListener listener) {
        this.mGpuRendererListener = listener;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public IGpuRendererListener getGpuRendererListener() {
        return this.mGpuRendererListener;
    }

    public static void doStackBlur(Bitmap bitmap, int width, int height, int radius, float bright) throws IOException {
        boolean isDebug = VLog.isLoggable(TAG, 2);
        if (isDebug) {
            saveBitmapForDebug(bitmap, "doStackBlurBefore");
        }
        BlurRenderEngine.nativeDoStackBlur(bitmap, width, height, radius, bright);
        if (isDebug) {
            saveBitmapForDebug(bitmap, "doStackBlurAfter");
        }
    }

    protected void doBlurByRenderScript(Bitmap blurBitmap) {
        if (blurBitmap == null || blurBitmap.isRecycled()) {
            return;
        }
        Log.e(TAG, "test gpu blur GpuTextureRenderer doBlurByRenderScript <--");
        try {
            this.mRenderEngine.nativeGaussRender(this.mHandle);
        } catch (Exception e) {
            Log.e(TAG, "test gpu blur GpuTextureRenderer doBlurByRenderScript e: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long obtainBlurHandle() {
        return this.mHandle;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public BlurRenderEngine obtainRenderEngine() {
        return this.mRenderEngine;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Object obtainAnalyzeObject() {
        return this.mAnalyzeSyncObject;
    }

    public void setBlurRadius(int radius) {
        if (this.mRenderEngine == null) {
            return;
        }
        this.mBlurRadius = radius;
        this.mRenderEngine.nativeSetBlurRadius(this.mHandle, radius);
    }

    private static class AnalyzeThread extends Thread {
        private WeakReference<BlurRenderer> mGpuBlurRendererWeakRef;

        AnalyzeThread(WeakReference<BlurRenderer> gpuBaseRenderWeakRef) {
            this.mGpuBlurRendererWeakRef = gpuBaseRenderWeakRef;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            BlurRenderer render = this.mGpuBlurRendererWeakRef.get();
            if (render == null) {
                return;
            }
            Object syncObject = render.obtainAnalyzeObject();
            synchronized (syncObject) {
                long handle = render.obtainBlurHandle();
                BlurRenderEngine engine = render.obtainRenderEngine();
                if (engine == null) {
                    return;
                }
                int radius = engine.nativeAnalyzeImageData(handle);
                IGpuRendererListener listener = render.getGpuRendererListener();
                if (listener != null) {
                    listener.notifyAnalyzeDataFinished(radius);
                    listener.notifyObtainAdjustBright();
                }
            }
        }
    }

    private Bitmap scaleBitmap(Bitmap bitmap, float widthScaleRatio, float heightScaleRatio) {
        if (bitmap == null || bitmap.isRecycled()) {
            return null;
        }
        Matrix matrix = new Matrix();
        matrix.postScale(widthScaleRatio, heightScaleRatio);
        Bitmap resizeBmp = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        return resizeBmp;
    }

    public void setRenderSource(Bitmap bitmap, float wScaleRatio, float hScaleRatio) throws InterruptedException {
        Log.d(TAG, "test gpu blur GpuBaseRenderer setRenderSource bitmap: " + bitmap + ", mHandle: " + this.mHandle);
        if (this.mRenderEngine == null || bitmap == null || bitmap.isRecycled()) {
            return;
        }
        if (this.mRenderSrcBitmap != null) {
            this.mRenderSrcBitmap.recycle();
            this.mRenderSrcBitmap = null;
        }
        this.mRenderSrcBitmap = scaleBitmap(bitmap, wScaleRatio, hScaleRatio);
        if (this.mRenderSrcBitmap == null) {
            Log.e(TAG, "test gpu blur GpuBaseRenderer setRenderSource mRenderSrcBitmap is null");
            return;
        }
        int width = this.mRenderSrcBitmap.getWidth();
        int height = this.mRenderSrcBitmap.getHeight();
        if (this.mRsBlurBitmap == null) {
            this.mRsBlurBitmap = Bitmap.createBitmap(width, height, this.mRenderSrcBitmap.getConfig());
        } else {
            int blurWidth = this.mRsBlurBitmap.getWidth();
            int blurHeight = this.mRsBlurBitmap.getHeight();
            if (blurWidth != width || blurHeight != height) {
                this.mRsBlurBitmap.recycle();
                this.mRsBlurBitmap = null;
                this.mRsBlurBitmap = Bitmap.createBitmap(width, height, this.mRenderSrcBitmap.getConfig());
            }
        }
        synchronized (this.mSyncObject) {
            this.mRenderEngine.nativeSetRenderSource(this.mHandle, this.mRenderSrcBitmap, this.mRsBlurBitmap, width, height);
        }
        if (this.mAnalyzeThread != null) {
            try {
                this.mAnalyzeThread.join();
            } catch (Exception e) {
                Log.e(TAG, "test gpu blur GpuTextureRenderer setRenderSource mAnalyzeThread join error e: " + e.getMessage());
            }
            this.mAnalyzeThread = null;
        }
        this.mAnalyzeThread = new AnalyzeThread(this.mThisWeakRef);
        this.mAnalyzeThread.start();
    }

    @Override // com.vivo.common.widget.GLTextureView.Renderer
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        Log.d(TAG, "test gpu blur GpuTextureRenderer onSurfaceCreated mHandle: " + this.mHandle);
        if (this.mRenderEngine == null) {
            return;
        }
        this.mRenderEngine.nativeSurfaceCreated(this.mHandle);
    }

    @Override // com.vivo.common.widget.GLTextureView.Renderer
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        Log.d(TAG, "test gpu blur GpuTextureRenderer onSurfaceChanged mHandle: " + this.mHandle + ", width: " + width + ", height: " + height + ", mRenderEngine: " + this.mRenderEngine + ", mGpuRendererListener: " + this.mGpuRendererListener);
        if (this.mRenderEngine == null) {
            return;
        }
        this.mRenderEngine.nativeSurfaceChanged(this.mHandle, width, height);
        if (this.mGpuRendererListener != null) {
            this.mGpuRendererListener.notifySurfaceChanged();
        }
    }

    @Override // com.vivo.common.widget.GLTextureView.Renderer
    public void onDrawFrame(GL10 gl) {
        boolean isFirstRenderFrameBeforeRender;
        int renderedRadius;
        boolean needRenderAgain;
        boolean isFirstRenderFrameAfterRender;
        if (this.mRenderEngine == null) {
            return;
        }
        BlurRenderEngine mDrawRenderEngine = this.mRenderEngine;
        synchronized (this.mSyncObject) {
            int currRadius = this.mBlurRadius;
            boolean isNeedRsBlur = mDrawRenderEngine.nativeIsNeedRsBlur(this.mHandle, currRadius);
            if (isNeedRsBlur) {
                doBlurByRenderScript(this.mRsBlurBitmap);
            }
            boolean isDebug = VLog.isLoggable(TAG, 2);
            mDrawRenderEngine.nativeSetDebugState(this.mHandle, isDebug);
            if (isDebug) {
                saveBitmapForDebug(this.mRsBlurBitmap, "RS_Blur");
            }
            isFirstRenderFrameBeforeRender = mDrawRenderEngine.nativeIsFirstRenderFrame(this.mHandle);
            renderedRadius = mDrawRenderEngine.nativeRender(this.mHandle);
            needRenderAgain = mDrawRenderEngine.nativeNeedRenderAgain(this.mHandle);
            isFirstRenderFrameAfterRender = mDrawRenderEngine.nativeIsFirstRenderFrame(this.mHandle);
            Log.d(TAG, "test gpu blur GpuTextureRenderer onDrawFrame mBlurRadius: " + this.mBlurRadius + ", currRadius: " + currRadius + ", isNeedRsBlur: " + isNeedRsBlur + ", renderedRadius: " + renderedRadius + ", needRenderAgain: " + needRenderAgain + ", isFirstRenderFrameBeforeRender: " + isFirstRenderFrameBeforeRender + ", isFirstRenderFrameAfterRender: " + isFirstRenderFrameAfterRender + ", mHandle: " + this.mHandle);
        }
        if (this.mGpuRendererListener != null) {
            if (!isFirstRenderFrameBeforeRender && isFirstRenderFrameAfterRender) {
                this.mGpuRendererListener.notifyFirstFrameRenderFinished();
            }
            if (needRenderAgain) {
                this.mGpuRendererListener.notifyRenderAgain();
            }
            this.mGpuRendererListener.notifyFrameRenderFinished(renderedRadius);
        }
    }

    private static void saveBitmapForDebug(Bitmap bitmap, String fileName) throws IOException {
        StringBuilder sb;
        Log.d(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug fileName: " + fileName + ", bitmap is not null: " + (bitmap != null));
        if (bitmap == null || bitmap.isRecycled()) {
            return;
        }
        File dir = new File("/storage/emulated/0/");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File f = new File(dir, fileName + ".jpg");
        VLog.d(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug full name: " + f.toString());
        try {
            if (f.exists()) {
                f.delete();
            } else {
                f.createNewFile();
            }
        } catch (Exception e) {
            Log.e(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug error create file e: " + e.getMessage());
        }
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(f);
        } catch (FileNotFoundException e2) {
            Log.e(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug error FileNotFoundException e: " + e2.getMessage());
        }
        try {
            try {
                try {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
                    if (out != null) {
                        try {
                            out.flush();
                            out.close();
                        } catch (IOException e3) {
                            e = e3;
                            sb = new StringBuilder();
                            Log.e(TAG, sb.append("test gpu blur GpuTextureRenderer saveBitmapForDebug flush e: ").append(e.getMessage()).toString());
                            Log.d(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug -->");
                        }
                    }
                } catch (IllegalArgumentException e4) {
                    Log.e(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug compress e: " + e4.getMessage());
                    if (out != null) {
                        try {
                            out.flush();
                            out.close();
                        } catch (IOException e5) {
                            e = e5;
                            sb = new StringBuilder();
                            Log.e(TAG, sb.append("test gpu blur GpuTextureRenderer saveBitmapForDebug flush e: ").append(e.getMessage()).toString());
                            Log.d(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug -->");
                        }
                    }
                }
            } catch (NullPointerException e6) {
                Log.e(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug compress e: " + e6.getMessage());
                if (out != null) {
                    try {
                        out.flush();
                        out.close();
                    } catch (IOException e7) {
                        e = e7;
                        sb = new StringBuilder();
                        Log.e(TAG, sb.append("test gpu blur GpuTextureRenderer saveBitmapForDebug flush e: ").append(e.getMessage()).toString());
                        Log.d(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug -->");
                    }
                }
            }
            Log.d(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug -->");
        } catch (Throwable th) {
            if (out != null) {
                try {
                    out.flush();
                    out.close();
                } catch (IOException e8) {
                    Log.e(TAG, "test gpu blur GpuTextureRenderer saveBitmapForDebug flush e: " + e8.getMessage());
                }
            }
            throw th;
        }
    }

    public void onPause() throws InterruptedException {
        if (this.mAnalyzeThread != null) {
            try {
                this.mAnalyzeThread.join();
            } catch (Exception e) {
                Log.e(TAG, "test gpu blur GpuTextureRenderer onPause join error e: " + e.getMessage());
            }
            this.mAnalyzeThread = null;
        }
        this.mBlurRadius = 0;
        if (this.mRenderEngine != null) {
            this.mRenderEngine.nativePause(this.mHandle);
        }
    }

    public void release() {
        if (this.mRenderSrcBitmap != null) {
            this.mRenderSrcBitmap.recycle();
            this.mRenderSrcBitmap = null;
        }
        if (this.mRsBlurBitmap != null) {
            this.mRsBlurBitmap.recycle();
            this.mRsBlurBitmap = null;
        }
        synchronized (this.mAnalyzeSyncObject) {
            this.mRenderEngine = null;
            this.mHandle = 0L;
        }
    }
}
