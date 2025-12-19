package android.graphics.text.fontsymbol.animation;

import android.graphics.text.fontsymbol.FontSymbol;
import android.graphics.text.fontsymbol.animation.ISymbolAnimator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class ScaleAnimDirector implements ISymbolAnimator {
    private static final float BOUNCE_END_SCALE_OFFSET = 0.2f;
    public static final int DELAY_FRAME = 4;
    private static final float SCALE_END_SCALE_OFFSET = 0.3f;
    private final int curDirectorType;
    private int curPlayDirection;
    private int easeType;
    private int playLayerType = 1;
    private boolean isReverseLayerPlayOrder = false;
    boolean isPlayComposeAnim = true;

    public ScaleAnimDirector setEaseType(int type) {
        this.easeType = type;
        return this;
    }

    public ScaleAnimDirector setPlayLayerType(int type) {
        this.playLayerType = type;
        return this;
    }

    public ScaleAnimDirector setPlayDirection(int type) {
        this.curPlayDirection = type;
        return this;
    }

    public ScaleAnimDirector(int type) {
        this.curDirectorType = type;
    }

    private boolean setAnimSeq(int type, int direction, SymbolAnimGenerateSeq seq) {
        if (type == 4) {
            setScaleAnim(direction, seq);
            return true;
        }
        if (type == 3) {
            setBounceAnim(direction, seq);
            return true;
        }
        return false;
    }

    private void setScaleAnim(int direction, SymbolAnimGenerateSeq seq) {
        SymbolAnimGenerateItem scale100 = new SymbolAnimGenerateItem();
        scale100.setAnimType(7);
        scale100.setEase(0);
        scale100.setEndValue((direction * SCALE_END_SCALE_OFFSET) + 1.0f);
        scale100.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(BOUNCE_END_SCALE_OFFSET));
        SymbolAnimGenerateItem scale0 = new SymbolAnimGenerateItem();
        scale0.setAnimType(7);
        scale0.setEase(0);
        scale0.setEndValue(1.0f);
        scale0.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(BOUNCE_END_SCALE_OFFSET));
        SymbolAnimGenerateItem delay10 = new SymbolAnimGenerateItem();
        delay10.setAnimType(5);
        delay10.setEase(0);
        delay10.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.4f));
        SymbolAnimGenerateItem endDelay = new SymbolAnimGenerateItem();
        endDelay.setAnimType(5);
        endDelay.setEase(0);
        endDelay.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.5f));
        seq.append(scale100);
        seq.append(delay10);
        seq.append(scale0);
        seq.append(endDelay);
    }

    private void setBounceAnim(int direction, SymbolAnimGenerateSeq seq) {
        SymbolAnimGenerateItem scale100 = new SymbolAnimGenerateItem();
        scale100.setAnimType(7);
        scale100.setEase(4);
        scale100.setEndValue((direction * BOUNCE_END_SCALE_OFFSET) + 1.0f);
        scale100.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(SCALE_END_SCALE_OFFSET));
        SymbolAnimGenerateItem scale0 = new SymbolAnimGenerateItem();
        scale0.setAnimType(7);
        scale0.setEase(13);
        scale0.setEndValue(1.0f);
        scale0.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(SCALE_END_SCALE_OFFSET));
        seq.append(scale100);
        seq.append(scale0);
    }

    private boolean isComposeAnim(int type) {
        return type != 0;
    }

    private boolean getComposeAnim(int type, SymbolAnimGenerateSeq seq, ISymbolAnimator.FrameData originFrameData) {
        if (type == 0 || type != 1) {
            return false;
        }
        return getDefaultComposeAnim(seq, originFrameData);
    }

    private boolean getDefaultComposeAnim(SymbolAnimGenerateSeq seq, ISymbolAnimator.FrameData originFrameData) {
        originFrameData.setTranslateX(-100.0f);
        originFrameData.setTranslateY(-100.0f);
        SymbolAnimGenerateItem slashX = new SymbolAnimGenerateItem();
        slashX.setAnimType(0);
        slashX.setEase(13);
        slashX.setEndValue(0.0f);
        slashX.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(1.0f));
        SymbolAnimGenerateItem slashY = new SymbolAnimGenerateItem();
        slashY.setAnimType(1);
        slashY.setEase(13);
        slashY.setEndValue(0.0f);
        slashY.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(1.0f));
        SymbolAnimGenerateItem delay10 = new SymbolAnimGenerateItem();
        delay10.setAnimType(5);
        delay10.setEase(0);
        delay10.setRunFrame(ISymbolAnimator.AnimUtils.getFrameCountByTime(0.66f));
        seq.append(slashX);
        seq.join(slashY);
        seq.append(delay10);
        return true;
    }

    private int getDirectionNum() {
        return this.curPlayDirection == 0 ? 1 : -1;
    }

    private void initPlayOrder(FontSymbol symbol, Map<Integer, Integer> orderMap) {
        int groupCnt = symbol.getGroupCount();
        int layerCnt = symbol.getLayerCount();
        orderMap.clear();
        boolean isPlayByGroup = this.playLayerType == 1;
        for (int i = 0; i < layerCnt; i++) {
            int order = symbol.getLayerGroupId(i);
            orderMap.put(Integer.valueOf(i), Integer.valueOf(isPlayByGroup ? this.isReverseLayerPlayOrder ? order : (groupCnt - order) - 1 : 0));
        }
    }

    @Override // android.graphics.text.fontsymbol.animation.ISymbolAnimator
    public int direct(List<FontSymbol> symbolList, List<List<ISymbolAnimator.FrameData>> data) {
        ScaleAnimDirector scaleAnimDirector = this;
        if (symbolList.size() != 1) {
            return 0;
        }
        FontSymbol symbol = symbolList.get(0);
        SymbolAnimGenerateSeq seq = new SymbolAnimGenerateSeq();
        if (!scaleAnimDirector.setAnimSeq(scaleAnimDirector.curDirectorType, getDirectionNum(), seq)) {
            return 0;
        }
        int maxFrameCnt = 0;
        int layerCnt = symbol.getLayerCount();
        seq.setEase(scaleAnimDirector.easeType);
        Map<Integer, Integer> playOrderMap = new HashMap<>();
        scaleAnimDirector.initPlayOrder(symbol, playOrderMap);
        int i = 0;
        while (i < layerCnt) {
            SymbolAnimGenerateSeq curChooseSeq = seq;
            ISymbolAnimator.FrameData layerOriginData = new ISymbolAnimator.FrameData();
            int layerColor = symbol.getCrtRenderTypeLayerColorArgb(i);
            int composeType = symbol.getLayerComposeType(i);
            layerOriginData.setArgb(layerColor);
            int playOrder = 0;
            if (playOrderMap.containsKey(Integer.valueOf(i))) {
                playOrder = playOrderMap.get(Integer.valueOf(i)).intValue();
            }
            int curDelayFrame = playOrder * 4;
            if (scaleAnimDirector.isPlayComposeAnim && scaleAnimDirector.isComposeAnim(composeType)) {
                curChooseSeq = new SymbolAnimGenerateSeq();
                if (!scaleAnimDirector.getComposeAnim(composeType, curChooseSeq, layerOriginData)) {
                    curChooseSeq = seq;
                    curChooseSeq.setFrameDelay(curDelayFrame);
                }
            } else {
                curChooseSeq.setFrameDelay(curDelayFrame);
            }
            curChooseSeq.setPreFrameData(layerOriginData);
            List<ISymbolAnimator.FrameData> seqData = curChooseSeq.getAllFrameData();
            data.add(seqData);
            maxFrameCnt = Math.max(maxFrameCnt, seqData.size());
            i++;
            scaleAnimDirector = this;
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
        this.isPlayComposeAnim = isPlay;
    }
}
