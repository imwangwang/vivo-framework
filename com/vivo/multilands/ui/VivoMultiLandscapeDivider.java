package com.vivo.multilands.ui;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Region;
import android.graphics.drawable.BitmapDrawable;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.os.Debug;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.TypedValue;
import android.util.VivoMwCommonUtils;
import android.util.VivoMwUtils;
import android.view.Choreographer;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SurfaceControl;
import android.view.SurfaceControlViewHost;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import android.view.WindowlessWindowManager;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.window.InputTransferToken;
import com.android.internal.telephony.VivoRILConstants;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.multilands.springkit.waterslide.WaterSlideAnimCallbackHelper;
import com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimCancelListener;
import com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimEndListener;
import com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimUpdateListener;
import com.vivo.multilands.ui.BubbleTipsView;
import com.vivo.multilands.ui.DividerConfiguration;
import com.vivo.multilands.util.MultiLandsTaskScene;
import com.vivo.multilands.util.VivoMultiLandsVCodeTracker;
import java.util.Arrays;
import java.util.List;
import vivo.util.Spring;
import vivo.util.SpringConfig;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoMultiLandscapeDivider implements View.OnTouchListener {
    private static final String BUBBLE_SHOW_COUNT = "ml_bubble_show_count";
    private static final String DEF_TAG = "MultiLandscapeDivider";
    private static final String DIVIDER_WINDOW_TITLE = "MultiLandscapeDivider";
    private static final int DRAG_DIRECT_H = 2;
    private static final int DRAG_DIRECT_UNSET = 0;
    private static final int DRAG_DIRECT_V = 1;
    private static final float FULLSCREEN_THRESHOLD = 0.2f;
    private static final int HIDE_BLUR_ANIM_TIME_OUT = 2000;
    private static final int LAYOUT_PARAMS_STATE_FLOATING = 3;
    private static final int LAYOUT_PARAMS_STATE_FULL_BLUR = 2;
    private static final int LAYOUT_PARAMS_STATE_NORMAL = 1;
    private static final float MIN_BLUR_RATIO_FREE = 0.3f;
    private static final float MIN_BLUR_RATIO_FREE_PAD = 0.25f;
    private static final float MIN_RESIZE_RATIO = 0.4f;
    private static final float MIN_RESIZE_RATIO_PAD = 0.3f;
    private static final int MSG_ADD_DIVIDER = 1;
    private static final int MSG_COMPLETE_BLUR_BACKGROUND = 2;
    private static final int MSG_DO_FLING_ANIM = 9;
    private static final int MSG_HIDE_BLUR_VIEW = 7;
    private static final int MSG_REMOVE_DIVIDER = 3;
    private static final int MSG_SET_ALPHA_FOR_FLOAT_BUTTON = 8;
    private static final float PAD_MODE_FULLSCREEN_THRESHOLD = 0.15f;
    private static final float SCREENSHOT_BLUR_BLUR_RADIUS = 25.0f;
    private static final float SCREENSHOT_FRAME_SCALE = 0.1f;
    private static final int SET_ALPHA_FOR_FLOAT_BUTTON_DELAY = 5000;
    private static final int SPEED_MOVE_OFFSET_DECREASE = 10;
    private static final int SPEED_OUT_OF_SCREEN_RATIO = 6;
    private static final String TIP_SHOW_COUNT = "ml_tip_show_count";
    private static final int TYPE_HIDE_BLUR_DEFAULT = 0;
    private static final int TYPE_HIDE_BLUR_TIME_OUT = 1;
    private static final int UI_STATE_FLOATING = 3;
    private static final int UI_STATE_FULL_BLUR = 2;
    private static final int UI_STATE_NORMAL = 1;
    private String TAG;
    private ImageView mAssoButton;
    private int mAssoButtonWidth;
    private RelativeLayout mBlurLeft;
    private RelativeLayout mBlurRight;
    private int mBubbleHeight;
    private Context mContext;
    private IDividerCallBack mDividerCallBack;
    private ImageView mDividerHandle;
    private ImageView mDividerHandleCore;
    private int mDividerHeight;
    private ViewGroup mDividerLayout;
    private ImageView mDividerLine;
    private int mDividerLineWidth;
    private WindowManager.LayoutParams mDividerLp;
    private ViewGroup mDividerRegion;
    private ViewGroup mDividerRoot;
    private SurfaceControl mDividerSurface;
    private int mDividerWidth;
    private View mDragBlackBlurLeft;
    private View mDragBlackBlurRight;
    private BubbleTipsView mDragBubbleTip;
    private TextView mDragTipLeft;
    private TextView mDragTipRight;
    private ImageView mFakeFloatButton;
    private int mFloatingButtonH;
    private int mFloatingButtonW;
    private int mFreeformCaptionHeight;
    private int mHandleNormalHeight;
    private int mHandleNormalWidth;
    private int mHandlePressedHeight;
    private int mHandlePressedWidth;
    private Handler mHandler;
    private View mNavOccupy;
    private Bitmap mPrimarySnapshot;
    private float mRealTouchPointX;
    private Bitmap mSecondarySnapshot;
    private int mSpeedUpRegionWidth;
    private float mStartRawX;
    private float mStartRawY;
    private int mStatusBarHeight;
    private DividerTaskInfoManager mTaskInfoManager;
    private float mTouchPointX;
    private int mTouchSlop;
    private SurfaceControlViewHost mViewHost;
    private MLDividerWindowManager mWWm;
    private WaterSlideAnimCallbackHelper mWaterSlideHelper;
    private int sMiddleSlop;
    private ValueAnimator mHideBlurAnim = null;
    private ValueAnimator mFBClickFlingAnim = null;
    private ValueAnimator mDividerFlingAnim = null;
    private ValueAnimator mDividerScaleAnim = null;
    private ValueAnimator mDividerColorAnim = null;
    private AnimatorSet mDividerAnimatorSet = null;
    private int mHandleColor = -1710619;
    private int mHandlePressedColor = -3355444;
    private boolean mDividerVisible = false;
    private int mHandleMoveOffset = 0;
    private int mCurrentMoveOffset = 0;
    private long mTouchDownTime = 0;
    private boolean mMax = false;
    private boolean mMoving = false;
    private boolean mTouching = false;
    private boolean mHideBlurWaitFlingAnim = false;
    private final Object mBlurLock = new Object();
    private int mDragDirection = 0;
    private boolean mBlockDividerMotionEvent = false;
    private final DividerConfiguration mDividerConfig = new DividerConfiguration();
    private boolean mShouldUpdateDivider = false;
    private boolean mReachTouchSlop = false;
    private boolean mBubbleShow = false;
    private int mTipShowCount = 0;
    private int mBubbleShowCount = 0;
    private long mStartTime = 0;
    private Choreographer mChoreographer = null;
    private Spring mBoundSpring = null;
    private SpringAnimFrameCallBack mFrameCallback = new SpringAnimFrameCallBack();
    private boolean mFloatButtonClicked = false;
    private final VivoMultiLandsVCodeTracker mCodeTracker = VivoMultiLandsVCodeTracker.getInstance();

    public VivoMultiLandscapeDivider(int displayId) {
        this.TAG = "MultiLandscapeDivider";
        this.TAG = "MultiLandscapeDivider:" + displayId;
    }

    public void init(IDividerCallBack dividerCallBack, DividerTaskInfoManager taskInfoManager) {
        this.mDividerCallBack = dividerCallBack;
        this.mTaskInfoManager = taskInfoManager;
        this.mHandler = new Handler(taskInfoManager.getHandlerLooper()) { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case 1:
                        Bundle data = msg.getData();
                        DividerConfiguration newConfig = (DividerConfiguration) data.getParcelable("dividerConfiguration", DividerConfiguration.class);
                        VivoMultiLandscapeDivider.this.mShouldUpdateDivider = VivoMultiLandscapeDivider.this.mDividerConfig.shouldUpdateDivider(newConfig, VivoMultiLandscapeDivider.this.mDividerVisible, VivoMultiLandscapeDivider.this.inDragFullFloatingState(), VivoMultiLandscapeDivider.this.floatButtonSideChanged()) && (VivoMultiLandscapeDivider.this.mHideBlurAnim == null || !VivoMultiLandscapeDivider.this.mHideBlurAnim.isRunning());
                        if (VivoMultiLandscapeDivider.this.mShouldUpdateDivider) {
                            VivoMultiLandscapeDivider.this.mDividerConfig.setUpdateFlag(newConfig, VivoMultiLandscapeDivider.this.inDragFullFloatingState());
                        }
                        VivoMultiLandscapeDivider.this.mDividerConfig.setTo(newConfig);
                        VivoMultiLandscapeDivider.this.addDivider();
                        break;
                    case 2:
                        VivoMultiLandscapeDivider.this.setLeftRightBlurBackground();
                        break;
                    case 3:
                        VivoMultiLandscapeDivider.this.removeDivider();
                        break;
                    case 7:
                        VivoMultiLandscapeDivider.this.hideBlurView(msg.arg1);
                        break;
                    case 8:
                        VivoMultiLandscapeDivider.this.setAlphaForFloatButton();
                        break;
                    case 9:
                        VivoMultiLandscapeDivider.this.handleFrameCallbackMessage(msg.arg1);
                        break;
                }
            }
        };
    }

    public void updateDividerContext(final Context context) {
        this.mHandler.post(new Runnable() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateDividerContext$0(context);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateDividerContext$0(Context context) {
        this.mContext = context;
        this.mTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    private void loadDimens() {
        this.sMiddleSlop = (int) TypedValue.applyDimension(1, 10.0f, this.mContext.getResources().getDisplayMetrics());
        this.mDividerWidth = this.mContext.getResources().getDimensionPixelSize(51119262);
        this.mSpeedUpRegionWidth = this.mDividerWidth;
        this.mDividerHeight = this.mContext.getResources().getDimensionPixelSize(51119261);
        this.mAssoButtonWidth = this.mContext.getResources().getDimensionPixelSize(51119256);
        this.mDividerLineWidth = this.mDividerConfig.mDragMiddlePadding;
        this.mFloatingButtonW = this.mContext.getResources().getDimensionPixelSize(51119254);
        this.mFloatingButtonH = this.mContext.getResources().getDimensionPixelSize(51119253);
        this.mHandleNormalWidth = this.mContext.getResources().getDimensionPixelSize(51119258);
        this.mHandleNormalHeight = this.mContext.getResources().getDimensionPixelSize(51119257);
        this.mHandlePressedWidth = this.mContext.getResources().getDimensionPixelSize(51119260);
        this.mHandlePressedHeight = this.mContext.getResources().getDimensionPixelSize(51119259);
        this.mBubbleHeight = this.mContext.getResources().getDimensionPixelSize(51119250);
        this.mFreeformCaptionHeight = VivoMwUtils.IS_TABLET ? this.mContext.getResources().getDimensionPixelSize(51118687) : 0;
        this.mStatusBarHeight = this.mContext.getResources().getDimensionPixelSize(R.dimen.text_size_body_2_material);
    }

    private String genKeyForDisplay(String preKey) {
        return preKey + "_" + this.mDividerConfig.mDisplayName;
    }

    private void initDivider() {
        if (this.mDividerSurface == null || !this.mDividerSurface.isValid()) {
            this.mDividerSurface = createChildSurface();
        }
        this.mWWm = new MLDividerWindowManager(new Configuration(), this.mDividerSurface, new InputTransferToken());
        this.mViewHost = new SurfaceControlViewHost(this.mContext, ((DisplayManager) this.mContext.getSystemService(DisplayManager.class)).getDisplay(this.mDividerConfig.mDisplayId), this.mWWm, "MultiLandsDivider.initDivider");
        this.mDividerRoot = (ViewGroup) LayoutInflater.from(this.mContext).inflate(50528575, (ViewGroup) null);
        this.mDragBubbleTip = (BubbleTipsView) LayoutInflater.from(this.mContext).inflate(50528260, (ViewGroup) null);
        this.mDragBubbleTip.setHideBubbleRunnable(new Runnable() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda18
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$initDivider$1();
            }
        });
        this.mDragBubbleTip.setLayoutDirection(0);
        this.mDividerRoot.setLayoutDirection(this.mDividerConfig.mRtl ? 1 : 0);
        this.mDividerRoot.setSystemUiVisibility(1024);
        this.mDividerRoot.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda19
            @Override // android.view.View.OnLayoutChangeListener
            public final void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                this.f$0.lambda$initDivider$2(view, i, i2, i3, i4, i5, i6, i7, i8);
            }
        });
        this.mDividerLayout = (ViewGroup) this.mDividerRoot.findViewById(51183776);
        this.mDividerRegion = (ViewGroup) this.mDividerRoot.findViewById(51183778);
        this.mBlurLeft = (RelativeLayout) this.mDividerRoot.findViewById(51183659);
        this.mBlurRight = (RelativeLayout) this.mDividerRoot.findViewById(51183660);
        this.mDividerLine = (ImageView) this.mDividerRoot.findViewById(51183777);
        this.mAssoButton = (ImageView) this.mDividerRoot.findViewById(51183637);
        this.mDividerHandle = (ImageView) this.mDividerRoot.findViewById(51183797);
        this.mDividerHandleCore = (ImageView) this.mDividerRoot.findViewById(51183798);
        this.mNavOccupy = this.mDividerRoot.findViewById(51183905);
        this.mNavOccupy.setBackgroundColor(this.mDividerConfig.mNavOccupyColor);
        this.mDividerHandle.setOnTouchListener(this);
        this.mAssoButton.setOnClickListener(new View.OnClickListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda20
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initDivider$3(view);
            }
        });
        this.mBlurLeft.setVisibility(8);
        this.mBlurRight.setVisibility(8);
        this.mAssoButton.setVisibility(8);
        updateDividerLineAndNavOccupyHeight();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initDivider$1() {
        hideBubbleIfNeed(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initDivider$2(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
        if (left != oldLeft || top != oldTop || right != oldRight || bottom != oldBottom) {
            updateTouchRegion();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initDivider$3(View v) {
        setMlandsAssoState();
    }

    private void updateDividerLineAndNavOccupyHeight() {
        ViewGroup.LayoutParams lineParams = this.mDividerLine.getLayoutParams();
        lineParams.width = this.mDividerLineWidth;
        lineParams.height = getMaxLayoutHeightExceptNavOccupy();
        this.mDividerLine.setLayoutParams(lineParams);
        ViewGroup.LayoutParams navOccupyParams = this.mNavOccupy.getLayoutParams();
        navOccupyParams.height = getBottomNavOccupyHeight();
        this.mNavOccupy.setLayoutParams(navOccupyParams);
    }

    private void loadTipCount() {
        if (this.mTipShowCount > 1 && this.mBubbleShowCount > 0) {
            return;
        }
        List<String> keyList = Arrays.asList(genKeyForDisplay(TIP_SHOW_COUNT), genKeyForDisplay(BUBBLE_SHOW_COUNT));
        int[] tipCountMap = this.mTaskInfoManager.getTipCount(keyList);
        this.mTipShowCount = tipCountMap[0];
        this.mBubbleShowCount = tipCountMap[1];
    }

    private void initWaterSlideHelper() {
        this.mWaterSlideHelper = new WaterSlideAnimCallbackHelper(this.mContext, this.mDividerRoot, null, this.mFloatingButtonW, this.mFloatingButtonH);
        ((WaterSlideAnimCallbackHelper) ((WaterSlideAnimCallbackHelper) ((WaterSlideAnimCallbackHelper) ((WaterSlideAnimCallbackHelper) this.mWaterSlideHelper.addUpdateListener(new OnWaterSlideAnimUpdateListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda2
            @Override // com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimUpdateListener
            public final void onUpdate(int i, int i2, int i3) {
                this.f$0.lambda$initWaterSlideHelper$4(i, i2, i3);
            }
        })).addEndListener(new OnWaterSlideAnimEndListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda3
            @Override // com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimEndListener
            public final void onEnd(boolean z) {
                this.f$0.lambda$initWaterSlideHelper$5(z);
            }
        })).addCancelListener(new OnWaterSlideAnimCancelListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda4
            @Override // com.vivo.multilands.springkit.waterslide.listener.OnWaterSlideAnimCancelListener
            public final void onCancel() {
                this.f$0.lambda$initWaterSlideHelper$6();
            }
        })).setEdgeSize(0)).registerEdgeDragResistance();
        setWaterSlideScreenSize();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initWaterSlideHelper$4(int x, int y, int type) {
        updateFloatingButtonVerticalPos(y, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initWaterSlideHelper$5(boolean canceled) {
        updateFloatingButtonVerticalPos(this.mDividerLp.y, true);
        setAlphaForFloatButtonDelay();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initWaterSlideHelper$6() {
        updateFloatingButtonVerticalPos(this.mDividerLp.y, true);
        setAlphaForFloatButtonDelay();
    }

    private void setWaterSlideScreenSize() {
        if (this.mWaterSlideHelper != null) {
            this.mWaterSlideHelper.setScreenSize((isNormalScene() || isVerticalSplitScreenScene()) ? this.mDividerConfig.mLeftNavMargin : this.mDividerConfig.mTaskFrame.left, getFrameTop() + getYTopLimit(), this.mDividerConfig.mTaskFrame.right, (getMaxLayoutHeightExceptNavOccupy() - getFBRequiredMarginVertical()) + getFrameTop());
        }
    }

    private void handleMoveForDragFull(float x, float y) {
        VSlog.d(this.TAG, "onTouch @ACTION_MOVE, mDragDirection=" + this.mDragDirection);
        if (this.mDragDirection == 0) {
            calculateDragDirection(x, y);
        } else if (this.mDragDirection == 2) {
            maxAndMovingDividerForDragFull(x, y);
        } else if (this.mDragDirection == 1) {
            this.mWaterSlideHelper.touchListenerActionMove();
        }
    }

    private void calculateDragDirection(float newX, float newY) {
        AppFullscreenFloatingConfig config = getCurrentFloatingConfig();
        if (onLeftSide(config) && newX < this.mStartRawX) {
            this.mDragDirection = 1;
            return;
        }
        if (!onLeftSide(config) && newX > this.mStartRawX) {
            this.mDragDirection = 1;
            return;
        }
        float a = newY - this.mStartRawY;
        float b = newX - this.mStartRawX;
        if (b == 0.0f) {
            return;
        }
        boolean dragToFull = Math.atan((double) Math.abs(a / b)) <= Math.toRadians(70.0d);
        if (dragToFull) {
            this.mDragDirection = 2;
        } else {
            this.mDragDirection = 1;
        }
    }

    private void updateFloatingButtonVerticalPos(float vertical, boolean saveRatio) {
        AppFullscreenFloatingConfig config;
        float vertical2 = vertical;
        if (inDragFullFloatingState() && (config = getCurrentFloatingConfig()) != null) {
            switchLpToFloatingState(saveRatio, (int) vertical2);
            if (saveRatio) {
                boolean outOfTopLimit = vertical2 - ((float) getFrameTop()) < ((float) getYTopLimit());
                boolean outOfBottomLimit = vertical2 - ((float) getFrameTop()) > ((float) getYBottomLimit());
                if (outOfTopLimit) {
                    vertical2 = getYTopLimit();
                } else if (outOfBottomLimit) {
                    vertical2 = getYBottomLimit();
                }
                config.distanceRatio = ((vertical2 - getFrameTop()) + (this.mFloatingButtonH / 2.0f)) / this.mDividerConfig.mTaskFrame.height();
                VSlog.d(this.TAG, "updateFloatingButtonVerticalPos, config.distanceRatio=" + config.distanceRatio);
                boolean isHorizontal = this.mDividerConfig.mOrientation == 2;
                this.mCodeTracker.trackShowDragFullFB(this.mDividerConfig.mPackageName, isVirtualDevice(), onLeftSide(config), isHorizontal, config.distanceRatio, this.mDividerConfig.mScene);
            }
        }
    }

    private boolean isFloatButtonBelowInsets() {
        boolean outOfTopLimit = this.mDividerLp.y < getYTopLimit();
        boolean outOfBottomLimit = this.mDividerLp.y > getYBottomLimit();
        return outOfTopLimit || outOfBottomLimit;
    }

    private int getFBRequiredMarginVertical() {
        return (this.mDividerHeight - this.mFloatingButtonH) / 2;
    }

    private int getYTopLimit() {
        if (isNormalScene() || isVerticalSplitScreenTopTask()) {
            return isVirtualDevice() ? getFBRequiredMarginVertical() : this.mStatusBarHeight;
        }
        if (isFreeFormScene()) {
            return this.mFreeformCaptionHeight;
        }
        return getFBRequiredMarginVertical();
    }

    private int getYBottomLimit() {
        return (getMaxLayoutHeightExceptNavOccupy() - this.mFloatingButtonH) - getFBRequiredMarginVertical();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getCenterBtnTopMargin(int btnHeight) {
        return ((this.mDividerConfig.mTaskFrame.height() / 2) - (btnHeight / 2)) + getFrameTop();
    }

    private int getFrameTop() {
        if (isVerticalSplitScreenBottomTask()) {
            return 0;
        }
        return this.mDividerConfig.mTaskFrame.top;
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View v, MotionEvent event) {
        MotionEvent newEvent = event;
        boolean isSinglePointer = event.getPointerCount() <= 1;
        VSlog.d(this.TAG, "onTouch, isFreeFormScene=" + isFreeFormScene() + ", mOffsetPosInFrame: " + this.mDividerConfig.mOffsetPosInFrame + ", mScaleInFrame: " + this.mDividerConfig.mScaleInFrame);
        if (isFreeFormScene()) {
            newEvent = transformMotionEventForFreeForm(event, this.mDividerConfig.mOffsetPosInFrame.x, this.mDividerConfig.mOffsetPosInFrame.y, this.mDividerConfig.mScaleInFrame);
        }
        return onTouchInner(v, newEvent, isSinglePointer);
    }

    private static MotionEvent transformMotionEventForFreeForm(MotionEvent event, float xOffset, float yOffset, float scale) {
        MotionEvent.PointerProperties[] properties = {new MotionEvent.PointerProperties()};
        event.getPointerProperties(0, properties[0]);
        MotionEvent.PointerCoords[] coords = {new MotionEvent.PointerCoords()};
        float xInFull = (event.getRawX() - xOffset) / scale;
        coords[0].x = xInFull;
        float yInFull = (event.getRawY() - yOffset) / scale;
        coords[0].y = yInFull;
        MotionEvent transformed = MotionEvent.obtain(event.getDownTime(), event.getEventTime(), event.getAction(), 1, properties, coords, 0, 0, 1.0f, 1.0f, event.getDeviceId(), 0, event.getSource(), event.getDisplayId(), event.getFlags());
        VSlog.d("MultiLandscapeDivider", "transformMotionEventForFreeForm, oldX=" + event.getRawX() + ", oldY=" + event.getRawY() + ", newX=" + transformed.getRawX() + ", newY=" + transformed.getRawY());
        return transformed;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:22:0x0079  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private boolean onTouchInner(android.view.View r9, android.view.MotionEvent r10, boolean r11) {
        /*
            Method dump skipped, instructions count: 270
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.multilands.ui.VivoMultiLandscapeDivider.onTouchInner(android.view.View, android.view.MotionEvent, boolean):boolean");
    }

    private void initDividerLayoutParams() {
        VSlog.d(this.TAG, "set divider window params");
        this.mDividerLp = new WindowManager.LayoutParams();
        this.mDividerLp.flags |= 552;
        this.mDividerLp.type = VivoRILConstants.RIL_REQUEST_DIAL_WITH_SIP_URI;
        this.mDividerLp.setTitle("MultiLandscapeDivider_taskId_" + this.mDividerConfig.mTaskId + " ");
        this.mDividerLp.setTrustedOverlay();
        this.mDividerLp.format = -3;
    }

    void addDivider() {
        VSlog.i(this.TAG, "addDivider taskId: " + this.mDividerConfig.mTaskId + ", mDividerAdded: " + this.mDividerVisible + ", mShouldUpdateDivider: " + this.mShouldUpdateDivider + ", floatingKey " + this.mDividerConfig.mFloatingKey);
        if (this.mDividerVisible) {
            updateDividerIfVisible();
            return;
        }
        loadDimens();
        loadTipCount();
        initDivider();
        initWaterSlideHelper();
        initDividerLayoutParams();
        boolean result = updateSurfaceAndLayoutParams();
        if (result) {
            if (inDragFullFloatingState()) {
                switchUiToFloatingState(true);
            } else {
                switchUiToNormalDividerState(true);
            }
            this.mDividerRoot.setVisibility(0);
            this.mDividerHandle.setVisibility(hideHandleInVivoMultiTaskIfNeed() ? 8 : 0);
            this.mViewHost.setView(this.mDividerRoot, this.mDividerLp);
            unBlockDividerMotionEvent();
            this.mDividerVisible = true;
        }
    }

    private SurfaceControl createChildSurface() {
        Rect bounds = this.mDividerConfig.mTaskFrame;
        return new SurfaceControl.Builder().setParent(this.mDividerConfig.mTaskSurface).setName("MultiLandscapeDivider_taskId_" + this.mDividerConfig.mTaskId + " ").setHidden(false).setCallsite("MultiLandsDivider.createChildSurface").setBufferSize(bounds.width(), bounds.height()).build();
    }

    void removeDivider() {
        VSlog.i(this.TAG, "removeDivider mDividerAdded: " + this.mDividerVisible + ", taskId: " + this.mDividerConfig.mTaskId + ", caller = " + Debug.getCallers(3));
        if (!this.mDividerVisible) {
            return;
        }
        if (this.mViewHost != null) {
            this.mViewHost.release();
            this.mViewHost = null;
        }
        this.mDividerRoot = null;
        SurfaceControl.Transaction t = new SurfaceControl.Transaction();
        t.remove(this.mDividerSurface);
        t.apply();
        this.mDividerSurface = null;
        this.mDividerVisible = false;
        unBlockDividerMotionEvent();
        this.mDividerCallBack.setBubbleTipAttachedTask(false);
        releaseAnimation();
        this.mWaterSlideHelper = null;
    }

    private void releaseAnimation() {
        if (this.mHideBlurAnim != null && this.mHideBlurAnim.isRunning()) {
            this.mHideBlurAnim.cancel();
            this.mHideBlurAnim = null;
        }
        if (this.mFBClickFlingAnim != null && this.mFBClickFlingAnim.isRunning()) {
            this.mFBClickFlingAnim.cancel();
            this.mFBClickFlingAnim = null;
        }
        if (this.mDividerFlingAnim != null && this.mDividerFlingAnim.isRunning()) {
            this.mDividerFlingAnim.cancel();
            this.mDividerFlingAnim = null;
        }
        if (this.mDividerScaleAnim != null && this.mDividerScaleAnim.isRunning()) {
            this.mDividerScaleAnim.cancel();
            this.mDividerScaleAnim = null;
        }
        if (this.mDividerColorAnim != null && this.mDividerColorAnim.isRunning()) {
            this.mDividerColorAnim.cancel();
            this.mDividerColorAnim = null;
        }
        if (this.mDividerAnimatorSet != null && this.mDividerAnimatorSet.isRunning()) {
            this.mDividerAnimatorSet.cancel();
            this.mDividerAnimatorSet = null;
        }
    }

    private void updateDividerIfVisible() {
        int end;
        if (!this.mShouldUpdateDivider) {
            return;
        }
        VSlog.i(this.TAG, "updateDividerIfVisible, leftBounds=" + this.mDividerConfig.mLeftBounds);
        if (!inDragFullFloatingState()) {
            switchLpToNormalDividerState();
            switchUiToNormalDividerState(true);
        } else if (inDragFullFloatingState() && getCurrentFloatingConfig() != null) {
            AppFullscreenFloatingConfig config = getCurrentFloatingConfig();
            switchLpToFloatingState(true, getFloatingButtonY(config));
            switchUiToFloatingState(true);
            if (isFloatButtonBelowInsets()) {
                boolean outOfBottomLimit = this.mDividerLp.y > getYBottomLimit();
                if (outOfBottomLimit) {
                    end = getYBottomLimit();
                } else {
                    end = getYTopLimit();
                }
                updateFloatingButtonVerticalPos(end, true);
            }
            setWaterSlideScreenSize();
        }
        unBlockDividerMotionEvent();
        this.mShouldUpdateDivider = false;
        this.mDividerConfig.clearUpdateFlag();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean floatButtonSideChanged() {
        if (!inDragFullFloatingState()) {
            return false;
        }
        AppFullscreenFloatingConfig config = getCurrentFloatingConfig();
        RelativeLayout.LayoutParams handleParams = (RelativeLayout.LayoutParams) this.mDividerHandle.getLayoutParams();
        boolean isFloatingUIState = handleParams.width == this.mFloatingButtonW && handleParams.height == this.mFloatingButtonH;
        int newDividerX = onLeftSide(config) ? this.mDividerConfig.mLeftNavMargin + this.mDividerConfig.mTaskFrame.left : (this.mDividerConfig.mTaskFrame.width() - this.mFloatingButtonW) + this.mDividerConfig.mTaskFrame.left;
        return isFloatingUIState && this.mDividerLp.x != newDividerX;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateSurfaceAndLayoutParams() {
        VSlog.d(this.TAG, "updateSurfaceAndLayoutParams, dragfull=" + inDragFullFloatingState() + ", callers = " + Debug.getCallers(10));
        if (inDragFullFloatingState()) {
            AppFullscreenFloatingConfig config = getCurrentFloatingConfig();
            if (config != null) {
                switchLpToFloatingState(true, getFloatingButtonY(config));
                return true;
            }
            removeDivider();
            return false;
        }
        this.mDividerConfig.mLeftBounds.set(this.mTaskInfoManager.getLeftBounds());
        VSlog.d(this.TAG, "updateSurfaceAndLayoutParams, mLeftStackBounds=" + this.mDividerConfig.mLeftBounds);
        if (this.mDividerConfig.mLeftBounds.isEmpty()) {
            removeDivider();
            return false;
        }
        switchLpToNormalDividerState();
        return true;
    }

    private void maxAndMovingDividerForDragFull(float x, float y) {
        if (!inDragFullFloatingState()) {
            return;
        }
        VSlog.d(this.TAG, "maxAndMovingDividerForDragFull, mMoving=" + this.mMoving);
        if (!this.mMoving) {
            switchLpToFullScreenBlurState();
            initFakeFloatButton();
            switchUiToFullScreenBlurState(false);
            scaleDividerHandle(true, false);
            initHandleMoveOffset((int) x, onLeftSide(getCurrentFloatingConfig()));
        }
        this.mMax = true;
        this.mMoving = true;
        this.mTouchPointX = x;
        adjustViewLayout((int) x);
        showDragFullBlackBlurIfNeed(x);
    }

    private void initFakeFloatButton() {
        if (this.mFakeFloatButton != null && this.mFakeFloatButton.getParent() != null) {
            ((ViewGroup) this.mFakeFloatButton.getParent()).removeView(this.mFakeFloatButton);
        }
        if (this.mFakeFloatButton == null) {
            this.mFakeFloatButton = new ImageView(this.mContext);
            this.mFakeFloatButton.setNightMode(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deInitFakeFloatButton() {
        if (this.mFakeFloatButton != null && this.mFakeFloatButton.getParent() != null) {
            ((ViewGroup) this.mFakeFloatButton.getParent()).removeView(this.mFakeFloatButton);
        }
        this.mFakeFloatButton = null;
    }

    private void initHandleMoveOffset(int x, boolean onLeftSide) {
        if (onLeftSide) {
            this.mHandleMoveOffset = Math.max(x - this.mDividerConfig.mTaskFrame.left, 0);
        } else {
            this.mHandleMoveOffset = Math.max((this.mDividerConfig.mTaskFrame.right - this.mDividerConfig.mLeftNavMargin) - x, 0);
        }
        this.mCurrentMoveOffset = this.mHandleMoveOffset;
    }

    private void maxDivider() {
        VSlog.d(this.TAG, "maxDivider max: " + this.mMax);
        if (this.mMax) {
            return;
        }
        this.mHandler.removeMessages(7);
        this.mMax = true;
        switchUiToFullScreenBlurState(true);
        this.mDividerConfig.mLeftBounds.set(this.mTaskInfoManager.getLeftBounds());
        int dividerMiddlePosX = this.mDividerConfig.mLeftBounds.right + getFormattedHalfValue(this.mDividerLineWidth);
        adjustViewLayout(dividerMiddlePosX);
        switchLpToFullScreenBlurState();
        scaleDividerHandle(true, true);
        this.mDividerLayout.setVisibility(0);
        loadTipCount();
        this.mMoving = false;
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.vivo.multilands.ui.VivoMultiLandscapeDivider$2] */
    private void startBlurBackground() {
        new Thread() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.2
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                setName("MultiLandsBlur");
                synchronized (VivoMultiLandscapeDivider.this.mBlurLock) {
                    VSlog.d(VivoMultiLandscapeDivider.this.TAG, "startBlurBackground, blur started");
                    if (VivoMultiLandscapeDivider.this.mPrimarySnapshot != null) {
                        VivoMwCommonUtils.blurBitmap(VivoMultiLandscapeDivider.this.mContext, VivoMultiLandscapeDivider.this.mPrimarySnapshot, VivoMultiLandscapeDivider.SCREENSHOT_BLUR_BLUR_RADIUS);
                    }
                    if (VivoMultiLandscapeDivider.this.mSecondarySnapshot != null) {
                        VivoMwCommonUtils.blurBitmap(VivoMultiLandscapeDivider.this.mContext, VivoMultiLandscapeDivider.this.mSecondarySnapshot, VivoMultiLandscapeDivider.SCREENSHOT_BLUR_BLUR_RADIUS);
                    }
                    VSlog.d(VivoMultiLandscapeDivider.this.TAG, "startBlurBackground, blur finished");
                }
                VivoMultiLandscapeDivider.this.mHandler.sendEmptyMessage(2);
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setLeftRightBlurBackground() {
        if (this.mDividerConfig.mIsSupportDragToFull) {
            addDragFullBlackBlur();
        } else {
            addDragFullTip();
        }
    }

    private void adjustViewLayout(int dividerMiddlePosX) {
        int targetParamsWidth;
        int leftZoneRightX = dividerMiddlePosX - getFormattedHalfValue(this.mDividerLineWidth);
        if (this.mDividerConfig.mRtl) {
            targetParamsWidth = Math.max((this.mDividerConfig.mTaskFrame.right - leftZoneRightX) - this.mDividerLineWidth, 0);
        } else {
            targetParamsWidth = Math.max((leftZoneRightX - this.mDividerConfig.mLeftBounds.left) - this.mDividerConfig.mLeftNavMargin, 0);
        }
        int marginStart = getHandleMarginStart(dividerMiddlePosX, targetParamsWidth);
        int targetParamsWidth2 = Math.max(((this.mDividerWidth / 2) + marginStart) - getFormattedHalfValue(this.mDividerLineWidth), 0);
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) this.mBlurLeft.getLayoutParams();
        params.height = this.mDividerLp.height;
        params.width = targetParamsWidth2;
        this.mBlurLeft.setLayoutParams(params);
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.mDividerHandle.getLayoutParams();
        setHandleMargin(layoutParams, marginStart, layoutParams.topMargin);
        this.mDividerHandle.setLayoutParams(layoutParams);
        this.mDividerHandleCore.setLayoutParams(layoutParams);
        if (targetParamsWidth2 != 0) {
            if (this.mDividerLine.getVisibility() == 8) {
                this.mDividerLine.setVisibility(0);
            }
        } else if (this.mDividerLine.getVisibility() == 0) {
            this.mDividerLine.setVisibility(8);
        }
        if (this.mAssoButton.getVisibility() == 0) {
            RelativeLayout.LayoutParams assoBtnParams = (RelativeLayout.LayoutParams) this.mAssoButton.getLayoutParams();
            setAssoBtnMargin(assoBtnParams, marginStart - getHandleNormalMarginStart());
            this.mAssoButton.setLayoutParams(assoBtnParams);
        }
        VSlog.d(this.TAG, "adjustViewLayout, leftZoneRightX=" + leftZoneRightX + ", params.width=" + params.width + ", divider line=" + this.mDividerLineWidth + ", marginStart=" + marginStart + ", mBlurLeft v=" + this.mBlurLeft.getVisibility() + ", mBlurLeft alpla=" + this.mBlurLeft.getAlpha() + ", params.height=" + params.height);
    }

    private int getHandleMarginStart(int dividerMiddlePosX, int targetParamsWidth) {
        boolean inLeftSpeedUpRegion;
        boolean inRightSpeedUpRegion;
        int handleOffset;
        int marginStart = (getFormattedHalfValue(this.mDividerLineWidth) + targetParamsWidth) - (this.mDividerWidth / 2);
        boolean inSecondarySide = true;
        if (this.mDividerConfig.mRtl) {
            inLeftSpeedUpRegion = getFormattedHalfValue(this.mDividerLineWidth) + targetParamsWidth > (this.mDividerConfig.mTaskFrame.width() - this.mDividerConfig.mLeftNavMargin) - this.mSpeedUpRegionWidth;
            inRightSpeedUpRegion = getFormattedHalfValue(this.mDividerLineWidth) + targetParamsWidth < this.mSpeedUpRegionWidth;
        } else {
            inLeftSpeedUpRegion = getFormattedHalfValue(this.mDividerLineWidth) + targetParamsWidth < this.mSpeedUpRegionWidth;
            inRightSpeedUpRegion = getFormattedHalfValue(this.mDividerLineWidth) + targetParamsWidth > (this.mDividerConfig.mTaskFrame.width() - this.mDividerConfig.mLeftNavMargin) - this.mSpeedUpRegionWidth;
        }
        this.mCurrentMoveOffset = Math.max(this.mCurrentMoveOffset - (this.mHandleMoveOffset / 10), 0);
        if (inLeftSpeedUpRegion) {
            handleOffset = (((int) Math.pow((((dividerMiddlePosX - this.mDividerConfig.mTaskFrame.left) - this.mDividerConfig.mLeftNavMargin) - this.mCurrentMoveOffset) - this.mSpeedUpRegionWidth, 2.0d)) * 6) / this.mSpeedUpRegionWidth;
        } else if (inRightSpeedUpRegion) {
            handleOffset = (((int) Math.pow((((dividerMiddlePosX - this.mDividerConfig.mTaskFrame.left) - this.mDividerConfig.mLeftNavMargin) + this.mCurrentMoveOffset) - ((this.mDividerConfig.mTaskFrame.width() - this.mDividerConfig.mLeftNavMargin) - this.mSpeedUpRegionWidth), 2.0d)) * 6) / this.mSpeedUpRegionWidth;
        } else {
            handleOffset = this.mCurrentMoveOffset;
        }
        boolean inPrimarySide = (inLeftSpeedUpRegion && !this.mDividerConfig.mRtl) || (inRightSpeedUpRegion && this.mDividerConfig.mRtl);
        if ((!inLeftSpeedUpRegion || !this.mDividerConfig.mRtl) && (!inRightSpeedUpRegion || this.mDividerConfig.mRtl)) {
            inSecondarySide = false;
        }
        if (!inPrimarySide && !inSecondarySide) {
            if (inDragFullFloatingState()) {
                AppFullscreenFloatingConfig config = getCurrentFloatingConfig();
                if ((this.mDividerConfig.mRtl && !onLeftSide(config)) || (!this.mDividerConfig.mRtl && onLeftSide(config))) {
                    return marginStart - handleOffset;
                }
                return marginStart + handleOffset;
            }
            return marginStart;
        }
        if (inPrimarySide) {
            return marginStart - handleOffset;
        }
        return marginStart + handleOffset;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setHandleMargin(RelativeLayout.LayoutParams handleLayoutParams, int top) {
        handleLayoutParams.setMarginsRelative(handleLayoutParams.getMarginStart(), top, -this.mDividerWidth, 0);
    }

    private void setHandleMargin(RelativeLayout.LayoutParams handleLayoutParams, int start, int top) {
        handleLayoutParams.setMarginsRelative(start, top, -this.mDividerWidth, 0);
    }

    private void setAssoBtnMargin(RelativeLayout.LayoutParams assoBtnLayoutParams, int start) {
        assoBtnLayoutParams.setMarginsRelative(start, 0, -this.mAssoButtonWidth, 0);
    }

    private void adjustBoundsForNavigation(Rect source) {
        if ((isNormalScene() || isVerticalSplitScreenScene()) && this.mDividerConfig.mIsNavVisible && this.mDividerConfig.mNavPos == 1) {
            source.inset(this.mDividerConfig.mLeftNavMargin, 0, 0, 0);
        }
    }

    private void addDragFullTip() {
        if (this.mTipShowCount > 1) {
            return;
        }
        removeDragFullTip();
        this.mDragTipLeft = new TextView(this.mContext);
        this.mDragTipLeft.setText(this.mContext.getString(51250272));
        this.mDragTipLeft.setTextColor(this.mContext.getColor(50856395));
        this.mDragTipLeft.setTextSize(0, this.mContext.getResources().getDimensionPixelSize(51119252));
        this.mDragTipLeft.setGravity(17);
        this.mDragTipLeft.setVisibility(8);
        RelativeLayout.LayoutParams tipLeftParams = new RelativeLayout.LayoutParams(-2, -2);
        tipLeftParams.addRule(13, -1);
        this.mBlurLeft.addView(this.mDragTipLeft, tipLeftParams);
        this.mDragTipRight = new TextView(this.mContext);
        this.mDragTipRight.setText(this.mContext.getString(51250272));
        this.mDragTipRight.setTextColor(this.mContext.getColor(50856395));
        this.mDragTipRight.setTextSize(0, this.mContext.getResources().getDimensionPixelSize(51119252));
        this.mDragTipRight.setGravity(17);
        this.mDragTipRight.setVisibility(8);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(-2, -2);
        params.addRule(13, -1);
        this.mBlurRight.addView(this.mDragTipRight, params);
    }

    private void removeDragFullTip() {
        if (this.mDragTipLeft != null && this.mDragTipLeft.getParent() != null) {
            ((ViewGroup) this.mDragTipLeft.getParent()).removeView(this.mDragTipLeft);
        }
        if (this.mDragTipRight != null && this.mDragTipRight.getParent() != null) {
            ((ViewGroup) this.mDragTipRight.getParent()).removeView(this.mDragTipRight);
        }
        this.mDragTipLeft = null;
        this.mDragTipRight = null;
    }

    private void addDragFullBlackBlur() {
        if (this.mDragBlackBlurLeft != null && this.mDragBlackBlurLeft.getParent() != null) {
            ((ViewGroup) this.mDragBlackBlurLeft.getParent()).removeView(this.mDragBlackBlurLeft);
        }
        this.mDragBlackBlurLeft = new View(this.mContext);
        this.mDragBlackBlurLeft.setBackgroundColor(-16777216);
        this.mDragBlackBlurLeft.setVisibility(8);
        this.mDragBlackBlurLeft.setAlpha(0.0f);
        RelativeLayout.LayoutParams dragBlackBlurLeftParams = new RelativeLayout.LayoutParams(-1, -1);
        dragBlackBlurLeftParams.addRule(13, -1);
        this.mBlurLeft.addView(this.mDragBlackBlurLeft, dragBlackBlurLeftParams);
        if (this.mDragBlackBlurRight != null && this.mDragBlackBlurRight.getParent() != null) {
            ((ViewGroup) this.mDragBlackBlurRight.getParent()).removeView(this.mDragBlackBlurRight);
        }
        this.mDragBlackBlurRight = new View(this.mContext);
        this.mDragBlackBlurRight.setBackgroundColor(-16777216);
        this.mDragBlackBlurRight.setVisibility(8);
        this.mDragBlackBlurRight.setAlpha(0.0f);
        RelativeLayout.LayoutParams dragBlackBlurRightParams = new RelativeLayout.LayoutParams(-1, -1);
        dragBlackBlurRightParams.addRule(13, -1);
        this.mBlurRight.addView(this.mDragBlackBlurRight, dragBlackBlurRightParams);
    }

    private void moveDivider(float x, float y) {
        if (!this.mMax) {
            return;
        }
        if (this.mBlurLeft.getVisibility() != 0 && this.mBlurRight.getVisibility() != 0) {
            return;
        }
        if (Math.abs(x - this.mStartRawX) > this.mTouchSlop) {
            this.mReachTouchSlop = true;
        }
        showDragTipIfNeed(x);
        if (this.mReachTouchSlop) {
            VSlog.d(this.TAG, "moveDivider.");
            float x2 = getReboundSlowPosIfNeeded(x);
            this.mTouchPointX = x2;
            this.mMoving = true;
            adjustViewLayout((int) x2);
            showDragFullBlackBlurIfNeed(x2);
        }
    }

    public void updateDividerDragFullKey(String floatingKey) {
        this.mDividerConfig.mFloatingKey = floatingKey;
    }

    public void updateScaledRatioInFrame(float scaleRatio) {
        VSlog.d(this.TAG, "updateScaledRatioInFrame scaleRatio: " + scaleRatio);
        this.mDividerConfig.mScaleInFrame = scaleRatio;
    }

    public void updateOffsetPosInFrame(Point offsetPos) {
        VSlog.d(this.TAG, "updateOffsetPosInFrame offsetPos: " + offsetPos);
        if (offsetPos == null) {
            this.mDividerConfig.mOffsetPosInFrame.x = 0;
            this.mDividerConfig.mOffsetPosInFrame.y = 0;
        } else {
            this.mDividerConfig.mOffsetPosInFrame.set(offsetPos);
        }
    }

    public boolean inDragFullFloatingState() {
        return !TextUtils.isEmpty(this.mDividerConfig.mFloatingKey);
    }

    private boolean isNormalScene() {
        return this.mDividerConfig.mScene == MultiLandsTaskScene.SCENE_NORMAL;
    }

    private boolean isVivoMultiTaskScene() {
        return this.mDividerConfig.mScene == MultiLandsTaskScene.SCENE_VIVO_MULTI_TASK;
    }

    private boolean isFreeFormScene() {
        return this.mDividerConfig.mScene == MultiLandsTaskScene.SCENE_FREE_FORM;
    }

    private boolean isVerticalSplitScreenScene() {
        return this.mDividerConfig.mScene == MultiLandsTaskScene.SCENE_VERTICAL_SPLIT_SCREEN;
    }

    private boolean isVerticalSplitScreenTopTask() {
        return isVerticalSplitScreenScene() && this.mDividerConfig.mSplitTaskPosition == DividerConfiguration.SplitTaskPosition.POS_TOP;
    }

    private boolean isVerticalSplitScreenBottomTask() {
        return isVerticalSplitScreenScene() && this.mDividerConfig.mSplitTaskPosition == DividerConfiguration.SplitTaskPosition.POS_BOTTOM;
    }

    private AppFullscreenFloatingConfig getCurrentFloatingConfig() {
        if (!inDragFullFloatingState()) {
            throw new IllegalArgumentException("Call inDragFullFloatingState first!");
        }
        return this.mTaskInfoManager.getCurrentFloatingConfig(this.mDividerConfig.mFloatingKey);
    }

    private boolean onLeftSide(AppFullscreenFloatingConfig config) {
        return this.mDividerConfig.mRtl ? config.isPrimaryMax : !config.isPrimaryMax;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isReachFullScreenBoundary(float x) {
        boolean zIsInPadMode = isInPadMode();
        float f = PAD_MODE_FULLSCREEN_THRESHOLD;
        if (x >= getLeftRestrictPos(zIsInPadMode ? 0.15f : 0.2f)) {
            if (!isInPadMode()) {
                f = 0.2f;
            }
            if (x <= getRightRestrictPos(f)) {
                return false;
            }
        }
        return true;
    }

    private boolean isReachFullScreenBoundaryLeft(float x) {
        return x < getLeftRestrictPos(isInPadMode() ? PAD_MODE_FULLSCREEN_THRESHOLD : FULLSCREEN_THRESHOLD);
    }

    public boolean isMoving() {
        return this.mMoving;
    }

    private float getReboundSlowPosIfNeeded(float x) {
        boolean needSlow = outReboundZone(x) && !this.mDividerConfig.mIsSupportDragToFull;
        if (needSlow) {
            float resizeMinL = getLeftRestrictPos(getMinResizeRatio());
            float resizeMaxL = getRightRestrictPos(getMinResizeRatio());
            if (x < resizeMinL) {
                return x + (((resizeMinL - x) / 3.0f) * 2.0f);
            }
            if (x > resizeMaxL) {
                return x - (((x - resizeMaxL) / 3.0f) * 2.0f);
            }
            return x;
        }
        return x;
    }

    private boolean outReboundZone(float x) {
        return x < getLeftRestrictPos(getMinResizeRatio()) || x > getRightRestrictPos(getMinResizeRatio());
    }

    private boolean isInSupportDragZone(float x) {
        if (this.mDividerConfig.mIsSupportDragToFull) {
            return true;
        }
        float x2 = getReboundSlowPosIfNeeded(x);
        float minBlurRatio = getMinBlurRatio();
        float min = getLeftRestrictPos(minBlurRatio);
        float max = getRightRestrictPos(minBlurRatio);
        return x2 >= min && x2 <= max;
    }

    private float getContentWidth() {
        if (isNormalScene()) {
            return Math.max((this.mDividerConfig.mTaskFrame.width() - this.mDividerConfig.mLeftPadding) - this.mDividerConfig.mRightPadding, 0);
        }
        return this.mDividerConfig.mTaskFrame.width();
    }

    private float getLeftRestrictPos(float restrictRatio) {
        if (isNormalScene()) {
            return this.mDividerConfig.mLeftPadding + (getContentWidth() * restrictRatio);
        }
        return this.mDividerConfig.mTaskFrame.left + (getContentWidth() * restrictRatio);
    }

    private float getRightRestrictPos(float restrictRatio) {
        if (isNormalScene()) {
            return (this.mDividerConfig.mTaskFrame.right - this.mDividerConfig.mRightPadding) - (getContentWidth() * restrictRatio);
        }
        return this.mDividerConfig.mTaskFrame.right - (getContentWidth() * restrictRatio);
    }

    private float getMinBlurRatio() {
        if (isInPadMode()) {
            return MIN_BLUR_RATIO_FREE_PAD;
        }
        return 0.3f;
    }

    private float getMinResizeRatio() {
        if (isInPadMode()) {
            return 0.3f;
        }
        return MIN_RESIZE_RATIO;
    }

    private void handleTouchUp() {
        long curTime = System.currentTimeMillis();
        if (this.mTouchDownTime != 0 && curTime - this.mTouchDownTime < 500 && this.mDragDirection == 0 && inDragFullFloatingState() && getCurrentFloatingConfig() != null) {
            performFloatButtonClick();
        } else if (!this.mMax && inDragFullFloatingState()) {
            this.mWaterSlideHelper.touchListenerActionUp();
        } else {
            minDivider();
        }
    }

    private void minDivider() {
        VSlog.d(this.TAG, "minDivider max: " + this.mMax);
        if (!this.mMax) {
            return;
        }
        this.mMax = false;
        blockDividerMotionEvent();
        VSlog.d(this.TAG, "minDivider mMoving: " + this.mMoving);
        if (this.mMoving) {
            this.mMoving = false;
            stopFreeMovingDivider();
        } else {
            hideBlurView(0);
        }
        scaleDividerHandle(false, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideBlurView(final int type) {
        if (!this.mDividerVisible || !hasBlur() || (this.mHideBlurAnim != null && this.mHideBlurAnim.isRunning())) {
            VSlog.d(this.TAG, "hideBlurView return, mDividerVisible: " + this.mDividerVisible + ", hasBlur: " + hasBlur() + ", anim is Running: " + (this.mHideBlurAnim != null && this.mHideBlurAnim.isRunning()));
            return;
        }
        this.mHideBlurAnim = ValueAnimator.ofFloat(1.0f, 0.0f);
        this.mHideBlurAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda8
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$hideBlurView$7(valueAnimator);
            }
        });
        this.mHideBlurAnim.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                super.onAnimationStart(animation);
                VSlog.d(VivoMultiLandscapeDivider.this.TAG, "HideBlurAnim, mTouchPointX=" + VivoMultiLandscapeDivider.this.mTouchPointX + ", mFloatButtonClicked=" + VivoMultiLandscapeDivider.this.mFloatButtonClicked);
                if (!VivoMultiLandscapeDivider.this.isReachFullScreenBoundary(VivoMultiLandscapeDivider.this.mTouchPointX) || VivoMultiLandscapeDivider.this.mFloatButtonClicked) {
                    VivoMultiLandscapeDivider.this.flingDividerHandle();
                }
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                VSlog.d(VivoMultiLandscapeDivider.this.TAG, "onAnimationEnd, blur end ---- ");
                boolean result = VivoMultiLandscapeDivider.this.mDividerVisible ? VivoMultiLandscapeDivider.this.updateSurfaceAndLayoutParams() : false;
                if (result) {
                    if (VivoMultiLandscapeDivider.this.inDragFullFloatingState()) {
                        VivoMultiLandscapeDivider.this.switchUiToFloatingState(false);
                        VivoMultiLandscapeDivider.this.translateFloatButton(true);
                    } else {
                        int start = (int) VivoMultiLandscapeDivider.this.mDividerHandle.getY();
                        int end = VivoMultiLandscapeDivider.this.getCenterBtnTopMargin(VivoMultiLandscapeDivider.this.mDividerHeight);
                        boolean centerAlready = start == end;
                        VivoMultiLandscapeDivider.this.switchUiToNormalDividerState(centerAlready);
                        VivoMultiLandscapeDivider.this.unBlockDividerMotionEvent();
                    }
                } else {
                    VivoMultiLandscapeDivider.this.unBlockDividerMotionEvent();
                }
                synchronized (VivoMultiLandscapeDivider.this.mBlurLock) {
                    VivoMultiLandscapeDivider.this.recycleBitmap(VivoMultiLandscapeDivider.this.mPrimarySnapshot);
                    VivoMultiLandscapeDivider.this.recycleBitmap(VivoMultiLandscapeDivider.this.mSecondarySnapshot);
                    VivoMultiLandscapeDivider.this.mPrimarySnapshot = null;
                    VivoMultiLandscapeDivider.this.mSecondarySnapshot = null;
                }
                VivoMultiLandscapeDivider.this.mHideBlurAnim = null;
                VivoMultiLandscapeDivider.this.mFloatButtonClicked = false;
                VSlog.d(VivoMultiLandscapeDivider.this.TAG, "hideBlurView finished: " + (type == 1 ? "time out" : "windows all drawn"));
            }
        });
        this.mHideBlurAnim.setDuration(250L);
        this.mHideBlurAnim.setInterpolator(new PathInterpolator(MIN_RESIZE_RATIO, 0.0f, 0.6f, 1.0f));
        this.mHideBlurAnim.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$hideBlurView$7(ValueAnimator animator) {
        float value = ((Float) animator.getAnimatedValue()).floatValue();
        this.mBlurLeft.setAlpha(value);
        this.mBlurRight.setAlpha(value);
        if (isReachFullScreenBoundary(this.mTouchPointX) && !this.mFloatButtonClicked) {
            this.mNavOccupy.setAlpha(value);
        }
    }

    private int getMaxLayoutHeightExceptNavOccupy() {
        Rect displayRect = new Rect(this.mDividerConfig.mTaskFrame);
        if (this.mDividerConfig.mIsNavVisible) {
            if (this.mDividerConfig.mNavPos == 4) {
                if (isNormalScene() || isVerticalSplitScreenBottomTask()) {
                    displayRect.inset(0, 0, 0, this.mDividerConfig.mNavHeight);
                } else {
                    displayRect.inset(0, 0, 0, 0);
                }
            }
        } else if (this.mDividerConfig.mNavHeight > 0) {
            if (isNormalScene() || isVerticalSplitScreenBottomTask()) {
                displayRect.inset(0, 0, 0, this.mDividerConfig.mNavHeight);
            } else {
                displayRect.inset(0, 0, 0, 0);
            }
        }
        return displayRect.height();
    }

    private int getBottomNavOccupyHeight() {
        return this.mDividerConfig.mTaskFrame.height() - getMaxLayoutHeightExceptNavOccupy();
    }

    private int getFloatingButtonY(AppFullscreenFloatingConfig config) {
        if (config.distanceRatio <= 0.0f || config.distanceRatio >= 1.0f) {
            return getCenterBtnTopMargin(this.mFloatingButtonH);
        }
        return (((int) (this.mDividerConfig.mTaskFrame.height() * config.distanceRatio)) - (this.mFloatingButtonH / 2)) + getFrameTop();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchUiToNormalDividerState(boolean centerDividerHandle) {
        switchUiToSpecState(1, true, false, centerDividerHandle);
    }

    private void switchUiToFullScreenBlurState(boolean blurTwoSide) {
        switchUiToSpecState(2, false, blurTwoSide, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchUiToFloatingState(boolean ignoreVisible) {
        switchUiToSpecState(3, ignoreVisible, false, false);
    }

    private void switchUiToSpecState(int uiState, boolean ignoreVisible, boolean blurTwoSide, boolean centerDividerHandle) {
        float oldY;
        if (!this.mDividerVisible && !ignoreVisible) {
            return;
        }
        VSlog.d(this.TAG, "switchUiToSpecState, ignoreVisible=" + ignoreVisible + ", uiState=" + uiState + ", handlev=" + this.mDividerHandle.getVisibility() + ", layout v=" + this.mDividerLayout.getVisibility() + ", inDragFullFloatingState=" + inDragFullFloatingState() + ", handlex=" + this.mDividerHandle.getX() + ", hadnley=" + this.mDividerHandle.getY());
        if (uiState == 3 && inDragFullFloatingState()) {
            this.mBlurLeft.setVisibility(8);
            this.mBlurRight.setVisibility(8);
            this.mDividerRegion.setVisibility(8);
            this.mDividerLine.setVisibility(8);
            this.mDividerHandleCore.setVisibility(8);
            this.mAssoButton.setVisibility(8);
            this.mDividerHandle.setVisibility(0);
            this.mNavOccupy.setVisibility(8);
            this.mBlurLeft.removeAllViews();
            this.mBlurRight.removeAllViews();
            removeDragFullTip();
            RelativeLayout.LayoutParams handleParams = (RelativeLayout.LayoutParams) this.mDividerHandle.getLayoutParams();
            handleParams.width = this.mFloatingButtonW;
            handleParams.height = this.mFloatingButtonH;
            handleParams.setMarginsRelative(0, 0, 0, 0);
            this.mDividerHandle.setLayoutParams(handleParams);
            hideBubbleIfNeed(false);
            AppFullscreenFloatingConfig config = getCurrentFloatingConfig();
            this.mDividerHandle.setImageResource(getFloatButtonImgId(onLeftSide(config)));
            this.mDividerHandle.clearColorFilter();
            this.mDividerHandle.setPaddingRelative(0, 0, 0, 0);
            if ((1 & this.mDividerConfig.mUpdateFlag) == 0) {
                this.mDividerHandle.setAlpha(1.0f);
                setAlphaForFloatButtonDelay();
                return;
            }
            return;
        }
        if (uiState == 2) {
            this.mDividerCallBack.hideSoftInputMethod();
            if (blurTwoSide) {
                Bitmap[] bitmaps = this.mTaskInfoManager.getMultiLandsScreenshots(0.1f);
                this.mPrimarySnapshot = bitmaps[0];
                this.mSecondarySnapshot = bitmaps[1];
            } else {
                Bitmap bitmap = this.mTaskInfoManager.getDragFullScreenshots(0.1f);
                this.mPrimarySnapshot = bitmap;
                this.mSecondarySnapshot = bitmap;
            }
            fillBlurBackground();
            this.mDividerLayout.setVisibility(4);
            startBlurBackground();
            this.mDividerRegion.setVisibility(0);
            this.mDividerLine.setVisibility(0);
            this.mDividerHandleCore.setVisibility(0);
            updateDividerLineAndNavOccupyHeight();
            updateAssoBtnImgIfNeed();
            showNavOccupy();
            fakeFloatButtonForAnim();
            if (inDragFullFloatingState()) {
                oldY = getFloatingButtonY(getCurrentFloatingConfig()) - getFBRequiredMarginVertical();
            } else {
                oldY = this.mDividerHandle.getY();
            }
            VSlog.d(this.TAG, "switchUiToFullScreenBlurState, oldY=" + oldY);
            RelativeLayout.LayoutParams handleParams2 = (RelativeLayout.LayoutParams) this.mDividerHandle.getLayoutParams();
            handleParams2.width = this.mDividerWidth;
            handleParams2.height = this.mDividerHeight;
            setHandleMargin(handleParams2, (int) oldY);
            this.mDividerHandle.setLayoutParams(handleParams2);
            hideBubbleIfNeed(this.mDividerConfig.mIsSupportDragToFull);
            this.mDividerHandle.setImageResource(50465929);
            switchUiForNight();
            this.mDividerHandle.setPaddingRelative(0, dp2px(20), 0, dp2px(20));
            this.mDividerHandle.setAlpha(1.0f);
            cancelAlphaForFloatButton(false);
            this.mHandler.post(new Runnable() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda12
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$switchUiToSpecState$8();
                }
            });
            return;
        }
        this.mBlurLeft.setVisibility(8);
        this.mBlurRight.setVisibility(8);
        this.mNavOccupy.setVisibility(8);
        updateAssoBtnImgIfNeed();
        this.mBlurLeft.setBackground(null);
        this.mBlurRight.setBackground(null);
        this.mBlurLeft.removeAllViews();
        this.mBlurRight.removeAllViews();
        removeDragFullTip();
        this.mDividerRegion.setVisibility(0);
        this.mDividerLine.setVisibility(0);
        int visibility = hideHandleInVivoMultiTaskIfNeed() ? 8 : 0;
        this.mDividerHandle.setVisibility(visibility);
        this.mDividerHandleCore.setVisibility(visibility);
        updateDividerLineAndNavOccupyHeight();
        RelativeLayout.LayoutParams handleParams3 = (RelativeLayout.LayoutParams) this.mDividerHandle.getLayoutParams();
        handleParams3.width = this.mDividerWidth;
        handleParams3.height = this.mDividerHeight;
        if (centerDividerHandle) {
            handleParams3.setMarginsRelative(0, getCenterBtnTopMargin(this.mDividerHeight), 0, 0);
        }
        handleParams3.setMarginStart((shouldShowBubble() && this.mDividerConfig.mRtl) ? ((this.mDividerConfig.mTaskFrame.right - this.mDividerLp.x) - getHandleNormalMarginStart()) - this.mDividerWidth : getHandleNormalMarginStart());
        this.mDividerHandle.setLayoutParams(handleParams3);
        if (this.mAssoButton.getVisibility() == 0) {
            RelativeLayout.LayoutParams assoBtnParams = (RelativeLayout.LayoutParams) this.mAssoButton.getLayoutParams();
            assoBtnParams.setMarginStart(0);
            this.mAssoButton.setLayoutParams(assoBtnParams);
        }
        if (shouldShowBubble()) {
            if ((2 & this.mDividerConfig.mUpdateFlag) != 0) {
                updateBubbleMargin();
            } else {
                showBubble();
            }
        } else {
            hideBubbleIfNeed(false);
        }
        switchUiForNight();
        this.mDividerHandle.setImageResource(50465929);
        this.mDividerHandle.setPaddingRelative(0, dp2px(20), 0, dp2px(20));
        this.mDividerHandle.setAlpha(1.0f);
        cancelAlphaForFloatButton(false);
        VSlog.d(this.TAG, "switchUiToNormalDividerState,, handle vis=" + this.mDividerHandle.getVisibility() + ", handle parent=" + this.mDividerHandle.getParent() + ", handle x=" + this.mDividerHandle.getX() + ", dp2px 20=" + dp2px(20) + ", width=" + this.mDividerWidth + ", height=" + this.mDividerHeight);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$switchUiToSpecState$8() {
        if (this.mDividerVisible) {
            this.mDividerLayout.setVisibility(0);
        }
    }

    private void switchLpToNormalDividerState() {
        switchLpToSpecState(1, true, 0);
    }

    private void switchLpToFullScreenBlurState() {
        switchLpToSpecState(2, true, 0);
    }

    private void switchLpToFloatingState(boolean setGestureExclusionRegion, int floatingY) {
        switchLpToSpecState(3, setGestureExclusionRegion, floatingY);
    }

    private void switchLpToSpecState(int layoutParamsState, boolean setGestureExclusionRegion, int floatingY) {
        int x;
        int y;
        int width;
        int height;
        SurfaceControl.Transaction t = new SurfaceControl.Transaction();
        Rect sideGestureExcludeRegion = new Rect();
        if (layoutParamsState == 3) {
            AppFullscreenFloatingConfig config = getCurrentFloatingConfig();
            x = onLeftSide(config) ? this.mDividerConfig.mLeftNavMargin + this.mDividerConfig.mTaskFrame.left : (this.mDividerConfig.mTaskFrame.width() - this.mFloatingButtonW) + this.mDividerConfig.mTaskFrame.left;
            y = floatingY;
            width = this.mFloatingButtonW;
            height = this.mFloatingButtonH;
            sideGestureExcludeRegion.set(x, y, this.mFloatingButtonW + x, this.mFloatingButtonH + y);
        } else if (layoutParamsState == 2) {
            Rect display = new Rect(this.mDividerConfig.mTaskFrame);
            adjustBoundsForNavigation(display);
            x = display.left;
            y = isVerticalSplitScreenBottomTask() ? 0 : display.top;
            width = display.width();
            height = display.height();
        } else {
            x = (this.mDividerConfig.mLeftBounds.right + getFormattedHalfValue(this.mDividerLineWidth)) - (getDividerRegionWidth() / 2);
            y = getFrameTop();
            width = shouldShowBubble() ? this.mDividerConfig.mTaskFrame.width() - x : getDividerRegionWidth();
            height = this.mDividerConfig.mTaskFrame.height();
        }
        t.setPosition(this.mDividerSurface, x, y);
        t.setWindowCrop(this.mDividerSurface, width, height);
        t.setRelativeLayer(this.mDividerSurface, this.mDividerConfig.mTaskSurface, 19999);
        this.mDividerLp.x = x;
        this.mDividerLp.y = y;
        this.mDividerLp.width = width;
        this.mDividerLp.height = height;
        if (setGestureExclusionRegion) {
            setSideGestureExcludeRegionForMlDivider(sideGestureExcludeRegion);
            VSlog.d(this.TAG, "switchLayoutParams to state: " + layoutParamsState + ", x=" + x + ", y=" + y + ", width=" + width + ", height=" + height + (layoutParamsState == 3 ? ", config=" + getCurrentFloatingConfig() : ""));
        }
        this.mViewHost.getRootSurfaceControl().applyTransactionOnDraw(t);
        this.mViewHost.relayout(this.mDividerLp);
    }

    private void setSideGestureExcludeRegionForMlDivider(Rect sideGestureExcludeRegion) {
        if (!isNormalScene()) {
            return;
        }
        try {
            WindowManagerGlobal.getWindowSession().setSideGestureExcludeRegionForMlDivider(this.mDividerConfig.mDisplayId, sideGestureExcludeRegion);
        } catch (RemoteException e) {
            VSlog.e(this.TAG, "setSideGestureExcludeRegionForMlDivider err: " + e);
        }
    }

    private int getFloatButtonImgId(boolean onLeftSide) {
        if (onLeftSide) {
            return 50465924;
        }
        return 50465923;
    }

    private void fakeFloatButtonForAnim() {
        int marginStart;
        if (this.mFakeFloatButton == null || this.mFakeFloatButton.getParent() != null || !inDragFullFloatingState()) {
            return;
        }
        boolean onLeftSide = onLeftSide(getCurrentFloatingConfig());
        this.mFakeFloatButton.setImageResource(getFloatButtonImgId(onLeftSide));
        RelativeLayout.LayoutParams fakeFBParams = new RelativeLayout.LayoutParams(-2, -2);
        fakeFBParams.width = this.mFloatingButtonW;
        fakeFBParams.height = this.mFloatingButtonH;
        fakeFBParams.addRule(20);
        fakeFBParams.addRule(10);
        if (this.mDividerConfig.mRtl) {
            marginStart = onLeftSide ? (this.mDividerConfig.mTaskFrame.width() - this.mDividerConfig.mLeftNavMargin) - this.mFloatingButtonW : 0;
        } else {
            marginStart = onLeftSide ? 0 : (this.mDividerConfig.mTaskFrame.width() - this.mDividerConfig.mLeftNavMargin) - this.mFloatingButtonW;
        }
        fakeFBParams.setMarginsRelative(marginStart, getFloatingButtonY(getCurrentFloatingConfig()), 0, 0);
        this.mDividerRoot.addView(this.mFakeFloatButton, fakeFBParams);
        translateFloatButton(false);
    }

    private int dp2px(int dp) {
        float density = this.mContext.getResources().getDisplayMetrics().density;
        return (int) ((dp * density) + 0.5f);
    }

    private void flingDividerTo(int start, int end, boolean boundsChange, boolean useSpringAnim) {
        if (useSpringAnim) {
            if (this.mBoundSpring == null) {
                this.mBoundSpring = new Spring();
            }
            if (this.mChoreographer == null) {
                this.mChoreographer = Choreographer.getInstance();
            }
            if (this.mBoundSpring.isAtRest()) {
                this.mBoundSpring.setSpringConfig(new SpringConfig(500.0d, 120.0d));
                this.mBoundSpring.setCurrentValue(start);
                this.mBoundSpring.setEndValue(end);
                this.mBoundSpring.setVelocity(0.0d);
                this.mBoundSpring.setRestSpeedThreshold(10.0d);
                this.mBoundSpring.setRestDisplacementThreshold(0.5d);
                this.mStartTime = System.currentTimeMillis();
                this.mFrameCallback.setBoundsChanged(boundsChange);
                this.mChoreographer.postFrameCallback(this.mFrameCallback);
                return;
            }
            return;
        }
        this.mDividerFlingAnim = getDividerFlingAnimator(start, end, boundsChange);
        this.mDividerFlingAnim.setDuration(200L);
        this.mDividerFlingAnim.setStartDelay(0L);
        this.mDividerFlingAnim.setInterpolator(new PathInterpolator(0.0f, 0.0f, FULLSCREEN_THRESHOLD, 1.0f));
        this.mDividerFlingAnim.start();
    }

    private class SpringAnimFrameCallBack implements Choreographer.FrameCallback {
        boolean mBoundsChanged;

        private SpringAnimFrameCallBack() {
        }

        public void setBoundsChanged(boolean boundsChanged) {
            this.mBoundsChanged = boundsChanged;
        }

        @Override // android.view.Choreographer.FrameCallback
        public void doFrame(long frameTimeNanos) {
            if (VivoMultiLandscapeDivider.this.mBoundSpring != null) {
                long start = System.currentTimeMillis();
                VivoMultiLandscapeDivider.this.mBoundSpring.advance((start - VivoMultiLandscapeDivider.this.mStartTime) / 1000.0f);
                int value = (int) VivoMultiLandscapeDivider.this.mBoundSpring.getCurrentValue();
                VSlog.d(VivoMultiLandscapeDivider.this.TAG, "doFrame curX:" + value);
                VivoMultiLandscapeDivider.this.doFameCallback(value);
                if (!VivoMultiLandscapeDivider.this.mBoundSpring.isAtRest()) {
                    VivoMultiLandscapeDivider.this.mChoreographer.postFrameCallback(this);
                } else if (this.mBoundsChanged && !VivoMultiLandscapeDivider.this.mHideBlurWaitFlingAnim) {
                    VivoMultiLandscapeDivider.this.scheduleHideBlur();
                } else {
                    VivoMultiLandscapeDivider.this.mHandler.sendEmptyMessage(7);
                    VivoMultiLandscapeDivider.this.mHideBlurWaitFlingAnim = false;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doFameCallback(int value) {
        if (Looper.myLooper() == this.mHandler.getLooper()) {
            if (this.mDividerVisible && hasBlur()) {
                adjustViewLayout(value);
                showDragFullBlackBlurIfNeed(value);
                return;
            }
            return;
        }
        VSlog.d(this.TAG, "post doFrameCallback to UI thread");
        Message msg = Message.obtain();
        msg.what = 9;
        msg.arg1 = value;
        this.mHandler.sendMessage(msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFrameCallbackMessage(int value) {
        if (this.mDividerVisible && hasBlur()) {
            adjustViewLayout(value);
            showDragFullBlackBlurIfNeed(value);
        }
    }

    private ValueAnimator getDividerFlingAnimator(int start, int end, final boolean boundsChange) {
        final ValueAnimator anim = ValueAnimator.ofInt(start, end);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda11
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getDividerFlingAnimator$9(anim, valueAnimator);
            }
        });
        anim.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.4
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                if (boundsChange && !VivoMultiLandscapeDivider.this.mHideBlurWaitFlingAnim) {
                    VivoMultiLandscapeDivider.this.scheduleHideBlur();
                } else {
                    VivoMultiLandscapeDivider.this.hideBlurView(0);
                    VivoMultiLandscapeDivider.this.mHideBlurWaitFlingAnim = false;
                }
                VivoMultiLandscapeDivider.this.mDividerFlingAnim = null;
            }
        });
        return anim;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$getDividerFlingAnimator$9(ValueAnimator anim, ValueAnimator animator) {
        if (this.mDividerVisible && hasBlur()) {
            int offset = ((Integer) anim.getAnimatedValue()).intValue();
            adjustViewLayout(offset);
            showDragFullBlackBlurIfNeed(offset);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recycleBitmap(Bitmap bitmap) {
        if (bitmap != null) {
            bitmap.recycle();
        }
    }

    public boolean shouldShowDivider(DividerConfiguration newConfig) {
        return (newConfig == null || newConfig.mTaskFrame.isEmpty() || newConfig.mTaskSurface == null || this.mTaskInfoManager.shouldForceInVisible() || (!newConfig.mIsDraggable && (!newConfig.mIsSupportRemoveAsso || newConfig.mScene != MultiLandsTaskScene.SCENE_VIVO_MULTI_TASK))) ? false : true;
    }

    public void updateDividerVisible(boolean visible) {
        updateDividerVisible(visible, null);
    }

    public void updateDividerVisible(boolean visible, String floatingKey) {
        DividerConfiguration newConfig = this.mTaskInfoManager.getNewDividerConfiguration(floatingKey);
        this.mHandler.removeMessages(1);
        this.mHandler.removeMessages(3);
        if (visible && shouldShowDivider(newConfig)) {
            this.mHandler.removeMessages(3);
            Message msg = Message.obtain();
            Bundle data = msg.getData();
            data.putObject("dividerConfiguration", newConfig);
            msg.what = 1;
            VSlog.d(this.TAG, "updateDividerVisible, add, floatingKey=" + floatingKey + ", newConfig: " + newConfig + ", callers = " + Debug.getCallers(30));
            this.mHandler.sendMessage(msg);
            return;
        }
        VSlog.d(this.TAG, "updateDividerVisible, remove, newConfig=" + newConfig + ", callers = " + Debug.getCallers(30));
        this.mHandler.sendEmptyMessage(3);
    }

    private void stopFreeMovingDivider() {
        Rect display = new Rect(this.mDividerConfig.mTaskFrame);
        adjustBoundsForNavigation(display);
        if (this.mDividerConfig.mIsSupportDragToFull && isReachFullScreenBoundary(this.mTouchPointX)) {
            boolean dragToLeft = isReachFullScreenBoundaryLeft(this.mTouchPointX);
            boolean boundsChange = !inDragFullFloatingState();
            boolean isPrimaryMax = this.mDividerConfig.mRtl ? dragToLeft : !dragToLeft;
            dragSideChange = (!inDragFullFloatingState() || getCurrentFloatingConfig() == null || getCurrentFloatingConfig().isPrimaryMax == isPrimaryMax) ? false : true;
            if (boundsChange) {
                this.mDividerCallBack.resetTaskToFullScreenByDrag(isPrimaryMax);
            } else if (dragSideChange) {
                this.mDividerCallBack.changeTaskDragFullSide(isPrimaryMax, this.mDividerConfig.mFloatingKey);
            }
            int animEnd = dragToLeft ? display.left : display.right - this.mDividerLineWidth;
            flingDividerTo((int) this.mTouchPointX, animEnd, boundsChange, false);
            trackDividerInDragFullMode(dragToLeft, dragSideChange);
            return;
        }
        int dividerMiddleX = (int) getRestrictPos(this.mTouchPointX);
        List<Rect> bounds = this.mTaskInfoManager.getFreeDragBoundsByPos(dividerMiddleX);
        Rect leftBounds = bounds.get(0);
        Rect rightBounds = bounds.get(1);
        VSlog.d(this.TAG, "stopFreeMovingDivider: leftBounds=" + leftBounds + ", rightBounds=" + rightBounds + ", mLeftStackBounds =" + this.mDividerConfig.mLeftBounds + ", mTouchPointX=" + this.mTouchPointX + ", dividerMiddleX=" + dividerMiddleX);
        if (inDragFullFloatingState() || this.mDividerConfig.mRtl ? this.mDividerConfig.mLeftBounds.equals(rightBounds) : this.mDividerConfig.mLeftBounds.equals(leftBounds)) {
            dragSideChange = false;
        }
        if (inDragFullFloatingState()) {
            this.mDividerCallBack.backToMultiLandsFromDragFull(dividerMiddleX, false);
        } else if (!this.mDividerConfig.mRtl ? !this.mDividerConfig.mLeftBounds.equals(leftBounds) : !this.mDividerConfig.mLeftBounds.equals(rightBounds)) {
            this.mDividerCallBack.resizeMagicWindowBounds(leftBounds, rightBounds);
            this.mDividerCallBack.updateAppAllBoundsConfigByPos(dividerMiddleX);
        }
        if (((int) this.mTouchPointX) == leftBounds.right) {
            scheduleHideBlur();
        } else {
            int handleMiddlePosX = leftBounds.right + getFormattedHalfValue(this.mDividerLineWidth);
            flingDividerTo((int) this.mTouchPointX, handleMiddlePosX, dragSideChange, VivoMwUtils.IS_TABLET);
        }
        trackDividerInMultiLands(dividerMiddleX);
    }

    private void trackDividerInDragFullMode(boolean dragToLeft, boolean dragSideChange) {
        boolean isHorizontal = this.mDividerConfig.mOrientation == 2;
        float firstRate = (this.mRealTouchPointX - this.mDividerConfig.mTaskFrame.left) / this.mDividerConfig.mTaskFrame.width();
        if (!dragSideChange) {
            this.mCodeTracker.trackDragDividerResult(this.mDividerConfig.mPackageName, dragToLeft ? 0.0f : 1.0f, isHorizontal, isVirtualDevice(), false, VivoMultiLandsVCodeTracker.DragResult.IN_DRAGFULL, firstRate, this.mDividerConfig.mScene);
        }
        this.mCodeTracker.trackShowDragFullFB(this.mDividerConfig.mPackageName, isVirtualDevice(), dragToLeft, isHorizontal, dragSideChange ? getCurrentFloatingConfig().distanceRatio : 0.5f, this.mDividerConfig.mScene);
    }

    private void trackDividerInMultiLands(float dividerMiddleX) {
        VivoMultiLandsVCodeTracker.DragResult result;
        float finalRate = (dividerMiddleX - this.mDividerConfig.mTaskFrame.left) / this.mDividerConfig.mTaskFrame.width();
        boolean isHorizontal = this.mDividerConfig.mOrientation == 2;
        boolean damping = outReboundZone(this.mTouchPointX) && !(this.mDividerConfig.mIsSupportDragToFull && isReachFullScreenBoundary(this.mTouchPointX));
        if (this.mDividerConfig.mIsSupportDragToFull || isInSupportDragZone(this.mRealTouchPointX)) {
            result = VivoMultiLandsVCodeTracker.DragResult.IN_MULTILANDS;
        } else {
            result = VivoMultiLandsVCodeTracker.DragResult.UNSUPPORT_DRAGFULL;
        }
        float firstRate = (this.mRealTouchPointX - this.mDividerConfig.mTaskFrame.left) / this.mDividerConfig.mTaskFrame.width();
        this.mCodeTracker.trackDragDividerResult(this.mDividerConfig.mPackageName, finalRate, isHorizontal, isVirtualDevice(), damping, result, firstRate, this.mDividerConfig.mScene);
    }

    private float getRestrictPos(float x) {
        int contentMiddleX;
        float leftRestrict = getLeftRestrictPos(getMinResizeRatio());
        float rightRestrict = getRightRestrictPos(getMinResizeRatio());
        if (x < leftRestrict) {
            x = ((int) leftRestrict) + getFormattedHalfValue(this.mDividerLineWidth);
        } else if (x > rightRestrict) {
            x = ((int) rightRestrict) + getFormattedHalfValue(this.mDividerLineWidth);
        }
        if (isNormalScene()) {
            contentMiddleX = getFormattedHalfValue((int) getContentWidth()) + this.mDividerConfig.mLeftPadding;
        } else {
            contentMiddleX = getFormattedHalfValue((int) getContentWidth()) + this.mDividerConfig.mTaskFrame.left;
        }
        if (Math.abs(x - contentMiddleX) <= this.sMiddleSlop) {
            return contentMiddleX;
        }
        return x;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scheduleHideBlur() {
        if (this.mHandler.hasMessages(7)) {
            return;
        }
        if (this.mHideBlurAnim != null && this.mHideBlurAnim.isRunning()) {
            return;
        }
        Message msg = this.mHandler.obtainMessage();
        msg.what = 7;
        msg.arg1 = 1;
        this.mHandler.sendMessageDelayed(msg, 2000L);
    }

    public void hideBlurAsync() {
        if (!canHideBlur()) {
            VSlog.d(this.TAG, "hideBlurAsync forbidden");
            return;
        }
        if (this.mHandler.hasMessages(7)) {
            this.mHandler.removeMessages(7);
        }
        VSlog.d(this.TAG, "hideBlur hideBlurAsync");
        if ((this.mFBClickFlingAnim != null && this.mFBClickFlingAnim.isRunning()) || (this.mDividerFlingAnim != null && this.mDividerFlingAnim.isRunning())) {
            this.mHideBlurWaitFlingAnim = true;
        } else {
            this.mHandler.sendEmptyMessage(7);
        }
    }

    public boolean canHideBlur() {
        return hasBlur() && !this.mTouching;
    }

    private boolean hasBlur() {
        return this.mDividerVisible && this.mBlurLeft.getVisibility() == 0 && this.mBlurRight.getVisibility() == 0;
    }

    public void changeLayoutDirection(final boolean isRtl) {
        if (this.mDividerConfig.mRtl != isRtl) {
            VSlog.d(this.TAG, "changeLayoutDirection, rtl changed, from:" + this.mDividerConfig.mRtl + ", to:" + isRtl);
            this.mDividerConfig.mRtl = isRtl;
            this.mHandler.post(new Runnable() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda13
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$changeLayoutDirection$10(isRtl);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$changeLayoutDirection$10(boolean z) {
        if (this.mDividerRoot != null) {
            this.mDividerRoot.setLayoutDirection(z ? 1 : 0);
            if (updateSurfaceAndLayoutParams()) {
                if (inDragFullFloatingState()) {
                    switchUiToFloatingState(true);
                } else {
                    switchUiToNormalDividerState(true);
                }
            }
        }
    }

    public void changeTipsLanguage() {
        this.mHandler.post(new Runnable() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$changeTipsLanguage$11();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$changeTipsLanguage$11() {
        if (this.mDragBubbleTip != null) {
            this.mDragBubbleTip.reloadTip();
        }
    }

    public boolean isInNightMode() {
        return this.mDividerConfig.mIsNight;
    }

    public void updateTaskVisibility(boolean isTaskVisible) {
        this.mDividerConfig.mIsTaskVisible = isTaskVisible;
    }

    private void updateTouchRegion() {
        Region region = new Region();
        if (this.mDividerVisible && this.mDividerHandle != null) {
            region.op(new Rect(this.mDividerHandle.getLeft(), this.mDividerHandle.getTop(), this.mDividerHandle.getRight(), this.mDividerHandle.getBottom()), Region.Op.UNION);
        }
        if (this.mBubbleShow) {
            region.op(new Rect(this.mDragBubbleTip.getLeft(), this.mDragBubbleTip.getTop(), this.mDragBubbleTip.getRight(), this.mDragBubbleTip.getBottom()), Region.Op.UNION);
        }
        if (this.mDividerConfig.mIsSupportRemoveAsso && this.mAssoButton.getVisibility() == 0) {
            region.op(new Rect(this.mAssoButton.getLeft(), this.mAssoButton.getTop(), this.mAssoButton.getRight(), this.mAssoButton.getBottom()), Region.Op.UNION);
        }
        if (this.mDividerVisible) {
            VSlog.d(this.TAG, "updateTouchRegion region: " + region + ", taskId: " + this.mDividerConfig.mTaskId);
            this.mWWm.setTouchRegion(this.mViewHost.getWindowToken().asBinder(), region);
        }
    }

    private void switchUiForNight() {
        int i;
        this.mHandleColor = this.mDividerConfig.mIsNight ? -12895429 : -1710619;
        this.mHandlePressedColor = this.mDividerConfig.mIsNight ? -10592674 : -3355444;
        this.mDividerHandle.setColorFilter(this.mHandleColor, PorterDuff.Mode.SRC_ATOP);
        this.mDividerLine.setBackgroundColor(this.mHandleColor);
        ImageView imageView = this.mDividerHandleCore;
        if (this.mDividerConfig.mIsNight) {
            i = 50465927;
        } else {
            i = 50465926;
        }
        imageView.setImageResource(i);
    }

    private void setAlphaForFloatButtonDelay() {
        if (this.mHandler.hasMessages(8)) {
            this.mHandler.removeMessages(8);
        }
        this.mHandler.sendEmptyMessageDelayed(8, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAlphaForFloatButton() {
        if (this.mDividerHandle.getAlpha() != 1.0f) {
            return;
        }
        ValueAnimator anim = getFloatButtonAlphaAnimator(true);
        anim.setDuration(400L);
        anim.setInterpolator(new PathInterpolator(MIN_BLUR_RATIO_FREE_PAD, 0.1f, MIN_BLUR_RATIO_FREE_PAD, 1.0f));
        anim.start();
    }

    private void cancelAlphaForFloatButton(boolean inAnim) {
        if (this.mHandler.hasMessages(8)) {
            this.mHandler.removeMessages(8);
        }
        if (this.mDividerHandle.getAlpha() == 1.0f) {
            return;
        }
        if (inAnim) {
            ValueAnimator anim = getFloatButtonAlphaAnimator(false);
            anim.setDuration(400L);
            anim.setInterpolator(new PathInterpolator(MIN_BLUR_RATIO_FREE_PAD, 0.1f, MIN_BLUR_RATIO_FREE_PAD, 1.0f));
            anim.start();
            return;
        }
        this.mDividerHandle.setAlpha(1.0f);
    }

    private ValueAnimator getFloatButtonAlphaAnimator(final boolean setAlpha) {
        final ValueAnimator anim;
        if (setAlpha) {
            anim = ValueAnimator.ofFloat(1.0f, 0.44f);
        } else {
            anim = ValueAnimator.ofFloat(0.44f, 1.0f);
        }
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda0
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getFloatButtonAlphaAnimator$12(anim, valueAnimator);
            }
        });
        anim.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.5
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                onAnimationFinished();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
                super.onAnimationCancel(animation);
                onAnimationFinished();
            }

            private void onAnimationFinished() {
                if (VivoMultiLandscapeDivider.this.mDividerVisible && VivoMultiLandscapeDivider.this.inDragFullFloatingState()) {
                    VivoMultiLandscapeDivider.this.mDividerHandle.setAlpha(setAlpha ? 0.44f : 1.0f);
                }
            }
        });
        return anim;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$getFloatButtonAlphaAnimator$12(ValueAnimator anim, ValueAnimator animator) {
        if (this.mDividerVisible) {
            this.mDividerHandle.setAlpha(((Float) anim.getAnimatedValue()).floatValue());
        }
    }

    private void performFloatButtonClick() {
        this.mMax = true;
        switchUiToFullScreenBlurState(false);
        switchLpToFullScreenBlurState();
        AppFullscreenFloatingConfig config = getCurrentFloatingConfig();
        int start = onLeftSide(config) ? this.mDividerConfig.mTaskFrame.left : this.mDividerConfig.mTaskFrame.right;
        Rect leftBounds = this.mTaskInfoManager.getPositionBounds(this.mDividerConfig.mRtl ? 2 : 1);
        int end = leftBounds.right + getFormattedHalfValue(this.mDividerLineWidth);
        this.mFBClickFlingAnim = getFBClickFlingAnimator(start, end);
        this.mFBClickFlingAnim.setDuration(336L);
        this.mFBClickFlingAnim.setInterpolator(new PathInterpolator(MIN_RESIZE_RATIO, 0.0f, FULLSCREEN_THRESHOLD, 1.0f));
        this.mFBClickFlingAnim.start();
    }

    private void fillBlurBackground() {
        this.mBlurLeft.setNightMode(0);
        this.mBlurLeft.setAlpha(1.0f);
        this.mBlurLeft.setVisibility(0);
        this.mBlurLeft.setBackground(new BitmapDrawable((Resources) null, this.mPrimarySnapshot));
        this.mBlurRight.setNightMode(0);
        this.mBlurRight.setAlpha(1.0f);
        this.mBlurRight.setVisibility(0);
        this.mBlurRight.setBackground(new BitmapDrawable((Resources) null, this.mSecondarySnapshot));
        ViewGroup.LayoutParams blurLeftParams = this.mBlurLeft.getLayoutParams();
        blurLeftParams.height = getMaxLayoutHeightExceptNavOccupy();
        this.mBlurLeft.setLayoutParams(blurLeftParams);
        ViewGroup.LayoutParams blurRightParams = this.mBlurRight.getLayoutParams();
        blurRightParams.height = getMaxLayoutHeightExceptNavOccupy();
        this.mBlurRight.setLayoutParams(blurRightParams);
    }

    private ValueAnimator getFBClickFlingAnimator(final int start, final int end) {
        ValueAnimator anim = ValueAnimator.ofInt(start, end);
        final boolean[] postAnimStart = new boolean[1];
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$getFBClickFlingAnimator$13(postAnimStart, start, end, valueAnimator);
            }
        });
        anim.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.6
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                super.onAnimationStart(animation);
                VivoMultiLandscapeDivider.this.blockDividerMotionEvent();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
                super.onAnimationCancel(animation);
                onAnimationFinished();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                onAnimationFinished();
            }

            private void onAnimationFinished() {
                VivoMultiLandscapeDivider.this.mMax = false;
                if (VivoMultiLandscapeDivider.this.mHideBlurWaitFlingAnim) {
                    VivoMultiLandscapeDivider.this.hideBlurView(0);
                    VivoMultiLandscapeDivider.this.mHideBlurWaitFlingAnim = false;
                } else {
                    VivoMultiLandscapeDivider.this.scheduleHideBlur();
                }
                VivoMultiLandscapeDivider.this.mFBClickFlingAnim = null;
            }
        });
        return anim;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$getFBClickFlingAnimator$13(boolean[] postAnimStart, int start, int end, ValueAnimator animator) {
        int value = ((Integer) animator.getAnimatedValue()).intValue();
        if (this.mDividerVisible && hasBlur()) {
            adjustViewLayout(value);
        }
        if (!postAnimStart[0] && Math.abs(value - start) > Math.abs(start - end) / 5) {
            VSlog.d(this.TAG, "getFBClickFlingAnimator, value=" + value);
            postAnimStart[0] = true;
            this.mFloatButtonClicked = true;
            int mapPos = (int) getRestrictPos(end);
            this.mDividerCallBack.backToMultiLandsFromDragFull(mapPos, true);
        }
    }

    private void scaleDividerHandle(final boolean setScale, boolean inAnim) {
        ValueAnimator valueAnimatorOfFloat;
        if (this.mDividerAnimatorSet != null && this.mDividerAnimatorSet.isRunning()) {
            this.mDividerAnimatorSet.cancel();
            this.mDividerScaleAnim = null;
            this.mDividerColorAnim = null;
            this.mDividerAnimatorSet = null;
        }
        boolean largerHeight = this.mHandlePressedHeight > this.mHandleNormalHeight;
        final boolean largerWidth = this.mHandlePressedWidth > this.mHandleNormalWidth;
        final float scaleYEnd = Math.abs(this.mHandleNormalHeight - this.mHandlePressedHeight) / this.mHandleNormalHeight;
        final float scaleXEnd = Math.abs(this.mHandleNormalWidth - this.mHandlePressedWidth) / this.mHandleNormalWidth;
        if (inAnim) {
            if (setScale) {
                valueAnimatorOfFloat = ValueAnimator.ofFloat(1.0f, largerHeight ? scaleYEnd + 1.0f : 1.0f - scaleYEnd);
            } else {
                valueAnimatorOfFloat = ValueAnimator.ofFloat(largerHeight ? scaleYEnd + 1.0f : 1.0f - scaleYEnd, 1.0f);
            }
            this.mDividerScaleAnim = valueAnimatorOfFloat;
            this.mDividerScaleAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda14
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$scaleDividerHandle$14(scaleYEnd, scaleXEnd, largerWidth, valueAnimator);
                }
            });
            this.mDividerScaleAnim.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.7
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    if (!setScale) {
                        VivoMultiLandscapeDivider.this.mDividerHandle.setScaleX(1.0f);
                        VivoMultiLandscapeDivider.this.mDividerHandle.setScaleY(1.0f);
                        VivoMultiLandscapeDivider.this.mDividerHandleCore.setScaleX(1.0f);
                        VivoMultiLandscapeDivider.this.mDividerHandleCore.setScaleY(1.0f);
                    }
                }
            });
            this.mDividerScaleAnim.setDuration(setScale ? 200L : 250L);
            this.mDividerScaleAnim.setInterpolator(new PathInterpolator(MIN_BLUR_RATIO_FREE_PAD, 0.45f, 0.3f, 1.0f));
            int startColor = setScale ? this.mHandleColor : this.mHandlePressedColor;
            int endColor = setScale ? this.mHandlePressedColor : this.mHandleColor;
            this.mDividerColorAnim = ValueAnimator.ofObject(new ArgbEvaluator(), Integer.valueOf(startColor), Integer.valueOf(endColor));
            this.mDividerColorAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda15
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$scaleDividerHandle$15(valueAnimator);
                }
            });
            this.mDividerColorAnim.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.8
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    if (!setScale) {
                        VivoMultiLandscapeDivider.this.mDividerHandle.setImageResource(50465929);
                        VivoMultiLandscapeDivider.this.mDividerHandle.setColorFilter(VivoMultiLandscapeDivider.this.mHandleColor, PorterDuff.Mode.SRC_ATOP);
                        VivoMultiLandscapeDivider.this.mDividerLine.setBackgroundColor(VivoMultiLandscapeDivider.this.mHandleColor);
                    }
                }
            });
            this.mDividerColorAnim.setDuration(setScale ? 200L : 250L);
            this.mDividerColorAnim.setInterpolator(new PathInterpolator(MIN_BLUR_RATIO_FREE_PAD, 0.45f, 0.3f, 1.0f));
            this.mDividerAnimatorSet = new AnimatorSet();
            this.mDividerAnimatorSet.playTogether(this.mDividerScaleAnim, this.mDividerColorAnim);
            this.mDividerAnimatorSet.start();
            return;
        }
        if (largerHeight) {
            this.mDividerHandle.setScaleY(setScale ? scaleYEnd + 1.0f : 1.0f);
            this.mDividerHandleCore.setScaleY(setScale ? scaleYEnd + 1.0f : 1.0f);
        } else {
            this.mDividerHandle.setScaleY(setScale ? 1.0f - scaleYEnd : 1.0f);
            this.mDividerHandleCore.setScaleY(setScale ? 1.0f - scaleYEnd : 1.0f);
        }
        if (largerWidth) {
            this.mDividerHandle.setScaleX(setScale ? scaleXEnd + 1.0f : 1.0f);
            this.mDividerHandleCore.setScaleX(setScale ? 1.0f + scaleXEnd : 1.0f);
        } else {
            this.mDividerHandle.setScaleX(setScale ? 1.0f - scaleXEnd : 1.0f);
            this.mDividerHandleCore.setScaleX(setScale ? 1.0f - scaleXEnd : 1.0f);
        }
        if (setScale) {
            this.mDividerHandle.setColorFilter(this.mHandlePressedColor, PorterDuff.Mode.SRC_ATOP);
            this.mDividerLine.setBackgroundColor(this.mHandlePressedColor);
        } else {
            this.mDividerHandle.setImageResource(50465929);
            this.mDividerHandle.setColorFilter(this.mHandleColor, PorterDuff.Mode.SRC_ATOP);
            this.mDividerLine.setBackgroundColor(this.mHandleColor);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$scaleDividerHandle$14(float scaleYEnd, float scaleXEnd, boolean largerWidth, ValueAnimator animator) {
        if (this.mDividerVisible) {
            float value = ((Float) this.mDividerScaleAnim.getAnimatedValue()).floatValue();
            float dScaleX = (Math.abs(1.0f - value) / scaleYEnd) * scaleXEnd;
            this.mDividerHandle.setScaleX(largerWidth ? dScaleX + 1.0f : 1.0f - dScaleX);
            this.mDividerHandle.setScaleY(value);
            this.mDividerHandleCore.setScaleX(largerWidth ? 1.0f + dScaleX : 1.0f - dScaleX);
            this.mDividerHandleCore.setScaleY(value);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$scaleDividerHandle$15(ValueAnimator animator) {
        if (this.mDividerVisible) {
            this.mDividerHandle.setColorFilter(((Integer) animator.getAnimatedValue()).intValue(), PorterDuff.Mode.SRC_ATOP);
            this.mDividerLine.setBackgroundColor(((Integer) animator.getAnimatedValue()).intValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void translateFloatButton(final boolean showFloatButton) {
        if (!inDragFullFloatingState() || getCurrentFloatingConfig() == null) {
            return;
        }
        AppFullscreenFloatingConfig config = getCurrentFloatingConfig();
        int start = 0;
        int end = 0;
        if (showFloatButton) {
            start = onLeftSide(config) ? -this.mFloatingButtonW : this.mFloatingButtonW;
        } else {
            end = onLeftSide(config) ? -this.mFloatingButtonW : this.mFloatingButtonW;
        }
        final ValueAnimator anim = ValueAnimator.ofInt(start, end);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda10
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$translateFloatButton$16(anim, showFloatButton, valueAnimator);
            }
        });
        anim.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.9
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                super.onAnimationStart(animation);
                if (showFloatButton) {
                    VivoMultiLandscapeDivider.this.blockDividerMotionEvent();
                }
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
                super.onAnimationCancel(animation);
                onAnimationFinished();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                onAnimationFinished();
            }

            private void onAnimationFinished() {
                if (showFloatButton) {
                    VivoMultiLandscapeDivider.this.unBlockDividerMotionEvent();
                } else {
                    VivoMultiLandscapeDivider.this.deInitFakeFloatButton();
                }
                VivoMultiLandscapeDivider.this.mDividerHandle.setTranslationX(0.0f);
            }
        });
        anim.setDuration(showFloatButton ? 250L : 150L);
        anim.setInterpolator(new PathInterpolator(MIN_BLUR_RATIO_FREE_PAD, MIN_RESIZE_RATIO, FULLSCREEN_THRESHOLD, 1.0f));
        anim.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$translateFloatButton$16(ValueAnimator anim, boolean showFloatButton, ValueAnimator animator) {
        if (this.mDividerVisible) {
            int value = ((Integer) anim.getAnimatedValue()).intValue();
            if (showFloatButton) {
                this.mDividerHandle.setTranslationX(value);
            } else if (this.mFakeFloatButton != null) {
                this.mFakeFloatButton.setTranslationX(value);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void flingDividerHandle() {
        int start = (int) this.mDividerHandle.getY();
        final int end = getCenterBtnTopMargin(this.mDividerHeight);
        if (start == end) {
            return;
        }
        final ValueAnimator anim = ValueAnimator.ofInt(start, end);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda16
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$flingDividerHandle$17(anim, valueAnimator);
            }
        });
        anim.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider.10
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                super.onAnimationStart(animation);
                VivoMultiLandscapeDivider.this.blockDividerMotionEvent();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
                super.onAnimationCancel(animation);
                onAnimationFinished();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                onAnimationFinished();
            }

            private void onAnimationFinished() {
                RelativeLayout.LayoutParams handleParams = (RelativeLayout.LayoutParams) VivoMultiLandscapeDivider.this.mDividerHandle.getLayoutParams();
                VivoMultiLandscapeDivider.this.setHandleMargin(handleParams, end);
                VivoMultiLandscapeDivider.this.mDividerHandle.setLayoutParams(handleParams);
                VivoMultiLandscapeDivider.this.unBlockDividerMotionEvent();
            }
        });
        anim.setDuration(350L);
        anim.setInterpolator(new PathInterpolator(MIN_BLUR_RATIO_FREE_PAD, MIN_RESIZE_RATIO, FULLSCREEN_THRESHOLD, 1.0f));
        anim.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$flingDividerHandle$17(ValueAnimator anim, ValueAnimator animator) {
        if (this.mDividerVisible) {
            RelativeLayout.LayoutParams handleParams = (RelativeLayout.LayoutParams) this.mDividerHandle.getLayoutParams();
            int value = ((Integer) anim.getAnimatedValue()).intValue();
            setHandleMargin(handleParams, handleParams.getMarginStart(), value);
            this.mDividerHandle.setLayoutParams(handleParams);
        }
    }

    private void showDragTipIfNeed(float offset) {
        if (this.mTipShowCount > 1 || this.mDragTipLeft == null || this.mDragTipRight == null || this.mDragTipLeft.getVisibility() == 0 || this.mDragTipRight.getVisibility() == 0 || !hasBlur() || this.mDividerConfig.mIsSupportDragToFull || isInSupportDragZone(offset)) {
            return;
        }
        if (this.mBlurLeft.getWidth() > this.mBlurRight.getWidth()) {
            this.mDragTipLeft.setVisibility(0);
            this.mDragTipRight.setVisibility(8);
        } else {
            this.mDragTipLeft.setVisibility(8);
            this.mDragTipRight.setVisibility(0);
        }
        this.mTipShowCount++;
        this.mDividerCallBack.recordTipCount(genKeyForDisplay(TIP_SHOW_COUNT), this.mTipShowCount);
    }

    private void showBubble() {
        int dividerRegionWidth;
        if (this.mDragBubbleTip == null) {
            return;
        }
        RelativeLayout.LayoutParams dividerRegionParams = (RelativeLayout.LayoutParams) this.mDividerRegion.getLayoutParams();
        dividerRegionParams.removeRule(14);
        this.mDividerRegion.setLayoutParams(dividerRegionParams);
        RelativeLayout.LayoutParams dividerLineParams = (RelativeLayout.LayoutParams) this.mDividerLine.getLayoutParams();
        dividerLineParams.removeRule(17);
        dividerLineParams.addRule(20);
        if (this.mDividerConfig.mRtl) {
            dividerRegionWidth = ((this.mDividerConfig.mTaskFrame.right - this.mDividerLp.x) - (getDividerRegionWidth() / 2)) - getFormattedHalfValue(this.mDividerLineWidth);
        } else {
            dividerRegionWidth = (getDividerRegionWidth() - this.mDividerLineWidth) / 2;
        }
        dividerLineParams.setMarginStart(dividerRegionWidth);
        this.mDividerLine.setLayoutParams(dividerLineParams);
        final RelativeLayout.LayoutParams bubbleParams = new RelativeLayout.LayoutParams(-2, -2);
        bubbleParams.addRule(9);
        bubbleParams.addRule(10);
        bubbleParams.leftMargin = (this.mDividerWidth / 2) + getHandleNormalMarginStart() + dp2px(19);
        bubbleParams.topMargin = (this.mDividerConfig.mTaskFrame.height() / 2) - (this.mBubbleHeight / 2);
        this.mDragBubbleTip.setLayoutChangedCallBack(new BubbleTipsView.LayoutChangedCallBack() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda9
            @Override // com.vivo.multilands.ui.BubbleTipsView.LayoutChangedCallBack
            public final void onLayoutHeightUpdate(int i) {
                this.f$0.lambda$showBubble$19(bubbleParams, i);
            }
        });
        if (this.mDragBubbleTip.getParent() != null) {
            ((ViewGroup) this.mDragBubbleTip.getParent()).removeView(this.mDragBubbleTip);
        }
        this.mDragBubbleTip.setVisibility(4);
        this.mDividerRoot.addView(this.mDragBubbleTip, bubbleParams);
        this.mDragBubbleTip.show();
        this.mBubbleShow = true;
        this.mDividerCallBack.setBubbleTipAttachedTask(true);
        this.mCodeTracker.trackShowDragTip(this.mDividerConfig.mPackageName, isVirtualDevice(), VivoMultiLandsVCodeTracker.DragTipContent.SUPPORT_DRAG_TO_FULLSCREEN, this.mDividerConfig.mScene);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showBubble$19(final RelativeLayout.LayoutParams bubbleParams, final int height) {
        this.mHandler.post(new Runnable() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showBubble$18(height, bubbleParams);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showBubble$18(int height, RelativeLayout.LayoutParams bubbleParams) {
        this.mBubbleHeight = height;
        bubbleParams.topMargin = (this.mDividerConfig.mTaskFrame.height() / 2) - (this.mBubbleHeight / 2);
        this.mDragBubbleTip.setLayoutParams(bubbleParams);
    }

    private void hideBubbleIfNeed(boolean recordShowCount) {
        if (!this.mDividerVisible || !this.mBubbleShow) {
            return;
        }
        RelativeLayout.LayoutParams dividerRegionParams = (RelativeLayout.LayoutParams) this.mDividerRegion.getLayoutParams();
        dividerRegionParams.addRule(14);
        this.mDividerRegion.setLayoutParams(dividerRegionParams);
        RelativeLayout.LayoutParams dividerLineParams = (RelativeLayout.LayoutParams) this.mDividerLine.getLayoutParams();
        dividerLineParams.addRule(17, 51183659);
        dividerLineParams.removeRule(20);
        dividerLineParams.setMarginStart(0);
        this.mDividerLine.setLayoutParams(dividerLineParams);
        RelativeLayout.LayoutParams handleParams = (RelativeLayout.LayoutParams) this.mDividerHandle.getLayoutParams();
        handleParams.setMarginStart(getHandleNormalMarginStart());
        this.mDividerHandle.setLayoutParams(handleParams);
        this.mDividerRoot.removeView(this.mDragBubbleTip);
        this.mDragBubbleTip.removeLayoutChangedCallBack();
        if (recordShowCount) {
            this.mBubbleShowCount++;
            this.mDividerCallBack.recordTipCount(genKeyForDisplay(BUBBLE_SHOW_COUNT), this.mBubbleShowCount);
        }
        switchLpToNormalDividerState();
        this.mBubbleShow = false;
        this.mDividerCallBack.setBubbleTipAttachedTask(false);
    }

    private void updateBubbleMargin() {
        int dividerRegionWidth;
        RelativeLayout.LayoutParams dividerLineParams = (RelativeLayout.LayoutParams) this.mDividerLine.getLayoutParams();
        if (this.mDividerConfig.mRtl) {
            dividerRegionWidth = ((this.mDividerConfig.mTaskFrame.right - this.mDividerLp.x) - (getDividerRegionWidth() / 2)) - getFormattedHalfValue(this.mDividerLineWidth);
        } else {
            dividerRegionWidth = (getDividerRegionWidth() - this.mDividerLineWidth) / 2;
        }
        dividerLineParams.setMarginStart(dividerRegionWidth);
        this.mDividerLine.setLayoutParams(dividerLineParams);
        RelativeLayout.LayoutParams bubbleParams = (RelativeLayout.LayoutParams) this.mDragBubbleTip.getLayoutParams();
        bubbleParams.leftMargin = (this.mDividerWidth / 2) + getHandleNormalMarginStart() + dp2px(19);
        this.mDragBubbleTip.setLayoutParams(bubbleParams);
    }

    private void showDragFullBlackBlurIfNeed(float offset) {
        if (this.mDragBlackBlurLeft == null || this.mDragBlackBlurRight == null || !hasBlur() || !this.mDividerConfig.mIsSupportDragToFull) {
            return;
        }
        Rect display = new Rect(this.mDividerConfig.mTaskFrame);
        adjustBoundsForNavigation(display);
        float fWidth = display.width();
        boolean zIsInPadMode = isInPadMode();
        float f = MIN_RESIZE_RATIO;
        float c1RightBorder = ((fWidth * (zIsInPadMode ? 0.3f : 0.4f)) / 2.0f) + this.mDividerConfig.mTaskFrame.left;
        float b1RightBorder = (display.width() * (isInPadMode() ? 0.3f : 0.4f)) + this.mDividerConfig.mTaskFrame.left;
        float aRightBorder = (display.width() * (1.0f - (isInPadMode() ? 0.3f : 0.4f))) + this.mDividerConfig.mTaskFrame.left;
        float b2RightBorder = (display.width() * (1.0f - ((isInPadMode() ? 0.3f : 0.4f) / 2.0f))) + this.mDividerConfig.mTaskFrame.left;
        if (this.mDividerConfig.mIsNight) {
            f = 0.8f;
        }
        float alphaEnd = f;
        float currentAlpha = 0.0f;
        if (offset <= c1RightBorder || offset >= b2RightBorder) {
            currentAlpha = alphaEnd;
        } else if (offset < b1RightBorder) {
            currentAlpha = ((b1RightBorder - offset) / c1RightBorder) * alphaEnd;
        } else if (offset >= b1RightBorder && offset <= aRightBorder) {
            currentAlpha = 0.0f;
        } else if (offset > aRightBorder) {
            currentAlpha = (1.0f - ((b2RightBorder - offset) / c1RightBorder)) * alphaEnd;
        }
        if (this.mBlurLeft.getWidth() <= this.mBlurRight.getWidth()) {
            this.mDragBlackBlurLeft.setVisibility(0);
            this.mDragBlackBlurRight.setVisibility(8);
            this.mDragBlackBlurLeft.setAlpha(currentAlpha);
            this.mDragBlackBlurRight.setAlpha(0.0f);
            return;
        }
        this.mDragBlackBlurLeft.setVisibility(8);
        this.mDragBlackBlurRight.setVisibility(0);
        this.mDragBlackBlurLeft.setAlpha(0.0f);
        this.mDragBlackBlurRight.setAlpha(currentAlpha);
    }

    private boolean hideHandleInVivoMultiTaskIfNeed() {
        return this.mDividerConfig.mIsSupportRemoveAsso && !this.mDividerConfig.mIsDraggable && isVivoMultiTaskScene();
    }

    private int getDividerRegionWidth() {
        if (!this.mDividerConfig.mIsSupportRemoveAsso || !isVivoMultiTaskScene()) {
            return this.mDividerWidth;
        }
        return Math.max(this.mAssoButtonWidth, this.mDividerWidth);
    }

    private int getHandleNormalMarginStart() {
        if (!this.mDividerConfig.mIsSupportRemoveAsso || !isVivoMultiTaskScene()) {
            return 0;
        }
        return (this.mAssoButtonWidth / 2) - (this.mDividerWidth / 2);
    }

    private int getFormattedHalfValue(int value) {
        return (int) ((value / 2.0f) + 0.5f);
    }

    private void showNavOccupy() {
        this.mNavOccupy.setVisibility(0);
        this.mNavOccupy.setBackgroundColor(this.mDividerConfig.mNavOccupyColor);
        this.mNavOccupy.setAlpha(1.0f);
    }

    private void updateAssoBtnImgIfNeed() {
        if (!this.mDividerConfig.mIsSupportRemoveAsso || !isVivoMultiTaskScene()) {
            this.mAssoButton.setVisibility(8);
            return;
        }
        this.mAssoButton.setVisibility(0);
        if (this.mDividerConfig.mIsInAssoState) {
            this.mAssoButton.setImageResource(50465918);
        } else {
            this.mAssoButton.setImageResource(50465921);
        }
    }

    private void setMlandsAssoState() {
        if (this.mDividerConfig.mIsInAssoState) {
            this.mAssoButton.setImageResource(50465921);
            this.mDividerCallBack.setMlandsAssoState(0);
            this.mDividerCallBack.showAssoTip(0);
        } else {
            this.mAssoButton.setImageResource(50465918);
            this.mDividerCallBack.setMlandsAssoState(1);
            this.mDividerCallBack.showAssoTip(1);
        }
        this.mDividerConfig.mIsInAssoState = true ^ this.mDividerConfig.mIsInAssoState;
    }

    public void onNavHeightChanged(int height, int navPos, boolean isNavVisible) {
        if (this.mDividerConfig.mNavHeight == height && this.mDividerConfig.mNavPos == navPos && this.mDividerConfig.mIsNavVisible == isNavVisible) {
            return;
        }
        this.mDividerConfig.mNavHeight = height;
        this.mDividerConfig.mNavPos = navPos;
        this.mDividerConfig.mIsNavVisible = isNavVisible;
        if (this.mDividerVisible && !this.mMax && !inDragFullFloatingState() && (isNormalScene() || isVerticalSplitScreenBottomTask())) {
            this.mHandler.post(new Runnable() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda21
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onNavHeightChanged$20();
                }
            });
        }
        setWaterSlideScreenSize();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onNavHeightChanged$20() {
        ViewGroup.LayoutParams lineParams = this.mDividerLine.getLayoutParams();
        lineParams.height = getMaxLayoutHeightExceptNavOccupy();
        this.mDividerLine.setLayoutParams(lineParams);
    }

    public void blockDividerMotionEvent() {
        VSlog.d(this.TAG, "blockDividerMotionEvent caller: " + Debug.getCallers(3));
        this.mBlockDividerMotionEvent = true;
    }

    public void unBlockDividerMotionEvent() {
        VSlog.d(this.TAG, "unBlockDividerMotionEvent caller: " + Debug.getCallers(3));
        this.mBlockDividerMotionEvent = false;
    }

    private boolean shouldShowBubble() {
        return this.mBubbleShowCount == 0 && this.mDividerConfig.mIsSupportDragToFull && (!this.mTaskInfoManager.isBubbleTipAttached() || this.mTaskInfoManager.isTaskShowingBubbleTip());
    }

    private boolean isVirtualDevice() {
        return this.mDividerConfig.mDisplayId >= 90000;
    }

    public boolean isInPadMode() {
        return VivoMwUtils.IS_TABLET || isVirtualDevice();
    }

    public void updateDividerSurfaceVisibility(final boolean visible) {
        this.mHandler.post(new Runnable() { // from class: com.vivo.multilands.ui.VivoMultiLandscapeDivider$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateDividerSurfaceVisibility$21(visible);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateDividerSurfaceVisibility$21(boolean visible) {
        if (this.mDividerSurface == null || !this.mDividerSurface.isValid()) {
            return;
        }
        SurfaceControl.Transaction t = new SurfaceControl.Transaction();
        if (visible) {
            t.show(this.mDividerSurface);
        } else {
            t.hide(this.mDividerSurface);
        }
        t.apply();
    }

    public SurfaceControl getDividerSurface() {
        if (this.mDividerSurface == null || !this.mDividerSurface.isValid()) {
            return null;
        }
        return this.mDividerSurface;
    }

    private class MLDividerWindowManager extends WindowlessWindowManager {
        public MLDividerWindowManager(Configuration c, SurfaceControl rootSurface, InputTransferToken hostInputTransferToken) {
            super(c, rootSurface, hostInputTransferToken);
        }

        protected void setTouchRegion(IBinder window, Region region) {
            super.setTouchRegion(window, region);
        }
    }
}
