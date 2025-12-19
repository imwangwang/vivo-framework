package com.vivo.common.widget;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

/* loaded from: classes.dex */
public class DialogButtonPanel extends LinearLayout {
    private static final boolean isRom13 = true;

    public DialogButtonPanel(Context context) {
        super(context);
    }

    public DialogButtonPanel(Context context, AttributeSet attr) {
        super(context, attr);
    }

    public DialogButtonPanel(Context context, AttributeSet attr, int defStyle) {
        super(context, attr, defStyle);
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        int buttonCount = 0;
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View view = getChildAt(i);
            if (view.getVisibility() == 0 && (view instanceof Button)) {
                buttonCount++;
                Button button = (Button) view;
                if (button.getText() != null) {
                    int lineCount = button.getLineCount();
                    int isEllopsis = button.getLayout() != null ? button.getLayout().getEllipsisCount(lineCount - 1) : 0;
                    if (isEllopsis != 0) {
                        setStacked(true);
                    }
                }
            }
        }
    }

    private void setStacked(boolean z) {
        setOrientation(z ? 1 : 0);
    }

    public void resetDividerDrawable() throws Resources.NotFoundException {
        Drawable divier = this.mContext.getResources().getDrawable(50464280, null);
        if (divier != null) {
            super.setDividerDrawable(divier);
        }
    }

    public void resetTopMargin() throws Resources.NotFoundException {
        int topmargin = this.mContext.getResources().getDimensionPixelSize(51118554);
        int bottommargin = this.mContext.getResources().getDimensionPixelSize(51118550);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) getLayoutParams();
        lp.topMargin = topmargin;
        lp.bottomMargin = bottommargin;
    }

    public void updateLeftRightMargin() throws Resources.NotFoundException {
        int startmargin = this.mContext.getResources().getDimensionPixelSize(51118548);
        int endmargin = this.mContext.getResources().getDimensionPixelSize(51118547);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) getLayoutParams();
        lp.leftMargin = startmargin;
        lp.rightMargin = endmargin;
        lp.setMarginStart(startmargin);
        lp.setMarginEnd(endmargin);
    }
}
