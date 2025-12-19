package com.vivo.vdragdrop;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import com.vivo.vdragdrop.util.ScreenUtils;

/* loaded from: classes.dex */
public class ShadowDrawableUtil extends Drawable {
    private int[] mBgColor;
    private Paint mBgPaint;
    private Paint mBgPartPaint;
    private Paint mPaint;
    private RectF mRect;
    private Paint mShadowPaint;
    private int mShadowRadius;
    private int mShape;
    private int mShapeRadius;
    private TypeEnum type;
    private static int SHAPE_ROUND = 1;
    private static int SHAPE_CIRCLE = 2;
    private static int SHAPE_ROUND_PART = 3;

    public enum TypeEnum {
        All,
        LEFT,
        TOP,
        RIGHT,
        BOTTOM,
        HORIZONTAL,
        VERTICAL;

        @Override // java.lang.Comparable
        public /* bridge */ /* synthetic */ int compareTo(Object obj) {
            return super.compareTo((TypeEnum) obj);
        }
    }

    private ShadowDrawableUtil(int shape, TypeEnum type, int[] bgColor, int shapeRadius, int shadowColor, int shadowRadius) {
        this.mShape = shape;
        this.type = type;
        this.mBgColor = bgColor;
        this.mShapeRadius = shapeRadius;
        this.mShadowRadius = shadowRadius;
        this.mShadowPaint = new Paint();
        this.mShadowPaint.setAntiAlias(true);
        this.mShadowPaint.setShadowLayer(shadowRadius, 0.0f, 0.0f, shadowColor);
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
        this.mBgPaint = new Paint();
        this.mBgPaint.setAntiAlias(true);
        this.mBgPartPaint = new Paint();
        this.mBgPartPaint.setAntiAlias(true);
    }

    @Override // android.graphics.drawable.Drawable
    public void setBounds(int left, int top, int right, int bottom) {
        super.setBounds(left, top, right, bottom);
        switch (this.type) {
            case All:
                left += this.mShadowRadius;
                top += this.mShadowRadius;
                right -= this.mShadowRadius;
                bottom -= this.mShadowRadius;
                break;
            case TOP:
                top += this.mShadowRadius;
                break;
            case BOTTOM:
                bottom -= this.mShadowRadius;
                break;
            case VERTICAL:
                top += this.mShadowRadius;
                bottom -= this.mShadowRadius;
                break;
            case HORIZONTAL:
                left += this.mShadowRadius;
                right -= this.mShadowRadius;
                break;
            case LEFT:
                left += this.mShadowRadius;
                break;
            case RIGHT:
                right -= this.mShadowRadius;
                break;
        }
        this.mRect = new RectF(left, top, right, bottom);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        if (this.mBgColor != null) {
            if (this.mBgColor.length == 1) {
                this.mBgPaint.setColor(this.mBgColor[0]);
                this.mShadowPaint.setColor(this.mBgColor[0]);
                this.mBgPartPaint.setColor(this.mBgColor[0]);
            } else {
                this.mBgPaint.setShader(new LinearGradient(this.mRect.left, this.mRect.height() / 2.0f, this.mRect.right, this.mRect.height() / 2.0f, this.mBgColor, (float[]) null, Shader.TileMode.CLAMP));
            }
        }
        RectF rect = new RectF();
        RectF rect1 = new RectF();
        switch (this.type) {
            case All:
                rect.left = 0.0f;
                rect.right = 0.0f;
                rect.top = 0.0f;
                rect.bottom = 0.0f;
                break;
            case TOP:
                rect.left = this.mRect.left;
                rect.right = this.mRect.right;
                rect.top = this.mRect.height() / 2.0f;
                rect.bottom = this.mRect.bottom + this.mShadowRadius;
                rect1.left = this.mRect.left;
                rect1.right = this.mRect.right;
                rect1.top = this.mRect.height() / 2.0f;
                rect1.bottom = this.mRect.bottom;
                break;
            case BOTTOM:
                rect.left = this.mRect.left;
                rect.right = this.mRect.right;
                rect.top = this.mRect.top - this.mShadowRadius;
                rect.bottom = this.mRect.height() / 2.0f;
                rect1.left = this.mRect.left;
                rect1.right = this.mRect.right;
                rect1.top = this.mRect.top;
                rect1.bottom = this.mRect.height() / 2.0f;
                break;
            case LEFT:
                rect.left = this.mRect.width() / 2.0f;
                rect.right = this.mRect.right + this.mShadowRadius;
                rect.top = this.mRect.top;
                rect.bottom = this.mRect.bottom;
                rect1.left = this.mRect.width() / 2.0f;
                rect1.right = this.mRect.right;
                rect1.top = this.mRect.top;
                rect1.bottom = this.mRect.bottom;
                break;
            case RIGHT:
                rect.left = this.mRect.left - this.mShadowRadius;
                rect.right = this.mRect.width() / 2.0f;
                rect.top = this.mRect.top;
                rect.bottom = this.mRect.bottom;
                rect1.left = this.mRect.left;
                rect1.right = this.mRect.width() / 2.0f;
                rect1.top = this.mRect.top;
                rect1.bottom = this.mRect.bottom;
                break;
        }
        if (this.mShape == SHAPE_ROUND) {
            canvas.drawRoundRect(this.mRect, this.mShapeRadius, this.mShapeRadius, this.mShadowPaint);
            canvas.drawRect(rect, this.mPaint);
            canvas.drawRoundRect(this.mRect, this.mShapeRadius, this.mShapeRadius, this.mBgPaint);
        } else {
            if (this.mShape == SHAPE_ROUND_PART) {
                canvas.drawRoundRect(this.mRect, this.mShapeRadius, this.mShapeRadius, this.mShadowPaint);
                canvas.drawRect(rect, this.mPaint);
                canvas.drawRoundRect(this.mRect, this.mShapeRadius, this.mShapeRadius, this.mBgPaint);
                canvas.drawRect(rect1, this.mBgPartPaint);
                return;
            }
            canvas.drawCircle(this.mRect.centerX(), this.mRect.centerY(), Math.min(this.mRect.width(), this.mRect.height()) / 2.0f, this.mShadowPaint);
            canvas.drawRect(rect, this.mPaint);
            canvas.drawCircle(this.mRect.centerX(), this.mRect.centerY(), Math.min(this.mRect.width(), this.mRect.height()) / 2.0f, this.mBgPaint);
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int alpha) {
        this.mShadowPaint.setAlpha(alpha);
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.mShadowPaint.setColorFilter(colorFilter);
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    public static void setShadowDrawable(View view) {
        ShadowDrawableUtil drawable = new Builder().setType(TypeEnum.BOTTOM).builder();
        view.setLayerType(1, null);
        view.setBackground(drawable);
    }

    public static void setShadowDrawable(View view, String bgColor) {
        ShadowDrawableUtil drawable = new Builder().setType(TypeEnum.BOTTOM).setBgColor(bgColor).builder();
        view.setLayerType(1, null);
        view.setBackground(drawable);
    }

    public static void setShadowDrawable(View view, TypeEnum type) {
        ShadowDrawableUtil drawable = new Builder().setType(type).builder();
        view.setLayerType(1, null);
        view.setBackground(drawable);
    }

    public static void setShadowDrawableCircle(View view) {
        ShadowDrawableUtil drawable = new Builder().setShape(SHAPE_CIRCLE).setType(TypeEnum.All).builder();
        view.setLayerType(1, null);
        view.setBackground(drawable);
    }

    public static void setShadowDrawableTop(View view, String shapeColor) {
        ShadowDrawableUtil drawable = new Builder().setShape(SHAPE_ROUND_PART).setType(TypeEnum.TOP).setShadowColor(shapeColor).builder();
        view.setLayerType(1, null);
        view.setBackground(drawable);
    }

    public static void setShadowDrawable(View view, String shapeColor, int shapeRadius, String shadowColor, int shadowRadius) {
        ShadowDrawableUtil drawable = new Builder().setBgColor(shapeColor).setShapeRadius(shapeRadius).setShadowColor(shadowColor).setShadowRadius(shadowRadius).builder();
        view.setLayerType(1, null);
        view.setBackground(drawable);
    }

    public static void setShadowDrawable(View view, int shape, TypeEnum type, String shapeColor, int shapeRadius, String shadowColor, int shadowRadius) {
        ShadowDrawableUtil drawable = new Builder().setBgColor(shapeColor).setShapeRadius(shapeRadius).setShadowColor(shadowColor).setShadowRadius(shadowRadius).setShape(shape).setType(type).builder();
        view.setLayerType(1, null);
        view.setBackground(drawable);
    }

    public static Drawable getShadowDrawable(View view, int shape, TypeEnum type, String shapeColor, int shapeRadius, String shadowColor, int shadowRadius) {
        ShadowDrawableUtil drawable = new Builder().setBgColor(shapeColor).setShapeRadius(shapeRadius).setShadowColor(shadowColor).setShadowRadius(shadowRadius).setShape(shape).setType(type).builder();
        return drawable;
    }

    public static void setShadowDrawable(View view, int shape, TypeEnum type, String[] shapeColor, int shapeRadius, String shadowColor, int shadowRadius) {
        ShadowDrawableUtil drawable = new Builder().setBgColor(shapeColor).setShapeRadius(shapeRadius).setShadowColor(shadowColor).setShadowRadius(shadowRadius).setShape(shape).setType(type).builder();
        view.setLayerType(1, null);
        view.setBackground(drawable);
    }

    private static class Builder {
        private int[] mBgColor;
        private int mShadowColor;
        private int mShadowRadius;
        private int mShape;
        private int mShapeRadius;
        private TypeEnum type;

        private Builder() {
            this.mShape = ShadowDrawableUtil.SHAPE_ROUND;
            this.type = TypeEnum.All;
            this.mShapeRadius = 17;
            this.mShadowColor = Color.parseColor("#FF0000");
            this.mShadowRadius = 4;
            this.mBgColor = new int[1];
            this.mBgColor[0] = -16711936;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Builder setShape(int mShape) {
            this.mShape = mShape;
            return this;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Builder setShapeRadius(int ShapeRadius) {
            this.mShapeRadius = ShapeRadius;
            return this;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Builder setShadowColor(String shadowColor) {
            this.mShadowColor = Color.parseColor(shadowColor);
            return this;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Builder setShadowRadius(int shadowRadius) {
            this.mShadowRadius = shadowRadius;
            return this;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Builder setBgColor(String bgColor) {
            this.mBgColor[0] = Color.parseColor(bgColor);
            return this;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Builder setType(TypeEnum type) {
            this.type = type;
            return this;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Builder setBgColor(String[] bgColors) {
            if (bgColors != null && bgColors.length > 0) {
                int[] b = new int[bgColors.length];
                for (int i = 0; i < bgColors.length; i++) {
                    b[i] = Color.parseColor(bgColors[i]);
                }
                this.mBgColor = b;
            }
            return this;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public ShadowDrawableUtil builder() {
            return new ShadowDrawableUtil(this.mShape, this.type, this.mBgColor, ScreenUtils.dipToPx(this.mShapeRadius), this.mShadowColor, ScreenUtils.dipToPx(this.mShadowRadius));
        }
    }
}
