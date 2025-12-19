package com.vivo.burnin;

import android.view.View;
import android.view.ViewGroup;
import com.vivo.framework.wifiview.VivoWifiViewUtil;

/* loaded from: classes.dex */
public class MoveOptimizer implements IOptimizer {
    private static final String AWEME_BOTTOM_NAVIGATION_BAR_NAME = "root_view";
    private static final String AWEME_RIGHT_NAVIGATION_BAR_NAME = "FeedRightScaleView";
    private static final String AWEME_TOP_NAVIGATION_BAR_NAME = "MainTitleBarContainer";
    private static final float MOVE_DISTANCE = 0.5f;
    private static final float MOVE_RADIUS = 3.0f;
    private static final String SMILE_BOTTOM_NAVIGATION_BAR_NAME = "bottom_bar_container";
    private int mMoveNumber = 0;
    private float mOriginalTranslationX;
    private float mOriginalTranslationY;

    @Override // com.vivo.burnin.IOptimizer
    public boolean shouldOptimize(View view, int minHeight, int maxHeight, boolean oversea, String pkgName) {
        this.mOriginalTranslationX = view.getTranslationX();
        this.mOriginalTranslationY = view.getTranslationY();
        if (oversea || view.getParent() == view.getRootView() || view.toString() == null) {
            return false;
        }
        String name = view.toString();
        int appWidth = view.getResources().getConfiguration().windowConfiguration.getAppBounds().width();
        boolean isViewGroup = view instanceof ViewGroup;
        if (!VivoWifiViewUtil.DOUYIN.PKG_DOUYIN.equals(pkgName) && !"com.ss.android.ugc.aweme.lite".equals(pkgName)) {
            return (VivoWifiViewUtil.KUAISHOU.PKG_KUAISHOU.equals(pkgName) || "com.kuaishou.nebula".equals(pkgName)) && isViewGroup && name.contains(SMILE_BOTTOM_NAVIGATION_BAR_NAME) && view.getWidth() >= appWidth;
        }
        boolean awemeBottomMatch = isViewGroup && name.contains(AWEME_BOTTOM_NAVIGATION_BAR_NAME) && view.getWidth() >= appWidth;
        boolean awemeTopMatch = isViewGroup && name.contains(AWEME_TOP_NAVIGATION_BAR_NAME) && view.getWidth() >= appWidth;
        boolean awemeRightMatch = isViewGroup && name.contains(AWEME_RIGHT_NAVIGATION_BAR_NAME);
        return awemeBottomMatch || awemeTopMatch || awemeRightMatch;
    }

    @Override // com.vivo.burnin.IOptimizer
    public void optimize(View view) {
        float translationX = view.getTranslationX();
        float translationY = view.getTranslationY();
        if ((this.mMoveNumber <= 10 && this.mMoveNumber % 2 == 0) || (this.mMoveNumber >= 13 && this.mMoveNumber <= 23 && this.mMoveNumber % 2 == 1)) {
            translationY += 0.5f;
        }
        if ((this.mMoveNumber <= 11 && this.mMoveNumber % 2 == 1) || (this.mMoveNumber >= 36 && this.mMoveNumber <= 46 && this.mMoveNumber % 2 == 0)) {
            translationX -= 0.5f;
        }
        if ((this.mMoveNumber >= 12 && this.mMoveNumber <= 22 && this.mMoveNumber % 2 == 0) || (this.mMoveNumber >= 25 && this.mMoveNumber <= 35 && this.mMoveNumber % 2 == 1)) {
            translationX += 0.5f;
        }
        if ((this.mMoveNumber >= 24 && this.mMoveNumber <= 34 && this.mMoveNumber % 2 == 0) || (this.mMoveNumber >= 37 && this.mMoveNumber <= 47 && this.mMoveNumber % 2 == 1)) {
            translationY -= 0.5f;
        }
        if (translationX > this.mOriginalTranslationX + MOVE_RADIUS) {
            translationX = this.mOriginalTranslationX + MOVE_RADIUS;
        }
        if (translationX < this.mOriginalTranslationX - MOVE_RADIUS) {
            translationX = this.mOriginalTranslationX - MOVE_RADIUS;
        }
        if (translationY > this.mOriginalTranslationY + 6.0f) {
            translationY = this.mOriginalTranslationY + 6.0f;
        }
        view.setTranslationX(translationX);
        view.setTranslationY(translationY);
        if (this.mMoveNumber < 47) {
            this.mMoveNumber++;
        } else {
            this.mMoveNumber = 0;
        }
    }
}
