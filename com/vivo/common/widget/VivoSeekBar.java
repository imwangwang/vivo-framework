package com.vivo.common.widget;

import android.R;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.AbsSeekBar;

/* loaded from: classes.dex */
public class VivoSeekBar extends AbsSeekBar {
    private boolean mIsDragging;
    private boolean mIsMoved;
    boolean mIsUserSeekable;
    private OnSeekBarChangeListener mOnSeekBarChangeListener;
    private int mPaddingLeft;
    private int mPaddingRight;
    private int mScaledTouchSlop;
    private int mTempProgress;
    private Drawable mThumb;
    private float mTouchDownX;
    float mTouchProgressOffset;

    public interface OnSeekBarChangeListener {
        void onProgressChanged(VivoSeekBar vivoSeekBar, int i, boolean z);

        void onStartTrackingTouch(VivoSeekBar vivoSeekBar);

        void onStopTrackingTouch(VivoSeekBar vivoSeekBar);
    }

    public VivoSeekBar(Context context) {
        this(context, null);
    }

    public VivoSeekBar(Context context, AttributeSet attrs) {
        this(context, attrs, R.attr.seekBarStyle);
    }

    public VivoSeekBar(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mTempProgress = 0;
        this.mIsMoved = false;
        this.mIsUserSeekable = true;
        this.mPaddingLeft = 0;
        this.mPaddingRight = 0;
        this.mScaledTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setOnSeekBarChangeListener(OnSeekBarChangeListener l) {
        this.mOnSeekBarChangeListener = l;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.widget.AbsSeekBar, android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        if (!this.mIsUserSeekable || !isEnabled()) {
            return false;
        }
        this.mThumb = getThumb();
        switch (event.getAction()) {
            case 0:
                if (isScrollContainer()) {
                    this.mTouchDownX = event.getX();
                } else {
                    setPressed(true);
                    if (this.mThumb != null) {
                        invalidate(this.mThumb.getBounds());
                    }
                    this.mTouchDownX = event.getX();
                    attemptClaimDrag();
                }
                this.mTempProgress = getProgress();
                this.mIsMoved = false;
                return true;
            case 1:
                if (this.mIsDragging) {
                    trackTouchEvent(event);
                    onStopTrackingTouchExtend();
                    setPressed(false);
                } else {
                    onStartTrackingTouchExtend();
                    trackTouchEvent(event);
                    onStopTrackingTouchExtend();
                }
                invalidate();
                return true;
            case 2:
                if (this.mIsDragging) {
                    trackTouchEvent(event);
                } else {
                    float x = event.getX();
                    if (Math.abs(x - this.mTouchDownX) > this.mScaledTouchSlop) {
                        setPressed(true);
                        if (this.mThumb != null) {
                            invalidate(this.mThumb.getBounds());
                        }
                        this.mIsMoved = true;
                        onStartTrackingTouchExtend();
                        trackTouchEvent(event);
                        attemptClaimDrag();
                    }
                }
                return true;
            case 3:
                if (this.mIsDragging) {
                    onStopTrackingTouchExtend();
                    setPressed(false);
                }
                invalidate();
                return true;
            default:
                return true;
        }
    }

    private void attemptClaimDrag() {
    }

    void onStartTrackingTouchExtend() {
        this.mIsDragging = true;
        if (this.mOnSeekBarChangeListener != null) {
            this.mOnSeekBarChangeListener.onStartTrackingTouch(this);
        }
    }

    void onStopTrackingTouchExtend() {
        this.mIsDragging = false;
        if (this.mOnSeekBarChangeListener != null) {
            this.mOnSeekBarChangeListener.onStopTrackingTouch(this);
        }
    }

    void onProgressRefresh(boolean fromUser) {
        if (this.mOnSeekBarChangeListener != null) {
            this.mOnSeekBarChangeListener.onProgressChanged(this, getProgress(), fromUser);
        }
    }

    private void trackTouchEvent(MotionEvent event) {
        float scale;
        float progress;
        int width = getWidth();
        int available = (width - this.mPaddingLeft) - this.mPaddingRight;
        int x = (int) event.getX();
        float progress2 = 0.0f;
        if (this.mIsDragging && this.mIsMoved) {
            int max = getMax();
            int temp = x - ((int) this.mTouchDownX);
            float scale2 = temp / available;
            progress = this.mTouchProgressOffset + this.mTempProgress + (max * scale2);
        } else {
            if (getLayoutDirection() == 1) {
                if (x > width - this.mPaddingRight) {
                    scale = 0.0f;
                } else if (x < this.mPaddingLeft) {
                    scale = 1.0f;
                } else {
                    float scale3 = ((available - x) + this.mPaddingLeft) / available;
                    progress2 = this.mTouchProgressOffset;
                    scale = scale3;
                }
            } else if (x < this.mPaddingLeft) {
                scale = 0.0f;
            } else if (x > width - this.mPaddingRight) {
                scale = 1.0f;
            } else {
                float scale4 = (x - this.mPaddingLeft) / available;
                progress2 = this.mTouchProgressOffset;
                scale = scale4;
            }
            int max2 = getMax();
            progress = progress2 + (max2 * scale);
        }
        setProgress((int) progress);
        onProgressRefresh(false);
    }
}
