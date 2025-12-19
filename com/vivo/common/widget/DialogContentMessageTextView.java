package com.vivo.common.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.TextView;

/* loaded from: classes.dex */
public class DialogContentMessageTextView extends TextView {
    public DialogContentMessageTextView(Context context) {
        super(context);
    }

    public DialogContentMessageTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (getLineCount() >= 2) {
            setGravity(8388627);
        } else {
            setGravity(17);
        }
    }
}
