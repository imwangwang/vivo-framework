package android.app;

import android.graphics.BaseCanvas;
import android.graphics.Bitmap;
import android.graphics.ColorFilter;
import android.graphics.NinePatch;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.widget.IVivoTextView;
import vivo.app.nightmode.NightModeController;
import vivo.app.nightmode.NightModeUtils;

/* loaded from: classes.dex */
public class VivoBaseRecordingCanvasImpl implements IVivoBaseRecordingCanvas {
    public NightModeController mNightModeController = NightModeController.getInstance();

    public void finishDraw(NightModeController.PaintContainer container) {
        this.mNightModeController.finishDraw(container);
    }

    public boolean isNightMode(int mNightMode) {
        return this.mNightModeController.isSupportVivoNightMode() && this.mNightModeController.isNightMode() && mNightMode != 0;
    }

    public NightModeController.PaintContainer getContainerForDrawArc(int mNightMode, boolean mDrawingTextViewBackground, Paint paint, RectF dst, boolean arc, boolean isClickable) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawColor(mNightMode, mDrawingTextViewBackground, paint, dst, arc, isClickable);
            Paint paint2 = container.exPaint;
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawBitmap(BaseCanvas canvas, IVivoTextView.DrawingTextBackground mDrawTextCallback, boolean mDrawingTextViewBackground, int mNightMode, Paint paint, Bitmap bitmap, boolean mDrawBackground, boolean isClickable) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawBitmap(mNightMode, paint, bitmap, mDrawBackground, isClickable);
            Paint paint2 = container.exPaint;
            if (mDrawingTextViewBackground) {
                ColorFilter filter = paint2.getColorFilter();
                if ((filter instanceof PorterDuffColorFilter) || filter == NightModeUtils.INVERT_COLOR_FILTER || this.mNightModeController.isInvertDarkerColorFilter(filter) || this.mNightModeController.isInvertLighterColorFilter(filter) || (bitmap.getNightModeFlag() & 4096) != 0) {
                    mDrawTextCallback.InvertByNightMode(canvas, true);
                    return container;
                }
                mDrawTextCallback.InvertByNightMode(canvas, false);
                return container;
            }
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawBitmap(BaseCanvas canvas, IVivoTextView.DrawingTextBackground mDrawTextCallback, boolean mDrawingTextViewBackground, int mNightMode, Paint paint, Bitmap bitmap, RectF dst, boolean mDrawBackground, boolean isClickable) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawBitmap(mNightMode, paint, bitmap, dst, mDrawBackground, isClickable);
            Paint paint2 = container.exPaint;
            if (mDrawingTextViewBackground) {
                ColorFilter filter = paint2.getColorFilter();
                if ((filter instanceof PorterDuffColorFilter) || filter == NightModeUtils.INVERT_COLOR_FILTER || this.mNightModeController.isInvertDarkerColorFilter(filter) || this.mNightModeController.isInvertLighterColorFilter(filter) || (bitmap.getNightModeFlag() & 4096) != 0) {
                    mDrawTextCallback.InvertByNightMode(canvas, true);
                    return container;
                }
                mDrawTextCallback.InvertByNightMode(canvas, false);
                return container;
            }
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawColor(int mNightMode, Paint paint, int[] colors) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawColors(mNightMode, paint, colors);
            Paint paint2 = container.exPaint;
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawColor(int mNightMode, boolean mDrawBackground, Paint paint, RectF dst, boolean arc, boolean isClickable) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawColor(mNightMode, mDrawBackground, paint, dst, arc, isClickable);
            Paint paint2 = container.exPaint;
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public int getDrawColor(int mNightMode, int color) {
        if (isNightMode(mNightMode)) {
            return this.mNightModeController.preDrawColor(mNightMode, color);
        }
        return color;
    }

    public NightModeController.PaintContainer getContainerForDrawColor(int mNightMode, boolean mDrawBackground, Paint paint, RectF dst, boolean isClickable) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawColor(mNightMode, mDrawBackground, paint, dst, isClickable);
            Paint paint2 = container.exPaint;
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawColor(int mNightMode, boolean mDrawBackground, Paint paint, boolean isClickable) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawColor(mNightMode, mDrawBackground, paint, isClickable);
            Paint paint2 = container.exPaint;
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawColor(BaseCanvas canvas, IVivoTextView.DrawingTextBackground mDrawTextCallback, int mNightMode, boolean mDrawBackground, Paint paint, boolean isClickable) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawColor(mNightMode, mDrawBackground, paint, isClickable);
            Paint paint2 = container.exPaint;
            if (canvas.interveneTextDraw(paint2)) {
                ColorFilter filter = paint2.getColorFilter();
                if (filter == NightModeUtils.INVERT_COLOR_FILTER || this.mNightModeController.isInvertDarkerColorFilter(filter) || this.mNightModeController.isInvertLighterColorFilter(filter)) {
                    mDrawTextCallback.InvertByNightMode(canvas, true);
                    return container;
                }
                mDrawTextCallback.InvertByNightMode(canvas, false);
                return container;
            }
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawPatch(BaseCanvas canvas, IVivoTextView.DrawingTextBackground mDrawTextCallback, Bitmap bitmap, boolean mDrawingTextViewBackground, int mNightMode, Paint paint, NinePatch patch, RectF dst, boolean mDrawBackground) {
        if (bitmap != null && isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawPatch(mNightMode, paint, patch, dst, mDrawBackground);
            Paint paint2 = container.exPaint;
            if (mDrawingTextViewBackground && (bitmap.getNightModeFlag() & 32) != 0) {
                ColorFilter filter = paint2.getColorFilter();
                if (filter == NightModeUtils.INVERT_COLOR_FILTER || filter == NightModeUtils.KEEP_PATCH_COLOR_FILTER || this.mNightModeController.isInvertDarkerColorFilter(filter) || this.mNightModeController.isInvertLighterColorFilter(filter) || (bitmap.getNightModeFlag() & 4096) != 0) {
                    mDrawTextCallback.InvertByNightMode(canvas, true);
                    return container;
                }
                mDrawTextCallback.InvertByNightMode(canvas, false);
                return container;
            }
            if (mDrawBackground) {
                if ((bitmap.getNightModeFlag() & 32) != 0 || (bitmap.getNightModeFlag() & 4) != 0) {
                    ColorFilter filter2 = paint2.getColorFilter();
                    if (filter2 == NightModeUtils.INVERT_COLOR_FILTER || filter2 == NightModeUtils.KEEP_PATCH_COLOR_FILTER || this.mNightModeController.isInvertDarkerColorFilter(filter2) || this.mNightModeController.isInvertLighterColorFilter(filter2) || (bitmap.getNightModeFlag() & 4096) != 0) {
                        canvas.backgroundUnchanged = false;
                        return container;
                    }
                    canvas.backgroundUnchanged = true;
                    return container;
                }
                return container;
            }
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawPath(int mNightMode, Paint paint, Path path, RectF dst, boolean isClickable) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawPath(mNightMode, paint, path, dst, isClickable);
            Paint paint2 = container.exPaint;
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawColor(BaseCanvas canvas, IVivoTextView.DrawingTextBackground mDrawTextCallback, int mNightMode, boolean mDrawingTextViewBackground, Paint paint, RectF dst, boolean arc, boolean isClickable) {
        if (isNightMode(mNightMode)) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawColor(mNightMode, mDrawingTextViewBackground, paint, dst, arc, isClickable);
            Paint paint2 = container.exPaint;
            if (canvas.interveneTextDraw(paint2)) {
                ColorFilter filter = paint2.getColorFilter();
                if (filter == NightModeUtils.INVERT_COLOR_FILTER || this.mNightModeController.isInvertDarkerColorFilter(filter) || this.mNightModeController.isInvertLighterColorFilter(filter)) {
                    mDrawTextCallback.InvertByNightMode(canvas, true);
                    return container;
                }
                mDrawTextCallback.InvertByNightMode(canvas, false);
                return container;
            }
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }

    public NightModeController.PaintContainer getContainerForDrawText(boolean backgroundUnchanged, int mNightMode, String text, Paint paint) {
        if (isNightMode(mNightMode) && !backgroundUnchanged) {
            NightModeController.PaintContainer container = this.mNightModeController.preDrawText(mNightMode, text, paint);
            Paint paint2 = container.exPaint;
            return container;
        }
        return this.mNightModeController.wrapPaint(paint);
    }
}
