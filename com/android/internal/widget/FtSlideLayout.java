package com.android.internal.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.LinearLayout;
import android.widget.Scroller;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class FtSlideLayout extends LinearLayout {
    private static final PathInterpolator mInterpolator = new PathInterpolator(0.15f, 0.25f, 0.15f, 1.0f);
    private final String TAG;
    private Scroller mScroller;

    public FtSlideLayout(Context context) {
        this(context, null);
    }

    public FtSlideLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FtSlideLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public FtSlideLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.TAG = "FtSlideLayout";
        this.mScroller = new Scroller(context, mInterpolator);
    }

    public void refreshMenuItemEnable() {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child != null) {
                child.setFocusable(true);
                child.setEnabled(true);
            }
        }
    }

    public void refreshMenuItemEnable(int layoutVisibleWidth) {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child != null) {
                int center = (int) ((child.getX() + child.getHeight()) - getScrollX());
                if (center > layoutVisibleWidth) {
                    child.setFocusable(false);
                    child.setEnabled(false);
                } else {
                    child.setFocusable(true);
                    child.setEnabled(true);
                }
            }
        }
    }

    public void scrollToNextPage(int dx, int duration) {
        doScrollTo(dx, duration);
    }

    public void scrollToPriviousPage(int dx, int duration) {
        doScrollTo(dx, duration);
    }

    public void doScrollTo(int dx, int duration) {
        VLog.d("FtSlideLayout", "scroll to ScrollX:" + getScrollX() + " dx:" + dx);
        this.mScroller.startScroll(getScrollX(), 0, dx, 0, duration);
        invalidate();
    }

    @Override // android.view.View
    public void computeScroll() {
        if (this.mScroller.computeScrollOffset()) {
            scrollTo(this.mScroller.getCurrX(), 0);
            invalidate();
        }
        super.computeScroll();
    }

    public void resetScroll() {
        scrollTo(0, 0);
    }

    private class FlingInterpolator implements Interpolator {
        private FlingInterpolator() {
        }

        @Override // android.animation.TimeInterpolator
        public float getInterpolation(float input) {
            return ((float) Math.pow(input - 1.0f, 3.0d)) + 1.0f;
        }
    }
}
