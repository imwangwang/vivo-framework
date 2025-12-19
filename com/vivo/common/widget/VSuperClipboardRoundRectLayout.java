package com.vivo.common.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import com.vivo.common.utils.VLog;
import com.vivo.framework.themeicon.ThemeIconManager;

/* loaded from: classes.dex */
public class VSuperClipboardRoundRectLayout extends LinearLayout {
    private static final int CUR_ENTER_SPLIT_MODE = 1;
    private static final int CUR_EXIT_SPLIT_MODE = 0;
    private static final String SPLIT_PANEL_MODE_CHANGE_URI = "in_multi_window";
    private static final String TAG = "CustomRoundRectLayout";
    private static final boolean isRom13 = true;
    private final boolean debug;
    private int mCornerRadius;
    private int mDefaultCorner;
    private int mFillletLevel;
    private int mHeight;
    private int mMaxHeight;
    private int mMaxWidth;
    private boolean mNeedReDraw;
    private Paint mPaint;
    private Path mPath;
    private Bitmap mSrcBitmap;
    private Canvas mSrcBitmapCanvas;
    private ThemeIconManager mThemeIconManager;
    private int mWidth;

    public VSuperClipboardRoundRectLayout(Context context) {
        this(context, null);
    }

    public VSuperClipboardRoundRectLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VSuperClipboardRoundRectLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public VSuperClipboardRoundRectLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) throws Resources.NotFoundException {
        super(context, attrs, defStyleAttr, defStyleRes);
        boolean z = true;
        this.mPaint = new Paint(1);
        this.mPath = new Path();
        if (!SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes") && !Build.TYPE.equals("eng")) {
            z = false;
        }
        this.debug = z;
        this.mFillletLevel = -1;
        initCornerRadius();
        initRoundRect();
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        Configuration configuration = getResources().getConfiguration();
        this.mMaxWidth = (int) updateAvailableWidth();
        Display dp = getDisplay();
        if (dp == null) {
            this.mMaxHeight = (int) ((dm.heightPixels * 2) / 3.0f);
        } else {
            Point p = new Point();
            dp.getRealSize(p);
            this.mMaxHeight = (int) ((p.y * 2) / 3.0f);
        }
        ViewGroup.LayoutParams layoutParams = getLayoutParams();
        if (this.debug) {
            VLog.d(TAG, "onMeasure mMaxWidth:" + this.mMaxWidth + " mMaxHeight:" + this.mMaxHeight + " dm:" + dm.toString() + " configuration:" + configuration.toString());
        }
        if (layoutParams instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) getLayoutParams();
            int widthmode = View.MeasureSpec.getMode(widthMeasureSpec);
            int widthsize = View.MeasureSpec.getSize(widthMeasureSpec);
            if (this.debug) {
                VLog.d(TAG, "onMeasure widthmode:" + widthmode + "widthsize:" + widthsize + " leftMargin: " + lp.leftMargin + " rightMargin:" + lp.rightMargin);
            }
            if (widthmode == 1073741824 && widthsize > this.mMaxWidth) {
                widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(this.mMaxWidth, 1073741824);
            }
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (getMeasuredHeight() > this.mMaxHeight && getResources().getConfiguration().orientation == 1 && !isInMultiWindow()) {
            int heightMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(this.mMaxHeight, 1073741824);
            super.onMeasure(widthMeasureSpec, heightMeasureSpec2);
        }
        if (this.debug) {
            VLog.d(TAG, "onMeasure getMeasuredWidth():" + getMeasuredWidth() + " getMeasuredHeight():" + getMeasuredHeight());
        }
    }

    private boolean isInMultiWindow() {
        try {
            boolean isMultiWindow = Settings.System.getInt(this.mContext.getContentResolver(), "in_multi_window", 0) == 1;
            return isMultiWindow;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isFosNightMode(Context context) {
        int mode = context.getResources().getConfiguration().uiMode & 48;
        return mode == 32;
    }

    public void initRoundRect() throws Resources.NotFoundException {
        setBackgroundDrawableInternal();
        setOutlineProvider(new ViewOutlineProvider() { // from class: com.vivo.common.widget.VSuperClipboardRoundRectLayout.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), VSuperClipboardRoundRectLayout.this.mCornerRadius);
            }
        });
        setClipToOutline(true);
    }

    private void initCornerRadius() {
        this.mThemeIconManager = ThemeIconManager.getInstance();
        if (this.mThemeIconManager != null) {
            this.mFillletLevel = this.mThemeIconManager.getSystemFilletLevel();
        }
        switch (this.mFillletLevel) {
            case 0:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118503);
                break;
            case 1:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118504);
                break;
            case 2:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118505);
                break;
            case 3:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118506);
                break;
            default:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118508);
                break;
        }
    }

    public void setBackgroundDrawableInternal() throws Resources.NotFoundException {
        Context context = getContext();
        if (isFosNightMode(context)) {
            Drawable drawable = context.getResources().getDrawable(50464637, null);
            this.mThemeIconManager = ThemeIconManager.getInstance();
            if (this.mThemeIconManager != null) {
                int filletLevel = this.mThemeIconManager.getSystemFilletLevel();
                switch (filletLevel) {
                    case 0:
                        drawable = context.getResources().getDrawable(50464638, null);
                        break;
                    case 1:
                        drawable = context.getResources().getDrawable(50464639, null);
                        break;
                    case 2:
                        drawable = context.getResources().getDrawable(50464640, null);
                        break;
                    case 3:
                        drawable = context.getResources().getDrawable(50464641, null);
                        break;
                }
            }
            if (drawable != null) {
                setBackgroundDrawable(drawable);
            }
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        resetMarginforDensityChanged();
    }

    private void resetMarginforDensityChanged() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        getResources().getConfiguration();
        this.mMaxWidth = (int) updateAvailableWidth();
        ViewGroup.LayoutParams layoutParams = getLayoutParams();
        if (layoutParams != null && (layoutParams instanceof FrameLayout.LayoutParams)) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) getLayoutParams();
            if (this.debug) {
                VLog.d(TAG, "onMeasure mMaxWidth:" + this.mMaxWidth + "lp.width:" + lp.width + " leftMargin: " + lp.leftMargin + " rightMargin:" + lp.rightMargin);
            }
            if (lp.width >= 0 && lp.width + lp.leftMargin + lp.rightMargin > this.mMaxWidth) {
                if (lp.width > this.mMaxWidth) {
                    lp.rightMargin = 0;
                    lp.leftMargin = 0;
                } else if (lp.width <= this.mMaxWidth) {
                    int temp = (this.mMaxWidth - lp.width) / 2;
                    setElevation((((dm.density * 12.0f) + 0.5f) * temp) / lp.leftMargin);
                    lp.rightMargin = temp;
                    lp.leftMargin = temp;
                }
                if (lp.leftMargin == 0) {
                    setElevation(0.0f);
                }
                lp.gravity = 0;
                setLayoutParams(lp);
            }
        }
    }

    private float updateAvailableWidth() {
        Resources res = getResources();
        float avalableWidth = TypedValue.applyDimension(1, res.getConfiguration().screenWidthDp, res.getDisplayMetrics());
        return Math.min(res.getDisplayMetrics().widthPixels, avalableWidth);
    }
}
