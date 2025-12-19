package com.vivo.vdragdrop.util;

import android.content.ContentResolver;
import android.content.Context;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.net.Uri;
import android.provider.Settings;
import android.util.DisplayMetrics;
import com.vivo.vdragdrop.ext.GlobalDragDropExt;
import com.vivo.vdragdrop.ext.OnSettingChangeObserver;
import com.vivo.vdragdrop.util.ReflectUtils;
import java.lang.reflect.Method;
import java.util.List;

/* loaded from: classes.dex */
public class ScreenUtils {
    private static final int CURVED_OFFSET = 70;
    private static final int EDGE_OFFSET = 45;
    public static final ScreenUtils INSTANCE = new ScreenUtils();
    private static final int SETTING_ATOMIC_WORKSPACE_INVISIBILITY = 0;
    private static final int SETTING_ATOMIC_WORKSPACE_VISIBILITY = 1;
    private static final int SETTING_LITTLE_V_INVISIBILITY = 0;
    private static final int SETTING_LITTLE_V_VISIBILITY = 1;
    private static final int SETTING_SMART_MULTI_WINDOW_CLOSE = 0;
    private static final int SETTING_SMART_MULTI_WINDOW_OPEN = 1;
    private static final int SETTING_TRANS_ISLAND_MODE_SUPPORTED = 1;
    private static final int SETTING_TRANS_ISLAND_MODE_UNSUPPORTED = 0;
    public static final String TAG = "ScreenUtils";
    private Context mApplicationContext;
    private final ContentObserver mContentObserver = new ContentObserver(null) { // from class: com.vivo.vdragdrop.util.ScreenUtils.1
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            Logger.d(ScreenUtils.TAG, "onChange uri is " + uri + ",listener is " + ScreenUtils.this.mSettingChangeObserver);
            List<String> pathSegments = uri.getPathSegments();
            String key = !pathSegments.isEmpty() ? pathSegments.get(pathSegments.size() - 1) : "NA";
            ScreenUtils.this.mSettingChangeObserver.onChange(ScreenUtils.this.getEnabledForSettingKey(ScreenUtils.this.mApplicationContext, key));
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            Logger.d(ScreenUtils.TAG, "onChange legacy start, do nothing.");
        }
    };
    private Method mGlobalMethod;
    private Method mSecureMethod;
    private OnSettingChangeObserver mSettingChangeObserver;
    private Method mSystemMethod;

    private ScreenUtils() {
    }

    public static int[] getScreenWidthAndHeight(Context context) {
        if (context == null || context.getResources() == null) {
            Logger.w(TAG, "getScreenHeightAndWidth: context or resource is null.");
            return new int[]{0, 0};
        }
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        if (metrics == null) {
            Logger.d(TAG, "getScreenHeightAndWidth: metrics is null.");
            return new int[]{0, 0};
        }
        return new int[]{metrics.widthPixels, metrics.heightPixels};
    }

    public static boolean getNightModeStatus(Context context) {
        int mode = context.getResources().getConfiguration().uiMode & 48;
        return mode == 32;
    }

    public static int dipToPx(int dp) {
        return (int) ((dp * Resources.getSystem().getDisplayMetrics().density) + 0.5f);
    }

    public boolean isCopilotMode(Context context) {
        int copilotState = 0;
        try {
            int userId = getCurrentUser();
            Method method = getMethodForSetting(Settings.Secure.class);
            if (context != null) {
                copilotState = ((Integer) method.invoke(null, context.getContentResolver(), GlobalDragDropExt.FLAG_COPILOT_WINDOW, 0, Integer.valueOf(userId))).intValue();
            }
        } catch (Exception e) {
            Logger.e(TAG, "isLittleVExist:" + e.getMessage());
        }
        if (copilotState != 1) {
            return false;
        }
        return true;
    }

    public boolean isVivoFreeformMode(Context context) {
        int freeformState = 0;
        try {
            int userId = getCurrentUser();
            Method method = getMethodForSetting(Settings.System.class);
            if (context != null) {
                freeformState = ((Integer) method.invoke(null, context.getContentResolver(), GlobalDragDropExt.FLAG_FREE_FROM_WINDOW, 0, Integer.valueOf(userId))).intValue();
            }
        } catch (Exception e) {
            Logger.e(TAG, "[isVivoFreeformMode] exception is " + e.getMessage());
        }
        if (freeformState != 1) {
            return false;
        }
        return true;
    }

    public boolean isMultiWindowMode(Context context) {
        int multiWindowState = 0;
        try {
            int userId = getCurrentUser();
            Method method = getMethodForSetting(Settings.System.class);
            if (context != null) {
                multiWindowState = ((Integer) method.invoke(null, context.getContentResolver(), GlobalDragDropExt.FLAG_MULTI_WINDOW, 0, Integer.valueOf(userId))).intValue();
            }
        } catch (Exception e) {
            Logger.e(TAG, "[isMultiWindow] exception is " + e.getMessage());
        }
        return multiWindowState != 0;
    }

    public boolean isAtomicWorkSpace(Context context) {
        int atomicSpaceState = 0;
        try {
            int userId = getCurrentUser();
            Method method = getMethodForSetting(Settings.System.class);
            if (context != null) {
                atomicSpaceState = ((Integer) method.invoke(null, context.getContentResolver(), GlobalDragDropExt.FLAG_ATOMIC_WINDOW, 0, Integer.valueOf(userId))).intValue();
            }
        } catch (Exception e) {
            Logger.e(TAG, "[isAtomicWorkSpace] exception is " + e);
        }
        if (atomicSpaceState != 1) {
            return false;
        }
        return true;
    }

    public boolean isSystemNavigationOn(Context context) {
        int navigation = 0;
        try {
        } catch (Exception e) {
            Logger.e(TAG, "[isSystemNavigationOn] exception is " + e);
        }
        if (SystemUtils.isLLmDisable()) {
            return false;
        }
        Method method = getMethodForSetting(Settings.Global.class);
        if (context != null) {
            navigation = ((Integer) method.invoke(null, context.getContentResolver(), GlobalDragDropExt.FLAG_SYSTEM_NAVIGATION_ON, 0)).intValue();
        }
        if (navigation != 1) {
            return false;
        }
        return true;
    }

    public boolean isTransIslandMode(Context context) {
        if (SystemUtils.islandDisable() || !SystemUtils.ramSizeLarger4G() || !SystemUtils.isAboveOs5()) {
            return false;
        }
        int isTransIslandMode = 0;
        try {
            int userId = getCurrentUser();
            Method method = getMethodForSetting(Settings.Secure.class);
            if (context != null) {
                isTransIslandMode = ((Integer) method.invoke(null, context.getContentResolver(), GlobalDragDropExt.FLAG_ISLAND_MODE, 1, Integer.valueOf(userId))).intValue();
            }
        } catch (Exception e) {
            Logger.e(TAG, "[isTransIslandMode] exception is " + e.getMessage());
        }
        return isTransIslandMode == 1;
    }

    private Method getMethodForSetting(Class<?> setting) throws NoSuchMethodException, SecurityException {
        Method rawMethod = null;
        try {
            rawMethod = setting == Settings.Secure.class ? this.mSecureMethod : setting == Settings.System.class ? this.mSystemMethod : this.mGlobalMethod;
        } catch (Exception e) {
            Logger.e(TAG, "[getMethodForSetting] exception is " + e);
        }
        if (rawMethod != null) {
            return rawMethod;
        }
        try {
            rawMethod = setting.getMethod("getIntForUser", ContentResolver.class, String.class, Integer.TYPE, Integer.TYPE);
        } catch (Exception e2) {
            rawMethod = setting.getMethod("getInt", ContentResolver.class, String.class, Integer.TYPE);
        }
        if (setting == Settings.Global.class) {
            this.mGlobalMethod = rawMethod;
        } else if (setting == Settings.System.class) {
            this.mSystemMethod = rawMethod;
        } else if (setting == Settings.Secure.class) {
            this.mSecureMethod = rawMethod;
        }
        return rawMethod;
    }

    private int getCurrentUser() throws NumberFormatException {
        try {
            int currentUser = Integer.parseInt(ReflectUtils.SystemProperties.get("persist.sys.currentuser", String.valueOf(0)));
            return currentUser;
        } catch (Exception e) {
            Logger.e(TAG, "[getCurrentUser] exception is " + e);
            return 0;
        }
    }

    public boolean isSupportBulk(Context application) {
        if (INSTANCE.isMultiWindowMode(application) || INSTANCE.isVivoFreeformMode(application) || INSTANCE.isCopilotMode(application) || INSTANCE.isAtomicWorkSpace(application) || INSTANCE.isSystemNavigationOn(application)) {
            return true;
        }
        return INSTANCE.isTransIslandMode(application);
    }

    public void registerSettingObserverBulk(Context context, OnSettingChangeObserver listener) {
        if (context == null || listener == null) {
            Logger.w(TAG, "[registerSettingObserverBulk] context is " + context + " or listener is " + listener);
            return;
        }
        this.mApplicationContext = context;
        this.mSettingChangeObserver = listener;
        registerSettingObserver(context, Settings.System.class, GlobalDragDropExt.FLAG_MULTI_WINDOW);
        registerSettingObserver(context, Settings.System.class, GlobalDragDropExt.FLAG_FREE_FROM_WINDOW);
        registerSettingObserver(context, Settings.Secure.class, GlobalDragDropExt.FLAG_COPILOT_WINDOW);
        registerSettingObserver(context, Settings.System.class, GlobalDragDropExt.FLAG_ATOMIC_WINDOW);
        registerSettingObserver(context, Settings.Secure.class, GlobalDragDropExt.FLAG_ISLAND_MODE);
        registerSettingObserver(context, Settings.Global.class, GlobalDragDropExt.FLAG_SYSTEM_NAVIGATION_ON);
    }

    public void unregisterSettingObserverBulk(Context context) {
        if (context == null) {
            Logger.w(TAG, "[unregisterSettingObserverBulk] context is null");
            return;
        }
        try {
            context.getContentResolver().unregisterContentObserver(this.mContentObserver);
        } catch (Exception e) {
            Logger.e(TAG, "[unregisterSettingObserverBulk] exception is " + e);
        }
    }

    private void registerSettingObserver(Context context, Class<?> setting, String key) {
        if (context == null || setting == null || key == null) {
            Logger.w(TAG, "[registerSettingObserver] oneOf the params is null");
            return;
        }
        try {
            Uri uri = Settings.System.getUriFor(key);
            if (setting == Settings.Secure.class) {
                uri = Settings.Secure.getUriFor(key);
            } else if (setting == Settings.Global.class) {
                uri = Settings.Global.getUriFor(key);
            }
            context.getContentResolver().registerContentObserver(uri, false, this.mContentObserver);
        } catch (Exception e) {
            Logger.e(TAG, "[registerSettingObserver] exception is " + e);
        }
    }

    private void registerSettingObserverAsUser(final Context context, final OnSettingChangeObserver listener, Uri uri) {
        try {
            try {
                int currentUser = getCurrentUser();
                ContentResolver contentResolver = context.getContentResolver();
                Method registerContentObserver = context.getContentResolver().getClass().getDeclaredMethod("registerContentObserver", Uri.class, Boolean.TYPE, ContentObserver.class, Integer.TYPE);
                registerContentObserver.setAccessible(true);
                registerContentObserver.invoke(contentResolver, uri, false, new ContentObserver(null) { // from class: com.vivo.vdragdrop.util.ScreenUtils.2
                    @Override // android.database.ContentObserver
                    public void onChange(boolean selfChange, Uri uri2) {
                        Logger.d(ScreenUtils.TAG, "onChange start " + uri2.getPathSegments());
                        List<String> pathSegments = uri2.getPathSegments();
                        String key = !pathSegments.isEmpty() ? pathSegments.get(pathSegments.size() - 1) : "NA";
                        listener.onChange(ScreenUtils.this.getEnabledForSettingKey(context, key));
                    }
                }, Integer.valueOf(currentUser));
            } catch (Exception e) {
                Logger.e(TAG, "[registerSettingObserverAsUser] exception is " + e);
            }
        } finally {
            Logger.d(TAG, "[registerSettingObserverAsUser] finished");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:20:0x003d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean getEnabledForSettingKey(android.content.Context r2, java.lang.String r3) {
        /*
            r1 = this;
            int r0 = r3.hashCode()
            switch(r0) {
                case -1778757870: goto L33;
                case -1277978225: goto L28;
                case -974881020: goto L1d;
                case 166265488: goto L13;
                case 1277060515: goto L8;
                default: goto L7;
            }
        L7:
            goto L3d
        L8:
            java.lang.String r0 = "vivo_trans_island_mode"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L7
            r0 = 4
            goto L3e
        L13:
            java.lang.String r0 = "in_multi_window"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L7
            r0 = 0
            goto L3e
        L1d:
            java.lang.String r0 = "vivo_multi_task_mode"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L7
            r0 = 3
            goto L3e
        L28:
            java.lang.String r0 = "smartmultiwindow_freeform"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L7
            r0 = 1
            goto L3e
        L33:
            java.lang.String r0 = "copilot_visibility_normal_setting"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L7
            r0 = 2
            goto L3e
        L3d:
            r0 = -1
        L3e:
            switch(r0) {
                case 0: goto L57;
                case 1: goto L52;
                case 2: goto L4d;
                case 3: goto L48;
                case 4: goto L43;
                default: goto L41;
            }
        L41:
            r0 = 1
            goto L5c
        L43:
            boolean r0 = r1.isTransIslandMode(r2)
            goto L5c
        L48:
            boolean r0 = r1.isAtomicWorkSpace(r2)
            goto L5c
        L4d:
            boolean r0 = r1.isCopilotMode(r2)
            goto L5c
        L52:
            boolean r0 = r1.isVivoFreeformMode(r2)
            goto L5c
        L57:
            boolean r0 = r1.isMultiWindowMode(r2)
        L5c:
            if (r0 != 0) goto L62
            boolean r0 = r1.isSupportBulk(r2)
        L62:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.vdragdrop.util.ScreenUtils.getEnabledForSettingKey(android.content.Context, java.lang.String):boolean");
    }
}
