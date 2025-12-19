package com.android.internal.app;

import android.os.FtBuild;
import android.os.SystemProperties;
import com.android.internal.app.LocaleStore;

/* loaded from: classes.dex */
public class VivoSuggestedLocaleAdapterImpl implements IVivoSuggestedLocaleAdapter {
    public String getItemLabel(LocaleStore.LocaleInfo item, boolean countryMode) {
        String lable = item.getLabel(countryMode);
        if (!"vos".equals(FtBuild.getOsName())) {
            return lable;
        }
        if (countryMode) {
            if ("zh-Hant-TW".equals(item.getId()) || "zh-Hant-HK".equals(item.getId()) || "zh-Hant-MO".equals(item.getId())) {
                return "中國" + lable;
            }
            if ("zh-Hans-MO".equals(item.getId()) || "zh-Hans-HK".equals(item.getId())) {
                return "中国" + lable;
            }
            return lable;
        }
        if ("zh-Hant-TW".equals(item.getId())) {
            if ("TW".equals(SystemProperties.get("ro.product.country.region", "UNKNOWN"))) {
                return "繁體中文";
            }
            return "繁體中文（中國台灣）";
        }
        if ("zh-Hant-HK".equals(item.getId())) {
            return "繁體中文（中國香港）";
        }
        if ("zh-Hant-MO".equals(item.getId())) {
            return "繁體中文（中國澳門）";
        }
        if (!"zh-Hans-MO".equals(item.getId())) {
            if ("zh-Hans-HK".equals(item.getId())) {
                return "简体中文（中国香港）";
            }
            return lable;
        }
        return "简体中文（中国澳门）";
    }
}
