package com.vivo.vdragdrop.util;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.os.FtBuild;
import android.os.Looper;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.FtFeature;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import com.vivo.vdragdrop.util.ReflectUtils;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;

/* loaded from: classes.dex */
public class SystemUtils {
    private static final int MAX_LOOP_COUNT = 20;
    private static final String TAG = "SystemUtils";
    public static Boolean isAboveOs4;
    public static Boolean isAboveOs5;
    public static Boolean isLLmDisable;
    public static Boolean isSubUser;
    public static Boolean isSystemApp;
    public static Boolean islandDisable;
    public static Boolean ramSizeLarger4G;
    public static int MANAGE_PROFILE_USERID = -1;
    public static int CLONED_PROFILE_USER_ID = -1;
    private static final ArrayList<String> systemAppBlack = new ArrayList<String>() { // from class: com.vivo.vdragdrop.util.SystemUtils.1
        {
            add("com.vivo.favorite");
            add("com.vivo.hiboard");
        }
    };

    public static boolean isAboveOs4() {
        Boolean boolValueOf;
        if (isAboveOs4 != null) {
            boolValueOf = isAboveOs4;
        } else {
            boolValueOf = Boolean.valueOf(FtBuild.getRomVersion() > 14.0f);
            isAboveOs4 = boolValueOf;
        }
        return boolValueOf.booleanValue();
    }

    public static boolean isAboveOs5() {
        Boolean boolValueOf;
        if (isAboveOs5 != null) {
            boolValueOf = isAboveOs5;
        } else {
            boolValueOf = Boolean.valueOf(FtBuild.getRomVersion() >= 15.0f);
            isAboveOs5 = boolValueOf;
        }
        return boolValueOf.booleanValue();
    }

    public static boolean ramSizeLarger4G() {
        try {
            if (ramSizeLarger4G == null) {
                String ramSize = ReflectUtils.SystemProperties.get("sys.vivo.project.ramsize", "unknown");
                ramSizeLarger4G = Boolean.valueOf(!TextUtils.isEmpty(ramSize) && Integer.parseInt(ramSize) > 4);
            }
            return ramSizeLarger4G.booleanValue();
        } catch (Throwable e) {
            Logger.e(TAG, "ramSizeLarger4G error", e);
            return false;
        }
    }

    public static boolean islandDisable() {
        try {
            if (islandDisable == null) {
                islandDisable = Boolean.valueOf(FtFeature.isFeatureSupport("vivo.software.disable_island"));
            }
            return islandDisable.booleanValue();
        } catch (Throwable e) {
            Logger.e(TAG, "islandDisable error", e);
            return false;
        }
    }

    public static boolean isSystemApp(Context application) {
        try {
            if (isSystemApp == null) {
                ApplicationInfo applicationInfo = application.getApplicationInfo();
                boolean systemApp = ((Boolean) ReflectUtils.callObjectMethod(applicationInfo, "isSystemApp")).booleanValue();
                String packageName = application.getPackageName();
                Boolean boolValueOf = Boolean.valueOf(!systemAppBlack.contains(packageName) && systemApp);
                isSystemApp = boolValueOf;
                return boolValueOf.booleanValue();
            }
            return isSystemApp.booleanValue();
        } catch (Exception e) {
            Logger.e(TAG, "[isSystemApp] exception " + e);
            return false;
        }
    }

    public static boolean isLLmDisable() {
        try {
            if (isLLmDisable == null) {
                boolean z = true;
                if (SystemProperties.getInt("ro.vendor.vivo.software.ai.llm.disable", 0) != 1) {
                    z = false;
                }
                isLLmDisable = Boolean.valueOf(z);
            }
            return isLLmDisable.booleanValue();
        } catch (Exception e) {
            Logger.e(TAG, "[isSystemApp] exception " + e);
            return false;
        }
    }

    public static String getResourceIdSafely(View view) throws Resources.NotFoundException {
        try {
            String id = view.getContext().getResources().getResourceName(view.getId());
            return id;
        } catch (Exception e) {
            Logger.e(TAG, "[getResourceIdSafely] Exception is " + e);
            return "";
        }
    }

    public static float[] getOriginRawPos(MotionEvent motionEvent) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        float[] rawPosition = {0.0f, 0.0f};
        try {
            Logger.d(TAG, "[getOriginRawPos] event is " + motionEvent);
        } catch (Exception e) {
            Logger.e(TAG, "[getOriginRawPos] Exception is " + e.getMessage());
        }
        if (motionEvent == null) {
            return rawPosition;
        }
        Method method = MotionEvent.class.getDeclaredMethod("getOriginRawPointer", float[].class);
        method.setAccessible(true);
        method.invoke(motionEvent, rawPosition);
        Logger.d(TAG, "[getOriginRawPos] finish " + Arrays.toString(rawPosition));
        return rawPosition;
    }

    public static String getActivityName(View view) {
        if (view == null) {
            return "NA";
        }
        Activity activity = getActivity(view);
        if (activity == null) {
            activity = getActivityCompat(view);
        }
        Logger.w(TAG, "getActivityName activity " + activity + ",view " + view.getContext().getClass().getName());
        return (activity != null ? activity.getClass() : view.getContext().getClass()).getName();
    }

    private static Activity getActivityCompat(View view) {
        if (view != null) {
            ViewParent viewParent = view.getParent();
            for (int count = 0; count < 20 && (viewParent instanceof View); count++) {
                View eachView = (View) viewParent;
                Context viewContext = eachView.getContext();
                if (viewContext instanceof Activity) {
                    return (Activity) viewContext;
                }
                viewParent = eachView.getParent();
            }
            return null;
        }
        return null;
    }

    private static Activity getActivity(View view) {
        if (view != null) {
            Context context = view.getContext();
            for (int count = 0; count < 20 && (context instanceof ContextWrapper); count++) {
                if (context instanceof Activity) {
                    return (Activity) context;
                }
                context = ((ContextWrapper) context).getBaseContext();
            }
            return null;
        }
        return null;
    }

    public static boolean isAtMips(Context context) {
        try {
            String packageName = context.getPackageName();
            String systemSdkGameScene = Settings.System.getString(context.getContentResolver(), "sdk_game_scene");
            String gameScene = systemSdkGameScene == null ? "" : systemSdkGameScene;
            String[] scenes = gameScene.split("_");
            boolean result = scenes.length >= 3 && TextUtils.equals(packageName, scenes[0]) && TextUtils.equals("1", scenes[2]);
            if (result) {
                Logger.d(TAG, "[isAtMips] gameScene is " + gameScene);
            }
            return result;
        } catch (Exception e) {
            Logger.e(TAG, "[isAtMips] exception is " + e);
            return false;
        }
    }

    public static boolean isSubUser(Context context) throws NoSuchFieldException, NumberFormatException {
        if (isSubUser == null) {
            if (MANAGE_PROFILE_USERID == -1) {
                try {
                    Field field = UserHandle.class.getDeclaredField("XSPACE_USER_ID");
                    field.setAccessible(true);
                    MANAGE_PROFILE_USERID = field.getInt(null);
                } catch (Exception e) {
                    MANAGE_PROFILE_USERID = 666;
                    Logger.e(TAG, "xspace-profile-userId error:" + e);
                }
                Logger.d(TAG, "xspace-profile-userId:" + MANAGE_PROFILE_USERID);
            }
            if (CLONED_PROFILE_USER_ID == -1) {
                try {
                    Field field2 = UserHandle.class.getDeclaredField("CLONEDPROFILE_USER_ID");
                    field2.setAccessible(true);
                    CLONED_PROFILE_USER_ID = field2.getInt(null);
                } catch (Exception e2) {
                    CLONED_PROFILE_USER_ID = 999;
                    Logger.e(TAG, "cloned-profile-userId error:" + e2);
                }
                Logger.d(TAG, "cloned-profile-userId:" + CLONED_PROFILE_USER_ID);
            }
            int currentUserId = 0;
            try {
                currentUserId = Integer.parseInt(ReflectUtils.SystemProperties.get("persist.sys.currentuser", "0"));
            } catch (Exception e3) {
                Logger.e(TAG, "getUserId error:" + e3);
            }
            Logger.d(TAG, "userId:" + currentUserId);
            Boolean boolValueOf = Boolean.valueOf((currentUserId == 0 || currentUserId == CLONED_PROFILE_USER_ID || currentUserId == MANAGE_PROFILE_USERID) ? false : true);
            isSubUser = boolValueOf;
            return boolValueOf.booleanValue();
        }
        return isSubUser.booleanValue();
    }

    public static boolean checkMainThread() {
        return Looper.getMainLooper().isCurrentThread();
    }
}
