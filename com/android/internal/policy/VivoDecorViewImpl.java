package com.android.internal.policy;

import android.app.ActivityThread;
import android.app.WindowConfiguration;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.FtBuild;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.FtFeature;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewRootImpl;
import android.view.Window;
import com.android.internal.policy.NavigationBarWindow;
import com.android.internal.view.menu.ContextMenuBuilder;
import com.android.internal.view.menu.VivoContextMenuBuilder;
import com.android.internal.vivofreeform.VivoFreeformLayoutHelper;
import com.vivo.common.utils.VLog;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import java.util.ArrayList;
import java.util.Arrays;
import vivo.accessibilityenhance.TouchMotionHandler;

/* loaded from: classes.dex */
public class VivoDecorViewImpl implements IVivoDecorView {
    static final String TAG = "VivoDecorViewImpl";
    private DecorView mDecorView;
    private final VivoFreeformLayoutHelper mFreeformLayoutHelper;
    private int mLastWindowVisibility = 8;
    private TouchMotionHandler mTouchMotionHandler;
    private static final boolean DEBUG = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes");
    private static final boolean IS_VIVO_FREEFORM_SUPPORT = FtFeature.isFeatureSupport("vivo.software.freeform");
    private static final ArrayList<String> FORCE_BLACK_BG_COLOR_IN_SPLIT_ACTIVITIES = new ArrayList<>(Arrays.asList("com.tencent.qqlive.universal.wtoe.immersive.page.WTOEImmersivePlayActivity", "com.google.android.apps.nbu.files.documentbrowser.filepreview.FilePreviewActivity", "com.youku.android.smallvideo.entry.SmallVideoNoTranslucentActivity", "com.tencent.mm.plugin.account.ui.WelcomeActivity", "com.bilibili.bililive.room.ui.roomv3.LiveRoomActivityV3", "com.bilibili.ship.theseus.detail.UnitedBizDetailsActivity", VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_VOIP));

    public VivoDecorViewImpl(DecorView decorView) {
        this.mDecorView = decorView;
        this.mTouchMotionHandler = new TouchMotionHandler(decorView, decorView.getPhoneWindow().getContext());
        this.mFreeformLayoutHelper = new VivoFreeformLayoutHelper(decorView.getContext());
    }

    public boolean shouldColorViewsAnimate() {
        int windowVisibility = this.mDecorView.getWindowVisibility();
        if (this.mLastWindowVisibility == windowVisibility) {
            return this.mDecorView.getViewRootImpl() == null || !this.mDecorView.getViewRootImpl().getIsRotationChanging();
        }
        this.mLastWindowVisibility = windowVisibility;
        return false;
    }

    public void onAttachedToWindow(PhoneWindow phoneWindow) throws PackageManager.NameNotFoundException {
        NavigationBarWindow nav;
        if (this.mTouchMotionHandler != null) {
            this.mTouchMotionHandler.onAttached(phoneWindow.getAttributes().type);
        }
        phoneWindow.updateLogTag(phoneWindow.getAttributes());
        if ((this.mDecorView.getParent() instanceof ViewRootImpl) && (nav = (NavigationBarWindow) this.mDecorView.getViewRootImpl().getNavigationBarWindow()) != null) {
            nav.setCallback((NavigationBarWindow.Callback) phoneWindow.getNavigationBarWindowCallback());
        }
    }

    public void onDetachedFromWindow() {
        if (this.mTouchMotionHandler != null) {
            this.mTouchMotionHandler.onDetached();
        }
    }

    public void setWindow(PhoneWindow phoneWindow) throws PackageManager.NameNotFoundException {
        NavigationBarWindow nav;
        if (this.mTouchMotionHandler != null) {
            this.mTouchMotionHandler.onDetached();
        }
        if (this.mDecorView.isAttachedToWindow()) {
            phoneWindow.updateLogTag(phoneWindow.getAttributes());
            if ((this.mDecorView.getParent() instanceof ViewRootImpl) && (nav = (NavigationBarWindow) this.mDecorView.getViewRootImpl().getNavigationBarWindow()) != null) {
                nav.setCallback((NavigationBarWindow.Callback) phoneWindow.getNavigationBarWindowCallback());
            }
        }
    }

    public void dispatchTouchEvent(MotionEvent ev) {
        if (this.mTouchMotionHandler != null) {
            this.mTouchMotionHandler.dispatchTouchEvent(ev);
        }
    }

    public ContextMenuBuilder getContextMenu(Context context) {
        ContextMenuBuilder contextMenu = new VivoContextMenuBuilder(context);
        return contextMenu;
    }

    public float getAvailableWidth(Context context, float availableWidth) {
        if (context == null) {
            return availableWidth;
        }
        Resources resources = context.getResources();
        DisplayMetrics dm = resources.getDisplayMetrics();
        float screenWidth = dm.widthPixels;
        if (screenWidth < availableWidth) {
            return screenWidth;
        }
        return availableWidth;
    }

    public int updateMainPageNavigationColor(Window window, int color) {
        ActivityThread activityThread = ActivityThread.currentActivityThread();
        if (activityThread != null && activityThread.getVivoEmbeddingInterface() != null) {
            return activityThread.getVivoEmbeddingInterface().updateMainPageNavigationColor(window, color);
        }
        return color;
    }

    public int getMainPageNavigationColor() {
        return -1;
    }

    public boolean shouldUseMainPageColor(Window window) {
        return false;
    }

    public boolean isTranslucent() {
        if (this.mDecorView.getPhoneWindow() != null) {
            return this.mDecorView.getPhoneWindow().isTranslucent();
        }
        return false;
    }

    public boolean isShowingWallpaper() {
        if (this.mDecorView.getPhoneWindow() != null) {
            return this.mDecorView.getPhoneWindow().isShowingWallpaper();
        }
        return false;
    }

    public void updateDecorCaptionStatus(Configuration config) {
        updateDecorCaptionStatusForVivoFreeform(config);
    }

    public int getWindowMode() {
        if (!IS_VIVO_FREEFORM_SUPPORT) {
            return -1;
        }
        try {
            if (this.mDecorView.getViewRootImpl() != null) {
                return this.mDecorView.getViewRootImpl().getLastReportedMergedConfiguration().getMergedConfiguration().windowConfiguration.getWindowingMode();
            }
            return this.mDecorView.getResources().getConfiguration().windowConfiguration.getWindowingMode();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public void updateFreeformAppWindow(ViewGroup contentRoot, View statusGuard) {
        if (IS_VIVO_FREEFORM_SUPPORT && this.mFreeformLayoutHelper != null) {
            this.mFreeformLayoutHelper.adapterLayoutForFreeform(inVivoFreeform(), this.mDecorView, contentRoot, statusGuard);
        }
    }

    public Drawable changeBackgroundInFreeformIfNeeded(Drawable drawable) {
        if (!IS_VIVO_FREEFORM_SUPPORT || !inVivoFreeform()) {
            return drawable;
        }
        String activityName = getActivityName();
        if (VivoFreeformLayoutHelper.FORCE_ADD_BACKGROUND_ACTIVITIES.contains(activityName)) {
            int mCurrentUiMode = this.mDecorView.getContext().getResources().getConfiguration().uiMode & 48;
            if (activityName.equals("com.tencent.mobileqq.activity.PublicFragmentActivity")) {
                return new ColorDrawable(-1);
            }
            return mCurrentUiMode != 32 ? new ColorDrawable(-1) : new ColorDrawable(-16777216);
        }
        return drawable;
    }

    public boolean isVivoFreeformFeatureSupport() {
        return IS_VIVO_FREEFORM_SUPPORT;
    }

    public void updateDecorCaptionStatusForVivoFreeform(Configuration config) {
    }

    public boolean isInVivoFreeform() {
        Window.WindowControllerCallback callback = this.mDecorView.getPhoneWindow().getWindowControllerCallback();
        if (callback == null) {
            return false;
        }
        try {
            boolean isInVivoFreeform = callback.isInVivoFreeformMode();
            return isInVivoFreeform;
        } catch (RemoteException e) {
            VLog.e(TAG, "DecorView isInVivoFreeform failed to get state!");
            return false;
        }
    }

    public String getActivityName() {
        if (this.mDecorView.getPhoneWindow() != null) {
            return this.mDecorView.getPhoneWindow().getActivityName();
        }
        return null;
    }

    private boolean inVivoFreeform() {
        return WindowConfiguration.isVivoFreeformWindowingMode(getWindowMode());
    }

    public int getCaptionHeight() {
        if (this.mFreeformLayoutHelper == null || this.mDecorView == null) {
            return 0;
        }
        return this.mFreeformLayoutHelper.getCaptionHeight(this.mDecorView);
    }

    public void measureFreeFormFakeStatusBarBackgroundIfNeeded(View child, String activityName) {
        int height;
        if (TextUtils.isEmpty(activityName) || FtBuild.getRomVersion() < 13.0f || child == null || !inVivoFreeform()) {
            return;
        }
        int captionHeight = getCaptionHeight();
        if (this.mDecorView.indexOfChild(child) == this.mDecorView.getChildCount() - 1 && child.getLayoutParams() != null) {
            if (("com.tencent.mobileqq.activity.QPublicFragmentActivity".equals(activityName) || "com.tencent.mobileqq.activity.ForwardRecentActivity".equals(activityName)) && captionHeight > (height = child.getLayoutParams().height) && height > 0) {
                VLog.d(TAG, "height: " + height + ", captionHeight: " + captionHeight + ", view: " + child);
                child.getLayoutParams().height = captionHeight;
            }
        }
    }

    public boolean shouldUseCaptionHeight() {
        PhoneWindow phoneWindow = this.mDecorView.getPhoneWindow();
        boolean isHostActivity = (phoneWindow == null || phoneWindow.getWindowControllerCallback() == null || !phoneWindow.getWindowControllerCallback().isHostActivity()) ? false : true;
        String packageName = this.mDecorView.getContext().getPackageName();
        String toString = this.mDecorView.toString();
        if (!"com.vivo.browser".equals(packageName) || toString == null || !toString.contains("BrowserActivity") || isHostActivity || phoneWindow == null || phoneWindow.getAttributes() == null || phoneWindow.getAttributes().type != 2) {
            return isHostActivity && !VivoFreeformLayoutHelper.IGNORE_USE_CAPTION_HEIGHT_ACTIVITIES.contains(getActivityName());
        }
        VLog.d(TAG, "shouldUseCaptionHeight for Dialog " + packageName + " , " + toString);
        return true;
    }

    public boolean shouldBeImmersive() {
        return this.mFreeformLayoutHelper != null && this.mFreeformLayoutHelper.shouldBeImmersive(this.mDecorView);
    }

    public boolean shouldForceLayoutForVivoFreeform() {
        return this.mFreeformLayoutHelper != null && this.mFreeformLayoutHelper.shouldForceLayout(this.mDecorView);
    }

    public boolean isForceBlackBackgroundColorInSplit(String activityName) {
        return FORCE_BLACK_BG_COLOR_IN_SPLIT_ACTIVITIES.contains(activityName);
    }
}
