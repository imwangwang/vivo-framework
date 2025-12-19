package android.graphics.drawable;

import android.content.res.Resources;
import android.graphics.drawable.AnimatedStateListDrawable;
import android.graphics.drawable.DrawableContainer;
import android.util.AttributeSet;
import java.io.File;
import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes.dex */
public class VivoAnimatedStateListDrawable extends AnimatedStateListDrawable {
    private static final String TAG = "VivoAnimatedStateListDrawable";
    private boolean isglobaltheme;
    private boolean mMutated;
    private VivoAnimatedStateListState mState;

    VivoAnimatedStateListDrawable() {
        this(null, null);
    }

    private boolean isGlobalTheme(String strFile) {
        try {
            File file = new File(strFile);
            if (!file.exists()) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    protected int parseTransition(Resources r, XmlPullParser parser, AttributeSet attrs, Resources.Theme theme) throws XmlPullParserException, IOException {
        if (this.isglobaltheme) {
            return 0;
        }
        return super.parseTransition(r, parser, attrs, theme);
    }

    @Override // android.graphics.drawable.AnimatedStateListDrawable, android.graphics.drawable.StateListDrawable, android.graphics.drawable.DrawableContainer, android.graphics.drawable.Drawable
    protected boolean onStateChange(int[] stateSet) {
        boolean changed = super.onStateChange(stateSet);
        if (this.isglobaltheme) {
            jumpToCurrentState();
        }
        return changed;
    }

    @Override // android.graphics.drawable.AnimatedStateListDrawable, android.graphics.drawable.StateListDrawable, android.graphics.drawable.DrawableContainer, android.graphics.drawable.Drawable
    public Drawable mutate() {
        if (!this.mMutated && super.mutate() == this) {
            this.mState.mutate();
            this.mMutated = true;
        }
        return this;
    }

    public void clearMutated() {
        super.clearMutated();
        this.mMutated = false;
    }

    static class VivoAnimatedStateListState extends AnimatedStateListDrawable.AnimatedStateListState {
        VivoAnimatedStateListState(AnimatedStateListDrawable.AnimatedStateListState orig, AnimatedStateListDrawable owner, Resources res) {
            super(orig, owner, res);
        }

        public Drawable newDrawable() {
            return new VivoAnimatedStateListDrawable(this, null);
        }

        public Drawable newDrawable(Resources res) {
            return new VivoAnimatedStateListDrawable(this, res);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.graphics.drawable.AnimatedStateListDrawable, android.graphics.drawable.StateListDrawable, android.graphics.drawable.DrawableContainer
    protected void setConstantState(DrawableContainer.DrawableContainerState drawableContainerState) {
        super.setConstantState(drawableContainerState);
        if (drawableContainerState instanceof VivoAnimatedStateListState) {
            this.mState = (VivoAnimatedStateListState) drawableContainerState;
        }
    }

    private VivoAnimatedStateListDrawable(AnimatedStateListDrawable.AnimatedStateListState state, Resources res) {
        this.isglobaltheme = isGlobalTheme("data/bbkcore/theme/vivo");
        setConstantState(new VivoAnimatedStateListState(state, this, res));
        onStateChange(getState());
        jumpToCurrentState();
    }
}
