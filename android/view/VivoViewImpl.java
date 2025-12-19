package android.view;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.SystemProperties;
import android.os.Trace;
import android.util.Log;
import android.view.IVivoView;
import android.view.View;
import android.view.blur.BlurMaterial;
import android.view.blur.IVivoBlurRender;
import android.view.blur.VivoBlurRender;
import android.widget.TextView;
import com.android.internal.graphics.drawable.BackgroundBlurDrawable;
import com.vivo.blur.VivoBlur;
import com.vivo.blur.internal.LogUtils;
import com.vivo.burnin.OptimizeHelper;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import com.vivo.framework.wifiview.VivoWifiViewManager;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.vdragdrop.manager.VivoDragManager;
import com.vivo.vspa.VspaManager;
import com.vivo.vspa.promotion.MotionTrackingManager;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import libcore.io.Streams;

/* loaded from: classes.dex */
public class VivoViewImpl implements IVivoView {
    private static final int GL_MAX_TEXTURE_SIZE = 16384;
    public static final int IN_SCROLLTO_VIEW = 16;
    public static final int NON_SCROLLABLE = 2;
    public static final int NOT_IN_SCROLLTO_VIEW = 32;
    public static final int SCROLLABLE = 1;
    public static final int SCROLLABLE_VIEW_MASK = 3;
    public static final int SCROLLTO_VIEW_MASK = 48;
    static final String TAG = "VivoViewImpl";
    private IVivoView.VivoViewDelegate mDelegate;
    protected IVivoView.OnMultiSelectionTouchListener mMultiSelectionTouchListener;
    private OptimizeHelper mOptimizeHelper;
    private View mView;
    private VivoDragManager mVivoDragManager;
    private int mVivoViewFlags;
    private VivoWifiViewManager mVivoWifiViewManager;
    private static boolean mInWechatLongClick = false;
    private static boolean sIsFreeformExitApplyInsets = false;
    private static Rect sInsets = new Rect();
    private static final boolean isOLedScreen = SystemProperties.get("persist.vivo.phone.panel_type", "unknown").toLowerCase().startsWith("amoled");
    private static boolean hasCheckedPackage = false;
    private static boolean isTargetPackage = false;
    private static final List<String> APP_SET = new ArrayList<String>() { // from class: android.view.VivoViewImpl.1
        {
            add(VivoWifiViewUtil.DOUYIN.PKG_DOUYIN);
            add("com.ss.android.ugc.aweme.lite");
            add(VivoWifiViewUtil.KUAISHOU.PKG_KUAISHOU);
            add("com.kuaishou.nebula");
        }
    };
    private static Bitmap mMaterialNoise = null;
    private static Bitmap mMaterialBackground = null;
    protected int mNightMode = -1;
    public boolean backgroundUnchanged = false;
    Integer mRecordedColor = null;
    boolean mSkipDrawChild = false;
    private boolean mKeepTop = false;
    private int mKeepTopValue = 0;
    private boolean mKeepVisible = true;
    private IVivoBlurRender.BlurGeometry mBlurGeometry = null;
    private IVivoBlurRender.BlurGeometry mSFBlurGeometryCache = null;
    private int mMaterialContentType = -1;
    private RuntimeShader mVibrancyEffectShader = null;
    private boolean mIsWindowBlurAutoClip = false;
    private boolean mIsResolveOutlineSuccess = false;
    private boolean mCustomWindowBlurRegion = false;
    private boolean mIsWindowBlurEffect = false;
    private boolean mForceClearParamsWhenDetach = false;
    private boolean mPreserveWindowBlurWhenDetach = false;
    private float[] mTmpFloatArray = new float[8];
    private boolean mIsSkipCustomWindowBlurRegion = false;
    private int mWindowBlurMarkerColor = -1;
    private boolean mEnableWindowBlurDrawTransparent = true;
    private boolean mEnableWindowBlurDrawFallbackColor = false;
    private boolean mEnableForceUpdateInFirstFrame = false;
    private boolean mEnableWindowBlurSkipDraw = false;
    private boolean mPreserveVibrancyWhenDetach = false;
    private boolean mHardwareLayerOversize = false;
    private boolean mForceHardwareLayer = false;
    private boolean mIsDirtyForImmersive = false;
    private boolean mIsWindowBlurAutoAlpha = false;

    public VivoViewImpl(View view) {
        this.mOptimizeHelper = null;
        if (view == null) {
            Log.i(TAG, "container is " + view);
        }
        this.mView = view;
        if (isOLedScreen && this.mView != null) {
            if (!hasCheckedPackage) {
                hasCheckedPackage = true;
                if (APP_SET.contains(this.mView.getContext().getPackageName())) {
                    isTargetPackage = true;
                }
            }
            if (isTargetPackage) {
                this.mOptimizeHelper = new OptimizeHelper(this.mView);
            }
        }
        this.mVivoDragManager = VivoDragManager.getInstance();
        this.mVivoWifiViewManager = VivoWifiViewManager.getInstance();
    }

    public void dummy() {
    }

    public void setNightMode(int mode) {
        this.mNightMode = mode;
        dispatchSetNightMode(mode);
    }

    public void dispatchSetNightMode(int mode) {
    }

    public int getNightMode() {
        return this.mNightMode;
    }

    public boolean getBackgroundUnchanged() {
        return this.backgroundUnchanged;
    }

    public void setBackgroundUnchanged(boolean value) {
        this.backgroundUnchanged = value;
    }

    public void startDrawBackground(Canvas canvas) {
    }

    public void endDrawBackground(Canvas canvas) {
    }

    public IVivoView.OnMultiSelectionTouchListener getOnMultiSelectionListener() {
        return this.mMultiSelectionTouchListener;
    }

    public void setOnMultiSelectionListener(IVivoView.OnMultiSelectionTouchListener l) {
        this.mMultiSelectionTouchListener = l;
    }

    public void setRecordedColor(Integer color) {
        this.mRecordedColor = color;
    }

    public Integer getRecordedColor() {
        return this.mRecordedColor;
    }

    public boolean skipDrawChild() {
        return this.mSkipDrawChild;
    }

    public void drawNoChildren(Canvas canvas, boolean background) {
        if (this.mSkipDrawChild) {
            return;
        }
        this.mSkipDrawChild = true;
        try {
            if (background) {
                this.mView.drawBackground(canvas);
            } else {
                this.mView.draw(canvas);
            }
        } finally {
            this.mSkipDrawChild = false;
        }
    }

    public void dispatchDraw(Canvas canvas) {
        if (this.mDelegate != null && !this.mSkipDrawChild) {
            this.mDelegate.dispatchDraw(canvas);
        }
    }

    public WindowInsets dispatchApplyWindowInsets(WindowInsets insets) {
        if (this.mDelegate != null) {
            this.mDelegate.onApplyWindowInsets(insets);
        }
        return insets;
    }

    public void dispatchAttachedToWindow(View.AttachInfo info, int visibility) {
        if (this.mDelegate != null) {
            this.mDelegate.onAttachedToWindow();
        }
    }

    public void dispatchDetachedFromWindow() {
        if (this.mDelegate != null) {
            this.mDelegate.onDetachedFromWindow();
        }
    }

    public void setViewDelegate(IVivoView.VivoViewDelegate delegate) {
        this.mDelegate = delegate;
    }

    public void setDirtyForImmersive(boolean dirty) {
        this.mIsDirtyForImmersive = dirty;
    }

    public boolean getDirtyForImmersive() {
        return this.mIsDirtyForImmersive;
    }

    public boolean getGlobalVisibleRect(Rect r, Point globalOffset, boolean forceCheckParent) {
        int width = this.mView.mRight - this.mView.mLeft;
        int height = this.mView.mBottom - this.mView.mTop;
        if (width <= 0 || height <= 0) {
            return false;
        }
        r.set(0, 0, width, height);
        if (globalOffset != null) {
            globalOffset.set(-this.mView.mScrollX, -this.mView.mScrollY);
        }
        if (forceCheckParent && this.mView.mParent != null && (this.mView.mParent instanceof ViewGroup)) {
            return ((ViewGroup) this.mView.mParent).getChildVisibleRect(this.mView, r, globalOffset, true);
        }
        if (this.mView.mParent != null && !this.mView.mParent.getChildVisibleRect(this.mView, r, globalOffset)) {
            return false;
        }
        return true;
    }

    public void debugVivoInputEvent(String tag, String info, InputEvent event) {
        if (InputEventReceiver.DEBUG_VIVO_INPUT) {
            if (event == null) {
                VLog.d(tag, info);
                return;
            }
            if ((event instanceof MotionEvent) && (event.getSource() & 2) != 0) {
                MotionEvent motionEvent = (MotionEvent) event;
                if (InputEventReceiver.DEBUG_VIVO_MOTION) {
                    VLog.d(tag, info + " ,vLog[" + this.mView + "] ,motion action=" + motionEvent.getAction() + " ,count=" + motionEvent.getPointerCount());
                    return;
                } else {
                    if (motionEvent.getAction() != 2 && motionEvent.getAction() != 7) {
                        VLog.d(tag, info + " ,vLog[" + this.mView + "] ,motion action=" + motionEvent.getAction() + " ,count=" + motionEvent.getPointerCount());
                        return;
                    }
                    return;
                }
            }
            if (event instanceof KeyEvent) {
                KeyEvent keyEvent = (KeyEvent) event;
                VLog.d(tag, info + " ,vLog[" + this.mView + "] ,keyCode=" + keyEvent.getKeyCode() + " ,action=" + keyEvent.getAction());
                return;
            }
            return;
        }
        if (event instanceof KeyEvent) {
            KeyEvent kevent = (KeyEvent) event;
            if (InputEventReceiver.DEBUG_VIVO_CTRL && kevent.getKeyCode() == 4) {
                VLog.d(tag, info);
            }
        }
    }

    public MotionTrackingManager getMotionTrackingManager() {
        ViewRootImpl viewRoot = getViewRootImpl();
        if (viewRoot != null) {
            return (MotionTrackingManager) viewRoot.getMotionTrackingManager();
        }
        return null;
    }

    public void scrollTo(int l, int t, int oldl, int oldt) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        MotionTrackingManager manager = getMotionTrackingManager();
        if (manager != null) {
            manager.getCustomModeIntf().scrollTo(this, this.mView, l, t, oldl, oldt);
        }
    }

    public void setTranslationX() {
        MotionTrackingManager manager = getMotionTrackingManager();
        if (manager != null) {
            manager.getCustomModeIntf().setTranslationX(this.mView);
        }
    }

    public void touchEventHandled(MotionEvent event) {
        MotionTrackingManager manager = getMotionTrackingManager();
        if (manager != null) {
            manager.touchEventHandled(this, this.mView, event);
        }
    }

    public void setFlags(int flags, int mask) {
        this.mVivoViewFlags = (this.mVivoViewFlags & (~mask)) | (flags & mask);
    }

    public int getFlags(int mask) {
        return this.mVivoViewFlags & mask;
    }

    public ViewRootImpl getViewRootImpl() {
        if (this.mView.mAttachInfo != null) {
            return this.mView.mAttachInfo.mViewRootImpl;
        }
        return null;
    }

    public boolean disableOnClickForHoverMode(View view, InputEvent event) {
        if (view == null || view.mAttachInfo == null || view.mAttachInfo.mViewRootImpl == null) {
            return false;
        }
        ViewRootImpl rootImpl = view.mAttachInfo.mViewRootImpl;
        IVivoViewRootImpl vRootImpl = rootImpl.getVivoInjectInstance();
        if (vRootImpl == null) {
            return false;
        }
        return vRootImpl.disableOnClickForHoverMode(view, event);
    }

    public void onAttachedToWindow(int screenState) {
        String controlActivity;
        if (this.mView != null && this.mOptimizeHelper != null) {
            this.mOptimizeHelper.addOptimizeTask();
        }
        if (screenState == 1 && VivoWifiViewManager.PRODUCT_MATCH && VivoWifiViewManager.APP_MATCH && VivoWifiViewManager.ACTIVITY_MATCH && this.mView != null && this.mView.getParent() != null && this.mVivoWifiViewManager != null && (this.mView instanceof TextView) && (controlActivity = getControlActivity()) != null && !controlActivity.equals("")) {
            this.mVivoWifiViewManager.onAttachedToWindow(1, controlActivity, this.mView);
        }
        if (this.mBlurGeometry != null) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                if (this.mPreserveVibrancyWhenDetach && mMaterialBackground != null) {
                    setVibrancyBackground(mMaterialBackground);
                }
                blurRender.setBackdropBlurEffect(this.mView, this.mBlurGeometry);
            } else {
                VLog.d(TAG, "onAttachedToWindow View:" + this.mView + " error: No RootBlurRender");
            }
        }
        attachWindowBlurEffect();
    }

    public void onDetachedFromWindow() {
        String controlActivity;
        if (this.mView != null && this.mOptimizeHelper != null) {
            this.mOptimizeHelper.removeOptimizeTask();
        }
        MotionTrackingManager manager = getMotionTrackingManager();
        if (manager != null) {
            manager.releaseView(this.mView);
        }
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.clearBackdropBlurEffect(this.mView);
            } else {
                VLog.d(TAG, "onDetachedFromWindow View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mPreserveWindowBlurWhenDetach) {
            LogUtils.d(TAG, "WindowBlur detach preserve window blur, view:" + this.mView);
            if (this.mView != null && (this.mView.getBackground() instanceof BackgroundBlurDrawable) && !this.mView.getBackground().isVisible()) {
                LogUtils.d(TAG, "WindowBlur detach preserve window blur, setVisible: true");
                this.mView.getBackground().setVisible(true, false);
            }
        } else {
            detachWindowBlurEffect();
        }
        if (VivoWifiViewManager.PRODUCT_MATCH && VivoWifiViewManager.APP_MATCH && VivoWifiViewManager.ACTIVITY_MATCH && this.mView != null && this.mView.getParent() != null && this.mVivoWifiViewManager != null && (this.mView instanceof TextView) && (controlActivity = getControlActivity()) != null && !controlActivity.equals("")) {
            this.mVivoWifiViewManager.onDetachedFromWindow(0, controlActivity, this.mView);
        }
    }

    public void onSizeChanged(int w, int h, int oldw, int oldh) {
        if (this.mView != null && this.mView.isAttachedToWindow() && this.mView.getViewRootImpl() != null && this.mView == this.mView.getViewRootImpl().mView && getRootBlurRender() != null) {
            getRootBlurRender().informSizeChanged(w, h, oldw, oldh);
        }
    }

    public void maybeOptimize() {
        if (this.mView != null && this.mOptimizeHelper != null && this.mOptimizeHelper.shouldOptimize()) {
            this.mOptimizeHelper.addOptimizeTask();
        }
    }

    public void triggerHandleDragAndDrop(View view, MotionEvent event) {
        if (this.mVivoDragManager != null) {
            this.mVivoDragManager.triggerHandleDragAndDrop(view, event);
        }
    }

    public void setVisibility(int visibility) {
        String controlActivity;
        if (VivoWifiViewManager.PRODUCT_MATCH && VivoWifiViewManager.APP_MATCH && VivoWifiViewManager.ACTIVITY_MATCH && this.mView != null && this.mView.getParent() != null && this.mVivoWifiViewManager != null && (controlActivity = getControlActivity()) != null && !controlActivity.equals("")) {
            Trace.traceBegin(8L, "VivoWifiView");
            this.mVivoWifiViewManager.setVisibility(visibility, controlActivity, this.mView);
            Trace.traceEnd(8L);
        }
    }

    private int getBlurRadiusByPercent(float percent) {
        return Math.max(0, (int) (500.0f * percent));
    }

    private void attachWindowBlurEffect() {
        ViewRootImpl viewRoot;
        if (this.mView == null || this.mSFBlurGeometryCache == null || this.mSFBlurGeometryCache.mStyle <= -2 || (viewRoot = getViewRootImpl()) == null) {
            return;
        }
        LogUtils.d(TAG, "WindowBlur attachWindowBlurEffect view: " + this.mView + ", mSFBlurGeometryCache: " + this.mSFBlurGeometryCache);
        if (this.mWindowBlurMarkerColor != -1) {
            viewRoot.setWindowBlurMarkerColor(this.mWindowBlurMarkerColor);
        }
        if (this.mIsWindowBlurEffect && this.mView.getRenderNode() != null) {
            this.mView.getRenderNode().setWindowBlurEffect(true);
        }
        if (this.mSFBlurGeometryCache.mStyle != -1) {
            if (this.mPreserveWindowBlurWhenDetach) {
                LogUtils.d(TAG, "WindowBlur attach preserve window blur, view:" + this.mView);
            }
            if (this.mView.getBackground() instanceof BackgroundBlurDrawable) {
                setBackgroundBlurDrawableParams((BackgroundBlurDrawable) this.mView.getBackground());
                return;
            }
            Drawable drawableCreateBackgroundBlurDrawable = viewRoot.createBackgroundBlurDrawable();
            setBackgroundBlurDrawableParams(drawableCreateBackgroundBlurDrawable);
            this.mView.setBackground(drawableCreateBackgroundBlurDrawable);
            return;
        }
        if (this.mSFBlurGeometryCache.mBlurRadius > 0.0f) {
            viewRoot.setBlurStyle(this.mSFBlurGeometryCache.mStyle);
            viewRoot.setNoDelayBlur(this.mMaterialContentType == 4);
            viewRoot.setBackgroundBlurRadius(getBlurRadiusByPercent(this.mSFBlurGeometryCache.mBlurRadius));
            viewRoot.setBlurWindowScale(this.mSFBlurGeometryCache.mScale);
            viewRoot.setWindowBlurMaskColor(this.mSFBlurGeometryCache.mThresholdOfGray, this.mSFBlurGeometryCache.mThresholdOfAreaGray, this.mSFBlurGeometryCache.mThresholdOfMax, this.mSFBlurGeometryCache.mLightMask, this.mSFBlurGeometryCache.mDarkMask);
            viewRoot.setWindowBlurDarkPercent(this.mSFBlurGeometryCache.mDarkenPercent);
            viewRoot.setWindowBlurMaskFusion(this.mSFBlurGeometryCache.mSaturation, this.mSFBlurGeometryCache.mMaskColor_1, this.mSFBlurGeometryCache.mMaskOpacity_1, this.mSFBlurGeometryCache.mMaskFusion_1, this.mSFBlurGeometryCache.mMaskColor_2, this.mSFBlurGeometryCache.mMaskOpacity_2, this.mSFBlurGeometryCache.mMaskFusion_2, this.mSFBlurGeometryCache.mFinalOpacity, this.mSFBlurGeometryCache.mFinalFusion);
            viewRoot.setWindowBlurPerfLevel(this.mSFBlurGeometryCache.mWindowBlurPerfLevel);
            return;
        }
        VLog.d(TAG, "attachWindowBlurEffect failed, blur radius is 0!");
    }

    private void setBackgroundBlurDrawableParams(BackgroundBlurDrawable backgroundBlurDrawable) {
        if (this.mSFBlurGeometryCache == null || this.mSFBlurGeometryCache.mStyle <= -2) {
            return;
        }
        backgroundBlurDrawable.setStyle(this.mSFBlurGeometryCache.mStyle);
        backgroundBlurDrawable.setBlurRadius(getBlurRadiusByPercent(this.mSFBlurGeometryCache.mBlurRadius));
        if (this.mSFBlurGeometryCache.mBlurRegion != null) {
            backgroundBlurDrawable.setBounds((int) this.mSFBlurGeometryCache.mBlurRegion.left, (int) this.mSFBlurGeometryCache.mBlurRegion.top, (int) this.mSFBlurGeometryCache.mBlurRegion.right, (int) this.mSFBlurGeometryCache.mBlurRegion.bottom);
        }
        backgroundBlurDrawable.setCornerRadius(this.mSFBlurGeometryCache.mCornerRadiusTL, this.mSFBlurGeometryCache.mCornerRadiusTR, this.mSFBlurGeometryCache.mCornerRadiusBL, this.mSFBlurGeometryCache.mCornerRadiusBR);
        backgroundBlurDrawable.enableWindowBlurG2Style(this.mSFBlurGeometryCache.mEnableG2Style ? 1 : 0);
        backgroundBlurDrawable.setAlpha(this.mSFBlurGeometryCache.mAlpha);
        backgroundBlurDrawable.setCustomMaterial(this.mSFBlurGeometryCache.mSaturation, this.mSFBlurGeometryCache.mMaskColor_1, this.mSFBlurGeometryCache.mMaskOpacity_1, this.mSFBlurGeometryCache.mMaskFusion_1, this.mSFBlurGeometryCache.mMaskColor_2, this.mSFBlurGeometryCache.mMaskOpacity_2, this.mSFBlurGeometryCache.mMaskFusion_2, this.mSFBlurGeometryCache.mFinalOpacity, this.mSFBlurGeometryCache.mFinalFusion);
        int[] iArr = new int[4];
        IVivoBlurRender.BlurGeometry.color2Array(iArr, this.mSFBlurGeometryCache.mGradientColor);
        backgroundBlurDrawable.setGradient(this.mSFBlurGeometryCache.mGradientStartPoint.x, this.mSFBlurGeometryCache.mGradientStartPoint.y, this.mSFBlurGeometryCache.mGradientEndPoint.x, this.mSFBlurGeometryCache.mGradientEndPoint.y, iArr[1], iArr[2], iArr[3]);
        backgroundBlurDrawable.setWindowBlurPerfLevel(this.mSFBlurGeometryCache.mWindowBlurPerfLevel);
        backgroundBlurDrawable.enableDrawTransparent(this.mEnableWindowBlurDrawTransparent);
        backgroundBlurDrawable.enableDrawFallbackColor(this.mEnableWindowBlurDrawFallbackColor);
        backgroundBlurDrawable.enableForceUpdateInFirstFrame(this.mEnableForceUpdateInFirstFrame);
        backgroundBlurDrawable.enableSkipDraw(this.mEnableWindowBlurSkipDraw);
    }

    private void detachWindowBlurEffect() {
        if (this.mView == null || this.mSFBlurGeometryCache == null || this.mSFBlurGeometryCache.mStyle <= -2) {
            return;
        }
        if (this.mView.getBackground() instanceof BackgroundBlurDrawable) {
            this.mView.getBackground().setVisible(false, false);
            this.mView.setBackground(null);
        }
        ViewRootImpl viewRoot = getViewRootImpl();
        if (viewRoot == null) {
            return;
        }
        if (this.mSFBlurGeometryCache.mStyle == -1 && this.mSFBlurGeometryCache.mBlurRadius > 0.0f) {
            viewRoot.clearBackgroundBlurParams();
        }
        if (this.mIsWindowBlurEffect && this.mView != null && this.mView.getRenderNode() != null) {
            this.mView.getRenderNode().setWindowBlurEffect(false);
        }
        if (this.mForceClearParamsWhenDetach) {
            LogUtils.d(TAG, "WindowBlur force clear params when detach");
            resetWindowBlurParams();
        }
        viewRoot.setHasWindowBlurViews(false);
        LogUtils.d(TAG, "WindowBlur detachWindowBlurEffect view: " + this.mView + ", mSFBlurGeometryCache:" + this.mSFBlurGeometryCache);
    }

    private void resetWindowBlurParams() {
        if (this.mSFBlurGeometryCache != null) {
            this.mSFBlurGeometryCache.mStyle = -2;
            this.mSFBlurGeometryCache.mEnableG2Style = false;
            this.mSFBlurGeometryCache.mBlurRadius = 0.0f;
            this.mSFBlurGeometryCache.mCornerRadiusTL = 0.0f;
            this.mSFBlurGeometryCache.mCornerRadiusTR = 0.0f;
            this.mSFBlurGeometryCache.mCornerRadiusBL = 0.0f;
            this.mSFBlurGeometryCache.mCornerRadiusBR = 0.0f;
            this.mSFBlurGeometryCache.mAlpha = 255;
            this.mSFBlurGeometryCache.mScale = 1.0f;
            this.mSFBlurGeometryCache.mThresholdOfGray = 0;
            this.mSFBlurGeometryCache.mThresholdOfAreaGray = 0;
            this.mSFBlurGeometryCache.mThresholdOfMax = 0.0f;
            this.mSFBlurGeometryCache.mLightMask = 0;
            this.mSFBlurGeometryCache.mDarkMask = 0;
            this.mSFBlurGeometryCache.mDarkenPercent = 0.0f;
            this.mSFBlurGeometryCache.mGradientStartPoint.set(0.0f, 0.0f);
            this.mSFBlurGeometryCache.mGradientEndPoint.set(0.0f, 0.0f);
            this.mSFBlurGeometryCache.mGradientColor = -1;
            this.mSFBlurGeometryCache.mSaturation = 0.0f;
            this.mSFBlurGeometryCache.mMaskColor_1 = 0;
            this.mSFBlurGeometryCache.mMaskOpacity_1 = 0.0f;
            this.mSFBlurGeometryCache.mMaskFusion_1 = 0;
            this.mSFBlurGeometryCache.mMaskColor_2 = 0;
            this.mSFBlurGeometryCache.mMaskOpacity_2 = 0.0f;
            this.mSFBlurGeometryCache.mMaskFusion_2 = 0;
            this.mSFBlurGeometryCache.mFinalOpacity = 1.0f;
            this.mSFBlurGeometryCache.mFinalFusion = 0;
            this.mSFBlurGeometryCache.mWindowBlurClipToOutline = false;
            this.mSFBlurGeometryCache.mBlurRegion = null;
        }
        this.mSFBlurGeometryCache = null;
        this.mCustomWindowBlurRegion = false;
        this.mIsResolveOutlineSuccess = false;
        this.mIsWindowBlurAutoClip = false;
        this.mIsWindowBlurEffect = false;
        this.mEnableWindowBlurDrawTransparent = true;
        this.mEnableWindowBlurDrawFallbackColor = false;
        this.mEnableForceUpdateInFirstFrame = false;
        this.mEnableWindowBlurSkipDraw = false;
    }

    public void setClearWindowBlurParamsWhenDetach(boolean needClear) {
        this.mForceClearParamsWhenDetach = needClear;
    }

    public void setPreserveWindowBlurWhenDetach(boolean preserve) {
        this.mPreserveWindowBlurWhenDetach = preserve;
    }

    public void setPreserveVibrancyWhenDetach(boolean keepState) {
        this.mPreserveVibrancyWhenDetach = keepState;
    }

    public void clearWindowBlurEffect() {
        LogUtils.d(TAG, "WindowBlur clearWindowBlurEffect view:" + this.mView);
        detachWindowBlurEffect();
        resetWindowBlurParams();
        this.mForceClearParamsWhenDetach = false;
    }

    private void initSFBlurGeometryCache() {
        if (this.mSFBlurGeometryCache == null) {
            this.mSFBlurGeometryCache = new IVivoBlurRender.BlurGeometry();
        }
    }

    public void setWindowBlurEffect(int style, boolean noDelayType) {
        ViewRootImpl viewRoot;
        initSFBlurGeometryCache();
        if (this.mView != null && this.mView.getRenderNode() != null) {
            this.mIsWindowBlurEffect = true;
            this.mView.getRenderNode().setWindowBlurEffect(this.mIsWindowBlurEffect);
        }
        LogUtils.d(TAG, "WindowBlur setWindowBlurEffect: " + style);
        this.mSFBlurGeometryCache.mStyle = style;
        if (this.mSFBlurGeometryCache.mStyle == -1) {
            if (this.mView != null && this.mView.isAttachedToWindow() && (viewRoot = getViewRootImpl()) != null) {
                viewRoot.setBlurStyle(this.mSFBlurGeometryCache.mStyle);
                viewRoot.setNoDelayBlur(noDelayType);
                return;
            }
            return;
        }
        if (this.mSFBlurGeometryCache.mStyle > 0) {
            BlurMaterial.resolveBlurGeometryByStyle(this.mSFBlurGeometryCache, style);
            if (this.mView != null && this.mView.isAttachedToWindow()) {
                if (this.mView.getBackground() instanceof BackgroundBlurDrawable) {
                    BackgroundBlurDrawable background = this.mView.getBackground();
                    background.setStyle(this.mSFBlurGeometryCache.mStyle);
                    background.setBlurRadius(getBlurRadiusByPercent(this.mSFBlurGeometryCache.mBlurRadius));
                    background.setCustomMaterial(this.mSFBlurGeometryCache.mSaturation, this.mSFBlurGeometryCache.mMaskColor_1, this.mSFBlurGeometryCache.mMaskOpacity_1, this.mSFBlurGeometryCache.mMaskFusion_1, this.mSFBlurGeometryCache.mMaskColor_2, this.mSFBlurGeometryCache.mMaskOpacity_2, this.mSFBlurGeometryCache.mMaskFusion_2, this.mSFBlurGeometryCache.mFinalOpacity, this.mSFBlurGeometryCache.mFinalFusion);
                    return;
                }
                ViewRootImpl viewRoot2 = getViewRootImpl();
                if (viewRoot2 != null) {
                    Drawable drawableCreateBackgroundBlurDrawable = viewRoot2.createBackgroundBlurDrawable();
                    drawableCreateBackgroundBlurDrawable.setStyle(this.mSFBlurGeometryCache.mStyle);
                    drawableCreateBackgroundBlurDrawable.setBlurRadius(getBlurRadiusByPercent(this.mSFBlurGeometryCache.mBlurRadius));
                    drawableCreateBackgroundBlurDrawable.setCustomMaterial(this.mSFBlurGeometryCache.mSaturation, this.mSFBlurGeometryCache.mMaskColor_1, this.mSFBlurGeometryCache.mMaskOpacity_1, this.mSFBlurGeometryCache.mMaskFusion_1, this.mSFBlurGeometryCache.mMaskColor_2, this.mSFBlurGeometryCache.mMaskOpacity_2, this.mSFBlurGeometryCache.mMaskFusion_2, this.mSFBlurGeometryCache.mFinalOpacity, this.mSFBlurGeometryCache.mFinalFusion);
                    this.mView.setBackground(drawableCreateBackgroundBlurDrawable);
                    return;
                }
                return;
            }
            return;
        }
        if (this.mSFBlurGeometryCache.mStyle > -1) {
            if (this.mView != null && this.mView.isAttachedToWindow()) {
                if (this.mView.getBackground() instanceof BackgroundBlurDrawable) {
                    this.mView.getBackground().setStyle(this.mSFBlurGeometryCache.mStyle);
                    return;
                }
                ViewRootImpl viewRoot3 = getViewRootImpl();
                if (viewRoot3 != null) {
                    Drawable drawableCreateBackgroundBlurDrawable2 = viewRoot3.createBackgroundBlurDrawable();
                    drawableCreateBackgroundBlurDrawable2.setStyle(this.mSFBlurGeometryCache.mStyle);
                    this.mView.setBackground(drawableCreateBackgroundBlurDrawable2);
                    return;
                }
                return;
            }
            return;
        }
        VLog.e(TAG, "setWindowBlurEffect error, invalid style!");
    }

    public void setWindowBlurEffect(int style) {
        setWindowBlurEffect(style, false);
    }

    public void setWindowBlurPerfLevel(int perLevel) {
        ViewRootImpl viewRoot;
        if (this.mSFBlurGeometryCache != null) {
            LogUtils.d(TAG, "setWindowBlurPerfLevel: " + perLevel);
            this.mSFBlurGeometryCache.mWindowBlurPerfLevel = perLevel;
            if (this.mView != null && this.mView.isAttachedToWindow()) {
                if (this.mSFBlurGeometryCache.mStyle > -1) {
                    if (this.mView.getBackground() instanceof BackgroundBlurDrawable) {
                        BackgroundBlurDrawable background = this.mView.getBackground();
                        background.setWindowBlurPerfLevel(perLevel);
                        return;
                    }
                    ViewRootImpl viewRoot2 = getViewRootImpl();
                    if (viewRoot2 != null) {
                        Drawable drawableCreateBackgroundBlurDrawable = viewRoot2.createBackgroundBlurDrawable();
                        drawableCreateBackgroundBlurDrawable.setWindowBlurPerfLevel(perLevel);
                        this.mView.setBackground(drawableCreateBackgroundBlurDrawable);
                        return;
                    }
                    return;
                }
                if (this.mSFBlurGeometryCache.mStyle == -1 && (viewRoot = getViewRootImpl()) != null) {
                    viewRoot.setWindowBlurPerfLevel(perLevel);
                }
            }
        }
    }

    public void setWindowBlurCustomized(float blurRadius, float saturation, int maskColor1, float maskOpacity1, int maskFusion1, int maskColor2, float maskOpacity2, int maskFusion2, float finalOpacity, int finalFusion) {
        if (this.mSFBlurGeometryCache != null && this.mSFBlurGeometryCache.mStyle == 0) {
            LogUtils.d(TAG, "WindowBlur setWindowBlurCustomized, radius: " + blurRadius);
            this.mSFBlurGeometryCache.mBlurRadius = blurRadius;
            this.mSFBlurGeometryCache.mSaturation = saturation;
            this.mSFBlurGeometryCache.mMaskColor_1 = maskColor1;
            this.mSFBlurGeometryCache.mMaskOpacity_1 = maskOpacity1;
            this.mSFBlurGeometryCache.mMaskFusion_1 = maskFusion1;
            this.mSFBlurGeometryCache.mMaskColor_2 = maskColor2;
            this.mSFBlurGeometryCache.mMaskOpacity_2 = maskOpacity2;
            this.mSFBlurGeometryCache.mMaskFusion_2 = maskFusion2;
            this.mSFBlurGeometryCache.mFinalOpacity = finalOpacity;
            this.mSFBlurGeometryCache.mFinalFusion = finalFusion;
            if (this.mView != null && this.mView.isAttachedToWindow()) {
                BackgroundBlurDrawable background = this.mView.getBackground();
                if (background instanceof BackgroundBlurDrawable) {
                    background.setBlurRadius(getBlurRadiusByPercent(this.mSFBlurGeometryCache.mBlurRadius));
                    background.setCustomMaterial(this.mSFBlurGeometryCache.mSaturation, this.mSFBlurGeometryCache.mMaskColor_1, this.mSFBlurGeometryCache.mMaskOpacity_1, this.mSFBlurGeometryCache.mMaskFusion_1, this.mSFBlurGeometryCache.mMaskColor_2, this.mSFBlurGeometryCache.mMaskOpacity_2, this.mSFBlurGeometryCache.mMaskFusion_2, this.mSFBlurGeometryCache.mFinalOpacity, this.mSFBlurGeometryCache.mFinalFusion);
                    return;
                }
                ViewRootImpl viewRoot = getViewRootImpl();
                if (viewRoot != null) {
                    Drawable drawableCreateBackgroundBlurDrawable = viewRoot.createBackgroundBlurDrawable();
                    drawableCreateBackgroundBlurDrawable.setStyle(this.mSFBlurGeometryCache.mStyle);
                    drawableCreateBackgroundBlurDrawable.setBlurRadius(getBlurRadiusByPercent(this.mSFBlurGeometryCache.mBlurRadius));
                    drawableCreateBackgroundBlurDrawable.setCustomMaterial(this.mSFBlurGeometryCache.mSaturation, this.mSFBlurGeometryCache.mMaskColor_1, this.mSFBlurGeometryCache.mMaskOpacity_1, this.mSFBlurGeometryCache.mMaskFusion_1, this.mSFBlurGeometryCache.mMaskColor_2, this.mSFBlurGeometryCache.mMaskOpacity_2, this.mSFBlurGeometryCache.mMaskFusion_2, this.mSFBlurGeometryCache.mFinalOpacity, this.mSFBlurGeometryCache.mFinalFusion);
                    this.mView.setBackground(drawableCreateBackgroundBlurDrawable);
                    return;
                }
                return;
            }
            return;
        }
        VLog.e(TAG, "setWindowBlurCustomized error, should setWindowBlurEffect(0) first!");
    }

    public void setWindowBlurAutoClipToOutline(boolean autoClip) {
        LogUtils.d(TAG, "WindowBlur setWindowBlurAutoClipToOutline view:" + this.mView + ", autoClip:" + autoClip);
        this.mIsWindowBlurAutoClip = autoClip;
    }

    public boolean getResolveOutlineSuccess() {
        return !this.mIsSkipCustomWindowBlurRegion && this.mSFBlurGeometryCache != null && this.mSFBlurGeometryCache.mStyle >= 0 && ((this.mIsWindowBlurAutoClip && this.mSFBlurGeometryCache.mWindowBlurClipToOutline && this.mIsResolveOutlineSuccess) || (this.mCustomWindowBlurRegion && this.mSFBlurGeometryCache.mBlurRegion != null));
    }

    public void setWindowBlurClipToOutline(boolean clipToOutline) {
        if (!this.mIsWindowBlurAutoClip) {
            return;
        }
        initSFBlurGeometryCache();
        if (clipToOutline == this.mSFBlurGeometryCache.mWindowBlurClipToOutline) {
            return;
        }
        this.mSFBlurGeometryCache.mWindowBlurClipToOutline = clipToOutline;
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if ((background instanceof BackgroundBlurDrawable) && this.mSFBlurGeometryCache.mWindowBlurClipToOutline) {
                if (this.mSFBlurGeometryCache.mBlurRegion != null) {
                    background.setBounds((int) this.mSFBlurGeometryCache.mBlurRegion.left, (int) this.mSFBlurGeometryCache.mBlurRegion.top, (int) this.mSFBlurGeometryCache.mBlurRegion.right, (int) this.mSFBlurGeometryCache.mBlurRegion.bottom);
                }
                background.setCornerRadius(this.mSFBlurGeometryCache.mCornerRadiusTL, this.mSFBlurGeometryCache.mCornerRadiusTR, this.mSFBlurGeometryCache.mCornerRadiusBL, this.mSFBlurGeometryCache.mCornerRadiusBR);
            }
        }
    }

    public void resolveWindowBlurOutline() {
        if (!this.mIsWindowBlurAutoClip) {
            this.mIsResolveOutlineSuccess = false;
            return;
        }
        if (this.mView == null) {
            this.mIsResolveOutlineSuccess = false;
            return;
        }
        View.AttachInfo attachInfo = this.mView.mAttachInfo;
        ViewOutlineProvider outlineProvider = this.mView.mOutlineProvider;
        if (attachInfo == null || outlineProvider == null) {
            this.mIsResolveOutlineSuccess = false;
            return;
        }
        Outline outline = attachInfo.mTmpOutline;
        outline.setEmpty();
        outline.setAlpha(1.0f);
        outlineProvider.getOutline(this.mView, outline);
        if (outline.mMode != 1) {
            if (outline.mMode == 2) {
                boolean isSimpleRRectPath = outline.getSimpleRRectPath(this.mTmpFloatArray);
                if (isSimpleRRectPath) {
                    resolveWindowBlurRegion(new RectF(this.mTmpFloatArray[0], this.mTmpFloatArray[1], this.mTmpFloatArray[2], this.mTmpFloatArray[3]), this.mTmpFloatArray[4], this.mTmpFloatArray[5], this.mTmpFloatArray[6], this.mTmpFloatArray[7]);
                }
                this.mIsResolveOutlineSuccess = isSimpleRRectPath;
                return;
            }
            this.mIsResolveOutlineSuccess = false;
            return;
        }
        Rect tmpRect = attachInfo.mTmpInvalRect;
        boolean hasRegion = outline.getRect(tmpRect);
        float radius = outline.getRadius();
        if (hasRegion) {
            resolveWindowBlurRegion(tmpRect, radius >= 0.0f ? radius : 0.0f);
            this.mIsResolveOutlineSuccess = true;
        } else if (radius >= 0.0f) {
            setWindowBlurCornerRadius(radius, radius, radius, radius);
            this.mIsResolveOutlineSuccess = false;
        }
    }

    private void resolveWindowBlurRegion(Rect region, float radius) {
        resolveWindowBlurRegion(new RectF(region), radius, radius, radius, radius);
    }

    private void resolveWindowBlurRegion(RectF region, float cornerRadiusTL, float cornerRadiusTR, float cornerRadiusBL, float cornerRadiusBR) {
        initSFBlurGeometryCache();
        this.mSFBlurGeometryCache.mBlurRegion = region;
        this.mSFBlurGeometryCache.mCornerRadiusTL = cornerRadiusTL;
        this.mSFBlurGeometryCache.mCornerRadiusTR = cornerRadiusTR;
        this.mSFBlurGeometryCache.mCornerRadiusBL = cornerRadiusBL;
        this.mSFBlurGeometryCache.mCornerRadiusBR = cornerRadiusBR;
        LogUtils.d(TAG, "WindowBlur resolveWindowBlurRegion view: " + this.mView + ", region: " + this.mSFBlurGeometryCache.mBlurRegion + ", cornerRadius: " + cornerRadiusTL + "," + cornerRadiusTR + "," + cornerRadiusBL + "," + cornerRadiusBR);
        if (this.mSFBlurGeometryCache.mWindowBlurClipToOutline && this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                background.setBounds((int) region.left, (int) region.top, (int) region.right, (int) region.bottom);
                background.setCornerRadius(this.mSFBlurGeometryCache.mCornerRadiusTL, this.mSFBlurGeometryCache.mCornerRadiusTR, this.mSFBlurGeometryCache.mCornerRadiusBL, this.mSFBlurGeometryCache.mCornerRadiusBR);
            }
        }
    }

    public void setWindowBlurCornerRadius(float cornerRadiusTL, float cornerRadiusTR, float cornerRadiusBL, float cornerRadiusBR) {
        initSFBlurGeometryCache();
        this.mSFBlurGeometryCache.mCornerRadiusTL = cornerRadiusTL;
        this.mSFBlurGeometryCache.mCornerRadiusTR = cornerRadiusTR;
        this.mSFBlurGeometryCache.mCornerRadiusBL = cornerRadiusBL;
        this.mSFBlurGeometryCache.mCornerRadiusBR = cornerRadiusBR;
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                background.setCornerRadius(this.mSFBlurGeometryCache.mCornerRadiusTL, this.mSFBlurGeometryCache.mCornerRadiusTR, this.mSFBlurGeometryCache.mCornerRadiusBL, this.mSFBlurGeometryCache.mCornerRadiusBR);
            }
        }
    }

    public void setWindowBlurRegion(RectF region, float cornerRadiusTL, float cornerRadiusTR, float cornerRadiusBL, float cornerRadiusBR) {
        initSFBlurGeometryCache();
        this.mCustomWindowBlurRegion = true;
        this.mSFBlurGeometryCache.mBlurRegion = region;
        LogUtils.d(TAG, "WindowBlur setWindowBlurRegion view: " + this.mView + ", region: " + this.mSFBlurGeometryCache.mBlurRegion + ", (" + cornerRadiusTL + "," + cornerRadiusTR + "," + cornerRadiusBL + "," + cornerRadiusBR + ")");
        this.mSFBlurGeometryCache.mCornerRadiusTL = cornerRadiusTL;
        this.mSFBlurGeometryCache.mCornerRadiusTR = cornerRadiusTR;
        this.mSFBlurGeometryCache.mCornerRadiusBL = cornerRadiusBL;
        this.mSFBlurGeometryCache.mCornerRadiusBR = cornerRadiusBR;
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                background.setBounds((int) region.left, (int) region.top, (int) region.right, (int) region.bottom);
                background.setCornerRadius(this.mSFBlurGeometryCache.mCornerRadiusTL, this.mSFBlurGeometryCache.mCornerRadiusTR, this.mSFBlurGeometryCache.mCornerRadiusBL, this.mSFBlurGeometryCache.mCornerRadiusBR);
            }
        }
    }

    public void setWindowBlurAlpha(float alpha) {
        initSFBlurGeometryCache();
        this.mSFBlurGeometryCache.mAlpha = (int) (255.0f * alpha);
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                background.setAlpha(this.mSFBlurGeometryCache.mAlpha);
            }
        }
    }

    public void setWindowBlurGradient(float x0, float y0, float x1, float y1, int[] colors) {
        if (this.mSFBlurGeometryCache == null || this.mSFBlurGeometryCache.mStyle < 0) {
            return;
        }
        if (x0 == x1 && y0 == y1) {
            return;
        }
        boolean validColor = colors.length == 3;
        for (int color : colors) {
            if (color > 255 || color < 0) {
                validColor = false;
                break;
            }
        }
        int convertedColor = -1;
        if (validColor) {
            convertedColor = (colors[0] * 65536) + (colors[1] * 256) + colors[2];
        }
        this.mSFBlurGeometryCache.mGradientStartPoint.x = x0;
        this.mSFBlurGeometryCache.mGradientStartPoint.y = y0;
        this.mSFBlurGeometryCache.mGradientEndPoint.x = x1;
        this.mSFBlurGeometryCache.mGradientEndPoint.y = y1;
        this.mSFBlurGeometryCache.mGradientColor = convertedColor;
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                if (!validColor) {
                    background.setGradient(this.mSFBlurGeometryCache.mGradientStartPoint.x, this.mSFBlurGeometryCache.mGradientStartPoint.y, this.mSFBlurGeometryCache.mGradientEndPoint.x, this.mSFBlurGeometryCache.mGradientEndPoint.y, convertedColor, convertedColor, convertedColor);
                } else {
                    background.setGradient(this.mSFBlurGeometryCache.mGradientStartPoint.x, this.mSFBlurGeometryCache.mGradientStartPoint.y, this.mSFBlurGeometryCache.mGradientEndPoint.x, this.mSFBlurGeometryCache.mGradientEndPoint.y, colors[0], colors[1], colors[2]);
                }
            }
        }
    }

    public void setWindowBlurRadius(float blurRadius) {
        ViewRootImpl viewRoot;
        if (this.mSFBlurGeometryCache != null && this.mSFBlurGeometryCache.mStyle == -1) {
            this.mSFBlurGeometryCache.mBlurRadius = blurRadius;
            if (this.mView != null && this.mView.isAttachedToWindow() && (viewRoot = getViewRootImpl()) != null) {
                viewRoot.setBackgroundBlurRadius(getBlurRadiusByPercent(this.mSFBlurGeometryCache.mBlurRadius));
                return;
            }
            return;
        }
        VLog.e(TAG, "setWindowBlurRadius error, should setWindowBlurEffect(-1) first!");
    }

    public void setWindowBlurScale(float scale) {
        ViewRootImpl viewRoot;
        if (this.mSFBlurGeometryCache != null && this.mSFBlurGeometryCache.mStyle == -1) {
            this.mSFBlurGeometryCache.mScale = scale;
            if (this.mView != null && this.mView.isAttachedToWindow() && (viewRoot = getViewRootImpl()) != null) {
                viewRoot.setBlurWindowScale(this.mSFBlurGeometryCache.mScale);
                return;
            }
            return;
        }
        VLog.e(TAG, "setWindowBlurScale error, should setWindowBlurEffect(-1) first!");
    }

    public void setWindowBlurMaskColor(int thresholdOfGray, int thresholdOfAreaGray, float thresholdOfMax, int lightMask, int darkMask) {
        ViewRootImpl viewRoot;
        if (this.mSFBlurGeometryCache != null && this.mSFBlurGeometryCache.mStyle == -1) {
            this.mSFBlurGeometryCache.mThresholdOfGray = thresholdOfGray;
            this.mSFBlurGeometryCache.mThresholdOfAreaGray = thresholdOfAreaGray;
            this.mSFBlurGeometryCache.mThresholdOfMax = thresholdOfMax;
            this.mSFBlurGeometryCache.mLightMask = lightMask;
            this.mSFBlurGeometryCache.mDarkMask = darkMask;
            if (this.mView != null && this.mView.isAttachedToWindow() && (viewRoot = getViewRootImpl()) != null) {
                viewRoot.setWindowBlurMaskColor(this.mSFBlurGeometryCache.mThresholdOfGray, this.mSFBlurGeometryCache.mThresholdOfAreaGray, this.mSFBlurGeometryCache.mThresholdOfMax, this.mSFBlurGeometryCache.mLightMask, this.mSFBlurGeometryCache.mDarkMask);
                return;
            }
            return;
        }
        VLog.e(TAG, "setWindowBlurMaskColor error, should setWindowBlurEffect(-1) first!");
    }

    public void setWindowBlurDarkPercent(float percent) {
        ViewRootImpl viewRoot;
        if (this.mSFBlurGeometryCache != null && this.mSFBlurGeometryCache.mStyle == -1) {
            this.mSFBlurGeometryCache.mDarkenPercent = percent;
            if (this.mView != null && this.mView.isAttachedToWindow() && (viewRoot = getViewRootImpl()) != null) {
                viewRoot.setWindowBlurDarkPercent(this.mSFBlurGeometryCache.mDarkenPercent);
                return;
            }
            return;
        }
        VLog.e(TAG, "setWindowBlurDarkPercent error, should setWindowBlurEffect(-1) first!");
    }

    public void setWindowBlurMaskFusion(float saturation, int maskColor1, float maskOpacity1, int maskFusion1, int maskColor2, float maskOpacity2, int maskFusion2, float finalOpacity, int finalFusion) {
        ViewRootImpl viewRoot;
        if (this.mSFBlurGeometryCache != null && this.mSFBlurGeometryCache.mStyle == -1) {
            this.mSFBlurGeometryCache.mSaturation = saturation;
            this.mSFBlurGeometryCache.mMaskColor_1 = maskColor1;
            this.mSFBlurGeometryCache.mMaskOpacity_1 = maskOpacity1;
            this.mSFBlurGeometryCache.mMaskFusion_1 = maskFusion1;
            this.mSFBlurGeometryCache.mMaskColor_2 = maskColor2;
            this.mSFBlurGeometryCache.mMaskOpacity_2 = maskOpacity2;
            this.mSFBlurGeometryCache.mMaskFusion_2 = maskFusion2;
            this.mSFBlurGeometryCache.mFinalOpacity = finalOpacity;
            this.mSFBlurGeometryCache.mFinalFusion = finalFusion;
            if (this.mView != null && this.mView.isAttachedToWindow() && (viewRoot = getViewRootImpl()) != null) {
                viewRoot.setWindowBlurMaskFusion(this.mSFBlurGeometryCache.mSaturation, this.mSFBlurGeometryCache.mMaskColor_1, this.mSFBlurGeometryCache.mMaskOpacity_1, this.mSFBlurGeometryCache.mMaskFusion_1, this.mSFBlurGeometryCache.mMaskColor_2, this.mSFBlurGeometryCache.mMaskOpacity_2, this.mSFBlurGeometryCache.mMaskFusion_2, this.mSFBlurGeometryCache.mFinalOpacity, this.mSFBlurGeometryCache.mFinalFusion);
                return;
            }
            return;
        }
        VLog.e(TAG, "setWindowBlurMaskFusion error, should setWindowBlurEffect(-1) first!");
    }

    public void setWindowBlurMarkerColor(int markerColor) {
        ViewRootImpl viewRoot;
        if (this.mWindowBlurMarkerColor != markerColor) {
            this.mWindowBlurMarkerColor = markerColor;
            if (this.mView != null && this.mView.isAttachedToWindow() && (viewRoot = getViewRootImpl()) != null) {
                viewRoot.setWindowBlurMarkerColor(this.mWindowBlurMarkerColor);
            }
        }
    }

    public void clearWindowBlurMarkerColor() {
        ViewRootImpl viewRoot;
        this.mWindowBlurMarkerColor = -1;
        if (this.mView != null && this.mView.isAttachedToWindow() && (viewRoot = getViewRootImpl()) != null) {
            viewRoot.clearWindowBlurMarkerColor();
        }
    }

    public void enableWindowBlurDrawTransparent(boolean enable) {
        this.mEnableWindowBlurDrawTransparent = enable;
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                background.enableDrawTransparent(this.mEnableWindowBlurDrawTransparent);
            }
        }
    }

    public void clearAggregatorFrameRtUpdates() {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                background.clearAggregatorFrameRtUpdates();
            }
        }
    }

    public int getWindowBlurParamsLength() {
        return 28;
    }

    public int getWindowBlurParams(float[] paramsIn) {
        if (this.mMaterialContentType == -1 || this.mBlurGeometry == null || paramsIn.length < 28) {
            return 0;
        }
        paramsIn[0] = this.mBlurGeometry.mBlurRadius;
        paramsIn[1] = this.mBlurGeometry.mAlpha;
        paramsIn[2] = this.mBlurGeometry.mBlurRegion.left;
        paramsIn[3] = this.mBlurGeometry.mBlurRegion.top;
        paramsIn[4] = this.mBlurGeometry.mBlurRegion.right;
        paramsIn[5] = this.mBlurGeometry.mBlurRegion.bottom;
        paramsIn[6] = this.mBlurGeometry.mCornerRadiusTL != 0.0f ? this.mBlurGeometry.mCornerRadiusTL : this.mBlurGeometry.mCornerRadius;
        paramsIn[7] = this.mBlurGeometry.mCornerRadiusTR != 0.0f ? this.mBlurGeometry.mCornerRadiusTR : this.mBlurGeometry.mCornerRadius;
        paramsIn[8] = this.mBlurGeometry.mCornerRadiusBL != 0.0f ? this.mBlurGeometry.mCornerRadiusBL : this.mBlurGeometry.mCornerRadius;
        paramsIn[9] = this.mBlurGeometry.mCornerRadiusBR != 0.0f ? this.mBlurGeometry.mCornerRadiusBR : this.mBlurGeometry.mCornerRadius;
        paramsIn[10] = this.mBlurGeometry.mStyle;
        paramsIn[11] = this.mBlurGeometry.mGradientStartPoint.x;
        paramsIn[12] = this.mBlurGeometry.mGradientStartPoint.y;
        paramsIn[13] = this.mBlurGeometry.mGradientEndPoint.x;
        paramsIn[14] = this.mBlurGeometry.mGradientEndPoint.y;
        paramsIn[15] = this.mBlurGeometry.mGradientColor;
        paramsIn[16] = this.mBlurGeometry.mSaturation;
        paramsIn[17] = this.mBlurGeometry.mMaskColor_1;
        paramsIn[18] = this.mBlurGeometry.mMaskOpacity_1;
        paramsIn[19] = this.mBlurGeometry.mMaskFusion_1;
        paramsIn[20] = this.mBlurGeometry.mMaskColor_2;
        paramsIn[21] = this.mBlurGeometry.mMaskOpacity_2;
        paramsIn[22] = this.mBlurGeometry.mMaskFusion_2;
        paramsIn[23] = this.mBlurGeometry.mFinalOpacity;
        paramsIn[24] = this.mBlurGeometry.mFinalFusion;
        paramsIn[25] = this.mBlurGeometry.mEnableG2Style ? 1.0f : 0.0f;
        paramsIn[26] = this.mBlurGeometry.mWindowBlurPerfLevel != -1 ? this.mBlurGeometry.mWindowBlurPerfLevel : 1.0f;
        paramsIn[27] = 0.0f;
        return 28;
    }

    public void enableWindowBlurDrawFallbackColor(boolean enable) {
        this.mEnableWindowBlurDrawFallbackColor = enable;
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                background.enableDrawFallbackColor(this.mEnableWindowBlurDrawFallbackColor);
            }
        }
    }

    public void enableForceUpdateInFirstFrame(boolean enable) {
        this.mEnableForceUpdateInFirstFrame = enable;
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                background.enableForceUpdateInFirstFrame(this.mEnableForceUpdateInFirstFrame);
            }
        }
    }

    public void enableWindowBlurSkipDraw(boolean enable) {
        this.mEnableWindowBlurSkipDraw = enable;
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            BackgroundBlurDrawable background = this.mView.getBackground();
            if (background instanceof BackgroundBlurDrawable) {
                background.enableSkipDraw(this.mEnableWindowBlurSkipDraw);
            }
        }
    }

    public void setBackdropBlurEffect(int style, boolean useKawaseBlur, boolean forceUpdateBackground, boolean needLayerRecorder, boolean blurredBackground, boolean blendWithBackground) {
        setBackdropBlurEffect(style, useKawaseBlur, forceUpdateBackground, needLayerRecorder, blurredBackground, blendWithBackground, false);
    }

    public void setBackdropBlurEffect(int style, boolean useKawaseBlur, boolean forceUpdateBackground, boolean needLayerRecorder, boolean blurredBackground, boolean blendWithBackground, boolean needNoDelayBlur) {
        if (this.mBlurGeometry == null) {
            this.mBlurGeometry = new IVivoBlurRender.BlurGeometry();
        }
        this.mBlurGeometry.mOptimizedKawaseBlurEnabled = useKawaseBlur;
        this.mBlurGeometry.mForceUpdateBackground = forceUpdateBackground;
        this.mBlurGeometry.mNeedLayerRecorder = needLayerRecorder;
        this.mBlurGeometry.mBlurredBackground = blurredBackground;
        this.mBlurGeometry.mStyle = style;
        this.mBlurGeometry.mBlendWithBackground = blendWithBackground;
        this.mBlurGeometry.mNeedNoDelayBlur = needNoDelayBlur;
        BlurMaterial.resolveBlurGeometryByStyle(this.mBlurGeometry, this.mBlurGeometry.mStyle);
        VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBackdropBlurEffect(this.mView, this.mBlurGeometry);
                blurRender.resetFrameDrawnWithBackgroundState();
            } else {
                VLog.d(TAG, "setBackdropBlurEffect View:" + this.mView + " error: No RootBlurRender");
            }
        }
    }

    public void setBlurInvalidated() {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurInvalidated(this.mView);
            } else {
                VLog.d(TAG, "setBlurInvalidated View:" + this.mView + " error: No RootBlurRender");
            }
        }
    }

    public void setBlurredBackground(boolean blurredBackground) {
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mBlurredBackground = blurredBackground;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurredBackground(this.mView, blurredBackground);
            } else {
                VLog.d(TAG, "setBlurredBackground View:" + this.mView + " error: No RootBlurRender");
            }
        }
    }

    public void setMaxBlurFps(int maxFps) {
        LogUtils.d(TAG, "VivoViewImpl setMaxBlurFps: " + maxFps);
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setMaxBlurFps(this.mView, maxFps);
            } else {
                VLog.d(TAG, "setMaxBlurFps View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mRequestedBlurFps = maxFps;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurAlpha(float alpha) {
        LogUtils.d(TAG, "VivoViewImpl setBlurAlpha: " + alpha);
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurAlpha(this.mView, alpha);
            } else {
                VLog.d(TAG, "setBlurAlpha View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mAlpha = (int) (255.0f * alpha);
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurCustomized(float blurRadius, float saturation, int maskColor1, float maskOpacity1, int maskFusion1, int maskColor2, float maskOpacity2, int maskFusion2, float finalOpacity, int finalFusion) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender == null) {
                VLog.d(TAG, "setBlurCustomized View:" + this.mView + " error: No RootBlurRender");
            } else {
                blurRender.setBlurCustomized(this.mView, blurRadius, saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
            }
        }
        if (this.mBlurGeometry != null && this.mBlurGeometry.mStyle >= 0) {
            this.mBlurGeometry.mBlurRadius = blurRadius;
            this.mBlurGeometry.mSaturation = saturation;
            this.mBlurGeometry.mMaskColor_1 = maskColor1;
            this.mBlurGeometry.mMaskOpacity_1 = maskOpacity1;
            this.mBlurGeometry.mMaskFusion_1 = maskFusion1;
            this.mBlurGeometry.mMaskColor_2 = maskColor2;
            this.mBlurGeometry.mMaskOpacity_2 = maskOpacity2;
            this.mBlurGeometry.mMaskFusion_2 = maskFusion2;
            this.mBlurGeometry.mFinalOpacity = finalOpacity;
            this.mBlurGeometry.mFinalFusion = finalFusion;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setFallbackMaskOpacity(float opacity) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setFallbackMaskOpacity(this.mView, opacity);
            } else {
                VLog.d(TAG, "setFallbackMaskOpacity View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null && this.mBlurGeometry.mStyle >= 0) {
            this.mBlurGeometry.mFallbackMaskOpacity = opacity;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void clearBackdropBlurEffect() {
        if (this.mView != null && this.mView.getRenderNode() != null) {
            this.mView.getRenderNode().removeBackdropBlurEffect();
        }
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.clearBackdropBlurEffect(this.mView);
            } else {
                VLog.d(TAG, "clearBackdropBlurEffect View:" + this.mView + " error: No RootBlurRender");
            }
        }
        this.mBlurGeometry = null;
    }

    public void forceUpdateBackdropBlurEffectBackground(boolean force) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.forceUpdateBackdropBlurEffectBackground(this.mView, force);
            } else {
                VLog.d(TAG, "forceUpdateBackdropBlurEffectBackground View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mForceUpdateBackground = force;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurBackgroundScale(float scale) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurBackgroundScale(this.mView, scale);
            } else {
                VLog.d(TAG, "setBlurBackgroundScale View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null && this.mBlurGeometry.mStyle < 0) {
            this.mBlurGeometry.mBackgroundWindowScale = scale;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurScale(float scale) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurScale(this.mView, scale);
            } else {
                VLog.d(TAG, "setBlurScale View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null && this.mBlurGeometry.mStyle >= 0) {
            this.mBlurGeometry.mScale = scale;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurMaskColor(int thresholdOfGray, int thresholdOfAreaGray, float thresholdOfMax, int lightMask, int darkMask) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurMaskColor(this.mView, thresholdOfGray, thresholdOfAreaGray, thresholdOfMax, lightMask, darkMask);
            } else {
                VLog.d(TAG, "setBlurMaskColor View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null && this.mBlurGeometry.mStyle < 0) {
            this.mBlurGeometry.mThresholdOfGray = thresholdOfGray;
            this.mBlurGeometry.mThresholdOfAreaGray = thresholdOfAreaGray;
            this.mBlurGeometry.mThresholdOfMax = thresholdOfMax;
            this.mBlurGeometry.mLightMask = lightMask;
            this.mBlurGeometry.mDarkMask = darkMask;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurMaskFusion(float saturation, int maskColor1, float maskOpacity1, int maskFusion1, int maskColor2, float maskOpacity2, int maskFusion2, float finalOpacity, int finalFusion) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender == null) {
                VLog.d(TAG, "setBlurMaskFusion View:" + this.mView + " error: No RootBlurRender");
            } else {
                blurRender.setBlurMaskFusion(this.mView, saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
            }
        }
        if (this.mBlurGeometry != null && this.mBlurGeometry.mStyle < 0) {
            this.mBlurGeometry.mSaturation = saturation;
            this.mBlurGeometry.mMaskColor_1 = maskColor1;
            this.mBlurGeometry.mMaskOpacity_1 = maskOpacity1;
            this.mBlurGeometry.mMaskFusion_1 = maskFusion1;
            this.mBlurGeometry.mMaskColor_2 = maskColor2;
            this.mBlurGeometry.mMaskOpacity_2 = maskOpacity2;
            this.mBlurGeometry.mMaskFusion_2 = maskFusion2;
            this.mBlurGeometry.mFinalOpacity = finalOpacity;
            this.mBlurGeometry.mFinalFusion = finalFusion;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void suppressBlurUpdate(boolean suppress) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.suppressBlurUpdate(this.mView, suppress);
            } else {
                VLog.d(TAG, "suppressBlurUpdate View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mSuppressed = suppress;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurRegion(RectF rect, float radius) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurRegion(this.mView, rect, radius);
            } else {
                VLog.d(TAG, "setBlurRegion View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mBlurRegion = rect;
            this.mBlurGeometry.mCornerRadius = radius;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurCornerRadius(float radius) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurCornerRadius(this.mView, radius);
            } else {
                VLog.d(TAG, "setBlurCornerRadius View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mCornerRadius = radius;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurGroupID(int groupID) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurGroupId(this.mView, groupID);
            } else {
                VLog.d(TAG, "setBlurGroupID View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mGroupId = groupID;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurRadius(float blurRadius) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurRadius(this.mView, blurRadius);
            } else {
                VLog.d(TAG, "setBlurRadius View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null && this.mBlurGeometry.mStyle < 0) {
            this.mBlurGeometry.mBlurRadius = blurRadius;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void enableBlurG2Style(boolean enable) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.enableBlurG2Style(this.mView, enable);
            } else {
                VLog.d(TAG, "enableBlurG2Style View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mEnableG2Style = enable;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void enableMaterialClipWhenBlend(boolean enable) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.enableClipWhenBlend(this.mView, enable);
            } else {
                VLog.d(TAG, "enableClipWhenBlend View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mEnableClipWhenBlend = enable;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void enableWindowBlurG2Style(boolean z) {
        if (this.mSFBlurGeometryCache != null) {
            this.mSFBlurGeometryCache.mEnableG2Style = z;
            if (this.mView != null && this.mView.isAttachedToWindow()) {
                if (this.mView.getBackground() instanceof BackgroundBlurDrawable) {
                    this.mView.getBackground().enableWindowBlurG2Style(z ? 1 : 0);
                    return;
                }
                ViewRootImpl viewRootImpl = getViewRootImpl();
                if (viewRootImpl != null) {
                    Drawable drawableCreateBackgroundBlurDrawable = viewRootImpl.createBackgroundBlurDrawable();
                    drawableCreateBackgroundBlurDrawable.enableWindowBlurG2Style(z ? 1 : 0);
                    this.mView.setBackground(drawableCreateBackgroundBlurDrawable);
                    return;
                }
                return;
            }
            return;
        }
        VLog.e(TAG, "enableWindowBlurG2Style error, should setMaterial first!");
    }

    public void setBlurDarkenPercent(float darkenPercent) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurDarkenPercent(this.mView, darkenPercent);
            } else {
                VLog.d(TAG, "setBlurDarkenPercent View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null && this.mBlurGeometry.mStyle < 0) {
            this.mBlurGeometry.mDarkenPercent = darkenPercent;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setVibrancyScaleFix(float scaleFix) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setVibrancyScaleFix(this.mView, scaleFix);
            } else {
                VLog.d(TAG, "setVibrancyScaleFix View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mVibrancyScaleFix = scaleFix;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setBlurGradient(float x0, float y0, float x1, float y1, int[] colors) {
        boolean validColor = true;
        if (colors.length != 3) {
            validColor = false;
        }
        for (int color : colors) {
            if (color > 255 || color < 0) {
                validColor = false;
                break;
            }
        }
        if (x0 == x1 && y0 == y1) {
            return;
        }
        int convertedColor = -1;
        if (validColor) {
            convertedColor = (colors[0] * 65536) + (colors[1] * 256) + colors[2];
        }
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.setBlurGradient(this.mView, x0, y0, x1, y1, convertedColor);
            } else {
                VLog.d(TAG, "setBlurGradient View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null && this.mBlurGeometry.mStyle >= 0) {
            this.mBlurGeometry.mGradientColor = convertedColor;
            this.mBlurGeometry.mGradientStartPoint.x = x0;
            this.mBlurGeometry.mGradientStartPoint.y = y0;
            this.mBlurGeometry.mGradientEndPoint.x = x1;
            this.mBlurGeometry.mGradientEndPoint.y = y1;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public boolean hasBackdropBlurEffect() {
        return this.mBlurGeometry != null;
    }

    private IVivoBlurRender getRootBlurRender() {
        if (this.mView != null && this.mView.getViewRootImpl() != null) {
            return this.mView.getViewRootImpl().getVivoBlurRender();
        }
        return null;
    }

    public void setVibrancyEffect(int style, int type) {
        if (this.mBlurGeometry != null) {
            this.mVibrancyEffectShader = new RuntimeShader(readFile(this.mView.getContext(), 51445768));
            BlurMaterial.resolveVibrancyEffectByStyle(this.mVibrancyEffectShader, style, type);
            setVibrancyEffect(this.mVibrancyEffectShader.getNativeShaderBuilderForUser(), type);
        }
    }

    public void setVibrancyEffect(int style, int type, int contentType) {
        setMaterial(style, contentType);
        setVibrancyEffect(style, type);
    }

    public void setVibrancyEffect(long nativeRuntimeShader) {
        setVibrancyEffect(nativeRuntimeShader, 0);
    }

    public void setVibrancyEffect(long nativeRuntimeShader, int type) {
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mVibrancyEffectType = type;
            this.mBlurGeometry.mNativeRuntimeShaderInstance = nativeRuntimeShader;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            VivoBlurRender blurRender = (VivoBlurRender) getRootBlurRender();
            if (blurRender != null) {
                blurRender.setVibrancyEffect(this.mView, nativeRuntimeShader, type);
            } else {
                VLog.d(TAG, "setVibrancyEffect View:" + this.mView + " error: No RootBlurRender");
            }
        }
    }

    public void clearVibrancyEffect() {
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mVibrancyEffectType = 0;
            this.mBlurGeometry.mNativeRuntimeShaderInstance = 0L;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            VivoBlurRender blurRender = (VivoBlurRender) getRootBlurRender();
            if (blurRender != null) {
                blurRender.setVibrancyEffect(this.mView, 0L, 0);
            } else {
                VLog.d(TAG, "clearVibrancyEffect View:" + this.mView + " error: No RootBlurRender");
            }
        }
    }

    public void usePreservedTexture(boolean usePreservedTexture) {
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            IVivoBlurRender blurRender = getRootBlurRender();
            if (blurRender != null) {
                blurRender.usePreservedTexture(this.mView, usePreservedTexture);
            } else {
                VLog.d(TAG, "usePreservedTexture View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mAllowPreservedTexture = Boolean.valueOf(usePreservedTexture);
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
    }

    public void setMaterialNoise(Bitmap materialNoise) {
        if (materialNoise == null || materialNoise.isRecycled()) {
            VLog.d(TAG, "setMaterialNoise: bitmap is null or recycled");
            if (mMaterialNoise == null) {
                mMaterialNoise = readImage(this.mView.getContext(), 51445766);
            }
        } else {
            mMaterialNoise = materialNoise;
        }
        long noiseHandle = 0;
        if (mMaterialNoise != null) {
            noiseHandle = mMaterialNoise.getNativeInstance();
        }
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mNativeNoiseBitmapHandle = noiseHandle;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            VivoBlurRender blurRender = (VivoBlurRender) getRootBlurRender();
            if (blurRender == null) {
                VLog.d(TAG, "setMaterialNoise View:" + this.mView + " error: No RootBlurRender");
            } else {
                blurRender.setMaterialNoise(this.mView, noiseHandle);
            }
        }
    }

    public void setVibrancyBackground(Bitmap background) {
        long bitmapHandle = (background == null || background.isRecycled()) ? 0L : background.getNativeInstance();
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mNativeVibrancyBackgroundBitmapHandle = bitmapHandle;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            VivoBlurRender blurRender = (VivoBlurRender) getRootBlurRender();
            if (blurRender != null) {
                blurRender.setVibrancyBackground(this.mView, bitmapHandle);
            } else {
                VLog.d(TAG, "setVibrancyBackground View:" + this.mView + " error: No RootBlurRender");
            }
        }
        if (this.mPreserveVibrancyWhenDetach) {
            mMaterialBackground = background;
        }
    }

    public boolean isSupportViewBlur() {
        return IVivoBlurRender.isSupportViewBlur();
    }

    public void setGrayClear(int clearGrayType) {
        if (this.mBlurGeometry != null) {
            this.mBlurGeometry.mClearGrayType = clearGrayType;
            VivoBlurRender.setBlurGeometryToRenderNode(this.mView, this.mBlurGeometry);
        }
        if (this.mView != null && this.mView.isAttachedToWindow()) {
            VivoBlurRender blurRender = (VivoBlurRender) getRootBlurRender();
            if (blurRender != null) {
                blurRender.setGrayClear(this.mView, clearGrayType);
            } else {
                VLog.d(TAG, "setGrayClear View:" + this.mView + " error: No RootBlurRender");
            }
        }
    }

    private Bitmap readImage(Context context, int resourceId) throws Resources.NotFoundException, IOException {
        try {
            InputStream stream = context.getResources().openRawResource(resourceId);
            Bitmap bitmap = BitmapFactory.decodeStream(stream);
            stream.close();
            return bitmap;
        } catch (IOException e) {
            VLog.e(TAG, "Unrecognized image " + Integer.toString(resourceId));
            e.printStackTrace();
            return null;
        }
    }

    private String readFile(Context context, int resourceId) throws Resources.NotFoundException {
        try {
            InputStream stream = context.getResources().openRawResource(resourceId);
            return new String(Streams.readFully(new InputStreamReader(stream)));
        } catch (IOException e) {
            VLog.e(TAG, "Unrecognized shader " + Integer.toString(resourceId));
            throw new RuntimeException(e);
        }
    }

    private boolean styleNeedNoiseImage(int style) {
        return (style >= 51 && style <= 53) || (style >= 251 && style <= 254) || (style >= 256 && style <= 265);
    }

    public boolean getWindowBlurAutoAlpha() {
        return this.mIsWindowBlurAutoAlpha;
    }

    public void setWindowBlurAutoAlpha(boolean isAutoAlpha) {
        this.mIsWindowBlurAutoAlpha = isAutoAlpha;
        if (!this.mIsWindowBlurAutoAlpha) {
            setWindowBlurAlpha(1.0f);
        }
    }

    public void setMaterialForce(int style, int contentType) {
        if (this.mView == null) {
            return;
        }
        if (style < 0) {
            if (contentType == 0) {
                clearBackdropBlurEffect();
                setWindowBlurEffect(style);
                this.mMaterialContentType = contentType;
                return;
            }
            if (contentType == 1) {
                clearWindowBlurEffect();
                setBackdropBlurEffect(-1, false, true, false, false, false);
                this.mMaterialContentType = contentType;
                return;
            }
            if (contentType == 2) {
                clearWindowBlurEffect();
                setBackdropBlurEffect(-1, false, true, true, false, false);
                this.mMaterialContentType = contentType;
                return;
            } else if (contentType == 3) {
                clearWindowBlurEffect();
                setBackdropBlurEffect(-1, false, true, true, false, true);
                this.mMaterialContentType = contentType;
                return;
            } else {
                if (contentType == 4) {
                    setWindowBlurEffect(style, true);
                    setBackdropBlurEffect(-1, false, true, true, false, false, true);
                    this.mMaterialContentType = contentType;
                    return;
                }
                return;
            }
        }
        if (contentType == 0) {
            clearBackdropBlurEffect();
            setWindowBlurEffect(style);
            if (this.mIsWindowBlurAutoAlpha) {
                setWindowBlurAlpha(this.mView.getAlpha());
            }
            this.mMaterialContentType = contentType;
            return;
        }
        if (contentType == 1) {
            clearWindowBlurEffect();
            setBackdropBlurEffect(style, true, true, false, false, false);
            this.mMaterialContentType = contentType;
            if (styleNeedNoiseImage(style)) {
                setMaterialNoise(null);
                return;
            }
            return;
        }
        if (contentType == 2) {
            clearWindowBlurEffect();
            setBackdropBlurEffect(style, true, true, true, false, false);
            this.mMaterialContentType = contentType;
            if (styleNeedNoiseImage(style)) {
                setMaterialNoise(null);
                return;
            }
            return;
        }
        if (contentType == 3) {
            clearWindowBlurEffect();
            setBackdropBlurEffect(style, true, true, true, false, true);
            this.mMaterialContentType = contentType;
            if (styleNeedNoiseImage(style)) {
                setMaterialNoise(null);
                return;
            }
            return;
        }
        if (contentType == 4) {
            setWindowBlurEffect(style, true);
            if (this.mIsWindowBlurAutoAlpha) {
                setWindowBlurAlpha(this.mView.getAlpha());
            }
            setBackdropBlurEffect(style, true, true, true, false, false, true);
            this.mMaterialContentType = contentType;
        }
    }

    public boolean setMaterial(int style, int contentType) {
        if (this.mView == null || !isSupportViewBlur() || !VivoBlur.ENABLE_BLUR) {
            return false;
        }
        setMaterialForce(style, contentType);
        return true;
    }

    public void setRecorderBlurredBackground(boolean blurredBackground) {
        if (this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurredBackground(blurredBackground);
        }
    }

    public void setMaterialCornerRadius(float radius) {
        setMaterialCornerRadius(radius, radius, radius, radius);
    }

    public void setMaterialCornerRadius(float cornerRadiusTL, float cornerRadiusTR, float cornerRadiusBL, float cornerRadiusBR) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurCornerRadius(cornerRadiusTL);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurCornerRadius(cornerRadiusTL, cornerRadiusTR, cornerRadiusBL, cornerRadiusBR);
        } else if (this.mMaterialContentType == 4) {
            setBlurCornerRadius(cornerRadiusTL);
            setWindowBlurCornerRadius(cornerRadiusTL, cornerRadiusTR, cornerRadiusBL, cornerRadiusBR);
        }
    }

    public void setMaterialRegion(RectF region, float radius) {
        setMaterialRegion(region, radius, radius, radius, radius, false);
    }

    public void setMaterialRegion(RectF region, float cornerRadiusTL, float cornerRadiusTR, float cornerRadiusBL, float cornerRadiusBR) {
        setMaterialRegion(region, cornerRadiusTL, cornerRadiusTR, cornerRadiusBL, cornerRadiusBR, false);
    }

    public void setMaterialRegion(RectF region, float cornerRadiusTL, float cornerRadiusTR, float cornerRadiusBL, float cornerRadiusBR, boolean skipCustomRegion) {
        this.mIsSkipCustomWindowBlurRegion = skipCustomRegion;
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurRegion(region, cornerRadiusTL);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurRegion(region, cornerRadiusTL, cornerRadiusTR, cornerRadiusBL, cornerRadiusBR);
        } else if (this.mMaterialContentType == 4) {
            setBlurRegion(region, cornerRadiusTL);
            setWindowBlurRegion(region, cornerRadiusTL, cornerRadiusTR, cornerRadiusBL, cornerRadiusBR);
        }
    }

    public void setMaterialForceUpdateBg(boolean force) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3 || this.mMaterialContentType == 4) {
            forceUpdateBackdropBlurEffectBackground(force);
        }
    }

    public void setMaterialGroupID(int id) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3 || this.mMaterialContentType == 4) {
            setBlurGroupID(id);
        }
    }

    public void setMaterialGradient(float x0, float y0, float x1, float y1, int[] colors) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurGradient(x0, y0, x1, y1, colors);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurGradient(x0, y0, x1, y1, colors);
        } else if (this.mMaterialContentType == 4) {
            setBlurGradient(x0, y0, x1, y1, colors);
            setWindowBlurGradient(x0, y0, x1, y1, colors);
        }
    }

    public void setMaterialBlurRadius(float blurRadius) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurRadius(blurRadius);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurRadius(blurRadius);
        } else if (this.mMaterialContentType == 4) {
            setBlurRadius(blurRadius);
            setWindowBlurRadius(blurRadius);
        }
    }

    public void enableMaterialG2Style(boolean enable) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            enableBlurG2Style(enable);
            return;
        }
        if (this.mMaterialContentType == 0) {
            enableWindowBlurG2Style(enable);
        } else if (this.mMaterialContentType == 4) {
            enableBlurG2Style(enable);
            enableWindowBlurG2Style(enable);
        }
    }

    public void setMaterialDarkenPercent(float darkenPercent) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurDarkenPercent(darkenPercent);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurDarkPercent(darkenPercent);
        } else if (this.mMaterialContentType == 4) {
            setBlurDarkenPercent(darkenPercent);
            setWindowBlurDarkPercent(darkenPercent);
        }
    }

    public void setMaterialBackgroundScale(float scale) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3 || this.mMaterialContentType == 4) {
            setBlurBackgroundScale(scale);
        }
    }

    public void setMaterialScale(float scale) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurScale(scale);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurScale(scale);
        } else if (this.mMaterialContentType == 4) {
            setBlurScale(scale);
            setWindowBlurScale(scale);
        }
    }

    public void setMaterialMaskColor(int thresholdOfGray, int thresholdOfAreaGray, float thresholdOfMax, int lightMask, int darkMask) {
        int thresholdOfGray2 = ((thresholdOfGray * 1000) + lightMask) - ((lightMask / 1000) * 1000);
        int thresholdOfGray3 = thresholdOfAreaGray * 1000;
        int thresholdOfAreaGray2 = (thresholdOfGray3 + darkMask) - ((darkMask / 1000) * 1000);
        int lightMask2 = lightMask / 1000;
        int darkMask2 = darkMask / 1000;
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurMaskColor(thresholdOfGray2, thresholdOfAreaGray2, thresholdOfMax, lightMask2, darkMask2);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurMaskColor(thresholdOfGray2, thresholdOfAreaGray2, thresholdOfMax, lightMask2, darkMask2);
        } else if (this.mMaterialContentType == 4) {
            setBlurMaskColor(thresholdOfGray2, thresholdOfAreaGray2, thresholdOfMax, lightMask2, darkMask2);
            setWindowBlurMaskColor(thresholdOfGray2, thresholdOfAreaGray2, thresholdOfMax, lightMask2, darkMask2);
        }
    }

    public void setMaterialMaskFusion(float saturation, int maskColor1, float maskOpacity1, int maskFusion1, int maskColor2, float maskOpacity2, int maskFusion2, float finalOpacity, int finalFusion) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurMaskFusion(saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurMaskFusion(saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
        } else if (this.mMaterialContentType == 4) {
            setBlurMaskFusion(saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
            setWindowBlurMaskFusion(saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
        }
    }

    public void setMaterialFPS(int requestedFps) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3 || this.mMaterialContentType == 4) {
            setMaxBlurFps(requestedFps);
        }
    }

    public void setMaterialUpdateSuppressed(boolean suppressed) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3 || this.mMaterialContentType == 4) {
            suppressBlurUpdate(suppressed);
        }
    }

    public void setMaterialAlpha(float alpha) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurAlpha(alpha);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurAlpha(alpha);
        } else if (this.mMaterialContentType == 4) {
            setBlurAlpha(alpha);
            setWindowBlurAlpha(alpha);
        }
    }

    public void setMaterialCustomized(float blurRadius, float saturation, int maskColor1, float maskOpacity1, int maskFusion1, int maskColor2, float maskOpacity2, int maskFusion2, float finalOpacity, int finalFusion) {
        if (this.mMaterialContentType == 1 || this.mMaterialContentType == 2 || this.mMaterialContentType == 3) {
            setBlurCustomized(blurRadius, saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
            return;
        }
        if (this.mMaterialContentType == 0) {
            setWindowBlurCustomized(blurRadius, saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
        } else if (this.mMaterialContentType == 4) {
            setBlurCustomized(blurRadius, saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
            setWindowBlurCustomized(blurRadius, saturation, maskColor1, maskOpacity1, maskFusion1, maskColor2, maskOpacity2, maskFusion2, finalOpacity, finalFusion);
        }
    }

    public void clearMaterial() {
        clearBackdropBlurEffect();
        clearWindowBlurEffect();
        this.mMaterialContentType = -1;
    }

    public boolean setMaterial(Bundle bundle) {
        return setMaterial(bundle.getInt(IVivoBlurRender.BlurGeometry.STYLE), bundle.getInt(IVivoBlurRender.BlurGeometry.CONTENT_TYPE));
    }

    public void setMaterialCustomized(Bundle bundle) {
        setMaterialCustomized(bundle.getFloat(IVivoBlurRender.BlurGeometry.BLUR_RADIUS), bundle.getFloat(IVivoBlurRender.BlurGeometry.SATURATION), bundle.getInt(IVivoBlurRender.BlurGeometry.MASK_COLOR1), bundle.getFloat(IVivoBlurRender.BlurGeometry.MASK_OPACITY1), bundle.getInt(IVivoBlurRender.BlurGeometry.MASK_FUSION1), bundle.getInt(IVivoBlurRender.BlurGeometry.MASK_COLOR2), bundle.getFloat(IVivoBlurRender.BlurGeometry.MASK_OPACITY2), bundle.getInt(IVivoBlurRender.BlurGeometry.MASK_FUSION2), bundle.getFloat(IVivoBlurRender.BlurGeometry.FINAL_OPACITY), bundle.getInt(IVivoBlurRender.BlurGeometry.FINAL_FUSION));
    }

    public void setMaterialCornerRadius(Bundle bundle) {
        setMaterialCornerRadius(bundle.getFloat(IVivoBlurRender.BlurGeometry.CORNER_RADIUS_TL), bundle.getFloat(IVivoBlurRender.BlurGeometry.CORNER_RADIUS_TR), bundle.getFloat(IVivoBlurRender.BlurGeometry.CORNER_RADIUS_BL), bundle.getFloat(IVivoBlurRender.BlurGeometry.CORNER_RADIUS_BR));
    }

    public void setMaterialRegion(Bundle bundle) {
        setMaterialRegion((RectF) bundle.get(IVivoBlurRender.BlurGeometry.REGION), bundle.getFloat(IVivoBlurRender.BlurGeometry.RADIUS));
    }

    public void setMaterialGradient(Bundle bundle) {
        setMaterialGradient(bundle.getFloat(IVivoBlurRender.BlurGeometry.X0), bundle.getFloat(IVivoBlurRender.BlurGeometry.Y0), bundle.getFloat(IVivoBlurRender.BlurGeometry.X1), bundle.getFloat(IVivoBlurRender.BlurGeometry.Y1), bundle.getIntArray(IVivoBlurRender.BlurGeometry.COLORS));
    }

    public void setMaterialMaskColor(Bundle bundle) {
        setMaterialMaskColor(bundle.getInt(IVivoBlurRender.BlurGeometry.THRESHOLD_OF_GRAY), bundle.getInt(IVivoBlurRender.BlurGeometry.THRESHOLD_OF_AREA_GRAY), bundle.getFloat(IVivoBlurRender.BlurGeometry.THRESHOLD_OF_MAX), bundle.getInt(IVivoBlurRender.BlurGeometry.LIGHT_MASK), bundle.getInt(IVivoBlurRender.BlurGeometry.DARK_MASK));
    }

    public void setMaterialMaskFusion(Bundle bundle) {
        setMaterialMaskFusion(bundle.getFloat(IVivoBlurRender.BlurGeometry.SATURATION), bundle.getInt(IVivoBlurRender.BlurGeometry.MASK_COLOR1), bundle.getFloat(IVivoBlurRender.BlurGeometry.MASK_OPACITY1), bundle.getInt(IVivoBlurRender.BlurGeometry.MASK_FUSION1), bundle.getInt(IVivoBlurRender.BlurGeometry.MASK_COLOR2), bundle.getFloat(IVivoBlurRender.BlurGeometry.MASK_OPACITY2), bundle.getInt(IVivoBlurRender.BlurGeometry.MASK_FUSION2), bundle.getFloat(IVivoBlurRender.BlurGeometry.FINAL_OPACITY), bundle.getInt(IVivoBlurRender.BlurGeometry.FINAL_FUSION));
    }

    public void setVibrancyEffect(Bundle bundle) {
        long shaderBuilder = bundle.getLong(IVivoBlurRender.BlurGeometry.VIBRANCY_SHADER_BUILDER, 0L);
        if (shaderBuilder != 0) {
            setVibrancyEffect(shaderBuilder, bundle.getInt(IVivoBlurRender.BlurGeometry.VIBRANCY_TYPE));
        } else {
            setVibrancyEffect(bundle.getInt(IVivoBlurRender.BlurGeometry.VIBRANCY_STYLE), bundle.getInt(IVivoBlurRender.BlurGeometry.VIBRANCY_TYPE));
        }
    }

    public int getMaterialContentType() {
        return this.mMaterialContentType;
    }

    private String getControlActivity() {
        CharSequence activity;
        String controlactivity;
        ViewRootImpl viewRootImpl = getViewRootImpl();
        if (viewRootImpl != null && (activity = viewRootImpl.getTitle()) != null && (controlactivity = activity.toString()) != null && !controlactivity.equals("") && controlactivity.contains(VivoRemoteClipConstans.UNIX_SEPARATOR)) {
            return controlactivity.split(VivoRemoteClipConstans.UNIX_SEPARATOR)[1];
        }
        return null;
    }

    public int getLayerType(Context context, int layerType) {
        if (layerType != 1 || this.mHardwareLayerOversize) {
            return layerType;
        }
        if (this.mForceHardwareLayer) {
            return 2;
        }
        String activityName = null;
        if (context != null) {
            activityName = context.getClass().getSimpleName();
        }
        String viewName = null;
        if (this.mView != null) {
            viewName = this.mView.getClass().getSimpleName();
        }
        if (VspaManager.getInstance().forceViewHardwareAccelerated(activityName, viewName)) {
            this.mForceHardwareLayer = true;
            return 2;
        }
        return layerType;
    }

    public int adjustLayerType(int width, int height) {
        int layer = this.mView.getLayerType();
        if (this.mForceHardwareLayer && this.mForceHardwareLayer) {
            View.AttachInfo attachInfo = this.mView.mAttachInfo;
            if (attachInfo != null && attachInfo.mScalingRequired) {
                width = (int) ((width * attachInfo.mApplicationScale) + 0.5f);
                height = (int) ((height * attachInfo.mApplicationScale) + 0.5f);
            }
            if (width > 16384 || height > 16384) {
                this.mHardwareLayerOversize = true;
                this.mView.setLayerType(1, this.mView.mLayerPaint);
                VLog.d(TAG, "View over size back to SOFTWARE " + this.mView.getClass().getSimpleName());
                return 1;
            }
        }
        return layer;
    }
}
