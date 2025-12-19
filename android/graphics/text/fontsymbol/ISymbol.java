package android.graphics.text.fontsymbol;

import android.graphics.Bitmap;
import android.graphics.drawable.Animatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* loaded from: classes.dex */
public interface ISymbol extends Runnable, Animatable {
    public static final int ANIMATION_DIRECTION_DOWN = 1;
    public static final int ANIMATION_DIRECTION_UP = 0;
    public static final int ANIMATION_INACTIVE_LAYERS_DIM = 0;
    public static final int ANIMATION_INACTIVE_LAYERS_HIDE = 1;
    public static final int ANIMATION_RANGE_BY_LAYER = 1;
    public static final int ANIMATION_RANGE_WHOLE_SYMBOL = 0;
    public static final int ANIMATION_REPLACE_DIRECTION_DOWN_UP = 0;
    public static final int ANIMATION_REPLACE_DIRECTION_OFF_UP = 2;
    public static final int ANIMATION_REPLACE_DIRECTION_UP_UP = 1;
    public static final int ANIMATION_STYLE_CUMULATIVE = 0;
    public static final int ANIMATION_STYLE_ITERATIVE = 1;
    public static final int ANIMATION_TYPE_APPEAR = 1;
    public static final int ANIMATION_TYPE_BOUNCE = 3;
    public static final int ANIMATION_TYPE_DISAPPEAR = 2;
    public static final int ANIMATION_TYPE_NONE = 0;
    public static final int ANIMATION_TYPE_PULSE = 6;
    public static final int ANIMATION_TYPE_REPLACE = 7;
    public static final int ANIMATION_TYPE_SCALE = 4;
    public static final int ANIMATION_TYPE_VARIABLE_COLOR = 5;
    public static final int RENDER_TYPE_HIERARCHICAL = 1;
    public static final int RENDER_TYPE_MONO = 0;
    public static final int RENDER_TYPE_MULTI_COLOR = 3;
    public static final int RENDER_TYPE_PALETTE = 2;

    @Retention(RetentionPolicy.SOURCE)
    public @interface AnimationDirectionType {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AnimationInactiveLayersType {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AnimationRangeType {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AnimationReplaceDirectionType {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AnimationStyleType {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AnimationType {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface RenderType {
    }

    int currentFrame();

    int frameCount();

    Bitmap getBitmap();

    Bitmap getBitmap(int i, int i2, int i3);

    int getColor(int i);

    int getRenderType();

    boolean isRunningMethod();

    boolean isValid();

    void setAnimationDirection(int i);

    void setAnimationInactiveLayersStyle(int i);

    void setAnimationRange(int i);

    void setAnimationReplaceDirection(int i);

    void setAnimationReplaceWith(int i);

    void setAnimationReplaceWith(String str);

    void setAnimationReversing(boolean z);

    void setAnimationStyle(int i);

    void setAnimationType(int i);

    boolean setColor(int i, int i2);

    boolean setFrame(int i);

    void setOpsz(int i);

    boolean setRenderType(int i);

    void setSymbolColorIsFollowSystemColorMode(boolean z);

    void setSymbolParamsByToken(String str);

    void setSymbolSize(int i);

    void setVarAnimationProgress(float f);

    void setWght(int i);
}
