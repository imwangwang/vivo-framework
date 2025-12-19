package com.vivo.multilands.ui;

import android.graphics.Rect;

/* loaded from: classes.dex */
public interface IDividerCallBack {
    void backToMultiLandsFromDragFull(int i, boolean z);

    void changeTaskDragFullSide(boolean z, String str);

    void hideSoftInputMethod();

    void recordTipCount(String str, int i);

    void resetTaskToFullScreenByDrag(boolean z);

    void resizeMagicWindowBounds(Rect rect, Rect rect2);

    void setBubbleTipAttachedTask(boolean z);

    void setFocusTask();

    void setMlandsAssoState(int i);

    void showAssoTip(int i);

    void updateAppAllBoundsConfigByPos(int i);
}
