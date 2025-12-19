package android.content.pm;

import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import com.vivo.common.utils.VLog;
import com.vivo.content.VivoTheme;

/* loaded from: classes.dex */
public class VivoPackageItemInfoImpl implements IVivoPackageItemInfo {
    private static final String TAG = "VivoPackageItemInfoImpl";

    public Drawable loadIcon(PackageManager pm, String packageName, int icon, String activityName, int mode) throws PackageManager.NameNotFoundException {
        VivoTheme.setIconId(icon);
        VivoTheme.setIconPackageName(packageName);
        Resources res = Resources.getSystem();
        if (res == null) {
            try {
                res = pm.getResourcesForApplication(pm.getApplicationInfo(packageName, 256));
            } catch (PackageManager.NameNotFoundException e) {
                VLog.d(TAG, "getResourcesForApplication error packageName:" + packageName);
            }
        }
        TypedValue value = new TypedValue();
        value.density = Resources.getSystem().getDisplayMetrics().densityDpi;
        Drawable drawable = VivoTheme.getAppIconDrawable(res, value, packageName, activityName, mode);
        if (drawable != null) {
            return drawable;
        }
        return null;
    }
}
