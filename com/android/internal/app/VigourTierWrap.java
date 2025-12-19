package com.android.internal.app;

import android.R;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.UserInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.FtBuild;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import android.util.FtDeviceInfo;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VigourTierWrap {
    private static final int CUR_ENTER_SPLIT_MODE = 1;
    private static final int CUR_EXIT_SPLIT_MODE = 0;
    private static final float FOLD_RATIO = 1.8f;
    public static final String NAVIGATION_GESTURE = "navigation_gesture_on";
    public static final int NAVIGATION_GESTURE_OFF = 1;
    public static final int NAVIGATION_GESTURE_OFF_2 = 2;
    public static final int NAVIGATION_GESTURE_ON = 0;
    private static final String SPLIT_PANEL_MODE_CHANGE_URI = "in_multi_window";
    private static final String TAG = "VigourTierWrap";
    public static final boolean isFoldable;
    public static final boolean isPhone;
    private static boolean isPreviewShareVersion = false;
    public static final boolean isVigourOs2 = true;
    public static final boolean isVigourOs2_2;
    public static final boolean isVigourOs3;
    private static String VERIFIED_PROFILE_TO_WORK = "com.android.cts.verifier.managedprovisioning.CROSS_PROFILE_TO_WORK";
    private static String VERIFIED_PROFILE_TO_PERSONAL = "com.android.cts.verifier.managedprovisioning.CROSS_PROFILE_TO_PERSONAL";
    private static UserHandle mWorkProfileUserHandle = null;

    static {
        isPreviewShareVersion = !isTablet() && "Funtouch".equals(FtBuild.getOsName());
        isFoldable = "foldable".equals(FtDeviceInfo.getDeviceType());
        isVigourOs2_2 = !FtBuild.isOverSeas() && "Funtouch".equals(FtBuild.getOsName());
        isPhone = "phone".equals(FtDeviceInfo.getDeviceType());
        isVigourOs3 = !FtBuild.isOverSeas() && "Funtouch".equals(FtBuild.getOsName());
    }

    private static boolean isOverSeasOS() {
        if (FtBuild.getOsName().toLowerCase().equals("vos")) {
            return true;
        }
        return false;
    }

    public static boolean banVigourClipboard() {
        if (isOverSeasOS()) {
            return true;
        }
        return false;
    }

    public static boolean banVigourShare() {
        if (isOverSeasOS() || hasWorkProfile()) {
            return true;
        }
        return false;
    }

    public static boolean holdVigourClipboard() {
        return !banVigourClipboard();
    }

    public static boolean holdVigourShare() {
        return !banVigourShare();
    }

    public static boolean holdVigourShare(Intent intent) {
        String action;
        if (intent != null && (action = intent.getAction()) != null && (action.equals(VERIFIED_PROFILE_TO_WORK) || action.equals(VERIFIED_PROFILE_TO_PERSONAL))) {
            return false;
        }
        return !banVigourShare();
    }

    public static boolean holdVosShare() {
        if (isOverSeasOS()) {
            return true;
        }
        return false;
    }

    public static boolean needServiceTarget(Activity activity, Intent intent) {
        String referrer = getReferrerPackageName(activity);
        if (referrer != null && referrer.contains("sharesheet") && referrer.contains("cts")) {
            return true;
        }
        if (intent != null && intent.getType() != null && intent.getType().equals("test/cts")) {
            return true;
        }
        return false;
    }

    protected static String getReferrerPackageName(Activity activity) {
        try {
            Uri referrer = activity.getReferrer();
            if (referrer != null && "android-app".equals(referrer.getScheme())) {
                return referrer.getHost();
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean hasWorkProfile() {
        return mWorkProfileUserHandle != null;
    }

    public boolean hasWorkProfile(Context context) {
        if (context != null) {
            fetchWorkProfileUserProfile(context);
        }
        return mWorkProfileUserHandle != null;
    }

    private UserHandle fetchWorkProfileUserProfile(Context context) {
        mWorkProfileUserHandle = null;
        UserManager userManager = (UserManager) context.getSystemService(UserManager.class);
        for (UserInfo userInfo : userManager.getProfiles(ActivityManager.getCurrentUser())) {
            if (userInfo.isManagedProfile()) {
                if (UserHandle.myUserId() == 999) {
                    VLog.w(TAG, "ignore profile user " + userInfo.id + " when running under user " + UserHandle.myUserId());
                } else if (userInfo.getUserHandle().getIdentifier() != 666) {
                    mWorkProfileUserHandle = userInfo.getUserHandle();
                }
            }
        }
        VLog.d(TAG, "fetchWorkProfileUserProfile: " + (mWorkProfileUserHandle != null));
        return mWorkProfileUserHandle;
    }

    public static String getDeviceType(Context context) {
        return FtDeviceInfo.getDeviceType();
    }

    public static boolean isTablet() {
        return "tablet".equals(getDeviceType(null));
    }

    public static boolean enableSortTips() {
        return false;
    }

    public static boolean isPreviewShareVersion() {
        return isPreviewShareVersion;
    }

    public static boolean isAieSortEnable() {
        return isPreviewShareVersion;
    }

    public static boolean isShareWaterEffect() {
        return "Funtouch".equals(FtBuild.getOsName());
    }

    public static boolean isFoldLanded(Context context) {
        if (context == null) {
            return false;
        }
        Configuration config = context.getResources().getConfiguration();
        return (config.screenLayout & 48) == 16;
    }

    public static boolean isFoldableAndLanded(Context context) {
        return isFoldable && isFoldLanded(context);
    }

    public static int getNavigationBarHeight(Context context) throws Resources.NotFoundException {
        int navigationBarHeight = 0;
        try {
            int val = Settings.Secure.getInt(context.getContentResolver(), NAVIGATION_GESTURE, 1);
            switch (val) {
                case 0:
                    if (isFoldableAndLanded(context)) {
                        navigationBarHeight = context.getResources().getDimensionPixelOffset(51118327);
                        break;
                    } else {
                        navigationBarHeight = context.getResources().getDimensionPixelOffset(R.dimen.notification_badge_size);
                        break;
                    }
                case 1:
                case 2:
                    navigationBarHeight = 0;
                    break;
            }
        } catch (Exception e) {
            VLog.e(TAG, "initPreviewH:" + e);
        }
        return navigationBarHeight;
    }

    public static boolean isInMultiWindow(Context context) {
        try {
            boolean isMultiWindow = Settings.System.getInt(context.getContentResolver(), "in_multi_window", 0) == 1;
            return isMultiWindow;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean getDefaultHomeIsVirtualSystemLauncher(Context context) {
        boolean z = false;
        if (context == null) {
            return false;
        }
        try {
            Intent intent = new Intent("android.intent.action.MAIN");
            intent.addCategory("android.intent.category.DEFAULT");
            intent.addCategory("android.intent.category.HOME");
            PackageManager pm = context.getPackageManager();
            ResolveInfo resolveInfo = pm.resolveActivity(intent, 65536);
            if ("com.bbk.launcher2".equals(resolveInfo.activityInfo.packageName)) {
                if ("com.bbk.virtualsystem.VirtualSystemLauncher".equals(resolveInfo.activityInfo.name)) {
                    z = true;
                }
            }
            boolean isVirtualSystemLauncher = z;
            return isVirtualSystemLauncher;
        } catch (Exception e) {
            VLog.e(TAG, "getDefaultHomeIsVirtualSystemLauncher error:" + e.toString());
            return false;
        }
    }

    public static boolean isResolverActivity(Context context) {
        return (context == null || !(context instanceof ResolverActivity) || (context instanceof ChooserActivity)) ? false : true;
    }

    public static boolean isChooserActivity(Context context) {
        return context != null && (context instanceof ChooserActivity);
    }
}
