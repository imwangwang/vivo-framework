package com.android.internal.policy;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Trace;
import android.view.View;
import android.widget.ImageView;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Arrays;

/* loaded from: classes.dex */
public class DrawableUtils {
    private static final int BITMAP_HEIGHT = 10;
    private static final int BITMAP_WIDTH = 100;
    private static final int COPONENTS_COUNT = 4;
    private static final float MAX_SATURATION_THRESHOLD = 0.095f;
    private static final int MIN_COLOR_COMPONENT = 60;
    private static final int OFFSET_HEIGHT = 15;
    private static final String TAG = "DrawableUtils";
    private static final int TRANSPARENT_COLOR = 0;
    private static Bitmap sTempBitmap = null;
    private static Canvas sTempCanvas = null;
    private static Bitmap sViewBitmap = null;
    private static Canvas sViewCanvas = null;
    private static Matrix sTempMatrix = null;
    public static final int NAVIGATION_BAR_DEFAULT_COLOR = NavigationBarPolicy.DEFAULT_COLOR;
    private static Bitmap sTempColorBitmap = null;
    private static Canvas sTempColorCanvas = null;
    private static Bitmap sViewColorBitmap = null;
    private static Canvas sViewColorCanvas = null;
    private static int[] sTempColorPixels = new int[1];
    private static long mHandle = 0;
    private static boolean mNeedChangeRenderSource = false;
    private static Bitmap sTempBlendColorBitmap = null;
    private static Canvas sTempBlendColorCanvas = null;
    private static int[] sTempBlendColorPixels = new int[1];
    private static Thread mInitializeNativeThread = new Thread() { // from class: com.android.internal.policy.DrawableUtils.1
        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            long start = 0;
            if (NavigationBarController.DEBUG_TRACE) {
                start = System.currentTimeMillis();
            }
            if (DrawableUtils.sViewBitmap == null) {
                DrawableUtils.sViewBitmap = Bitmap.createBitmap(100, 10, Bitmap.Config.ARGB_8888);
                DrawableUtils.sViewCanvas = new Canvas(DrawableUtils.sViewBitmap);
                DrawableUtils.sViewCanvas.setHwFeaturesInSwModeEnabled(true);
            }
            if (DrawableUtils.sViewColorBitmap == null) {
                DrawableUtils.sViewColorBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
                DrawableUtils.sViewColorCanvas = new Canvas(DrawableUtils.sViewColorBitmap);
                DrawableUtils.sViewColorCanvas.setHwFeaturesInSwModeEnabled(true);
                DrawableUtils.initNativeInstance();
            }
            if (NavigationBarController.DEBUG_TRACE) {
                long end = System.currentTimeMillis();
                VLog.d(DrawableUtils.TAG, "DrawableUtils mInitializeNativeThread run time: " + (end - start));
            }
        }
    };
    private static int MEASURE_COLOR_COUNT = 100;
    private static int DISCARD_COLOR_COUNT = 50;

    static native long nativeCreate();

    static native void nativeDestroy(long j);

    static native int nativeGetBlendImagePixel(long j, int i, int i2);

    static native int nativeGetViewImagePixel(long j, int i, int i2);

    static native int nativeMeasureViewColor(long j, int i, int i2, int i3, int i4);

    static native void nativeSetBlendImageData(long j, Bitmap bitmap, int i, int i2);

    static native void nativeSetDebugState(long j, boolean z);

    static native void nativeSetViewImageData(long j, Bitmap bitmap, int i, int i2);

    public static synchronized int getColorFromView(View view, Rect bound, int decorWidth, boolean isWebView, boolean isBottomBar, boolean isNonFillUp, boolean isNeedRecordColor) {
        if (NavigationBarController.DEBUG_TRACE) {
            Trace.traceBegin(8L, "getColorFromView:" + view.getClass().getSimpleName());
        }
        try {
            int width = bound.width();
            int height = bound.height();
            if (width > 0 && height > 0 && decorWidth > 0) {
                if (isWebView) {
                    int i = NAVIGATION_BAR_DEFAULT_COLOR;
                    if (NavigationBarController.DEBUG_TRACE) {
                        Trace.traceEnd(8L);
                    }
                    return i;
                }
                boolean isImageView = view instanceof ImageView;
                if (isImageView) {
                    Drawable drawable = ((ImageView) view).getDrawable();
                    if (drawable == null || !(drawable instanceof TransitionDrawable)) {
                        Integer recordedColor = view.getRecordedColor();
                        if (recordedColor != null) {
                            int iIntValue = recordedColor.intValue();
                            if (NavigationBarController.DEBUG_TRACE) {
                                Trace.traceEnd(8L);
                            }
                            return iIntValue;
                        }
                    } else {
                        view.setRecordedColor(null);
                    }
                } else {
                    Integer recordedColor2 = view.getRecordedColor();
                    if (recordedColor2 != null) {
                        int iIntValue2 = recordedColor2.intValue();
                        if (NavigationBarController.DEBUG_TRACE) {
                            Trace.traceEnd(8L);
                        }
                        return iIntValue2;
                    }
                }
                createRenderSource();
                if (NavigationBarController.DEBUG_TRACE) {
                    Trace.traceBegin(8L, "drawNoChildren");
                }
                sTempCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
                sTempMatrix.reset();
                int saveCount = sTempCanvas.save();
                float translateY = (height - 10) - 15;
                sTempMatrix.postTranslate(0.0f, -translateY);
                sTempCanvas.setMatrix(sTempMatrix);
                boolean isCenterImageView = false;
                if (!isImageView) {
                    view.drawNoChildren(sTempCanvas, false);
                } else if (isBottomBar) {
                    isCenterImageView = bound.left > 5 && bound.right < decorWidth + (-5);
                    if (!isCenterImageView) {
                        Drawable background = view.getBackground();
                        if (background != null) {
                            view.drawNoChildren(sTempCanvas, true);
                        } else {
                            view.drawNoChildren(sTempCanvas, false);
                        }
                    }
                } else if (isNonFillUp) {
                    view.drawNoChildren(sTempCanvas, true);
                } else {
                    view.drawNoChildren(sTempCanvas, false);
                }
                if (saveCount >= 1) {
                    sTempCanvas.restoreToCount(saveCount);
                }
                if (NavigationBarController.DEBUG_TRACE) {
                    Trace.traceEnd(8L);
                }
                if (NavigationBarController.DEBUG_TRACE) {
                    Trace.traceBegin(8L, "measureColor");
                }
                int color = isCenterImageView ? 0 : getMeasureColor(sTempBitmap, width, decorWidth);
                if (NavigationBarController.DEBUG_TRACE) {
                    Trace.traceEnd(8L);
                }
                int resultColor = color;
                if (isNeedRecordColor) {
                    Integer recordColor = new Integer(color);
                    view.setRecordedColor(recordColor);
                }
                if (NavigationBarController.DEBUG) {
                    VLog.d(TAG, "test measure color Controller DrawableUtils getColorFromView isWebView: " + isWebView + ", isImageView: " + isImageView + ", isCenterImageView: " + isCenterImageView + ", isNonFillUp: " + isNonFillUp + ", color: " + color + ", alpha: " + Color.alpha(color) + ", isNeedRecordColor: " + isNeedRecordColor + ", resultColor: " + resultColor + ", width: " + width + ", height: " + height + ", vWidth: " + view.getWidth() + ", vHeight: " + view.getHeight() + ", view = " + view.getClass().getSimpleName() + ", colorCount: " + MEASURE_COLOR_COUNT + ", mHandle: " + mHandle);
                }
                return resultColor;
            }
            if (NavigationBarController.DEBUG_TRACE) {
                Trace.traceEnd(8L);
            }
            return 0;
        } finally {
            if (NavigationBarController.DEBUG_TRACE) {
                Trace.traceEnd(8L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void initNativeInstance() {
        long handle = nativeCreate();
        if (NavigationBarController.DEBUG) {
            nativeSetDebugState(handle, true);
        } else {
            nativeSetDebugState(handle, false);
        }
        nativeSetViewImageData(handle, sViewBitmap, 100, 10);
        nativeSetBlendImageData(handle, sViewColorBitmap, 1, 1);
        mNeedChangeRenderSource = true;
        mHandle = handle;
    }

    private static void createRenderSource() {
        if (sTempBitmap == null) {
            sTempBitmap = Bitmap.createBitmap(100, 10, Bitmap.Config.ARGB_8888);
            sTempCanvas = new Canvas(sTempBitmap);
            sTempCanvas.setHwFeaturesInSwModeEnabled(true);
            sTempMatrix = new Matrix();
            MEASURE_COLOR_COUNT = NavigationBarController.SAMPLE_COLOR_COUNT;
            DISCARD_COLOR_COUNT = MEASURE_COLOR_COUNT >> 1;
        }
        if (sTempColorBitmap == null) {
            sTempColorBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            sTempColorCanvas = new Canvas(sTempColorBitmap);
            sTempColorCanvas.setHwFeaturesInSwModeEnabled(true);
            if (NavigationBarController.IMMERSIVE_PERFORMANCE_OPTIMIZE) {
                mInitializeNativeThread.start();
            }
        }
        if (NavigationBarController.IMMERSIVE_PERFORMANCE_OPTIMIZE) {
            changeRenderSource();
        }
    }

    private static void changeRenderSource() {
        if (mNeedChangeRenderSource) {
            if (sTempBitmap != null) {
                sTempBitmap.recycle();
                sTempBitmap = null;
            }
            sTempBitmap = sViewBitmap;
            sTempCanvas = sViewCanvas;
            if (sTempColorBitmap != null) {
                sTempColorBitmap.recycle();
                sTempColorBitmap = null;
            }
            sTempColorBitmap = sViewColorBitmap;
            sTempColorCanvas = sViewColorCanvas;
            mNeedChangeRenderSource = false;
        }
    }

    private static class ColorInfo {
        long dis;
        int index;
        boolean isDiscard;

        private ColorInfo() {
        }
    }

    private static int getMeasureColor(Bitmap bitmap, int viewWidth, int decorWidth) {
        int neededWidth;
        int measureColorCount;
        int halfSampleColorCount;
        long sumG;
        int measureColorCount2;
        int length;
        String str;
        String str2;
        long colorB;
        long colorG;
        long colorA;
        int aveA;
        int aveG;
        int aveB;
        long[] distance;
        ColorInfo[] colorList;
        String str3;
        String str4;
        ColorInfo[] colorList2;
        int width;
        if (bitmap == null || bitmap.isRecycled() || viewWidth <= 0) {
            return 0;
        }
        int width2 = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width2 > 0 && height > 0) {
            int measureColorCount3 = MEASURE_COLOR_COUNT;
            int discardColorCount = DISCARD_COLOR_COUNT;
            boolean isOperateByNative = (mHandle == 0 || mNeedChangeRenderSource) ? false : true;
            int threshold = 3;
            if (viewWidth <= 3) {
                if (NavigationBarController.IMMERSIVE_PERFORMANCE_OPTIMIZE && isOperateByNative) {
                    return nativeGetViewImagePixel(mHandle, 1, 1);
                }
                return bitmap.getPixel(1, 1);
            }
            if (viewWidth >= 100) {
                neededWidth = 100;
                measureColorCount = measureColorCount3;
                halfSampleColorCount = discardColorCount;
            } else {
                int visibleDataLen = viewWidth * 10;
                int halfSampleColorCount2 = MEASURE_COLOR_COUNT >> 1;
                if (visibleDataLen < halfSampleColorCount2) {
                    int discardColorCount2 = visibleDataLen >> 1;
                    neededWidth = viewWidth;
                    measureColorCount = visibleDataLen;
                    halfSampleColorCount = discardColorCount2;
                } else {
                    int discardColorCount3 = halfSampleColorCount2 >> 1;
                    neededWidth = viewWidth;
                    measureColorCount = halfSampleColorCount2;
                    halfSampleColorCount = discardColorCount3;
                }
            }
            if (!NavigationBarController.IMMERSIVE_PERFORMANCE_OPTIMIZE || !isOperateByNative) {
                int discardColorCount4 = halfSampleColorCount;
                int stride = (neededWidth * 10) / measureColorCount;
                int[] pixels = new int[neededWidth * height];
                int measureColorCount4 = measureColorCount;
                int measureColorCount5 = neededWidth;
                int neededWidth2 = neededWidth;
                bitmap.getPixels(pixels, 0, neededWidth, 0, 0, measureColorCount5, height);
                long sumB = 0;
                long sumA = 0;
                int end = neededWidth2 * height;
                int length2 = measureColorCount4;
                boolean z = NavigationBarController.DEBUG;
                long sumR = 0;
                String str5 = TAG;
                if (z) {
                    sumG = 0;
                    measureColorCount2 = measureColorCount4;
                    VLog.d(TAG, "test measure color DrawableUtils getMeasureColor width: " + width2 + ", height: " + height + ", length: " + length2 + ", neededWidth: " + neededWidth2 + ", measureColorCount: " + measureColorCount2 + ", discardColorCount: " + discardColorCount4 + ", stride: " + stride);
                } else {
                    sumG = 0;
                    measureColorCount2 = measureColorCount4;
                }
                long[] components = new long[length2 * 4];
                ColorInfo[] colorList3 = new ColorInfo[length2];
                int measureColorCount6 = 0;
                while (true) {
                    int neededWidth3 = neededWidth2;
                    if (measureColorCount6 >= end) {
                        length = length2;
                        str = str5;
                        str2 = "test measure color DrawableUtils getMeasureColor index: ";
                        colorB = sumA;
                        colorG = sumR;
                        colorA = sumG;
                        break;
                    }
                    int end2 = end;
                    int end3 = pixels[measureColorCount6];
                    if (!NavigationBarController.DEBUG) {
                        width = width2;
                    } else {
                        width = width2;
                        VLog.d(str5, "test measure color DrawableUtils getMeasureColor index: " + measureColorCount6 + ", color: " + end3);
                    }
                    int height2 = height;
                    long colorA2 = Color.alpha(end3);
                    boolean isOperateByNative2 = isOperateByNative;
                    int threshold2 = threshold;
                    long colorR = Color.red(end3);
                    str2 = "test measure color DrawableUtils getMeasureColor index: ";
                    long colorG2 = Color.green(end3);
                    str = str5;
                    length = length2;
                    long colorB2 = Color.blue(end3);
                    sumA += colorA2;
                    sumR += colorR;
                    sumG += colorG2;
                    long sumB2 = sumB + colorB2;
                    int newIndex = (measureColorCount6 - 0) / stride;
                    int index = newIndex * 4;
                    int newIndex2 = index + 4;
                    if (newIndex2 > components.length) {
                        colorB = sumA;
                        colorG = sumR;
                        colorA = sumG;
                        sumB = sumB2;
                        break;
                    }
                    components[index] = colorA2;
                    components[index + 1] = colorR;
                    components[index + 2] = colorG2;
                    components[index + 3] = colorB2;
                    measureColorCount6 += stride;
                    neededWidth2 = neededWidth3;
                    end = end2;
                    width2 = width;
                    height = height2;
                    isOperateByNative = isOperateByNative2;
                    threshold = threshold2;
                    str5 = str;
                    length2 = length;
                    sumB = sumB2;
                }
                int length3 = length;
                float inverse = 1.0f / length3;
                int aveA2 = (int) (colorB * inverse);
                int aveR = (int) (colorG * inverse);
                int aveG2 = (int) (colorA * inverse);
                int aveB2 = (int) (sumB * inverse);
                long[] distance2 = new long[length3];
                int i = 0;
                while (i < length3) {
                    int index2 = i * 4;
                    long colorA3 = components[index2];
                    long colorR2 = components[index2 + 1];
                    long colorG3 = components[index2 + 2];
                    long colorB3 = components[index2 + 3];
                    long sumR2 = colorG;
                    long sumG2 = colorA;
                    long sumG3 = aveR;
                    long dis = Math.abs(colorA3 - aveA2) + Math.abs(colorR2 - sumG3) + Math.abs(colorG3 - aveG2) + Math.abs(colorB3 - aveB2);
                    distance2[i] = dis;
                    ColorInfo info = new ColorInfo();
                    info.isDiscard = false;
                    info.index = i;
                    info.dis = dis;
                    colorList3[i] = info;
                    i++;
                    colorG = sumR2;
                    colorA = sumG2;
                }
                Arrays.sort(distance2);
                int[] discardIndex = new int[discardColorCount4];
                int index3 = 0;
                int k = length3 - discardColorCount4;
                while (k < length3) {
                    long dis2 = distance2[k];
                    int t = 0;
                    while (true) {
                        if (t >= length3) {
                            aveG = aveG2;
                            aveB = aveB2;
                            distance = distance2;
                            colorList = colorList3;
                            str3 = str2;
                            str4 = str;
                            break;
                        }
                        aveG = aveG2;
                        ColorInfo info2 = colorList3[t];
                        aveB = aveB2;
                        if (info2.isDiscard) {
                            distance = distance2;
                            colorList2 = colorList3;
                        } else {
                            distance = distance2;
                            ColorInfo[] colorList4 = colorList3;
                            if (info2.dis != dis2) {
                                colorList2 = colorList4;
                            } else {
                                discardIndex[index3] = info2.index;
                                if (!NavigationBarController.DEBUG) {
                                    colorList = colorList4;
                                    str3 = str2;
                                    str4 = str;
                                } else {
                                    str3 = str2;
                                    colorList = colorList4;
                                    str4 = str;
                                    VLog.d(str4, str3 + index3 + ", discardIndex: " + discardIndex[index3]);
                                }
                                index3++;
                                info2.isDiscard = true;
                            }
                        }
                        t++;
                        str = str;
                        str2 = str2;
                        colorList3 = colorList2;
                        aveG2 = aveG;
                        aveB2 = aveB;
                        distance2 = distance;
                    }
                    k++;
                    str = str4;
                    str2 = str3;
                    colorList3 = colorList;
                    aveG2 = aveG;
                    aveB2 = aveB;
                    distance2 = distance;
                }
                String str6 = str;
                long sumA2 = 0;
                long sumR3 = 0;
                long sumG4 = 0;
                int index4 = 0;
                int i2 = 0;
                long sumB3 = 0;
                while (i2 < length3) {
                    boolean isDiscard = false;
                    int index5 = index4;
                    int index6 = 0;
                    while (true) {
                        if (index6 >= discardColorCount4) {
                            aveA = aveA2;
                            break;
                        }
                        aveA = aveA2;
                        if (i2 != discardIndex[index6]) {
                            index6++;
                            aveA2 = aveA;
                        } else {
                            isDiscard = true;
                            break;
                        }
                    }
                    if (isDiscard) {
                        index4 = index5;
                    } else {
                        index4 = i2 * 4;
                        long colorA4 = components[index4];
                        long colorR3 = components[index4 + 1];
                        long colorG4 = components[index4 + 2];
                        long colorB4 = components[index4 + 3];
                        sumA2 += colorA4;
                        sumR3 += colorR3;
                        sumG4 += colorG4;
                        sumB3 += colorB4;
                    }
                    i2++;
                    aveA2 = aveA;
                }
                float inverse2 = 1.0f / (length3 - discardColorCount4);
                int aveR2 = (int) (sumR3 * inverse2);
                int resultColor = Color.argb((int) (sumA2 * inverse2), aveR2, (int) (sumG4 * inverse2), (int) (sumB3 * inverse2));
                if (NavigationBarController.DEBUG) {
                    VLog.d(str6, "test measure color DrawableUtils getMeasureColor resultColor: " + resultColor);
                }
                return resultColor;
            }
            int discardColorCount5 = halfSampleColorCount;
            int discardColorCount6 = measureColorCount;
            int rColor = nativeMeasureViewColor(mHandle, neededWidth, height, discardColorCount6, discardColorCount5);
            return rColor;
        }
        return 0;
    }

    public static boolean isFullColor(int color) {
        int colorA = Color.alpha(color);
        if (colorA > 60) {
            float saturation = getSaturation(color);
            if (saturation > MAX_SATURATION_THRESHOLD) {
                return true;
            }
            return false;
        }
        return false;
    }

    public static int adjustFullColor(int color) {
        int colorA = Color.alpha(color);
        int colorR = Color.red(color);
        int colorG = Color.green(color);
        int colorB = Color.blue(color);
        int minComponent = Math.min(Math.min(colorR, colorG), colorB);
        int result = Color.argb(colorA, minComponent, minComponent, minComponent);
        return result;
    }

    public static boolean isDarkColor(int color) {
        int colorA = Color.alpha(color);
        int colorR = Color.red(color);
        int colorG = Color.green(color);
        int colorB = Color.blue(color);
        if (colorA <= 60) {
            return true;
        }
        int bright = Math.max(Math.max(colorR, colorG), colorB);
        if (bright <= 60) {
            return true;
        }
        return false;
    }

    public static int getBright(int color) {
        int colorR = Color.red(color);
        int colorG = Color.green(color);
        int colorB = Color.blue(color);
        int bright = Math.max(Math.max(colorR, colorG), colorB);
        return bright;
    }

    public static float getSaturation(int color) {
        int colorA = Color.alpha(color);
        int colorR = Color.red(color);
        int colorG = Color.green(color);
        int colorB = Color.blue(color);
        if (colorA <= 0) {
            return 0.0f;
        }
        int minComponent = Math.min(Math.min(colorR, colorG), colorB);
        int maxComponent = Math.max(Math.max(colorR, colorG), colorB);
        if (maxComponent <= 0) {
            return 0.0f;
        }
        float saturation = (maxComponent - minComponent) / maxComponent;
        float saturation2 = colorA;
        return (saturation2 / 255.0f) * saturation;
    }

    public static int distance(int dstColor, int srcColor) {
        int dstA = Color.alpha(dstColor);
        int dstR = Color.red(dstColor);
        int dstG = Color.green(dstColor);
        int dstB = Color.blue(dstColor);
        int srcA = Color.alpha(srcColor);
        int srcR = Color.red(srcColor);
        int srcG = Color.green(srcColor);
        int srcB = Color.blue(srcColor);
        int dis = Math.abs(dstA - srcA) + Math.abs(dstR - srcR) + Math.abs(dstG - srcG) + Math.abs(dstB - srcB);
        return dis;
    }

    private static int blendColor(int srcColor, int maskColor, float ratio) {
        if (ratio == 0.0f) {
            return srcColor;
        }
        if (sTempBlendColorBitmap == null) {
            sTempBlendColorBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            sTempBlendColorCanvas = new Canvas(sTempBlendColorBitmap);
            sTempBlendColorCanvas.setHwFeaturesInSwModeEnabled(true);
            sTempBlendColorCanvas.setNightMode(0);
        }
        sTempBlendColorCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
        sTempBlendColorCanvas.drawColor(srcColor);
        sTempBlendColorCanvas.drawColor(maskColor);
        sTempBlendColorBitmap.getPixels(sTempBlendColorPixels, 0, 1, 0, 0, 1, 1);
        int resultColor = sTempBlendColorPixels[0];
        if (NavigationBarController.DEBUG) {
            VLog.i(TAG, "test measure color Controller overlayMask maskColor: " + Integer.toHexString(maskColor) + ", ratio: " + ratio + ", srcColor: " + Integer.toHexString(srcColor) + ", resultColor: " + Integer.toHexString(resultColor) + ", colorA: " + Color.alpha(resultColor));
        }
        return resultColor;
    }

    public static synchronized void blendColors(ArrayList<MaskLayerInfo> maskList, ArrayList<MaskLayerInfo> resultList) {
        int size;
        int colorBeforeLastBlend;
        boolean isNeedDivideRegion;
        int colorBeforeLastBlend2;
        MaskLayerInfo[] relatedMaskInfos;
        int j;
        MaskLayerInfo blendedInfo;
        MaskLayerInfo nextMask;
        boolean isNeedBlend;
        int index;
        Rect lastMaskBound;
        ArrayList<MaskLayerInfo> arrayList = maskList;
        synchronized (DrawableUtils.class) {
            if (arrayList != null) {
                if (maskList.size() > 0 && resultList != null) {
                    int size2 = maskList.size();
                    if (NavigationBarController.DEBUG) {
                        VLog.i(TAG, "test measure color Controller NavigationBar blendMask before blend list size: " + size2);
                    }
                    createRenderSource();
                    boolean isOperateByNative = (mHandle == 0 || mNeedChangeRenderSource) ? false : true;
                    int i = 0;
                    while (i < size2) {
                        MaskLayerInfo info = arrayList.get(i);
                        if (!info.isValidColor) {
                            size = size2;
                        } else {
                            if (i == 0) {
                                resultList.add(info);
                                size = size2;
                            } else {
                                int validIndex = i;
                                Rect bounds = info.bound;
                                int resultSize = resultList.size();
                                MaskLayerInfo[] relatedMaskInfos2 = new MaskLayerInfo[i];
                                int index2 = 0;
                                for (int j2 = validIndex - 1; j2 >= 0; j2--) {
                                    MaskLayerInfo mask = arrayList.get(j2);
                                    if (mask != null && !mask.isValidColor && isCoverRegion(bounds, mask.bound)) {
                                        relatedMaskInfos2[index2] = mask;
                                        index2++;
                                    }
                                }
                                if (index2 == 0) {
                                    resultList.add(info);
                                    size = size2;
                                } else {
                                    MaskLayerInfo[] blendedMaskInfos = new MaskLayerInfo[index2];
                                    int j3 = 0;
                                    if (0 >= index2) {
                                        size = size2;
                                        colorBeforeLastBlend = validIndex;
                                    } else {
                                        MaskLayerInfo currMask = relatedMaskInfos2[0];
                                        size = size2;
                                        sTempColorCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
                                        int colorBeforeLastBlend3 = 0;
                                        Rect lastMaskBound2 = null;
                                        if (index2 != 1) {
                                            isNeedDivideRegion = false;
                                        } else {
                                            lastMaskBound2 = currMask.bound;
                                            if (lastMaskBound2.left <= info.bound.left && lastMaskBound2.right >= info.bound.right) {
                                                isNeedDivideRegion = false;
                                                colorBeforeLastBlend3 = 0;
                                            } else {
                                                isNeedDivideRegion = true;
                                                colorBeforeLastBlend3 = info.maskColor;
                                            }
                                        }
                                        boolean isNeedDivideRegion2 = isNeedDivideRegion;
                                        if (info.maskColor == 0) {
                                            colorBeforeLastBlend2 = colorBeforeLastBlend3;
                                        } else {
                                            Canvas canvas = sTempColorCanvas;
                                            colorBeforeLastBlend2 = colorBeforeLastBlend3;
                                            int colorBeforeLastBlend4 = info.maskColor;
                                            canvas.drawColor(colorBeforeLastBlend4);
                                        }
                                        sTempColorCanvas.drawColor(currMask.maskColor);
                                        blendedMaskInfos[0] = currMask;
                                        boolean isNeedBlend2 = true;
                                        boolean isNeedDivideRegion3 = isNeedDivideRegion2;
                                        Rect rect = lastMaskBound2;
                                        int k = 0 + 1;
                                        int colorBeforeLastBlend5 = colorBeforeLastBlend2;
                                        colorBeforeLastBlend = validIndex;
                                        Rect lastMaskBound3 = rect;
                                        while (k < index2) {
                                            MaskLayerInfo currMask2 = relatedMaskInfos2[k];
                                            Rect bounds2 = bounds;
                                            int t = 0;
                                            while (true) {
                                                if (t >= index2) {
                                                    relatedMaskInfos = relatedMaskInfos2;
                                                    j = j3;
                                                    blendedInfo = currMask2;
                                                    nextMask = currMask;
                                                    isNeedBlend = isNeedBlend2;
                                                    break;
                                                }
                                                MaskLayerInfo blendedInfo2 = blendedMaskInfos[t];
                                                relatedMaskInfos = relatedMaskInfos2;
                                                if (blendedInfo2 != null) {
                                                    j = j3;
                                                    blendedInfo = currMask2;
                                                    nextMask = currMask;
                                                    if (!isCoverRegion(blendedInfo2.bound, blendedInfo.bound)) {
                                                        isNeedBlend = false;
                                                        break;
                                                    }
                                                } else {
                                                    j = j3;
                                                    blendedInfo = currMask2;
                                                    nextMask = currMask;
                                                }
                                                t++;
                                                currMask = nextMask;
                                                j3 = j;
                                                currMask2 = blendedInfo;
                                                relatedMaskInfos2 = relatedMaskInfos;
                                            }
                                            if (isNeedBlend) {
                                                if (k != index2 - 1) {
                                                    index = index2;
                                                    isNeedBlend2 = isNeedBlend;
                                                } else {
                                                    lastMaskBound3 = blendedInfo.bound;
                                                    if (lastMaskBound3.left > info.bound.left || lastMaskBound3.right < info.bound.right) {
                                                        if (!NavigationBarController.IMMERSIVE_PERFORMANCE_OPTIMIZE || !isOperateByNative) {
                                                            lastMaskBound = lastMaskBound3;
                                                            index = index2;
                                                            isNeedBlend2 = isNeedBlend;
                                                            sTempColorBitmap.getPixels(sTempColorPixels, 0, 1, 0, 0, 1, 1);
                                                        } else {
                                                            index = index2;
                                                            isNeedBlend2 = isNeedBlend;
                                                            lastMaskBound = lastMaskBound3;
                                                            sTempColorPixels[0] = nativeGetBlendImagePixel(mHandle, 1, 1);
                                                        }
                                                        isNeedDivideRegion3 = true;
                                                        colorBeforeLastBlend5 = sTempColorPixels[0];
                                                        lastMaskBound3 = lastMaskBound;
                                                    } else {
                                                        index = index2;
                                                        isNeedBlend2 = isNeedBlend;
                                                    }
                                                }
                                                sTempColorCanvas.drawColor(blendedInfo.maskColor);
                                                blendedMaskInfos[k] = blendedInfo;
                                            } else {
                                                index = index2;
                                                isNeedBlend2 = true;
                                            }
                                            k++;
                                            index2 = index;
                                            relatedMaskInfos2 = relatedMaskInfos;
                                            currMask = nextMask;
                                            bounds = bounds2;
                                            j3 = j;
                                        }
                                        int leftAfterLastBlend = info.bound.left;
                                        int rightAfterLastBlend = info.bound.right;
                                        if (isNeedDivideRegion3) {
                                            if (lastMaskBound3.left > info.bound.left) {
                                                MaskLayerInfo result = new MaskLayerInfo();
                                                result.view = info.view;
                                                result.bound = new Rect(info.bound.left, info.bound.top, lastMaskBound3.left, info.bound.bottom);
                                                result.maskColor = colorBeforeLastBlend5;
                                                leftAfterLastBlend = lastMaskBound3.left;
                                                resultList.add(result);
                                            }
                                            if (lastMaskBound3.right < info.bound.right) {
                                                MaskLayerInfo result2 = new MaskLayerInfo();
                                                result2.view = info.view;
                                                result2.bound = new Rect(lastMaskBound3.right, info.bound.top, info.bound.right, info.bound.bottom);
                                                result2.maskColor = colorBeforeLastBlend5;
                                                rightAfterLastBlend = lastMaskBound3.right;
                                                resultList.add(result2);
                                                leftAfterLastBlend = leftAfterLastBlend;
                                            }
                                        }
                                        boolean isNeedDivideRegion4 = NavigationBarController.IMMERSIVE_PERFORMANCE_OPTIMIZE;
                                        if (isNeedDivideRegion4 && isOperateByNative) {
                                            sTempColorPixels[0] = nativeGetBlendImagePixel(mHandle, 1, 1);
                                        } else {
                                            sTempColorBitmap.getPixels(sTempColorPixels, 0, 1, 0, 0, 1, 1);
                                        }
                                        MaskLayerInfo resultInfo = new MaskLayerInfo();
                                        resultInfo.view = info.view;
                                        resultInfo.bound = new Rect(leftAfterLastBlend, info.bound.top, rightAfterLastBlend, info.bound.bottom);
                                        resultInfo.maskColor = sTempColorPixels[0];
                                        resultList.add(resultInfo);
                                    }
                                    if (resultSize >= resultList.size()) {
                                        resultList.add(info);
                                    }
                                }
                            }
                            i++;
                            arrayList = maskList;
                            size2 = size;
                        }
                        if (NavigationBarController.DEBUG) {
                            VLog.i(TAG, "test measure color Controller NavigationBar blendMask blending list index: " + i + ", color = " + Integer.toHexString(info.maskColor) + ", bound = " + info.bound + ", result list size: " + resultList.size());
                        }
                        i++;
                        arrayList = maskList;
                        size2 = size;
                    }
                    if (NavigationBarController.DEBUG) {
                        for (int i2 = 0; i2 < resultList.size(); i2++) {
                            MaskLayerInfo info2 = resultList.get(i2);
                            VLog.i(TAG, "test measure color Controller NavigationBar blendMask after blend result index: " + i2 + ", bound: " + info2.bound + ", color: " + Integer.toHexString(info2.maskColor));
                        }
                    }
                }
            }
        }
    }

    private static boolean isCoverRegion(Rect bound, Rect mask) {
        if (bound == null || mask == null) {
            return false;
        }
        int bCenterX = bound.centerX();
        return (bound.left >= mask.left && bound.right <= mask.right) || (bCenterX > mask.left && bound.right <= mask.right) || ((bound.left >= mask.left && bCenterX < mask.right) || (bound.left <= mask.left && bound.right >= mask.right && mask.width() >= (bound.width() >> 1)));
    }

    static class MaskLayerInfo {
        float blendRatio;
        Rect bound;
        boolean isValidColor;
        int maskColor;
        View view;

        MaskLayerInfo() {
        }
    }

    public static int blendAlpha(int color, float alpha) {
        float srcAlpha = Color.alpha(color) / 255.0f;
        float dstAlpha = srcAlpha * alpha;
        return Color.argb((int) (255.0f * dstAlpha), Color.red(color), Color.green(color), Color.blue(color));
    }

    public static int blendColor(int srcColor, int targetColor) {
        float alpha = Color.alpha(targetColor) / 255.0f;
        return blendColor(srcColor, targetColor, alpha);
    }
}
