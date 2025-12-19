package com.vivo.common.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.Checkable;

/* loaded from: classes.dex */
public class CheckableViewGroup extends ViewGroup implements Checkable, IListEditControl {
    private ListEditControl mEditControl;

    public CheckableViewGroup(Context context, AttributeSet attrs) {
        super(context, attrs);
        inital(context);
    }

    private void inital(Context context) {
        this.mEditControl = new ListEditControl(context, this);
        setWillNotDraw(false);
    }

    @Override // android.widget.Checkable
    public boolean isChecked() {
        return this.mEditControl.isChecked();
    }

    @Override // android.widget.Checkable
    public void setChecked(boolean checked) {
        this.mEditControl.setChecked(checked);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
    }

    @Override // android.widget.Checkable
    public void toggle() {
        this.mEditControl.toggle();
        invalidate();
    }

    @Override // com.vivo.common.animation.IListEditControl
    public ListEditControl getEditControl() {
        return this.mEditControl;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mEditControl != null) {
            this.mEditControl.draw(canvas);
        }
    }

    @Override // android.view.View
    protected boolean verifyDrawable(Drawable who) {
        if (this.mEditControl != null && this.mEditControl.verifyDrawable(who)) {
            invalidate();
        }
        return super.verifyDrawable(who);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void jumpDrawablesToCurrentState() {
        super.jumpDrawablesToCurrentState();
        if (this.mEditControl != null) {
            this.mEditControl.jumpDrawablesToCurrentState();
        }
    }
}
