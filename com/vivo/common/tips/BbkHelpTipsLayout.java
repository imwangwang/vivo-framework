package com.vivo.common.tips;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.Size;
import android.view.View;
import android.view.ViewGroup;
import com.vivo.internal.R;

/* loaded from: classes.dex */
public class BbkHelpTipsLayout extends ViewGroup {
    private static final String TAG = "BbkHelpTipsLayout";
    private int mArrowHeight;
    private Paint mArrowPaint;
    private Path mArrowPath;
    private float mArrowTopOffset;
    private int mArrowWidth;
    private int mBackgroundColor;
    private Drawable mContentBackground;
    private int mGravity;
    private View mTipsContent;

    public BbkHelpTipsLayout(Context context) {
        this(context, null);
    }

    public BbkHelpTipsLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 50397212);
    }

    public BbkHelpTipsLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public BbkHelpTipsLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.mArrowTopOffset = 0.0f;
        this.mContentBackground = null;
        this.mArrowPaint = new Paint();
        this.mArrowPath = new Path();
        this.mTipsContent = null;
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.BbkHelpTips, defStyleAttr, defStyleRes);
        this.mGravity = a.getInt(0, 48);
        this.mArrowWidth = a.getDimensionPixelSize(2, 0);
        this.mArrowHeight = a.getDimensionPixelSize(1, 0);
        this.mBackgroundColor = a.getColor(3, 0);
        this.mContentBackground = a.getDrawable(4);
        a.recycle();
    }

    public void setContentBackground() {
        this.mTipsContent = getChildAt(0);
        if (this.mTipsContent != null && this.mContentBackground != null) {
            this.mContentBackground.setTint(this.mBackgroundColor);
            this.mTipsContent.setBackground(this.mContentBackground);
        }
    }

    @Override // android.view.View
    public void setBackgroundColor(int color) {
        this.mBackgroundColor = color;
        setContentBackground();
        requestLayout();
    }

    public void setArrowGravity(int gravity) {
        this.mGravity = gravity;
        requestLayout();
    }

    public void setArrowWidth(int width) {
        this.mArrowWidth = width;
        requestLayout();
    }

    public int getArrowWidth() {
        return this.mArrowWidth;
    }

    public void setArrowHeight(int height) {
        this.mArrowHeight = height;
        requestLayout();
    }

    public int getArrowHeight() {
        return this.mArrowHeight;
    }

    public void setArrowOffset(float offset) {
        this.mArrowTopOffset = offset;
        requestLayout();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean b, int left, int top, int right, int bottom) {
        View child = getChildAt(0);
        if (child == null) {
            return;
        }
        int childTop = getPaddingTop();
        int childLeft = getPaddingLeft();
        int childRight = child.getMeasuredWidth() + childLeft;
        int childBottom = child.getMeasuredHeight() + childTop;
        switch (this.mGravity) {
            case 3:
                childLeft += this.mArrowHeight;
                childRight = childLeft + child.getMeasuredWidth();
                break;
            case 48:
                childTop += this.mArrowHeight;
                childBottom = childTop + child.getMeasuredHeight();
                break;
        }
        child.layout(childLeft, childTop, childRight, childBottom);
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        View child = getChildAt(0);
        if (child == null) {
            setMeasuredDimension(0, 0);
            return;
        }
        measureChild(child, widthMeasureSpec, heightMeasureSpec);
        int width = child.getMeasuredWidth();
        int height = child.getMeasuredHeight();
        int childState = combineMeasuredStates(0, child.getMeasuredState());
        int width2 = width + getPaddingLeft() + getPaddingRight();
        int height2 = height + getPaddingTop() + getPaddingBottom();
        switch (this.mGravity) {
            case 3:
            case 5:
                width2 += this.mArrowHeight;
                break;
            case 48:
            case 80:
                height2 += this.mArrowHeight;
                break;
        }
        setMeasuredDimension(resolveSizeAndState(width2, widthMeasureSpec, childState), resolveSizeAndState(height2, heightMeasureSpec, childState));
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        drawArrow(canvas);
    }

    protected void drawArrow(Canvas canvas) {
        this.mArrowPaint.setColor(this.mBackgroundColor);
        this.mArrowPaint.setAntiAlias(true);
        this.mArrowPath.reset();
        View child = getChildAt(0);
        if (child == null) {
            return;
        }
        int width = child.getMeasuredWidth();
        int height = child.getMeasuredHeight();
        PointF topPoint = getArrowTopPoint();
        switch (this.mGravity) {
            case 3:
                this.mArrowPath.moveTo(this.mArrowHeight, topPoint.y - (this.mArrowWidth / 2));
                this.mArrowPath.lineTo(topPoint.x, topPoint.y);
                this.mArrowPath.lineTo(this.mArrowHeight, topPoint.y + (this.mArrowWidth / 2));
                break;
            case 5:
                this.mArrowPath.moveTo(width, topPoint.y - (this.mArrowWidth / 2));
                this.mArrowPath.lineTo(topPoint.x, topPoint.y);
                this.mArrowPath.lineTo(width, topPoint.y + (this.mArrowWidth / 2));
                break;
            case 48:
                this.mArrowPath.moveTo(topPoint.x - (this.mArrowWidth / 2), this.mArrowHeight);
                this.mArrowPath.lineTo(topPoint.x, topPoint.y);
                this.mArrowPath.lineTo(topPoint.x + (this.mArrowWidth / 2), this.mArrowHeight);
                break;
            case 80:
                this.mArrowPath.moveTo(topPoint.x - (this.mArrowWidth / 2), height);
                this.mArrowPath.lineTo(topPoint.x, topPoint.y);
                this.mArrowPath.lineTo(topPoint.x + (this.mArrowWidth / 2), height);
                break;
        }
        canvas.drawPath(this.mArrowPath, this.mArrowPaint);
    }

    public PointF getArrowTopPoint() {
        PointF point = obtainArrowTopPoint();
        return adjustArrowTopPointWithOffset(point);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    protected PointF obtainArrowTopPoint() {
        PointF topPoint = new PointF(0.0f, 0.0f);
        View child = getChildAt(0);
        if (child == null) {
            return topPoint;
        }
        int width = child.getMeasuredWidth();
        int height = child.getMeasuredHeight();
        switch (this.mGravity) {
            case 3:
                topPoint.x = 0.0f;
                topPoint.y = height / 2.0f;
                return topPoint;
            case 5:
                topPoint.x = getMeasuredWidth();
                topPoint.y = height / 2.0f;
                return topPoint;
            case 48:
                topPoint.x = width / 2.0f;
                topPoint.y = 0.0f;
                return topPoint;
            case 80:
                topPoint.x = width / 2.0f;
                topPoint.y = getMeasuredHeight();
                return topPoint;
            default:
                return topPoint;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    protected PointF adjustArrowTopPointWithOffset(PointF point) {
        switch (this.mGravity) {
            case 3:
            case 5:
                point.y += this.mArrowTopOffset;
                return point;
            case 48:
            case 80:
                point.x += this.mArrowTopOffset;
                return point;
            default:
                return point;
        }
    }

    public Size getContentSize() {
        this.mTipsContent = getChildAt(0);
        if (this.mTipsContent != null) {
            this.mTipsContent.measure(this.mTipsContent.getMeasuredWidth(), this.mTipsContent.getMeasuredHeight());
            Size size = new Size(this.mTipsContent.getMeasuredWidth(), this.mTipsContent.getMeasuredHeight());
            return size;
        }
        return null;
    }
}
