package com.vivo.smartmultiwindow;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import java.util.Arrays;

/* loaded from: classes.dex */
public class VivoRoundCornerDrawable extends BitmapDrawable {
    private float mAboveCoverAlpha;
    private int mAboveCoverColor;
    private Rect mDst;
    private boolean mNeedCut;
    private float[] mRoundRadius;
    private Rect mSrc;

    public VivoRoundCornerDrawable(Bitmap bitmap) {
        this(bitmap, 0.0f);
    }

    public VivoRoundCornerDrawable(Bitmap bitmap, float radius) {
        this(bitmap, radius, true);
    }

    public VivoRoundCornerDrawable(Bitmap bitmap, float radius, boolean needCut) {
        super((Resources) null, bitmap);
        this.mAboveCoverColor = -1;
        this.mAboveCoverAlpha = 0.0f;
        this.mNeedCut = true;
        this.mRoundRadius = new float[]{radius, radius, radius, radius, radius, radius, radius, radius};
        this.mNeedCut = needCut;
        this.mSrc = new Rect();
        this.mDst = new Rect();
    }

    public void setAboveCoverColor(int color) {
        this.mAboveCoverColor = color;
    }

    public void setAboveCoverAlpha(float alpha) {
        this.mAboveCoverAlpha = alpha;
    }

    public void setRoundRadius(float radius) {
        this.mRoundRadius = new float[]{radius, radius, radius, radius, radius, radius, radius, radius};
    }

    public float getRoundRadius() {
        return this.mRoundRadius[0];
    }

    public void setRoundRadius(float[] radius) {
        if (radius != null && radius.length >= 8) {
            this.mRoundRadius = Arrays.copyOf(radius, 8);
        }
    }

    public void setNeedCut(boolean needCut) {
        this.mNeedCut = needCut;
    }

    @Override // android.graphics.drawable.BitmapDrawable, android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        Bitmap bitmap = getBitmap();
        if (bitmap == null) {
            return;
        }
        Paint paint = getPaint();
        Outline outline = new Outline();
        getOutline(outline);
        Rect outlineRect = new Rect();
        outline.getRect(outlineRect);
        if (outlineRect.width() == 0 || outlineRect.height() == 0) {
            return;
        }
        Path path = new Path();
        path.addRoundRect(0.0f, 0.0f, outlineRect.width(), outlineRect.height(), this.mRoundRadius, Path.Direction.CW);
        canvas.clipPath(path);
        if (this.mNeedCut) {
            int backgroundWidth = bitmap.getWidth();
            int backgroundHeight = bitmap.getHeight();
            float scaleY = backgroundHeight / outlineRect.height();
            int left = (int) ((backgroundWidth - (outlineRect.width() * scaleY)) / 2.0f);
            int right = backgroundWidth - left;
            this.mSrc.set(left, 0, right, backgroundHeight);
            this.mDst.set(0, 0, this.mSrc.width(), this.mSrc.height());
            canvas.drawBitmap(bitmap, this.mSrc, this.mDst, paint);
        } else {
            super.draw(canvas);
        }
        int alpha = (int) (Color.alpha(this.mAboveCoverColor) * this.mAboveCoverAlpha);
        int red = Color.red(this.mAboveCoverColor);
        int green = Color.green(this.mAboveCoverColor);
        int blue = Color.blue(this.mAboveCoverColor);
        canvas.drawARGB(alpha, red, green, blue);
    }
}
