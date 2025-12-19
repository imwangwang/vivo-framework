package com.android.internal.policy;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.Trace;
import android.util.DisplayMetrics;
import android.view.IVivoViewTreeObserver;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.view.animation.ScaleAnimation;
import android.view.animation.Transformation;
import android.view.animation.TranslateAnimation;
import android.webkit.WebView;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ScrollView;
import com.android.internal.policy.DrawableUtils;
import com.vivo.common.utils.VLog;
import com.vivo.fingerprint.FingerprintConstants;
import com.vivo.services.cipher.utils.SecurityKeyException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
class NavigationBarController {
    private static final int MIN_BAR_HEIGHT_NORMAL = 28;
    private static final int MIN_BAR_HEIGHT_WHEN_SCROLL = 4;
    private static final int MIN_COLOR_ALPHA = 255;
    private static final int MSG_REMOVE_PRE_DRAW_LISTENER = 1;
    private static final int MSG_UPDATE_NAVIGATION_BAR = 2;
    private static final long REMOVE_PRE_DRAW_LISTENER_TIME_INTERNAL = 2147483647L;
    private static final int SLIDE_TYPE_LEFT = 1;
    private static final int SLIDE_TYPE_NONE = 0;
    private static final int SLIDE_TYPE_RIGHT = 2;
    private static final int UPDATE_NAVIGATION_BAR_TIME_INTERNAL = 0;
    private static final int VERTICAL_GAP_STEP = 10;
    private static final int VERTICAL_MAX_GAP = 25;
    private static final int VERTICAL_MID_GAP = 15;
    private static final int VERTICAL_MIN_GAP = 5;
    private int mBottomInset;
    private final NavigationBarColorCallback mCallback;
    private int mDecorHeight;
    private final View mDecorView;
    private int mDecorWidth;
    private float mDensity;
    private int mDockBottomEdge;
    private int mDockTopEdge;
    private int mMaxBarHeight;
    private int mMaxSlideDrawerWidth;
    private int mMinBarHeight;
    private int mMinBarItemWidth;
    private int mMinFullBottomHeight;
    private int mMinSlideDrawerWidth;
    private int mNavBgViewColor;
    private int mTopInset;
    private int mUpDockBottomEdge;
    private UpdateNavigationBarHandler mUpdateNavigationBarHandler;
    private ViewTreePostDrawListener mViewTreePostDrawListener;
    static boolean DEBUG = SystemProperties.getBoolean("persist.navcolor.debug", false);
    static boolean DEBUG_DRAW = SystemProperties.getBoolean("persist.navcolor.draw", false);
    static boolean DEBUG_TRACE = SystemProperties.getBoolean("persist.navcolor.trace", true);
    static boolean IMMERSIVE_PERFORMANCE_OPTIMIZE = SystemProperties.getBoolean("persist.navcolor.nativeoptimize", true);
    static boolean JUDGE_VIEW_DIRTY = SystemProperties.getBoolean("persist.navcolor.judgeviewdirty", true);
    static int SAMPLE_COLOR_COUNT = SystemProperties.getInt("persist.navcolor.colorcount", 24);
    private String mLogTag = NavigationBarController.class.getSimpleName();
    private Rect mTempAnimRect = new Rect();
    private Rect mTempAnimBounds = new Rect();
    private Transformation mTempAnimTransform = new Transformation();
    private float[] mMatrixVals = new float[9];
    private View mNavigationBarTarget = null;
    private int mColor = 0;
    private int mBgColor = 0;
    private int mTargetColor = 0;
    private int mCurrVerticalGap = 15;
    private ArrayList<DrawableUtils.MaskLayerInfo> mMaskLayerInfoList = new ArrayList<>();
    private ArrayList<DrawableUtils.MaskLayerInfo> mLastMaskLayerInfoList = new ArrayList<>();
    private ArrayList<DrawableUtils.MaskLayerInfo> mAllLayerInfoList = new ArrayList<>();
    private ArrayList<DrawableUtils.MaskLayerInfo> mLastAllLayerInfoList = new ArrayList<>();
    private ArrayList<DrawableUtils.MaskLayerInfo> mResultInfoList = new ArrayList<>();
    private ArrayList<DrawableUtils.MaskLayerInfo> mAllInfoList = new ArrayList<>();
    private ArrayList<Point> mUnFilledRegionList = new ArrayList<>();
    private ArrayList<Point> mFilledRegionList = new ArrayList<>();
    private ArrayList<View> mBottomBarViewList = new ArrayList<>();
    private long mUpdateNavigationBarTimestamp = 0;
    private View mRecoredScrolledView = null;
    private boolean mIsExistSpecialView = false;
    private boolean mIsDebugSpecialView = false;
    private Point mInitUnFilledRegion = new Point();
    private boolean mIsBottomFullBar = false;
    private boolean mIsNotAdjustVisibleBoundWhenAnim = false;
    private View mDrawerLayout = null;
    private int mCurrSlideType = 0;
    private final Rect mRect = new Rect();
    private final Paint mTempPaint = new Paint();
    private final Rect mTempBounds = new Rect();
    private final Rect mViewBounds = new Rect();
    private boolean mMeetNavigationBar = false;

    interface NavigationBarColorCallback {
        void updateColor(int i, int i2, boolean z);
    }

    public NavigationBarController(View decor, NavigationBarColorCallback callback) {
        this.mMinBarHeight = 28;
        this.mMaxBarHeight = 80;
        this.mMinBarItemWidth = 40;
        this.mMinFullBottomHeight = 80;
        this.mMinSlideDrawerWidth = 180;
        this.mMaxSlideDrawerWidth = 320;
        this.mUpdateNavigationBarHandler = null;
        this.mViewTreePostDrawListener = null;
        this.mDecorView = decor;
        this.mCallback = callback;
        DisplayMetrics dm = decor.getResources().getDisplayMetrics();
        this.mDensity = dm.density;
        this.mMinBarHeight = (int) (this.mMinBarHeight * this.mDensity);
        this.mMaxBarHeight = (int) (this.mMaxBarHeight * this.mDensity);
        this.mMinBarItemWidth = (int) (this.mMinBarItemWidth * this.mDensity);
        this.mMinFullBottomHeight = (int) (this.mMinFullBottomHeight * this.mDensity);
        this.mMinSlideDrawerWidth = (int) (this.mMinSlideDrawerWidth * this.mDensity);
        this.mMaxSlideDrawerWidth = (int) (this.mMaxSlideDrawerWidth * this.mDensity);
        this.mUpdateNavigationBarHandler = new UpdateNavigationBarHandler(this);
        this.mViewTreePostDrawListener = new ViewTreePostDrawListener(this);
    }

    private void updateNavigationBarColor(int color, int bgColor, boolean animate, boolean force) {
        if (this.mColor != color || this.mBgColor != bgColor || force) {
            this.mColor = color;
            this.mBgColor = bgColor;
            this.mCallback.updateColor(color, bgColor, animate);
        }
    }

    void insetChanged(int left, int top, int right, int bottom) {
        if (DEBUG) {
            VLog.i(this.mLogTag, "inset change, [" + left + "," + top + "," + right + "," + bottom + "]");
        }
        this.mTopInset = top;
        this.mBottomInset = bottom;
    }

    void addPostDrawListener() {
        if (this.mDecorView == null) {
            return;
        }
        if (DEBUG) {
            VLog.i(this.mLogTag, "test measure color Controller NavigationBar addPreDrawListener mUpdateNavigationBarTimestamp: " + this.mUpdateNavigationBarTimestamp);
        }
        ViewTreeObserver observer = this.mDecorView.getViewTreeObserver();
        if (observer != null) {
            observer.removeOnPostDrawListener(this.mViewTreePostDrawListener);
            observer.addOnPostDrawListener(this.mViewTreePostDrawListener);
        }
        if (this.mUpdateNavigationBarHandler != null) {
            this.mUpdateNavigationBarHandler.removeCallbacksAndMessages(null);
            this.mUpdateNavigationBarHandler.sendEmptyMessageDelayed(1, REMOVE_PRE_DRAW_LISTENER_TIME_INTERNAL);
        }
    }

    void updateNavigationBarTarget() {
        long end;
        String str;
        StringBuilder sb;
        long start = 0;
        if (DEBUG_TRACE) {
            Trace.traceBegin(8L, "updateTarget");
            start = SystemClock.uptimeMillis();
        }
        boolean animate = false;
        boolean force = false;
        try {
            try {
                View target = findNavigationBarTarget();
                if (DEBUG) {
                    VLog.i(this.mLogTag, "Find NavigationBar target , view = " + (target == null ? null : getViewDebugInfo(target) + "[" + this.mTempBounds.left + "," + this.mTempBounds.top + "," + this.mTempBounds.right + "," + this.mTempBounds.bottom + "]"));
                }
                if (target != null && target != this.mNavigationBarTarget) {
                    if (DEBUG) {
                        VLog.i(this.mLogTag, "NavigationBar target changed to " + getViewDebugInfo(target) + "[" + this.mTempBounds.left + "," + this.mTempBounds.top + "," + this.mTempBounds.right + "," + this.mTempBounds.bottom + "] from " + getViewDebugInfo(this.mNavigationBarTarget) + ", mTargetColor = " + Integer.toHexString(this.mTargetColor));
                    }
                    if (this.mNavigationBarTarget != null) {
                        animate = true;
                    } else {
                        force = true;
                    }
                    this.mNavigationBarTarget = target;
                }
                this.mNavBgViewColor = getNavBgViewColor();
                updateNavigationBarColor(this.mTargetColor, this.mNavBgViewColor, animate, force);
                if (DEBUG_DRAW) {
                    this.mDecorView.invalidate();
                }
            } catch (Exception e) {
                VLog.e(this.mLogTag, "updateNavigationBarTarget " + e);
                if (this.mNavigationBarTarget == null) {
                    this.mTargetColor = DrawableUtils.NAVIGATION_BAR_DEFAULT_COLOR;
                    this.mNavBgViewColor = this.mTargetColor;
                    updateNavigationBarColor(this.mTargetColor, this.mNavBgViewColor, false, true);
                }
                if (!DEBUG_TRACE) {
                    return;
                }
                end = SystemClock.uptimeMillis();
                if (DEBUG) {
                    str = this.mLogTag;
                    sb = new StringBuilder();
                }
            }
            if (DEBUG_TRACE) {
                end = SystemClock.uptimeMillis();
                if (DEBUG) {
                    str = this.mLogTag;
                    sb = new StringBuilder();
                    VLog.i(str, sb.append("Update NavigationBar target cost: ").append(end - start).append("ms").toString());
                }
                Trace.traceEnd(8L);
            }
        } catch (Throwable th) {
            if (DEBUG_TRACE) {
                long end2 = SystemClock.uptimeMillis();
                if (DEBUG) {
                    VLog.i(this.mLogTag, "Update NavigationBar target cost: " + (end2 - start) + "ms");
                }
                Trace.traceEnd(8L);
            }
            throw th;
        }
    }

    private int getNavBgViewColor() {
        DrawableUtils.MaskLayerInfo info;
        int size = this.mAllLayerInfoList.size();
        if (IMMERSIVE_PERFORMANCE_OPTIMIZE) {
            int lastSize = this.mLastAllLayerInfoList.size();
            if (DEBUG) {
                VLog.i(this.mLogTag, "NavigationBar target getNavBgViewColor size: " + size + ", lastSize: " + lastSize);
            }
            if (lastSize <= 0) {
                for (int i = size - 1; i >= 0; i--) {
                    DrawableUtils.MaskLayerInfo currInfo = this.mAllLayerInfoList.get(i);
                    this.mLastAllLayerInfoList.add(currInfo);
                }
            } else if (lastSize != size) {
                this.mLastAllLayerInfoList.clear();
                for (int i2 = size - 1; i2 >= 0; i2--) {
                    DrawableUtils.MaskLayerInfo currInfo2 = this.mAllLayerInfoList.get(i2);
                    this.mLastAllLayerInfoList.add(currInfo2);
                }
            } else {
                boolean isChangeMasks = isMasksChanged(this.mAllLayerInfoList, this.mLastAllLayerInfoList, size);
                if (DEBUG) {
                    VLog.i(this.mLogTag, "NavigationBar target getNavBgViewColor isChangeMasks: " + isChangeMasks);
                }
                if (!isChangeMasks) {
                    return this.mNavBgViewColor;
                }
                this.mLastAllLayerInfoList.clear();
                for (int i3 = size - 1; i3 >= 0; i3--) {
                    DrawableUtils.MaskLayerInfo currInfo3 = this.mAllLayerInfoList.get(i3);
                    this.mLastAllLayerInfoList.add(currInfo3);
                }
            }
        }
        if (size > 0) {
            DrawableUtils.blendColors(this.mAllLayerInfoList, this.mAllInfoList);
            int rSize = this.mAllInfoList.size();
            if (rSize > 0 && (info = measureSuitableViewFromResultList(this.mAllInfoList)) != null) {
                int maskColor = info.maskColor;
                if (this.mIsExistSpecialView && DrawableUtils.isFullColor(maskColor)) {
                    return DrawableUtils.adjustFullColor(maskColor);
                }
                return maskColor;
            }
        }
        int rSize2 = this.mTargetColor;
        return rSize2;
    }

    private View findNavigationBarTarget() {
        initDockEdges();
        initParameters();
        if (DEBUG) {
            VLog.i(this.mLogTag, "mDockTopEdge = " + this.mDockTopEdge + ", mDockBottomEdge = " + this.mDockBottomEdge + ", mUpDockBottomEdge: " + this.mUpDockBottomEdge + ", mDecorHeight: " + this.mDecorHeight);
        }
        judgeAdjustVisibleBoundWhenAnim(this.mDecorView);
        View target = findTraversal(this.mDecorView);
        if (target == this.mDecorView && this.mTargetColor == 0 && !this.mIsNotAdjustVisibleBoundWhenAnim && this.mCurrVerticalGap < 25) {
            this.mCurrVerticalGap += 10;
            initParameters();
            View resultView = findTraversal(this.mDecorView);
            this.mCurrVerticalGap = 15;
            return resultView;
        }
        return target;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initDockEdges() {
        this.mDecorWidth = this.mDecorView.getWidth();
        this.mDecorHeight = this.mDecorView.getHeight();
        this.mDockTopEdge = this.mTopInset + 5;
        this.mDockBottomEdge = (this.mDecorHeight - this.mBottomInset) - 5;
    }

    private void initParameters() {
        this.mUpDockBottomEdge = (this.mDecorHeight - this.mBottomInset) - this.mCurrVerticalGap;
        if (this.mMaskLayerInfoList != null) {
            this.mMaskLayerInfoList.clear();
            this.mAllLayerInfoList.clear();
        }
        if (this.mUnFilledRegionList != null) {
            this.mUnFilledRegionList.clear();
            this.mInitUnFilledRegion.set(0, this.mDecorWidth);
            this.mUnFilledRegionList.add(this.mInitUnFilledRegion);
        }
        if (this.mFilledRegionList != null) {
            this.mFilledRegionList.clear();
        }
        if (this.mResultInfoList != null) {
            this.mResultInfoList.clear();
            this.mAllInfoList.clear();
        }
        if (this.mBottomBarViewList != null) {
            this.mBottomBarViewList.clear();
        }
        this.mRecoredScrolledView = null;
        this.mIsExistSpecialView = false;
        this.mMeetNavigationBar = false;
        this.mIsNotAdjustVisibleBoundWhenAnim = false;
    }

    private void judgeAdjustVisibleBoundWhenAnim(View view) {
        View child;
        boolean isShrink;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int childCount = group.getChildCount();
            int validChildCount = 0;
            int validChildIndex = 0;
            for (int i = 0; i < childCount; i++) {
                View child2 = group.getChildAt(i);
                if (child2 != null && (child2 instanceof ViewGroup) && child2.getVisibility() == 0 && getViewAlpha(child2, false) != 0.0f) {
                    validChildCount++;
                    validChildIndex = i;
                }
            }
            if (DEBUG) {
                VLog.i(this.mLogTag, "judgeAdjustVisibleBoundWhenAnim view: " + getViewDebugInfo(view) + ", childCount: " + childCount + ", validChildCount: " + validChildCount + ", validChildIndex: " + validChildIndex);
            }
            if (validChildCount == 0 || validChildCount > 1 || (child = group.getChildAt(validChildIndex)) == null) {
                return;
            }
            Animation anim = child.getAnimation();
            Animation targetAnim = anim;
            if (anim != null && (anim instanceof AnimationSet)) {
                List<Animation> list = ((AnimationSet) anim).getAnimations();
                int i2 = 0;
                while (true) {
                    if (i2 >= list.size()) {
                        break;
                    }
                    Animation tempAnim = list.get(i2);
                    if (tempAnim instanceof ScaleAnimation) {
                        targetAnim = tempAnim;
                        break;
                    } else if (!(tempAnim instanceof TranslateAnimation)) {
                        i2++;
                    } else {
                        return;
                    }
                }
            }
            if (DEBUG) {
                VLog.i(this.mLogTag, "judgeAdjustVisibleBoundWhenAnim view: " + getViewDebugInfo(child) + ", anim: " + anim + ", targetAnim: " + targetAnim);
            }
            if (targetAnim != null && (targetAnim instanceof ScaleAnimation)) {
                initAnimation(child, targetAnim);
                if (targetAnim.isInitialized() || targetAnim.isInitedPreDraw()) {
                    Rect visibleBounds = new Rect();
                    child.getGlobalVisibleRect(visibleBounds);
                    int visibleTop = visibleBounds.top;
                    int visibleBottom = visibleBounds.bottom;
                    boolean isVisibleCloseToNavBar = this.mDockBottomEdge - visibleTop >= this.mMinBarHeight && visibleBottom >= this.mDockBottomEdge;
                    if (DEBUG) {
                        VLog.i(this.mLogTag, "judgeAdjustVisibleBoundWhenAnim visibleBounds: " + visibleBounds + ", isVisibleCloseToNavBar: " + isVisibleCloseToNavBar);
                    }
                    if (!isVisibleCloseToNavBar) {
                        return;
                    }
                    this.mTempAnimTransform.clear();
                    targetAnim.getTransformationSpecify(this.mTempAnimTransform, false);
                    this.mTempAnimTransform.getMatrix().getValues(this.mMatrixVals);
                    float fromValueY = this.mMatrixVals[4];
                    this.mTempAnimTransform.clear();
                    targetAnim.getTransformationSpecify(this.mTempAnimTransform, true);
                    Matrix matrix = this.mTempAnimTransform.getMatrix();
                    matrix.getValues(this.mMatrixVals);
                    float toValueY = this.mMatrixVals[4];
                    boolean isEnlarge = fromValueY < toValueY;
                    boolean isShrink2 = fromValueY > toValueY;
                    float height = visibleBounds.height() * this.mMatrixVals[4];
                    float top = (visibleBounds.top + this.mMatrixVals[5]) - (child.getHeight() * (1.0f - this.mMatrixVals[4]));
                    int targetVisibleTop = (int) top;
                    int targetVisibleBottom = (int) (top + height);
                    boolean isDstVisibleCloseToNavBar = this.mDockBottomEdge - targetVisibleTop >= this.mMinBarHeight && targetVisibleBottom >= this.mDockBottomEdge;
                    if (DEBUG) {
                        isShrink = isShrink2;
                        VLog.i(this.mLogTag, "judgeAdjustVisibleBoundWhenAnim targetVisibleTop: " + targetVisibleTop + ", targetVisibleBottom: " + targetVisibleBottom + ", matrix: " + matrix.toString() + ", isDstVisibleCloseToNavBar: " + isDstVisibleCloseToNavBar + ", isEnlarge: " + isEnlarge + ", isShrink: " + isShrink);
                    } else {
                        isShrink = isShrink2;
                    }
                    if ((isEnlarge && isDstVisibleCloseToNavBar) || (isShrink && !isDstVisibleCloseToNavBar)) {
                        this.mIsNotAdjustVisibleBoundWhenAnim = true;
                        return;
                    }
                }
            }
            judgeAdjustVisibleBoundWhenAnim(child);
        }
    }

    private boolean checkBelowNavigationBar(View view) {
        if (this.mMeetNavigationBar) {
            return true;
        }
        if (this.mBottomInset == 0) {
            this.mMeetNavigationBar = true;
            return true;
        }
        if (view == this.mDecorView) {
            return true;
        }
        if (view.getId() != 16908336) {
            return false;
        }
        this.mMeetNavigationBar = true;
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:131:0x0326  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private android.view.View findTraversal(android.view.View r29) {
        /*
            Method dump skipped, instructions count: 1607
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.android.internal.policy.NavigationBarController.findTraversal(android.view.View):android.view.View");
    }

    private boolean isMasksChanged(ArrayList<DrawableUtils.MaskLayerInfo> currMaskList, ArrayList<DrawableUtils.MaskLayerInfo> lastMaskList, int size) {
        for (int i = 0; i < size; i++) {
            DrawableUtils.MaskLayerInfo currInfo = currMaskList.get(i);
            DrawableUtils.MaskLayerInfo lastInfo = lastMaskList.get(i);
            if (currInfo == null || lastInfo == null || currInfo.view != lastInfo.view || currInfo.maskColor != lastInfo.maskColor || !currInfo.bound.equals(lastInfo.bound)) {
                return true;
            }
        }
        return false;
    }

    private void handleDrawerLayoutIfNeeded(View view, String viewName) {
        ViewGroup drawerLayout;
        int childCount;
        boolean isDrawerLayout = judgeDrawerLayout(view, viewName);
        if (isDrawerLayout && (childCount = (drawerLayout = (ViewGroup) view).getChildCount()) == 2) {
            for (int i = childCount - 1; i >= 0; i--) {
                View cView = drawerLayout.getChildAt(i);
                if (cView != null) {
                    getViewBounds(cView, this.mTempBounds);
                    if (this.mTempBounds.left >= this.mDecorWidth) {
                        this.mCurrSlideType = 1;
                        this.mDrawerLayout = view;
                        return;
                    } else if (this.mTempBounds.right <= 0) {
                        this.mCurrSlideType = 2;
                        this.mDrawerLayout = view;
                        return;
                    }
                }
            }
        }
    }

    private boolean isBelongToDrawerLayout(View view) {
        View currView = view;
        while (true) {
            Object parent = currView.getParent();
            if (parent != null && (parent instanceof View)) {
                if (parent == this.mDrawerLayout) {
                    return true;
                }
                currView = (View) parent;
            } else {
                return false;
            }
        }
    }

    private boolean isNonFillUpImageView(View view) {
        Drawable drawable;
        ImageView imageView = (ImageView) view;
        int layoutWidth = imageView.getWidth();
        int layoutHeight = imageView.getHeight();
        if (layoutWidth <= 0 || layoutHeight <= 0 || (drawable = imageView.getDrawable()) == null) {
            return false;
        }
        int dWidth = drawable.getIntrinsicWidth();
        int dHeight = drawable.getIntrinsicHeight();
        if (dWidth <= 0 || dHeight <= 0) {
            return false;
        }
        ImageView.ScaleType type = imageView.getScaleType();
        Matrix matrix = imageView.getImageMatrix();
        if (DEBUG) {
            VLog.i(this.mLogTag, "isFillUpImageView view: " + getViewDebugInfo(view) + ", layoutWidth: " + layoutWidth + ", layoutHeight: " + layoutHeight + ", dWidth: " + dWidth + ", dHeight: " + dHeight + ", type: " + type);
        }
        if (type == ImageView.ScaleType.MATRIX) {
            float yScale = 1.0f;
            if (matrix != null) {
                matrix.getValues(this.mMatrixVals);
                yScale = this.mMatrixVals[4];
            }
            float newDrawHeight = dHeight * yScale;
            if (DEBUG) {
                VLog.i(this.mLogTag, "isFillUpImageView MATRIX yScale: " + yScale + ", newDrawHeight: " + newDrawHeight);
            }
            if (newDrawHeight >= layoutHeight) {
                return false;
            }
            return true;
        }
        if (type == ImageView.ScaleType.FIT_XY) {
            return false;
        }
        if (type == ImageView.ScaleType.FIT_START) {
            int dstHeight = (int) ((layoutWidth / dWidth) * dHeight);
            if (dstHeight >= layoutHeight) {
                return false;
            }
            return true;
        }
        if (type == ImageView.ScaleType.FIT_CENTER) {
            int dstHeight2 = (int) ((layoutWidth / dWidth) * dHeight);
            if (dstHeight2 >= layoutHeight) {
                return false;
            }
            return true;
        }
        if (type == ImageView.ScaleType.FIT_END) {
            return false;
        }
        if (type == ImageView.ScaleType.CENTER) {
            if (dHeight >= layoutHeight) {
                return false;
            }
            return true;
        }
        if (type == ImageView.ScaleType.CENTER_CROP || type != ImageView.ScaleType.CENTER_INSIDE) {
            return false;
        }
        if (dWidth > layoutWidth && dHeight > layoutHeight) {
            int dstHeight3 = (int) ((layoutWidth / dWidth) * dHeight);
            if (dstHeight3 >= layoutHeight) {
                return false;
            }
            return true;
        }
        if (dWidth > layoutWidth && dHeight < layoutHeight) {
            return true;
        }
        if ((dWidth >= layoutWidth || dHeight <= layoutHeight) && dWidth < layoutWidth && dHeight < layoutHeight) {
            return true;
        }
        return false;
    }

    private boolean isTraversalWhenViewNonVisible(View view) {
        boolean isTraversal = false;
        if (view != null && view.getVisibility() != 0) {
            Animation anim = view.getAnimation();
            if (anim != null) {
                isTraversal = true;
            }
            if (DEBUG) {
                VLog.i(this.mLogTag, "isTraversalWhenViewNonVisible view: " + getViewDebugInfo(view) + ", visibility: " + view.getVisibility() + ", anim: " + anim);
            }
        }
        return isTraversal;
    }

    private boolean isUnFilledRegion(Rect bound) {
        int size = this.mUnFilledRegionList.size();
        for (int i = 0; i < size; i++) {
            Point unFilled = this.mUnFilledRegionList.get(i);
            if (isLeftIntersectUnFilledRegion(bound, unFilled) || isRightIntersectUnFilledRegion(bound, unFilled) || isInsideUnFilledRegion(bound, unFilled) || isCoverUnFilledRegion(bound, unFilled)) {
                return true;
            }
        }
        return false;
    }

    private void updateUnFilledRegionList(Rect bound, ArrayList<Point> filledRegionList) {
        int size = this.mUnFilledRegionList.size();
        if (size > 0) {
            Point[] unFilleds = new Point[size];
            for (int i = 0; i < size; i++) {
                unFilleds[i] = this.mUnFilledRegionList.get(i);
            }
            this.mUnFilledRegionList.clear();
            for (int i2 = 0; i2 < size; i2++) {
                Point unFilled = unFilleds[i2];
                if (isLeftIntersectUnFilledRegion(bound, unFilled)) {
                    Point region = new Point(unFilled.x, bound.left);
                    this.mUnFilledRegionList.add(region);
                    Point filled = new Point(bound.left, unFilled.y);
                    filledRegionList.add(filled);
                } else if (isRightIntersectUnFilledRegion(bound, unFilled)) {
                    Point region2 = new Point(bound.right, unFilled.y);
                    this.mUnFilledRegionList.add(region2);
                    Point filled2 = new Point(unFilled.x, bound.right);
                    filledRegionList.add(filled2);
                } else if (isInsideUnFilledRegion(bound, unFilled)) {
                    Point lRegion = new Point(unFilled.x, bound.left);
                    this.mUnFilledRegionList.add(lRegion);
                    Point rRegion = new Point(bound.right, unFilled.y);
                    this.mUnFilledRegionList.add(rRegion);
                    Point filled3 = new Point(bound.left, bound.right);
                    filledRegionList.add(filled3);
                } else if (isCoverUnFilledRegion(bound, unFilled)) {
                    Point filled4 = new Point(unFilled.x, unFilled.y);
                    filledRegionList.add(filled4);
                } else if (isNoIntersectUnFilledRegion(bound, unFilled)) {
                    this.mUnFilledRegionList.add(unFilled);
                }
            }
        }
    }

    private boolean isLeftIntersectUnFilledRegion(Rect bound, Point unFilled) {
        if (bound.left > unFilled.x && bound.right >= unFilled.y && bound.left < unFilled.y) {
            return true;
        }
        return false;
    }

    private boolean isRightIntersectUnFilledRegion(Rect bound, Point unFilled) {
        if (bound.left <= unFilled.x && bound.right < unFilled.y && bound.right > unFilled.x) {
            return true;
        }
        return false;
    }

    private boolean isInsideUnFilledRegion(Rect bound, Point unFilled) {
        if (bound.left > unFilled.x && bound.right < unFilled.y) {
            return true;
        }
        return false;
    }

    private boolean isCoverUnFilledRegion(Rect bound, Point unFilled) {
        if (bound.left <= unFilled.x && bound.right >= unFilled.y) {
            return true;
        }
        return false;
    }

    private boolean isNoIntersectUnFilledRegion(Rect bound, Point unFilled) {
        if (bound.left >= unFilled.y || bound.right <= unFilled.x) {
            return true;
        }
        return false;
    }

    private boolean isFillUpHorizontalScreen() {
        int size = this.mUnFilledRegionList.size();
        if (size <= 0) {
            return true;
        }
        return false;
    }

    private boolean isBelongToBottomBar(View view) {
        int layoutHeight = view.getHeight();
        if (layoutHeight <= this.mMaxBarHeight) {
            return true;
        }
        return false;
    }

    private DrawableUtils.MaskLayerInfo measureSuitableViewFromResultList(ArrayList<DrawableUtils.MaskLayerInfo> infoList) {
        DrawableUtils.MaskLayerInfo lInfo;
        DrawableUtils.MaskLayerInfo lInfo2;
        int size;
        int size2 = infoList.size();
        if (size2 <= 0) {
            return null;
        }
        if (size2 == 1) {
            DrawableUtils.MaskLayerInfo info = infoList.get(0);
            return info;
        }
        if (size2 == 2) {
            DrawableUtils.MaskLayerInfo fInfo = infoList.get(0);
            DrawableUtils.MaskLayerInfo sInfo = infoList.get(1);
            if (fInfo == null || sInfo == null) {
                return null;
            }
            if (fInfo.bound.left < sInfo.bound.left) {
                lInfo = fInfo;
                lInfo2 = sInfo;
            } else {
                lInfo = sInfo;
                lInfo2 = fInfo;
            }
            DrawableUtils.MaskLayerInfo dstInfo = null;
            if (this.mDrawerLayout != null && this.mCurrSlideType != 0) {
                View lView = lInfo.view;
                View rView = lInfo2.view;
                if ((this.mCurrSlideType == 2 && isBelongToDrawerLayout(lView)) || (this.mCurrSlideType == 1 && isBelongToDrawerLayout(rView))) {
                    ViewGroup group = (ViewGroup) this.mDrawerLayout;
                    int childCount = group.getChildCount();
                    boolean isAtSide = false;
                    int i = childCount - 1;
                    while (i >= 0) {
                        View currView = group.getChildAt(i);
                        if (currView != null) {
                            getViewBounds(currView, this.mTempBounds);
                            size = size2;
                            if (this.mTempBounds.left >= this.mDecorWidth || this.mTempBounds.right <= 0) {
                                isAtSide = true;
                            }
                        } else {
                            size = size2;
                        }
                        i--;
                        size2 = size;
                    }
                    if (!isAtSide) {
                        if (this.mCurrSlideType == 1) {
                            dstInfo = lInfo2;
                        } else if (this.mCurrSlideType == 2) {
                            dstInfo = lInfo;
                        }
                    }
                    if (dstInfo != null) {
                        return dstInfo;
                    }
                }
            }
            Rect lBound = lInfo.bound;
            int lWidth = lBound.width();
            Rect rBound = lInfo2.bound;
            int rWidth = rBound.width();
            if (lWidth != rWidth) {
                if (isBelongToSameGroupWhenBottomBar(lInfo.view, lInfo2.view)) {
                    return measureViewWhenTwoItems(lInfo, lInfo2);
                }
                if (lWidth > rWidth) {
                    return lInfo;
                }
                if (lWidth < rWidth) {
                    return lInfo2;
                }
                return dstInfo;
            }
            return measureViewWhenTwoItems(lInfo, lInfo2);
        }
        removeFullColorItemsInBottomBarFromListIfNeeded(infoList);
        removeCenterFullColorItemsInBottomBarFromListIfNeeded(infoList);
        removeSpecialColorItemsFromListIfNeeded(infoList);
        int size3 = infoList.size();
        boolean[] isMerged = new boolean[size3];
        int[] mergeWidths = new int[size3];
        int count = 0;
        for (int i2 = 0; i2 < size3; i2++) {
            if (!isMerged[i2]) {
                DrawableUtils.MaskLayerInfo currInfo = infoList.get(i2);
                if (DEBUG) {
                    VLog.i(this.mLogTag, "measureSuitableViewFromResultList merge regions index: " + i2 + ", view: " + getViewDebugInfo(currInfo.view) + ", bound: " + currInfo.bound + ", color: " + Integer.toHexString(currInfo.maskColor));
                }
                int mergeWidth = currInfo.bound.width();
                for (int j = i2 + 1; j < size3; j++) {
                    DrawableUtils.MaskLayerInfo nextInfo = infoList.get(j);
                    if (nextInfo.maskColor == currInfo.maskColor) {
                        isMerged[j] = true;
                        mergeWidth += nextInfo.bound.width();
                    }
                }
                mergeWidths[i2] = mergeWidth;
                count++;
            }
        }
        int[] validWidths = new int[count];
        int index = 0;
        for (int i3 = 0; i3 < size3; i3++) {
            if (mergeWidths[i3] > 0) {
                validWidths[index] = mergeWidths[i3];
                index++;
            }
        }
        Arrays.sort(validWidths);
        int maxWidth = validWidths[count - 1];
        int index2 = 0;
        for (int i4 = 0; i4 < size3; i4++) {
            if (maxWidth == mergeWidths[i4]) {
                index2 = i4;
            }
        }
        if (index2 >= size3) {
            index2 = size3 - 1;
        }
        DrawableUtils.MaskLayerInfo dstInfo2 = infoList.get(index2);
        if (DEBUG) {
            VLog.i(this.mLogTag, "measureSuitableViewFromResultList dstInfo view: " + getViewDebugInfo(dstInfo2.view) + ", bound: " + dstInfo2.bound + ", color: " + Integer.toHexString(dstInfo2.maskColor) + ", index: " + index2 + ", size: " + size3 + ", count: " + count + ", maxWidth: " + maxWidth);
        }
        return dstInfo2;
    }

    private boolean isBelongToSameGroupWhenBottomBar(View lView, View rView) {
        int size;
        boolean isBottomBarItemL = isBelongToBottomBar(lView);
        boolean isBottomBarItemR = isBelongToBottomBar(rView);
        if (!isBottomBarItemL || !isBottomBarItemR) {
            return false;
        }
        getViewBounds(lView, this.mViewBounds);
        int lLeft = this.mViewBounds.left;
        int lRight = this.mViewBounds.right;
        getViewBounds(rView, this.mViewBounds);
        int rLeft = this.mViewBounds.left;
        int rRight = this.mViewBounds.right;
        boolean isParentChild = false;
        if (lLeft <= rLeft && lRight >= rRight) {
            isParentChild = isParentAndChild(lView, rView, 6);
        } else if (rLeft <= lLeft && rRight >= lRight) {
            isParentChild = isParentAndChild(rView, lView, 6);
        }
        boolean isBelongToSameGroup = isParentChild;
        if (!isBelongToSameGroup) {
            View currView = lView;
            int lookTimes = 0;
            do {
                Object parent = currView.getParent();
                if (parent != null && (parent instanceof View)) {
                    View pView = (View) parent;
                    if (!isBelongToBottomBar(pView)) {
                        break;
                    }
                    this.mBottomBarViewList.add(pView);
                    currView = pView;
                    lookTimes++;
                } else {
                    break;
                }
            } while (lookTimes <= 6);
            int size2 = this.mBottomBarViewList.size();
            if (size2 > 0) {
                View currView2 = rView;
                int lookTimes2 = 0;
                while (true) {
                    Object parent2 = currView2.getParent();
                    if (parent2 == null || !(parent2 instanceof View)) {
                        break;
                    }
                    View pView2 = (View) parent2;
                    if (!isBelongToBottomBar(pView2)) {
                        break;
                    }
                    int i = 0;
                    while (true) {
                        if (i >= size2) {
                            size = size2;
                            break;
                        }
                        size = size2;
                        View groupView = this.mBottomBarViewList.get(i);
                        if (pView2 != groupView) {
                            i++;
                            size2 = size;
                        } else {
                            isBelongToSameGroup = true;
                            break;
                        }
                    }
                    if (isBelongToSameGroup) {
                        break;
                    }
                    currView2 = pView2;
                    lookTimes2++;
                    if (lookTimes2 > 6) {
                        break;
                    }
                    size2 = size;
                }
            }
        }
        if (DEBUG) {
            VLog.i(this.mLogTag, "isBelongToBottomBarSameGroup isParentChild: " + isParentChild + ", lLeft: , lLeft: " + lLeft + ", lRight: " + lRight + ", rLeft: " + rLeft + ", rRight: " + rRight + ", isBelongToSameGroup: " + isBelongToSameGroup);
        }
        return isBelongToSameGroup;
    }

    private boolean isParentAndChild(View parentView, View childView, int maxLookTimes) {
        int lookTimes = 0;
        View currView = childView;
        do {
            Object parent = currView.getParent();
            if (parent == null || !(parent instanceof View)) {
                return false;
            }
            View pView = (View) parent;
            if (!isBelongToBottomBar(pView)) {
                return false;
            }
            if (pView == parentView) {
                return true;
            }
            currView = pView;
            lookTimes++;
        } while (lookTimes <= maxLookTimes);
        return false;
    }

    private DrawableUtils.MaskLayerInfo measureViewWhenTwoItems(DrawableUtils.MaskLayerInfo lInfo, DrawableUtils.MaskLayerInfo rInfo) {
        boolean isFullColorL = DrawableUtils.isFullColor(lInfo.maskColor);
        boolean isFullColorR = DrawableUtils.isFullColor(rInfo.maskColor);
        if (isFullColorL && isFullColorR) {
            float lSaturation = DrawableUtils.getSaturation(lInfo.maskColor);
            float rSaturation = DrawableUtils.getSaturation(rInfo.maskColor);
            if (lSaturation >= rSaturation) {
                return rInfo;
            }
            return lInfo;
        }
        if (isFullColorL && !isFullColorR) {
            return rInfo;
        }
        if (!isFullColorL && isFullColorR) {
            return lInfo;
        }
        if (isFullColorL || isFullColorR) {
            return null;
        }
        int lBright = DrawableUtils.getBright(lInfo.maskColor);
        int rBright = DrawableUtils.getBright(rInfo.maskColor);
        if (lBright >= rBright) {
            return lInfo;
        }
        return rInfo;
    }

    private void removeCenterFullColorItemsInBottomBarFromListIfNeeded(ArrayList<DrawableUtils.MaskLayerInfo> infoList) {
        int size = infoList.size();
        Point point = new Point(0, 0);
        DrawableUtils.MaskLayerInfo[] fullColorNeedRemovedItems = new DrawableUtils.MaskLayerInfo[size];
        boolean init = true;
        for (int i = 0; i < size; i++) {
            DrawableUtils.MaskLayerInfo info = infoList.get(i);
            if (isBelongToBottomBar(info.view) && DrawableUtils.isFullColor(info.maskColor)) {
                if (init) {
                    point.x = info.bound.left;
                    point.y = info.bound.right;
                    init = false;
                }
                if (point.x > info.bound.left) {
                    point.x = info.bound.left;
                }
                if (point.y < info.bound.right) {
                    point.y = info.bound.right;
                }
                fullColorNeedRemovedItems[i] = info;
            }
        }
        int i2 = point.x;
        if (i2 > 10 && point.y < this.mDecorWidth - 10) {
            for (int i3 = 0; i3 < size; i3++) {
                DrawableUtils.MaskLayerInfo info2 = fullColorNeedRemovedItems[i3];
                if (info2 != null && infoList.contains(info2)) {
                    infoList.remove(info2);
                }
            }
        }
    }

    private void removeFullColorItemsInBottomBarFromListIfNeeded(ArrayList<DrawableUtils.MaskLayerInfo> infoList) {
        int size = infoList.size();
        int bottomBarItemsCount = 0;
        int fullColorItemsCount = 0;
        DrawableUtils.MaskLayerInfo[] fullColorItems = new DrawableUtils.MaskLayerInfo[size];
        for (int i = 0; i < size; i++) {
            DrawableUtils.MaskLayerInfo info = infoList.get(i);
            if (isBelongToBottomBar(info.view)) {
                bottomBarItemsCount++;
                if (DrawableUtils.isFullColor(info.maskColor)) {
                    fullColorItems[i] = info;
                    fullColorItemsCount++;
                }
            }
        }
        if (bottomBarItemsCount > 0 && fullColorItemsCount > 0 && fullColorItemsCount < bottomBarItemsCount) {
            for (int i2 = 0; i2 < size; i2++) {
                DrawableUtils.MaskLayerInfo info2 = fullColorItems[i2];
                if (info2 != null && infoList.contains(info2)) {
                    infoList.remove(info2);
                }
            }
        }
        if (DEBUG) {
            VLog.i(this.mLogTag, "removeFullColorItemsInBottomBarFromListIfNeeded bottomBarItemsCount: " + bottomBarItemsCount + ", fullColorItemsCount: " + fullColorItemsCount);
        }
    }

    private void removeSpecialColorItemsFromListIfNeeded(ArrayList<DrawableUtils.MaskLayerInfo> infoList) {
        int size = infoList.size();
        int fullColorCount = 0;
        boolean isExistFullColorOnEdge = false;
        int brightColorCount = 0;
        boolean isExistBrightColorOnEdge = false;
        int darkColorCount = 0;
        boolean isExistDarkColorOnEdge = false;
        int gap = this.mDecorWidth / 10;
        for (int i = 0; i < size; i++) {
            DrawableUtils.MaskLayerInfo info = infoList.get(i);
            if (info != null) {
                boolean isFullColor = DrawableUtils.isFullColor(info.maskColor);
                boolean isDarkColor = DrawableUtils.isDarkColor(info.maskColor);
                if (isFullColor) {
                    if (info.bound.left <= gap || info.bound.right >= this.mDecorWidth - gap) {
                        isExistFullColorOnEdge = true;
                    }
                    fullColorCount++;
                } else if (isDarkColor) {
                    if (info.bound.left <= gap || info.bound.right >= this.mDecorWidth - gap) {
                        isExistDarkColorOnEdge = true;
                    }
                    darkColorCount++;
                } else {
                    if (info.bound.left <= gap || info.bound.right >= this.mDecorWidth - gap) {
                        isExistBrightColorOnEdge = true;
                    }
                    brightColorCount++;
                }
            }
        }
        if (!isExistFullColorOnEdge && fullColorCount > 0 && fullColorCount < size) {
            removeItemsFromResultList(infoList, true, false, false);
            size = infoList.size();
        }
        if (!isExistBrightColorOnEdge && brightColorCount > 0 && brightColorCount < size) {
            removeItemsFromResultList(infoList, false, true, false);
            size = infoList.size();
        }
        if (!isExistDarkColorOnEdge && darkColorCount > 0 && darkColorCount < size) {
            removeItemsFromResultList(infoList, false, false, true);
        }
        if (DEBUG) {
            VLog.i(this.mLogTag, "removeSpecialColorItemsFromListIfNeeded fullColorCount: " + fullColorCount + ", isExistFullColorOnEdge: " + isExistFullColorOnEdge + ", brightColorCount: " + brightColorCount + ", isExistBrightColorOnEdge: " + isExistBrightColorOnEdge + ", darkColorCount: " + darkColorCount + ", isExistDarkColorOnEdge: " + isExistDarkColorOnEdge);
        }
    }

    private void removeItemsFromResultList(ArrayList<DrawableUtils.MaskLayerInfo> infoList, boolean isRemoveFullColor, boolean isRemoveBrightColor, boolean isRemoveDarkColor) {
        int size = infoList.size();
        DrawableUtils.MaskLayerInfo[] specialColorMasks = new DrawableUtils.MaskLayerInfo[size];
        for (int i = 0; i < size; i++) {
            DrawableUtils.MaskLayerInfo info = infoList.get(i);
            if (info != null) {
                if (isRemoveFullColor) {
                    if (DrawableUtils.isFullColor(info.maskColor) && info.bound.left > 0 && info.bound.right < this.mDecorWidth) {
                        specialColorMasks[i] = info;
                    }
                } else if (isRemoveDarkColor) {
                    if (DrawableUtils.isDarkColor(info.maskColor) && info.bound.left > 0 && info.bound.right < this.mDecorWidth) {
                        specialColorMasks[i] = info;
                    }
                } else if (isRemoveBrightColor && !DrawableUtils.isFullColor(info.maskColor) && !DrawableUtils.isDarkColor(info.maskColor) && info.bound.left > 0 && info.bound.right < this.mDecorWidth) {
                    specialColorMasks[i] = info;
                }
            }
        }
        for (int i2 = 0; i2 < size; i2++) {
            DrawableUtils.MaskLayerInfo info2 = specialColorMasks[i2];
            if (info2 != null && infoList.contains(info2)) {
                infoList.remove(info2);
            }
        }
    }

    private void endTraversalAllChildrenWhenScroll() {
        this.mRecoredScrolledView.setRecordedColor(new Integer(0));
        this.mRecoredScrolledView = null;
    }

    private boolean isTraversalChildWhenScrollIfNeeded(View view) {
        if (!(view instanceof ScrollView)) {
            return false;
        }
        Integer recordColor = view.getRecordedColor();
        if (recordColor != null) {
            return false;
        }
        boolean match = canBeNavigationBarTarget(view, this.mTempBounds);
        if (!match || view.getBackground() != null) {
            return false;
        }
        Rect decorBounds = new Rect();
        getViewBounds(this.mDecorView, decorBounds);
        int decorColor = DrawableUtils.getColorFromView(this.mDecorView, decorBounds, this.mDecorWidth, false, false, false, false);
        if (decorColor != 0) {
            boolean isFullColor = DrawableUtils.isFullColor(decorColor);
            if (isFullColor) {
                return true;
            }
            boolean isDarkColor = DrawableUtils.isDarkColor(decorColor);
            if (!isDarkColor) {
                return false;
            }
            return true;
        }
        return true;
    }

    private boolean judgeMapSdk(View view, String viewName) {
        if (viewName == null) {
            return false;
        }
        int result = viewName.indexOf("com.tencent.mapsdk");
        if (result == -1) {
            return false;
        }
        return true;
    }

    private boolean judgeGridView(View view, String viewName) {
        if (view instanceof GridView) {
            return true;
        }
        if (viewName == null) {
            return false;
        }
        int result = viewName.indexOf("GridView]");
        if (result == -1) {
            return false;
        }
        return true;
    }

    private boolean judgeWebView(View view, String viewName) {
        if (view instanceof WebView) {
            return true;
        }
        if (viewName == null) {
            return false;
        }
        int wResult = viewName.indexOf("WebView");
        int cResult = viewName.indexOf("com.uc.webkit");
        int tResult = viewName.indexOf("com.tencent.xweb");
        if (wResult == -1 && cResult == -1 && tResult == -1) {
            return false;
        }
        return true;
    }

    private boolean judgeAppCompatImageView(View view, String viewName) {
        if (viewName == null) {
            return false;
        }
        int result = viewName.indexOf("AppCompatImageView");
        if (result == -1) {
            return false;
        }
        return true;
    }

    private boolean judgeDrawerLayout(View view, String viewName) {
        if (viewName == null) {
            return false;
        }
        int result = viewName.indexOf("android.support.v4.widget.DrawerLayout");
        if (result == -1) {
            return false;
        }
        return true;
    }

    private void getViewBounds(View view, Rect outBounds) {
        view.getGlobalVisibleRect(outBounds, null, true);
        if (this.mIsNotAdjustVisibleBoundWhenAnim) {
            return;
        }
        Rect rect = getTranslateX(view, outBounds);
        outBounds.set(rect);
    }

    private Rect getTranslateX(View view, Rect bounds) {
        Animation anim = view.getAnimation();
        view.getGlobalVisibleRect(this.mTempAnimBounds, null, true);
        if (!this.mTempAnimBounds.intersect(bounds)) {
            this.mTempAnimBounds.setEmpty();
        }
        this.mTempAnimRect.set(this.mTempAnimBounds);
        if (anim != null) {
            initAnimation(view, anim);
            if (anim.isInitialized() || anim.isInitedPreDraw()) {
                this.mTempAnimTransform.clear();
                Animation translate = getTranslateAnimFromSet(anim);
                if (translate != null) {
                    anim = translate;
                }
                if ((anim instanceof TranslateAnimation) && anim.hasStarted() && !anim.hasEnded()) {
                    this.mTempAnimTransform.clear();
                    anim.getTransformationSpecify(this.mTempAnimTransform, false);
                    this.mTempAnimTransform.getMatrix().getValues(this.mMatrixVals);
                    float fromValueY = this.mMatrixVals[5];
                    this.mTempAnimTransform.clear();
                    anim.getTransformationSpecify(this.mTempAnimTransform, true);
                    this.mTempAnimTransform.getMatrix().getValues(this.mMatrixVals);
                    float toValueY = this.mMatrixVals[5];
                    if (toValueY != fromValueY) {
                        anim.getTransformationSpecify(this.mTempAnimTransform, toValueY < fromValueY);
                    } else {
                        anim.getTransformationNodraw(AnimationUtils.currentAnimationTimeMillis(), this.mTempAnimTransform);
                    }
                } else {
                    anim.getTransformationNodraw(AnimationUtils.currentAnimationTimeMillis(), this.mTempAnimTransform);
                }
                Matrix matrix = this.mTempAnimTransform.getMatrix();
                matrix.getValues(this.mMatrixVals);
                if (DEBUG) {
                    VLog.i(this.mLogTag, "view=" + view + "matrix=" + matrix.toString());
                }
                float width = this.mTempAnimBounds.width() * this.mMatrixVals[0];
                float height = this.mTempAnimBounds.height() * this.mMatrixVals[4];
                float left = this.mTempAnimBounds.left + this.mMatrixVals[2];
                float top = (this.mTempAnimBounds.top + this.mMatrixVals[5]) - (view.getHeight() * (1.0f - this.mMatrixVals[4]));
                this.mTempAnimRect.set((int) left, (int) top, (int) (left + width), (int) (top + height));
            }
        }
        if (view.getParent() instanceof View) {
            return getTranslateX((View) view.getParent(), this.mTempAnimRect);
        }
        return this.mTempAnimRect;
    }

    private Animation getTranslateAnimFromSet(Animation anim) {
        List<Animation> list;
        int size;
        if (anim != null && (anim instanceof AnimationSet) && (size = (list = ((AnimationSet) anim).getAnimations()).size()) == 2) {
            boolean isHasAlphaAnim = false;
            Animation translate = null;
            for (int i = 0; i < size; i++) {
                Animation tempAnim = list.get(i);
                if (tempAnim != null && (tempAnim instanceof TranslateAnimation)) {
                    translate = tempAnim;
                }
                if (tempAnim != null && (tempAnim instanceof AlphaAnimation)) {
                    isHasAlphaAnim = true;
                }
            }
            if (translate != null && isHasAlphaAnim) {
                return translate;
            }
            return null;
        }
        return null;
    }

    private void initAnimation(View v, Animation anim) {
        if (!anim.isInitialized() && !anim.isInitedPreDraw()) {
            ViewParent parent = v.getParent();
            if (parent instanceof ViewGroup) {
                int width = ((ViewGroup) parent).getWidth();
                int height = ((ViewGroup) parent).getHeight();
                anim.initialize(v.getWidth(), v.getHeight(), width, height);
                anim.setInitedPreDraw();
            }
        }
    }

    private boolean canBeNavigationBarTarget(View v, Rect outRect) {
        getViewBounds(v, this.mTempBounds);
        outRect.set(this.mTempBounds);
        int visibleLeft = this.mTempBounds.left;
        int visibleTop = this.mTempBounds.top;
        int visibleRight = this.mTempBounds.right;
        int visibleBottom = this.mTempBounds.bottom;
        int visibleWidth = visibleRight - visibleLeft;
        int visibleHeight = visibleBottom - visibleTop;
        int layoutWidth = v.getWidth();
        int layoutHeight = v.getHeight();
        if (visibleWidth <= 0 || visibleHeight <= 0 || layoutWidth <= 0 || layoutHeight <= 0) {
            return false;
        }
        if (v == this.mDecorView) {
            return true;
        }
        this.mIsBottomFullBar = false;
        if ((this.mDockBottomEdge - visibleTop < this.mMinBarHeight || visibleBottom < this.mDockBottomEdge) && (this.mUpDockBottomEdge - visibleTop < this.mMinBarHeight || visibleBottom < this.mUpDockBottomEdge)) {
            return false;
        }
        if (layoutHeight <= this.mMaxBarHeight) {
            boolean isBottomBarItem = layoutWidth < (this.mDecorWidth >> 1);
            if (((v instanceof ImageView) && isBottomBarItem) || (v instanceof WebView)) {
                return false;
            }
            this.mIsBottomFullBar = true;
        }
        return true;
    }

    private float getViewAlpha(View view, boolean includeParent) {
        float alpha = 1.0f;
        while (true) {
            alpha *= view.getAlpha() * view.getTransitionAlpha();
            Animation anim = view.getAnimation();
            if (anim != null) {
                initAnimation(view, anim);
                if (anim.isInitialized() || anim.isInitedPreDraw()) {
                    this.mTempAnimTransform.clear();
                    anim.getTransformationNodraw(AnimationUtils.currentAnimationTimeMillis(), this.mTempAnimTransform);
                    alpha *= this.mTempAnimTransform.getAlpha();
                }
            }
            Object parent = view.getParent();
            if (!includeParent || parent == null || !(parent instanceof View)) {
                break;
            }
            view = (View) parent;
        }
        return alpha;
    }

    private void addMaskInfoToListIfNeeded(View view, int color, boolean isValidColor, Rect bound, boolean force) {
        int colorA = Color.alpha(color);
        if ((colorA != 0.0f || force) && bound.left < this.mDecorWidth && bound.right > 0) {
            int left = bound.left;
            int top = bound.top;
            int right = bound.right;
            int bottom = bound.bottom;
            if (right <= 0) {
                return;
            }
            if (left < 0) {
                left = 0;
            }
            if (left >= this.mDecorWidth) {
                return;
            }
            if (right > this.mDecorWidth) {
                right = this.mDecorWidth;
            }
            float blendRatio = colorA / 255.0f;
            DrawableUtils.MaskLayerInfo maskInfo = new DrawableUtils.MaskLayerInfo();
            maskInfo.view = view;
            maskInfo.blendRatio = blendRatio;
            maskInfo.maskColor = color;
            maskInfo.isValidColor = isValidColor;
            maskInfo.bound = new Rect();
            maskInfo.bound.set(left, top, right, bottom);
            this.mMaskLayerInfoList.add(maskInfo);
            this.mAllLayerInfoList.add(maskInfo);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View getDecorView() {
        return this.mDecorView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public UpdateNavigationBarHandler getUpdateHandler() {
        return this.mUpdateNavigationBarHandler;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long getTimestamp() {
        return this.mUpdateNavigationBarTimestamp;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTimestamp(long time) {
        this.mUpdateNavigationBarTimestamp = time;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ViewTreePostDrawListener getPostDrawListener() {
        return this.mViewTreePostDrawListener;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getDockBottomEdge() {
        return this.mDockBottomEdge;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View getNavigationBarTarget() {
        return this.mNavigationBarTarget;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getDecorHeight() {
        return this.mDecorHeight;
    }

    private static class UpdateNavigationBarHandler extends Handler {
        private WeakReference<NavigationBarController> mControllerReference;

        public UpdateNavigationBarHandler(NavigationBarController controller) {
            this.mControllerReference = null;
            this.mControllerReference = new WeakReference<>(controller);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            NavigationBarController controller;
            ViewTreeObserver observer;
            if (this.mControllerReference == null || (controller = this.mControllerReference.get()) == null) {
                return;
            }
            if (NavigationBarController.DEBUG) {
                VLog.i(controller.mLogTag, "test measure color Controller NavigationBar UpdateNavigationBarHandler controller: " + controller + ", msg: " + msg.what);
            }
            switch (msg.what) {
                case 1:
                    View decorView = controller.getDecorView();
                    if (decorView != null && (observer = decorView.getViewTreeObserver()) != null) {
                        observer.removeOnPostDrawListener(controller.getPostDrawListener());
                        break;
                    }
                    break;
                case 2:
                    controller.updateNavigationBarTarget();
                    long currTime = SystemClock.uptimeMillis();
                    controller.setTimestamp(currTime);
                    if (NavigationBarController.DEBUG) {
                        VLog.i(controller.mLogTag, "test measure color Controller NavigationBar UpdateNavigationBarHandler msg: " + msg.what + ", currTime: " + currTime);
                        break;
                    }
                    break;
            }
        }
    }

    private static class ViewTreePostDrawListener implements IVivoViewTreeObserver.OnPostDrawListener {
        private WeakReference<NavigationBarController> mControllerReference;

        public ViewTreePostDrawListener(NavigationBarController controller) {
            this.mControllerReference = null;
            this.mControllerReference = new WeakReference<>(controller);
        }

        public void onPostDraw(Rect dirty) {
            NavigationBarController controller;
            if (this.mControllerReference == null || (controller = this.mControllerReference.get()) == null) {
                return;
            }
            if (NavigationBarController.DEBUG) {
                VLog.i(controller.mLogTag, "test measure color Controller NavigationBar ViewTreePreDrawListener controller: " + controller + ", dirty = " + dirty);
            }
            int decorHeight = controller.getDecorHeight();
            if (decorHeight > 0) {
                View decorView = controller.getDecorView();
                int currDecorHeight = decorView.getHeight();
                if (decorHeight != currDecorHeight) {
                    controller.initDockEdges();
                }
            }
            if ((dirty == null || dirty.bottom < controller.getDockBottomEdge() || dirty.top >= dirty.bottom) && controller.getNavigationBarTarget() != null) {
                return;
            }
            long currTime = SystemClock.uptimeMillis();
            long timestamp = controller.getTimestamp();
            long delayed = 0 - (currTime - timestamp);
            if (NavigationBarController.DEBUG) {
                VLog.i(controller.mLogTag, "test measure color Controller NavigationBar ViewTreePreDrawListener currTime: " + controller + ", currTime: " + currTime + ", timestamp: " + timestamp + ", delayed:" + delayed);
            }
            UpdateNavigationBarHandler handler = controller.getUpdateHandler();
            if (delayed >= 0) {
                if (handler != null) {
                    handler.removeMessages(2);
                    handler.sendEmptyMessageDelayed(2, delayed);
                    return;
                }
                return;
            }
            if (handler != null) {
                handler.removeMessages(2);
            }
            controller.updateNavigationBarTarget();
            controller.setTimestamp(currTime);
        }
    }

    private boolean isValidColor(int color) {
        return Color.alpha(color) >= 255;
    }

    void removeCallbacks() {
        ViewTreeObserver observer;
        if (DEBUG) {
            VLog.i(this.mLogTag, "test measure color Controller NavigationBar removeCallbacks <--");
        }
        if (this.mDecorView != null && (observer = this.mDecorView.getViewTreeObserver()) != null) {
            observer.removeOnPostDrawListener(this.mViewTreePostDrawListener);
        }
        if (this.mUpdateNavigationBarHandler != null) {
            this.mUpdateNavigationBarHandler.removeCallbacksAndMessages(null);
        }
    }

    void updateLogTag(WindowManager.LayoutParams params) {
        this.mLogTag = "NavigationBarController[" + getTitleSuffix(params) + "]";
    }

    private static String getTitleSuffix(WindowManager.LayoutParams params) {
        if (params == null) {
            return "";
        }
        String[] split = params.getTitle().toString().split("\\.");
        if (split.length <= 0) {
            return "";
        }
        return split[split.length - 1];
    }

    void drawDebug(Canvas canvas) {
        if (DEBUG_DRAW) {
            if (DEBUG) {
                VLog.i(this.mLogTag, "drawDebug, mNavigationBarTarget: " + getViewDebugInfo(this.mNavigationBarTarget));
            }
            if (this.mNavigationBarTarget != null) {
                this.mTempPaint.setColor(-16776961);
                this.mTempPaint.setStyle(Paint.Style.STROKE);
                this.mTempPaint.setStrokeWidth(10.0f);
                this.mTempPaint.setTextSize(50.0f);
                canvas.drawRect(this.mTempBounds, this.mTempPaint);
                if (DEBUG) {
                    VLog.i(this.mLogTag, "drawDebug, drawRect: " + this.mRect);
                }
                this.mTempPaint.setStrokeWidth(5.0f);
                try {
                    canvas.drawText(this.mNavigationBarTarget.getClass().getSimpleName() + "@" + Integer.toHexString(this.mNavigationBarTarget.hashCode()), 100.0f, 200, this.mTempPaint);
                    if (DEBUG) {
                        VLog.i(this.mLogTag, "drawDebug, drawText: " + this.mNavigationBarTarget.getClass().getSimpleName() + "@" + Integer.toHexString(this.mNavigationBarTarget.hashCode()));
                    }
                    canvas.drawText(getIdEntryName(this.mNavigationBarTarget), 100.0f, 200 + 100, this.mTempPaint);
                    if (DEBUG) {
                        VLog.i(this.mLogTag, "drawDebug, drawText: " + getIdEntryName(this.mNavigationBarTarget));
                    }
                    canvas.drawText("[" + this.mTempBounds.left + "," + this.mTempBounds.top + "," + this.mTempBounds.right + "," + this.mTempBounds.bottom + "]", 100.0f, 200 + 200, this.mTempPaint);
                    if (this.mIsDebugSpecialView) {
                        canvas.drawText("SurfaceView", this.mDecorWidth >> 1, 200 + 200, this.mTempPaint);
                    }
                    if (DEBUG) {
                        VLog.i(this.mLogTag, "drawDebug, drawText: " + getIdEntryName(this.mNavigationBarTarget));
                    }
                } catch (Exception e) {
                }
                if (this.mNavigationBarTarget != null) {
                    int targetWidth = this.mNavigationBarTarget.getWidth();
                    int targetHeight = this.mNavigationBarTarget.getHeight();
                    int width = targetWidth / 3;
                    int height = targetHeight / 3;
                    this.mRect.left = 100;
                    this.mRect.top = 200 + 300;
                    this.mRect.right = this.mRect.left + width;
                    this.mRect.bottom = this.mRect.top + height;
                    canvas.save();
                    canvas.translate(this.mRect.left, this.mRect.top);
                    canvas.scale(0.33333334f, 0.33333334f);
                    boolean isWebView = judgeWebView(this.mNavigationBarTarget, getClassName(this.mNavigationBarTarget));
                    if (isWebView) {
                        this.mNavigationBarTarget.drawNoChildren(canvas, true);
                    } else {
                        this.mNavigationBarTarget.drawNoChildren(canvas, false);
                    }
                    canvas.restore();
                    canvas.drawRect(this.mRect, this.mTempPaint);
                    if (DEBUG) {
                        VLog.i(this.mLogTag, "drawDebug, drawDrawable: " + this.mRect + ", mNavigationBarTarget: " + this.mNavigationBarTarget);
                    }
                    this.mTempPaint.setStyle(Paint.Style.FILL);
                    this.mTempPaint.setColor(this.mTargetColor);
                    canvas.drawRect(this.mRect.right + 5, this.mRect.top, this.mRect.right + SecurityKeyException.SK_ERROR_CRYPTO_HEADER, this.mRect.top + 100, this.mTempPaint);
                    return;
                }
                return;
            }
            this.mTempPaint.setColor(-16776961);
            this.mTempPaint.setStyle(Paint.Style.STROKE);
            this.mTempPaint.setStrokeWidth(5.0f);
            this.mTempPaint.setTextSize(50.0f);
            canvas.drawText("mNavigationBarTarget: null", 100.0f, 200, this.mTempPaint);
        }
    }

    private String getViewDebugInfo(View view) {
        if (view == null) {
            return "null";
        }
        return getClassName(view) + "@" + Integer.toHexString(view.hashCode()) + " " + getIdEntryName(view);
    }

    private boolean isImageViewNeedRecordColor(View view, String viewName) {
        if (!(view instanceof ImageView) || viewName == null) {
            return false;
        }
        boolean result = viewName.contains("AppCompatImageView") || viewName.contains("com.facebook.drawee.view.SimpleDraweeView");
        boolean isNeedRecordColor = result ? false : true;
        return isNeedRecordColor;
    }

    private String getClassName(View view) {
        Class clz = view.getClass();
        String className = clz.getName();
        String finalName = "";
        while (className != null && !className.startsWith("android.")) {
            finalName = finalName + "[" + className + "]";
            clz = clz.getSuperclass();
            className = clz.getName();
        }
        return finalName + "[" + className + "]";
    }

    private String getSimpleClassName(View view) {
        Class clz = view.getClass();
        String simpleName = clz.getSimpleName();
        String finalName = "[" + simpleName + "]";
        return finalName;
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:10:0x001d. Please report as an issue. */
    private String getIdEntryName(View view) throws Resources.NotFoundException {
        String pkgname;
        StringBuilder out = new StringBuilder();
        int id = view.getId();
        if (id != -1) {
            Resources r = view.getResources();
            if (id > 0 && Resources.resourceHasPackage(id) && r != null) {
                switch ((-16777216) & id) {
                    case FingerprintConstants.FINGERPRINT_TYPE_COMMON_DOUBLE /* 16777216 */:
                        pkgname = VivoThemeZipFile.PKG_ANDROID;
                        String entryname = r.getResourceEntryName(id);
                        out.append(pkgname);
                        out.append(":");
                        out.append(entryname);
                        break;
                    case 2130706432:
                        pkgname = "app";
                        String entryname2 = r.getResourceEntryName(id);
                        out.append(pkgname);
                        out.append(":");
                        out.append(entryname2);
                        break;
                    default:
                        try {
                            pkgname = r.getResourcePackageName(id);
                            String entryname22 = r.getResourceEntryName(id);
                            out.append(pkgname);
                            out.append(":");
                            out.append(entryname22);
                            break;
                        } catch (Resources.NotFoundException e) {
                            break;
                        }
                }
            }
        }
        return out.toString();
    }
}
