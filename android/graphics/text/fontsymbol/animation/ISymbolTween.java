package android.graphics.text.fontsymbol.animation;

import android.graphics.text.fontsymbol.animation.ISymbolAnimator;

/* loaded from: classes.dex */
public interface ISymbolTween {
    int getEase();

    void getFrameData(float f, ISymbolAnimator.FrameData frameData);

    int getFrameOffset();

    int getRunFrameCnt();

    void resetGeneratedAnim();

    void setEase(int i);

    void setFrameOffset(int i);

    void setPreFrameData(ISymbolAnimator.FrameData frameData);
}
