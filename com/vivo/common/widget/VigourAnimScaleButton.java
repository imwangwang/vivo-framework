package com.vivo.common.widget;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.FtDeviceInfo;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import com.vivo.internal.R;

/* loaded from: classes.dex */
public class VigourAnimScaleButton extends Button {
    private static final float ALPHA_START = 1.0f;
    public static final int ANIM_ALL = 15;
    public static final int ANIM_ALPHA = 4;
    public static final int ANIM_NONE = 0;
    public static final int ANIM_SCALE = 1;
    public static final int ANIM_SHADOW = 2;
    public static final int ANIM_STROKE = 8;
    private static final float SACLE_START = 1.0f;
    private static final boolean isRom13 = true;
    private float mAlphaEnd;
    private boolean mAnimEnable;
    private int mAnimType;
    private AnimatorSet mAnimatorDown;
    private AnimatorSet mAnimatorUp;
    private int mCornerRadius;
    private float mCurrentAlpha;
    private long mCurrentProcess;
    private float mCurrentStrokeWidth;
    private int mDurationDown;
    private int mDurationUp;
    private Interpolator mInterpolatorDown;
    private Interpolator mInterpolatorUp;
    private Paint mPaint;
    private float mSaleX;
    private float mSaleY;
    private float mScaleEndX;
    private float mScaleEndY;
    private int mShadowColor;
    private int mShadowEnd;
    private boolean mStrokeAnimEnalbe;
    private int mStrokeColor;
    private boolean mStrokeEnable;
    private int mStrokeEndWidth;
    private int mStrokeWidth;
    private float mViewAlpha;
    private static final int SHADOW_START = Color.parseColor("#ffffff");
    private static final String mDevice = FtDeviceInfo.getDeviceType();

    public VigourAnimScaleButton(Context context) {
        this(context, null);
    }

    public VigourAnimScaleButton(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VigourAnimScaleButton(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 51314800);
    }

    public VigourAnimScaleButton(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.mScaleEndX = 0.95f;
        this.mScaleEndY = 0.95f;
        this.mAlphaEnd = 0.2f;
        this.mStrokeEnable = false;
        this.mStrokeAnimEnalbe = false;
        this.mStrokeColor = -11035400;
        this.mStrokeWidth = 9;
        this.mStrokeEndWidth = 3;
        this.mCornerRadius = 0;
        this.mViewAlpha = 0.0f;
        this.mAnimType = 0;
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.AnimLayout, defStyleAttr, defStyleRes);
        this.mDurationDown = a.getInteger(3, 250);
        this.mDurationUp = a.getInteger(4, 250);
        this.mInterpolatorDown = (PathInterpolator) AnimationUtils.loadInterpolator(context, a.getResourceId(6, 50593809));
        this.mInterpolatorUp = (PathInterpolator) AnimationUtils.loadInterpolator(context, a.getResourceId(7, 50593810));
        this.mScaleEndX = a.getFloat(8, 0.95f);
        this.mScaleEndY = a.getFloat(9, 0.95f);
        this.mAnimEnable = a.getBoolean(5, false);
        this.mAlphaEnd = a.getFloat(0, this.mAlphaEnd);
        this.mShadowEnd = a.getColor(10, Color.parseColor("#b2b2b2"));
        this.mAnimType = a.getInt(1, this.mAnimType);
        this.mStrokeWidth = a.getDimensionPixelSize(15, this.mStrokeWidth);
        this.mStrokeEndWidth = a.getDimensionPixelSize(14, this.mStrokeEndWidth);
        this.mStrokeEnable = a.getBoolean(13, this.mStrokeEnable);
        this.mStrokeAnimEnalbe = a.getBoolean(11, this.mStrokeAnimEnalbe);
        this.mCurrentStrokeWidth = this.mStrokeWidth;
        this.mCornerRadius = a.getDimensionPixelSize(2, this.mCornerRadius);
        this.mStrokeColor = a.getColor(12, this.mStrokeColor);
        this.mViewAlpha = getAlpha();
        a.recycle();
    }

    public void setAnimEnable(boolean enable) {
        this.mAnimEnable = enable;
    }

    public void setAnimType(int type) {
        this.mAnimType = type;
    }

    private void drawStroke(Canvas canvas) {
        if (this.mStrokeEnable) {
            if (this.mPaint == null) {
                this.mPaint = new Paint(3);
            }
            this.mPaint.setStyle(Paint.Style.STROKE);
            this.mPaint.setColor(this.mStrokeColor);
            this.mPaint.setStrokeWidth(this.mCurrentStrokeWidth);
            canvas.drawRoundRect(getPaddingStart() + (this.mStrokeWidth / 2), getPaddingTop() + (this.mStrokeWidth / 2), (getWidth() - getPaddingEnd()) - (this.mStrokeWidth / 2), (getHeight() - getPaddingBottom()) - (this.mStrokeWidth / 2), this.mCornerRadius, this.mCornerRadius, this.mPaint);
        }
    }

    private int getDisableColor(int color, float disableRate) {
        return (16777215 & color) | (((int) (Color.alpha(color) * disableRate)) << 24);
    }

    public void setStrokeEnable(boolean enable) {
        this.mStrokeEnable = enable;
    }

    public void setStrokeAnimEnable(boolean enable) {
        this.mStrokeAnimEnalbe = enable;
    }

    public void setStrokeColor(int color) {
        this.mStrokeColor = color;
    }

    private void doAnim(MotionEvent event) {
        if (isEnabled() && this.mAnimEnable && (this.mAnimType & 15) != 0) {
            switch (event.getAction()) {
                case 0:
                    doDownAnim();
                    break;
                case 1:
                case 3:
                case 4:
                    doUpAnim();
                    break;
            }
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawStroke(canvas);
    }

    @Override // android.widget.TextView, android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        doAnim(event);
        return super.onTouchEvent(event);
    }

    @Override // android.view.View
    public void setBackground(Drawable background) throws Resources.NotFoundException {
        super.setBackground(background);
        if (background != null && (background instanceof GradientDrawable)) {
            GradientDrawable dr = (GradientDrawable) background;
            if (dr.isDoStrokeAnim()) {
                setAnimEnable(true);
                setAnimType(1);
                if (!isEnabled()) {
                    super.setAlpha(0.3f);
                }
                ViewGroup parent = (ViewGroup) getParent();
                if (parent != null && (parent instanceof DialogButtonPanel)) {
                    DialogButtonPanel panel = (DialogButtonPanel) parent;
                    panel.resetDividerDrawable();
                    panel.resetTopMargin();
                    if ("tablet".equals(mDevice)) {
                        panel.updateLeftRightMargin();
                    }
                }
            }
        }
    }

    @Override // android.widget.TextView, android.view.View
    public void setEnabled(boolean enabled) {
        if (enabled == isEnabled()) {
            return;
        }
        if (this.mAnimEnable) {
            if (!enabled) {
                super.setAlpha(0.3f);
            } else {
                setAlpha(this.mViewAlpha);
            }
        }
        super.setEnabled(enabled);
    }

    @Override // android.view.View
    public void setAlpha(float alpha) {
        this.mCurrentAlpha = alpha;
        super.setAlpha(alpha);
    }

    private void resetAnim() {
        if (this.mAnimatorDown != null && this.mAnimatorDown.isRunning()) {
            this.mAnimatorDown.cancel();
        }
        if (this.mAnimatorUp != null && this.mAnimatorUp.isRunning()) {
            this.mAnimatorUp.cancel();
        }
    }

    private void doDownAnim() {
        resetAnim();
        this.mAnimatorDown = createDownAnimator();
        if (this.mAnimatorDown != null) {
            this.mAnimatorDown.start();
        }
    }

    private void doUpAnim() {
        if (this.mAnimatorDown != null) {
            this.mCurrentProcess = this.mAnimatorDown.getCurrentPlayTime();
        } else {
            this.mCurrentProcess = 0L;
        }
        resetAnim();
        this.mAnimatorUp = createUpAnimator();
        if (this.mAnimatorUp != null) {
            this.mAnimatorUp.start();
        }
    }

    protected AnimatorSet createDownAnimator() {
        AnimatorSet set = new AnimatorSet();
        ValueAnimator shadow_animator = ValueAnimator.ofArgb(SHADOW_START, this.mShadowEnd);
        ValueAnimator stroke_animator = ValueAnimator.ofFloat(this.mStrokeWidth, this.mStrokeEndWidth);
        ObjectAnimator scaleX_animator = ObjectAnimator.ofFloat(this, "scaleX", 1.0f, this.mScaleEndX);
        ObjectAnimator scaleY_animator = ObjectAnimator.ofFloat(this, "scaleY", 1.0f, this.mScaleEndY);
        ObjectAnimator alpha_animator = ObjectAnimator.ofFloat(this, "alpha", 1.0f, this.mAlphaEnd);
        if ((this.mAnimType & 1) != 0) {
            set.playTogether(scaleX_animator);
            set.playTogether(scaleY_animator);
        }
        if ((this.mAnimType & 4) != 0) {
            set.playTogether(alpha_animator);
        }
        if ((2 & this.mAnimType) != 0) {
            set.playTogether(shadow_animator);
        }
        if ((this.mAnimType & 8) != 0 && this.mStrokeEnable && this.mStrokeAnimEnalbe) {
            set.playTogether(stroke_animator);
        }
        set.setDuration(this.mDurationDown);
        set.setInterpolator(this.mInterpolatorDown);
        shadow_animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.VigourAnimScaleButton.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                VigourAnimScaleButton.this.mShadowColor = ((Integer) valueAnimator.getAnimatedValue()).intValue();
                VigourAnimScaleButton.this.updateShadowTint(VigourAnimScaleButton.this.mShadowColor);
            }
        });
        stroke_animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.VigourAnimScaleButton.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                VigourAnimScaleButton.this.mCurrentStrokeWidth = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                VigourAnimScaleButton.this.invalidate();
            }
        });
        scaleX_animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.VigourAnimScaleButton.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                VigourAnimScaleButton.this.mSaleX = ((Float) valueAnimator.getAnimatedValue()).floatValue();
            }
        });
        scaleY_animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.VigourAnimScaleButton.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                VigourAnimScaleButton.this.mSaleY = ((Float) animation.getAnimatedValue()).floatValue();
            }
        });
        alpha_animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.VigourAnimScaleButton.5
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                VigourAnimScaleButton.this.mCurrentAlpha = ((Float) animation.getAnimatedValue()).floatValue();
            }
        });
        return set;
    }

    protected AnimatorSet createUpAnimator() {
        AnimatorSet set = new AnimatorSet();
        ValueAnimator shadow_animator = ValueAnimator.ofArgb(this.mShadowColor, SHADOW_START);
        ValueAnimator stroke_animator = ValueAnimator.ofFloat(this.mCurrentStrokeWidth, this.mStrokeWidth);
        ObjectAnimator scaleX_animator = ObjectAnimator.ofFloat(this, "scaleX", this.mSaleX, 1.0f);
        ObjectAnimator scaleY_animator = ObjectAnimator.ofFloat(this, "scaleY", this.mSaleY, 1.0f);
        ObjectAnimator alpha_animator = ObjectAnimator.ofFloat(this, "alpha", this.mCurrentAlpha, 1.0f);
        if ((this.mAnimType & 1) != 0) {
            set.playTogether(scaleX_animator);
            set.playTogether(scaleY_animator);
        }
        if ((this.mAnimType & 4) != 0) {
            set.playTogether(alpha_animator);
        }
        if ((2 & this.mAnimType) != 0) {
            set.playTogether(shadow_animator);
        }
        if ((this.mAnimType & 8) != 0 && this.mStrokeEnable && this.mStrokeAnimEnalbe) {
            set.playTogether(stroke_animator);
        }
        if (this.mCurrentProcess > 0) {
            set.setDuration(this.mCurrentProcess);
        } else {
            set.setDuration(this.mDurationUp);
        }
        set.setInterpolator(this.mInterpolatorUp);
        shadow_animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.VigourAnimScaleButton.6
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                VigourAnimScaleButton.this.mShadowColor = ((Integer) valueAnimator.getAnimatedValue()).intValue();
                VigourAnimScaleButton.this.updateShadowTint(VigourAnimScaleButton.this.mShadowColor);
            }
        });
        stroke_animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.widget.VigourAnimScaleButton.7
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                VigourAnimScaleButton.this.mCurrentStrokeWidth = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                VigourAnimScaleButton.this.invalidate();
            }
        });
        return set;
    }

    public void updateShadowTint(int color) {
        setBackgroundTintList(ColorStateList.valueOf(color));
        setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
    }
}
