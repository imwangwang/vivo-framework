package com.vivo.common.animation;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.FtBuild;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.FtDeviceInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.vivo.common.utils.FontSizeLimitUtils;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;
import com.vivo.services.cipher.utils.SecurityKeyException;
import java.io.File;

/* loaded from: classes.dex */
public class SearchView extends LinearLayout {
    private static final int DEFAULT_HINT_COLOR = -3355444;
    private static final int DEFAULT_HINT_COLOR_OS2 = 1711276032;
    private static final int DEFAULT_HINT_DISABLE_COLOR_OS2 = 1275068416;
    private static final int MAX_TEXT_LEN = 255;
    private static final String TAG = "SearchView";
    private int INTERVAL;
    private boolean isCellingAnimationRunning;
    private boolean isInSearchState;
    private boolean isPad;
    private boolean isRom13;
    private boolean isScaleAnimationEnable;
    private boolean isSearchMode;
    private boolean isSearchViewAnimationEnable;
    private ValueAnimator mAnimator;
    private Animator.AnimatorListener mAnimatorHidenListener;
    private Animator.AnimatorListener mAnimatorShowListener;
    private ValueAnimator.AnimatorUpdateListener mAnimatorUpdateListener;
    private Button mButton;
    private PathInterpolator mButtonAlphaInterpolator;
    private int mButtonAlphaToNormalDuration;
    private int mButtonAlphaToSearchDuration;
    private PathInterpolator mButtonAlphaToSearchInterpolator;
    private ValueAnimator.AnimatorUpdateListener mButtonAlphaToSearchUpdateListener;
    private View.OnClickListener mButtonClickLinstener;
    private boolean mButtonVisible;
    private int mButtonWidth;
    private float mCancelButtonLineStartDrawingX;
    private int mCancelLineColor;
    private int mCancleButtonToNormalLineDuration;
    private PathInterpolator mCancleButtonToNormalLineInterpolator;
    private ValueAnimator.AnimatorUpdateListener mCancleButtonToNormalLineListener;
    private ImageView mClearButton;
    private boolean mCodeClear;
    private Context mContext;
    private int mDefaultFontScaleLevel;
    private boolean mDirection;
    private boolean mDisallowIntercept;
    private Drawable mDivider;
    private int mDividerHeight;
    private float mDrawingY;
    private EditText mEditText;
    private boolean mEnableInnerClick;
    private float mFirstLineEndPostion;
    private int mHeightMeasureSpec;
    IScrollLock mIScrollLock;
    private boolean mIgonreCheck;
    private float mLineEndPostion;
    private float mLineStartPosition;
    private int mLineToSearchDuration;
    private PathInterpolator mLineToSearchInterpolator;
    private ValueAnimator.AnimatorUpdateListener mLineToSearchUpdateListener;
    private int mMaxDistance;
    private int mMaxSearchViewScrollDistance;
    private int mMinSearchViewScrollDistance;
    private Drawable mNormalDrawable;
    private View.OnClickListener mOnClickListener;
    private View.OnLongClickListener mOnLongClickListener;
    private int mPadding;
    private Paint mPaint;
    private float mProgress;
    private float mRecordingLineLengthInFistLineAnThirdLine;
    private float mRecordingLineMarginEndToScreen;
    private float mRecordingLineMarginStartToScreen;
    private float mRomVersion;
    private ExtendSearchContent mSearchContent;
    private int mSearchContentAlphaToNormalDuration;
    private PathInterpolator mSearchContentAlphaToNormalInterpolator;
    private int mSearchContentAlphaToSearchDuration;
    private PathInterpolator mSearchContentAlphaToSearchInterpolator;
    private float mSearchContentLineEndDrawingX;
    private int mSearchContentMarginBottom;
    private int mSearchContentMarginLeft;
    private int mSearchContentMarginRight;
    private int mSearchContentMarginTop;
    private int mSearchContentMinHeight;
    private int mSearchContentOriginWidth;
    private SearchControl mSearchControl;
    private ImageView mSearchImage;
    private int mSearchImageMarginEnd;
    private PathInterpolator mSearchInterpolator;
    private int mSearchLineColor;
    private int mSearchLineToNormalDuration;
    private PathInterpolator mSearchLineToNormalInterpolator;
    private ValueAnimator.AnimatorUpdateListener mSearchLineToNormalListener;
    private SearchLinstener mSearchLinstener;
    private PathInterpolator mSearchListAlphaInterpolator;
    private int mSearchListAlphaToNormalDuration;
    private int mSearchListAlphaToSearchDuration;
    private ValueAnimator.AnimatorUpdateListener mSearchListAlphaUpdateListener;
    private Drawable mSearchResoultBackground;
    private SearchViewListener mSearchViewListener;
    private int mSearchViewPaddingBottom;
    private int mSearchViewPaddingRight;
    private int mSearchViewPaddingTop;
    private Drawable mShadowDrawable;
    private Rect mShadowRect;
    private boolean mShowDivider;
    private int mStorkeWidth;
    private boolean mSwitchWithAm;
    private TextWatcher mTextWatcher;
    private float mThirdLineStartPosition;
    private int mTitleAlphaToSearchDuration;
    private ValueAnimator.AnimatorUpdateListener mTitleAlphaToSearchUpdateListener;
    private int mTitleScaleToSearchDuration;
    private ValueAnimator.AnimatorUpdateListener mTitleScaleToSearchUpdateListener;
    private int mTitleToNormalScaleDuration;
    private PathInterpolator mTitleToNormalScaleInterpolator;
    private PathInterpolator mTitleToSearchInterpolator;
    private int mTransparentLineColor;
    private int mWidthDiff;
    private int mWidthMeasureSpec;

    public interface IScrollLock {
        void lockScroll();

        void unLockScroll();
    }

    public interface SearchLinstener {
        void onSearchTextChanged(String str);

        boolean processSearchClick();
    }

    interface SearchViewListener {
        void onSearchTextChanged(String str);

        void onSwitchToNormalStateEnd();

        void onSwitchToNormalStateStart();

        void onSwitchToSearchStateEnd();

        void onSwitchToSearchStateStart();

        void onSwitchingToNormal(float f);

        void onSwitchingToNormalTitleAlphaChanged(float f);

        void onSwitchingToNormalTitleScaleChanged(float f);

        void onSwitchingToSearch(float f);

        void onSwitchingToSearchSearchListAlphaChanged(float f);

        void onSwitchingToSearchTitleAlphaChanged(float f);

        void onSwitchingToSearchTitleScaleChanged(float f);
    }

    public void setScaleAnimationEnable(boolean enable) {
        this.isScaleAnimationEnable = enable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLineToSearch(float value) {
        this.mSearchContentLineEndDrawingX = this.mLineEndPostion - ((this.mLineEndPostion - this.mFirstLineEndPostion) * value);
        this.mCancelButtonLineStartDrawingX = this.mLineEndPostion - ((this.mLineEndPostion - this.mThirdLineStartPosition) * value);
        invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateButtonAlphaToSearch(float value) {
        this.mButton.setAlpha(value);
    }

    public SearchView(Context context) {
        this(context, null);
    }

    public SearchView(Context context, AttributeSet attrs) throws Resources.NotFoundException {
        super(context, attrs);
        this.mButtonVisible = false;
        this.mSearchContentMarginLeft = 15;
        this.mSearchContentMarginRight = 15;
        this.mWidthDiff = 0;
        this.mSearchContentOriginWidth = 0;
        this.mButtonWidth = 100;
        this.mSearchViewListener = null;
        this.mEnableInnerClick = true;
        this.isSearchMode = false;
        this.mCodeClear = false;
        this.mSwitchWithAm = true;
        this.mShadowRect = new Rect();
        this.mWidthMeasureSpec = 0;
        this.mHeightMeasureSpec = 0;
        this.mSearchResoultBackground = null;
        this.mPadding = 0;
        this.isScaleAnimationEnable = true;
        this.mDivider = null;
        this.mDividerHeight = 0;
        this.mShowDivider = false;
        this.mDisallowIntercept = true;
        this.mMaxDistance = 200;
        this.mMinSearchViewScrollDistance = 0;
        this.mMaxSearchViewScrollDistance = 8;
        this.mSearchViewPaddingTop = 0;
        this.mSearchViewPaddingBottom = 7;
        this.mSearchViewPaddingRight = 20;
        this.mSearchContentMarginTop = 6;
        this.mSearchContentMarginBottom = 5;
        this.mSearchImageMarginEnd = 4;
        this.mPaint = new Paint(1);
        this.mSearchContentMinHeight = 30;
        this.mLineStartPosition = -1.0f;
        this.mLineEndPostion = -1.0f;
        this.mFirstLineEndPostion = -1.0f;
        this.mThirdLineStartPosition = -1.0f;
        this.mRecordingLineMarginEndToScreen = -1.0f;
        this.mRecordingLineMarginStartToScreen = -1.0f;
        this.mRecordingLineLengthInFistLineAnThirdLine = -1.0f;
        this.mSearchContentLineEndDrawingX = -1.0f;
        this.mCancelButtonLineStartDrawingX = -1.0f;
        this.mStorkeWidth = 5;
        this.mDrawingY = -1.0f;
        this.INTERVAL = 500;
        this.mSearchInterpolator = new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f);
        this.mTitleScaleToSearchDuration = 500;
        this.mTitleAlphaToSearchDuration = 183;
        this.mTitleToSearchInterpolator = new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f);
        this.isPad = "tablet".equals(FtDeviceInfo.getDeviceType());
        this.mTitleScaleToSearchUpdateListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchView.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                if (SearchView.this.isScaleAnimationEnable) {
                    SearchView.this.mSearchViewListener.onSwitchingToSearchTitleScaleChanged(value);
                }
            }
        };
        this.mTitleAlphaToSearchUpdateListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchView.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                SearchView.this.mSearchViewListener.onSwitchingToSearchTitleAlphaChanged(value);
            }
        };
        this.mLineToSearchDuration = 500;
        this.mLineToSearchInterpolator = new PathInterpolator(0.28f, 0.4f, 0.0f, 1.0f);
        this.mLineToSearchUpdateListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchView.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                SearchView.this.updateLineToSearch(value);
            }
        };
        this.mButtonAlphaToSearchDuration = 250;
        this.mButtonAlphaToSearchInterpolator = new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f);
        this.mButtonAlphaToSearchUpdateListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchView.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                SearchView.this.updateButtonAlphaToSearch(value);
            }
        };
        this.mSearchListAlphaToSearchDuration = 250;
        this.mSearchListAlphaToNormalDuration = 500;
        this.mSearchListAlphaInterpolator = new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f);
        this.mSearchListAlphaUpdateListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchView.5
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                SearchView.this.mSearchViewListener.onSwitchingToSearchSearchListAlphaChanged(value);
            }
        };
        this.mSearchContentAlphaToSearchDuration = 250;
        this.mSearchContentAlphaToSearchInterpolator = new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f);
        this.mTitleToNormalScaleDuration = 500;
        this.mTitleToNormalScaleInterpolator = new PathInterpolator(0.25f, 0.1f, 0.25f, 1.0f);
        this.mCancleButtonToNormalLineDuration = 300;
        this.mCancleButtonToNormalLineInterpolator = new PathInterpolator(0.18f, 0.15f, 0.36f, 0.95f);
        this.mCancleButtonToNormalLineListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchView.6
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                SearchView.this.mSearchContentLineEndDrawingX = SearchView.this.mLineEndPostion - ((SearchView.this.mLineEndPostion - SearchView.this.mFirstLineEndPostion) * value);
                SearchView.this.mCancelButtonLineStartDrawingX = SearchView.this.mLineEndPostion - ((SearchView.this.mLineEndPostion - SearchView.this.mThirdLineStartPosition) * value);
                SearchView.this.invalidate();
            }
        };
        this.mSearchLineToNormalDuration = 500;
        this.mSearchLineToNormalInterpolator = new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f);
        this.mSearchLineToNormalListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchView.7
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                SearchView.this.mSearchContentLineEndDrawingX = SearchView.this.mLineEndPostion - ((SearchView.this.mLineEndPostion - SearchView.this.mFirstLineEndPostion) * value);
                SearchView.this.mCancelButtonLineStartDrawingX = SearchView.this.mLineEndPostion - ((SearchView.this.mLineEndPostion - SearchView.this.mThirdLineStartPosition) * value);
                SearchView.this.invalidate();
            }
        };
        this.mButtonAlphaToNormalDuration = SecurityKeyException.SK_ERROR_CRYPTO_HEADER;
        this.mButtonAlphaInterpolator = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
        this.mSearchContentAlphaToNormalDuration = 500;
        this.mSearchContentAlphaToNormalInterpolator = new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f);
        this.mDefaultFontScaleLevel = 6;
        this.mAnimatorUpdateListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.SearchView.8
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                SearchView.this.updateLayoutParam(value);
                if (!SearchView.this.isSearchViewAnimationEnable && SearchView.this.mSearchViewListener != null) {
                    if (SearchView.this.mButtonVisible) {
                        SearchView.this.mSearchViewListener.onSwitchingToSearch(value);
                    } else {
                        SearchView.this.mSearchViewListener.onSwitchingToNormal(value);
                    }
                }
            }
        };
        this.mDirection = false;
        this.mAnimatorShowListener = new Animator.AnimatorListener() { // from class: com.vivo.common.animation.SearchView.9
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                SearchView.this.showInput();
                if (SearchView.this.mSearchViewListener != null && !SearchView.this.isSearchViewAnimationEnable) {
                    SearchView.this.mSearchViewListener.onSwitchToSearchStateStart();
                }
                if (SearchView.this.isRom13) {
                    LinearLayout.LayoutParams layout = (LinearLayout.LayoutParams) SearchView.this.mSearchContent.getLayoutParams();
                    layout.weight = 1.0f;
                    SearchView.this.mSearchContent.setLayoutParams(layout);
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animation) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                if (SearchView.this.mSearchViewListener != null && !SearchView.this.isSearchViewAnimationEnable) {
                    SearchView.this.mSearchViewListener.onSwitchToSearchStateEnd();
                }
                SearchView.this.isInSearchState = true;
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
            }
        };
        this.mAnimatorHidenListener = new Animator.AnimatorListener() { // from class: com.vivo.common.animation.SearchView.10
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                if (SearchView.this.mSearchViewListener != null && !SearchView.this.isSearchViewAnimationEnable) {
                    SearchView.this.mSearchViewListener.onSwitchToNormalStateStart();
                    SearchView.this.isInSearchState = false;
                }
                if (SearchView.this.mEditText != null) {
                    SearchView.this.mEditText.post(new Runnable() { // from class: com.vivo.common.animation.SearchView.10.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SearchView.this.mEditText.sendAccessibilityEvent(8);
                        }
                    });
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animation) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                if (SearchView.this.mSearchViewListener != null && !SearchView.this.isSearchViewAnimationEnable) {
                    SearchView.this.mSearchViewListener.onSwitchToNormalStateEnd();
                }
                if (SearchView.this.isRom13) {
                    LinearLayout.LayoutParams layout = (LinearLayout.LayoutParams) SearchView.this.mSearchContent.getLayoutParams();
                    layout.weight = 0.0f;
                    SearchView.this.mSearchContent.setLayoutParams(layout);
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
                if (SearchView.this.isRom13) {
                    LinearLayout.LayoutParams layout = (LinearLayout.LayoutParams) SearchView.this.mSearchContent.getLayoutParams();
                    layout.weight = 0.0f;
                    SearchView.this.mSearchContent.setLayoutParams(layout);
                }
            }
        };
        this.mOnClickListener = new View.OnClickListener() { // from class: com.vivo.common.animation.SearchView.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SearchView.this.Log("onClick   mEnableInnerClick:" + SearchView.this.mEnableInnerClick);
                if (!SearchView.this.mDisallowIntercept) {
                    return;
                }
                if (SearchView.this.mButton.equals(v)) {
                    if (SearchView.this.isCellingAnimationRunning) {
                        return;
                    }
                    if (SearchView.this.mEnableInnerClick && SearchView.this.mButtonVisible && !SearchView.this.isAnimRun()) {
                        SearchView.this.hidenSearch();
                    }
                    if (SearchView.this.mButtonClickLinstener != null) {
                        SearchView.this.mButtonClickLinstener.onClick(SearchView.this.mButton);
                        return;
                    }
                    return;
                }
                if (SearchView.this.mEditText.equals(v)) {
                    if (SearchView.this.mSearchLinstener != null && SearchView.this.mSearchLinstener.processSearchClick() && !SearchView.this.mButtonVisible && !SearchView.this.isAnimRun()) {
                        SearchView.this.showSearch();
                        return;
                    }
                    return;
                }
                if (SearchView.this.mClearButton.equals(v)) {
                    SearchView.this.showInput();
                    SearchView.this.mEditText.setText("");
                }
            }
        };
        this.mOnLongClickListener = new View.OnLongClickListener() { // from class: com.vivo.common.animation.SearchView.12
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                if (!SearchView.this.mDisallowIntercept || SearchView.this.mButtonVisible) {
                    return false;
                }
                if (SearchView.this.mEditText.equals(v) && SearchView.this.mSearchLinstener != null && SearchView.this.mSearchLinstener.processSearchClick() && !SearchView.this.mButtonVisible && !SearchView.this.isAnimRun()) {
                    SearchView.this.showSearch();
                }
                return true;
            }
        };
        this.mTextWatcher = new TextWatcher() { // from class: com.vivo.common.animation.SearchView.13
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable arg0) {
                if (SearchView.this.mSearchViewListener != null && !SearchView.this.mCodeClear) {
                    if (arg0.toString().equals("") && SearchView.this.mClearButton.getVisibility() != 8) {
                        SearchView.this.mClearButton.setVisibility(8);
                    } else if (SearchView.this.mClearButton.getVisibility() == 8) {
                        SearchView.this.mClearButton.setVisibility(0);
                    }
                    if (!SearchView.this.isSearchViewAnimationEnable) {
                        SearchView.this.mSearchViewListener.onSearchTextChanged(arg0.toString());
                    }
                    if (SearchView.this.mSearchLinstener != null) {
                        SearchView.this.mSearchLinstener.onSearchTextChanged(arg0.toString());
                    }
                }
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {
            }
        };
        this.mIgonreCheck = false;
        init(context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void Log(String str) {
        VLog.d(TAG, str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLayoutParam(float value) {
        this.mProgress = value;
        if (!this.isRom13) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) this.mSearchContent.getLayoutParams();
            lp.setMarginEnd((int) (this.mSearchContentMarginRight * (1.0f - value)));
            this.mSearchContent.setLayoutParams(lp);
            this.mSearchContent.getLayoutParams().width = this.mSearchContentOriginWidth - ((int) (this.mWidthDiff * value));
            requestSelfLayout();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showInput() {
        this.mEditText.setFocusable(true);
        this.mEditText.setFocusableInTouchMode(true);
        this.mEditText.requestFocus();
        InputMethodManager imm = (InputMethodManager) this.mContext.getSystemService(InputMethodManager.class);
        if (imm != null) {
            imm.showSoftInput(this.mEditText, 0);
        }
    }

    private void hidenInput() {
        this.mEditText.setFocusable(false);
        this.mEditText.setFocusableInTouchMode(false);
        this.mEditText.requestFocus();
        InputMethodManager imm = (InputMethodManager) this.mContext.getSystemService(InputMethodManager.class);
        if (imm != null) {
            imm.hideSoftInputFromWindow(this.mEditText.getWindowToken(), 0);
        }
    }

    private void clearEditText() {
        this.mCodeClear = true;
        this.mEditText.setText("");
        this.mCodeClear = false;
    }

    private void init(Context context) throws Resources.NotFoundException {
        this.mContext = context;
        setOrientation(0);
        TypedArray searchtype = this.mContext.obtainStyledAttributes(null, R.styleable.SearchView, 50397366, 51314997);
        this.mRomVersion = FtBuild.getRomVersion();
        setBackground(searchtype.getDrawable(5));
        boolean isGlobalTheme = isGlobalTheme("data/bbkcore/theme/vivo");
        this.isRom13 = !isGlobalTheme;
        if (!this.isRom13) {
            this.mMaxDistance = dp2px(this.mMaxDistance);
            this.mMinSearchViewScrollDistance = dp2px(this.mMinSearchViewScrollDistance);
            this.mMaxSearchViewScrollDistance = dp2px(this.mMaxSearchViewScrollDistance);
            setPaddingRelative(getPaddingStart(), this.mMaxSearchViewScrollDistance, getPaddingEnd(), this.mMaxSearchViewScrollDistance);
        } else {
            initRom13Params();
            new LinearLayout.LayoutParams(-1, -2);
            setPaddingRelative(getPaddingStart(), this.mSearchViewPaddingTop, this.mSearchViewPaddingRight, this.mSearchViewPaddingBottom);
        }
        this.mSearchContent = new ExtendSearchContent(context);
        if (this.isRom13) {
            this.mSearchContent.setMinimumHeight(dp2px(this.mSearchContentMinHeight));
        }
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(-1, -2);
        this.mPadding = searchtype.getDimensionPixelSize(4, 0);
        this.mSearchContentMarginRight = this.mPadding;
        this.mSearchContentMarginLeft = this.isRom13 ? this.mSearchViewPaddingRight : this.mPadding;
        if (this.isRom13) {
            layout.setMarginsRelative(this.mSearchContentMarginLeft, this.mSearchContentMarginTop, this.mPadding, this.mSearchContentMarginBottom);
            layout.weight = 1.0f;
        } else {
            layout.setMarginStart(this.mPadding);
            layout.setMarginEnd(this.mPadding);
        }
        layout.gravity = 16;
        addView(this.mSearchContent, layout);
        this.mSearchImage = new ImageView(context);
        this.mSearchImage.setImageDrawable(searchtype.getDrawable(6));
        int searchImagePadding = getResources().getDimensionPixelSize(51119093);
        this.mSearchImage.setPadding(searchImagePadding, 0, searchImagePadding, 0);
        LinearLayout.LayoutParams layout2 = new LinearLayout.LayoutParams(-2, -2);
        layout2.gravity = 16;
        if (this.isRom13) {
            layout2.setMarginEnd(this.mSearchImageMarginEnd);
        }
        this.mSearchContent.addView(this.mSearchImage, layout2);
        this.mEditText = new EditText(context, null, 50397365);
        this.mEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(255)});
        this.mEditText.setBackground(null);
        this.mEditText.addTextChangedListener(this.mTextWatcher);
        if (this.isRom13) {
            setSearchHintTextColor(DEFAULT_HINT_COLOR_OS2);
        } else {
            setSearchHintTextColor(DEFAULT_HINT_COLOR);
        }
        this.mEditText.setOnClickListener(this.mOnClickListener);
        this.mEditText.setOnLongClickListener(this.mOnLongClickListener);
        LinearLayout.LayoutParams layout3 = new LinearLayout.LayoutParams(0, -1);
        layout3.weight = 1.0f;
        layout3.gravity = 16;
        this.mSearchContent.addView(this.mEditText, layout3);
        this.mClearButton = new ImageView(this.mContext);
        this.mClearButton.setImageDrawable(searchtype.getDrawable(1));
        if (!this.isRom13) {
            this.mClearButton.setPadding(searchImagePadding, 0, searchImagePadding, 0);
        }
        this.mClearButton.setOnClickListener(this.mOnClickListener);
        this.mClearButton.setVisibility(8);
        this.mClearButton.setContentDescription(this.mContext.getString(51249283));
        LinearLayout.LayoutParams layout4 = new LinearLayout.LayoutParams(-2, -2);
        layout4.gravity = 16;
        this.mSearchContent.addView(this.mClearButton, layout4);
        LayoutInflater inflater = LayoutInflater.from(this.mContext);
        this.mButton = (Button) inflater.inflate(50528488, (ViewGroup) null);
        this.mButton.setText(android.R.string.cancel);
        if (this.isRom13) {
            ColorStateList colorStateList = this.mContext.getResources().getColorStateList(50856358, null);
            this.mButton.setTextColor(colorStateList);
            this.mSearchLineColor = getResources().getColor(50856265, null);
            this.mCancelLineColor = getResources().getColor(50856264, null);
            this.mTransparentLineColor = getResources().getColor(50856266, null);
        }
        this.mButtonWidth = getButtonWidth(this.mButton);
        this.mButton.setBackground(null);
        this.mButton.setOnClickListener(this.mOnClickListener);
        if (this.isRom13) {
            this.mButton.setAlpha(0.0f);
        }
        LinearLayout.LayoutParams layout5 = new LinearLayout.LayoutParams(this.mButtonWidth, -1);
        layout5.gravity = 16;
        if (this.isRom13) {
            layout5.setMarginsRelative(this.mButton.getPaddingStart(), this.mSearchContentMarginTop, this.mButton.getPaddingEnd(), this.mSearchContentMarginBottom);
        }
        addView(this.mButton, layout5);
        this.mShadowDrawable = searchtype.getDrawable(2);
        this.mNormalDrawable = searchtype.getDrawable(3);
        if (!this.isRom13) {
            this.mSearchContent.setBackground(this.mNormalDrawable);
        }
        this.mSearchResoultBackground = searchtype.getDrawable(7);
        searchtype.recycle();
        TypedArray typedArray = this.mContext.obtainStyledAttributes(null, R.styleable.TitleView, 50397401, 0);
        this.mDivider = typedArray.getDrawable(2);
        this.mDividerHeight = typedArray.getDimensionPixelOffset(0, 0);
        typedArray.recycle();
        if (this.isRom13) {
            this.mPaint.setStrokeWidth(this.mStorkeWidth);
            this.mPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        }
        setFontScaleLevel(this.mDefaultFontScaleLevel);
    }

    protected int getButtonWidth(View button) {
        measureButton(button);
        return this.mButton.getMeasuredWidth();
    }

    private void measureButton(View button) {
        ViewGroup.LayoutParams lp = this.mButton.getLayoutParams();
        if (lp == null) {
            lp = new LinearLayout.LayoutParams(-2, -2);
        }
        button.setLayoutParams(lp);
        int wspec = View.MeasureSpec.makeMeasureSpec(0, 0);
        int hspec = View.MeasureSpec.makeMeasureSpec(0, 0);
        button.measure(wspec, hspec);
    }

    private void resetButtonWidth(View button) {
        this.mButtonWidth = getButtonWidth(this.mButton);
        this.mButton.getLayoutParams().width = this.mButtonWidth;
        this.mButton.requestLayout();
    }

    private void switchToSearchModle() {
        this.mWidthDiff = this.mButtonWidth - this.mSearchContentMarginRight;
        this.mSearchContentOriginWidth = this.mSearchContent.getWidth();
        this.mDirection = true;
        if (this.isRom13) {
            AnimatorSet animatorSet = new AnimatorSet();
            ValueAnimator titleScaleAnimator = ValueAnimator.ofFloat(1.0f, 0.8f);
            titleScaleAnimator.setDuration(this.mTitleScaleToSearchDuration);
            titleScaleAnimator.setInterpolator(this.mTitleToSearchInterpolator);
            titleScaleAnimator.addUpdateListener(this.mTitleScaleToSearchUpdateListener);
            ValueAnimator titleAlphaAnimator = ValueAnimator.ofFloat(1.0f, 0.0f);
            titleAlphaAnimator.setDuration(this.mTitleAlphaToSearchDuration);
            titleAlphaAnimator.setInterpolator(this.mTitleToSearchInterpolator);
            titleAlphaAnimator.addUpdateListener(this.mTitleAlphaToSearchUpdateListener);
            ValueAnimator lineAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
            lineAnimator.setDuration(this.mLineToSearchDuration);
            lineAnimator.setInterpolator(this.mLineToSearchInterpolator);
            lineAnimator.addUpdateListener(this.mLineToSearchUpdateListener);
            ValueAnimator cancleButtonAlphaAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
            cancleButtonAlphaAnimator.setDuration(this.mButtonAlphaToSearchDuration);
            cancleButtonAlphaAnimator.setInterpolator(this.mButtonAlphaToSearchInterpolator);
            cancleButtonAlphaAnimator.addUpdateListener(this.mButtonAlphaToSearchUpdateListener);
            ValueAnimator searchListAlphaAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
            searchListAlphaAnimator.setDuration(this.mSearchListAlphaToSearchDuration);
            searchListAlphaAnimator.setInterpolator(this.mSearchListAlphaInterpolator);
            searchListAlphaAnimator.addUpdateListener(this.mSearchListAlphaUpdateListener);
            animatorSet.playTogether(titleScaleAnimator, titleAlphaAnimator, lineAnimator, cancleButtonAlphaAnimator, searchListAlphaAnimator);
            animatorSet.start();
        }
        ValueAnimator am = ValueAnimator.ofFloat(0.0f, 1.0f);
        am.addUpdateListener(this.mAnimatorUpdateListener);
        am.addListener(this.mAnimatorShowListener);
        am.setDuration(this.INTERVAL);
        am.setInterpolator(this.mSearchInterpolator);
        this.mAnimator = am;
        am.start();
    }

    private void switchToNormal() {
        if (this.mClearButton.getVisibility() == 0) {
            this.mClearButton.setVisibility(8);
        }
        if (this.isRom13) {
            AnimatorSet animatorSet = new AnimatorSet();
            ValueAnimator titleScaleAnimator = ValueAnimator.ofFloat(0.8f, 1.0f);
            titleScaleAnimator.setDuration(this.mTitleToNormalScaleDuration);
            titleScaleAnimator.setInterpolator(this.mTitleToNormalScaleInterpolator);
            titleScaleAnimator.addUpdateListener(this.mTitleScaleToSearchUpdateListener);
            ValueAnimator titleAlphaAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
            titleAlphaAnimator.setDuration(this.mTitleToNormalScaleDuration);
            titleAlphaAnimator.setInterpolator(this.mTitleToNormalScaleInterpolator);
            titleAlphaAnimator.addUpdateListener(this.mTitleAlphaToSearchUpdateListener);
            ValueAnimator cancleButtonlineAnimator = ValueAnimator.ofFloat(1.0f, 0.0f);
            cancleButtonlineAnimator.setDuration(this.mCancleButtonToNormalLineDuration);
            cancleButtonlineAnimator.setInterpolator(this.mCancleButtonToNormalLineInterpolator);
            cancleButtonlineAnimator.addUpdateListener(this.mCancleButtonToNormalLineListener);
            ValueAnimator lineAnimator = ValueAnimator.ofFloat(1.0f, 0.0f);
            lineAnimator.setDuration(this.mSearchLineToNormalDuration);
            lineAnimator.setInterpolator(this.mSearchLineToNormalInterpolator);
            lineAnimator.addUpdateListener(this.mSearchLineToNormalListener);
            ValueAnimator cancleButtonAlphaAnimator = ValueAnimator.ofFloat(1.0f, 0.0f);
            cancleButtonAlphaAnimator.setDuration(this.mButtonAlphaToNormalDuration);
            cancleButtonAlphaAnimator.setInterpolator(this.mButtonAlphaInterpolator);
            cancleButtonAlphaAnimator.addUpdateListener(this.mButtonAlphaToSearchUpdateListener);
            ValueAnimator searchListAlphaAnimator = ValueAnimator.ofFloat(1.0f, 0.0f);
            searchListAlphaAnimator.setDuration(this.mSearchListAlphaToNormalDuration);
            searchListAlphaAnimator.setInterpolator(this.mSearchListAlphaInterpolator);
            searchListAlphaAnimator.addUpdateListener(this.mSearchListAlphaUpdateListener);
            animatorSet.playTogether(titleScaleAnimator, titleAlphaAnimator, cancleButtonlineAnimator, lineAnimator, cancleButtonAlphaAnimator, searchListAlphaAnimator);
            animatorSet.start();
        }
        ValueAnimator am = ValueAnimator.ofFloat(1.0f, 0.0f);
        am.addUpdateListener(this.mAnimatorUpdateListener);
        am.addListener(this.mAnimatorHidenListener);
        am.setDuration(this.INTERVAL);
        am.setInterpolator(this.mSearchInterpolator);
        if (!this.isSearchViewAnimationEnable && !this.isRom13) {
            am.setStartDelay(300L);
        }
        this.mAnimator = am;
        hidenInput();
        am.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isAnimRun() {
        if (this.mAnimator == null) {
            return false;
        }
        return this.mAnimator.isStarted();
    }

    public String getSearchText() {
        return this.mEditText.getText().toString();
    }

    public void setSearchHint(String hint) {
        this.mEditText.setHint(hint);
    }

    public void setQuery(CharSequence query) {
        this.mEditText.setText(query);
        this.mEditText.setSelection(TextUtils.isEmpty(query) ? 0 : query.length());
    }

    public void setSearchHintTextColor(int color) {
        this.mEditText.setHintTextColor(color);
    }

    void setAnimatorProgressListener(SearchViewListener l) {
        this.mSearchViewListener = l;
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (this.mIgonreCheck) {
            return;
        }
        if (!this.isRom13) {
            if (this.isSearchMode && this.mProgress >= 1.0d) {
                if (this.mSearchContent.getLayoutParams().width != (getMeasuredWidth() - this.mButtonWidth) - this.mPadding) {
                    VLog.d(TAG, "  isSearchMode ++++++++++");
                    this.mSearchContent.getLayoutParams().width = (getMeasuredWidth() - this.mButtonWidth) - this.mPadding;
                    this.mSearchContentOriginWidth = getMeasuredWidth() - (this.mPadding * 2);
                    requestSelfLayout();
                }
            } else if (!this.isSearchMode && this.mProgress <= 0.0f && this.mSearchContent.getLayoutParams().width != getMeasuredWidth() - (this.mPadding * 2)) {
                VLog.d(TAG, "  isSearchMode ---------");
                this.mSearchContent.getLayoutParams().width = getMeasuredWidth() - (this.mPadding * 2);
                this.mSearchContentOriginWidth = this.mSearchContent.getLayoutParams().width;
                requestSelfLayout();
            }
        }
        if (this.isRom13) {
            initDrawingParams();
        }
    }

    private void initDrawingParams() {
        boolean isRtl = getLayoutDirection() == 1;
        int contentViewWidth = getWidth();
        if (this.mLineStartPosition == -1.0f) {
            this.mLineStartPosition = !isRtl ? getLeft() + getPaddingStart() + this.mSearchContentMarginLeft + this.mSearchImageMarginEnd : (getRight() - getPaddingEnd()) - this.mSearchContentMarginRight;
            this.mRecordingLineMarginStartToScreen = !isRtl ? this.mLineStartPosition : contentViewWidth - this.mLineStartPosition;
        } else if (!isAnimRun()) {
            this.mLineStartPosition = !isRtl ? this.mRecordingLineMarginStartToScreen : contentViewWidth - this.mRecordingLineMarginStartToScreen;
        }
        float buttonTextLength = this.mButton.getPaint().measureText(this.mButton.getText().toString());
        float offsetX_button = (this.mButton.getWidth() - buttonTextLength) / 2.0f;
        if (this.mLineEndPostion == -1.0f) {
            if (this.isPad) {
                Button button = this.mButton;
                this.mLineEndPostion = !isRtl ? button.getRight() - offsetX_button : button.getLeft() + offsetX_button;
            } else {
                Button button2 = this.mButton;
                this.mLineEndPostion = !isRtl ? button2.getRight() : button2.getLeft();
            }
            this.mRecordingLineMarginEndToScreen = !isRtl ? contentViewWidth - this.mLineEndPostion : this.mLineEndPostion;
        } else if (!isAnimRun()) {
            this.mLineEndPostion = !isRtl ? contentViewWidth - this.mRecordingLineMarginEndToScreen : this.mRecordingLineMarginEndToScreen;
        }
        if (this.mFirstLineEndPostion == -1.0f) {
            ExtendSearchContent extendSearchContent = this.mSearchContent;
            this.mFirstLineEndPostion = !isRtl ? extendSearchContent.getRight() : extendSearchContent.getLeft();
        } else if (!isAnimRun()) {
            if (this.isPad) {
                this.mFirstLineEndPostion = !isRtl ? (((contentViewWidth - this.mRecordingLineMarginEndToScreen) - getCancelButtonWidth()) - this.mRecordingLineLengthInFistLineAnThirdLine) + (2.0f * offsetX_button) : this.mFirstLineEndPostion;
            } else {
                this.mFirstLineEndPostion = !isRtl ? ((contentViewWidth - this.mRecordingLineMarginEndToScreen) - getCancelButtonWidth()) - this.mRecordingLineLengthInFistLineAnThirdLine : this.mFirstLineEndPostion;
            }
        }
        if (this.mThirdLineStartPosition == -1.0f) {
            if (this.isPad) {
                float left = this.mButton.getLeft() + offsetX_button;
                if (isRtl) {
                    left += buttonTextLength;
                }
                this.mThirdLineStartPosition = left;
            } else {
                Button button3 = this.mButton;
                this.mThirdLineStartPosition = !isRtl ? button3.getLeft() : button3.getRight();
            }
            this.mSearchContentLineEndDrawingX = this.mLineEndPostion;
            this.mCancelButtonLineStartDrawingX = this.mLineEndPostion;
            float f = this.mThirdLineStartPosition;
            if (!isRtl) {
                f -= this.mFirstLineEndPostion;
            }
            this.mRecordingLineLengthInFistLineAnThirdLine = f;
        } else if (!isAnimRun()) {
            if (this.isPad) {
                this.mThirdLineStartPosition = !isRtl ? (contentViewWidth - this.mRecordingLineMarginEndToScreen) - buttonTextLength : this.mRecordingLineLengthInFistLineAnThirdLine;
            } else {
                this.mThirdLineStartPosition = !isRtl ? (contentViewWidth - this.mRecordingLineMarginEndToScreen) - getCancelButtonWidth() : this.mRecordingLineLengthInFistLineAnThirdLine;
            }
            if (!this.isInSearchState) {
                this.mSearchContentLineEndDrawingX = this.mLineEndPostion;
                this.mCancelButtonLineStartDrawingX = this.mLineEndPostion;
            } else {
                this.mSearchContentLineEndDrawingX = this.mFirstLineEndPostion;
                this.mCancelButtonLineStartDrawingX = this.mThirdLineStartPosition;
            }
        }
        if (this.mDrawingY == -1.0f) {
            this.mDrawingY = this.mSearchContent.getBottom() + dp2px(3);
            LinearLayout.LayoutParams layout = (LinearLayout.LayoutParams) this.mSearchContent.getLayoutParams();
            layout.weight = 0.0f;
            this.mSearchContent.setLayoutParams(layout);
        }
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        this.mWidthMeasureSpec = widthMeasureSpec;
        this.mHeightMeasureSpec = heightMeasureSpec;
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    private void requestSelfLayout() {
        if (this.mWidthMeasureSpec != 0) {
            onMeasure(this.mWidthMeasureSpec, this.mHeightMeasureSpec);
            this.mIgonreCheck = true;
            onLayout(false, getLeft(), getTop(), getRight(), getBottom());
            this.mIgonreCheck = false;
            invalidate();
        }
    }

    public void setSearchMarginRight(int value) {
        this.mSearchContentMarginRight = value;
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) this.mSearchContent.getLayoutParams();
        lp.setMarginEnd(value);
        this.mSearchContent.setLayoutParams(lp);
        requestSelfLayout();
    }

    public void setSearchMarginLeft(int value) {
        this.mSearchContentMarginLeft = value;
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) this.mSearchContent.getLayoutParams();
        lp.setMarginStart(value);
        this.mSearchContent.setLayoutParams(lp);
        requestSelfLayout();
    }

    public void setOnButtonClickLinster(View.OnClickListener l) {
        this.mButtonClickLinstener = l;
    }

    public void setEnableInnerButtonClickProcess(boolean value) {
        this.mEnableInnerClick = value;
    }

    public void setAnimatorDuration(int duration) {
        this.INTERVAL = duration;
    }

    public SearchControl getSearchControl() {
        if (this.mSearchControl == null) {
            this.mSearchControl = new SearchControl(this.mContext);
            this.mSearchControl.setSearchView(this);
        }
        return this.mSearchControl;
    }

    private void hidenSearchDirectly() {
        hidenInput();
        updateLayoutParam(0.0f);
        if (this.mClearButton.getVisibility() == 0) {
            this.mClearButton.setVisibility(8);
        }
        if (!this.isSearchViewAnimationEnable) {
            this.mSearchControl.switchToNormalDirectlyEnd();
        }
    }

    void hidenSearch() {
        this.isSearchMode = false;
        if (!this.isCellingAnimationRunning && this.mButtonVisible && !isAnimRun() && this.mSearchControl != null) {
            this.mButtonVisible = false;
            clearEditText();
            if (this.mSwitchWithAm) {
                switchToNormal();
            } else {
                hidenSearchDirectly();
            }
        }
    }

    void showSearch() {
        this.isSearchMode = true;
        if (!this.mButtonVisible && !isAnimRun() && this.mSearchControl != null) {
            this.mButtonVisible = true;
            if (this.mSwitchWithAm) {
                switchToSearchModle();
            } else {
                showSearchDirectly();
            }
        }
    }

    private void showSearchDirectly() {
        if (this.isRom13) {
            LinearLayout.LayoutParams layout = (LinearLayout.LayoutParams) this.mSearchContent.getLayoutParams();
            layout.weight = 1.0f;
            this.mSearchContent.setLayoutParams(layout);
            updateLineToSearch(1.0f);
            updateButtonAlphaToSearch(1.0f);
        }
        this.mWidthDiff = this.mButtonWidth - this.mSearchContentMarginRight;
        this.mSearchContentOriginWidth = this.mSearchContent.getWidth();
        updateLayoutParam(1.0f);
        showInput();
        if (!this.isSearchViewAnimationEnable) {
            this.mSearchControl.switchToSearchModleDirectlyEnd();
        }
    }

    public void setScrollLockImp(IScrollLock imp) {
        this.mIScrollLock = imp;
    }

    public void setSearchLinstener(SearchLinstener l) {
        this.mSearchLinstener = l;
    }

    void setSwitchWithAnimate(boolean value) {
        this.mSwitchWithAm = value;
    }

    public void setTextColor(int color) {
        this.mEditText.setTextColor(color);
    }

    public void setTextSize(int size) {
        this.mEditText.setTextSize(1, size);
    }

    public void setButtonText(String text) {
        this.mButton.setText(text);
        resetButtonWidth(this.mButton);
    }

    public void setButtonTextSize(float size) {
        this.mButton.setTextSize(1, size);
        resetButtonWidth(this.mButton);
    }

    public void setButtonBackground(int resid) {
        this.mButton.setBackgroundResource(resid);
        resetButtonWidth(this.mButton);
    }

    public void setButtonBackground(Bitmap image) {
        this.mButton.setBackground(new BitmapDrawable(image));
        resetButtonWidth(this.mButton);
    }

    public void setButtonBackground(Drawable drawable) {
        this.mButton.setBackgroundDrawable(drawable);
        resetButtonWidth(this.mButton);
    }

    public void setButtonTextColor(int color) {
        this.mButton.setTextColor(color);
    }

    public void setButtonTextColor(ColorStateList color) {
        this.mButton.setTextColor(color);
    }

    public void setSearchContentBackground(Bitmap image) {
        this.mNormalDrawable = new BitmapDrawable(image);
        this.mSearchContent.setBackground(this.mNormalDrawable);
    }

    public void setSearchContentBackground(Drawable drawable) {
        this.mSearchContent.setBackgroundDrawable(drawable);
        this.mNormalDrawable = drawable;
    }

    public void setSearchContentBackground(int resid) {
        this.mSearchContent.setBackgroundResource(resid);
        this.mNormalDrawable = this.mSearchContent.getBackground();
    }

    @Override // android.view.View
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        this.mEditText.setEnabled(enabled);
        this.mSearchContent.setEnabled(enabled);
    }

    public void setFindMarkImage(int resid) {
        this.mSearchImage.setImageResource(resid);
    }

    public void setFindMarkImage(Bitmap image) {
        this.mSearchImage.setImageBitmap(image);
    }

    public void setFindMarkImage(Drawable drawable) {
        this.mSearchImage.setImageDrawable(drawable);
    }

    public void setClearMarkImage(int resid) {
        this.mClearButton.setImageResource(resid);
    }

    public void setClearMarkImage(Drawable drawable) {
        this.mClearButton.setImageDrawable(drawable);
    }

    public View getClearMarkView() {
        return this.mClearButton;
    }

    public void setDisableShadowProgess(float p) {
        if (!this.isRom13) {
            this.mShadowDrawable.setAlpha((int) ((255.0f * p) + 0.5d));
            this.mSearchContent.invalidate();
            return;
        }
        float searchImgAlpha = ((float) (p * (-0.7d))) + 1.0f;
        this.mSearchImage.setAlpha(searchImgAlpha);
        if (p > 0.5f) {
            setSearchHintTextColor(DEFAULT_HINT_DISABLE_COLOR_OS2);
        } else {
            setSearchHintTextColor(DEFAULT_HINT_COLOR_OS2);
        }
    }

    public void setDisableShadow(Drawable drawable) {
        this.mShadowDrawable = drawable;
    }

    public void setDisableShadow(Bitmap image) {
        this.mShadowDrawable = new BitmapDrawable(image);
    }

    public void setSoftInputType(int type) {
        this.mEditText.setInputType(type);
    }

    protected Drawable getSearchResoultBackground() {
        return this.mSearchResoultBackground;
    }

    public void setSearchResoultBackground(Drawable d) {
        this.mSearchResoultBackground = d;
    }

    class ExtendSearchContent extends LinearLayout {
        ExtendSearchContent(Context context) {
            super(context);
        }

        @Override // android.widget.LinearLayout, android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (!isEnabled()) {
                getDrawingRect(SearchView.this.mShadowRect);
                SearchView.this.mShadowDrawable.setBounds(SearchView.this.mShadowRect);
                SearchView.this.mShadowDrawable.draw(canvas);
            }
        }
    }

    private void initRom13Params() {
        this.mSearchViewPaddingTop = dp2px(this.mSearchViewPaddingTop);
        this.mSearchViewPaddingBottom = dp2px(this.mSearchViewPaddingBottom);
        this.mSearchViewPaddingRight = dp2px(this.mSearchViewPaddingRight);
        this.mStorkeWidth = dp2px(this.mStorkeWidth);
        this.mSearchImageMarginEnd = dp2px(this.mSearchImageMarginEnd);
        this.mSearchContentMarginTop = dp2px(this.mSearchContentMarginTop);
        this.mSearchContentMarginBottom = dp2px(this.mSearchContentMarginBottom);
    }

    protected void setSearchViewAnimationEnable(boolean isSearchViewAnimationEnable) {
        this.isSearchViewAnimationEnable = isSearchViewAnimationEnable;
    }

    protected void setCeilingAnimationRuningState(boolean isCellingAnimationRunning) {
        this.isCellingAnimationRunning = isCellingAnimationRunning;
    }

    protected int getCancelButtonWidth() {
        return this.mButtonWidth;
    }

    protected Rect getExtendSearchContentRect() {
        int left = this.mSearchContentMarginLeft;
        int top = this.mSearchContent.getTop();
        int right = this.mSearchContentMarginRight;
        int bottom = this.mSearchContent.getBottom();
        return new Rect(left, top, right, bottom);
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!this.isRom13) {
            if (this.mShowDivider) {
                if (this.mDivider != null && this.mDividerHeight > 0) {
                    this.mDivider.setBounds(0, getHeight() - this.mDividerHeight, getWidth(), getHeight());
                    this.mDivider.draw(canvas);
                    return;
                } else {
                    VLog.e(TAG, "ignore Horizontal Divider divider=" + this.mDivider + " dividerHeight=" + this.mDividerHeight);
                    return;
                }
            }
            return;
        }
        canvas.setNightMode(0);
        this.mPaint.setColor(this.mSearchLineColor);
        canvas.drawLine(this.mLineStartPosition, this.mDrawingY, this.mSearchContentLineEndDrawingX, this.mDrawingY, this.mPaint);
        this.mPaint.setColor(this.mTransparentLineColor);
        canvas.drawLine(this.mSearchContentLineEndDrawingX, this.mDrawingY, this.mCancelButtonLineStartDrawingX, this.mDrawingY, this.mPaint);
        this.mPaint.setColor(this.mCancelLineColor);
        canvas.drawLine(this.mCancelButtonLineStartDrawingX, this.mDrawingY, this.mLineEndPostion, this.mDrawingY, this.mPaint);
    }

    public void showDivider(boolean show) {
        if (show != this.mShowDivider) {
            this.mShowDivider = show;
            invalidate();
        }
        invalidate();
    }

    protected boolean isDividerShow() {
        return this.mShowDivider;
    }

    protected void changeScrollParams(int scrollOffset) {
        if (this.mSearchControl != null) {
            this.mSearchControl.changeScrollOffset(scrollOffset);
        }
    }

    protected void requestDisallowInterceptClickEvent(boolean disallowIntercept) {
        this.mDisallowIntercept = disallowIntercept;
    }

    public void updateStates(int distanceY) {
        if (distanceY < 0 || this.isRom13) {
            return;
        }
        if (distanceY >= this.mMaxDistance) {
            distanceY = this.mMaxDistance;
        }
        int paddingTop = (int) (((this.mMinSearchViewScrollDistance - this.mMaxSearchViewScrollDistance) / this.mMaxDistance) * distanceY);
        setTranslationY(paddingTop);
        if (this.mSearchControl != null) {
            this.mSearchControl.setSearchListPadding(paddingTop);
        }
    }

    private int dp2px(int dp) {
        float density = Resources.getSystem().getDisplayMetrics().density;
        return (int) ((dp * density) + 0.5f);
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

    public void setFontScaleLevel(int limit) {
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mButton, limit);
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mEditText, limit);
    }

    public void setStartAndEndPadding(int start, int end) {
        setPaddingRelative(dp2px(start), getPaddingTop(), dp2px(end), getPaddingBottom());
    }
}
