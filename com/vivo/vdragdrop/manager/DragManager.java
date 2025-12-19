package com.vivo.vdragdrop.manager;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PointF;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.FtBuild;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.os.PersistableBundle;
import android.os.RemoteException;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.view.blur.BlurMaterial;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import com.vivo.vdragdrop.DragClientProxy;
import com.vivo.vdragdrop.bean.ViewBean;
import com.vivo.vdragdrop.manager.TriggerDelegateTaskManager;
import com.vivo.vdragdrop.util.BitmapUtils;
import com.vivo.vdragdrop.util.HeavyWorkerThread;
import com.vivo.vdragdrop.util.Logger;
import com.vivo.vdragdrop.util.PressTimeUtils;
import com.vivo.vdragdrop.util.ReflectUtils;
import com.vivo.vdragdrop.util.ScreenUtils;
import com.vivo.vdragdrop.util.ShadowViewUtils;
import com.vivo.vdragdrop.util.SystemUtils;
import com.vivo.vdragdrop.util.ViewUtils;
import com.vivo.vdragdrop.widget.CircleProgressView;
import java.lang.ref.WeakReference;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

/* loaded from: classes.dex */
public class DragManager implements IDragManager {
    private static final int INTERRUPT_OFF = 0;
    private static final int INTERRUPT_ON = 1;
    private static final int INTERRUPT_UNKNOWN = -1;
    private static final String TAG = "DragManager";
    private static volatile IDragManager sInstance;
    private boolean isDragStarting;
    private boolean isServiceConnected;
    private ValueAnimator mAlphaAnimator;
    private Context mApplicationContext;
    private View mCurrentShadowView;
    private ValueAnimator mDownloadAnimator;
    private final Handler mDragHandler;
    private final Runnable mDragRunnable;
    private final boolean mIsOverseas;
    private PointF mLastDownPoint;
    private long mLastDownTouchMillis;
    private WeakReference<View> mLastDownViewRef;
    private final Handler mMainHandler;
    private Runnable mStartRunnable;
    private volatile long mStartTimeMillis;
    private DragClientProxy sDragClientProxy;
    private String mCurrentActivityName = "";
    private String mAppPackageName = "";
    private volatile String mRequestId = "";
    private volatile boolean mIsFling = false;
    private final List<ViewBean> mDownViewRefs = new LinkedList();
    private List<ViewBean> mFindTargetViews = new LinkedList();

    private DragManager() {
        Logger.d(TAG, "DragManager construct in");
        this.mIsOverseas = FtBuild.isOverSeas();
        this.mDragHandler = new Handler(Looper.getMainLooper());
        this.mMainHandler = new Handler(Looper.getMainLooper());
        this.mDragRunnable = new Runnable() { // from class: com.vivo.vdragdrop.manager.DragManager$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() throws RemoteException {
                this.f$0.m1825lambda$new$0$comvivovdragdropmanagerDragManager();
            }
        };
    }

    /* renamed from: lambda$new$0$com-vivo-vdragdrop-manager-DragManager, reason: not valid java name */
    /* synthetic */ void m1825lambda$new$0$comvivovdragdropmanagerDragManager() throws RemoteException {
        if (this.mLastDownViewRef == null) {
            Logger.w(TAG, "drag runnable lastDownViewRef is null");
            return;
        }
        View lastDownView = this.mLastDownViewRef.get();
        if (lastDownView instanceof ImageView) {
            boolean isSmallImage = BitmapUtils.isSmallImage(lastDownView.getWidth(), lastDownView.getHeight());
            if (isSmallImage) {
                Logger.w(TAG, "[triggerHandleDragAndDrop] isSmallImage");
                return;
            }
        }
        Logger.d(TAG, "drag runnable lastDownPoint is " + this.mLastDownPoint);
        this.mFindTargetViews = ViewUtils.findTargetView(this.mDownViewRefs, this.mLastDownPoint);
        this.mCurrentActivityName = SystemUtils.getActivityName(lastDownView);
        this.sDragClientProxy = DragClientProxy.getInstance();
        this.mRequestId = UUID.randomUUID().toString() + "_" + System.currentTimeMillis();
        if (this.isServiceConnected) {
            initDragList(this.mRequestId);
        } else if (this.sDragClientProxy != null) {
            this.sDragClientProxy.bindService(this.mApplicationContext, new DragClientProxy.DragListener() { // from class: com.vivo.vdragdrop.manager.DragManager.1
                @Override // com.vivo.vdragdrop.DragClientProxy.DragListener
                public void onXFoldStateChanged(boolean fold) throws RemoteException {
                    Logger.i(DragManager.TAG, " [onXFoldStateChanged] fold is " + fold);
                    if (fold) {
                        DragManager.this.handleDragRunnableCancel();
                    }
                }

                @Override // com.vivo.vdragdrop.DragClientProxy.DragListener
                public void onServiceConnected() throws RemoteException {
                    Logger.d(DragManager.TAG, " [onServiceConnected] executed");
                    DragManager.this.isServiceConnected = true;
                    DragManager.this.initDragList(DragManager.this.mRequestId);
                }

                @Override // com.vivo.vdragdrop.DragClientProxy.DragListener
                public void onServiceDisconnected() throws RemoteException {
                    Logger.d(DragManager.TAG, "[onServiceDisconnected] executed");
                    DragManager.this.isServiceConnected = false;
                    DragManager.this.handleDragRunnableCancel();
                }

                @Override // com.vivo.vdragdrop.DragClientProxy.DragListener
                public void onResult(int action, Bundle data) {
                    Logger.d(DragManager.TAG, "[onResult] begin " + action);
                    if (SystemUtils.checkMainThread()) {
                        DragManager.this.handleMessageUnchecked(action, data);
                    } else {
                        Logger.w(DragManager.TAG, "[onResult] current thread is not main");
                    }
                }
            });
        } else {
            Logger.w(TAG, "[triggerHandleDragAndDrop] sDragClientProxy is null");
        }
    }

    @Override // com.vivo.vdragdrop.manager.IDragManager
    public void onStateChange(int motionStateKey, boolean motionStateValue) {
        if (Logger.IS_SYSTEM_LOG_ON) {
            Logger.d(TAG, "onStateChange.motionStateKey = " + motionStateKey + ", motionStateValue = " + motionStateValue);
        }
        if (motionStateKey == 4) {
            this.mIsFling = motionStateValue;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMessageUnchecked(int action, Bundle data) {
        try {
            CharSequence reqIdCs = data.getCharSequence(DragAndDropConstantUtils.WIDGET_REQ_ID_KEY);
            String reqId = reqIdCs != null ? reqIdCs.toString() : "NA";
            if (!TextUtils.equals(reqId, this.mRequestId) && action != 106) {
                Logger.w(TAG, "[handleMessageUnchecked] reqId invalid, reqId is " + this.mRequestId + ",server reqId is " + reqId);
            }
            switch (action) {
                case 11:
                    performCatchItem();
                    break;
                case 21:
                    performCatchSuccess(data);
                    break;
                case 22:
                    handleDragRunnableCancel();
                    break;
                case 23:
                    data.putBoolean("downloadImage", true);
                    performCatchSuccess(data);
                    break;
                case 24:
                case 25:
                    handleDownloadFinish(data);
                    break;
                case 106:
                    cancelAnimatorTask();
                    break;
                default:
                    Logger.w(TAG, "[handleMessageUnchecked] default action is " + action);
                    break;
            }
        } catch (Exception e) {
            Logger.e(TAG, "[handleMessageUnchecked] Exception is " + e);
        }
    }

    private void performCatchSuccess(final Bundle bundle) {
        long triggerTime = System.currentTimeMillis();
        int time = PressTimeUtils.getLongPressTime() + PressTimeUtils.getDragDropDelayTimeMillis(this.mApplicationContext);
        if (triggerTime - this.mStartTimeMillis < time) {
            long waitTime = time - (triggerTime - this.mStartTimeMillis);
            Handler handler = this.mDragHandler;
            Runnable runnable = new Runnable() { // from class: com.vivo.vdragdrop.manager.DragManager$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m1826xfaf56bdb(bundle);
                }
            };
            this.mStartRunnable = runnable;
            handler.postDelayed(runnable, waitTime);
            return;
        }
        m1826xfaf56bdb(bundle);
    }

    private void doFadeInAnimator(float alpha) {
        try {
            if (this.mCurrentShadowView instanceof RelativeLayout) {
                RelativeLayout relativeLayout = (RelativeLayout) this.mCurrentShadowView;
                ImageView originView = (ImageView) relativeLayout.getChildAt(2);
                originView.setImageAlpha((int) (alpha * 255.0f));
                CircleProgressView loading = (CircleProgressView) relativeLayout.getChildAt(1);
                loading.setAlpha(255 - ((int) (255.0f * alpha)));
            }
            View originView2 = this.mLastDownViewRef.get();
            originView2.updateDragShadow(new View.DragShadowBuilder(this.mCurrentShadowView));
        } catch (Exception e) {
            Logger.e(TAG, "[doFadeInAnimator] exception is " + e);
        }
    }

    private void doDownloadAnimator(int progress) {
        try {
            if (this.mCurrentShadowView instanceof RelativeLayout) {
                RelativeLayout relativeLayout = (RelativeLayout) this.mCurrentShadowView;
                CircleProgressView loading = (CircleProgressView) relativeLayout.getChildAt(1);
                loading.setProgress(progress);
            }
            final View originView = this.mLastDownViewRef.get();
            HeavyWorkerThread.getInstance().runThread(new Runnable() { // from class: com.vivo.vdragdrop.manager.DragManager$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m1824x33eaf54f(originView);
                }
            });
        } catch (Exception e) {
            Logger.e(TAG, "[doDownloadAnimator] exception is " + e);
        }
    }

    /* renamed from: lambda$doDownloadAnimator$2$com-vivo-vdragdrop-manager-DragManager, reason: not valid java name */
    /* synthetic */ void m1824x33eaf54f(View originView) {
        try {
            originView.updateDragShadow(new View.DragShadowBuilder(this.mCurrentShadowView));
        } catch (Exception e) {
            Logger.e(TAG, "[doDownloadAnimator] work thread exception is " + e);
        }
    }

    private void handleDownloadFinish(Bundle bundle) {
        ClipData clipData = (ClipData) bundle.getParcelable(DragAndDropConstantUtils.DRAG_CLIP_DATA_KEY);
        Bitmap bitmap = (Bitmap) bundle.getParcelable(DragAndDropConstantUtils.DRAG_CLIP_DATA_IMAGE);
        if (bitmap == null || clipData == null || clipData.getItemCount() > 1) {
            Logger.w(TAG, "[handleDownloadFinish] bitmap is null or clipData is null or multi data");
        } else if (this.mCurrentShadowView instanceof RelativeLayout) {
            RelativeLayout relativeLayout = (RelativeLayout) this.mCurrentShadowView;
            ImageView background = (ImageView) relativeLayout.getChildAt(2);
            background.setImageBitmap(bitmap);
            startFadeInAnimator();
        }
    }

    private void startFadeInAnimator() {
        if (this.mAlphaAnimator != null) {
            this.mAlphaAnimator.start();
            return;
        }
        this.mAlphaAnimator = ValueAnimator.ofFloat(1.0f);
        this.mAlphaAnimator.setDuration(250L);
        PathInterpolator pathInterpolator = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
        this.mAlphaAnimator.setInterpolator(pathInterpolator);
        this.mAlphaAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.vdragdrop.manager.DragManager$$ExternalSyntheticLambda0
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.m1828x46c419b8(valueAnimator);
            }
        });
        this.mAlphaAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.vdragdrop.manager.DragManager.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                DragManager.this.hideDownloadingView();
                DragManager.this.cancelAnimatorTask();
            }
        });
        this.mAlphaAnimator.start();
    }

    /* renamed from: lambda$startFadeInAnimator$3$com-vivo-vdragdrop-manager-DragManager, reason: not valid java name */
    /* synthetic */ void m1828x46c419b8(ValueAnimator animator) {
        float alpha = ((Float) animator.getAnimatedValue()).floatValue();
        doFadeInAnimator(alpha);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideDownloadingView() {
        try {
            if (this.mCurrentShadowView instanceof RelativeLayout) {
                RelativeLayout relativeLayout = (RelativeLayout) this.mCurrentShadowView;
                CircleProgressView loadingView = (CircleProgressView) relativeLayout.getChildAt(1);
                loadingView.setVisibility(8);
            }
            View originView = this.mLastDownViewRef.get();
            originView.updateDragShadow(new View.DragShadowBuilder(this.mCurrentShadowView));
        } catch (Exception e) {
            Logger.e(TAG, "[hideDownloadingView] exception is " + e);
        }
    }

    private void startDownloadAnimator() {
        if (this.mDownloadAnimator != null) {
            this.mDownloadAnimator.start();
            return;
        }
        this.mDownloadAnimator = ValueAnimator.ofInt(100);
        this.mDownloadAnimator.setDuration(VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
        PathInterpolator pathInterpolator = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
        this.mDownloadAnimator.setInterpolator(pathInterpolator);
        this.mDownloadAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.vdragdrop.manager.DragManager$$ExternalSyntheticLambda4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.m1827x19022f0(valueAnimator);
            }
        });
        this.mDownloadAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.vdragdrop.manager.DragManager.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                DragManager.this.cancelAnimatorTask();
            }
        });
        this.mDownloadAnimator.start();
    }

    /* renamed from: lambda$startDownloadAnimator$4$com-vivo-vdragdrop-manager-DragManager, reason: not valid java name */
    /* synthetic */ void m1827x19022f0(ValueAnimator animator) {
        int progress = ((Integer) animator.getAnimatedValue()).intValue();
        doDownloadAnimator(progress);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelAnimatorTask() {
        Logger.d(TAG, "[cancelAnimatorTask] start " + this.mAlphaAnimator + "," + this.mDownloadAnimator);
        if (this.mAlphaAnimator != null) {
            this.mAlphaAnimator.cancel();
        }
        if (this.mDownloadAnimator != null) {
            this.mDownloadAnimator.cancel();
        }
        if (this.mMainHandler != null) {
            this.mMainHandler.removeCallbacksAndMessages(null);
        }
    }

    private void performCatchItem() {
        String widgetType;
        try {
            try {
                View lastDownView = this.mLastDownViewRef.get();
                Rect visibleRect = new Rect();
                lastDownView.getGlobalVisibleRect(visibleRect);
                if (lastDownView instanceof TextView) {
                    widgetType = "9";
                } else if (!(lastDownView instanceof ImageView)) {
                    widgetType = "6";
                } else {
                    widgetType = "10";
                }
                if (this.mFindTargetViews.isEmpty()) {
                    this.mFindTargetViews.add(new ViewBean(this.mLastDownTouchMillis, new WeakReference(lastDownView)));
                }
                this.sDragClientProxy.requestClipDataFromServer(widgetType, this.mAppPackageName, this.mCurrentActivityName, lastDownView.getClass().getName(), SystemUtils.getResourceIdSafely(lastDownView), this.mLastDownPoint.x, this.mLastDownPoint.y, this.mRequestId, visibleRect, this.mFindTargetViews);
            } catch (Exception e) {
                Logger.e(TAG, "[performCatchItem] exception is " + e);
            }
        } finally {
            cancelAnimatorTask();
        }
    }

    public static IDragManager getInstance() {
        if (sInstance == null) {
            synchronized (DragManager.class) {
                if (sInstance == null) {
                    sInstance = new DragManager();
                }
            }
        }
        return sInstance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: triggerDrag, reason: merged with bridge method [inline-methods] */
    public void m1826xfaf56bdb(Bundle bundle) {
        try {
            Logger.d(TAG, "[triggerDrag] start " + bundle);
            if (bundle == null) {
                Logger.w(TAG, "[triggerDrag] data is null");
                return;
            }
            ClipData clipData = (ClipData) bundle.getParcelable(DragAndDropConstantUtils.DRAG_CLIP_DATA_KEY);
            if (clipData != null && clipData.getItemCount() <= 1) {
                View lastDownView = this.mLastDownViewRef.get();
                boolean downloadImage = bundle.getBoolean("downloadImage");
                Logger.d(TAG, "[triggerDrag] lastDownView is " + lastDownView);
                if (downloadImage) {
                    Bitmap bitmap = (Bitmap) bundle.getParcelable(DragAndDropConstantUtils.DRAG_CLIP_DATA_IMAGE);
                    if (bitmap != null) {
                        this.mCurrentShadowView = ShadowViewUtils.getLoadingViewProgress(bitmap, lastDownView);
                        startDownloadAnimator();
                    } else {
                        this.mCurrentShadowView = lastDownView;
                    }
                    View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(this.mCurrentShadowView) { // from class: com.vivo.vdragdrop.manager.DragManager.4
                        @Override // android.view.View.DragShadowBuilder
                        public void onDrawShadow(Canvas canvas) {
                            Logger.d(DragManager.TAG, "[onDrawShadow] executed " + DragManager.this.mCurrentShadowView);
                            if (DragManager.this.mCurrentShadowView != null) {
                                DragManager.this.mCurrentShadowView.draw(canvas);
                            } else {
                                Logger.w(DragManager.TAG, "[onDrawShadow] mCurrentShadowView is null");
                            }
                        }
                    };
                    executeDragAndDrop(lastDownView, shadowBuilder, clipData, true);
                } else if (clipData.getItemAt(0).getUri() != null) {
                    Parcelable bitmap2 = bundle.getParcelable(DragAndDropConstantUtils.DRAG_CLIP_DATA_IMAGE);
                    View shadowView = bitmap2 != null ? ShadowViewUtils.getImageShadowView((Bitmap) bitmap2, lastDownView, bundle) : lastDownView;
                    View.DragShadowBuilder shadowBuilder2 = new View.DragShadowBuilder(shadowView);
                    executeDragAndDrop(lastDownView, shadowBuilder2, clipData, false);
                } else if (TextUtils.isEmpty(clipData.getItemAt(0).getText())) {
                    Logger.w(TAG, "[triggerDrag] data is illegal " + clipData);
                } else {
                    View shadowView2 = ShadowViewUtils.getTextShadowView(clipData.getItemAt(0).getText().toString(), lastDownView, bundle);
                    View.DragShadowBuilder shadowBuilder3 = new View.DragShadowBuilder(shadowView2);
                    executeDragAndDrop(lastDownView, shadowBuilder3, clipData, false);
                }
                return;
            }
            Logger.w(TAG, "[triggerDrag] clipData is null or multi data");
        } catch (Exception e) {
            Logger.e(TAG, "[triggerDrag] exception is " + e);
        }
    }

    private boolean isMoveOutRange(float rawX, float rawY) {
        PointF lastDownPoint = this.mLastDownPoint;
        if (lastDownPoint == null) {
            Logger.w(TAG, "[isMoveOutRange] mLastDownPoint is null");
            return true;
        }
        PointF rawPoint = (rawX == 0.0f && rawY == 0.0f) ? lastDownPoint : new PointF(rawX, rawY);
        int touchSlop = ScreenUtils.dipToPx(16);
        float dist_x = Math.abs(rawPoint.x - lastDownPoint.x);
        float dist_y = Math.abs(rawPoint.y - lastDownPoint.y);
        return Math.sqrt((double) ((dist_x * dist_x) + (dist_y * dist_y))) > ((double) touchSlop);
    }

    @Override // com.vivo.vdragdrop.manager.IDragManager
    public void triggerHandleDragAndDrop(View view, MotionEvent event) {
        if (view == null || event == null || this.mIsOverseas) {
            Logger.w(TAG, "[triggerHandleDragAndDrop] view or event is null or env is vos");
            return;
        }
        this.mApplicationContext = view.getContext() != null ? view.getContext().getApplicationContext() : null;
        this.mAppPackageName = this.mApplicationContext != null ? this.mApplicationContext.getPackageName() : null;
        if (this.mAppPackageName == null) {
            Logger.w(TAG, "[triggerHandleDragAndDrop] mAppPackageName is null");
        } else if (event.getActionMasked() == 0) {
            this.mLastDownViewRef = new WeakReference<>(view);
            this.mLastDownTouchMillis = System.currentTimeMillis();
            this.mDownViewRefs.add(new ViewBean(System.currentTimeMillis(), this.mLastDownViewRef));
        }
    }

    @Override // com.vivo.vdragdrop.manager.IDragManager
    public void triggerPointerEvent(MotionEvent event) {
        if (this.mIsOverseas) {
            Logger.w(TAG, "[triggerPointerEvent] env is vos");
            return;
        }
        if (this.mIsFling) {
            Logger.d(TAG, "triggerPointerEvent. isFlying, return");
            return;
        }
        final int maskedEvent = event.getActionMasked();
        if (maskedEvent == 0) {
            this.mLastDownPoint = new PointF(event.getRawX(), event.getRawY());
        }
        final MotionEvent eventCopy = MotionEvent.obtain(event);
        TriggerDelegateTaskManager.getInstance().enqueueTriggerTask(new TriggerDelegateTaskManager.TriggerResult() { // from class: com.vivo.vdragdrop.manager.DragManager$$ExternalSyntheticLambda3
            @Override // com.vivo.vdragdrop.manager.TriggerDelegateTaskManager.TriggerResult
            public final void callback(int i) throws RemoteException {
                this.f$0.m1829xf7f5e36b(eventCopy, maskedEvent, i);
            }
        }, this.mApplicationContext, maskedEvent);
    }

    /* renamed from: lambda$triggerPointerEvent$5$com-vivo-vdragdrop-manager-DragManager, reason: not valid java name */
    /* synthetic */ void m1829xf7f5e36b(MotionEvent eventCopy, int maskedEvent, int result) throws RemoteException {
        if (result == 1) {
            handleTriggerEvent(eventCopy, maskedEvent);
        } else {
            handleDragRunnableCancel();
        }
        eventCopy.recycle();
    }

    private void handleTriggerEvent(MotionEvent event, int maskedEvent) throws RemoteException {
        switch (maskedEvent) {
            case 0:
                handleDragRunnable();
                break;
            case 1:
            default:
                handleDragRunnableCancel();
                break;
            case 2:
                handleDragMove(event);
                break;
        }
    }

    private void handleDragRunnable() throws RemoteException {
        handleDragRunnableCancel(0);
        if (this.isDragStarting) {
            return;
        }
        this.isDragStarting = true;
        this.mStartTimeMillis = System.currentTimeMillis();
        int delayMillis = PressTimeUtils.getLongPressTime() + PressTimeUtils.getDragDropDelayTimeMillis(this.mApplicationContext);
        int delayTime = delayMillis - 300;
        if (PressTimeUtils.shouldMenuTips(this.mApplicationContext)) {
            this.mDragHandler.postDelayed(this.mDragRunnable, PressTimeUtils.getLongPressTime());
        } else {
            this.mDragHandler.postDelayed(this.mDragRunnable, delayTime);
        }
    }

    private void cancelDragRunnable() {
        if ((this.mDragRunnable != null) & (this.mDragHandler != null)) {
            this.mDragHandler.removeCallbacks(this.mDragRunnable);
        }
    }

    private void cancelDragDelayRunnable() {
        if (this.mDragHandler != null) {
            this.mDragHandler.removeCallbacks(this.mStartRunnable);
        }
    }

    private void resetDragState(int motionEvent) throws RemoteException {
        if (this.sDragClientProxy != null && this.isServiceConnected) {
            this.sDragClientProxy.requestCancelDrag();
        }
        this.mStartTimeMillis = 0L;
        this.isDragStarting = false;
    }

    private void handleDragMove(MotionEvent event) throws RemoteException {
        if (this.isDragStarting && isMoveOutRange(event.getRawX(), event.getRawY())) {
            handleDragRunnableCancel();
            DragClientProxy.getInstance().notifyMoveOutRange();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDragRunnableCancel() throws RemoteException {
        handleDragRunnableCancel(-1);
    }

    private void handleDragRunnableCancel(int action) throws RemoteException {
        if (Logger.IS_SYSTEM_LOG_ON) {
            Logger.d(TAG, "[handleDragRunnableCancel] start " + action + ",size is " + this.mDownViewRefs.size());
        }
        cancelDragRunnable();
        cancelDragDelayRunnable();
        resetDragState(action);
        clearSavedViews(action);
    }

    private void clearSavedViews(int action) {
        if (action != 0) {
            this.mDownViewRefs.clear();
            this.mFindTargetViews.clear();
        }
    }

    private int getDragDropFlag() {
        try {
            boolean isDragStarting = ((Boolean) ReflectUtils.callObjectDeclaredMethod(View.class, this.mLastDownViewRef.get(), "isDragStarting")).booleanValue();
            return isDragStarting ? 1 : 0;
        } catch (Exception e) {
            Logger.e(TAG, "[getDragDropFlag] exception is " + e);
            return -1;
        }
    }

    private void executeDragAndDrop(View view, View.DragShadowBuilder shadowBuilder, ClipData data, boolean network) {
        try {
            Logger.d(TAG, "[executeDragAndDrop] start " + this.mStartTimeMillis);
            if (!view.isAttachedToWindow()) {
                Logger.w(TAG, "[executeDragAndDrop] abort, view is detached");
                handleDragRunnableCancel();
            } else {
                if (this.mStartTimeMillis == 0) {
                    Logger.w(TAG, "[executeDragAndDrop] abort, user is cancel");
                    return;
                }
                appendExtrasForClipData(data, network);
                DragClientProxy.getInstance().requestVibrate();
                view.startDragAndDrop(data, shadowBuilder, null, BlurMaterial.COMMON_WIDGET_MATERIAL_DARK_9);
            }
        } catch (Exception e) {
            Logger.e(TAG, "[executeDragAndDrop] exception is " + e);
        }
    }

    private void appendExtrasForClipData(ClipData data, boolean network) {
        PersistableBundle bundleShadow = new PersistableBundle();
        if (data.getDescription().getExtras() != null) {
            bundleShadow = data.getDescription().getExtras();
        }
        bundleShadow.putDouble("vivo.dragdrop.extra.shadowLeft", ScreenUtils.dipToPx(10));
        bundleShadow.putDouble("vivo.dragdrop.extra.shadowTop", ScreenUtils.dipToPx(10));
        bundleShadow.putDouble("vivo.dragdrop.extra.shadowRight", ScreenUtils.dipToPx(10));
        bundleShadow.putDouble("vivo.dragdrop.extra.shadowBottom", ScreenUtils.dipToPx(10));
        bundleShadow.putBoolean("vivo.dragdrop.extra.netPic", network);
        data.getDescription().setExtras(bundleShadow);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initDragList(String requestId) throws RemoteException {
        if (this.sDragClientProxy != null) {
            this.sDragClientProxy.initServerDragList(requestId);
        } else {
            Logger.w(TAG, "[initDragList] sDragClientProxy is null");
        }
    }
}
