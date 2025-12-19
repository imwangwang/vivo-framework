package android.graphics.text.fontsymbol.animation;

import android.graphics.text.fontsymbol.FontSymbol;
import android.graphics.text.fontsymbol.animation.ISymbolAnimator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class AlphaAnimDirector implements ISymbolAnimator {
    public static final int DELAY_FRAME = 3;
    private static final float SCALE_OFFSET = 0.3f;
    private int curPlayDirection;
    private int curType;
    private int playLayerType = 1;
    private boolean isReverseLayerPlayOrder = false;

    public AlphaAnimDirector(int type) {
        this.curType = 1;
        this.curType = type;
    }

    public void setPlayLayerType(int playLayerType) {
        this.playLayerType = playLayerType;
    }

    public AlphaAnimDirector setPlayDirection(int type) {
        this.curPlayDirection = type;
        return this;
    }

    private int getDirectionNum() {
        return this.curPlayDirection == 0 ? 1 : -1;
    }

    private SymbolAnimGenerateSeq getAnimSeqByType(int type, int color) {
        if (type == 1) {
            return getAppearAnim(color);
        }
        if (type == 2) {
            return getDisappearAnim(color);
        }
        if (type == 6) {
            return getPulseAnimSeq(color);
        }
        return getAppearAnim(color);
    }

    private SymbolAnimGenerateSeq getAppearAnim(int color) {
        ISymbolAnimator.FrameData originFrameData = new ISymbolAnimator.FrameData();
        SymbolAnimGenerateSeq seq = new SymbolAnimGenerateSeq();
        SymbolAnimGenerateItem appear = new SymbolAnimGenerateItem();
        SymbolAnimGenerateItem scale = new SymbolAnimGenerateItem();
        originFrameData.setArgb(ISymbolAnimator.AnimUtils.transAlpha(color, 0));
        originFrameData.setScaleX((getDirectionNum() * SCALE_OFFSET) + 1.0f);
        originFrameData.setScaleY((getDirectionNum() * SCALE_OFFSET) + 1.0f);
        appear.setAnimType(6);
        appear.setEase(0);
        appear.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.4f));
        appear.setEndValueColor(ISymbolAnimator.AnimUtils.transAlpha(color, -16777216));
        scale.setAnimType(7);
        scale.setEase(0);
        scale.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.4f));
        scale.setEndValue(1.0f);
        seq.append(appear);
        seq.join(scale);
        seq.setPreFrameData(originFrameData);
        return seq;
    }

    private SymbolAnimGenerateSeq getDisappearAnim(int color) {
        ISymbolAnimator.FrameData originFrameData = new ISymbolAnimator.FrameData();
        SymbolAnimGenerateSeq seq = new SymbolAnimGenerateSeq();
        SymbolAnimGenerateItem disappear = new SymbolAnimGenerateItem();
        SymbolAnimGenerateItem scale = new SymbolAnimGenerateItem();
        originFrameData.setArgb(ISymbolAnimator.AnimUtils.transAlpha(color, -16777216));
        disappear.setAnimType(6);
        disappear.setEase(0);
        disappear.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.4f));
        disappear.setEndValueColor(ISymbolAnimator.AnimUtils.transAlpha(color, 0));
        scale.setAnimType(7);
        scale.setEase(0);
        scale.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.4f));
        scale.setEndValue((getDirectionNum() * SCALE_OFFSET) + 1.0f);
        seq.append(disappear);
        seq.join(scale);
        seq.setPreFrameData(originFrameData);
        return seq;
    }

    private SymbolAnimGenerateSeq getPulseAnimSeq(int color) {
        ISymbolAnimator.FrameData originFrameData = new ISymbolAnimator.FrameData();
        SymbolAnimGenerateSeq seq = new SymbolAnimGenerateSeq();
        SymbolAnimGenerateItem disappear = new SymbolAnimGenerateItem();
        SymbolAnimGenerateItem appear = new SymbolAnimGenerateItem();
        SymbolAnimGenerateItem endDelay = new SymbolAnimGenerateItem();
        originFrameData.setArgb(ISymbolAnimator.AnimUtils.transAlpha(color, -16777216));
        disappear.setAnimType(6);
        disappear.setEase(0);
        disappear.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.4f));
        disappear.setEndValueColor(ISymbolAnimator.AnimUtils.transAlpha(color, 369098752));
        appear.setAnimType(6);
        appear.setEase(0);
        appear.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.4f));
        appear.setEndValueColor(ISymbolAnimator.AnimUtils.transAlpha(color, -16777216));
        endDelay.setAnimType(5);
        endDelay.setEase(0);
        endDelay.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.1f));
        seq.append(disappear);
        seq.append(appear);
        seq.append(endDelay);
        seq.setPreFrameData(originFrameData);
        return seq;
    }

    private boolean isPlayByLayer(FontSymbol symbol) {
        int layerCnt = symbol.getLayerCount();
        for (int i = 0; i < layerCnt; i++) {
            if (symbol.getLayerIsAlwaysPulse(i)) {
                return true;
            }
        }
        return false;
    }

    private void initPlayOrder(FontSymbol symbol, Map<Integer, Integer> playMap) {
        int symbolLayerCnt = symbol.getLayerCount();
        boolean isPulsePlayByLayer = isPlayByLayer(symbol);
        boolean isPulseAnim = this.curType == 6;
        boolean isPlayByLayer = this.playLayerType == 1;
        if (!isPulseAnim || !isPlayByLayer || !isPulsePlayByLayer) {
            boolean isPlayByGroup = isPlayByLayer && !isPulseAnim;
            int groupCnt = symbol.getGroupCount();
            for (int i = 0; i < symbolLayerCnt; i++) {
                int groupId = symbol.getLayerGroupId(i);
                int order = isPlayByGroup ? this.isReverseLayerPlayOrder ? groupId : (groupCnt - groupId) - 1 : 0;
                playMap.put(Integer.valueOf(i), Integer.valueOf(order));
            }
            return;
        }
        for (int i2 = 0; i2 < symbolLayerCnt; i2++) {
            if (symbol.getLayerIsAlwaysPulse(i2)) {
                playMap.put(Integer.valueOf(i2), 0);
            }
        }
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolAnimator
    public int direct(List<FontSymbol> symbolList, List<List<ISymbolAnimator.FrameData>> data) {
        if (symbolList.size() != 1) {
            return 0;
        }
        Map<Integer, Integer> playOrderMap = new HashMap<>();
        initPlayOrder(symbolList.get(0), playOrderMap);
        int frameCnt = 0;
        FontSymbol symbol = symbolList.get(0);
        int symbolLayerCnt = symbol.getLayerCount();
        for (int i = 0; i < symbolLayerCnt; i++) {
            if (!playOrderMap.containsKey(Integer.valueOf(i))) {
                data.add(new ArrayList());
            } else {
                int layerDelayFrame = playOrderMap.get(Integer.valueOf(i)).intValue() * 3;
                int layerDelayFrame2 = this.curType;
                SymbolAnimGenerateSeq seq = getAnimSeqByType(layerDelayFrame2, symbol.getCrtRenderTypeLayerColorArgb(i));
                seq.setFrameDelay(layerDelayFrame);
                List<ISymbolAnimator.FrameData> seqData = seq.getAllFrameData();
                data.add(seqData);
                frameCnt = Math.max(frameCnt, seqData.size());
            }
        }
        return frameCnt;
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
