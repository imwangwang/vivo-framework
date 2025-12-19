package com.vivo.vdragdrop.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.widget.ImageView;
import com.vivo.vdragdrop.util.ScreenUtils;

/* loaded from: classes.dex */
public class ImageShadowView extends ImageView {
    private Path clipPath;
    private int radius;
    private RectF rectF;

    public ImageShadowView(Context context) {
        super(context);
        init();
    }

    public ImageShadowView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ImageShadowView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    private void init() {
        this.clipPath = new Path();
        this.rectF = new RectF();
        this.radius = ScreenUtils.dipToPx(4);
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.clipPath != null && this.rectF != null) {
            this.clipPath.reset();
            this.rectF.set(0.0f, 0.0f, getWidth(), getHeight());
            this.clipPath.addRoundRect(this.rectF, this.radius, this.radius, Path.Direction.CW);
            canvas.clipPath(this.clipPath);
        }
        super.onDraw(canvas);
    }
}
