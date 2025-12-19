package android.graphics.drawable;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.graphics.Canvas;
import android.graphics.CanvasProperty;
import android.graphics.Paint;
import android.graphics.RecordingCanvas;
import android.graphics.animation.RenderNodeAnimator;
import android.util.FloatProperty;
import android.view.animation.AnimationUtils;
import android.view.animation.PathInterpolator;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoSelectorOpacity extends VivoSelectorComponent {
    private static final int SELECTOR_OPACITY_ENTER_DURATION = 150;
    private static final int SELECTOR_OPACITY_EXIT_DURATION = 300;
    private static final int SELECTOR_OPACITY_HOLD_DURATION = 250;
    private static final String TAG = "VivoSelectorOpacity";
    private final AnimatorListenerAdapter mAnimationListener;
    private final boolean mForceSoftware;
    private float mOpacity;
    private ArrayList<RenderNodeAnimator> mPendingHwAnimators;
    private CanvasProperty<Float> mPropBottom;
    private CanvasProperty<Float> mPropLeft;
    private CanvasProperty<Paint> mPropPaint;
    private CanvasProperty<Float> mPropRight;
    private CanvasProperty<Float> mPropRoundRadius;
    private CanvasProperty<Float> mPropTop;
    private ArrayList<RenderNodeAnimator> mRunningHwAnimators;
    private ArrayList<Animator> mRunningSwAnimators;
    private boolean mUsingProperties;
    private static final PathInterpolator SELECTOR_OPACITY_ENTER_INTERPOLATOR = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
    private static final PathInterpolator SELECTOR_OPACITY_EXIT_INTERPOLATOR = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
    private static final FloatProperty<VivoSelectorOpacity> OPACITY = new FloatProperty<VivoSelectorOpacity>("opacity") { // from class: android.graphics.drawable.VivoSelectorOpacity.2
        @Override // android.util.FloatProperty
        public void setValue(VivoSelectorOpacity object, float value) {
            object.mOpacity = value;
            object.onAnimationPropertyChanged();
        }

        @Override // android.util.Property
        public Float get(VivoSelectorOpacity object) {
            return Float.valueOf(object.mOpacity);
        }
    };

    public VivoSelectorOpacity(VivoListViewSelectorDrawable owner, boolean forSoftware) {
        super(owner);
        this.mOpacity = 0.0f;
        this.mRunningSwAnimators = new ArrayList<>();
        this.mPendingHwAnimators = new ArrayList<>();
        this.mRunningHwAnimators = new ArrayList<>();
        this.mAnimationListener = new AnimatorListenerAdapter() { // from class: android.graphics.drawable.VivoSelectorOpacity.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                VivoSelectorOpacity.this.mHasFinishedExit = true;
                VivoSelectorOpacity.this.pruneHwFinished();
                VivoSelectorOpacity.this.pruneSwFinished();
                if (VivoSelectorOpacity.this.mRunningHwAnimators.isEmpty()) {
                    VivoSelectorOpacity.this.clearHwProps();
                }
            }
        };
        this.mForceSoftware = forSoftware;
    }

    @Override // android.graphics.drawable.VivoSelectorComponent
    public void enter() {
        this.mEnterStartedAtMillis = AnimationUtils.currentAnimationTimeMillis();
        startSoftwareEnter();
        startHardwareEnter();
    }

    @Override // android.graphics.drawable.VivoSelectorComponent
    public void exit() {
        startSoftwareExit();
        startHardwareExit();
    }

    @Override // android.graphics.drawable.VivoSelectorComponent
    public void end() {
        for (int i = 0; i < this.mRunningSwAnimators.size(); i++) {
            this.mRunningSwAnimators.get(i).end();
        }
        this.mRunningSwAnimators.clear();
        for (int i2 = 0; i2 < this.mRunningHwAnimators.size(); i2++) {
            this.mRunningHwAnimators.get(i2).end();
        }
        this.mRunningHwAnimators.clear();
    }

    private void startSoftwareEnter() {
        for (int i = 0; i < this.mRunningSwAnimators.size(); i++) {
            this.mRunningSwAnimators.get(i).cancel();
        }
        this.mRunningSwAnimators.clear();
        ObjectAnimator opacity = ObjectAnimator.ofFloat(this, OPACITY, 1.0f);
        opacity.setDuration(150L);
        opacity.setInterpolator(SELECTOR_OPACITY_ENTER_INTERPOLATOR);
        opacity.start();
        this.mRunningSwAnimators.add(opacity);
    }

    private void startSoftwareExit() {
        ObjectAnimator opacity = ObjectAnimator.ofFloat(this, OPACITY, 0.0f);
        opacity.setDuration(300L);
        opacity.setInterpolator(SELECTOR_OPACITY_EXIT_INTERPOLATOR);
        opacity.addListener(this.mAnimationListener);
        opacity.setStartDelay(computeFadeOutDelay());
        opacity.start();
        this.mRunningSwAnimators.add(opacity);
    }

    private void startHardwareEnter() {
        if (this.mForceSoftware) {
            return;
        }
        this.mPropLeft = CanvasProperty.createFloat(this.mOwner.getBounds().left);
        this.mPropTop = CanvasProperty.createFloat(this.mOwner.getBounds().top);
        this.mPropRight = CanvasProperty.createFloat(this.mOwner.getBounds().right);
        this.mPropBottom = CanvasProperty.createFloat(this.mOwner.getBounds().bottom);
        this.mPropRoundRadius = CanvasProperty.createFloat(0.0f);
        Paint paint = this.mOwner.getSelectorPaint();
        this.mPropPaint = CanvasProperty.createPaint(paint);
        RenderNodeAnimator opacity = new RenderNodeAnimator(this.mPropPaint, 1, 255.0f);
        opacity.setDuration(150L);
        opacity.setInterpolator(SELECTOR_OPACITY_ENTER_INTERPOLATOR);
        opacity.setStartValue(0.0f);
        this.mPendingHwAnimators.add(opacity);
        invalidateSelf();
    }

    private void startHardwareExit() {
        if (this.mForceSoftware || this.mPropPaint == null) {
            return;
        }
        RenderNodeAnimator opacity = new RenderNodeAnimator(this.mPropPaint, 1, 0.0f);
        opacity.setDuration(300L);
        opacity.setInterpolator(SELECTOR_OPACITY_EXIT_INTERPOLATOR);
        opacity.addListener(this.mAnimationListener);
        opacity.setStartDelay(computeFadeOutDelay());
        opacity.setStartValue(this.mOwner.getSelectorPaint().getAlpha());
        this.mPendingHwAnimators.add(opacity);
        invalidateSelf();
    }

    @Override // android.graphics.drawable.VivoSelectorComponent
    public void draw(Canvas c, Paint p) {
        boolean hasDisplayListCanvas = !this.mForceSoftware && (c instanceof RecordingCanvas);
        pruneSwFinished();
        if (hasDisplayListCanvas) {
            RecordingCanvas hw = (RecordingCanvas) c;
            drawHardware(hw, p);
        } else {
            drawSoftware(c, p);
        }
    }

    private void drawSoftware(Canvas c, Paint p) {
        p.setAlpha((int) (this.mOpacity * 255.0f));
        c.drawRect(this.mOwner.getBounds(), p);
    }

    private void drawHardware(RecordingCanvas c, Paint p) {
        startPending(c);
        pruneHwFinished();
        if (this.mPropPaint != null) {
            this.mUsingProperties = true;
            c.drawRoundRect(this.mPropLeft, this.mPropTop, this.mPropRight, this.mPropBottom, this.mPropRoundRadius, this.mPropRoundRadius, this.mPropPaint);
        } else {
            this.mUsingProperties = false;
            drawSoftware(c, p);
        }
    }

    private long computeFadeOutDelay() {
        long timeSinceEnter = AnimationUtils.currentAnimationTimeMillis() - this.mEnterStartedAtMillis;
        if (timeSinceEnter <= 0 || timeSinceEnter >= 250) {
            return 0L;
        }
        return 250 - timeSinceEnter;
    }

    private void startPending(RecordingCanvas c) {
        if (!this.mPendingHwAnimators.isEmpty()) {
            for (int i = 0; i < this.mPendingHwAnimators.size(); i++) {
                RenderNodeAnimator animator = this.mPendingHwAnimators.get(i);
                animator.setTarget(c);
                animator.start();
                this.mRunningHwAnimators.add(animator);
            }
            this.mPendingHwAnimators.clear();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pruneHwFinished() {
        if (!this.mRunningHwAnimators.isEmpty()) {
            for (int i = this.mRunningHwAnimators.size() - 1; i >= 0; i--) {
                if (!this.mRunningHwAnimators.get(i).isRunning()) {
                    this.mRunningHwAnimators.remove(i);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pruneSwFinished() {
        if (!this.mRunningSwAnimators.isEmpty()) {
            for (int i = this.mRunningSwAnimators.size() - 1; i >= 0; i--) {
                if (!this.mRunningSwAnimators.get(i).isRunning()) {
                    this.mRunningSwAnimators.remove(i);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearHwProps() {
        this.mPropPaint = null;
        this.mPropLeft = null;
        this.mPropTop = null;
        this.mPropRight = null;
        this.mPropBottom = null;
        this.mPropRoundRadius = null;
        this.mUsingProperties = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAnimationPropertyChanged() {
        if (!this.mUsingProperties) {
            invalidateSelf();
        }
    }

    @Override // android.graphics.drawable.VivoSelectorComponent
    protected void onTargetSelectorChanged() {
        switchToUiThreadAnimation();
    }

    private void switchToUiThreadAnimation() {
        for (int i = 0; i < this.mRunningHwAnimators.size(); i++) {
            Animator animator = this.mRunningHwAnimators.get(i);
            animator.removeListener(this.mAnimationListener);
            animator.end();
        }
        this.mRunningHwAnimators.clear();
        clearHwProps();
        invalidateSelf();
    }
}
