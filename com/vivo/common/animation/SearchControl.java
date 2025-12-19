package com.vivo.common.animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.FtBuild;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vivo.common.BbkTitleView;
import com.vivo.common.animation.SearchView;
import com.vivo.common.utils.VLog;
import java.io.File;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class SearchControl implements SearchView.SearchViewListener {
    public static final int IN_CONTENTVIEW = 1;
    public static final int OUT_OF_CONTENTVIEW = 0;
    private static final String REMOVE_HODLINGLAYOUT = "is_remove_holding_layout";
    public static final int SEARCH_STATE_NORMAOL = 4096;
    public static final int SEARCH_STATE_SEARCH = 4097;
    public static final int SEARCH_STATE_SWITCHING_NORMAOL = 4098;
    public static final int SEARCH_STATE_SWITCHING_SEARCH = 4099;
    private static final int SYSTEM_BGK_COLOR = -1;
    private static final String TAG = "SearchControl";
    private int SHADOW_ALPHA;
    private boolean isNightMode;
    private boolean isRom13;
    private boolean isRunOldMode;
    private AnimationListener mAnimationListener;
    private BbkTitleView mBbkTitleView;
    private Context mContext;
    private boolean mDisableHoldingLayout;
    private boolean mDisableShadowAlphaBackground;
    private ValueAnimator mEnterAnimator;
    private ValueAnimator mExitAnimator;
    private View mGrayPanel;
    private TextView mMainTitleView;
    private View mMovingContainer;
    private int mOffset;
    private Drawable mOriginDrawable;
    private int mScrollOffset;
    private ListView mSearchList;
    private int mSearchStateMarginTop;
    private SearchView mSearchView;
    private View mShadowTitleView;
    private int mTitleHeight;
    private View mTitleView;
    private ArrayList<View> mAlphaChangeViewList = new ArrayList<>();
    private int mSearchBarType = 0;
    private int mSearchState = 4096;
    private boolean isEmptyText = true;
    private boolean isAutoAnimation = false;
    private float mRomVersion = FtBuild.getRomVersion();

    public interface AnimationListener {
        void onAnimationEnd(boolean z);

        void onAnimationStart(boolean z);
    }

    public SearchControl(Context context) {
        boolean z;
        this.SHADOW_ALPHA = 35;
        this.mContext = context;
        boolean isGlobalTheme = isGlobalTheme("data/bbkcore/theme/vivo");
        this.isRom13 = !isGlobalTheme;
        if (this.isRom13) {
            this.mSearchStateMarginTop = dp2px(12);
        }
        this.isRunOldMode = isRunOldMode();
        int isRemoveHoldingLayout = Settings.System.getInt(context.getContentResolver(), REMOVE_HODLINGLAYOUT, 0);
        if (isRemoveHoldingLayout != 1) {
            z = false;
        } else {
            z = true;
        }
        this.mDisableHoldingLayout = z;
        this.isNightMode = Settings.System.getInt(context.getContentResolver(), "vivo_nightmode_used", 0) == 1;
        if (this.isNightMode) {
            this.SHADOW_ALPHA = 220;
        }
    }

    private void Log(String str) {
        VLog.d(TAG, str);
    }

    public void setSearchList(ListView searchList) {
        this.mSearchList = searchList;
        if (searchList instanceof LKListView) {
            ((LKListView) searchList).setSearchControl(this);
            ((LKListView) searchList).setClickWillBack(true);
        }
    }

    public void setSearchBarType(int type) {
        if (type == 0) {
            this.mSearchBarType = 0;
        } else {
            this.mSearchBarType = 1;
        }
    }

    public void setTitleView(View view) {
        this.mTitleView = view;
        if ((this.mTitleView instanceof BbkTitleView) && this.isRom13) {
            ((BbkTitleView) this.mTitleView).setBackground(null);
            ((BbkTitleView) this.mTitleView).invalidate();
        }
    }

    public void addAlphaChageView(View view) {
        this.mAlphaChangeViewList.add(view);
    }

    void setSearchView(SearchView searchView) {
        this.mSearchView = searchView;
        if (this.mSearchView != null) {
            this.mSearchView.setAnimatorProgressListener(this);
        }
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSearchTextChanged(String text) {
        Log("onSearchTextChanged");
        if (this.mSearchList == null) {
            return;
        }
        boolean isColorDrawable = this.mSearchView != null && (this.mSearchView.getSearchResoultBackground() instanceof ColorDrawable);
        if (text.equals("")) {
            if (this.isAutoAnimation && !this.isEmptyText && isColorDrawable) {
                animateSearchList(true);
            } else {
                this.mSearchList.setBackgroundColor(this.SHADOW_ALPHA << 24);
                this.mSearchList.setAdapter((ListAdapter) null);
            }
            this.isEmptyText = true;
            return;
        }
        if (this.isAutoAnimation && this.isEmptyText && isColorDrawable) {
            animateSearchList(false);
        } else if (isColorDrawable) {
            this.mSearchList.setBackgroundColor(((ColorDrawable) this.mSearchView.getSearchResoultBackground()).getColor());
        } else {
            this.mSearchList.setBackground(this.mSearchView.getSearchResoultBackground());
        }
        this.isEmptyText = false;
    }

    private void animateSearchList(boolean empty) {
        final int backgroundColor = ((ColorDrawable) this.mSearchView.getSearchResoultBackground()).getColor();
        if (this.mGrayPanel == null && (this.mMovingContainer instanceof ViewGroup)) {
            this.mGrayPanel = new View(this.mContext);
            ViewGroup parent = (ViewGroup) this.mMovingContainer;
            int index = parent.indexOfChild(this.mSearchList);
            ViewGroup.MarginLayoutParams params = new ViewGroup.MarginLayoutParams(-1, -1);
            params.topMargin = ((ViewGroup.MarginLayoutParams) this.mSearchList.getLayoutParams()).topMargin;
            this.mGrayPanel.setTranslationY(this.mSearchList.getTranslationY());
            parent.addView(this.mGrayPanel, index, params);
            this.mGrayPanel.setBackgroundColor(this.SHADOW_ALPHA << 24);
            this.mGrayPanel.setVisibility(8);
        }
        if (empty) {
            if (this.mExitAnimator == null) {
                this.mExitAnimator = new ValueAnimator();
                this.mExitAnimator.setDuration(280L);
                this.mExitAnimator.setInterpolator(new PathInterpolator(0.33f, 0.0f, 0.38f, 1.0f));
                this.mExitAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchControl.1
                    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                    public void onAnimationUpdate(ValueAnimator animation) {
                        float alpha = ((Float) animation.getAnimatedValue("alpha")).floatValue();
                        SearchControl.this.mSearchList.setAlpha(alpha);
                    }
                });
                this.mExitAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.common.animation.SearchControl.2
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animation) {
                        SearchControl.this.mSearchList.setAdapter((ListAdapter) null);
                    }
                });
            }
            int startAlpha = 1;
            if (this.mEnterAnimator != null && this.mEnterAnimator.isRunning()) {
                startAlpha = ((Integer) this.mEnterAnimator.getAnimatedValue("alpha")).intValue();
                this.mEnterAnimator.cancel();
            }
            PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat("alpha", startAlpha, 0);
            this.mExitAnimator.setValues(alpha);
            this.mExitAnimator.start();
            return;
        }
        if (this.mEnterAnimator == null) {
            this.mEnterAnimator = new ValueAnimator();
            this.mEnterAnimator.setDuration(280L);
            this.mEnterAnimator.setInterpolator(new PathInterpolator(0.33f, 0.0f, 0.38f, 1.0f));
            this.mEnterAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchControl.3
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    float alpha2 = ((Float) animation.getAnimatedValue("alpha")).floatValue();
                    SearchControl.this.mSearchList.setAlpha(alpha2);
                }
            });
            this.mEnterAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.common.animation.SearchControl.4
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animation) {
                    SearchControl.this.mGrayPanel.setVisibility(0);
                    SearchControl.this.mSearchList.setAlpha(0.0f);
                    SearchControl.this.mSearchList.setBackgroundColor(backgroundColor);
                }
            });
        }
        int startAlpha2 = 0;
        if (this.mExitAnimator != null && this.mExitAnimator.isRunning()) {
            startAlpha2 = ((Integer) this.mExitAnimator.getAnimatedValue("alpha")).intValue();
            this.mExitAnimator.cancel();
        }
        PropertyValuesHolder alpha2 = PropertyValuesHolder.ofFloat("alpha", startAlpha2, 1);
        this.mEnterAnimator.setValues(alpha2);
        this.mEnterAnimator.start();
    }

    public void setAutoAnimation(boolean auto) {
        this.isAutoAnimation = auto;
    }

    public void switchToEmptyState(boolean emptyText) {
        boolean isColorDrawable = this.mSearchView != null && (this.mSearchView.getSearchResoultBackground() instanceof ColorDrawable);
        if (isColorDrawable) {
            animateSearchList(emptyText);
        }
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchToSearchStateStart() {
        Log("onSwitchToSearchStateStart");
        if (this.mSearchList == null) {
            return;
        }
        this.mSearchList.setBackgroundColor(0);
        this.mSearchList.setVisibility(0);
        this.mSearchList.setAlpha(1.0f);
        this.mSearchList.setAdapter((ListAdapter) null);
        if (this.isRunOldMode) {
            this.mTitleHeight = this.mTitleView.getHeight() - this.mSearchStateMarginTop;
        } else if (this.mScrollOffset == 0) {
            this.mScrollOffset = this.mTitleView.getHeight();
        }
        if (this.mSearchBarType == 1 && this.mSearchView.mIScrollLock != null) {
            this.mSearchView.mIScrollLock.lockScroll();
        }
        if (this.isRunOldMode) {
            ((ViewGroup.MarginLayoutParams) this.mSearchList.getLayoutParams()).topMargin = (this.mSearchView.getHeight() - 1) + this.mSearchStateMarginTop;
            ((ViewGroup.MarginLayoutParams) this.mTitleView.getLayoutParams()).topMargin = -this.mTitleHeight;
            this.mShadowTitleView.setVisibility(0);
        } else {
            if (this.mShadowTitleView != null && 8 != this.mShadowTitleView.getVisibility()) {
                this.mShadowTitleView.setVisibility(8);
            }
            ((ViewGroup.MarginLayoutParams) this.mSearchList.getLayoutParams()).topMargin = this.mSearchView.getHeight();
            this.mSearchList.setTranslationY(this.mScrollOffset + this.mOffset);
        }
        requestLayout();
        if (this.mAnimationListener != null) {
            this.mAnimationListener.onAnimationStart(false);
        }
        this.mSearchState = 4099;
    }

    private void requestLayout() {
        this.mTitleView.requestLayout();
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchToSearchStateEnd() {
        Log("onSwitchToSearchStateEnd");
        hidenAlphaView();
        if (this.mAnimationListener != null) {
            this.mAnimationListener.onAnimationEnd(false);
        }
        this.mSearchState = 4097;
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchingToSearch(float p) {
        if (this.mSearchList == null) {
            return;
        }
        if (this.isRunOldMode) {
            this.mMovingContainer.setY(this.mTitleHeight * (1.0f - p));
        }
        boolean z = true;
        if (!this.mDisableShadowAlphaBackground && (this.mRomVersion < 9.0f || this.mRomVersion >= 12.0f)) {
            z = false;
        }
        boolean isShowSystemBgColor = z;
        if (isShowSystemBgColor) {
            this.mSearchList.setBackgroundColor(-1);
        } else {
            this.mSearchList.setBackgroundColor(((int) (this.SHADOW_ALPHA * p)) << 24);
        }
        changeAlphaView(1.0f - p);
        if (this.isRunOldMode) {
            if (!this.isRom13) {
                this.mShadowTitleView.setY((-this.mTitleHeight) * p);
            }
        } else {
            int moveContainerTranslate = this.mScrollOffset + this.mOffset;
            this.mMovingContainer.scrollTo(0, (int) (moveContainerTranslate * p));
        }
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchToNormalStateStart() {
        if (!this.isRunOldMode && this.mShadowTitleView != null && 8 != this.mShadowTitleView.getVisibility()) {
            this.mShadowTitleView.setVisibility(8);
        }
        Log("onSwitchToNormalStateStart");
        showAlphaView();
        if (this.mGrayPanel != null && (this.mMovingContainer instanceof ViewGroup)) {
            ViewGroup parent = (ViewGroup) this.mMovingContainer;
            parent.removeView(this.mGrayPanel);
            this.mGrayPanel = null;
        }
        this.isEmptyText = true;
        if (this.mAnimationListener != null) {
            this.mAnimationListener.onAnimationStart(true);
        }
        this.mSearchState = 4098;
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchToNormalStateEnd() {
        Log("onSwitchToNormalStateEnd");
        if (this.mSearchBarType == 1 && this.mSearchView.mIScrollLock != null) {
            this.mSearchView.mIScrollLock.unLockScroll();
        }
        if (this.isRunOldMode) {
            ((ViewGroup.MarginLayoutParams) this.mTitleView.getLayoutParams()).topMargin = 0;
        }
        requestLayout();
        if (this.isRunOldMode) {
            this.mMovingContainer.setY(0.0f);
            this.mShadowTitleView.setVisibility(4);
        }
        if (this.mSearchList != null) {
            this.mSearchList.setVisibility(4);
        }
        if (this.mAnimationListener != null) {
            this.mAnimationListener.onAnimationEnd(true);
        }
        this.mSearchState = 4096;
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchingToNormal(float p) {
        if (this.isRunOldMode) {
            this.mMovingContainer.setY(this.mTitleHeight * (1.0f - p));
            if (!this.isRom13) {
                this.mShadowTitleView.setY((-this.mTitleHeight) * p);
            }
        } else {
            int moveContainerTranslate = this.mScrollOffset + this.mOffset;
            this.mMovingContainer.scrollTo(0, (int) (moveContainerTranslate * p));
        }
        if (this.mSearchList != null) {
            this.mSearchList.setAlpha(p);
        }
        changeAlphaView(1.0f - p);
    }

    public void setMovingContainer(View view) {
        this.mMovingContainer = view;
    }

    private void changeAlphaView(float alpha) {
        int size = this.mAlphaChangeViewList.size();
        for (int i = 0; i < size; i++) {
            this.mAlphaChangeViewList.get(i).setAlpha(alpha);
        }
    }

    private void hidenAlphaView() {
        int size = this.mAlphaChangeViewList.size();
        for (int i = 0; i < size; i++) {
            this.mAlphaChangeViewList.get(i).setVisibility(4);
        }
    }

    private void showAlphaView() {
        int size = this.mAlphaChangeViewList.size();
        for (int i = 0; i < size; i++) {
            this.mAlphaChangeViewList.get(i).setVisibility(0);
        }
    }

    public void setShadowAlpha(int alpha) {
        this.SHADOW_ALPHA = alpha;
    }

    @Deprecated
    public void setFakeTitleView(View view) {
        this.mShadowTitleView = view;
        if ((this.mShadowTitleView instanceof FakeView) && this.isRom13) {
            FakeView fakeView = (FakeView) this.mShadowTitleView;
            View titleView = fakeView.getFakeView();
            if (titleView instanceof BbkTitleView) {
                this.mBbkTitleView = (BbkTitleView) titleView;
                this.mMainTitleView = this.mBbkTitleView.getCenterView();
            }
        }
        if (!this.isRunOldMode && this.mShadowTitleView != null && 8 != this.mShadowTitleView.getVisibility()) {
            this.mShadowTitleView.setVisibility(8);
        }
    }

    void switchToNormalDirectlyEnd() {
        onSwitchToNormalStateStart();
        onSwitchingToNormal(0.0f);
        onSwitchToNormalStateEnd();
    }

    void switchToSearchModleDirectlyEnd() {
        onSwitchToSearchStateStart();
        onSwitchingToSearch(1.0f);
        onSwitchToSearchStateEnd();
    }

    public void switchToNormal() {
        if (this.mSearchView != null) {
            this.mSearchView.hidenSearch();
        }
    }

    public int getSearchState() {
        return this.mSearchState;
    }

    public void setSwitchWithAnimate(boolean value) {
        if (this.mSearchView != null) {
            this.mSearchView.setSwitchWithAnimate(value);
        }
    }

    public void setAnimationListener(AnimationListener l) {
        this.mAnimationListener = l;
    }

    public void disableSearchListBackgroundChanged(boolean disableSearchListBackgroundChanged) {
        this.mDisableShadowAlphaBackground = disableSearchListBackgroundChanged;
    }

    protected void changeScrollOffset(int offset) {
        this.mScrollOffset = offset;
    }

    protected void setSearchListPadding(int offset) {
        this.mOffset = offset;
    }

    private boolean isRunOldMode() {
        if (this.isRom13) {
            return true;
        }
        if (this.mRomVersion >= 12.0f && this.mDisableHoldingLayout) {
            return true;
        }
        if (this.mContext == null) {
            return false;
        }
        boolean isRunOldMode = this.mContext.getPackageName().equals("com.android.incallui");
        return isRunOldMode;
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchingToSearchTitleAlphaChanged(float p) {
        this.mShadowTitleView.setAlpha(p);
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchingToSearchTitleScaleChanged(float p) {
        if (this.mMainTitleView == null) {
            return;
        }
        if (TextUtils.getLayoutDirectionFromLocale(this.mContext.getResources().getConfiguration().locale) == 1) {
            this.mMainTitleView.setPivotX(this.mMainTitleView.getMeasuredWidth() - this.mMainTitleView.getPaddingStart());
        } else {
            this.mMainTitleView.setPivotX(this.mMainTitleView.getPaddingStart());
        }
        this.mMainTitleView.setPivotY(this.mMainTitleView.getTop() + (this.mMainTitleView.getMeasuredHeight() / 2));
        this.mMainTitleView.setScaleX(p);
        this.mMainTitleView.setScaleY(p);
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setHighlightScale(p);
        }
        if (this.mShadowTitleView != null) {
            this.mShadowTitleView.invalidate();
        }
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchingToNormalTitleAlphaChanged(float p) {
        this.mShadowTitleView.setAlpha(p);
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchingToNormalTitleScaleChanged(float p) {
        if (this.mMainTitleView == null) {
            return;
        }
        if (TextUtils.getLayoutDirectionFromLocale(this.mContext.getResources().getConfiguration().locale) == 1) {
            this.mMainTitleView.setPivotX(this.mMainTitleView.getMeasuredWidth() - this.mMainTitleView.getPaddingStart());
        } else {
            this.mMainTitleView.setPivotX(this.mMainTitleView.getPaddingStart());
        }
        this.mMainTitleView.setPivotY(this.mMainTitleView.getTop() + (this.mMainTitleView.getMeasuredHeight() / 2));
        this.mMainTitleView.setScaleX(p);
        this.mMainTitleView.setScaleY(p);
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setHighlightScale(p);
        }
        if (this.mShadowTitleView != null) {
            this.mShadowTitleView.invalidate();
        }
    }

    @Override // com.vivo.common.animation.SearchView.SearchViewListener
    public void onSwitchingToSearchSearchListAlphaChanged(float p) {
        if (this.mSearchList != null) {
            this.mSearchList.setAlpha(p);
        }
    }

    public boolean isGlobalTheme(String strFile) {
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

    private int dp2px(int dp) {
        float density = Resources.getSystem().getDisplayMetrics().density;
        return (int) ((dp * density) + 0.5f);
    }
}
