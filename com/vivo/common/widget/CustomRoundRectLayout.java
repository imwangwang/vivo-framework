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
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.os.Build;
import android.os.FtBuild;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.FtDeviceInfo;
import android.util.TypedValue;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import com.vivo.common.utils.VLog;
import com.vivo.framework.themeicon.ThemeIconManager;
import com.vivo.internal.R;
import vivo.app.VivoFrameworkFactory;
import vivo.app.themeicon.AbsThemeIconManager;

/* loaded from: classes.dex */
public class CustomRoundRectLayout extends LinearLayout {
    private static final int CUR_ENTER_SPLIT_MODE = 1;
    private static final int CUR_EXIT_SPLIT_MODE = 0;
    private static final String SPLIT_PANEL_MODE_CHANGE_URI = "in_multi_window";
    private static final String TAG = "CustomRoundRectLayout";
    private static final boolean isOS4_0;
    private static final boolean isRom13 = true;
    private static final String mDevice = FtDeviceInfo.getDeviceType();
    private final boolean debug;
    private boolean hasMarginChanged;
    private boolean isConfigchanged;
    private int mCornerRadius;
    private int mDefaultCorner;
    private Display mDisplay;
    private int mFillletLevel;
    private int mHeight;
    private int mMaxHeight;
    private int mMaxWidth;
    private boolean mNeedReDraw;
    private Paint mPaint;
    private Path mPath;
    private Bitmap mSrcBitmap;
    private Canvas mSrcBitmapCanvas;
    private AbsThemeIconManager mThemeIconManager;
    private int mWidth;
    private int mpadding;

    static {
        isOS4_0 = FtBuild.getRomVersion() >= 14.0f;
    }

    public CustomRoundRectLayout(Context context) {
        this(context, null);
    }

    public CustomRoundRectLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CustomRoundRectLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public CustomRoundRectLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.mPaint = new Paint(1);
        this.mPath = new Path();
        this.mDisplay = null;
        this.mpadding = 0;
        this.debug = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes") || Build.TYPE.equals("eng");
        this.isConfigchanged = false;
        this.hasMarginChanged = false;
        this.mFillletLevel = -1;
        this.mThemeIconManager = null;
        context.obtainStyledAttributes(attrs, R.styleable.VivoDialog, defStyleAttr, defStyleRes);
        this.mCornerRadius = getResources().getDimensionPixelSize(51118953);
        try {
            this.mDisplay = context.getDisplay();
        } catch (Exception e) {
            VLog.d(TAG, "con't get display from context");
        }
        initThemeIconManager();
        if (isOS4_0) {
            initGlobalRoundedCorner();
            if ("tablet".equals(mDevice) || ("flip".equals(mDevice) && this.mDisplay != null && this.mDisplay.getDisplayId() == 1)) {
                this.mpadding = 0;
            } else {
                this.mpadding = getResources().getDimensionPixelSize(51118579);
            }
        } else {
            initCornerRadius();
        }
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
                    resetMarginforDensityChanged();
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
        if ("flip".equals(mDevice) && this.mDisplay != null && this.mDisplay.getDisplayId() == 1) {
            int mFlipMaxHeight = getResources().getDimensionPixelSize(51118563);
            if (getMeasuredHeight() > mFlipMaxHeight) {
                int heightMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(mFlipMaxHeight, 1073741824);
                super.onMeasure(widthMeasureSpec, heightMeasureSpec2);
            }
        } else if (getMeasuredHeight() > this.mMaxHeight) {
            if ("tablet".equals(mDevice) && !isMultOrFreeFormMode()) {
                int heightMeasureSpec3 = View.MeasureSpec.makeMeasureSpec(this.mMaxHeight, 1073741824);
                super.onMeasure(widthMeasureSpec, heightMeasureSpec3);
            } else if (getResources().getConfiguration().orientation == 1 && !isMultOrFreeFormMode()) {
                int heightMeasureSpec4 = View.MeasureSpec.makeMeasureSpec(this.mMaxHeight, 1073741824);
                super.onMeasure(widthMeasureSpec, heightMeasureSpec4);
            }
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

    @Override // android.view.ViewGroup, android.view.View
    public void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
    }

    public void initRoundRect() {
        setOutlineProvider(new ViewOutlineProvider() { // from class: com.vivo.common.widget.CustomRoundRectLayout.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), CustomRoundRectLayout.this.mCornerRadius);
            }
        });
        setClipToOutline(true);
    }

    private void drawRoundRect(Canvas canvas) {
        this.mNeedReDraw = false;
        if (this.mWidth != getWidth() || this.mHeight != getHeight()) {
            this.mWidth = getWidth();
            this.mHeight = getHeight();
            this.mNeedReDraw = true;
        }
        if (this.mWidth == 0 || this.mHeight == 0) {
            return;
        }
        this.mPath.reset();
        makeSrcBitmap();
        if (this.mSrcBitmap == null) {
            return;
        }
        this.mPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        canvas.drawBitmap(this.mSrcBitmap, 0.0f, 0.0f, this.mPaint);
        this.mPaint.setXfermode(null);
    }

    public void makeSrcBitmap() {
        if (this.mSrcBitmap == null || this.mNeedReDraw) {
            this.mSrcBitmap = Bitmap.createBitmap(this.mWidth, this.mHeight, Bitmap.Config.ALPHA_8);
        }
        if (this.mSrcBitmapCanvas == null || this.mNeedReDraw) {
            this.mSrcBitmapCanvas = new Canvas(this.mSrcBitmap);
        }
        this.mPath.addRoundRect(new RectF(0.0f, 0.0f, this.mWidth, this.mHeight), this.mCornerRadius, this.mCornerRadius, Path.Direction.CW);
        this.mSrcBitmapCanvas.drawPath(this.mPath, this.mPaint);
    }

    private void initThemeIconManager() {
        VivoFrameworkFactory vivoFrameworkFactory = VivoFrameworkFactory.getFrameworkFactoryImpl();
        if (vivoFrameworkFactory != null) {
            this.mThemeIconManager = vivoFrameworkFactory.getThemeIconManager();
        }
        if (isFosNightMode() && this.mThemeIconManager != null && this.mThemeIconManager.isEnableSystemColorMode()) {
            int[] colorWheel = this.mThemeIconManager.getSystemColorWheelIntArray();
            setBackgroundColor(colorWheel[5]);
        }
    }

    private void initCornerRadius() {
        if (this.mThemeIconManager != null) {
            this.mFillletLevel = this.mThemeIconManager.getSystemFilletLevel();
        }
        switch (this.mFillletLevel) {
            case 0:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118558);
                break;
            case 1:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118559);
                break;
            case 2:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118560);
                break;
            case 3:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118561);
                break;
            default:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118557);
                break;
        }
    }

    private void initGlobalRoundedCorner() {
        ThemeIconManager mInstance = ThemeIconManager.getInstance();
        int mFilletLevel = mInstance.getSystemFilletLevel();
        this.mDefaultCorner = getGlobalRoundedCornerSize(mFilletLevel);
        this.mCornerRadius = this.mDefaultCorner;
    }

    private int getGlobalRoundedCornerSize(int level) {
        switch (level) {
            case 0:
                return getResources().getDimensionPixelSize(51118955);
            case 1:
            default:
                return getResources().getDimensionPixelSize(51118954);
            case 2:
                return getResources().getDimensionPixelSize(51118956);
            case 3:
                return getResources().getDimensionPixelSize(51118957);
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
                lp.gravity = 0;
                setLayoutParams(lp);
            }
        }
    }

    private float updateAvailableWidth() {
        Resources res = getResources();
        float avalableWidth = TypedValue.applyDimension(1, res.getConfiguration().screenWidthDp, res.getDisplayMetrics());
        if (isOS4_0) {
            avalableWidth -= this.mpadding * 2;
        }
        return Math.min(res.getDisplayMetrics().widthPixels, avalableWidth);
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

    private boolean isFosNightMode() {
        boolean nightmode = Settings.System.getInt(getContext().getContentResolver(), "vivo_nightmode_used", 0) == 1;
        return nightmode;
    }
}
