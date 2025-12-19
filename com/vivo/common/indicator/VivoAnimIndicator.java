package com.vivo.common.indicator;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.RelativeLayout;

/* loaded from: classes.dex */
public class VivoAnimIndicator extends RelativeLayout implements PageIndicator {
    private static final boolean DEBUG = false;
    private static final String TAG = "VivoAnimIndicator";
    private Context mContext;
    private VivoCountIndicator mCountIndicator;
    private ImageView mIndicatorAnim;

    public VivoAnimIndicator(Context context) {
        super(context);
        this.mContext = null;
        this.mCountIndicator = null;
        this.mIndicatorAnim = null;
        init(context);
    }

    public VivoAnimIndicator(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mContext = null;
        this.mCountIndicator = null;
        this.mIndicatorAnim = null;
        init(context);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        this.mCountIndicator = (VivoCountIndicator) findViewById(51183989);
        this.mIndicatorAnim = (ImageView) findViewById(51183829);
        this.mCountIndicator.setIndicatorAnim(this.mIndicatorAnim);
    }

    private void init(Context context) {
        this.mContext = context;
    }

    public void setMaxAnalogCount(int maxAnalogCount) {
        this.mCountIndicator.setMaxAnalogCount(maxAnalogCount);
    }

    public void setActiveIndicator(Drawable d) {
        this.mCountIndicator.setActiveIndicator(d);
    }

    public void setNomalIndicator(Drawable d) {
        this.mCountIndicator.setNomalIndicator(d);
    }

    public void setIndicatorDrawable(Drawable nomal, Drawable active, int id) {
        this.mCountIndicator.setNomalIndicator(nomal);
        this.mCountIndicator.setActiveIndicator(active);
        this.mCountIndicator.setIndicatorArray(id);
    }

    @Override // com.vivo.common.indicator.PageIndicator
    public void setTotalLevel(int totalLevel) {
        this.mCountIndicator.setTotalLevel(totalLevel);
    }

    @Override // com.vivo.common.indicator.PageIndicator
    public void setLevel(int currentLevel) {
        this.mCountIndicator.setLevel(currentLevel);
    }

    public void showIndicatorsAnim(Handler handler) {
        this.mCountIndicator.showIndicatorsAnim(handler);
    }

    @Override // com.vivo.common.indicator.PageIndicator
    public boolean setLevel(int totalLevel, int currentLevel) {
        return this.mCountIndicator.setLevel(totalLevel, currentLevel);
    }

    @Override // com.vivo.common.indicator.PageIndicator
    public boolean isIndicatorScrolling() {
        return false;
    }

    @Override // com.vivo.common.indicator.PageIndicator
    public void updateIndicator(int progress, int width) {
        this.mCountIndicator.updateIndicator(progress, width);
    }
}
