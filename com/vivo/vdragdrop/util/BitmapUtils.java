package com.vivo.vdragdrop.util;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;

/* loaded from: classes.dex */
public class BitmapUtils {
    private static final int MIN_GRAB_AREA = 14400;
    private static final int MIN_GRAB_PIXES = 100;
    private static final String TAG = "BitmapUtils";

    public static Bitmap getRoundedCornerBitmap(Bitmap bitmap, float radius) {
        Bitmap output = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        RectF rectF = new RectF(rect);
        Path path = new Path();
        path.addRoundRect(rectF, radius, radius, Path.Direction.CW);
        canvas.drawPath(path, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);
        return output;
    }

    public static Bitmap centerCrop(Bitmap src, int destWidth, int destHeight) {
        float scaleX = destWidth / (src.getWidth() * 1.0f);
        float scaleY = destHeight / (src.getHeight() * 1.0f);
        float maxScale = Math.max(scaleX, scaleY);
        float width = src.getWidth() * maxScale;
        float height = src.getHeight() * maxScale;
        float left = (destWidth - width) / 2.0f;
        float top = (destHeight - height) / 2.0f;
        RectF targetRect = new RectF(left, top, left + width, top + height);
        Bitmap dest = Bitmap.createBitmap(destWidth, destHeight, src.getConfig());
        Canvas canvas = new Canvas(dest);
        Paint paint = new Paint(1);
        paint.setFilterBitmap(true);
        canvas.drawBitmap(src, (Rect) null, targetRect, paint);
        return dest;
    }

    public static boolean isSmallImage(int width, int height) {
        return width < 100 || height < 100 || width * height < MIN_GRAB_AREA;
    }
}
