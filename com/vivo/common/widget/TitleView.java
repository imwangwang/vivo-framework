package com.vivo.common.widget;

import android.R;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.FtBuild;
import android.os.LocaleList;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.FtDeviceInfo;
import android.util.FtFeature;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.android.internal.app.VigourTierWrap;
import com.vivo.common.animation.HoverEffect;
import com.vivo.common.utils.VLog;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes.dex */
public abstract class TitleView extends RelativeLayout {
    protected static final int ICON_VIEW_LEFT = 0;
    protected static final int ICON_VIEW_MASK = 1;
    protected static final int ICON_VIEW_RIGHT = 1;
    protected static final int ICON_VIEW_SHIFT = 1;
    protected static final int ICON_VIEW_START_USE_ID = 0;
    private static final int UPDATE_MARGIN = 0;
    private final boolean DEBUG;
    private final String TAG;
    protected boolean enableHover;
    private int heigth;
    protected int imageMarginOuter;
    protected int imagePaddingOuter;
    private boolean isFoldable;
    private boolean isHoleScreen;
    protected boolean isMainTitleViewCenter;
    protected boolean isNotGlobalTheme;
    protected boolean isPad;
    private boolean isRightHoleScreen;
    protected boolean isShowLeftIconText;
    protected boolean isTitleCenter;
    protected boolean isTitleViewCenter;
    private int mBackBtnId;
    protected LinearLayout mCenterView;
    protected Context mContext;
    private int mDefaultBackDescription;
    private Display mDisplay;
    private Drawable mDivider;
    private int mDividerHeight;
    private ValueAnimator mDownAnimator;
    protected int mExtraPadding;
    protected int mHorizontalLineColor;
    protected HoverEffect mHoverEffect;
    protected int mIconViewStartSysId;
    private Map<Integer, View> mIconViews;
    private final PathInterpolator mInterpolator;
    protected AverageLinearLayout mLeftIconLayout;
    private int mOldHoleScreenrightMargin;
    private int mOldRotation;
    protected AverageLinearLayout mRightIconLayout;
    private int mScreenWidth;
    private boolean mShowDivider;
    private ViewProxy mTitleProxy;
    protected int mTitleProxyPadding;
    private final View.OnTouchListener mTouchListener;
    private ValueAnimator mUpAnimator;
    private WindowManager mWindowManager;
    protected int textPaddingInner;
    protected int textPaddingOuter;
    private int width;

    protected abstract ViewProxy initCenterView();

    protected abstract Button initIconView(int i);

    public void handleDown(final View view) {
        if (this.mDownAnimator == null) {
            this.mDownAnimator = new ValueAnimator();
            this.mDownAnimator.setDuration(200L);
            this.mDownAnimator.setInterpolator(this.mInterpolator);
        }
        this.mDownAnimator.removeAllUpdateListeners();
        this.mDownAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.TitleView.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float alpha = ((Float) animation.getAnimatedValue("alpha")).floatValue();
                view.setAlpha(alpha);
            }
        });
        float fromAlpha = 1.0f;
        if (this.mUpAnimator != null && this.mUpAnimator.isRunning()) {
            fromAlpha = ((Float) this.mUpAnimator.getAnimatedValue("alpha")).floatValue();
            this.mUpAnimator.cancel();
        }
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat("alpha", fromAlpha, 0.3f);
        this.mDownAnimator.setValues(alpha);
        this.mDownAnimator.start();
    }

    public void handleUp(final View view) {
        if (this.mUpAnimator == null) {
            this.mUpAnimator = new ValueAnimator();
            this.mUpAnimator.setDuration(250L);
            this.mUpAnimator.setInterpolator(this.mInterpolator);
        }
        this.mUpAnimator.removeAllUpdateListeners();
        this.mUpAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.TitleView.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float alpha = ((Float) animation.getAnimatedValue("alpha")).floatValue();
                view.setAlpha(alpha);
            }
        });
        float fromAlpha = 0.3f;
        if (this.mDownAnimator != null && this.mDownAnimator.isRunning()) {
            fromAlpha = ((Float) this.mDownAnimator.getAnimatedValue("alpha")).floatValue();
            this.mDownAnimator.cancel();
        }
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat("alpha", fromAlpha, 1.0f);
        this.mUpAnimator.setValues(alpha);
        this.mUpAnimator.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isTouchInTarget(View target, MotionEvent event) {
        Rect rect = new Rect(0, 0, target.getWidth(), target.getHeight());
        int x = Math.round(event.getX());
        int y = Math.round(event.getY());
        return rect.contains(x, y);
    }

    private boolean isGlobalTheme(String strFile) {
        try {
            File file = new File(strFile);
            if (!file.exists()) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    protected class IconViewInformation {
        public View self;
        public IconViewInformation right = null;
        public IconViewInformation left = null;
        public IconViewInformation rightVisible = null;
        public IconViewInformation leftVisible = null;

        public IconViewInformation(View view) {
            this.self = view;
        }
    }

    public TitleView(Context context) {
        this(context, null);
    }

    public TitleView(Context context, AttributeSet attrs) throws Resources.NotFoundException {
        super(context, attrs, 50397401);
        this.TAG = "TitleView";
        this.DEBUG = false;
        this.mIconViewStartSysId = 256;
        this.mIconViews = new HashMap();
        this.isMainTitleViewCenter = false;
        this.isTitleCenter = false;
        this.isShowLeftIconText = false;
        this.textPaddingInner = 0;
        this.textPaddingOuter = 0;
        this.imagePaddingOuter = 0;
        this.imageMarginOuter = 0;
        this.mDivider = null;
        this.mDividerHeight = 0;
        this.mShowDivider = false;
        this.isHoleScreen = false;
        this.mDefaultBackDescription = R.string.accessibility_system_action_on_screen_a11y_shortcut_label;
        this.mBackBtnId = 0;
        this.isRightHoleScreen = false;
        this.enableHover = true;
        this.isPad = "tablet".equals(FtDeviceInfo.getDeviceType());
        this.isTitleViewCenter = true;
        this.mInterpolator = new PathInterpolator(0.25f, 0.45f, 0.3f, 1.0f);
        this.isFoldable = VigourTierWrap.isFoldable;
        this.mTouchListener = new View.OnTouchListener() { // from class: com.vivo.common.widget.TitleView.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                if (TitleView.this.mHoverEffect != null && TitleView.this.isPad && TitleView.this.enableHover) {
                    TitleView.this.mHoverEffect.dispatchTouchEvent(event);
                }
                int action = event.getAction();
                switch (action) {
                    case 0:
                        TitleView.this.handleDown(v);
                        break;
                    case 1:
                        if (TitleView.this.isTouchInTarget(v, event)) {
                            v.performClick();
                        }
                        TitleView.this.handleUp(v);
                        break;
                    case 3:
                        TitleView.this.handleUp(v);
                        break;
                }
                return true;
            }
        };
        this.mContext = context;
        setGravity(16);
        TypedArray a = context.obtainStyledAttributes(attrs, new int[]{R.attr.background}, R.attr.windowTitleBackgroundStyle, 0);
        setBackground(a.getDrawable(0));
        a.recycle();
        this.isNotGlobalTheme = !isGlobalTheme("data/bbkcore/theme/vivo");
        initViewLayout();
    }

    private void initViewLayout() throws Resources.NotFoundException {
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        this.mScreenWidth = this.mWindowManager.getDefaultDisplay().getWidth();
        new DisplayMetrics();
        this.mDisplay = this.mWindowManager.getDefaultDisplay();
        this.width = this.mDisplay.getWidth();
        this.heigth = this.mDisplay.getHeight();
        if (this.isHoleScreen) {
            this.isRightHoleScreen = Integer.parseInt(FtFeature.getFeatureAttribute("vivo.hardware.holescreen", "hole_x", "0")) > 540;
        }
        this.mOldRotation = getHoleScreenRotation();
        TypedArray typedArray = this.mContext.obtainStyledAttributes(null, com.vivo.internal.R.styleable.TitleView, 50397401, 0);
        int defaultHeight = typedArray.getDimensionPixelOffset(1, 0);
        this.textPaddingInner = typedArray.getDimensionPixelOffset(6, 0);
        this.textPaddingOuter = typedArray.getDimensionPixelOffset(7, 0);
        this.imagePaddingOuter = typedArray.getDimensionPixelOffset(5, 0);
        this.imageMarginOuter = typedArray.getDimensionPixelOffset(4, 0);
        this.mDivider = typedArray.getDrawable(2);
        this.mDividerHeight = typedArray.getDimensionPixelOffset(0, 0);
        this.mCenterView = new LinearLayout(this.mContext);
        RelativeLayout.LayoutParams pCenterTitle = new RelativeLayout.LayoutParams(-1, defaultHeight);
        pCenterTitle.addRule(20);
        pCenterTitle.addRule(15);
        addView(this.mCenterView, pCenterTitle);
        this.mTitleProxyPadding = this.mContext.getResources().getDimensionPixelSize(51119190);
        this.mTitleProxy = initCenterView();
        RelativeLayout.LayoutParams rParams = new RelativeLayout.LayoutParams(-2, -2);
        rParams.addRule(20);
        rParams.addRule(15);
        if (this.isRightHoleScreen && getHoleScreenRotation() == 1) {
            rParams.leftMargin = Integer.parseInt(FtFeature.getFeatureAttribute("vivo.hardware.holescreen", "hole_y", "0")) * 2;
        }
        this.mLeftIconLayout = new AverageLinearLayout(this.mContext, 0);
        addView(this.mLeftIconLayout, rParams);
        RelativeLayout.LayoutParams rParams2 = new RelativeLayout.LayoutParams(-2, -2);
        rParams2.addRule(21);
        rParams2.addRule(15);
        this.mRightIconLayout = new AverageLinearLayout(this.mContext, 1);
        addView(this.mRightIconLayout, rParams2);
        int vigourTitleSinkHeight = this.mContext.getResources().getDimensionPixelSize(51119188);
        this.mCenterView.setPaddingRelative(getPaddingStart(), vigourTitleSinkHeight, getPaddingEnd(), getPaddingBottom());
        this.mLeftIconLayout.setPaddingRelative(getPaddingStart(), vigourTitleSinkHeight, getPaddingEnd(), getPaddingBottom());
        this.mRightIconLayout.setPaddingRelative(getPaddingStart(), vigourTitleSinkHeight, getPaddingEnd(), getPaddingBottom());
        if (this.isNotGlobalTheme) {
            this.mExtraPadding = isSimplifiedChinese() ? dp2px(0.0f) : dp2px(1.0f);
            this.mHorizontalLineColor = typedArray.getColor(3, 0);
            int foldPadding = this.isFoldable ? dp2px(0.0f) : dp2px(1.0f);
            this.mCenterView.setPaddingRelative(getPaddingStart(), this.mExtraPadding + foldPadding, getPaddingEnd(), getPaddingBottom());
            this.mLeftIconLayout.setPaddingRelative(getPaddingStart(), 0, getPaddingEnd(), getPaddingBottom());
            this.mRightIconLayout.setPaddingRelative(getPaddingStart(), 0, getPaddingEnd(), getPaddingBottom());
        }
        typedArray.recycle();
        TypedArray a = this.mContext.obtainStyledAttributes(null, com.vivo.internal.R.styleable.TitleBtnIcon, 50397191, 0);
        this.mBackBtnId = a.getResourceId(0, 50464525);
        a.recycle();
    }

    protected void updateIconViewGapByUser(IconViewInformation info, boolean visible, int position) {
    }

    protected void adjustLayoutByUser() {
        requestLayout();
    }

    private ViewGroup getParentLayout(int id) {
        int pos = id & 1;
        if (pos == 0) {
            ViewGroup parent = this.mLeftIconLayout;
            return parent;
        }
        if (pos == 1) {
            ViewGroup parent2 = this.mRightIconLayout;
            return parent2;
        }
        throw new IllegalArgumentException("illegal Postion [" + Integer.toBinaryString(pos) + "]");
    }

    protected View getIconViewById(int id) {
        return this.mIconViews.get(Integer.valueOf(id));
    }

    protected int addIconView(int position) {
        switch (position) {
            case 0:
            case 1:
                break;
            default:
                position = 0;
                VLog.e("TitleView", "addIconView illegalArgument position[0], use 0");
                break;
        }
        int i = this.mIconViewStartSysId + 1;
        this.mIconViewStartSysId = i;
        int id = (i << 1) | position;
        addIconViewWidthId(id);
        return id;
    }

    protected void removeIconView(int id) {
        View view = getIconViewById(id);
        ViewGroup parent = getParentLayout(id);
        if (view != null) {
            parent.removeView(view);
            this.mIconViews.remove(Integer.valueOf(id));
        } else {
            VLog.e("TitleView", "removeIconView id[" + id + "] failed, not exists", new Throwable());
        }
    }

    protected void addIconViewWidthId(int id) {
        if (this.mIconViews.get(Integer.valueOf(id)) != null) {
            VLog.e("TitleView", "IconView [" + id + "] has exists");
            return;
        }
        int position = id & 1;
        Button view = initIconView(position);
        if (view == null) {
            throw new RuntimeException("initIconView return null");
        }
        if (this.isNotGlobalTheme) {
            view.setOnTouchListener(this.mTouchListener);
        }
        view.setBackgroundResource(0);
        LinearLayout.LayoutParams lParams = new LinearLayout.LayoutParams(-2, -2);
        lParams.gravity = 17;
        ViewGroup parentLayout = getParentLayout(id);
        parentLayout.addView(view, lParams);
        this.mIconViews.put(Integer.valueOf(id), view);
    }

    protected void addContainerView(int id, View view) {
        if (this.mIconViews.get(Integer.valueOf(id)) != null) {
            VLog.e("TitleView", "IconView [" + id + "] has exists");
            return;
        }
        if (view == null) {
            throw new RuntimeException("initIconView return null");
        }
        LinearLayout.LayoutParams lParams = new LinearLayout.LayoutParams(dp2px(44.0f), dp2px(44.0f));
        lParams.gravity = 17;
        ViewGroup parentLayout = getParentLayout(id);
        parentLayout.addView(view, lParams);
        this.mIconViews.put(Integer.valueOf(id), view);
    }

    protected int dp2px(float dp) {
        float density = Resources.getSystem().getDisplayMetrics().density;
        return (int) ((dp * density) + 0.5f);
    }

    protected boolean isSimplifiedChinese() {
        LocaleList localeList = this.mContext.getResources().getConfiguration().getLocales();
        if (localeList == null || localeList.isEmpty()) {
            return false;
        }
        return "zh_CN".equals(localeList.get(0).toString());
    }

    public void setIconViewDrawableRes(int id, int resId) {
        Button view = (Button) getIconViewById(id);
        if (view != null) {
            view.setId(id);
            view.setBackgroundResource(resId);
            view.setText("");
            if (resId == this.mBackBtnId) {
                view.setContentDescription(getResources().getText(this.mDefaultBackDescription));
                return;
            }
            return;
        }
        VLog.d("TitleView", "setIconViewDrawableRes failed view[" + view + "]");
    }

    @Override // android.widget.RelativeLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthMode = View.MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = View.MeasureSpec.getSize(widthMeasureSpec);
        this.mLeftIconLayout.setMaxWidth(Integer.MAX_VALUE);
        this.mRightIconLayout.setMaxWidth(Integer.MAX_VALUE);
        if (widthMode != 0 && widthSize > 0) {
            super.onMeasure(View.MeasureSpec.makeMeasureSpec(0, 0), heightMeasureSpec);
            int[] padding = calculateViewPadding(widthSize);
            this.mLeftIconLayout.setMaxWidth(padding[0]);
            this.mLeftIconLayout.forceLayout();
            this.mRightIconLayout.setMaxWidth(padding[1]);
            this.mRightIconLayout.forceLayout();
        }
        updateMarginByRotationChanged();
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (widthMode == 0) {
            widthSize = getMeasuredWidth();
        }
        int[] padding2 = calculateViewPadding(widthSize);
        this.mTitleProxy.setOffset(padding2[0], padding2[1]);
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    private int[] calculateViewPadding(int totalLen) {
        if (this.mTitleProxy.supportAutoMove()) {
            return autoAdjustViewPosition(totalLen);
        }
        return adjustViewPosition(totalLen);
    }

    private int[] autoAdjustViewPosition(int totalLen) {
        int rTitleLen;
        int rightOffset;
        int leftOffset;
        int leftLen = Math.max(this.mLeftIconLayout.getMeasuredWidth(), this.textPaddingOuter);
        int rightLen = Math.max(this.mRightIconLayout.getMeasuredWidth(), this.textPaddingOuter);
        int titleLen = this.mTitleProxy.getContentWidth() + (this.mTitleProxyPadding * 2);
        int maxLen = Math.max(leftLen, rightLen);
        int restLen = (totalLen - rightLen) - leftLen;
        if (titleLen <= totalLen / 3 || titleLen <= restLen) {
            rTitleLen = titleLen;
        } else {
            rTitleLen = totalLen / 3;
        }
        int rBtnLen = totalLen - rTitleLen;
        int needLen = leftLen + rightLen + rTitleLen;
        if (needLen <= totalLen) {
            if (maxLen <= rBtnLen / 2 && this.isTitleCenter) {
                rightOffset = maxLen;
                leftOffset = maxLen;
            } else {
                leftOffset = leftLen;
                rightOffset = rightLen;
            }
        } else if (leftLen >= rBtnLen / 2 && rightLen >= rBtnLen / 2) {
            int i = rBtnLen / 2;
            rightOffset = i;
            leftOffset = i;
        } else if (leftLen >= rBtnLen / 2) {
            rightOffset = rightLen;
            leftOffset = rBtnLen - rightOffset;
        } else if (rightLen >= rBtnLen / 2) {
            leftOffset = leftLen;
            rightOffset = rBtnLen - leftOffset;
        } else {
            int i2 = rBtnLen / 2;
            rightOffset = i2;
            leftOffset = i2;
        }
        if (this.isTitleCenter) {
            return new int[]{Math.max(this.mTitleProxyPadding + leftOffset, 0), Math.max(this.mTitleProxyPadding + rightOffset, 0)};
        }
        if (this.mLeftIconLayout.getMeasuredWidth() > this.textPaddingOuter) {
            return new int[]{Math.max(this.textPaddingInner + leftOffset, 0), Math.max(this.mTitleProxyPadding + rightOffset, 0)};
        }
        return new int[]{Math.max(leftOffset, 0), Math.max(this.mTitleProxyPadding + rightOffset, 0)};
    }

    private int[] adjustViewPosition(int totalLen) {
        int leftLen = this.mLeftIconLayout.getMeasuredWidth();
        int rightLen = this.mRightIconLayout.getMeasuredWidth();
        int maxBtnLen = Math.max(leftLen, rightLen);
        int maxPadding = (totalLen - this.mTitleProxy.getContentMinWidth()) / 2;
        int resPadding = Math.max(Math.min(maxPadding, maxBtnLen), 0);
        return new int[]{Math.max(resPadding, 0), Math.max(resPadding, 0)};
    }

    protected class AverageLinearLayout extends LinearLayout {
        static final int POSITION_LEFT = 0;
        static final int POSITION_RIGHT = 1;
        private Map<View, IconViewInformation> mIconViewMap;
        private Map<View, Integer> mLastMaxWidth;
        private int mMaxWidth;
        private int mPosition;

        AverageLinearLayout(Context context, int position) {
            super(context);
            this.mPosition = -1;
            this.mMaxWidth = Integer.MAX_VALUE;
            this.mLastMaxWidth = new HashMap();
            this.mIconViewMap = new HashMap();
            this.mPosition = position;
            setClickable(true);
        }

        void setMaxWidth(int maxWidth) {
            this.mMaxWidth = maxWidth;
        }

        @Override // android.view.ViewGroup
        public void addView(View child, int index, ViewGroup.LayoutParams params) {
            super.addView(child, index, params);
            insertViewInfo(child);
        }

        @Override // android.view.ViewGroup, android.view.ViewManager
        public void removeView(View view) {
            deleteViewInfo(view);
            super.removeView(view);
        }

        private void insertViewInfo(View view) {
            IconViewInformation viewInfo = TitleView.this.new IconViewInformation(view);
            VLog.d("TitleView", "insertViewInfo Count : " + getChildCount());
            addToList(viewInfo);
            this.mIconViewMap.put(view, viewInfo);
            updateViewList(view, false);
        }

        private void deleteViewInfo(View view) {
            IconViewInformation viewInfo = this.mIconViewMap.get(view);
            removeFromList(viewInfo);
            updateViewList(view, true);
            this.mIconViewMap.remove(view);
        }

        private void addToList(IconViewInformation viewInfo) {
            if (viewInfo != null && getChildCount() > 1) {
                View v = getChildAt(getChildCount() - 2);
                IconViewInformation endView = this.mIconViewMap.get(v);
                endView.right = viewInfo;
                viewInfo.left = endView;
            }
        }

        private void removeFromList(IconViewInformation viewInfo) {
            if (viewInfo == null) {
                return;
            }
            IconViewInformation next = viewInfo.right;
            IconViewInformation prev = viewInfo.left;
            if (prev != null) {
                prev.right = next;
            }
            if (next != null) {
                next.left = prev;
            }
        }

        private void updateViewList(View view, boolean hide) {
            IconViewInformation viewInfo = this.mIconViewMap.get(view);
            if (viewInfo == null) {
                return;
            }
            if (!hide) {
                IconViewInformation prev = viewInfo.left;
                IconViewInformation next = viewInfo.right;
                IconViewInformation tmp = prev;
                while (true) {
                    if (tmp == null) {
                        break;
                    }
                    if (tmp.self.getVisibility() != 0) {
                        tmp = tmp.left;
                    } else {
                        viewInfo.leftVisible = tmp;
                        tmp.rightVisible = viewInfo;
                        break;
                    }
                }
                for (IconViewInformation tmp2 = next; tmp2 != null; tmp2 = tmp2.right) {
                    if (tmp2.self.getVisibility() == 0) {
                        viewInfo.rightVisible = tmp2;
                        tmp2.leftVisible = viewInfo;
                        return;
                    }
                }
                return;
            }
            IconViewInformation prev2 = viewInfo.leftVisible;
            IconViewInformation next2 = viewInfo.rightVisible;
            if (prev2 != null) {
                prev2.rightVisible = next2;
            }
            if (next2 != null) {
                next2.leftVisible = prev2;
            }
        }

        private void updateIconViewGap(IconViewInformation info, boolean visible) {
            IconViewInformation prev = this.mPosition == 0 ? info.leftVisible : info.rightVisible;
            IconViewInformation next = this.mPosition == 0 ? info.rightVisible : info.leftVisible;
            if (!visible) {
                setMarginEnd(prev, 0);
                if (isDisplayImage(prev) || isDisplayImage(next)) {
                    if (prev == null) {
                        setMarginStart(next, TitleView.this.imagePaddingOuter);
                    } else if (isDisplayImage(prev)) {
                        if (prev.self.getVisibility() == 8) {
                            setMarginStart(next, isDisplayImage(next) ? TitleView.this.imagePaddingOuter : TitleView.this.textPaddingOuter);
                        } else {
                            setMarginStart(next, isDisplayImage(next) ? 0 : TitleView.this.imagePaddingOuter);
                        }
                    } else if (!isDisplayImage(prev)) {
                        setMarginStart(next, isDisplayImage(next) ? TitleView.this.imagePaddingOuter : TitleView.this.textPaddingOuter);
                    }
                } else {
                    setMarginStart(next, TitleView.this.textPaddingOuter);
                }
            } else {
                setMarginEnd(prev, 0);
                setMarginEnd(info, 0);
                if (isDisplayImage(info) || isDisplayImage(prev)) {
                    if (prev == null || !isDisplayImage(info)) {
                        setMarginStart(info, TitleView.this.imagePaddingOuter);
                    } else {
                        setMarginStart(info, TitleView.this.isNotGlobalTheme ? TitleView.this.imageMarginOuter : 0);
                    }
                } else {
                    setMarginStart(info, TitleView.this.textPaddingOuter);
                }
                if (isDisplayImage(info) || isDisplayImage(next)) {
                    if (isDisplayImage(info) && isDisplayImage(next)) {
                        setMarginStart(next, TitleView.this.isNotGlobalTheme ? TitleView.this.imageMarginOuter : 0);
                    } else {
                        setMarginStart(next, TitleView.this.imagePaddingOuter);
                    }
                } else {
                    setMarginStart(next, TitleView.this.textPaddingOuter);
                }
            }
            TitleView.this.updateIconViewGapByUser(info, visible, this.mPosition);
        }

        private boolean isDisplayText(IconViewInformation info) {
            if (info == null || !(info.self instanceof TextView)) {
                return false;
            }
            CharSequence str = ((TextView) info.self).getText();
            return str == null || !str.toString().equals("");
        }

        private boolean isDisplayImage(IconViewInformation info) {
            if (info != null && (info.self instanceof ViewGroup)) {
                return true;
            }
            if (info == null || !(info.self instanceof TextView)) {
                return false;
            }
            CharSequence str = ((TextView) info.self).getText();
            if (str != null && str.toString().equals("")) {
                return true;
            }
            return false;
        }

        private void setMarginStart(IconViewInformation info, int margin) {
            TitleView titleView;
            float f;
            if (info == null) {
                return;
            }
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) info.self.getLayoutParams();
            if (this.mPosition == 0) {
                if (TitleView.this.isNotGlobalTheme) {
                    if (TitleView.this.isPad) {
                        titleView = TitleView.this;
                        f = 14.0f;
                    } else {
                        titleView = TitleView.this;
                        f = 8.0f;
                    }
                    int fix = titleView.dp2px(f);
                    margin = isDisplayImage(info) ? fix : margin;
                }
                lp.setMarginStart(margin);
            } else {
                lp.setMarginEnd(margin);
            }
            info.self.setLayoutParams(lp);
        }

        private boolean isNEXSetRightIconMarginEnd(IconViewInformation info) {
            return TitleView.this.isNexProduct() && isDisplayImage(info) && info.self.getVisibility() != 8 && (info.rightVisible == null || (info.right != null && info.right.self.getVisibility() == 8)) && (info.self.getId() == 9 || info.self.getId() == 7);
        }

        private boolean isNEXSetRightButtonMarginEnd(IconViewInformation info) {
            return TitleView.this.isNexProduct() && info.self.getId() == 5 && isDisplayImage(info) && info.leftVisible == null && info.rightVisible == null;
        }

        private void setMarginEnd(IconViewInformation info, int margin) {
            if (info == null) {
                return;
            }
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) info.self.getLayoutParams();
            if (this.mPosition == 0) {
                lp.setMarginEnd(margin);
            } else {
                lp.setMarginStart(margin);
            }
            info.self.setLayoutParams(lp);
        }

        @Override // android.widget.LinearLayout, android.view.View
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int childCount = getChildCount();
            int visibleCount = 0;
            int imageWidth = 0;
            int marginWidth = 0;
            for (int i = 0; i < childCount; i++) {
                View v = getChildAt(i);
                if (v.getVisibility() == 0) {
                    updateViewList(v, false);
                } else {
                    updateViewList(v, true);
                }
            }
            for (int i2 = 0; i2 < childCount; i2++) {
                View v2 = getChildAt(i2);
                updateIconViewGap(this.mIconViewMap.get(v2), v2.getVisibility() == 0);
            }
            resetChildMaxWidth();
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            for (int i3 = 0; i3 < childCount; i3++) {
                View v3 = getChildAt(i3);
                if (v3.getVisibility() != 8) {
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v3.getLayoutParams();
                    marginWidth += lp.leftMargin + lp.rightMargin;
                    if (isDisplayImage(this.mIconViewMap.get(v3))) {
                        v3.measure(View.MeasureSpec.makeMeasureSpec(0, 0), View.MeasureSpec.makeMeasureSpec(0, 0));
                        imageWidth += v3.getMeasuredWidth();
                    } else {
                        visibleCount = v3.getVisibility() == 0 ? visibleCount + 1 : visibleCount;
                    }
                }
            }
            int widthSize = View.MeasureSpec.getSize(widthMeasureSpec);
            int widthMode = View.MeasureSpec.getMode(widthMeasureSpec);
            int widthSize2 = Math.min(widthSize, this.mMaxWidth);
            if (widthMode == 0) {
                this.mLastMaxWidth.clear();
                return;
            }
            if (visibleCount > 0 && widthSize2 < getMeasuredWidth()) {
                int aveLen = Math.max(((widthSize2 - imageWidth) - marginWidth) / visibleCount, 0);
                int extraLen = 0;
                for (int i4 = 0; i4 < childCount; i4++) {
                    View childView = getChildAt(i4);
                    if (childView.getVisibility() != 8 && !isDisplayImage(this.mIconViewMap.get(childView)) && (childView instanceof TextView)) {
                        TextView v4 = (TextView) childView;
                        if (v4.getMeasuredWidth() < aveLen) {
                            extraLen += aveLen - v4.getMeasuredWidth();
                        } else {
                            this.mLastMaxWidth.put(v4, Integer.valueOf(aveLen + extraLen));
                            v4.setMaxWidth(aveLen + extraLen);
                            extraLen = 0;
                        }
                    }
                }
                super.onMeasure(View.MeasureSpec.makeMeasureSpec(widthSize2, Integer.MIN_VALUE), heightMeasureSpec);
                return;
            }
            restoreChildMaxWidth();
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }

        private void restoreChildMaxWidth() {
            int childCount = getChildCount();
            for (int i = 0; i < childCount; i++) {
                View v = getChildAt(i);
                if (v.getVisibility() != 8 && isDisplayText(this.mIconViewMap.get(v))) {
                    ((TextView) v).setMaxWidth(this.mLastMaxWidth.get(v) == null ? Integer.MAX_VALUE : this.mLastMaxWidth.get(v).intValue());
                }
            }
        }

        private void resetChildMaxWidth() {
            int childCount = getChildCount();
            for (int i = 0; i < childCount; i++) {
                View v = getChildAt(i);
                if (v.getVisibility() != 8 && isDisplayText(this.mIconViewMap.get(v))) {
                    ((TextView) v).setMaxWidth(Integer.MAX_VALUE);
                }
            }
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mShowDivider) {
            if (this.mDivider != null && this.mDividerHeight > 0) {
                this.mDivider.setBounds(0, getHeight() - this.mDividerHeight, getWidth(), getHeight());
                this.mDivider.draw(canvas);
            } else {
                VLog.e("TitleView", "ignore Horizontal Divider divider=" + this.mDivider + " dividerHeight=" + this.mDividerHeight);
            }
        }
    }

    public void showDivider(boolean show) {
        if (show != this.mShowDivider) {
            this.mShowDivider = show;
            invalidate();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract class ViewProxy {
        public abstract int getContentMinWidth();

        public abstract int getContentWidth();

        protected ViewProxy() {
        }

        public void setOffset(int sOff, int eOff) {
            TitleView.this.mCenterView.setPaddingRelative(sOff, TitleView.this.mCenterView.getPaddingTop(), eOff, TitleView.this.mCenterView.getPaddingBottom());
        }

        public boolean supportAutoMove() {
            return true;
        }
    }

    private int getHoleScreenMarginByRotation() {
        if (!this.isHoleScreen) {
            return 0;
        }
        if (getHoleScreenRotation() == 3 && !this.isRightHoleScreen) {
            int margin = Integer.parseInt(FtFeature.getFeatureAttribute("vivo.hardware.holescreen", "hole_x", "0")) * 2;
            return margin;
        }
        if (!this.isRightHoleScreen || getHoleScreenRotation() != 1) {
            return 0;
        }
        int margin2 = Integer.parseInt(FtFeature.getFeatureAttribute("vivo.hardware.holescreen", "hole_y", "0")) * 2;
        return margin2;
    }

    private boolean isPortraitp(Configuration newConfig) {
        return newConfig.orientation == 1;
    }

    private int getHoleScreenRotation() {
        return this.mDisplay.getRotation();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    private void updateMarginByRotationChanged() {
        if (!this.isHoleScreen || this.mOldRotation == getHoleScreenRotation()) {
            return;
        }
        this.mOldRotation = getHoleScreenRotation();
        int holeScreenrightMargin = getHoleScreenMarginByRotation();
        int windowingMode = this.mContext.getResources().getConfiguration().windowConfiguration.getWindowingMode();
        this.mOldHoleScreenrightMargin = holeScreenrightMargin;
        if (!this.isRightHoleScreen) {
            RelativeLayout.LayoutParams rightParams = (RelativeLayout.LayoutParams) this.mRightIconLayout.getLayoutParams();
            rightParams.rightMargin = holeScreenrightMargin;
            if (this.mRightIconLayout.getParent() != null) {
                ((ViewGroup) this.mRightIconLayout.getParent()).removeView(this.mRightIconLayout);
            }
            addView(this.mRightIconLayout, rightParams);
            return;
        }
        if (6 == windowingMode) {
            return;
        }
        RelativeLayout.LayoutParams leftParams = (RelativeLayout.LayoutParams) this.mLeftIconLayout.getLayoutParams();
        leftParams.leftMargin = holeScreenrightMargin;
        if (this.mLeftIconLayout.getParent() != null) {
            ((ViewGroup) this.mLeftIconLayout.getParent()).removeView(this.mLeftIconLayout);
        }
        addView(this.mLeftIconLayout, leftParams);
    }

    protected boolean isNexProduct() {
        return "PD1923".equals(FtBuild.getProductName()) || "PD1923F_EX".equals(FtBuild.getProductName()) || "PD1924".equals(FtBuild.getProductName()) || "PD1924F_EX".equals(FtBuild.getProductName()) || "PD1924BA".equals(FtBuild.getProductName());
    }
}
