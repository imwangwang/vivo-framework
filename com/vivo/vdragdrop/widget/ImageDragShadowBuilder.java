package com.vivo.vdragdrop.widget;

import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import com.vivo.vdragdrop.util.ScreenUtils;

/* loaded from: classes.dex */
public class ImageDragShadowBuilder extends View.DragShadowBuilder {
    private static GradientDrawable shadow;

    public ImageDragShadowBuilder(View arg0) {
        super(arg0);
        shadow = new GradientDrawable();
        shadow.setColor(-1);
        shadow.setGradientType(0);
        shadow.setCornerRadius(ScreenUtils.dipToPx(4));
    }

    @Override // android.view.View.DragShadowBuilder
    public void onProvideShadowMetrics(Point shadowSize, Point shadowTouchPoint) {
        int width = getView().getWidth();
        int height = getView().getHeight();
        shadow.setBounds(0, 0, width, height);
        shadowSize.set(width, height);
        shadowTouchPoint.set(width / 2, height / 2);
        super.onProvideShadowMetrics(shadowSize, shadowTouchPoint);
    }

    @Override // android.view.View.DragShadowBuilder
    public void onDrawShadow(Canvas canvas) {
        canvas.scale(2.0f, 2.0f);
        shadow.draw(canvas);
        super.onDrawShadow(canvas);
    }
}
