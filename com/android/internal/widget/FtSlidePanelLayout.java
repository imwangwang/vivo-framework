package com.android.internal.widget;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.Region;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Size;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowManager;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Scroller;
import android.widget.TextView;
import com.android.internal.util.Preconditions;
import com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup;
import com.vivo.common.utils.FontSizeLimitUtils;
import com.vivo.common.utils.G2CornerUtil;
import com.vivo.common.utils.VLog;
import com.vivo.framework.themeicon.ThemeIconManager;
import com.vivo.sensor.brightness.info.apptype.AppTypeInfo;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import vivo.app.clipboard.VcdUtils;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class FtSlidePanelLayout extends LinearLayout {
    private static final int ID_AUTOFILL = 16908355;
    private static final int SLIDE_FLING_DURATION = 300;
    private static int S_BORDER_BTN_PADDING_START = 0;
    private static final int S_ID_LEFT_BUTTON_DRAWABLE = 50463742;
    private static final int S_ID_RIGHT_BUTTON_DRAWABLE = 50463745;
    private static int S_ORDINARY_BTN_PADDING_END = 0;
    private static int S_ORDINARY_BTN_PADDING_START = 0;
    private static int S_OVERFLOW_BTN_PADDING_TOP = 0;
    private static int S_OVERFLOW_LEFT_BTN_PADDING_START = 0;
    private static int S_OVERFLOW_RIGHT_BTN_PADDING_END = 0;
    private static final int S_TOOLBAR_OVERFLOW_BTN_LAYOUT = 50528311;
    private final int CLICKABLE;
    private final int DISABLE_ClICKABLE;
    private final int MAX_ITEM_NUME;
    private final String TAG;
    private boolean isDebug;
    private AnimatorSet mAnimatorSet;
    private Drawable mArrowAboveDrawable;
    private Drawable mArrowBelowDrawable;
    private int mArrowHeight;
    private int mArrowWidth;
    private MenuItem mAutofillMenuItem;
    private TextView mAutofillView;
    private Context mContext;
    private int mCornerRadius;
    private PanelPage mCurPage;
    private int mDirection;
    private int mFillletLevel;
    private boolean mFirstLayout;
    private int mGroupId;
    public Map<Integer, LinkedList<MenuItem>> mGroupIdMenuItemMap;
    private boolean mHasSelection;
    private int mHorizontalOffset;
    private boolean mIsBeingDragged;
    private int mLastDownX;
    private int mLastHorizontalOffset;
    private int mLastMotionX;
    private PanelPage mLastPage;
    private ObjectAnimator mLeftBtnAnimator;
    private final ImageButton mLeftButton;
    private int mLeftButtonWidth;
    private final int mMarginHorizontal;
    private View.OnClickListener mMenuItemButtonOnClickListener;
    private int mMenuItemCount;
    private int mOffsetSlop;
    private LinkedList<MenuItem> mOverflowMenuItems;
    private ValueAnimator mPanelAnimator;
    private int mReferenceWidth;
    private ObjectAnimator mRightBtnAnimator;
    private final ImageButton mRightButton;
    private int mRightButtonWidth;
    private int mScreenWidth;
    private Scroller mScroller;
    private int mSelfWidth;
    private boolean mShowRightButton;
    private FtSlideLayout mSlideLayout;
    private int mSuggestedWidth;
    private boolean mSupportTouchScroll;
    private ThemeIconManager mThemeIconManager;
    private int mToolbarContentHeight;
    private int mTotalPageWidth;
    private int mTouchSlop;
    private Drawable rightButtonDrawable;
    private static final PathInterpolator mInterpolator = new PathInterpolator(0.15f, 0.25f, 0.15f, 1.0f);
    private static final PathInterpolator mBtnInterpolator = new PathInterpolator(0.25f, 0.13f, 0.2f, 1.0f);

    enum BorderPadding {
        BorderStart,
        BorderBoth,
        BorderEnd,
        BorderNormal
    }

    public FtSlidePanelLayout(Context context) {
        this(context, null);
    }

    public FtSlidePanelLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FtSlidePanelLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public FtSlidePanelLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.TAG = "FtSlidePanelLayout";
        this.mMenuItemButtonOnClickListener = null;
        this.mContext = null;
        this.mScroller = null;
        this.mDirection = 1;
        this.mFillletLevel = -1;
        this.mArrowAboveDrawable = null;
        this.mArrowBelowDrawable = null;
        this.mArrowWidth = 0;
        this.mArrowHeight = 0;
        this.mScreenWidth = 0;
        this.MAX_ITEM_NUME = 5;
        this.mSuggestedWidth = 0;
        this.isDebug = false;
        this.mGroupId = 1;
        this.DISABLE_ClICKABLE = 128;
        this.CLICKABLE = 255;
        this.mGroupIdMenuItemMap = new HashMap();
        this.mCornerRadius = 0;
        this.mToolbarContentHeight = AppTypeInfo.TYPE_LIFE;
        this.mHasSelection = true;
        this.mHorizontalOffset = 0;
        this.mLastHorizontalOffset = 0;
        this.mIsBeingDragged = false;
        this.mSupportTouchScroll = true;
        WindowManager wm = (WindowManager) context.getSystemService("window");
        this.mScreenWidth = wm.getDefaultDisplay().getWidth();
        this.mContext = new ContextThemeWrapper(context, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.SYSTEM_DEFAULT));
        setGravity(16);
        this.mThemeIconManager = ThemeIconManager.getInstance();
        this.mMarginHorizontal = getResources().getDimensionPixelSize(51118512);
        this.mToolbarContentHeight = getResources().getDimensionPixelSize(51118345);
        S_ORDINARY_BTN_PADDING_START = getResources().getDimensionPixelSize(51118347);
        S_ORDINARY_BTN_PADDING_END = getResources().getDimensionPixelSize(51118346);
        S_BORDER_BTN_PADDING_START = getResources().getDimensionPixelSize(51118349);
        S_OVERFLOW_LEFT_BTN_PADDING_START = getResources().getDimensionPixelSize(51118350);
        S_OVERFLOW_RIGHT_BTN_PADDING_END = getResources().getDimensionPixelSize(51118351);
        S_OVERFLOW_BTN_PADDING_TOP = getResources().getDimensionPixelSize(51118348);
        this.mRightButton = createRightButton();
        Size rightButtonSize = measure(this.mRightButton);
        this.mRightButtonWidth = rightButtonSize.getWidth();
        this.mLeftButton = createLeftButton();
        Size leftButtonSize = measure(this.mLeftButton);
        this.mLeftButtonWidth = leftButtonSize.getWidth();
        this.mScroller = new Scroller(context, new FlingInterpolator());
        this.mSlideLayout = new FtSlideLayout(context);
        this.mAnimatorSet = new AnimatorSet();
        VLog.d("FtSlidePanelLayout", "Configuration: " + getContext().getResources().getConfiguration());
        initCornerRadius();
        initLayout();
        initScroll();
    }

    private void initLayout() {
        setBackgroundResource(50856185);
        setBackgroudSystemColor();
        setElevation(getResources().getDimensionPixelSize(51118534));
        setOutlineSpotShadowColor(getResources().getColor(50856186, null));
        setClipToOutline(true);
        setNightMode(0);
    }

    private void initCornerRadius() {
        if (this.mThemeIconManager != null) {
            this.mFillletLevel = this.mThemeIconManager.getSystemFilletLevel();
        }
        switch (this.mFillletLevel) {
            case 0:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118513);
                break;
            case 1:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118514);
                break;
            case 2:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118515);
                break;
            case 3:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118516);
                break;
            default:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118533);
                break;
        }
    }

    private void initScroll() {
        ViewConfiguration configuration = ViewConfiguration.get(this.mContext);
        this.mTouchSlop = configuration.getScaledTouchSlop();
        this.mOffsetSlop = this.mTouchSlop * 2;
        this.mSupportTouchScroll = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPanelOutline(final int outlineWidth) {
        final boolean isLayoutRtl = isLtRtl();
        setOutlineProvider(new ViewOutlineProvider() { // from class: com.android.internal.widget.FtSlidePanelLayout.1
            private Path g2Path = new Path();

            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                int width = view.getWidth();
                if (isLayoutRtl) {
                    G2CornerUtil.getG2RoundConerPath(this.g2Path, width - outlineWidth, 0.0f, width, view.getHeight(), FtSlidePanelLayout.this.mCornerRadius, true, true, true, true);
                    if (this.g2Path.isEmpty()) {
                        outline.setRoundRect(width - outlineWidth, 0, width, view.getHeight(), FtSlidePanelLayout.this.mCornerRadius);
                        return;
                    }
                } else {
                    G2CornerUtil.getG2RoundConerPath(this.g2Path, 0.0f, 0.0f, outlineWidth, view.getHeight(), FtSlidePanelLayout.this.mCornerRadius, true, true, true, true);
                    if (this.g2Path.isEmpty()) {
                        outline.setRoundRect(0, 0, outlineWidth, view.getHeight(), FtSlidePanelLayout.this.mCornerRadius);
                        return;
                    }
                }
                outline.setPath(this.g2Path);
                outline.setAlpha(0.99f);
            }
        });
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        View.MeasureSpec.getMode(widthMeasureSpec);
        View.MeasureSpec.getSize(widthMeasureSpec);
        View.MeasureSpec.getMode(heightMeasureSpec);
        View.MeasureSpec.getSize(heightMeasureSpec);
        int largestChildHeight = 0;
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
            if (child != null) {
                int freeWidthMeasureSpec = View.MeasureSpec.makeSafeMeasureSpec(View.MeasureSpec.getSize(widthMeasureSpec), 0);
                getChildMeasureSpec(heightMeasureSpec, this.mPaddingTop + this.mPaddingBottom + lp.topMargin + lp.bottomMargin, lp.height);
                child.measure(freeWidthMeasureSpec, heightMeasureSpec);
                child.getMeasuredWidth();
                int childHeight = child.getMeasuredHeight();
                largestChildHeight = Math.max(largestChildHeight, childHeight);
            }
        }
        int i2 = this.mReferenceWidth;
        setMeasuredDimension(resolveSizeAndState(i2, widthMeasureSpec, 0), resolveSizeAndState(this.mToolbarContentHeight, heightMeasureSpec, 0));
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        boolean isLayoutRtl = isLtRtl();
        int paddingTop = this.mPaddingTop;
        int height = bottom - top;
        int width = right - left;
        int i = height - this.mPaddingBottom;
        int childSpace = (height - paddingTop) - this.mPaddingBottom;
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) this.mSlideLayout.getLayoutParams();
        int childLeft = this.mPaddingLeft;
        int childRight = this.mPaddingRight;
        int childTop = ((((childSpace - this.mSlideLayout.getMeasuredHeight()) / 2) + paddingTop) + lp.topMargin) - lp.bottomMargin;
        int childLeft2 = childLeft + lp.leftMargin;
        int childRight2 = childRight + lp.rightMargin;
        if (isLayoutRtl) {
            this.mSlideLayout.layout((width - this.mSlideLayout.getMeasuredWidth()) - childRight2, childTop, width - childRight2, this.mSlideLayout.getMeasuredHeight() + childTop);
        } else {
            this.mSlideLayout.layout(childLeft2, childTop, this.mSlideLayout.getMeasuredWidth() + childLeft2, this.mSlideLayout.getMeasuredHeight() + childTop);
        }
        LinearLayout.LayoutParams blp = (LinearLayout.LayoutParams) this.mLeftButton.getLayoutParams();
        int childTop2 = ((((childSpace - this.mLeftButton.getMeasuredHeight()) / 2) + paddingTop) + blp.topMargin) - blp.bottomMargin;
        int childLeft3 = this.mPaddingLeft;
        int childRight3 = this.mPaddingRight;
        int childLeft4 = childLeft3 + blp.leftMargin;
        int childRight4 = childRight3 + blp.rightMargin;
        if (isLayoutRtl) {
            int btnLeft = (width - childRight4) - this.mCurPage.getPanelWidth();
            this.mLeftButton.layout(btnLeft, childTop2, this.mLeftButtonWidth + btnLeft, this.mLeftButton.getMeasuredHeight() + childTop2);
            this.mRightButton.layout((width - childRight4) - this.mRightButtonWidth, childTop2, width - childRight4, this.mRightButton.getMeasuredHeight() + childTop2);
        } else {
            this.mLeftButton.layout(childLeft4, childTop2, this.mLeftButtonWidth + childLeft4, this.mLeftButton.getMeasuredHeight() + childTop2);
            this.mRightButton.layout(this.mCurPage.getPanelWidth() - this.mRightButtonWidth, childTop2, this.mCurPage.getPanelWidth(), this.mRightButton.getMeasuredHeight() + childTop2);
        }
        Log.d("FtSlidePanelLayout", "onLayout left Button Height:" + this.mLeftButton.getMeasuredHeight() + " right Button Height:" + this.mRightButton.getMeasuredHeight());
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    }

    public void setMenuItemOnClickListener(View.OnClickListener l) {
        this.mMenuItemButtonOnClickListener = l;
    }

    private View createMenuItemButton(Context context, MenuItem menuItem, BorderPadding borderPadding) {
        View menuItemButton = LayoutInflater.from(context).inflate(R.layout.floating_popup_container, (ViewGroup) null);
        if (menuItemButton != null) {
            int start = S_ORDINARY_BTN_PADDING_START;
            int end = S_ORDINARY_BTN_PADDING_END;
            switch (borderPadding) {
                case BorderStart:
                    start += S_BORDER_BTN_PADDING_START;
                    break;
                case BorderBoth:
                    start += S_BORDER_BTN_PADDING_START;
                    end += S_BORDER_BTN_PADDING_START;
                    break;
                case BorderEnd:
                    end += S_BORDER_BTN_PADDING_START;
                    break;
            }
            menuItemButton.setPaddingRelative(start, menuItemButton.getTop(), end, menuItemButton.getBottom());
            menuItemButton.setNightMode(0);
        }
        if (menuItem != null) {
            updateMenuItemButton(menuItemButton, menuItem);
        }
        return menuItemButton;
    }

    private void updateMenuItemButton(View menuItemButton, MenuItem menuItem) {
        TextView buttonText = (TextView) menuItemButton.findViewById(R.id.floating_toolbar_menu_item_image);
        if (buttonText == null) {
            return;
        }
        if (menuItem.getItemId() == 16908355 && this.mMenuItemCount > 1) {
            this.mAutofillView = buttonText;
            this.mAutofillMenuItem = menuItem;
        }
        buttonText.setTextColor(getResources().getColor(50856226, null));
        if (TextUtils.isEmpty(menuItem.getTitle())) {
            buttonText.setVisibility(8);
        } else {
            buttonText.setVisibility(0);
            buttonText.setText(menuItem.getTitle());
        }
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, buttonText, 5);
        ImageView buttonIcon = (ImageView) menuItemButton.findViewById(R.id.floating);
        if (menuItem.getIcon() == null) {
            buttonIcon.setVisibility(8);
            if (buttonText != null) {
                buttonText.setPaddingRelative(0, 0, 0, 0);
            }
        } else {
            buttonIcon.setVisibility(0);
            buttonIcon.setImageDrawable(menuItem.getIcon());
        }
        CharSequence contentDescription = menuItem.getContentDescription();
        if (TextUtils.isEmpty(contentDescription)) {
            menuItemButton.setContentDescription(menuItem.getTitle());
        } else {
            menuItemButton.setContentDescription(contentDescription);
        }
    }

    private void setButtonTagAndClickListener(View menuItemButton, MenuItem menuItem) {
        menuItemButton.setTag(VivoLocalFloatingToolbarPopup.MenuItemRepr.of(menuItem));
        Preconditions.checkNotNull(this.mMenuItemButtonOnClickListener);
        menuItemButton.setOnClickListener(this.mMenuItemButtonOnClickListener);
    }

    private boolean isIconOnlyMenuItem(MenuItem menuItem) {
        if (TextUtils.isEmpty(menuItem.getTitle()) && menuItem.getIcon() != null) {
            return true;
        }
        return false;
    }

    public boolean isLtRtl() {
        return isRtl();
    }

    private boolean isRtl() {
        return this.mContext.getApplicationInfo().hasRtlSupport() && this.mContext.getResources().getConfiguration().getLayoutDirection() == 1;
    }

    private void scrollToNextPage() {
        if (this.mCurPage.mNext != null) {
            this.mLastPage = this.mCurPage;
            this.mCurPage = this.mCurPage.mNext;
        }
        restoreAutofillMenuText();
        int dx = getScrollOffset(true);
        if (isLtRtl()) {
            dx *= -1;
        }
        vcd_show();
        vcd_page(1, 1);
        doPanelSwitchAnimator(true);
        this.mSlideLayout.scrollToNextPage(dx, 300);
    }

    private void scrollToPriviousPage() {
        if (this.mCurPage.mPrivious != null) {
            this.mLastPage = this.mCurPage;
            this.mCurPage = this.mCurPage.mPrivious;
        }
        restoreAutofillMenuText();
        int dx = getScrollOffset(false);
        if (isLtRtl()) {
            dx *= -1;
        }
        vcd_page(1, 2);
        doPanelSwitchAnimator(false);
        this.mSlideLayout.scrollToPriviousPage(dx, 300);
    }

    private void doPanelSwitchAnimator(boolean positive) {
        if (this.mAnimatorSet != null) {
            this.mAnimatorSet.cancel();
        }
        this.mAnimatorSet = new AnimatorSet();
        Animator panelAnimator = createPanelAnimator(300, positive);
        Animator leftBtnAnimator = createLeftBtnAnimator(300, positive);
        Animator rightBtnAnimator = createRightBtnAnimator(300, positive);
        AnimatorSet.Builder builder = this.mAnimatorSet.play(panelAnimator);
        if (leftBtnAnimator != null) {
            builder.with(leftBtnAnimator);
        }
        if (rightBtnAnimator != null) {
            builder.with(rightBtnAnimator);
        }
        this.mAnimatorSet.addListener(new Animator.AnimatorListener() { // from class: com.android.internal.widget.FtSlidePanelLayout.2
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                Log.d("FtSlidePanelLayout", "Animator start");
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                Log.d("FtSlidePanelLayout", "Animator end");
                FtSlidePanelLayout.this.refreshPanelArrow(true);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
                Log.d("FtSlidePanelLayout", "Animator cacel");
                FtSlidePanelLayout.this.refreshPanelArrow(true);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animation) {
            }
        });
        this.mAnimatorSet.start();
    }

    private Animator createPanelAnimator(int duration, boolean positive) {
        int start = this.mLastPage.getPanelWidth();
        int end = this.mCurPage.getPanelWidth();
        ValueAnimator animator = ValueAnimator.ofInt(start, end);
        animator.setInterpolator(mInterpolator);
        animator.setDuration(duration);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.internal.widget.FtSlidePanelLayout.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                int value = ((Integer) animation.getAnimatedValue()).intValue();
                FtSlidePanelLayout.this.setPanelOutline(value);
            }
        });
        return animator;
    }

    private Animator createLeftBtnAnimator(int duration, boolean positive) {
        int start;
        int end;
        int duration2;
        int start2;
        int end2;
        int start3;
        int end3;
        ObjectAnimator animator = null;
        if (isLtRtl()) {
            int gap = this.mCurPage.getPanelWidth() - this.mLastPage.getPanelWidth();
            if (this.mLastPage.haveRight() && this.mCurPage.haveRight()) {
                if (gap > 0) {
                    start3 = 0;
                    end3 = gap * (-1);
                    duration -= 20;
                } else {
                    start3 = 0;
                    end3 = gap * (-1);
                }
                VLog.d("FtSlidePanelLayout", " rigth move gap:" + gap + " start:" + start3 + " end:" + end3);
                ObjectAnimator animator2 = ObjectAnimator.ofFloat(this.mLeftButton, "translationX", start3, end3);
                animator2.setInterpolator(mInterpolator);
                animator2.setDuration(duration);
                return animator2;
            }
            if (this.mLastPage.haveRight() && !this.mCurPage.haveRight()) {
                if (gap > 0) {
                    start2 = 0;
                    end2 = (gap * (-1)) - this.mLeftButtonWidth;
                    duration -= 20;
                } else {
                    start2 = 0;
                    end2 = this.mLeftButtonWidth * (-1);
                }
                VLog.d("FtSlidePanelLayout", " rigth move out gap:" + gap + " start:" + start2 + " end:" + end2);
                ObjectAnimator animator3 = ObjectAnimator.ofFloat(this.mLeftButton, "translationX", start2, end2);
                animator3.setInterpolator(mInterpolator);
                animator3.setDuration(duration);
                return animator3;
            }
            if (this.mLastPage.haveRight() || !this.mCurPage.haveRight()) {
                return null;
            }
            this.mLeftButton.setVisibility(0);
            if (gap > 0) {
                start = this.mLeftButtonWidth * (-1);
                end = gap * (-1);
                duration2 = duration - 20;
            } else {
                int start4 = this.mLeftButtonWidth;
                start = start4 * (-1);
                end = gap * (-1);
                duration2 = duration + 20;
            }
            VLog.d("FtSlidePanelLayout", " rigth move in gap:" + gap + " start:" + start + " end:" + end);
            ObjectAnimator animator4 = ObjectAnimator.ofFloat(this.mLeftButton, "translationX", start, end);
            animator4.setInterpolator(mInterpolator);
            animator4.setDuration(duration2);
            return animator4;
        }
        if (this.mLastPage.haveLeft() && this.mCurPage.haveLeft()) {
            return null;
        }
        if (this.mLastPage.haveLeft() && !this.mCurPage.haveLeft()) {
            animator = ObjectAnimator.ofFloat(this.mLeftButton, "translationX", 0.0f, this.mLeftButtonWidth * (-1));
        }
        if (!this.mLastPage.haveLeft() && this.mCurPage.haveLeft()) {
            this.mLeftButton.setVisibility(0);
            animator = ObjectAnimator.ofFloat(this.mLeftButton, "translationX", this.mLeftButtonWidth * (-1), 0.0f);
        }
        animator.setInterpolator(mBtnInterpolator);
        animator.setDuration(duration);
        return animator;
    }

    private Animator createRightBtnAnimator(int duration, boolean positive) {
        int start;
        int end;
        int duration2;
        int start2;
        int end2;
        int start3;
        int end3;
        ObjectAnimator animator = null;
        if (isLtRtl()) {
            if (this.mLastPage.haveLeft() && this.mCurPage.haveLeft()) {
                return null;
            }
            if (this.mLastPage.haveLeft() && !this.mCurPage.haveLeft()) {
                animator = ObjectAnimator.ofFloat(this.mRightButton, "translationX", 0.0f, this.mLeftButtonWidth);
            }
            if (!this.mLastPage.haveLeft() && this.mCurPage.haveLeft()) {
                this.mRightButton.setVisibility(0);
                animator = ObjectAnimator.ofFloat(this.mRightButton, "translationX", this.mLeftButtonWidth, 0.0f);
            }
            animator.setInterpolator(mBtnInterpolator);
            animator.setDuration(duration);
            return animator;
        }
        int gap = this.mCurPage.getPanelWidth() - this.mLastPage.getPanelWidth();
        if (this.mLastPage.haveRight() && this.mCurPage.haveRight()) {
            if (gap > 0) {
                start3 = 0;
                end3 = gap;
                duration -= 20;
            } else {
                start3 = 0;
                end3 = gap;
            }
            VLog.d("FtSlidePanelLayout", " rigth move gap:" + gap + " start:" + start3 + " end:" + end3);
            ObjectAnimator animator2 = ObjectAnimator.ofFloat(this.mRightButton, "translationX", start3, end3);
            animator2.setInterpolator(mInterpolator);
            animator2.setDuration(duration);
            return animator2;
        }
        if (this.mLastPage.haveRight() && !this.mCurPage.haveRight()) {
            if (gap > 0) {
                start2 = 0;
                end2 = this.mRightButtonWidth + gap;
                duration -= 20;
            } else {
                start2 = 0;
                end2 = this.mRightButtonWidth;
            }
            VLog.d("FtSlidePanelLayout", " rigth move out gap:" + gap + " start:" + start2 + " end:" + end2);
            ObjectAnimator animator3 = ObjectAnimator.ofFloat(this.mRightButton, "translationX", start2, end2);
            animator3.setInterpolator(mInterpolator);
            animator3.setDuration(duration);
            return animator3;
        }
        if (this.mLastPage.haveRight() || !this.mCurPage.haveRight()) {
            return null;
        }
        this.mRightButton.setVisibility(0);
        if (gap > 0) {
            start = this.mRightButtonWidth;
            end = gap;
            duration2 = duration - 20;
        } else {
            start = this.mRightButtonWidth;
            end = gap;
            duration2 = duration + 20;
        }
        VLog.d("FtSlidePanelLayout", " rigth move in gap:" + gap + " start:" + start + " end:" + end);
        ObjectAnimator animator4 = ObjectAnimator.ofFloat(this.mRightButton, "translationX", start, end);
        animator4.setInterpolator(mInterpolator);
        animator4.setDuration(duration2);
        return animator4;
    }

    @Override // android.view.View
    public void computeScroll() {
        super.computeScroll();
    }

    private int getScrollOffset(boolean positive) {
        if (positive) {
            int offset = this.mLastPage.getWidthwithBorderPadding();
            if (!this.mLastPage.haveLeft()) {
                return offset - this.mLeftButtonWidth;
            }
            return offset;
        }
        int offset2 = this.mCurPage.getWidthwithBorderPadding();
        if (!this.mCurPage.haveLeft()) {
            offset2 -= this.mLeftButtonWidth;
        }
        return offset2 * (-1);
    }

    private int getPageScrollOffset(PanelPage page) {
        VLog.d("FtSlidePanelLayout", "page scroll offset");
        int offset = getPageGrandWidth(page);
        if (page.haveLeft()) {
            offset -= this.mLeftButtonWidth;
        }
        if (isRtl()) {
            return offset * (-1);
        }
        return offset;
    }

    private int getPageGrandWidth(PanelPage page) {
        int width = 0;
        if (page != null) {
            for (PanelPage page2 = page.mPrivious; page2 != null; page2 = page2.mPrivious) {
                width += page2.getWidthwithBorderPadding();
            }
        }
        VLog.d("FtSlidePanelLayout", "page grand width:" + width);
        return width;
    }

    public void layoutHorizantalMenuItems(LinkedList<MenuItem> MenuItems, int suggestedWidth, boolean isFirstLayout) {
        Preconditions.checkNotNull(MenuItems);
        if ((this.mMarginHorizontal * 2) + suggestedWidth >= this.mScreenWidth) {
            this.mReferenceWidth = this.mScreenWidth - (this.mMarginHorizontal * 2);
        } else {
            this.mReferenceWidth = suggestedWidth;
        }
        removeAllViews();
        this.mSlideLayout.removeAllViews();
        this.mAutofillView = null;
        this.mAutofillMenuItem = null;
        this.mSlideLayout.resetScroll();
        calculatePanelPage(MenuItems);
        ViewGroup.LayoutParams slideParams = new ViewGroup.LayoutParams(-1, -1);
        this.mSlideLayout.setLayoutParams(slideParams);
        addView(this.mSlideLayout);
        ViewGroup.LayoutParams leftButtonParams = this.mLeftButton.getLayoutParams();
        leftButtonParams.height = this.mToolbarContentHeight;
        this.mLeftButton.setLayoutParams(leftButtonParams);
        this.mLeftButton.setVisibility(4);
        addView(this.mLeftButton);
        ViewGroup.LayoutParams rightButtonParams = this.mRightButton.getLayoutParams();
        rightButtonParams.height = this.mToolbarContentHeight;
        this.mRightButton.setLayoutParams(rightButtonParams);
        this.mRightButton.setVisibility(4);
        addView(this.mRightButton);
        setAutofillMenuText();
        setPanelOutline(this.mCurPage.getPanelWidth());
        vcd_show();
        refreshPanelArrow(false);
    }

    public View getMenuItem(int index) {
        if (this.mSlideLayout != null) {
            return this.mSlideLayout.getChildAt(index);
        }
        return null;
    }

    public int getMenuItemCount() {
        if (this.mSlideLayout != null) {
            return this.mSlideLayout.getChildCount();
        }
        return 0;
    }

    private void calculatePanelPage(LinkedList<MenuItem> MenuItems) {
        int i;
        int leftButtonWidth;
        int sum;
        int count;
        PanelPage page = new PanelPage();
        page.setOrder(1);
        this.mCurPage = page;
        int count2 = MenuItems.size();
        int sum2 = 1;
        int sumWidth = 0;
        int leftButtonWidth2 = this.mLeftButton.getMeasuredWidth();
        int rightButtonWidth = this.mRightButton.getMeasuredWidth();
        View autoView = null;
        MenuItem autoMenu = null;
        this.mMenuItemCount = count2;
        boolean tripartite = true;
        VLog.d("FtSlidePanelLayout", "resetPanelPage leftButtonWidth:" + leftButtonWidth2 + " rightButtonWidth:" + rightButtonWidth);
        int i2 = 0;
        while (i2 < count2) {
            MenuItem menuItem = MenuItems.get(i2);
            BorderPadding borderPadding = getMenuItemBorderPadding(i2, count2);
            View menuItemButton = createMenuItemButton(this.mContext, menuItem, borderPadding);
            int sum3 = sum2;
            if (menuItem.getItemId() != 16908355) {
                i = 0;
            } else {
                i = 0;
                this.mHasSelection = false;
            }
            menuItemButton.measure(i, i);
            int childWidth = menuItemButton.getMeasuredWidth();
            if (page.mPrivious == null) {
                leftButtonWidth = leftButtonWidth2;
                if (menuItem.getItemId() == 16908355 && count2 > 1) {
                    count = count2;
                    autoView = menuItemButton;
                    autoMenu = menuItem;
                    sum2 = sum3;
                }
                i2++;
                count2 = count;
                leftButtonWidth2 = leftButtonWidth;
            } else {
                leftButtonWidth = leftButtonWidth2;
            }
            VLog.d("FtSlidePanelLayout", "resetPanelPage i:" + i2 + " count:" + count2 + " page.haveLeft():" + page.haveLeft() + " childWidth:" + childWidth);
            page.mLeftArrow = page.haveLeft() ? leftButtonWidth : 0;
            page.mRightArrow = (i2 == count2 + (-1) && autoView == null) ? 0 : rightButtonWidth;
            if (tripartite && menuItem.getOrder() >= 100 && count2 > 1 && menuItem.getItemId() != 16908355) {
                tripartite = false;
                page.mNext = new PanelPage();
                page.mNext.mPrivious = page;
                page.mRightArrow = page.haveRight() ? rightButtonWidth : 0;
                page.mWidth = sumWidth;
                page.mWidthWithArrow = page.mWidth + page.mLeftArrow + page.mRightArrow;
                page = page.mNext;
                page.setOrder(page.mPrivious.getOrder() + 1);
                sum = 0;
                sumWidth = 0;
            } else {
                sum = sum3;
            }
            if (sum <= 5) {
                count = count2;
                if (sumWidth + childWidth + page.mLeftArrow + page.mRightArrow > this.mReferenceWidth) {
                }
                sum2 = sum + 1;
                sumWidth += childWidth;
                setButtonTagAndClickListener(menuItemButton, menuItem);
                this.mSlideLayout.addView(menuItemButton);
                page.appendItem(menuItem.getTitle().toString(), i2);
                i2++;
                count2 = count;
                leftButtonWidth2 = leftButtonWidth;
            } else {
                count = count2;
            }
            VLog.d("FtSlidePanelLayout", "page#: " + page.toString());
            page.mNext = new PanelPage();
            page.mNext.mPrivious = page;
            page.mRightArrow = page.haveRight() ? rightButtonWidth : 0;
            page.mWidth = sumWidth;
            page.mWidthWithArrow = page.mWidth + page.mLeftArrow + page.mRightArrow;
            page = page.mNext;
            page.setOrder(page.mPrivious.getOrder() + 1);
            sum = 0;
            sumWidth = 0;
            if (autoView != null && page.mPrivious != null) {
                setButtonTagAndClickListener(autoView, autoMenu);
                this.mSlideLayout.addView(autoView);
                page.appendItem(menuItem.getTitle().toString(), i2);
                sum = 0 + 1;
                sumWidth = 0 + autoView.getMeasuredWidth();
                autoView = null;
                autoMenu = null;
                if (sumWidth + childWidth + page.mLeftArrow + page.mRightArrow > this.mReferenceWidth) {
                    page.mNext = new PanelPage();
                    page.mNext.mPrivious = page;
                    page.mRightArrow = page.haveRight() ? rightButtonWidth : 0;
                    page.mWidth = sumWidth;
                    page.mWidthWithArrow = page.mWidth + page.mLeftArrow + page.mRightArrow;
                    page = page.mNext;
                    sum = 0;
                    sumWidth = 0;
                }
            }
            sum2 = sum + 1;
            sumWidth += childWidth;
            setButtonTagAndClickListener(menuItemButton, menuItem);
            this.mSlideLayout.addView(menuItemButton);
            page.appendItem(menuItem.getTitle().toString(), i2);
            i2++;
            count2 = count;
            leftButtonWidth2 = leftButtonWidth;
        }
        page.mWidth = sumWidth;
        page.mWidthWithArrow = page.mWidth + page.mLeftArrow + page.mRightArrow;
        if (autoView != null) {
            page.mNext = new PanelPage();
            page.mNext.mPrivious = page;
            page.mRightArrow = page.haveRight() ? rightButtonWidth : 0;
            page.mWidth = sumWidth;
            page.mWidthWithArrow = page.mWidth + page.mLeftArrow + page.mRightArrow;
            page = page.mNext;
            page.setOrder(page.mPrivious.getOrder() + 1);
            setButtonTagAndClickListener(autoView, autoMenu);
            this.mSlideLayout.addView(autoView);
            page.appendItem(autoMenu.getTitle().toString(), 0);
            int sumWidth2 = autoView.getMeasuredWidth();
            page.mWidth = sumWidth2;
            page.mWidthWithArrow = page.mWidth + page.mLeftArrow + page.mRightArrow;
        }
        resetPanelWidth();
        VLog.d("FtSlidePanelLayout", "page: " + page.toString());
    }

    public int getPanleWidth() {
        return this.mReferenceWidth;
    }

    private void setAutofillMenuText() {
        if (this.mAutofillView != null && this.mAutofillMenuItem != null) {
            this.mAutofillView.setText("v" + ((Object) this.mAutofillMenuItem.getTitle()));
        }
    }

    private void restoreAutofillMenuText() {
        if (this.mAutofillView != null && this.mAutofillMenuItem != null) {
            this.mAutofillView.setText(this.mAutofillMenuItem.getTitle());
            this.mAutofillView = null;
            this.mAutofillMenuItem = null;
        }
    }

    private void resetPanelWidth() {
        int maxWidth = 0;
        this.mTotalPageWidth = 0;
        for (PanelPage temp = this.mCurPage; temp != null; temp = temp.mNext) {
            maxWidth = Math.max(maxWidth, temp.getPanelWidth());
            this.mTotalPageWidth += temp.mWidth;
        }
        this.mReferenceWidth = Math.min(maxWidth, this.mReferenceWidth);
    }

    private BorderPadding getMenuItemBorderPadding(int index, int count) {
        BorderPadding borderPadding = BorderPadding.BorderNormal;
        if (count == 1) {
            BorderPadding borderPadding2 = BorderPadding.BorderBoth;
            return borderPadding2;
        }
        if (index == 0) {
            BorderPadding borderPadding3 = BorderPadding.BorderStart;
            return borderPadding3;
        }
        if (index == count - 1) {
            BorderPadding borderPadding4 = BorderPadding.BorderEnd;
            return borderPadding4;
        }
        return borderPadding;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshPanelArrow(boolean requestAccessibility) {
        boolean isLayoutRtl = isLtRtl();
        VLog.d("FtSlidePanelLayout", "refreshPanelArrow mCurPage: " + this.mCurPage.toString() + " haveLeft:" + this.mCurPage.haveLeft() + " haveRight:" + this.mCurPage.haveRight() + " isLayoutRtl:" + isLayoutRtl);
        if (isLayoutRtl) {
            if (this.mCurPage != null && this.mCurPage.haveLeft()) {
                this.mRightButton.setVisibility(0);
            } else {
                this.mRightButton.setVisibility(4);
            }
            if (this.mCurPage != null && this.mCurPage.haveRight()) {
                this.mLeftButton.setVisibility(0);
            } else {
                this.mLeftButton.setVisibility(4);
            }
        } else {
            if (this.mCurPage != null && this.mCurPage.haveLeft()) {
                this.mLeftButton.setVisibility(0);
            } else {
                this.mLeftButton.setVisibility(4);
            }
            if (this.mCurPage != null && this.mCurPage.haveRight()) {
                this.mRightButton.setVisibility(0);
            } else {
                this.mRightButton.setVisibility(4);
            }
        }
        if (requestAccessibility) {
            if (this.mLeftButton.getVisibility() == 0 && this.mRightButton.getVisibility() == 0) {
                if (this.mRightButton.isAccessibilityFocused()) {
                    this.mLeftButton.requestAccessibilityFocus();
                } else {
                    this.mRightButton.requestAccessibilityFocus();
                }
            } else if (this.mLeftButton.getVisibility() == 0) {
                this.mLeftButton.requestAccessibilityFocus();
            } else if (this.mRightButton.getVisibility() == 0) {
                this.mRightButton.requestAccessibilityFocus();
            }
        }
        this.mLeftButton.setTranslationX(0.0f);
        this.mRightButton.setTranslationX(0.0f);
        requestLayout();
    }

    public void setTouchableRegion(Region touchableRegion) {
        boolean isLayoutRtl = isLtRtl();
        if (isLayoutRtl) {
            touchableRegion.set(new Region((((int) getX()) + getMeasuredWidth()) - this.mCurPage.getPanelWidth(), (int) getY(), ((int) getX()) + getMeasuredWidth(), ((int) getY()) + getMeasuredHeight()));
        } else {
            touchableRegion.set(new Region((int) getX(), (int) getY(), ((int) getX()) + this.mCurPage.getPanelWidth(), ((int) getY()) + getMeasuredHeight()));
        }
    }

    private ImageButton createRightButton() {
        ImageButton rightButton = (ImageButton) LayoutInflater.from(this.mContext).inflate(R.layout.floating_popup_open_overflow_button, (ViewGroup) null);
        int buttonDrawableID = isRtl() ? S_ID_LEFT_BUTTON_DRAWABLE : S_ID_RIGHT_BUTTON_DRAWABLE;
        rightButton.setImageTintList(null);
        rightButton.setImageResource(buttonDrawableID);
        rightButton.setBackgroundResource(50856185);
        setImageSystemColor(rightButton);
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(-2, -2);
        params.height = this.mToolbarContentHeight;
        rightButton.setPaddingRelative(0, S_OVERFLOW_BTN_PADDING_TOP, S_OVERFLOW_LEFT_BTN_PADDING_START, S_OVERFLOW_BTN_PADDING_TOP);
        VLog.d("FtSlidePanelLayout", "createRightButton params.height:" + params.height);
        rightButton.setLayoutParams(params);
        rightButton.setOnClickListener(new View.OnClickListener() { // from class: com.android.internal.widget.FtSlidePanelLayout$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$createRightButton$0(view);
            }
        });
        rightButton.setNightMode(0);
        rightButton.setContentDescription(this.mContext.getString(51249170));
        return rightButton;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$createRightButton$0(View v) {
        if (isLtRtl()) {
            scrollToPriviousPage();
        } else {
            scrollToNextPage();
        }
    }

    private ImageButton createLeftButton() {
        ImageButton leftButton = (ImageButton) LayoutInflater.from(this.mContext).inflate(S_TOOLBAR_OVERFLOW_BTN_LAYOUT, (ViewGroup) null);
        int buttonDrawableID = isRtl() ? S_ID_RIGHT_BUTTON_DRAWABLE : S_ID_LEFT_BUTTON_DRAWABLE;
        leftButton.setImageResource(buttonDrawableID);
        leftButton.setBackgroundResource(50856185);
        setImageSystemColor(leftButton);
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(-2, -2);
        params.height = this.mToolbarContentHeight;
        leftButton.setPaddingRelative(S_OVERFLOW_LEFT_BTN_PADDING_START, S_OVERFLOW_BTN_PADDING_TOP, 0, S_OVERFLOW_BTN_PADDING_TOP);
        leftButton.setLayoutParams(params);
        VLog.d("FtSlidePanelLayout", "createLeftButton params.height:" + params.height);
        leftButton.setOnClickListener(new View.OnClickListener() { // from class: com.android.internal.widget.FtSlidePanelLayout$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$createLeftButton$1(view);
            }
        });
        leftButton.setNightMode(0);
        leftButton.setContentDescription(this.mContext.getString(51249171));
        return leftButton;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$createLeftButton$1(View v) {
        if (isLtRtl()) {
            scrollToNextPage();
        } else {
            scrollToPriviousPage();
        }
    }

    private static Size measure(View view) {
        Preconditions.checkState(view.getParent() == null);
        view.measure(0, 0);
        return new Size(view.getMeasuredWidth(), view.getMeasuredHeight());
    }

    protected int getOverflowButtonWidth() {
        return this.mLeftButtonWidth;
    }

    private void setBackgroudSystemColor() {
        int[] colorWheel;
        if (this.mThemeIconManager != null && this.mThemeIconManager.isEnableSystemColorMode() && isFosNightMode(getContext()) && (colorWheel = this.mThemeIconManager.getSystemColorWheelIntArray()) != null) {
            setBackgroundColor(colorWheel[5]);
        }
    }

    private void setImageSystemColor(ImageButton button) {
        int[] colorWheel;
        if (button != null && this.mThemeIconManager != null && this.mThemeIconManager.isEnableSystemColorMode() && isFosNightMode(getContext()) && (colorWheel = this.mThemeIconManager.getSystemColorWheelIntArray()) != null) {
            button.setBackgroundColor(colorWheel[5]);
        }
    }

    private static boolean isFosNightMode(Context context) {
        int mode = context.getResources().getConfiguration().uiMode & 48;
        return mode == 32;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (!this.mSupportTouchScroll) {
            return super.onInterceptTouchEvent(event);
        }
        int action = event.getAction();
        if ((action == 2 && this.mIsBeingDragged) || super.onInterceptTouchEvent(event)) {
            return true;
        }
        switch (event.getActionMasked()) {
            case 0:
                this.mLastMotionX = (int) event.getX();
                this.mLastDownX = (int) event.getX();
                this.mHorizontalOffset = this.mSlideLayout.getScrollX();
                this.mLastHorizontalOffset = this.mHorizontalOffset;
                break;
            case 2:
                int x = (int) event.getX();
                int xDiff = Math.abs(x - this.mLastMotionX);
                VLog.d("FtSlidePanelLayout", "intercept x:" + x + " mLastMotionX:" + this.mLastMotionX + " mTouchSlop:" + this.mTouchSlop);
                if (xDiff > this.mTouchSlop) {
                    this.mIsBeingDragged = true;
                    this.mLastMotionX = x;
                    break;
                }
                break;
        }
        VLog.d("FtSlidePanelLayout", "intercept mIsBeingDragged:" + this.mIsBeingDragged + " mHorizontalOffset:" + this.mHorizontalOffset);
        return this.mIsBeingDragged;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case 1:
            case 3:
                this.mIsBeingDragged = false;
                handleTouchUp(event);
                break;
            case 2:
                handleTouchMove(event);
                this.mLastMotionX = (int) event.getX();
                break;
        }
        return true;
    }

    private void handleTouchMove(MotionEvent event) {
        applyTouchScrollOffset(event);
        restoreAutofillMenuText();
        this.mSlideLayout.scrollTo(this.mHorizontalOffset, 0);
        invalidate();
    }

    private void applyTouchScrollOffset(MotionEvent event) {
        int dx;
        int offsetx = (((int) event.getX()) - this.mLastMotionX) * (-1);
        int minHorizontalOffset = getMinHorizontalOffset();
        int maxHorizontalOffset = getMaxHorizontalOffset();
        int totalOffset = this.mHorizontalOffset + offsetx;
        if (totalOffset < minHorizontalOffset) {
            dx = totalOffset < minHorizontalOffset - this.mOffsetSlop ? (int) Math.ceil((1.0f - ((minHorizontalOffset * 1.0f) / totalOffset)) * offsetx) : (int) Math.floor((1.0f - ((minHorizontalOffset * 1.0f) / totalOffset)) * offsetx);
        } else if (totalOffset > maxHorizontalOffset) {
            dx = totalOffset > this.mOffsetSlop + maxHorizontalOffset ? (int) Math.floor((1.0f - ((maxHorizontalOffset * 1.0f) / totalOffset)) * offsetx) : (int) Math.ceil((1.0f - ((maxHorizontalOffset * 1.0f) / totalOffset)) * offsetx);
        } else {
            dx = offsetx;
        }
        this.mHorizontalOffset += dx;
        VLog.d("FtSlidePanelLayout", " apply touch scroll offset mHorizontalOffset: " + this.mHorizontalOffset + " maxHorizontalOffset:" + maxHorizontalOffset + " minHorizontalOffset" + minHorizontalOffset + " mLastMotionX:" + this.mLastMotionX + " offsetx:" + offsetx + " dx:" + dx);
    }

    private void handleTouchUp(MotionEvent event) {
        VLog.d("FtSlidePanelLayout", "Handle touch up mLastHorizontalOffset: " + this.mLastHorizontalOffset);
        int curx = (int) event.getX();
        int dx = curx - this.mLastDownX;
        if (isRtl()) {
            if (dx < this.mOffsetSlop * (-1) && this.mCurPage.mPrivious != null) {
                touchScrollToPrivious();
                return;
            } else if (dx > this.mOffsetSlop && this.mCurPage.mNext != null) {
                touchScrollToNext();
                return;
            } else {
                int diffx = getPageScrollOffset(this.mCurPage);
                this.mSlideLayout.doScrollTo(diffx - this.mHorizontalOffset, 300);
                return;
            }
        }
        if (dx < this.mOffsetSlop * (-1) && this.mCurPage.mNext != null) {
            touchScrollToNext();
        } else if (dx > this.mOffsetSlop && this.mCurPage.mPrivious != null) {
            touchScrollToPrivious();
        } else {
            int diffx2 = getPageScrollOffset(this.mCurPage);
            this.mSlideLayout.doScrollTo(diffx2 - this.mHorizontalOffset, 300);
        }
    }

    private void touchScrollToNext() {
        VLog.d("FtSlidePanelLayout", "touch scroll to next");
        if (this.mCurPage.mNext != null) {
            this.mLastPage = this.mCurPage;
            this.mCurPage = this.mCurPage.mNext;
        }
        int curPageOffset = getPageScrollOffset(this.mCurPage);
        int dx = curPageOffset - this.mHorizontalOffset;
        vcd_show();
        vcd_page(2, 1);
        VLog.d("FtSlidePanelLayout", " touch scroll to Next curPageOffset:" + curPageOffset + " dx:" + dx);
        doPanelSwitchAnimator(true);
        this.mSlideLayout.scrollToNextPage(dx, 300);
    }

    private void touchScrollToPrivious() {
        VLog.d("FtSlidePanelLayout", "touch scroll to privious");
        if (this.mCurPage.mPrivious != null) {
            this.mLastPage = this.mCurPage;
            this.mCurPage = this.mCurPage.mPrivious;
        }
        int curPageOffset = getPageScrollOffset(this.mCurPage);
        int dx = curPageOffset - this.mHorizontalOffset;
        vcd_page(2, 2);
        VLog.d("FtSlidePanelLayout", " touch scroll to privious curPageOffset:" + curPageOffset + " dx:" + dx);
        doPanelSwitchAnimator(false);
        this.mSlideLayout.scrollToPriviousPage(dx, 300);
    }

    private int getMinHorizontalOffset() {
        int offset = 0;
        for (PanelPage page = this.mCurPage; page.mNext != null; page = page.mNext) {
            offset += page.mNext.getPanelWidth();
        }
        int offset2 = offset + this.mOffsetSlop;
        if (isRtl()) {
            return offset2 * (-1);
        }
        return this.mOffsetSlop * (-1);
    }

    private int getMaxHorizontalOffset() {
        int offset = 0;
        for (PanelPage page = this.mCurPage; page.mNext != null; page = page.mNext) {
            offset += page.mNext.getPanelWidth();
        }
        int offset2 = offset + this.mOffsetSlop;
        if (isRtl()) {
            return this.mOffsetSlop;
        }
        return offset2;
    }

    private void vcd_show() {
        HashMap<String, String> data = new HashMap<>();
        String packageName = getContext().getPackageName();
        data.put("button", this.mCurPage.getItemNames());
        data.put("page_num", String.valueOf(this.mCurPage.getOrder()));
        data.put("apk", packageName);
        data.put("select_text", this.mHasSelection ? "1" : "0");
        VcdUtils.vcd_lc_1(getContext(), "1919", "1919|10002", data);
    }

    private void vcd_page(int type, int direct) {
        HashMap<String, String> data = new HashMap<>();
        data.put("type", String.valueOf(type));
        data.put("direct", String.valueOf(direct));
        VcdUtils.vcd_lc_1(getContext(), "1919", "1919|10004", data);
    }

    private class FlingInterpolator implements Interpolator {
        private FlingInterpolator() {
        }

        @Override // android.animation.TimeInterpolator
        public float getInterpolation(float input) {
            return ((float) Math.pow(input - 1.0f, 3.0d)) + 1.0f;
        }
    }

    private class PanelPage {
        public PanelPage mNext = null;
        public PanelPage mPrivious = null;
        public int mWidth = 0;
        public int mWidthWithArrow = 0;
        public int mLeftArrow = 0;
        public int mRightArrow = 0;
        private int mOrder = 0;
        private StringBuilder mItemNames = new StringBuilder(128);

        public PanelPage() {
        }

        public int getWidthwithBorderPadding() {
            int width = this.mWidth;
            return width;
        }

        public int getPanelWidth() {
            int width = this.mWidth + (haveLeft() ? FtSlidePanelLayout.this.mLeftButtonWidth : 0) + (haveRight() ? FtSlidePanelLayout.this.mRightButtonWidth : 0);
            return width;
        }

        public boolean haveLeft() {
            return this.mPrivious != null;
        }

        public boolean haveRight() {
            return this.mNext != null;
        }

        public void setOrder(int order) {
            this.mOrder = order;
        }

        public int getOrder() {
            return this.mOrder;
        }

        public void appendItem(String itemName, int index) {
            if (!"".equals(this.mItemNames.toString())) {
                this.mItemNames.append(",");
            }
            this.mItemNames.append(itemName).append("_" + (index + 1));
        }

        public String getItemNames() {
            return this.mItemNames.toString();
        }

        public String toString() {
            StringBuilder b = new StringBuilder(128);
            b.append("PanelPage { ");
            toShortString(b);
            b.append(" } ");
            return b.toString();
        }

        public void toShortString(StringBuilder b) {
            b.append(" mPrivious='" + (this.mPrivious != null ? Integer.valueOf(this.mPrivious.hashCode()) : " null ") + '\'');
            b.append(" mNext='" + (this.mNext != null ? Integer.valueOf(this.mNext.hashCode()) : " null ") + '\'');
            b.append(" mWidth='" + this.mWidth + '\'');
            b.append(" mWidthWithArrow='" + this.mWidthWithArrow + '\'');
            b.append(" mLeftArrow='" + this.mLeftArrow + '\'');
            b.append(" mRightArrow='" + this.mRightArrow + '\'');
            b.append(" mItemNames='" + ((Object) this.mItemNames) + '\'');
            b.append(" mOrder='" + this.mOrder + '\'');
        }
    }
}
