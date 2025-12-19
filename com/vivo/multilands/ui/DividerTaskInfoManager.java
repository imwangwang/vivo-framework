package com.vivo.multilands.ui;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Looper;
import java.util.List;

/* loaded from: classes.dex */
public abstract class DividerTaskInfoManager {
    public abstract AppFullscreenFloatingConfig getCurrentFloatingConfig(String str);

    public abstract Bitmap getDragFullScreenshots(float f);

    public abstract List<Rect> getFreeDragBoundsByPos(int i);

    public abstract Looper getHandlerLooper();

    public abstract Rect getLeftBounds();

    public abstract Bitmap[] getMultiLandsScreenshots(float f);

    public abstract DividerConfiguration getNewDividerConfiguration(String str);

    public abstract Rect getPositionBounds(int i);

    public abstract int[] getTipCount(List<String> list);

    public abstract boolean isAnyArInTransition();

    public abstract boolean isBubbleTipAttached();

    public abstract boolean isTaskShowingBubbleTip();

    public abstract boolean shouldForceInVisible();
}
