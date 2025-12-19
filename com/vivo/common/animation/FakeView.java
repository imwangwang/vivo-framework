package com.vivo.common.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;

/* loaded from: classes.dex */
public class FakeView extends View {
    private View mFakedView;

    public FakeView(Context context) {
        super(context);
    }

    public FakeView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setFakedView(View view) {
        this.mFakedView = view;
    }

    public View getFakeView() {
        return this.mFakedView;
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(View.MeasureSpec.makeMeasureSpec(this.mFakedView.getMeasuredWidth(), 1073741824), View.MeasureSpec.makeMeasureSpec(this.mFakedView.getMeasuredHeight(), 1073741824));
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.mFakedView != null) {
            this.mFakedView.draw(canvas);
        }
    }
}
