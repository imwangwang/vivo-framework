package com.vivo.burnin;

import android.graphics.Rect;
import android.os.SystemProperties;
import android.view.View;
import android.view.ViewRootImpl;
import android.view.ViewTreeObserver;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class OptimizeHelper {
    public static final boolean DEBUG = false;
    private static final long MOVE_DURATION = 60000;
    public static final String TAG = "BurnDebug";
    private static final int TIKTOK_BOTTOM_MAX_HEIGHT = 80;
    private static final int TIKTOK_BOTTOM_MIN_HEIGHT = 30;
    private static String mPackageName;
    private Runnable mMoveTask;
    private ViewTreeObserver.OnPreDrawListener mOnPreDrawListener;
    private float mOriginalTranslationX;
    private float mOriginalTranslationY;
    private final View mView;
    private static final boolean isOverSeas = "yes".equals(SystemProperties.get("ro.vivo.product.overseas", "no"));
    private static final boolean isOLedScreen = SystemProperties.get("persist.vivo.phone.panel_type", "unknown").toLowerCase().startsWith("amoled");
    private static boolean hasCheckedPackage = false;
    private static boolean isTargetPackage = false;
    private static final List<String> APP_SET = new ArrayList<String>() { // from class: com.vivo.burnin.OptimizeHelper.1
        {
            add(VivoWifiViewUtil.DOUYIN.PKG_DOUYIN);
            add("com.ss.android.ugc.aweme.lite");
            add(VivoWifiViewUtil.KUAISHOU.PKG_KUAISHOU);
            add("com.kuaishou.nebula");
        }
    };
    private static final List<String> ACTIVITY_SET = new ArrayList<String>() { // from class: com.vivo.burnin.OptimizeHelper.2
        {
            add("SplashActivity");
            add("TeenMainActivity");
            add("HomeActivity");
        }
    };
    private boolean preDrawBackground = false;
    private boolean preDrawFilter = false;
    private boolean preDrawMove = false;
    private boolean hasPreDrawListener = false;
    private boolean hasMoveTask = false;
    private final int mTiktokMinBottomHeight = dipsToPixels(30);
    private final int mTiktokMaxBottomHeight = dipsToPixels(80);
    private final IOptimizer mBackgroundOptimizer = new BackgroundOptimizer();
    private final IOptimizer mFilterOptimizer = new FilterOptimizer();
    private final IOptimizer mMoveOptimizer = new MoveOptimizer();

    public OptimizeHelper(View view) {
        this.mView = view;
    }

    public boolean shouldOptimize() {
        if (!isOLedScreen) {
            return false;
        }
        if (!hasCheckedPackage) {
            hasCheckedPackage = true;
            mPackageName = this.mView.getContext().getPackageName();
            if (APP_SET.contains(mPackageName)) {
                isTargetPackage = true;
            }
        }
        if (!isTargetPackage || !ACTIVITY_SET.contains(getSimpleActivityName()) || !showInScreen()) {
            return false;
        }
        this.mOriginalTranslationX = this.mView.getTranslationX();
        this.mOriginalTranslationY = this.mView.getTranslationY();
        if (this.mBackgroundOptimizer.shouldOptimize(this.mView, this.mTiktokMinBottomHeight, this.mTiktokMaxBottomHeight, isOverSeas, mPackageName)) {
            this.preDrawBackground = true;
        }
        if (this.mFilterOptimizer.shouldOptimize(this.mView, this.mTiktokMinBottomHeight, this.mTiktokMaxBottomHeight, isOverSeas, mPackageName)) {
            this.preDrawFilter = true;
        }
        if (this.mMoveOptimizer.shouldOptimize(this.mView, this.mTiktokMinBottomHeight, this.mTiktokMaxBottomHeight, isOverSeas, mPackageName)) {
            this.preDrawMove = true;
        }
        return this.preDrawBackground || this.preDrawFilter || this.preDrawMove;
    }

    public void addOptimizeTask() {
        if (this.preDrawBackground || this.preDrawFilter) {
            initPreDrawListener();
            addPreDrawListener();
        }
        if (this.preDrawMove) {
            initMoveTask();
            postMoveTask();
        }
    }

    public void removeOptimizeTask() {
        removePreDrawListener();
        removeMoveTask();
    }

    private void initPreDrawListener() {
        if (this.mOnPreDrawListener != null) {
            return;
        }
        this.mOnPreDrawListener = new ViewTreeObserver.OnPreDrawListener() { // from class: com.vivo.burnin.OptimizeHelper$$ExternalSyntheticLambda1
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public final boolean onPreDraw() {
                return this.f$0.lambda$initPreDrawListener$0();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$initPreDrawListener$0() {
        if (this.preDrawBackground) {
            this.mBackgroundOptimizer.optimize(this.mView);
        }
        if (this.preDrawFilter) {
            this.mFilterOptimizer.optimize(this.mView);
            return true;
        }
        return true;
    }

    private void addPreDrawListener() {
        if (this.mView.getViewTreeObserver().isAlive() && !this.hasPreDrawListener) {
            this.hasPreDrawListener = true;
            this.mView.getViewTreeObserver().addOnPreDrawListener(this.mOnPreDrawListener);
        }
    }

    private void removePreDrawListener() {
        if (this.mView.getViewTreeObserver().isAlive() && this.mOnPreDrawListener != null) {
            this.hasPreDrawListener = false;
            this.mView.getViewTreeObserver().removeOnPreDrawListener(this.mOnPreDrawListener);
        }
    }

    private void initMoveTask() {
        if (this.mMoveTask != null) {
            return;
        }
        this.mMoveTask = new Runnable() { // from class: com.vivo.burnin.OptimizeHelper$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$initMoveTask$1();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$initMoveTask$1() {
        this.mMoveOptimizer.optimize(this.mView);
        this.hasMoveTask = false;
        if (showInScreen()) {
            postMoveTask();
        }
    }

    private void postMoveTask() {
        if (!this.hasMoveTask) {
            this.hasMoveTask = true;
            this.mView.postDelayed(this.mMoveTask, MOVE_DURATION);
        }
    }

    private void removeMoveTask() {
        if (this.hasMoveTask) {
            this.hasMoveTask = false;
            this.mView.removeCallbacks(this.mMoveTask);
            this.mView.setTranslationX(this.mOriginalTranslationX);
            this.mView.setTranslationY(this.mOriginalTranslationY);
        }
    }

    private boolean showInScreen() {
        return this.mView.getVisibility() == 0 && this.mView.getGlobalVisibleRect(new Rect());
    }

    private String getSimpleActivityName() {
        CharSequence name;
        ViewRootImpl viewRootImpl = this.mView.getViewRootImpl();
        if (viewRootImpl == null || (name = viewRootImpl.getTitle()) == null) {
            return "";
        }
        String[] split = name.toString().split("\\.");
        return split.length > 0 ? split[split.length - 1] : "";
    }

    private int dipsToPixels(int dips) {
        float scale = this.mView.getContext().getResources().getDisplayMetrics().density;
        return (int) ((dips * scale) + 0.5f);
    }
}
