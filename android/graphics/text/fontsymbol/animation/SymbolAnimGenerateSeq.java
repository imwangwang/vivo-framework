package android.graphics.text.fontsymbol.animation;

import android.graphics.text.fontsymbol.animation.ISymbolAnimator;
import android.view.animation.Interpolator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* loaded from: classes.dex */
public class SymbolAnimGenerateSeq implements ISymbolTween {
    private int frameCnt;
    private int frameDelay;
    private int[] scanHelper;
    private int frameOffset = 0;
    private int mainListIndex = 0;
    private int curEase = 0;
    private ISymbolAnimator.FrameData preFrameData = null;
    private final List<List<ISymbolTween>> playSeq = new ArrayList();

    public void setFrameDelay(int frameDelay) {
        this.frameDelay = frameDelay;
    }

    public SymbolAnimGenerateSeq() {
        this.playSeq.add(new ArrayList());
        this.frameCnt = 0;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public int getRunFrameCnt() {
        return this.frameCnt;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void setEase(int ease) {
        this.curEase = ease;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public int getEase() {
        return this.curEase;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void setPreFrameData(ISymbolAnimator.FrameData frameData) {
        this.scanHelper = new int[this.playSeq.size()];
        Arrays.fill(this.scanHelper, -1);
        this.preFrameData = frameData;
        for (int i = 0; i < this.playSeq.size(); i++) {
            if (!this.playSeq.get(i).isEmpty()) {
                ISymbolTween tween = this.playSeq.get(i).get(0);
                if (tween.getFrameOffset() == 0) {
                    tween.setPreFrameData(frameData);
                }
            }
        }
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void resetGeneratedAnim() {
        this.frameDelay = 0;
        this.scanHelper = null;
        for (int i = 0; i < this.playSeq.size(); i++) {
            List<ISymbolTween> symbolTweens = this.playSeq.get(i);
            for (int j = 0; j < symbolTweens.size(); j++) {
                symbolTweens.get(j).resetGeneratedAnim();
            }
        }
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void getFrameData(float frameIndex, ISymbolAnimator.FrameData frameData) {
        float tempFrameIndex = (frameIndex - this.frameOffset) + 1.0f;
        if (tempFrameIndex > 0.0f && tempFrameIndex <= this.frameCnt && frameIndex >= this.frameDelay && this.scanHelper.length == this.playSeq.size() && this.preFrameData != null) {
            int trueTotalAnimRunFrame = Math.max(this.frameCnt - this.frameDelay, 1);
            Interpolator interpolator = InterpolatorUtils.getInterpolator(this.curEase);
            float proportion = interpolator.getInterpolation((tempFrameIndex - this.frameDelay) / trueTotalAnimRunFrame);
            float trueCurAnimRunFrame = this.frameCnt * proportion;
            for (int i = 0; i < this.playSeq.size(); i++) {
                List<ISymbolTween> tweens = this.playSeq.get(i);
                int j = this.scanHelper[i] == -1 ? 0 : this.scanHelper[i];
                while (true) {
                    if (j < tweens.size()) {
                        ISymbolTween tween = tweens.get(j);
                        if (!isFloatInRange(trueCurAnimRunFrame, tween.getFrameOffset(), tween.getRunFrameCnt() + tween.getFrameOffset())) {
                            if (this.scanHelper[i] == j) {
                                tween.getFrameData((tween.getRunFrameCnt() + tween.getFrameOffset()) - 1, frameData);
                                this.scanHelper[i] = -1;
                            }
                        } else if (tween.getRunFrameCnt() != 0) {
                            if (this.scanHelper[i] == -1) {
                                ISymbolAnimator.FrameData childPreFrame = frameData.cloneFrameData();
                                tween.setPreFrameData(childPreFrame);
                                this.scanHelper[i] = j;
                            }
                            tween.getFrameData(trueCurAnimRunFrame - 1.0f, frameData);
                        }
                        j++;
                    }
                }
            }
        }
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public void setFrameOffset(int offset) {
        this.frameOffset = offset;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolTween
    public int getFrameOffset() {
        return this.frameOffset;
    }

    private static boolean addTween(List<ISymbolTween> tweenList, ISymbolTween tween, int frameOffset) {
        tween.setFrameOffset(frameOffset);
        if (tweenList == null) {
            return false;
        }
        return tweenList.add(tween);
    }

    public boolean append(ISymbolTween tween) {
        if (this.playSeq == null || this.playSeq.get(this.mainListIndex) == null || !addTween(this.playSeq.get(this.mainListIndex), tween, this.frameCnt)) {
            return false;
        }
        this.frameCnt = Math.max(tween.getRunFrameCnt() + tween.getFrameOffset(), this.frameCnt);
        return true;
    }

    public boolean join(ISymbolTween tween) {
        if (this.playSeq == null || this.playSeq.size() != this.mainListIndex + 1) {
            return false;
        }
        List<ISymbolTween> curAnimList = this.playSeq.get(this.mainListIndex);
        int tempFrameOffset = curAnimList.get(curAnimList.size() - 1).getFrameOffset();
        this.playSeq.add(new ArrayList());
        if (!addTween(this.playSeq.get(this.mainListIndex + 1), tween, tempFrameOffset)) {
            return false;
        }
        this.frameCnt = Math.max(this.frameCnt, tween.getRunFrameCnt() + tempFrameOffset);
        this.mainListIndex++;
        return true;
    }

    public boolean insert(ISymbolTween tween, int frameOffset) {
        if (this.playSeq == null || this.playSeq.size() != this.mainListIndex + 1) {
            return false;
        }
        this.playSeq.add(new ArrayList());
        if (!addTween(this.playSeq.get(this.mainListIndex + 1), tween, frameOffset)) {
            return false;
        }
        this.frameCnt = Math.max(this.frameCnt, tween.getRunFrameCnt() + frameOffset);
        this.mainListIndex++;
        return true;
    }

    public boolean isFloatInRange(float value, float lowerBound, float upperBound) {
        return lowerBound < value && value <= upperBound;
    }

    public List<ISymbolAnimator.FrameData> getAllFrameData() {
        if (this.frameCnt <= 0) {
            return new ArrayList();
        }
        ArrayList<ISymbolAnimator.FrameData> frameList = new ArrayList<>(this.frameCnt);
        ISymbolAnimator.FrameData tempFrameData = this.preFrameData.cloneFrameData();
        frameList.add(this.preFrameData);
        for (int i = 0; i < this.frameCnt; i++) {
            getFrameData(i, tempFrameData);
            frameList.add(tempFrameData);
            tempFrameData = tempFrameData.cloneFrameData();
        }
        return frameList;
    }
}
