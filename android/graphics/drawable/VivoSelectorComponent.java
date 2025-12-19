package android.graphics.drawable;

import android.graphics.Canvas;
import android.graphics.Paint;

/* loaded from: classes.dex */
public class VivoSelectorComponent {
    private static final String TAG = "VivoSelectorComponent";
    protected long mEnterStartedAtMillis;
    protected boolean mHasFinishedExit;
    protected VivoListViewSelectorDrawable mOwner;

    public VivoSelectorComponent(VivoListViewSelectorDrawable selectorDrawable) {
        this.mOwner = selectorDrawable;
    }

    public void onBoundsChange() {
        onTargetSelectorChanged();
    }

    public void enter() {
    }

    public void exit() {
    }

    public void end() {
    }

    public void draw(Canvas c, Paint p) {
    }

    public final void setup() {
        onTargetSelectorChanged();
    }

    protected void onTargetSelectorChanged() {
    }

    protected final void invalidateSelf() {
        this.mOwner.invalidateSelf(false);
    }

    public boolean hasFinishedExit() {
        return this.mHasFinishedExit;
    }
}
