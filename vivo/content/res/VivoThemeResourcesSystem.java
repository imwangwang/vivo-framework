package vivo.content.res;

import android.content.res.Resources;
import android.text.TextUtils;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.framework.security.VivoPermissionManager;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import vivo.content.res.VivoThemeResources;

/* loaded from: classes.dex */
public class VivoThemeResourcesSystem extends VivoThemeResources {
    public static final int FILTER_FALSE = 0;
    public static final int FILTER_NONE = -1;
    public static final int FILTER_TRUE = 1;
    private static final String TAG = "VivoThemeResourcesSystem";
    private static VivoThemeResources sFramework;
    private String mFilterPath;
    private HashMap<String, Boolean> mPackages;

    public VivoThemeResourcesSystem(Resources res, String pkg, boolean isPackageSupportGlobalTheme, boolean isIsolateSystemRes, boolean isPackageSupportAar, HashSet<String> packageSupportAarSet, ConcurrentHashMap<String, Integer> resNameToIdHashMap) {
        super(res, pkg, isPackageSupportGlobalTheme, isIsolateSystemRes, isPackageSupportAar, packageSupportAarSet, resNameToIdHashMap);
    }

    public static VivoThemeResourcesSystem getThemeSystem(Resources res, boolean isPackageSupportGlobalTheme, ConcurrentHashMap<String, Integer> resNameToIdHashMap) {
        sFramework = new VivoThemeResources(res, VivoThemeZipFile.PKG_FRAMEWORK, isPackageSupportGlobalTheme, false, false, null, resNameToIdHashMap);
        return new VivoThemeResourcesSystem(res, VivoThemeZipFile.PKG_VIVO, isPackageSupportGlobalTheme, false, false, null, resNameToIdHashMap);
    }

    @Override // vivo.content.res.VivoThemeResources
    public long checkUpdate() {
        long updateTime = super.checkUpdate();
        return Math.max(updateTime, sFramework.checkUpdate());
    }

    @Override // vivo.content.res.VivoThemeResources
    public void closeVivoZipFileForPreloaded() {
        super.closeVivoZipFileForPreloaded();
        if (sFramework != null) {
            sFramework.closeVivoZipFileForPreloaded();
        }
    }

    @Override // vivo.content.res.VivoThemeResources
    protected void loadThemeValues() throws IOException {
        loadFilters();
        super.loadThemeValues();
    }

    @Override // vivo.content.res.VivoThemeResources
    public void mergeThemeValues(VivoThemeValues themeValues) {
        super.mergeThemeValues(themeValues);
        VivoThemeValues.mergeValues(themeValues, sFramework.mThemeValues);
    }

    @Override // vivo.content.res.VivoThemeResources
    public boolean getThemeFile(VivoThemeResources.VivoThemeFileInfo fileInfo) {
        boolean fileExist = super.getThemeFile(fileInfo);
        if (!fileExist) {
            return sFramework.getThemeFile(fileInfo);
        }
        return true;
    }

    @Override // vivo.content.res.VivoThemeResources
    public void clearCache() {
        sFramework.clearCache();
        super.clearCache();
        if (this.mPackages != null) {
            this.mPackages.clear();
        }
        this.mFilterPath = null;
    }

    public int getFilterInfo(String str) {
        if (this.mPackages == null || !this.mPackages.containsKey(str)) {
            return -1;
        }
        return this.mPackages.get(str).booleanValue() ? 1 : 0;
    }

    public VivoThemeValues getFrameworkValues() {
        return sFramework.mThemeValues;
    }

    public String getFilterPath() {
        return this.mFilterPath;
    }

    public void addIndependentPkg(String pkg, Boolean value) {
        if (this.mPackages == null) {
            this.mPackages = new HashMap<>();
            this.mPackages.put(pkg, value);
        } else if (!this.mPackages.containsKey(pkg) || this.mPackages.get(pkg) != value) {
            this.mPackages.put(pkg, value);
        }
    }

    private void loadFilters() throws IOException {
        if (this.mPackages != null) {
            this.mPackages.clear();
        }
        if (this.mPackages == null) {
            this.mPackages = new HashMap<>();
        }
        this.mPackages.put("com.bbk.theme", true);
        InputStream is = this.mZipFile.getZipInputStream(VivoThemeZipFile.THEME_FILTER_FILE);
        try {
            try {
                if (is == null) {
                    return;
                }
                try {
                    try {
                        try {
                            NodeList filterList = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(is).getElementsByTagName("filter");
                            for (int i = 0; i < filterList.getLength(); i++) {
                                Element filterElement = (Element) filterList.item(i);
                                this.mFilterPath = filterElement.getAttribute("path");
                                if (!TextUtils.isEmpty(this.mFilterPath) && this.mFilterPath.indexOf(VivoRemoteClipConstans.UNIX_SEPARATOR) == -1) {
                                    NodeList pkgList = filterElement.getElementsByTagName(VivoPermissionManager.ACTION_KEY_PACKAGE);
                                    for (int j = 0; j < pkgList.getLength(); j++) {
                                        Element pkgElement = (Element) pkgList.item(j);
                                        if (this.mPackages == null) {
                                            this.mPackages = new HashMap<>();
                                        }
                                        this.mPackages.put(pkgElement.getAttribute("name"), Boolean.valueOf(pkgElement.getFirstChild().getNodeValue()));
                                    }
                                }
                            }
                            is.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                            is.close();
                        }
                    } catch (ParserConfigurationException e2) {
                        e2.printStackTrace();
                        is.close();
                    }
                } catch (SAXException e3) {
                    e3.printStackTrace();
                    is.close();
                }
            } catch (IOException e4) {
                e4.printStackTrace();
            }
        } catch (Throwable th) {
            try {
                is.close();
            } catch (IOException e5) {
                e5.printStackTrace();
            }
            throw th;
        }
    }
}
