package android.view.animation;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import com.vivo.internal.R;

/* loaded from: classes.dex */
public class TranslateAnimationRefPos extends TranslateAnimation {
    private final int DEFAULT_REF_POS;
    private float fromOffestY;
    private float mDensity;
    private float mRefPos;
    private float toOffestY;

    public TranslateAnimationRefPos(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.DEFAULT_REF_POS = 320;
        this.mRefPos = 320.0f;
        TypedArray vivoAttr = context.obtainStyledAttributes(attrs, R.styleable.TranslateAnimationRef);
        this.toOffestY = vivoAttr.getDimension(1, 0.0f);
        this.fromOffestY = vivoAttr.getDimension(0, 0.0f);
        vivoAttr.recycle();
        this.mDensity = context.getResources().getDisplayMetrics().density;
    }

    @Override // android.view.animation.TranslateAnimation, android.view.animation.Animation
    public void initialize(int width, int height, int parentWidth, int parentHeight) {
        super.initialize(width, height, parentWidth, parentHeight);
        if (height > parentHeight / 2) {
            if (this.mFromYValue < 0.05d && this.mFromYValue > -0.05d) {
                this.mFromYDelta -= (height * this.mFromYValue) / 2.0f;
            }
            if (this.mToYValue < 0.05d && this.mToYValue > -0.05d) {
                this.mToYDelta -= (height * this.mToYValue) / 2.0f;
            }
        }
        if (this.toOffestY != 0.0f) {
            this.mToYDelta += this.toOffestY;
        }
        if (this.fromOffestY != 0.0f) {
            this.mFromYDelta += this.fromOffestY;
        }
        computeNewDuration(height);
    }

    private void computeNewDuration(int height) {
        float pos = this.mRefPos * this.mDensity;
        long oriDuration = getDuration();
        if (oriDuration > 0) {
            long nDuration = (long) (oriDuration + (((oriDuration * (height - pos)) / pos) / 4.0f));
            setDuration(nDuration);
        }
    }
}
