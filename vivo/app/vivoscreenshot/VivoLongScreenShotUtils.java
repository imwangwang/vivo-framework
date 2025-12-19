package vivo.app.vivoscreenshot;

import android.R;
import android.app.WindowConfiguration;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.util.ArrayMap;
import android.util.MathUtils;
import android.view.InputEventReceiver;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewRootImpl;
import android.view.VivoLongScreenShotViewHelper;
import android.view.WindowManagerGlobal;
import android.widget.AbsListView;
import android.widget.AbsoluteLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import com.vivo.common.utils.VLog;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/* loaded from: classes.dex */
public class VivoLongScreenShotUtils {
    private static final String ANDROID_CAMERA = "com.android.camera";
    private static final long CALL_BACK_TIME_GAP = 50;
    private static final long CALL_BACK_TIME_GAP_FOR_LOAD = 1000;
    private static final int COMMAND_FIND_SCROLL_VIEW = 1;
    private static final int COMMAND_FINISH_SCROLL_VIEW = 4;
    private static final int COMMAND_FORCE_SIMULATE_TOUCH = 0;
    private static final int COMMAND_START_LOAD = 3;
    private static final int COMMAND_START_LOAD_ONLY_LEFT = 19;
    private static final int COMMAND_START_LOAD_ONLY_RIGHT = 11;
    private static final int COMMAND_START_SCROLL_VIEW = 2;
    private static final int COMMAND_START_SCROLL_VIEW_ONLY_LEFT = 18;
    private static final int COMMAND_START_SCROLL_VIEW_ONLY_RIGHT = 10;
    private static final VivoViewContentComparator CONTENT_COMPARATOR = new VivoViewContentComparator();
    private static final boolean DEBUG = true;
    private static final float DEFAULT_HORIZONTAL_PERCENT = 0.4f;
    private static final float DEFAULT_VERTICAL_PERCENT = 0.2f;
    private static final int HOVER_DIS_GAP = 100;
    private static final boolean INPUT_ORIGIN = false;
    private static final int MOVE_DIS_GAP = 50;
    private static final float MOVE_DIS_PERCENT = 0.33333334f;
    private static final int MOVE_MAX_XOFFSET = 50;
    private static final long MOVE_TIMES_FOR_UP_NOT_SCROLL = 5;
    private static final long MOVE_TIME_GAP = 16;
    private static final String TAG = "VivoLongScreenShotUtils";
    private static final float TOUCHX_HORIZONTAL_PERCENT = 0.5f;
    private static final float TOUCHX_VERTICAL_PERCENT = 0.33333334f;
    private static final String VIVO_SMARTSHOT = "com.vivo.smartshot";
    private boolean mBBKLogOpen;
    private View mChildViewForMark;
    private IVivoScreenshotClient mClient;
    private View mFirstMarkView;
    private int mForceMoveDis;
    private float mForceMovePercent;
    private boolean mForceSimulateTouch;
    private long mForceWaitTimeBeforeCallback;
    private H mHandler;
    private Bundle mInfo;
    private boolean mIsLeft;
    private boolean mIsReachBottom;
    private boolean mIsScrollBarEnabledSaved;
    private boolean mIsVivoMagicWindowingMode;
    private boolean mListenToBottomSettings;
    private View mNextRootView;
    private int mPreMarkTop;
    private View mPreScrollView;
    private View mRootView;
    private int mRotation;
    private int mScreenHeight;
    private int mScreenWidth;
    private View mScrollView;
    private int mScrollViewVisibleTop;
    private boolean mStarted;
    private Bundle mState;
    private View mTargetView;
    private int mTouchY;
    private View mUnnormalScrollView;
    private ViewRootImpl mViewRootImpl;
    private int mDisplayId = 0;
    private RootViewInfo[] mLastWindows = null;
    private Object mLockForWindowList = new Object();
    private boolean mNewWindowAdded = false;
    private ArrayList<View> mCandidateScrollViews = new ArrayList<>();
    private ArrayList<View> mBelowSuitableScrollViews = new ArrayList<>();
    private ArrayList<View> mDirtyScrollViews = new ArrayList<>();
    private ArrayList<View> mParentsForScrollView = new ArrayList<>();
    private ArrayList<Rect> mWindows = new ArrayList<>();
    private ArrayMap<View, ScrollViewMark> mScrollViewMarks = new ArrayMap<>();
    private int[] mTempLoc = new int[2];
    private int[] mTempLoc2 = new int[2];
    private Rect mTempRect = new Rect();
    private Rect mTempRect1 = new Rect();
    private Rect mTempRect2 = new Rect();
    private boolean mNeedSameEventTime = true;
    private Map<View, Integer> mLastOverScrollModeMap = new HashMap();
    private int mTouchX = 0;
    private float mEventOffsetX = 0.0f;
    private float mEventOffSetY = 0.0f;
    private int mForceTouchStartX = -1;
    private int mForceTouchStartY = -1;
    private boolean mIsKeepTouchStartY = false;
    private int mMinHeightForScroll = 0;
    private int mMinListHeightForScroll = 0;
    private int mMinDistanceForScroll = 0;
    private float mDefaultScreenRatio = DEFAULT_VERTICAL_PERCENT;
    private float mDefaultTouchXRatio = 0.33333334f;
    private boolean mUnnormal = false;
    private boolean mXOffsetEnable = false;
    private boolean mIsEndEnable = false;
    private boolean mStopDrawEnable = false;
    private boolean mForceNormalMode = false;
    private Object mLock = new Object();
    private Object mLockForClient = new Object();
    private Object mLockForParentView = new Object();
    private Object mLockWindows = new Object();
    private long[] mForceWaitTimes = new long[2];
    private int[] mForceMoveDiss = new int[2];
    private boolean mStopDispatchTouchEvent = false;
    private IBinder.DeathRecipient mDeathRecipient = new IBinder.DeathRecipient() { // from class: vivo.app.vivoscreenshot.VivoLongScreenShotUtils.1
        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            synchronized (VivoLongScreenShotUtils.this.mLockForClient) {
                if (VivoLongScreenShotUtils.this.mClient != null) {
                    VivoLongScreenShotUtils.this.mClient.asBinder().unlinkToDeath(this, 0);
                    VivoLongScreenShotUtils.this.mClient = null;
                }
            }
            VivoLongScreenShotUtils.this.mHandler.sendEmptyMessage(4);
            VLog.w(VivoLongScreenShotUtils.TAG, "smart shot binder died, finish screen scroll");
        }
    };

    private class RootViewInfo {
        String name;
        View root;

        RootViewInfo(String s, View v) {
            this.root = v;
            this.name = s;
        }

        public String toString() {
            return this.name + " " + this.root;
        }
    }

    private class MarkView {
        int markTopPos;
        View markView;

        public MarkView(View view, int top) {
            this.markView = view;
            this.markTopPos = top;
        }
    }

    private class ScrollViewMark {
        int firstViewPos;
        List<MarkView> markChildViewList;
        int markTopPosSelf;
        View scrollView;

        public ScrollViewMark(View view, List<MarkView> childViewList, int topSelf, int first) {
            this.scrollView = view;
            this.markChildViewList = childViewList;
            this.markTopPosSelf = topSelf;
            this.firstViewPos = first;
        }
    }

    public VivoLongScreenShotUtils() {
        VLog.d(TAG, "onCreate");
        this.mHandler = new H();
    }

    public boolean bindConnection(IVivoScreenshotClient binder, int displayId) {
        this.mDisplayId = displayId;
        synchronized (this.mLockForClient) {
            if (this.mClient != null) {
                this.mClient.asBinder().unlinkToDeath(this.mDeathRecipient, 0);
                this.mClient = null;
            }
            if (binder == null) {
                return false;
            }
            this.mClient = binder;
            try {
                this.mClient.asBinder().linkToDeath(this.mDeathRecipient, 0);
                return true;
            } catch (RemoteException e) {
                this.mClient = null;
                VLog.e(TAG, "bindConnection linkToDeath failed", e);
                return false;
            }
        }
    }

    private void unbindConnection() {
        synchronized (this.mLockForClient) {
            if (this.mClient == null) {
                return;
            }
            this.mClient.asBinder().unlinkToDeath(this.mDeathRecipient, 0);
            this.mClient = null;
        }
    }

    public String getWindowName() {
        String windowName = null;
        if (this.mViewRootImpl == null) {
            if (!this.mStarted) {
                initWindowList();
            }
            findSuitableTopRootViews();
        }
        if (this.mViewRootImpl != null && ((windowName = this.mViewRootImpl.mWindowAttributes.getTitle().toString()) == null || "".equals(windowName))) {
            windowName = this.mViewRootImpl.mWindowAttributes.packageName;
        }
        VLog.d(TAG, "getActivityComponent: " + windowName);
        return windowName;
    }

    public void setXOffsetEnable(boolean enable) {
        this.mXOffsetEnable = enable;
    }

    public void setIsEndEnable(boolean enable) {
        this.mIsEndEnable = enable;
    }

    public void setStopDrawEnable(boolean enable) {
        this.mStopDrawEnable = enable;
    }

    public void deliverWindows(Rect[] windows) {
        synchronized (this.mLockWindows) {
            this.mWindows.clear();
            Rect[] rects = {null, null};
            for (Rect window : windows) {
                if (window.left == 0) {
                    if (rects[0] == null) {
                        rects[0] = window;
                    } else if (window.contains(rects[0])) {
                        rects[0] = window;
                    }
                } else if (rects[1] == null) {
                    rects[1] = window;
                } else if (window.contains(rects[1])) {
                    rects[1] = window;
                }
            }
            for (Rect rect : rects) {
                if (rect != null) {
                    this.mWindows.add(rect);
                    VLog.w(TAG, "deliverWindows Rect=:" + rect);
                }
            }
            VLog.w(TAG, "deliverWindows size =" + this.mWindows.size());
        }
    }

    public void setForceMoveDis(int dis, float percent) {
        this.mForceMoveDis = dis;
        this.mForceMovePercent = percent;
    }

    public void setForceStartPos(int x, int y) {
        this.mForceTouchStartX = x;
        this.mForceTouchStartY = y;
    }

    public void setKeepTouchStartY(boolean keepTouchStartY) {
        this.mIsKeepTouchStartY = keepTouchStartY;
    }

    public void setWaitTimeForCallBack(long time) {
        if (time < 0) {
            time = 0;
        }
        this.mForceWaitTimeBeforeCallback = time;
        VLog.d(TAG, "mForceWaitTimeBeforeCallback:" + this.mForceWaitTimeBeforeCallback);
    }

    public void setListenToBottomSettings() {
        if (!this.mStarted) {
            VLog.w(TAG, "call before start!");
        } else {
            this.mListenToBottomSettings = true;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean longScreenShot(int command, boolean sameEventTime) throws Resources.NotFoundException, NoSuchMethodException, ClassNotFoundException, SecurityException {
        int windowSize;
        VLog.d(TAG, "longScreenShot command = " + command);
        this.mIsLeft = false;
        if (command == 18) {
            this.mIsLeft = true;
            command = 2;
        }
        if (command == 10) {
            this.mIsLeft = false;
            command = 2;
        }
        if (command == 19) {
            this.mIsLeft = true;
            command = 3;
        }
        if (command == 11) {
            this.mIsLeft = false;
            command = 3;
        }
        VLog.d(TAG, "mIsLeft: " + this.mIsLeft);
        switch (command) {
            case 0:
            case 1:
                synchronized (this.mLock) {
                    while (this.mStarted && this.mScrollView != null) {
                        VLog.w(TAG, "already in a scrolling process, call finish");
                        if (!this.mHandler.hasMessages(4)) {
                            this.mHandler.sendEmptyMessage(4);
                        }
                        try {
                            this.mLock.wait();
                        } catch (InterruptedException e) {
                            VLog.w(TAG, e);
                        }
                    }
                }
                init(sameEventTime);
                resetParametersForFold();
                VLog.d(TAG, "findTopSuitableRootView: " + this.mRootView);
                if (this.mRootView == null || this.mRootView.getVisibility() != 0) {
                    return false;
                }
                this.mTargetView = this.mRootView;
                this.mUnnormal = false;
                boolean hasNextScrollView = false;
                if (this.mNextRootView != null) {
                    View scrollView = findScrollView(this.mNextRootView, !this.mIsLeft);
                    if (scrollView == null) {
                        scrollView = findUnnormalScrollView(this.mNextRootView, !this.mIsLeft);
                    }
                    if (scrollView != null) {
                        hasNextScrollView = true;
                    }
                }
                this.mScrollView = findScrollView(this.mRootView, this.mIsLeft);
                if (this.mScrollView == null && (command == 0 || !this.mBelowSuitableScrollViews.isEmpty())) {
                    this.mScrollView = this.mTargetView;
                    this.mForceSimulateTouch = true;
                }
                if (this.mScrollView == null) {
                    this.mScrollView = findUnnormalScrollView(this.mRootView, this.mIsLeft);
                    if (this.mScrollView != null) {
                        this.mUnnormal = true;
                    }
                }
                if (this.mScrollView == null) {
                    VLog.d(TAG, "no view can scroll here");
                    return false;
                }
                findParentsForScrollView();
                VLog.d(TAG, "findScrollView : " + this.mScrollView + " mForceSimulateTouch = " + this.mForceSimulateTouch);
                boolean isDropDownHover = checkIsDropDownHover();
                VLog.d(TAG, "checkIsDropDownHover " + isDropDownHover);
                if (this.mState == null) {
                    this.mState = new Bundle();
                }
                this.mState.putBoolean("isDropDownHover", isDropDownHover);
                RootViewInfo rootView = null;
                RootViewInfo nextView = null;
                if (this.mRootView != null || this.mNextRootView != null) {
                    for (int i = 0; i < this.mLastWindows.length; i++) {
                        if (this.mRootView == this.mLastWindows[i].root) {
                            rootView = this.mLastWindows[i];
                        }
                        if (this.mNextRootView == this.mLastWindows[i].root) {
                            nextView = this.mLastWindows[i];
                        }
                    }
                }
                if (this.mIsLeft) {
                    this.mState.putBoolean("isLeftCanScroll", true);
                    this.mState.putBoolean("isRightCanScroll", hasNextScrollView);
                    this.mState.putString("LeftView", rootView == null ? "" : rootView.name);
                    this.mState.putString("RightView", nextView == null ? "" : nextView.name);
                } else {
                    this.mState.putBoolean("isLeftCanScroll", hasNextScrollView);
                    this.mState.putBoolean("isRightCanScroll", true);
                    this.mState.putString("LeftView", nextView == null ? "" : nextView.name);
                    this.mState.putString("RightView", rootView == null ? "" : rootView.name);
                }
                this.mState.putBoolean("isSplittingMode", (this.mWindows.size() == 2 || this.mIsVivoMagicWindowingMode) && !this.mForceNormalMode);
                if (this.mWindows.size() == 2 && !this.mForceNormalMode) {
                    this.mState.putInt("splitX", this.mWindows.get(1).left);
                }
                synchronized (this.mLockForClient) {
                    if (this.mClient == null) {
                        VLog.w(TAG, "fail for no client bound");
                        return false;
                    }
                    try {
                        this.mClient.notifyState(this.mState);
                    } catch (RemoteException e2) {
                        VLog.e(TAG, "notifyState ", e2);
                    }
                    this.mHandler.sendEmptyMessage(0);
                    return true;
                }
            case 2:
                saveParametersForFold();
                synchronized (this.mLockWindows) {
                    windowSize = this.mWindows.size();
                }
                if (windowSize == 2) {
                    init(sameEventTime);
                    VLog.d(TAG, "findTopSuitableRootView: " + this.mRootView);
                    if (this.mRootView == null || this.mRootView.getVisibility() != 0) {
                        return false;
                    }
                    this.mTargetView = this.mRootView;
                    this.mUnnormal = false;
                    this.mScrollView = findScrollView(this.mRootView, this.mIsLeft);
                    if (this.mScrollView == null && (command == 0 || !this.mBelowSuitableScrollViews.isEmpty())) {
                        this.mScrollView = this.mTargetView;
                        this.mForceSimulateTouch = true;
                    }
                    if (this.mScrollView == null) {
                        this.mScrollView = findUnnormalScrollView(this.mRootView, this.mIsLeft);
                        if (this.mScrollView != null) {
                            this.mUnnormal = true;
                        }
                    }
                    if (this.mScrollView == null) {
                        VLog.d(TAG, "no view can scroll here");
                        return false;
                    }
                    findParentsForScrollView();
                    VLog.d(TAG, "findScrollView : " + this.mScrollView + " mForceSimulateTouch = " + this.mForceSimulateTouch);
                }
                this.mHandler.sendEmptyMessage(1);
                return true;
            case 3:
                this.mHandler.sendEmptyMessage(2);
                return true;
            case 4:
                unbindConnection();
                this.mHandler.sendEmptyMessage(4);
                return true;
            default:
                return true;
        }
    }

    private class H extends Handler {
        public static final int MSG_FIND_SCROLL_VIEW = 0;
        public static final int MSG_FINISH_SCROLL_VIEW = 4;
        public static final int MSG_LOAD_VIEW = 2;
        public static final int MSG_SCROLL_VIEW = 1;
        public static final int MSG_SEND_BACK_INFO = 3;

        public H() {
            super(Looper.getMainLooper());
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws Throwable {
            try {
                switch (msg.what) {
                    case 0:
                        if (VivoLongScreenShotUtils.this.mScrollView != null && VivoLongScreenShotUtils.this.mScrollView.getVisibility() == 0 && !VivoLongScreenShotUtils.this.mForceSimulateTouch) {
                            VivoLongScreenShotUtils.this.disableScrollStateForAll();
                            return;
                        }
                        return;
                    case 1:
                    case 2:
                        boolean needFastSlide = msg.what != 1;
                        if (VivoLongScreenShotUtils.this.mScrollView != null && VivoLongScreenShotUtils.this.mScrollView.getVisibility() == 0) {
                            if ((VivoLongScreenShotUtils.this.mRootView != null && VivoLongScreenShotUtils.this.mRootView.getDisplay() == null) || VivoLongScreenShotUtils.this.mRootView.getDisplay().getDisplayId() != VivoLongScreenShotUtils.this.mDisplayId) {
                                VLog.w(VivoLongScreenShotUtils.TAG, "not attached to window or display has changed " + VivoLongScreenShotUtils.this.mRootView.getDisplay() + ", " + VivoLongScreenShotUtils.this.mDisplayId);
                                Bundle tmpState = new Bundle();
                                tmpState.putBoolean("isNotAttach", true);
                                synchronized (VivoLongScreenShotUtils.this.mLockForClient) {
                                    try {
                                    } catch (RemoteException e) {
                                        VLog.e(VivoLongScreenShotUtils.TAG, "notifyState ", e);
                                    }
                                    if (VivoLongScreenShotUtils.this.mClient == null) {
                                        VLog.w(VivoLongScreenShotUtils.TAG, "fail for no client bound");
                                        return;
                                    } else {
                                        VivoLongScreenShotUtils.this.mClient.notifyState(tmpState);
                                        return;
                                    }
                                }
                            }
                            if (hasMessages(3)) {
                                return;
                            }
                            VivoLongScreenShotUtils.this.mNewWindowAdded = VivoLongScreenShotUtils.this.checkIsSetNewWindow();
                            int stepDis = VivoLongScreenShotUtils.this.computeMoveStepDis(needFastSlide);
                            if (stepDis == 0) {
                                VLog.w(VivoLongScreenShotUtils.TAG, "get move dis == 0!");
                                return;
                            }
                            VivoLongScreenShotUtils.this.doMarkBeforeScroll();
                            long slideTime = VivoLongScreenShotUtils.this.scrollByStep(stepDis, needFastSlide);
                            VivoLongScreenShotUtils.this.disableScrollStateForUnnormal();
                            Message callbackMsg = obtainMessage(3);
                            callbackMsg.arg1 = needFastSlide ? -1 : stepDis;
                            callbackMsg.arg2 = needFastSlide ? 1 : 0;
                            long delayMillis = (needFastSlide ? 1000L : VivoLongScreenShotUtils.CALL_BACK_TIME_GAP) + slideTime + (VivoLongScreenShotUtils.this.mIsLeft ? VivoLongScreenShotUtils.this.mForceWaitTimes[0] : VivoLongScreenShotUtils.this.mForceWaitTimes[1]);
                            sendMessageDelayed(callbackMsg, delayMillis);
                            return;
                        }
                        return;
                    case 3:
                        VivoLongScreenShotUtils.this.sendBackInfo(msg.arg1, msg.arg2);
                        return;
                    case 4:
                        VLog.d(VivoLongScreenShotUtils.TAG, "MSG_FINISH_SCROLL_VIEW");
                        synchronized (VivoLongScreenShotUtils.this.mLock) {
                            if (VivoLongScreenShotUtils.this.mScrollView == null) {
                                return;
                            }
                            VivoLongScreenShotUtils.this.finish(false);
                            VivoLongScreenShotUtils.this.mLock.notify();
                            return;
                        }
                    default:
                        return;
                }
            } catch (Exception e2) {
                VLog.e(VivoLongScreenShotUtils.TAG, "handleMessage", e2);
            }
            VLog.e(VivoLongScreenShotUtils.TAG, "handleMessage", e2);
        }
    }

    private void init(boolean sameEventTime) throws Resources.NotFoundException {
        VLog.d(TAG, "init");
        this.mStarted = true;
        this.mNeedSameEventTime = sameEventTime;
        resetRecord();
        this.mBBKLogOpen = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes");
        initInfo();
    }

    private void resetRecord() {
        VLog.d(TAG, "resetRecord");
        this.mViewRootImpl = null;
        this.mRootView = null;
        this.mTargetView = null;
        this.mScrollView = null;
        this.mPreScrollView = null;
        this.mChildViewForMark = null;
        this.mLastWindows = null;
        this.mScrollViewVisibleTop = 0;
        this.mPreMarkTop = 0;
        this.mForceMoveDis = 0;
        this.mForceMovePercent = 0.0f;
        this.mForceTouchStartX = -1;
        this.mForceTouchStartY = -1;
        this.mForceWaitTimeBeforeCallback = 0L;
        this.mForceSimulateTouch = false;
        this.mListenToBottomSettings = false;
        this.mCandidateScrollViews.clear();
        this.mBelowSuitableScrollViews.clear();
        this.mDirtyScrollViews.clear();
        synchronized (this.mLockForParentView) {
            this.mParentsForScrollView.clear();
        }
        this.mFirstMarkView = null;
        this.mUnnormalScrollView = null;
        this.mUnnormal = false;
        this.mScrollViewMarks.clear();
        this.mXOffsetEnable = false;
        this.mIsEndEnable = false;
        this.mStopDrawEnable = false;
        this.mIsVivoMagicWindowingMode = false;
        this.mForceNormalMode = false;
        this.mBBKLogOpen = false;
        InputEventReceiver.DEBUG_VIVO_INPUT = false;
        for (View view : this.mLastOverScrollModeMap.keySet()) {
            setOverScrollMode(view, this.mLastOverScrollModeMap.get(view).intValue());
        }
        this.mLastOverScrollModeMap.clear();
    }

    private void initInfo() throws Resources.NotFoundException {
        initWindowList();
        findSuitableTopRootViews();
        if (this.mRootView == null) {
            return;
        }
        boolean hasNoNav = "1".equals(SystemProperties.get("qemu.hw.mainkeys", "1"));
        if (!hasNoNav) {
            int sysflag = this.mRootView.getWindowSystemUiVisibility();
            hasNoNav |= (sysflag & 2) != 0;
        }
        if (!hasNoNav) {
            Configuration configuration = this.mRootView.getResources().getConfiguration();
            int orientation = configuration.orientation;
            int navHeight = this.mRootView.getContext().getResources().getDimensionPixelSize(R.dimen.notification_badge_size);
            if (orientation == 1) {
                this.mScreenHeight -= navHeight;
            } else {
                this.mScreenWidth -= navHeight;
            }
        }
        Resources res = this.mRootView.getContext().getResources();
        this.mMinListHeightForScroll = res.getDimensionPixelOffset(51119247);
        this.mMinDistanceForScroll = res.getDimensionPixelOffset(51119248);
        this.mMinHeightForScroll = res.getDimensionPixelOffset(51119249);
        VLog.d(TAG, "mMinListHeightForScroll = " + this.mMinListHeightForScroll + " , mMinDistanceForScroll = " + this.mMinDistanceForScroll + " , mMinHeightForScroll = " + this.mMinHeightForScroll);
    }

    private void updateDisplayInfo(View view) {
        Configuration configuration = view.getResources().getConfiguration();
        WindowConfiguration windowConfiguration = configuration.windowConfiguration;
        this.mRotation = windowConfiguration.getRotation();
        Rect screenRect = windowConfiguration.getMaxBounds();
        this.mScreenWidth = screenRect.width();
        this.mScreenHeight = screenRect.height();
        try {
            this.mIsVivoMagicWindowingMode = this.mWindows.size() == 2;
            if (this.mIsVivoMagicWindowingMode && this.mWindows.size() == 1) {
                this.mIsVivoMagicWindowingMode = false;
            }
        } catch (Exception e) {
            this.mIsVivoMagicWindowingMode = this.mWindows.size() == 2;
            VLog.w(TAG, "updateDisplayInfo, exception found: " + e);
        }
        if (this.mRotation == 0 || this.mRotation == 2) {
            this.mDefaultScreenRatio = DEFAULT_VERTICAL_PERCENT;
            this.mDefaultTouchXRatio = 0.33333334f;
        } else {
            this.mDefaultScreenRatio = DEFAULT_HORIZONTAL_PERCENT;
            this.mDefaultTouchXRatio = 0.5f;
        }
        VLog.d(TAG, "updateDisplayInfo view : mDefaultScreenRatio =" + this.mDefaultScreenRatio + " , mDefaultTouchXRatio =" + this.mDefaultTouchXRatio + " , displayrotation =" + this.mRotation + " ,mIsVivoMagicWindowingMode" + this.mIsVivoMagicWindowingMode);
    }

    private void initWindowList() {
        synchronized (this.mLockForWindowList) {
            String[] curWindowNames = WindowManagerGlobal.getInstance().getViewRootNames();
            VLog.d(TAG, "initWindowList getViewRootNum = " + curWindowNames.length);
            this.mLastWindows = new RootViewInfo[curWindowNames.length];
            int index = -1;
            for (int i = 0; i < this.mLastWindows.length; i++) {
                View root = WindowManagerGlobal.getInstance().getRootView(curWindowNames[i]);
                this.mLastWindows[i] = new RootViewInfo(curWindowNames[i], root);
                if (index == -1 && root != null && root.getVisibility() == 0 && root.getDisplay() != null && root.getDisplay().getDisplayId() == this.mDisplayId) {
                    index = i;
                }
                VLog.d(TAG, "initWindowList root view : " + this.mLastWindows[i]);
            }
            if (index != -1) {
                updateDisplayInfo(this.mLastWindows[index].root);
            }
            synchronized (this.mLockWindows) {
                if (this.mWindows.size() == 1 && ((this.mRotation == 1 || this.mRotation == 3) && this.mIsVivoMagicWindowingMode)) {
                    Rect window = this.mWindows.get(this.mWindows.size() - 1);
                    this.mScreenWidth = window.width();
                    this.mScreenHeight = window.height();
                }
            }
        }
    }

    private void getVisibleRectOnScreen(View view) {
        if (view.getGlobalVisibleRect(this.mTempRect)) {
            view.getLocationOnScreen(this.mTempLoc);
            view.getLocationInWindow(this.mTempLoc2);
            int winLeft = this.mTempLoc[0] - this.mTempLoc2[0];
            int winTop = this.mTempLoc[1] - this.mTempLoc2[1];
            this.mTempRect.offset(winLeft, winTop);
            this.mTempRect2.set(0, 0, this.mScreenWidth, this.mScreenHeight);
            this.mTempRect.intersect(this.mTempRect2);
            return;
        }
        this.mTempRect.setEmpty();
    }

    private void findSuitableTopRootViews() {
        synchronized (this.mLockWindows) {
            if (this.mWindows.size() == 2) {
                this.mRootView = findSuitableTopRootView(this.mWindows.get(1).width(), this.mWindows.get(1).height(), false);
                this.mNextRootView = findSuitableTopRootView(this.mWindows.get(0).width(), this.mWindows.get(0).height(), true);
                if (this.mIsLeft) {
                    View rootView = this.mRootView;
                    this.mRootView = this.mNextRootView;
                    this.mNextRootView = rootView;
                }
                VLog.d(TAG, "findSuitableTopRootViews isLeft =" + this.mIsLeft + " , RootView =" + this.mRootView + " NextRootView =" + this.mNextRootView);
                if (this.mRootView == null && this.mNextRootView != null) {
                    this.mIsLeft ^= this.mIsLeft;
                    this.mWindows.clear();
                    this.mRootView = findSuitableTopRootView(this.mScreenWidth, this.mScreenHeight, false);
                    this.mForceNormalMode = true;
                } else {
                    this.mForceNormalMode = false;
                }
            } else {
                this.mRootView = findSuitableTopRootView(this.mScreenWidth, this.mScreenHeight, false);
            }
        }
    }

    private View findSuitableTopRootView(int windowWidth, int windowHight, boolean isLeft) {
        ApplicationInfo appInfo;
        VLog.d(TAG, "findSuitableTopRootView");
        View topView = null;
        synchronized (this.mLockForWindowList) {
            if (this.mLastWindows == null) {
                return null;
            }
            int i = this.mLastWindows.length - 1;
            while (true) {
                if (i < 0) {
                    break;
                }
                View candidate = this.mLastWindows[i].root;
                getVisibleRectOnScreen(candidate);
                if (candidate != null && candidate.getVisibility() == 0 && candidate.getDisplay() != null && candidate.getDisplay().getDisplayId() == this.mDisplayId && VivoLongScreenShotViewHelper.isWindowVisible(candidate)) {
                    int flags = candidate.getViewRootImpl().getWindowFlags();
                    if ((flags & 16) == 0) {
                        synchronized (this.mLockWindows) {
                            if (this.mWindows.size() == 2) {
                                if (isLeft) {
                                    if (this.mTempRect.right > this.mWindows.get(0).right || this.mTempRect.left >= this.mWindows.get(1).left) {
                                    }
                                } else if (this.mTempRect.left < this.mWindows.get(this.mWindows.size() - 1).left) {
                                }
                            }
                            if (!this.mTempRect.isEmpty()) {
                                if (this.mTempRect.width() >= ((int) (windowWidth * this.mDefaultScreenRatio)) && this.mTempRect.height() >= ((int) (windowHight * this.mDefaultScreenRatio)) && (candidate instanceof ViewGroup)) {
                                    topView = candidate;
                                    if ((!this.mIsVivoMagicWindowingMode || (findScrollView(candidate, this.mIsLeft) != null && findUnnormalScrollView(candidate, this.mIsLeft) != null)) && ((appInfo = candidate.getContext().getApplicationInfo()) == null || appInfo.packageName == null || (!VIVO_SMARTSHOT.equals(appInfo.packageName) && (!ANDROID_CAMERA.equals(appInfo.packageName) || !this.mLastWindows[i].name.startsWith("Media:") || (candidate instanceof ViewGroup))))) {
                                        VLog.d(TAG, "getVisibleRectOnScreen topView = " + topView);
                                        if (topView.toString().contains("DecorView")) {
                                            break;
                                        }
                                    }
                                }
                                if (this.mTempRect.width() >= windowWidth / 3 && this.mTempRect.top >= windowHight / 3 && this.mTempRect.top < (windowHight / 3) * 2) {
                                    VLog.w(TAG, "find an overlay view = " + candidate);
                                    break;
                                }
                            } else {
                                continue;
                            }
                        }
                    }
                }
                i--;
            }
            if (topView != null) {
                this.mViewRootImpl = topView.getViewRootImpl();
            }
            return topView;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkIsSetNewWindow() {
        RootViewInfo[] lastWindows;
        RootViewInfo[] lastWindows2;
        VLog.d(TAG, "checkIsSetNewWindow");
        synchronized (this.mLockForWindowList) {
            if (this.mLastWindows != null) {
                lastWindows = (RootViewInfo[]) Arrays.copyOf(this.mLastWindows, this.mLastWindows.length);
            } else {
                lastWindows = null;
            }
            String[] curWindowNames = WindowManagerGlobal.getInstance().getViewRootNames();
            RootViewInfo[] curWindows = new RootViewInfo[curWindowNames.length];
            if (lastWindows == null) {
                return curWindows.length != 0;
            }
            for (int i = 0; i < curWindows.length; i++) {
                curWindows[i] = new RootViewInfo(curWindowNames[i], WindowManagerGlobal.getInstance().getRootView(curWindowNames[i]));
                VLog.d(TAG, "checkIsSetNewWindow cur root : " + curWindows[i]);
            }
            this.mLastWindows = curWindows;
            int scrollVisH = getScrollViewVisibleHeight();
            int topLimit = this.mScrollViewVisibleTop + (scrollVisH / 3);
            int bottomLimit = (this.mScrollViewVisibleTop + scrollVisH) - (scrollVisH / 3);
            int length = curWindows.length;
            int i2 = 0;
            while (i2 < length) {
                RootViewInfo curRoot = curWindows[i2];
                boolean find = false;
                if (curRoot == null) {
                    lastWindows2 = lastWindows;
                } else if (curRoot.root == null) {
                    lastWindows2 = lastWindows;
                } else {
                    int length2 = lastWindows.length;
                    int i3 = 0;
                    while (true) {
                        if (i3 >= length2) {
                            lastWindows2 = lastWindows;
                            break;
                        }
                        RootViewInfo lastRoot = lastWindows[i3];
                        lastWindows2 = lastWindows;
                        if (curRoot.root != lastRoot.root) {
                            i3++;
                            lastWindows = lastWindows2;
                        } else {
                            find = true;
                            break;
                        }
                    }
                    if (!find) {
                        VLog.d(TAG, "new view root : " + curRoot);
                        if (curRoot.root.getVisibility() == 0) {
                            int w = curRoot.root.getWidth();
                            getVisibleRectOnScreen(curRoot.root);
                            if (this.mTempRect.top >= topLimit && this.mTempRect.top < bottomLimit && w >= this.mScreenWidth / 3) {
                                VLog.d(TAG, "check is new window set covering scroll area");
                                return true;
                            }
                        }
                    }
                }
                i2++;
                lastWindows = lastWindows2;
            }
            return false;
        }
    }

    private boolean checkIsDropDownHover() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        View result = findHoldingLayout(this.mRootView);
        if (result != null) {
            try {
                VLog.d(TAG, "checkIsDropDownHover findHoldingLayout:" + result);
                Class HoldingLayout = Class.forName("com.vivo.common.animation.HoldingLayout");
                Method method = HoldingLayout.getMethod("isHoldingStateForLongScreenShot", null);
                method.setAccessible(true);
                boolean isHoldingState = ((Boolean) method.invoke(result, new Object[0])).booleanValue();
                return isHoldingState;
            } catch (Exception e) {
                VLog.e(TAG, "checkIsDropDownHover " + e);
                return false;
            }
        }
        return false;
    }

    private View findHoldingLayout(View view) {
        if (view == null || view.getVisibility() != 0) {
            return null;
        }
        if (isHoldingLayout(view.getClass())) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = viewGroup.getChildCount() - 1; i >= 0; i--) {
                View candidate = viewGroup.getChildAt(i);
                View target = findHoldingLayout(candidate);
                if (target != null) {
                    return target;
                }
            }
        }
        return null;
    }

    private boolean isHoldingLayout(Class clazz) {
        return "com.vivo.common.animation.HoldingLayout".equals(clazz.getName()) || (!clazz.equals(Object.class) && isHoldingLayout(clazz.getSuperclass()));
    }

    private View findScrollView(View view, boolean isLeft) {
        this.mCandidateScrollViews.clear();
        this.mBelowSuitableScrollViews.clear();
        View result = null;
        findScrollViewTraversal(view, isLeft);
        if (this.mCandidateScrollViews.size() > 0) {
            View result2 = this.mCandidateScrollViews.remove(0);
            result = result2;
        }
        this.mCandidateScrollViews.addAll(this.mBelowSuitableScrollViews);
        return result;
    }

    private void findScrollViewTraversal(View view, boolean isLeft) {
        if (view == null || view.getVisibility() != 0) {
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = viewGroup.getChildCount() - 1; i >= 0; i--) {
                View candidate = viewGroup.getChildAt(i);
                findScrollViewTraversal(candidate, isLeft);
            }
        }
        if (isSuitableScrollView(view, isLeft)) {
            this.mCandidateScrollViews.add(view);
        }
    }

    private boolean isSuitableScrollView(View view, boolean isLeft) {
        if (this.mDirtyScrollViews.contains(view) || !view.canScrollVertically(1)) {
            return false;
        }
        int width = this.mScreenWidth;
        int height = this.mScreenHeight;
        synchronized (this.mLockWindows) {
            if (this.mIsVivoMagicWindowingMode && this.mWindows.size() == 2) {
                if (!isLeft) {
                    width = this.mWindows.get(1).width();
                    height = this.mWindows.get(1).height();
                } else {
                    width = this.mWindows.get(0).width();
                    height = this.mWindows.get(0).height();
                }
            }
        }
        int minWidth = (int) (width * this.mDefaultScreenRatio);
        int minHeight = (int) (height * this.mDefaultScreenRatio);
        if (view.getWidth() < minWidth || view.getHeight() < minHeight) {
            return false;
        }
        getVisibleRectOnScreen(view);
        if (!this.mTempRect.isEmpty() && this.mTempRect.width() >= minWidth && this.mTempRect.height() >= minHeight) {
            synchronized (this.mLockWindows) {
                if (this.mIsVivoMagicWindowingMode && this.mWindows.size() == 2) {
                    if (!this.mIsLeft) {
                        if (!this.mWindows.get(1).contains(this.mTempRect)) {
                            return false;
                        }
                    } else if (!this.mWindows.get(0).contains(this.mTempRect)) {
                        return false;
                    }
                }
                this.mScrollViewVisibleTop = this.mTempRect.top;
                return true;
            }
        }
        if (!this.mTempRect.isEmpty() && this.mTempLoc[1] + view.getHeight() > this.mTempRect.bottom) {
            this.mBelowSuitableScrollViews.add(view);
            VLog.d(TAG, "find belowSuitableScrollView = " + view);
        }
        return false;
    }

    private boolean jugdeScrollableView(View view) {
        return isListView(view) || isScrollingView(view) || (view instanceof ScrollView) || isRecyclerView(view.getClass()) || isNestedView(view.getClass()) || isCoordinatorLayoutView(view.getClass()) || isWebView(view.getClass());
    }

    private View findUnnormalScrollView(View view, boolean isLeft) {
        this.mCandidateScrollViews.clear();
        findUnnormalScrollViewTraversal(view, isLeft);
        if (this.mCandidateScrollViews.size() > 0) {
            findSuitableUnnormalScrollView(this.mCandidateScrollViews);
        }
        return this.mUnnormalScrollView;
    }

    private void findSuitableUnnormalScrollView(List<View> scrollViews) {
        if (!scrollViews.isEmpty()) {
            while (scrollViews.size() > 0) {
                View view = scrollViews.remove(0);
                if (this.mUnnormalScrollView == null || jugdeScrollableView(view)) {
                    this.mUnnormalScrollView = view;
                    if (jugdeScrollableView(view)) {
                        return;
                    }
                }
            }
        }
    }

    private void findUnnormalScrollViewTraversal(View view, boolean isLeft) {
        if (view == null || view.getVisibility() != 0) {
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = viewGroup.getChildCount() - 1; i >= 0; i--) {
                View candidate = viewGroup.getChildAt(i);
                findUnnormalScrollViewTraversal(candidate, isLeft);
            }
        }
        if (isSuitableUnnormalScrollView(view, isLeft) && (view instanceof ViewGroup)) {
            this.mCandidateScrollViews.add(view);
        }
    }

    private boolean jugdeUnnormalScrollableView(View view) {
        int width = view.getWidth();
        int screenWidth = this.mScreenWidth;
        synchronized (this.mLockWindows) {
            if (this.mIsVivoMagicWindowingMode && this.mWindows.size() == 2) {
                screenWidth = this.mIsLeft ? this.mWindows.get(0).width() : this.mWindows.get(1).width();
            }
        }
        if (screenWidth > 0 && width < screenWidth / 2) {
            return false;
        }
        int height = view.getHeight();
        if (view instanceof ScrollView) {
            if (height < this.mMinHeightForScroll && isInvalidlDistanceForScroll(view, height)) {
                return false;
            }
        } else if (height < this.mMinListHeightForScroll) {
            Rect rect = new Rect();
            view.getBoundsOnScreen(rect, true);
            int bottom = rect.bottom;
            int screenHeight = this.mScreenHeight;
            if (screenHeight - rect.bottom > this.mMinListHeightForScroll || bottom < ((int) (screenHeight * this.mDefaultScreenRatio))) {
                return false;
            }
        }
        VLog.v(TAG, "find UnnormalScrollView =" + view + " : mScreenWidght=" + screenWidth + ", width =" + width);
        return true;
    }

    private boolean isInvalidlDistanceForScroll(View view, int height) {
        int scrollExtent = VivoLongScreenShotViewHelper.computeVerticalScrollExtent(view);
        int scrollDistance = (VivoLongScreenShotViewHelper.computeVerticalScrollRange(view) - scrollExtent) * height;
        int minDistance = this.mMinDistanceForScroll * scrollExtent;
        return scrollDistance < minDistance;
    }

    private boolean canScrollVertically(View view) {
        if (view.canScrollVertically(1) || view.canScrollVertically(-1)) {
            return true;
        }
        return false;
    }

    private boolean isSuitableUnnormalScrollView(View view, boolean isLeft) {
        if (!jugdeUnnormalScrollableView(view)) {
            return false;
        }
        int width = this.mScreenWidth;
        int height = this.mScreenHeight;
        synchronized (this.mLockWindows) {
            if (this.mIsVivoMagicWindowingMode && this.mWindows.size() == 2) {
                if (this.mIsLeft) {
                    width = this.mWindows.get(0).width();
                    height = this.mWindows.get(0).height();
                } else {
                    width = this.mWindows.get(1).width();
                    height = this.mWindows.get(1).height();
                }
            }
        }
        int minWidth = (int) (width * this.mDefaultScreenRatio);
        int minHeight = (int) (height * this.mDefaultScreenRatio);
        if (view.getWidth() < minWidth || view.getHeight() < minHeight) {
            return false;
        }
        getVisibleRectOnScreen(view);
        if (this.mTempRect.isEmpty() || this.mTempRect.width() < minWidth || this.mTempRect.height() < minHeight) {
            return false;
        }
        synchronized (this.mLockWindows) {
            if (this.mIsVivoMagicWindowingMode && this.mWindows.size() == 2) {
                if (isLeft) {
                    if (!this.mWindows.get(0).contains(this.mTempRect) || this.mTempRect.right > this.mWindows.get(1).left) {
                        return false;
                    }
                } else if (!this.mWindows.get(1).contains(this.mTempRect)) {
                    return false;
                }
            }
            this.mScrollViewVisibleTop = this.mTempRect.top;
            return true;
        }
    }

    private boolean isRegularView(View view) {
        boolean result = isListView(view);
        if (result) {
            VLog.d(TAG, "isListView: " + result);
            return result;
        }
        boolean result2 = isRecyclerView(view.getClass());
        if (result2) {
            VLog.d(TAG, "isRecyclerView: " + result2);
        }
        return result2;
    }

    private boolean isListView(View view) {
        return (view instanceof AbsListView) || (view instanceof ListView);
    }

    private boolean isScrollingView(View view) {
        return isClassesContainsTarget(view.getClass().getInterfaces(), "widget.ScrollingView") || isClassesContainsTarget(view.getClass().getInterfaces(), "view.NestedScrollingParent");
    }

    private boolean isClassesContainsTarget(Class[] classes, String name) {
        if (classes == null) {
            return false;
        }
        for (Class clz : classes) {
            if (clz.getName().contains(name)) {
                return true;
            }
        }
        return false;
    }

    private boolean isRecyclerView(Class clazz) {
        return "android.support.v7.widget.RecyclerView".equals(clazz.getName()) || "com.android.internal.widget.RecyclerView".equals(clazz.getName()) || "androidx.recyclerview.widget.RecyclerView".equals(clazz.getName()) || (!clazz.equals(Object.class) && isRecyclerView(clazz.getSuperclass()));
    }

    private boolean isNestedView(Class clazz) {
        return "android.support.v4.widget.NestedScrollView".equals(clazz.getName()) || (!clazz.equals(Object.class) && isNestedView(clazz.getSuperclass()));
    }

    private boolean isWebView(Class clazz) {
        return clazz.getName().contains("WebView") || (!clazz.equals(Object.class) && isWebView(clazz.getSuperclass()));
    }

    private boolean isCoordinatorLayoutView(Class clazz) {
        return clazz.getName().contains("CoordinatorLayout") || (!clazz.equals(Object.class) && isCoordinatorLayoutView(clazz.getSuperclass()));
    }

    private int getScrollViewVisibleHeight() {
        getVisibleRectOnScreen(this.mScrollView);
        this.mScrollViewVisibleTop = this.mTempRect.top;
        int visibleHeight = this.mTempRect.bottom - this.mTempRect.top;
        return visibleHeight;
    }

    private int calculateMinusGap() {
        int visibleHeight = getScrollViewVisibleHeight();
        if (visibleHeight < this.mScreenHeight / 2) {
            Iterator<View> it = this.mParentsForScrollView.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                View view = it.next();
                getVisibleRectOnScreen(view);
                int height = this.mTempRect.bottom - this.mTempRect.top;
                if (height >= this.mScreenHeight / 2) {
                    this.mScrollView = view;
                    this.mScrollViewVisibleTop = this.mTempRect.top;
                    break;
                }
            }
        }
        float percent = 0.33333334f;
        if (this.mForceMovePercent > 0.0f && this.mForceMovePercent < 1.0f) {
            percent = this.mForceMovePercent;
        }
        int minusGap = (int) (visibleHeight * percent);
        VLog.d(TAG, "calculateMinusGap = " + minusGap);
        return minusGap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int computeMoveStepDis(boolean fastSlide) {
        int moveStepDis;
        if (fastSlide) {
            moveStepDis = 100;
        } else {
            moveStepDis = calculateMinusGap();
        }
        int forceMoveDis = this.mIsLeft ? this.mForceMoveDiss[0] : this.mForceMoveDiss[1];
        if (forceMoveDis > 0) {
            moveStepDis = forceMoveDis;
        }
        int moveStepDis2 = moveStepDis - (moveStepDis % 50);
        VLog.d(TAG, "computeDis = " + moveStepDis2 + " getScrollViewVisibleHeight = " + getScrollViewVisibleHeight());
        return moveStepDis2;
    }

    private int getTouchStartPos(int dis, boolean fastSlide) {
        if (this.mForceTouchStartY != -1) {
            int startPos = this.mForceTouchStartY;
            return startPos;
        }
        int startPos2 = this.mScrollViewVisibleTop;
        return (startPos2 + getScrollViewVisibleHeight()) - ((getScrollViewVisibleHeight() - dis) / 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doMarkBeforeScroll() {
        if (this.mScrollView == null) {
            return;
        }
        this.mScrollViewMarks.clear();
        doMarkForScrollView(this.mScrollView);
        Iterator<View> iterator = this.mCandidateScrollViews.iterator();
        while (iterator.hasNext()) {
            doMarkForScrollView(iterator.next());
        }
    }

    private void doMarkForScrollView(View scrollView) {
        List<MarkView> markChildViewList = null;
        int firstTop = 0;
        if ((scrollView instanceof ViewGroup) && !(scrollView instanceof ScrollView) && !(scrollView instanceof AbsoluteLayout) && !isNestedView(scrollView.getClass()) && !isWebView(scrollView.getClass()) && ((ViewGroup) scrollView).getChildCount() > 0) {
            ViewGroup viewGroup = (ViewGroup) scrollView;
            if (scrollView != this.mTargetView) {
                markChildViewList = findVisibleChildMarkViewInScrollView(viewGroup);
                if (markChildViewList.isEmpty()) {
                    View child = viewGroup.getChildAt(viewGroup.getChildCount() - 1);
                    markChildViewList.add(new MarkView(child, 0));
                }
            } else {
                markChildViewList = new ArrayList();
                View markChildView = findChildMarkView(viewGroup);
                if (markChildView != null) {
                    markChildViewList.add(new MarkView(markChildView, 0));
                }
            }
        }
        scrollView.getLocationOnScreen(this.mTempLoc);
        int markTopSelf = VivoLongScreenShotViewHelper.computeVerticalScrollOffset(scrollView) - this.mTempLoc[1];
        if (markChildViewList != null && !markChildViewList.isEmpty()) {
            for (int i = 0; i < markChildViewList.size(); i++) {
                MarkView markView = markChildViewList.get(i);
                markView.markView.getLocationOnScreen(this.mTempLoc);
                markView.markTopPos = this.mTempLoc[1];
            }
        }
        if (isWebView(scrollView.getClass())) {
            if (this.mFirstMarkView == null) {
                this.mFirstMarkView = scrollView;
            }
            View topView = null;
            if (this.mFirstMarkView instanceof ViewGroup) {
                topView = ((ViewGroup) this.mFirstMarkView).getChildAt(0);
            }
            int[] location = new int[2];
            if (topView != null) {
                topView.getLocationOnScreen(location);
            } else {
                this.mFirstMarkView.getLocationOnScreen(location);
            }
            firstTop = location[1];
        }
        this.mScrollViewMarks.put(scrollView, new ScrollViewMark(scrollView, markChildViewList, markTopSelf, firstTop));
        VLog.d(TAG, "scrollView = " + scrollView + " mChildViewForMark = " + markChildViewList + " markTopSelf = " + markTopSelf + " firstTop = " + firstTop + " LocationOnScreen=" + this.mTempLoc[0] + "," + this.mTempLoc[1]);
    }

    private View findChildMarkView(ViewGroup viewGroup) {
        View candidate;
        int childCount = viewGroup.getChildCount();
        for (int i = childCount - 1; i >= 0; i--) {
            View child = viewGroup.getChildAt(i);
            if (child != null && child.getVisibility() == 0) {
                if ((child instanceof ViewGroup) && (candidate = findChildMarkView((ViewGroup) child)) != null) {
                    return candidate;
                }
                if (!(child instanceof ViewGroup) && !child.toString().contains("status") && !child.toString().contains("navigation")) {
                    getVisibleRectOnScreen(child);
                    if (!this.mTempRect.isEmpty()) {
                        return child;
                    }
                }
            }
        }
        return null;
    }

    private List<MarkView> findVisibleChildMarkViewInScrollView(ViewGroup viewGroup) {
        List<MarkView> childList = new ArrayList<>();
        int childCount = viewGroup.getChildCount();
        for (int i = childCount - 1; i >= 0; i--) {
            View child = viewGroup.getChildAt(i);
            if (child != null && child.getVisibility() == 0) {
                getVisibleRectOnScreen(child);
                if (!this.mTempRect.isEmpty()) {
                    childList.add(new MarkView(child, 0));
                }
            }
        }
        return childList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long scrollByStep(int dis, boolean fastSlide) {
        if (this.mForceTouchStartX != -1) {
            this.mTouchX = this.mForceTouchStartX;
        } else {
            int winLeft = 0;
            int winTop = 0;
            if (this.mScrollView.getGlobalVisibleRect(this.mTempRect)) {
                this.mScrollView.getLocationOnScreen(this.mTempLoc);
                this.mScrollView.getLocationInWindow(this.mTempLoc2);
                winLeft = this.mTempLoc[0] - this.mTempLoc2[0];
                winTop = this.mTempLoc[1] - this.mTempLoc2[1];
                this.mTempRect2.set(0, 0, this.mScreenWidth, this.mScreenHeight);
                this.mTempRect.intersect(this.mTempRect2);
            } else {
                this.mTempRect.setEmpty();
            }
            int viewLeft = this.mTempRect.left > 0 ? this.mTempRect.left : 0;
            int viewRight = this.mTempRect.right < this.mScreenWidth ? this.mTempRect.right : this.mScreenWidth;
            this.mTouchX = ((int) ((viewRight - viewLeft) * this.mDefaultTouchXRatio)) + viewLeft + winLeft;
            synchronized (this.mLockWindows) {
                if (this.mIsLeft && this.mWindows.size() == 2) {
                    this.mTouchX = ((int) (this.mWindows.get(1).left * this.mDefaultTouchXRatio)) + viewLeft;
                    this.mEventOffsetX = this.mWindows.get(0).left;
                } else {
                    this.mEventOffsetX = -winLeft;
                }
            }
            this.mEventOffSetY = -winTop;
        }
        int winLeft2 = getTouchStartPos(dis, fastSlide);
        this.mTouchY = winLeft2;
        if (!fastSlide) {
            long slideTime = simulateSlide(this.mTargetView, dis);
            return slideTime;
        }
        long slideTime2 = simulateFastSlide(this.mTargetView, dis);
        return slideTime2;
    }

    private long simulateSlide(View view, int dis) {
        VLog.d(TAG, "simulateSlide " + dis + ", " + this.mNeedSameEventTime);
        if (this.mNeedSameEventTime) {
            long downTime = SystemClock.uptimeMillis();
            simulateTouchEvent(view, 0, downTime, 0L, 0);
            long slideTime = 0 + MOVE_TIME_GAP;
            long slideTime2 = slideTime + simulateConstantMove(view, dis, downTime, slideTime);
            simulateTouchEvent(view, 1, downTime, slideTime2, 0);
            return slideTime2;
        }
        long downTime2 = SystemClock.uptimeMillis();
        simulateTouchEvent(view, 0, downTime2, 0L, 0);
        long slideTime3 = 0 + MOVE_TIME_GAP;
        long slideTime4 = slideTime3 + simulateConstantMove(view, dis + 50, downTime2, slideTime3);
        for (int i = 0; i < MOVE_TIMES_FOR_UP_NOT_SCROLL; i++) {
            simulateTouchEvent(view, 2, downTime2, slideTime4, 0);
            slideTime4 += MOVE_TIME_GAP;
        }
        simulateTouchEvent(view, 1, downTime2, slideTime4, 0);
        return slideTime4;
    }

    private long simulateFastSlide(View view, int dis) {
        VLog.d(TAG, "simulateFastSlide " + dis);
        boolean tmpSameTime = this.mNeedSameEventTime;
        this.mNeedSameEventTime = false;
        long downTime = SystemClock.uptimeMillis();
        simulateTouchEvent(view, 0, downTime, 0L, 0);
        long slideTime = 0 + MOVE_TIME_GAP;
        long slideTime2 = slideTime + simulateConstantMove(view, dis, downTime, slideTime);
        simulateTouchEvent(view, 1, downTime, slideTime2, 0);
        this.mNeedSameEventTime = tmpSameTime;
        return slideTime2;
    }

    private long simulateConstantMove(View view, int dis, long downTime, long initOffset) {
        int times = ((int) MathUtils.abs(dis)) / 50;
        for (int i = 0; i < times; i++) {
            simulateTouchEvent(view, 2, downTime, (i * MOVE_TIME_GAP) + initOffset, (int) (50 * (dis / MathUtils.abs(dis))));
        }
        return times * MOVE_TIME_GAP;
    }

    private void simulateTouchEvent(final View view, final int event, final long downTime, final long offset, final int deltaDis) {
        if (this.mStopDispatchTouchEvent) {
            return;
        }
        this.mHandler.postDelayed(new Runnable() { // from class: vivo.app.vivoscreenshot.VivoLongScreenShotUtils.2
            @Override // java.lang.Runnable
            public void run() {
                VivoLongScreenShotUtils.this.mTouchY -= deltaDis;
                int xOffset = 0;
                if (VivoLongScreenShotUtils.this.mXOffsetEnable) {
                    Random random = new Random();
                    xOffset = random.nextInt(50);
                }
                long eventTime = VivoLongScreenShotUtils.this.mNeedSameEventTime ? downTime : SystemClock.uptimeMillis();
                MotionEvent motionEvent = MotionEvent.obtain(downTime, eventTime, event, VivoLongScreenShotUtils.this.mTouchX + xOffset, VivoLongScreenShotUtils.this.mTouchY, 0);
                motionEvent.setSource(4098);
                motionEvent.offsetLocation(VivoLongScreenShotUtils.this.mEventOffsetX, VivoLongScreenShotUtils.this.mEventOffSetY);
                view.dispatchTouchEvent(motionEvent);
                VLog.d(VivoLongScreenShotUtils.TAG, "simulateTouchEvent " + MotionEvent.actionToString(event) + " touchX=" + VivoLongScreenShotUtils.this.mTouchX + " touchY=" + VivoLongScreenShotUtils.this.mTouchY + " rawX=" + motionEvent.getRawX() + " eventX=" + motionEvent.getX() + " view=" + view + " offset=" + offset + ", downtime: " + downTime + ", eventTime: " + eventTime);
                motionEvent.recycle();
            }
        }, offset);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disableScrollStateForAll() {
        disableScrollState(this.mScrollView);
        Iterator<View> it = this.mCandidateScrollViews.iterator();
        while (it.hasNext()) {
            View candidate = it.next();
            disableScrollState(candidate);
        }
    }

    private void restoreScrollStateForAll() {
        restoreScrollState(this.mScrollView);
        Iterator<View> it = this.mCandidateScrollViews.iterator();
        while (it.hasNext()) {
            View candidate = it.next();
            restoreScrollState(candidate);
        }
    }

    private void disableScrollState(View view) {
        if (view == null || view == this.mTargetView) {
            return;
        }
        this.mIsScrollBarEnabledSaved = view.isVerticalScrollBarEnabled();
        view.setVerticalScrollBarEnabled(false);
        this.mLastOverScrollModeMap.put(view, Integer.valueOf(view.getOverScrollMode()));
        setOverScrollMode(view, 2);
        VLog.d(TAG, "disableScrollState: " + view);
    }

    private void restoreScrollState(View view) {
        if (view == null || view.getVisibility() != 0 || view == this.mTargetView) {
            return;
        }
        view.setVerticalScrollBarEnabled(this.mIsScrollBarEnabledSaved);
        if (this.mLastOverScrollModeMap.containsKey(view)) {
            setOverScrollMode(view, this.mLastOverScrollModeMap.get(view).intValue());
            this.mLastOverScrollModeMap.remove(view);
        }
        VLog.d(TAG, "restoreScrollState: " + view);
    }

    private int calculateDeltaDis(View scrollView, int[] max) {
        ScrollViewMark scrollViewMark = this.mScrollViewMarks.get(scrollView);
        if (scrollViewMark == null) {
            return 0;
        }
        if (scrollViewMark.markChildViewList != null && !scrollViewMark.markChildViewList.isEmpty()) {
            List<MarkView> views = scrollViewMark.markChildViewList;
            for (int i = 0; i < views.size(); i++) {
                if (isChildOf(views.get(i).markView, scrollViewMark.scrollView)) {
                    MarkView markView = views.get(i);
                    markView.markView.getLocationOnScreen(this.mTempLoc);
                    VLog.d(TAG, "calculateDeltaDis childView = " + views.get(i) + ", markChildView top = " + this.mTempLoc[1] + ", markTopPos = " + markView.markTopPos + ", markView = " + markView.markView);
                    int dis = markView.markTopPos - this.mTempLoc[1];
                    if (dis >= 0) {
                        max[0] = Math.max(max[0], dis);
                        return dis;
                    }
                }
            }
        }
        scrollView.getLocationOnScreen(this.mTempLoc);
        int curTop = VivoLongScreenShotViewHelper.computeVerticalScrollOffset(scrollView) - this.mTempLoc[1];
        int curDis = curTop - scrollViewMark.markTopPosSelf;
        max[0] = Math.max(max[0], curDis);
        VLog.d(TAG, "calculateDeltaDis scrollView = " + scrollView + ", curTop = " + curTop + " , markTopPosSelf = " + scrollViewMark.markTopPosSelf + " , max =" + max[0]);
        if (isWebView(scrollView.getClass())) {
            if (this.mFirstMarkView == null) {
                max[0] = Math.max(max[0], 0);
                return 0;
            }
            View topView = null;
            if (this.mFirstMarkView instanceof ViewGroup) {
                topView = ((ViewGroup) this.mFirstMarkView).getChildAt(0);
            }
            int[] location = new int[2];
            if (topView != null) {
                topView.getLocationOnScreen(location);
                int endY = location[1];
                int dis2 = scrollViewMark.firstViewPos - endY;
                max[0] = Math.max(max[0], dis2);
                VLog.d(TAG, "WebView TopView is not null DeltaDis = " + dis2 + " ,max =" + max[0]);
                return dis2;
            }
            this.mFirstMarkView.getLocationOnScreen(location);
            int endY2 = location[1];
            int dis3 = Math.abs(scrollViewMark.firstViewPos - endY2);
            max[0] = Math.max(max[0], dis3);
            VLog.d(TAG, "WebView TopView is null DeltaDis = " + dis3 + " ,max =" + max[0]);
            return dis3;
        }
        return curDis;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private boolean isChildOf(View child, View view) {
        if (child == null || view == 0 || !(view instanceof ViewParent)) {
            return false;
        }
        for (ViewParent p = child.getParent(); p != null; p = p.getParent()) {
            if (p == ((ViewParent) view)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:70:0x01ab A[PHI: r10 r11 r12 r13
      0x01ab: PHI (r10v8 int) = (r10v5 int), (r10v5 int), (r10v9 int), (r10v9 int) binds: [B:60:0x015b, B:62:0x015f, B:66:0x0185, B:68:0x0189] A[DONT_GENERATE, DONT_INLINE]
      0x01ab: PHI (r11v23 int) = (r11v20 int), (r11v20 int), (r11v24 int), (r11v24 int) binds: [B:60:0x015b, B:62:0x015f, B:66:0x0185, B:68:0x0189] A[DONT_GENERATE, DONT_INLINE]
      0x01ab: PHI (r12v11 int) = (r12v8 int), (r12v8 int), (r12v12 int), (r12v12 int) binds: [B:60:0x015b, B:62:0x015f, B:66:0x0185, B:68:0x0189] A[DONT_GENERATE, DONT_INLINE]
      0x01ab: PHI (r13v5 int) = (r13v2 int), (r13v2 int), (r13v6 int), (r13v6 int) binds: [B:60:0x015b, B:62:0x015f, B:66:0x0185, B:68:0x0189] A[DONT_GENERATE, DONT_INLINE]] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void sendBackInfo(int r20, int r21) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 1107
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: vivo.app.vivoscreenshot.VivoLongScreenShotUtils.sendBackInfo(int, int):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finish(boolean fromFind) {
        VLog.d(TAG, "finish: " + fromFind);
        this.mHandler.removeMessages(1);
        this.mHandler.removeMessages(2);
        this.mHandler.removeMessages(3);
        this.mHandler.removeMessages(4);
        if (!fromFind) {
            synchronized (this.mLockForParentView) {
                restoreScrollStateForUnnormal(this.mParentsForScrollView);
            }
            restoreScrollStateForAll();
        }
        this.mStarted = false;
        this.mIsLeft = false;
        this.mStopDispatchTouchEvent = false;
        resetRecord();
    }

    private Rect computeScrollArea(View scrollView) {
        if (scrollView == null) {
            VLog.d(TAG, "computeScrollArea, scrollView = null");
            return null;
        }
        Rect srcRect = new Rect();
        scrollView.getBoundsOnScreen(srcRect, true);
        Rect dstRect = new Rect(srcRect);
        computeScrollAreaCore(dstRect, srcRect, scrollView);
        return dstRect;
    }

    private void computeScrollAreaCore(Rect dstRect, Rect srcRect, View view) {
        ViewGroup group;
        if (!(view instanceof ViewGroup)) {
            return;
        }
        List<VivoLongScreenShotViewHelper.VivoViewContent> coverContents = new ArrayList<>();
        ViewParent parent = view.getParent();
        List<View> views = new ArrayList<>();
        views.add(view);
        VivoLongScreenShotViewHelper utils = new VivoLongScreenShotViewHelper(view.getContext());
        ViewParent parent2 = parent;
        while (parent2 instanceof ViewGroup) {
            ViewGroup tmpGroup = (ViewGroup) parent2;
            if (tmpGroup.getChildCount() > 1) {
                utils.findCoverVivoViewContentTraversal(1, tmpGroup, views, coverContents, srcRect, null, false);
                group = tmpGroup;
            } else {
                group = tmpGroup;
                group.getBoundsOnScreen(this.mTempRect1, true);
                views.add(group);
            }
            parent2 = group.getParent();
        }
        Collections.sort(coverContents, CONTENT_COMPARATOR);
        selectCoverVivoViewContents(utils, coverContents, srcRect);
        for (VivoLongScreenShotViewHelper.VivoViewContent coverContent : coverContents) {
            shouldUpdateCoverRect(utils, dstRect, srcRect, coverContent.getRect());
        }
    }

    private void selectCoverVivoViewContents(VivoLongScreenShotViewHelper utils, List<VivoLongScreenShotViewHelper.VivoViewContent> coverContents, Rect rootRect) {
        List<VivoLongScreenShotViewHelper.VivoViewContent> largeVivoViewContents = new ArrayList<>();
        Map<VivoLongScreenShotViewHelper.VivoViewContent, List<VivoLongScreenShotViewHelper.VivoViewContent>> smallContentMap = new HashMap<>();
        for (VivoLongScreenShotViewHelper.VivoViewContent coverContent : coverContents) {
            VivoLongScreenShotViewHelper.VivoViewContent parent = coverContent.getParent();
            if (parent != null) {
                if (utils.isLargerRect(parent.getRect(), rootRect, false)) {
                    largeVivoViewContents.add(coverContent);
                } else if (smallContentMap.containsKey(parent)) {
                    smallContentMap.get(parent).add(coverContent);
                } else {
                    List<VivoLongScreenShotViewHelper.VivoViewContent> smallContents = new ArrayList<>();
                    smallContents.add(coverContent);
                    smallContentMap.put(parent, smallContents);
                }
            }
        }
        coverContents.clear();
        coverContents.addAll(largeVivoViewContents);
        for (Map.Entry<VivoLongScreenShotViewHelper.VivoViewContent, List<VivoLongScreenShotViewHelper.VivoViewContent>> entry : smallContentMap.entrySet()) {
            List<VivoLongScreenShotViewHelper.VivoViewContent> smallContents2 = entry.getValue();
            if (!smallContents2.isEmpty()) {
                this.mTempRect1.setEmpty();
                for (VivoLongScreenShotViewHelper.VivoViewContent smallContent : smallContents2) {
                    this.mTempRect1.union(smallContent.getRect());
                }
                coverContents.add(new VivoLongScreenShotViewHelper.VivoViewContent(entry.getKey().getView(), this.mTempRect1, null));
            }
        }
    }

    private boolean shouldUpdateCoverRect(VivoLongScreenShotViewHelper utils, Rect dstRect, Rect srcRect, Rect coverRect) {
        int top;
        int bottom;
        int top2;
        int bottom2;
        VLog.d(TAG, "shouldUpdateCoverRect : dstRect= " + dstRect + ", srcRect= " + srcRect + ", coverRect= " + coverRect);
        if (!Rect.intersects(coverRect, srcRect)) {
            return false;
        }
        Rect rect = new Rect(srcRect);
        int diffTop = coverRect.top - rect.top;
        int diffBottom = rect.bottom - coverRect.bottom;
        if (diffTop == 0 && diffBottom == 0) {
            return false;
        }
        if (diffBottom <= diffTop) {
            rect.bottom = coverRect.top;
        } else {
            rect.top = coverRect.bottom;
        }
        boolean update = utils.isLargeHeight(rect, srcRect);
        if (!update && (((bottom2 = Math.min(srcRect.bottom, coverRect.bottom)) > (top2 = Math.max(srcRect.top, coverRect.top)) && bottom2 - top2 <= 60) || utils.isBottomBarRect(coverRect, srcRect))) {
            update = true;
        }
        if (update && (bottom = Math.min(dstRect.bottom, rect.bottom)) > (top = Math.max(dstRect.top, rect.top))) {
            dstRect.top = top;
            dstRect.bottom = bottom;
        }
        return update;
    }

    public static class VivoViewContentComparator implements Comparator<VivoLongScreenShotViewHelper.VivoViewContent> {
        private VivoViewContentComparator() {
        }

        @Override // java.util.Comparator
        public int compare(VivoLongScreenShotViewHelper.VivoViewContent content1, VivoLongScreenShotViewHelper.VivoViewContent content2) {
            VivoLongScreenShotViewHelper.VivoViewContent parent1 = content1.getParent();
            VivoLongScreenShotViewHelper.VivoViewContent parent2 = content2.getParent();
            int result = 0;
            if (parent1 != null && parent2 != null) {
                int iRectCompare = rectCompare(parent1.getRect(), parent2.getRect());
                result = iRectCompare;
                if (iRectCompare == 0) {
                    result = System.identityHashCode(parent2.getView()) - System.identityHashCode(parent1.getView());
                }
            }
            if (result == 0) {
                return rectCompare(content1.getRect(), content2.getRect());
            }
            return result;
        }

        private int rectCompare(Rect rect1, Rect rect2) {
            int top = compareValue(rect1.top, rect2.top);
            if (top != 0) {
                return top;
            }
            int bottom = compareValue(rect2.bottom, rect1.bottom);
            if (bottom != 0) {
                return bottom;
            }
            int left = compareValue(rect1.left, rect2.left);
            if (left != 0) {
                return left;
            }
            int right = compareValue(rect2.right, rect1.right);
            if (right != 0) {
                return right;
            }
            return 0;
        }

        private int compareValue(int value1, int value2) {
            if (value2 > value1) {
                return 1;
            }
            if (value2 < value1) {
                return -1;
            }
            return 0;
        }
    }

    private void findParentsForScrollView() {
        if (!this.mParentsForScrollView.isEmpty()) {
            final ArrayList<View> tmpViews = new ArrayList<>();
            synchronized (this.mLockForParentView) {
                Iterator<View> it = this.mParentsForScrollView.iterator();
                while (it.hasNext()) {
                    View view = it.next();
                    tmpViews.add(view);
                }
            }
            this.mHandler.post(new Runnable() { // from class: vivo.app.vivoscreenshot.VivoLongScreenShotUtils.3
                @Override // java.lang.Runnable
                public void run() {
                    VivoLongScreenShotUtils.this.restoreScrollStateForUnnormal(tmpViews);
                    tmpViews.clear();
                }
            });
        }
        if (this.mScrollView != null) {
            View child = this.mScrollView;
            ViewParent parent = child.getParent();
            synchronized (this.mLockForParentView) {
                this.mParentsForScrollView.clear();
                while (parent instanceof ViewGroup) {
                    this.mParentsForScrollView.add(child);
                    child = parent;
                    parent = child.getParent();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disableScrollStateForUnnormal() {
        synchronized (this.mLockForParentView) {
            Iterator<View> it = this.mParentsForScrollView.iterator();
            while (it.hasNext()) {
                View view = it.next();
                if (!isListView(view) && !isRecyclerView(view.getClass()) && !isScrollingView(view) && !isWebView(view.getClass()) && (view instanceof ViewGroup) && view.getScrollY() > getScrollRange((ViewGroup) view) && this.mStopDrawEnable) {
                    view.setStopDraw(true);
                    VLog.d(TAG, "stopSpingback : Y = " + VivoLongScreenShotViewHelper.computeVerticalScrollOffset(view));
                    VLog.d(TAG, "    stopSpingback : scrollView.mStopDraw = true" + view.getClass().getName());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreScrollStateForUnnormal(ArrayList<View> parents) {
        Iterator<View> it = parents.iterator();
        while (it.hasNext()) {
            View view = it.next();
            view.setStopDraw(false);
            view.invalidate();
        }
    }

    private int getScrollRange(ViewGroup group) {
        if (group.getChildCount() <= 0) {
            return 0;
        }
        View child = group.getChildAt(0);
        int scrollRange = Math.max(0, child.getHeight() - ((group.getHeight() - group.getPaddingBottom()) - group.getPaddingTop()));
        return scrollRange;
    }

    private void resetParametersForFold() {
        for (int i = 0; i < 2; i++) {
            this.mForceWaitTimes[i] = 0;
            this.mForceMoveDiss[i] = 0;
        }
    }

    private void saveParametersForFold() {
        if (this.mIsLeft) {
            if (this.mForceWaitTimeBeforeCallback > 0) {
                this.mForceWaitTimes[0] = this.mForceWaitTimeBeforeCallback;
            }
            if (this.mForceMoveDis > 0) {
                this.mForceMoveDiss[0] = this.mForceMoveDis;
                return;
            }
            return;
        }
        if (this.mForceWaitTimeBeforeCallback > 0) {
            this.mForceWaitTimes[1] = this.mForceWaitTimeBeforeCallback;
        }
        if (this.mForceMoveDis > 0) {
            this.mForceMoveDiss[1] = this.mForceMoveDis;
        }
    }

    private void setOverScrollMode(View view, int mode) {
        try {
            view.setOverScrollMode(mode);
        } catch (Exception e) {
            VLog.d(TAG, "setOverScrollMode error e =" + e);
        }
    }

    public void stopDispatchTouchEvent(boolean stop) {
        this.mStopDispatchTouchEvent = stop;
        VLog.d(TAG, "stopDispatchTouchEvent =" + stop);
    }
}
