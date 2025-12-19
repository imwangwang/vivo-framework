package vivo.content.res;

import android.content.res.Resources;
import android.os.FtBuild;
import android.text.TextUtils;
import android.util.TypedValue;
import com.vivo.common.utils.VLog;
import com.vivo.content.VivoTheme;
import java.io.File;
import java.io.InputStream;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class VivoThemeResources {
    private static final String DIALER_CONTACTS_THEME_FLAG = "/data/bbkcore/theme/dialer_contacts";
    private static final boolean OS_4_0;
    private static final String RES_NAME_INDEPENDENT = "is_apk_independent";
    private static final String TYPE_BOOL = "bool";
    private static VivoThemeResourcesSystem sSystem;
    private String mOriginPkg;
    protected boolean mPackageIsolateSystemRes;
    protected boolean mPackageSupportAar;
    protected HashSet<String> mPackageSupportAarSet;
    protected boolean mPackageSupportGlobalTheme;
    protected String mPkgName;
    protected ConcurrentHashMap<String, Integer> mResNameToIdHashMap;
    protected Resources mResources;
    protected VivoThemeValues mThemeValues;
    protected VivoThemeZipFile mZipFile;
    private VivoThemeZipFile mZipFileExt;
    protected static final Object sLock = new Object();
    private static final String PACKAGE_NAME_DIALER = "com.android.dialer";
    private static final String PACKAGE_NAME_CONTACTS = "com.android.contacts";
    public static String[] mSupportGlobalThemePackagesVos = {"com.android.launcher3", "com.android.settings", "com.android.mms", PACKAGE_NAME_DIALER, PACKAGE_NAME_CONTACTS, "com.android.deskclock"};
    public static String[] mIsolateSystemResPackagesVos = {"com.vivo.smartshot", "com.vivo.smartmultiwindow", "com.vivo.SmartKey", "com.vivo.floatingball", "com.vivo.video.floating", "com.android.BBKCrontab", "com.vivo.minscreen", "com.vivo.globalsearch", "com.vivo.easyshare"};
    public static String[] mSupportGlobalThemePackagesFos = {VivoThemeZipFile.PKG_ANDROID, "com.vivo.dream.music", "com.vivo.dream.clock", "com.bbk.launcher2", "com.android.wifisettings", "com.android.systemui", "com.vivo.upslide", "com.android.settings", "com.android.mms", "com.android.incallui", PACKAGE_NAME_DIALER, PACKAGE_NAME_CONTACTS, "com.android.BBKClock", "com.android.filemanager", "com.vivo.smartanswer", "com.android.phone", "com.vivo.floatingball", "com.vivo.smartshot", "com.vivo.smartmultiwindow", "com.vivo.motionrecognition", "com.vivo.globalanimation", "com.android.BBKCrontab", "com.bbk.iqoo.logsystem", "com.vivo.doubleinstance", "com.vivo.SmartKey", "com.vivo.fingerprint", "com.vivo.faceunlock", "com.vivo.vivokaraoke", "com.vivo.virtuallight", "com.vivo.numbermark", "com.vivo.sos", "com.vivo.originui.aar", "com.vivo.originui", "com.vivo.systemuiplugin", "com.android.bluetoothsettings", "com.vivo.widget.timemanager", "com.vivo.devicepower", "com.vivo.widget.gallery", "com.vivo.doubletimezoneclock", "com.vivo.widget.cleanspeed", "com.vivo.widget.calendar", "com.vivo.timerwidget", "com.vivo.widgetweather", "com.android.bbksoundrecorder", "com.vivo.countdownwidget", "com.vivo.musicwidgetmix", "com.vivo.puresearch"};
    public static String[] mIsolateSystemResPackagesFos = new String[0];
    private static final HashSet<String> mPackageAarSet = new HashSet<>();
    private final String TAG = "VivoThemeResources";
    protected long mUpdatedTime = -1;
    private boolean isLoadExtFile = false;

    static {
        boolean z = false;
        mPackageAarSet.add("vabout");
        mPackageAarSet.add("vaddress");
        mPackageAarSet.add("vblank");
        mPackageAarSet.add("vbutton");
        mPackageAarSet.add("vcomponents");
        mPackageAarSet.add("vdialog");
        mPackageAarSet.add("vedittext");
        mPackageAarSet.add("vindexbar");
        mPackageAarSet.add("vlaunchersplash");
        mPackageAarSet.add("vlistitem");
        mPackageAarSet.add("vbottomnavigationview");
        mPackageAarSet.add("vpageindicator");
        mPackageAarSet.add("vtimepicker");
        mPackageAarSet.add("vlistpopupwindow");
        mPackageAarSet.add("vprivacycompliance");
        mPackageAarSet.add("vrecyclerview");
        mPackageAarSet.add("vscrollbar");
        mPackageAarSet.add("vsearchview");
        mPackageAarSet.add("vcheckbox");
        mPackageAarSet.add("sheet");
        mPackageAarSet.add("vsideslip");
        mPackageAarSet.add("vspinner");
        mPackageAarSet.add("vtablayout");
        mPackageAarSet.add("vtipscard");
        mPackageAarSet.add("vtipspopupwindow");
        mPackageAarSet.add("vtoolbar");
        mPackageAarSet.add("vlinearmenu");
        mPackageAarSet.add("vseekbar");
        mPackageAarSet.add("button");
        mPackageAarSet.add("bottomnavigationview");
        mPackageAarSet.add("progressbar");
        mPackageAarSet.add("vsnackbar");
        mPackageAarSet.add("vtoast");
        mPackageAarSet.add("vbannertip");
        mPackageAarSet.add("vclickdrawable");
        if ("Funtouch".equalsIgnoreCase(FtBuild.getOsName()) && FtBuild.getRomVersion() >= 14.0f) {
            z = true;
        }
        OS_4_0 = z;
    }

    public static HashSet<String> getAarOriginuiSet() {
        return mPackageAarSet;
    }

    public void clearCache() {
        this.mThemeValues.clearCache();
        this.mZipFile.clearCache();
        this.mUpdatedTime = -1L;
        clearExtCache();
    }

    public void closeVivoZipFileForPreloaded() {
        if (this.mZipFile != null) {
            this.mZipFile.clearCache();
        }
        clearExtCache();
    }

    public VivoThemeResources(Resources res, String pkg, boolean isPackageSupportGlobalTheme, boolean isIsolateSystemRes, boolean isPackageSupportAar, HashSet<String> packageSupportAarSet, ConcurrentHashMap<String, Integer> resNameToIdHashMap) {
        this.mPackageSupportGlobalTheme = false;
        this.mPackageIsolateSystemRes = false;
        this.mResNameToIdHashMap = null;
        this.mPackageSupportAar = false;
        this.mPackageSupportAarSet = null;
        this.mResources = res;
        this.mOriginPkg = pkg;
        this.mPackageSupportGlobalTheme = isPackageSupportGlobalTheme;
        this.mPackageIsolateSystemRes = isIsolateSystemRes;
        this.mPackageSupportAar = isPackageSupportAar;
        if (packageSupportAarSet != null && !packageSupportAarSet.isEmpty()) {
            this.mPackageSupportAarSet = new HashSet<>(packageSupportAarSet);
        } else {
            this.mPackageSupportAarSet = new HashSet<>();
        }
        if (resNameToIdHashMap != null && !resNameToIdHashMap.isEmpty()) {
            this.mResNameToIdHashMap = new ConcurrentHashMap<>(resNameToIdHashMap);
        } else {
            this.mResNameToIdHashMap = new ConcurrentHashMap<>();
        }
        if (VivoThemeZipFile.PKG_VIVO.equals(pkg)) {
            VivoTheme.loadPackageMatchInfo(res);
        }
        if (VivoTheme.getNewPackage(this.mOriginPkg) != null) {
            pkg = VivoTheme.getNewPackage(this.mOriginPkg);
            VLog.i("VivoThemeResources", "use new package (" + pkg + ") replace package (" + this.mOriginPkg + ")");
        }
        this.mPkgName = pkg;
        this.mThemeValues = new VivoThemeValues();
        this.mZipFile = VivoThemeZipFile.getThemeZipFile(pkg, false);
        updateLoadExtFileState();
        if (!VivoThemeZipFile.PKG_FRAMEWORK.equals(pkg)) {
            checkUpdate();
        }
    }

    public static VivoThemeResourcesSystem getSystem(Resources res, boolean isPackageSupportGlobalTheme, ConcurrentHashMap<String, Integer> resNameToIdHashMap) {
        if (sSystem == null) {
            sSystem = VivoThemeResourcesSystem.getThemeSystem(res, isPackageSupportGlobalTheme, resNameToIdHashMap);
        }
        return sSystem;
    }

    public static void resetSystemTheme() {
        synchronized (sLock) {
            sSystem = null;
        }
    }

    public static VivoThemeResourcesSystem getSystem() {
        if (sSystem == null) {
            sSystem = getSystem(Resources.getSystem(), true, null);
        }
        return sSystem;
    }

    public void mergeThemeValues(VivoThemeValues themeValues) {
        if (this.mZipFile.isFileExist() || (this.isLoadExtFile && this.mZipFileExt != null && this.mZipFileExt.isFileExist())) {
            themeValues.putAll(this.mThemeValues);
        }
    }

    public boolean getThemeFile(VivoThemeFileInfo fileInfo) {
        if (isLoadFromExt(fileInfo)) {
            return this.mZipFileExt.getThemeFile(this.mResources, fileInfo);
        }
        return this.mZipFile.getThemeFile(this.mResources, fileInfo);
    }

    public long checkUpdate() {
        try {
            int id = getResIdFromHashMap(this.mPkgName, TYPE_BOOL, RES_NAME_INDEPENDENT);
            if (id == -2 && this.mResources != null) {
                id = this.mResources.getIdentifier(RES_NAME_INDEPENDENT, TYPE_BOOL, this.mPkgName);
                addResNameIdToHashMap(this.mPkgName, TYPE_BOOL, RES_NAME_INDEPENDENT, id);
            }
            if (id > 0) {
                boolean value = this.mResources.getBoolean(id);
                getSystem().addIndependentPkg(this.mPkgName, Boolean.valueOf(value));
            }
        } catch (Resources.NotFoundException e) {
        } catch (Exception e2) {
        }
        if (this.mZipFile.isFileExist()) {
            long zipUpdateTime = this.mZipFile.checkUpdate();
            if (zipUpdateTime != this.mUpdatedTime) {
                this.mUpdatedTime = zipUpdateTime;
                updateLoadExtFileState();
                loadThemeValues();
            }
        } else {
            clearCache();
        }
        return this.mUpdatedTime;
    }

    protected void loadThemeValues() {
        InputStream is = this.mZipFile.getZipInputStream(VivoThemeZipFile.THEME_VALUES_FILE);
        this.mThemeValues = VivoThemeValues.parseThemeValues(this.mResources, is, this.mOriginPkg, isSystemResource(), false, this, this.mPackageSupportAar, mPackageAarSet);
        if (this.isLoadExtFile && this.mThemeValues != null && this.mZipFileExt != null) {
            InputStream isExt = this.mZipFileExt.getZipInputStream(VivoThemeZipFile.THEME_VALUES_FILE);
            this.mThemeValues.putAll(VivoThemeValues.parseThemeValues(this.mResources, isExt, PACKAGE_NAME_CONTACTS, false, true, this, this.mPackageSupportAar, mPackageAarSet));
        }
    }

    private boolean isSystemResource() {
        return VivoThemeZipFile.PKG_FRAMEWORK.equals(this.mPkgName) || VivoThemeZipFile.PKG_VIVO.equals(this.mPkgName);
    }

    public static class VivoThemeFileInfo {
        public int cookie;
        public int density;
        public InputStream inputStream;
        public boolean requestStream;
        public boolean resCompiled = false;
        public String resourcePath;

        public VivoThemeFileInfo(int cookie, String resourcePath, boolean requestStream) {
            this.cookie = cookie;
            this.resourcePath = resourcePath;
            this.requestStream = requestStream;
        }

        public VivoThemeFileInfo(TypedValue typedValue, boolean requestStream) {
            this.cookie = typedValue.assetCookie;
            this.resourcePath = typedValue.string.toString();
            this.requestStream = requestStream;
        }

        public VivoThemeFileInfo(boolean requestStream) {
            this.requestStream = requestStream;
        }
    }

    private void updateLoadExtFileState() {
        if (this.isLoadExtFile) {
            this.isLoadExtFile = false;
        }
        try {
            if (OS_4_0 && PACKAGE_NAME_CONTACTS.equals(this.mPkgName)) {
                File fileFlag = new File(DIALER_CONTACTS_THEME_FLAG);
                if (!fileFlag.exists()) {
                    this.isLoadExtFile = true;
                }
            }
        } catch (Exception e) {
        }
        if (this.isLoadExtFile) {
            this.mZipFileExt = VivoThemeZipFile.getThemeZipFile(PACKAGE_NAME_DIALER, true);
        } else {
            clearExtCache();
        }
    }

    private boolean isLoadFromExt(VivoThemeFileInfo fileInfo) {
        int i;
        if (this.isLoadExtFile && this.mZipFileExt != null && fileInfo != null) {
            try {
                String resName = fileInfo.resourcePath;
                if (isStringNotNullAndNotEmpty(resName) && (i = resName.lastIndexOf(47)) >= 0) {
                    String resName2 = resName.substring(i + 1);
                    if (isStringNotNullAndNotEmpty(resName2)) {
                        if (resName2.startsWith(VivoThemeZipFile.DIALER_PRE_FLAG)) {
                            return true;
                        }
                        return false;
                    }
                    return false;
                }
                return false;
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    private boolean isStringNotNullAndNotEmpty(String str) {
        return (TextUtils.isEmpty(str) || "null".equalsIgnoreCase(str)) ? false : true;
    }

    private void clearExtCache() {
        if (this.mZipFileExt != null) {
            this.mZipFileExt.clearCache();
        }
        this.mZipFileExt = null;
    }

    public ConcurrentHashMap<String, Integer> getResNameToIdHashMap() {
        return this.mResNameToIdHashMap;
    }

    protected void addResNameIdToHashMap(String packageName, String resType, String resName, int resId) {
        if (this.mResNameToIdHashMap != null) {
            this.mResNameToIdHashMap.put(packageName + resType + resName, Integer.valueOf(resId));
        }
    }

    protected int getResIdFromHashMap(String packageName, String resType, String resName) {
        if (this.mResNameToIdHashMap != null && this.mResNameToIdHashMap.containsKey(packageName + resType + resName)) {
            return this.mResNameToIdHashMap.get(packageName + resType + resName).intValue();
        }
        return -2;
    }
}
