package android.view;

import android.R;
import android.app.ActivityThread;
import android.app.WindowConfiguration;
import android.app.anr.ANRMonitor;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.BLASTBufferQueue;
import android.graphics.Color;
import android.graphics.FrameInfo;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerExecutor;
import android.os.Message;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.os.Trace;
import android.util.FtDeviceInfo;
import android.util.Log;
import android.util.VivoMwUtils;
import android.view.SurfaceControl;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.blur.IVivoBlurRender;
import android.view.blur.VivoBlurRender;
import android.widget.VivoColorWheelManager;
import android.window.ClientWindowFrames;
import com.android.internal.policy.DecorView;
import com.android.internal.policy.NavigationBarBlurBackground;
import com.android.internal.policy.NavigationBarPolicy;
import com.android.internal.policy.NavigationBarWindow;
import com.android.internal.policy.PhoneWindow;
import com.android.internal.util.FastPrintWriter;
import com.vivo.blur.VivoBlur;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.game.GameManager;
import com.vivo.perf.bigdata.Jank;
import com.vivo.perf.bigdata.SlideBigData;
import com.vivo.sars.VivoDisplayFrozenChecker;
import com.vivo.services.cipher.utils.SecurityKeyException;
import com.vivo.vdragdrop.manager.VivoDragManager;
import com.vivo.vspa.VspaManager;
import com.vivo.vspa.loadaware.LoadWareManager;
import com.vivo.vspa.promotion.FrameRequestManager;
import com.vivo.vspa.promotion.MotionTrackingManager;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import libcore.io.IoUtils;
import vivo.app.VivoFrameworkFactory;
import vivo.app.adaptiveui.manager.AdaptiveUiManager;
import vivo.app.vperf.AbsVivoPerfManager;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class VivoViewRootImplImpl implements IVivoViewRootImpl {
    private static final float BITMAP_SCALE_VALUE = 0.25f;
    private static final String INPUT_LOG_TAG = "ViewRootImpl";
    private static final int MSG_CHINEFFECT_REFRESH_OFF = 1;
    private static final int MSG_CHINEFFECT_REFRESH_OFF_LOWEST_RATE = 2;
    static final String TAG = "VivoViewRootImplImpl";
    private static final float TRANS_WINDOW_THRESHOLD = 0.9f;
    private static final int sChinEffectOffFrameRate = 5;
    private static final int sChinEffectOffLowestFrameRate = 1;
    private static final int sChinEffectOnFrameRate = 70;
    private static final int sDefaultDelayTime = 1500;
    private static final int sFirstDrawDelayTime = 5000;
    private static final int sLowestFrameDelayTime = 10000;
    private ChinRegionSamplingListener mChinRegionSamplingListener;
    private VivoColorWheelManager mColorWheelManager;
    private int mDetectedFlag;
    private boolean mHasJudgeSystemApp;
    private boolean mIsInEventMapping;
    private boolean mIsInFoldMapping;
    private boolean mIsSystemApp;
    private boolean mMappingDownInLeft;
    private boolean mMappingLeft;
    private NavigationBarBlurBackground mNavBlurBackground;
    private int mSurfaceViewCount;
    private int mViewCount;
    private ViewRootImpl mViewRootImpl;
    private IVivoBlurRender mVivoBlurRender;
    private VivoDragManager mVivoDragManager;
    private IVivoWindowRemovedListener mWindowRemovedListener;
    private static final boolean IS_PAD_DEVICE = "tablet".equals(FtDeviceInfo.getDeviceType());
    private static AbsVivoPerfManager mPerf = null;
    private static int VIEW_COUNT_BOUNDARY = 60;
    private static String KEY_WHITELIST_SCROLL_TOP_BACK = "enableScrollTopBack";
    private final Rect mTempRect = new Rect();
    private NavigationBarWindow mNavigationBarWindow = null;
    private FrameRequestManager mFrameRequestManager = new FrameRequestManager(this);
    private boolean mFocus = false;
    public long mFlipFrame = 0;
    private Integer mGlobalLayerRecorderFrameRate = null;
    private Boolean mPreserveLayerRecorderTexture = null;
    private SurfaceView mLRTargetingSurfaceView = null;
    private Boolean mForceStartLayerRecorder = null;
    private Boolean mSuppressLayerRecorder = null;
    private Boolean mIgnoreWallpaperType = null;
    private boolean mHasWindowBlurViews = false;
    private boolean mHasBackgroundBlur = false;
    private IVivoBlurRender.BlurGeometry mSFBgBlurGeometryCache = null;
    private int mWindowBlurMarkerColor = -1;
    private HashSet<String> needAdjustActivities = new HashSet<String>() { // from class: android.view.VivoViewRootImplImpl.1
        {
            add(VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_MSG);
            add(VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_CHAT);
            add("com.tencent.mobileqq.activity.SplashActivity");
            add(VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_FRIENDZONE);
            add("com.google.android.apps.youtube.app.watchwhile.WatchWhileActivity");
            add("com.google.android.apps.youtube.app.watchwhile.MainActivity");
            add("com.pinterest.feature.pin.creation.CreationActivity");
            add("com.google.android.apps.youtube.music.activities.MusicActivity");
            add("com.instagram.modal.ModalActivity");
            add("com.ufotosoft.home.detail.DetailVerticalAct");
            add("com.facebook.messaging.montage.composer.MontageComposerActivity");
            add("com.instagram.mainactivity.MainActivity");
            add("com.instagram.mainactivity.InstagramMainActivity");
            add("com.instagram.creation.activity.MediaCaptureActivity");
            add("com.snap.mushroom.MainActivity");
            add("com.instagram.modal.TransparentModalActivity");
            add("com.microsoft.office.onenote.ui.navigation.ONMNavigationActivity");
            add("com.whatsapp.voipcalling.VoipActivityV2");
            add("com.android.filemanager.FileManagerActivity");
            add("com.max.xiaoheihe.module.bbs.post.ui.activitys.WebNewsPostPageActivity");
            add("com.max.xiaoheihe.module.bbs.post.ui.activitys.PicturePostPageActivity");
            add("com.vivo.browser.BrowserActivity");
        }
    };
    private PointF mLastMappingDownPoint = new PointF();
    boolean mInHoverMode = false;
    private int mLastMotionAction = 1;
    private int mIsSupportFullAod = -1;
    private PointF mLastMappingPoint = new PointF();
    private String mTag = TAG;
    private int mChinbarType = -1;
    private int mChinbarColor = 0;
    private boolean mRegistered = false;
    private final SurfaceControl.Transaction mTransaction = new SurfaceControl.Transaction();
    private boolean mChinEffectRefeshOn = false;
    private float mEventDownY = 0.0f;
    private float mEventDownX = 0.0f;
    private long mMoveDelayTime = 100;
    private final ChinEffectRefreshHandler mChinEffectRefreshHandler = new ChinEffectRefreshHandler();
    private final SurfaceControl.Transaction mChinEffectRefreshTransaction = new SurfaceControl.Transaction();
    private boolean isOverrideWindowParams = false;

    public VivoViewRootImplImpl(ViewRootImpl viewRootImpl) {
        if (viewRootImpl == null) {
            Log.i(TAG, "container is " + viewRootImpl);
        }
        this.mViewRootImpl = viewRootImpl;
        this.mSurfaceViewCount = 0;
        if (mPerf == null) {
            mPerf = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoPerfManager((Context) null);
        }
        this.mColorWheelManager = new VivoColorWheelManager(this.mViewRootImpl);
        this.mVivoDragManager = VivoDragManager.getInstance();
    }

    public void dummy() {
    }

    public void enableLog(boolean enable) {
        ViewRootImpl.LOCAL_LOGV = enable;
        ViewRootImpl.DEBUG_DRAW = enable;
        ViewRootImpl.DEBUG_LAYOUT = enable;
        ViewRootImpl.DEBUG_DIALOG = enable;
        ViewRootImpl.DEBUG_INPUT_RESIZE = enable;
        ViewRootImpl.DEBUG_ORIENTATION = enable;
        ViewRootImpl.DEBUG_TRACKBALL = enable;
        ViewRootImpl.DEBUG_IMF = enable;
        ViewRootImpl.DEBUG_CONFIGURATION = enable;
        ViewRootImpl.DEBUG_FPS = enable;
    }

    public void detectMainWindow(View v) {
        String pkgName;
        ActivityThread thread = ActivityThread.currentActivityThread();
        if (!VivoMwUtils.ENABLED && (thread == null || !ActivityThread.isMwVirtualDisplayEnabled())) {
            return;
        }
        try {
            if (WindowManagerGlobal.getInstance().mIsFirstDetect && (pkgName = ActivityThread.currentPackageName()) != null) {
                Context context = ActivityThread.currentApplication();
                WindowManagerGlobal.getInstance().mNeedDetect = this.mViewRootImpl.mWindowSession.needDetect(context.getDisplayId(), pkgName);
                WindowManagerGlobal.getInstance().mIsFirstDetect = false;
                this.mDetectedFlag = 0;
                if ("com.baidu.netdisk".equals(ActivityThread.currentPackageName())) {
                    VIEW_COUNT_BOUNDARY = SecurityKeyException.SK_ERROR_CRYPTO_HEADER;
                }
                if ("com.wscreativity.toxx".equals(ActivityThread.currentPackageName())) {
                    VIEW_COUNT_BOUNDARY = 40;
                }
            }
            if (WindowManagerGlobal.getInstance().mNeedDetect) {
                int detectedFlag = this.mDetectedFlag;
                if (this.mViewCount < VIEW_COUNT_BOUNDARY && !(v instanceof ViewGroup)) {
                    this.mViewCount++;
                    if (this.mViewCount >= VIEW_COUNT_BOUNDARY) {
                        detectedFlag |= 1;
                    }
                }
                if (detectedFlag != this.mDetectedFlag) {
                    if (this.mViewRootImpl.mWindowSession.setMainWindow(this.mViewRootImpl.mWindowAttributes.token)) {
                        VLog.d(TAG, "detectFeatureForMainWindow: " + ActivityThread.currentPackageName());
                        WindowManagerGlobal.getInstance().mNeedDetect = false;
                    }
                    this.mDetectedFlag = detectedFlag;
                }
            }
        } catch (RemoteException e) {
        }
    }

    public void reportWindowOpacityForMultilands() {
        try {
            if (this.mViewRootImpl.mWindow != null) {
                this.mViewRootImpl.mWindowSession.reportWindowOpacityForMultilands(this.mViewRootImpl.mWindow);
            }
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    public void markDrawFinished() {
        m150getMotionTrackingManager().markDrawFinished();
    }

    public FrameRequestManager getFrameRequestManager() {
        return this.mFrameRequestManager;
    }

    /* renamed from: getMotionTrackingManager, reason: merged with bridge method [inline-methods] */
    public MotionTrackingManager m150getMotionTrackingManager() {
        return this.mFrameRequestManager.getMotionTrackingManager();
    }

    public void onRenderDrawBegin(ViewRootImpl viewRootImpl, long vsyncId) {
        if (viewRootImpl != null) {
            LoadWareManager.getInstance().onRenderDrawBegin(viewRootImpl, vsyncId);
        }
    }

    public void onFocusChanged(boolean hasFocus) {
        this.mFocus = hasFocus;
        this.mFrameRequestManager.onFocusChanged(hasFocus);
    }

    public void onDetachedFromWindow() {
        this.mFocus = false;
        this.mFrameRequestManager.onDetachedFromWindow();
        if (getVivoBlurRender() != null) {
            getVivoBlurRender().informDetachedFromWindow();
        }
        unregisterVivoBlurRender();
        clearBackgroundBlurParams();
        if (this.mViewRootImpl != null) {
            LoadWareManager.getInstance().onDetachedFromWindow(this.mViewRootImpl.hashCode());
        }
    }

    public void updateFrameRateLineInfo(FrameInfo frameInfo) {
        this.mFrameRequestManager.updateFrameRateLineInfo(frameInfo);
    }

    public boolean isVisible() {
        return this.mViewRootImpl.mAttachInfo.mWindowVisibility == 0;
    }

    public boolean isFocus() {
        return this.mFocus;
    }

    public ViewRootImpl getViewRootImpl() {
        return this.mViewRootImpl;
    }

    public Rect getWinFrame() {
        return this.mViewRootImpl.mWinFrame;
    }

    public void invalidate() {
        this.mViewRootImpl.invalidate();
    }

    public boolean isAttached(View view) {
        return view.mAttachInfo == this.mViewRootImpl.mAttachInfo;
    }

    public CharSequence getTitle() {
        return this.mViewRootImpl.getTitle();
    }

    public void onDisplayStateChanged(int displayState) {
        this.mFrameRequestManager.onDisplayStateChanged(displayState);
    }

    public boolean adjustRawEventForFreeform(Context context, View mView, MotionEvent motionEvent) {
        try {
            WindowConfiguration windowConfiguration = context.getResources().getConfiguration().windowConfiguration;
            if (windowConfiguration.inVivoFreeformWindowingMode()) {
                String activityName = "";
                if (mView instanceof DecorView) {
                    activityName = ((DecorView) mView).getPhoneWindow().getActivityName();
                }
                if (this.needAdjustActivities.contains(activityName)) {
                    Rect bounds = windowConfiguration.getBounds();
                    float[] point = {motionEvent.getRawX(), motionEvent.getRawY()};
                    MotionEvent obtain = motionEvent.obtainForFreeform(bounds.left, bounds.top);
                    obtain.offsetLocation(-bounds.left, -bounds.top);
                    obtain.setOriginRawPointerForFreeform(point, true);
                    boolean handled = mView.dispatchPointerEvent(obtain);
                    VLog.d(TAG, "adjustRawEventForFreeform for :  " + activityName + "   " + handled + " motionEvent = " + motionEvent + ", obtain = " + obtain);
                    obtain.recycle();
                    return handled;
                }
                if (motionEvent != null && motionEvent.isFreeformChangeEvent()) {
                    motionEvent.setOriginRawPointerForFreeform(new float[2], false);
                }
            } else if (motionEvent != null && motionEvent.isFreeformChangeEvent()) {
                motionEvent.setOriginRawPointerForFreeform(new float[2], false);
            }
        } catch (Exception e) {
            VLog.e(TAG, "adjustRawEventForFreeform " + e);
        }
        return false;
    }

    public boolean adjustWhatsappRawEventForFreeform(Context context, View mView, MotionEvent motionEvent) {
        WindowConfiguration windowConfiguration;
        try {
            windowConfiguration = context.getResources().getConfiguration().windowConfiguration;
        } catch (Exception e) {
            VLog.e(TAG, "adjustRawEventForFreeform " + e);
        }
        if (windowConfiguration.inVivoFreeformWindowingMode()) {
            int captionHeight = ((DecorView) mView).mVivoDecorView.getCaptionHeight();
            Rect bounds = windowConfiguration.getBounds();
            float[] point = {motionEvent.getRawX(), motionEvent.getRawY()};
            MotionEvent obtain = motionEvent.obtainForFreeform(bounds.left, bounds.top);
            obtain.offsetLocation(-bounds.left, (-bounds.top) + captionHeight);
            obtain.setOriginRawPointerForFreeform(point, true);
            boolean handled = mView.dispatchPointerEvent(obtain);
            obtain.recycle();
            return handled;
        }
        if (motionEvent != null && motionEvent.isFreeformChangeEvent()) {
            motionEvent.setOriginRawPointerForFreeform(new float[2], false);
        }
        return false;
    }

    public boolean shouldForceLayoutForVivoFreeform(View host, Configuration configuration) {
        if (!(host instanceof DecorView)) {
            return false;
        }
        DecorView decorView = (DecorView) host;
        return configuration != null && configuration.windowConfiguration.inVivoFreeformWindowingMode() && decorView.mVivoDecorView.shouldForceLayoutForVivoFreeform();
    }

    public void processInputEventForMagicMiddle(Configuration merged, InputEvent event) {
        if (!IS_PAD_DEVICE || !VivoMwUtils.ENABLED || !(event instanceof MotionEvent) || !merged.windowConfiguration.inVivoMagicWindowingMode()) {
            return;
        }
        Rect appBounds = merged.windowConfiguration.getBounds();
        MotionEvent motionEvent = (MotionEvent) event;
        float x = motionEvent.getX();
        int action = motionEvent.getAction();
        boolean inAppBounds = x >= 0.0f && x <= ((float) appBounds.width());
        boolean needMapping = this.mIsInEventMapping || !(this.mIsInEventMapping || inAppBounds || action != 0);
        if (!needMapping) {
            return;
        }
        if (VivoMwUtils.LOG_SWITCH) {
            VLog.d(TAG, "processInputEventForMagicMiddle: bounds = " + appBounds + ", curent event: action = " + action + ", X = " + x + ", Y = " + motionEvent.getY());
        }
        if (!this.mIsInEventMapping && action == 0) {
            this.mIsInEventMapping = true;
            this.mMappingDownInLeft = x < 0.0f;
            this.mLastMappingDownPoint.set(x, motionEvent.getY());
        } else if (this.mIsInEventMapping && (action == 3 || action == 1)) {
            this.mIsInEventMapping = false;
            this.mMappingDownInLeft = false;
            if (action == 1) {
                double distance = Math.sqrt(Math.pow(this.mLastMappingDownPoint.x - motionEvent.getX(), 2.0d) + Math.pow(this.mLastMappingDownPoint.y - motionEvent.getY(), 2.0d));
                VLog.d(TAG, "processInputEventForMagicMiddle: distance = " + distance);
                if (distance < 10.0d) {
                    motionEvent.setAction(3);
                }
            }
            this.mLastMappingDownPoint.set(0.0f, 0.0f);
        }
        float offset = this.mMappingDownInLeft ? appBounds.width() / 2 : -(appBounds.width() / 2);
        motionEvent.setLocation(x + offset, motionEvent.getY());
        motionEvent.setFlagMultilandsForMiddleOutsideDisableClcik();
    }

    public void onHoverModeStateChanged(String activity, boolean isActivityHover, boolean hovermode) {
        if (VivoMwUtils.HOVERMODE_FEATURE_ENABLED && VivoMwUtils.IS_FOLD_SCREEN_DEVICE) {
            VLog.d(TAG, "onHoverModeStateChanged,activity=" + activity + ",ActivityHover=" + isActivityHover + ",hovermode=" + hovermode);
            if (this.mViewRootImpl != null && this.mInHoverMode != hovermode) {
                this.mViewRootImpl.mHandler.post(new Runnable() { // from class: android.view.VivoViewRootImplImpl$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onHoverModeStateChanged$0();
                    }
                });
            }
            this.mInHoverMode = hovermode;
            if (VivoFrameworkFactory.getFrameworkFactoryImpl() != null && isActivityHover == hovermode) {
                VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoAppHoverModeManager().onHoverModeStateChanged(activity, hovermode);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onHoverModeStateChanged$0() {
        if (this.mViewRootImpl != null && this.mViewRootImpl.mView != null) {
            DecorView decorView = this.mViewRootImpl.mView instanceof DecorView ? (DecorView) this.mViewRootImpl.mView : null;
            if (decorView != null) {
                Configuration config = decorView.getResources().getConfiguration();
                config.windowConfiguration.setInSplitHoverMode(true);
                VLog.d(TAG, "updateDecorCaptionStatus for hover");
                decorView.mVivoDecorView.updateDecorCaptionStatus(config);
            }
        }
    }

    public boolean disableOnClickForHoverMode(View view, InputEvent event) {
        if (VivoMwUtils.HOVERMODE_FEATURE_ENABLED && this.mInHoverMode && view != null && (event instanceof MotionEvent)) {
            Log.d(TAG, "disableOnClickForHoverMode:" + event.isTainted() + "  " + view.getContext().getResources().getConfiguration().windowConfiguration);
            return event.isTainted();
        }
        return false;
    }

    public void loadInputLogStatus() {
        VivoInputEventReceiverImpl.loadInputLogStatus();
    }

    public void logDispatchFromIME(Object obj, View view) {
        String tag = "Dispatching key " + obj + " from IME to " + view;
        VLog.d(INPUT_LOG_TAG, tag);
    }

    public void logInputStateFinish(InputEvent inputEvent, int flag, boolean handled, String classInfo) {
        if (InputEventReceiver.DEBUG_VIVO_INPUT || isKeyEent(inputEvent)) {
            String info = "finish evFlags = " + flag + " ,handled = " + handled + " ,with " + classInfo;
            debugVivoInputEvent(info, inputEvent);
        }
    }

    public void logOnDeliverToNext(InputEvent inputEvent, String classInfo) {
        if (InputEventReceiver.DEBUG_VIVO_INPUT || isKeyEent(inputEvent)) {
            String info = "onDeliverToNext with " + classInfo;
            debugVivoInputEvent(info, inputEvent);
        }
    }

    public void logDropInputEvent(InputEvent inputEvent, String reason) {
        String info = "Dropping event reason: " + reason;
        debugVivoInputEvent(info, inputEvent);
    }

    public void logImeInputStageOnProcess(InputEvent inputEvent) {
        if (InputEventReceiver.DEBUG_VIVO_INPUT || isKeyEent(inputEvent)) {
            debugVivoInputEvent("Sending input event to IME", inputEvent);
        }
    }

    public void logViewPostImeprocessKeyEvent(InputEvent inputEvent, View view, boolean added) {
        String info = "processKeyEvent mView = " + view + ", mAdded = " + added;
        debugVivoInputEvent(info, inputEvent);
    }

    public void logDoProcessInputEvents(InputEvent inputEvent) {
        if (InputEventReceiver.DEBUG_VIVO_INPUT || isKeyEent(inputEvent)) {
            debugVivoInputEvent("doProcessInputEvents", inputEvent);
        }
    }

    public void logFinishInputEvent(InputEvent inputEvent, boolean handled) {
        String info = "finishInputEvent: handled = " + handled;
        debugVivoInputEvent(info, inputEvent);
    }

    private boolean isKeyEent(InputEvent event) {
        if (event instanceof KeyEvent) {
            return true;
        }
        return false;
    }

    private void debugVivoInputEvent(String tag, InputEvent event) {
        if (event == null) {
            return;
        }
        if (InputEventReceiver.DEBUG_VIVO_INPUT) {
            if ((event instanceof MotionEvent) && (event.getSource() & 2) != 0) {
                MotionEvent motionEvent = (MotionEvent) event;
                if (InputEventReceiver.DEBUG_VIVO_MOTION) {
                    VLog.d(INPUT_LOG_TAG, tag + " ,vLog[" + this + "] ,motion action=" + motionEvent.getAction() + " ,count=" + motionEvent.getPointerCount());
                    return;
                } else {
                    if (motionEvent.getAction() != 2 && motionEvent.getAction() != 7) {
                        VLog.d(INPUT_LOG_TAG, tag + " ,vLog[" + this + "] ,motion action=" + motionEvent.getAction() + " ,count=" + motionEvent.getPointerCount());
                        return;
                    }
                    return;
                }
            }
            if (event instanceof KeyEvent) {
                KeyEvent keyEvent = (KeyEvent) event;
                VLog.d(INPUT_LOG_TAG, tag + " ,vLog[" + this + "],keyCode=" + keyEvent.getKeyCode() + " ,action=" + keyEvent.getAction());
                return;
            }
            return;
        }
        if (event instanceof KeyEvent) {
            KeyEvent kevent = (KeyEvent) event;
            if (InputEventReceiver.DEBUG_VIVO_CTRL && kevent.getKeyCode() == 4) {
                VLog.d(INPUT_LOG_TAG, tag);
            }
        }
    }

    public void notifySurfaceViewChange(boolean visible) {
        try {
            if (!visible) {
                this.mSurfaceViewCount--;
                if (this.mSurfaceViewCount <= 0) {
                    this.mViewRootImpl.mWindowSession.updateHasSurfaceView(this.mViewRootImpl.mWindow, false);
                    return;
                }
                return;
            }
            if (this.mSurfaceViewCount <= 0) {
                this.mViewRootImpl.mWindowSession.updateHasSurfaceView(this.mViewRootImpl.mWindow, true);
            }
            this.mSurfaceViewCount++;
        } catch (RemoteException e) {
            VLog.w(TAG, "Unable to notify surfaceview count change.");
        }
    }

    public void dispatchOnWindowRemovedFromServer() {
        if (this.mWindowRemovedListener != null) {
            this.mWindowRemovedListener.onWindowRemoved();
        }
    }

    public void setWindowRemovedListener(IVivoWindowRemovedListener listener) {
        this.mWindowRemovedListener = listener;
    }

    public void setVivoScreenshotManagerToSession() {
        ActivityThread thread = ActivityThread.currentActivityThread();
        if (thread != null) {
            try {
                this.mViewRootImpl.mWindowSession.setVivoScreenshotManager(thread.getVivoScreenshotManager());
            } catch (RemoteException e) {
                Log.w(TAG, "setVivoScreenshotManager failed", e);
            }
        }
    }

    public void beginInputEvent(InputEvent inputEvent) {
        SlideBigData.getInstance().beginInputEvent(inputEvent);
        try {
            this.mFrameRequestManager.onInputEvent(inputEvent);
        } catch (Exception e) {
            VLog.e(TAG, "processInputEvent " + e);
        }
        try {
            m150getMotionTrackingManager().onInputEvent(inputEvent, getWinFrame());
        } catch (Exception e2) {
            VLog.e(TAG, "processInputEvent " + e2);
        }
        ANRMonitor monitor = ANRMonitor.getInstance();
        if (monitor != null) {
            monitor.beginInputEvent();
        }
        Jank.getInstance().beginInputEvent(inputEvent);
    }

    public void postInputEvent(InputEvent inputEvent) {
        ANRMonitor monitor = ANRMonitor.getInstance();
        if (monitor != null) {
            monitor.postInputEvent();
        }
        Jank.getInstance().postInputEvent(inputEvent);
    }

    public void updateBlastSurfaceIfNeeded(BLASTBufferQueue blastBufferQueue) {
        mPerf.setBLASTBufferQueue(blastBufferQueue);
    }

    public void doProcessInputEvents(BLASTBufferQueue blastBufferQueue, Surface surface) {
        mPerf.setBLASTBufferQueue(blastBufferQueue);
        mPerf.setSurface(surface);
    }

    public void computeFramesForMultiLandOrEmbedding(WindowManager.LayoutParams attrs, InsetsState state, Rect displayCutoutSafe, Rect windowBounds, int requestedWidth, int requestedHeight, int requestedVisibleTypes, ClientWindowFrames frames, WindowLayout mWindowLayout, WindowConfiguration winConfig) {
        ActivityThread thread = ActivityThread.currentActivityThread();
        if (thread != null && thread.getConfiguration() != null) {
            float mwScaleFactor = 1.0f;
            boolean isMwScaledFrame = thread.mMwScaleRatio < 1.0f;
            if (isMwScaledFrame) {
                mwScaleFactor = thread.mMwScaleRatio;
            }
            mWindowLayout.computeFrames(attrs, state, displayCutoutSafe, windowBounds, winConfig.getWindowingMode(), requestedWidth, requestedHeight, requestedVisibleTypes, 1.0f, frames, mwScaleFactor, true, 1.0f, false, false);
        }
    }

    public void onWindowAdded() {
        if (NavigationBarPolicy.hasNavigationBarWindow(null, this.mViewRootImpl.mWindowAttributes)) {
            this.mNavigationBarWindow = new NavigationBarWindow(this.mViewRootImpl.mView, this.mViewRootImpl.mWindow, this.mViewRootImpl);
        }
        this.mFrameRequestManager.onWindowAdded();
        registerVivoBlurRender();
        if (getVivoBlurRender() != null) {
            getVivoBlurRender().informAttachedToWindow();
            if (this.mGlobalLayerRecorderFrameRate != null) {
                getVivoBlurRender().setGlobalRecordingFrameRate(this.mGlobalLayerRecorderFrameRate.intValue());
            }
            if (this.mPreserveLayerRecorderTexture != null) {
                getVivoBlurRender().setPreserveTexture(this.mPreserveLayerRecorderTexture.booleanValue());
            }
            if (this.mLRTargetingSurfaceView != null) {
                getVivoBlurRender().setTargetingSurfaceView(this.mLRTargetingSurfaceView);
            }
            if (this.mForceStartLayerRecorder != null) {
                getVivoBlurRender().setForceRecording(this.mForceStartLayerRecorder.booleanValue());
            }
            if (this.mSuppressLayerRecorder != null) {
                getVivoBlurRender().setSuppressLayerRecorder(this.mSuppressLayerRecorder.booleanValue());
            }
            if (this.mIgnoreWallpaperType != null) {
                getVivoBlurRender().forceIgnoreWallpaperType(this.mIgnoreWallpaperType.booleanValue());
            }
        }
        this.mNavBlurBackground = new NavigationBarBlurBackground();
    }

    public void onPostDraw(Rect dirty, boolean fullRedrawNeeded) {
        this.mTempRect.set(dirty);
        this.mTempRect.offset(0, this.mViewRootImpl.mWinFrame.top);
        this.mViewRootImpl.mAttachInfo.mTreeObserver.dispatchOnPostDraw(this.mTempRect);
    }

    public void onConfigurationChanged() throws PackageManager.NameNotFoundException {
        if (this.mNavigationBarWindow != null) {
            this.mNavigationBarWindow.onConfigurationChanged();
        }
    }

    public void onAttributesChanged() throws PackageManager.NameNotFoundException {
        if (this.mNavigationBarWindow != null) {
            this.mNavigationBarWindow.updateAttributes(this.mViewRootImpl.mWindowAttributes);
        }
    }

    public void onSystemUiVisibilityChanged() throws PackageManager.NameNotFoundException {
        if (this.mNavigationBarWindow != null) {
            this.mNavigationBarWindow.onSystemUIVisibilityChanged(this.mViewRootImpl.mAttachInfo.mSystemUiVisibility);
        }
    }

    public void onWindowVisibilityChanged() throws PackageManager.NameNotFoundException {
        if (this.mNavigationBarWindow != null) {
            this.mNavigationBarWindow.onWindowVisibilityChanged(this.mViewRootImpl.mAttachInfo.mWindowVisibility == 0);
        }
        this.mFrameRequestManager.onWindowVisibilityChanged(this.mViewRootImpl.mAttachInfo.mWindowVisibility == 0);
        if (this.mColorWheelManager != null) {
            this.mColorWheelManager.onWindowVisibilityChanged(this.mViewRootImpl.mAttachInfo.mWindowVisibility == 0);
        }
    }

    /* renamed from: getNavigationBarWindow, reason: merged with bridge method [inline-methods] */
    public NavigationBarWindow m151getNavigationBarWindow() {
        return this.mNavigationBarWindow;
    }

    public int[] getSystemColorIntArray() {
        if (this.mColorWheelManager != null) {
            return this.mColorWheelManager.getSystemColorIntArray();
        }
        return null;
    }

    public boolean isWindowOpacityFullWhenTranslucent(boolean isChangeCanvasToTranslucent) {
        try {
            boolean needReport = traverseView(this.mViewRootImpl.mView, null, null, 0.0f, "", isChangeCanvasToTranslucent);
            VLog.d(TAG, "traverseView: needReport = " + needReport);
            return needReport;
        } catch (Exception e) {
            VLog.d(TAG, "isWindowOpacityFullWhenTranslucent Exception: " + e);
            return false;
        }
    }

    private boolean traverseView(View view, byte[][] bitmap, Point decorPoint, float scale, String prefix, boolean isChangeCanvasToTranslucent) {
        String prefix2;
        Rect tmpBounds = new Rect();
        if (!(view instanceof ViewGroup)) {
            return false;
        }
        if (!(view instanceof DecorView)) {
            ViewGroup vg = (ViewGroup) view;
            int i = 0;
            String prefix3 = prefix;
            while (i < vg.getChildCount()) {
                View child = vg.getChildAt(i);
                if (!(child instanceof ViewGroup) && !(child instanceof ViewStub) && child.getMeasuredWidth() != 0 && child.getMeasuredHeight() != 0) {
                    VLog.d(TAG, "traverseView:" + prefix3 + "child=" + child);
                    return true;
                }
                String prefix4 = prefix3 + " ";
                boolean result = traverseView(child, bitmap, decorPoint, scale, prefix4, isChangeCanvasToTranslucent);
                if (result) {
                    child.getBoundsOnScreen(tmpBounds);
                    tmpBounds.offset(-decorPoint.x, -decorPoint.y);
                    tmpBounds.scale(scale);
                    prefix2 = prefix4;
                    VLog.d(TAG, "traverseView:" + prefix2 + " group getBoundsOnScreen = " + tmpBounds + ", wh=" + child.getMeasuredWidth() + ", this=" + child);
                    fillAlphaToBinaryBitmap(bitmap, tmpBounds, (byte) 1);
                } else {
                    prefix2 = prefix4;
                }
                i++;
                prefix3 = prefix2;
            }
            return false;
        }
        DecorView decorView = (DecorView) view;
        PhoneWindow window = decorView.getPhoneWindow();
        if (window == null) {
            return false;
        }
        boolean isTranslucentWindow = window.isTranslucent();
        VLog.d(TAG, "traverseView  isTranslucentWindow " + isTranslucentWindow);
        if (!isTranslucentWindow && !isChangeCanvasToTranslucent) {
            return false;
        }
        long startTime = System.currentTimeMillis();
        Rect bounds = this.mViewRootImpl.getLastReportedMergedConfiguration().getOverrideConfiguration().windowConfiguration.getAppBounds();
        if (bounds == null) {
            return false;
        }
        view.getBoundsOnScreen(tmpBounds);
        Point point = new Point(tmpBounds.left, tmpBounds.top);
        VLog.d(TAG, "traverseView:, view w=" + tmpBounds.width() + ", view h=" + tmpBounds.height() + ", activity w=" + bounds.width() + " activity h=" + bounds.height() + ", offsetX=" + point.x + ",offsetY=" + point.y + ", this=" + view);
        if (tmpBounds.width() == bounds.width() && tmpBounds.height() >= bounds.height() * 0.9f) {
            float scaleValue = (bounds.width() >= 3000 || bounds.height() >= 3000) ? 0.125f : BITMAP_SCALE_VALUE;
            int bitmapH = (int) (tmpBounds.height() * scaleValue);
            int bitmapW = (int) (tmpBounds.width() * scaleValue);
            byte[][] rootBitmap = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, bitmapH, bitmapW);
            VLog.d(TAG, "traverseView: bytes create, w=" + bitmapW + ", h=" + bitmapH);
            fillAlphaToBinaryBitmap(rootBitmap, new Rect(0, 0, bitmapW, bitmapH), (byte) 0);
            VLog.d(TAG, "traverseView: bytes create1, w=" + bitmapW + ", h=" + bitmapH);
            View realContent = view.findViewById(R.id.content);
            if (realContent == null) {
                return false;
            }
            VLog.d(TAG, "traverseView: realContent=" + realContent);
            traverseView(realContent, rootBitmap, point, scaleValue, " ", isChangeCanvasToTranslucent);
            float percent = getOpacityRatioValue(rootBitmap);
            VLog.d(TAG, "traverseView: ============ end, percent=" + percent + " useTime " + (System.currentTimeMillis() - startTime));
            return percent >= 0.9f;
        }
        return false;
    }

    private static void fillAlphaToBinaryBitmap(byte[][] bitmap, Rect rect, byte opacity) {
        if (bitmap == null || rect == null || rect.isEmpty()) {
            return;
        }
        int h = bitmap.length;
        int w = bitmap[0].length;
        Rect result = new Rect(0, 0, w, h);
        if (!result.intersect(rect)) {
            return;
        }
        try {
            for (int i = result.height() - 1; i >= 0; i--) {
                Arrays.fill(bitmap[result.top + i], result.left, result.right, opacity);
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            VLog.d(TAG, "traverseView: setByteArrayValue boom!!!!!!!!!!!!!! ");
        } catch (Exception e2) {
            VLog.d(TAG, "traverseView: setByteArrayValue boom!!!!!!!!!!!!!! ");
        }
    }

    private static float getOpacityRatioValue(byte[][] bitmap) {
        float opacityCount = 0.0f;
        float notopacitycount = 0.0f;
        for (int i = bitmap.length - 1; i >= 0; i--) {
            for (int j = bitmap[0].length - 1; j >= 0; j--) {
                if (bitmap[i][j] == 1) {
                    opacityCount += 1.0f;
                } else {
                    notopacitycount += 1.0f;
                }
            }
        }
        if (opacityCount == 0.0f && notopacitycount == 0.0f) {
            return 0.0f;
        }
        return opacityCount / (opacityCount + notopacitycount);
    }

    public void onInputEvent(InputEvent event) {
        try {
            VivoDisplayFrozenChecker.ViewRootInfoLite viewRootInfoLite = new VivoDisplayFrozenChecker.ViewRootInfoLite();
            viewRootInfoLite.mWindow = this.mViewRootImpl.mWindow;
            viewRootInfoLite.mIsWindowOpaque = isWindowOpaque();
            viewRootInfoLite.mPackageName = this.mViewRootImpl.mBasePackageName;
            VivoDisplayFrozenChecker.getInstance().onInputEvent(event, viewRootInfoLite);
        } catch (Throwable e) {
            VLog.d(TAG, "VivoDisplayFrozenChecker exception occurred: " + e);
        }
        GameManager.getInstance().onInputEvent(event);
    }

    private boolean isWindowOpaque() {
        if (this.mViewRootImpl.mView == null || !(this.mViewRootImpl.mView instanceof DecorView)) {
            return false;
        }
        return !(this.mViewRootImpl.mView.isTranslucent() || this.mViewRootImpl.mView.isShowingWallpaper()) || this.mViewRootImpl.mWindowAttributes.format == -1;
    }

    public boolean dumpViewHierarchy(String command, ParcelFileDescriptor out) {
        if ("dump-view-hierarchy".equals(command)) {
            try {
                FastPrintWriter fastPrintWriter = new FastPrintWriter(new FileOutputStream(out.getFileDescriptor()));
                fastPrintWriter.println("View Hierarchy:");
                this.mViewRootImpl.dumpViewHierarchy("", fastPrintWriter, this.mViewRootImpl.mView);
                fastPrintWriter.flush();
                IoUtils.closeQuietly(out);
                return true;
            } catch (Throwable th) {
                IoUtils.closeQuietly(out);
                throw th;
            }
        }
        return false;
    }

    public void dump(String prefix, PrintWriter writer) {
        VivoDisplayFrozenChecker.getInstance().dump(prefix, writer);
        if (this.mVivoBlurRender != null) {
            this.mVivoBlurRender.dump(prefix, writer);
        }
    }

    public void dispatchTransparentWindowException(final Bundle bundle) {
        if (this.mViewRootImpl.mView != null) {
            this.mViewRootImpl.mHandler.post(new Runnable() { // from class: android.view.VivoViewRootImplImpl.2
                @Override // java.lang.Runnable
                public void run() {
                    if (VivoViewRootImplImpl.this.mViewRootImpl.mView != null) {
                        boolean exceptionHandled = VivoViewRootImplImpl.this.mViewRootImpl.mView.dispatchTransparentWindowException(bundle);
                        if (exceptionHandled && VivoFrameworkFactory.getFrameworkFactoryImpl() != null) {
                            int seq = bundle != null ? bundle.getInt("seq_num") : 0;
                            VivoFrameworkFactory.getFrameworkFactoryImpl().getSystemAutoRecoverManager().reportTransparentWindowExceptionHandled(VivoViewRootImplImpl.this.mViewRootImpl.mWindow, seq);
                        }
                    }
                }
            });
        }
    }

    public void onInputForFramePacing(InputEvent event, BLASTBufferQueue blastBufferQueue, int frameFlags) {
        if (blastBufferQueue != null && (frameFlags & 4096) != 0) {
            long currentTimeNanos = System.nanoTime();
            if (event instanceof MotionEvent) {
                switch (((MotionEvent) event).getAction()) {
                    case 0:
                        this.mLastMotionAction = 0;
                        blastBufferQueue.setMotionEventToFp(currentTimeNanos);
                        break;
                    case 1:
                        this.mLastMotionAction = 1;
                        break;
                    case 2:
                        if (this.mLastMotionAction != 2) {
                            this.mLastMotionAction = 2;
                            blastBufferQueue.setMotionEventToFp(currentTimeNanos);
                            break;
                        }
                        break;
                }
            }
        }
    }

    public void registerVivoBlurRender() {
        if (this.mViewRootImpl != null && this.mViewRootImpl.mView != null && this.mViewRootImpl.mView.mRenderNode != null) {
            if (this.mVivoBlurRender != null) {
                this.mVivoBlurRender.destroy();
            }
            this.mVivoBlurRender = new VivoBlurRender(this.mViewRootImpl.mView);
            if (IVivoBlurRender.sSpecificMaskSurfaceMap.containsKey(this.mViewRootImpl.getTitle().toString())) {
                try {
                    this.mViewRootImpl.mWindowSession.registerScreenRotationAnimListener(this.mViewRootImpl.mWindow);
                } catch (Exception e) {
                    VLog.e(TAG, "registerScreenRotationAnimListener error:" + e);
                }
            }
        }
    }

    public void unregisterVivoBlurRender() {
        if (this.mVivoBlurRender != null) {
            this.mVivoBlurRender.destroy();
            this.mVivoBlurRender = null;
        }
        if (this.mViewRootImpl != null && IVivoBlurRender.sSpecificMaskSurfaceMap.containsKey(this.mViewRootImpl.getTitle().toString())) {
            try {
                this.mViewRootImpl.mWindowSession.unregisterScreenRotationAnimListener(this.mViewRootImpl.mWindow);
            } catch (Exception e) {
                VLog.e(TAG, "unregisterScreenRotationAnimListener error:" + e);
            }
        }
    }

    public IVivoBlurRender getVivoBlurRender() {
        return this.mVivoBlurRender;
    }

    public void onLayoutViewRoot(int l, int t, int r, int b) {
        if (getVivoBlurRender() != null) {
            getVivoBlurRender().informLayoutRootView(l, t, r, b);
        }
    }

    public void setMaterialGlobalRecordingFrameRate(int frameRate) {
        if (this.mGlobalLayerRecorderFrameRate == null || this.mGlobalLayerRecorderFrameRate.intValue() != frameRate) {
            this.mGlobalLayerRecorderFrameRate = Integer.valueOf(frameRate);
            if (getVivoBlurRender() != null) {
                getVivoBlurRender().setGlobalRecordingFrameRate(this.mGlobalLayerRecorderFrameRate.intValue());
            }
        }
    }

    public void setTargetingSurfaceView(SurfaceView targetingSurfaceView) {
        if (this.mLRTargetingSurfaceView == null || this.mLRTargetingSurfaceView != targetingSurfaceView) {
            this.mLRTargetingSurfaceView = targetingSurfaceView;
            if (getVivoBlurRender() != null) {
                getVivoBlurRender().setTargetingSurfaceView(targetingSurfaceView);
            }
        }
    }

    public void setMaterialPreserveTexture(boolean preserveTexture) {
        this.mPreserveLayerRecorderTexture = Boolean.valueOf(preserveTexture);
        if (getVivoBlurRender() != null) {
            getVivoBlurRender().setPreserveTexture(this.mPreserveLayerRecorderTexture.booleanValue());
        }
    }

    public void forceIgnoreWallpaperType(boolean ignoreWallpaperType) {
        this.mIgnoreWallpaperType = Boolean.valueOf(ignoreWallpaperType);
        if (getVivoBlurRender() != null) {
            getVivoBlurRender().forceIgnoreWallpaperType(this.mIgnoreWallpaperType.booleanValue());
        }
    }

    public void setMaterialForceRecording(boolean forceRecording) {
        this.mForceStartLayerRecorder = Boolean.valueOf(forceRecording);
        if (getVivoBlurRender() != null) {
            getVivoBlurRender().setForceRecording(this.mForceStartLayerRecorder.booleanValue());
        }
    }

    public void setMaterialSuppressLayerRecorder(boolean suppress) {
        this.mSuppressLayerRecorder = Boolean.valueOf(suppress);
        if (getVivoBlurRender() != null) {
            getVivoBlurRender().setSuppressLayerRecorder(this.mSuppressLayerRecorder.booleanValue());
        }
    }

    public boolean requestRecordNewFrame() {
        if (getVivoBlurRender() != null) {
            return getVivoBlurRender().requestRecordNewFrame();
        }
        return false;
    }

    public void onSurfaceViewSurfaceControlChange(SurfaceView surfaceView, SurfaceControl surfaceControl) {
        if (getVivoBlurRender() != null) {
            getVivoBlurRender().onSurfaceViewSurfaceControlChange(surfaceView, surfaceControl);
        }
    }

    public void notifyScreenRotationAnimState(int state) {
        if (getVivoBlurRender() != null && this.mViewRootImpl != null && IVivoBlurRender.sSpecificMaskSurfaceMap.containsKey(this.mViewRootImpl.getTitle().toString())) {
            getVivoBlurRender().notifyScreenRotationAnimState(state);
        }
    }

    public void notifyIMELayeringTargetChanged(SurfaceControl imeLayerTarget, boolean toHome) {
        String vriName;
        if (getVivoBlurRender() != null && this.mViewRootImpl != null && (vriName = (String) IVivoBlurRender.sIMEWindowsMap.get(this.mViewRootImpl.mBasePackageName)) != null && vriName.equals(this.mViewRootImpl.getTitle().toString())) {
            getVivoBlurRender().notifyIMELayeringTargetChanged(imeLayerTarget, toHome);
        }
    }

    private void initSFBgBlurGeometryCache() {
        if (this.mSFBgBlurGeometryCache == null) {
            this.mSFBgBlurGeometryCache = new IVivoBlurRender.BlurGeometry();
        }
    }

    public void setBlurStyle(int style) {
        if (style != -1) {
            VLog.e(TAG, "set sf background blur error, style must be -1");
        } else {
            initSFBgBlurGeometryCache();
            this.mSFBgBlurGeometryCache.mStyle = style;
        }
    }

    public void setNoDelayBlur(boolean noDelay) {
        if (this.mSFBgBlurGeometryCache != null) {
            this.mSFBgBlurGeometryCache.mNeedNoDelayBlur = noDelay;
        }
    }

    public void setBackgroundBlurRadius(int radius) {
        initSFBgBlurGeometryCache();
        if (radius != this.mSFBgBlurGeometryCache.mBlurRadius) {
            this.mSFBgBlurGeometryCache.mBlurRadius = radius;
            updateBackgroundBlurParams();
        }
    }

    public void setBlurWindowScale(float windowScale) {
        initSFBgBlurGeometryCache();
        if (windowScale != this.mSFBgBlurGeometryCache.mScale) {
            this.mSFBgBlurGeometryCache.mScale = windowScale;
            updateBackgroundBlurParams();
        }
    }

    public void setWindowBlurMaskColor(int thresholdOfGray, int thresholdOfAreaGray, float thresholdOfMax, int lightMask, int darkMask) {
        initSFBgBlurGeometryCache();
        if (thresholdOfGray != this.mSFBgBlurGeometryCache.mThresholdOfGray || thresholdOfAreaGray != this.mSFBgBlurGeometryCache.mThresholdOfAreaGray || thresholdOfMax != this.mSFBgBlurGeometryCache.mThresholdOfMax || lightMask != this.mSFBgBlurGeometryCache.mLightMask || darkMask != this.mSFBgBlurGeometryCache.mDarkMask) {
            this.mSFBgBlurGeometryCache.mThresholdOfGray = thresholdOfGray;
            this.mSFBgBlurGeometryCache.mThresholdOfAreaGray = thresholdOfAreaGray;
            this.mSFBgBlurGeometryCache.mThresholdOfMax = thresholdOfMax;
            this.mSFBgBlurGeometryCache.mLightMask = lightMask;
            this.mSFBgBlurGeometryCache.mDarkMask = darkMask;
            updateBackgroundBlurParams();
        }
    }

    public void setWindowBlurDarkPercent(float percent) {
        initSFBgBlurGeometryCache();
        if (percent != this.mSFBgBlurGeometryCache.mDarkenPercent) {
            this.mSFBgBlurGeometryCache.mDarkenPercent = percent;
            updateBackgroundBlurParams();
        }
    }

    public void setWindowBlurMaskFusion(float saturation, int maskColor1, float maskOpacity1, int maskFusion1, int maskColor2, float maskOpacity2, int maskFusion2, float finalOpacity, int finalFusion) {
        initSFBgBlurGeometryCache();
        if (saturation != this.mSFBgBlurGeometryCache.mSaturation || maskColor1 != this.mSFBgBlurGeometryCache.mMaskColor_1 || maskOpacity1 != this.mSFBgBlurGeometryCache.mMaskOpacity_1 || maskFusion1 != this.mSFBgBlurGeometryCache.mMaskFusion_1 || maskColor2 != this.mSFBgBlurGeometryCache.mMaskColor_2 || maskOpacity2 != this.mSFBgBlurGeometryCache.mMaskOpacity_2 || maskFusion2 != this.mSFBgBlurGeometryCache.mMaskFusion_2 || finalOpacity != this.mSFBgBlurGeometryCache.mFinalOpacity || finalFusion != this.mSFBgBlurGeometryCache.mFinalFusion) {
            this.mSFBgBlurGeometryCache.mSaturation = saturation;
            this.mSFBgBlurGeometryCache.mMaskColor_1 = maskColor1;
            this.mSFBgBlurGeometryCache.mMaskOpacity_1 = maskOpacity1;
            this.mSFBgBlurGeometryCache.mMaskFusion_1 = maskFusion1;
            this.mSFBgBlurGeometryCache.mMaskColor_2 = maskColor2;
            this.mSFBgBlurGeometryCache.mMaskOpacity_2 = maskOpacity2;
            this.mSFBgBlurGeometryCache.mMaskFusion_2 = maskFusion2;
            this.mSFBgBlurGeometryCache.mFinalOpacity = finalOpacity;
            this.mSFBgBlurGeometryCache.mFinalFusion = finalFusion;
            updateBackgroundBlurParams();
        }
    }

    public void clearBackgroundBlurParams() {
        if (this.mSFBgBlurGeometryCache == null || this.mSFBgBlurGeometryCache.mStyle != -1) {
            return;
        }
        this.mSFBgBlurGeometryCache.mStyle = -2;
        this.mSFBgBlurGeometryCache.mBlurRadius = 0.0f;
        this.mSFBgBlurGeometryCache.mScale = 1.0f;
        this.mSFBgBlurGeometryCache.mThresholdOfGray = 0;
        this.mSFBgBlurGeometryCache.mThresholdOfAreaGray = 0;
        this.mSFBgBlurGeometryCache.mThresholdOfMax = 0.0f;
        this.mSFBgBlurGeometryCache.mLightMask = 0;
        this.mSFBgBlurGeometryCache.mDarkMask = 0;
        this.mSFBgBlurGeometryCache.mDarkenPercent = 0.0f;
        this.mSFBgBlurGeometryCache.mSaturation = 0.0f;
        this.mSFBgBlurGeometryCache.mMaskColor_1 = 0;
        this.mSFBgBlurGeometryCache.mMaskOpacity_1 = 0.0f;
        this.mSFBgBlurGeometryCache.mMaskFusion_1 = 0;
        this.mSFBgBlurGeometryCache.mMaskColor_2 = 0;
        this.mSFBgBlurGeometryCache.mMaskOpacity_2 = 0.0f;
        this.mSFBgBlurGeometryCache.mMaskFusion_2 = 0;
        this.mSFBgBlurGeometryCache.mFinalOpacity = 1.0f;
        this.mSFBgBlurGeometryCache.mFinalFusion = 0;
        dispatchBackgroundBlurParams();
        this.mSFBgBlurGeometryCache = null;
    }

    public void clearBackgroundBlurParamsNoDelay() {
        if (this.mSFBgBlurGeometryCache != null && this.mSFBgBlurGeometryCache.mNeedNoDelayBlur) {
            this.mSFBgBlurGeometryCache.mNeedNoDelayBlur = false;
            clearBackgroundBlurParams();
        }
    }

    public void updateBackgroundBlurParams() {
        if (this.mSFBgBlurGeometryCache == null || this.mSFBgBlurGeometryCache.mStyle != -1 || this.mSFBgBlurGeometryCache.mBlurRadius < 0.0f) {
            return;
        }
        dispatchBackgroundBlurParams();
    }

    private void dispatchBackgroundBlurParams() {
        SurfaceControl surfaceControl = this.mViewRootImpl.getSurfaceControl();
        if (!surfaceControl.isValid()) {
            return;
        }
        float[] params = {this.mSFBgBlurGeometryCache.mStyle, this.mSFBgBlurGeometryCache.mScale, this.mSFBgBlurGeometryCache.mThresholdOfGray, this.mSFBgBlurGeometryCache.mThresholdOfAreaGray, this.mSFBgBlurGeometryCache.mThresholdOfMax, this.mSFBgBlurGeometryCache.mLightMask, this.mSFBgBlurGeometryCache.mDarkMask, this.mSFBgBlurGeometryCache.mDarkenPercent, this.mSFBgBlurGeometryCache.mSaturation, this.mSFBgBlurGeometryCache.mMaskColor_1, this.mSFBgBlurGeometryCache.mMaskOpacity_1, this.mSFBgBlurGeometryCache.mMaskFusion_1, this.mSFBgBlurGeometryCache.mMaskColor_2, this.mSFBgBlurGeometryCache.mMaskOpacity_2, this.mSFBgBlurGeometryCache.mMaskFusion_2, this.mSFBgBlurGeometryCache.mFinalOpacity, this.mSFBgBlurGeometryCache.mFinalFusion, getPerfLevel()};
        SurfaceControl.Transaction transaction = new SurfaceControl.Transaction();
        transaction.setBackgroundBlurRadius(surfaceControl, (int) this.mSFBgBlurGeometryCache.mBlurRadius).setLayerBlurParams(surfaceControl, params);
        BLASTBufferQueue blastBufferQueue = this.mViewRootImpl.getBlastBufferQueue();
        if (blastBufferQueue != null) {
            long frameNumber = blastBufferQueue.getLastAcquiredFrameNum() + 1;
            blastBufferQueue.mergeWithNextTransaction(transaction, frameNumber);
        } else {
            transaction.apply();
        }
        this.mHasBackgroundBlur = this.mSFBgBlurGeometryCache.mBlurRadius > 0.0f;
    }

    private int getPerfLevel() {
        if (this.mSFBgBlurGeometryCache != null && this.mSFBgBlurGeometryCache.mWindowBlurPerfLevel != -1) {
            return this.mSFBgBlurGeometryCache.mWindowBlurPerfLevel;
        }
        return 2;
    }

    public void setWindowBlurPerfLevel(int perLevel) {
        initSFBgBlurGeometryCache();
        if (perLevel != this.mSFBgBlurGeometryCache.mWindowBlurPerfLevel) {
            this.mSFBgBlurGeometryCache.mWindowBlurPerfLevel = perLevel;
            updateBackgroundBlurParams();
        }
    }

    public void setHasWindowBlurViews(boolean hasWindowBlurViews) {
        this.mHasWindowBlurViews = hasWindowBlurViews;
    }

    public boolean hasVivoWindowBlur() {
        return this.mHasBackgroundBlur || this.mHasWindowBlurViews;
    }

    public void markTraceBegin(String msg) {
        if (VivoBlur.ENABLE_LOG_ALL) {
            Trace.traceBegin(8L, msg);
        }
    }

    public void markTraceEnd() {
        if (VivoBlur.ENABLE_LOG_ALL) {
            Trace.traceEnd(8L);
        }
    }

    public void setWindowBlurMarkerColor(int markerColor) {
        this.mWindowBlurMarkerColor = markerColor;
    }

    public int getWindowBlurMarkerColor() {
        return this.mWindowBlurMarkerColor;
    }

    private boolean supportFullAod() {
        if (this.mIsSupportFullAod != -1) {
            return this.mIsSupportFullAod == 1;
        }
        boolean zEquals = "1".equals(SystemProperties.get("ro.vivo.keyguard_full_aod.enable", "0"));
        this.mIsSupportFullAod = zEquals ? 1 : 0;
        return zEquals;
    }

    public boolean isCopyBlurRegionWhenRtFrameCallback() {
        if (this.mViewRootImpl != null) {
            String packageName = this.mViewRootImpl.mBasePackageName;
            if ("com.android.systemui".equals(packageName) && supportFullAod()) {
                return true;
            }
            return false;
        }
        return false;
    }

    public void handleInputForFoldRatio(Configuration merged, InputEvent event) {
        if (!(event instanceof MotionEvent) || !merged.windowConfiguration.inFoldRatioWindowingMode()) {
            return;
        }
        int orien = merged.orientation;
        if (orien != 1) {
            return;
        }
        Rect appBounds = merged.windowConfiguration.getBounds();
        MotionEvent motionEvent = (MotionEvent) event;
        float x = motionEvent.getX();
        int action = motionEvent.getAction();
        boolean inAppBounds = x >= 0.0f && x <= ((float) appBounds.width());
        boolean needMapping = this.mIsInFoldMapping || !(this.mIsInFoldMapping || inAppBounds || action != 0);
        if (!needMapping) {
            return;
        }
        if (!this.mIsInFoldMapping && action == 0) {
            this.mIsInFoldMapping = true;
            this.mMappingLeft = x < 0.0f;
            this.mLastMappingPoint.set(x, motionEvent.getY());
        } else if (this.mIsInFoldMapping && (action == 3 || action == 1)) {
            this.mIsInFoldMapping = false;
            this.mMappingLeft = false;
            if (action == 1) {
                double distance = Math.sqrt(Math.pow(this.mLastMappingPoint.x - motionEvent.getX(), 2.0d) + Math.pow(this.mLastMappingPoint.y - motionEvent.getY(), 2.0d));
                VLog.d(TAG, "handleInputForFoldRatio: distance = " + distance + " x=" + x);
                if (distance < 10.0d) {
                    motionEvent.setAction(3);
                }
            }
            this.mLastMappingPoint.set(0.0f, 0.0f);
        }
        float offset = this.mMappingLeft ? appBounds.width() / 2 : -(appBounds.width() / 2);
        motionEvent.setLocation(x + offset, motionEvent.getY());
        motionEvent.setFlagForFoldRatioDisableClcik();
    }

    public void initThreadedRenderer(String title) {
        VspaManager.getInstance().initThreadedRenderer(title);
    }

    public void triggerPointerEvent(MotionEvent event) {
        if (this.mVivoDragManager != null) {
            this.mVivoDragManager.triggerPointerEvent(event);
        }
    }

    public void addAttachingSurfaceView(SurfaceView sv) {
        this.mNavBlurBackground.addAttachingSurfaceView(sv);
    }

    public void removeAttachingSurfaceView(SurfaceView sv) {
        this.mNavBlurBackground.removeAttachingSurfaceView(sv);
    }

    public void showSurfaceViewNavBlurBackground(SurfaceView sv) {
        this.mNavBlurBackground.showSurfaceViewNavBlurBackground(sv);
    }

    public void setTag(String tag) {
        this.mTag = tag + "-" + this.mViewRootImpl.mWindowAttributes.type;
    }

    public boolean needTranslucentToTransparent() {
        if (this.mNavigationBarWindow != null && this.mNavigationBarWindow.isImmersiveV2Support()) {
            return true;
        }
        return false;
    }

    public boolean updateShowChinBar() {
        PhoneWindow window = null;
        if (this.mViewRootImpl.mView != null && (this.mViewRootImpl.mView instanceof DecorView)) {
            window = this.mViewRootImpl.mView.getPhoneWindow();
        }
        boolean show = false;
        int flags = 0;
        boolean ignoreAdapted = false;
        int type = this.mViewRootImpl.mWindowAttributes.type;
        if (this.mNavigationBarWindow != null && this.mNavigationBarWindow.isImmersiveV2Support() && this.mNavigationBarWindow.isInImmersiveV2StyleV2()) {
            boolean z = true;
            if (type == 1 || type == 2 || type == 1000 || (type == 2011 && !this.mViewRootImpl.mNotShowChinBarForIme)) {
                flags = this.mNavigationBarWindow.getImmersiveV2Flags();
                ignoreAdapted = this.mNavigationBarWindow.isForceImmersiveV2();
                if (!ignoreAdapted && isAdapted()) {
                    z = false;
                }
                show = z;
            }
        }
        boolean changed = false;
        if (window != null) {
            window.getAttributes().showChinBar = show;
        }
        if (this.mViewRootImpl.mWindowAttributes.showChinBar != show) {
            this.mViewRootImpl.mWindowAttributes.showChinBar = show;
            changed = true;
        }
        if (show) {
            if (window != null) {
                window.getAttributes().vivoFLags |= flags;
            }
            this.mViewRootImpl.mWindowAttributes.vivoFLags |= flags;
        } else {
            unregisterChinbarListener();
        }
        VLog.i(this.mTag, "updateShowChinBar show=" + show + " flags=" + flags + " changed=" + changed + " ignoreAdapted=" + ignoreAdapted);
        return changed;
    }

    private boolean isSystemApp() throws PackageManager.NameNotFoundException {
        if (this.mHasJudgeSystemApp) {
            return this.mIsSystemApp;
        }
        boolean systemApp = false;
        try {
            ApplicationInfo appInfo = this.mViewRootImpl.mView.getContext().getPackageManager().getApplicationInfo(this.mViewRootImpl.mView.getContext().getPackageName(), 128);
            if (appInfo != null) {
                systemApp = (appInfo.flags & 1) != 0;
            }
        } catch (Exception e) {
        }
        this.mHasJudgeSystemApp = true;
        this.mIsSystemApp = systemApp;
        VLog.i(this.mTag, "check isSystemApp=" + systemApp);
        return this.mIsSystemApp;
    }

    private boolean isAdapted() {
        WindowManager.LayoutParams attrs = this.mViewRootImpl.mWindowAttributes;
        int i = attrs.type;
        int sysUiVisibility = attrs.systemUiVisibility | attrs.subtreeSystemUiVisibility;
        int flags = attrs.flags;
        boolean layoutToBottom = !((sysUiVisibility & 512) == 0 && attrs.decorFitsSystemWindows) && (attrs.getFitInsetsTypes() & WindowInsets.Type.navigationBars()) == 0;
        boolean actualTraslucent = (134217728 & flags) != 0 || (attrs.forcedNavigationBarColor && Color.alpha(attrs.navigationBarColor) == 0);
        boolean layoutNolimit = (flags & 512) != 0 && (attrs.getFitInsetsTypes() & WindowInsets.Type.navigationBars()) == 0;
        boolean hideNavigation = (sysUiVisibility & 2) != 0 || (this.mViewRootImpl.getInsetsController().getRequestedVisibleTypes() & WindowInsets.Type.navigationBars()) == 0;
        boolean forceConsuming = false;
        InsetsSource navSource = this.mViewRootImpl.getInsetsController().getState().getSource(WindowInsets.Type.navigationBars());
        if (navSource != null && (navSource.getFlags() & 4) != 0) {
            forceConsuming = true;
        }
        int activityType = 1;
        if (this.mViewRootImpl.mView != null && this.mViewRootImpl.mView.getContext() != null) {
            activityType = this.mViewRootImpl.mView.getContext().getResources().getConfiguration().windowConfiguration.getActivityType();
        }
        boolean systemApp = isSystemApp() || "com.kaixinkan.ugc.video".equals(attrs.packageName);
        if (systemApp || (attrs.privateFlags & 2048) != 0 || ((layoutToBottom && actualTraslucent) || ((layoutNolimit && (!forceConsuming || activityType != 1)) || (hideNavigation && !forceConsuming)))) {
            VLog.i(this.mTag, "check isAdapted=true, systemApp=" + systemApp + ", edge-to-edge=" + (attrs.privateFlags & 2048) + ", layoutToBottom=" + layoutToBottom + ", actualTraslucent=" + actualTraslucent + ", layoutNolimit=" + layoutNolimit + ", hideNavigation=" + hideNavigation + ", forceConsuming=" + forceConsuming + ", activityType=" + activityType);
            return true;
        }
        VLog.i(this.mTag, "check isAdapted=false");
        return false;
    }

    public void registerChinbarListener() {
        if ((this.mChinRegionSamplingListener != null && this.mRegistered) || this.mViewRootImpl.getSurfaceControl() == null || !this.mViewRootImpl.getSurfaceControl().isValid()) {
            return;
        }
        if (this.mChinRegionSamplingListener == null) {
            this.mChinRegionSamplingListener = new ChinRegionSamplingListener(new HandlerExecutor(this.mViewRootImpl.mHandler)) { // from class: android.view.VivoViewRootImplImpl.3
                public void onSampleCollected(int type, int color) {
                    Trace.traceBegin(8L, "onSampleCollected type=" + type + " color=" + color);
                    VLog.d(VivoViewRootImplImpl.this.mTag, "onSampleCollected type: " + type + ", color: " + color);
                    if (VivoViewRootImplImpl.this.mChinbarType != type || VivoViewRootImplImpl.this.mChinbarColor != color) {
                        VivoViewRootImplImpl.this.mChinbarType = type;
                        VivoViewRootImplImpl.this.mChinbarColor = color;
                        if (VivoViewRootImplImpl.this.mNavigationBarWindow != null) {
                            VivoViewRootImplImpl.this.mNavigationBarWindow.updateChinBarColor(color, type);
                        }
                    }
                    Trace.traceEnd(8L);
                }
            };
        }
        Trace.traceBegin(8L, "registerChinbarListener");
        VLog.d(this.mTag, "registerChinbarListener");
        this.mTransaction.setChinSamplingListener(this.mViewRootImpl.getSurfaceControl(), this.mChinRegionSamplingListener).apply();
        this.mRegistered = true;
        Trace.traceEnd(8L);
    }

    public void unregisterChinbarListener() {
        if (this.mChinRegionSamplingListener != null && this.mRegistered) {
            VLog.d(this.mTag, "unregisterChinbarListener");
            this.mRegistered = false;
            if (this.mViewRootImpl.getSurfaceControl() == null || !this.mViewRootImpl.getSurfaceControl().isValid()) {
                VLog.w(this.mTag, "unregisterChinbarListener while surfacecontrol is null or released " + this.mViewRootImpl.getSurfaceControl());
                return;
            }
            Trace.traceBegin(8L, "unregisterChinbarListener");
            this.mTransaction.setChinSamplingListener(this.mViewRootImpl.getSurfaceControl(), null).apply();
            Trace.traceEnd(8L);
        }
    }

    public void recordInputEventForChinEffect(MotionEvent e) {
        if (!this.mViewRootImpl.mWindowAttributes.showChinBar) {
        }
        if (this.mNavigationBarWindow != null) {
            this.mMoveDelayTime = this.mNavigationBarWindow.getUpdateTime();
        }
        switch (e.getActionMasked()) {
            case 0:
                this.mEventDownX = e.getX();
                this.mEventDownY = e.getY();
                VLog.i(this.mTag, "ChinEffect: EVENT_DOWN, x: " + this.mEventDownX + ", y : " + this.mEventDownY);
                setChinEffectRefreshOn();
                scheduleChinEffectRefreshOff(this.mMoveDelayTime);
                break;
            case 1:
            case 3:
                VLog.i(this.mTag, "ChinEffect: EVENT_UP or CANCEL, x: " + e.getX() + ", y : " + e.getY());
                if (Math.abs(e.getX() - this.mEventDownX) <= Math.abs(e.getY() - this.mEventDownY)) {
                    if (Math.abs(e.getX() - this.mEventDownX) < 32.0f && Math.abs(e.getY() - this.mEventDownY) < 32.0f) {
                        setChinEffectRefreshOn();
                        scheduleChinEffectRefreshOff(1500L);
                        break;
                    }
                } else {
                    setChinEffectRefreshOn();
                    scheduleChinEffectRefreshOff(1500L);
                    break;
                }
                break;
            case 2:
                if (Math.abs(e.getY() - this.mEventDownY) < 32.0f || Math.abs(e.getX() - this.mEventDownX) > Math.abs(e.getY() - this.mEventDownY)) {
                    setChinEffectRefreshOn();
                    scheduleChinEffectRefreshOff(this.mMoveDelayTime);
                    break;
                }
                break;
        }
    }

    public void recordKeyBackForChinEffect() {
        if (this.mViewRootImpl.mWindowAttributes.showChinBar) {
            setChinEffectRefreshOn();
            scheduleChinEffectRefreshOff(1500L);
        }
    }

    private void setChinEffectRefreshOn() {
        if (!this.mChinEffectRefeshOn && this.mViewRootImpl.mWindowAttributes.showChinBar) {
            this.mChinEffectRefreshHandler.removeMessages(2);
            if (this.mViewRootImpl.getSurfaceControl() != null && this.mViewRootImpl.getSurfaceControl().isValid()) {
                VLog.w(this.mTag, "chineffect on. win: " + (this.mViewRootImpl.getTitle() != null ? this.mViewRootImpl.getTitle().toString() : "") + ", type: " + this.mViewRootImpl.mWindowAttributes.type);
                Trace.traceBegin(8L, "CHINEFFECT_REFRESH_ON");
                this.mChinEffectRefeshOn = true;
                this.mChinEffectRefreshTransaction.setChinFrameRate(this.mViewRootImpl.getSurfaceControl(), 70);
                this.mChinEffectRefreshTransaction.apply();
                Trace.traceEnd(8L);
                return;
            }
            VLog.w(this.mTag, "chineffect on, sc is null or invalid. win: " + (this.mViewRootImpl.getTitle() != null ? this.mViewRootImpl.getTitle().toString() : "") + ", type: " + this.mViewRootImpl.mWindowAttributes.type);
        }
    }

    private void scheduleChinEffectRefreshOff(long timeMs) {
        if (this.mChinEffectRefeshOn) {
            this.mChinEffectRefreshHandler.removeMessages(1);
            Message msg = this.mChinEffectRefreshHandler.obtainMessage(1);
            msg.setAsynchronous(true);
            this.mChinEffectRefreshHandler.sendMessageDelayed(msg, timeMs);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void schedulaChinEffectRefreshOffLowestRate(long timeMs) {
        this.mChinEffectRefreshHandler.removeMessages(2);
        Message msg = this.mChinEffectRefreshHandler.obtainMessage(2);
        this.mChinEffectRefreshHandler.sendMessageDelayed(msg, timeMs);
    }

    final class ChinEffectRefreshHandler extends Handler {
        ChinEffectRefreshHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    Trace.traceBegin(8L, "CHINEFFECT_REFRESH_OFF");
                    if (VivoViewRootImplImpl.this.mViewRootImpl.getSurfaceControl() != null && VivoViewRootImplImpl.this.mViewRootImpl.getSurfaceControl().isValid()) {
                        VLog.w(VivoViewRootImplImpl.this.mTag, "chineffect off. win: " + (VivoViewRootImplImpl.this.mViewRootImpl.getTitle() != null ? VivoViewRootImplImpl.this.mViewRootImpl.getTitle().toString() : "") + ", type: " + VivoViewRootImplImpl.this.mViewRootImpl.mWindowAttributes.type);
                        VivoViewRootImplImpl.this.mChinEffectRefreshTransaction.setChinFrameRate(VivoViewRootImplImpl.this.mViewRootImpl.getSurfaceControl(), 5);
                        VivoViewRootImplImpl.this.mChinEffectRefreshTransaction.apply();
                        VivoViewRootImplImpl.this.schedulaChinEffectRefreshOffLowestRate(10000L);
                    } else {
                        VLog.w(VivoViewRootImplImpl.this.mTag, "chineffect off, sc is null or invalid. win: " + (VivoViewRootImplImpl.this.mViewRootImpl.getTitle() != null ? VivoViewRootImplImpl.this.mViewRootImpl.getTitle().toString() : "") + ", type: " + VivoViewRootImplImpl.this.mViewRootImpl.mWindowAttributes.type);
                    }
                    VivoViewRootImplImpl.this.mChinEffectRefeshOn = false;
                    Trace.traceEnd(8L);
                    break;
                case 2:
                    Trace.traceBegin(8L, "CHINEFFECT_REFRESH_OFF_LOWEST_RATE");
                    if (VivoViewRootImplImpl.this.mViewRootImpl.getSurfaceControl() != null && VivoViewRootImplImpl.this.mViewRootImpl.getSurfaceControl().isValid()) {
                        VLog.w(VivoViewRootImplImpl.this.mTag, "chineffect off lowest rate. win: " + (VivoViewRootImplImpl.this.mViewRootImpl.getTitle() != null ? VivoViewRootImplImpl.this.mViewRootImpl.getTitle().toString() : "") + ", type: " + VivoViewRootImplImpl.this.mViewRootImpl.mWindowAttributes.type);
                        VivoViewRootImplImpl.this.mChinEffectRefreshTransaction.setChinFrameRate(VivoViewRootImplImpl.this.mViewRootImpl.getSurfaceControl(), 1);
                        VivoViewRootImplImpl.this.mChinEffectRefreshTransaction.apply();
                    } else {
                        VLog.w(VivoViewRootImplImpl.this.mTag, "chineffect off lowest rate, sc is null or invalid. win: " + (VivoViewRootImplImpl.this.mViewRootImpl.getTitle() != null ? VivoViewRootImplImpl.this.mViewRootImpl.getTitle().toString() : "") + ", type: " + VivoViewRootImplImpl.this.mViewRootImpl.mWindowAttributes.type);
                    }
                    Trace.traceEnd(8L);
                    break;
            }
        }
    }

    public void refreshOnChinEffectWhenFirstDraw() {
        setChinEffectRefreshOn();
        scheduleChinEffectRefreshOff(VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    public void dispatchApplyWindowInsets(WindowInsets insets) throws PackageManager.NameNotFoundException {
        int type = this.mViewRootImpl.mWindowAttributes.type;
        if (type == 1 || type == 2 || type == 1000) {
            VLog.i(TAG, "dispatchApplyWindowInsets " + ((Object) this.mViewRootImpl.getTitle()) + " imeinsets=" + insets.getInsets(WindowInsets.Type.ime()) + " isVisible=" + insets.isVisible(WindowInsets.Type.ime()));
        }
        if (this.mNavigationBarWindow != null) {
            this.mNavigationBarWindow.dispatchApplyWindowInsets(insets);
        }
    }

    public VivoDragManager getVivoDragManager() {
        return this.mVivoDragManager;
    }

    public int getAppScrollTopBackConfig(Context context, View view) {
        if (context == null) {
            return -1;
        }
        AdaptiveUiManager adaptiveUiManager = AdaptiveUiManager.getInstance();
        int pkgConfig = parseString(adaptiveUiManager.getCustomAppInfo(KEY_WHITELIST_SCROLL_TOP_BACK), -1);
        int activityConfig = 1;
        String activityName = "";
        if (view != null && (view instanceof DecorView)) {
            activityName = ((DecorView) view).getPhoneWindow().getActivityName();
        }
        if (!"".equals(activityName)) {
            activityConfig = parseString(adaptiveUiManager.getCustomActivityInfo(activityName, KEY_WHITELIST_SCROLL_TOP_BACK), 1);
        }
        VLog.i(TAG, "getScrollTopBackConfig pkg:" + context.getPackageName() + ", pkgConfig: " + pkgConfig + ", activityConfig:" + activityConfig);
        if (pkgConfig == 1 && activityConfig == 1) {
            return 1;
        }
        if (pkgConfig != 0) {
            return -1;
        }
        return 0;
    }

    public boolean isScrollTopBackForSystemApp(Context context) {
        if (context == null) {
            return false;
        }
        String packageName = context.getPackageName();
        boolean isSystemPackageName = packageName.contains("com.android.") || packageName.contains("com.bbk.") || packageName.contains("com.kaixinkan.ugc.video") || packageName.contains("com.vivo.") || packageName.contains("com.iqoo.") || packageName.contains("com.mediatek.") || packageName.contains("com.qualcomm.") || packageName.equals(VivoThemeZipFile.PKG_ANDROID) || packageName.contains("com.quicinc.") || packageName.contains("com.baidu.input_bbk.");
        if (isSystemPackageName) {
            if (InputEventReceiver.DEBUG_VIVO_CTRL) {
                VLog.i(TAG, "isScrollTopBackForSystemApp isSystemPackageName: " + packageName);
            }
            return true;
        }
        return isSystemApp();
    }

    private int parseString(String value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            VLog.e(TAG, "parseInt error: " + e.getMessage());
            return defaultValue;
        }
    }

    public void updateFloatWindowParamsIfNeed(boolean restore, Context context, View view, WindowManager.LayoutParams params) throws IllegalAccessException, IllegalArgumentException {
        if (!checkView(context, view, params)) {
            return;
        }
        if (VivoMwUtils.FOLDABLE_INTERNAL_SCREEN_WIDTH == -1 || VivoMwUtils.FOLDABLE_INTERNAL_SCREEN_HEIGHT == -1) {
            VLog.i(TAG, "updateFloatWindowParams, screen size config error");
            return;
        }
        try {
            Field[] fields = view.getClass().getDeclaredFields();
            Point target = null;
            int length = fields.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    break;
                }
                Field field = fields[i];
                field.setAccessible(true);
                Object object = field.get(view);
                if (object instanceof Point) {
                    Point point = (Point) object;
                    if (point.x >= VivoMwUtils.FOLDABLE_INTERNAL_SCREEN_WIDTH && point.y >= VivoMwUtils.FOLDABLE_INTERNAL_SCREEN_WIDTH) {
                        target = point;
                        break;
                    }
                }
                i++;
            }
            if (target != null) {
                if (restore) {
                    if (this.isOverrideWindowParams && target.x == VivoMwUtils.FOLDABLE_INTERNAL_SCREEN_WIDTH) {
                        target.x = VivoMwUtils.FOLDABLE_INTERNAL_SCREEN_HEIGHT;
                        this.isOverrideWindowParams = false;
                        VLog.d(TAG, "updateFloatWindowParams restore, view=" + view + ", x=" + target.x);
                        return;
                    }
                    return;
                }
                if (target.x == VivoMwUtils.FOLDABLE_INTERNAL_SCREEN_HEIGHT) {
                    target.x = VivoMwUtils.FOLDABLE_INTERNAL_SCREEN_WIDTH;
                    this.isOverrideWindowParams = true;
                    VLog.d(TAG, "updateFloatWindowParams override, view=" + view + ", x=" + target.x);
                }
            }
        } catch (Exception exception) {
            VLog.e(TAG, "updateFloatWindowParams, view=" + view + ", error=" + exception);
        }
    }

    private boolean checkView(Context context, View view, WindowManager.LayoutParams params) {
        return context != null && view != null && VivoWifiViewUtil.WEIXIN.PKG_WEIXIN.equals(context.getPackageName()) && VivoWifiViewUtil.WEIXIN.PKG_WEIXIN.equals(params.packageName) && params.type == 2038 && view.getClass().getName().equals("com.tencent.mm.plugin.ball.view.FloatBallView");
    }
}
