package com.vivo.common.utils;

import android.graphics.Bitmap;
import android.util.Log;
import com.vivo.sensor.sensoroperate.VivoSensorTest;

/* loaded from: classes.dex */
public class BitmapUtils {
    private static final int GRAY_THRESHOLD = 180;
    private static final String TAG = "BitmapUtils";

    public static boolean isBitmapWhiteStyle(Bitmap bitmap) {
        boolean result;
        int grayvalue = getGrayValue(bitmap);
        if (grayvalue < GRAY_THRESHOLD) {
            result = false;
        } else {
            result = true;
        }
        Log.i("VivoWallpaperManager", " grayVale:" + grayvalue + " result:" + result);
        return result;
    }

    public static int getGrayValue(Bitmap bitmap) {
        long gray = 0;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (bitmap != null) {
            for (int i = 0; i < width; i += 2) {
                for (int j = 0; j < height; j += 2) {
                    int color = bitmap.getPixel(i, j);
                    int r = red(color);
                    int g = green(color);
                    int b = blue(color);
                    gray += (r * 229) + (g * VivoSensorTest.ALS_NOTIFY_HOP) + (b * 114);
                }
            }
        }
        Log.i("VivoWallpaperManager", "grayVale  width:" + width + " height:" + height + " gray:" + gray);
        return (int) (gray / ((width * height) * 250));
    }

    public static boolean isBitmapWhiteStyle(Bitmap bitmap, int startX, int startY, int width, int height, float density) {
        boolean result;
        int grayvalue = getGrayValue(bitmap, startX, startY, width, height, density);
        if (grayvalue < 230) {
            result = false;
        } else {
            result = true;
        }
        VLog.i("VivoWallpaperManager", " new-grayVale:" + grayvalue + " result:" + result + " density:" + density);
        return result;
    }

    public static int getGrayValue(Bitmap bitmap, int startX, int startY, int width, int height, float density) {
        Bitmap bitmap2 = bitmap;
        int i = startX;
        if (bitmap2 == null || bitmap.isRecycled() || width <= 0 || height <= 0) {
            return 0;
        }
        int gray = 0;
        int count = 0;
        int deltaX = (int) (density * 8.0f);
        int deltaY = (int) (8.0f * density);
        if (width <= deltaX) {
            deltaX = 1;
        }
        if (height <= deltaY) {
            deltaY = 1;
        }
        VLog.i("VivoWallpaperManager", "bWidth:" + bitmap.getWidth() + " bHeight:" + bitmap.getHeight() + " startX:" + i + " startY:" + startY + " windth:" + width + " height:" + height + " deltaX:" + deltaX + " deltaY:" + deltaY);
        int i2 = startX;
        while (i2 < i + width && i2 < bitmap.getWidth()) {
            int j = startY;
            while (j < startY + height && j < bitmap.getHeight()) {
                int color = bitmap2.getPixel(i2, j);
                int r = red(color);
                int g = green(color);
                int b = blue(color);
                gray += (int) ((r * 0.299f) + (g * 0.587f) + (b * 0.114f));
                count++;
                j += deltaY;
                bitmap2 = bitmap;
            }
            i2 += deltaX;
            bitmap2 = bitmap;
            i = startX;
        }
        VLog.i("VivoWallpaperManager", "gray:" + gray + " count:" + count);
        if (count == 0) {
            count = 1;
        }
        return gray / count;
    }

    private static int alpha(int color) {
        return color >>> 24;
    }

    private static int red(int color) {
        return (color >> 16) & 255;
    }

    private static int green(int color) {
        return (color >> 8) & 255;
    }

    private static int blue(int color) {
        return color & 255;
    }
}
