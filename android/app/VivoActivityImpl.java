package android.app;

import android.util.VivoFreeformUtil;
import android.util.VivoMwUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.window.WindowAnimBoostManager;
import com.android.internal.policy.DecorView;
import com.android.internal.policy.PhoneWindow;
import com.vivo.common.utils.VLog;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.perf.bigdata.Jank;
import java.util.ArrayList;
import java.util.Iterator;
import vivo.app.nightmode.IVivoNightModeManager;
import vivo.app.nightmode.NightModeController;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class VivoActivityImpl implements IVivoActivity {
    private static final String TAG = "VivoActivityImpl";
    private Activity mActivity;
    int maxHeight = -1;

    public VivoActivityImpl(Activity activity) {
        this.mActivity = activity;
    }

    public void handleCoverView() {
        if (VivoMwUtils.IS_FOLD_SCREEN_DEVICE || this.mActivity == null || this.mActivity.mCoverViewList == null) {
            return;
        }
        int windowMode = this.mActivity.getResources().getConfiguration().windowConfiguration.getWindowingMode();
        if (windowMode == 86 && this.mActivity.mCoverViewList.size() == 0 && this.maxHeight == -1) {
            DecorView decorView = (ViewGroup) this.mActivity.getWindow().getDecorView();
            int childCount = decorView.getChildCount();
            int resourceId = this.mActivity.getResources().getIdentifier("status_bar_height", "dimen", VivoThemeZipFile.PKG_ANDROID);
            if (resourceId > 0) {
                this.maxHeight = this.mActivity.getResources().getDimensionPixelOffset(this.mActivity.getResources().getIdentifier("status_bar_height", "dimen", VivoThemeZipFile.PKG_ANDROID)) + 10;
                if (VivoWifiViewUtil.PINDUODUO.PKG_PINDUODUO.equals(this.mActivity.getPackageName())) {
                    ViewGroup contentParent = decorView.getContentParent();
                    if (contentParent != null) {
                        for (int i = 0; i < contentParent.getChildCount(); i++) {
                            collectCoverView(contentParent.getChildAt(i), this.mActivity.mCoverViewList, this.maxHeight);
                        }
                    }
                } else {
                    for (int i2 = 0; i2 < childCount; i2++) {
                        collectCoverView(decorView.getChildAt(i2), this.mActivity.mCoverViewList, this.maxHeight);
                    }
                }
            } else {
                this.maxHeight = 1;
            }
        }
        if (this.mActivity.mCoverViewList.size() == 0) {
            return;
        }
        Iterator it = this.mActivity.mCoverViewList.iterator();
        while (it.hasNext()) {
            ((View) it.next()).setAlpha(windowMode == 86 ? 0.0f : 1.0f);
        }
    }

    private void collectCoverView(View v, ArrayList<View> viewList, int maxHeight) {
        if (!(v instanceof ViewGroup)) {
            int width = v.getLayoutParams().width;
            int height = v.getLayoutParams().height;
            if (width == -1 && height > 0 && height <= maxHeight && !v.isFocusable()) {
                viewList.add(v);
            }
        }
    }

    public void finish() {
        Jank.getInstance().prepareExit();
    }

    public void moveTaskToBack(boolean nonRoot) {
        Jank.getInstance().prepareExit();
    }

    public void onVivoFreeformModeChanged(boolean isExitFreeform) {
        if (this.mActivity != null && this.mActivity.getWindow() != null && this.mActivity.getWindow().getDecorView() != null && this.mActivity.getPackageName() != null) {
            if ("com.miHoYo.Yuanshen".equals(this.mActivity.getPackageName()) || this.mActivity.getPackageName().contains("com.tencent.tmgp.tstl")) {
                VLog.d(TAG, "onFreeformModeChanged pause and resume spec activity, mActivity = " + this.mActivity);
                this.mActivity.getWindow().getDecorView().post(new Runnable() { // from class: android.app.VivoActivityImpl$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onVivoFreeformModeChanged$0();
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onVivoFreeformModeChanged$0() {
        this.mActivity.onPause();
        this.mActivity.onResume();
    }

    public boolean isVivoFreeformNeedSupportMultiWindow(Activity activity, int windowingMode) {
        if (WindowConfiguration.isVivoFreeformWindowingMode(windowingMode)) {
            if (!VivoFreeformUtil.LIST_VIVOFREEFORM_NEED_SUPPORT_MULTIWINDOW_MODE.contains(activity.getPackageName())) {
                if (activity.getComponentName() != null && VivoFreeformUtil.LIST_VIVOFREEFORM_NEED_SUPPORT_MULTIWINDOW_MODE.contains(activity.getComponentName().flattenToShortString())) {
                    return true;
                }
                return false;
            }
            return true;
        }
        return false;
    }

    private boolean isInNightMode() {
        Window window = this.mActivity.getWindow();
        if (!(window instanceof PhoneWindow)) {
            return false;
        }
        try {
            WindowManager.LayoutParams attrs = window.getAttributes();
            IVivoNightModeManager iNm = NightModeController.getInstance().getNightModeService();
            String packageName = attrs.packageName == null ? this.mActivity.getPackageName() : attrs.packageName;
            if (!NightModeController.getInstance().isSupportVivoNightMode() || !NightModeController.getInstance().isNightMode() || attrs.nightMode != 1) {
                return false;
            }
            if (iNm.isDisableNightMode(packageName)) {
                return false;
            }
            return true;
        } catch (Exception e) {
            VLog.e(TAG, "isNightMode: " + e);
            return false;
        }
    }

    public WindowAnimBoostManager.WindowAnimBoostInfo fillWindowAnimBoostInfo(WindowAnimBoostManager.WindowAnimBoostInfo out) {
        if (out == null) {
            return null;
        }
        out.nightMode = isInNightMode();
        out.activityCreatedAttr = this.mActivity.getWindow() != null ? this.mActivity.getWindow().getAttributes() : null;
        return out;
    }

    public void onSplitScreenModeChanged(boolean inSplitScreen) {
        if (this.mActivity.getWindow() != null && this.mActivity.getWindow().getDecorView() != null) {
            this.mActivity.getWindow().getDecorView().post(new Runnable() { // from class: android.app.VivoActivityImpl$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onSplitScreenModeChanged$1();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onSplitScreenModeChanged$1() {
        if (this.mActivity.isResumed() && this.mActivity.getComponentName() != null && "com.miHoYo.GenshinImpact".equals(this.mActivity.getPackageName()) && "com.miHoYo.GetMobileInfo.MainActivity".equals(this.mActivity.getComponentName().getClassName())) {
            VLog.d(TAG, "onSplitScreenModeChanged pause and resume spec activity.");
            this.mActivity.onPause();
            this.mActivity.onResume();
        }
    }
}
