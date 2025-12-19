package com.android.internal.vivofreeform;

import android.R;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.FtBuild;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.VivoFreeformUtil;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import com.android.internal.policy.DecorView;
import com.android.internal.policy.PhoneWindow;
import com.vivo.common.utils.VLog;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import java.util.ArrayList;
import java.util.List;
import vivo.app.vivofreeform.VivoFreeformEventInfo;
import vivo.app.vivofreeform.VivoFreeformManager;

/* loaded from: classes.dex */
public class VivoFreeformLayoutHelper {
    private static final String CenterPlusMainActivity = "com.bilibili.studio.centerplus.ui.CenterPlusMainActivity";
    public static final List<String> FORCE_ADD_BACKGROUND_ACTIVITIES;
    public static final List<String> IGNORE_USE_CAPTION_HEIGHT_ACTIVITIES = new ArrayList();
    private static final String TAG = "VivoFreeformLayoutHelper";
    private boolean mCurrentIsImmersive;
    private float mDensity;
    private boolean mIsGestureMode;
    public int mStatusbarHeight;
    private int mCaptionHeight = 0;
    private boolean isUnfoldState = false;

    static {
        IGNORE_USE_CAPTION_HEIGHT_ACTIVITIES.add("com.android.permissioncontroller.permission.ui.GrantPermissionsActivity");
        FORCE_ADD_BACKGROUND_ACTIVITIES = new ArrayList();
        FORCE_ADD_BACKGROUND_ACTIVITIES.add("com.tencent.mobileqq.activity.JumpActivity");
        FORCE_ADD_BACKGROUND_ACTIVITIES.add("com.tencent.mm.ui.tools.ShareImgUI");
        FORCE_ADD_BACKGROUND_ACTIVITIES.add("com.tencent.mm.ui.transmit.MsgRetransmitUI");
        FORCE_ADD_BACKGROUND_ACTIVITIES.add("com.tencent.mm.plugin.wallet_index.ui.OrderHandlerUI");
        FORCE_ADD_BACKGROUND_ACTIVITIES.add("com.instagram.modal.TransparentModalActivity");
        FORCE_ADD_BACKGROUND_ACTIVITIES.add("com.tencent.mobileqq.activity.PublicFragmentActivity");
    }

    public VivoFreeformLayoutHelper(Context context) {
        this.mStatusbarHeight = context.getResources().getDimensionPixelSize(R.dimen.text_size_body_2_material);
        this.mIsGestureMode = VivoFreeformUtil.isGestureMode(context);
    }

    private View findViewById(View parent, String id) {
        if (TextUtils.isEmpty(id) || parent == null) {
            return null;
        }
        try {
            return findViewTraversal(parent, id);
        } catch (Exception e) {
            return null;
        }
    }

    private View findViewTraversal(View parent, String id) {
        if (parent.toString().contains(id)) {
            return parent;
        }
        if (!(parent instanceof ViewGroup)) {
            return null;
        }
        ViewGroup viewGroup = (ViewGroup) parent;
        int len = viewGroup.getChildCount();
        for (int i = 0; i < len; i++) {
            View child = viewGroup.getChildAt(i);
            View v = findViewById(child, id);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    public void adapterLayoutForFreeform(boolean inFreeform, DecorView decorView, ViewGroup contentRoot, View statusGuard) {
        String pkg = decorView.getContext().getPackageName();
        String cls = decorView.mVivoDecorView.getActivityName();
        if (TextUtils.isEmpty(pkg) || TextUtils.isEmpty(cls)) {
            return;
        }
        if (CenterPlusMainActivity.equals(cls)) {
            updateMarginForCenterPlusMainActivity(inFreeform, decorView);
        }
        adjustWindowFlags(decorView, inFreeform, pkg, cls);
    }

    private void adjustWindowFlags(DecorView decorView, boolean inFreeform, String packageName, String activityName) {
        if (decorView == null || decorView.getPhoneWindow() == null || !inFreeform) {
            return;
        }
        try {
            if (VivoFreeformUtil.IS_FOLD_SCREEN_DEVICE && "com.shizhi.shihuoapp.module.main.ui.main.MainActivity".equals(activityName)) {
                int flags = decorView.getPhoneWindow().getAttributes().flags;
                if ((flags & 134217728) != 0) {
                    decorView.getPhoneWindow().clearFlags(134217728);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateMarginForCenterPlusMainActivity(boolean inFreeform, DecorView decorView) {
        if (inFreeform) {
            View centerPlusMainRoot = findViewById(decorView, "center_plus_main_root");
            VLog.d(TAG, "updateMarginForCenterPlusMainActivity " + centerPlusMainRoot);
            if ((centerPlusMainRoot instanceof ViewGroup) && (centerPlusMainRoot.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) centerPlusMainRoot.getLayoutParams();
                if (params.topMargin < 0) {
                    params.setMargins(params.leftMargin, this.mStatusbarHeight, params.rightMargin, params.bottomMargin);
                    VLog.d(TAG, "updateMarginForCenterPlusMainActivity " + centerPlusMainRoot);
                    centerPlusMainRoot.setLayoutParams(params);
                }
            }
        }
    }

    public int getCaptionHeight(DecorView decorView) throws Resources.NotFoundException {
        Resources resources;
        int height;
        if (decorView == null || (resources = decorView.getResources()) == null) {
            return 0;
        }
        DisplayMetrics metrics = resources.getDisplayMetrics();
        float appDensity = metrics != null ? metrics.density : 0.0f;
        boolean unFold = isUnfoldState(decorView.getDisplay());
        boolean change = (this.isUnfoldState == unFold && this.mCaptionHeight != 0 && this.mDensity == appDensity) ? false : true;
        if (change) {
            if (FtBuild.getRomVersion() >= 13.0f || VivoFreeformUtil.IS_FOS14()) {
                if (FtBuild.getRomVersion() >= 13.0f || unFold) {
                    height = resources.getDimensionPixelSize(51118688);
                } else {
                    height = resources.getDimensionPixelSize(51118686);
                }
            } else if (VivoFreeformUtil.IS_TABLET) {
                height = resources.getDimensionPixelSize(51118687);
            } else {
                height = resources.getDimensionPixelSize(51118685);
            }
            this.mCaptionHeight = height;
        }
        this.isUnfoldState = unFold;
        this.mDensity = appDensity;
        String packageName = decorView.getContext().getPackageName();
        if (FtBuild.isOverSeas() && VivoWifiViewUtil.WEIXIN.PKG_WEIXIN.equals(packageName)) {
            return this.mCaptionHeight - dp2px(1, this.mDensity);
        }
        return this.mCaptionHeight;
    }

    private float getSystemDensity(int displayId) {
        int density;
        VivoFreeformEventInfo eventInfo = new VivoFreeformEventInfo();
        eventInfo.mAction = 29;
        eventInfo.mExtra.putInt("display_id", displayId);
        Bundle status = VivoFreeformManager.getInstance().getVivoFreeformStatus(eventInfo);
        if (status == null || (density = status.getInt("system_density", -1)) <= 0) {
            return -1.0f;
        }
        return density / 160.0f;
    }

    public boolean shouldBeImmersive(DecorView decorView) {
        Configuration config;
        boolean enable;
        boolean isLanScape = false;
        if (decorView == null) {
            return false;
        }
        Resources resources = decorView.getResources();
        Context context = decorView.getContext();
        if (decorView.getViewRootImpl() != null) {
            config = decorView.getViewRootImpl().getLastReportedMergedConfiguration().getMergedConfiguration();
        } else {
            config = resources != null ? resources.getConfiguration() : null;
        }
        String packageName = context != null ? context.getPackageName() : "";
        PhoneWindow phoneWindow = decorView.getPhoneWindow();
        String activityName = phoneWindow != null ? phoneWindow.getActivityName() : "";
        if (FtBuild.isOverSeas()) {
            if (config == null) {
                return false;
            }
            if (config.orientation == 2) {
                boolean enable2 = isOverlayLandscapeApp(packageName);
                if (VivoFreeformUtil.DEBUG) {
                    VLog.d(TAG, "shouldBeImmersive " + packageName + "   " + enable2);
                }
                return enable2;
            }
            if (decorView.getViewRootImpl() != null && activityName == null) {
                activityName = decorView.getViewRootImpl().mWindowAttributes.getTitle().toString();
            }
            if (VivoFreeformUtil.DEBUG) {
                VLog.d(TAG, "shouldBeImmersive " + packageName + "   " + activityName);
            }
            return VivoFreeformUtil.overseasForceImmersive(packageName, activityName);
        }
        if (FtBuild.getRomVersion() < 13.0f || config == null) {
            return false;
        }
        if (config.orientation == 2 && !isOverlayLandscapeApp(packageName)) {
            isLanScape = true;
        }
        if (isLanScape) {
            if (VivoFreeformUtil.isSimpleMode(context)) {
                this.mCurrentIsImmersive = true;
                VLog.d(TAG, "in simple mode, should be immersive");
                return true;
            }
            enable = false;
        } else {
            boolean enable3 = notOverlayAppContent(packageName, activityName, config);
            if (enable3) {
                enable = false;
            } else {
                enable = true;
            }
        }
        if (!enable && VivoFreeformUtil.isFreeformMiniLauncherActivity(activityName)) {
            enable = true;
        }
        if (VivoFreeformUtil.DEBUG) {
            VLog.d(TAG, "shouldBeImmersive: enable = " + enable + " isLanScape = " + isLanScape + " -> " + activityName);
        }
        this.mCurrentIsImmersive = enable;
        return enable;
    }

    public boolean isOverlayLandscapeApp(String packageName) {
        try {
            boolean isOverlay = VivoFreeformManager.getInstance().isOverlayLandscapeAppWithoutChanel(packageName);
            return isOverlay;
        } catch (IllegalStateException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean notOverlayAppContent(String packageName, String activityName, Configuration configuration) {
        if ((TextUtils.isEmpty(packageName) && TextUtils.isEmpty(activityName)) || isOverlayLandscapeApp(packageName)) {
            return false;
        }
        if (FtBuild.isOverSeas()) {
            return true;
        }
        boolean isLandScape = configuration.orientation == 2;
        if (!isLandScape) {
            return VivoFreeformUtil.getNotOverlayAppContentActivities().contains(activityName) || VivoFreeformUtil.getNotOverlayAppContentActivities().contains(packageName);
        }
        VLog.d(TAG, "notOverlayAppContent for landscape freeform");
        return true;
    }

    public static boolean isUnfoldState(Display display) {
        return (!VivoFreeformUtil.IS_FOLD_SCREEN_DEVICE || display == null || "local:secondary".equals(display.getUniqueId())) ? false : true;
    }

    public static int dp2px(int dp, float density) {
        return (int) ((dp * density) + 0.5f);
    }

    public boolean shouldForceLayout(DecorView decorView) {
        return immersiveChanged(decorView) || gestureModeChanged(decorView);
    }

    private boolean immersiveChanged(DecorView decorView) {
        boolean immersive = this.mCurrentIsImmersive;
        return immersive != shouldBeImmersive(decorView);
    }

    private boolean gestureModeChanged(DecorView decorView) {
        boolean isGestureMode = this.mIsGestureMode;
        this.mIsGestureMode = VivoFreeformUtil.isGestureMode(decorView.getContext());
        return isGestureMode != this.mIsGestureMode;
    }
}
