package com.vivo.common.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.os.Build;
import android.os.SystemProperties;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class SlideDialogLayout extends LinearLayout {
    private static final String TAG = "SlideDialogLayout";
    private final boolean debug;
    private int mCornerRadius;
    private int mHeight;
    private int mMaxHeight;
    private int mMaxWidth;
    private boolean mNeedReDraw;
    private Paint mPaint;
    private Path mPath;
    private Bitmap mSrcBitmap;
    private Canvas mSrcBitmapCanvas;
    private int mWidth;

    public SlideDialogLayout(Context context) {
        this(context, null);
    }

    public SlideDialogLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SlideDialogLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        boolean z = true;
        this.mPaint = new Paint(1);
        this.mPath = new Path();
        if (!SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes") && !Build.TYPE.equals("eng")) {
            z = false;
        }
        this.debug = z;
        this.mCornerRadius = getResources().getDimensionPixelSize(51118953);
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) throws Resources.NotFoundException {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        Configuration configuration = getResources().getConfiguration();
        this.mMaxWidth = (int) updateAvailableWidth();
        int widthmode = View.MeasureSpec.getMode(widthMeasureSpec);
        int widthsize = View.MeasureSpec.getSize(widthMeasureSpec);
        if (this.debug) {
            VLog.d(TAG, "onMeasure mMaxWidth:" + this.mMaxWidth + " mMaxHeight:" + this.mMaxHeight + " dm:" + dm.toString() + " configuration:" + configuration.toString() + "widthmode:" + widthmode + "widthsize:" + widthsize);
        }
        if (widthmode == 1073741824 && widthsize > this.mMaxWidth) {
            widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(this.mMaxWidth, 1073741824);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int maxHeight = this.mContext.getResources().getDimensionPixelSize(51118418);
        if (getMeasuredHeight() > maxHeight) {
            onMeasure(widthMeasureSpec, View.MeasureSpec.makeMeasureSpec(maxHeight, 1073741824));
        }
        if (this.debug) {
            VLog.d(TAG, "onMeasure getMeasuredWidth():" + getMeasuredWidth() + " getMeasuredHeight():" + getMeasuredHeight());
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        drawRoundRect(canvas);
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

    private float updateAvailableWidth() {
        Resources res = getResources();
        float avalableWidth = TypedValue.applyDimension(1, res.getConfiguration().screenWidthDp, res.getDisplayMetrics());
        return Math.min(res.getDisplayMetrics().widthPixels, avalableWidth);
    }
}
