package vivo.content.res;

import android.content.res.Resources;
import android.content.res.VivoResourcesImplImpl;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;
import vivo.content.res.VivoThemeResources;

/* loaded from: classes.dex */
public class VivoThemeResourcesPackage extends VivoThemeResources {
    private static final String TAG = "VivoThemeResourcesPackage";
    private static final ConcurrentHashMap<String, WeakReference<VivoThemeResourcesPackage>> sResourcePackages = new ConcurrentHashMap<>();

    public VivoThemeResourcesPackage(Resources res, String pkg, boolean isPackageSupportGlobalTheme, boolean isIsolateSystemRes, boolean isPackageSupportAar, HashSet<String> packageSupportAarSet, ConcurrentHashMap<String, Integer> resNameToIdHashMap) {
        super(res, pkg, isPackageSupportGlobalTheme, isIsolateSystemRes, isPackageSupportAar, packageSupportAarSet, resNameToIdHashMap);
    }

    public static VivoThemeResourcesPackage getThemeResources(Resources res, String pkg, boolean isPackageSupportGlobalTheme, boolean isIsolateSystemRes, boolean isPackageSupportAar, HashSet<String> packageSupportAarSet, ConcurrentHashMap<String, Integer> resNameToIdHashMap) {
        WeakReference<VivoThemeResourcesPackage> ref = sResourcePackages.get(pkg);
        VivoThemeResourcesPackage resourcesPackage = ref == null ? null : ref.get();
        if (resourcesPackage == null) {
            VivoThemeResourcesPackage resourcesPackage2 = new VivoThemeResourcesPackage(res, pkg, isPackageSupportGlobalTheme, isIsolateSystemRes, isPackageSupportAar, packageSupportAarSet, resNameToIdHashMap);
            sResourcePackages.put(pkg, new WeakReference<>(resourcesPackage2));
            return resourcesPackage2;
        }
        return resourcesPackage;
    }

    @Override // vivo.content.res.VivoThemeResources
    public void clearCache() {
        sResourcePackages.clear();
    }

    @Override // vivo.content.res.VivoThemeResources
    protected void loadThemeValues() {
        super.loadThemeValues();
        synchronized (VivoThemeResources.sLock) {
            if (getSystem().getFilterInfo(this.mPkgName) == 0) {
                InputStream filterStream = this.mZipFile.getZipInputStream(getSystem().getFilterPath() + VivoRemoteClipConstans.UNIX_SEPARATOR + VivoThemeZipFile.THEME_VALUES_FILE);
                VivoThemeValues themeValues = VivoThemeValues.parseThemeValues(this.mResources, filterStream, VivoThemeZipFile.PKG_VIVO, false, false, this, this.mPackageSupportAar, getAarOriginuiSet());
                this.mThemeValues.putAll(themeValues);
            }
        }
    }

    @Override // vivo.content.res.VivoThemeResources
    public void mergeThemeValues(VivoThemeValues themeValues) {
        synchronized (VivoThemeResources.sLock) {
            int filterType = getSystem().getFilterInfo(this.mPkgName);
            super.mergeThemeValues(themeValues);
            if (filterType == 1 && !this.mPackageIsolateSystemRes) {
                VivoThemeValues.mergeValues(themeValues, getSystem().mThemeValues.mSystemItems, this.mResources, this.mPkgName, this);
                VivoThemeValues.mergeValues(themeValues, getSystem().getFrameworkValues().mSystemItems, this.mResources, this.mPkgName, this);
            }
            if (!this.mPackageIsolateSystemRes) {
                VivoThemeValues.mergeValues(themeValues, getSystem().mThemeValues);
                VivoThemeValues.mergeValues(themeValues, getSystem().getFrameworkValues());
            }
            if (this.mPackageSupportAar) {
                VivoThemeValues.mergeValues(themeValues, getSystem().mThemeValues.mSystemAarHashMap, this.mPackageSupportAarSet, this.mResources, this.mPkgName, this);
            }
        }
    }

    @Override // vivo.content.res.VivoThemeResources
    public boolean getThemeFile(VivoThemeResources.VivoThemeFileInfo fileInfo) {
        synchronized (VivoThemeResources.sLock) {
            int filterType = getSystem().getFilterInfo(this.mPkgName);
            if (filterType == 1) {
                if (super.getThemeFile(fileInfo)) {
                    return true;
                }
                return this.mPackageIsolateSystemRes ? false : getSystem().getThemeFile(fileInfo);
            }
            boolean isAarRes = false;
            boolean isSystemRes = fileInfo != null ? VivoResourcesImplImpl.isSystemCookie(fileInfo.cookie) : false;
            if (this.mPackageSupportAar && !isSystemRes && fileInfo != null && fileInfo.resourcePath != null) {
                try {
                    int resNameIndx = fileInfo.resourcePath.lastIndexOf(VivoRemoteClipConstans.UNIX_SEPARATOR);
                    String aarType = null;
                    String resName = resNameIndx != -1 ? fileInfo.resourcePath.substring(resNameIndx + 1) : null;
                    if (resName != null && resName.startsWith("originui_")) {
                        String aarResType = resName.substring(9);
                        int aarTypeIndx = aarResType == null ? -1 : aarResType.indexOf("_");
                        if (aarTypeIndx != -1) {
                            aarType = aarResType.substring(0, aarTypeIndx);
                        }
                        isAarRes = this.mPackageSupportAarSet.contains(aarType);
                    }
                } catch (Exception e) {
                    VLog.e(TAG, "getThemeFile resourcePath = " + (fileInfo != null ? fileInfo.resourcePath : "") + ", e = " + e);
                }
            }
            if (!isSystemRes && !isAarRes) {
                return super.getThemeFile(fileInfo);
            }
            if (filterType == 0 && this.mZipFile.getThemeFile(this.mResources, fileInfo, getSystem().getFilterPath())) {
                return true;
            }
            return this.mPackageIsolateSystemRes ? false : getSystem().getThemeFile(fileInfo);
        }
    }
}
