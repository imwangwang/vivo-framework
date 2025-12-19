package com.vivo.common.utils;

import android.app.AppGlobals;
import android.graphics.Typeface;
import android.os.FtBuild;
import android.os.SystemProperties;
import android.provider.Settings;
import android.system.ErrnoException;
import android.system.Os;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class FontUtils {
    private static final String HAN_YI_Hei_TTF = "system/fonts/HYLiLiangHeiJ.ttf";
    private static final String HAN_YI_TTF = "system/fonts/vivoSansSCVF.ttf";
    private static final String RO_REGULAR_TTF = "system/fonts/Roboto-Regular.ttf";
    private static final String TAG = "FontUtils";
    private static final boolean needChange = true;
    private static final boolean needChangeWeight = false;
    private static final ConcurrentHashMap<String, Typeface> mTypefacesCache = new ConcurrentHashMap<>();
    public static String DEFAULT_FONT = "DroidSansFallbackBBK";
    public static String FONT_PATH = "/data/vfonts/VivoFont.ttf";
    private static final boolean sOverseas = "yes".equals(SystemProperties.get("ro.vivo.product.overseas", "no"));
    public static final int DEFAULT_WEIGHT = SystemProperties.getInt("persist.vivo.defaultsize", 550);
    private static float sMultiple = 0.0f;
    private static HashMap<String, Typeface> mVivoTypefaces = new HashMap<>();

    public static boolean verifyDefaultFont() throws ErrnoException {
        String path = "";
        if (!sOverseas) {
            try {
                path = Os.readlink(FONT_PATH);
                VLog.d(TAG, "Font Path: " + path);
            } catch (ErrnoException e) {
                e.printStackTrace();
            }
            return path.contains(DEFAULT_FONT);
        }
        return false;
    }

    public static Typeface getHanYiTypeface(int wght, int wdth, boolean needChange2, boolean needChangeWeight2) {
        if (FtBuild.getRomVersion() >= 14.0f) {
            if (verifyDefaultFont()) {
                return getVivoTypeface(wght, "default");
            }
            if (Settings.Global.getInt(AppGlobals.getInitialApplication().getContentResolver(), "cur_old_def_font_type", 0) == 1) {
                return getVivoTypeface(wght, "vivoqihei");
            }
            return Typeface.DEFAULT;
        }
        if (needChange2) {
            if (verifyDefaultFont()) {
                if (needChangeWeight2) {
                    int fontWeight = SystemProperties.getInt("persist.system.vivo.fontsize", DEFAULT_WEIGHT);
                    sMultiple = (fontWeight * 1.0f) / DEFAULT_WEIGHT;
                    wght = (int) (wght * sMultiple);
                }
                return getHanYiTypeface(wght, wdth);
            }
            return Typeface.DEFAULT;
        }
        return getHanYiTypeface(wght, wdth);
    }

    public static Typeface getHanYiTypeface(int wght, int wdth) {
        if (wght == 0 && wdth == 0) {
            return getHanYiTypeface("");
        }
        if (wdth == 0) {
            return getHanYiTypeface("'wght' " + (wght * 10));
        }
        return wght == 0 ? getHanYiTypeface("'wght' " + (wdth * 100)) : getHanYiTypeface("'wght' " + (wght * 10) + ",'wdth' " + (wdth * 100));
    }

    public static Typeface getHanYiTypeface(String fontVariationSettings) {
        if (fontVariationSettings.isEmpty()) {
            return setTypeface(HAN_YI_Hei_TTF, "");
        }
        return setTypeface(HAN_YI_TTF, fontVariationSettings);
    }

    public static Typeface setTypeface(String path, String fontVariationSettings) {
        Typeface typeface;
        String key = path + fontVariationSettings;
        if (mTypefacesCache.containsKey(key)) {
            return mTypefacesCache.get(key);
        }
        try {
            if (!fontVariationSettings.isEmpty()) {
                typeface = new Typeface.Builder(path).setFontVariationSettings(fontVariationSettings).build();
            } else {
                typeface = new Typeface.Builder(path).build();
            }
            mTypefacesCache.put(key, typeface);
            return typeface;
        } catch (Exception e) {
            VLog.d(TAG, "getTypeface exception: " + e.getMessage());
            return null;
        }
    }

    public static Typeface getVivoTypeface(int wght, String type) throws IllegalAccessException, ClassNotFoundException, IllegalArgumentException, InvocationTargetException {
        Method method;
        String key = type + wght;
        if (mVivoTypefaces.containsKey(key)) {
            VLog.i(TAG, "mVivoTypefaces containsKey key:" + key + ", mVivoTypefaces size:" + mVivoTypefaces.size());
            return mVivoTypefaces.get(key);
        }
        try {
            Class cls = Class.forName("android.graphics.Typeface");
            if (cls != null && (method = cls.getDeclaredMethod("getVivoTypeface", Integer.TYPE)) != null) {
                method.setAccessible(true);
                Object obj = method.invoke(cls, Integer.valueOf(wght));
                if (obj instanceof Typeface) {
                    Typeface typeface = (Typeface) obj;
                    mVivoTypefaces.put(key, typeface);
                    return typeface;
                }
            }
        } catch (Exception e) {
            VLog.e(TAG, "getVivoTypeface error :" + e.getMessage());
        }
        return Typeface.DEFAULT;
    }
}
