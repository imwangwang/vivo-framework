package com.vivo.common.animation;

import android.R;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Checkable;
import android.widget.IVigourTierConfig;

/* loaded from: classes.dex */
public class ListEditControl implements Checkable {
    private static final int MAX_CHILD = 20;
    private static final String TAG = "ListEditControl";
    private Context mContext;
    private float mCurrentProgess;
    private Drawable mDrawable;
    private int mMovingDis;
    private ViewGroup mParent;
    private int mSelfHeight;
    private int mSelfWidth;
    private View mTopView;
    private boolean mCheck = false;
    private View[] mAnimateViewSet = new View[20];
    private float[] mAnimateViewOrginPos = new float[20];
    private int mControlViewCount = 0;
    private boolean mCheckAlignLeft = true;
    private int mLeftMargin = 15;
    private int mRightMargin = 15;
    private int mTopMargin = -1;
    private int mAlpha = 0;
    private int mVisible = 0;
    private boolean mLayoutRtl = false;
    private boolean isPadOs3 = IVigourTierConfig.PAD_OS_3_0;

    private void Log(String str) {
        Log.d(TAG, str);
    }

    public ListEditControl(Context context, ViewGroup parent) {
        this.mParent = parent;
        this.mContext = context;
    }

    @Override // android.widget.Checkable
    public boolean isChecked() {
        return this.mCheck;
    }

    @Override // android.widget.Checkable
    public void setChecked(boolean checked) {
        this.mCheck = checked;
        if (this.mDrawable != null) {
            int i = R.attr.state_enabled;
            if (checked) {
                Drawable drawable = this.mDrawable;
                if (!this.mParent.isEnabled()) {
                    i = -16842910;
                }
                drawable.setState(new int[]{R.attr.state_checked, R.attr.state_focused, i});
                return;
            }
            Drawable drawable2 = this.mDrawable;
            if (!this.mParent.isEnabled()) {
                i = -16842910;
            }
            drawable2.setState(new int[]{-16842912, R.attr.state_focused, i});
        }
    }

    @Override // android.widget.Checkable
    public void toggle() {
        setChecked(!this.mCheck);
    }

    public void draw(Canvas canvas) {
        float startY;
        float startX;
        if (this.mVisible != 0) {
            return;
        }
        if (this.mTopMargin == -1) {
            startY = ((this.mParent.getHeight() + ((this.mTopView == null || this.mTopView.getVisibility() != 0) ? 0 : this.mTopView.getHeight())) - this.mSelfHeight) / 2;
        } else {
            startY = this.mTopMargin + (this.mTopView == null ? 0 : this.mTopView.getHeight());
        }
        if ((this.mCheckAlignLeft && !isLayoutRtl()) || (!this.mCheckAlignLeft && isLayoutRtl())) {
            startX = this.mParent.getX() + this.mLeftMargin;
        } else {
            startX = ((this.mParent.getX() + this.mParent.getWidth()) - this.mSelfWidth) - this.mLeftMargin;
        }
        if (this.mDrawable != null) {
            this.mDrawable.setBounds(0, 0, this.mDrawable.getIntrinsicWidth(), this.mDrawable.getIntrinsicHeight());
            canvas.save();
            canvas.translate(startX, startY);
            this.mDrawable.setAlpha(this.mAlpha);
            this.mDrawable.draw(canvas);
            canvas.restore();
        }
    }

    public void setCheckAlignLeftOrRight(boolean left) {
        this.mCheckAlignLeft = left;
        computeMovingDistance();
    }

    public void setCheckMarginLeft(int value) {
        this.mLeftMargin = value;
        computeMovingDistance();
    }

    private void computeMovingDistance() {
        this.mMovingDis = this.mLeftMargin + this.mSelfWidth + this.mRightMargin;
        if (!this.mCheckAlignLeft) {
            this.mMovingDis = -(this.mLeftMargin + this.mSelfWidth + this.mRightMargin);
        } else {
            this.mMovingDis = this.mSelfWidth + this.mRightMargin + this.mLeftMargin;
        }
    }

    public void setCheckMarginTop(int value) {
        this.mTopMargin = value;
    }

    public void setCheckMarginRight(int value) {
        this.mRightMargin = value;
        computeMovingDistance();
    }

    public void addAnimateChildView(View view) {
        if (this.mControlViewCount >= 20) {
            return;
        }
        this.mAnimateViewSet[this.mControlViewCount] = view;
        this.mAnimateViewOrginPos[this.mControlViewCount] = view.getX();
        this.mControlViewCount++;
    }

    void jumpDrawablesToCurrentState() {
        if (this.mDrawable != null) {
            this.mDrawable.jumpToCurrentState();
        }
    }

    void clearAnimateChildView() {
        this.mControlViewCount = 0;
    }

    public void setVisible(int visible) {
        this.mVisible = visible;
    }

    public int getVisible() {
        return this.mVisible;
    }

    public void setTopView(View view) {
        this.mTopView = view;
    }

    public void onAnimateUpdate(float p) {
        this.mCurrentProgess = p;
        if (!this.isPadOs3 || (this.isPadOs3 && (p == 0.0f || p == 1.0f))) {
            this.mAlpha = (int) (255.0f * p);
        }
        boolean isLayoutRtl = isLayoutRtl();
        for (int i = 0; i < this.mControlViewCount; i++) {
            if (!isLayoutRtl) {
                this.mAnimateViewSet[i].setTranslationX(this.mMovingDis * p);
            } else {
                this.mAnimateViewSet[i].setTranslationX((-p) * this.mMovingDis);
            }
        }
        this.mParent.invalidate();
    }

    protected boolean isInit() {
        if (this.mDrawable != null) {
            this.mDrawable.setCallback(null);
            this.mParent.unscheduleDrawable(this.mDrawable);
            this.mDrawable.setCallback(this.mParent);
            return true;
        }
        return false;
    }

    protected void init(Drawable drawable, int left, int top, int right, boolean ltr) {
        this.mDrawable = drawable;
        this.mLeftMargin = left;
        this.mTopMargin = top;
        this.mRightMargin = right;
        this.mCheckAlignLeft = ltr;
        this.mDrawable.setCallback(null);
        this.mParent.unscheduleDrawable(this.mDrawable);
        this.mDrawable.setCallback(this.mParent);
        setChecked(false);
        this.mSelfWidth = this.mDrawable.getIntrinsicWidth();
        this.mSelfHeight = this.mDrawable.getIntrinsicHeight();
        computeMovingDistance();
        Log("mSelfWidth:" + this.mSelfWidth + "   mSelfHeight:" + this.mSelfHeight);
    }

    protected boolean verifyDrawable(Drawable who) {
        if (this.mDrawable != null && this.mDrawable.equals(who)) {
            return true;
        }
        return false;
    }

    protected void setLayoutRtl(boolean value) {
        this.mLayoutRtl = value;
    }

    private boolean isLayoutRtl() {
        return this.mLayoutRtl;
    }

    public boolean isVisible() {
        if (this.mAlpha == 0 || this.mVisible != 0) {
            return false;
        }
        return true;
    }

    public void setAlpha(int alpha) {
        this.mAlpha = alpha;
    }
}
