package com.vivo.multilands.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

/* loaded from: classes.dex */
public class BubbleTipsView extends RelativeLayout {
    private static final long DELAY_MILLS = 5000;
    private static final String TAG = "BubbleTipsPopupGuideWindow";
    private Runnable mHideBubbleRunnable;
    private AnimatorSet mHideSetAnimator;
    private LayoutChangedCallBack mLayoutChangedCallBack;
    private AnimatorSet mShowSetAnimator;

    public interface LayoutChangedCallBack {
        void onLayoutHeightUpdate(int i);
    }

    public BubbleTipsView(Context context) {
        super(context);
    }

    public BubbleTipsView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public BubbleTipsView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public BubbleTipsView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == 4 && getVisibility() == 0) {
            hide();
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        ImageView close = (ImageView) findViewById(51184014);
        close.setOnClickListener(new View.OnClickListener() { // from class: com.vivo.multilands.ui.BubbleTipsView$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onFinishInflate$0(view);
            }
        });
        addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.vivo.multilands.ui.BubbleTipsView$$ExternalSyntheticLambda1
            @Override // android.view.View.OnLayoutChangeListener
            public final void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                this.f$0.lambda$onFinishInflate$1(view, i, i2, i3, i4, i5, i6, i7, i8);
            }
        });
        initAnimator();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onFinishInflate$0(View v) {
        hide();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onFinishInflate$1(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
        if ((top != oldTop || bottom != oldBottom) && this.mLayoutChangedCallBack != null) {
            this.mLayoutChangedCallBack.onLayoutHeightUpdate(bottom - top);
        }
    }

    public void show() {
        showAnimator();
    }

    public void hide() {
        if (getVisibility() != 0) {
            return;
        }
        hideAnimator();
    }

    public void reloadTip() {
        TextView guide = (TextView) findViewById(51183926);
        guide.setText(getContext().getString(51250273));
    }

    private void showAnimator() {
        if (getVisibility() != 0 && !this.mShowSetAnimator.isRunning()) {
            postDelayed(new Runnable() { // from class: com.vivo.multilands.ui.BubbleTipsView$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$showAnimator$2();
                }
            }, 300L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showAnimator$2() {
        this.mShowSetAnimator.start();
    }

    private void hideAnimator() {
        if (getVisibility() == 0 && !this.mHideSetAnimator.isRunning()) {
            this.mHideSetAnimator.start();
        }
    }

    private void initAnimator() {
        ObjectAnimator showScaleXAnimator = ObjectAnimator.ofFloat(this, "scaleX", 0.8f, 1.0f);
        ObjectAnimator showScaleYAnimator = ObjectAnimator.ofFloat(this, "scaleY", 0.8f, 1.0f);
        ObjectAnimator showAlphaAnimator = ObjectAnimator.ofFloat(this, "alpha", 0.0f, 1.0f);
        this.mShowSetAnimator = new AnimatorSet();
        this.mShowSetAnimator.playTogether(showScaleXAnimator, showScaleYAnimator, showAlphaAnimator);
        this.mShowSetAnimator.setDuration(300L);
        this.mShowSetAnimator.setInterpolator(new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f));
        this.mShowSetAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.BubbleTipsView.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                BubbleTipsView.this.setVisibility(0);
            }
        });
        ObjectAnimator hideScaleXAnimator = ObjectAnimator.ofFloat(this, "scaleX", 1.0f, 0.8f);
        ObjectAnimator hideScaleYAnimator = ObjectAnimator.ofFloat(this, "scaleY", 1.0f, 0.8f);
        ObjectAnimator hideAlphaAnimator = ObjectAnimator.ofFloat(this, "alpha", 1.0f, 0.0f);
        this.mHideSetAnimator = new AnimatorSet();
        this.mHideSetAnimator.playTogether(hideScaleXAnimator, hideScaleYAnimator, hideAlphaAnimator);
        this.mHideSetAnimator.setDuration(300L);
        this.mHideSetAnimator.setInterpolator(new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f));
        this.mHideSetAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.multilands.ui.BubbleTipsView.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                BubbleTipsView.this.setVisibility(4);
                if (BubbleTipsView.this.mHideBubbleRunnable != null) {
                    BubbleTipsView.this.mHideBubbleRunnable.run();
                }
            }
        });
    }

    public void setHideBubbleRunnable(Runnable hideBubbleRunnable) {
        this.mHideBubbleRunnable = hideBubbleRunnable;
    }

    public void setLayoutChangedCallBack(LayoutChangedCallBack layoutChangedCallBack) {
        this.mLayoutChangedCallBack = layoutChangedCallBack;
    }

    public void removeLayoutChangedCallBack() {
        this.mLayoutChangedCallBack = null;
    }
}
