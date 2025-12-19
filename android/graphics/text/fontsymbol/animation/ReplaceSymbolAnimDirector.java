package android.graphics.text.fontsymbol.animation;

import android.graphics.text.fontsymbol.FontSymbol;
import android.graphics.text.fontsymbol.animation.ISymbolAnimator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class ReplaceSymbolAnimDirector implements ISymbolAnimator {
    private static final int DEFAULT_DELAY_FRAME = 1;
    private int rangeAnim = 1;
    private int startDirection = 1;
    private int endDirection = 1;
    private boolean isReverseLayerPlayOrder = false;
    private final int oneItemFrameCnt = ISymbolAnimator.AnimUtils.getFrameCountByTime(0.24f);

    public void setRangeAnim(int rangeAnim) {
        this.rangeAnim = rangeAnim;
    }

    public void setReplaceType(int replaceType) {
        this.endDirection = 1;
        switch (replaceType) {
            case 0:
                this.startDirection = -1;
                break;
            case 1:
                this.startDirection = 1;
                break;
            case 2:
                this.startDirection = 0;
                break;
        }
    }

    private SymbolAnimGenerateItem getShowAnimItem(int color) {
        SymbolAnimGenerateItem item = new SymbolAnimGenerateItem();
        item.setRunFrame(this.oneItemFrameCnt);
        item.setAnimType(6);
        item.setEndValueColor(color);
        return item;
    }

    private SymbolAnimGenerateItem getHideAnimItem(int color) {
        SymbolAnimGenerateItem item = new SymbolAnimGenerateItem();
        item.setRunFrame(this.oneItemFrameCnt);
        item.setAnimType(6);
        item.setEndValueColor(ISymbolAnimator.AnimUtils.transAlpha(color, 0));
        return item;
    }

    private SymbolAnimGenerateItem getDelayAnimItem(int delayFrame) {
        SymbolAnimGenerateItem item = new SymbolAnimGenerateItem();
        item.setRunFrame(delayFrame);
        item.setAnimType(5);
        return item;
    }

    private SymbolAnimGenerateItem getBounceUpAnimItem(float endScale, int direction) {
        SymbolAnimGenerateItem item = new SymbolAnimGenerateItem();
        item.setRunFrame(this.oneItemFrameCnt);
        item.setAnimType(7);
        item.setEndValue((direction * endScale) + 1.0f);
        return item;
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolAnimator
    public int direct(List<FontSymbol> symbolList, List<List<ISymbolAnimator.FrameData>> data) {
        if (symbolList.size() != 2) {
            return 0;
        }
        int layerCnt = directSymbolOrigin(symbolList.get(0), data);
        return directSymbolTarget(layerCnt, symbolList.get(1), data);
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

    private void initPlayOrder(FontSymbol symbol, Map<Integer, Integer> orderMap) {
        int groupCnt = symbol.getGroupCount();
        int layerCnt = symbol.getLayerCount();
        orderMap.clear();
        boolean isPlayByGroup = this.rangeAnim == 1;
        for (int i = 0; i < layerCnt; i++) {
            int order = symbol.getLayerGroupId(i);
            orderMap.put(Integer.valueOf(i), Integer.valueOf(isPlayByGroup ? this.isReverseLayerPlayOrder ? order : (groupCnt - order) - 1 : 0));
        }
    }

    private int directSymbolOrigin(FontSymbol symbol, List<List<ISymbolAnimator.FrameData>> data) {
        int layerCnt = symbol.getLayerCount();
        int frameCnt = 0;
        Map<Integer, Integer> orderMap = new HashMap<>();
        initPlayOrder(symbol, orderMap);
        for (int i = 0; i < layerCnt; i++) {
            int playOrder = 0;
            if (orderMap.containsKey(Integer.valueOf(i))) {
                playOrder = orderMap.get(Integer.valueOf(i)).intValue();
            }
            int delayFrame = playOrder * 1;
            int layerColor = symbol.getCrtRenderTypeLayerColorArgb(i);
            ISymbolAnimator.FrameData originFrame = new ISymbolAnimator.FrameData();
            originFrame.setArgb(layerColor);
            SymbolAnimGenerateSeq mainSeq = new SymbolAnimGenerateSeq();
            mainSeq.setFrameDelay(delayFrame);
            if (this.startDirection == 0) {
                mainSeq.append(getHideAnimItem(layerColor));
            } else {
                mainSeq.append(getDelayAnimItem(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.02f)));
                mainSeq.append(getHideAnimItem(layerColor));
                mainSeq.insert(getBounceUpAnimItem(0.9f, this.startDirection), 0);
            }
            mainSeq.setPreFrameData(originFrame);
            List<ISymbolAnimator.FrameData> seqData = mainSeq.getAllFrameData();
            data.add(seqData);
            frameCnt = Math.max(frameCnt, seqData.size());
        }
        return frameCnt;
    }

    private int directSymbolTarget(int delayFrame, FontSymbol symbol, List<List<ISymbolAnimator.FrameData>> data) {
        int layerCnt = symbol.getLayerCount();
        int frameCnt = 0;
        Map<Integer, Integer> orderMap = new HashMap<>();
        initPlayOrder(symbol, orderMap);
        for (int i = 0; i < layerCnt; i++) {
            int playOrder = 0;
            if (orderMap.containsKey(Integer.valueOf(i))) {
                playOrder = orderMap.get(Integer.valueOf(i)).intValue();
            }
            int layerDelayFrame = playOrder * 1;
            int layerColor = symbol.getCrtRenderTypeLayerColorArgb(i);
            ISymbolAnimator.FrameData originFrame = new ISymbolAnimator.FrameData();
            originFrame.setArgb(ISymbolAnimator.AnimUtils.transAlpha(layerColor, 0));
            originFrame.setScaleX(0.1f);
            originFrame.setScaleY(0.1f);
            originFrame.setShow(false);
            SymbolAnimGenerateSeq mainSeq = new SymbolAnimGenerateSeq();
            SymbolAnimGenerateSeq runSeq = new SymbolAnimGenerateSeq();
            runSeq.setFrameDelay(layerDelayFrame);
            runSeq.append(getShowAnimItem(symbol.getCrtRenderTypeLayerColorArgb(i)));
            runSeq.insert(getBounceUpAnimItem(0.0f, this.endDirection), 0);
            mainSeq.setPreFrameData(originFrame);
            mainSeq.append(getDelayAnimItem(delayFrame));
            mainSeq.append(runSeq);
            mainSeq.append(getDelayAnimItem(ISymbolAnimator.AnimUtils.getFrameCountByTime(1.0f)));
            data.add(mainSeq.getAllFrameData());
            frameCnt = Math.max(frameCnt, mainSeq.getRunFrameCnt());
        }
        return frameCnt;
    }
}
