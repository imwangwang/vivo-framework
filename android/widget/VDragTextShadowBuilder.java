package android.widget;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.Log;
import android.view.View;

/* loaded from: classes.dex */
public class VDragTextShadowBuilder extends VBaseShadowBuilder {
    private final float scale;
    public int textPaddingBottom;
    public int textPaddingLeft;
    public int textPaddingRight;
    public int textPaddingTop;

    public VDragTextShadowBuilder(View v, int left, int Right, int Top, int Bottom) {
        super(v);
        this.scale = 0.67f;
        this.textPaddingLeft = 0;
        this.textPaddingTop = 0;
        this.textPaddingRight = 0;
        this.textPaddingBottom = 0;
        this.textPaddingLeft = left;
        this.textPaddingTop = Top;
        this.textPaddingRight = Right;
        this.textPaddingBottom = Bottom;
        this.width = ((int) (getView().getWidth() * 0.67f)) + this.textPaddingLeft + this.textPaddingRight;
        this.height = ((int) (getView().getHeight() * 0.67f)) + this.textPaddingTop + this.textPaddingBottom;
        this.windowWidth = this.width + this.shadowPaddingLeft + this.shadowPaddingRight;
        this.windowHeight = this.height + this.shadowPaddingTop + this.shadowPaddingBottom;
    }

    @Override // android.widget.VBaseShadowBuilder, android.view.View.DragShadowBuilder
    public void onProvideShadowMetrics(Point size, Point touch) {
        size.set(this.windowWidth, this.windowHeight);
        touch.set(this.windowWidth / 2, this.windowHeight / 2);
    }

    @Override // android.widget.VBaseShadowBuilder, android.view.View.DragShadowBuilder
    public void onDrawShadow(Canvas canvas) {
        View view = getView();
        if (view != null) {
            drawShadowBitmap(canvas);
            drawTextCorner(canvas, view);
        }
    }

    public void drawTextCorner(Canvas canvas, View view) {
        Bitmap bitmap = getPaddingTextBitmap(getViewBitmap(view));
        Log.d("xxx", " width :" + this.width + " , height : " + this.height + " windowWidth :" + this.windowWidth + " , windowHeight : " + this.windowHeight + " , bitmap : " + bitmap);
        if (bitmap == null) {
            view.draw(canvas);
            return;
        }
        Matrix mDrawMatrix = new Matrix();
        mDrawMatrix.postTranslate(this.shadowPaddingLeft, this.shadowPaddingTop);
        int saveCount = canvas.getSaveCount();
        canvas.save();
        canvas.drawBitmap(bitmap, mDrawMatrix, null);
        canvas.restoreToCount(saveCount);
        bitmap.recycle();
    }

    public Bitmap getViewBitmap(View view) {
        if (view == null) {
            return null;
        }
        try {
            Bitmap output = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(output);
            canvas.drawColor(getView().getContext().getColor(50856387));
            view.draw(canvas);
            return output;
        } catch (Throwable th) {
            return null;
        }
    }

    public Bitmap getPaddingTextBitmap(Bitmap bitmap) {
        int vwidth = this.width;
        int vheight = this.height;
        Bitmap output = Bitmap.createBitmap(vwidth, vheight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Matrix mDrawMatrix = new Matrix();
        mDrawMatrix.setScale(0.67f, 0.67f);
        mDrawMatrix.postTranslate(this.textPaddingLeft, this.textPaddingTop);
        float radius = this.cornerRadius;
        float[] rids = {radius, radius, radius, radius, radius, radius, radius, radius};
        Paint paint = new Paint();
        RectF rectF = new RectF(new Rect(0, 0, vwidth, vheight));
        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(getView().getContext().getColor(50856387));
        Path path = new Path();
        path.addRoundRect(rectF, rids, Path.Direction.CW);
        canvas.drawPath(path, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, mDrawMatrix, paint);
        bitmap.recycle();
        return output;
    }
}
