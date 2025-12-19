package android.view.blur;

import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.graphics.HardwareRenderer;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.graphics.TextureLayer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemProperties;
import android.os.Trace;
import android.util.ArraySet;
import android.util.FtDeviceInfo;
import android.view.IVivoViewTreeObserver;
import android.view.LayerRecorderControl;
import android.view.Surface;
import android.view.SurfaceControl;
import android.view.SurfaceView;
import android.view.ThreadedRenderer;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.VivoAsyncAnimBoost;
import android.view.WindowManager;
import android.view.blur.IVivoBlurRender;
import com.vivo.blur.VivoBlur;
import com.vivo.blur.composition.LayerRecorder;
import com.vivo.blur.internal.LogUtils;
import com.vivo.common.utils.VLog;
import com.vivo.fingerprint.FingerprintConstants;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/* loaded from: classes.dex */
public class VivoBlurRender implements IVivoBlurRender, ViewTreeObserver.OnPreDrawListener, LayerRecorder.OnLayerUpdateListener, VivoAsyncAnimBoost.TraversalCallback, IVivoViewTreeObserver.OnInvalidateListener, IVivoBlurRender.WallpaperSurfaceChangeListener {
    private TextureLayer mBackgroundTexture;
    private View mBlurRootView;
    private String[] mIgnoredLayerNames;
    private LayerRecorder mLayerRecorder;
    private LayerRecorder.RecorderSurface mRecorderSurface;
    private static final HashMap<String, Boolean> sPreserveTextureMap = new HashMap<>();
    private static final HashMap<String, Boolean> sUseBufferTransformHintFromDisplayMap = new HashMap<>();
    private static final HashMap<String, Boolean> sForceFullscreenVRIMap = new HashMap<>();
    private static final HashMap<String, Boolean> sRotationFixedVRIMap = new HashMap<>();
    private static final ArraySet<String> sOnlyUseWallpaperWindow = new ArraySet<>();
    private static final HashMap<String, Float> sDefaultFallbackAlphaMap = new HashMap<>();
    private static final ArraySet<String> sIgnoreBlackDisplayVRIs = new ArraySet<>();
    private static final ArraySet<String> sFlagKeepLayerCornerViews = new ArraySet<>();
    private static final ArraySet<String> sFlagKeepLayerShadowViews = new ArraySet<>();
    private static final ArraySet<String> sFlagIgnoreGeometryDirtyViews = new ArraySet<>();
    private static final HashMap<String, String[]> sIgnoredLayerNames = new HashMap<>();
    private final BlurViewGeometries mBlurViewGeometries = new BlurViewGeometries();
    private SurfaceView mCurrentSurfaceView = null;
    private long mBlurManagerId = 0;
    private final int[] mTmpLocation = new int[2];
    private final float[] mTmpLocationF = new float[2];
    private int mTmpLRFlag = 0;
    private final ArrayList<View> mTmpViews = new ArrayList<>();
    private final ArraySet<View> mInvalidatedViews = new ArraySet<>();
    private final Object mLock = new Object();
    private boolean mSuppressLayerRecorder = false;
    private Random mRandomTextureId = new Random();
    private int mDefaultLayerRecorderFrameRate = 240;
    private int mBlurViewRequestedLayerRecorderFrameRate = 240;
    public boolean mPreserveTexture = true;
    public boolean mOriginPreserveTexture = true;
    private WallpaperManager mWallpaperManager = null;
    public boolean mOnlyUseWallpaper = false;
    public final float[] mWallpaperOffset = new float[2];
    public boolean mForceDestroyTexture = false;
    public boolean mUseBufferTransformHintFromDisplay = false;
    public float mDefaultFallbackAlpha = 1.0f;
    private final FrameRateTracker mFrameRateTracker = new FrameRateTracker(FrameRateTracker.FRAME_RATE_TRACKER_DURATION);
    private final BlurRenderState mState = new BlurRenderState();
    private final BlurRenderState mLastState = new BlurRenderState();
    private final int IDLE_STATE_FRAME = 3;
    private final HashMap<Long, BlurViewGeometries.GroupApplyRecords> mTmpGroupRecord = new HashMap<>();
    private final SurfaceControl mMaskSurfaceControl = new SurfaceControl();
    private final SurfaceControl mWallpaperSurfaceControl = new SurfaceControl();
    private final SurfaceControl mIMELayeringTargetSurfaceControl = new SurfaceControl();
    private String mTargetSurfaceViewClassName = null;
    private final Rect mWallpaperFrame = new Rect();
    private boolean mForceRecording = false;
    private boolean mRotationFixedVRI = false;
    private boolean mForceFullScreen = false;
    private boolean mIsIMEWindow = false;
    private boolean mIgnoreBlackDisplay = false;
    private boolean mKeepLayerCorner = false;
    private boolean mKeepLayerShadow = false;
    private boolean mIgnoreGeometryDirty = true;
    public boolean mIgnoreWallpaperType = false;
    private final HardwareRenderer.BlurPreparedCallback mPrepareBlurContext = new HardwareRenderer.BlurPreparedCallback() { // from class: android.view.blur.VivoBlurRender.1
        public void onBlurPrepared(long nativeBlurRootPtr) {
            VivoBlurRender.this.markTraceBegin("VivoBlurRender.onBlurPrepared, mTextureId:" + VivoBlurRender.this.mState.mBackgroundTextureId + ", mBlurManagerId:" + VivoBlurRender.this.mBlurManagerId + ", nativeBlurRootPtr:" + nativeBlurRootPtr);
            VivoBlurRender.this.markTraceEnd();
            if (nativeBlurRootPtr != VivoBlurRender.this.mBlurManagerId) {
                return;
            }
            RenderNode.setBlurRootNodeProperties(nativeBlurRootPtr, VivoBlurRender.this.mState.mLastRootPosition.x, VivoBlurRender.this.mState.mLastRootPosition.y, VivoBlurRender.this.mState.mRotation, VivoBlurRender.this.getRotationMode(), VivoBlurRender.this.mState.mFullScreen, false);
            RenderNode.setBackgroundTexture(nativeBlurRootPtr, VivoBlurRender.this.mBackgroundTexture, VivoBlurRender.this.mState.mBackgroundTextureId);
        }
    };
    private final HardwareRenderer.BlurDrawnCallback mCheckBlurDrawnState = new AnonymousClass2();
    final Runnable registerTraversalCb = new Runnable() { // from class: android.view.blur.VivoBlurRender.3
        @Override // java.lang.Runnable
        public void run() {
            VivoAsyncAnimBoost.getInstance().registerTraversalCallback(VivoBlurRender.this);
        }
    };
    final Runnable unregisterTraversalCb = new Runnable() { // from class: android.view.blur.VivoBlurRender.4
        @Override // java.lang.Runnable
        public void run() {
            VivoAsyncAnimBoost.getInstance().unregisterTraversalCallback(VivoBlurRender.this);
        }
    };

    static {
        sPreserveTextureMap.put("com.bbk.launcher2", true);
        sPreserveTextureMap.put("com.android.launcher3", true);
        sPreserveTextureMap.put("com.vivo.gallery", true);
        if ("tablet".equals(FtDeviceInfo.getDeviceType())) {
            sPreserveTextureMap.put("com.vivo.hiboard", true);
        }
        sPreserveTextureMap.put("com.vivo.globalsearch", true);
        sUseBufferTransformHintFromDisplayMap.put("com.bbk.launcher2", true);
        sUseBufferTransformHintFromDisplayMap.put("com.android.launcher3", true);
        sUseBufferTransformHintFromDisplayMap.put("com.vivo.hiboard", false);
        sUseBufferTransformHintFromDisplayMap.put("com.vivo.globalsearch", true);
        sForceFullscreenVRIMap.put("NotificationShade", true);
        sForceFullscreenVRIMap.put("com.bbk.launcher2/com.bbk.launcher2.Launcher", true);
        sForceFullscreenVRIMap.put("com.vivo.globalsearch/com.vivo.globalsearch.SearchActivity", true);
        sForceFullscreenVRIMap.put("com.vivo.globalsearch/com.vivo.globalsearch.window", true);
        sForceFullscreenVRIMap.put("HiBoard", true);
        sForceFullscreenVRIMap.put("InputMethod", true);
        sRotationFixedVRIMap.put("VivoVolumeDialogImpl", true);
        sOnlyUseWallpaperWindow.add("com.bbk.launcher2/com.bbk.launcher2.Launcher");
        sOnlyUseWallpaperWindow.add("com.android.launcher3/com.android.launcher3.Launcher");
        sSpecificMaskSurfaceMap.put("com.vivo.gallery/com.android.gallery3d.vivo.NewPageActivity", new HashSet(Arrays.asList("com.android.gallery3d.ui.GLRootView")));
        sSpecificMaskSurfaceMap.put("com.vivo.gallery/com.android.gallery3d.vivo.GalleryTabActivity", new HashSet(Arrays.asList("com.android.gallery3d.ui.GLRootView", "com.baidu.mapcomplatform.comapi.map.GLMapView")));
        sSpecificMaskSurfaceMap.put("com.vivo.gallery/com.android.gallery3d.app.Gallery", new HashSet(Arrays.asList("com.android.gallery3d.ui.GLRootView")));
        sSpecificMaskSurfaceMap.put("com.vivo.weather/com.vivo.weather.WeatherMain", new HashSet(Arrays.asList("com.vivo.weather.dynamic.opengl.BackGroundSurfaceView")));
        sSpecificMaskSurfaceMap.put("com.bbk.appstore/com.bbk.appstore.ui.AppStoreTabActivity", new HashSet(Arrays.asList("io.flutter.embedding.android.FlutterSurfaceView")));
        sSpecificMaskSurfaceMap.put("com.vivo.gallery/com.android.gallery3d.vivo.online.ui.OnlineAgentActivity", new HashSet(Arrays.asList("com.android.gallery3d.ui.GLRootView")));
        sDefaultFallbackAlphaMap.put("com.vivo.gallery/com.android.gallery3d.vivo.GalleryTabActivity", Float.valueOf(0.95f));
        sDefaultFallbackAlphaMap.put("InputMethod", Float.valueOf(0.99f));
        sIMEWindowsMap.put("com.vivo.ai.ime.nex", "InputMethod");
        sIMEWindowsMap.put("com.vivo.ai.ime.pad", "InputMethod");
        sIgnoreBlackDisplayVRIs.add("NotificationShade");
        sIMELayeringTargetBlackList.add("com.vivo.globalsearch/com.vivo.globalsearch.SearchActivity");
        sIMELayeringTargetBlackList.add("com.android.camera/com.android.camera.CameraActivity");
        sIMELayeringTargetBlackList.add("com.bbk.launcher2/com.bbk.launcher2.Launcher");
        sIMELayeringTargetBlackList.add("com.vivo.connbase.connectcenter/com.vivo.connect.center.MainActivity");
        sFlagKeepLayerCornerViews.add("Taskbar All Apps");
        sFlagKeepLayerCornerViews.add("com.vivo.globalsearch/com.vivo.globalsearch.SearchActivity");
        sFlagKeepLayerCornerViews.add("com.vivo.connbase.connectcenter/com.vivo.connect.center.MainActivity");
        sFlagKeepLayerShadowViews.add("Taskbar All Apps");
        sFlagKeepLayerShadowViews.add("com.vivo.globalsearch/com.vivo.globalsearch.SearchActivity");
        sFlagKeepLayerShadowViews.add("com.vivo.connbase.connectcenter/com.vivo.connect.center.MainActivity");
        sFlagIgnoreGeometryDirtyViews.add("com.vivo.weather/com.vivo.weather.WeatherMain");
        sIgnoredLayerNames.put("com.vivo.globalsearch/com.vivo.globalsearch.SearchActivity", new String[]{"com.vivo.globalsearch.window"});
    }

    /* renamed from: android.view.blur.VivoBlurRender$2, reason: invalid class name */
    class AnonymousClass2 implements HardwareRenderer.BlurDrawnCallback {
        AnonymousClass2() {
        }

        public void onBlurDrawn(long nativeBlurRootPtr) {
            if (nativeBlurRootPtr != VivoBlurRender.this.mBlurManagerId) {
                return;
            }
            VivoBlurRender.this.mState.mFrameDrawnWithBackground = RenderNode.frameDrawnWithBackgroundTexture(nativeBlurRootPtr);
            if (!VivoBlurRender.this.mLastState.mFrameDrawnWithBackground && VivoBlurRender.this.mState.mFrameDrawnWithBackground) {
                Handler.getMain().postAtFrontOfQueue(new Runnable() { // from class: android.view.blur.VivoBlurRender$2$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onBlurDrawn$0();
                    }
                });
            }
            VivoBlurRender.this.markTraceBegin("VivoBlurRender.frameDrawnWithBackgroundTexture, FrameDrawn:" + VivoBlurRender.this.mState.mFrameDrawnWithBackground + ", mBlurManagerId:" + VivoBlurRender.this.mBlurManagerId + ", nativeBlurRootPtr:" + nativeBlurRootPtr);
            VivoBlurRender.this.markTraceEnd();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onBlurDrawn$0() {
            if (VivoBlurRender.this.mBlurRootView != null && VivoBlurRender.this.mBlurRootView.getViewRootImpl() != null) {
                VivoBlurRender.this.mBlurRootView.getViewRootImpl().getVivoInjectInstance().clearBackgroundBlurParamsNoDelay();
                VivoBlurRender.this.markTraceBegin("VivoBlurRender.onBlurDrawn, clearBackgroundBlurParams");
                VivoBlurRender.this.markTraceEnd();
            }
        }
    }

    public VivoBlurRender(View host) {
        this.mBlurRootView = host;
        if (this.mBlurRootView == null || !VivoBlur.ENABLE_BLUR) {
            return;
        }
        loadDefaultSettings();
    }

    public static boolean setBlurGeometryToRenderNode(View v, IVivoBlurRender.BlurGeometry blurGeometry) {
        if (v == null || v.getRenderNode() == null || blurGeometry == null) {
            return false;
        }
        if (blurGeometry.mGroupId > 0) {
            blurGeometry.mRuntimeField.mComputedGroupId = blurGeometry.mGroupId;
        }
        boolean res = v.getRenderNode().setBackdropBlurEffect(blurGeometry.mRuntimeField.mComputedGroupId, blurGeometry.mBlurRadius, blurGeometry.mDarkenPercent, blurGeometry.mBlurRegion, blurGeometry.mEnableG2Style ? blurGeometry.mCornerRadius * 1.0f : blurGeometry.mCornerRadius, blurGeometry.mBackgroundWindowScale, blurGeometry.mOptimizedKawaseBlurEnabled, blurGeometry.mForceUpdateBackground, blurGeometry.mNativeRuntimeShaderInstance, blurGeometry.mVibrancyEffectType, blurGeometry.mBlurredBackground, blurGeometry.mStyle, blurGeometry.mBlendWithBackground, blurGeometry.mGradientStartPoint, blurGeometry.mGradientEndPoint, blurGeometry.mGradientColor, blurGeometry.mNeedLayerRecorder, blurGeometry.mScale, blurGeometry.mThresholdOfGray, blurGeometry.mThresholdOfAreaGray, blurGeometry.mThresholdOfMax, blurGeometry.mLightMask, blurGeometry.mDarkMask, blurGeometry.mSaturation, blurGeometry.mMaskColor_1, blurGeometry.mMaskOpacity_1, blurGeometry.mMaskFusion_1, blurGeometry.mMaskColor_2, blurGeometry.mMaskOpacity_2, blurGeometry.mMaskFusion_2, blurGeometry.mFinalOpacity, blurGeometry.mFinalFusion, blurGeometry.mRuntimeField.mStopDraw ? 0.0f : blurGeometry.mAlpha / 255.0f, blurGeometry.mRequestedBlurFps, blurGeometry.mRuntimeField.mLowerContentUpdated, blurGeometry.mRuntimeField.mInvalidated, blurGeometry.mRuntimeField.mVisibleOnScreen, blurGeometry.mNativeNoiseBitmapHandle, blurGeometry.mFallbackMaskOpacity, blurGeometry.mVibrancyScaleFix, blurGeometry.mSuppressed, blurGeometry.mNativeVibrancyBackgroundBitmapHandle, blurGeometry.mClearGrayType, blurGeometry.mEnableG2Style, blurGeometry.mEnableClipWhenBlend);
        return res;
    }

    @Override // com.vivo.blur.composition.LayerRecorder.OnLayerUpdateListener
    public void onLayerUpdated() {
        markTraceBegin("VivoBlurRender.onLayerUpdated");
        if (VivoBlur.ENABLE_LOG_ALL) {
            LogUtils.i("VivoBlurRender", "onLayerUpdated.");
        }
        synchronized (this.mLock) {
            this.mState.mLayerDirty = true;
            if (!this.mState.mLayerDirtyOnce) {
                this.mState.mLayerDirtyOnce = true;
            }
            if (this.mState.mBackgroundTextureId == 0 || this.mState.mBackgroundTextureId >= 2147483647L) {
                this.mState.mBackgroundTextureId = initBackgroundTextureId();
            } else {
                this.mState.mBackgroundTextureId++;
            }
            if (this.mOnlyUseWallpaper && this.mWallpaperManager != null) {
                this.mWallpaperManager.getWallPaperOffset(this.mWallpaperOffset);
            }
            this.mBlurRootView.postInvalidate();
        }
        markTraceEnd();
    }

    private long initBackgroundTextureId() {
        return this.mRandomTextureId.nextLong(1L, 16129L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getRotationMode() {
        if (this.mRotationFixedVRI) {
            return 1;
        }
        return this.mForceFullScreen ? 2 : 0;
    }

    private boolean checkLocationChanged() {
        markTraceBegin("VivoBlurRender.checkLocationChanged");
        this.mBlurRootView.getRootView().getLocationOnScreen(this.mTmpLocation);
        boolean changed = false;
        if (this.mState.mLastRootPosition.x != this.mTmpLocation[0] || this.mState.mLastRootPosition.y != this.mTmpLocation[1]) {
            this.mState.mLastRootPosition.set(this.mTmpLocation[0], this.mTmpLocation[1]);
            changed = true;
        }
        int transformHint = getPromisingTransformHint();
        if (-1 != transformHint) {
            this.mState.mRotation = SurfaceControl.bufferTransformToRotation(transformHint);
        }
        if (this.mLastState.mRotation != this.mState.mRotation) {
            VLog.d("VivoBlurRender", "render rotation changed, from " + Surface.rotationToString(this.mLastState.mRotation) + ", to " + Surface.rotationToString(this.mState.mRotation));
            changed = true;
            markTraceBegin("VivoBlurRender.checkLocationChanged, render rotation changed, from " + Surface.rotationToString(this.mLastState.mRotation) + ", to " + Surface.rotationToString(this.mState.mRotation));
            markTraceEnd();
        }
        markTraceEnd();
        return changed;
    }

    private void updateLifeCycle() {
        if (this.mState.mAttachedToWindow && !this.mState.mInited) {
            onInit();
        }
        boolean isVisible = this.mBlurRootView.getWindowVisibility() == 0;
        if (this.mState.mInited && isVisible && !this.mState.mStarted) {
            onStart();
        } else if (!isVisible && this.mState.mStarted) {
            onStop();
        }
        if (!this.mState.mAttachedToWindow && this.mState.mInited) {
            if (this.mState.mStarted) {
                onStop();
            }
            onRelease();
        }
    }

    private void onInit() {
        initInternal();
    }

    private void initInternal() {
        markTraceBegin("initInternal");
        if (this.mLayerRecorder != null && !this.mLayerRecorder.isValid()) {
            this.mLayerRecorder.destroy();
            this.mLayerRecorder = null;
        }
        this.mState.mNeedRecordLayer |= this.mForceRecording;
        if (this.mLayerRecorder == null && this.mState.mNeedRecordLayer && this.mBlurRootView.getViewRootImpl() != null && this.mBlurRootView.getViewRootImpl().getSurfaceControl() != null && this.mBlurRootView.getViewRootImpl().getSurfaceControl().isValid()) {
            markTraceBegin("obtainLayerRecorder");
            LayerRecorderControl.LayerRecorderListener listener = new LayerRecorderControl.LayerRecorderListener(new LayerRecorderControl.LayerRecorderObserver() { // from class: android.view.blur.VivoBlurRender$$ExternalSyntheticLambda1
                public final void onRotationChanged(int i) {
                    this.f$0.lambda$initInternal$0(i);
                }
            });
            SurfaceControl surfaceControl = computeLayerRecorderMask();
            int flag = computeLayerRecorderFlag();
            boolean ignoreDestroyTexture = ignoreDestroyTexture() && !this.mForceDestroyTexture;
            this.mLayerRecorder = LayerRecorder.obtain(new LayerRecorder.CreationArgs.Builder().setUseHintFromDisplay(this.mUseBufferTransformHintFromDisplay).setOwner(this.mBlurRootView).setFrameRate(0.0f).setListener(listener).setLock(this.mLock).setPreserveTexture(this.mPreserveTexture).setRecorderSurface(ignoreDestroyTexture ? this.mRecorderSurface : null).setTransformHint(this.mRotationFixedVRI ? 0 : -1).setSurfaceControl(surfaceControl).setFlags(flag).build());
            this.mLayerRecorder.updateIgnoreLayers(this.mIgnoredLayerNames);
            this.mRecorderSurface = this.mLayerRecorder.getRecorderSurface();
            this.mFrameRateTracker.reset(this.mDefaultLayerRecorderFrameRate);
            VLog.i("VivoBlurRender", "LayerRecorder created for: " + this.mBlurRootView + ", LayerRecorder: " + this.mLayerRecorder);
            markTraceEnd();
        }
        this.mState.mInited = true;
        markTraceEnd();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initInternal$0(int transformHint) {
        int recordedLayerRotation = SurfaceControl.bufferTransformToRotation(transformHint);
        String info = "LayerRecorder-onRotationChanged, rotation = " + Surface.rotationToString(recordedLayerRotation);
        markTraceBegin(info);
        markTraceEnd();
        VLog.d("VivoBlurRender", info);
    }

    private SurfaceControl computeLayerRecorderMask() {
        if (this.mBlurRootView == null || this.mBlurRootView.getViewRootImpl() == null || this.mBlurRootView.getViewRootImpl().getSurfaceControl() == null) {
            return null;
        }
        if (this.mIsIMEWindow) {
            this.mBlurRootView.getViewRootImpl().getCurrentIMELayeringTarget(this.mIMELayeringTargetSurfaceControl);
            if (sIMELayeringTargetBlackList.contains(this.mIMELayeringTargetSurfaceControl.getName())) {
                this.mIMELayeringTargetSurfaceControl.release();
            }
            this.mMaskSurfaceControl.copyFrom(this.mIMELayeringTargetSurfaceControl, "initInternal_imeLayerTarget");
        }
        return this.mMaskSurfaceControl.isValid() ? this.mMaskSurfaceControl : this.mBlurRootView.getViewRootImpl().getSurfaceControl();
    }

    private int computeLayerRecorderFlag() {
        int flag;
        if (this.mMaskSurfaceControl.isValid()) {
            flag = this.mIsIMEWindow ? 2 : 4;
        } else {
            flag = this.mForceFullScreen ? FingerprintConstants.ACQUIRED_PALM_DETECT : 1;
        }
        if (this.mIgnoreBlackDisplay) {
            flag |= 2048;
        }
        if (this.mKeepLayerCorner) {
            flag |= 8192;
        }
        if (this.mKeepLayerShadow) {
            return flag | LayerRecorder.FLAG_KEEP_LAYER_SHADOW;
        }
        return flag;
    }

    private void onStart() {
        this.mState.mViewTreeInvalidated = true;
        this.mState.mFrameDrawnWithBackground = false;
        if (VivoAsyncAnimBoost.getExistedInstance() != null) {
            VivoAsyncAnimBoost.getExistedInstance().getHandler().post(this.registerTraversalCb);
        }
        if (!this.mState.mInited) {
            initInternal();
        }
        startInternal();
    }

    public void resetFrameDrawnWithBackgroundState() {
        this.mState.mFrameDrawnWithBackground = false;
    }

    private void startInternal() {
        markTraceBegin("startInternal");
        this.mState.mLayerDirty = false;
        VLog.i("VivoBlurRender", "startInternal, mLayerRecorder = " + this.mLayerRecorder);
        if (this.mLayerRecorder != null && this.mLayerRecorder.isValid()) {
            this.mLayerRecorder.start(this, computeLayerRecorderMask(), false);
            this.mLayerRecorder.update(computeLayerRecorderMask());
            this.mLayerRecorder.updateFlag(computeLayerRecorderFlag());
            initLrState();
        }
        this.mState.mStarted = true;
        this.mState.mFrameDrawnWithBackground = false;
        markTraceEnd();
    }

    private void onStop() {
        if (VivoAsyncAnimBoost.getExistedInstance() != null) {
            VivoAsyncAnimBoost.getExistedInstance().getHandler().post(this.unregisterTraversalCb);
        }
        if (this.mState.mStarted) {
            stopInternal();
        }
        if (this.mState.mInited) {
            releaseInternal();
        }
        releaseLrMasks();
    }

    private void stopInternal() {
        markTraceBegin("stopInternal");
        VLog.i("VivoBlurRender", "stopInternal, mLayerRecorder = " + this.mLayerRecorder);
        if (this.mLayerRecorder != null) {
            this.mLayerRecorder.stop(this);
            if (!this.mLayerRecorder.isValid()) {
                this.mLayerRecorder.destroy();
                this.mLayerRecorder = null;
            }
            resetLrState();
        }
        this.mState.mStarted = false;
        markTraceEnd();
    }

    private void onRelease() {
        if (this.mState.mInited) {
            releaseInternal();
        }
    }

    private void releaseInternal() {
        markTraceBegin("releaseInternal");
        VLog.i("VivoBlurRender", "stopInternal, mLayerRecorder = " + this.mLayerRecorder);
        if (this.mLayerRecorder != null) {
            this.mLayerRecorder.destroy();
            this.mLayerRecorder = null;
        }
        resetLrState();
        this.mState.mInited = false;
        markTraceEnd();
    }

    private void initLrState() {
        this.mState.mIsLayerRecording = true;
        this.mState.mLayerDirtyOnce = false;
        this.mState.mFrameDrawnWithBackground = false;
        if (!ignoreDestroyTexture() && this.mState.mSuppressLayerRecorder == this.mLastState.mSuppressLayerRecorder) {
            this.mState.mBackgroundTextureId = 0L;
        }
    }

    private void resetLrState() {
        this.mState.mIsLayerRecording = false;
        this.mState.mLayerDirtyOnce = false;
        this.mState.mFrameDrawnWithBackground = false;
        if (!ignoreDestroyTexture() && this.mState.mSuppressLayerRecorder == this.mLastState.mSuppressLayerRecorder) {
            this.mState.mBackgroundTextureId = 0L;
        }
    }

    public boolean onInvalidate(View target, Rect dirty) {
        synchronized (this.mLock) {
            if (this.mState.mStarted && target != null) {
                target.setInvalidateForBlur(true);
                this.mInvalidatedViews.add(target);
            }
        }
        return true;
    }

    @Override // android.view.ViewTreeObserver.OnPreDrawListener
    public boolean onPreDraw() {
        synchronized (this.mLock) {
            try {
                if (!this.mState.mHaveSize) {
                    return true;
                }
                updateLifeCycle();
                if (!this.mState.mStarted) {
                    return true;
                }
                onPrepareToDraw();
                return true;
            } finally {
                this.mLastState.copyFrom(this.mState);
                this.mInvalidatedViews.clear();
            }
        }
    }

    public boolean isBlurReadyToShow() {
        return true;
    }

    public void onSurfaceViewSurfaceControlChange(SurfaceView surfaceView, SurfaceControl surfaceControl) {
        if (this.mBlurRootView != null && this.mBlurRootView.getViewRootImpl() != null) {
            boolean surfaceViewMatches = surfaceView.getClass().getName().equals(this.mTargetSurfaceViewClassName);
            if (!surfaceViewMatches) {
                HashSet<String> svNameSet = (HashSet) sSpecificMaskSurfaceMap.get(this.mBlurRootView.getViewRootImpl().getTitle().toString());
                surfaceViewMatches = svNameSet != null && svNameSet.contains(surfaceView.getClass().getName());
            }
            LogUtils.d("VivoBlurRender", "onSurfaceViewSurfaceControlChange: VRI:" + ((Object) this.mBlurRootView.getViewRootImpl().getTitle()) + ", svName:" + surfaceView.getClass().getName() + ", SurfaceControl:" + surfaceControl + ", match:" + surfaceViewMatches);
            if (surfaceViewMatches) {
                markTraceBegin("onSurfaceViewSurfaceControlChange, surfaceControl:" + surfaceControl);
                VLog.i("VivoBlurRender", "onSurfaceViewSurfaceControlChange, surfaceView:" + surfaceView + ", surfaceControl:" + surfaceControl);
                if ((surfaceControl != null && surfaceControl.isValid()) || surfaceView == this.mCurrentSurfaceView) {
                    onLRMaskChange(surfaceView, surfaceControl);
                }
                markTraceEnd();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onLRMaskChange(SurfaceView surfaceView, SurfaceControl maskSurfaceControl) {
        boolean validMask = false;
        boolean defaultFlagChange = (this.mMaskSurfaceControl.isValid() && (maskSurfaceControl == null || !maskSurfaceControl.isValid())) || !(this.mMaskSurfaceControl.isValid() || maskSurfaceControl == null || !maskSurfaceControl.isValid());
        if (maskSurfaceControl != null && maskSurfaceControl.isValid()) {
            this.mMaskSurfaceControl.copyFrom(maskSurfaceControl, "onLRMaskChange");
            this.mCurrentSurfaceView = surfaceView;
            validMask = this.mMaskSurfaceControl.isValid();
        } else if (this.mCurrentSurfaceView == surfaceView) {
            this.mCurrentSurfaceView = null;
        }
        if (!validMask) {
            this.mMaskSurfaceControl.copyFrom(new SurfaceControl(), "onLRMaskChange_Invalid");
        }
        if (this.mLayerRecorder == null || !this.mLayerRecorder.isValid() || defaultFlagChange) {
            resetRecordingState(true);
            VLog.i("VivoBlurRender", "LayerRecorder reset when onLRMaskChange for: " + this.mBlurRootView + ", LayerRecorder: " + this.mLayerRecorder);
            return;
        }
        this.mTmpLRFlag = this.mLayerRecorder.getFlags();
        if (validMask) {
            this.mTmpLRFlag &= -2;
            this.mTmpLRFlag |= this.mIsIMEWindow ? 2 : 4;
            this.mLayerRecorder.update(this.mMaskSurfaceControl, this.mTmpLRFlag);
        } else if (this.mBlurRootView.getViewRootImpl() != null && this.mBlurRootView.getViewRootImpl().getSurfaceControl().isValid()) {
            this.mTmpLRFlag &= -3;
            this.mTmpLRFlag &= -5;
            this.mTmpLRFlag &= -9;
            this.mTmpLRFlag &= -17;
            this.mTmpLRFlag = 1 | this.mTmpLRFlag;
            this.mLayerRecorder.update(this.mBlurRootView.getViewRootImpl().getSurfaceControl(), this.mTmpLRFlag);
        }
    }

    private boolean onPrepareToDraw() {
        boolean canPrepareDraw = this.mState.mStarted;
        if (!canPrepareDraw) {
            return false;
        }
        updateBlurGeometries(false);
        return true;
    }

    private void updateBlurGeometries(boolean onAnimBoostThread) {
        this.mState.mBlurViewCount = this.mBlurViewGeometries.size();
        if (!needsBlurRender()) {
            resetBlurRenderState();
        } else if (onAnimBoostThread) {
            this.mState.mVisibleAnimBoostBlurViewCount = 0;
            updateBlurGeometriesForAnimBoost();
        } else {
            this.mState.mVisibleBlurViewCount = 0;
            updateBlurGeometries();
        }
    }

    private boolean checkTrimMemory() {
        if ((this.mState.mBlurViewCount <= 0 && this.mLastState.mBlurViewCount > 0) || (this.mLastState.getVisibleViewCount() > 0 && this.mState.getVisibleViewCount() == 0)) {
            trimMemory(20);
            return true;
        }
        return false;
    }

    private void trimMemory(int level) {
        markTraceBegin("blur caused trimMemory, level:" + level);
        ThreadedRenderer.trimMemory(level);
        markTraceEnd();
    }

    public void informLayoutRootView(int l, int t, int r, int b) {
        if (!VivoBlur.ENABLE_BLUR) {
            return;
        }
        markTraceBegin("VivoBlurRender.informLayoutRootView");
        if (r - l > 0 && b - t > 0) {
            this.mState.mHaveSize = true;
        }
        markTraceEnd();
    }

    public void informSizeChanged(int w, int h, int oldw, int oldh) {
        if (!VivoBlur.ENABLE_BLUR) {
            return;
        }
        markTraceBegin("VivoBlurRender.informSizeChanged");
        synchronized (this.mLock) {
            if (w > 0 && h > 0) {
                this.mState.mHaveSize = true;
                VLog.i("VivoBlurRender", "onSizeChanged, w = " + w + ", h = " + h + ", oldW = " + oldw + ", oldh = " + oldh + ", mInited = " + this.mState.mInited + ", mStarted = " + this.mState.mStarted);
                resetRecordingState(true);
                VLog.d("VivoBlurRender", "LayerRecorder reset when informSizeChanged for: " + this.mBlurRootView + ", LayerRecorder: " + this.mLayerRecorder);
            } else {
                VLog.i("VivoBlurRender", "onSizeChanged, w = " + w + ", h = " + h + ", oldW = " + oldw + ", oldh = " + oldh + ", mInited = " + this.mState.mInited + ", mStarted = " + this.mState.mStarted);
                resetRecordingState(true);
                VLog.d("VivoBlurRender", "LayerRecorder reset when informSizeChanged for: " + this.mBlurRootView + ", LayerRecorder: " + this.mLayerRecorder);
            }
        }
        markTraceEnd();
    }

    public void informAttachedToWindow() {
        if (!VivoBlur.ENABLE_BLUR) {
            return;
        }
        markTraceBegin("VivoBlurRender.informAttachedToWindow");
        VLog.i("VivoBlurRender", "informAttachedToWindow, mBlurRootView = " + this.mBlurRootView);
        synchronized (this.mLock) {
            this.mState.mAttachedToWindow = true;
            this.mBlurRootView.getViewTreeObserver().addOnPreDrawListener(this);
            this.mBlurRootView.getViewTreeObserver().addOnInvalidateListener(this);
        }
        markTraceEnd();
    }

    public void informDetachedFromWindow() {
        if (!VivoBlur.ENABLE_BLUR) {
            return;
        }
        markTraceBegin("VivoBlurRender.informDetachedFromWindow");
        VLog.i("VivoBlurRender", "informDetachedFromWindow, mBlurRootView = " + this.mBlurRootView);
        synchronized (this.mLock) {
            this.mState.mAttachedToWindow = false;
            updateLifeCycle();
            this.mBlurRootView.getViewTreeObserver().removeOnInvalidateListener(this);
            this.mBlurRootView.getViewTreeObserver().removeOnPreDrawListener(this);
        }
        markTraceEnd();
    }

    private void updateBlurGeometries() {
        int i;
        boolean needLayerRecorder;
        boolean needBlurBackground;
        boolean updated;
        boolean updated2;
        Iterator<Map.Entry<View, IVivoBlurRender.BlurGeometry>> it;
        markTraceBegin("VivoBlurRender.updateBlurGeometries, root:" + this.mBlurRootView);
        boolean needLayerRecorder2 = false;
        boolean needBlurBackground2 = false;
        boolean changePreserveTexture = false;
        IVivoBlurRender.BlurGeometry blurredGeometry = null;
        int maxFps = Integer.MIN_VALUE;
        boolean z = true;
        boolean z2 = false;
        boolean rootViewUpdated = this.mState.mViewTreeInvalidated || checkLocationChanged();
        boolean updated3 = rootViewUpdated || this.mState.mLayerDirty;
        markTraceBegin("VivoBlurRender.updateBlurGeometries, initial BlurGeometries, size:" + this.mBlurViewGeometries.size());
        Iterator<Map.Entry<View, IVivoBlurRender.BlurGeometry>> it2 = this.mBlurViewGeometries.entrySet().iterator();
        while (it2.hasNext()) {
            Map.Entry<View, IVivoBlurRender.BlurGeometry> e = it2.next();
            View v = e.getKey();
            IVivoBlurRender.BlurGeometry blurGeometry = e.getValue();
            if (blurGeometry == null || v == null) {
                updated3 = updated3;
                it2 = it2;
                z2 = false;
            } else {
                blurGeometry.mRuntimeField.mVisibleOnScreen = z2;
                if (!v.isAttachedToWindow() || v.getRootView() != this.mBlurRootView) {
                    updated2 = updated3;
                    it = it2;
                } else {
                    Object parent = v.getParent();
                    updated2 = updated3;
                    if (blurGeometry.mGroupId > 0) {
                        it = it2;
                        blurGeometry.mRuntimeField.mComputedGroupId = blurGeometry.mGroupId;
                    } else {
                        it = it2;
                        if (parent instanceof View) {
                            blurGeometry.mRuntimeField.mComputedGroupId = ((View) parent).getRenderNode().mNativeRenderNode;
                        } else {
                            blurGeometry.mRuntimeField.mComputedGroupId = v.getRenderNode().mNativeRenderNode;
                        }
                    }
                    blurGeometry.mRuntimeField.mVisibleOnScreen = v.isVisibleToUser();
                    if (blurGeometry.mRuntimeField.mVisibleOnScreen && blurGeometry.mNeedLayerRecorder) {
                        needLayerRecorder2 = true;
                        this.mState.mVisibleBlurViewCount++;
                        if (blurGeometry.mBlurredBackground) {
                            needBlurBackground2 = true;
                            blurredGeometry = blurGeometry;
                        }
                    }
                }
                if (blurGeometry.mAllowPreservedTexture == null) {
                    blurGeometry.mAllowPreservedTexture = Boolean.valueOf(this.mOriginPreserveTexture);
                }
                changePreserveTexture |= Boolean.TRUE.equals(blurGeometry.mAllowPreservedTexture);
                updated3 = updated2;
                it2 = it;
                z2 = false;
            }
        }
        boolean updated4 = updated3;
        this.mPreserveTexture = changePreserveTexture;
        resetLayerRecorderPreserveTexture();
        markTraceEnd();
        markTraceBegin("VivoBlurRender.updateBlurGeometries, needLayerRecorder:" + needLayerRecorder2 + ", needBlurBackground:" + needBlurBackground2);
        boolean needLayerRecorder3 = needLayerRecorder2 | this.mForceRecording;
        this.mState.mNeedRecordLayer = needLayerRecorder3;
        this.mState.mBlurredBackground = needBlurBackground2;
        this.mState.mSuppressLayerRecorder = this.mSuppressLayerRecorder;
        boolean hasSpecificMask = this.mMaskSurfaceControl.isValid();
        if (this.mLayerRecorder != null && this.mState.mRotation != SurfaceControl.bufferTransformToRotation(this.mLayerRecorder.getTransformHint()) && !hasSpecificMask && !this.mRotationFixedVRI) {
            resetRecordingState(true);
            VLog.i("VivoBlurRender", "LayerRecorder reset when rotationChanged for: " + this.mBlurRootView + ", LayerRecorder: " + this.mLayerRecorder);
        }
        updateLayerRecorderRecordingState(needLayerRecorder3 && !this.mSuppressLayerRecorder, needBlurBackground2, blurredGeometry);
        markTraceEnd();
        if (this.mLayerRecorder != null && this.mState.mIsLayerRecording) {
            this.mBackgroundTexture = this.mLayerRecorder.getUpdatedTextureLayer(false);
        }
        markTraceBegin("VivoBlurRender.updateBlurGeometries, apply blur effects");
        for (Map.Entry<View, IVivoBlurRender.BlurGeometry> e2 : this.mBlurViewGeometries.entrySet()) {
            View v2 = e2.getKey();
            IVivoBlurRender.BlurGeometry blurGeometry2 = e2.getValue();
            if (blurGeometry2 != null && v2 != null) {
                if (v2.isAttachedToWindow() && v2.getRootView() == this.mBlurRootView) {
                    blurGeometry2.mRuntimeField.mUsingPreservedBackground = usingPreservedBackground(blurGeometry2);
                    if (blurGeometry2.mRuntimeField.mVisibleOnScreen) {
                        if (blurGeometry2.mNeedNoDelayBlur && blurGeometry2.mNeedLayerRecorder && this.mState.mFrameDrawnWithBackground) {
                            markTraceBegin("VivoBlurRender.updateBlurGeometries, clearWindowBlurEffect for " + v2);
                            markTraceEnd();
                            v2.clearWindowBlurEffect();
                            v2.requestLayout();
                            blurGeometry2.mNeedNoDelayBlur = false;
                        }
                        blurGeometry2.mRuntimeField.mInvalidated = (isViewInvalidate(v2) || Boolean.TRUE.equals(blurGeometry2.mRuntimeField.mInvalidatedByBlurGeometryChange.get())) ? z : false;
                        if (!blurGeometry2.mNeedLayerRecorder || blurGeometry2.mBlendWithBackground || blurGeometry2.mForceUpdateBackground) {
                            updated = updated4;
                            this.mTmpViews.clear();
                            this.mTmpViews.add(v2);
                            blurGeometry2.mRuntimeField.mLowerContentUpdated = updated || checkInvalidateTraversal(this.mBlurRootView, this.mTmpViews);
                        } else {
                            updated = updated4;
                            blurGeometry2.mRuntimeField.mLowerContentUpdated = updated;
                        }
                        if (blurGeometry2.mRequestedBlurFps > maxFps) {
                            maxFps = blurGeometry2.mRequestedBlurFps;
                        }
                        if (this.mState.mBlurredBackground != blurGeometry2.mBlurredBackground) {
                            blurGeometry2.mBlurredBackground = this.mState.mBlurredBackground;
                        }
                        if (this.mDefaultFallbackAlpha != 1.0f && blurGeometry2.mNeedLayerRecorder) {
                            blurGeometry2.mFallbackMaskOpacity = this.mDefaultFallbackAlpha;
                        } else {
                            blurGeometry2.mFallbackMaskOpacity = 1.0f;
                        }
                        blurGeometry2.mRuntimeField.mInvalidatedByBlurGeometryChange.set(false);
                        updated4 = updated;
                        z = true;
                    }
                } else {
                    updated = updated4;
                    updated4 = updated;
                    z = true;
                }
            }
            updated4 = updated4;
            z = true;
        }
        this.mTmpGroupRecord.clear();
        for (Map.Entry<View, IVivoBlurRender.BlurGeometry> e3 : this.mBlurViewGeometries.entrySet()) {
            View v3 = e3.getKey();
            IVivoBlurRender.BlurGeometry blurGeometry3 = e3.getValue();
            if (blurGeometry3 != null && v3 != null) {
                if (!v3.isAttachedToWindow() || v3.getRootView() != this.mBlurRootView) {
                    needLayerRecorder = needLayerRecorder3;
                    needBlurBackground = needBlurBackground2;
                    needLayerRecorder3 = needLayerRecorder;
                    needBlurBackground2 = needBlurBackground;
                } else if (blurGeometry3.mRuntimeField.mVisibleOnScreen) {
                    long groupId = blurGeometry3.mGroupId;
                    needLayerRecorder = needLayerRecorder3;
                    BlurViewGeometries.GroupApplyRecords record = this.mTmpGroupRecord.get(Long.valueOf(groupId));
                    if (record == null) {
                        record = new BlurViewGeometries.GroupApplyRecords();
                    }
                    if (!blurGeometry3.mRuntimeField.mInvalidated || record.mInvalidatedApplied) {
                        needBlurBackground = needBlurBackground2;
                    } else {
                        needBlurBackground = needBlurBackground2;
                        this.mBlurViewGeometries.applyToGroup(groupId, new Consumer() { // from class: android.view.blur.VivoBlurRender$$ExternalSyntheticLambda2
                            @Override // java.util.function.Consumer
                            public final void accept(Object obj) {
                                VivoBlurRender.lambda$updateBlurGeometries$1((Map.Entry) obj);
                            }
                        });
                        record.mInvalidatedApplied = true;
                    }
                    if (blurGeometry3.mRuntimeField.mLowerContentUpdated && !record.mLowerContentUpdatedApplied) {
                        this.mBlurViewGeometries.applyToGroup(groupId, new Consumer() { // from class: android.view.blur.VivoBlurRender$$ExternalSyntheticLambda3
                            @Override // java.util.function.Consumer
                            public final void accept(Object obj) {
                                VivoBlurRender.lambda$updateBlurGeometries$2((Map.Entry) obj);
                            }
                        });
                        record.mLowerContentUpdatedApplied = true;
                    }
                    this.mTmpGroupRecord.put(Long.valueOf(groupId), record);
                    needLayerRecorder3 = needLayerRecorder;
                    needBlurBackground2 = needBlurBackground;
                }
            }
        }
        for (Map.Entry<View, IVivoBlurRender.BlurGeometry> e4 : this.mBlurViewGeometries.entrySet()) {
            View v4 = e4.getKey();
            IVivoBlurRender.BlurGeometry blurGeometry4 = e4.getValue();
            if (blurGeometry4 != null && v4 != null && v4.isAttachedToWindow() && v4.getRootView() == this.mBlurRootView && blurGeometry4.mRuntimeField.mVisibleOnScreen) {
                markTraceBegin("VivoBlurRender.updateBlurGeometries, suppressed:" + blurGeometry4.mSuppressed + ", invalidate:" + blurGeometry4.mRuntimeField.mInvalidated + ", lowerContentUpdated:" + blurGeometry4.mRuntimeField.mLowerContentUpdated);
                markTraceEnd();
                blurGeometry4.mRuntimeField.mStopDraw = ignorePreservedBackground(blurGeometry4);
                if (setBlurGeometryToRenderNode(v4, blurGeometry4)) {
                    markTraceBegin("VivoBlurRender.updateBlurGeometries.setBackdropBlurEffect, blurRadius: " + blurGeometry4.mBlurRadius + ", scale: " + blurGeometry4.mBackgroundWindowScale);
                    markTraceEnd();
                }
            }
        }
        markTraceEnd();
        clearInvalidatedViewsTraversal();
        markTraceBegin("VivoBlurRender.updateBlurGeometries, modulate LayerRecorder fps");
        long currentTime = System.currentTimeMillis();
        if (maxFps < 240 && maxFps > 0) {
            this.mBlurViewRequestedLayerRecorderFrameRate = maxFps;
        } else {
            this.mBlurViewRequestedLayerRecorderFrameRate = 240;
        }
        if (useSpecificLayerRecorderFrameRate()) {
            int specificLayerRecorderFrameRate = getSpecificLayerRecorderFrameRate();
            if (this.mFrameRateTracker.getFrameRate() != specificLayerRecorderFrameRate) {
                this.mFrameRateTracker.reset(specificLayerRecorderFrameRate);
            }
            if (!this.mFrameRateTracker.isFrameLimited(currentTime)) {
                i = 240;
            } else {
                i = specificLayerRecorderFrameRate;
            }
            onLayerRecorderFrameRateChange(i);
        } else {
            onLayerRecorderFrameRateChange(240);
        }
        if (this.mState.mLayerDirty) {
            this.mFrameRateTracker.recordFrameTime(currentTime);
            if (this.mState.mLastMaxBlurFps > 0 && this.mState.mLastMaxBlurFps < 240) {
                long idleInterval = (long) ((3.0f / this.mState.mLastMaxBlurFps) * 1000.0f);
                this.mState.mNextFrameRecordRequestTime = currentTime + idleInterval;
            } else {
                this.mState.mNextFrameRecordRequestTime = Long.MAX_VALUE;
            }
        }
        if (currentTime >= this.mState.mNextFrameRecordRequestTime) {
            markTraceBegin("requestRecordNewFrame");
            requestRecordNewFrame();
            markTraceEnd();
            this.mState.mNextFrameRecordRequestTime = Long.MAX_VALUE;
        }
        markTraceEnd();
        if (this.mBlurRootView != null && this.mBlurRootView.getThreadedRenderer() != null) {
            VivoBlurFrameCallback callback = VivoBlurFrameCallback.acquire(false);
            callback.addBlurPreparedCallback(this.mPrepareBlurContext);
            callback.addBlurDrawnCallback(this.mCheckBlurDrawnState);
            this.mBlurManagerId = callback.apply(this.mBlurRootView.getThreadedRenderer());
        }
        if (rootViewUpdated) {
            markTraceBegin("VivoBlurRender.updateBlurGeometries, invalidate root view");
            this.mBlurRootView.postInvalidate();
            markTraceEnd();
        }
        this.mState.mLayerDirty = false;
        this.mState.mViewTreeInvalidated = false;
        markTraceEnd();
    }

    static /* synthetic */ void lambda$updateBlurGeometries$1(Map.Entry viewBlurGeometryEntry) {
        if (((IVivoBlurRender.BlurGeometry) viewBlurGeometryEntry.getValue()).mRuntimeField.mVisibleOnScreen) {
            ((IVivoBlurRender.BlurGeometry) viewBlurGeometryEntry.getValue()).mRuntimeField.mInvalidated = true;
        }
    }

    static /* synthetic */ void lambda$updateBlurGeometries$2(Map.Entry viewBlurGeometryEntry) {
        if (((IVivoBlurRender.BlurGeometry) viewBlurGeometryEntry.getValue()).mRuntimeField.mVisibleOnScreen) {
            ((IVivoBlurRender.BlurGeometry) viewBlurGeometryEntry.getValue()).mRuntimeField.mLowerContentUpdated = true;
        }
    }

    private void onLayerRecorderFrameRateChange(int fps) {
        if (this.mLayerRecorder != null) {
            if (fps < 0 || fps >= 240) {
                fps = 0;
            }
            if (fps != this.mState.mLastMaxBlurFps) {
                markTraceBegin("VivoBlurRender.onLayerRecorderFrameRateChange, fps: " + fps);
                VLog.d("VivoBlurRender", "onLayerRecorderFrameRateChange, LayerRecorder = " + this.mLayerRecorder + ", fps:" + fps);
                this.mLayerRecorder.updateLayerRecorderFrameRate(fps);
                this.mState.mLastMaxBlurFps = fps;
                markTraceEnd();
            }
        }
    }

    private void updateBlurGeometriesForAnimBoost() {
        markTraceBegin("VivoBlurRender.updateBlurGeometriesForAnimBoost");
        boolean needLayerRecorder = false;
        boolean needBlurBackground = false;
        IVivoBlurRender.BlurGeometry blurredGeometry = null;
        markTraceBegin("VivoBlurRender.updateBlurGeometriesForAnimBoost, initial BlurGeometries, size:" + this.mBlurViewGeometries.size());
        Iterator<Map.Entry<View, IVivoBlurRender.BlurGeometry>> it = this.mBlurViewGeometries.entrySet().iterator();
        while (true) {
            boolean z = false;
            if (!it.hasNext()) {
                break;
            }
            Map.Entry<View, IVivoBlurRender.BlurGeometry> e = it.next();
            View v = e.getKey();
            IVivoBlurRender.BlurGeometry blurGeometry = e.getValue();
            if (blurGeometry != null && v != null && !Boolean.FALSE.equals(blurGeometry.mRuntimeField.mInvalidatedByBlurGeometryChange.get())) {
                if (blurGeometry.mGroupId > 0) {
                    blurGeometry.mRuntimeField.mComputedGroupId = blurGeometry.mGroupId;
                } else {
                    blurGeometry.mRuntimeField.mComputedGroupId = -1L;
                }
                IVivoBlurRender.BlurGeometry.BlurRuntimeField blurRuntimeField = blurGeometry.mRuntimeField;
                if (blurGeometry.mAlpha > 0.0f && (blurGeometry.mBackgroundWindowScale != 1.0f || blurGeometry.mBlurRadius > 0.0f || blurGeometry.mStyle > 0 || blurGeometry.mNativeRuntimeShaderInstance != 0)) {
                    z = true;
                }
                blurRuntimeField.mVisibleOnScreen = z;
                this.mState.mVisibleAnimBoostBlurViewCount++;
                if (blurGeometry.mRuntimeField.mVisibleOnScreen && blurGeometry.mNeedLayerRecorder) {
                    needLayerRecorder = true;
                    if (blurGeometry.mBlurredBackground) {
                        needBlurBackground = true;
                        blurredGeometry = blurGeometry;
                    }
                }
            }
        }
        markTraceEnd();
        markTraceBegin("VivoBlurRender.updateBlurGeometriesForAnimBoost, needLayerRecorder:" + needLayerRecorder + ", needBlurBackground:" + needBlurBackground);
        boolean needLayerRecorder2 = needLayerRecorder | this.mForceRecording;
        this.mState.mNeedRecordLayer |= needLayerRecorder2;
        this.mState.mBlurredBackground |= needBlurBackground;
        if (needLayerRecorder2) {
            updateLayerRecorderRecordingState(needLayerRecorder2 && !this.mSuppressLayerRecorder, needBlurBackground, blurredGeometry);
        }
        markTraceEnd();
        if (this.mLayerRecorder != null && this.mState.mIsLayerRecording) {
            this.mBackgroundTexture = this.mLayerRecorder.getUpdatedTextureLayer(false);
        }
        markTraceBegin("VivoBlurRender.updateBlurGeometriesForAnimBoost, apply blur effects");
        for (Map.Entry<View, IVivoBlurRender.BlurGeometry> e2 : this.mBlurViewGeometries.entrySet()) {
            View v2 = e2.getKey();
            IVivoBlurRender.BlurGeometry blurGeometry2 = e2.getValue();
            if (blurGeometry2 != null && v2 != null) {
                blurGeometry2.mRuntimeField.mUsingPreservedBackground = usingPreservedBackground(blurGeometry2);
                boolean z2 = blurGeometry2.mRuntimeField.mVisibleOnScreen;
                if (!Boolean.FALSE.equals(blurGeometry2.mRuntimeField.mInvalidatedByBlurGeometryChange.get())) {
                    blurGeometry2.mRuntimeField.mInvalidated = Boolean.TRUE.equals(blurGeometry2.mRuntimeField.mInvalidatedByBlurGeometryChange.get());
                    blurGeometry2.mRuntimeField.mLowerContentUpdated = true;
                    markTraceBegin("VivoBlurRender.updateBlurGeometriesForAnimBoost, suppressed:" + blurGeometry2.mSuppressed + ", invalidate:" + blurGeometry2.mRuntimeField.mInvalidated + ", lowerContentUpdated:" + blurGeometry2.mRuntimeField.mLowerContentUpdated);
                    markTraceEnd();
                    if (this.mState.mBlurredBackground != blurGeometry2.mBlurredBackground) {
                        blurGeometry2.mBlurredBackground = this.mState.mBlurredBackground;
                    }
                    blurGeometry2.mRuntimeField.mStopDraw = ignorePreservedBackground(blurGeometry2);
                    if (setBlurGeometryToRenderNode(v2, blurGeometry2)) {
                        markTraceBegin("VivoBlurRender.updateBlurGeometriesForAnimBoost.setBackdropBlurEffect, blurRadius: " + blurGeometry2.mBlurRadius + ", scale: " + blurGeometry2.mBackgroundWindowScale);
                        v2.getRenderNode().damageAnimBoostBlurProperties();
                        markTraceEnd();
                    }
                    blurGeometry2.mRuntimeField.mInvalidatedByBlurGeometryChange.set(false);
                }
            }
        }
        markTraceEnd();
        if (this.mBlurRootView != null && this.mBlurRootView.getThreadedRenderer() != null) {
            VivoBlurFrameCallback callback = VivoBlurFrameCallback.acquire(true);
            callback.addBlurPreparedCallback(this.mPrepareBlurContext);
            callback.addBlurDrawnCallback(this.mCheckBlurDrawnState);
            this.mBlurManagerId = callback.apply(this.mBlurRootView.getThreadedRenderer());
        }
        markTraceEnd();
    }

    private void updateLayerRecorderRecordingState(boolean needRecording) {
        updateLayerRecorderRecordingState(needRecording, false, null);
    }

    private void updateLayerRecorderRecordingState(boolean needRecording, boolean needBlurBackground, IVivoBlurRender.BlurGeometry geometry) {
        markTraceBegin("VivoBlurRender.updateLayerRecorderRecordingState, needRecording:" + needRecording);
        if (needRecording) {
            if (this.mLayerRecorder == null || !this.mLayerRecorder.isValid()) {
                resetRecordingState(false);
                VLog.i("VivoBlurRender", "LayerRecorder reset when updateLayerRecorderRecordingState for: " + this.mBlurRootView + ", LayerRecorder: " + this.mLayerRecorder);
            }
            if (this.mLayerRecorder != null && this.mLayerRecorder.isValid()) {
                if (!this.mState.mIsLayerRecording) {
                    this.mLayerRecorder.start(this, computeLayerRecorderMask(), false);
                    this.mLayerRecorder.update(computeLayerRecorderMask());
                    this.mLayerRecorder.updateFlag(computeLayerRecorderFlag());
                    initLrState();
                }
                if (needBlurBackground && geometry != null) {
                    LayerRecorderControl.BlurExtensions.Builder builder = new LayerRecorderControl.BlurExtensions.Builder();
                    builder.setBlurRadius(geometry.mBlurRadius * 500.0f).setStyle(geometry.mStyle).setGradientRect(geometry.mGradientStartPoint.x, geometry.mGradientStartPoint.y, geometry.mGradientEndPoint.x, geometry.mGradientEndPoint.y).setGradientColor(geometry.mGradientColor).setSaturation(geometry.mSaturation).setMaskColor1(geometry.mMaskColor_1).setMaskColor2(geometry.mMaskColor_2).setOpacity(geometry.mMaskOpacity_1, geometry.mMaskOpacity_2, geometry.mFinalOpacity).setFusionType(geometry.mMaskFusion_1, geometry.mMaskFusion_2, geometry.mFinalFusion).setWindowScale(geometry.mScale).setThreshold(geometry.mThresholdOfGray, geometry.mThresholdOfAreaGray, geometry.mThresholdOfMax).setDarkenMask(geometry.mLightMask, geometry.mDarkMask).setDarkenPercent(geometry.mDarkenPercent);
                    this.mLayerRecorder.updateLayerRecorderBlurred(builder.build());
                } else {
                    this.mLayerRecorder.updateLayerRecorderBlurred(new LayerRecorderControl.BlurExtensions.Builder().build());
                }
            } else {
                VLog.e("VivoBlurRender", "resetRecordingState, but mLayerRecorder still null or not valid!");
            }
        } else if (this.mLayerRecorder != null && this.mState.mIsLayerRecording) {
            this.mLayerRecorder.stop(this);
            if (!this.mLayerRecorder.isValid()) {
                this.mLayerRecorder.destroy();
                this.mLayerRecorder = null;
            }
            resetLrState();
        }
        markTraceEnd();
    }

    private int getPromisingTransformHint() {
        if (this.mBlurRootView != null && this.mBlurRootView.getViewRootImpl() != null) {
            if (this.mUseBufferTransformHintFromDisplay) {
                return this.mBlurRootView.getViewRootImpl().getPreTransformHit();
            }
            if (this.mBlurRootView.getViewRootImpl().getSurfaceControl() != null && this.mBlurRootView.getViewRootImpl().getSurfaceControl().isValid()) {
                return this.mBlurRootView.getViewRootImpl().getSurfaceControl().getTransformHint();
            }
            return -1;
        }
        return -1;
    }

    private boolean checkInvalidateTraversal(View root, ArrayList<View> targets) {
        if (targets.contains(root)) {
            targets.remove(root);
            if (targets.size() == 0) {
                return false;
            }
        }
        if (isViewInvalidate(root) && root.isVisibleToUser()) {
            return true;
        }
        if (!(root instanceof ViewGroup)) {
            return false;
        }
        boolean invalidate = false;
        int childCount = ((ViewGroup) root).getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = ((ViewGroup) root).getChildAt(i);
            invalidate |= checkInvalidateTraversal(child, targets);
            if (invalidate || targets.size() == 0) {
                break;
            }
        }
        return invalidate;
    }

    private void clearInvalidatedViewsTraversal(View root) {
        if (root != null) {
            root.setInvalidateForBlur(false);
        }
        if (root instanceof ViewGroup) {
            int childCount = ((ViewGroup) root).getChildCount();
            for (int i = 0; i < childCount; i++) {
                View child = ((ViewGroup) root).getChildAt(i);
                clearInvalidatedViewsTraversal(child);
            }
        }
    }

    private void clearInvalidatedViewsTraversal() {
        Iterator<View> it = this.mInvalidatedViews.iterator();
        while (it.hasNext()) {
            View v = it.next();
            if (v != null) {
                v.setInvalidateForBlur(false);
            }
        }
        this.mInvalidatedViews.clear();
    }

    private boolean isViewInvalidate(View view) {
        if (view != null && view.getInvalidateForBlur()) {
            this.mInvalidatedViews.add(view);
            return true;
        }
        return false;
    }

    public void setBackdropBlurEffect(View v, IVivoBlurRender.BlurGeometry blurGeometry) {
        if (blurGeometry == null) {
            return;
        }
        synchronized (this.mLock) {
            if (blurGeometry.mStyle > 0) {
                BlurMaterial.resolveBlurGeometryByStyle(blurGeometry, blurGeometry.mStyle);
            }
            this.mBlurViewGeometries.put(v, blurGeometry);
            invalidateWhenBlurGeometryUpdated(v);
        }
    }

    public void setBlurInvalidated(View v) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null) {
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setBlurredBackground(View v, boolean blurredBackground) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mBlurredBackground != blurredBackground) {
                blurGeometry.mBlurredBackground = blurredBackground;
                invalidateWhenBlurGeometryUpdated(v);
                LogUtils.d("VivoBlurRender", "setBlurredBackground, invalidated");
            }
        }
    }

    public void setBlurCustomized(View v, float blurRadius, float saturation, int maskColor1, float maskOpacity1, int maskFusion1, int maskColor2, float maskOpacity2, int maskFusion2, float finalOpacity, int finalFusion) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && (blurGeometry.mBlurRadius != blurRadius || blurGeometry.mSaturation != saturation || blurGeometry.mMaskColor_1 != maskColor1 || blurGeometry.mMaskOpacity_1 != maskOpacity1 || blurGeometry.mMaskFusion_1 != maskFusion1 || blurGeometry.mMaskColor_2 != maskColor2 || blurGeometry.mMaskOpacity_2 != maskOpacity2 || blurGeometry.mMaskFusion_2 != maskFusion2 || blurGeometry.mFinalOpacity != finalOpacity || blurGeometry.mFinalFusion != finalFusion)) {
                blurGeometry.mBlurRadius = blurRadius;
                blurGeometry.mSaturation = saturation;
                blurGeometry.mMaskColor_1 = maskColor1;
                blurGeometry.mMaskOpacity_1 = maskOpacity1;
                blurGeometry.mMaskFusion_1 = maskFusion1;
                blurGeometry.mMaskColor_2 = maskColor2;
                blurGeometry.mMaskOpacity_2 = maskOpacity2;
                blurGeometry.mMaskFusion_2 = maskFusion2;
                blurGeometry.mFinalOpacity = finalOpacity;
                blurGeometry.mFinalFusion = finalFusion;
                invalidateWhenBlurGeometryUpdated(v);
                LogUtils.d("VivoBlurRender", "setBlurCustomized, invalidated");
            }
        }
    }

    public void setFallbackMaskOpacity(View v, float opacity) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mFallbackMaskOpacity != opacity) {
                blurGeometry.mFallbackMaskOpacity = opacity;
                invalidateWhenBlurGeometryUpdated(v);
                LogUtils.d("VivoBlurRender", "setFallbackMaskOpacity, invalidated");
            }
        }
    }

    public void setBlurAlpha(View v, float alpha) {
        if (alpha < 0.0f || alpha > 1.0f) {
            throw new IllegalArgumentException("BlurAlpha should be in [0.f, 1.f]");
        }
        synchronized (this.mLock) {
            int alphaConverted = (int) (255.0f * alpha);
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mAlpha != alphaConverted) {
                blurGeometry.mAlpha = alphaConverted;
                invalidateWhenBlurGeometryUpdated(v);
                LogUtils.d("VivoBlurRender", "setBlurAlpha = " + alpha + ", invalidated");
            }
        }
    }

    public void setBlurBackgroundScale(View v, float scale) {
        if (scale <= 0.0f) {
            throw new IllegalArgumentException("BlurBackgroundScale should be > 0");
        }
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mBackgroundWindowScale != scale) {
                blurGeometry.mBackgroundWindowScale = scale;
                invalidateWhenBlurGeometryUpdated(v);
                LogUtils.d("VivoBlurRender", "setBlurBackgroundScale = " + scale + ", invalidated");
            }
        }
    }

    public void setBlurScale(View v, float scale) {
        if (scale <= 0.0f) {
            throw new IllegalArgumentException("BlurScale should be > 0");
        }
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mScale != scale) {
                blurGeometry.mScale = scale;
                invalidateWhenBlurGeometryUpdated(v);
                LogUtils.d("VivoBlurRender", "setBlurScale = " + scale + ", invalidated");
            }
        }
    }

    public void setBlurMaskColor(View v, int thresholdOfGray, int thresholdOfAreaGray, float thresholdOfMax, int lightMask, int darkMask) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && (blurGeometry.mThresholdOfGray != thresholdOfGray || blurGeometry.mThresholdOfAreaGray != thresholdOfAreaGray || blurGeometry.mThresholdOfMax != thresholdOfMax || blurGeometry.mLightMask != lightMask || blurGeometry.mDarkMask != darkMask)) {
                blurGeometry.mThresholdOfGray = thresholdOfGray;
                blurGeometry.mThresholdOfAreaGray = thresholdOfAreaGray;
                blurGeometry.mThresholdOfMax = thresholdOfMax;
                blurGeometry.mLightMask = lightMask;
                blurGeometry.mDarkMask = darkMask;
                invalidateWhenBlurGeometryUpdated(v);
                LogUtils.d("VivoBlurRender", "setBlurMaskColor, invalidated");
            }
        }
    }

    public void setBlurMaskFusion(View v, float saturation, int maskColor1, float maskOpacity1, int maskFusion1, int maskColor2, float maskOpacity2, int maskFusion2, float finalOpacity, int finalFusion) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && (blurGeometry.mSaturation != saturation || blurGeometry.mMaskColor_1 != maskColor1 || blurGeometry.mMaskOpacity_1 != maskOpacity1 || blurGeometry.mMaskFusion_1 != maskFusion1 || blurGeometry.mMaskColor_2 != maskColor2 || blurGeometry.mMaskOpacity_2 != maskOpacity2 || blurGeometry.mMaskFusion_2 != maskFusion2 || blurGeometry.mFinalOpacity != finalOpacity || blurGeometry.mFinalFusion != finalFusion)) {
                blurGeometry.mSaturation = saturation;
                blurGeometry.mMaskColor_1 = maskColor1;
                blurGeometry.mMaskOpacity_1 = maskOpacity1;
                blurGeometry.mMaskFusion_1 = maskFusion1;
                blurGeometry.mMaskColor_2 = maskColor2;
                blurGeometry.mMaskOpacity_2 = maskOpacity2;
                blurGeometry.mMaskFusion_2 = maskFusion2;
                blurGeometry.mFinalOpacity = finalOpacity;
                blurGeometry.mFinalFusion = finalFusion;
                invalidateWhenBlurGeometryUpdated(v);
                LogUtils.d("VivoBlurRender", "setBlurMaskFusion, invalidated");
            }
        }
    }

    public void setMaxBlurFps(View v, int maxFps) {
        if (maxFps <= 0 || maxFps > 240) {
            throw new IllegalArgumentException("MaxBlurFps should be in (0, 240]; if you want to suppress blur updating temporally, use `View.setMaterialUpdateSuppressed` instead!");
        }
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mRequestedBlurFps != maxFps) {
                blurGeometry.mRequestedBlurFps = maxFps;
                invalidateWhenBlurGeometryUpdated(v);
                LogUtils.i("VivoBlurRender", "VivoBlurRender setMaxBlurFps: " + maxFps);
            }
        }
    }

    public void clearBackdropBlurEffect(View v) {
        synchronized (this.mLock) {
            this.mBlurViewGeometries.remove(v);
            invalidateWhenBlurGeometryUpdated(v);
        }
    }

    public void forceUpdateBackdropBlurEffectBackground(View thisView, boolean force) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(thisView);
            if (blurGeometry != null && blurGeometry.mForceUpdateBackground != force) {
                blurGeometry.mForceUpdateBackground = force;
                invalidateWhenBlurGeometryUpdated(thisView);
            }
        }
    }

    public void suppressBlurUpdate(View v, final boolean suppress) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mSuppressed != suppress) {
                blurGeometry.mSuppressed = suppress;
                this.mBlurViewGeometries.applyToPeers(v, new Consumer() { // from class: android.view.blur.VivoBlurRender$$ExternalSyntheticLambda0
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        ((IVivoBlurRender.BlurGeometry) ((Map.Entry) obj).getValue()).mSuppressed = suppress;
                    }
                });
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setBlurRegion(View v, RectF rect, float radius) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && (blurGeometry.mBlurRegion != rect || blurGeometry.mCornerRadius != radius)) {
                blurGeometry.mBlurRegion = rect;
                blurGeometry.mCornerRadius = radius;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setBlurCornerRadius(View v, float radius) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mCornerRadius != radius) {
                blurGeometry.mCornerRadius = radius;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setBlurGroupId(View v, int groupID) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mGroupId != groupID) {
                this.mBlurViewGeometries.changeGroupId(v, blurGeometry, blurGeometry.mGroupId, groupID);
                blurGeometry.mGroupId = groupID;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setBlurRadius(View v, float blurRadius) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mBlurRadius != blurRadius) {
                blurGeometry.mBlurRadius = blurRadius;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void enableBlurG2Style(View v, boolean enable) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mEnableG2Style != enable) {
                blurGeometry.mEnableG2Style = enable;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void enableClipWhenBlend(View v, boolean enable) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mEnableClipWhenBlend != enable) {
                blurGeometry.mEnableClipWhenBlend = enable;
                VLog.d("VivoBlurRender", "blurGeometry.enableClipWhenBlend=" + blurGeometry.mEnableClipWhenBlend);
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setBlurDarkenPercent(View v, float darkenPercent) {
        if (darkenPercent > 1.0f || darkenPercent < 0.0f) {
            throw new IllegalArgumentException("BlurDarkenPercent should be in [0.f, 1.f]");
        }
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mDarkenPercent != darkenPercent) {
                blurGeometry.mDarkenPercent = darkenPercent;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setVibrancyScaleFix(View v, float scaleFix) {
        if (scaleFix < 0.0f) {
            throw new IllegalArgumentException("VibrancyScaleFix should be greater than 0");
        }
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mVibrancyScaleFix != scaleFix) {
                blurGeometry.mVibrancyScaleFix = scaleFix;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setBlurGradient(View v, float x0, float y0, float x1, float y1, int color) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && (blurGeometry.mGradientStartPoint.x != x0 || blurGeometry.mGradientStartPoint.y != y0 || blurGeometry.mGradientEndPoint.x != x1 || blurGeometry.mGradientEndPoint.y != y0 || blurGeometry.mGradientColor != color)) {
                blurGeometry.mGradientColor = color;
                blurGeometry.mGradientStartPoint.x = x0;
                blurGeometry.mGradientStartPoint.y = y0;
                blurGeometry.mGradientEndPoint.x = x1;
                blurGeometry.mGradientEndPoint.y = y1;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setVibrancyEffect(View v, long nativeRuntimeShader, int type) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && (blurGeometry.mNativeRuntimeShaderInstance != nativeRuntimeShader || blurGeometry.mVibrancyEffectType != type)) {
                blurGeometry.mNativeRuntimeShaderInstance = nativeRuntimeShader;
                blurGeometry.mVibrancyEffectType = type;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setMaterialNoise(View v, long noiseHandle) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mNativeNoiseBitmapHandle != noiseHandle) {
                blurGeometry.mNativeNoiseBitmapHandle = noiseHandle;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setGrayClear(View v, int clearGrayType) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mClearGrayType != clearGrayType) {
                blurGeometry.mClearGrayType = clearGrayType;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setVibrancyBackground(View v, long bitmapHandle) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && blurGeometry.mNativeVibrancyBackgroundBitmapHandle != bitmapHandle) {
                blurGeometry.mNativeVibrancyBackgroundBitmapHandle = bitmapHandle;
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setGlobalRecordingFrameRate(int frameRate) {
        if (this.mDefaultLayerRecorderFrameRate != frameRate) {
            this.mDefaultLayerRecorderFrameRate = frameRate;
            this.mFrameRateTracker.reset(frameRate);
            this.mBlurRootView.postInvalidate();
        }
    }

    public void setPreserveTexture(boolean preserve) {
        this.mPreserveTexture = preserve;
        if (!this.mPreserveTexture) {
            this.mState.mBackgroundTextureId = 0L;
        }
    }

    public void forceIgnoreWallpaperType(boolean ignoreWallpaperType) {
        this.mIgnoreWallpaperType = ignoreWallpaperType;
    }

    public void setForceRecording(boolean forceRecording) {
        this.mForceRecording = forceRecording;
    }

    public void setSuppressLayerRecorder(boolean suppress) {
        this.mSuppressLayerRecorder = suppress;
    }

    public boolean requestRecordNewFrame() {
        synchronized (this.mLock) {
            if (this.mLayerRecorder == null || !this.mLayerRecorder.isValid() || !this.mState.mIsLayerRecording || this.mBlurRootView.getViewRootImpl() == null || this.mBlurRootView.getViewRootImpl().getSurfaceControl() == null) {
                return false;
            }
            boolean hasSpecificMask = this.mMaskSurfaceControl.isValid();
            this.mLayerRecorder.update(hasSpecificMask ? this.mMaskSurfaceControl : this.mBlurRootView.getViewRootImpl().getSurfaceControl(), true);
            return true;
        }
    }

    public void usePreservedTexture(View v, boolean usePreserved) {
        synchronized (this.mLock) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
            if (blurGeometry != null && !Boolean.valueOf(usePreserved).equals(blurGeometry.mAllowPreservedTexture)) {
                blurGeometry.mAllowPreservedTexture = Boolean.valueOf(usePreserved);
                invalidateWhenBlurGeometryUpdated(v);
            }
        }
    }

    public void setTargetingSurfaceView(final SurfaceView targetingSurfaceView) {
        Runnable setTargetingSurfaceView = new Runnable() { // from class: android.view.blur.VivoBlurRender$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$setTargetingSurfaceView$4(targetingSurfaceView);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            setTargetingSurfaceView.run();
        } else {
            Handler.getMain().post(setTargetingSurfaceView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setTargetingSurfaceView$4(SurfaceView targetingSurfaceView) {
        synchronized (this.mLock) {
            if (targetingSurfaceView != null) {
                SurfaceControl svSurfaceControl = targetingSurfaceView.getBlastSurfaceControl();
                this.mTargetSurfaceViewClassName = targetingSurfaceView.getClass().getName();
                onLRMaskChange(targetingSurfaceView, svSurfaceControl);
            } else {
                onLRMaskChange(null, null);
                this.mTargetSurfaceViewClassName = null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetRecordingState(boolean destroyTexture) {
        this.mForceDestroyTexture = destroyTexture;
        try {
            boolean oldStarted = this.mState.mStarted;
            boolean oldInited = this.mState.mInited;
            if (this.mState.mStarted) {
                stopInternal();
            }
            if (this.mState.mInited) {
                releaseInternal();
            }
            if (oldInited) {
                initInternal();
            }
            if (oldStarted) {
                startInternal();
            }
        } finally {
            resetLayerRecorderPreserveTexture();
            this.mForceDestroyTexture = false;
        }
    }

    private void resetLayerRecorderPreserveTexture() {
        if (this.mLayerRecorder != null) {
            this.mLayerRecorder.setPreserveTexture(this.mPreserveTexture);
        }
    }

    private boolean onAnimBoostThread() {
        return VivoAsyncAnimBoost.getExistedInstance() != null && Thread.currentThread() == VivoAsyncAnimBoost.getExistedInstance().getAnimLooper().getThread();
    }

    private boolean needsBlurRender() {
        return (this.mState.mBlurViewCount > 0 || this.mForceRecording) && this.mBlurRootView != null && this.mBlurRootView.isHardwareAccelerated();
    }

    private void resetBlurRenderState() {
        this.mState.mVisibleBlurViewCount = 0;
        this.mState.mVisibleAnimBoostBlurViewCount = 0;
        this.mState.mNeedRecordLayer = false;
        this.mState.mBlurredBackground = false;
        this.mState.mLayerDirty = false;
        this.mState.mViewTreeInvalidated = false;
        this.mState.mSuppressLayerRecorder = false;
        this.mState.mNextFrameRecordRequestTime = Long.MAX_VALUE;
        updateLayerRecorderRecordingState(false);
        this.mInvalidatedViews.clear();
    }

    private void invalidateWhenBlurGeometryUpdated(View v) {
        if (onAnimBoostThread()) {
            VivoAsyncAnimBoost.getExistedInstance().scheduleTraversal(this.mBlurRootView);
            v.getRenderNode().damageAnimBoostBlurProperties();
        } else {
            v.invalidateViewPropertyForUser();
        }
        IVivoBlurRender.BlurGeometry blurGeometry = this.mBlurViewGeometries.get(v);
        if (blurGeometry != null) {
            blurGeometry.mRuntimeField.mInvalidatedByBlurGeometryChange.set(true);
        }
    }

    @Override // android.view.VivoAsyncAnimBoost.TraversalCallback
    public void onTraversal() {
        synchronized (this.mLock) {
            try {
                try {
                    updateBlurGeometries(true);
                } finally {
                    this.mLastState.copyFrom(this.mState);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void destroy() {
        this.mBlurViewGeometries.clear();
        if (this.mLayerRecorder != null) {
            this.mLayerRecorder.destroy();
            this.mBackgroundTexture = null;
        }
        if (this.mRecorderSurface != null) {
            this.mRecorderSurface.release();
        }
        this.mTmpViews.clear();
        this.mTmpGroupRecord.clear();
        this.mInvalidatedViews.clear();
        releaseLrMasks();
        this.mWallpaperManager = null;
        this.mBlurRootView = null;
    }

    private void releaseLrMasks() {
        this.mMaskSurfaceControl.release();
        this.mWallpaperSurfaceControl.release();
        this.mIMELayeringTargetSurfaceControl.release();
    }

    private boolean useSpecificLayerRecorderFrameRate() {
        return (this.mDefaultLayerRecorderFrameRate < 240 && this.mDefaultLayerRecorderFrameRate > 0) || (this.mBlurViewRequestedLayerRecorderFrameRate < 240 && this.mBlurViewRequestedLayerRecorderFrameRate > 0);
    }

    private int getSpecificLayerRecorderFrameRate() {
        if (this.mDefaultLayerRecorderFrameRate < 240 && this.mDefaultLayerRecorderFrameRate > 0) {
            return this.mDefaultLayerRecorderFrameRate;
        }
        if (this.mBlurViewRequestedLayerRecorderFrameRate >= 240 || this.mBlurViewRequestedLayerRecorderFrameRate <= 0) {
            return 240;
        }
        return this.mBlurViewRequestedLayerRecorderFrameRate;
    }

    private boolean usingPreservedBackground(IVivoBlurRender.BlurGeometry geometry) {
        return this.mPreserveTexture && geometry.mNeedLayerRecorder && this.mBackgroundTexture != null && this.mBackgroundTexture.isValidForUser() && !this.mState.mLayerDirtyOnce;
    }

    private boolean ignorePreservedBackground(IVivoBlurRender.BlurGeometry geometry) {
        return geometry.mNeedLayerRecorder && (Boolean.FALSE.equals(geometry.mAllowPreservedTexture) || wallpaperOffsetChanged() || (geometry.mStyle < 0 && geometry.mBlurRadius < 0.2f)) && geometry.mRuntimeField.mUsingPreservedBackground;
    }

    private void loadDefaultSettings() {
        String packageName = null;
        if (this.mBlurRootView != null && this.mBlurRootView.getContext() != null) {
            packageName = this.mBlurRootView.getContext().getPackageName();
        }
        Boolean preserved = sPreserveTextureMap.get(packageName);
        this.mPreserveTexture = preserved != null ? preserved.booleanValue() : false;
        this.mOriginPreserveTexture = this.mPreserveTexture;
        Boolean useHintFromDisplay = sUseBufferTransformHintFromDisplayMap.get(packageName);
        this.mUseBufferTransformHintFromDisplay = useHintFromDisplay != null ? useHintFromDisplay.booleanValue() : false;
        ViewGroup.LayoutParams lp = this.mBlurRootView.getLayoutParams();
        if (lp instanceof WindowManager.LayoutParams) {
            String VriName = ((WindowManager.LayoutParams) lp).getTitle().toString();
            if (sOnlyUseWallpaperWindow.contains(VriName)) {
                this.mOnlyUseWallpaper = true;
            }
            Float defaultFallbackAlpha = sDefaultFallbackAlphaMap.get(VriName);
            if (defaultFallbackAlpha != null && 0.0f <= defaultFallbackAlpha.floatValue() && 1.0f >= defaultFallbackAlpha.floatValue()) {
                this.mDefaultFallbackAlpha = defaultFallbackAlpha.floatValue();
            }
            Boolean forceFullscreen = sForceFullscreenVRIMap.get(VriName);
            if (forceFullscreen != null && forceFullscreen.booleanValue()) {
                this.mForceFullScreen = true;
            }
            Boolean rotationFixed = sRotationFixedVRIMap.get(VriName);
            if (rotationFixed != null && rotationFixed.booleanValue()) {
                this.mRotationFixedVRI = true;
            }
            if (VriName.contains("PopupWindow")) {
                this.mRotationFixedVRI = true;
            }
            String IMEVriName = (String) sIMEWindowsMap.get(packageName);
            if (IMEVriName != null && IMEVriName.equals(VriName)) {
                this.mIsIMEWindow = true;
            }
            if (sIgnoreBlackDisplayVRIs.contains(VriName)) {
                this.mIgnoreBlackDisplay = true;
            }
            if (sFlagKeepLayerCornerViews.contains(VriName)) {
                this.mKeepLayerCorner = true;
            }
            if (sFlagKeepLayerShadowViews.contains(VriName)) {
                this.mKeepLayerShadow = true;
            }
            if (sFlagIgnoreGeometryDirtyViews.contains(VriName)) {
                this.mIgnoreGeometryDirty = false;
            }
            this.mIgnoredLayerNames = sIgnoredLayerNames.get(VriName);
        }
        if (this.mBlurRootView != null && this.mBlurRootView.getContext() != null && this.mOnlyUseWallpaper) {
            this.mWallpaperManager = WallpaperManager.getInstance(this.mBlurRootView.getContext());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void markTraceBegin(String msg) {
        if (VivoBlur.ENABLE_LOG_ALL) {
            Trace.traceBegin(8L, msg);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void markTraceEnd() {
        if (VivoBlur.ENABLE_LOG_ALL) {
            Trace.traceEnd(8L);
        }
    }

    public void dump(String prefix, PrintWriter writer) {
        String innerPrefix = prefix + "  ";
        writer.println(prefix + "VivoBlurRender:");
        writer.println(innerPrefix + "mBlurRootView=" + this.mBlurRootView);
        writer.println(innerPrefix + "mVisibleBlurViewCount=" + this.mLastState.mVisibleBlurViewCount);
        writer.println(innerPrefix + "mVisibleAnimBoostBlurViewCount=" + this.mLastState.mVisibleAnimBoostBlurViewCount);
        writer.println(innerPrefix + "mAttachedToWindow=" + this.mState.mAttachedToWindow);
        writer.println(innerPrefix + "mHaveSize=" + this.mState.mHaveSize);
        writer.println(innerPrefix + "mInited=" + this.mState.mInited);
        writer.println(innerPrefix + "mStarted=" + this.mState.mStarted);
        writer.println(innerPrefix + "mNeedRecordLayer=" + this.mState.mNeedRecordLayer);
        writer.println(innerPrefix + "mIsLayerRecording=" + this.mState.mIsLayerRecording);
        writer.println(innerPrefix + "mBlurredBackground=" + this.mState.mBlurredBackground);
        writer.println(innerPrefix + "mLastMaxBlurFps=" + this.mState.mLastMaxBlurFps);
        writer.println(innerPrefix + "mDefaultLayerRecorderFrameRate=" + this.mDefaultLayerRecorderFrameRate);
        writer.println(innerPrefix + "mRecordedLayerRotation=" + Surface.rotationToString(this.mState.mRotation));
        writer.println(innerPrefix + "mViewRootRotation=" + Surface.rotationToString(SurfaceControl.bufferTransformToRotation(getPromisingTransformHint())));
        writer.println(innerPrefix + "mViewRootSurfaceSize=" + ((this.mBlurRootView == null || this.mBlurRootView.getViewRootImpl() == null) ? "UNKNOWN" : this.mBlurRootView.getViewRootImpl().getSurfaceSize()));
        writer.println(innerPrefix + "mFullScreen=" + this.mState.mFullScreen);
        writer.println(innerPrefix + "mFrameDrawnWithBackground=" + this.mState.mFrameDrawnWithBackground);
        writer.println(innerPrefix + "mBackgroundTexture=" + ((this.mBackgroundTexture == null || !this.mBackgroundTexture.isValidForUser()) ? "Not Valid" : "Valid"));
        writer.println(innerPrefix + "mBlurViewGeometries=" + this.mBlurViewGeometries.size());
        for (Map.Entry<View, IVivoBlurRender.BlurGeometry> e : this.mBlurViewGeometries.entrySet()) {
            View v = e.getKey();
            IVivoBlurRender.BlurGeometry blurGeometry = e.getValue();
            String string = "null";
            writer.println(innerPrefix + "  View: " + (v != null ? v.toString() : "null"));
            StringBuilder sbAppend = new StringBuilder().append(innerPrefix).append("  |-BlurGeometry: ");
            if (blurGeometry != null) {
                string = blurGeometry.toString();
            }
            writer.println(sbAppend.append(string).toString());
        }
    }

    public void onWallpaperSurfaceChanged(boolean visible, SurfaceControl surfaceControl, Rect wallpaperFrame) {
        if (visible && this.mLayerRecorder != null) {
            if (surfaceControl.getTransformHint() != this.mLayerRecorder.getTransformHint() || (wallpaperFrame != null && !wallpaperFrame.equals(this.mWallpaperFrame))) {
                this.mWallpaperSurfaceControl.copyFrom(surfaceControl, "onWallpaperSurfaceChanged");
                this.mWallpaperFrame.set(wallpaperFrame);
                resetRecordingState(true);
                VLog.i("VivoBlurRender", "LayerRecorder reset when onWallpaperSurfaceChanged for: " + this.mBlurRootView + ", LayerRecorder: " + this.mLayerRecorder);
                return;
            }
            if (!this.mMaskSurfaceControl.isSameSurface(surfaceControl)) {
                this.mWallpaperSurfaceControl.copyFrom(surfaceControl, "onWallpaperSurfaceChanged");
                onLRMaskChange(null, this.mWallpaperSurfaceControl);
            }
        }
    }

    public void notifyScreenRotationAnimState(final int state) {
        this.mBlurRootView.getHandler().post(new Runnable() { // from class: android.view.blur.VivoBlurRender.5
            @Override // java.lang.Runnable
            public void run() {
                synchronized (VivoBlurRender.this.mLock) {
                    if (VivoBlurRender.this.mLayerRecorder == null || !VivoBlurRender.this.mLayerRecorder.isValid()) {
                        VivoBlurRender.this.resetRecordingState(true);
                        VLog.i("VivoBlurRender", "LayerRecorder reset when notifyScreenRotationAnimState for: " + VivoBlurRender.this.mBlurRootView + ", LayerRecorder: " + VivoBlurRender.this.mLayerRecorder);
                    }
                    if (VivoBlurRender.this.mLayerRecorder != null) {
                        VivoBlurRender.this.mTmpLRFlag = VivoBlurRender.this.mLayerRecorder.getFlags();
                        if (state == 1) {
                            VivoBlurRender.this.mTmpLRFlag &= -5;
                            VivoBlurRender.this.mTmpLRFlag |= 2;
                        } else if (state == 0) {
                            VivoBlurRender.this.mTmpLRFlag &= -3;
                            VivoBlurRender.this.mTmpLRFlag |= 4;
                        }
                        VivoBlurRender.this.mLayerRecorder.updateFlag(VivoBlurRender.this.mTmpLRFlag);
                    }
                    LogUtils.d("VivoBlurRender", "ScreenRotationAnim state: " + state);
                }
            }
        });
    }

    public void notifyIMELayeringTargetChanged(SurfaceControl imeLayerTarget, final boolean toHome) {
        synchronized (this.mLock) {
            if (this.mState.mStarted && needsBlurRender() && this.mState.mNeedRecordLayer && imeLayerTarget != null && !imeLayerTarget.isSameSurface(this.mIMELayeringTargetSurfaceControl)) {
                if (sIMELayeringTargetBlackList.contains(imeLayerTarget.getName())) {
                    imeLayerTarget.release();
                }
                this.mIMELayeringTargetSurfaceControl.copyFrom(imeLayerTarget, "onIMELayeringTargetChanged");
                this.mBlurRootView.getHandler().post(new Runnable() { // from class: android.view.blur.VivoBlurRender.6
                    @Override // java.lang.Runnable
                    public void run() {
                        synchronized (VivoBlurRender.this.mLock) {
                            VivoBlurRender.this.markTraceBegin("onIMELayeringTargetChanged, surfaceControl:" + VivoBlurRender.this.mIMELayeringTargetSurfaceControl);
                            if (!toHome) {
                                VivoBlurRender.this.onLRMaskChange(null, VivoBlurRender.this.mIMELayeringTargetSurfaceControl);
                            }
                            VivoBlurRender.this.markTraceEnd();
                        }
                    }
                });
            }
        }
    }

    private int getCurrentWallpaperType() {
        String wallpaperComponent;
        if (this.mBlurRootView == null || this.mBlurRootView.getDisplay() == null || this.mWallpaperManager == null) {
            return 0;
        }
        if (VivoBlur.IS_FOLD_SCREEN_DEVICE) {
            try {
                if (VivoBlur.isUnfoldState(this.mBlurRootView.getDisplay())) {
                    wallpaperComponent = this.mWallpaperManager.getIWallpaperManager().getComponentNameForDisplay(-2, 1073741825);
                } else {
                    wallpaperComponent = this.mWallpaperManager.getIWallpaperManager().getComponentNameForDisplay(-2, -2147483647);
                }
                if ("com.android.systemui/.ImageWallpaper".equals(wallpaperComponent)) {
                    return 0;
                }
                return 1;
            } catch (Exception e) {
                VLog.e("VivoBlurRender", "getCurrentWallpaperType exception: " + e);
                return 0;
            }
        }
        WallpaperInfo wallpaperInfo = this.mWallpaperManager.getWallpaperInfo();
        if (wallpaperInfo != null) {
            return 1;
        }
        return 0;
    }

    private boolean ignoreDestroyTexture() {
        return this.mPreserveTexture && (!this.mOnlyUseWallpaper || getCurrentWallpaperType() == 0 || this.mIgnoreWallpaperType) && !wallpaperOffsetChanged();
    }

    private boolean wallpaperOffsetChanged() {
        if (!this.mOnlyUseWallpaper || this.mWallpaperManager == null) {
            return false;
        }
        this.mWallpaperManager.getWallPaperOffset(this.mTmpLocationF);
        boolean wallPaperOffsetChanged = Math.abs(this.mTmpLocationF[0] - this.mWallpaperOffset[0]) > 0.1f || Math.abs(this.mTmpLocationF[1] - this.mWallpaperOffset[1]) > 0.1f;
        return wallPaperOffsetChanged;
    }

    public static class VivoBlurFrameCallback implements HardwareRenderer.BlurPreparedCallback, HardwareRenderer.BlurDrawnCallback {
        private final boolean mOnAnimBoostThread;
        private static final VivoBlurFrameCallback sBlurCallbackForAnimBoost = new VivoBlurFrameCallback(true);
        private static final VivoBlurFrameCallback sBlurCallback = new VivoBlurFrameCallback(false);
        private final CopyOnWriteArrayList<HardwareRenderer.BlurPreparedCallback> mBlurPreparedRunnables = new CopyOnWriteArrayList<>();
        private final CopyOnWriteArrayList<HardwareRenderer.BlurDrawnCallback> mBlurDrawnRunnables = new CopyOnWriteArrayList<>();

        public VivoBlurFrameCallback(boolean onAnimBoostThread) {
            this.mOnAnimBoostThread = onAnimBoostThread;
        }

        public static VivoBlurFrameCallback acquire(boolean onAnimBoostThread) {
            VivoBlurFrameCallback callback = onAnimBoostThread ? sBlurCallbackForAnimBoost : sBlurCallback;
            return callback.reset();
        }

        public long apply(ThreadedRenderer threadedRenderer) {
            if (threadedRenderer != null) {
                if (this.mOnAnimBoostThread) {
                    threadedRenderer.setAnimBoostBlurPreparedCallback(this);
                    threadedRenderer.setAnimBoostBlurDrawnCallback(this);
                } else {
                    threadedRenderer.setBlurPreparedCallback(this);
                    threadedRenderer.setBlurDrawnCallback(this);
                }
                return threadedRenderer.getRootNode().mNativeRenderNode;
            }
            return 0L;
        }

        public VivoBlurFrameCallback addBlurPreparedCallback(HardwareRenderer.BlurPreparedCallback r) {
            this.mBlurPreparedRunnables.add(r);
            return this;
        }

        public VivoBlurFrameCallback addBlurDrawnCallback(HardwareRenderer.BlurDrawnCallback r) {
            this.mBlurDrawnRunnables.add(r);
            return this;
        }

        public VivoBlurFrameCallback clearBlurDrawnCallback() {
            this.mBlurDrawnRunnables.clear();
            return this;
        }

        public VivoBlurFrameCallback clearBlurPreparedCallback() {
            this.mBlurPreparedRunnables.clear();
            return this;
        }

        public VivoBlurFrameCallback reset() {
            return clearBlurDrawnCallback().clearBlurPreparedCallback();
        }

        public void onBlurPrepared(long nativeBlurRootPtr) {
            Iterator<HardwareRenderer.BlurPreparedCallback> it = this.mBlurPreparedRunnables.iterator();
            while (it.hasNext()) {
                HardwareRenderer.BlurPreparedCallback r = it.next();
                r.onBlurPrepared(nativeBlurRootPtr);
            }
        }

        public void onBlurDrawn(long nativeBlurRootPtr) {
            Iterator<HardwareRenderer.BlurDrawnCallback> it = this.mBlurDrawnRunnables.iterator();
            while (it.hasNext()) {
                HardwareRenderer.BlurDrawnCallback r = it.next();
                r.onBlurDrawn(nativeBlurRootPtr);
            }
        }
    }

    public static class FrameRateTracker {
        public static final long FRAME_RATE_TRACKER_DURATION = SystemProperties.getLong("debug.blur.frametracker.duration", 200);
        private final LinkedList<Long> list = new LinkedList<>();
        private final long mDuration;
        private int mFrameRate;
        private long mMaxSize;

        public FrameRateTracker(long duration) {
            this.mDuration = duration;
        }

        public boolean isValid() {
            return this.mFrameRate > 0;
        }

        public void reset(int frameRate) {
            this.list.clear();
            this.mFrameRate = frameRate;
            this.mMaxSize = (long) Math.ceil((this.mFrameRate * this.mDuration) / 1000.0f);
        }

        public void recordFrameTime(long frameTime) {
            if (!isValid()) {
                return;
            }
            this.list.add(Long.valueOf(frameTime));
            if (this.list.size() > this.mMaxSize) {
                this.list.removeFirst();
            }
        }

        public int getFrameRate() {
            return this.mFrameRate;
        }

        public boolean isFull() {
            return ((long) this.list.size()) >= this.mMaxSize;
        }

        public boolean isFrameLimited(long frameTime) {
            if (!isValid()) {
                return false;
            }
            Long first = this.list.peekFirst();
            Long last = this.list.peekLast();
            return this.list.size() > 0 && first != null && last != null && isFull() && last.longValue() - first.longValue() <= this.mDuration && frameTime - last.longValue() <= this.mDuration;
        }
    }

    static class BlurRenderState {
        public boolean mLayerDirty;
        public boolean mLayerDirtyOnce;
        public boolean mAttachedToWindow = false;
        public boolean mHaveSize = false;
        public boolean mInited = false;
        public boolean mStarted = false;
        public boolean mBlurredBackground = false;
        public boolean mViewTreeInvalidated = false;
        public int mBlurViewCount = 0;
        public int mVisibleBlurViewCount = 0;
        public int mVisibleAnimBoostBlurViewCount = 0;
        public boolean mNeedRecordLayer = false;
        public final Point mLastRootPosition = new Point();
        public long mBackgroundTextureId = 0;
        public int mLastMaxBlurFps = 240;
        public boolean mIsLayerRecording = false;
        public int mRotation = 0;
        public boolean mFullScreen = true;
        public boolean mFrameDrawnWithBackground = false;
        public long mNextFrameRecordRequestTime = Long.MAX_VALUE;
        public boolean mSuppressLayerRecorder = false;

        BlurRenderState() {
        }

        public void copyFrom(BlurRenderState other) {
            this.mAttachedToWindow = other.mAttachedToWindow;
            this.mHaveSize = other.mHaveSize;
            this.mInited = other.mInited;
            this.mStarted = other.mStarted;
            this.mBlurredBackground = other.mBlurredBackground;
            this.mViewTreeInvalidated = other.mViewTreeInvalidated;
            this.mBlurViewCount = other.mBlurViewCount;
            this.mVisibleBlurViewCount = other.mVisibleBlurViewCount;
            this.mVisibleAnimBoostBlurViewCount = other.mVisibleAnimBoostBlurViewCount;
            this.mNeedRecordLayer = other.mNeedRecordLayer;
            this.mLayerDirty = other.mLayerDirty;
            this.mLayerDirtyOnce = other.mLayerDirtyOnce;
            this.mLastRootPosition.set(other.mLastRootPosition.x, other.mLastRootPosition.y);
            this.mBackgroundTextureId = other.mBackgroundTextureId;
            this.mLastMaxBlurFps = other.mLastMaxBlurFps;
            this.mIsLayerRecording = other.mIsLayerRecording;
            this.mRotation = other.mRotation;
            this.mFullScreen = other.mFullScreen;
            this.mFrameDrawnWithBackground = other.mFrameDrawnWithBackground;
            this.mNextFrameRecordRequestTime = other.mNextFrameRecordRequestTime;
            this.mSuppressLayerRecorder = other.mSuppressLayerRecorder;
        }

        int getVisibleViewCount() {
            return this.mVisibleBlurViewCount != 0 ? this.mVisibleBlurViewCount : this.mVisibleAnimBoostBlurViewCount;
        }
    }

    public static class BlurViewGeometries {
        private final ConcurrentHashMap<View, IVivoBlurRender.BlurGeometry> mViewBlurGeometries = new ConcurrentHashMap<>();
        private final ConcurrentHashMap<Long, ConcurrentHashMap<View, IVivoBlurRender.BlurGeometry>> mGroupedBlurViews = new ConcurrentHashMap<>();

        public static class GroupApplyRecords {
            public boolean mInvalidatedApplied = false;
            public boolean mLowerContentUpdatedApplied = false;
        }

        public int size() {
            return this.mViewBlurGeometries.size();
        }

        public Set<Map.Entry<View, IVivoBlurRender.BlurGeometry>> entrySet() {
            return this.mViewBlurGeometries.entrySet();
        }

        public Map<View, IVivoBlurRender.BlurGeometry> get(long groupId) {
            return this.mGroupedBlurViews.get(Long.valueOf(groupId));
        }

        public IVivoBlurRender.BlurGeometry get(View view) {
            return this.mViewBlurGeometries.get(view);
        }

        public void clear() {
            this.mViewBlurGeometries.clear();
            this.mGroupedBlurViews.clear();
        }

        public void put(View view, IVivoBlurRender.BlurGeometry geometry) {
            if (view == null || geometry == null) {
                return;
            }
            this.mViewBlurGeometries.put(view, geometry);
            long groupId = geometry.mGroupId;
            putToGroup(view, geometry, groupId);
        }

        public IVivoBlurRender.BlurGeometry remove(View view) {
            if (view == null) {
                return null;
            }
            IVivoBlurRender.BlurGeometry blurGeometry = this.mViewBlurGeometries.remove(view);
            if (blurGeometry != null) {
                long groupId = blurGeometry.mGroupId;
                ConcurrentHashMap<View, IVivoBlurRender.BlurGeometry> groupedViews = this.mGroupedBlurViews.get(Long.valueOf(groupId));
                if (groupedViews != null) {
                    groupedViews.remove(view);
                    if (groupedViews.isEmpty()) {
                        this.mGroupedBlurViews.remove(Long.valueOf(groupId));
                    }
                }
            }
            return blurGeometry;
        }

        public void changeGroupId(View view, IVivoBlurRender.BlurGeometry geometry, long oldGroupId, long newGroupId) {
            if (view == null || geometry == null) {
                return;
            }
            ConcurrentHashMap<View, IVivoBlurRender.BlurGeometry> oldGroup = this.mGroupedBlurViews.get(Long.valueOf(oldGroupId));
            if (oldGroup != null) {
                oldGroup.remove(view);
            }
            putToGroup(view, geometry, newGroupId);
        }

        private void putToGroup(View view, IVivoBlurRender.BlurGeometry geometry, long groupId) {
            if (view != null && geometry != null && groupId > 0) {
                ConcurrentHashMap<View, IVivoBlurRender.BlurGeometry> newGroup = this.mGroupedBlurViews.get(Long.valueOf(groupId));
                if (newGroup == null) {
                    newGroup = new ConcurrentHashMap<>();
                }
                newGroup.put(view, geometry);
                this.mGroupedBlurViews.put(Long.valueOf(groupId), newGroup);
            }
        }

        public void applyToGroup(long groupId, Consumer<Map.Entry<View, IVivoBlurRender.BlurGeometry>> consumer) {
            ConcurrentHashMap<View, IVivoBlurRender.BlurGeometry> groupedViews = this.mGroupedBlurViews.get(Long.valueOf(groupId));
            if (groupedViews == null || groupedViews.isEmpty()) {
                return;
            }
            for (Map.Entry<View, IVivoBlurRender.BlurGeometry> entry : groupedViews.entrySet()) {
                consumer.accept(entry);
            }
        }

        public void applyToPeers(View view, Consumer<Map.Entry<View, IVivoBlurRender.BlurGeometry>> consumer) {
            IVivoBlurRender.BlurGeometry blurGeometry = this.mViewBlurGeometries.get(view);
            if (blurGeometry != null) {
                applyToGroup(blurGeometry.mGroupId, consumer);
            }
        }
    }
}
