package android.widget;

import android.view.View;
import android.view.ViewRootImpl;
import com.vivo.common.utils.VLog;
import com.vivo.framework.themeicon.ThemeIconManager;

/* loaded from: classes.dex */
public class VivoColorWheelManager {
    private static final int S_SYSTEM_COLOR_MODE_CLOSE = 0;
    private static final int S_SYSTEM_COLOR_MODE_CUSTOM = 2;
    private static final int S_SYSTEM_COLOR_MODE_ERROR = -1;
    private static final int S_SYSTEM_COLOR_MODE_MY = 3;
    private static final int S_SYSTEM_COLOR_MODE_NONE = -100;
    private static final int S_SYSTEM_COLOR_MODE_WALLPAPER = 1;
    private static final String TAG = "VivoColorWheelManager";
    private int mSystemColorMode = -100;
    private int[] mSystemColorWheel = null;
    private ThemeIconManager mThemeIconManager = ThemeIconManager.getInstance();
    private View mView;
    private ViewRootImpl mViewRootImpl;

    public VivoColorWheelManager(ViewRootImpl viewRootImpl) {
        this.mViewRootImpl = viewRootImpl;
        if (this.mViewRootImpl != null) {
            this.mView = this.mViewRootImpl.getView();
        }
    }

    public VivoColorWheelManager(View view) {
        this.mView = view;
    }

    public int[] getSystemColorIntArray() {
        if (this.mView == null && this.mViewRootImpl != null) {
            this.mView = this.mViewRootImpl.getView();
        }
        if (this.mView == null) {
            return null;
        }
        if (this.mSystemColorMode == -100) {
            this.mSystemColorMode = this.mThemeIconManager.getSystemColorMode();
            this.mSystemColorWheel = this.mThemeIconManager.getSystemColorWheelIntArray();
        }
        switch (this.mSystemColorMode) {
            case -100:
            case -1:
            case 0:
                return null;
            default:
                return this.mSystemColorWheel;
        }
    }

    public void onWindowVisibilityChanged(boolean visible) {
        VLog.d(TAG, "window visibility changed visible:" + visible);
        if (!visible) {
            this.mSystemColorMode = -100;
            this.mSystemColorWheel = null;
        }
    }
}
