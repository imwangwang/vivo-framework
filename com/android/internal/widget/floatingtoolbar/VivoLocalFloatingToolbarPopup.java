package com.android.internal.widget.floatingtoolbar;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.ComponentName;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Region;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.FtDeviceInfo;
import android.util.FtFeature;
import android.util.Property;
import android.util.Size;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewRootImpl;
import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.view.animation.Transformation;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;
import com.android.internal.util.Preconditions;
import com.android.internal.widget.FtMainPanelLayout;
import com.android.internal.widget.FtSlidePanelLayout;
import com.vivo.common.utils.VLog;
import com.vivo.services.cipher.utils.SecurityKeyException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/* loaded from: classes.dex */
public final class VivoLocalFloatingToolbarPopup implements FloatingToolbarPopup {
    private static final int MAX_OVERFLOW_SIZE = 4;
    private static final int MIN_OVERFLOW_SIZE = 2;
    private static final String TAG = "VivoLocalFloatingToolbarPopup";
    private final Drawable mArrow;
    private final AnimationSet mCloseOverflowAnimation;
    private final int mContainerMarginHorizontal;
    private final int mContainerMarginVertical;
    private final ViewGroup mContentContainer;
    private final Context mContext;
    private final AnimatorSet mDismissAnimation;
    private final Interpolator mFastOutLinearInInterpolator;
    private final Interpolator mFastOutSlowInInterpolator;
    private boolean mHidden;
    private final AnimatorSet mHideAnimation;
    private final int mIconTextSpacing;
    private boolean mIsOverflowOpen;
    private final int mLineHeight;
    private final Interpolator mLinearOutSlowInInterpolator;
    private final Interpolator mLogAccelerateInterpolator;
    private FtSlidePanelLayout mMainPanel;
    private Size mMainPanelSize;
    private final int mMarginHorizontal;
    private final int mMarginVertical;
    private MenuItem.OnMenuItemClickListener mOnMenuItemClickListener;
    private final AnimationSet mOpenOverflowAnimation;
    private boolean mOpenOverflowUpwards;
    private final Drawable mOverflow;
    private final Animation.AnimationListener mOverflowAnimationListener;
    private final ImageButton mOverflowButton;
    private final Size mOverflowButtonSize;
    private final OverflowPanel mOverflowPanel;
    private Size mOverflowPanelSize;
    private final OverflowPanelViewHelper mOverflowPanelViewHelper;
    private final View mParent;
    private final PopupWindow mPopupWindow;
    private final AnimatorSet mShowAnimation;
    private int mSuggestedWidth;
    private final AnimatedVectorDrawable mToArrow;
    private final AnimatedVectorDrawable mToOverflow;
    private int mTransitionDurationScale;
    int rootViewLeftOnScreen;
    int rootViewLeftOnWindow;
    int rootViewTopOnScreen;
    int rootViewTopOnWindow;
    private int vigour_side_padding;
    private final Rect mViewPortOnScreen = new Rect();
    private final Point mCoordsOnWindow = new Point();
    private final int[] mTmpCoords = new int[2];
    private final int MAX_ITEM_NUME = 5;
    private final Region mTouchableRegion = new Region();
    private final ViewTreeObserver.OnComputeInternalInsetsListener mInsetsComputer = new ViewTreeObserver.OnComputeInternalInsetsListener() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup$$ExternalSyntheticLambda2
        public final void onComputeInternalInsets(ViewTreeObserver.InternalInsetsInfo internalInsetsInfo) {
            this.f$0.lambda$new$0(internalInsetsInfo);
        }
    };
    private final Runnable mPreparePopupContentRTLHelper = new Runnable() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.1
        @Override // java.lang.Runnable
        public void run() {
            VivoLocalFloatingToolbarPopup.this.setPanelsStatesAtRestingPosition();
            VivoLocalFloatingToolbarPopup.this.setContentAreaAsTouchableSurface();
            VivoLocalFloatingToolbarPopup.this.mContentContainer.setAlpha(1.0f);
        }
    };
    private boolean mDismissed = true;
    private final Map<MenuItemRepr, MenuItem> mMenuItems = new LinkedHashMap();
    private final View.OnClickListener mMenuItemButtonOnClickListener = new View.OnClickListener() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            MenuItem menuItem;
            if (VivoLocalFloatingToolbarPopup.this.mOnMenuItemClickListener == null) {
                return;
            }
            Object tag = v.getTag();
            if (!(tag instanceof MenuItemRepr) || (menuItem = (MenuItem) VivoLocalFloatingToolbarPopup.this.mMenuItems.get((MenuItemRepr) tag)) == null) {
                return;
            }
            VivoLocalFloatingToolbarPopup.this.mOnMenuItemClickListener.onMenuItemClick(menuItem);
        }
    };
    private final Rect mPreviousContentRect = new Rect();
    private boolean mWidthChanged = true;

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0(ViewTreeObserver.InternalInsetsInfo info) {
        info.contentInsets.setEmpty();
        info.visibleInsets.setEmpty();
        if (this.mMainPanel != null) {
            this.mMainPanel.setTouchableRegion(this.mTouchableRegion);
        }
        info.touchableRegion.set(this.mTouchableRegion);
        info.setTouchableInsets(3);
    }

    public VivoLocalFloatingToolbarPopup(Context context, View parent) {
        this.mMainPanel = null;
        this.mParent = (View) Objects.requireNonNull(parent);
        this.mContext = applyDefaultTheme(context);
        this.vigour_side_padding = this.mContext.getResources().getDimensionPixelOffset(51118612);
        this.mContentContainer = createContentContainer(this.mContext);
        this.mContentContainer.setBackgroundDrawable(new ColorDrawable(0));
        this.mPopupWindow = createPopupWindow(this.mContentContainer);
        this.mMarginHorizontal = parent.getResources().getDimensionPixelSize(R.dimen.handwriting_bounds_offset_bottom);
        this.mMarginVertical = parent.getResources().getDimensionPixelSize(R.dimen.harmful_app_name_padding_top);
        this.mLineHeight = context.getResources().getDimensionPixelSize(51118343);
        this.mIconTextSpacing = context.getResources().getDimensionPixelSize(R.dimen.handwriting_bounds_offset_left);
        this.mContainerMarginHorizontal = parent.getResources().getDimensionPixelSize(51118512);
        this.mContainerMarginVertical = parent.getResources().getDimensionPixelSize(51118512);
        this.mLogAccelerateInterpolator = new LogAccelerateInterpolator();
        this.mFastOutSlowInInterpolator = AnimationUtils.loadInterpolator(this.mContext, R.interpolator.fast_out_slow_in);
        this.mLinearOutSlowInInterpolator = AnimationUtils.loadInterpolator(this.mContext, R.interpolator.linear_out_slow_in);
        this.mFastOutLinearInInterpolator = AnimationUtils.loadInterpolator(this.mContext, R.interpolator.fast_out_linear_in);
        this.mArrow = this.mContext.getResources().getDrawable(50464960, this.mContext.getTheme());
        this.mArrow.setAutoMirrored(true);
        this.mOverflow = this.mContext.getResources().getDrawable(50464958, this.mContext.getTheme());
        this.mOverflow.setAutoMirrored(true);
        this.mToArrow = (AnimatedVectorDrawable) this.mContext.getResources().getDrawable(50464959, this.mContext.getTheme());
        this.mToArrow.setAutoMirrored(true);
        this.mToOverflow = (AnimatedVectorDrawable) this.mContext.getResources().getDrawable(50464961, this.mContext.getTheme());
        this.mToOverflow.setAutoMirrored(true);
        this.mOverflowButton = createOverflowButton();
        Size tempSize = measure(this.mOverflowButton);
        this.mOverflowButtonSize = new Size(tempSize.getWidth(), (int) this.mContext.getResources().getDimension(51118343));
        this.mMainPanel = createSlidePanel();
        this.mOverflowPanelViewHelper = new OverflowPanelViewHelper(this.mContext, this.mIconTextSpacing);
        this.mOverflowPanel = createOverflowPanel();
        this.mOverflowAnimationListener = createOverflowAnimationListener();
        this.mOpenOverflowAnimation = new AnimationSet(true);
        this.mOpenOverflowAnimation.setAnimationListener(this.mOverflowAnimationListener);
        this.mCloseOverflowAnimation = new AnimationSet(true);
        this.mCloseOverflowAnimation.setAnimationListener(this.mOverflowAnimationListener);
        this.mShowAnimation = createEnterAnimation(this.mContentContainer);
        this.mDismissAnimation = createExitAnimation(this.mContentContainer, SecurityKeyException.SK_ERROR_CRYPTO_HEADER, new AnimatorListenerAdapter() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                VivoLocalFloatingToolbarPopup.this.mPopupWindow.dismiss();
                VivoLocalFloatingToolbarPopup.this.mContentContainer.removeAllViews();
            }
        });
        this.mHideAnimation = createExitAnimation(this.mContentContainer, 0, new AnimatorListenerAdapter() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.4
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                VivoLocalFloatingToolbarPopup.this.mPopupWindow.dismiss();
            }
        });
    }

    public boolean setOutsideTouchable(boolean outsideTouchable, PopupWindow.OnDismissListener onDismiss) {
        boolean ret = false;
        if (this.mPopupWindow.isOutsideTouchable() ^ outsideTouchable) {
            this.mPopupWindow.setOutsideTouchable(outsideTouchable);
            this.mPopupWindow.setFocusable(!outsideTouchable);
            this.mPopupWindow.update();
            ret = true;
        }
        this.mPopupWindow.setOnDismissListener(onDismiss);
        return ret;
    }

    private void layoutMenuItems(List<MenuItem> menuItems, MenuItem.OnMenuItemClickListener menuItemClickListener, int suggestedWidth) {
        this.mOnMenuItemClickListener = menuItemClickListener;
        cancelOverflowAnimations();
        clearPanels();
        updateMenuItems(menuItems, menuItemClickListener);
        layoutMainPanelItems(menuItems, getAdjustedToolbarWidth(suggestedWidth)).isEmpty();
        updatePopupSize();
    }

    private void updateMenuItems(List<MenuItem> menuItems, MenuItem.OnMenuItemClickListener menuItemClickListener) {
        this.mMenuItems.clear();
        for (MenuItem menuItem : menuItems) {
            this.mMenuItems.put(MenuItemRepr.of(menuItem), menuItem);
        }
        this.mOnMenuItemClickListener = menuItemClickListener;
    }

    private boolean isLayoutRequired(List<MenuItem> menuItems) {
        return !MenuItemRepr.reprEquals(menuItems, this.mMenuItems.values());
    }

    public void setWidthChanged(boolean widthChanged) {
        this.mWidthChanged = widthChanged;
    }

    public void setSuggestedWidth(int suggestedWidth) {
        int difference = Math.abs(suggestedWidth - this.mSuggestedWidth);
        this.mWidthChanged = ((double) difference) > ((double) this.mSuggestedWidth) * 0.2d;
        this.mSuggestedWidth = suggestedWidth;
    }

    public void show(List<MenuItem> menuItems, MenuItem.OnMenuItemClickListener menuItemClickListener, Rect contentRect) throws Resources.NotFoundException {
        if (isLayoutRequired(menuItems) || this.mWidthChanged) {
            dismiss();
            layoutMenuItems(menuItems, menuItemClickListener, this.mSuggestedWidth);
        } else {
            updateMenuItems(menuItems, menuItemClickListener);
        }
        if (!isShowing()) {
            show(contentRect);
        } else if (!this.mPreviousContentRect.equals(contentRect)) {
            updateCoordinates(contentRect);
        }
        this.mWidthChanged = false;
        this.mPreviousContentRect.set(contentRect);
    }

    private void show(Rect contentRectOnScreen) throws Resources.NotFoundException {
        Objects.requireNonNull(contentRectOnScreen);
        if (isShowing() || !isParentWindowValid(this.mParent)) {
            return;
        }
        this.mHidden = false;
        this.mDismissed = false;
        cancelDismissAndHideAnimations();
        cancelOverflowAnimations();
        refreshCoordinatesAndOverflowDirection(contentRectOnScreen);
        preparePopupContent();
        int mWidth = this.mContext.getResources().getDisplayMetrics().widthPixels;
        if (isInRTLMode() && this.mCoordsOnWindow.x + this.mPopupWindow.getWidth() > mWidth) {
            this.mCoordsOnWindow.x = (mWidth - this.mPopupWindow.getWidth()) - this.vigour_side_padding;
        }
        if (FtFeature.isFeatureSupport(32) && !isPortraitp()) {
            this.mCoordsOnWindow.x = this.mCoordsOnWindow.x > FtDeviceInfo.getEarHeight(this.mContext) ? this.mCoordsOnWindow.x : FtDeviceInfo.getEarHeight(this.mContext);
        }
        this.mPopupWindow.showAtLocation(this.mParent, 0, this.mCoordsOnWindow.x, this.mCoordsOnWindow.y);
        onAccessbilityToolbarMenuItem();
        setTouchableSurfaceInsetsComputer();
    }

    public void dismiss() {
        if (this.mDismissed) {
            return;
        }
        this.mHidden = false;
        this.mDismissed = true;
        this.mHideAnimation.cancel();
        runDismissAnimation();
        setZeroTouchableSurface();
    }

    public void hide() {
        if (!isShowing()) {
            return;
        }
        this.mHidden = true;
        this.mPopupWindow.dismiss();
        setZeroTouchableSurface();
    }

    public boolean isShowing() {
        return (this.mDismissed || this.mHidden) ? false : true;
    }

    public boolean isHidden() {
        return this.mHidden;
    }

    private void updateCoordinates(Rect contentRectOnScreen) throws Resources.NotFoundException {
        Objects.requireNonNull(contentRectOnScreen);
        if (!isShowing() || !this.mPopupWindow.isShowing()) {
            return;
        }
        cancelOverflowAnimations();
        refreshCoordinatesAndOverflowDirection(contentRectOnScreen);
        preparePopupContent();
        this.mPopupWindow.update(this.mCoordsOnWindow.x, this.mCoordsOnWindow.y, this.mPopupWindow.getWidth(), this.mPopupWindow.getHeight());
    }

    private void refreshCoordinatesAndOverflowDirection(Rect contentRectOnScreen) throws Resources.NotFoundException {
        int availableHeightAboveContent;
        int minimumOverflowHeightWithMargin;
        refreshViewPort();
        contentRectOnScreen.bottom = (int) (contentRectOnScreen.bottom + (this.mMarginVertical * 1.5d));
        int left_p = Math.min(contentRectOnScreen.centerX() - (this.mPopupWindow.getWidth() / 2), this.mViewPortOnScreen.right - this.mPopupWindow.getWidth());
        if (left_p < this.mViewPortOnScreen.left) {
            left_p = this.mViewPortOnScreen.left;
        }
        int x = left_p;
        int statusBarHeight = getStatusBarHeight();
        if (this.mViewPortOnScreen.top < statusBarHeight) {
            availableHeightAboveContent = contentRectOnScreen.top - statusBarHeight;
        } else {
            int availableHeightAboveContent2 = contentRectOnScreen.top;
            availableHeightAboveContent = availableHeightAboveContent2 - this.mViewPortOnScreen.top;
        }
        int availableHeightBelowContent = this.mViewPortOnScreen.bottom - contentRectOnScreen.bottom;
        int margin = this.mMarginVertical * 2;
        int toolbarHeightWithVerticalMargin = this.mLineHeight + margin;
        if (!hasOverflow()) {
            toolbarHeightWithVerticalMargin = this.mMainPanel.getMeasuredHeight() + margin + (this.mContainerMarginHorizontal * 2);
            if (availableHeightAboveContent >= toolbarHeightWithVerticalMargin) {
                minimumOverflowHeightWithMargin = contentRectOnScreen.top - toolbarHeightWithVerticalMargin;
            } else if (availableHeightAboveContent >= this.mMainPanel.getMeasuredHeight()) {
                minimumOverflowHeightWithMargin = ((contentRectOnScreen.top - this.mMainPanel.getMeasuredHeight()) - margin) - this.mContainerMarginHorizontal;
            } else if (availableHeightBelowContent >= toolbarHeightWithVerticalMargin) {
                minimumOverflowHeightWithMargin = contentRectOnScreen.bottom;
            } else {
                int y = this.mLineHeight;
                if (availableHeightBelowContent >= y + this.mContainerMarginVertical) {
                    minimumOverflowHeightWithMargin = contentRectOnScreen.bottom - this.mMarginVertical;
                } else {
                    int y2 = contentRectOnScreen.bottom;
                    minimumOverflowHeightWithMargin = (y2 - this.mMarginVertical) - this.mContainerMarginHorizontal;
                }
            }
        } else {
            int minimumOverflowHeightWithMargin2 = calculateOverflowHeight(2) + margin;
            int availableHeightThroughContentDown = (this.mViewPortOnScreen.bottom - contentRectOnScreen.top) + toolbarHeightWithVerticalMargin;
            int availableHeightThroughContentUp = (contentRectOnScreen.bottom - this.mViewPortOnScreen.top) + toolbarHeightWithVerticalMargin;
            if (availableHeightAboveContent >= minimumOverflowHeightWithMargin2) {
                updateOverflowHeight(availableHeightAboveContent - margin);
                int y3 = contentRectOnScreen.top - this.mPopupWindow.getHeight();
                this.mOpenOverflowUpwards = true;
                minimumOverflowHeightWithMargin = y3;
            } else if (availableHeightAboveContent >= toolbarHeightWithVerticalMargin && availableHeightThroughContentDown >= minimumOverflowHeightWithMargin2) {
                updateOverflowHeight(availableHeightThroughContentDown - margin);
                int y4 = contentRectOnScreen.top - toolbarHeightWithVerticalMargin;
                this.mOpenOverflowUpwards = false;
                minimumOverflowHeightWithMargin = y4;
            } else if (availableHeightBelowContent >= minimumOverflowHeightWithMargin2) {
                updateOverflowHeight(availableHeightBelowContent - margin);
                int y5 = contentRectOnScreen.bottom;
                this.mOpenOverflowUpwards = false;
                minimumOverflowHeightWithMargin = y5;
            } else if (availableHeightBelowContent < toolbarHeightWithVerticalMargin || this.mViewPortOnScreen.height() < minimumOverflowHeightWithMargin2) {
                updateOverflowHeight(this.mViewPortOnScreen.height() - margin);
                int y6 = this.mViewPortOnScreen.top;
                this.mOpenOverflowUpwards = false;
                minimumOverflowHeightWithMargin = y6;
            } else {
                updateOverflowHeight(availableHeightThroughContentUp - margin);
                int y7 = (contentRectOnScreen.bottom + toolbarHeightWithVerticalMargin) - this.mPopupWindow.getHeight();
                this.mOpenOverflowUpwards = true;
                minimumOverflowHeightWithMargin = y7;
            }
        }
        this.mParent.getRootView().getLocationOnScreen(this.mTmpCoords);
        int rootViewLeftOnScreen = this.mTmpCoords[0];
        int rootViewTopOnScreen = this.mTmpCoords[1];
        this.mParent.getRootView().getLocationInWindow(this.mTmpCoords);
        int rootViewLeftOnWindow = this.mTmpCoords[0];
        int rootViewTopOnWindow = this.mTmpCoords[1];
        int windowLeftOnScreen = rootViewLeftOnScreen - rootViewLeftOnWindow;
        int windowTopOnScreen = rootViewTopOnScreen - rootViewTopOnWindow;
        if (minimumOverflowHeightWithMargin - windowTopOnScreen < 0 && availableHeightAboveContent >= toolbarHeightWithVerticalMargin) {
            this.mCoordsOnWindow.set(Math.max(0, x - windowLeftOnScreen), minimumOverflowHeightWithMargin - windowTopOnScreen);
        } else {
            this.mCoordsOnWindow.set(Math.max(0, x - windowLeftOnScreen), Math.max(0, minimumOverflowHeightWithMargin - windowTopOnScreen));
        }
        contentRectOnScreen.bottom = (int) (contentRectOnScreen.bottom - (this.mMarginVertical * 1.5d));
    }

    private void runShowAnimation() {
    }

    private void runDismissAnimation() {
        this.mPopupWindow.dismiss();
        this.mContentContainer.removeAllViews();
    }

    private void runHideAnimation() {
    }

    private void cancelDismissAndHideAnimations() {
        this.mDismissAnimation.cancel();
        this.mHideAnimation.cancel();
    }

    private void cancelOverflowAnimations() {
        this.mContentContainer.clearAnimation();
        this.mMainPanel.animate().cancel();
        this.mOverflowPanel.animate().cancel();
        this.mToArrow.stop();
        this.mToOverflow.stop();
    }

    private void openOverflow() {
        final float overflowButtonTargetX;
        final int targetWidth = this.mOverflowPanelSize.getWidth();
        final int targetHeight = this.mOverflowPanelSize.getHeight();
        final int startWidth = this.mContentContainer.getWidth();
        final int startHeight = this.mContentContainer.getHeight();
        final float startY = this.mContentContainer.getY();
        final float left = this.mContentContainer.getX();
        final float right = left + this.mContentContainer.getWidth();
        Animation widthAnimation = new Animation() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.5
            @Override // android.view.animation.Animation
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                int deltaWidth = (int) ((targetWidth - startWidth) * interpolatedTime);
                VivoLocalFloatingToolbarPopup.setWidth(VivoLocalFloatingToolbarPopup.this.mContentContainer, startWidth + deltaWidth);
                if (VivoLocalFloatingToolbarPopup.this.isInRTLMode()) {
                    VivoLocalFloatingToolbarPopup.this.mContentContainer.setX(left);
                    VivoLocalFloatingToolbarPopup.this.mMainPanel.setX(0.0f);
                    VivoLocalFloatingToolbarPopup.this.mOverflowPanel.setX(0.0f);
                } else {
                    VivoLocalFloatingToolbarPopup.this.mContentContainer.setX(right - VivoLocalFloatingToolbarPopup.this.mContentContainer.getWidth());
                    VivoLocalFloatingToolbarPopup.this.mMainPanel.setX(VivoLocalFloatingToolbarPopup.this.mContentContainer.getWidth() - startWidth);
                    VivoLocalFloatingToolbarPopup.this.mOverflowPanel.setX(VivoLocalFloatingToolbarPopup.this.mContentContainer.getWidth() - targetWidth);
                }
            }
        };
        Animation heightAnimation = new Animation() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.6
            @Override // android.view.animation.Animation
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                int deltaHeight = (int) ((targetHeight - startHeight) * interpolatedTime);
                VivoLocalFloatingToolbarPopup.setHeight(VivoLocalFloatingToolbarPopup.this.mContentContainer, startHeight + deltaHeight);
                if (VivoLocalFloatingToolbarPopup.this.mOpenOverflowUpwards) {
                    VivoLocalFloatingToolbarPopup.this.mContentContainer.setY(startY - (VivoLocalFloatingToolbarPopup.this.mContentContainer.getHeight() - startHeight));
                    VivoLocalFloatingToolbarPopup.this.positionContentYCoordinatesIfOpeningOverflowUpwards();
                }
            }
        };
        final float overflowButtonStartX = this.mOverflowButton.getX();
        setWidth(this.mOverflowButton, this.mOverflowPanelSize.getWidth());
        if (isInRTLMode()) {
            overflowButtonTargetX = overflowButtonStartX;
        } else {
            overflowButtonTargetX = (overflowButtonStartX - targetWidth) + this.mOverflowButton.getWidth();
        }
        Animation overflowButtonAnimation = new Animation() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.7
            @Override // android.view.animation.Animation
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                float overflowButtonX = overflowButtonStartX + ((overflowButtonTargetX - overflowButtonStartX) * interpolatedTime);
                float deltaContainerWidth = VivoLocalFloatingToolbarPopup.this.isInRTLMode() ? 0.0f : VivoLocalFloatingToolbarPopup.this.mContentContainer.getWidth() - startWidth;
                float actualOverflowButtonX = overflowButtonX + deltaContainerWidth;
                VivoLocalFloatingToolbarPopup.this.mOverflowButton.setX(actualOverflowButtonX);
            }
        };
        widthAnimation.setInterpolator(this.mLogAccelerateInterpolator);
        widthAnimation.setDuration(getAdjustedDuration(250));
        heightAnimation.setInterpolator(this.mFastOutSlowInInterpolator);
        heightAnimation.setDuration(getAdjustedDuration(250));
        overflowButtonAnimation.setInterpolator(this.mFastOutSlowInInterpolator);
        overflowButtonAnimation.setDuration(getAdjustedDuration(250));
        this.mOpenOverflowAnimation.getAnimations().clear();
        this.mOpenOverflowAnimation.getAnimations().clear();
        this.mOpenOverflowAnimation.addAnimation(widthAnimation);
        this.mOpenOverflowAnimation.addAnimation(heightAnimation);
        this.mOpenOverflowAnimation.addAnimation(overflowButtonAnimation);
        this.mContentContainer.startAnimation(this.mOpenOverflowAnimation);
        this.mIsOverflowOpen = true;
        this.mMainPanel.animate().alpha(0.0f).withLayer().setInterpolator(this.mLinearOutSlowInInterpolator).setDuration(250L).start();
        this.mOverflowPanel.setAlpha(1.0f);
    }

    private void closeOverflow() {
        final int targetWidth = this.mMainPanelSize.getWidth();
        final int startWidth = this.mContentContainer.getWidth();
        final float left = this.mContentContainer.getX();
        final float right = left + this.mContentContainer.getWidth();
        Animation widthAnimation = new Animation() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.8
            @Override // android.view.animation.Animation
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                int deltaWidth = (int) ((targetWidth - startWidth) * interpolatedTime);
                VivoLocalFloatingToolbarPopup.setWidth(VivoLocalFloatingToolbarPopup.this.mContentContainer, startWidth + deltaWidth);
                if (VivoLocalFloatingToolbarPopup.this.isInRTLMode()) {
                    VivoLocalFloatingToolbarPopup.this.mContentContainer.setX(left);
                    VivoLocalFloatingToolbarPopup.this.mMainPanel.setX(0.0f);
                    VivoLocalFloatingToolbarPopup.this.mOverflowPanel.setX(0.0f);
                } else {
                    VivoLocalFloatingToolbarPopup.this.mContentContainer.setX(right - VivoLocalFloatingToolbarPopup.this.mContentContainer.getWidth());
                    VivoLocalFloatingToolbarPopup.this.mMainPanel.setX(VivoLocalFloatingToolbarPopup.this.mContentContainer.getWidth() - targetWidth);
                    VivoLocalFloatingToolbarPopup.this.mOverflowPanel.setX(VivoLocalFloatingToolbarPopup.this.mContentContainer.getWidth() - startWidth);
                }
            }
        };
        final int targetHeight = this.mMainPanelSize.getHeight();
        final int startHeight = this.mContentContainer.getHeight();
        final float bottom = this.mContentContainer.getY() + this.mContentContainer.getHeight();
        Animation heightAnimation = new Animation() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.9
            @Override // android.view.animation.Animation
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                int deltaHeight = (int) ((targetHeight - startHeight) * interpolatedTime);
                VivoLocalFloatingToolbarPopup.setHeight(VivoLocalFloatingToolbarPopup.this.mContentContainer, startHeight + deltaHeight);
                if (VivoLocalFloatingToolbarPopup.this.mOpenOverflowUpwards) {
                    VivoLocalFloatingToolbarPopup.this.mContentContainer.setY(bottom - VivoLocalFloatingToolbarPopup.this.mContentContainer.getHeight());
                    VivoLocalFloatingToolbarPopup.this.positionContentYCoordinatesIfOpeningOverflowUpwards();
                }
            }
        };
        setWidth(this.mOverflowButton, this.mOverflowButtonSize.getWidth());
        final int deltaOverflowButtonWidth = this.mOverflowPanelSize.getWidth() - this.mOverflowButtonSize.getWidth();
        final float overflowButtonStartX = this.mOverflowButton.getX();
        final float overflowButtonTargetX = isInRTLMode() ? (overflowButtonStartX - startWidth) + this.mOverflowButton.getWidth() : (overflowButtonStartX + startWidth) - this.mOverflowButton.getWidth();
        Animation overflowButtonAnimation = new Animation() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.10
            @Override // android.view.animation.Animation
            protected void applyTransformation(float interpolatedTime, Transformation t) {
                float actualOverflowButtonX;
                float overflowButtonX = overflowButtonStartX + ((overflowButtonTargetX - overflowButtonStartX) * interpolatedTime);
                float deltaContainerWidth = VivoLocalFloatingToolbarPopup.this.isInRTLMode() ? 0.0f : VivoLocalFloatingToolbarPopup.this.mContentContainer.getWidth() - startWidth;
                if (VivoLocalFloatingToolbarPopup.this.isInRTLMode()) {
                    actualOverflowButtonX = overflowButtonX + deltaContainerWidth;
                } else {
                    actualOverflowButtonX = overflowButtonX + deltaContainerWidth + (deltaOverflowButtonWidth * interpolatedTime);
                }
                VivoLocalFloatingToolbarPopup.this.mOverflowButton.setX(actualOverflowButtonX);
            }
        };
        widthAnimation.setInterpolator(this.mFastOutSlowInInterpolator);
        widthAnimation.setDuration(getAdjustedDuration(250));
        heightAnimation.setInterpolator(this.mLogAccelerateInterpolator);
        heightAnimation.setDuration(getAdjustedDuration(250));
        overflowButtonAnimation.setInterpolator(this.mFastOutSlowInInterpolator);
        overflowButtonAnimation.setDuration(getAdjustedDuration(250));
        this.mCloseOverflowAnimation.getAnimations().clear();
        this.mCloseOverflowAnimation.addAnimation(widthAnimation);
        this.mCloseOverflowAnimation.addAnimation(heightAnimation);
        this.mCloseOverflowAnimation.addAnimation(overflowButtonAnimation);
        this.mContentContainer.startAnimation(this.mCloseOverflowAnimation);
        this.mIsOverflowOpen = false;
        this.mMainPanel.animate().alpha(1.0f).withLayer().setInterpolator(this.mFastOutLinearInInterpolator).setDuration(100L).start();
        this.mOverflowPanel.animate().alpha(0.0f).withLayer().setInterpolator(this.mLinearOutSlowInInterpolator).setDuration(150L).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPanelsStatesAtRestingPosition() {
        this.mOverflowButton.setEnabled(true);
        this.mOverflowPanel.awakenScrollBars();
        if (this.mIsOverflowOpen) {
            setSize(this.mContentContainer, this.mOverflowPanelSize);
            this.mMainPanel.setAlpha(0.0f);
            this.mMainPanel.setVisibility(4);
            this.mOverflowPanel.setAlpha(1.0f);
            this.mOverflowPanel.setVisibility(0);
            this.mOverflowButton.setImageDrawable(this.mArrow);
            this.mOverflowButton.setContentDescription(this.mContext.getString(R.string.indeterminate_progress_25));
            if (isInRTLMode()) {
                this.mContentContainer.setX(this.mMarginHorizontal);
                this.mMainPanel.setX(0.0f);
                this.mOverflowButton.setX(0.0f);
                this.mOverflowPanel.setX(0.0f);
            } else {
                this.mContentContainer.setX((this.mPopupWindow.getWidth() - r0.getWidth()) - this.mMarginHorizontal);
                this.mMainPanel.setX(-this.mContentContainer.getX());
                this.mOverflowButton.setX(0.0f);
                this.mOverflowPanel.setX(0.0f);
            }
            if (this.mOpenOverflowUpwards) {
                this.mContentContainer.setY(this.mMarginVertical);
                this.mMainPanel.setY(r0.getHeight() - this.mContentContainer.getHeight());
                this.mOverflowButton.setY(r0.getHeight() - this.mOverflowButtonSize.getHeight());
                this.mOverflowPanel.setY(0.0f);
                return;
            }
            this.mContentContainer.setY(0.0f);
            this.mMainPanel.setY(0.0f);
            this.mOverflowButton.setY(0.0f);
            this.mOverflowPanel.setY(this.mOverflowButtonSize.getHeight());
            return;
        }
        Size containerSize = this.mMainPanelSize;
        setSize(this.mContentContainer, containerSize);
        this.mMainPanel.setAlpha(1.0f);
        this.mMainPanel.setVisibility(0);
        this.mOverflowPanel.setAlpha(0.0f);
        this.mOverflowPanel.setVisibility(4);
        this.mOverflowButton.setImageDrawable(this.mOverflow);
        this.mOverflowButton.setContentDescription(this.mContext.getString(R.string.indeterminate_progress_26));
        if (hasOverflow()) {
            if (isInRTLMode()) {
                this.mContentContainer.setX(this.mMarginHorizontal);
                this.mMainPanel.setX(this.mContainerMarginHorizontal);
                this.mOverflowButton.setX(0.0f);
                this.mOverflowPanel.setX(0.0f);
            } else {
                this.mContentContainer.setX((this.mPopupWindow.getWidth() - containerSize.getWidth()) - this.mMarginHorizontal);
                this.mMainPanel.setX(this.mContainerMarginHorizontal);
                this.mOverflowButton.setX(containerSize.getWidth() - this.mOverflowButtonSize.getWidth());
                this.mOverflowPanel.setX(containerSize.getWidth() - this.mOverflowPanelSize.getWidth());
            }
            if (this.mOpenOverflowUpwards) {
                this.mContentContainer.setY((this.mMarginVertical + this.mOverflowPanelSize.getHeight()) - containerSize.getHeight());
                this.mMainPanel.setY(this.mContainerMarginVertical);
                this.mOverflowButton.setY(0.0f);
                this.mOverflowPanel.setY(containerSize.getHeight() - this.mOverflowPanelSize.getHeight());
                return;
            }
            this.mContentContainer.setY(0.0f);
            this.mMainPanel.setY(this.mContainerMarginVertical);
            this.mOverflowButton.setY(0.0f);
            this.mOverflowPanel.setY(this.mOverflowButtonSize.getHeight());
            return;
        }
        this.mContentContainer.setX(this.mMarginHorizontal);
        this.mContentContainer.setY(this.mMarginVertical);
        this.mMainPanel.setX(this.mContainerMarginHorizontal);
        this.mMainPanel.setY(this.mContainerMarginVertical);
    }

    private void updateOverflowHeight(int suggestedHeight) {
        if (hasOverflow()) {
            int maxItemSize = (suggestedHeight - this.mOverflowButtonSize.getHeight()) / this.mLineHeight;
            int newHeight = calculateOverflowHeight(maxItemSize);
            if (this.mOverflowPanelSize.getHeight() != newHeight) {
                this.mOverflowPanelSize = new Size(this.mOverflowPanelSize.getWidth(), newHeight);
            }
            setSize(this.mOverflowPanel, this.mOverflowPanelSize);
            if (this.mIsOverflowOpen) {
                setSize(this.mContentContainer, this.mOverflowPanelSize);
                if (this.mOpenOverflowUpwards) {
                    int deltaHeight = this.mOverflowPanelSize.getHeight() - newHeight;
                    this.mContentContainer.setY(this.mContentContainer.getY() + deltaHeight);
                    this.mOverflowButton.setY(this.mOverflowButton.getY() - deltaHeight);
                }
            } else {
                setSize(this.mContentContainer, this.mMainPanelSize);
            }
            updatePopupSize();
        }
    }

    private void updatePopupSize() {
        int width = 0;
        int height = 0;
        if (this.mMainPanelSize != null) {
            width = Math.max(0, this.mMainPanelSize.getWidth());
            height = Math.max(0, this.mMainPanelSize.getHeight());
        }
        if (this.mOverflowPanelSize != null) {
            width = Math.max(width, this.mOverflowPanelSize.getWidth());
            height = Math.max(height, this.mOverflowPanelSize.getHeight());
        }
        this.mPopupWindow.setWidth((this.mMarginHorizontal * 2) + width);
        this.mPopupWindow.setHeight((this.mMarginVertical * 2) + height);
        maybeComputeTransitionDurationScale();
    }

    private void refreshViewPort() {
        ViewRootImpl viewRootImpl = this.mParent.getViewRootImpl();
        if (viewRootImpl != null) {
            int windowFlags = viewRootImpl.getWindowFlags();
            if ((windowFlags & 512) == 512) {
                this.mParent.getLocalVisibleRect(this.mViewPortOnScreen);
                return;
            }
        }
        this.mParent.getWindowVisibleDisplayFrame(this.mViewPortOnScreen);
    }

    private int getAdjustedToolbarWidth(int suggestedWidth) throws Resources.NotFoundException {
        int width = suggestedWidth;
        refreshViewPort();
        int maximumWidth = this.mViewPortOnScreen.width() - (this.mParent.getResources().getDimensionPixelSize(R.dimen.handwriting_bounds_offset_bottom) * 2);
        if (width <= 0) {
            width = this.mParent.getResources().getDimensionPixelSize(R.dimen.harmful_app_name_padding_left);
        }
        return Math.min(width, maximumWidth);
    }

    private void setZeroTouchableSurface() {
        this.mTouchableRegion.setEmpty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setContentAreaAsTouchableSurface() {
        int width;
        int height;
        Objects.requireNonNull(this.mMainPanelSize);
        if (this.mIsOverflowOpen) {
            Objects.requireNonNull(this.mOverflowPanelSize);
            width = this.mOverflowPanelSize.getWidth();
            height = this.mOverflowPanelSize.getHeight();
        } else {
            width = this.mMainPanelSize.getWidth();
            height = this.mMainPanelSize.getHeight();
        }
        this.mTouchableRegion.set((int) this.mContentContainer.getX(), (int) this.mContentContainer.getY(), ((int) this.mContentContainer.getX()) + width, ((int) this.mContentContainer.getY()) + height);
    }

    private void setTouchableSurfaceInsetsComputer() {
        ViewTreeObserver viewTreeObserver = this.mPopupWindow.getContentView().getRootView().getViewTreeObserver();
        viewTreeObserver.removeOnComputeInternalInsetsListener(this.mInsetsComputer);
        viewTreeObserver.addOnComputeInternalInsetsListener(this.mInsetsComputer);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isInRTLMode() {
        return this.mContext.getApplicationInfo().hasRtlSupport() && this.mContext.getResources().getConfiguration().getLayoutDirection() == 1;
    }

    private boolean hasOverflow() {
        return this.mOverflowPanelSize != null;
    }

    public List<MenuItem> layoutMainPanelItems(List<MenuItem> menuItems, int toolbarWidth) {
        Objects.requireNonNull(menuItems);
        LinkedList<MenuItem> remainingMenuItems = new LinkedList<>();
        LinkedList<MenuItem> overflowMenuItems = new LinkedList<>();
        for (MenuItem menuItem : menuItems) {
            if (menuItem.getItemId() != 16908353 && menuItem.requiresOverflow()) {
                overflowMenuItems.add(menuItem);
            } else {
                remainingMenuItems.add(menuItem);
            }
        }
        remainingMenuItems.addAll(overflowMenuItems);
        this.mMainPanel.removeAllViews();
        this.mMainPanel.setPaddingRelative(0, 0, 0, 0);
        this.mMainPanel.layoutHorizantalMenuItems(remainingMenuItems, toolbarWidth, true);
        this.mMainPanelSize = measure(this.mMainPanel);
        int availableWidth = this.mMainPanel.getPanleWidth();
        this.mMainPanelSize = new Size(Math.min(this.mMainPanelSize.getWidth(), availableWidth) + (this.mContainerMarginHorizontal * 2), this.mMainPanelSize.getHeight() + (this.mContainerMarginVertical * 2));
        return remainingMenuItems;
    }

    private void layoutOverflowPanelItems(List<MenuItem> menuItems) {
        ArrayAdapter<MenuItem> overflowPanelAdapter = (ArrayAdapter) this.mOverflowPanel.getAdapter();
        overflowPanelAdapter.clear();
        int size = menuItems.size();
        for (int i = 0; i < size; i++) {
            overflowPanelAdapter.add(menuItems.get(i));
        }
        this.mOverflowPanel.setAdapter((ListAdapter) overflowPanelAdapter);
        if (this.mOpenOverflowUpwards) {
            this.mOverflowPanel.setY(0.0f);
        } else {
            this.mOverflowPanel.setY(this.mOverflowButtonSize.getHeight());
        }
        int width = Math.max(getOverflowWidth(), this.mOverflowButtonSize.getWidth());
        int height = calculateOverflowHeight(4);
        this.mOverflowPanelSize = new Size(width, height);
        setSize(this.mOverflowPanel, this.mOverflowPanelSize);
    }

    private void preparePopupContent() {
        this.mContentContainer.removeAllViews();
        this.mContentContainer.addView(this.mMainPanel);
        setPanelsStatesAtRestingPosition();
        setContentAreaAsTouchableSurface();
        if (isInRTLMode()) {
            this.mContentContainer.setAlpha(0.0f);
            this.mContentContainer.post(this.mPreparePopupContentRTLHelper);
        }
    }

    private void clearPanels() {
        this.mOverflowPanelSize = null;
        this.mMainPanelSize = null;
        this.mIsOverflowOpen = false;
        this.mMainPanel.removeAllViews();
        ArrayAdapter<MenuItem> overflowPanelAdapter = (ArrayAdapter) this.mOverflowPanel.getAdapter();
        overflowPanelAdapter.clear();
        this.mOverflowPanel.setAdapter((ListAdapter) overflowPanelAdapter);
        this.mContentContainer.removeAllViews();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void positionContentYCoordinatesIfOpeningOverflowUpwards() {
        if (this.mOpenOverflowUpwards) {
            this.mMainPanel.setY(this.mContentContainer.getHeight() - this.mMainPanelSize.getHeight());
            this.mOverflowButton.setY(this.mContentContainer.getHeight() - this.mOverflowButton.getHeight());
            this.mOverflowPanel.setY(this.mContentContainer.getHeight() - this.mOverflowPanelSize.getHeight());
        }
    }

    private int getOverflowWidth() {
        int overflowWidth = 0;
        int count = this.mOverflowPanel.getAdapter().getCount();
        for (int i = 0; i < count; i++) {
            MenuItem menuItem = (MenuItem) this.mOverflowPanel.getAdapter().getItem(i);
            overflowWidth = Math.max(this.mOverflowPanelViewHelper.calculateWidth(menuItem), overflowWidth);
        }
        return overflowWidth;
    }

    private int calculateOverflowHeight(int maxItemSize) {
        int actualSize = Math.min(4, Math.min(Math.max(2, maxItemSize), this.mOverflowPanel.getCount()));
        int extension = 0;
        if (actualSize < this.mOverflowPanel.getCount()) {
            extension = (int) (this.mLineHeight * 0.5f);
        }
        return (this.mLineHeight * actualSize) + this.mOverflowButtonSize.getHeight() + extension;
    }

    private void setButtonTagAndClickListener(View menuItemButton, MenuItem menuItem) {
        menuItemButton.setTag(MenuItemRepr.of(menuItem));
        menuItemButton.setOnClickListener(this.mMenuItemButtonOnClickListener);
    }

    private int getAdjustedDuration(int originalDuration) {
        if (this.mTransitionDurationScale < 150) {
            return Math.max(originalDuration - 50, 0);
        }
        if (this.mTransitionDurationScale > 300) {
            return originalDuration + 50;
        }
        return (int) (originalDuration * ValueAnimator.getDurationScale());
    }

    private void maybeComputeTransitionDurationScale() {
        if (this.mMainPanelSize != null && this.mOverflowPanelSize != null) {
            int w = this.mMainPanelSize.getWidth() - this.mOverflowPanelSize.getWidth();
            int h = this.mOverflowPanelSize.getHeight() - this.mMainPanelSize.getHeight();
            this.mTransitionDurationScale = (int) (Math.sqrt((w * w) + (h * h)) / this.mContentContainer.getContext().getResources().getDisplayMetrics().density);
        }
    }

    private FtMainPanelLayout createMainPanel() {
        FtMainPanelLayout mainPanel = new FtMainPanelLayout(this.mContext) { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.11
            @Override // android.widget.LinearLayout, android.view.View
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                if (VivoLocalFloatingToolbarPopup.this.isOverflowAnimating()) {
                    widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(VivoLocalFloatingToolbarPopup.this.mMainPanelSize.getWidth(), 1073741824);
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            }

            @Override // android.view.ViewGroup
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                return VivoLocalFloatingToolbarPopup.this.isOverflowAnimating();
            }
        };
        mainPanel.setMenuItemOnClickListener(this.mMenuItemButtonOnClickListener);
        return mainPanel;
    }

    private FtSlidePanelLayout createSlidePanel() {
        FtSlidePanelLayout mainPanel = new FtSlidePanelLayout(this.mContext);
        mainPanel.setMenuItemOnClickListener(this.mMenuItemButtonOnClickListener);
        return mainPanel;
    }

    private ImageButton createOverflowButton() {
        final ImageButton overflowButton = (ImageButton) LayoutInflater.from(this.mContext).inflate(50528311, (ViewGroup) null);
        overflowButton.setBackgroundResource(50465736);
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(-2, -2);
        params.height = (int) this.mContext.getResources().getDimension(51118343);
        overflowButton.setLayoutParams(params);
        if (isInRTLMode()) {
            overflowButton.setScaleType(ImageView.ScaleType.FIT_END);
        } else {
            overflowButton.setScaleType(ImageView.ScaleType.FIT_START);
        }
        overflowButton.setImageDrawable(this.mOverflow);
        overflowButton.setOnClickListener(new View.OnClickListener() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$createOverflowButton$1(overflowButton, view);
            }
        });
        return overflowButton;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$createOverflowButton$1(ImageButton overflowButton, View v) {
        if (this.mIsOverflowOpen) {
            overflowButton.setImageDrawable(this.mToOverflow);
            this.mToOverflow.start();
            closeOverflow();
        } else {
            overflowButton.setImageDrawable(this.mToArrow);
            this.mToArrow.start();
            openOverflow();
        }
    }

    private OverflowPanel createOverflowPanel() {
        final OverflowPanel overflowPanel = new OverflowPanel(this);
        overflowPanel.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        overflowPanel.setDivider(null);
        overflowPanel.setDividerHeight(0);
        ArrayAdapter adapter = new ArrayAdapter<MenuItem>(this.mContext, 0) { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.12
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public View getView(int position, View convertView, ViewGroup parent) {
                return VivoLocalFloatingToolbarPopup.this.mOverflowPanelViewHelper.getView(getItem(position), VivoLocalFloatingToolbarPopup.this.mOverflowPanelSize.getWidth(), convertView);
            }
        };
        overflowPanel.setAdapter((ListAdapter) adapter);
        overflowPanel.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup$$ExternalSyntheticLambda1
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                this.f$0.lambda$createOverflowPanel$2(overflowPanel, adapterView, view, i, j);
            }
        });
        return overflowPanel;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$createOverflowPanel$2(OverflowPanel overflowPanel, AdapterView parent, View view, int position, long id) {
        MenuItem menuItem = (MenuItem) overflowPanel.getAdapter().getItem(position);
        if (this.mOnMenuItemClickListener != null) {
            this.mOnMenuItemClickListener.onMenuItemClick(menuItem);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isOverflowAnimating() {
        boolean overflowOpening = this.mOpenOverflowAnimation.hasStarted() && !this.mOpenOverflowAnimation.hasEnded();
        boolean overflowClosing = this.mCloseOverflowAnimation.hasStarted() && !this.mCloseOverflowAnimation.hasEnded();
        return overflowOpening || overflowClosing;
    }

    /* renamed from: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup$13, reason: invalid class name */
    class AnonymousClass13 implements Animation.AnimationListener {
        AnonymousClass13() {
        }

        @Override // android.view.animation.Animation.AnimationListener
        public void onAnimationStart(Animation animation) {
            VivoLocalFloatingToolbarPopup.this.mOverflowButton.setEnabled(false);
            VivoLocalFloatingToolbarPopup.this.mMainPanel.setVisibility(0);
            VivoLocalFloatingToolbarPopup.this.mOverflowPanel.setVisibility(0);
        }

        @Override // android.view.animation.Animation.AnimationListener
        public void onAnimationEnd(Animation animation) {
            VivoLocalFloatingToolbarPopup.this.mContentContainer.post(new Runnable() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup$13$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onAnimationEnd$0();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onAnimationEnd$0() {
            VivoLocalFloatingToolbarPopup.this.setPanelsStatesAtRestingPosition();
            VivoLocalFloatingToolbarPopup.this.setContentAreaAsTouchableSurface();
        }

        @Override // android.view.animation.Animation.AnimationListener
        public void onAnimationRepeat(Animation animation) {
        }
    }

    private Animation.AnimationListener createOverflowAnimationListener() {
        Animation.AnimationListener listener = new AnonymousClass13();
        return listener;
    }

    private static Size measure(View view) {
        Preconditions.checkState(view.getParent() == null);
        view.measure(0, 0);
        return new Size(view.getMeasuredWidth(), view.getMeasuredHeight());
    }

    private static void setSize(View view, int width, int height) {
        view.setMinimumWidth(width);
        view.setMinimumHeight(height);
        ViewGroup.LayoutParams params = view.getLayoutParams();
        ViewGroup.LayoutParams params2 = params == null ? new ViewGroup.LayoutParams(0, 0) : params;
        params2.width = width;
        params2.height = height;
        view.setLayoutParams(params2);
    }

    private static void setSize(View view, Size size) {
        setSize(view, size.getWidth(), size.getHeight());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setWidth(View view, int width) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        setSize(view, width, params.height);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setHeight(View view, int height) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        setSize(view, params.width, height);
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class OverflowPanel extends ListView {
        private final VivoLocalFloatingToolbarPopup mPopup;

        OverflowPanel(VivoLocalFloatingToolbarPopup popup) {
            super(((VivoLocalFloatingToolbarPopup) Objects.requireNonNull(popup)).mContext);
            this.mPopup = popup;
            setScrollBarDefaultDelayBeforeFade(ViewConfiguration.getScrollDefaultDelay() * 3);
            setScrollIndicators(3);
        }

        @Override // android.widget.ListView, android.widget.AbsListView, android.view.View
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int height = this.mPopup.mOverflowPanelSize.getHeight() - this.mPopup.mOverflowButtonSize.getHeight();
            int heightMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(height, 1073741824);
            super.onMeasure(widthMeasureSpec, heightMeasureSpec2);
        }

        @Override // android.view.ViewGroup, android.view.View
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (this.mPopup.isOverflowAnimating()) {
                return true;
            }
            return super.dispatchTouchEvent(ev);
        }

        @Override // android.view.View
        protected boolean awakenScrollBars() {
            return super.awakenScrollBars();
        }
    }

    private static final class LogAccelerateInterpolator implements Interpolator {
        private static final int BASE = 100;
        private static final float LOGS_SCALE = 1.0f / computeLog(1.0f, 100);

        private LogAccelerateInterpolator() {
        }

        private static float computeLog(float t, int base) {
            return (float) (1.0d - Math.pow(base, -t));
        }

        @Override // android.animation.TimeInterpolator
        public float getInterpolation(float t) {
            return 1.0f - (computeLog(1.0f - t, 100) * LOGS_SCALE);
        }
    }

    private static final class OverflowPanelViewHelper {
        private final View mCalculator = createMenuButton(null);
        private final Context mContext;
        private final int mIconTextSpacing;
        private final int mSidePadding;

        OverflowPanelViewHelper(Context context, int iconTextSpacing) {
            this.mContext = (Context) Objects.requireNonNull(context);
            this.mIconTextSpacing = iconTextSpacing;
            this.mSidePadding = context.getResources().getDimensionPixelSize(R.dimen.harmful_app_name_padding_bottom);
        }

        public View getView(MenuItem menuItem, int minimumWidth, View convertView) {
            Objects.requireNonNull(menuItem);
            if (convertView != null) {
                VivoLocalFloatingToolbarPopup.updateMenuItemButton(convertView, menuItem, this.mIconTextSpacing, shouldShowIcon(menuItem));
            } else {
                convertView = createMenuButton(menuItem);
            }
            convertView.setMinimumWidth(minimumWidth);
            return convertView;
        }

        public int calculateWidth(MenuItem menuItem) {
            VivoLocalFloatingToolbarPopup.updateMenuItemButton(this.mCalculator, menuItem, this.mIconTextSpacing, shouldShowIcon(menuItem));
            this.mCalculator.measure(0, 0);
            return this.mCalculator.getMeasuredWidth();
        }

        private View createMenuButton(MenuItem menuItem) {
            View button = VivoLocalFloatingToolbarPopup.createMenuItemButton(this.mContext, menuItem, this.mIconTextSpacing, shouldShowIcon(menuItem));
            button.setBackgroundResource(50465736);
            button.setPadding(this.mSidePadding, 0, this.mSidePadding, 0);
            return button;
        }

        private boolean shouldShowIcon(MenuItem menuItem) {
            return menuItem != null && menuItem.getGroupId() == 16908353;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static View createMenuItemButton(Context context, MenuItem menuItem, int iconTextSpacing, boolean showIcon) {
        View menuItemButton = LayoutInflater.from(context).inflate(R.layout.floating_popup_container, (ViewGroup) null);
        if (menuItem != null) {
            updateMenuItemButton(menuItemButton, menuItem, iconTextSpacing, showIcon);
        }
        return menuItemButton;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateMenuItemButton(View menuItemButton, MenuItem menuItem, int iconTextSpacing, boolean showIcon) {
        TextView buttonText = (TextView) menuItemButton.findViewById(R.id.floating_toolbar_menu_item_image);
        buttonText.setEllipsize(null);
        if (TextUtils.isEmpty(menuItem.getTitle())) {
            buttonText.setVisibility(8);
        } else {
            buttonText.setVisibility(0);
            buttonText.setText(menuItem.getTitle());
        }
        ImageView buttonIcon = (ImageView) menuItemButton.findViewById(R.id.floating);
        if (menuItem.getIcon() == null || !showIcon) {
            buttonIcon.setVisibility(8);
            if (buttonText != null) {
                buttonText.setPaddingRelative(0, 0, 0, 0);
            }
        } else {
            buttonIcon.setVisibility(0);
            buttonIcon.setImageDrawable(menuItem.getIcon());
            if (buttonText != null) {
                buttonText.setPaddingRelative(iconTextSpacing, 0, 0, 0);
            }
        }
        CharSequence contentDescription = menuItem.getContentDescription();
        if (TextUtils.isEmpty(contentDescription)) {
            menuItemButton.setContentDescription(menuItem.getTitle());
        } else {
            menuItemButton.setContentDescription(contentDescription);
        }
    }

    private static ViewGroup createContentContainer(Context context) {
        ViewGroup contentContainer = (ViewGroup) LayoutInflater.from(context).inflate(R.layout.floating_popup_close_overflow_button, (ViewGroup) null);
        contentContainer.setLayoutParams(new ViewGroup.LayoutParams(-2, -2));
        contentContainer.setTag("floating_toolbar");
        contentContainer.setClipToOutline(true);
        return contentContainer;
    }

    private static PopupWindow createPopupWindow(ViewGroup content) {
        ViewGroup popupContentHolder = new LinearLayout(content.getContext());
        PopupWindow popupWindow = new PopupWindow(popupContentHolder);
        popupWindow.setClippingEnabled(false);
        popupWindow.setWindowLayoutType(1005);
        popupWindow.setAnimationStyle(51314808);
        popupWindow.setBackgroundDrawable(new ColorDrawable(0));
        content.setLayoutParams(new ViewGroup.LayoutParams(-2, -2));
        popupContentHolder.addView(content);
        return popupWindow;
    }

    private static AnimatorSet createEnterAnimation(View view) {
        AnimatorSet animation = new AnimatorSet();
        animation.playTogether(ObjectAnimator.ofFloat(view, (Property<View, Float>) View.ALPHA, 0.0f, 1.0f).setDuration(150L));
        return animation;
    }

    private static AnimatorSet createExitAnimation(View view, int startDelay, Animator.AnimatorListener listener) {
        AnimatorSet animation = new AnimatorSet();
        animation.playTogether(ObjectAnimator.ofFloat(view, (Property<View, Float>) View.ALPHA, 1.0f, 0.0f).setDuration(100L));
        animation.setStartDelay(startDelay);
        animation.addListener(listener);
        return animation;
    }

    private static Context applyDefaultTheme(Context originalContext) {
        TypedArray a = originalContext.obtainStyledAttributes(new int[]{R.attr.isLightTheme});
        boolean isLightTheme = a.getBoolean(0, true);
        VLog.d(TAG, "apply theme light:" + isLightTheme + " Configuration:" + originalContext.getResources().getConfiguration());
        int themeId = isLightTheme ? R.style.Theme.DeviceDefault.Light : R.style.Theme.DeviceDefault;
        a.recycle();
        return new ContextThemeWrapper(originalContext, themeId);
    }

    private boolean isPortraitp() {
        return this.mContext.getResources().getConfiguration().orientation == 1;
    }

    public int getStatusBarHeight() throws Resources.NotFoundException {
        if (this.mContext == null) {
            return 0;
        }
        int statusBarHeight = this.mContext.getResources().getDimensionPixelOffset(R.dimen.text_size_body_2_material);
        return statusBarHeight;
    }

    private void onAccessbilityToolbarMenuItem() {
        if (this.mContentContainer != null && isTalkbackEnable()) {
            this.mContentContainer.setContentDescription(this.mContext.getString(17042103));
            this.mContentContainer.sendAccessibilityEvent(128);
            if (this.mMainPanel != null && this.mMainPanel.getMenuItem(0) != null) {
                final View view = this.mMainPanel.getMenuItem(0);
                view.postDelayed(new Runnable() { // from class: com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup.14
                    @Override // java.lang.Runnable
                    public void run() {
                        VivoLocalFloatingToolbarPopup.this.mPopupWindow.setFocusable(true);
                        view.requestAccessibilityFocus();
                    }
                }, 1000L);
            }
        }
    }

    private boolean isTalkbackEnable() {
        String settingValue = Settings.Secure.getStringForUser(this.mContext.getContentResolver(), "enabled_accessibility_services", this.mContext.getUserId());
        Set<ComponentName> enableAccessibilityComponentSet = new HashSet<>();
        readComponentNamesFromStringLocked(settingValue, enableAccessibilityComponentSet, false);
        if (!enableAccessibilityComponentSet.contains(new ComponentName("com.google.android.marvin.talkback", "com.google.android.marvin.talkback.TalkBackService"))) {
            return false;
        }
        return true;
    }

    private void readComponentNamesFromStringLocked(String names, Set<ComponentName> outComponentNames, boolean doMerge) {
        ComponentName enabledService;
        if (!doMerge) {
            outComponentNames.clear();
        }
        if (names != null) {
            TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
            splitter.setString(names);
            while (splitter.hasNext()) {
                String str = splitter.next();
                if (str != null && str.length() > 0 && (enabledService = ComponentName.unflattenFromString(str)) != null) {
                    outComponentNames.add(enabledService);
                }
            }
        }
    }

    private boolean isParentWindowValid(View parentView) {
        boolean attached = false;
        boolean typeValid = false;
        int windowType = -1;
        if (parentView != null) {
            attached = parentView.isAttachedToWindow();
            ViewRootImpl viewRootImpl = parentView.getViewRootImpl();
            if (viewRootImpl != null && (windowType = viewRootImpl.mWindowAttributes.type) != -1 && (windowType < 1000 || windowType > 1999)) {
                typeValid = true;
            }
        }
        VLog.d(TAG, "is parentWindow valid attached:" + attached + " type:" + windowType + " typeValid:" + typeValid);
        return attached && typeValid;
    }

    public static final class MenuItemRepr {
        public final int groupId;
        public final int itemId;
        private final Drawable mIcon;
        public final int order;
        public final String title;

        private MenuItemRepr(int itemId, int groupId, CharSequence title, Drawable icon, int order) {
            this.itemId = itemId;
            this.groupId = groupId;
            this.title = title == null ? null : title.toString();
            this.mIcon = icon;
            this.order = order;
        }

        public static MenuItemRepr of(MenuItem menuItem) {
            return new MenuItemRepr(menuItem.getItemId(), menuItem.getGroupId(), menuItem.getTitle(), menuItem.getIcon(), menuItem.getOrder());
        }

        public int hashCode() {
            return Objects.hash(Integer.valueOf(this.itemId), Integer.valueOf(this.groupId), this.title, this.mIcon, Integer.valueOf(this.order));
        }

        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof MenuItemRepr)) {
                return false;
            }
            MenuItemRepr other = (MenuItemRepr) o;
            return this.itemId == other.itemId && this.groupId == other.groupId && TextUtils.equals(this.title, other.title) && Objects.equals(this.mIcon, other.mIcon) && this.order == other.order;
        }

        public static boolean reprEquals(Collection<MenuItem> menuItems1, Collection<MenuItem> menuItems2) {
            if (menuItems1.size() != menuItems2.size()) {
                return false;
            }
            Iterator<MenuItem> menuItems2Iter = menuItems2.iterator();
            for (MenuItem menuItem1 : menuItems1) {
                MenuItem menuItem2 = menuItems2Iter.next();
                if (!of(menuItem1).equals(of(menuItem2))) {
                    return false;
                }
            }
            return true;
        }
    }
}
