package com.android.internal.view;

import android.content.Context;
import android.os.Handler;
import android.os.RemoteException;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class NavigationBackground {
    private static final boolean DEBUG = true;
    private static final String TAG = "NavigationBackground";
    private Context mContext;
    private int mDismissDuration;
    private Handler mHandler;
    private Window mWindow;
    private WindowManager mWindowManager;
    private View mNavBarBg = null;
    private WindowManager.LayoutParams mNavLayoutParams = null;
    private boolean mInitForActivity = false;
    private boolean mLastDocked = false;

    public NavigationBackground(Context context, Window w, Handler handler) {
        this.mHandler = null;
        this.mWindow = null;
        this.mWindowManager = null;
        this.mContext = null;
        this.mDismissDuration = 0;
        this.mContext = context;
        this.mWindow = w;
        this.mHandler = handler;
        this.mDismissDuration = this.mContext.getResources().getInteger(50987023);
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        initNavBarBg();
        initDecorView();
    }

    private void initNavBarBg() {
        this.mNavLayoutParams = new WindowManager.LayoutParams();
        this.mNavLayoutParams.flags |= -2147483384;
    }

    private void initDecorView() {
        this.mLastDocked = isInSplitMode();
        this.mWindow.addFlags(this.mLastDocked ? 65792 : 65792 | Integer.MIN_VALUE);
        this.mWindow.getDecorView().setOnApplyWindowInsetsListener(new WindowInsetsListener());
        this.mWindow.getDecorView().addOnLayoutChangeListener(new WindowLayoutChangedListener());
    }

    public void initForActivity() {
        this.mInitForActivity = true;
        this.mNavLayoutParams.windowAnimations = 51314814;
    }

    public void setDuration(int duration) {
        this.mDismissDuration = duration <= 0 ? duration : this.mDismissDuration;
    }

    public void dismiss() {
        if (this.mNavBarBg == null) {
            VLog.w(TAG, "Not show NavigationBar, ingore dismiss...");
        } else if (this.mInitForActivity) {
            removeNavBarBg();
        } else if (this.mNavBarBg.getParent() != null) {
            this.mHandler.postDelayed(new Runnable() { // from class: com.android.internal.view.NavigationBackground.1
                @Override // java.lang.Runnable
                public void run() {
                    NavigationBackground.this.removeNavBarBg();
                }
            }, this.mDismissDuration);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeNavBarBg() {
        if (this.mNavBarBg != null && this.mNavBarBg.getParent() != null) {
            this.mWindowManager.removeView(this.mNavBarBg);
        }
        this.mNavBarBg = null;
    }

    private class WindowInsetsListener implements View.OnApplyWindowInsetsListener {
        private WindowInsetsListener() {
        }

        @Override // android.view.View.OnApplyWindowInsetsListener
        public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
            int leftInset = insets.getSystemWindowInsetLeft();
            int rightInset = insets.getSystemWindowInsetRight();
            int bottomInset = insets.getSystemWindowInsetBottom();
            boolean showNavBar = true;
            boolean navBarLeft = bottomInset == 0 && leftInset > 0;
            boolean navBarRight = bottomInset == 0 && rightInset > 0;
            if (!navBarLeft && !navBarRight && bottomInset <= 0) {
                showNavBar = false;
            }
            if (!showNavBar) {
                NavigationBackground.this.removeNavBarBg();
                return v.onApplyWindowInsets(insets);
            }
            if (navBarLeft) {
                NavigationBackground.this.mNavLayoutParams.width = leftInset;
                NavigationBackground.this.mNavLayoutParams.height = -1;
                NavigationBackground.this.mNavLayoutParams.gravity = 3;
            } else if (!navBarRight) {
                NavigationBackground.this.mNavLayoutParams.width = -1;
                NavigationBackground.this.mNavLayoutParams.height = bottomInset;
                NavigationBackground.this.mNavLayoutParams.gravity = 80;
            } else {
                NavigationBackground.this.mNavLayoutParams.width = rightInset;
                NavigationBackground.this.mNavLayoutParams.height = -1;
                NavigationBackground.this.mNavLayoutParams.gravity = 5;
            }
            if (NavigationBackground.this.mNavBarBg != null && NavigationBackground.this.mNavBarBg.getParent() != null) {
                NavigationBackground.this.mWindowManager.removeView(NavigationBackground.this.mNavBarBg);
            } else {
                NavigationBackground.this.mNavBarBg = new View(NavigationBackground.this.mContext);
            }
            NavigationBackground.this.mNavBarBg.setBackgroundColor(NavigationBackground.this.mWindow.getNavigationBarColor());
            NavigationBackground.this.mWindowManager.addView(NavigationBackground.this.mNavBarBg, NavigationBackground.this.mNavLayoutParams);
            return v.onApplyWindowInsets(insets);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isInSplitMode() {
        int docked = -1;
        try {
            docked = WindowManagerGlobal.getWindowManagerService().getDockedStackSide();
        } catch (RemoteException e) {
            VLog.w(TAG, "Failed to get dock side: " + e);
        }
        return docked != -1;
    }

    private class WindowLayoutChangedListener implements View.OnLayoutChangeListener {
        private WindowLayoutChangedListener() {
        }

        @Override // android.view.View.OnLayoutChangeListener
        public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
            VLog.d(NavigationBackground.TAG, "onLayoutChange : " + left + " " + top + " " + right + "  " + bottom);
            boolean docked = NavigationBackground.this.isInSplitMode();
            if (NavigationBackground.this.mLastDocked != docked) {
                if (docked) {
                    NavigationBackground.this.mWindow.clearFlags(Integer.MIN_VALUE);
                } else {
                    NavigationBackground.this.mWindow.addFlags(Integer.MIN_VALUE);
                }
            }
            NavigationBackground.this.mLastDocked = docked;
        }
    }
}
