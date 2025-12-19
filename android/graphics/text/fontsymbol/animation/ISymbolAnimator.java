package android.graphics.text.fontsymbol.animation;

import android.graphics.Matrix;
import android.graphics.text.fontsymbol.FontSymbol;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes.dex */
public interface ISymbolAnimator {
    public static final int ANIM_EASE_IN_BACK = 14;
    public static final int ANIM_EASE_IN_CUBIC = 7;
    public static final int ANIM_EASE_IN_OUT_CUBIC = 9;
    public static final int ANIM_EASE_IN_OUT_QUAD = 6;
    public static final int ANIM_EASE_IN_OUT_QUART = 12;
    public static final int ANIM_EASE_IN_OUT_SINE = 3;
    public static final int ANIM_EASE_IN_QUAD = 4;
    public static final int ANIM_EASE_IN_QUART = 10;
    public static final int ANIM_EASE_IN_SINE = 1;
    public static final int ANIM_EASE_LINEAR = 0;
    public static final int ANIM_EASE_OUT_BACK = 13;
    public static final int ANIM_EASE_OUT_CUBIC = 8;
    public static final int ANIM_EASE_OUT_QUAD = 5;
    public static final int ANIM_EASE_OUT_QUART = 11;
    public static final int ANIM_EASE_OUT_SINE = 2;
    public static final int ANIM_ORDER_ALTERNATE = 2;
    public static final int ANIM_ORDER_NORMAL = 0;
    public static final int ANIM_ORDER_REVERSE = 1;
    public static final int ANIM_TYPE_COLOR_ARGB = 6;
    public static final int ANIM_TYPE_DELAY_FRAME = 5;
    public static final int ANIM_TYPE_ROTATE_Z = 4;
    public static final int ANIM_TYPE_SCALE = 7;
    public static final int ANIM_TYPE_SCALE_X = 2;
    public static final int ANIM_TYPE_SCALE_Y = 3;
    public static final int ANIM_TYPE_TRANSLATE_X = 0;
    public static final int ANIM_TYPE_TRANSLATE_Y = 1;
    public static final int ONE_SECOND_FRAME_COUNT = 60;

    int direct(List<FontSymbol> list, List<List<FrameData>> list2);

    boolean isStopKeepEndFrame();

    void setLayerPlayOrderReverse(boolean z);

    void setPlayComposeAnim(boolean z);

    public static class AnimUtils {
        private AnimUtils() {
        }

        public static List<FrameData> generateAnimListByDirection(List<FrameData> list, int directionType, int playTimes) {
            List<FrameData> newList = new ArrayList<>(list.size() * playTimes);
            List<FrameData> normalList = new ArrayList<>(list);
            List<FrameData> reverseList = new ArrayList<>(list);
            Collections.reverse(reverseList);
            for (int i = 0; i < playTimes; i++) {
                switch (directionType) {
                    case 0:
                        newList.addAll(normalList);
                        break;
                    case 1:
                        newList.addAll(reverseList);
                        break;
                    case 2:
                        newList.addAll(i % 2 == 0 ? normalList : reverseList);
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid direction type: " + directionType);
                }
            }
            return newList;
        }

        public static int colorOverlay(int color1, int color2) {
            int color1R = (color1 >> 16) & 255;
            int color1G = (color1 >> 8) & 255;
            int color1B = color1 & 255;
            int color1A = (color1 >> 24) & 255;
            int color2R = (color2 >> 16) & 255;
            int color2G = (color2 >> 8) & 255;
            int color2B = color2 & 255;
            int color2A = (color2 >> 24) & 255;
            return ((color1A + color2A) << 24) | ((color1R + color2R) << 16) | ((color1G + color2G) << 8) | (color1B + color2B);
        }

        public static int transAlpha(int mainColor, int alpha) {
            if (alpha != 255) {
                int alpha1 = (mainColor >> 24) & 255;
                int alpha2 = 255 & (alpha >> 24);
                double alpha1Percentage = alpha1 / 255.0d;
                double alpha2Percentage = alpha2 / 255.0d;
                double combinedAlphaPercentage = alpha1Percentage * alpha2Percentage;
                int combinedAlpha = (int) (255.0d * combinedAlphaPercentage);
                return (combinedAlpha << 24) | (16777215 & mainColor);
            }
            return mainColor;
        }

        public static int getFrameCountByTime(float time) {
            return (int) (60.0f * time);
        }
    }

    public static class FrameData {
        private float scaleX = 1.0f;
        private float scaleY = 1.0f;
        private float translateX = 0.0f;
        private float translateY = 0.0f;
        private float rotateZ = 0.0f;
        private boolean isShow = true;
        private int argb = -16777216;

        public float getScaleX() {
            return this.scaleX;
        }

        public void setScaleX(float scaleX) {
            this.scaleX = scaleX;
        }

        public float getScaleY() {
            return this.scaleY;
        }

        public void setScaleY(float scaleY) {
            this.scaleY = scaleY;
        }

        public float getTranslateX() {
            return this.translateX;
        }

        public void setTranslateX(float translateX) {
            this.translateX = translateX;
        }

        public float getTranslateY() {
            return this.translateY;
        }

        public void setTranslateY(float translateY) {
            this.translateY = translateY;
        }

        public float getRotateZ() {
            return this.rotateZ;
        }

        public void setRotateZ(float rotateZ) {
            this.rotateZ = rotateZ;
        }

        public boolean isShow() {
            return this.isShow;
        }

        public void setShow(boolean show) {
            this.isShow = show;
        }

        public int getArgb() {
            return this.argb;
        }

        public void setArgb(int argb) {
            this.argb = argb;
        }

        public void copy(FrameData frameData) {
            this.scaleX = frameData.scaleX;
            this.scaleY = frameData.scaleY;
            this.translateX = frameData.translateX;
            this.translateY = frameData.translateY;
            this.rotateZ = frameData.rotateZ;
            this.isShow = frameData.isShow;
            this.argb = frameData.argb;
        }

        public FrameData cloneFrameData() {
            FrameData newData = new FrameData();
            newData.copy(this);
            return newData;
        }

        public boolean getMatrix(Matrix m, int width, int height) {
            if (!this.isShow) {
                return false;
            }
            m.reset();
            float centerX = width / 2.0f;
            float centerY = height / 2.0f;
            m.setScale(this.scaleX, this.scaleY, centerX, centerY);
            m.postTranslate(this.translateX, this.translateY);
            m.postRotate(this.rotateZ, centerX, centerY);
            return true;
        }
    }
}
