package com.vivo.common.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.os.Environment;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Array;

/* loaded from: classes.dex */
public class BlurFilter {
    private static final float BLUR_OVERLAY_SCALE = 0.05f;
    private static final int BLUR_RADIUS = 11;
    public static final int DIM_STYLE = 1;
    public static final int LIGHT_STYLE = 2;
    public static final int NO_STYLE = 0;
    private static final String TAG = "BlurFilter";
    private static float[] mArrayDim = {1.003373f, -0.575883f, -0.07749f, 0.0f, 41.275f, -0.291627f, 0.719117f, -0.07749f, 0.0f, 41.275f, -0.291627f, -0.575883f, 1.21751f, 0.0f, 41.275f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f};
    private static float[] mArrayLight = {1.20742f, -0.18282f, -0.0246f, 0.0f, 45.0f, -0.09258f, 1.11718f, -0.0246f, 0.0f, 45.0f, -0.09258f, -0.18282f, 1.2754f, 0.0f, 45.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f};
    private static float[] mArrayNone = {1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f};

    public static void save(Bitmap bm) {
        if (bm == null) {
            Log.d(TAG, "no bitmap");
            return;
        }
        String imagePath = Environment.getExternalStorageDirectory() + File.separator + "blur.png";
        try {
            FileOutputStream out = new FileOutputStream(imagePath);
            bm.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (Exception e) {
            Log.e(TAG, "error:", e);
        }
    }

    public static Bitmap blur(Bitmap src, int lightness, int radius, float scaled, boolean canBeReused) {
        long startMs = System.currentTimeMillis();
        Bitmap overlay = Bitmap.createBitmap((int) (src.getWidth() * scaled), (int) (src.getHeight() * scaled), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(overlay);
        canvas.scale(scaled, scaled);
        ColorMatrix lightnessMatrix = new ColorMatrix();
        if (lightness == 1) {
            lightnessMatrix.set(mArrayDim);
        } else if (lightness == 2) {
            lightnessMatrix.set(mArrayLight);
        } else if (lightness == 0) {
            lightnessMatrix.set(mArrayNone);
        }
        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(lightnessMatrix));
        paint.setFlags(2);
        canvas.drawBitmap(src, 0.0f, 0.0f, paint);
        Bitmap overlay2 = doStackBlur(overlay, radius, canBeReused);
        VLog.d(TAG, "blur time : " + (System.currentTimeMillis() - startMs) + "ms");
        return overlay2;
    }

    private static Bitmap doBlurByRenderScript(Bitmap src, int radius, Context context) {
        RenderScript rs = RenderScript.create(context);
        Allocation input = Allocation.createFromBitmap(rs, src, Allocation.MipmapControl.MIPMAP_NONE, 1);
        Allocation output = Allocation.createTyped(rs, input.getType());
        ScriptIntrinsicBlur script = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs));
        script.setRadius(radius);
        script.setInput(input);
        script.forEach(output);
        output.copyTo(src);
        script.setInput(null);
        script.destroy();
        input.destroy();
        output.destroy();
        rs.destroy();
        return src;
    }

    private static Bitmap doStackBlur(Bitmap sentBitmap, int radius, boolean canReuseInBitmap) {
        Bitmap bitmap;
        int i;
        int i2;
        int p = radius;
        if (canReuseInBitmap) {
            bitmap = sentBitmap;
        } else {
            bitmap = sentBitmap.copy(sentBitmap.getConfig(), true);
        }
        if (p < 1) {
            return null;
        }
        int w = bitmap.getWidth();
        int rbs = bitmap.getHeight();
        int[] pix = new int[w * rbs];
        bitmap.getPixels(pix, 0, w, 0, 0, w, rbs);
        int wm = w - 1;
        int p2 = rbs - 1;
        int bsum = w * rbs;
        int div = p + p + 1;
        int[] r = new int[bsum];
        int[] g = new int[bsum];
        int[] b = new int[bsum];
        int[] vmin = new int[Math.max(w, rbs)];
        int divsum = (div + 1) >> 1;
        int divsum2 = divsum * divsum;
        int[] dv = new int[divsum2 * 256];
        for (int i3 = 0; i3 < divsum2 * 256; i3++) {
            dv[i3] = i3 / divsum2;
        }
        int yi = 0;
        int yw = 0;
        int[][] stack = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, div, 3);
        int r1 = p + 1;
        int divsum3 = 0;
        while (divsum3 < rbs) {
            int hm = 0;
            int rsum = 0;
            int boutsum = 0;
            int goutsum = 0;
            int routsum = 0;
            int binsum = 0;
            int ginsum = 0;
            int rinsum = 0;
            int wh = bsum;
            int wh2 = -p;
            int i4 = 0;
            Bitmap bitmap2 = bitmap;
            int p3 = wh2;
            int bsum2 = 0;
            while (p3 <= p) {
                int h = rbs;
                int h2 = hm;
                int hm2 = p2;
                int hm3 = Math.max(p3, h2);
                int p4 = pix[yi + Math.min(wm, hm3)];
                int[] sir = stack[p3 + p];
                sir[h2] = (p4 & 16711680) >> 16;
                sir[1] = (p4 & 65280) >> 8;
                sir[2] = p4 & 255;
                int rbs2 = r1 - Math.abs(p3);
                rsum += sir[0] * rbs2;
                i4 += sir[1] * rbs2;
                bsum2 += sir[2] * rbs2;
                if (p3 > 0) {
                    rinsum += sir[0];
                    ginsum += sir[1];
                    binsum += sir[2];
                } else {
                    routsum += sir[0];
                    goutsum += sir[1];
                    boutsum += sir[2];
                }
                p3++;
                p2 = hm2;
                rbs = h;
                hm = 0;
            }
            int hm4 = p2;
            int h3 = rbs;
            int stackpointer = radius;
            int x = 0;
            while (x < w) {
                r[yi] = dv[rsum];
                g[yi] = dv[i4];
                b[yi] = dv[bsum2];
                int rsum2 = rsum - routsum;
                int gsum = i4 - goutsum;
                int bsum3 = bsum2 - boutsum;
                int stackstart = (stackpointer - p) + div;
                int[] sir2 = stack[stackstart % div];
                int routsum2 = routsum - sir2[0];
                int goutsum2 = goutsum - sir2[1];
                int boutsum2 = boutsum - sir2[2];
                if (divsum3 != 0) {
                    i2 = p3;
                } else {
                    i2 = p3;
                    int i5 = x + p + 1;
                    vmin[x] = Math.min(i5, wm);
                }
                int i6 = vmin[x];
                int p5 = pix[yw + i6];
                sir2[0] = (p5 & 16711680) >> 16;
                sir2[1] = (p5 & 65280) >> 8;
                int wm2 = wm;
                int wm3 = p5 & 255;
                sir2[2] = wm3;
                int rinsum2 = rinsum + sir2[0];
                int ginsum2 = ginsum + sir2[1];
                int binsum2 = binsum + sir2[2];
                rsum = rsum2 + rinsum2;
                i4 = gsum + ginsum2;
                bsum2 = bsum3 + binsum2;
                stackpointer = (stackpointer + 1) % div;
                int[] sir3 = stack[stackpointer % div];
                routsum = routsum2 + sir3[0];
                goutsum = goutsum2 + sir3[1];
                boutsum = boutsum2 + sir3[2];
                rinsum = rinsum2 - sir3[0];
                ginsum = ginsum2 - sir3[1];
                binsum = binsum2 - sir3[2];
                yi++;
                x++;
                wm = wm2;
                p3 = i2;
            }
            yw += w;
            divsum3++;
            p2 = hm4;
            bitmap = bitmap2;
            bsum = wh;
            rbs = h3;
        }
        Bitmap bitmap3 = bitmap;
        int hm5 = p2;
        int h4 = rbs;
        int x2 = 0;
        int h5 = divsum3;
        while (x2 < w) {
            int bsum4 = 0;
            int gsum2 = 0;
            int rsum3 = 0;
            int yp = (-p) * w;
            int yp2 = -p;
            int i7 = 0;
            int y = yp2;
            int yp3 = yp;
            int rinsum3 = 0;
            int ginsum3 = 0;
            int binsum3 = 0;
            int binsum4 = 0;
            int routsum3 = 0;
            while (y <= p) {
                int[] vmin2 = vmin;
                int yi2 = Math.max(0, yp3) + x2;
                int[] sir4 = stack[y + p];
                sir4[0] = r[yi2];
                sir4[1] = g[yi2];
                sir4[2] = b[yi2];
                int rbs3 = r1 - Math.abs(y);
                rsum3 += r[yi2] * rbs3;
                gsum2 += g[yi2] * rbs3;
                bsum4 += b[yi2] * rbs3;
                if (y > 0) {
                    rinsum3 += sir4[0];
                    ginsum3 += sir4[1];
                    binsum3 += sir4[2];
                } else {
                    binsum4 += sir4[0];
                    routsum3 += sir4[1];
                    i7 += sir4[2];
                }
                int rbs4 = hm5;
                if (y < rbs4) {
                    yp3 += w;
                }
                y++;
                hm5 = rbs4;
                vmin = vmin2;
            }
            int[] vmin3 = vmin;
            int hm6 = hm5;
            int yi3 = x2;
            int yi4 = rsum3;
            int rsum4 = 0;
            int stackpointer2 = radius;
            int stackpointer3 = i7;
            int boutsum3 = yi3;
            while (true) {
                int i8 = y;
                i = h4;
                if (rsum4 < i) {
                    pix[boutsum3] = (pix[boutsum3] & (-16777216)) | (dv[yi4] << 16) | (dv[gsum2] << 8) | dv[bsum4];
                    int rsum5 = yi4 - binsum4;
                    int gsum3 = gsum2 - routsum3;
                    int bsum5 = bsum4 - stackpointer3;
                    int stackstart2 = (stackpointer2 - p) + div;
                    int[] sir5 = stack[stackstart2 % div];
                    int routsum4 = binsum4 - sir5[0];
                    int goutsum3 = routsum3 - sir5[1];
                    int boutsum4 = stackpointer3 - sir5[2];
                    if (x2 == 0) {
                        vmin3[rsum4] = Math.min(rsum4 + r1, hm6) * w;
                    }
                    int p6 = vmin3[rsum4] + x2;
                    sir5[0] = r[p6];
                    sir5[1] = g[p6];
                    sir5[2] = b[p6];
                    int rinsum4 = rinsum3 + sir5[0];
                    int ginsum4 = ginsum3 + sir5[1];
                    int binsum5 = binsum3 + sir5[2];
                    yi4 = rsum5 + rinsum4;
                    gsum2 = gsum3 + ginsum4;
                    bsum4 = bsum5 + binsum5;
                    stackpointer2 = (stackpointer2 + 1) % div;
                    int[] sir6 = stack[stackpointer2];
                    binsum4 = routsum4 + sir6[0];
                    routsum3 = goutsum3 + sir6[1];
                    stackpointer3 = boutsum4 + sir6[2];
                    rinsum3 = rinsum4 - sir6[0];
                    ginsum3 = ginsum4 - sir6[1];
                    binsum3 = binsum5 - sir6[2];
                    boutsum3 += w;
                    rsum4++;
                    p = radius;
                    h4 = i;
                    y = i8;
                }
            }
            x2++;
            p = radius;
            hm5 = hm6;
            h4 = i;
            h5 = rsum4;
            vmin = vmin3;
        }
        int y2 = h4;
        bitmap3.setPixels(pix, 0, w, 0, 0, w, y2);
        return bitmap3;
    }

    private static Bitmap doBoxBlur(Bitmap bmp, int mHRadius, int mVRadius, int mIterations) {
        System.currentTimeMillis();
        System.currentTimeMillis();
        int width = bmp.getWidth();
        int height = bmp.getHeight();
        int[] inPixels = new int[width * height];
        int[] outPixels = new int[width * height];
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bmp.getPixels(inPixels, 0, width, 0, 0, width, height);
        for (int i = 0; i < mIterations; i++) {
            boxblur(inPixels, outPixels, width, height, mHRadius);
            System.currentTimeMillis();
            boxblur(outPixels, inPixels, height, width, mVRadius);
            System.currentTimeMillis();
        }
        blurFractional(inPixels, outPixels, width, height, mHRadius);
        System.currentTimeMillis();
        blurFractional(outPixels, inPixels, height, width, mVRadius);
        System.currentTimeMillis();
        bitmap.setPixels(inPixels, 0, width, 0, 0, width, height);
        return bitmap;
    }

    private static void boxblur(int[] in, int[] out, int width, int height, float radius) {
        int widthMinus1 = width - 1;
        int r = (int) radius;
        int tableSize = (r * 2) + 1;
        int[] divide = new int[tableSize * 256];
        for (int i = 0; i < tableSize * 256; i++) {
            divide[i] = i / tableSize;
        }
        int inIndex = 0;
        for (int y = 0; y < height; y++) {
            int outIndex = y;
            int ta = 0;
            int tr = 0;
            int tg = 0;
            int tb = 0;
            for (int i2 = -r; i2 <= r; i2++) {
                int rgb = in[clamp(i2, 0, width - 1) + inIndex];
                ta += (rgb >> 24) & 255;
                tr += (rgb >> 16) & 255;
                tg += (rgb >> 8) & 255;
                tb += rgb & 255;
            }
            int x = 0;
            while (x < width) {
                out[outIndex] = (divide[ta] << 24) | (divide[tr] << 16) | (divide[tg] << 8) | divide[tb];
                int i1 = x + r + 1;
                if (i1 > widthMinus1) {
                    i1 = widthMinus1;
                }
                int i22 = x - r;
                if (i22 < 0) {
                    i22 = 0;
                }
                int widthMinus12 = widthMinus1;
                int widthMinus13 = in[inIndex + i1];
                int r2 = r;
                int r3 = in[inIndex + i22];
                ta += ((widthMinus13 >> 24) & 255) - ((r3 >> 24) & 255);
                tr += ((widthMinus13 & 16711680) - (16711680 & r3)) >> 16;
                tg += ((widthMinus13 & 65280) - (65280 & r3)) >> 8;
                tb += (widthMinus13 & 255) - (r3 & 255);
                outIndex += height;
                x++;
                tableSize = tableSize;
                widthMinus1 = widthMinus12;
                r = r2;
                divide = divide;
            }
            inIndex += width;
        }
    }

    private static void blurFractional(int[] in, int[] out, int width, int height, float radius) {
        int i = height;
        float radius2 = radius - ((int) radius);
        float f = 1.0f / ((2.0f * radius2) + 1.0f);
        int inIndex = 0;
        int y = 0;
        while (y < i) {
            int outIndex = y;
            out[outIndex] = in[0];
            int outIndex2 = outIndex + i;
            int g3 = 1;
            while (g3 < width - 1) {
                int i2 = inIndex + g3;
                int rgb1 = in[i2 - 1];
                int rgb2 = in[i2];
                int rgb3 = in[i2 + 1];
                int a1 = (rgb1 >> 24) & 255;
                int r1 = (rgb1 >> 16) & 255;
                int g1 = (rgb1 >> 8) & 255;
                int b1 = rgb1 & 255;
                int a2 = (rgb2 >> 24) & 255;
                int r2 = (rgb2 >> 16) & 255;
                int g2 = (rgb2 >> 8) & 255;
                int y2 = y;
                int y3 = rgb2 & 255;
                int a3 = (rgb3 >> 24) & 255;
                int inIndex2 = inIndex;
                int inIndex3 = rgb3 >> 16;
                int r3 = inIndex3 & 255;
                int x = g3;
                int x2 = rgb3 >> 8;
                int g32 = x2 & 255;
                int b3 = rgb3 & 255;
                int a12 = ((int) ((a1 + a3) * radius2)) + a2;
                int a13 = r1 + r3;
                int r12 = ((int) (a13 * radius2)) + r2;
                int r13 = g1 + g32;
                int g12 = ((int) (r13 * radius2)) + g2;
                int g13 = b1 + b3;
                int b12 = ((int) (g13 * radius2)) + y3;
                out[outIndex2] = (((int) (a12 * f)) << 24) | (((int) (r12 * f)) << 16) | (((int) (g12 * f)) << 8) | ((int) (b12 * f));
                outIndex2 += height;
                g3 = x + 1;
                y = y2;
                inIndex = inIndex2;
            }
            out[outIndex2] = in[width - 1];
            inIndex += width;
            y++;
            i = height;
        }
    }

    private static int clamp(int x, int a, int b) {
        return x < a ? a : x > b ? b : x;
    }
}
