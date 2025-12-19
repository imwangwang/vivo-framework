package android.hardware.display;

import android.os.Handler;

/* loaded from: classes.dex */
public abstract class VivoDisplayStateInternal {
    public abstract Handler getVivoDisplayStateHandler();

    public abstract void onBacklightStateBeginChange(int i, int i2, int i3);

    public abstract void onBacklightStateChanged(int i, int i2, int i3);

    public abstract void onForceNoChangeVDSSChange(int i, boolean z);

    public abstract void requestDisplayOverlayShow(boolean z, int i);

    public abstract void requestDisplayState(int i, int i2, int i3, int i4);

    public abstract void requestOverlayDismiss(int i, int i2);

    public abstract void shutDown();

    public abstract void suppressAmbientDisplay(boolean z);
}
