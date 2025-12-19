package com.vivo.common.provider.location;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.location.Country;
import android.location.CountryDetector;
import android.os.LocaleList;
import android.text.TextUtils;
import com.vivo.common.provider.NumberLocalQuery;
import com.vivo.common.utils.VLog;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class AttributionUtils {
    private static final long ONE_HOUR = 3600000;
    private static final String TAG = "AttributionUtils";
    private static RegexCache patternRegexCache = new RegexCache(5);
    private static String sCountryIso = "CN";
    private static long sLastUpdateTime = -1;

    public static String getCurrentCountryIsoInCache(Context context) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - sLastUpdateTime > ONE_HOUR) {
            getCurrentCountryIso(context);
            sLastUpdateTime = currentTime;
            VLog.d(TAG, "init sCountryIso = " + sCountryIso);
        }
        return sCountryIso;
    }

    private static String getCurrentCountryIso(Context context) {
        CountryDetector detector;
        Country country;
        try {
            detector = (CountryDetector) context.getSystemService("country_detector");
        } catch (Exception e) {
            logd(TAG, "getCurrentCountryIso error " + e);
            sCountryIso = "CN";
        }
        if (detector != null && (country = detector.detectCountry()) != null) {
            return country.getCountryIso();
        }
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        sCountryIso = locale.getCountry();
        return sCountryIso;
    }

    private static Pattern getPattern(String iddPrefix) {
        Pattern iddPattern = patternRegexCache.getPatternForRegex(iddPrefix);
        if (iddPattern == null) {
            Pattern iddPattern2 = Pattern.compile(iddPrefix);
            patternRegexCache.put(iddPrefix, iddPattern2);
            return iddPattern2;
        }
        return iddPattern;
    }

    public static String tryRemoveIddPrefix(String countryIso, StringBuilder nationNumber) {
        int matchEnd;
        try {
            String number = nationNumber.toString();
            if (nationNumber.charAt(0) == '+') {
                nationNumber.delete(0, 1);
                return "+";
            }
            if (!TextUtils.isEmpty(countryIso) && TextUtils.equals(countryIso.toUpperCase(Locale.US), "TH") && !TextUtils.isEmpty(number) && number.startsWith("0086")) {
                nationNumber.delete(0, 2);
                return "00";
            }
            Pattern iddPattern = getPattern(InternationalPrefix.get(countryIso));
            Matcher m = iddPattern.matcher(nationNumber);
            if (!m.lookingAt() || (matchEnd = m.end()) > 3) {
                return "";
            }
            String idd = nationNumber.substring(0, matchEnd);
            nationNumber.delete(0, matchEnd);
            return idd;
        } catch (Exception e) {
            logd(TAG, "tryRemoveIddPrefix error: countryIso = " + countryIso + ", nationNumber = " + ((Object) nationNumber));
            e.printStackTrace();
        }
        return "";
    }

    public static String tryRemoveCountryCode(StringBuilder number) {
        try {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 3; i++) {
                sb.append(number.charAt(i));
                String countryIso = CountryCode.toCountryIso(Integer.parseInt(sb.toString()));
                if (countryIso != null) {
                    number.delete(0, i + 1);
                    return sb.toString();
                }
            }
            return null;
        } catch (Exception e) {
            logd(TAG, "tryRemoveIddPrefix error: countryIso = " + ((Object) number));
            e.printStackTrace();
            return null;
        }
    }

    public static Locale getLanguageName() {
        return LocaleList.getDefault().get(0);
    }

    public static String countryCodeToCountryName(String countryCode, boolean needUseNewAttribution) {
        Locale locale;
        try {
            if (!NumberLocalQuery.isInternationalVersion() && ("852".equals(countryCode) || "886".equals(countryCode) || "853".equals(countryCode))) {
                locale = Locale.CHINA;
            } else {
                locale = getLanguageName();
            }
            String countryName = new Locale.Builder().setRegion(CountryCode.toCountryIso(Integer.parseInt(countryCode))).build().getDisplayCountry(locale);
            return (needUseNewAttribution && (TextUtils.equals(countryName, "香港") || TextUtils.equals(countryName, "澳门") || TextUtils.equals(countryName, "台湾"))) ? String.valueOf(TextUtils.concat("中国", countryName)) : countryName;
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isSupportUpdateAttribution(Context context) {
        if (context == null) {
            return false;
        }
        try {
            ApplicationInfo appInfo = context.getPackageManager().getApplicationInfo("com.android.incallui", 128);
            boolean result = appInfo.metaData.getInt("harassment.attribution.update.version") >= 1;
            return result;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean tryAddChinaNationalPrefix(StringBuilder number) {
        if (TextUtils.isEmpty(number) || number.length() < 2) {
            return false;
        }
        StringBuilder s = new StringBuilder(String.valueOf(number.charAt(0)));
        for (int i = 1; i < number.length() && i < 3; i++) {
            s.append(number.charAt(i));
            if (ChinaProvince.isChinaProvince(s.toString())) {
                if (i < number.length() - 1 && number.charAt(i + 1) == '0') {
                    return false;
                }
                number.insert(0, '0');
                return true;
            }
        }
        return false;
    }

    public static boolean isChinaSimCard(String iccId) {
        if (TextUtils.isEmpty(iccId)) {
            return false;
        }
        return iccId.startsWith("898603") || iccId.startsWith("898611") || iccId.startsWith("898612") || iccId.startsWith("8985302") || iccId.startsWith("898600") || iccId.startsWith("898602") || iccId.startsWith("898607") || iccId.startsWith("898608") || iccId.startsWith("898675") || iccId.startsWith("8985212") || iccId.startsWith("898601") || iccId.startsWith("898606") || iccId.startsWith("898609") || iccId.startsWith("89852") || iccId.startsWith("89853") || iccId.startsWith("8985207");
    }

    public static boolean isCompatibleCountry(String countryIso) {
        boolean result = "JP".equals(countryIso) || "PH".equals(countryIso) || "KH".equals(countryIso) || "MY".equals(countryIso) || "ID".equals(countryIso) || "TH".equals(countryIso) || "VN".equals(countryIso) || "IN".equals(countryIso) || "TW".equals(countryIso) || "MO".equals(countryIso) || "HK".equals(countryIso);
        logd(TAG, "isCompatibleCountry result = " + result);
        return result;
    }

    public static boolean isChinaPhoneNumber(String number) {
        return !TextUtils.isEmpty(number) && number.length() == 11 && number.charAt(0) == '1';
    }

    public static void logd(String tag, String msg) {
    }

    public static void logw(String tag, String msg) {
    }
}
