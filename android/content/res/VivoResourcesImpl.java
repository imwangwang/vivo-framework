package android.content.res;

import android.util.FtFeature;
import android.widget.IVigourTierConfig;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoResourcesImpl implements IVivoResources {
    static final String TAG = "VivoResourcesImpl";
    protected static final boolean mSupportGlobalTheme;
    protected String mPackageName;
    private Resources mResources;
    protected int mSystemAppMode = -1;

    static {
        mSupportGlobalTheme = FtFeature.isFeatureSupport("vivo.software.globaltheme") && !IVigourTierConfig.VIGOUR_TIER1_GLOBAL_THEME;
    }

    public VivoResourcesImpl(Resources resources) {
        if (resources == null) {
            VLog.i(TAG, "container is " + resources);
        }
        this.mResources = resources;
    }

    public void dummy() {
    }

    public boolean isSupportGlobalTheme() {
        return mSupportGlobalTheme;
    }

    public String getPackageName() {
        return this.mPackageName;
    }

    public int getSystemAppMode() {
        return this.mSystemAppMode;
    }

    public void initResource(String pkg, int systemApp) {
        if (this.mPackageName == null) {
            this.mPackageName = pkg;
        }
        this.mSystemAppMode = systemApp;
        if (this.mResources.getImpl() != null && this.mPackageName != null && !this.mPackageName.contains("webkit") && !this.mPackageName.contains("webview") && !this.mPackageName.contains("chrome")) {
            this.mResources.getImpl().init(this.mResources, pkg, systemApp);
        }
    }

    public int getNightMode() {
        return this.mResources.getImpl().getNightMode();
    }

    public void setNightMode(int mode) {
        this.mResources.getImpl().setNightMode(mode);
    }
}
