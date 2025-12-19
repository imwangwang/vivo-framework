package com.vivo.common.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.CheckBox;
import android.widget.Checkable;
import android.widget.RelativeLayout;

/* loaded from: classes.dex */
public class CheckableRelativeLayout extends RelativeLayout implements Checkable, IListEditControl {
    private ListEditControl mEditControl;

    public CheckableRelativeLayout(Context context) {
        super(context);
        inital(context);
    }

    public CheckableRelativeLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        inital(context);
    }

    private void inital(Context context) {
        setWillNotDraw(false);
        this.mEditControl = new ListEditControl(context, this);
    }

    @Override // android.widget.Checkable
    public boolean isChecked() {
        return this.mEditControl.isChecked();
    }

    @Override // android.widget.Checkable
    public void setChecked(boolean checked) {
        this.mEditControl.setChecked(checked);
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

    public boolean isEditControlVisible() {
        return this.mEditControl.isVisible();
    }

    public void onInitializeAccessibilityEventInternal(AccessibilityEvent event) {
        super.onInitializeAccessibilityEventInternal(event);
        if (isEditControlVisible()) {
            event.setChecked(isChecked());
        }
    }

    public void onInitializeAccessibilityNodeInfoInternal(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfoInternal(info);
        if (isEditControlVisible()) {
            info.setCheckable(true);
            info.setChecked(isChecked());
        }
    }

    @Override // android.widget.RelativeLayout, android.view.ViewGroup, android.view.View
    public CharSequence getAccessibilityClassName() {
        if (isEditControlVisible()) {
            return CheckBox.class.getName();
        }
        return "";
    }
}
