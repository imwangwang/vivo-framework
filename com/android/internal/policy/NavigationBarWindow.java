package com.android.internal.policy;

import android.R;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Debug;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.Trace;
import android.text.TextUtils;
import android.util.FtFeature;
import android.util.VivoFreeformUtil;
import android.view.IWindow;
import android.view.IWindowManager;
import android.view.View;
import android.view.ViewRootImpl;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import com.android.internal.policy.NavigationBarImmersive;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import com.vivo.fingerprint.FingerprintConstants;
import com.vivo.services.motion.gesture.gesture.GestureConstants;
import vivo.app.nightmode.IVivoNightModeManager;
import vivo.app.nightmode.NightModeController;
import vivo.app.nightmode.NightModeUtils;

/* loaded from: classes.dex */
public class NavigationBarWindow {
    private static final int MSG_APPLY_NAV_COLOR = 0;
    public static final int NAV_COLOR_IMMERSE_V2 = 4;
    public static final int NAV_COLOR_POLICY_AUTO_IMMERSE = 1;
    public static final int NAV_COLOR_POLICY_FIX = 3;
    public static final int NAV_COLOR_POLICY_NONE = 0;
    public static final int NAV_COLOR_POLICY_SPECIFIC_COLOR = 2;
    public static final int NAV_COLOR_STYLE_AUTO = -1;
    public static final int NAV_COLOR_STYLE_IMMERSE_NOT_RAISE_GESTURE = 3;
    public static final int NAV_COLOR_STYLE_IMMERSE_OLD = 1;
    public static final int NAV_COLOR_STYLE_IMMERSE_V2 = 0;
    public static final int NAV_COLOR_STYLE_IMMERSE_V2_FIX_COLOR = 2;
    public static final int PADDING_COLOR_POLICY_DARK = 1;
    public static final int PADDING_COLOR_POLICY_LIGHT = 2;
    public static final int PADDING_COLOR_POLICY_NONE = 0;
    public static final int PADDING_COLOR_POLICY_SPECIFIC_COLOR = 3;
    private Callback mCallback;
    private final Context mContext;
    private final Handler mDrawHandler;
    private boolean mHomeIndicatorOn;
    private int mNavGestureMode;
    private int mNavGestureStyle;
    private NavigationBarImmersive mNavigationBarImmersive;
    private int mSemiTransparentBarColor;
    private final View mView;
    private final ViewRootImpl mViewRootImpl;
    private int mVivoFixNavBarColor;
    private int mVivoFixNavBarColorForImmerseV2;
    private int mVivoSpecificNavBarColor;
    private final IWindow mWindow;
    private static final boolean DEBUG_SYSTEMUI = SystemProperties.getBoolean("persist.systemuilog.debug", false);
    private static final boolean FORCE_DRAW = SystemProperties.getBoolean("persist.navcolor.force", false);
    private static final boolean DISABLE_IMMERSIVE = !FtFeature.isFeatureSupport("vivo.software.immersive");
    private static final boolean IS_VIVO_SPLIT_NAV_COLOR = SystemProperties.getBoolean("persist.vivo.multiwindow_split_nav_color_on", true);
    private static final boolean IS_VIVO_MULTIWINDOW_SUPPORT = FtFeature.isFeatureSupport("vivo.software.multiwindow");
    private static final int DEFAULT_NAV_COLOR = NavigationBarPolicy.DEFAULT_COLOR;
    private static final int DEFAULT_NAV_COLOR_GESTURE = NavigationBarPolicy.DEFAULT_COLOR_GESTURE;
    private static final boolean SUPPORT_IMMERSIVE_V2 = FtFeature.isFeatureSupport("vivo.software.immersive.v2");
    private static HandlerThread sHandlerThread = null;
    private String mLogTag = "NavigationBarWindow";
    private int mNavigationBarColor = 0;
    private int mNavBgViewColor = 0;
    private boolean mApplyNavColor = false;
    private boolean mHasApplyNavColor = false;
    private final WindowManager.LayoutParams mAttrs = new WindowManager.LayoutParams();
    private int mSystemUiVisibility = 0;
    private int mNavColorStyle = -1;
    private boolean mHasBottomGestureBarSource = false;
    private int mLastHasBottomGestureBarSource = -1;
    private String mRes = "";
    private boolean mIsLayoutBottom = false;
    private boolean mTaskBarIsVisible = false;
    private boolean mInImmersiveV2 = false;
    private boolean mHasAdapted = false;
    private boolean mHasForceImmersiveV2 = false;
    private int mNavColorPolicy = 0;
    private int mPaddingColorPolicy = 0;
    private int mPaddingColor = -16777216;
    private boolean mForceNavigationBarColor = false;
    private int mForceNavigationBarColorRGB = -16777216;
    private boolean mViewVisible = true;
    private boolean mLastNightMode = false;
    private boolean mNightMode = NightModeController.getInstance().isNightMode();
    private int mRotation = 0;
    private boolean mDrawNeeded = true;
    private NavigationBarImmersive.ImmersiveCallback mImmersiveCallback = new NavigationBarImmersive.ImmersiveCallback() { // from class: com.android.internal.policy.NavigationBarWindow.1
        @Override // com.android.internal.policy.NavigationBarImmersive.ImmersiveCallback
        public void updateNavigationColor(int color, int bgColor) {
            if (!PixelFormat.formatHasAlpha(NavigationBarWindow.this.mAttrs.format)) {
                color |= -16777216;
            }
            NavigationBarWindow.this.mApplyNavColor = true;
            if (color == 0) {
                color = FingerprintConstants.FINGERPRINT_TYPE_COMMON_DOUBLE;
                bgColor = FingerprintConstants.FINGERPRINT_TYPE_COMMON_DOUBLE;
            }
            NavigationBarWindow.this.setNavigationBarColorInner(color, bgColor);
        }
    };
    private NavigationBarColorCallback mNavigationBarColorCallback = new NavigationBarColorCallback() { // from class: com.android.internal.policy.NavigationBarWindow.2
        @Override // com.android.internal.policy.NavigationBarWindow.NavigationBarColorCallback
        public void setNavigationBarColor(int color) throws PackageManager.NameNotFoundException {
            NavigationBarWindow.this.mForceNavigationBarColorRGB = color;
            NavigationBarWindow.this.mForceNavigationBarColor = true;
            NavigationBarWindow.this.applyNavColorPolicy();
        }

        @Override // com.android.internal.policy.NavigationBarWindow.NavigationBarColorCallback
        public int getNavigationBarColor() {
            return NavigationBarWindow.this.mNavigationBarColor;
        }
    };
    private boolean mForceImmersiveV2 = false;
    private long mUpdateTime = 100;
    private int mImmerseV2Flags = 0;
    private boolean mHasChinbarColorCollected = false;
    private int mLastChinbarType = -1;
    private int mChinbarColor = DEFAULT_NAV_COLOR;
    private int mChinbarType = -1;

    public interface Callback {
        DecorView getDecorView();

        boolean getEdgeToEdgeEnforced();

        boolean getIsNavScrimTransparent();

        void setNavigationBarColorCallback(NavigationBarColorCallback navigationBarColorCallback);

        void setNavigationBarColorInner(int i, int i2);

        void updateNavigationBarColor(int i);
    }

    public interface NavigationBarColorCallback {
        int getNavigationBarColor();

        void setNavigationBarColor(int i);
    }

    private static synchronized HandlerThread getDrawingThread() {
        if (sHandlerThread == null) {
            sHandlerThread = new HandlerThread("NavDrawThread");
            sHandlerThread.start();
        }
        return sHandlerThread;
    }

    private class DrawHandler extends Handler {
        public DrawHandler(Looper l) {
            super(l);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            int what = msg.what;
            switch (what) {
                case 0:
                    long start = 0;
                    if (NavigationBarController.DEBUG_TRACE) {
                        Trace.traceBegin(8L, "applyNavColor:" + Integer.toHexString(msg.arg1));
                        start = SystemClock.uptimeMillis();
                    }
                    try {
                        NavigationBarWindow.getIWindowManager().applyNavColorForWindow(NavigationBarWindow.this.mWindow, msg.arg1, msg.arg2);
                    } catch (Exception e) {
                        VLog.e(NavigationBarWindow.this.mLogTag, "", e);
                    }
                    if (NavigationBarController.DEBUG_TRACE) {
                        long end = SystemClock.uptimeMillis();
                        if (NavigationBarWindow.DEBUG_SYSTEMUI) {
                            VLog.i(NavigationBarWindow.this.mLogTag, "applyNavColor cost: " + (end - start) + "ms");
                        }
                        Trace.traceEnd(8L);
                        break;
                    }
                    break;
            }
        }
    }

    public NavigationBarWindow(View view, IWindow window, ViewRootImpl viewRootImpl) throws PackageManager.NameNotFoundException {
        this.mViewRootImpl = viewRootImpl;
        this.mView = view;
        this.mWindow = window;
        this.mContext = view.getContext();
        this.mSemiTransparentBarColor = this.mContext.getResources().getColor(R.color.system_brand_b_dark, null);
        initNavColorPolicy(viewRootImpl.mWindowAttributes);
        this.mDrawHandler = new DrawHandler(getDrawingThread().getLooper());
        applyNavColorPolicy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static IWindowManager getIWindowManager() {
        WindowManagerGlobal.getInstance();
        return WindowManagerGlobal.getWindowManagerService();
    }

    public void setCallback(Callback callback) throws PackageManager.NameNotFoundException {
        if (callback != null) {
            this.mCallback = callback;
            this.mCallback.setNavigationBarColorCallback(this.mNavigationBarColorCallback);
            if (this.mNavColorPolicy == 4 && this.mNavColorStyle == 2) {
                this.mCallback.setNavigationBarColorInner(this.mNavigationBarColor, 1);
            } else {
                this.mCallback.updateNavigationBarColor(this.mNavigationBarColor);
            }
            applyNavColorPolicy();
        }
    }

    private int calculateBarColor(int color) {
        if (((this.mAttrs.flags & Integer.MIN_VALUE) == 0 && (this.mAttrs.privateFlags & GestureConstants.IO_BUFFER_SIZE) == 0) || ((this.mHomeIndicatorOn && !this.mHasBottomGestureBarSource) || this.mNavColorStyle == 2)) {
            return color;
        }
        return DecorView.calculateBarColor(this.mAttrs.flags, 134217728, this.mSemiTransparentBarColor, color, this.mAttrs.insetsFlags.appearance, 16, this.mCallback != null && this.mCallback.getIsNavScrimTransparent(), this.mCallback != null && this.mCallback.getEdgeToEdgeEnforced(), this.mViewRootImpl.needTranslucentToTransparent(), this.mNavColorStyle == 2);
    }

    private void setNavigationBarColorInner(int color) {
        setNavigationBarColorInner(color, color);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public void setNavigationBarColorInner(int i, int i2) {
        if (this.mHasChinbarColorCollected) {
            i = this.mChinbarColor;
            i2 = this.mChinbarColor;
        }
        if (DEBUG_SYSTEMUI) {
            VLog.i(this.mLogTag, "setNavigationBarColorInner before calculate, color = " + Integer.toHexString(i) + ", bgColor = " + Integer.toHexString(i2));
        }
        if (this.mNavColorPolicy == 4 && this.mNavColorStyle == 2 && this.mCallback != null && this.mCallback.getDecorView() != null) {
            this.mCallback.getDecorView().setImmerseV2FixedColor(true);
        }
        if (!this.mHasChinbarColorCollected) {
            i2 = calculateBarColor(i2);
        }
        boolean zIsNightMode = NightModeController.getInstance().isNightMode();
        if (this.mNavigationBarColor == i && i2 == this.mNavBgViewColor && zIsNightMode == this.mLastNightMode && this.mHasApplyNavColor && this.mHasBottomGestureBarSource == this.mLastHasBottomGestureBarSource && this.mLastChinbarType == this.mChinbarType) {
            return;
        }
        this.mLastNightMode = zIsNightMode;
        this.mLastHasBottomGestureBarSource = this.mHasBottomGestureBarSource ? 1 : 0;
        this.mNavigationBarColor = i;
        this.mDrawNeeded = true;
        if (DEBUG_SYSTEMUI) {
            VLog.i(this.mLogTag, "setNavigationBarColorInner, color = " + Integer.toHexString(i) + ", bgColor = " + Integer.toHexString(i2) + ", applyColor = " + this.mApplyNavColor, new RuntimeException().fillInStackTrace());
        }
        if (this.mCallback != null) {
            if (this.mNavColorPolicy == 4 && this.mNavColorStyle == 2) {
                this.mCallback.setNavigationBarColorInner(i, 1);
            } else if (this.mNavColorPolicy != 4 || this.mNavColorStyle != 0 || !this.mHasChinbarColorCollected) {
                this.mCallback.updateNavigationBarColor(i);
            }
        }
        if (this.mCallback != null && this.mCallback.getEdgeToEdgeEnforced()) {
            i2 = i;
        }
        if (this.mApplyNavColor) {
            this.mNavBgViewColor = i2;
            this.mLastChinbarType = this.mChinbarType;
            if (DEBUG_SYSTEMUI) {
                VLog.d(this.mLogTag, "applyNavColorForWindow bgColor = " + Integer.toHexString(i2));
            }
            IVivoNightModeManager nightModeService = NightModeController.getInstance().getNightModeService();
            try {
                if (("com.bbk.launcher2/com.bbk.launcher2.Launcher".equals(this.mAttrs.getTitle().toString()) || "com.bbk.scene.indoor/com.bbk.scene.indoor.ui.IndoorHome2Activity".equals(this.mAttrs.getTitle().toString())) == false && i2 != 0 && this.mAttrs.nightMode == 1 && zIsNightMode && !nightModeService.isDisableNightMode(this.mAttrs.packageName)) {
                    int i3 = i2;
                    i2 = NightModeUtils.invertStatusbarColor(i2);
                    if (DEBUG_SYSTEMUI) {
                        VLog.d(this.mLogTag, "package:" + this.mAttrs.packageName + "  origin navbar color = " + Integer.toHexString(i3) + "  invert to color:" + Integer.toHexString(i2));
                    }
                }
            } catch (Exception e) {
            }
            this.mDrawHandler.removeMessages(0);
            this.mDrawHandler.sendMessage(this.mDrawHandler.obtainMessage(0, i2, this.mChinbarType));
            this.mHasApplyNavColor = true;
        }
    }

    private int getRotation() {
        try {
            return this.mContext.getDisplayNoVerify().getRotation();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private void updateNavStyle() {
        try {
            String navStyle = getIWindowManager().fetchSystemSetting("nav_style");
            String[] styles = navStyle.split(",");
            String navGestureMode = "";
            String homeIndicatorOn = (styles == null || styles.length <= 0) ? "" : styles[0];
            String navGestureStyle = (styles == null || styles.length <= 1) ? "" : styles[1];
            if (styles != null && styles.length > 2) {
                navGestureMode = styles[2];
            }
            this.mHomeIndicatorOn = "true".equals(homeIndicatorOn);
            try {
                this.mNavGestureStyle = Integer.parseInt(navGestureStyle);
                this.mNavGestureMode = Integer.parseInt(navGestureMode);
            } catch (NumberFormatException e) {
                VLog.w(this.mLogTag, "updateNavStyle, " + e);
            }
        } catch (Exception e2) {
            VLog.w(this.mLogTag, "updateNavStyle, " + e2);
        }
    }

    public void updateAttributes(WindowManager.LayoutParams lp) throws PackageManager.NameNotFoundException {
        int changes = this.mAttrs.copyFrom(lp);
        if (changes != 0) {
            applyNavColorPolicy();
            updateLogTag(this.mAttrs);
            if (this.mNavigationBarImmersive != null) {
                this.mNavigationBarImmersive.updateLogTag(this.mAttrs);
            }
        }
    }

    public void onConfigurationChanged() throws PackageManager.NameNotFoundException {
        int rotation = getRotation();
        boolean isNightMode = NightModeController.getInstance().isNightMode();
        if (this.mRotation != rotation || this.mNightMode != isNightMode) {
            this.mRotation = rotation;
            this.mNightMode = isNightMode;
            applyNavColorPolicy();
        }
    }

    public void onWindowVisibilityChanged(boolean visible) throws PackageManager.NameNotFoundException {
        this.mViewVisible = visible;
        if (this.mViewVisible) {
            applyNavColorPolicy();
        }
    }

    public void onSystemUIVisibilityChanged(int systemUiVisibility) throws PackageManager.NameNotFoundException {
        if (this.mSystemUiVisibility != systemUiVisibility) {
            if (DEBUG_SYSTEMUI) {
                VLog.i(this.mLogTag, "onSystemUIVisibilityChanged, systemUiVisibility = " + Integer.toHexString(systemUiVisibility) + ", callers = " + Debug.getCallers(5));
            }
            this.mSystemUiVisibility = systemUiVisibility;
            this.mHasApplyNavColor = false;
            applyNavColorPolicy();
        }
    }

    private void initNavColorPolicy(WindowManager.LayoutParams lp) {
        this.mAttrs.copyFrom(lp);
        updateLogTag(this.mAttrs);
        this.mSystemUiVisibility = this.mAttrs.systemUiVisibility | this.mAttrs.subtreeSystemUiVisibility;
        try {
            if (this.mAttrs.type == 3) {
                this.mNavColorPolicy = 0;
                return;
            }
            updateNavStyle();
            boolean hasTaskBarAndVisible = getIWindowManager().hasTaskBarAndVisible();
            this.mHasBottomGestureBarSource = SUPPORT_IMMERSIVE_V2 && this.mHomeIndicatorOn && !hasTaskBarAndVisible;
            this.mTaskBarIsVisible = hasTaskBarAndVisible;
            if (inVivoFreeform()) {
                this.mHasBottomGestureBarSource = false;
                VLog.d(this.mLogTag, "in freeform, set  mHasBottomGestureBarSource false");
            }
            IWindowManager wm = getIWindowManager();
            this.mRotation = getRotation();
            try {
                this.mIsLayoutBottom = wm.isLayoutBottom(this.mWindow);
            } catch (Exception e) {
            }
            this.mRes = wm.getNavigationBarPolicy(this.mWindow);
            updateNavPolicy(this.mRes);
        } catch (Exception e2) {
            VLog.e(this.mLogTag, "", e2);
        }
    }

    private void updateNavPolicy(String res) {
        String[] policyArray = res.split(VivoRemoteClipConstans.UNIX_SEPARATOR);
        String navPolicyv2 = (policyArray == null || policyArray.length <= 0) ? "" : policyArray[0];
        String[] policyStyleArray = navPolicyv2.split(",");
        String navColorPolicyV2 = (policyStyleArray == null || policyStyleArray.length <= 0) ? "" : policyStyleArray[0];
        String navStyleForPolicy = (policyStyleArray == null || policyStyleArray.length <= 1) ? "" : policyStyleArray[1];
        String navStyle = (navStyleForPolicy == null || navStyleForPolicy.length() != 7) ? "" : String.valueOf(navStyleForPolicy.charAt(6));
        String navColorFirstForPolicy = (policyStyleArray == null || policyStyleArray.length <= 2) ? "" : policyStyleArray[2];
        String navColorFirst = (navColorFirstForPolicy == null || navColorFirstForPolicy.length() != 15) ? "" : navColorFirstForPolicy.substring(navColorFirstForPolicy.length() - 9);
        if (DEBUG_SYSTEMUI) {
            VLog.d(this.mLogTag, "initNavColorPolicy, navPolicyv2=" + navPolicyv2 + " navColorPolicyV2=" + navColorPolicyV2 + " navStyleForPolicy=" + navStyleForPolicy + " navStyle=" + navStyle + " navColorFirstForPolicy=" + navColorFirstForPolicy + " navColorFirst=" + navColorFirst + " res=" + res + " mHasBottomGestureBarSource=" + this.mHasBottomGestureBarSource);
        }
        String navColorPolicy = (policyArray == null || policyArray.length <= 1) ? "" : policyArray[1];
        String navFixColor = (policyArray == null || policyArray.length <= 2) ? "" : policyArray[2];
        String paddingColorPolicy = (policyArray == null || policyArray.length <= 3) ? "" : policyArray[3];
        if (DISABLE_IMMERSIVE) {
            if (!TextUtils.isEmpty(navColorPolicy) && !"IMMERSE".equals(navColorPolicy) && !"NONE".equals(navColorPolicy)) {
                int color = Color.parseColor(navColorPolicy);
                this.mVivoSpecificNavBarColor = color;
                this.mNavColorPolicy = 2;
            } else if (TextUtils.isEmpty(navFixColor)) {
                this.mNavColorPolicy = 0;
            } else {
                int color2 = Color.parseColor(navFixColor);
                this.mVivoFixNavBarColor = color2;
                this.mNavColorPolicy = 3;
            }
        } else {
            if (!SUPPORT_IMMERSIVE_V2 || !this.mHomeIndicatorOn || this.mTaskBarIsVisible || this.mRotation != 0) {
                this.mInImmersiveV2 = false;
            } else {
                this.mInImmersiveV2 = true;
                if (this.mInImmersiveV2 && ("0".equals(navStyle) || "".equals(navStyle))) {
                    this.mNavColorPolicy = 4;
                    this.mNavColorStyle = 0;
                    getImmerseV2Info(policyStyleArray);
                } else if (this.mInImmersiveV2 && "1".equals(navStyle)) {
                    if (TextUtils.isEmpty(navColorPolicy) || "IMMERSE".equals(navColorPolicy) || "NONE".equals(navColorPolicy)) {
                        this.mNavColorPolicy = 1;
                        this.mNavColorStyle = 1;
                    } else {
                        int color3 = Color.parseColor(navColorPolicy);
                        this.mVivoSpecificNavBarColor = color3;
                        this.mNavColorPolicy = 2;
                    }
                } else if (this.mInImmersiveV2 && "2".equals(navStyle)) {
                    this.mNavColorPolicy = 4;
                    this.mNavColorStyle = 2;
                    this.mVivoFixNavBarColorForImmerseV2 = Color.parseColor(navColorFirst);
                } else if (this.mInImmersiveV2 && "3".equals(navStyle)) {
                    this.mNavColorPolicy = 4;
                    this.mNavColorStyle = 3;
                } else if (this.mInImmersiveV2 && "4".equals(navStyle)) {
                    this.mNavColorPolicy = 0;
                    this.mNavColorStyle = -1;
                } else if (this.mInImmersiveV2) {
                    this.mNavColorPolicy = 4;
                }
            }
            if (!this.mInImmersiveV2) {
                if (!TextUtils.isEmpty(navColorPolicy)) {
                    if ("IMMERSE".equals(navColorPolicy)) {
                        this.mNavColorPolicy = 1;
                    } else if ("NONE".equals(navColorPolicy)) {
                        this.mNavColorPolicy = 0;
                    } else {
                        int color4 = Color.parseColor(navColorPolicy);
                        this.mVivoSpecificNavBarColor = color4;
                        this.mNavColorPolicy = 2;
                    }
                } else if (TextUtils.isEmpty(navFixColor)) {
                    this.mNavColorPolicy = 0;
                } else {
                    int color5 = Color.parseColor(navFixColor);
                    this.mVivoFixNavBarColor = color5;
                    this.mNavColorPolicy = 3;
                }
            }
        }
        boolean isHiboard = "HiBoard".equals(this.mAttrs.getTitle().toString()) && "com.vivo.hiboard".equals(this.mAttrs.packageName);
        if (isHiboard) {
            this.mForceNavigationBarColor = true;
            this.mForceNavigationBarColorRGB = 0;
        }
        if (DEBUG_SYSTEMUI) {
            VLog.d(this.mLogTag, "initNavColorPolicy, navColorPolicy=" + navColorPolicy + " paddingColorPolicy=" + paddingColorPolicy + " mNavColorPolicy=" + this.mNavColorPolicy + " mNavColorStyle=" + this.mNavColorStyle);
        }
        boolean isHiboard2 = TextUtils.isEmpty(paddingColorPolicy);
        if (!isHiboard2) {
            if ("DARK".equals(paddingColorPolicy)) {
                this.mPaddingColorPolicy = 1;
            } else if ("LIGHT".equals(paddingColorPolicy)) {
                this.mPaddingColorPolicy = 2;
            }
            if (DEBUG_SYSTEMUI) {
                VLog.d(this.mLogTag, "initNavColorPolicy, navColorPolicy=" + navColorPolicy + " paddingColorPolicy=" + paddingColorPolicy);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:117:0x0192  */
    /* JADX WARN: Removed duplicated region for block: B:122:0x019f A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:132:0x01b3  */
    /* JADX WARN: Removed duplicated region for block: B:137:0x01c9  */
    /* JADX WARN: Removed duplicated region for block: B:143:0x01da  */
    /* JADX WARN: Removed duplicated region for block: B:198:0x02f8  */
    /* JADX WARN: Removed duplicated region for block: B:200:0x02fc  */
    /* JADX WARN: Removed duplicated region for block: B:201:0x0321  */
    /* JADX WARN: Removed duplicated region for block: B:206:0x0333  */
    /* JADX WARN: Removed duplicated region for block: B:216:0x0352  */
    /* JADX WARN: Removed duplicated region for block: B:220:0x035d  */
    /* JADX WARN: Removed duplicated region for block: B:222:0x0364  */
    /* JADX WARN: Removed duplicated region for block: B:226:0x0384  */
    /* JADX WARN: Removed duplicated region for block: B:93:0x0151  */
    /* JADX WARN: Removed duplicated region for block: B:94:0x0153  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void applyNavColorPolicy() throws android.content.pm.PackageManager.NameNotFoundException {
        /*
            Method dump skipped, instructions count: 917
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.android.internal.policy.NavigationBarWindow.applyNavColorPolicy():void");
    }

    public static int getSystemSettingColor() {
        if (DISABLE_IMMERSIVE) {
            try {
                String navColorString = getIWindowManager().fetchSystemSetting("nav_color");
                if (!TextUtils.isEmpty(navColorString)) {
                    return Color.parseColor(navColorString);
                }
            } catch (Exception e) {
            }
            return DEFAULT_NAV_COLOR;
        }
        return DEFAULT_NAV_COLOR;
    }

    private void updateLogTag(WindowManager.LayoutParams params) {
        this.mLogTag = "NavigationBarWindow[" + getTitleSuffix(params) + (params != null ? ":" + params.type : "") + "]";
    }

    private static String getTitleSuffix(WindowManager.LayoutParams params) {
        if (params == null) {
            return "";
        }
        String[] split = params.getTitle().toString().split("\\.");
        if (split.length <= 0) {
            return "";
        }
        return split[split.length - 1];
    }

    private void getImmerseV2Info(String[] policyInfoArray) {
        this.mImmerseV2Flags = 2;
        if (policyInfoArray.length <= 2) {
            return;
        }
        for (int i = 2; i < policyInfoArray.length; i++) {
            String currInfo = policyInfoArray[i];
            if (!"".equals(currInfo)) {
                if (currInfo.startsWith("avgSimpleColor")) {
                    this.mImmerseV2Flags |= 32;
                }
                if (currInfo.startsWith("forceDrawBlur")) {
                    this.mImmerseV2Flags &= -35;
                    this.mImmerseV2Flags |= 4;
                }
                if (currInfo.startsWith("allowDrawBlur")) {
                    this.mImmerseV2Flags &= -35;
                }
                if (currInfo.startsWith("oneSideColor")) {
                    this.mImmerseV2Flags |= 8;
                }
                if (currInfo.startsWith("disableBoost")) {
                    this.mImmerseV2Flags |= 16;
                }
                if (currInfo.startsWith("sketchyColorRange")) {
                    this.mImmerseV2Flags |= 64;
                }
                if (currInfo.startsWith("foreImmerseV2")) {
                    this.mForceImmersiveV2 = true;
                }
                if (currInfo.startsWith("updateTime")) {
                    String[] times = currInfo.split(":");
                    if (times.length > 1) {
                        this.mUpdateTime = Long.valueOf(times[1]).longValue();
                    }
                }
            }
        }
    }

    public boolean isImmersiveV2Support() {
        return this.mHasBottomGestureBarSource && this.mRotation == 0;
    }

    public boolean isInImmersiveV2StyleV2() {
        return this.mNavColorPolicy == 4 && this.mNavColorStyle == 0;
    }

    public int getImmersiveV2Flags() {
        return this.mImmerseV2Flags;
    }

    public long getUpdateTime() {
        return this.mUpdateTime;
    }

    public void updateChinBarColor(int color, int type) {
        if (this.mChinbarType == type && this.mChinbarColor == color) {
            VLog.i(this.mLogTag, "updateChinBarColor no change, return");
            return;
        }
        this.mAttrs.copyFrom(this.mViewRootImpl.mWindowAttributes);
        if (!this.mAttrs.showChinBar) {
            this.mHasChinbarColorCollected = false;
            VLog.i(this.mLogTag, "updateChinBarColor not showChinBar, return");
            return;
        }
        this.mHasChinbarColorCollected = true;
        this.mChinbarType = type;
        if (type == 2) {
            this.mChinbarColor = color;
        }
        this.mApplyNavColor = true;
        setNavigationBarColorInner(color);
    }

    public boolean isForceImmersiveV2() {
        return this.mForceImmersiveV2;
    }

    public void dispatchApplyWindowInsets(WindowInsets insets) throws PackageManager.NameNotFoundException {
        if (insets != null) {
            this.mHasBottomGestureBarSource = insets.getRaiseGestureBar() && !insets.getTaskBarIsVisble();
            this.mHomeIndicatorOn = !insets.getNavigationOn();
            this.mTaskBarIsVisible = insets.getTaskBarIsVisble();
            if (inVivoFreeform()) {
                this.mHasBottomGestureBarSource = false;
                VLog.d(this.mLogTag, "in freeform, set  mHasBottomGestureBarSource false");
            }
            if (this.mRes != "") {
                updateNavPolicy(this.mRes);
                applyNavColorPolicy();
            }
            VLog.i(this.mLogTag, "onApplyWindowInsets  mHasBottomGestureBarSource=" + this.mHasBottomGestureBarSource);
        }
    }

    private boolean inVivoFreeform() {
        if (this.mViewRootImpl != null && VivoFreeformUtil.isGestureMode(this.mContext)) {
            return this.mViewRootImpl.getLastReportedMergedConfiguration().getMergedConfiguration().windowConfiguration.inVivoFreeformWindowingMode();
        }
        return false;
    }
}
