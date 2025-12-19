package com.vivo.common.widget;

import android.content.Context;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.view.View;
import com.android.internal.view.menu.ListMenuItemView;

/* loaded from: classes.dex */
public class VListMenuItemView extends ListMenuItemView {
    private int mHalfScreenWidth;

    public VListMenuItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mHalfScreenWidth = 280;
        this.mHalfScreenWidth = dp2px(this.mHalfScreenWidth);
    }

    public VListMenuItemView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mHalfScreenWidth = 280;
        this.mHalfScreenWidth = dp2px(this.mHalfScreenWidth);
    }

    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (getMeasuredWidth() > this.mHalfScreenWidth) {
            measure(View.MeasureSpec.makeMeasureSpec(this.mHalfScreenWidth, 1073741824), heightMeasureSpec);
        }
    }

    private int dp2px(int dp) {
        float density = Resources.getSystem().getDisplayMetrics().density;
        return (int) ((dp * density) + 0.5f);
    }
}
