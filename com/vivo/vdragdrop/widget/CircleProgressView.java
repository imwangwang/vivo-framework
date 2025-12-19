package com.vivo.vdragdrop.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

/* loaded from: classes.dex */
public class CircleProgressView extends View {
    private final float CONSTANT_CIRCLE_DIFF_SCALE;
    private int circleDiff;
    private final Paint circlePaint;
    private int circleRadius;
    private int[] colorArray;
    private int currentValue;
    private int firstColor;
    private final int maxValue;
    private float relativePathBoost;
    private int secondColor;

    public CircleProgressView(Context context) {
        this(context, null);
    }

    public CircleProgressView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CircleProgressView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.circleRadius = (int) TypedValue.applyDimension(1, 180.0f, getResources().getDisplayMetrics());
        this.CONSTANT_CIRCLE_DIFF_SCALE = 4.52f;
        this.circleDiff = (int) (this.circleRadius / 4.52f);
        this.maxValue = 100;
        this.currentValue = 0;
        this.firstColor = -7895161;
        this.secondColor = -7895161;
        this.colorArray = new int[]{Color.parseColor("#27B197"), Color.parseColor("#00A6D5")};
        this.circlePaint = new Paint();
        this.circlePaint.setAntiAlias(true);
        this.circlePaint.setDither(true);
        this.circlePaint.setStrokeWidth(this.circleDiff);
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (View.MeasureSpec.getMode(widthMeasureSpec) == 1073741824) {
            this.circleRadius = View.MeasureSpec.getSize(widthMeasureSpec) / 2;
            this.circleDiff = (int) (this.circleRadius / 4.52f);
            this.circlePaint.setStrokeWidth(this.circleDiff);
        }
        setMeasuredDimension(this.circleRadius * 2, this.circleRadius * 2);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int center = getWidth() / 2;
        this.relativePathBoost = (getWidth() * 1.0f) / 20.0f;
        int innerRadius = this.circleRadius - this.circleDiff;
        drawCircle(canvas, center, innerRadius);
        drawDownloadIcon(canvas, center, innerRadius);
        drawCircleProgress(canvas, center, innerRadius);
    }

    private void drawCircle(Canvas canvas, int center, int radius) {
        this.circlePaint.setColor(this.firstColor);
        this.circlePaint.setAlpha(22);
        this.circlePaint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(center, center, radius - this.circleDiff, this.circlePaint);
    }

    private void drawCircleProgress(Canvas canvas, int center, int radius) {
        RectF oval = new RectF((center - radius) + this.circleDiff, (center - radius) + this.circleDiff, (center + radius) - this.circleDiff, (center + radius) - this.circleDiff);
        this.circlePaint.setAlpha(255);
        this.circlePaint.setColor(this.secondColor);
        this.circlePaint.setStyle(Paint.Style.STROKE);
        this.circlePaint.setStrokeCap(Paint.Cap.ROUND);
        float sweepAngle = (this.currentValue * 360.0f) / 100.0f;
        canvas.drawArc(oval, -90.0f, sweepAngle, false, this.circlePaint);
    }

    private void drawDownloadIcon(Canvas canvas, int center, int radius) {
        this.circlePaint.setColor(this.secondColor);
        this.circlePaint.setStyle(Paint.Style.FILL);
        Path path = new Path();
        path.moveTo(this.relativePathBoost * 11.758f, this.relativePathBoost * 9.882f);
        path.lineTo(this.relativePathBoost * 10.75f, this.relativePathBoost * 10.889f);
        path.lineTo(this.relativePathBoost * 10.75f, this.relativePathBoost * 6.5f);
        path.cubicTo(10.75f * this.relativePathBoost, this.relativePathBoost * 6.334f, this.relativePathBoost * 10.616f, this.relativePathBoost * 6.2f, this.relativePathBoost * 10.45f, this.relativePathBoost * 6.2f);
        path.lineTo(this.relativePathBoost * 9.55f, this.relativePathBoost * 6.2f);
        path.cubicTo(this.relativePathBoost * 9.384f, this.relativePathBoost * 6.2f, this.relativePathBoost * 9.25f, this.relativePathBoost * 6.334f, this.relativePathBoost * 9.25f, this.relativePathBoost * 6.5f);
        path.lineTo(this.relativePathBoost * 9.25f, this.relativePathBoost * 10.889f);
        path.lineTo(this.relativePathBoost * 8.242f, this.relativePathBoost * 9.882f);
        path.cubicTo(this.relativePathBoost * 8.125f, this.relativePathBoost * 9.765f, this.relativePathBoost * 7.935f, this.relativePathBoost * 9.765f, this.relativePathBoost * 7.818f, this.relativePathBoost * 9.882f);
        path.lineTo(this.relativePathBoost * 7.182f, this.relativePathBoost * 10.518f);
        path.cubicTo(this.relativePathBoost * 7.065f, this.relativePathBoost * 10.635f, this.relativePathBoost * 7.065f, this.relativePathBoost * 10.825f, this.relativePathBoost * 7.182f, this.relativePathBoost * 10.942f);
        path.lineTo(this.relativePathBoost * 9.859f, this.relativePathBoost * 13.619f);
        path.cubicTo(this.relativePathBoost * 9.937f, this.relativePathBoost * 13.697f, this.relativePathBoost * 10.063f, this.relativePathBoost * 13.697f, this.relativePathBoost * 10.141f, this.relativePathBoost * 13.619f);
        path.lineTo(this.relativePathBoost * 12.818f, this.relativePathBoost * 10.942f);
        path.cubicTo(this.relativePathBoost * 12.935f, this.relativePathBoost * 10.825f, this.relativePathBoost * 12.935f, this.relativePathBoost * 10.635f, this.relativePathBoost * 12.818f, 10.518f * this.relativePathBoost);
        path.lineTo(this.relativePathBoost * 12.182f, this.relativePathBoost * 9.882f);
        path.cubicTo(this.relativePathBoost * 12.065f, this.relativePathBoost * 9.765f, this.relativePathBoost * 11.875f, this.relativePathBoost * 9.765f, this.relativePathBoost * 11.758f, this.relativePathBoost * 9.882f);
        path.close();
        canvas.drawPath(path, this.circlePaint);
    }

    public void setFirstColor(int color) {
        this.firstColor = color;
        this.circlePaint.setColor(this.firstColor);
        invalidate();
    }

    public void setSecondColor(int color) {
        this.secondColor = color;
        this.circlePaint.setColor(this.secondColor);
        invalidate();
    }

    public void setProgress(int progress) {
        int percent = (progress * 100) / 100;
        if (percent < 0) {
            percent = 0;
        }
        if (percent > 90) {
            percent = 90;
        }
        this.currentValue = percent;
        invalidate();
    }
}
