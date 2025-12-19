package android.graphics.text.fontsymbol.animation;

import android.graphics.text.fontsymbol.FontSymbol;
import android.graphics.text.fontsymbol.animation.ISymbolAnimator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class VarColorDirector implements ISymbolAnimator {
    private static final int ONE_ITEM_FRAME = ISymbolAnimator.AnimUtils.getFrameCountByTime(0.3f);
    private static final int defaultAlpha = 1426063360;
    private static final int hideAlpha = 0;
    private int mCurStyle = 0;
    private int mInactiveLayerType = 0;
    private boolean mIsReverse = false;
    private boolean mIsStaticAnim = false;
    private boolean isReverseLayerPlayOrder = false;

    public void setCurStyle(int newStyle) {
        this.mCurStyle = newStyle;
    }

    public void setInactiveLayerType(int newType) {
        this.mInactiveLayerType = newType;
    }

    public void setReverse(boolean reverse) {
        this.mIsReverse = reverse;
    }

    public void setIsStaticAnim(boolean isStaticAnim) {
        if (isStaticAnim) {
            setStaticVarColorParam();
        }
        this.mIsStaticAnim = isStaticAnim;
    }

    private void setStaticVarColorParam() {
        this.mCurStyle = 0;
        this.mInactiveLayerType = 0;
        this.mIsReverse = false;
    }

    private ISymbolTween getColorAnimItem(int endColor) {
        if (this.mIsStaticAnim) {
            SymbolAnimGenerateSeq varItem = new SymbolAnimGenerateSeq();
            SymbolAnimGenerateItem delayItem = new SymbolAnimGenerateItem();
            SymbolAnimGenerateItem changeColorItem = new SymbolAnimGenerateItem();
            changeColorItem.setEndValueColor(endColor).setAnimType(6).setEase(0);
            changeColorItem.setRunFrame(1);
            delayItem.setRunFrame(Math.max(1, ONE_ITEM_FRAME - 1));
            delayItem.setAnimType(5);
            varItem.append(changeColorItem);
            varItem.append(delayItem);
            return varItem;
        }
        SymbolAnimGenerateItem item = new SymbolAnimGenerateItem();
        item.setEndValueColor(endColor).setAnimType(6).setEase(0);
        item.setRunFrame(ONE_ITEM_FRAME);
        return item;
    }

    private SymbolAnimGenerateItem getDelayAnimItem(int delayCnt) {
        SymbolAnimGenerateItem item = new SymbolAnimGenerateItem();
        item.setAnimType(5).setRunFrame(ONE_ITEM_FRAME * delayCnt);
        return item;
    }

    private static int getInactiveArgb(int originColor, int type) {
        if (type == 1) {
            return ISymbolAnimator.AnimUtils.transAlpha(originColor, 0);
        }
        return ISymbolAnimator.AnimUtils.transAlpha(originColor, defaultAlpha);
    }

    private int initPlayOrder(FontSymbol symbol, Map<Integer, Integer> playMap) {
        int symbolLayerCnt = symbol.getLayerCount();
        int diff = 0;
        for (int i = 0; i < symbolLayerCnt; i++) {
            if (!symbol.getLayerIsActivateVariableColor(i)) {
                diff++;
            } else {
                playMap.put(Integer.valueOf(i), Integer.valueOf(i - diff));
            }
        }
        int i2 = symbolLayerCnt - diff;
        return i2;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolAnimator
    public int direct(List<FontSymbol> symbolList, List<List<ISymbolAnimator.FrameData>> data) {
        Map<Integer, Integer> playOrderMap;
        boolean z = false;
        boolean z2 = true;
        if (symbolList.size() != 1) {
            return 0;
        }
        Map<Integer, Integer> playOrderMap2 = new HashMap<>();
        int playGroupCnt = initPlayOrder(symbolList.get(0), playOrderMap2);
        int maxFrameCnt = 0;
        FontSymbol symbol = symbolList.get(0);
        int layerCnt = symbol.getLayerCount();
        int i = 0;
        while (i < layerCnt) {
            if (!playOrderMap2.containsKey(Integer.valueOf(i))) {
                data.add(new ArrayList());
                playOrderMap = playOrderMap2;
            } else {
                int originColor = symbol.getCrtRenderTypeLayerColorArgb(i) | (-16777216);
                int inactiveColor = getInactiveArgb(originColor, this.mInactiveLayerType);
                ISymbolAnimator.FrameData originFrameData = new ISymbolAnimator.FrameData();
                originFrameData.setArgb(inactiveColor);
                originFrameData.setShow(((-16777216) & inactiveColor) != 0 ? z2 : z);
                SymbolAnimGenerateSeq seq = new SymbolAnimGenerateSeq();
                seq.setPreFrameData(originFrameData);
                int playOrderId = playOrderMap2.get(Integer.valueOf(i)).intValue();
                SymbolAnimGenerateItem delayItem = getDelayAnimItem(playOrderId);
                if (playOrderId != 0) {
                    seq.append(delayItem);
                }
                ISymbolTween transToShow = getColorAnimItem(originColor);
                seq.append(transToShow);
                playOrderMap = playOrderMap2;
                if (this.mCurStyle == 1 && playOrderId != playGroupCnt - 1) {
                    ISymbolTween hideItem = getColorAnimItem(inactiveColor);
                    seq.append(hideItem);
                }
                if (this.mIsReverse) {
                    int delayCnt = ((playGroupCnt - 1) - playOrderId) * 2;
                    SymbolAnimGenerateItem delayItem2 = getDelayAnimItem(delayCnt);
                    seq.append(delayItem2);
                    if (this.mCurStyle == 1) {
                        ISymbolTween transToShowSec = getColorAnimItem(originColor);
                        seq.append(transToShowSec);
                    }
                    ISymbolTween hideItem2 = getColorAnimItem(inactiveColor);
                    seq.append(hideItem2);
                }
                List<ISymbolAnimator.FrameData> seqData = seq.getAllFrameData();
                data.add(seqData);
                maxFrameCnt = Math.max(maxFrameCnt, seqData.size());
            }
            i++;
            playOrderMap2 = playOrderMap;
            z = false;
            z2 = true;
        }
        return maxFrameCnt;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolAnimator
    public boolean isStopKeepEndFrame() {
        return true;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolAnimator
    public void setLayerPlayOrderReverse(boolean isReverse) {
        this.isReverseLayerPlayOrder = isReverse;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolAnimator
    public void setPlayComposeAnim(boolean isPlay) {
    }
}
