package com.vivo.blur.composition;

import android.app.WindowConfiguration;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.HardwareRenderer;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.SurfaceTexture;
import android.graphics.TextureLayer;
import android.os.Handler;
import android.os.IBinder;
import android.os.Process;
import android.os.Trace;
import android.util.ArrayMap;
import android.view.LayerRecorderControl;
import android.view.Surface;
import android.view.SurfaceControl;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import com.vivo.blur.VivoBlur;
import com.vivo.blur.composition.LayerRecorder;
import com.vivo.blur.internal.LogUtils;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.function.Consumer;

/* loaded from: classes.dex */
public final class LayerRecorder {
    public static final int FLAG_CONTAINS_MASK = 16;
    public static final int FLAG_DEFAULT = 1;
    public static final int FLAG_DEFAULT_FULLSCREEN = 1024;
    public static final int FLAG_HIERARCHY = 2;
    public static final int FLAG_HIERARCHY_T = 4;
    public static final int FLAG_IGNORE_BLACK_DISPLAY = 2048;
    public static final int FLAG_IGNORE_GEOMETRY_DIRTY = 4096;
    public static final int FLAG_KEEP_LAYER_CORNER = 8192;
    public static final int FLAG_KEEP_LAYER_SHADOW = 16384;
    public static final int FLAG_MASK_ONLY = 8;
    private static final ArrayMap<String, LayerRecorder> RECORDERS = new ArrayMap<>();
    private static final String TAG = "LayerRecorder";
    private int mFlags;
    private final Handler mHandler = new Handler(true);
    private boolean mHasLayerUpdate;
    private final HardwareRenderer mHwRenderer;
    private final Object mLock;
    private final SurfaceControl mMaskSurfaceControl;
    private final String mName;
    private boolean mPreserveTexture;
    private int mRecorderId;
    private final RecorderSurface mRecorderSurface;
    private IBinder mRecorderToken;
    private boolean mStarted;
    private Point mSurfaceSize;
    private final SurfaceControl.Transaction mTransaction;
    private int mTransformHint;
    private boolean mUseBufferTransformHintFromDisplay;

    public interface OnLayerUpdateListener {
        void onLayerUpdated();
    }

    public static synchronized LayerRecorder obtain(CreationArgs args) {
        LayerRecorder recorder;
        recorder = RECORDERS.get(args.name);
        if (recorder == null) {
            recorder = new LayerRecorder(args);
            RECORDERS.put(args.name, recorder);
        }
        return recorder;
    }

    private static synchronized void remove(LayerRecorder recorder) {
        RECORDERS.remove(recorder.getName());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String pickRecorderName(View view) {
        CharSequence title;
        if (view.getRootView() != null) {
            ViewGroup.LayoutParams lp = view.getRootView().getLayoutParams();
            if ((lp instanceof WindowManager.LayoutParams) && (title = ((WindowManager.LayoutParams) lp).getTitle()) != null) {
                return "LR - " + ((Object) title) + "@" + Integer.toHexString(view.hashCode());
            }
        }
        return "LR - " + Process.myPid();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Configuration getConfiguration(Context context) {
        return context.getResources().getConfiguration();
    }

    public static final class CreationArgs {
        final LayerRecorderControl.BlurExtensions blurExtensions;
        final int flags;
        final float frameRate;
        final LayerRecorderControl.LayerRecorderListener listener;
        final Object lock;
        final String name;
        final boolean preserveTexture;
        final RecorderSurface recorderSurface;
        final HardwareRenderer renderer;
        final SurfaceControl sc;
        final Point size;
        final Rect sourceCrop;
        final int transformHint;
        final boolean useBufferTransformHintFromDisplay;

        private CreationArgs(String name, SurfaceControl sc, HardwareRenderer renderer, Point size, int transformHint, boolean useBufferTransformHintFromDisplay, float frameRate, LayerRecorderControl.BlurExtensions blurExtensions, Rect sourceCrop, int flags, LayerRecorderControl.LayerRecorderListener listener, Object lock, RecorderSurface recorderSurface, boolean preserveTexture) {
            this.name = name;
            this.sc = sc;
            this.renderer = renderer;
            this.size = size;
            this.transformHint = transformHint;
            this.useBufferTransformHintFromDisplay = useBufferTransformHintFromDisplay;
            this.frameRate = frameRate;
            this.blurExtensions = blurExtensions;
            this.sourceCrop = sourceCrop;
            this.flags = flags;
            this.listener = listener;
            this.lock = lock;
            this.recorderSurface = recorderSurface;
            this.preserveTexture = preserveTexture;
        }

        public static final class Builder {
            LayerRecorderControl.BlurExtensions mBlurExtensions;
            String mName;
            HardwareRenderer mRenderer;
            final SurfaceControl mSurfaceControl = new SurfaceControl();
            Point mSurfaceSize = new Point(1, 1);
            int mTransformHint = 0;
            boolean mUseBufferTransformHintFromDisplay = false;
            float mScale = 1.0f;
            float mFrameRate = 0.0f;
            Rect mSourceCrop = new Rect(0, 0, -1, -1);
            int mFlags = 0;
            LayerRecorderControl.LayerRecorderListener mListener = null;
            Object mLock = null;
            RecorderSurface mRecorderSurface = null;
            boolean preserveTexture = false;

            public Builder setOwner(View owner) {
                SurfaceControl ownerSurface = owner.getViewRootImpl().getSurfaceControl();
                if (ownerSurface == null) {
                    return this;
                }
                this.mSurfaceControl.copyFrom(ownerSurface, "setOwner");
                this.mRenderer = owner.getThreadedRenderer();
                this.mName = LayerRecorder.pickRecorderName(owner);
                this.mSurfaceSize.set(owner.getViewRootImpl().getSurfaceSize());
                this.mTransformHint = this.mUseBufferTransformHintFromDisplay ? owner.getViewRootImpl().getPreTransformHit() : this.mSurfaceControl.getTransformHint();
                if (this.mSurfaceSize.x < 1 || this.mSurfaceSize.y < 1) {
                    WindowConfiguration winConfig = LayerRecorder.getConfiguration(owner.getContext()).windowConfiguration;
                    this.mSurfaceSize.x = winConfig.getMaxBounds().width();
                    this.mSurfaceSize.y = winConfig.getMaxBounds().height();
                }
                return this;
            }

            public Builder setName(String name) {
                this.mName = name;
                return this;
            }

            public Builder setSurfaceControl(SurfaceControl sc) {
                if (sc != null) {
                    this.mSurfaceControl.copyFrom(sc, "setSurfaceControl");
                }
                return this;
            }

            public Builder setRenderer(HardwareRenderer renderer) {
                this.mRenderer = renderer;
                return this;
            }

            public Builder setSurfaceSize(Point surfaceSize) {
                this.mSurfaceSize = surfaceSize;
                return this;
            }

            public Builder setTransformHint(int transformHint) {
                if (transformHint != -1) {
                    this.mTransformHint = transformHint;
                }
                return this;
            }

            public Builder setUseHintFromDisplay(boolean useBufferTransformHintFromDisplay) {
                this.mUseBufferTransformHintFromDisplay = useBufferTransformHintFromDisplay;
                return this;
            }

            public Builder setScale(float scale) {
                this.mScale = scale;
                return this;
            }

            public Builder setFrameRate(float frameRate) {
                this.mFrameRate = frameRate;
                return this;
            }

            public Builder setBlurExtensions(LayerRecorderControl.BlurExtensions blurExtensions) {
                this.mBlurExtensions = blurExtensions;
                return this;
            }

            public Builder setSourceCrop(Rect sourceCrop) {
                this.mSourceCrop = sourceCrop;
                return this;
            }

            public Builder setFlags(int flags) {
                this.mFlags = flags;
                return this;
            }

            public Builder setListener(LayerRecorderControl.LayerRecorderListener listener) {
                this.mListener = listener;
                return this;
            }

            public Builder setLock(Object lock) {
                this.mLock = lock;
                return this;
            }

            public Builder setRecorderSurface(RecorderSurface recorderSurface) {
                this.mRecorderSurface = recorderSurface;
                return this;
            }

            public Builder setPreserveTexture(boolean preserveTexture) {
                this.preserveTexture = preserveTexture;
                return this;
            }

            public CreationArgs build() {
                if ((this.mTransformHint & 4) != 0) {
                    this.mSurfaceSize = new Point(this.mSurfaceSize.y, this.mSurfaceSize.x);
                }
                if (this.mScale != 1.0f) {
                    float scaleRatio = Math.max(Math.min(this.mScale, 1.0f), 0.5f);
                    this.mSurfaceSize = new Point((int) (this.mSurfaceSize.x * scaleRatio), (int) (this.mSurfaceSize.y * scaleRatio));
                }
                return new CreationArgs(this.mName, this.mSurfaceControl, this.mRenderer, this.mSurfaceSize, this.mTransformHint, this.mUseBufferTransformHintFromDisplay, this.mFrameRate, this.mBlurExtensions, this.mSourceCrop, this.mFlags, this.mListener, this.mLock, this.mRecorderSurface, this.preserveTexture);
            }
        }
    }

    public String getName() {
        return this.mName;
    }

    public int getTransformHint() {
        return this.mTransformHint;
    }

    public Point getSurfaceSize() {
        return this.mSurfaceSize;
    }

    public boolean getPreserveTexture() {
        return this.mPreserveTexture;
    }

    public void setPreserveTexture(boolean preserveTexture) {
        this.mPreserveTexture = preserveTexture;
    }

    public RecorderSurface getRecorderSurface() {
        return this.mRecorderSurface;
    }

    public SurfaceControl getMaskSurfaceControl() {
        return this.mMaskSurfaceControl;
    }

    public int getFlags() {
        return this.mFlags;
    }

    private LayerRecorder(CreationArgs args) {
        this.mRecorderId = 0;
        this.mName = args.name;
        this.mHwRenderer = args.renderer;
        this.mMaskSurfaceControl = args.sc;
        this.mPreserveTexture = args.preserveTexture;
        if (args.recorderSurface != null && args.recorderSurface.mSurface != null && args.recorderSurface.mSurface.isValid() && args.recorderSurface.mSurfaceSize.equals(args.size) && args.recorderSurface.mTransformHint == args.transformHint) {
            this.mRecorderSurface = args.recorderSurface;
            this.mRecorderSurface.updateSurface(this);
        } else {
            if (args.recorderSurface != null) {
                args.recorderSurface.release();
            }
            this.mRecorderSurface = new RecorderSurface(args.size, this, args.lock, args.transformHint);
        }
        this.mTransaction = new SurfaceControl.Transaction();
        this.mTransformHint = args.transformHint;
        this.mSurfaceSize = args.size;
        this.mLock = args.lock != null ? args.lock : new Object();
        this.mUseBufferTransformHintFromDisplay = args.useBufferTransformHintFromDisplay;
        this.mFlags = args.flags;
        synchronized (this.mLock) {
            if (this.mRecorderSurface.mSurface == null) {
                LogUtils.e(TAG, "created recorder, but mRecorderSurface.mSurface doesn't exist!");
                return;
            }
            Trace.traceBegin(8L, "LayerRecorder.create");
            IBinder recorderToken = LayerRecorderControl.createLayerRecorder(this.mName, 0.0f);
            LogUtils.i(TAG, "created recorder = " + recorderToken);
            Trace.traceEnd(8L);
            if (recorderToken != null) {
                Trace.traceBegin(8L, "LayerRecorder.setState");
                LayerRecorderControl.setLayerRecorderState(recorderToken, new LayerRecorderControl.LayerRecorderState.Builder().setSurface(this.mRecorderSurface.mSurface).setListener(args.listener).setFrameRate(args.frameRate).setBlurExtensions(args.blurExtensions).setSourceCrop(args.sourceCrop).setFlags(args.flags).build());
                Trace.traceEnd(8L);
                if (this.mRecorderSurface.mSurface == null) {
                    Trace.traceBegin(8L, "LayerRecorder.destroy");
                    LayerRecorderControl.destroyLayerRecorder(recorderToken);
                    Trace.traceEnd(8L);
                    LogUtils.i(TAG, "destroyed recorder = " + recorderToken);
                    return;
                }
                this.mRecorderToken = recorderToken;
                this.mRecorderId = LayerRecorderControl.getLayerRecorderId(this.mRecorderToken);
                if (this.mStarted) {
                    startInternal();
                }
            }
        }
    }

    public boolean isValid() {
        return (this.mRecorderSurface == null || this.mRecorderSurface.mSurface == null || !this.mRecorderSurface.mSurface.isValid() || this.mRecorderToken == null) ? false : true;
    }

    public boolean started() {
        return isValid() && this.mStarted;
    }

    public boolean stopped() {
        return isValid() && !this.mStarted;
    }

    private void startInternal() {
        if (this.mRecorderToken != null) {
            Trace.traceBegin(8L, "LayerRecorder.start");
            if (this.mMaskSurfaceControl.isValid()) {
                Trace.traceBegin(8L, "LayerRecorder.startInternal, surfaceControl:" + this.mMaskSurfaceControl + ", mRecorderId:" + this.mRecorderId);
                LayerRecorderControl.setRecorderLayerMask(this.mTransaction, this.mMaskSurfaceControl, this.mRecorderId);
                update(this.mMaskSurfaceControl, true);
                Trace.traceEnd(8L);
            }
            LogUtils.i(TAG, "LayerRecorder started.");
            Trace.traceEnd(8L);
            return;
        }
        LogUtils.i(TAG, "No recorder token, LayerRecorder not started.");
    }

    private void stopInternal() {
        if (this.mRecorderToken != null) {
            Trace.traceBegin(8L, "LayerRecorder.stop");
            if (this.mMaskSurfaceControl.isValid()) {
                Trace.traceBegin(8L, "LayerRecorder.stopInternal, surfaceControl:" + this.mMaskSurfaceControl + ", mRecorderId:0");
                LayerRecorderControl.setRecorderLayerMask(this.mTransaction, this.mMaskSurfaceControl, 0);
                Trace.traceEnd(8L);
            }
            LogUtils.i(TAG, "LayerRecorder stopped.");
            Trace.traceEnd(8L);
            return;
        }
        LogUtils.i(TAG, "No display token, LayerRecorder not stopped.");
    }

    public void update(SurfaceControl maskSurface) {
        update(maskSurface, false);
    }

    public void update(SurfaceControl maskSurface, boolean force) {
        if ((this.mStarted || force) && maskSurface != null && maskSurface.isValid()) {
            if (this.mRecorderToken != null) {
                Trace.traceBegin(8L, "LayerRecorder.updateMaskSC");
                if (!this.mMaskSurfaceControl.isSameSurface(maskSurface) || force) {
                    Trace.traceBegin(8L, "LayerRecorder.update, surfaceControl:" + this.mMaskSurfaceControl + ", mRecorderId:" + this.mRecorderId);
                    if (this.mMaskSurfaceControl.isValid()) {
                        this.mTransaction.setRecorderLayerMask(this.mMaskSurfaceControl, 0).apply(false);
                    }
                    this.mTransaction.setRecorderLayerMask(maskSurface, this.mRecorderId).apply(false);
                    LogUtils.i(TAG, "LayerRecorder reMasked.");
                    this.mMaskSurfaceControl.copyFrom(maskSurface, "Lr_update");
                    Trace.traceEnd(8L);
                }
                Trace.traceEnd(8L);
                return;
            }
            LogUtils.i(TAG, "No display token, LayerRecorder not stopped.");
        }
    }

    public void update(SurfaceControl maskSurface, int flag) {
        if (this.mRecorderToken != null && this.mStarted && maskSurface != null && maskSurface.isValid()) {
            update(maskSurface, true);
            LayerRecorderControl.setLayerRecorderState(this.mRecorderToken, new LayerRecorderControl.LayerRecorderState.Builder().setFlags(flag).build());
            this.mFlags = flag;
        }
    }

    public void updateFlag(int flag) {
        if (this.mRecorderToken != null) {
            LayerRecorderControl.setLayerRecorderState(this.mRecorderToken, new LayerRecorderControl.LayerRecorderState.Builder().setFlags(flag).build());
            update(this.mMaskSurfaceControl, true);
            this.mFlags = flag;
        }
    }

    public void updateIgnoreLayers(String[] ignoreLayers) {
        if (this.mRecorderToken != null) {
            LayerRecorderControl.setLayerRecorderState(this.mRecorderToken, new LayerRecorderControl.LayerRecorderState.Builder().setIgnoreLayerNames(ignoreLayers).build());
            update(this.mMaskSurfaceControl, true);
        }
    }

    public void start(OnLayerUpdateListener listener, SurfaceControl maskSC, boolean usePreserved) {
        VLog.i(TAG, "LR start, LR:" + this + ", mStarted:" + this.mStarted + ", mLayerAvailable:" + this.mHasLayerUpdate + ", usePreserved:" + usePreserved + ", mRecorderSurface:" + this.mRecorderSurface + ", mRecorderToken:" + this.mRecorderToken);
        this.mStarted = this.mRecorderSurface.register(listener);
        if (!this.mStarted) {
            startInternal();
            this.mHasLayerUpdate = false;
            this.mStarted = true;
        } else {
            update(maskSC);
        }
        if (this.mHasLayerUpdate) {
            listener.onLayerUpdated();
            LogUtils.i(TAG, "Frame already available.");
        } else if (usePreserved) {
            if (this.mRecorderSurface.getTextureLayer(false) != null) {
                listener.onLayerUpdated();
                LogUtils.i(TAG, "Use preserved frame.");
            } else {
                listener.onLayerUpdated();
                LogUtils.i(TAG, "No preserved frame.");
            }
        }
    }

    public void stop(OnLayerUpdateListener listener) {
        VLog.i(TAG, "LR stop, LR: " + this);
        if (this.mStarted && this.mRecorderSurface.unregister(listener)) {
            stopInternal();
            this.mStarted = false;
        }
    }

    public void destroy() {
        synchronized (this.mLock) {
            if (this.mRecorderToken != null) {
                Trace.traceBegin(8L, "LayerRecorder.destroy");
                LayerRecorderControl.destroyLayerRecorder(this.mRecorderToken);
                this.mRecorderToken = null;
                Trace.traceEnd(8L);
                LogUtils.i(TAG, "destroyed recorder = " + this.mRecorderToken);
            }
            if (!this.mPreserveTexture) {
                this.mRecorderSurface.release();
            } else {
                this.mRecorderSurface.resetState();
            }
            this.mMaskSurfaceControl.release();
            remove(this);
        }
    }

    public void updateLayerRecorderFrameRate(final float frameRate) {
        this.mHandler.post(new Runnable() { // from class: com.vivo.blur.composition.LayerRecorder$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateLayerRecorderFrameRate$0(frameRate);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateLayerRecorderFrameRate$0(float frameRate) {
        if (this.mRecorderToken != null) {
            LayerRecorderControl.setLayerRecorderState(this.mRecorderToken, new LayerRecorderControl.LayerRecorderState.Builder().setFrameRate(frameRate).build());
        }
    }

    public void updateLayerRecorderSourceCrop(final Rect sourceCrop) {
        this.mHandler.post(new Runnable() { // from class: com.vivo.blur.composition.LayerRecorder$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateLayerRecorderSourceCrop$1(sourceCrop);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateLayerRecorderSourceCrop$1(Rect sourceCrop) {
        if (this.mRecorderToken != null) {
            LayerRecorderControl.setLayerRecorderState(this.mRecorderToken, new LayerRecorderControl.LayerRecorderState.Builder().setSourceCrop(sourceCrop).build());
        }
    }

    public void updateLayerRecorderBlurred(final LayerRecorderControl.BlurExtensions extensions) {
        this.mHandler.post(new Runnable() { // from class: com.vivo.blur.composition.LayerRecorder$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateLayerRecorderBlurred$2(extensions);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateLayerRecorderBlurred$2(LayerRecorderControl.BlurExtensions extensions) {
        if (this.mRecorderToken != null) {
            LayerRecorderControl.setLayerRecorderState(this.mRecorderToken, new LayerRecorderControl.LayerRecorderState.Builder().setBlurExtensions(extensions).build());
        }
    }

    public void updateLayer(boolean drawBehind) {
        this.mRecorderSurface.updateLayer();
    }

    public TextureLayer getUpdatedTextureLayer(boolean drawBehind) {
        return this.mRecorderSurface.getTextureLayer(drawBehind);
    }

    public void setupTextureLayer(HardwareRenderer hardwareRenderer) {
        this.mRecorderSurface.setupTextureLayer(hardwareRenderer);
    }

    public void drawLayers(Canvas canvas, boolean drawBehind) {
        this.mRecorderSurface.drawLayers(canvas, drawBehind);
    }

    public String toString() {
        return "LayerRecorder{mName='" + this.mName + "', mHwRenderer=" + this.mHwRenderer + ", mMaskSurfaceControl=" + this.mMaskSurfaceControl + ", mRecorderId=" + this.mRecorderId + ", mTransformHint=" + this.mTransformHint + ", mSurfaceSize=" + this.mSurfaceSize + ", mUseBufferTransformHintFromDisplay=" + this.mUseBufferTransformHintFromDisplay + ", mFlags=" + this.mFlags + '}';
    }

    public static class RecorderSurface implements SurfaceTexture.OnFrameAvailableListener {
        private final Paint mDstOverPaint;
        private boolean mLayerAvailable;
        private LayerRecorder mLayerRecorder;
        private boolean mLayerUpdate;
        private final ArrayList<OnLayerUpdateListener> mListeners = new ArrayList<>();
        private final Object mLock;
        private Surface mSurface;
        private final Point mSurfaceSize;
        private SurfaceTexture mSurfaceTexture;
        private TextureLayer mTextureLayer;
        private final int mTransformHint;

        public String toString() {
            return "RecorderSurface{mSurface:" + this.mSurface + ",mSurfaceSize:" + this.mSurfaceSize + ",mSurfaceTexture:" + this.mSurfaceTexture + ", mTextureLayer:" + this.mTextureLayer + ",mLayerAvailable:" + this.mLayerAvailable + ",mLayerUpdate:" + this.mLayerUpdate + "}";
        }

        public RecorderSurface(Point size, LayerRecorder layerRecorder, Object lock, int transformHint) {
            Trace.traceBegin(8L, "LayerRecorder.initSurface");
            this.mSurfaceSize = size;
            this.mTransformHint = transformHint;
            this.mSurfaceTexture = new SurfaceTexture(false);
            this.mSurface = new Surface(this.mSurfaceTexture);
            this.mSurface.setSharedBufferModeEnabled(true);
            this.mSurfaceTexture.setDefaultBufferSize(size.x, size.y);
            updateSurface(layerRecorder);
            this.mLock = lock != null ? lock : new Object();
            this.mDstOverPaint = new Paint();
            this.mDstOverPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OVER));
            Trace.traceEnd(8L);
        }

        public void updateSurface(LayerRecorder layerRecorder) {
            this.mLayerRecorder = layerRecorder;
            if ((this.mTextureLayer == null || !this.mTextureLayer.isValidForUser()) && this.mLayerRecorder != null && this.mLayerRecorder.mHwRenderer != null) {
                this.mTextureLayer = this.mLayerRecorder.mHwRenderer.createTextureLayer();
            }
        }

        public void release() {
            if (this.mSurfaceTexture != null) {
                this.mSurfaceTexture.release();
                this.mSurfaceTexture = null;
            }
            if (this.mSurface != null) {
                this.mSurface.release();
                this.mSurface = null;
            }
            if (this.mTextureLayer != null) {
                this.mTextureLayer.detachSurfaceTexture();
                this.mTextureLayer.close();
                this.mTextureLayer = null;
            }
            this.mLayerRecorder = null;
        }

        private void initLayer(boolean drawBehind) {
            if (this.mTextureLayer == null) {
                LogUtils.e(LayerRecorder.TAG, "Error! mTextureLayer is null.");
            } else if (!this.mLayerAvailable && this.mSurfaceTexture != null) {
                this.mTextureLayer.setSurfaceTexture(this.mSurfaceTexture);
                this.mTextureLayer.setLayerPaint(drawBehind ? this.mDstOverPaint : null);
                this.mLayerAvailable = true;
            }
        }

        public void updateLayer() {
            if (this.mLayerAvailable && this.mLayerUpdate && this.mTextureLayer.isValidForUser()) {
                this.mTextureLayer.prepare(this.mSurfaceSize.x, this.mSurfaceSize.y, false);
                this.mTextureLayer.updateSurfaceTexture();
                this.mLayerUpdate = false;
                if (VivoBlur.ENABLE_LOG_ALL) {
                    LogUtils.i(LayerRecorder.TAG, "update layer content.");
                }
            }
        }

        public void drawLayers(Canvas canvas, boolean drawBehind) {
            initLayer(drawBehind);
            if (this.mLayerAvailable) {
                updateLayer();
                if (drawBehind) {
                    ((RecordingCanvas) canvas).drawTextureLayer(this.mTextureLayer);
                    if (this.mLayerRecorder != null && this.mLayerRecorder.mHasLayerUpdate) {
                        canvas.drawColor(-16777216, BlendMode.DST_OVER);
                        return;
                    }
                    return;
                }
                canvas.drawColor(-16777216);
                ((RecordingCanvas) canvas).drawTextureLayer(this.mTextureLayer);
            }
        }

        public TextureLayer getTextureLayer(boolean drawBehind) {
            initLayer(drawBehind);
            if (this.mLayerAvailable) {
                updateLayer();
            }
            return this.mTextureLayer;
        }

        public void setupTextureLayer(HardwareRenderer hardwareRenderer) {
            if (hardwareRenderer != null) {
                if (this.mTextureLayer == null || !this.mTextureLayer.isValidForUser()) {
                    this.mTextureLayer = hardwareRenderer.createTextureLayer();
                }
            }
        }

        public boolean register(OnLayerUpdateListener listener) {
            synchronized (this.mLock) {
                if (this.mListeners.isEmpty()) {
                    this.mListeners.add(listener);
                    this.mSurfaceTexture.setOnFrameAvailableListener(this);
                    this.mSurfaceTexture.setOnFrameReplacedUpdate(true);
                    this.mSurfaceTexture.promoteToHighPriorityCallback(true);
                    return false;
                }
                if (!this.mListeners.contains(listener)) {
                    this.mListeners.add(listener);
                }
                return true;
            }
        }

        public boolean unregister(OnLayerUpdateListener listener) {
            synchronized (this.mLock) {
                if (!this.mListeners.remove(listener) || !this.mListeners.isEmpty()) {
                    return false;
                }
                this.mSurfaceTexture.setOnFrameAvailableListener(null);
                this.mSurfaceTexture.setOnFrameReplacedUpdate(false);
                this.mSurfaceTexture.promoteToHighPriorityCallback(false);
                return true;
            }
        }

        public void resetState() {
            this.mListeners.clear();
            if (this.mSurfaceTexture != null) {
                this.mSurfaceTexture.setOnFrameAvailableListener(null);
                this.mSurfaceTexture.setOnFrameReplacedUpdate(false);
                this.mSurfaceTexture.promoteToHighPriorityCallback(false);
            }
            this.mLayerRecorder = null;
        }

        private void updateTexImage(SurfaceTexture surfaceTexture) {
            synchronized (this.mLock) {
                if (this.mLayerRecorder == null) {
                    return;
                }
                if (!this.mLayerRecorder.mHasLayerUpdate) {
                    this.mLayerRecorder.mHasLayerUpdate = true;
                }
                this.mLayerUpdate = true;
                this.mListeners.forEach(new Consumer() { // from class: com.vivo.blur.composition.LayerRecorder$RecorderSurface$$ExternalSyntheticLambda0
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        ((LayerRecorder.OnLayerUpdateListener) obj).onLayerUpdated();
                    }
                });
            }
        }

        @Override // android.graphics.SurfaceTexture.OnFrameAvailableListener
        public void onFrameAvailable(SurfaceTexture surfaceTexture) {
            Trace.traceBegin(8L, "LayerRecorder.onFrameAvailable");
            updateTexImage(surfaceTexture);
            Trace.traceEnd(8L);
        }
    }
}
