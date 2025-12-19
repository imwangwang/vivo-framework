package com.vivo.common;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.FtBuild;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.FtDeviceInfo;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vivo.common.utils.FontSizeLimitUtils;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;
import java.io.File;

/* loaded from: classes.dex */
public class BbkSearchTitleView extends FrameLayout {
    private static final String TAG = "BbkSearchTitleView";
    private boolean isCustomLine;
    private boolean isPad;
    private boolean isRom13;
    private float mCancelButtonLineStartDrawingX;
    private int mCancelLineColor;
    private Context mContext;
    private int mDefaultFontScaleLevel;
    private int mDefaultPadding;
    private View.OnClickListener mDeleteOnClickListener;
    private Drawable mDivider;
    private int mDividerHeight;
    private float mDrawingY;
    private float mFirstLineEndPostion;
    private Button mLeftButton;
    private float mLineEndPostion;
    private float mLineStartPosition;
    private Paint mPaint;
    private RegulaterWatcher mRegulateWatcher;
    private Button mRightButton;
    private float mRomVersion;
    private LinearLayout mSearchBaseLayout;
    private float mSearchContentLineEndDrawingX;
    private Button mSearchDeleteButton;
    private LinearLayout mSearchEditLayout;
    private View.OnClickListener mSearchEditTextOnClickListener;
    private EditText mSearchEditTextView;
    private ImageView mSearchImageView;
    private int mSearchLineColor;
    private View.OnClickListener mSearchTextChanageListener;
    private TextWatcher mSearchTextWatch;
    private float mSecondLineEndPostion;
    private boolean mShowDivider;
    private int mStorkeWidth;
    private float mThirdLineStartPosition;
    private int mTransparentLineColor;
    private View rootView;

    public BbkSearchTitleView(Context context) {
        this(context, null);
    }

    public BbkSearchTitleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mDefaultPadding = 0;
        this.mRegulateWatcher = null;
        this.mDivider = null;
        this.mDividerHeight = 0;
        this.mShowDivider = false;
        this.mPaint = new Paint(1);
        this.mLineStartPosition = -1.0f;
        this.mLineEndPostion = -1.0f;
        this.mFirstLineEndPostion = -1.0f;
        this.mSecondLineEndPostion = -1.0f;
        this.mThirdLineStartPosition = -1.0f;
        this.mSearchContentLineEndDrawingX = -1.0f;
        this.mCancelButtonLineStartDrawingX = -1.0f;
        this.mStorkeWidth = 5;
        this.mDrawingY = -1.0f;
        this.mDefaultFontScaleLevel = 6;
        this.isPad = "tablet".equals(FtDeviceInfo.getDeviceType());
        this.mDeleteOnClickListener = new View.OnClickListener() { // from class: com.vivo.common.BbkSearchTitleView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (BbkSearchTitleView.this.mSearchEditTextView != null) {
                    BbkSearchTitleView.this.mSearchEditTextView.setText("");
                }
            }
        };
        this.mSearchTextWatch = new TextWatcher() { // from class: com.vivo.common.BbkSearchTitleView.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                if (BbkSearchTitleView.this.mSearchEditTextView.getText().length() == 0) {
                    if (BbkSearchTitleView.this.mSearchDeleteButton != null) {
                        BbkSearchTitleView.this.mSearchDeleteButton.setVisibility(8);
                    }
                } else if (BbkSearchTitleView.this.mSearchDeleteButton != null) {
                    BbkSearchTitleView.this.mSearchDeleteButton.setVisibility(0);
                }
                if (BbkSearchTitleView.this.mSearchTextChanageListener != null) {
                    BbkSearchTitleView.this.mSearchTextChanageListener.onClick(BbkSearchTitleView.this.mSearchEditTextView);
                }
            }
        };
        this.mContext = context;
        initViewLayout();
    }

    private void initViewLayout() {
        TypedArray typedArray = this.mContext.obtainStyledAttributes(null, R.styleable.SearchTitleView, 50397364, 51315139);
        setBackground(typedArray.getDrawable(0));
        boolean isGlobalTheme = isGlobalTheme("data/bbkcore/theme/vivo");
        this.mRomVersion = FtBuild.getRomVersion();
        this.isRom13 = !isGlobalTheme;
        if (!this.isRom13) {
            setMinimumHeight((int) typedArray.getDimension(1, 0.0f));
        }
        this.mDefaultPadding = (int) typedArray.getDimension(4, 0.0f);
        LayoutInflater inflate = LayoutInflater.from(this.mContext);
        this.rootView = inflate.inflate(50528487, (ViewGroup) null);
        this.mLeftButton = (Button) this.rootView.findViewById(51183856);
        this.mSearchEditLayout = (LinearLayout) this.rootView.findViewById(51183967);
        if (!this.isRom13) {
            this.mSearchEditLayout.setBackground(typedArray.getDrawable(2));
            this.mSearchEditLayout.setPaddingRelative(0, this.mSearchEditLayout.getPaddingTop(), this.mSearchEditLayout.getPaddingEnd(), this.mSearchEditLayout.getPaddingBottom());
        }
        this.mSearchImageView = (ImageView) this.rootView.findViewById(51183966);
        this.mSearchImageView.setBackground(typedArray.getDrawable(5));
        this.mSearchDeleteButton = (Button) this.rootView.findViewById(51183766);
        this.mSearchDeleteButton.setOnClickListener(this.mDeleteOnClickListener);
        this.mSearchDeleteButton.setBackground(typedArray.getDrawable(3));
        this.mSearchEditTextView = (EditText) this.rootView.findViewById(51183965);
        this.mSearchEditTextView.addTextChangedListener(this.mSearchTextWatch);
        this.mRightButton = (Button) this.rootView.findViewById(51183946);
        this.mRegulateWatcher = new RegulaterWatcher(this.mRightButton, this.mRightButton.getMaxWidth());
        this.mRightButton.addTextChangedListener(this.mRegulateWatcher);
        setFontScaleLevel(this.mDefaultFontScaleLevel);
        addView(this.rootView, new FrameLayout.LayoutParams(-2, -2));
        typedArray.recycle();
        TypedArray dividerArray = this.mContext.obtainStyledAttributes(null, R.styleable.TitleView, 50397401, 0);
        this.mDivider = dividerArray.getDrawable(2);
        this.mDividerHeight = dividerArray.getDimensionPixelOffset(0, 0);
        dividerArray.recycle();
        if (this.isRom13) {
            this.mStorkeWidth = dp2px(this.mStorkeWidth);
            this.mPaint.setStrokeWidth(this.mStorkeWidth);
            this.mPaint.setStyle(Paint.Style.FILL_AND_STROKE);
            this.mSearchLineColor = getResources().getColor(50856265, null);
            this.mCancelLineColor = getResources().getColor(50856264, null);
            this.mTransparentLineColor = getResources().getColor(50856266, null);
            setWillNotDraw(false);
        }
    }

    @Override // android.view.View
    public void setEnabled(boolean enable) {
        this.mSearchEditLayout.setEnabled(enable);
        this.mSearchEditTextView.setEnabled(enable);
        this.mSearchDeleteButton.setEnabled(enable);
        this.mLeftButton.setEnabled(enable);
        this.mRightButton.setEnabled(enable);
        super.setEnabled(enable);
    }

    public Button getSearchDeleteButton() {
        return this.mSearchDeleteButton;
    }

    public EditText getSearchEditTextView() {
        return this.mSearchEditTextView;
    }

    public Button getSearchRightButton() {
        return this.mRightButton;
    }

    public Button getSearchLeftButton() {
        return this.mLeftButton;
    }

    public void setSearchHeadViewBackground(int res) {
        if (this.mSearchBaseLayout != null) {
            this.mSearchBaseLayout.setBackgroundResource(res);
        }
    }

    public void setSearchImageViewBackground(int res) {
        if (this.mSearchImageView != null) {
            this.mSearchImageView.setBackgroundResource(res);
        }
    }

    public void setSearchEditLayoutBackground(int res) {
        if (this.mSearchEditLayout != null) {
            this.mSearchEditLayout.setBackgroundResource(res);
        }
    }

    public void setSearchDeleteButtonBackground(int res) {
        if (this.mSearchDeleteButton != null) {
            this.mSearchDeleteButton.setBackgroundResource(res);
        }
    }

    public void setSearchLeftButtonBackground(int res) {
        if (this.mLeftButton != null) {
            this.mLeftButton.setBackgroundResource(res);
        }
    }

    public void setSearchRightButtonBackground(int res) {
        if (this.mRightButton != null) {
            this.mRightButton.setBackgroundResource(res);
        }
    }

    public void setSearchTextChanageListener(View.OnClickListener listener) {
        this.mSearchTextChanageListener = listener;
    }

    public void setLeftButtonEnable(boolean enable) {
        if (this.mLeftButton != null) {
            this.mLeftButton.setEnabled(enable);
            this.mLeftButton.setVisibility(0);
        }
    }

    public void setRightButtonEnable(boolean enable) {
        if (this.mRightButton != null) {
            this.mRightButton.setEnabled(enable);
            this.mRightButton.setVisibility(0);
        }
    }

    public void setLeftButtonClickListener(View.OnClickListener listener) {
        if (listener != null) {
            this.mLeftButton.setOnClickListener(listener);
        }
    }

    public void setRightButtonClickListener(View.OnClickListener listener) {
        if (listener != null) {
            this.mRightButton.setOnClickListener(listener);
        }
    }

    public void showTitleLeftButton(CharSequence leftText) {
        if (this.mLeftButton != null) {
            LinearLayout.LayoutParams peditLayout = (LinearLayout.LayoutParams) this.mSearchEditLayout.getLayoutParams();
            if (leftText != null) {
                this.mLeftButton.setVisibility(0);
                this.mLeftButton.setText(leftText);
                FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mLeftButton, this.mDefaultFontScaleLevel);
                peditLayout.setMarginStart(0);
                return;
            }
            this.mLeftButton.setVisibility(8);
            peditLayout.setMarginStart(this.mDefaultPadding);
        }
    }

    public void showTitleRightButton(CharSequence rightText) {
        if (this.mRightButton != null) {
            LinearLayout.LayoutParams peditLayout = (LinearLayout.LayoutParams) this.mSearchEditLayout.getLayoutParams();
            if (rightText != null) {
                this.mRightButton.setVisibility(0);
                this.mRightButton.setText(rightText);
                FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mRightButton, this.mDefaultFontScaleLevel);
                peditLayout.setMarginEnd(0);
                return;
            }
            this.mRightButton.setVisibility(8);
            peditLayout.setMarginEnd(this.mDefaultPadding);
        }
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        this.rootView.measure(View.MeasureSpec.makeMeasureSpec(getMeasuredWidth(), 1073741824), View.MeasureSpec.makeMeasureSpec(getMeasuredHeight(), 1073741824));
        this.mRegulateWatcher.adjust();
        this.rootView.measure(View.MeasureSpec.makeMeasureSpec(getMeasuredWidth(), 1073741824), View.MeasureSpec.makeMeasureSpec(getMeasuredHeight(), 1073741824));
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (this.isRom13) {
            initDrawingParams();
        }
    }

    private void initDrawingParams() {
        boolean isRtl = getLayoutDirection() == 1;
        if (!this.isCustomLine) {
            if (this.isPad) {
                LinearLayout linearLayout = this.mSearchEditLayout;
                this.mLineStartPosition = !isRtl ? linearLayout.getLeft() + this.mSearchEditLayout.getPaddingLeft() : linearLayout.getRight() - this.mSearchEditLayout.getPaddingRight();
                LinearLayout linearLayout2 = this.mSearchEditLayout;
                this.mFirstLineEndPostion = !isRtl ? linearLayout2.getRight() - this.mSearchEditLayout.getPaddingRight() : linearLayout2.getLeft() + this.mSearchEditLayout.getPaddingLeft();
                float buttonTextLength = this.mRightButton.getPaint().measureText(this.mRightButton.getText().toString());
                float offsetX_button = (this.mRightButton.getWidth() - buttonTextLength) / 2.0f;
                Button button = this.mRightButton;
                this.mThirdLineStartPosition = !isRtl ? button.getLeft() + offsetX_button : button.getRight() - offsetX_button;
                Button button2 = this.mRightButton;
                this.mLineEndPostion = !isRtl ? button2.getRight() - offsetX_button : button2.getLeft() + offsetX_button;
            } else {
                LinearLayout linearLayout3 = this.mSearchEditLayout;
                this.mLineStartPosition = !isRtl ? linearLayout3.getLeft() : linearLayout3.getRight();
                Button button3 = this.mRightButton;
                this.mLineEndPostion = !isRtl ? button3.getRight() : button3.getLeft();
                LinearLayout linearLayout4 = this.mSearchEditLayout;
                this.mFirstLineEndPostion = !isRtl ? linearLayout4.getRight() : linearLayout4.getLeft();
                Button button4 = this.mRightButton;
                this.mThirdLineStartPosition = !isRtl ? button4.getLeft() : button4.getRight();
            }
        }
        this.mDrawingY = this.mSearchEditLayout.getBottom() + dp2px(3);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!this.isRom13) {
            if (this.mShowDivider) {
                if (this.mDivider != null && this.mDividerHeight > 0) {
                    this.mDivider.setBounds(0, getHeight() - this.mDividerHeight, getWidth(), getHeight());
                    this.mDivider.draw(canvas);
                    return;
                }
                return;
            }
            VLog.e(TAG, "ignore Horizontal Divider divider=" + this.mDivider + " dividerHeight=" + this.mDividerHeight);
            return;
        }
        canvas.setNightMode(0);
        this.mPaint.setColor(this.mSearchLineColor);
        canvas.drawLine(this.mLineStartPosition, this.mDrawingY, this.mFirstLineEndPostion, this.mDrawingY, this.mPaint);
        this.mPaint.setColor(this.mTransparentLineColor);
        canvas.drawLine(this.mFirstLineEndPostion, this.mDrawingY, this.mThirdLineStartPosition, this.mDrawingY, this.mPaint);
        this.mPaint.setColor(this.mCancelLineColor);
        canvas.drawLine(this.mThirdLineStartPosition, this.mDrawingY, this.mLineEndPostion, this.mDrawingY, this.mPaint);
    }

    public void showDivider(boolean show) {
        if (show != this.mShowDivider) {
            this.mShowDivider = show;
            invalidate();
        }
    }

    public void setFirstLineEndPostion(float firstLineEndPostion) {
        this.mFirstLineEndPostion = firstLineEndPostion;
        this.isCustomLine = true;
        invalidate();
    }

    public void setThirdLineStartPositionStartPostion(float thirdLineStartPosition) {
        this.mThirdLineStartPosition = thirdLineStartPosition;
        this.isCustomLine = true;
        invalidate();
    }

    public void setLineStartPosition(float startPosition) {
        this.mLineStartPosition = startPosition;
        this.isCustomLine = true;
        invalidate();
    }

    public void setLineEndPosition(float lineEndPostion) {
        this.mLineEndPostion = lineEndPostion;
        this.isCustomLine = true;
        invalidate();
    }

    private int dp2px(int dp) {
        float density = Resources.getSystem().getDisplayMetrics().density;
        return (int) ((dp * density) + 0.5f);
    }

    class RegulaterWatcher implements TextWatcher {
        private final int FONT_ADJUST_SIZE = 2;
        private int mMaxWidth;
        private float mOriginTextSize;
        private TextView mView;

        RegulaterWatcher(TextView view, int maxWidth) {
            this.mView = null;
            this.mMaxWidth = 0;
            this.mOriginTextSize = 0.0f;
            this.mView = view;
            this.mMaxWidth = maxWidth;
            this.mOriginTextSize = view != null ? view.getTextSize() : 0.0f;
        }

        void adjust() {
            int totalWidth = getWrapWidth(this.mView);
            if (this.mView != null && totalWidth > this.mMaxWidth) {
                this.mView.setTextSize(0, this.mOriginTextSize);
                tryAdjustTextSize(this.mView, totalWidth, this.mMaxWidth);
            }
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable s) {
            adjust();
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        private boolean tryAdjustTextSize(TextView textView, int totalWidth, int availableLength) {
            float adjustSize = TypedValue.applyDimension(1, 2.0f, BbkSearchTitleView.this.mContext.getResources().getDisplayMetrics());
            textView.setTextSize(0, this.mOriginTextSize - adjustSize);
            if (getWrapWidth(textView) > availableLength) {
                textView.setTextSize(0, this.mOriginTextSize);
                return false;
            }
            return true;
        }

        private int getWrapWidth(TextView view) {
            if (view == null) {
                return 0;
            }
            int maxWidth = view.getMaxWidth();
            view.setMaxWidth(Integer.MAX_VALUE);
            view.measure(0, 0);
            view.setMaxWidth(maxWidth);
            return view.getMeasuredWidth();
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

    public void setFontScaleLevel(int limit) {
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mSearchEditTextView, limit);
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mRightButton, limit);
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mLeftButton, limit);
    }

    public void setStartAndEndPadding(int start, int end) {
        setPaddingRelative(dp2px(start), getPaddingTop(), dp2px(end), getPaddingBottom());
    }
}
