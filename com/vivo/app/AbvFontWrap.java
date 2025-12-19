package com.vivo.app;

import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemProperties;
import android.system.ErrnoException;
import android.system.Os;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class AbvFontWrap {
    public static final int DEFAULT_WEIGHT;
    public static String FONT_PATH = null;
    private static final String HAN_YI_Hei_TTF = "system/fonts/HYLiLiangHeiJ.ttf";
    private static final String HAN_YI_TTF = "system/fonts/vivoSansSCVF.ttf";
    private static final String RO_REGULAR_TTF = "system/fonts/Roboto-Regular.ttf";
    private static final boolean needChange = true;
    private static final boolean needChangeWeight = false;
    private static float sMultiple;
    private static final boolean sOverseas;
    private static final ConcurrentHashMap<String, Typeface> mTypefacesCache = new ConcurrentHashMap<>();
    public static String DEFAULT_FONT = "DroidSansFallbackBBK";

    static {
        FONT_PATH = Integer.parseInt(Build.VERSION.RELEASE) > 11 ? "/data/vfonts/VivoFont.ttf" : "/data/fonts/VivoFont.ttf";
        sOverseas = "yes".equals(SystemProperties.get("ro.vivo.product.overseas", "no"));
        DEFAULT_WEIGHT = SystemProperties.getInt("persist.vivo.defaultsize", 550);
        sMultiple = 0.0f;
    }

    public static boolean verifyDefaultFont() throws ErrnoException {
        String path = "";
        if (!sOverseas) {
            try {
                path = Os.readlink(FONT_PATH);
            } catch (ErrnoException e) {
                e.printStackTrace();
            }
            return path.contains(DEFAULT_FONT);
        }
        return false;
    }

    public static Typeface getHanYiTypeface(int wght) {
        return getHanYiTypeface(wght, 0, true, true);
    }

    public static Typeface getHanYiTypeface(int wght, int wdth) {
        return getHanYiTypeface(wght, wdth, true, true);
    }

    public static Typeface getHanYiTypeface(int wght, int wdth, boolean changeWithSystemFont, boolean changeWithSystemWeight) {
        if (changeWithSystemFont) {
            if (verifyDefaultFont()) {
                if (changeWithSystemWeight) {
                    int fontWeight = SystemProperties.getInt("persist.system.vivo.fontsize", DEFAULT_WEIGHT);
                    sMultiple = (fontWeight * 1.0f) / DEFAULT_WEIGHT;
                    wght = (int) (wght * sMultiple);
                }
                return getHanYiTypefaceInternal(wght, wdth);
            }
            return Typeface.DEFAULT;
        }
        return getHanYiTypefaceInternal(wght, wdth);
    }

    public static Typeface getHanYiTypefaceInternal(int wght, int wdth) {
        if (wght == 0 && wdth == 0) {
            return getHanYiTypefaceInternal("");
        }
        if (wdth == 0) {
            return getHanYiTypefaceInternal("'wght' " + (wght * 10));
        }
        return wght == 0 ? getHanYiTypefaceInternal("'wght' " + (wdth * 100)) : getHanYiTypefaceInternal("'wght' " + (wght * 10) + ",'wdth' " + (wdth * 100));
    }

    public static Typeface getHanYiTypefaceInternal(String fontVariationSettings) {
        if (fontVariationSettings.isEmpty()) {
            return getTypeface(HAN_YI_Hei_TTF, "");
        }
        return getTypeface(HAN_YI_TTF, fontVariationSettings);
    }

    public static Typeface getTypeface(String path, String fontVariationSettings) {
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
            return null;
        }
    }
}
