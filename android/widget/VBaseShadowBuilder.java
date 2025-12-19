package android.widget;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

/* loaded from: classes.dex */
public class VBaseShadowBuilder extends View.DragShadowBuilder {
    public float cornerRadius;
    public int height;
    public int shadowColor;
    public int shadowFillColor;
    public int shadowPaddingBottom;
    public int shadowPaddingLeft;
    public int shadowPaddingRight;
    public int shadowPaddingTop;
    public float shadowRadius;
    public int shadowYOffset;
    public int width;
    public int windowHeight;
    public int windowWidth;

    public VBaseShadowBuilder(View v) {
        super(v);
        this.shadowPaddingLeft = 0;
        this.shadowPaddingTop = 0;
        this.shadowPaddingRight = 0;
        this.shadowPaddingBottom = 0;
        this.cornerRadius = getView().getContext().getResources().getDimensionPixelOffset(51119222);
        this.shadowRadius = getView().getContext().getResources().getDimensionPixelOffset(51119224);
        this.shadowPaddingLeft = getView().getContext().getResources().getDimensionPixelOffset(51119223);
        this.shadowPaddingTop = getView().getContext().getResources().getDimensionPixelOffset(51119223);
        this.shadowPaddingRight = getView().getContext().getResources().getDimensionPixelOffset(51119223);
        this.shadowPaddingBottom = getView().getContext().getResources().getDimensionPixelOffset(51119223);
        this.shadowColor = getView().getContext().getColor(50856388);
        this.shadowFillColor = 0;
        this.shadowYOffset = getView().getContext().getResources().getDimensionPixelOffset(51119226);
    }

    @Override // android.view.View.DragShadowBuilder
    public void onProvideShadowMetrics(Point size, Point touch) {
        super.onProvideShadowMetrics(size, touch);
    }

    @Override // android.view.View.DragShadowBuilder
    public void onDrawShadow(Canvas canvas) {
        super.onDrawShadow(canvas);
    }

    public int getShadowPaddingTop() {
        return this.shadowPaddingTop;
    }

    public int getShadowPaddingRight() {
        return this.shadowPaddingRight;
    }

    public int getShadowPaddingBottom() {
        return this.shadowPaddingBottom;
    }

    public int getShadowPaddingLeft() {
        return this.shadowPaddingLeft;
    }

    public void drawShadowBitmap(Canvas canvas) {
        if (getView() != null) {
            Bitmap bitmap = createShadowBitmap(this.windowWidth, this.windowHeight, this.cornerRadius, this.shadowRadius, 0.0f, this.shadowYOffset, this.shadowColor, this.shadowFillColor);
            Rect rect = new Rect(0, 0, this.windowWidth, this.windowHeight);
            canvas.drawBitmap(bitmap, (Rect) null, rect, (Paint) null);
            bitmap.recycle();
        }
    }

    public Bitmap createShadowBitmap(int shadowWidth, int shadowHeight, float cornerRadius, float shadowRadius, float dx, float dy, int shadowColor, int fillColor) {
        Paint shadowPaint = new Paint();
        shadowPaint.setAntiAlias(true);
        shadowPaint.setStyle(Paint.Style.FILL);
        float dx2 = dx / 4.0f;
        float dy2 = dy / 4.0f;
        int shadowWidth2 = shadowWidth / 4;
        int shadowHeight2 = shadowHeight / 4;
        float cornerRadius2 = cornerRadius / 4.0f;
        float shadowRadius2 = shadowRadius / 4.0f;
        Bitmap output = Bitmap.createBitmap(shadowWidth2, shadowHeight2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        RectF shadowRect = new RectF(shadowRadius2, shadowRadius2, shadowWidth2 - shadowRadius2, shadowHeight2 - shadowRadius2);
        if (dy2 > 0.0f) {
            shadowRect.top += dy2;
            shadowRect.bottom -= dy2;
        } else if (dy2 < 0.0f) {
            shadowRect.top += Math.abs(dy2);
            shadowRect.bottom -= Math.abs(dy2);
        }
        if (dx2 > 0.0f) {
            shadowRect.left += dx2;
            shadowRect.right -= dx2;
        } else if (dx2 < 0.0f) {
            shadowRect.left += Math.abs(dx2);
            shadowRect.right -= Math.abs(dx2);
        }
        shadowPaint.setColor(fillColor);
        shadowPaint.setShadowLayer(shadowRadius2, dx2, dy2, shadowColor);
        canvas.drawRoundRect(shadowRect, cornerRadius2, cornerRadius2, shadowPaint);
        return output;
    }
}
