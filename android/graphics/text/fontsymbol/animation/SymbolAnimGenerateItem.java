package android.graphics.text.fontsymbol.animation;

import android.graphics.text.fontsymbol.animation.ISymbolAnimator;
import android.view.animation.Interpolator;

/* loaded from: classes.dex */
public class SymbolAnimGenerateItem implements ISymbolTween {
    private static final int FLOAT_TO_INT_RATE = 1000;
    private int easeType;
    private int endValue;
    private int frameOffset;
    int thisType = 0;
    int runFrameCnt = 30;
    float anchorX = 0.0f;
    float anchorY = 0.0f;
    private ISymbolAnimator.FrameData preFrameData = null;

    public SymbolAnimGenerateItem setAnimType(int type) {
        this.thisType = type;
        return this;
    }

    public SymbolAnimGenerateItem setRunFrameCount(int newFrameCnt) {
        this.runFrameCnt = newFrameCnt;
        return this;
    }

    public SymbolAnimGenerateItem setAnimAnchor(float x, float y) {
        this.anchorX = x;
        this.anchorY = y;
        return this;
    }

    public SymbolAnimGenerateItem setEndValue(float paramIn) {
        this.endValue = toIntValue(paramIn);
        return this;
    }

    public SymbolAnimGenerateItem setEndValueColor(int paramIn) {
        this.endValue = paramIn;
        return this;
    }

    private static int toIntValue(float value) {
        return Math.round(1000.0f * value);
    }

    private static float toFloatValue(int value) {
        return value / 1000.0f;
    }

    private void setAnimFrameData(ISymbolAnimator.FrameData frameData, float proportion) {
        switch (this.thisType) {
            case 0:
                frameData.setTranslateX(calculateInterpolatedValue(this.preFrameData.getTranslateX(), proportion));
                break;
            case 1:
                frameData.setTranslateY(calculateInterpolatedValue(this.preFrameData.getTranslateY(), proportion));
                break;
            case 2:
                frameData.setScaleX(calculateInterpolatedValue(this.preFrameData.getScaleX(), proportion));
                break;
            case 3:
                frameData.setScaleY(calculateInterpolatedValue(this.preFrameData.getScaleY(), proportion));
                break;
            case 4:
                frameData.setRotateZ(calculateInterpolatedValue(this.preFrameData.getRotateZ(), proportion));
                break;
            case 6:
                int endColor = calculateColor(this.preFrameData.getArgb(), this.endValue, proportion);
                frameData.setShow(((-16777216) & endColor) != 0);
                frameData.setArgb(endColor);
                break;
            case 7:
                frameData.setScaleX(calculateInterpolatedValue(this.preFrameData.getScaleX(), proportion));
                frameData.setScaleY(calculateInterpolatedValue(this.preFrameData.getScaleY(), proportion));
                break;
        }
    }

    private float calculateInterpolatedValue(float startValue, float proportion) {
        return toFloatValue((int) (((this.endValue - toIntValue(startValue)) * proportion) + toIntValue(startValue)));
    }

    private int calculateColor(int startColor, int endColor, float proportion) {
        int startR = (startColor >> 16) & 255;
        int startG = (startColor >> 8) & 255;
        int startB = startColor & 255;
        int startA = (startColor >> 24) & 255;
        int endR = (endColor >> 16) & 255;
        int endG = (endColor >> 8) & 255;
        int endB = endColor & 255;
        int endA = (endColor >> 24) & 255;
        return (((int) (startA + ((endA - startA) * proportion))) << 24) | (((int) (startR + ((endR - startR) * proportion))) << 16) | (((int) (startG + ((endG - startG) * proportion))) << 8) | ((int) (startB + ((endB - startB) * proportion)));
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void getFrameData(float frameIndex, ISymbolAnimator.FrameData frameData) {
        float tempFrameIndex = (frameIndex - this.frameOffset) + 1.0f;
        if (this.preFrameData == null || tempFrameIndex <= 0.0f || tempFrameIndex > this.runFrameCnt) {
            return;
        }
        int trueRunFrame = Math.max(1, this.runFrameCnt);
        Interpolator interpolator = InterpolatorUtils.getInterpolator(this.easeType);
        float proportion = interpolator.getInterpolation(tempFrameIndex / trueRunFrame);
        setAnimFrameData(frameData, proportion);
    }

    public void setRunFrame(int frameCnt) {
        this.runFrameCnt = frameCnt;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void setFrameOffset(int offset) {
        this.frameOffset = offset;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public int getFrameOffset() {
        return this.frameOffset;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public int getRunFrameCnt() {
        return this.runFrameCnt;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void setEase(int ease) {
        this.easeType = ease;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public int getEase() {
        return this.easeType;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void setPreFrameData(ISymbolAnimator.FrameData frameData) {
        if (this.preFrameData == null) {
            this.preFrameData = frameData;
        }
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void resetGeneratedAnim() {
    }
}
