package com.android.internal.policy;

import android.R;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.WindowConfiguration;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.os.FtBuild;
import android.os.SystemProperties;
import android.util.VivoMwUtils;
import android.view.IWindowManager;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import com.android.internal.policy.NavigationBarWindow;
import com.vivo.common.utils.VLog;
import com.vivo.fingerprint.FingerprintConstants;
import java.util.ArrayList;
import vivo.app.nightmode.NightModeController;

/* loaded from: classes.dex */
public class VivoPhoneWindowImpl implements IVivoPhoneWindow {
    private static final String CUSTOM_META_VAULE = "custom";
    static final int DEFAULT_DARK_COVER_COLOR = -16777216;
    static final int DEFAULT_LIGHT_COVER_COLOR = -592138;
    private static final String DEFAULT_META_VAULE = "default";
    private static final String FOLLOW_SYSTEM_META_VAULE = "followSystem";
    private static final String FORCED_FOLLOW_META_VAULE = "forcedFollowSystem";
    private static final String FRINGE_COVER_METAKEY = "com.vivo.window.fringeCoverColor";
    private static final String HOME_INDICATOR_COVER_METAKEY = "android.vendor.home_indicator_cover_color";
    private static final String HOME_INDICATOR_STATE_METAKEY = "android.vendor.home_indicator";
    private static final String KEEP_FULLSCREEN_METAKEY = "android.vendor.full_screen";
    public static final int KEEP_FULLSCREEN_TYPE_AUTOMATCH = 0;
    public static final int KEEP_FULLSCREEN_TYPE_KEEPFULL = 2;
    public static final int KEEP_FULLSCREEN_TYPE_NOTFULL = 1;
    private static final String NAVBAR_COLOR_METAKEY = "com.vivo.systemui.navColorFollowSystem";
    private static final String STATUSBAR_COLOR_METAKEY = "com.vivo.systemui.statusbarColorFollowSystem";
    static final String TAG = "VivoPhoneWindowImpl";
    ComponentName mComponentName;
    NavigationBarWindow.NavigationBarColorCallback mNavigationBarColorCallback;
    private PhoneWindow mPhoneWindow;
    static final boolean DEBUG_SYSTEMUI = SystemProperties.getBoolean("persist.systemuilog.debug", false);
    static final boolean DEBUG = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes");
    private static boolean mKeepFullUserConfigApp = false;
    private static boolean mKeepFullUserConfigCmp = false;
    private boolean mForcedStatusBarColorInTheme = false;
    private boolean mForcedNavigationBarColorInTheme = false;
    int mKeepFullScreen = 0;
    int mInternalFlag = 0;
    boolean mEnableHomeIndicatorCover = true;
    boolean mEnableFringeCover = true;
    boolean mForcedCoverColor = false;
    boolean mForcedHomeIndicatorCoverColor = false;
    int mHomeIndicatorCoverColor = DEFAULT_LIGHT_COVER_COLOR;
    int mFringeCoverColor = DEFAULT_DARK_COVER_COLOR;
    int mHomeIndicatorState = -1;
    private String mHomeIndicatorStateUserConfig = "";
    private String mKeepFullListConfig = "";
    private String mHomeIndicatorCoverColorUserConfig = "";
    private String mFringeCoverColorUserConfig = "";
    private String mHomeIndicatorStateListConfig = "";
    boolean mHomeIndicatorOn = false;
    int mRotation = 0;
    String mLogTag = TAG;
    private String mClsName = null;
    private boolean mSystemApp = false;
    private Runnable mWindowPolicyRunnable = new Runnable() { // from class: com.android.internal.policy.VivoPhoneWindowImpl$$ExternalSyntheticLambda0
        @Override // java.lang.Runnable
        public final void run() throws PackageManager.NameNotFoundException {
            this.f$0.lambda$new$0();
        }
    };
    private NavigationBarWindow.Callback mNavigationBarWindowCallback = new NavigationBarWindow.Callback() { // from class: com.android.internal.policy.VivoPhoneWindowImpl.1
        @Override // com.android.internal.policy.NavigationBarWindow.Callback
        public void updateNavigationBarColor(int color) {
            VivoPhoneWindowImpl.this.updateNavigationBarColor(color);
        }

        @Override // com.android.internal.policy.NavigationBarWindow.Callback
        public void setNavigationBarColorCallback(NavigationBarWindow.NavigationBarColorCallback callback) {
            VivoPhoneWindowImpl.this.setNavigationBarColorCallback(callback);
        }

        @Override // com.android.internal.policy.NavigationBarWindow.Callback
        public boolean getIsNavScrimTransparent() {
            return VivoPhoneWindowImpl.this.getIsNavScrimTransparent();
        }

        @Override // com.android.internal.policy.NavigationBarWindow.Callback
        public boolean getEdgeToEdgeEnforced() {
            return VivoPhoneWindowImpl.this.getEdgeToEdgeEnforced();
        }

        @Override // com.android.internal.policy.NavigationBarWindow.Callback
        public DecorView getDecorView() {
            return VivoPhoneWindowImpl.this.getDecorView();
        }

        @Override // com.android.internal.policy.NavigationBarWindow.Callback
        public void setNavigationBarColorInner(int color, int policy) {
            VivoPhoneWindowImpl.this.setNavigationBarColorInner(color, policy);
        }
    };
    private boolean mImmersiveV2FixedColor = false;
    private String mNavColorConfig = "default";
    private String mSBColorConfig = "default";
    private boolean mConfigInited = false;
    private final ArrayList<String> mOtherGMSApp = new ArrayList<String>() { // from class: com.android.internal.policy.VivoPhoneWindowImpl.2
        {
            add("com.android.vending");
            add("com.android.chrome");
        }
    };
    private final String mGMSAppPrefix = "com.google.android";

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0() throws PackageManager.NameNotFoundException {
        ActivityInfo activityinfo;
        try {
            ApplicationInfo appInfo = this.mPhoneWindow.getContext().getPackageManager().getApplicationInfo(this.mPhoneWindow.getContext().getPackageName(), 128);
            int i = 1;
            if (appInfo != null) {
                this.mSystemApp = (appInfo.flags & 1) != 0;
                if (appInfo.metaData != null) {
                    if (DEBUG) {
                        VLog.d(TAG, "DEBUG_METADATA:getContext().getPackageName()=" + this.mPhoneWindow.getContext().getPackageName() + " appInfo.metaData = " + appInfo.metaData.toString());
                    }
                    this.mNavColorConfig = appInfo.metaData.getString(NAVBAR_COLOR_METAKEY, "default");
                    this.mSBColorConfig = appInfo.metaData.getString(STATUSBAR_COLOR_METAKEY, "default");
                    if (FtBuild.getRomVersion() >= 4.0f) {
                        mKeepFullUserConfigApp = appInfo.metaData.getBoolean(KEEP_FULLSCREEN_METAKEY, false);
                        this.mHomeIndicatorStateUserConfig = appInfo.metaData.getString(HOME_INDICATOR_STATE_METAKEY, "");
                    }
                }
            }
            if (this.mComponentName != null && FtBuild.getRomVersion() >= 4.0f && (activityinfo = this.mPhoneWindow.getContext().getPackageManager().getActivityInfo(this.mComponentName, 128)) != null && activityinfo.metaData != null) {
                if (DEBUG) {
                    VLog.d(TAG, "DEBUG_METADATA:mComponentName=" + this.mComponentName + " activityinfo.metaData = " + activityinfo.metaData.toString());
                }
                mKeepFullUserConfigCmp = activityinfo.metaData.getBoolean(KEEP_FULLSCREEN_METAKEY, false);
                this.mHomeIndicatorStateUserConfig = activityinfo.metaData.getString(HOME_INDICATOR_STATE_METAKEY, "");
            }
            if (this.mSystemApp && this.mHomeIndicatorStateUserConfig != null && !this.mHomeIndicatorStateUserConfig.equals("")) {
                if (!this.mHomeIndicatorStateUserConfig.equals("light")) {
                    if (this.mHomeIndicatorStateUserConfig.equals("dark")) {
                        i = 0;
                    } else if (this.mHomeIndicatorStateUserConfig.equals("dark_dim")) {
                        i = 2;
                    } else if (this.mHomeIndicatorStateUserConfig.equals("light_dim")) {
                        i = 3;
                    } else if (this.mHomeIndicatorStateUserConfig.equals("hide")) {
                        i = 4;
                    } else {
                        i = this.mHomeIndicatorStateUserConfig.equals("disable") ? 5 : -1;
                    }
                }
                this.mHomeIndicatorState = i;
                if (DEBUG) {
                    VLog.d(TAG, "DEBUG_METADATA:mComponentName=" + this.mComponentName + " after read: mHomeIndicatorState = " + this.mHomeIndicatorState);
                }
            }
        } catch (Exception e) {
            VLog.e(TAG, "DEBUG_WINDOWPOLICY", e);
        }
    }

    public VivoPhoneWindowImpl(PhoneWindow phoneWindow, ComponentName componentName) {
        this.mComponentName = null;
        if (phoneWindow == null) {
            throw new IllegalArgumentException("phoneWindow must be not null");
        }
        this.mPhoneWindow = phoneWindow;
        if (componentName != null) {
            this.mComponentName = componentName.clone();
        }
        new Thread(this.mWindowPolicyRunnable, "WindowPolicy").start();
        initVivoWindowPolicy();
    }

    public void dummy() {
    }

    public boolean isDebugSystemUI() {
        return DEBUG_SYSTEMUI;
    }

    /* renamed from: getNavigationBarWindowCallback, reason: merged with bridge method [inline-methods] */
    public NavigationBarWindow.Callback m210getNavigationBarWindowCallback() {
        return this.mNavigationBarWindowCallback;
    }

    public void updateNavigationBarColor(int color) {
        if (!forceNavigationBarColor()) {
            setNavigationBarColorInner(color);
        }
    }

    public void setNavigationBarColorCallback(NavigationBarWindow.NavigationBarColorCallback callback) {
        this.mNavigationBarColorCallback = callback;
        if (forceNavigationBarColor()) {
            this.mNavigationBarColorCallback.setNavigationBarColor(this.mPhoneWindow.mNavigationBarColor);
        }
    }

    public boolean getIsNavScrimTransparent() {
        boolean lastSuppressScrimTypesHasNav = true;
        if (this.mPhoneWindow.mDecor != null) {
            lastSuppressScrimTypesHasNav = (this.mPhoneWindow.mDecor.mLastSuppressScrimTypes & WindowInsets.Type.navigationBars()) == 0;
        }
        return this.mPhoneWindow.isNavigationBarContrastEnforced() && lastSuppressScrimTypesHasNav;
    }

    public boolean getEdgeToEdgeEnforced() {
        return this.mPhoneWindow.mEdgeToEdgeEnforced;
    }

    public DecorView getDecorView() {
        return this.mPhoneWindow.mDecor;
    }

    public boolean getIsImmersiveV2FixedColor() {
        return this.mImmersiveV2FixedColor;
    }

    public void setNavigationBarColor(int color) {
        if (DEBUG_SYSTEMUI) {
            VLog.d(getLogTag(), "DEBUG_SYSTEMUI:setNavigationBarColor:" + Integer.toHexString(color), new RuntimeException().fillInStackTrace());
        }
        int windowingMode = this.mPhoneWindow.getContext().getResources().getConfiguration().windowConfiguration.getWindowingMode();
        String pkg = this.mPhoneWindow.getContext().getPackageName();
        if (WindowConfiguration.isVivoMagicWindowingMode(windowingMode) && VivoMwUtils.USE_SYSTEM_NAV_COLOR.contains(pkg)) {
            color = this.mPhoneWindow.getContext().getResources().getConfiguration().isNightModeActive() ? 0 : FingerprintConstants.FINGERPRINT_TYPE_ALL;
            VLog.d(TAG, "updateNavColorForMultiLandsIfNeed new color=" + Integer.toHexString(color));
        }
        setNavigationBarColorInner(color);
        this.mPhoneWindow.mForcedNavigationBarColor = true;
        WindowManager.LayoutParams params = this.mPhoneWindow.getAttributes();
        params.forcedNavigationBarColor = true;
        setNavigationBarColorCallback(color);
    }

    public void setNavigationBarColorInner(int color) {
        setNavigationBarColorInner(color, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setNavigationBarColorInner(int color, int policy) {
        if (policy == 1) {
            this.mImmersiveV2FixedColor = true;
        }
        if (this.mPhoneWindow.mNavigationBarColor == color) {
            return;
        }
        if (policy == 0 && this.mImmersiveV2FixedColor) {
            return;
        }
        if (policy == 0 && getDecorView() != null && getDecorView().getViewRootImpl() != null) {
            getDecorView().getViewRootImpl().mWindowAttributes.forcedNavigationBarColor = true;
            int lastColor = getDecorView().getViewRootImpl().mWindowAttributes.navigationBarColor;
            getDecorView().getViewRootImpl().mWindowAttributes.navigationBarColor = color;
            if (color == 0 || lastColor == 0) {
                getDecorView().getViewRootImpl().updateShowChinBarIfNeeded();
            }
        }
        this.mPhoneWindow.mNavigationBarColor = color;
        WindowManager.LayoutParams params = this.mPhoneWindow.getAttributes();
        params.navigationBarColor = color;
        if (this.mPhoneWindow.mDecor != null) {
            if (DEBUG_SYSTEMUI) {
                VLog.d(this.mLogTag, "setNavigationBarColorInner:" + Integer.toHexString(this.mPhoneWindow.mNavigationBarColor), new RuntimeException().fillInStackTrace());
            }
            this.mPhoneWindow.mDecor.updateColorViews((WindowInsets) null, false);
        }
    }

    public void setNavigationBarColorCallback(int color) {
        if (this.mNavigationBarColorCallback != null) {
            this.mNavigationBarColorCallback.setNavigationBarColor(color);
        }
    }

    private boolean forceNavigationBarColor() {
        return this.mPhoneWindow.mForcedNavigationBarColor || this.mForcedNavigationBarColorInTheme;
    }

    private static String getTitleSuffix(WindowManager.LayoutParams params) {
        if (params == null) {
            return "";
        }
        String[] split = params.getTitle().toString().split("\\.");
        if (split.length > 0) {
            return split[split.length - 1];
        }
        return params.getTitle().toString();
    }

    public String getLogTag() {
        return this.mLogTag;
    }

    public void updateLogTag(WindowManager.LayoutParams params) {
        this.mLogTag = "VivoPhoneWindowImpl[" + getTitleSuffix(params) + (params != null ? ":" + params.type : "") + "]";
    }

    public boolean getIsVosProduct() {
        return NavigationBarPolicy.sIsVosProduct;
    }

    public void initSystemUIColor(int i, TypedArray typedArray) throws Throwable {
        TypedArray typedArrayObtainStyledAttributes;
        boolean z;
        int i2;
        boolean z2;
        int i3;
        if (getIsVosProduct()) {
            if (!this.mPhoneWindow.mForcedStatusBarColor && !this.mPhoneWindow.mEdgeToEdgeEnforced) {
                this.mPhoneWindow.mStatusBarColor = typedArray.getColor(34, DEFAULT_DARK_COVER_COLOR);
            }
            if (!this.mPhoneWindow.mForcedNavigationBarColor) {
                int color = this.mPhoneWindow.getContext().getColor(R.color.notification_action_button_text_color);
                int color2 = this.mPhoneWindow.getContext().getColor(R.color.notification_action_list);
                int color3 = typedArray.getColor(35, color2);
                boolean z3 = color3 != color2;
                PhoneWindow phoneWindow = this.mPhoneWindow;
                if (!z3 && !this.mPhoneWindow.mEdgeToEdgeEnforced && !this.mPhoneWindow.getContext().getResources().getBoolean(R.bool.config_networkSamplingWakesDevice)) {
                    i3 = color;
                } else {
                    i3 = color3;
                }
                phoneWindow.mNavigationBarColor = i3;
                this.mPhoneWindow.mNavigationBarColorSpecified |= z3;
                if (!this.mPhoneWindow.mEdgeToEdgeEnforced) {
                    this.mPhoneWindow.mNavigationBarDividerColor = typedArray.getColor(49, 0);
                }
            }
            if (DEBUG) {
                VLog.d(TAG, "DEBUG:StatusBarColor final set " + Integer.toHexString(this.mPhoneWindow.mStatusBarColor));
                VLog.d(TAG, "DEBUG:navbarColor final set " + Integer.toHexString(this.mPhoneWindow.mNavigationBarColor));
            }
        } else {
            boolean z4 = i < 21;
            TypedArray typedArray2 = null;
            try {
                typedArrayObtainStyledAttributes = this.mPhoneWindow.getContext().obtainStyledAttributes(com.vivo.internal.R.styleable.VivoTheme);
            } catch (Throwable th) {
                th = th;
            }
            try {
                int i4 = typedArrayObtainStyledAttributes.getInt(12, -1);
                if (typedArrayObtainStyledAttributes != null) {
                    typedArrayObtainStyledAttributes.recycle();
                }
                WindowManager.LayoutParams attributes = this.mPhoneWindow.getAttributes();
                String packageName = this.mPhoneWindow.getContext().getPackageName();
                int color4 = this.mPhoneWindow.getContext().getResources().getColor(50856413);
                boolean z5 = typedArray.getBoolean(33, false);
                if (!DEBUG) {
                    z = z4;
                } else {
                    z = z4;
                    VLog.d(TAG, "DEBUG:windowDrawsAttr=" + z5 + " targetPreL=" + z);
                    VLog.d(TAG, "DEBUG:mStatusBarColor was set " + Integer.toHexString(this.mPhoneWindow.mStatusBarColor));
                    VLog.d(TAG, "DEBUG:VivoTheme " + this.mPhoneWindow.mVivoStyle);
                }
                if (!isInVivoStyleList() && !this.mPhoneWindow.mVivoStyle) {
                    if (DEBUG) {
                        VLog.d(TAG, "DEBUG:origin statusbar style ");
                    }
                    if (!this.mPhoneWindow.mForcedStatusBarColor && !this.mPhoneWindow.mEdgeToEdgeEnforced) {
                        this.mPhoneWindow.mStatusBarColor = typedArray.getColor(34, DEFAULT_DARK_COVER_COLOR);
                        if (this.mPhoneWindow.mStatusBarColor != DEFAULT_DARK_COVER_COLOR) {
                            this.mForcedStatusBarColorInTheme = true;
                            if (DEBUG) {
                                VLog.d(TAG, "DEBUG:mForcedStatusBarColorInTheme=" + this.mForcedStatusBarColorInTheme + " mStatusBarColor=" + this.mPhoneWindow.mStatusBarColor);
                            }
                        }
                    }
                    i2 = 1;
                } else {
                    if (DEBUG) {
                        VLog.d(TAG, "DEBUG:vivo statusbar style ");
                    }
                    if (!this.mPhoneWindow.mIsFloating && ActivityManager.isHighEndGfx() && !this.mPhoneWindow.mEdgeToEdgeEnforced) {
                        if (DEBUG) {
                            VLog.d(TAG, "DEBUG:windowDrawsFlag set");
                        }
                        this.mPhoneWindow.setFlags(Integer.MIN_VALUE, (~this.mPhoneWindow.getForcedWindowFlagsVivo()) & Integer.MIN_VALUE);
                        if (typedArray.getBoolean(33, false) && !z) {
                            if (!this.mPhoneWindow.mForcedStatusBarColor) {
                                int i5 = DEFAULT_LIGHT_COVER_COLOR;
                                String str = SystemProperties.get("ro.vivo.rom.version", "");
                                if ("rom_5.0".equals(str)) {
                                    i5 = -328966;
                                }
                                if ("rom_9.0".equals(str)) {
                                    i5 = -1;
                                }
                                this.mPhoneWindow.mStatusBarColor = typedArray.getColor(34, i5);
                                if (this.mPhoneWindow.mStatusBarColor != i5) {
                                    if (DEBUG) {
                                        VLog.d(TAG, "DEBUG:mForcedStatusBarColorInTheme=" + this.mForcedStatusBarColorInTheme + " mStatusBarColor=" + this.mPhoneWindow.mStatusBarColor);
                                    }
                                    this.mForcedStatusBarColorInTheme = true;
                                }
                            }
                        } else {
                            this.mPhoneWindow.mStatusBarColor = color4;
                        }
                    }
                    i2 = i4;
                }
                if (DEBUG) {
                    VLog.d(TAG, "DEBUG:mForcedNavigationBarColor" + this.mPhoneWindow.mForcedNavigationBarColor + " mForcedStatusBarColor" + this.mPhoneWindow.mForcedStatusBarColor);
                }
                if (this.mPhoneWindow.mForcedNavigationBarColor) {
                    z2 = false;
                } else {
                    this.mPhoneWindow.getContext().getColor(R.color.notification_action_button_text_color);
                    int color5 = this.mPhoneWindow.getContext().getColor(R.color.notification_action_list);
                    int color6 = typedArray.getColor(35, color5);
                    if (DEBUG) {
                        VLog.d(TAG, "DEBUG:mNavigationBarColor  get from style=" + color6);
                    }
                    if (color6 != color5 || this.mPhoneWindow.getContext().getResources().getBoolean(R.bool.config_networkSamplingWakesDevice)) {
                        this.mPhoneWindow.mNavigationBarColor = color6;
                        this.mForcedNavigationBarColorInTheme = true;
                        attributes.forcedNavigationBarColor = true;
                        attributes.navigationBarColor = this.mPhoneWindow.mNavigationBarColor;
                        if (DEBUG) {
                            VLog.d(TAG, "DEBUG:mForcedNavigationBarColorInTheme=" + this.mForcedNavigationBarColorInTheme + " mNavigationBarColor=" + this.mPhoneWindow.mNavigationBarColor);
                        }
                    } else if ("android.server.wm.app".equals(packageName)) {
                        this.mPhoneWindow.mNavigationBarColor = DEFAULT_DARK_COVER_COLOR;
                        this.mForcedNavigationBarColorInTheme = true;
                        attributes.forcedNavigationBarColor = true;
                        attributes.navigationBarColor = this.mPhoneWindow.mNavigationBarColor;
                    } else if (this.mNavigationBarColorCallback != null) {
                        this.mPhoneWindow.mNavigationBarColor = this.mNavigationBarColorCallback.getNavigationBarColor();
                        attributes.navigationBarColor = this.mPhoneWindow.mNavigationBarColor;
                    } else {
                        this.mPhoneWindow.mNavigationBarColor = NavigationBarWindow.getSystemSettingColor();
                        attributes.navigationBarColor = this.mPhoneWindow.mNavigationBarColor;
                    }
                    if (this.mPhoneWindow.mEdgeToEdgeEnforced) {
                        z2 = false;
                    } else {
                        z2 = false;
                        this.mPhoneWindow.mNavigationBarDividerColor = typedArray.getColor(49, 0);
                    }
                }
                applySystemUIColorSetting(z2);
                attributes.statusbarIconColor = i2;
                if (DEBUG) {
                    VLog.d(TAG, "DEBUG:IconColor=" + i2);
                }
                attributes.statusbarColor = this.mPhoneWindow.mStatusBarColor;
                if (DEBUG) {
                    VLog.d(TAG, "DEBUG:StatusBarColor final set " + Integer.toHexString(this.mPhoneWindow.mStatusBarColor));
                }
                if (DEBUG) {
                    VLog.d(TAG, "DEBUG:navbarColor final set " + Integer.toHexString(this.mPhoneWindow.mNavigationBarColor));
                }
                if (attributes.packageName != null && "com.vivo.childrenmode".equals(attributes.packageName) && this.mPhoneWindow.mIsStartingWindow) {
                    this.mHomeIndicatorState = 0;
                    attributes.homeIndicatorState = 0;
                    if (DEBUG) {
                        VLog.d(TAG, "DEBUG_ALIENSCREEN: force set mHomeIndicatorState: " + this.mHomeIndicatorState);
                    }
                }
                if (DEBUG) {
                    VLog.d(TAG, "DEBUG_ALIENSCREEN:mHomeIndicatorState:" + this.mHomeIndicatorState + " mFringeCoverColor=" + this.mFringeCoverColor + " mHomeIndicatorCoverColor=" + this.mHomeIndicatorCoverColor + " mEnableFringeCover=" + this.mEnableFringeCover + " mEnableHomeIndicatorCover=" + this.mEnableHomeIndicatorCover);
                }
            } catch (Throwable th2) {
                th = th2;
                typedArray2 = typedArrayObtainStyledAttributes;
                if (typedArray2 != null) {
                    typedArray2.recycle();
                }
                throw th;
            }
        }
        applyAlienScreenSetting();
        getRotation();
        WindowManager.LayoutParams attributes2 = this.mPhoneWindow.getAttributes();
        attributes2.homeIndicatorState = this.mHomeIndicatorState;
        attributes2.topCoverColor = this.mFringeCoverColor;
        attributes2.bottomCoverColor = this.mHomeIndicatorCoverColor;
        attributes2.topCoverEnable = this.mEnableFringeCover ? 1 : 0;
        attributes2.bottomCoverEnable = this.mEnableHomeIndicatorCover ? 1 : 0;
        attributes2.keepFullScreen = this.mKeepFullScreen;
        attributes2.internalFlag = this.mInternalFlag;
    }

    public void applySystemUIColorSetting() throws PackageManager.NameNotFoundException {
        applySystemUIColorSetting(true);
    }

    private void applySystemUIColorSetting(boolean refresh) throws PackageManager.NameNotFoundException {
        String sbColorString;
        if (FtBuild.getRomVersion() < 3.6f) {
            return;
        }
        try {
            WindowManagerGlobal.getInstance();
            IWindowManager wm = WindowManagerGlobal.getWindowManagerService();
            if (!this.mConfigInited) {
                ApplicationInfo appInfo = this.mPhoneWindow.getContext().getPackageManager().getApplicationInfo(this.mPhoneWindow.getContext().getPackageName(), 128);
                if (appInfo != null) {
                    this.mSystemApp = (appInfo.flags & 1) != 0;
                    if (appInfo.metaData != null) {
                        this.mNavColorConfig = appInfo.metaData.getString(NAVBAR_COLOR_METAKEY, "default");
                        this.mSBColorConfig = appInfo.metaData.getString(STATUSBAR_COLOR_METAKEY, "default");
                    }
                }
                this.mConfigInited = true;
            }
            if ("default".equals(this.mNavColorConfig)) {
                this.mNavColorConfig = CUSTOM_META_VAULE;
            }
            if ("default".equals(this.mSBColorConfig)) {
                this.mSBColorConfig = CUSTOM_META_VAULE;
            }
            if (((FOLLOW_SYSTEM_META_VAULE.equals(this.mSBColorConfig) && !this.mPhoneWindow.mForcedStatusBarColor) || ((CUSTOM_META_VAULE.equals(this.mSBColorConfig) && !this.mPhoneWindow.mForcedStatusBarColor && !this.mForcedStatusBarColorInTheme) || FORCED_FOLLOW_META_VAULE.equals(this.mSBColorConfig))) && (sbColorString = wm.fetchSystemSetting("sb_color")) != null && sbColorString != "") {
                int sbColor = Color.parseColor(sbColorString);
                this.mPhoneWindow.mStatusBarColor = sbColor;
                if (refresh) {
                    this.mPhoneWindow.setStatusBarColor(sbColor);
                    this.mPhoneWindow.mForcedStatusBarColor = false;
                }
            }
            if (DEBUG) {
                VLog.d(TAG, "DEBUG:applySystemUIColorSetting  window:" + this + " mSBColorConfig:" + this.mSBColorConfig + " mNavColorConfig:" + this.mNavColorConfig + " isSystemApp:" + this.mSystemApp + " NavigationBarColor:" + this.mPhoneWindow.mNavigationBarColor + " mStatusBarColor:" + this.mPhoneWindow.mStatusBarColor);
            }
        } catch (Exception e) {
            if (DEBUG) {
                VLog.d(TAG, "DEBUG:e=" + e);
            }
        }
    }

    private void initVivoWindowPolicy() {
        try {
            WindowManagerGlobal.getInstance();
            IWindowManager wm = WindowManagerGlobal.getWindowManagerService();
            String title = this.mComponentName != null ? this.mComponentName.flattenToString() : "null";
            String alienScreenFetchString = "WindowPolicy-ALIENSCREEN," + this.mPhoneWindow.getContext().getPackageName() + "," + title;
            if (DEBUG) {
                VLog.d(TAG, "DEBUG_WINDOWPOLICY:ready to fetch fetchString=" + alienScreenFetchString);
            }
            String alienScreenPolicy = wm.fetchSystemSetting(alienScreenFetchString);
            String internalFlagFetchString = "WindowPolicy-INTERNALFLAG," + this.mPhoneWindow.getContext().getPackageName() + "," + title;
            if (DEBUG) {
                VLog.d(TAG, "DEBUG_WINDOWPOLICY:ready to fetch fetchString=" + internalFlagFetchString);
            }
            String internalFlag = wm.fetchSystemSetting(internalFlagFetchString);
            String homeIndicatorFetchString = "WindowPolicy-HOMEINDICATOR," + this.mPhoneWindow.getContext().getPackageName() + "," + title;
            if (DEBUG) {
                VLog.d(TAG, "DEBUG_WINDOWPOLICY:ready to fetch fetchString=" + homeIndicatorFetchString);
            }
            String homeIndicatorPolicy = wm.fetchSystemSetting(homeIndicatorFetchString);
            this.mHomeIndicatorStateListConfig = homeIndicatorPolicy;
            if (internalFlag != null && !internalFlag.equals("")) {
                int internalFlagInt = Integer.decode(internalFlag).intValue();
                this.mInternalFlag = internalFlagInt;
                if (DEBUG) {
                    VLog.d(TAG, "DEBUG_WINDOWPOLICY:got internalFlag=" + internalFlag + " decode to :" + internalFlagInt + " , then mInternalFlag=" + this.mInternalFlag);
                }
            }
            String homeIndicatorOn = wm.fetchSystemSetting("homeIndicator_on");
            this.mHomeIndicatorOn = "true".equals(homeIndicatorOn);
            this.mKeepFullListConfig = alienScreenPolicy;
        } catch (Exception e) {
            VLog.e(TAG, "DEBUG_WINDOWPOLICY", e);
        }
        if (DEBUG) {
            VLog.d(TAG, "DEBUG_ALIENSCREEN: initVivoWindowPolicy mKeepFullUserConfigApp=" + mKeepFullUserConfigApp + " mFringeCoverColorUserConfig=" + this.mFringeCoverColorUserConfig + " mHomeIndicatorCoverColorUserConfig=" + this.mHomeIndicatorCoverColorUserConfig + " mKeepFullUserConfigCmp=" + mKeepFullUserConfigCmp + " mHomeIndicatorStateUserConfig=" + this.mHomeIndicatorStateUserConfig + " mHomeIndicatorStateListConfig=" + this.mHomeIndicatorStateListConfig + " mHomeIndicatorOn=" + this.mHomeIndicatorOn + " mKeepFullListConfig=" + this.mKeepFullListConfig);
        }
    }

    private boolean isInVivoStyleList() {
        String pkg = this.mPhoneWindow.getContext().getPackageName();
        if (pkg != null) {
            if (pkg.equals("com.bbk.theme") || pkg.equals("com.android.bbkmusic") || pkg.equals("com.iqoo.secure") || pkg.equals("com.vivo.browser") || pkg.equals("com.bbk.appstore") || pkg.equals("com.chaozh.iReader") || pkg.equals("com.android.email") || pkg.equals("com.vivo.email") || pkg.equals("com.vivo.space") || pkg.equals("com.iqoo.powersaving") || pkg.equals("com.vivo.findphone") || pkg.equals("com.vivo.securedaemonservice") || pkg.equals("com.vivo.PCTools") || pkg.equals("com.bbk.PCTools") || pkg.equals("com.bbk.cloud") || pkg.equals("com.vivo.abe") || pkg.equals("com.bbk.account") || pkg.equals("com.vivo.abeui") || pkg.equals("com.vivo.appfilter") || pkg.equals("com.vivo.game") || pkg.equals("com.baidu.input_bbk.service") || pkg.equals("com.sohu.inputmethod.sogou.vivo") || pkg.equals("com.bbk.iqoo.feedback") || pkg.equals("com.vivo.website")) {
                return true;
            }
            return false;
        }
        return false;
    }

    public void getRotation() {
        try {
            WindowManagerGlobal.getInstance();
            IWindowManager wm = WindowManagerGlobal.getWindowManagerService();
            int rotation = wm.getDefaultDisplayRotation();
            if (this.mRotation != rotation) {
                this.mRotation = rotation;
                if (this.mPhoneWindow.mDecor != null) {
                    if (DEBUG) {
                        VLog.d(TAG, "DEBUG:setStatusBarColor:" + Integer.toHexString(this.mPhoneWindow.mStatusBarColor) + " updateView");
                    }
                    this.mPhoneWindow.mDecor.updateColorViews((WindowInsets) null, false);
                }
            }
            VLog.d(TAG, "DEBUG_ALIENSCREEN:getRotation mRotation=" + this.mRotation);
        } catch (Exception e) {
        }
    }

    public void setStatusBarColor() {
        if (DEBUG) {
            VLog.d(getLogTag(), "DEBUG:setStatusBarColor:" + Integer.toHexString(this.mPhoneWindow.mStatusBarColor), new RuntimeException().fillInStackTrace());
        }
        WindowManager.LayoutParams paramsT = this.mPhoneWindow.getAttributes();
        if (paramsT.statusbarColor != this.mPhoneWindow.mStatusBarColor) {
            paramsT.statusbarColor = this.mPhoneWindow.mStatusBarColor;
        }
    }

    private boolean isHomeIndicatorOn() {
        try {
            WindowManagerGlobal.getInstance();
            IWindowManager wm = WindowManagerGlobal.getWindowManagerService();
            String sHomeIndicatorOn = wm.fetchSystemSetting("homeIndicator_on");
            if (DEBUG) {
                VLog.d(TAG, "DEBUG_ALIENSCREEN:isHomeIndicatorOn fetchSystemSetting =" + sHomeIndicatorOn);
            }
            this.mHomeIndicatorOn = "true".equals(sHomeIndicatorOn);
        } catch (Exception e) {
        }
        return this.mHomeIndicatorOn;
    }

    public void setHomeIndicatorState(int state) {
        if (DEBUG) {
            VLog.d(TAG, "DEBUG_ALIENSCREEN:setHomeIndicatorState " + state);
        }
        this.mHomeIndicatorState = state;
        WindowManager.LayoutParams params = this.mPhoneWindow.getAttributes();
        params.homeIndicatorState = this.mHomeIndicatorState;
        this.mPhoneWindow.dispatchWindowAttributesChanged(params);
        if (this.mPhoneWindow.mDecor != null) {
            this.mPhoneWindow.mDecor.updateColorViews((WindowInsets) null, false);
        }
    }

    private void applyAlienScreenSetting() {
        this.mEnableHomeIndicatorCover = true;
        this.mEnableFringeCover = true;
        if (this.mSystemApp && !isGMSApp()) {
            this.mKeepFullScreen = 2;
            if (DEBUG) {
                VLog.d(TAG, "DEBUG_ALIENSCREEN:applyAlienScreenSetting systemApp should always keepFull");
                return;
            }
            return;
        }
        this.mKeepFullScreen = (mKeepFullUserConfigApp || mKeepFullUserConfigCmp) ? 2 : this.mKeepFullScreen;
        String res = "";
        if (this.mKeepFullListConfig != null && !"".equals(this.mKeepFullListConfig)) {
            if ("NOTKEEPFULL".equals(this.mKeepFullListConfig)) {
                this.mEnableFringeCover = true;
                this.mKeepFullScreen = 1;
                res = "List set NOTKEEPFULL";
            } else if ("KEEPFULL".equals(this.mKeepFullListConfig)) {
                this.mEnableFringeCover = false;
                this.mKeepFullScreen = 2;
                res = "List set KEEPFULL";
            } else if ("AUTOMATCH".equals(this.mKeepFullListConfig)) {
                this.mKeepFullScreen = 0;
                res = "List set AUTOMATCH";
            }
        }
        String res2 = res + ", final return mKeepFullScreen=" + this.mKeepFullScreen + " ,mEnableFringeCover = " + this.mEnableFringeCover;
        if (DEBUG) {
            VLog.d(TAG, "DEBUG_ALIENSCREEN:applyAlienScreenSetting res =  " + res2);
        }
    }

    private boolean isGMSApp() {
        try {
            String packageName = this.mPhoneWindow.getContext().getPackageName();
            if (packageName != null) {
                if (this.mOtherGMSApp.contains(packageName)) {
                    return true;
                }
                if (packageName.contains("com.google.android")) {
                    return true;
                }
                return false;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isActivityIgnoreInNightMode(Context cts) throws PackageManager.NameNotFoundException {
        boolean ignoreNight = false;
        if (!(cts instanceof Activity)) {
            return false;
        }
        try {
            ActivityInfo info = cts.getPackageManager().getActivityInfo(((Activity) cts).getComponentName(), 128);
            boolean ignoreNight2 = true;
            if (info.metaData != null) {
                ignoreNight = !info.metaData.getBoolean("android.vivo_nightmode_support", true);
            }
            if (!ignoreNight) {
                if (!NightModeController.getInstance().isActivityIgnoreInNightMode(((Activity) cts).getComponentName())) {
                    ignoreNight2 = false;
                }
            }
            return ignoreNight2;
        } catch (Exception e) {
            e.printStackTrace();
            return ignoreNight;
        }
    }

    public void setAlienScreenCoverColor(int topColor, int bottomColor) {
    }

    public void updateActivityName(String name) {
        this.mClsName = name;
    }

    public String getActivityName() {
        return this.mClsName;
    }

    public boolean getIsStartingWindow() {
        return this.mPhoneWindow.mIsStartingWindow;
    }
}
