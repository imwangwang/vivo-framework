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
import android.os.Build;
import android.os.SystemProperties;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.FtDeviceInfo;
import android.util.TypedValue;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.IVigourTierConfig;
import android.widget.LinearLayout;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;

/* loaded from: classes.dex */
public class VivoAlertDialogLayout extends LinearLayout {
    private static final int CUR_ENTER_SPLIT_MODE = 1;
    private static final int CUR_EXIT_SPLIT_MODE = 0;
    private static final String SPLIT_PANEL_MODE_CHANGE_URI = "in_multi_window";
    private static final String TAG = "VivoAlertDialogLayout";
    private static final String mDevice = FtDeviceInfo.getDeviceType();
    private final boolean debug;
    private boolean hasMarginChanged;
    private boolean isConfigchanged;
    private int mCornerRadius;
    private int mDefaultCorner;
    private Display mDisplay;
    private int mHeight;
    private int mMaxHeight;
    private int mMaxWidth;
    private boolean mNeedReDraw;
    private Paint mPaint;
    private Path mPath;
    private Bitmap mSrcBitmap;
    private Canvas mSrcBitmapCanvas;
    private int mWidth;
    private int mpadding;

    public VivoAlertDialogLayout(Context context) {
        this(context, null);
    }

    public VivoAlertDialogLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VivoAlertDialogLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public VivoAlertDialogLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        boolean z = true;
        this.mPaint = new Paint(1);
        this.mPath = new Path();
        this.mDisplay = null;
        this.mpadding = 0;
        if (!SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes") && !Build.TYPE.equals("eng")) {
            z = false;
        }
        this.debug = z;
        this.isConfigchanged = false;
        this.hasMarginChanged = false;
        context.obtainStyledAttributes(attrs, R.styleable.VivoDialog, defStyleAttr, defStyleRes);
        this.mCornerRadius = getResources().getDimensionPixelSize(51118953);
        try {
            this.mDisplay = context.getDisplay();
        } catch (Exception e) {
            VLog.d(TAG, "con't get display from context");
        }
        this.mpadding = getResources().getDimensionPixelSize(51118579);
        initRoundRect();
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) throws Resources.NotFoundException {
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
            if (widthmode == 1073741824) {
                if (widthsize > this.mMaxWidth) {
                    widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(this.mMaxWidth, 1073741824);
                } else if (this.hasMarginChanged && this.isConfigchanged) {
                    int normalMargin = getResources().getDimensionPixelSize(51118473);
                    int tempMargin = Math.min((this.mMaxWidth - lp.width) / 2, normalMargin);
                    lp.rightMargin = tempMargin;
                    lp.leftMargin = tempMargin;
                    setElevation((((dm.density * 12.0f) + 0.5f) * tempMargin) / normalMargin);
                    setLayoutParams(lp);
                    this.isConfigchanged = false;
                }
            }
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (getMeasuredHeight() > this.mMaxHeight) {
            if ("tablet".equals(mDevice) && !isMultOrFreeFormMode()) {
                int heightMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(this.mMaxHeight, 1073741824);
                super.onMeasure(widthMeasureSpec, heightMeasureSpec2);
            } else if (getResources().getConfiguration().orientation == 1 && !isMultOrFreeFormMode()) {
                int heightMeasureSpec3 = View.MeasureSpec.makeMeasureSpec(this.mMaxHeight, 1073741824);
                super.onMeasure(widthMeasureSpec, heightMeasureSpec3);
            }
        }
        if (this.debug) {
            VLog.d(TAG, "onMeasure getMeasuredWidth():" + getMeasuredWidth() + " getMeasuredHeight():" + getMeasuredHeight());
        }
    }

    public void initRoundRect() {
        if (IVigourTierConfig.S_FOS) {
            setOutlineProvider(new ViewOutlineProvider() { // from class: com.vivo.common.widget.VivoAlertDialogLayout.1
                @Override // android.view.ViewOutlineProvider
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), VivoAlertDialogLayout.this.mCornerRadius);
                }
            });
            setClipToOutline(true);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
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
                this.hasMarginChanged = true;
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
                lp.gravity = 1;
                setLayoutParams(lp);
            }
        }
    }

    private float updateAvailableWidth() {
        Resources res = getResources();
        float avalableWidth = TypedValue.applyDimension(1, res.getConfiguration().screenWidthDp, res.getDisplayMetrics());
        return Math.min(res.getDisplayMetrics().widthPixels, avalableWidth - (this.mpadding * 2));
    }

    private boolean isMultOrFreeFormMode() {
        int mode = getContext().getResources().getConfiguration().windowConfiguration.getWindowingMode();
        if (mode == 6 || mode == 5) {
            if (this.debug) {
                VLog.d(TAG, "isMultOrFreeFormMode mode:" + mode);
                return true;
            }
            return true;
        }
        if (this.debug) {
            VLog.d(TAG, "isMultOrFreeFormMode false");
            return false;
        }
        return false;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        this.isConfigchanged = true;
    }
}
