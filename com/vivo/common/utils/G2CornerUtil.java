package com.vivo.common.utils;

import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewOutlineProvider;

/* loaded from: classes.dex */
public class G2CornerUtil {
    public static final float DEFAULT_RADIUS = 2.6f;
    private static final String TAG = "G2CornerUtil";

    public static boolean setViewG2Corner(View view, float width, float height, float radius) {
        return setViewG2Corner(view, width, height, radius, true, true, true, true);
    }

    public static boolean setViewG2Corner(View view, float radius) {
        return setViewG2Corner(view, 0.0f, 0.0f, radius, true, true, true, true);
    }

    public static boolean setViewG2Corner(View view, float radius, boolean leftTopCorner, boolean rightTopCorner, boolean rightBottomCorner, boolean leftBottomCorner) {
        return setViewG2Corner(view, 0.0f, 0.0f, radius, leftTopCorner, rightTopCorner, rightBottomCorner, leftBottomCorner);
    }

    public static boolean setViewG2Corner(View view, final float width, final float height, final float radius, final boolean leftTopCorner, final boolean rightTopCorner, final boolean rightBottomCorner, final boolean leftBottomCorner) {
        if (view == null) {
            return false;
        }
        view.setOutlineProvider(new ViewOutlineProvider() { // from class: com.vivo.common.utils.G2CornerUtil.1
            private Path g2Path = new Path();

            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view2, Outline outline) {
                float finalWidth = width <= 0.0f ? view2.getWidth() : width;
                float finalHeight = height <= 0.0f ? view2.getHeight() : height;
                G2CornerUtil.getG2RoundConerPath(this.g2Path, 0.0f, 0.0f, finalWidth, finalHeight, radius, leftTopCorner, rightTopCorner, rightBottomCorner, leftBottomCorner);
                if (this.g2Path.isEmpty()) {
                    outline.setRoundRect(0, 0, (int) finalWidth, (int) finalHeight, radius);
                } else {
                    outline.setPath(this.g2Path);
                    outline.setAlpha(0.99f);
                }
            }
        });
        view.setClipToOutline(radius > 0.0f);
        return true;
    }

    public static Path getNormalCornerPath(Path path, float left, float top, float right, float bottom, float radius, boolean leftTopCorner, boolean rightTopCorner, boolean rightBottomCorner, boolean leftBottomCorner) {
        Path path2;
        float radius2;
        if (path == null) {
            path2 = new Path();
        } else {
            path.reset();
            path2 = path;
        }
        int width = (int) (right - left);
        int height = (int) (bottom - top);
        if (width < 0 || height < 0) {
            VLog.i(TAG, "getNormalCornerPath is  null");
            return null;
        }
        if (radius * 2.0f > width || radius * 2.0f > height) {
            radius2 = Math.min(width, height) / 2.0f;
            VLog.i(TAG, "normal corner path radius max is " + radius2);
        } else {
            radius2 = radius;
        }
        path2.moveTo(left, top + radius2);
        if (leftTopCorner) {
            path2.arcTo(new RectF(left, top, (radius2 * 2.0f) + left, (radius2 * 2.0f) + top), 180.0f, 90.0f);
        } else {
            path2.lineTo(left, top);
            path2.lineTo(left + radius2, top);
        }
        path2.lineTo(right - radius2, top);
        if (rightTopCorner) {
            path2.arcTo(new RectF(right - (radius2 * 2.0f), top, right, (radius2 * 2.0f) + top), 270.0f, 90.0f);
        } else {
            path2.lineTo(right, top);
            path2.lineTo(right, top + radius2);
        }
        path2.lineTo(right, bottom - radius2);
        if (rightBottomCorner) {
            path2.arcTo(new RectF(right - (radius2 * 2.0f), bottom - (radius2 * 2.0f), right, bottom), 0.0f, 90.0f);
        } else {
            path2.lineTo(right, bottom);
            path2.lineTo(right - radius2, bottom);
        }
        path2.lineTo(left + radius2, bottom);
        if (leftBottomCorner) {
            path2.arcTo(new RectF(left, bottom - (radius2 * 2.0f), (2.0f * radius2) + left, bottom), 90.0f, 90.0f);
        } else {
            path2.lineTo(left, bottom);
            path2.lineTo(left, bottom - radius2);
        }
        path2.lineTo(left, top + radius2);
        path2.close();
        return path2;
    }

    public static Path getG2RoundConerPath(Path path, float width, float height, float radius) {
        return getG2RoundConerPath(path, 0.0f, 0.0f, width, height, radius, true, true, true, true);
    }

    public static Path getG2RoundConerPath(float width, float height, float radius) {
        return getG2RoundConerPath(null, 0.0f, 0.0f, width, height, radius, true, true, true, true);
    }

    public static Path getG2RoundConerPath(float width, float height, float radius, boolean topCorner, boolean bottomCorner) {
        return getG2RoundConerPath(null, 0.0f, 0.0f, width, height, radius, topCorner, topCorner, bottomCorner, bottomCorner);
    }

    public static Path getG2RoundConerPath(float left, float top, float right, float bottom, float radius, boolean topCorner, boolean bottomCorner) {
        return getG2RoundConerPath(null, left, top, right, bottom, radius, topCorner, topCorner, bottomCorner, bottomCorner);
    }

    public static Path getG2RoundConerPath(float left, float top, float right, float bottom, float radius) {
        return getG2RoundConerPath(null, left, top, right, bottom, radius, true, true, true, true);
    }

    public static Path getG2RoundConerPath(float left, float top, float right, float bottom, float radius, boolean leftTopCorner, boolean rightTopCorner, boolean rightBottomCorner, boolean leftBottomCorner) {
        return getG2RoundConerPath(null, left, top, right, bottom, radius, leftTopCorner, rightTopCorner, rightBottomCorner, leftBottomCorner);
    }

    public static Path getG2RoundConerPath(Path path, float left, float top, float right, float bottom, float radius, boolean leftTopCorner, boolean rightTopCorner, boolean rightBottomCorner, boolean leftBottomCorner) {
        Path path2;
        String str;
        float f;
        if (path == null) {
            path2 = new Path();
        } else {
            path.reset();
            path2 = path;
        }
        float width = right - left;
        float height = bottom - top;
        if (width < 0.0f || height < 0.0f) {
            String str2 = TAG;
            VLog.i(str2, "getG2RoundConerPath is  null");
            return path2;
        }
        if (radius * 2.6f > width || 2.6f * radius > height) {
            String str3 = TAG;
            VLog.i(str3, "Return to normal rounded corners, g2 corner path radius max is " + radius);
            return getNormalCornerPath(path2, left, top, right, bottom, radius, leftTopCorner, rightTopCorner, rightBottomCorner, leftBottomCorner);
        }
        float rectLineShort = (float) (radius - (radius * Math.cos(0.4363323129985824d)));
        float rectLineLong = (float) (radius - (radius * Math.sin(0.4363323129985824d)));
        float control01 = radius * 0.01f;
        float control55 = radius * 0.55f;
        float newRadius = radius * 1.3f;
        path2.moveTo(left, top + newRadius);
        if (leftTopCorner) {
            str = TAG;
            f = 40.0f;
            path2.cubicTo(left, (top + newRadius) - control55, (left + rectLineShort) - control01, top + rectLineLong, left + rectLineShort, top + rectLineLong);
            path2.arcTo(new RectF(left, top, (radius * 2.0f) + left, (radius * 2.0f) + top), 205.0f, 40.0f);
            path2.cubicTo(left + rectLineLong, (top + rectLineShort) - control01, (left + newRadius) - control55, top, left + newRadius, top);
        } else {
            str = TAG;
            f = 40.0f;
            path2.lineTo(left, top);
            path2.lineTo(left + newRadius, top);
        }
        path2.lineTo(right - newRadius, top);
        if (rightTopCorner) {
            path2.cubicTo((right - newRadius) + control55, top, right - rectLineLong, (top + rectLineShort) - control01, right - rectLineLong, top + rectLineShort);
            path2.arcTo(new RectF(right - (radius * 2.0f), top, right, (radius * 2.0f) + top), 295.0f, f);
            path2.cubicTo((right - rectLineShort) + control01, top + rectLineLong, right, (top + newRadius) - control55, right, top + newRadius);
        } else {
            path2.lineTo(right, top);
            path2.lineTo(right, top + newRadius);
        }
        path2.lineTo(right, bottom - newRadius);
        if (rightBottomCorner) {
            path2.cubicTo(right, (bottom - newRadius) + control55, (right - rectLineShort) + control01, bottom - rectLineLong, right - rectLineShort, bottom - rectLineLong);
            path2.arcTo(new RectF(right - (radius * 2.0f), bottom - (radius * 2.0f), right, bottom), 25.0f, f);
            path2.cubicTo(right - rectLineLong, (bottom - rectLineShort) + control01, (right - newRadius) + control55, bottom, right - newRadius, bottom);
        } else {
            path2.lineTo(right, bottom);
            path2.lineTo(right - newRadius, bottom);
        }
        path2.lineTo(left + newRadius, bottom);
        if (leftBottomCorner) {
            path2.cubicTo((left + newRadius) - control55, bottom, left + rectLineLong, (bottom - rectLineShort) + control01, left + rectLineLong, bottom - rectLineShort);
            path2.arcTo(new RectF(left, bottom - (radius * 2.0f), (radius * 2.0f) + left, bottom), 115.0f, f);
            path2.cubicTo((left + rectLineShort) - control01, bottom - rectLineLong, left, (bottom - newRadius) + control55, left, bottom - newRadius);
        } else {
            path2.lineTo(left, bottom);
            path2.lineTo(left, bottom - newRadius);
        }
        path2.lineTo(left, top + newRadius);
        VLog.i(str, "getG2RoundConerPath is  nonull");
        path2.close();
        return path2;
    }
}
