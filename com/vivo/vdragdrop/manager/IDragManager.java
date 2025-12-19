package com.vivo.vdragdrop.manager;

import android.view.MotionEvent;
import android.view.View;

/* loaded from: classes.dex */
public interface IDragManager {
    void onStateChange(int i, boolean z);

    void triggerHandleDragAndDrop(View view, MotionEvent motionEvent);

    void triggerPointerEvent(MotionEvent motionEvent);
}
