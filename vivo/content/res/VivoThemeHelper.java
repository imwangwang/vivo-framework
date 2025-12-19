package vivo.content.res;

import com.vivo.fingerprint.FingerprintConstants;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class VivoThemeHelper {
    private static final String TAG = "VivoThemeHelper";
    private static final Pattern sFloatPattern = Pattern.compile("(-?[0-9]+(?:\\.[0-9]+)?)(.*)");

    private VivoThemeHelper() {
    }

    public static Integer parseDimension(String dimen) throws NumberFormatException {
        String dimen2 = dimen.trim();
        int len = dimen2.length();
        if (len <= 0) {
            return null;
        }
        char[] buf = dimen2.toCharArray();
        for (int i = 0; i < len; i++) {
            if (buf[i] > 255) {
                return null;
            }
        }
        if (buf[0] < '0' && buf[0] > '9' && buf[0] != '.' && buf[0] != '-') {
            return null;
        }
        Matcher mMatcher = sFloatPattern.matcher(dimen2);
        if (!mMatcher.matches()) {
            return null;
        }
        String f_str = mMatcher.group(1);
        String unitStr = mMatcher.group(2);
        try {
            float decimalNum = Float.parseFloat(f_str);
            int tmpDimen = computeTypedValue(decimalNum);
            byte byte0 = 0;
            if (unitStr.equals("px")) {
                byte0 = 0;
            } else if (unitStr.equals("dp") || unitStr.equals("dip")) {
                byte0 = 1;
            } else if (unitStr.equals("sp")) {
                byte0 = 2;
            } else if (unitStr.equals("pt")) {
                byte0 = 3;
            } else if (unitStr.equals("in")) {
                byte0 = 4;
            } else if (unitStr.equals("mm")) {
                byte0 = 5;
            }
            Integer integer = Integer.valueOf(byte0 | tmpDimen);
            return integer;
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static int computeTypedValue(float value) {
        int radix;
        int shift;
        boolean neg = value < 0.0f;
        if (neg) {
            value = -value;
        }
        long bits = (long) ((8388608.0f * value) + 0.5f);
        if ((8388607 & bits) == 0) {
            radix = 0;
            shift = 23;
        } else if (((-8388608) & bits) == 0) {
            radix = 3;
            shift = 0;
        } else if (((-2147483648L) & bits) == 0) {
            radix = 2;
            shift = 8;
        } else if (((-549755813888L) & bits) == 0) {
            radix = 1;
            shift = 16;
        } else {
            radix = 0;
            shift = 23;
        }
        int mantissa = (int) ((bits >> shift) & 16777215);
        if (neg) {
            mantissa = (-mantissa) & FingerprintConstants.FINGERPRINT_TYPE_ALL;
        }
        int rData = (radix << 4) | (mantissa << 8);
        return rData;
    }
}
