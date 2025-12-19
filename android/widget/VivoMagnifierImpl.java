package android.widget;

import android.content.Context;
import android.util.FtFeature;
import android.view.View;
import com.vivo.aod.Constants;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoMagnifierImpl implements IVivoMagnifier {
    private static final String TAG = "VivoMagnifierImpl";

    public boolean isFreeFromMode(Context context) {
        boolean freeform = false;
        int mode = context.getResources().getConfiguration().windowConfiguration.getWindowingMode();
        if (mode == 5) {
            freeform = true;
        }
        VLog.d(TAG, "freeform:" + freeform);
        return freeform;
    }

    public boolean isSpaceSystemEnabled() {
        if (!FtFeature.isFeatureSupport("vivo.software.spacesystem") || !"2".equals(FtFeature.getFeatureAttribute("vivo.software.spacesystem", Constants.Key.VERSION, "1"))) {
            return false;
        }
        return true;
    }

    public boolean isAttachedWindowBlurView(View v) {
        if (v != null && v.getViewRootImpl() != null) {
            return v.getViewRootImpl().hasVivoWindowBlur();
        }
        return false;
    }
}
