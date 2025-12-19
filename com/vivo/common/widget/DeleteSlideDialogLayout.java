package com.vivo.common.widget;

import android.R;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/* loaded from: classes.dex */
public class DeleteSlideDialogLayout extends LinearLayout {
    private int mCornerRadius;
    private int mHeight;
    private TextView mMessageView;
    private boolean mNeedReDraw;
    private Paint mPaint;
    private Path mPath;
    private Bitmap mSrcBitmap;
    private Canvas mSrcBitmapCanvas;
    private TextView mTitleView;
    private int mWidth;

    public DeleteSlideDialogLayout(Context context) {
        this(context, null);
    }

    public DeleteSlideDialogLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public DeleteSlideDialogLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mPaint = new Paint(1);
        this.mPath = new Path();
        this.mCornerRadius = getResources().getDimensionPixelSize(51118953);
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) throws Resources.NotFoundException {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        this.mTitleView = (TextView) findViewById(R.id.alertTitle);
        this.mMessageView = (TextView) findViewById(R.id.message);
        if ((this.mTitleView != null && this.mTitleView.getLineCount() >= 2) || (this.mMessageView != null && this.mMessageView.getLineCount() >= 2)) {
            if (this.mTitleView != null) {
                this.mTitleView.setGravity(8388627);
            }
            if (this.mMessageView != null) {
                this.mMessageView.setGravity(8388627);
            }
        } else {
            if (this.mTitleView != null) {
                this.mTitleView.setGravity(17);
            }
            if (this.mMessageView != null) {
                this.mMessageView.setGravity(17);
            }
        }
        int maxHeight = this.mContext.getResources().getDimensionPixelSize(51118418);
        if (getMeasuredHeight() > maxHeight) {
            onMeasure(widthMeasureSpec, View.MeasureSpec.makeMeasureSpec(maxHeight, 1073741824));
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
}
