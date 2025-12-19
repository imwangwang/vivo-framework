package android.content.res;

import android.app.ActivityThread;
import android.content.pm.ApplicationInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.FtBuild;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.FtFeature;
import android.util.TypedValue;
import android.widget.IVigourTierConfig;
import com.android.internal.os.IVivoZygoteInit;
import com.vivo.VivoSystemFrameworkFactory;
import com.vivo.common.provider.Calendar;
import com.vivo.common.utils.VLog;
import com.vivo.content.VivoTheme;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import vivo.app.VivoFrameworkFactory;
import vivo.app.themeicon.AbsThemeIconManager;
import vivo.content.res.VivoThemeHelper;
import vivo.content.res.VivoThemeResources;
import vivo.content.res.VivoThemeResourcesPackage;
import vivo.content.res.VivoThemeValues;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class VivoResourcesImplImpl implements IVivoResourcesImpl {
    private static final int BIT_THEME_CUSTOM_FILLET = 56;
    private static final int BIT_THEME_CUSTOM_MODE = 48;
    private static final int BIT_THEME_CUSTOM_PRIMARY_COLOR = 0;
    private static final int BIT_THEME_CUSTOM_SECONDARY_COLOR = 24;
    private static final String BUNDLE_PRE_RES_ID = "id";
    private static final String BUNDLE_PRE_RES_NAME = "name";
    private static final long FLAG_THEME_CUSTOM_COLOR_FORWARD = 4278190080L;
    private static final long FLAG_THEME_CUSTOM_FILLET = -72057594037927936L;
    private static final long FLAG_THEME_CUSTOM_MODE = 71776119061217280L;
    private static final long FLAG_THEME_CUSTOM_PRIMARY_COLOR = 16777215;
    private static final long FLAG_THEME_CUSTOM_SECONDAR_COLOR = 281474959933440L;
    public static final String FRAMEWORK_PATH = "/system/framework/framework-res.apk";
    private static final String METADATA_NAME_AAR_TYPE = "originui_support_aar_type_";
    private static final String METADATA_NAME_GLOBALTHEME = "android.vivo_globaltheme_supportmode";
    private static final boolean OS_4_0;
    private static final String OS_NAME;
    private static final float ROM_VERSION;
    private static final Object SLOCK;
    static final String TAG = "VivoBaseResourcesImpl";
    public static final String VIVO_FRAMEWORK_PAHT = "/system/framework/vivo-res.apk";
    private static final boolean isSupportThemeCustom;
    private static final Set<String> mIsolateSystemResPackageSet;
    private static final Set<String> mNotSupportGlobalThemePackageSet;
    private static final HashSet<String> mSupportDrawableOptimSet;
    protected static final boolean mSupportGlobalTheme;
    private static final Set<String> mSupportGlobalThemePackageSet;
    private static final HashSet<String> mUnsupportThemeCustomSet;
    public static int sCookieFramework;
    public static int sCookieVivoFramework;
    protected static Long sSystemUpdateTime;
    private static Integer themeCustomFillet;
    private static int themeCustomMode;
    private static Integer themeCustomPrimaryColor;
    private static Integer themeCustomSecondaryColor;
    protected String mPackageName;
    protected Resources mResource;
    private final ResourcesImpl mResourcesImpl;
    private AbsThemeIconManager mThemeIconManager;
    protected VivoThemeResources mThemeResources;
    private VivoThemeValues mThemeValues;
    private IVivoZygoteInit sVivoZygoteInit;
    protected ArrayList<Integer> mSkipFiles = new ArrayList<>(100);
    private String currentPackageName = null;
    private String currentProcessName = null;
    private long mThemeLoadTime = -1;
    private long mThemeUpdateTime = -1;
    protected int mNightMode = 1;
    protected boolean mPackageSupportGlobalTheme = false;
    private int mMetaDataInitMode = -1;
    protected boolean mPackageSupportThemeColor = true;
    private final String TYPE_COLOR = Calendar.CalendarsColumns.COLOR;
    private final String TYPE_DIMEN = "dimen";
    private final String TYPE_BOOL = "bool";
    private Bundle themeCustomParasBundle = null;
    private final boolean DEBUG_THEME_CUSTOM = SystemProperties.getBoolean("persist.sys.debug.themeCustom", false);
    private ConcurrentHashMap<Integer, Integer> mThemeCustomSysResIdMap = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Integer, Integer> mThemeCustomAppResIdMap = new ConcurrentHashMap<>();
    private int[] mThemeCustomArray = new int[17];
    private boolean RExist = false;
    private boolean isAndroidPackage = false;
    private boolean mIsSupportThemeCustomArray = false;
    private boolean mSupportSysThemeCustomOnly = true;
    private boolean mPackageIsolateSystemRes = false;
    private boolean mPackageSupportAar = false;
    private final HashSet<String> mPackageSupportAarSet = new HashSet<>();
    private boolean isSupportDrawableOptim = false;

    static {
        mSupportGlobalTheme = FtFeature.isFeatureSupport("vivo.software.globaltheme") && !IVigourTierConfig.VIGOUR_TIER1_GLOBAL_THEME;
        sCookieFramework = -1;
        sCookieVivoFramework = -1;
        sSystemUpdateTime = -1L;
        SLOCK = new Object();
        mNotSupportGlobalThemePackageSet = new HashSet();
        mNotSupportGlobalThemePackageSet.add("com.vivo.contentcatcher");
        mNotSupportGlobalThemePackageSet.add("com.vivo.contentcatcher:persist");
        mNotSupportGlobalThemePackageSet.add("com.vivo.accessibilityenhance");
        mNotSupportGlobalThemePackageSet.add("com.vivo.accessibilityenhance:persist");
        themeCustomPrimaryColor = -1;
        themeCustomSecondaryColor = -1;
        themeCustomFillet = -1;
        themeCustomMode = -1;
        mUnsupportThemeCustomSet = new HashSet<String>() { // from class: android.content.res.VivoResourcesImplImpl.1
        };
        OS_NAME = FtBuild.getOsName();
        ROM_VERSION = FtBuild.getRomVersion();
        OS_4_0 = "Funtouch".equalsIgnoreCase(OS_NAME) && ROM_VERSION >= 14.0f;
        isSupportThemeCustom = "Funtouch".equalsIgnoreCase(OS_NAME) && ROM_VERSION >= 13.0f;
        mSupportDrawableOptimSet = new HashSet<>();
        mSupportDrawableOptimSet.add("com.android.contacts");
        mSupportDrawableOptimSet.add("com.android.settings");
        mSupportDrawableOptimSet.add("com.vivo.originui.aar");
        mSupportDrawableOptimSet.add("com.vivo.originui");
        mSupportDrawableOptimSet.add("com.vivo.systemuiplugin");
        mSupportGlobalThemePackageSet = new HashSet();
        mIsolateSystemResPackageSet = new HashSet();
        if (IVigourTierConfig.VIGOUR_OVER_SEAS_VOS2) {
            mSupportGlobalThemePackageSet.addAll(Arrays.asList(VivoThemeResources.mSupportGlobalThemePackagesVos));
            mIsolateSystemResPackageSet.addAll(Arrays.asList(VivoThemeResources.mIsolateSystemResPackagesVos));
        } else if ("Funtouch".equalsIgnoreCase(OS_NAME)) {
            mSupportGlobalThemePackageSet.addAll(Arrays.asList(VivoThemeResources.mSupportGlobalThemePackagesFos));
        }
    }

    public VivoResourcesImplImpl(ResourcesImpl resourcesImpl) {
        if (resourcesImpl == null) {
            VLog.i(TAG, "container is " + resourcesImpl);
        }
        this.mResourcesImpl = resourcesImpl;
    }

    public void dummy() {
    }

    public boolean isSupportGlobalTheme() {
        return mSupportGlobalTheme;
    }

    /* JADX WARN: Removed duplicated region for block: B:26:0x0043  */
    /* JADX WARN: Removed duplicated region for block: B:37:0x0077  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public android.graphics.drawable.Drawable createFromResourceStream(android.content.res.Resources r8, android.util.TypedValue r9, int r10) throws android.content.res.Resources.NotFoundException, java.io.IOException {
        /*
            Method dump skipped, instructions count: 436
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: android.content.res.VivoResourcesImplImpl.createFromResourceStream(android.content.res.Resources, android.util.TypedValue, int):android.graphics.drawable.Drawable");
    }

    protected boolean getPreloadedDrawable(int id) {
        return false;
    }

    public TypedArray getTypedArray(TypedArray array) {
        Integer integer;
        loadThemeValues();
        if ((this.mThemeValues != null && this.mThemeValues.mIntegers.size() != 0) || (this.mPackageSupportThemeColor && isSupportThemeCustom)) {
            int[] data = array.mData;
            for (int i = 0; i < data.length; i += 7) {
                int type = data[i + 0];
                int id = data[i + 3];
                if (((type >= 16 && type <= 31) || type == 5) && (integer = getThemeInt(id)) != null) {
                    data[i + 1] = integer.intValue();
                }
            }
        }
        return array;
    }

    public int[] getIntArray(int id) {
        int[] intArray = getThemeIntArray(id);
        if (intArray != null) {
            return intArray;
        }
        return this.mResourcesImpl.getAssets().getResourceIntArray(id);
    }

    public String[] getStringArray(int id) {
        String[] stringArray = getThemeStringArray(id);
        if (stringArray != null) {
            return stringArray;
        }
        return this.mResourcesImpl.getAssets().getResourceStringArray(id);
    }

    public CharSequence getText(int id) {
        CharSequence charSequence = getThemeString(id);
        if (charSequence != null) {
            return charSequence;
        }
        return this.mResourcesImpl.getAssets().getResourceText(id);
    }

    public CharSequence[] getTextArray(int id) {
        String[] textArray = getThemeStringArray(id);
        if (textArray != null) {
            return textArray;
        }
        return this.mResourcesImpl.getAssets().getResourceTextArray(id);
    }

    public void closeVivoThemeFileForPreloaded() {
        if (this.mThemeResources != null) {
            VLog.d(TAG, "close vivo global theme file descriptor after finish preloaded.");
            this.mThemeResources.closeVivoZipFileForPreloaded();
        }
    }

    public Drawable createFromResourceStream(Resources res, TypedValue value, AssetManager.AssetInputStream ais, String file, int id) throws Resources.NotFoundException, IOException {
        Drawable dr = null;
        try {
            dr = createFromResourceStream(res, value, id);
        } catch (Exception e) {
            VLog.d(TAG, "find theme resource error:" + Integer.toHexString(id), e);
        }
        if (dr == null) {
            Drawable dr2 = callResourceImpDecodeImageDrawable(ais, res, value);
            return dr2;
        }
        return dr;
    }

    public void init(Resources res, String pkgName, int systemApp) throws ClassNotFoundException {
        if (this.mPackageName == null) {
            if (OS_4_0 && systemApp != 1) {
                return;
            }
            this.mResource = res;
            this.mPackageName = pkgName == null ? VivoThemeZipFile.PKG_ANDROID : pkgName;
            this.isAndroidPackage = VivoThemeZipFile.PKG_ANDROID.equalsIgnoreCase(this.mPackageName);
            this.isSupportDrawableOptim = !this.isAndroidPackage && mSupportDrawableOptimSet.contains(this.mPackageName);
            ClassLoader classLoaderR = (!OS_4_0 || res == null) ? null : res.getClassLoader();
            if (OS_4_0 && !this.isAndroidPackage) {
                initClassLoaderExist(classLoaderR);
            }
            Class<?> clsBool = null;
            if (OS_4_0 && this.RExist) {
                clsBool = getClass(classLoaderR, "bool");
            }
            if (IVigourTierConfig.VIGOUR_OVER_SEAS_VOS2 || "Funtouch".equals(OS_NAME)) {
                initPackageSupportGlobalTheme(clsBool);
                if (OS_4_0 && !this.isAndroidPackage) {
                    if (!isVivoStyleThemeByThemeId((this.mResource == null || this.mResource.getConfiguration() == null) ? -1 : this.mResource.getConfiguration().getThemeId())) {
                        initPackageSupportAar();
                    }
                }
            }
            if (this.isAndroidPackage) {
                this.mThemeResources = VivoThemeResources.getSystem(res, this.mPackageSupportGlobalTheme, this.mThemeResources != null ? this.mThemeResources.getResNameToIdHashMap() : null);
            } else if (!OS_4_0 || this.mPackageSupportGlobalTheme) {
                this.mThemeResources = VivoThemeResourcesPackage.getThemeResources(res, this.mPackageName, this.mPackageSupportGlobalTheme, this.mPackageIsolateSystemRes, this.mPackageSupportAar, this.mPackageSupportAarSet, this.mThemeResources != null ? this.mThemeResources.getResNameToIdHashMap() : null);
            }
            initCookie();
            reset();
            if (this.mPackageName != null && !this.mPackageName.isEmpty() && !this.isAndroidPackage && mUnsupportThemeCustomSet != null && mUnsupportThemeCustomSet.contains(this.mPackageName)) {
                this.mPackageSupportThemeColor = false;
            }
            if (isSupportThemeCustom && this.mPackageSupportThemeColor) {
                initThemeCustomParas(classLoaderR);
            }
        }
    }

    private void initThemeCustomParas(ClassLoader classLoader) {
        IVivoZygoteInit iVivoZygoteInitCreateVivoZygoteInit;
        if (this.sVivoZygoteInit == null) {
            if (VivoSystemFrameworkFactory.getSystemFrameworkFactoryImpl() != null) {
                iVivoZygoteInitCreateVivoZygoteInit = VivoSystemFrameworkFactory.getSystemFrameworkFactoryImpl().createVivoZygoteInit();
            } else {
                iVivoZygoteInitCreateVivoZygoteInit = null;
            }
            this.sVivoZygoteInit = iVivoZygoteInitCreateVivoZygoteInit;
        }
        if (this.mThemeIconManager == null && this.sVivoZygoteInit != null && this.sVivoZygoteInit.isPreloadComplete()) {
            this.mThemeIconManager = VivoFrameworkFactory.getFrameworkFactoryImpl() != null ? VivoFrameworkFactory.getFrameworkFactoryImpl().getThemeIconManager() : null;
        }
        if (this.mThemeIconManager != null && this.themeCustomParasBundle == null) {
            this.themeCustomParasBundle = this.mThemeIconManager.getThemeCustomParasBundle(this.mPackageName);
            if (this.themeCustomParasBundle != null && !this.themeCustomParasBundle.isEmpty()) {
                themeCustomMode = this.themeCustomParasBundle.getInt("systemColorMode", -1);
                themeCustomPrimaryColor = Integer.valueOf(this.themeCustomParasBundle.getInt("systemPrimaryColor", -1));
                themeCustomSecondaryColor = Integer.valueOf(this.themeCustomParasBundle.getInt("systemSecondaryColor", -1));
                themeCustomFillet = parseThemeCustomFillet(this.themeCustomParasBundle.getInt("systemFillet", -1));
                if (OS_4_0) {
                    int[] bundleIntArray = this.themeCustomParasBundle.getIntArray("systemColorWheel");
                    if (bundleIntArray != null) {
                        System.arraycopy(bundleIntArray, 0, this.mThemeCustomArray, 0, bundleIntArray.length);
                    }
                } else {
                    this.mThemeCustomArray[2] = themeCustomPrimaryColor.intValue();
                }
                this.mThemeCustomArray[15] = themeCustomFillet.intValue();
                this.mThemeCustomArray[16] = themeCustomSecondaryColor.intValue();
                getThemeCustomParasFromBundle(this.themeCustomParasBundle, classLoader);
            }
        }
        if (this.DEBUG_THEME_CUSTOM && !this.isAndroidPackage) {
            String string = "null";
            StringBuilder sbAppend = new StringBuilder().append("initThemeCustomParas packageName = ").append(this.mPackageName).append(", RExist = ").append(String.valueOf(this.RExist)).append(", mSupportSysThemeCustomOnly = ").append(String.valueOf(this.mSupportSysThemeCustomOnly)).append(", mIsSupportThemeCustomArray = ").append(String.valueOf(this.mIsSupportThemeCustomArray)).append(", themeCustomMode = ").append(String.valueOf(themeCustomMode)).append(", themeCustomPrimaryColor = ").append(themeCustomPrimaryColor != null ? Integer.toHexString(themeCustomPrimaryColor.intValue()) : "null").append(", themeCustomSecondaryColor = ").append(themeCustomSecondaryColor != null ? Integer.toHexString(themeCustomSecondaryColor.intValue()) : "null").append(", themeCustomFillet = ").append(themeCustomFillet != null ? String.valueOf(themeCustomFillet.intValue()) : "null").append(", mThemeCustomArray = ").append(this.mThemeCustomArray != null ? Arrays.toString(this.mThemeCustomArray) : "null").append(", mThemeCustomResIdMap = ");
            if (this.mSupportSysThemeCustomOnly) {
                if (this.mThemeCustomSysResIdMap != null) {
                    string = this.mThemeCustomSysResIdMap.toString();
                }
            } else if (this.mThemeCustomAppResIdMap != null) {
                string = this.mThemeCustomAppResIdMap.toString();
            }
            VLog.d(TAG, sbAppend.append(string).toString());
        }
    }

    private Integer parseThemeCustomFillet(int fillet) {
        if (fillet == -1) {
            return -1;
        }
        try {
            Integer integerFillet = VivoThemeHelper.parseDimension(String.valueOf(fillet));
            return integerFillet;
        } catch (Exception e) {
            VLog.e(TAG, "parseThemeCustomFillet e = " + e);
            return -1;
        }
    }

    private void getThemeCustomParasFromBundle(Bundle bundle, ClassLoader classLoader) {
        Class<?> clsColor;
        Class<?> clsDimen;
        int i;
        if (bundle != null) {
            ArrayList<Integer> arrayList = new ArrayList<>();
            ArrayList<String> stringList = new ArrayList<>();
            if (OS_4_0 && this.RExist) {
                Class<?> clsColor2 = getClass(classLoader, Calendar.CalendarsColumns.COLOR);
                Class<?> clsDimen2 = getClass(classLoader, "dimen");
                clsColor = clsColor2;
                clsDimen = clsDimen2;
            } else {
                clsColor = null;
                clsDimen = null;
            }
            int i2 = 0;
            while (i2 < 17) {
                if (i2 == 15) {
                    addResIdToMap(bundle, arrayList, i2);
                    if (this.isAndroidPackage) {
                        i = i2;
                    } else {
                        addResNameToMap(bundle, stringList, "dimen", this.mPackageName, i2, clsDimen);
                        i = i2;
                    }
                } else {
                    addResIdToMap(bundle, arrayList, i2);
                    if (this.isAndroidPackage) {
                        i = i2;
                    } else {
                        i = i2;
                        addResNameToMap(bundle, stringList, Calendar.CalendarsColumns.COLOR, this.mPackageName, i2, clsColor);
                    }
                }
                i2 = i + 1;
            }
        }
    }

    private void addResIdToMap(Bundle bundle, ArrayList<Integer> arrayList, int index) {
        ArrayList<Integer> arrayList2;
        if (bundle != null && (arrayList2 = bundle.getIntegerArrayList(BUNDLE_PRE_RES_ID + String.valueOf(index))) != null && !arrayList2.isEmpty()) {
            CopyOnWriteArrayList<Integer> copyOnWriteArrayList = new CopyOnWriteArrayList<>(arrayList2);
            if (copyOnWriteArrayList.isEmpty() || this.mThemeCustomSysResIdMap == null) {
                return;
            }
            Iterator<Integer> iterator = copyOnWriteArrayList.iterator();
            while (iterator.hasNext()) {
                Integer resId = iterator.next();
                if (resId != null && resId.intValue() > 0) {
                    this.mThemeCustomSysResIdMap.put(resId, Integer.valueOf(index));
                }
            }
        }
    }

    private void addResNameToMap(Bundle bundle, ArrayList<String> arrayList, String parasType, String packageName, int index, Class<?> cls) {
        ArrayList<String> arrayList2;
        int resId;
        if (bundle != null && parasType != null && !parasType.isEmpty() && packageName != null && !packageName.isEmpty() && !this.isAndroidPackage && (arrayList2 = bundle.getStringArrayList("name" + String.valueOf(index))) != null && !arrayList2.isEmpty()) {
            CopyOnWriteArrayList<String> copyOnWriteArrayList = new CopyOnWriteArrayList<>(arrayList2);
            if (copyOnWriteArrayList.isEmpty() || this.mThemeCustomAppResIdMap == null) {
                return;
            }
            Iterator<String> iterator = copyOnWriteArrayList.iterator();
            while (iterator.hasNext()) {
                String resName = iterator.next();
                if (resName != null && !resName.isEmpty() && (resId = getResIdFromResName(resName, parasType, packageName, cls)) > 0) {
                    if (this.mSupportSysThemeCustomOnly) {
                        this.mSupportSysThemeCustomOnly = false;
                    }
                    if (!this.mIsSupportThemeCustomArray && index != 2 && index != 15 && index != 16) {
                        this.mIsSupportThemeCustomArray = true;
                    }
                    this.mThemeCustomAppResIdMap.put(Integer.valueOf(resId), Integer.valueOf(index));
                }
            }
        }
    }

    private int getResIdFromResName(String resName, String type, String resPackageName, Class<?> cls) throws IllegalAccessException, IllegalArgumentException {
        int resId = -1;
        if (cls != null) {
            try {
                resId = cls.getField(resName).getInt(cls);
            } catch (IllegalAccessException e) {
                if (this.DEBUG_THEME_CUSTOM) {
                    resPackageName = e.toString();
                }
            } catch (NoSuchFieldException e2) {
                if (this.DEBUG_THEME_CUSTOM) {
                    resPackageName = e2.toString();
                }
            } catch (Exception e3) {
                if (this.DEBUG_THEME_CUSTOM) {
                    resPackageName = e3.toString();
                }
            }
        } else if ((!OS_4_0 || "bool".equals(type) || "dimen".equals(type) || Calendar.CalendarsColumns.COLOR.equals(type)) && this.mResource != null) {
            try {
                resId = this.mResource.getIdentifier(resName, type, resPackageName);
            } catch (Exception e4) {
                VLog.e(TAG, "getResIdFromResName e = " + e4);
            }
        }
        if (this.DEBUG_THEME_CUSTOM) {
            VLog.d(TAG, "getResIdFromResName mPackageName = " + this.mPackageName + ", type = " + type + ", resName = " + resName + ", RExist = " + String.valueOf(this.RExist) + ", resId = " + Integer.toHexString(resId) + ", cls = " + String.valueOf(cls == null) + ", resPackageName = " + resPackageName);
        }
        return resId;
    }

    public Resources getResources() {
        return this.mResource;
    }

    public VivoThemeResources getThemeResources() {
        return this.mThemeResources;
    }

    public void resetThemeResources() {
        resetThemeResources(true);
    }

    public void resetThemeResources(boolean isExternalCall) {
        synchronized (SLOCK) {
            long time = VivoThemeResources.getSystem().checkUpdate();
            sSystemUpdateTime = Long.valueOf(time);
            if (isExternalCall && OS_4_0 && !this.isAndroidPackage && this.mMetaDataInitMode == -1) {
                initPackageSupportAar();
            }
            reInit();
            reset();
            updateResourcesDrawableCaches(isExternalCall);
        }
    }

    public String getPackageName() {
        return this.mPackageName;
    }

    private void initCookie() {
        if (sCookieFramework >= 0 && sCookieVivoFramework >= 0) {
            return;
        }
        try {
            sCookieFramework = this.mResourcesImpl.mAssets.findCookieForPath(FRAMEWORK_PATH);
            sCookieVivoFramework = this.mResourcesImpl.mAssets.findCookieForPath(VIVO_FRAMEWORK_PAHT);
        } catch (Exception e) {
        }
    }

    private int[] getThemeIntArray(int id) {
        if (!this.mPackageSupportGlobalTheme) {
            return null;
        }
        loadThemeValues();
        if (this.mThemeValues != null) {
            return this.mThemeValues.mIntegerArrays.get(Integer.valueOf(id));
        }
        return null;
    }

    private String[] getThemeStringArray(int id) {
        if (!this.mPackageSupportGlobalTheme) {
            return null;
        }
        loadThemeValues();
        if (this.mThemeValues != null) {
            return this.mThemeValues.mStringArrays.get(Integer.valueOf(id));
        }
        return null;
    }

    public Integer getThemeInt(int id) {
        ConcurrentHashMap<Integer, Integer> concurrentHashMap = null;
        if (id <= 0) {
            return null;
        }
        loadThemeValues();
        Integer integer = Integer.valueOf(id);
        if (this.mPackageSupportGlobalTheme && this.mThemeValues != null && this.mThemeValues.mIntegers.containsKey(integer)) {
            return this.mThemeValues.mIntegers.get(integer);
        }
        if (!this.mPackageSupportThemeColor || !isSupportThemeCustom) {
            return null;
        }
        if (isSystemResId(id)) {
            concurrentHashMap = this.mThemeCustomSysResIdMap;
        } else if (!this.mSupportSysThemeCustomOnly) {
            concurrentHashMap = this.mThemeCustomAppResIdMap;
        }
        Integer integerThemeCustomPara = getThemeCustomParaInt(integer, concurrentHashMap);
        if (this.DEBUG_THEME_CUSTOM && integerThemeCustomPara != null) {
            VLog.d(TAG, "getThemeInt supportThemeCustom packageName = " + this.mPackageName + ", resId = " + Integer.toHexString(id) + ", integerThemeCustomPara = " + (integerThemeCustomPara == null ? "null" : Integer.toHexString(integerThemeCustomPara.intValue())));
        }
        return integerThemeCustomPara;
    }

    private Integer getThemeCustomParaInt(Integer id, ConcurrentHashMap<Integer, Integer> resIdMap) {
        if (resIdMap != null && resIdMap.containsKey(id)) {
            int index = resIdMap.get(id).intValue();
            if (((index >= 0 && index < 15) || index == 16) && isEnableThemeColor(themeCustomMode)) {
                if (this.mThemeCustomArray[index] != -1) {
                    return Integer.valueOf(this.mThemeCustomArray[index]);
                }
                return null;
            }
            if (index == 15 && this.mThemeCustomArray[index] != -1) {
                return Integer.valueOf(this.mThemeCustomArray[index]);
            }
            return null;
        }
        return null;
    }

    private CharSequence getThemeString(int id) {
        if (!this.mPackageSupportGlobalTheme) {
            return null;
        }
        loadThemeValues();
        if (this.mThemeValues != null) {
            return this.mThemeValues.mStrings.get(Integer.valueOf(id));
        }
        return null;
    }

    public void loadThemeValues() {
        if (!this.mPackageSupportGlobalTheme || this.mThemeResources == null || this.mThemeLoadTime >= this.mThemeUpdateTime) {
            return;
        }
        VivoThemeValues themeValues = new VivoThemeValues();
        this.mThemeResources.mergeThemeValues(themeValues);
        this.mThemeValues = themeValues;
        this.mThemeLoadTime = SystemClock.uptimeMillis();
    }

    private boolean isEnableThemeColor(int themeCustomMode2) {
        return (themeCustomMode2 == -1 || themeCustomMode2 == 0) ? false : true;
    }

    private int getPrimaryColor(long parameter) {
        return (int) (((FLAG_THEME_CUSTOM_PRIMARY_COLOR & parameter) >> 0) | FLAG_THEME_CUSTOM_COLOR_FORWARD);
    }

    private int getSecondaryColor(long parameter) {
        return (int) (((FLAG_THEME_CUSTOM_SECONDAR_COLOR & parameter) >> 24) | FLAG_THEME_CUSTOM_COLOR_FORWARD);
    }

    private int getMode(long parameter) {
        return (int) ((FLAG_THEME_CUSTOM_MODE & parameter) >> 48);
    }

    private int getFillet(long parameter) {
        return (int) ((FLAG_THEME_CUSTOM_FILLET & parameter) >> 56);
    }

    public boolean isSupportThemeColor() {
        return isSupportThemeCustom && this.mPackageSupportThemeColor;
    }

    public void updateThemeCustomParas(long parameter) {
        if (parameter != 0) {
            themeCustomMode = getMode(parameter);
            if (isEnableThemeColor(themeCustomMode)) {
                themeCustomPrimaryColor = Integer.valueOf(getPrimaryColor(parameter));
                themeCustomSecondaryColor = Integer.valueOf(getSecondaryColor(parameter));
                if (OS_4_0 && this.mThemeIconManager != null && this.mIsSupportThemeCustomArray) {
                    int[] bundleIntArray = this.mThemeIconManager.getSystemColorWheelIntArray();
                    if (bundleIntArray != null) {
                        System.arraycopy(bundleIntArray, 0, this.mThemeCustomArray, 0, bundleIntArray.length);
                    }
                } else {
                    this.mThemeCustomArray[2] = themeCustomPrimaryColor.intValue();
                }
                this.mThemeCustomArray[16] = themeCustomSecondaryColor.intValue();
            } else {
                themeCustomPrimaryColor = -1;
                themeCustomSecondaryColor = -1;
            }
            themeCustomFillet = parseThemeCustomFillet(getFillet(parameter));
            this.mThemeCustomArray[15] = themeCustomFillet.intValue();
        }
        if (this.DEBUG_THEME_CUSTOM) {
            VLog.d(TAG, "updateThemeCustomParas packageName = " + this.mPackageName + ", mIsSupportThemeCustomArray = " + String.valueOf(this.mIsSupportThemeCustomArray) + ", parameter = " + Long.toHexString(parameter) + ", themeCustomMode = " + String.valueOf(themeCustomMode) + ", themeCustomPrimaryColor = " + (themeCustomPrimaryColor != null ? Integer.toHexString(themeCustomPrimaryColor.intValue()) : "null") + ", themeCustomSecondaryColor = " + (themeCustomSecondaryColor != null ? Integer.toHexString(themeCustomSecondaryColor.intValue()) : "null") + ", themeCustomFilletUnParse = " + String.valueOf(getFillet(parameter)) + ", themeCustomFillet = " + (themeCustomFillet != null ? Integer.valueOf(themeCustomFillet.intValue()) : "null") + ", mThemeCustomArray = " + (this.mThemeCustomArray != null ? Arrays.toString(this.mThemeCustomArray) : "null"));
        }
    }

    public static boolean isSystemCookie(int cookie) {
        return cookie == sCookieFramework || cookie == sCookieVivoFramework;
    }

    public boolean isSkipFiles(int id) {
        return this.mSkipFiles.contains(Integer.valueOf(id));
    }

    public void addSkipFiles(int id) {
        synchronized (this.mSkipFiles) {
            this.mSkipFiles.add(Integer.valueOf(id));
        }
    }

    public void reset() {
        this.mThemeUpdateTime = SystemClock.uptimeMillis();
        synchronized (this.mSkipFiles) {
            this.mSkipFiles.clear();
        }
    }

    public void reInit() {
        if (this.mThemeResources != null) {
            this.mThemeResources.clearCache();
        }
        if (this.isAndroidPackage) {
            VivoThemeResources.resetSystemTheme();
            this.mThemeResources = VivoThemeResources.getSystem(this.mResource, this.mPackageSupportGlobalTheme, this.mThemeResources != null ? this.mThemeResources.getResNameToIdHashMap() : null);
        } else if (!OS_4_0 || this.mPackageSupportGlobalTheme) {
            this.mThemeResources = VivoThemeResourcesPackage.getThemeResources(this.mResource, this.mPackageName, this.mPackageSupportGlobalTheme, this.mPackageIsolateSystemRes, this.mPackageSupportAar, this.mPackageSupportAarSet, this.mThemeResources != null ? this.mThemeResources.getResNameToIdHashMap() : null);
        }
    }

    public Drawable callResourceImpDecodeImageDrawable(AssetManager.AssetInputStream ais, Resources wrapper, TypedValue value) {
        return this.mResourcesImpl.callResourceImpDecodeImageDrawable(ais, wrapper, value);
    }

    public int getNightMode() {
        return this.mNightMode;
    }

    public void setNightMode(int mode) {
        this.mNightMode = mode;
    }

    public void getValue(int id, TypedValue outValue) {
        if (!this.mPackageSupportGlobalTheme && (!this.mPackageSupportThemeColor || !isSupportThemeCustom)) {
            return;
        }
        if ((outValue.type >= 16 && outValue.type <= 31) || outValue.type == 5) {
            loadThemeValues();
            Integer integer = getThemeInt(id);
            if (integer == null && outValue.resourceId > 0 && id != outValue.resourceId) {
                integer = getThemeInt(outValue.resourceId);
            }
            if (integer != null) {
                outValue.data = integer.intValue();
            }
        }
    }

    public InputStream openRawResource(int id, TypedValue value) {
        if (this.mPackageSupportGlobalTheme && !isSkipFiles(id) && getResources() != null) {
            VivoThemeResources.VivoThemeFileInfo fileInfo = new VivoThemeResources.VivoThemeFileInfo(value, true);
            fileInfo.density = VivoTheme.getThemeResoucesDensity();
            if (getThemeResources() != null && getThemeResources().getThemeFile(fileInfo)) {
                value.density = fileInfo.density;
                return fileInfo.inputStream;
            }
            addSkipFiles(id);
        }
        return null;
    }

    public int updateConfigurationBefore(ResourcesImpl resourcesImpl, Configuration config) {
        Configuration configuration = resourcesImpl.getConfiguration();
        if (configuration != null && config != null) {
            return configuration.diff(config);
        }
        return 0;
    }

    public void updateConfigurationAfter(ResourcesImpl resourcesImpl, int themeConfigChanges) {
        boolean isResetTheme;
        if (VivoConfigurationImpl.needNewResources(themeConfigChanges)) {
            boolean isSupportStateChange = false;
            if (OS_4_0 && !this.isAndroidPackage) {
                int themeId = -1;
                if (this.mMetaDataInitMode == -1) {
                    if (resourcesImpl != null && resourcesImpl.getConfiguration() != null) {
                        themeId = resourcesImpl.getConfiguration().getThemeId();
                    }
                    if (!isVivoStyleThemeByThemeId(themeId)) {
                        boolean isSupportStateChange2 = this.mPackageSupportGlobalTheme;
                        initPackageSupportAar();
                        isSupportStateChange = isSupportStateChange2 != this.mPackageSupportGlobalTheme;
                    }
                }
            }
            if (this.isAndroidPackage) {
                isResetTheme = true;
            } else {
                isResetTheme = (!OS_4_0 || this.mPackageSupportGlobalTheme) && (isStringNullOrEmpty(this.mPackageName) || !mNotSupportGlobalThemePackageSet.contains(this.mPackageName));
            }
            if (this.isAndroidPackage) {
                try {
                    if (isStringNullOrEmpty(this.currentPackageName)) {
                        this.currentPackageName = ActivityThread.currentPackageName();
                    }
                    if (isStringNotNullAndNotEmpty(this.currentPackageName)) {
                        isResetTheme = !mNotSupportGlobalThemePackageSet.contains(this.currentPackageName);
                    }
                    if (isResetTheme && isStringNullOrEmpty(this.currentPackageName)) {
                        if (isStringNullOrEmpty(this.currentProcessName)) {
                            this.currentProcessName = ActivityThread.currentProcessName();
                        }
                        if (isStringNotNullAndNotEmpty(this.currentProcessName)) {
                            isResetTheme = true ^ mNotSupportGlobalThemePackageSet.contains(this.currentProcessName);
                        }
                    }
                } catch (Exception e) {
                    VLog.e(TAG, "updateConfigurationAfter mPackageName = " + this.mPackageName + ", currentPackageName = " + this.currentPackageName + ", currentProcessName = " + this.currentProcessName + ", isResetTheme = " + String.valueOf(isResetTheme) + ", e = " + e);
                }
            }
            if (!isResetTheme && this.isAndroidPackage) {
                VLog.d(TAG, "updateConfigurationAfter mPackageName = " + this.mPackageName + ", currentPackageName = " + this.currentPackageName + ", currentProcessName = " + this.currentProcessName + ", isAndroidPackage = " + String.valueOf(this.isAndroidPackage));
            }
            if (isResetTheme) {
                if (this.mThemeResources != null || (isSupportStateChange && this.mPackageSupportGlobalTheme)) {
                    resetThemeResources(false);
                }
            }
        }
    }

    private boolean isStringNotNullAndNotEmpty(String str) {
        return (TextUtils.isEmpty(str) || "null".equalsIgnoreCase(str)) ? false : true;
    }

    private boolean isStringNullOrEmpty(String str) {
        return TextUtils.isEmpty(str) || "null".equalsIgnoreCase(str);
    }

    private void initPackageSupportGlobalTheme(Class<?> cls) {
        try {
            if (this.isAndroidPackage) {
                this.mPackageIsolateSystemRes = false;
                this.mPackageSupportGlobalTheme = true;
                return;
            }
            if (!OS_4_0) {
                int isolateSystemResMode = getAppConfiguration("is_isolate_systemRes", this.mPackageName, mIsolateSystemResPackageSet, cls);
                if (isolateSystemResMode == 1 || (isolateSystemResMode == -1 && mIsolateSystemResPackageSet != null && !mIsolateSystemResPackageSet.isEmpty() && mIsolateSystemResPackageSet.contains(this.mPackageName))) {
                    this.mPackageIsolateSystemRes = true;
                } else {
                    this.mPackageIsolateSystemRes = false;
                }
            }
            int supportGlobalThemeMode = OS_4_0 ? -1 : getAppConfiguration("is_support_globaltheme", this.mPackageName, mSupportGlobalThemePackageSet, cls);
            if (supportGlobalThemeMode != 1) {
                if ((supportGlobalThemeMode != -1 || !mSupportGlobalThemePackageSet.contains(this.mPackageName)) && !this.mPackageIsolateSystemRes) {
                    this.mPackageSupportGlobalTheme = false;
                    return;
                }
            }
            this.mPackageSupportGlobalTheme = true;
        } catch (Exception e) {
            VLog.e(TAG, "initPackageSupportGlobalTheme packageName = " + this.mPackageName + ", e = " + e);
        }
    }

    private int getAppConfiguration(String name, String packageName, Set<String> packageSet, Class<?> cls) throws Resources.NotFoundException {
        int id;
        if (this.mResource != null && (id = getResIdFromResName(name, "bool", packageName, cls)) > 0) {
            try {
                boolean value = this.mResource.getBoolean(id);
                VLog.i(TAG, "getAppConfiguration packageName = " + packageName + ", " + name + " = " + value);
                if (value) {
                    packageSet.add(packageName);
                    return 1;
                }
                packageSet.remove(packageName);
                return 0;
            } catch (Resources.NotFoundException e) {
                return -1;
            }
        }
        return -1;
    }

    private void initClassLoaderExist(ClassLoader classLoader) throws ClassNotFoundException {
        if (!this.isAndroidPackage) {
            String nameR = this.mPackageName + ".R";
            try {
                if (classLoader != null) {
                    classLoader.loadClass(nameR);
                } else {
                    Class.forName(nameR);
                }
                this.RExist = true;
            } catch (ClassNotFoundException e) {
                this.RExist = false;
            }
        }
    }

    private Class<?> getClass(ClassLoader classLoader, String type) {
        Class<?> cls = null;
        try {
            cls = classLoader != null ? classLoader.loadClass(this.mPackageName + ".R$" + type) : Class.forName(this.mPackageName + ".R$" + type);
        } catch (ClassNotFoundException e) {
        }
        return cls;
    }

    private boolean isSystemResId(int resId) {
        return (resId >> 24) == 1 || (resId >> 24) == 3;
    }

    private void initPackageSupportAar() {
        Bundle metaData = getMetaDataInfo(this.mPackageName);
        if (metaData != null) {
            this.mMetaDataInitMode = 1;
            if (!updateSupportGlobalThemeState(metaData)) {
                return;
            } else {
                updateSupportAarState(metaData);
            }
        } else {
            this.mMetaDataInitMode = 0;
        }
        if (this.DEBUG_THEME_CUSTOM) {
            VLog.d(TAG, "initPackageSupportAar packageName = " + this.mPackageName + ", packageSupportGlobalTheme = " + String.valueOf(this.mPackageSupportGlobalTheme) + ", packageSupportAar = " + String.valueOf(this.mPackageSupportAar) + ", packageSupportAarSet = " + (this.mPackageSupportAarSet != null ? this.mPackageSupportAarSet.toString() : ""));
        }
    }

    private Bundle getMetaDataInfo(String packageName) {
        ApplicationInfo ai = null;
        try {
            ai = ActivityThread.getPackageManager().getApplicationInfo(packageName, 128L, UserHandle.myUserId());
        } catch (Exception e) {
            VLog.e(TAG, "getMetaDataInfo packageName = " + packageName + ", e = " + e);
        }
        if (ai != null) {
            return ai.metaData;
        }
        return null;
    }

    private boolean updateSupportGlobalThemeState(Bundle metaData) {
        if (!this.mPackageSupportGlobalTheme && metaData != null) {
            try {
                int value = metaData.getInt(METADATA_NAME_GLOBALTHEME, -1);
                if (value != -1) {
                    boolean z = true;
                    if (value != 1) {
                        z = false;
                    }
                    this.mPackageSupportGlobalTheme = z;
                    VLog.i(TAG, "updateSupportGlobalThemeState packageName = " + this.mPackageName + ", value = " + String.valueOf(value));
                }
            } catch (Exception e) {
                VLog.e(TAG, "updateSupportGlobalThemeState packageName = " + this.mPackageName + ", e = " + e);
            }
        }
        return this.mPackageSupportGlobalTheme;
    }

    private void updateSupportAarState(Bundle metaData) {
        try {
            HashSet<String> packageAarSet = VivoThemeResources.getAarOriginuiSet();
            if (packageAarSet != null && !packageAarSet.isEmpty()) {
                StringBuilder metaDataName = new StringBuilder(METADATA_NAME_AAR_TYPE);
                Iterator<String> it = packageAarSet.iterator();
                while (it.hasNext()) {
                    String str = it.next();
                    if (metaData != null && metaData.getInt(metaDataName.append(str).toString(), -1) == 1) {
                        this.mPackageSupportAarSet.add(str);
                    }
                    metaDataName.setLength(METADATA_NAME_AAR_TYPE.length());
                }
            }
            if (this.mPackageSupportAarSet != null && !this.mPackageSupportAarSet.isEmpty()) {
                this.mPackageSupportAar = true;
            }
        } catch (Exception e) {
            VLog.e(TAG, "updateSupportAarState packageName = " + this.mPackageName + ", e = " + e);
        }
    }

    private String getResSuffix(String resName) {
        if (resName != null) {
            if (resName.endsWith(".xml")) {
                return ".xml";
            }
            if (resName.endsWith(".9.png")) {
                return ".9.png";
            }
            return ".png";
        }
        return ".png";
    }

    private void updateResourcesDrawableCaches(boolean isExternalCall) {
        if (OS_4_0 && isExternalCall && this.mResource != null && this.mResource.getImpl() != null) {
            this.mResource.getImpl().updateThemeDrawableCaches();
            VLog.i(TAG, "updateResourcesDrawableCaches packageName = " + this.mPackageName + ", supportGlobalTheme = " + String.valueOf(this.mPackageSupportGlobalTheme) + ", supportAar = " + String.valueOf(this.mPackageSupportAar));
        }
    }

    private boolean isVivoStyleThemeByThemeId(int themeId) {
        if (themeId <= 0) {
            return false;
        }
        return themeId < 999 || (themeId >= 2005000001 && themeId <= 2005999999);
    }

    public void adjustValue(int id, int density, TypedValue outValue) {
        int gestureOverlayHeight;
        int gestureOverlayHeight2;
        if ((id == 17105486 || id == 17105491 || id == 17105488) && (gestureOverlayHeight = getNavGestureOverlayHeight()) > 0) {
            if (density != 0) {
                gestureOverlayHeight2 = gestureOverlayHeight * density;
            } else if (this.mResourcesImpl != null && this.mResourcesImpl.getConfiguration().densityDpi != 0) {
                float configDensity = this.mResourcesImpl.getConfiguration().densityDpi * 0.00625f;
                gestureOverlayHeight2 = (int) ((gestureOverlayHeight * configDensity) + 0.5f);
            } else {
                float configDensity2 = DisplayMetrics.DENSITY_DEVICE_STABLE * 0.00625f;
                gestureOverlayHeight2 = (int) ((gestureOverlayHeight * configDensity2) + 0.5f);
            }
            int gestureValue = VivoThemeHelper.parseDimension(String.valueOf(gestureOverlayHeight2)).intValue();
            outValue.data = gestureValue;
        }
    }

    private int getNavGestureOverlayHeight() {
        return SystemProperties.getInt("persist.vivo.gesture.overlay.height", 0);
    }
}
