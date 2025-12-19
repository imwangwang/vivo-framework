package com.vivo.burnin;

import android.graphics.drawable.ColorDrawable;
import android.view.View;
import com.vivo.framework.wifiview.VivoWifiViewUtil;

/* loaded from: classes.dex */
public class BackgroundOptimizer implements IOptimizer {
    private static final int BACKGROUND_COLOR = -13619152;

    @Override // com.vivo.burnin.IOptimizer
    public boolean shouldOptimize(View view, int minHeight, int maxHeight, boolean oversea, String pkgName) {
        int width = view.getWidth();
        int height = view.getHeight();
        int appWidth = view.getResources().getConfiguration().windowConfiguration.getAppBounds().width();
        boolean parentMatch = view.getParent() != view.getRootView();
        boolean heightMatch = height > minHeight && height < maxHeight;
        boolean backgroundMatch = view.getBackground() instanceof ColorDrawable;
        boolean widthMatch = width >= appWidth;
        if (parentMatch && heightMatch && backgroundMatch && widthMatch) {
            if (oversea && "com.ss.android.ugc.trill".equals(pkgName)) {
                if (view.toString().contains("navigationBarBackground")) {
                    return false;
                }
                int[] location = view.getLocationOnScreen();
                if (location[1] <= 0) {
                    return false;
                }
            }
            int backgroundColor = ((ColorDrawable) view.getBackground()).getColor();
            if (VivoWifiViewUtil.DOUYIN.PKG_DOUYIN.equals(pkgName) || "com.ss.android.ugc.aweme.lite".equals(pkgName)) {
                return Integer.toHexString(backgroundColor).contains("000000");
            }
        }
        return false;
    }

    @Override // com.vivo.burnin.IOptimizer
    public void optimize(View view) {
        if (view.getBackground() instanceof ColorDrawable) {
            int color = ((ColorDrawable) view.getBackground()).getColor();
            if (Integer.toHexString(color).contains("000000")) {
                view.setBackgroundColor(BACKGROUND_COLOR);
            }
        }
    }
}
