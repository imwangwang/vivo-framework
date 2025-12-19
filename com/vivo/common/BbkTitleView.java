package com.vivo.common;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import android.os.LocaleList;
import android.system.ErrnoException;
import android.system.Os;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import com.vivo.app.VivoBaseActivity;
import com.vivo.common.animation.HoverEffect;
import com.vivo.common.utils.FontSizeLimitUtils;
import com.vivo.common.utils.FontUtils;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.TitleView;
import com.vivo.internal.R;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import vivo.app.nightmode.NightModeController;

/* loaded from: classes.dex */
public class BbkTitleView extends TitleView {
    private static final String DEFAULT_FONT = "DroidSansFallbackBBK";
    private static final String FONT_PATH;
    private static final String HAN_YI_TTF = "system/fonts/vivoSansSCVF.ttf";
    private static final int ICON_LEFT_BUTTON = 2;
    private static final int ICON_RIGHT_BUTTON = 5;
    public static final int LEFT_ICON_FIRST = 12;
    public static final int LEFT_ICON_SEC = 14;
    public static final int LEFT_LABEL_BUTTON = 10;
    public static final int RIGHT_ICON_CONTAINER = 17;
    public static final int RIGHT_ICON_FIRST = 7;
    public static final int RIGHT_ICON_SEC = 9;
    public static final int TITLE_BTN_BACK = 2;
    public static final int TITLE_BTN_CREATE = 3;
    public static final int TITLE_BTN_NEW = 4;
    public static final int TITLE_BTN_NORMAL = 1;
    private final boolean DEBUG;
    private int MAIN_TITLE_OFFSET;
    private int SUB_TITLE_OFFSET;
    private final String TAG;
    private boolean allowActNightMode;
    private boolean allowAppNightMode;
    private int labelButtonTextOffset;
    private int mButtonDefaultFontLevel;
    private int mCurrentUiMode;
    private final int mFirstLevelTitle;
    private int mFirstMainDefaultFontLevel;
    private int mHorizontalLineHeight;
    private boolean mIsDefaultBackImage;
    private boolean mIsFirstLevel;
    private Button mLeftButton;
    private Paint mLinePaint;
    private int mMainDefaultFontLevel;
    private TextView mMainTitleView;
    private int mMaxDistance;
    private float mMaxTitleTextScale;
    private float mMinTitleTextScale;
    private int mOriginAlpha;
    private int mPaintAlpha;
    private Button mRightButton;
    public TextView mRightIconFirst;
    public TextView mRightIconSec;
    private View mRootView;
    private boolean mShowLine;
    private int mSubDefaultFontLevel;
    private TextView mSubTitleView;
    private Rect mTextBounds;
    private View mTitleClickListView;
    private int mVerticalLineColor;
    private float mVerticalLineScale;
    private int mVerticalLineWidth;
    private static final String ELLIPSIZE_NORMAL = "&";
    private static boolean isSupportTextDim = false;
    private static final ConcurrentHashMap<String, Typeface> sTypefacesCache = new ConcurrentHashMap<>();

    static {
        FONT_PATH = Integer.parseInt(Build.VERSION.RELEASE) > 11 ? "/data/vfonts/VivoFont.ttf" : "/data/fonts/VivoFont.ttf";
    }

    public BbkTitleView(Context context) {
        this(context, null);
    }

    public BbkTitleView(Context context, AttributeSet attrs) throws PackageManager.NameNotFoundException, SecurityException {
        ActivityInfo info;
        boolean z;
        super(context, attrs);
        this.TAG = "BbkTitleView";
        this.DEBUG = false;
        this.labelButtonTextOffset = 0;
        this.MAIN_TITLE_OFFSET = -2;
        this.SUB_TITLE_OFFSET = 4;
        this.allowActNightMode = true;
        this.allowAppNightMode = true;
        this.mMaxDistance = 200;
        this.mMinTitleTextScale = 0.67f;
        this.mMaxTitleTextScale = 1.0f;
        this.mCurrentUiMode = -1;
        this.mTextBounds = new Rect();
        this.mVerticalLineScale = 1.0f;
        this.mFirstLevelTitle = dp2px(22.0f);
        this.mShowLine = true;
        this.mIsFirstLevel = false;
        this.mMainDefaultFontLevel = 6;
        this.mFirstMainDefaultFontLevel = 7;
        this.mSubDefaultFontLevel = 6;
        this.mButtonDefaultFontLevel = 6;
        try {
            if (context instanceof Activity) {
                Activity activity = (Activity) context;
                ComponentName componentName = activity.getComponentName();
                info = context.getPackageManager().getActivityInfo(componentName, 128);
            } else {
                ActivityManager am = (ActivityManager) this.mContext.getSystemService("activity");
                List<ActivityManager.RunningTaskInfo> taskInfo = am.getRunningTasks(1);
                ComponentName componentInfo = taskInfo.get(0).topActivity;
                info = context.getPackageManager().getActivityInfo(componentInfo, 128);
            }
            if (info != null && info.metaData != null) {
                this.allowActNightMode = info.metaData.getBoolean("android.vivo_nightmode_support", true);
            }
            ApplicationInfo appinfo = context.getPackageManager().getApplicationInfo(context.getPackageName(), 128);
            if (appinfo != null && appinfo.metaData != null) {
                this.allowAppNightMode = appinfo.metaData.getBoolean("android.vivo_nightmode_support", true);
                if (!this.allowAppNightMode && !NightModeController.getInstance().isForceAppEnabled(context.getPackageName())) {
                    z = false;
                } else {
                    z = true;
                }
                this.allowAppNightMode = z;
            }
            NightModeController.getInstance();
            isSupportTextDim = NightModeController.isSupportTextDim();
        } catch (Exception e) {
        }
        float density = context.getResources().getDisplayMetrics().density;
        if (this.isNotGlobalTheme) {
            this.mCurrentUiMode = getResources().getConfiguration().uiMode & 48;
            this.mVerticalLineColor = this.mContext.getColor(50856366);
            this.mPaintAlpha = Color.alpha(this.mHorizontalLineColor);
            this.mOriginAlpha = this.mPaintAlpha;
            this.mLinePaint = new Paint(1);
            this.mLinePaint.setDither(true);
            this.mVerticalLineWidth = this.mContext.getResources().getDimensionPixelOffset(51119189);
            this.mHorizontalLineHeight = this.mContext.getResources().getDimensionPixelOffset(51119187);
            setWillNotDraw(false);
        }
        this.MAIN_TITLE_OFFSET = (int) Math.floor(this.MAIN_TITLE_OFFSET * density);
        this.SUB_TITLE_OFFSET = (int) Math.floor(this.SUB_TITLE_OFFSET * density);
        this.labelButtonTextOffset = this.mContext.getResources().getDimensionPixelOffset(51118452);
        this.mMaxDistance = dp2px(this.mMaxDistance);
        initDefaultLayout();
        setOnTitleClickListener();
        setFontScaleLevelOfText(true, 0);
        setFontScaleLevelOfText(false, 0);
        if (this.isPad) {
            setHoverEffect(context);
        }
    }

    private boolean isShowLeftView() {
        return (getIconViewById(10) != null && getIconViewById(10).getVisibility() == 0) || (getIconViewById(2) != null && getIconViewById(2).getVisibility() == 0) || ((getIconViewById(12) != null && getIconViewById(12).getVisibility() == 0) || (getIconViewById(14) != null && getIconViewById(14).getVisibility() == 0));
    }

    private void initDefaultLayout() {
        addIconViewWidthId(2);
        addIconViewWidthId(5);
        this.mLeftButton = (Button) getIconViewById(2);
        this.mRightButton = (Button) getIconViewById(5);
        this.mRightButton.setId(5);
        this.mLeftButton.setVisibility(8);
        this.mRightButton.setVisibility(8);
    }

    @Override // com.vivo.common.widget.TitleView
    protected TitleView.ViewProxy initCenterView() {
        this.mCenterView.setOrientation(1);
        LayoutInflater inflater = LayoutInflater.from(this.mContext);
        this.mRootView = inflater.inflate(50528526, (ViewGroup) null);
        this.mMainTitleView = (TextView) this.mRootView.findViewById(51183885);
        if (getContext() != null && isTalkBackEnabled(getContext())) {
            this.mMainTitleView.setClickable(false);
        }
        this.mSubTitleView = (TextView) this.mRootView.findViewById(51183971);
        if (this.mMainTitleView != null) {
            if (this.allowActNightMode && this.allowAppNightMode) {
                if (this.mMainTitleView.getCurrentTextColor() == -16777216) {
                    this.mMainTitleView.setNightMode(isSupportTextDim ? 20 : 10);
                } else {
                    this.mMainTitleView.setNightMode(1);
                }
            }
            if (this.isNotGlobalTheme) {
                this.mMainTitleView.setTypeface(FontUtils.getHanYiTypeface(75, 0, true, true));
            }
        }
        if (this.mSubTitleView != null) {
            if (this.allowActNightMode && this.allowAppNightMode) {
                if (this.mSubTitleView.getCurrentTextColor() == -16777216) {
                    this.mSubTitleView.setNightMode(isSupportTextDim ? 20 : 10);
                } else {
                    this.mSubTitleView.setNightMode(1);
                }
            }
            if (this.isNotGlobalTheme) {
                this.mSubTitleView.setTypeface(FontUtils.getHanYiTypeface(55, 0, true, true));
            }
        }
        this.mCenterView.addView(this.mRootView, new LinearLayout.LayoutParams(-1, -1));
        if (this.mMainTitleView == null) {
            throw new RuntimeException("no find TextView identified : main");
        }
        return new TitleTextProxy();
    }

    @Override // com.vivo.common.widget.TitleView
    protected Button initIconView(int position) {
        Button view = new Button(this.mContext, null, 50397185);
        boolean isMax = FontSizeLimitUtils.isMaxDisplay(this.mContext, this.mButtonDefaultFontLevel);
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, view, isMax ? 5 : this.mButtonDefaultFontLevel);
        if (this.allowActNightMode && this.allowAppNightMode) {
            view.setNightMode(isSupportTextDim ? 20 : 10);
        }
        if (position == 0) {
            view.setGravity(8388627);
        } else {
            view.setGravity(8388629);
        }
        if (this.isNotGlobalTheme) {
            view.setTypeface(FontUtils.getHanYiTypeface(75, 0, true, true));
        } else {
            view.setTypeface(Typeface.create("sans-serif-medium", 0));
        }
        return view;
    }

    @Override // com.vivo.common.widget.TitleView
    protected void updateIconViewGapByUser(TitleView.IconViewInformation info, boolean visible, int position) {
        if (visible && info.self == getIconViewById(10)) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) info.self.getLayoutParams();
            lp.setMarginStart(this.imagePaddingOuter);
            info.self.setLayoutParams(lp);
        }
    }

    public void initRightIconButton() {
        if (getIconViewById(7) == null) {
            addIconViewWidthId(7);
        }
        if (getIconViewById(9) == null) {
            addIconViewWidthId(9);
        }
        this.mRightIconFirst = (TextView) getIconViewById(7);
        this.mRightIconSec = (TextView) getIconViewById(9);
        this.mRightIconFirst.setBackground(null);
        this.mRightIconSec.setBackground(null);
    }

    public void initLeftLabelButton(CharSequence text, int drawableId) {
        if (getIconViewById(10) != null) {
            return;
        }
        addIconViewWidthId(10);
        TextView view = (TextView) getIconViewById(10);
        view.setBackgroundResource(getBtnBgResId(drawableId));
        view.setText(text);
        view.setPaddingRelative(Math.max(0, this.labelButtonTextOffset - this.imagePaddingOuter), 0, 0, 0);
        if (text != null && !text.toString().trim().equals("")) {
            this.isShowLeftIconText = true;
        } else {
            this.isShowLeftIconText = false;
        }
    }

    public void initLeftIconButton() {
        if (getIconViewById(12) == null) {
            addIconViewWidthId(12);
        }
        if (getIconViewById(14) == null) {
            addIconViewWidthId(14);
        }
    }

    public void setMainTitleViewCenter(boolean isCenter) {
        VLog.e("BbkTitleView", "setMainTitleViewCenter:" + isCenter);
        this.isMainTitleViewCenter = isCenter;
        this.isTitleViewCenter = isCenter;
        requestLayout();
    }

    public boolean getMainTitleViewCenter() {
        return this.isMainTitleViewCenter;
    }

    public Button getLeftButton() {
        return this.mLeftButton;
    }

    public Button getRightButton() {
        return this.mRightButton;
    }

    public TextView getCenterView() {
        return this.mMainTitleView;
    }

    public void showLeftButton() {
        setIconViewVisible(2, true);
    }

    public void showRightButton() {
        setIconViewVisible(5, true);
    }

    public void hideLeftButton() {
        setIconViewVisible(2, false);
    }

    public void hideRightButton() {
        setIconViewVisible(5, false);
    }

    public void setIconViewVisible(int id, boolean visible) {
        View view = getIconViewById(id);
        if (view != null) {
            view.setVisibility(visible ? 0 : 8);
        } else {
            VLog.e("BbkTitleView", "setIconViewVisible failed id[" + id + "]");
        }
    }

    public void initLeftButton(CharSequence leftText, int drawableId, View.OnClickListener listener) {
        setButton(2, leftText, drawableId, listener);
    }

    public void initRightButton(CharSequence leftText, int drawableId, View.OnClickListener listener) {
        setButton(5, leftText, drawableId, listener);
    }

    public void setLeftButtonEnable(boolean enable) {
        this.mLeftButton.setEnabled(enable);
    }

    public void setRightButtonEnable(boolean enable) {
        this.mRightButton.setEnabled(enable);
    }

    public void setLeftButtonText(CharSequence text) {
        setIconViewText(2, text);
    }

    public void setRightButtonText(CharSequence text) {
        setIconViewText(5, text);
    }

    public void setCenterText(CharSequence text) {
        CharSequence str = this.mMainTitleView.getText();
        if (str == null || !str.equals(text)) {
            this.mMainTitleView.setText(text);
            adjustLayoutByUser();
        }
    }

    public void setCenterSubText(CharSequence text) {
        CharSequence str = this.mSubTitleView == null ? null : this.mSubTitleView.getText();
        if (this.mSubTitleView != null) {
            if (str == null || !str.equals(text)) {
                this.mSubTitleView.setText(text);
                adjustLayoutByUser();
            }
        }
    }

    public void setIconViewText(int id, CharSequence text) {
        if (!(getIconViewById(id) instanceof TextView)) {
        }
        TextView view = (TextView) getIconViewById(id);
        view.setText(text);
        if ((id & 1) == 0) {
            if (text != null && !text.equals("")) {
                this.isShowLeftIconText = true;
                this.mIsFirstLevel = false;
            } else {
                this.isShowLeftIconText = false;
            }
        }
        if (text == null || text.equals("")) {
            return;
        }
        switch (id) {
            case 10:
                break;
            default:
                view.setBackgroundResource(0);
                break;
        }
    }

    public void setIconViewEnabled(int id, boolean enable) {
        View view = getIconViewById(id);
        if (view != null) {
            view.setEnabled(enable);
        } else {
            VLog.e("BbkTitleView", "setIconViewEnable [" + id + "] failed");
        }
    }

    @Override // com.vivo.common.widget.TitleView
    public void setIconViewDrawableRes(int id, int resId) {
        super.setIconViewDrawableRes(id, getBtnBgResId(resId));
    }

    public void setLeftButtonIcon(int drawableId) {
        this.isShowLeftIconText = false;
        setIconViewDrawableRes(2, drawableId);
    }

    public void setRightButtonIcon(int drawableId) {
        setIconViewDrawableRes(5, drawableId);
    }

    public void setLeftButtonClickListener(View.OnClickListener listener) {
        this.mLeftButton.setOnClickListener(listener);
    }

    public void setRightButtonClickListener(View.OnClickListener listener) {
        this.mRightButton.setOnClickListener(listener);
    }

    public void setIconViewOnClickListner(int id, View.OnClickListener listener) {
        View view = getIconViewById(id);
        if (view != null) {
            view.setOnClickListener(listener);
        } else {
            VLog.w("BbkTitleView", "setIconViewOnClickListener [" + id + "] failed");
        }
    }

    public void setCenterSubViewVisible(boolean visible) {
        if (this.mSubTitleView != null) {
            this.mSubTitleView.setVisibility(visible ? 0 : 8);
        } else {
            VLog.e("BbkTitleView", "setCenterSubViewVisible failed");
        }
    }

    public void setOnTitleClickListener(View.OnClickListener listener) {
        if ((getContext() == null || !isTalkBackEnabled(getContext())) && listener != null) {
            this.mMainTitleView.setOnClickListener(listener);
        }
    }

    public void setOnTitleClickListener(View view) {
        if (getContext() != null && isTalkBackEnabled(getContext())) {
            return;
        }
        this.mTitleClickListView = view;
        if (view != null) {
            this.mMainTitleView.setOnClickListener(new View.OnClickListener() { // from class: com.vivo.common.BbkTitleView.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if ((BbkTitleView.this.mTitleClickListView instanceof ListView) && BbkTitleView.this.mTitleClickListView.getScrollY() == 0) {
                        ListView listView = (ListView) BbkTitleView.this.mTitleClickListView;
                        listView.smoothScrollBy(0, 0);
                        listView.setSelection(0);
                    } else if (BbkTitleView.this.mTitleClickListView instanceof GridView) {
                    }
                }
            });
        }
    }

    public void setOnTitleClickListener() {
        if (getContext() != null && isTalkBackEnabled(getContext())) {
            return;
        }
        this.mMainTitleView.setOnClickListener(new View.OnClickListener() { // from class: com.vivo.common.BbkTitleView.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (BbkTitleView.this.mContext instanceof VivoBaseActivity) {
                    if (BbkTitleView.this.mTitleClickListView != null) {
                        if ((BbkTitleView.this.mTitleClickListView instanceof ListView) && BbkTitleView.this.mTitleClickListView.getScrollY() == 0) {
                            ListView listView = (ListView) BbkTitleView.this.mTitleClickListView;
                            listView.smoothScrollBy(0, 0);
                            listView.setSelection(0);
                            return;
                        }
                        boolean z = BbkTitleView.this.mTitleClickListView instanceof GridView;
                    }
                }
            }
        });
    }

    private void setButton(int id, CharSequence text, int drawableId, View.OnClickListener listener) {
        Button view = (Button) getIconViewById(id);
        if (view == null) {
            return;
        }
        if (this.allowAppNightMode && this.allowActNightMode) {
            view.setNightMode(isSupportTextDim ? 20 : 10);
        }
        if (text == null && drawableId < 1 && listener == null) {
            setIconViewVisible(id, false);
            return;
        }
        if (text == null || text.toString().trim().length() == 0) {
            setIconViewDrawableRes(id, drawableId);
        } else {
            if (this.allowActNightMode && this.allowAppNightMode && view.getCurrentTextColor() != -16777216) {
                view.setNightMode(1);
            }
            setIconViewText(id, text);
        }
        view.setOnClickListener(listener);
        setIconViewVisible(id, true);
    }

    private int getBtnBgResId(int drawableId) {
        TypedArray a = this.mContext.obtainStyledAttributes(null, R.styleable.TitleBtnIcon, 50397191, 0);
        int resultBtnBg = 0;
        if (drawableId >= 1) {
            if (1 == drawableId) {
                resultBtnBg = a.getResourceId(3, 50464525);
            } else if (2 == drawableId) {
                resultBtnBg = a.getResourceId(0, 50464525);
            } else if (3 == drawableId) {
                resultBtnBg = a.getResourceId(1, 50464525);
            } else if (4 == drawableId) {
                resultBtnBg = a.getResourceId(2, 50464525);
            }
        } else {
            resultBtnBg = 50464525;
        }
        if (drawableId >= 16777216) {
            resultBtnBg = drawableId;
        }
        a.recycle();
        return resultBtnBg;
    }

    @Override // com.vivo.common.widget.TitleView, android.widget.RelativeLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (this.mSubTitleView != null && this.mSubTitleView.getVisibility() == 0) {
            if (this.isNotGlobalTheme) {
                if ((!this.mIsFirstLevel && this.isTitleViewCenter) || this.isShowLeftIconText) {
                    this.isTitleCenter = true;
                    this.mMainTitleView.setGravity(81);
                    this.mSubTitleView.setGravity(49);
                } else {
                    this.isTitleCenter = false;
                    this.mMainTitleView.setGravity(80);
                    this.mSubTitleView.setGravity(48);
                }
            } else if (!this.isMainTitleViewCenter && !this.isShowLeftIconText) {
                this.isTitleCenter = false;
                this.mMainTitleView.setGravity(80);
                this.mSubTitleView.setGravity(48);
            } else {
                this.isTitleCenter = true;
                this.mMainTitleView.setGravity(81);
                this.mSubTitleView.setGravity(49);
            }
            this.mMainTitleView.setSingleLine(true);
            this.mMainTitleView.setMaxLines(1);
            this.mMainTitleView.setPadding(this.mMainTitleView.getPaddingLeft(), this.mMainTitleView.getPaddingTop(), this.mMainTitleView.getPaddingRight(), (this.mRootView.getMeasuredHeight() / 2) + this.MAIN_TITLE_OFFSET);
            this.mSubTitleView.setPadding(this.mSubTitleView.getPaddingLeft(), (this.mRootView.getMeasuredHeight() / 2) + this.SUB_TITLE_OFFSET, this.mSubTitleView.getPaddingRight(), this.mSubTitleView.getPaddingBottom());
        } else {
            if (this.isNotGlobalTheme) {
                if ((!this.mIsFirstLevel && this.isTitleViewCenter) || this.isShowLeftIconText) {
                    this.isTitleCenter = true;
                    this.mMainTitleView.setGravity(17);
                } else {
                    this.isTitleCenter = false;
                    this.mMainTitleView.setGravity(16);
                }
            } else if (this.isMainTitleViewCenter || this.isShowLeftIconText) {
                this.isTitleCenter = true;
                this.mMainTitleView.setGravity(17);
            } else if (!this.isShowLeftIconText) {
                this.isTitleCenter = false;
                this.mMainTitleView.setGravity(16);
            }
            this.mMainTitleView.setSingleLine(true);
            this.mMainTitleView.setMaxLines(1);
            this.mMainTitleView.setPadding(this.mMainTitleView.getPaddingLeft(), this.mMainTitleView.getPaddingTop(), this.mMainTitleView.getPaddingRight(), 0);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override // com.vivo.common.widget.TitleView, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.allowAppNightMode && this.allowActNightMode) {
            if (this.mLeftButton.getText() != null && this.mLeftButton.getText().toString().trim().length() != 0 && (this.mLeftButton.getCurrentTextColor() == Color.parseColor("#FF579CF8") || this.mLeftButton.getCurrentTextColor() == Color.parseColor("#4D579CF8"))) {
                this.mLeftButton.setNightMode(0);
            }
            if (this.mRightButton.getText() != null && this.mRightButton.getText().toString().trim().length() != 0 && (this.mRightButton.getCurrentTextColor() == Color.parseColor("#FF579CF8") || this.mRightButton.getCurrentTextColor() == Color.parseColor("#4D579CF8"))) {
                this.mRightButton.setNightMode(0);
            }
        }
        if (this.isNotGlobalTheme) {
            drawTextLine(canvas);
        }
    }

    public void setHighlightColor(int color) {
        if (!this.isNotGlobalTheme || this.mVerticalLineColor == color) {
            return;
        }
        this.mVerticalLineColor = color;
        invalidate();
    }

    public void setHighlightScale(float scale) {
        if (!this.isNotGlobalTheme || scale < 0.0f || scale > 1.0f || this.mVerticalLineScale == scale) {
            return;
        }
        this.mVerticalLineScale = scale;
        invalidate();
    }

    public void setTextLineAlpha(float alpha) {
        int newAlpha;
        if (this.isNotGlobalTheme && alpha >= 0.0f && alpha <= 1.0f && this.mPaintAlpha != (newAlpha = Math.round(this.mOriginAlpha * alpha))) {
            this.mPaintAlpha = newAlpha;
            invalidate();
        }
    }

    public void setTextLineColor(int color) {
        if (!this.isNotGlobalTheme || this.mHorizontalLineColor == color) {
            return;
        }
        this.mHorizontalLineColor = color;
        invalidate();
    }

    public void addContainerView(View view) {
        if (view == null) {
            return;
        }
        if (view.getParent() != null) {
            ViewGroup parent = (ViewGroup) view.getParent();
            parent.removeView(view);
        }
        if (this.allowAppNightMode && this.allowActNightMode) {
            view.setNightMode(isSupportTextDim ? 20 : 10);
        }
        if (getIconViewById(17) == null) {
            addContainerView(17, view);
        }
    }

    public void setTextLineVisibility(boolean visibility) {
        if (!this.isNotGlobalTheme || this.mShowLine == visibility) {
            return;
        }
        this.mShowLine = visibility;
        invalidate();
    }

    @Override // com.vivo.common.widget.TitleView, android.view.View
    protected void onConfigurationChanged(Configuration newConfig) {
        int themeMode;
        super.onConfigurationChanged(newConfig);
        if (this.isNotGlobalTheme && this.mCurrentUiMode != (themeMode = newConfig.uiMode & 48)) {
            this.mCurrentUiMode = themeMode;
            TypedArray typedArray = this.mContext.obtainStyledAttributes(null, R.styleable.TitleView, 50397401, 0);
            this.mHorizontalLineColor = typedArray.getColor(3, 0);
            typedArray.recycle();
            this.mPaintAlpha = Color.alpha(this.mHorizontalLineColor);
            this.mOriginAlpha = this.mPaintAlpha;
        }
    }

    private void drawTextLine(Canvas canvas) {
        int width;
        int height;
        int start;
        int top;
        if ((!this.mIsFirstLevel && !isSimplifiedChinese()) || this.isShowLeftIconText || ((this.mSubTitleView != null && this.mSubTitleView.getVisibility() == 0) || !this.mShowLine)) {
            if (this.isShowLeftIconText && this.mIsFirstLevel) {
                this.mMainTitleView.setTranslationX(0.0f);
                return;
            }
            return;
        }
        if (this.mMainTitleView != null && this.mMainTitleView.getVisibility() == 0 && !TextUtils.isEmpty(this.mMainTitleView.getText())) {
            CharSequence text = this.mMainTitleView.getText();
            this.mMainTitleView.getPaint().getTextBounds(text, 0, text.length(), this.mTextBounds);
            int length = Math.round(this.mMainTitleView.getPaint().measureText(text.toString()));
            if (this.mIsFirstLevel || length <= (this.mMainTitleView.getMeasuredWidth() - this.mMainTitleView.getPaddingLeft()) - this.mMainTitleView.getPaddingRight()) {
                Paint.FontMetrics fontMetrics = this.mMainTitleView.getPaint().getFontMetrics();
                if (this.mIsFirstLevel) {
                    start = this.mMainTitleView.getPaddingStart() + getPaddingStart();
                    width = this.mVerticalLineWidth;
                    int tempHeight = getCurrentLineHeight();
                    height = tempHeight != -1 ? tempHeight : this.mTextBounds.height();
                    this.mLinePaint.setColor(this.mVerticalLineColor);
                    top = ((this.mMainTitleView.getMeasuredHeight() / 2) + this.mCenterView.getPaddingTop()) - (height / 2);
                    int translationX = dp2px(2.0f) + width;
                    if (isRtl()) {
                        start = (getMeasuredWidth() - start) - width;
                        translationX = -translationX;
                    }
                    this.mMainTitleView.setTranslationX(translationX);
                } else {
                    width = this.mTextBounds.width();
                    height = this.mHorizontalLineHeight;
                    this.mLinePaint.setColor(this.mHorizontalLineColor);
                    if (this.isTitleCenter) {
                        start = this.mMainTitleView.getPaddingLeft() == this.mMainTitleView.getPaddingRight() ? ((this.mMainTitleView.getMeasuredWidth() - this.mTextBounds.width()) / 2) + getPaddingLeft() : ((((this.mMainTitleView.getMeasuredWidth() - this.mMainTitleView.getPaddingLeft()) - this.mMainTitleView.getPaddingRight()) - this.mTextBounds.width()) / 2) + this.mMainTitleView.getPaddingLeft() + getPaddingLeft();
                    } else {
                        start = this.mMainTitleView.getPaddingLeft() + getPaddingLeft();
                    }
                    top = (int) ((((this.mMainTitleView.getMeasuredHeight() / 2) + this.mCenterView.getPaddingTop()) + ((fontMetrics.descent - fontMetrics.ascent) / 2.0f)) - fontMetrics.descent);
                    this.mLinePaint.setAlpha(this.mPaintAlpha);
                }
                float distance = (height * (1.0f - this.mVerticalLineScale)) / 2.0f;
                canvas.setNightMode(0);
                canvas.drawRect(start, top + distance, start + width, (top + height) - distance, this.mLinePaint);
            }
        }
    }

    private boolean isRtl() {
        return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == 1;
    }

    private static Typeface getCurrentTypeface(String fontVariationSettings, boolean followSystem) {
        if (followSystem) {
            if (isDefaultFont()) {
                return getTypefaceFromPath(HAN_YI_TTF, fontVariationSettings);
            }
            return Typeface.DEFAULT;
        }
        return getTypefaceFromPath(HAN_YI_TTF, fontVariationSettings);
    }

    private static boolean isDefaultFont() throws ErrnoException {
        try {
            String path = Os.readlink(FONT_PATH);
            return path.contains("DroidSansFallbackBBK");
        } catch (ErrnoException e) {
            return false;
        }
    }

    private static Typeface getTypefaceFromPath(String path, String fontVariationSettings) {
        String key = path + fontVariationSettings;
        if (sTypefacesCache.containsKey(key)) {
            return sTypefacesCache.get(key);
        }
        try {
            Typeface typeface = new Typeface.Builder(path).setFontVariationSettings(fontVariationSettings).build();
            sTypefacesCache.put(key, typeface);
            return typeface;
        } catch (Exception e) {
            return null;
        }
    }

    private int getCurrentLineHeight() {
        LocaleList localeList = this.mContext.getResources().getConfiguration().getLocales();
        if (localeList != null && !localeList.isEmpty()) {
            String language = localeList.get(0).toString();
            if ("en_AU".equals(language) || "en_GB".equals(language) || "en_US".equals(language)) {
                return dp2px(17.3f);
            }
            if ("zh_TW".equals(language) || "zh_HK".equals(language)) {
                return dp2px(20.0f);
            }
            return -1;
        }
        return -1;
    }

    public void setContentDescription(int id, CharSequence contentDescription) {
        View v = getIconViewById(id);
        if (v == null) {
            return;
        }
        v.setContentDescription(contentDescription);
    }

    public void updateStates(int distanceY) {
        if (this.isNotGlobalTheme) {
            return;
        }
        if ((getContext() != null && isTalkBackEnabled(getContext())) || distanceY > this.mMaxDistance || distanceY < 0) {
            return;
        }
        if (TextUtils.getLayoutDirectionFromLocale(this.mContext.getResources().getConfiguration().locale) == 1) {
            this.mMainTitleView.setPivotX(this.mMainTitleView.getMeasuredWidth() - this.mMainTitleView.getPaddingStart());
        } else {
            this.mMainTitleView.setPivotX(this.mMainTitleView.getPaddingStart());
        }
        this.mMainTitleView.setPivotY(this.mMainTitleView.getMeasuredHeight() / 2.0f);
        float textScale = (((this.mMinTitleTextScale - this.mMaxTitleTextScale) / this.mMaxDistance) * distanceY) + this.mMaxTitleTextScale;
        this.mMainTitleView.setScaleX(textScale);
        this.mMainTitleView.setScaleY(textScale);
    }

    public void setMaxDistance(int maxDistance) {
        this.mMaxDistance = dp2px(maxDistance);
    }

    private boolean isTalkBackEnabled(Context context) {
        AccessibilityManager manager = AccessibilityManager.getInstance(context);
        if (!manager.isEnabled()) {
            return false;
        }
        List<AccessibilityServiceInfo> infos = manager.getEnabledAccessibilityServiceList(1);
        for (AccessibilityServiceInfo info : infos) {
            if ("com.google.android.marvin.talkback".equals(info.getResolveInfo().serviceInfo.processName)) {
                return true;
            }
        }
        return false;
    }

    public void enableHover(boolean enable) {
        this.enableHover = enable;
    }

    private void setHoverEffect(Context context) {
        List<View> targets = new ArrayList<>();
        targets.add(this.mLeftIconLayout);
        targets.add(this.mRightIconLayout);
        this.mHoverEffect = new HoverEffect(context, this, targets);
        this.mHoverEffect.setShadowDimension(36, 36);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected boolean dispatchHoverEvent(MotionEvent event) {
        if (this.mHoverEffect != null && this.enableHover && this.isPad) {
            this.mHoverEffect.dispatchHoverEvent(event);
        }
        return super.dispatchHoverEvent(event);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (this.mHoverEffect != null && this.isPad) {
            this.mHoverEffect.destroyEffect();
        }
    }

    @Override // android.view.View
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        if (this.isPad && this.mHoverEffect != null) {
            this.mHoverEffect.onWindowFocusChanged(hasWindowFocus);
        }
    }

    private final class TitleTextProxy extends TitleView.ViewProxy {
        private int maxLettersInWord;

        private TitleTextProxy() {
            super();
            this.maxLettersInWord = 2;
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public int getContentWidth() {
            int mainTitleLen = getViewContentWidth(BbkTitleView.this.mMainTitleView);
            int subTitleLen = getViewContentWidth(BbkTitleView.this.mSubTitleView);
            return Math.max(mainTitleLen, subTitleLen);
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public int getContentMinWidth() {
            int mainMinLen = getViewContentMinWidth(BbkTitleView.this.mMainTitleView);
            int subMinLen = getViewContentMinWidth(BbkTitleView.this.mSubTitleView);
            return Math.max(mainMinLen, subMinLen);
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public void setOffset(int sOff, int eOff) {
            BbkTitleView.this.mMainTitleView.setPaddingRelative(sOff, BbkTitleView.this.mMainTitleView.getPaddingTop(), eOff, BbkTitleView.this.mMainTitleView.getPaddingBottom());
            BbkTitleView.this.mSubTitleView.setPaddingRelative(sOff, BbkTitleView.this.mSubTitleView.getPaddingTop(), eOff, BbkTitleView.this.mSubTitleView.getPaddingBottom());
        }

        private int getViewContentWidth(TextView view) {
            if (view == null || view.getVisibility() != 0 || view.getText() == null) {
                return 0;
            }
            Paint paint = view.getPaint();
            int titleLen = (int) paint.measureText(view.getText().toString());
            return titleLen;
        }

        private int getViewContentMinWidth(TextView view) {
            int needWidth = 0;
            if (view == null || view.getText() == null) {
                return 0;
            }
            TextPaint paint = view.getPaint();
            String str = view.getText().toString();
            for (int i = 1; i <= str.length(); i++) {
                String minStr = str.substring(0, i) + BbkTitleView.ELLIPSIZE_NORMAL;
                needWidth = (int) paint.measureText(minStr);
                if (TextUtils.ellipsize(str, paint, needWidth, TextUtils.TruncateAt.END).length() > 0) {
                    break;
                }
            }
            return (BbkTitleView.this.mTitleProxyPadding * 2) + needWidth;
        }
    }

    public void setTextPaddingOuter(int size) {
        this.textPaddingOuter = size;
    }

    public void setFontScaleLevelOfText(boolean isMainTitle, int limit) {
        if (limit <= 0) {
            if (this.mIsFirstLevel) {
                if (isMainTitle) {
                    FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mMainTitleView, this.mFirstMainDefaultFontLevel);
                    return;
                }
                return;
            } else {
                boolean isMax = FontSizeLimitUtils.isMaxDisplay(this.mContext, this.mMainDefaultFontLevel);
                int tmp_limit = isMax ? 5 : this.mMainDefaultFontLevel;
                if (isMainTitle) {
                    FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mMainTitleView, tmp_limit);
                    return;
                } else {
                    FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mSubTitleView, tmp_limit);
                    return;
                }
            }
        }
        if (isMainTitle) {
            FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mMainTitleView, limit);
        } else {
            FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mSubTitleView, limit);
        }
    }

    public void setFirstTitleLevel(boolean open) {
        this.mIsFirstLevel = open;
        if (this.mIsFirstLevel) {
            this.isShowLeftIconText = false;
            this.mMainTitleView.setTextSize(0, this.mContext.getResources().getDimension(51118449));
        } else {
            this.mMainTitleView.setTextSize(0, this.mContext.getResources().getDimension(51118453));
        }
    }

    public void setTitleLeftDistance(int dpDis) {
        int pxDis = dp2px(dpDis);
        this.textPaddingOuter = Math.max(pxDis, 0);
    }

    public void setImageToScreenDistance(int dpDis) {
        int pxDis = dp2px(dpDis);
        this.imagePaddingOuter = Math.max(pxDis, 0);
    }
}
