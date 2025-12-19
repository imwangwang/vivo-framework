package android.graphics.drawable;

/* loaded from: classes.dex */
public class VivoDrawableInflaterImpl implements IVivoDrawableInflater {
    public AnimatedStateListDrawable getVivoAnimatedStateListDrawable() {
        return new VivoAnimatedStateListDrawable();
    }

    public Drawable getVivoListViewSelectorDrawable() {
        return new VivoListViewSelectorDrawable();
    }
}
