package com.vivo.vdragdrop.widget;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import com.vivo.vdragdrop.util.Logger;
import com.vivo.vdragdrop.util.ScreenUtils;

/* loaded from: classes.dex */
public class TextDragShadowBuilder extends View.DragShadowBuilder {
    private static GradientDrawable shadow;

    public TextDragShadowBuilder(View arg0) {
        super(arg0);
        shadow = new GradientDrawable();
        try {
            if (ScreenUtils.getNightModeStatus(arg0.getContext().getApplicationContext())) {
                shadow.setColor(Color.parseColor("#282828"));
            } else {
                shadow.setColor(-1);
            }
        } catch (Exception e) {
            Logger.e("TextDragShadowBuilder:,", e.getMessage());
        }
        shadow.setGradientType(0);
        shadow.setCornerRadius(ScreenUtils.dipToPx(4));
    }

    @Override // android.view.View.DragShadowBuilder
    public void onProvideShadowMetrics(Point shadowSize, Point shadowTouchPoint) {
        int width = (int) (getView().getWidth() * 0.67d);
        int height = (int) (getView().getHeight() * 0.67d);
        shadowSize.set(width, height);
        shadowTouchPoint.set(width / 2, height / 2);
        shadow.setBounds(0, 0, getView().getWidth(), getView().getHeight());
        super.onProvideShadowMetrics(shadowSize, shadowTouchPoint);
    }

    @Override // android.view.View.DragShadowBuilder
    public void onDrawShadow(Canvas canvas) {
        int width = (int) (getView().getWidth() * 0.67d);
        int height = (int) (getView().getHeight() * 0.67d);
        canvas.scale(0.67f, 0.67f, width / 2.0f, height / 2.0f);
        shadow.draw(canvas);
        super.onDrawShadow(canvas);
    }
}
